"use client";

import { useMemo, useState } from "react";
import { ChevronDown, Search, SlidersHorizontal } from "lucide-react";
import { Badge, Card, CardTitle, EmptyState } from "@/components/admin/admin-ui";
import type { JsonObject, RegistryEntry } from "@/lib/admin/api";
import {
  buildFeatureRows,
  formatValue,
  withFlag,
  withRuleField,
  withValue,
  type FeatureRow,
} from "@/lib/admin/config";
import { cn } from "@/lib/utils";

type Filter = "all" | "flag" | "value" | "killed" | "rollout";

export function AdminFeatures({
  payload,
  registry,
  onChange,
}: {
  payload: JsonObject;
  registry: RegistryEntry[];
  onChange: (payload: JsonObject) => void;
}) {
  const [query, setQuery] = useState("");
  const [filter, setFilter] = useState<Filter>("all");
  const rows = useMemo(() => buildFeatureRows(payload, registry), [payload, registry]);
  const registryByKey = useMemo(
    () => new Map(registry.map((entry) => [entry.key, entry])),
    [registry],
  );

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
              <div className="space-y-2">
                {items.map((row) => (
                  <FeatureEditorRow
                    key={row.key}
                    row={row}
                    entry={registryByKey.get(row.key)}
                    onFlag={(enabled) =>
                      onChange(withFlag(payload, row.key, enabled))
                    }
                    onValue={(value) =>
                      onChange(withValue(payload, row.key, value))
                    }
                    onRule={(field, value) =>
                      onChange(withRuleField(payload, row.key, field, value))
                    }
                  />
                ))}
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

function FeatureEditorRow({
  row,
  entry,
  onFlag,
  onValue,
  onRule,
}: {
  row: FeatureRow;
  entry?: RegistryEntry;
  onFlag: (enabled: boolean) => void;
  onValue: (value: unknown) => void;
  onRule: (field: string, value: unknown) => void;
}) {
  const rule = row.rule ?? {};
  const effectiveEnabled = row.enabled ?? false;

  return (
    <div
      className={cn(
        "rounded-xl border bg-black/10 px-3 py-3",
        row.killed ? "border-red-400/25" : "border-white/[0.07]",
      )}
    >
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div className="min-w-0 flex-1">
          <div className="flex flex-wrap items-center gap-2">
            <code className="text-sm font-medium text-cream">{row.key}</code>
            <Badge tone="muted">{row.type}</Badge>
            {row.killed ? <Badge tone="danger">killed</Badge> : null}
            {row.rollout ? <Badge tone="warn">rollout {row.rollout}%</Badge> : null}
            {row.kind === "flag" ? (
              <Badge tone={effectiveEnabled ? "lime" : "muted"}>
                {effectiveEnabled ? "on" : "off"}
              </Badge>
            ) : null}
          </div>
          {row.description ? (
            <p className="mt-0.5 text-xs text-sage">{row.description}</p>
          ) : null}
        </div>

        <div className="flex flex-wrap items-center gap-3">
          {row.kind === "flag" ? (
            <button
              type="button"
              role="switch"
              aria-checked={effectiveEnabled}
              onClick={() => onFlag(!effectiveEnabled)}
              className={cn(
                "relative h-7 w-12 rounded-full border transition",
                effectiveEnabled
                  ? "border-lime/40 bg-lime/30"
                  : "border-white/15 bg-white/[0.06]",
              )}
            >
              <span
                className={cn(
                  "absolute top-1/2 h-5 w-5 -translate-y-1/2 rounded-full transition-all",
                  effectiveEnabled ? "left-6 bg-lime" : "left-1 bg-white/50",
                )}
              />
              <span className="sr-only">Toggle {row.key}</span>
            </button>
          ) : (
            <ValueEditor
              type={entry?.type ?? "STRING"}
              constraints={entry?.constraints ?? {}}
              value={row.value}
              onChange={onValue}
            />
          )}
        </div>
      </div>

      <details className="group mt-3">
        <summary className="flex cursor-pointer list-none items-center gap-1.5 text-[0.7rem] font-medium text-sage transition hover:text-cream">
          <ChevronDown className="h-3.5 w-3.5 transition group-open:rotate-180" />
          Targeting rule
          {Object.keys(rule).length ? (
            <span className="text-sage-dim">({Object.keys(rule).length} fields)</span>
          ) : null}
        </summary>
        <div className="mt-3 grid gap-3 sm:grid-cols-2 xl:grid-cols-4">
          <label className="text-[0.68rem] text-sage">
            Enabled
            <select
              value={rule.enabled === true ? "true" : rule.enabled === false ? "false" : ""}
              onChange={(event) =>
                onRule(
                  "enabled",
                  event.target.value === "" ? undefined : event.target.value === "true",
                )
              }
              className="mt-1 h-9 w-full rounded-lg border border-white/10 bg-black/25 px-2 text-xs text-cream outline-none focus:border-lime/50"
            >
              <option value="">default</option>
              <option value="true">on</option>
              <option value="false">off</option>
            </select>
          </label>
          <label className="text-[0.68rem] text-sage">
            Rollout %
            <input
              type="number"
              min={0}
              max={100}
              value={typeof rule.rolloutPercentage === "number" ? rule.rolloutPercentage : ""}
              onChange={(event) =>
                onRule(
                  "rolloutPercentage",
                  event.target.value === "" ? undefined : Number(event.target.value),
                )
              }
              className="mt-1 h-9 w-full rounded-lg border border-white/10 bg-black/25 px-2 text-xs text-cream outline-none focus:border-lime/50"
            />
          </label>
          <label className="text-[0.68rem] text-sage">
            Min version code
            <input
              type="number"
              value={typeof rule.minVersionCode === "number" ? rule.minVersionCode : ""}
              onChange={(event) =>
                onRule(
                  "minVersionCode",
                  event.target.value === "" ? undefined : Number(event.target.value),
                )
              }
              className="mt-1 h-9 w-full rounded-lg border border-white/10 bg-black/25 px-2 text-xs text-cream outline-none focus:border-lime/50"
            />
          </label>
          <label className="text-[0.68rem] text-sage">
            Max version code
            <input
              type="number"
              value={typeof rule.maxVersionCode === "number" ? rule.maxVersionCode : ""}
              onChange={(event) =>
                onRule(
                  "maxVersionCode",
                  event.target.value === "" ? undefined : Number(event.target.value),
                )
              }
              className="mt-1 h-9 w-full rounded-lg border border-white/10 bg-black/25 px-2 text-xs text-cream outline-none focus:border-lime/50"
            />
          </label>
          <ListField
            label="Platforms"
            value={rule.platforms}
            placeholder="android, ios"
            onChange={(items) => onRule("platforms", items)}
          />
          <ListField
            label="Channels"
            value={rule.channels}
            placeholder="play, internal"
            onChange={(items) => onRule("channels", items)}
          />
          <ListField
            label="Allowlist"
            value={rule.allowlist}
            placeholder="anonymous ids or uid:hash"
            onChange={(items) => onRule("allowlist", items)}
          />
          <ListField
            label="Prerequisites"
            value={rule.prerequisites}
            placeholder="feature.other"
            onChange={(items) => onRule("prerequisites", items)}
          />
          <label className="flex items-center gap-2 text-[0.68rem] text-sage sm:col-span-2">
            <input
              type="checkbox"
              checked={rule.killSwitch === true}
              onChange={(event) =>
                onRule("killSwitch", event.target.checked ? true : undefined)
              }
              className="h-4 w-4 accent-lime"
            />
            Kill switch (cannot be bypassed by local overrides)
          </label>
        </div>
      </details>
    </div>
  );
}

function ListField({
  label,
  value,
  placeholder,
  onChange,
}: {
  label: string;
  value: unknown;
  placeholder: string;
  onChange: (items: string[]) => void;
}) {
  const text = Array.isArray(value) ? value.filter((item) => typeof item === "string").join(", ") : "";
  return (
    <label className="text-[0.68rem] text-sage">
      {label}
      <input
        value={text}
        placeholder={placeholder}
        onChange={(event) =>
          onChange(
            event.target.value
              .split(",")
              .map((item) => item.trim())
              .filter(Boolean),
          )
        }
        className="mt-1 h-9 w-full rounded-lg border border-white/10 bg-black/25 px-2 text-xs text-cream outline-none placeholder:text-sage-dim focus:border-lime/50"
      />
    </label>
  );
}

function ValueEditor({
  type,
  constraints,
  value,
  onChange,
}: {
  type: string;
  constraints: JsonObject;
  value: unknown;
  onChange: (value: unknown) => void;
}) {
  if (type === "BOOL") {
    return (
      <label className="flex items-center gap-2 text-xs text-sage">
        <input
          type="checkbox"
          checked={value === true}
          onChange={(event) => onChange(event.target.checked)}
          className="h-4 w-4 accent-lime"
        />
        {value === true ? "true" : "false"}
      </label>
    );
  }

  if (type === "ENUM") {
    const allowed = Array.isArray(constraints.allowed)
      ? constraints.allowed.filter((item): item is string => typeof item === "string")
      : [];
    return (
      <select
        value={typeof value === "string" ? value : ""}
        onChange={(event) => onChange(event.target.value)}
        className="h-9 min-w-[140px] rounded-lg border border-white/10 bg-black/25 px-2 text-xs text-cream outline-none focus:border-lime/50"
      >
        <option value="">—</option>
        {allowed.map((option) => (
          <option key={option} value={option}>
            {option}
          </option>
        ))}
      </select>
    );
  }

  if (type === "STRING_LIST") {
    const text = Array.isArray(value) ? value.join(", ") : "";
    return (
      <input
        value={text}
        onChange={(event) =>
          onChange(
            event.target.value
              .split(",")
              .map((item) => item.trim())
              .filter(Boolean),
          )
        }
        className="h-9 min-w-[180px] rounded-lg border border-white/10 bg-black/25 px-2 text-xs text-cream outline-none focus:border-lime/50"
      />
    );
  }

  if (type === "JSON") {
    return <JsonEditor value={value} onChange={onChange} />;
  }

  const numeric = type === "INT" || type === "LONG" || type === "DOUBLE";
  const min = typeof constraints.min === "number" ? constraints.min : undefined;
  const max = typeof constraints.max === "number" ? constraints.max : undefined;
  return (
    <input
      type={numeric ? "number" : "text"}
      min={min}
      max={max}
      step={type === "DOUBLE" ? "any" : 1}
      value={typeof value === "string" || typeof value === "number" ? value : ""}
      onChange={(event) => {
        if (event.target.value === "") {
          onChange(undefined);
          return;
        }
        onChange(numeric ? Number(event.target.value) : event.target.value);
      }}
      className="h-9 min-w-[140px] rounded-lg border border-white/10 bg-black/25 px-2 text-xs text-cream outline-none focus:border-lime/50"
    />
  );
}

function JsonEditor({
  value,
  onChange,
}: {
  value: unknown;
  onChange: (value: unknown) => void;
}) {
  const initial = formatValue(value) === "—" ? "" : JSON.stringify(value, null, 2);
  const [text, setText] = useState(initial);
  const [invalid, setInvalid] = useState(false);
  return (
    <div className="min-w-[220px]">
      <textarea
        value={text}
        rows={2}
        onChange={(event) => {
          const next = event.target.value;
          setText(next);
          try {
            onChange(next.trim() ? JSON.parse(next) : undefined);
            setInvalid(false);
          } catch {
            setInvalid(true);
          }
        }}
        className={cn(
          "w-full rounded-lg border bg-black/25 px-2 py-1.5 font-mono text-xs text-cream outline-none",
          invalid ? "border-red-400/50" : "border-white/10 focus:border-lime/50",
        )}
      />
      {invalid ? <p className="mt-1 text-[0.66rem] text-red-300">Invalid JSON</p> : null}
    </div>
  );
}
