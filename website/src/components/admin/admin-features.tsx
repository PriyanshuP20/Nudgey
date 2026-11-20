"use client";

import { useMemo, useState } from "react";
import { Search, SlidersHorizontal } from "lucide-react";
import { Badge, Card, CardTitle, EmptyState } from "@/components/admin/admin-ui";
import type { AdminConfig, RegistryEntry } from "@/lib/admin/api";
import { buildFeatureRows, formatValue, type FeatureRow } from "@/lib/admin/config";
import { cn } from "@/lib/utils";

type Filter = "all" | "flag" | "value" | "killed" | "rollout";

export function AdminFeatures({
  config,
  registry,
}: {
  config: AdminConfig;
  registry: RegistryEntry[];
}) {
  const [query, setQuery] = useState("");
  const [filter, setFilter] = useState<Filter>("all");
  const rows = useMemo(() => buildFeatureRows(config.payload, registry), [config, registry]);

  const filtered = useMemo(() => {
    const text = query.trim().toLowerCase();
    return rows.filter((row) => {
      if (filter === "flag" && row.kind !== "flag") return false;
      if (filter === "value" && row.kind !== "value") return false;
      if (filter === "killed" && !row.killed) return false;
      if (filter === "rollout" && !(row.rollout && row.rollout > 0)) return false;
      if (!text) return true;
      return [row.key, row.description, row.owner, row.type]
        .filter(Boolean)
        .some((value) => String(value).toLowerCase().includes(text));
    });
  }, [rows, query, filter]);

  const groups = useMemo(() => {
    const map = new Map<string, FeatureRow[]>();
    for (const row of filtered) {
      const category = row.key.split(".")[0] || "other";
      const bucket = map.get(category) ?? [];
      bucket.push(row);
      map.set(category, bucket);
    }
    return [...map.entries()].sort(([a], [b]) => a.localeCompare(b));
  }, [filtered]);

  return (
    <Card>
      <CardTitle
        action={
          <Badge tone="muted">
            {filtered.length} of {rows.length}
          </Badge>
        }
      >
        <span className="flex items-center gap-2">
          <SlidersHorizontal className="h-4 w-4 text-lime" aria-hidden="true" />
          Features &amp; typed values
        </span>
      </CardTitle>

      <div className="mb-4 flex flex-col gap-3 lg:flex-row lg:items-center lg:justify-between">
        <label className="relative block w-full lg:max-w-sm">
          <Search
            className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-sage-dim"
            aria-hidden="true"
          />
          <input
            value={query}
            onChange={(event) => setQuery(event.target.value)}
            placeholder="Search keys, owners, types…"
            className="h-10 w-full rounded-xl border border-white/12 bg-black/20 pl-9 pr-3 text-sm text-cream outline-none transition placeholder:text-sage-dim focus:border-lime/50"
          />
        </label>
        <div className="flex flex-wrap gap-1.5">
          {(
            [
              ["all", "All"],
              ["flag", "Flags"],
              ["value", "Values"],
              ["rollout", "Rollouts"],
              ["killed", "Kill switches"],
            ] as const
          ).map(([value, label]) => (
            <button
              key={value}
              type="button"
              onClick={() => setFilter(value)}
              className={cn(
                "rounded-lg border px-3 py-1.5 text-xs font-medium transition",
                filter === value
                  ? "border-lime/40 bg-lime/10 text-lime"
                  : "border-white/10 text-sage hover:border-white/20 hover:text-cream",
              )}
            >
              {label}
            </button>
          ))}
        </div>
      </div>

      {groups.length ? (
        <div className="space-y-6">
          {groups.map(([category, items]) => (
            <div key={category}>
              <p className="mb-2 text-[0.66rem] font-semibold uppercase tracking-[0.18em] text-sage-dim">
                {category}
              </p>
              <div className="overflow-x-auto rounded-xl border border-white/[0.07]">
                <table className="w-full min-w-[720px] border-collapse text-left text-sm">
                  <thead className="bg-white/[0.03] text-[0.66rem] uppercase tracking-[0.14em] text-sage-dim">
                    <tr>
                      <th className="px-3 py-2.5 font-medium">Key</th>
                      <th className="px-3 py-2.5 font-medium">Type</th>
                      <th className="px-3 py-2.5 font-medium">State</th>
                      <th className="px-3 py-2.5 font-medium">Effective value</th>
                      <th className="px-3 py-2.5 font-medium">Owner</th>
                    </tr>
                  </thead>
                  <tbody>
                    {items.map((row) => (
                      <tr key={row.key} className="border-t border-white/[0.06] align-top">
                        <td className="max-w-[280px] px-3 py-3">
                          <p className="truncate font-medium text-cream">{row.key}</p>
                          {row.description ? (
                            <p className="mt-0.5 line-clamp-2 text-xs text-sage">
                              {row.description}
                            </p>
                          ) : null}
                          {row.rule ? <RuleSummary rule={row.rule} /> : null}
                        </td>
                        <td className="px-3 py-3">
                          <Badge tone="muted">{row.type}</Badge>
                        </td>
                        <td className="px-3 py-3">
                          <StateBadges row={row} />
                        </td>
                        <td className="max-w-[260px] px-3 py-3">
                          <code className="block truncate rounded bg-black/20 px-2 py-1 text-xs text-cream/85">
                            {row.kind === "flag"
                              ? row.enabled === undefined
                                ? "default"
                                : String(row.enabled)
                              : formatValue(row.value)}
                          </code>
                        </td>
                        <td className="px-3 py-3 text-xs text-sage">{row.owner || "—"}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          ))}
        </div>
      ) : (
        <EmptyState>No keys match the current search.</EmptyState>
      )}
    </Card>
  );
}

function StateBadges({ row }: { row: FeatureRow }) {
  return (
    <div className="flex flex-wrap gap-1.5">
      {row.killed ? (
        <Badge tone="danger">killed</Badge>
      ) : row.kind === "flag" ? (
        <Badge tone={row.enabled ? "lime" : "muted"}>
          {row.enabled === undefined ? "default" : row.enabled ? "on" : "off"}
        </Badge>
      ) : (
        <Badge tone="neutral">value</Badge>
      )}
      {row.rollout ? <Badge tone="warn">rollout {row.rollout}%</Badge> : null}
    </div>
  );
}

function RuleSummary({ rule }: { rule: Record<string, unknown> }) {
  const parts: string[] = [];
  if (typeof rule.minVersionCode === "number") parts.push(`min v${rule.minVersionCode}`);
  if (typeof rule.maxVersionCode === "number") parts.push(`max v${rule.maxVersionCode}`);
  const platforms = Array.isArray(rule.platforms) ? rule.platforms.filter((item) => typeof item === "string") : [];
  if (platforms.length) parts.push(platforms.join("/"));
  const channels = Array.isArray(rule.channels) ? rule.channels.filter((item) => typeof item === "string") : [];
  if (channels.length) parts.push(channels.join("/"));
  const allowlist = Array.isArray(rule.allowlist) ? rule.allowlist.length : 0;
  if (allowlist) parts.push(`${allowlist} allowlisted`);
  const prerequisites = Array.isArray(rule.prerequisites) ? rule.prerequisites.length : 0;
  if (prerequisites) parts.push(`${prerequisites} prereq`);
  if (!parts.length) return null;
  return <p className="mt-1 text-[0.68rem] text-sage-dim">{parts.join(" · ")}</p>;
}
