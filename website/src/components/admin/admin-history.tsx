"use client";

import { useState } from "react";
import { ChevronDown, GitCompareArrows, History as HistoryIcon, RotateCcw, ScrollText } from "lucide-react";
import { Badge, Card, CardTitle, EmptyState, Spinner } from "@/components/admin/admin-ui";
import {
  formatDateTime,
  formatRelative,
  type AuditEntry,
  type ConfigDiffEntry,
  type ConfigVersionSummary,
} from "@/lib/admin/api";
import { formatValue } from "@/lib/admin/config";
import { cn } from "@/lib/utils";

type Tab = "revisions" | "audit";

export function AdminHistory({
  history,
  audit,
  currentRevision,
  onRollback,
  onDiff,
}: {
  history: ConfigVersionSummary[];
  audit: AuditEntry[];
  currentRevision: number;
  onRollback: (revision: number) => void;
  onDiff: (revision: number) => Promise<ConfigDiffEntry[]>;
}) {
  const [tab, setTab] = useState<Tab>("revisions");
  const [diffFor, setDiffFor] = useState<number | null>(null);
  const [diff, setDiff] = useState<ConfigDiffEntry[] | null>(null);
  const [diffBusy, setDiffBusy] = useState(false);
  const [diffError, setDiffError] = useState<string | null>(null);

  async function toggleDiff(revision: number) {
    if (diffFor === revision) {
      setDiffFor(null);
      setDiff(null);
      return;
    }
    setDiffFor(revision);
    setDiff(null);
    setDiffBusy(true);
    setDiffError(null);
    try {
      setDiff(await onDiff(revision));
    } catch (caught) {
      setDiffError(caught instanceof Error ? caught.message : "Could not load the diff.");
    } finally {
      setDiffBusy(false);
    }
  }

  return (
    <Card>
      <CardTitle
        action={
          <div className="flex gap-1.5">
            {(
              [
                ["revisions", "Revisions"],
                ["audit", "Audit log"],
              ] as const
            ).map(([value, label]) => (
              <button
                key={value}
                type="button"
                onClick={() => setTab(value)}
                className={cn(
                  "rounded-lg border px-3 py-1.5 text-xs font-medium transition",
                  tab === value
                    ? "border-lime/40 bg-lime/10 text-lime"
                    : "border-white/10 text-sage hover:border-white/20 hover:text-cream",
                )}
              >
                {label}
              </button>
            ))}
          </div>
        }
      >
        <span className="flex items-center gap-2">
          {tab === "revisions" ? (
            <HistoryIcon className="h-4 w-4 text-lime" aria-hidden="true" />
          ) : (
            <ScrollText className="h-4 w-4 text-lime" aria-hidden="true" />
          )}
          {tab === "revisions" ? "Config revisions" : "Audit trail"}
        </span>
      </CardTitle>

      {tab === "revisions" ? (
        history.length ? (
          <>
            <div className="overflow-x-auto rounded-xl border border-white/[0.07]">
            <table className="w-full min-w-[640px] border-collapse text-left text-sm">
              <thead className="bg-white/[0.03] text-[0.66rem] uppercase tracking-[0.14em] text-sage-dim">
                <tr>
                  <th className="px-3 py-2.5 font-medium">Revision</th>
                  <th className="px-3 py-2.5 font-medium">State</th>
                  <th className="px-3 py-2.5 font-medium">Notes</th>
                  <th className="px-3 py-2.5 font-medium">Author</th>
                  <th className="px-3 py-2.5 font-medium">Published</th>
                  <th className="px-3 py-2.5 font-medium" />
                </tr>
              </thead>
              <tbody>
                {history.map((version) => (
                  <tr key={`${version.revision}-${version.createdAtEpochMillis}`} className="border-t border-white/[0.06]">
                    <td className="px-3 py-3 font-display font-semibold text-cream">
                      r{version.revision}
                    </td>
                    <td className="px-3 py-3">
                      <Badge
                        tone={
                          version.state === "published"
                            ? "lime"
                            : version.state === "draft"
                              ? "warn"
                              : "muted"
                        }
                      >
                        {version.state}
                      </Badge>
                    </td>
                    <td className="max-w-[320px] px-3 py-3 text-cream/85">
                      {version.notes || "—"}
                    </td>
                    <td className="px-3 py-3 text-xs text-sage">{version.authorUid || "—"}</td>
                    <td className="px-3 py-3 text-xs text-sage">
                      {formatDateTime(version.publishedAtEpochMillis ?? version.createdAtEpochMillis)}
                    </td>
                    <td className="px-3 py-3 text-right">
                      {version.revision !== currentRevision ? (
                        <div className="flex items-center justify-end gap-1.5">
                          <button
                            type="button"
                            onClick={() => void toggleDiff(version.revision)}
                            className={cn(
                              "inline-flex items-center gap-1.5 rounded-lg border px-2.5 py-1.5 text-xs font-medium transition",
                              diffFor === version.revision
                                ? "border-lime/40 text-lime"
                                : "border-white/10 text-sage hover:border-white/25 hover:text-cream",
                            )}
                          >
                            <GitCompareArrows className="h-3.5 w-3.5" aria-hidden="true" />
                            Diff
                          </button>
                          <button
                            type="button"
                            onClick={() => onRollback(version.revision)}
                            className="inline-flex items-center gap-1.5 rounded-lg border border-white/10 px-2.5 py-1.5 text-xs font-medium text-sage transition hover:border-lime/40 hover:text-lime"
                          >
                            <RotateCcw className="h-3.5 w-3.5" aria-hidden="true" />
                            Roll back
                          </button>
                        </div>
                      ) : (
                        <Badge tone="lime">live</Badge>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
            {diffFor !== null ? (
              <DiffPanel
                revision={diffFor}
                diff={diff}
                busy={diffBusy}
                error={diffError}
              />
            ) : null}
          </>
        ) : (
          <EmptyState>No config versions yet.</EmptyState>
        )
      ) : audit.length ? (
        <ul className="space-y-2">
          {audit.map((entry) => (
            <li
              key={entry.id}
              className="rounded-xl border border-white/[0.07] bg-black/10 px-3 py-2.5"
            >
              <details className="group">
                <summary className="flex cursor-pointer list-none flex-wrap items-center justify-between gap-2">
                  <span className="flex min-w-0 flex-wrap items-center gap-2 text-sm">
                    <Badge tone="neutral">{entry.action}</Badge>
                    <span className="truncate text-cream/85">
                      {entry.entity}
                      {entry.entityId ? ` · ${entry.entityId}` : ""}
                    </span>
                  </span>
                  <span className="flex items-center gap-2 text-xs text-sage-dim">
                    {entry.actorUid}
                    <span>·</span>
                    {formatRelative(entry.createdAtEpochMillis)}
                    <ChevronDown className="h-3.5 w-3.5 transition group-open:rotate-180" />
                  </span>
                </summary>
                <div className="mt-3 grid gap-2 lg:grid-cols-2">
                  <JsonBlock label="Before" value={entry.before} />
                  <JsonBlock label="After" value={entry.after} />
                </div>
              </details>
            </li>
          ))}
        </ul>
      ) : (
        <EmptyState>No audit entries yet.</EmptyState>
      )}
    </Card>
  );
}

function DiffPanel({
  revision,
  diff,
  busy,
  error,
}: {
  revision: number;
  diff: ConfigDiffEntry[] | null;
  busy: boolean;
  error: string | null;
}) {
  return (
    <div className="mt-3 rounded-xl border border-white/[0.07] bg-black/15 p-3">
      <p className="flex items-center gap-2 text-xs font-medium text-cream/85">
        <GitCompareArrows className="h-3.5 w-3.5 text-lime" aria-hidden="true" />
        Changes from r{revision} to live
        {busy ? <Spinner /> : null}
      </p>
      {error ? <p className="mt-2 text-xs text-red-300">{error}</p> : null}
      {diff ? (
        diff.length ? (
          <ul className="mt-2 max-h-64 space-y-1.5 overflow-auto pr-1">
            {diff.slice(0, 100).map((entry) => (
              <li
                key={`${entry.path}-${entry.kind}`}
                className="rounded-lg border border-white/[0.06] bg-black/20 px-2.5 py-2 text-xs"
              >
                <div className="flex flex-wrap items-center gap-2">
                  <Badge
                    tone={
                      entry.kind === "added"
                        ? "lime"
                        : entry.kind === "removed"
                          ? "danger"
                          : "warn"
                    }
                  >
                    {entry.kind}
                  </Badge>
                  <code className="text-cream/85">{entry.path}</code>
                </div>
                <p className="mt-1 truncate text-sage-dim">
                  {formatValue(entry.before)} → {formatValue(entry.after)}
                </p>
              </li>
            ))}
          </ul>
        ) : (
          <p className="mt-2 text-xs text-sage">No differences.</p>
        )
      ) : null}
    </div>
  );
}

function JsonBlock({ label, value }: { label: string; value: unknown }) {
  return (
    <div>
      <p className="mb-1 text-[0.62rem] uppercase tracking-[0.14em] text-sage-dim">{label}</p>
      <pre className="max-h-56 overflow-auto rounded-lg border border-white/[0.06] bg-black/25 p-3 text-[0.7rem] leading-relaxed text-cream/75">
        {value === null || value === undefined ? "—" : JSON.stringify(value, null, 2)}
      </pre>
    </div>
  );
}
