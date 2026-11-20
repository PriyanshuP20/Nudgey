import type { JsonObject, RegistryEntry } from "@/lib/admin/api";

export function isRecord(value: unknown): value is Record<string, unknown> {
  return Boolean(value) && typeof value === "object" && !Array.isArray(value);
}

export function record(value: unknown): Record<string, unknown> {
  return isRecord(value) ? value : {};
}

export function stringArray(value: unknown): string[] {
  return Array.isArray(value) ? value.filter((item): item is string => typeof item === "string") : [];
}

export function localizedText(value: unknown): string | undefined {
  if (typeof value === "string" && value.trim()) return value.trim();
  if (!isRecord(value)) return undefined;
  const preferred = value.en ?? value["en-US"];
  if (typeof preferred === "string" && preferred.trim()) return preferred.trim();
  const first = Object.values(value).find(
    (entry): entry is string => typeof entry === "string" && entry.trim().length > 0,
  );
  return first?.trim();
}

export function readFlags(payload: JsonObject): Record<string, boolean> {
  const flags = record(payload.flags);
  return Object.fromEntries(
    Object.entries(flags).filter((entry): entry is [string, boolean] => typeof entry[1] === "boolean"),
  );
}

export function readRules(payload: JsonObject): Record<string, Record<string, unknown>> {
  return Object.fromEntries(
    Object.entries(record(payload.rules)).filter((entry) => isRecord(entry[1])),
  ) as Record<string, Record<string, unknown>>;
}

export function readValues(payload: JsonObject): Record<string, unknown> {
  return record(payload.values);
}

export function readKillSwitches(payload: JsonObject): string[] {
  const raw = payload.killSwitches;
  const fromConfig = Array.isArray(raw)
    ? stringArray(raw)
    : Object.entries(record(raw))
        .filter(([, enabled]) => enabled === true)
        .map(([key]) => key);
  const fromRules = Object.entries(readRules(payload))
    .filter(([, rule]) => rule.killSwitch === true)
    .map(([key]) => key);
  return [...new Set([...fromConfig, ...fromRules])].sort();
}

export interface UpdateSummary {
  min?: string | number;
  soft?: string | number;
  latest?: string | number;
  latestName?: string;
  force: boolean;
  softEnabled: boolean;
  storeUrl?: string;
  channels: string[];
}

export function readUpdatePolicy(payload: JsonObject): UpdateSummary | null {
  const policy = record(payload.updatePolicy);
  const platform = isRecord(policy.android) ? policy.android : isRecord(policy.ios) ? policy.ios : null;
  if (!platform) return null;
  return {
    min: (platform.minSupportedVersionCode ?? platform.minSupportedVersion) as string | number | undefined,
    soft: (platform.softPromptVersionCode ?? platform.softPromptVersion) as string | number | undefined,
    latest: (platform.latestVersionCode ?? platform.latestVersion) as string | number | undefined,
    latestName: typeof platform.latestVersionName === "string" ? platform.latestVersionName : undefined,
    force: platform.forceUpdateEnabled === true,
    softEnabled: platform.softUpdateEnabled !== false,
    storeUrl: typeof platform.storeUrl === "string" ? platform.storeUrl : undefined,
    channels: stringArray(platform.channels),
  };
}

export interface MaintenanceSummary {
  enabled: boolean;
  message?: string;
  recoveryAt?: string;
  retryAfterSeconds?: number;
}

export function readMaintenance(payload: JsonObject): MaintenanceSummary {
  const maintenance = record(payload.maintenance);
  return {
    enabled: maintenance.enabled === true,
    message: localizedText(maintenance.message),
    recoveryAt:
      typeof maintenance.recoveryAt === "string" ? maintenance.recoveryAt : undefined,
    retryAfterSeconds:
      typeof maintenance.retryAfterSeconds === "number"
        ? maintenance.retryAfterSeconds
        : undefined,
  };
}

export interface FeatureRow {
  key: string;
  kind: "flag" | "value";
  type: string;
  description?: string;
  owner?: string;
  enabled?: boolean;
  value?: unknown;
  rollout?: number;
  killed: boolean;
  rule?: Record<string, unknown>;
}

export function buildFeatureRows(
  payload: JsonObject,
  registry: RegistryEntry[],
): FeatureRow[] {
  const flags = readFlags(payload);
  const values = readValues(payload);
  const rules = readRules(payload);
  const kills = new Set(readKillSwitches(payload));
  const registryByKey = new Map(registry.map((entry) => [entry.key, entry]));
  const keys = new Set<string>([
    ...Object.keys(registryByKey),
    ...Object.keys(flags),
    ...Object.keys(values),
    ...Object.keys(rules),
  ]);

  return [...keys]
    .sort((a, b) => a.localeCompare(b))
    .map((key) => {
      const entry = registryByKey.get(key);
      const rule = rules[key];
      const kind: "flag" | "value" =
        entry?.kind === "value" || (!entry?.kind && key in values && !(key in flags))
          ? "value"
          : "flag";
      const rollout =
        typeof rule?.rolloutPercentage === "number" ? rule.rolloutPercentage : undefined;
      return {
        key,
        kind,
        type: entry?.type ?? (kind === "flag" ? "BOOL" : "—"),
        description: entry?.description ?? undefined,
        owner: entry?.owner ?? undefined,
        enabled:
          typeof rule?.enabled === "boolean"
            ? rule.enabled
            : kind === "flag"
              ? flags[key]
              : undefined,
        value: kind === "value" ? (values[key] ?? rule?.value) : undefined,
        rollout,
        killed: kills.has(key),
        rule,
      };
    });
}

export function formatValue(value: unknown): string {
  if (value === undefined || value === null) return "—";
  if (typeof value === "string") return value;
  if (typeof value === "number" || typeof value === "boolean") return String(value);
  try {
    return JSON.stringify(value);
  } catch {
    return String(value);
  }
}
