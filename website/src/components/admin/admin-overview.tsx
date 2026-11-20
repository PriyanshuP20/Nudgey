import {
  Activity,
  BadgeCheck,
  Clock3,
  FilePenLine,
  Gauge,
  Layers3,
  ShieldAlert,
  ToggleLeft,
  Wrench,
} from "lucide-react";
import {
  Badge,
  Card,
  CardTitle,
  EmptyState,
  Stat,
} from "@/components/admin/admin-ui";
import {
  formatDateTime,
  formatRelative,
  type AdminConfig,
  type AdminRole,
  type ConfigDraft,
  type ConfigVersionSummary,
  type RegistryEntry,
} from "@/lib/admin/api";
import {
  buildFeatureRows,
  formatValue,
  readFlags,
  readKillSwitches,
  readMaintenance,
  readRules,
  readUpdatePolicy,
} from "@/lib/admin/config";

export function AdminOverview({
  config,
  history,
  registry,
  roles,
  draft,
}: {
  config: AdminConfig;
  history: ConfigVersionSummary[];
  registry: RegistryEntry[];
  roles: AdminRole[];
  draft: ConfigDraft | null;
}) {
  const flags = readFlags(config.payload);
  const values = Object.entries(
    (config.payload.values as Record<string, unknown> | undefined) ?? {},
  );
  const rules = readRules(config.payload);
  const kills = readKillSwitches(config.payload);
  const update = readUpdatePolicy(config.payload);
  const maintenance = readMaintenance(config.payload);
  const features = buildFeatureRows(config.payload, registry);
  const enabledFlags = Object.values(flags).filter(Boolean).length;
  const totalFlags = Object.values(flags).length;
  const activeRoles = roles.filter((role) => !role.revokedAtEpochMillis && role.role === "admin");
  const rolloutRules = Object.values(rules).filter(
    (rule) => typeof rule.rolloutPercentage === "number" && rule.rolloutPercentage > 0,
  ).length;

  return (
    <div className="space-y-5">
      <div className="grid gap-3 sm:grid-cols-2 xl:grid-cols-4">
        <Stat
          label="Published revision"
          value={`r${config.revision}`}
          hint={`${config.state} · ${config.env}`}
          tone="lime"
        />
        <Stat
          label="Availability flags"
          value={`${enabledFlags}/${totalFlags}`}
          hint="enabled in the published payload"
        />
        <Stat
          label="Typed values"
          value={values.length}
          hint={`${features.length} registered keys`}
        />
        <Stat
          label="Kill switches"
          value={kills.length}
          hint={kills.length ? kills.join(", ") : "none active"}
          tone={kills.length ? "danger" : "default"}
        />
      </div>

      {draft ? (
        <Card className="border-lime/25 bg-lime/[0.06]">
          <div className="flex flex-wrap items-start justify-between gap-4">
            <div>
              <p className="flex items-center gap-2 font-display text-sm font-semibold text-lime">
                <FilePenLine className="h-4 w-4" aria-hidden="true" />
                Draft waiting on revision r{draft.baseRevision}
              </p>
              <p className="mt-1 text-sm text-cream/80">
                Last edited by {draft.updatedBy || "unknown"} · {formatRelative(draft.updatedAtEpochMillis)}
              </p>
            </div>
            <Badge tone="lime">not published</Badge>
          </div>
        </Card>
      ) : null}

      <div className="grid gap-5 xl:grid-cols-2">
        <Card>
          <CardTitle
            action={
              <Badge tone={update?.force ? "danger" : update ? "neutral" : "muted"}>
                {update?.force ? "force + soft" : update ? "release policy" : "not set"}
              </Badge>
            }
          >
            <span className="flex items-center gap-2">
              <Gauge className="h-4 w-4 text-lime" aria-hidden="true" />
              App update policy
            </span>
          </CardTitle>
          {update ? (
            <div className="space-y-3 text-sm">
              <div className="grid grid-cols-3 gap-3">
                <PolicyValue label="Minimum" value={update.min} />
                <PolicyValue label="Soft prompt" value={update.soft} />
                <PolicyValue label="Latest" value={update.latest ?? update.latestName} />
              </div>
              <div className="flex flex-wrap gap-2">
                <Badge tone={update.force ? "danger" : "muted"}>
                  force {update.force ? "on" : "off"}
                </Badge>
                <Badge tone={update.softEnabled ? "neutral" : "muted"}>
                  soft {update.softEnabled ? "on" : "off"}
                </Badge>
                {update.channels.map((channel) => (
                  <Badge key={channel} tone="muted">
                    {channel}
                  </Badge>
                ))}
              </div>
              {update.storeUrl ? (
                <a
                  href={update.storeUrl}
                  target="_blank"
                  rel="noreferrer"
                  className="block truncate text-xs text-lime/90 underline-offset-4 hover:underline"
                >
                  {update.storeUrl}
                </a>
              ) : null}
            </div>
          ) : (
            <EmptyState>No update policy is present in the published payload.</EmptyState>
          )}
        </Card>

        <Card>
          <CardTitle
            action={
              <Badge tone={maintenance.enabled ? "warn" : "neutral"}>
                {maintenance.enabled ? "active" : "off"}
              </Badge>
            }
          >
            <span className="flex items-center gap-2">
              <Wrench className="h-4 w-4 text-lime" aria-hidden="true" />
              Maintenance
            </span>
          </CardTitle>
          {maintenance.enabled ? (
            <div className="space-y-2 text-sm text-cream/85">
              <p>{maintenance.message ?? "Maintenance is enabled without a message."}</p>
              {maintenance.recoveryAtEpochMillis ? (
                <p className="flex items-center gap-2 text-xs text-sage">
                  <Clock3 className="h-3.5 w-3.5" aria-hidden="true" />
                  Recovery: {formatDateTime(maintenance.recoveryAtEpochMillis)}
                </p>
              ) : null}
              {maintenance.retryAfterSeconds ? (
                <p className="text-xs text-sage">
                  Retry after {maintenance.retryAfterSeconds}s
                </p>
              ) : null}
            </div>
          ) : (
            <EmptyState>Maintenance mode is off. Protected routes are serving normally.</EmptyState>
          )}
        </Card>
      </div>

      <div className="grid gap-5 xl:grid-cols-[1.2fr_0.8fr]">
        <Card>
          <CardTitle
            action={<Badge tone="muted">{rolloutRules} rollouts</Badge>}
          >
            <span className="flex items-center gap-2">
              <Activity className="h-4 w-4 text-lime" aria-hidden="true" />
              Recent publishes
            </span>
          </CardTitle>
          {history.length ? (
            <ol className="space-y-3">
              {history.slice(0, 5).map((version) => (
                <li
                  key={`${version.revision}-${version.state}`}
                  className="flex items-start justify-between gap-4 border-b border-white/[0.06] pb-3 last:border-0 last:pb-0"
                >
                  <div className="min-w-0">
                    <p className="flex items-center gap-2 font-medium text-cream">
                      r{version.revision}
                      <Badge tone={version.state === "published" ? "lime" : "muted"}>
                        {version.state}
                      </Badge>
                    </p>
                    <p className="truncate text-xs text-sage">
                      {version.notes || "No release notes"}
                    </p>
                  </div>
                  <div className="shrink-0 text-right text-xs text-sage-dim">
                    <p>{version.authorUid || "unknown"}</p>
                    <p>{formatRelative(version.publishedAtEpochMillis ?? version.createdAtEpochMillis)}</p>
                  </div>
                </li>
              ))}
            </ol>
          ) : (
            <EmptyState>No config versions yet.</EmptyState>
          )}
        </Card>

        <Card>
          <CardTitle
            action={<Badge tone="muted">{activeRoles.length} active</Badge>}
          >
            <span className="flex items-center gap-2">
              <BadgeCheck className="h-4 w-4 text-lime" aria-hidden="true" />
              Access
            </span>
          </CardTitle>
          <div className="space-y-3 text-sm">
            <div className="flex items-center justify-between gap-3">
              <span className="text-sage">Published</span>
              <span className="text-cream">
                {formatDateTime(config.publishedAtEpochMillis)}
              </span>
            </div>
            <div className="flex items-center justify-between gap-3">
              <span className="text-sage">Author</span>
              <span className="truncate text-cream">{config.authorUid || "—"}</span>
            </div>
            <div className="flex items-center justify-between gap-3">
              <span className="text-sage">Managed admins</span>
              <span className="text-cream">{activeRoles.length}</span>
            </div>
            <div className="flex items-center justify-between gap-3">
              <span className="text-sage">Registry keys</span>
              <span className="text-cream">{registry.length}</span>
            </div>
            {kills.length ? (
              <div className="rounded-xl border border-red-400/25 bg-red-400/[0.06] p-3 text-xs text-red-200">
                <p className="flex items-center gap-2 font-medium">
                  <ShieldAlert className="h-3.5 w-3.5" aria-hidden="true" />
                  Kill switches override every local override
                </p>
                <p className="mt-1 text-red-200/80">{kills.join(", ")}</p>
              </div>
            ) : null}
          </div>
        </Card>
      </div>

      <Card>
        <CardTitle
          action={<Badge tone="muted">{features.length} keys</Badge>}
        >
          <span className="flex items-center gap-2">
            <Layers3 className="h-4 w-4 text-lime" aria-hidden="true" />
            Payload snapshot
          </span>
        </CardTitle>
        <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
          {[
            { label: "rules", value: Object.keys(rules).length },
            { label: "values", value: values.length },
            { label: "killSwitches", value: kills.length },
            { label: "updatePolicy", value: update ? 1 : 0 },
            { label: "maintenance", value: maintenance.enabled ? 1 : 0 },
            { label: "schemaVersion", value: formatValue(config.payload.schemaVersion ?? 1) },
          ].map((item) => (
            <div
              key={item.label}
              className="flex items-center justify-between rounded-xl border border-white/[0.07] bg-black/15 px-3 py-2.5 text-sm"
            >
              <span className="flex items-center gap-2 text-sage">
                <ToggleLeft className="h-3.5 w-3.5" aria-hidden="true" />
                {item.label}
              </span>
              <span className="font-medium text-cream">{item.value}</span>
            </div>
          ))}
        </div>
      </Card>
    </div>
  );
}

function PolicyValue({ label, value }: { label: string; value?: string | number }) {
  return (
    <div className="rounded-xl border border-white/[0.07] bg-black/15 px-3 py-2.5">
      <p className="text-[0.62rem] uppercase tracking-[0.14em] text-sage-dim">{label}</p>
      <p className="mt-1 truncate font-display text-base font-semibold text-cream">
        {value ?? "—"}
      </p>
    </div>
  );
}
