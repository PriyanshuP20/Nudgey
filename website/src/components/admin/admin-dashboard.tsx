"use client";

import { useCallback, useEffect, useState } from "react";
import {
  Eye,
  History as HistoryIcon,
  LayoutDashboard,
  LogOut,
  RefreshCw,
  Rocket,
  Save,
  ShieldCheck,
  SlidersHorizontal,
  Trash2,
  X,
} from "lucide-react";
import { AdminFeatures } from "@/components/admin/admin-features";
import { AdminHistory } from "@/components/admin/admin-history";
import { AdminLogin } from "@/components/admin/admin-login";
import { AdminOverview } from "@/components/admin/admin-overview";
import { AdminRelease } from "@/components/admin/admin-release";
import { Badge, ErrorBanner, Skeleton, Spinner } from "@/components/admin/admin-ui";
import { useAdminSession } from "@/components/admin/use-admin-session";
import {
  adminApi,
  AdminApiError,
  type AdminConfig,
  type AdminRole,
  type AuditEntry,
  type ConfigDraft,
  type ConfigPreview,
  type ConfigVersionSummary,
  type JsonObject,
  type RegistryEntry,
} from "@/lib/admin/api";
import {
  clonePayload,
  diffPayloads,
  formatValue,
  payloadFingerprint,
} from "@/lib/admin/config";
import { cn } from "@/lib/utils";

type View = "overview" | "features" | "release" | "history";

interface AdminData {
  config: AdminConfig;
  history: ConfigVersionSummary[];
  audit: AuditEntry[];
  registry: RegistryEntry[];
  roles: AdminRole[];
  draft: ConfigDraft | null;
}

interface Confirmation {
  title: string;
  body: string;
  label: string;
  action: () => Promise<void>;
}

const navigation = [
  { id: "overview" as const, label: "Overview", icon: LayoutDashboard },
  { id: "features" as const, label: "Features", icon: SlidersHorizontal },
  { id: "release" as const, label: "Release", icon: Rocket },
  { id: "history" as const, label: "History & audit", icon: HistoryIcon },
];

export function AdminDashboard() {
  const session = useAdminSession();
  const sessionUser = session.user;
  const reloadSession = session.reload;
  const [view, setView] = useState<View>("overview");
  const [data, setData] = useState<AdminData | null>(null);
  const [payload, setPayload] = useState<JsonObject | null>(null);
  const [baseline, setBaseline] = useState("");
  const [notes, setNotes] = useState("");
  const [preview, setPreview] = useState<ConfigPreview | null>(null);
  const [loading, setLoading] = useState(false);
  const [refreshing, setRefreshing] = useState(false);
  const [busy, setBusy] = useState<"save" | "preview" | "discard" | "confirm" | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);
  const [confirm, setConfirm] = useState<Confirmation | null>(null);

  const dirty = payload !== null && payloadFingerprint(payload) !== baseline;
  const draftSaved = dirty === false && Boolean(data?.draft);

  const load = useCallback(
    async (background = false, resetEditor = false) => {
      if (!sessionUser) return;
      if (background) setRefreshing(true);
      else setLoading(true);
      setError(null);
      try {
        const token = await sessionUser.getIdToken(true);
        const api = adminApi(token);
        const [config, history, audit, registry, roles, draft] = await Promise.all([
          api.config(),
          api.history(50),
          api.audit(100),
          api.registry(),
          api.roles(),
          api.draft(),
        ]);
        setData({
          config,
          history: history.items,
          audit: audit.items,
          registry: registry.items,
          roles: roles.items,
          draft: draft.draft,
        });
        if (resetEditor || payload === null) {
          const initial = clonePayload(draft.draft?.payload ?? config.payload);
          setPayload(initial);
          setBaseline(payloadFingerprint(initial));
          setPreview(null);
        }
      } catch (caught) {
        if (caught instanceof AdminApiError && (caught.status === 401 || caught.status === 403)) {
          reloadSession();
          return;
        }
        setError(caught instanceof Error ? caught.message : "Could not load admin data.");
      } finally {
        setLoading(false);
        setRefreshing(false);
      }
    },
    [sessionUser, reloadSession, payload],
  );

  useEffect(() => {
    if (session.phase !== "authorized" || !sessionUser) return;
    let cancelled = false;
    // Defer so the effect only subscribes; state updates happen asynchronously.
    void Promise.resolve().then(() => {
      if (!cancelled) void load(false, true);
    });
    return () => {
      cancelled = true;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [session.phase, sessionUser]);

  function resetActionState() {
    setActionError(null);
    setNotice(null);
  }

  async function withApi<T>(task: (api: ReturnType<typeof adminApi>) => Promise<T>): Promise<T> {
    if (!sessionUser) throw new Error("Session expired.");
    const token = await sessionUser.getIdToken(true);
    return task(adminApi(token));
  }

  async function saveDraft() {
    if (!payload || !data) return;
    resetActionState();
    setBusy("save");
    try {
      const saved = await withApi((api) => api.saveDraft(data.config.revision, payload));
      setData((current) => (current ? { ...current, draft: saved } : current));
      setBaseline(payloadFingerprint(payload));
      setPreview(null);
      setNotice("Draft saved. Publish when you are ready.");
    } catch (caught) {
      setActionError(caught instanceof Error ? caught.message : "Could not save the draft.");
    } finally {
      setBusy(null);
    }
  }

  async function runPreview() {
    if (!payload || !data) return;
    resetActionState();
    setBusy("preview");
    try {
      const result = await withApi((api) => api.preview(payload, data.config.revision));
      setPreview(result);
      if (!result.valid) setActionError("The payload is not valid yet. See the preview errors.");
    } catch (caught) {
      setActionError(caught instanceof Error ? caught.message : "Could not preview the payload.");
    } finally {
      setBusy(null);
    }
  }

  function requestPublish() {
    if (!payload || !data || !preview) return;
    setConfirm({
      title: `Publish revision r${data.config.revision + 1}?`,
      body: notes.trim()
        ? `Release notes: ${notes.trim()}`
        : "No release notes. This becomes the live config for every client.",
      label: "Publish",
      action: async () => {
        await withApi((api) => api.publish(data.config.revision, payload, notes.trim() || undefined));
        setNotes("");
        setPreview(null);
        setNotice(`Published revision r${data.config.revision + 1}.`);
        await load(false, true);
      },
    });
  }

  function requestDiscard() {
    if (!data) return;
    const serverDraft = data.draft;
    if (!dirty && !serverDraft) return;
    setConfirm({
      title: serverDraft ? "Discard the saved draft?" : "Discard local edits?",
      body: serverDraft
        ? "The server-side draft will be deleted. Published config is unchanged."
        : "Local edits will reset to the published payload.",
      label: "Discard",
      action: async () => {
        if (serverDraft) {
          await withApi((api) => api.discardDraft());
        }
        const reset = clonePayload(data.config.payload);
        setPayload(reset);
        setBaseline(payloadFingerprint(reset));
        setPreview(null);
        setData((current) => (current ? { ...current, draft: null } : current));
        setNotice("Draft discarded.");
      },
    });
  }

  function requestRollback(targetRevision: number) {
    if (!data) return;
    setConfirm({
      title: `Roll back to revision r${targetRevision}?`,
      body: "Rollback publishes the old payload as a new revision. Nothing is deleted, and the action is audited.",
      label: "Roll back",
      action: async () => {
        await withApi((api) =>
          api.rollback(
            data.config.revision,
            targetRevision,
            `Rollback to revision ${targetRevision}`,
          ),
        );
        setNotice(`Rolled back to r${targetRevision} as a new revision.`);
        await load(false, true);
      },
    });
  }

  async function runConfirmation() {
    if (!confirm) return;
    resetActionState();
    setBusy("confirm");
    try {
      await confirm.action();
      setConfirm(null);
    } catch (caught) {
      setActionError(caught instanceof Error ? caught.message : "The action failed.");
      setConfirm(null);
    } finally {
      setBusy(null);
    }
  }

  if (session.phase === "loading" || session.phase === "checking") {
    return (
      <main className="flex min-h-screen items-center justify-center bg-forest text-cream">
        <div className="flex items-center gap-3 text-sm text-sage">
          <Spinner />
          {session.phase === "checking" ? "Checking admin access…" : "Loading admin…"}
        </div>
      </main>
    );
  }

  if (session.phase !== "authorized") {
    return <AdminLogin session={session} />;
  }

  return (
    <div className="min-h-screen bg-forest text-cream">
      <div className="mx-auto flex w-full max-w-[1500px]">
        <aside className="sticky top-0 hidden h-screen w-60 shrink-0 flex-col border-r border-white/[0.07] bg-black/20 px-4 py-6 lg:flex">
          <div className="flex items-center gap-3 px-2">
            <span className="flex h-9 w-9 items-center justify-center rounded-xl border border-lime/25 bg-lime/10">
              <ShieldCheck className="h-4 w-4 text-lime" aria-hidden="true" />
            </span>
            <div>
              <p className="font-display text-sm font-semibold">Nudgey Admin</p>
              <p className="text-[0.66rem] text-sage-dim">Remote config</p>
            </div>
          </div>

          <nav className="mt-8 space-y-1">
            {navigation.map((item) => {
              const Icon = item.icon;
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => setView(item.id)}
                  className={cn(
                    "flex w-full items-center gap-2.5 rounded-xl px-3 py-2.5 text-sm font-medium transition",
                    view === item.id
                      ? "bg-lime/10 text-lime"
                      : "text-sage hover:bg-white/[0.04] hover:text-cream",
                  )}
                >
                  <Icon className="h-4 w-4" aria-hidden="true" />
                  {item.label}
                </button>
              );
            })}
          </nav>

          <div className="mt-auto space-y-3 rounded-xl border border-white/[0.07] bg-white/[0.03] p-3">
            <div className="min-w-0">
              <p className="truncate text-sm font-medium text-cream">
                {session.identity?.email ?? session.user?.email ?? "Signed in"}
              </p>
              <p className="truncate text-[0.68rem] text-sage-dim">{session.identity?.uid}</p>
            </div>
            <button
              type="button"
              onClick={() => void session.signOut()}
              className="flex w-full items-center justify-center gap-2 rounded-lg border border-white/10 px-3 py-2 text-xs font-medium text-sage transition hover:border-white/20 hover:text-cream"
            >
              <LogOut className="h-3.5 w-3.5" aria-hidden="true" />
              Sign out
            </button>
          </div>
        </aside>

        <div className="min-w-0 flex-1">
          <header className="sticky top-0 z-20 border-b border-white/[0.07] bg-forest/85 backdrop-blur">
            <div className="flex flex-wrap items-center justify-between gap-3 px-4 py-3 sm:px-6">
              <div className="flex items-center gap-3">
                <span className="flex h-9 w-9 items-center justify-center rounded-xl border border-lime/25 bg-lime/10 lg:hidden">
                  <ShieldCheck className="h-4 w-4 text-lime" aria-hidden="true" />
                </span>
                <div>
                  <h1 className="font-display text-lg font-semibold tracking-tight">
                    {navigation.find((item) => item.id === view)?.label}
                  </h1>
                  <p className="text-[0.68rem] text-sage-dim">
                    {data
                      ? `revision r${data.config.revision} · ${data.config.env}${
                          dirty ? " · unpublished edits" : draftSaved ? " · saved draft" : ""
                        }`
                      : "Remote config platform"}
                  </p>
                </div>
              </div>

              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={() => void load(true)}
                  disabled={refreshing}
                  className="flex h-9 items-center gap-2 rounded-lg border border-white/10 px-3 text-xs font-medium text-sage transition hover:border-white/20 hover:text-cream disabled:opacity-50"
                >
                  <RefreshCw
                    className={cn("h-3.5 w-3.5", refreshing && "animate-spin")}
                    aria-hidden="true"
                  />
                  Refresh
                </button>
                <button
                  type="button"
                  onClick={() => void session.signOut()}
                  className="flex h-9 items-center gap-2 rounded-lg border border-white/10 px-3 text-xs font-medium text-sage transition hover:border-white/20 hover:text-cream lg:hidden"
                >
                  <LogOut className="h-3.5 w-3.5" aria-hidden="true" />
                  Sign out
                </button>
              </div>
            </div>

            <nav className="flex gap-1 overflow-x-auto px-3 pb-2 lg:hidden">
              {navigation.map((item) => (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => setView(item.id)}
                  className={cn(
                    "shrink-0 rounded-lg px-3 py-1.5 text-xs font-medium transition",
                    view === item.id ? "bg-lime/10 text-lime" : "text-sage hover:text-cream",
                  )}
                >
                  {item.label}
                </button>
              ))}
            </nav>
          </header>

          <main className="space-y-4 px-4 py-5 sm:px-6">
            {error ? <ErrorBanner message={error} onRetry={() => void load()} /> : null}
            {actionError ? (
              <ErrorBanner message={actionError} onRetry={() => setActionError(null)} />
            ) : null}
            {notice ? (
              <div className="flex items-center justify-between gap-3 rounded-xl border border-lime/25 bg-lime/[0.07] px-4 py-3 text-sm text-lime">
                <span>{notice}</span>
                <button
                  type="button"
                  onClick={() => setNotice(null)}
                  className="rounded p-1 text-lime/70 hover:bg-lime/10 hover:text-lime"
                >
                  <X className="h-4 w-4" aria-hidden="true" />
                </button>
              </div>
            ) : null}

            {loading && !data ? (
              <div className="space-y-3">
                <div className="grid gap-3 sm:grid-cols-2 xl:grid-cols-4">
                  {Array.from({ length: 4 }).map((_, index) => (
                    <Skeleton key={index} className="h-24" />
                  ))}
                </div>
                <Skeleton className="h-64" />
              </div>
            ) : data && payload ? (
              <>
                <div className="flex flex-wrap items-center gap-2 rounded-2xl border border-white/10 bg-white/[0.03] p-3">
                  <div className="mr-auto flex items-center gap-2">
                    <Badge tone={dirty ? "warn" : draftSaved ? "neutral" : "lime"}>
                      {dirty ? "unpublished edits" : draftSaved ? "draft saved" : "in sync"}
                    </Badge>
                    <span className="text-xs text-sage">
                      based on r{data.config.revision}
                      {data.draft ? ` · saved draft by ${data.draft.updatedBy}` : ""}
                    </span>
                  </div>
                  <input
                    value={notes}
                    onChange={(event) => setNotes(event.target.value)}
                    placeholder="Release notes (optional)"
                    className="h-9 min-w-[180px] flex-1 rounded-lg border border-white/10 bg-black/20 px-3 text-xs text-cream outline-none placeholder:text-sage-dim focus:border-lime/50 sm:max-w-xs"
                  />
                  <button
                    type="button"
                    onClick={() => void saveDraft()}
                    disabled={!dirty || busy !== null}
                    className="flex h-9 items-center gap-2 rounded-lg border border-white/10 px-3 text-xs font-medium text-sage transition hover:border-white/20 hover:text-cream disabled:opacity-40"
                  >
                    <Save className="h-3.5 w-3.5" aria-hidden="true" />
                    Save draft
                  </button>
                  <button
                    type="button"
                    onClick={() => void runPreview()}
                    disabled={busy !== null}
                    className="flex h-9 items-center gap-2 rounded-lg bg-lime px-3 text-xs font-semibold text-forest transition hover:bg-lime-soft disabled:opacity-50"
                  >
                    <Eye className="h-3.5 w-3.5" aria-hidden="true" />
                    Review &amp; publish
                  </button>
                  <button
                    type="button"
                    onClick={requestDiscard}
                    disabled={(!dirty && !data.draft) || busy !== null}
                    className="flex h-9 items-center gap-2 rounded-lg border border-white/10 px-3 text-xs font-medium text-sage transition hover:border-red-400/30 hover:text-red-200 disabled:opacity-40"
                  >
                    <Trash2 className="h-3.5 w-3.5" aria-hidden="true" />
                    Discard
                  </button>
                </div>

                {preview ? (
                  <PreviewPanel
                    preview={preview}
                    currentRevision={data.config.revision}
                    busy={busy !== null}
                    onClose={() => setPreview(null)}
                    onPublish={requestPublish}
                  />
                ) : null}

                {view === "overview" ? (
                  <AdminOverview
                    config={data.config}
                    history={data.history}
                    registry={data.registry}
                    roles={data.roles}
                    draft={data.draft}
                  />
                ) : null}
                {view === "features" ? (
                  <AdminFeatures
                    payload={payload}
                    registry={data.registry}
                    onChange={setPayload}
                  />
                ) : null}
                {view === "release" ? (
                  <AdminRelease payload={payload} onChange={setPayload} />
                ) : null}
                {view === "history" ? (
                  <AdminHistory
                    history={data.history}
                    audit={data.audit}
                    currentRevision={data.config.revision}
                    onRollback={requestRollback}
                    onDiff={async (revision) => {
                      const historical = await withApi((api) => api.revision(revision));
                      return diffPayloads(data.config.payload, historical.payload);
                    }}
                  />
                ) : null}
              </>
            ) : null}
          </main>
        </div>
      </div>

      {confirm ? (
        <div
          role="dialog"
          aria-modal="true"
          aria-label={confirm.title}
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 px-5 backdrop-blur-sm"
        >
          <div className="w-full max-w-md rounded-2xl border border-white/12 bg-forest-soft p-6 shadow-[0_40px_120px_-40px_rgba(0,0,0,0.9)]">
            <h2 className="font-display text-lg font-semibold text-cream">{confirm.title}</h2>
            <p className="mt-2 text-sm leading-relaxed text-sage">{confirm.body}</p>
            <div className="mt-6 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setConfirm(null)}
                disabled={busy === "confirm"}
                className="h-10 rounded-xl border border-white/12 px-4 text-sm font-medium text-sage transition hover:border-white/25 hover:text-cream disabled:opacity-50"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => void runConfirmation()}
                disabled={busy === "confirm"}
                className="flex h-10 items-center gap-2 rounded-xl bg-lime px-4 text-sm font-semibold text-forest transition hover:bg-lime-soft disabled:opacity-60"
              >
                {busy === "confirm" ? <Spinner /> : null}
                {confirm.label}
              </button>
            </div>
          </div>
        </div>
      ) : null}
    </div>
  );
}

function PreviewPanel({
  preview,
  currentRevision,
  busy,
  onClose,
  onPublish,
}: {
  preview: ConfigPreview;
  currentRevision: number;
  busy: boolean;
  onClose: () => void;
  onPublish: () => void;
}) {
  const canPublish =
    preview.valid && preview.diff.length > 0 && preview.baseRevision === currentRevision;
  return (
    <section className="rounded-2xl border border-lime/20 bg-lime/[0.04] p-4">
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div>
          <p className="flex items-center gap-2 font-display text-sm font-semibold text-lime">
            <Eye className="h-4 w-4" aria-hidden="true" />
            Preview r{preview.proposedRevision}
          </p>
          <p className="mt-0.5 text-xs text-sage">
            {preview.diff.length} change{preview.diff.length === 1 ? "" : "s"} against r
            {preview.baseRevision}
          </p>
        </div>
        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={onClose}
            className="rounded-lg border border-white/10 px-2.5 py-1.5 text-xs text-sage hover:border-white/20 hover:text-cream"
          >
            Close
          </button>
          <button
            type="button"
            onClick={onPublish}
            disabled={!canPublish || busy}
            className="rounded-lg bg-lime px-3 py-1.5 text-xs font-semibold text-forest transition hover:bg-lime-soft disabled:cursor-not-allowed disabled:opacity-40"
          >
            Publish r{preview.proposedRevision}
          </button>
        </div>
      </div>

      {preview.errors.length ? (
        <ul className="mt-3 space-y-1 rounded-xl border border-red-400/25 bg-red-400/[0.07] p-3 text-xs text-red-200">
          {preview.errors.map((message) => (
            <li key={message}>• {message}</li>
          ))}
        </ul>
      ) : null}

      {preview.diff.length ? (
        <ul className="mt-3 max-h-64 space-y-1.5 overflow-auto pr-1">
          {preview.diff.slice(0, 100).map((entry) => (
            <li
              key={`${entry.path}-${entry.kind}`}
              className="rounded-lg border border-white/[0.07] bg-black/20 px-2.5 py-2 text-xs"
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
        <p className="mt-3 rounded-xl border border-dashed border-white/10 px-3 py-4 text-center text-xs text-sage">
          No changes against the published payload.
        </p>
      )}
    </section>
  );
}
