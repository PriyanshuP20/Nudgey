"use client";

import { useCallback, useEffect, useState } from "react";
import {
  History as HistoryIcon,
  LayoutDashboard,
  LogOut,
  RefreshCw,
  ShieldCheck,
  SlidersHorizontal,
} from "lucide-react";
import { AdminFeatures } from "@/components/admin/admin-features";
import { AdminHistory } from "@/components/admin/admin-history";
import { AdminLogin } from "@/components/admin/admin-login";
import { AdminOverview } from "@/components/admin/admin-overview";
import { ErrorBanner, Skeleton, Spinner } from "@/components/admin/admin-ui";
import { useAdminSession } from "@/components/admin/use-admin-session";
import {
  adminApi,
  AdminApiError,
  type AdminConfig,
  type AdminRole,
  type AuditEntry,
  type ConfigDraft,
  type ConfigVersionSummary,
  type RegistryEntry,
} from "@/lib/admin/api";
import { cn } from "@/lib/utils";

type View = "overview" | "features" | "history";

interface AdminData {
  config: AdminConfig;
  history: ConfigVersionSummary[];
  audit: AuditEntry[];
  registry: RegistryEntry[];
  roles: AdminRole[];
  draft: ConfigDraft | null;
}

const navigation = [
  { id: "overview" as const, label: "Overview", icon: LayoutDashboard },
  { id: "features" as const, label: "Features", icon: SlidersHorizontal },
  { id: "history" as const, label: "History & audit", icon: HistoryIcon },
];

export function AdminDashboard() {
  const session = useAdminSession();
  const sessionUser = session.user;
  const reloadSession = session.reload;
  const [view, setView] = useState<View>("overview");
  const [data, setData] = useState<AdminData | null>(null);
  const [loading, setLoading] = useState(false);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(
    async (background = false) => {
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
    [sessionUser, reloadSession],
  );

  useEffect(() => {
    if (session.phase !== "authorized" || !sessionUser) return;
    let cancelled = false;
    // Defer so the effect only subscribes; state updates happen asynchronously.
    void Promise.resolve().then(() => {
      if (!cancelled) void load();
    });
    return () => {
      cancelled = true;
    };
  }, [session.phase, sessionUser, load]);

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
                      ? `revision r${data.config.revision} · ${data.config.env}`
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

            {loading && !data ? (
              <div className="space-y-3">
                <div className="grid gap-3 sm:grid-cols-2 xl:grid-cols-4">
                  {Array.from({ length: 4 }).map((_, index) => (
                    <Skeleton key={index} className="h-24" />
                  ))}
                </div>
                <Skeleton className="h-64" />
              </div>
            ) : data ? (
              <>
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
                  <AdminFeatures config={data.config} registry={data.registry} />
                ) : null}
                {view === "history" ? (
                  <AdminHistory history={data.history} audit={data.audit} />
                ) : null}
              </>
            ) : null}
          </main>
        </div>
      </div>
    </div>
  );
}
