package com.littlebridge.nudgey.core.featureflags

import com.littlebridge.nudgey.core.common.AppDispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Default evaluation engine.
 *
 * Precedence: **kill switch** → **debug override** → **version/platform/channel**
 * → **allowlist** → **prerequisites** → **deterministic rollout** → **default**.
 *
 * Remote config is cached atomically with its revision + ETag so the app behaves
 * offline, distinguishes "unchanged" from "valid empty", and never keeps removed
 * rules after a successful refresh.
 */
class DefaultFeatureFlags(
    private val provider: FeatureFlagProvider,
    private val store: FeatureFlagLocalStore,
    private val dispatchers: AppDispatchers,
    private val contextProvider: FeatureContextProvider = FeatureContextProvider {
        FeatureContext(anonymousId = store.anonymousId())
    },
) : FeatureFlags {

    private val _snapshot = MutableStateFlow(evaluate(store.cachedConfig()))
    override val snapshot: StateFlow<FeatureFlagSnapshot> = _snapshot.asStateFlow()

    override suspend fun refresh(): ConfigRefreshResult = withContext(dispatchers.io) {
        val cached = store.cachedConfig()
        val context = contextProvider.current()
        val fetch = runCatching { provider.fetchConfig(context, cached?.etag) }
            .getOrElse { return@withContext ConfigRefreshResult.Failed(it) }

        when (fetch) {
            FeatureFlagFetch.NotModified -> {
                _snapshot.value = evaluate(cached)
                ConfigRefreshResult.NotModified
            }

            is FeatureFlagFetch.Payload -> {
                val payload = fetch.payload
                validate(payload)?.let { return@withContext ConfigRefreshResult.Invalid(it) }
                val config = CachedFeatureConfig(
                    schemaVersion = payload.schemaVersion,
                    revision = payload.revision,
                    etag = payload.etag,
                    rules = payload.rules,
                    values = payload.values,
                    killSwitches = payload.killSwitches,
                )
                store.saveConfig(config)
                _snapshot.value = evaluate(config)
                if (payload.rules.isEmpty() &&
                    payload.values.isEmpty() &&
                    payload.killSwitches.isEmpty()
                ) {
                    ConfigRefreshResult.Empty
                } else {
                    ConfigRefreshResult.Updated(payload.revision)
                }
            }
        }
    }

    override fun setOverride(feature: Feature, enabled: Boolean) {
        store.setOverride(feature.key, enabled)
        _snapshot.value = evaluate(store.cachedConfig())
    }

    override fun clearOverride(feature: Feature) {
        store.clearOverride(feature.key)
        _snapshot.value = evaluate(store.cachedConfig())
    }

    override fun clearOverrides() {
        store.clearOverrides()
        _snapshot.value = evaluate(store.cachedConfig())
    }

    private fun evaluate(config: CachedFeatureConfig?): FeatureFlagSnapshot {
        val cached = config ?: CachedFeatureConfig()
        val rules = cached.rules.associateBy { it.key }
        val overrides = store.overrides()
        val context = contextProvider.current()
        val killSwitches = cached.killSwitches + rules.values.filter { it.killSwitch }.map { it.key }
        val globalKill = FeatureFlagIds.GLOBAL_KILL_SWITCH in killSwitches
        val cache = mutableMapOf<String, Boolean>()

        fun resolve(key: String, visiting: Set<String>): Boolean {
            cache[key]?.let { return it }
            if (key in visiting) return false
            val feature = Feature.fromKey(key)

            val resolved = when {
                // Emergency disable wins over debug overrides; global safe mode only
                // disables network-backed features so local screens stay usable.
                globalKill && feature?.networkBacked == true -> false
                key in killSwitches -> false
                overrides.containsKey(key) -> overrides.getValue(key)
                else -> {
                    val rule = rules[key]
                    if (rule == null) {
                        feature?.defaultValue ?: false
                    } else {
                        evaluateRule(rule, context) { prerequisite ->
                            resolve(prerequisite, visiting + key)
                        }
                    }
                }
            }
            cache[key] = resolved
            return resolved
        }

        val values = Feature.entries.associate { feature ->
            feature.key to resolve(feature.key, emptySet())
        }
        return FeatureFlagSnapshot(
            values = values,
            overriddenKeys = overrides.keys,
            configValues = cached.values,
            killSwitches = killSwitches,
            revision = cached.revision,
        )
    }

    private fun evaluateRule(
        rule: FeatureFlagRule,
        context: FeatureContext,
        resolvePrerequisite: (String) -> Boolean,
    ): Boolean {
        if (!rule.enabled) return false
        if (!matchesVersion(rule, context)) return false
        if (!matchesPlatform(rule, context)) return false
        if (!matchesChannel(rule, context)) return false
        if (matchesAllowlist(rule, context)) return true
        if (!rule.prerequisites.all(resolvePrerequisite)) return false
        return when {
            rule.rolloutPercentage <= 0 -> false
            rule.rolloutPercentage >= 100 -> true
            else -> bucket(context.anonymousId, rule.key) < rule.rolloutPercentage
        }
    }

    private fun matchesVersion(rule: FeatureFlagRule, context: FeatureContext): Boolean {
        val versionCode = context.versionCode ?: return true
        if (rule.minVersionCode != null && versionCode < rule.minVersionCode) return false
        if (rule.maxVersionCode != null && versionCode > rule.maxVersionCode) return false
        return true
    }

    private fun matchesPlatform(rule: FeatureFlagRule, context: FeatureContext): Boolean =
        rule.platforms.isEmpty() || context.platform in rule.platforms

    private fun matchesChannel(rule: FeatureFlagRule, context: FeatureContext): Boolean {
        // Old builds do not report a channel; do not exclude them from a
        // channel-targeted rule (they are still gated by version/platform).
        val channel = context.channel ?: return true
        return rule.channels.isEmpty() || channel in rule.channels
    }

    private fun matchesAllowlist(rule: FeatureFlagRule, context: FeatureContext): Boolean {
        if (rule.allowlist.isEmpty()) return false
        if (context.anonymousId in rule.allowlist) return true
        val userHash = context.userIdHash ?: return false
        return userHash in rule.allowlist || "uid:$userHash" in rule.allowlist
    }

    private fun validate(payload: FeatureFlagPayload): String? {
        if (payload.schemaVersion > FEATURE_CONFIG_SCHEMA_VERSION) {
            return "Unsupported config schema ${payload.schemaVersion}"
        }
        if (payload.revision < 0) return "Negative revision"
        val keys = payload.rules.map { it.key }
        if (keys.size != keys.toSet().size) return "Duplicate feature rule keys"
        if (keys.any { it.isBlank() }) return "Blank feature rule key"

        val byKey = payload.rules.associateBy { it.key }
        payload.rules.forEach { rule ->
            cycleAt(rule.key, byKey, mutableSetOf(), mutableSetOf())?.let {
                return "Prerequisite cycle at $it"
            }
        }

        payload.values.forEach { (key, element) ->
            val param = FeatureParams.byKey(key) ?: return@forEach
            if (!param.isValidElement(element)) return "Invalid value for $key"
        }
        return null
    }

    private fun cycleAt(
        key: String,
        rules: Map<String, FeatureFlagRule>,
        visiting: MutableSet<String>,
        done: MutableSet<String>,
    ): String? {
        if (key in done) return null
        if (!visiting.add(key)) return key
        rules[key]?.prerequisites?.forEach { prerequisite ->
            if (rules.containsKey(prerequisite)) {
                cycleAt(prerequisite, rules, visiting, done)?.let { return it }
            }
        }
        visiting.remove(key)
        done.add(key)
        return null
    }

    private fun bucket(anonymousId: String, key: String): Int =
        (("$anonymousId:$key").hashCode() and Int.MAX_VALUE) % 100
}
