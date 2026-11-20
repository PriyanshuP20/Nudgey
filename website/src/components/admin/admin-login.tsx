"use client";

import { useState } from "react";
import { AlertTriangle, ArrowRight, Loader2, LogOut, ShieldCheck } from "lucide-react";
import type { AdminSession } from "@/components/admin/use-admin-session";

export function AdminLogin({ session }: { session: AdminSession }) {
  const { phase, error } = session;
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [busy, setBusy] = useState<"google" | "email" | null>(null);

  const message =
    phase === "denied"
      ? "This account is signed in but does not have the admin role."
      : error;

  async function withBusy(kind: "google" | "email", task: () => Promise<void>) {
    setBusy(kind);
    try {
      await task();
    } finally {
      setBusy(null);
    }
  }

  return (
    <main className="relative flex min-h-screen items-center justify-center overflow-hidden bg-forest px-5 py-12 text-cream">
      <div
        aria-hidden="true"
        className="pointer-events-none absolute inset-0 bg-[radial-gradient(ellipse_at_top,rgba(208,244,119,0.12),transparent_55%),radial-gradient(ellipse_at_bottom_right,rgba(24,200,120,0.10),transparent_60%)]"
      />
      <div className="relative w-full max-w-md rounded-3xl border border-white/10 bg-white/[0.04] p-8 shadow-[0_40px_120px_-60px_rgba(0,0,0,0.95)] backdrop-blur">
        <div className="flex items-center gap-3">
          <span className="flex h-11 w-11 items-center justify-center rounded-2xl border border-lime/25 bg-lime/10">
            <ShieldCheck className="h-5 w-5 text-lime" aria-hidden="true" />
          </span>
          <div>
            <p className="font-display text-lg font-semibold tracking-tight">Nudgey Admin</p>
            <p className="text-xs text-sage">Remote config &amp; release control</p>
          </div>
        </div>

        {phase === "unconfigured" ? (
          <div className="mt-8 rounded-xl border border-amber-300/25 bg-amber-300/[0.07] p-4 text-sm text-amber-100">
            <p className="flex items-center gap-2 font-medium">
              <AlertTriangle className="h-4 w-4" aria-hidden="true" />
              Firebase web configuration missing
            </p>
            <p className="mt-2 text-amber-100/80">
              Set the <code className="rounded bg-black/25 px-1">NEXT_PUBLIC_FIREBASE_*</code>{" "}
              environment variables and rebuild the site.
            </p>
          </div>
        ) : (
          <>
            <p className="mt-8 text-sm leading-relaxed text-sage">
              {phase === "denied"
                ? "Your sign-in worked, but the backend did not find an active admin role for this account."
                : "Sign in with the Firebase account that holds the admin role."}
            </p>

            {phase === "denied" || message ? (
              <div className="mt-4 rounded-xl border border-red-400/25 bg-red-400/[0.08] px-4 py-3 text-sm text-red-200">
                {message}
              </div>
            ) : null}

            <button
              type="button"
              onClick={() => withBusy("google", session.signInWithGoogle)}
              disabled={busy !== null}
              className="mt-6 flex h-12 w-full items-center justify-center gap-3 rounded-xl border border-white/15 bg-white/[0.06] text-sm font-medium text-cream transition hover:border-white/25 hover:bg-white/[0.1] disabled:cursor-not-allowed disabled:opacity-60"
            >
              {busy === "google" ? (
                <Loader2 className="h-4 w-4 animate-spin" aria-hidden="true" />
              ) : (
                <GoogleMark />
              )}
              Continue with Google
            </button>

            <div className="my-6 flex items-center gap-3 text-[0.68rem] uppercase tracking-[0.18em] text-sage-dim">
              <span className="h-px flex-1 bg-white/10" />
              or email
              <span className="h-px flex-1 bg-white/10" />
            </div>

            <form
              className="space-y-3"
              onSubmit={(event) => {
                event.preventDefault();
                void withBusy("email", () => session.signInWithEmail(email, password));
              }}
            >
              <label className="block text-xs font-medium text-sage" htmlFor="admin-email">
                Email
                <input
                  id="admin-email"
                  type="email"
                  autoComplete="email"
                  required
                  value={email}
                  onChange={(event) => setEmail(event.target.value)}
                  className="mt-1.5 h-11 w-full rounded-xl border border-white/12 bg-black/20 px-3 text-sm text-cream outline-none transition placeholder:text-sage-dim focus:border-lime/50"
                  placeholder="you@example.com"
                />
              </label>
              <label className="block text-xs font-medium text-sage" htmlFor="admin-password">
                Password
                <input
                  id="admin-password"
                  type="password"
                  autoComplete="current-password"
                  required
                  value={password}
                  onChange={(event) => setPassword(event.target.value)}
                  className="mt-1.5 h-11 w-full rounded-xl border border-white/12 bg-black/20 px-3 text-sm text-cream outline-none transition placeholder:text-sage-dim focus:border-lime/50"
                  placeholder="••••••••"
                />
              </label>
              <button
                type="submit"
                disabled={busy !== null}
                className="flex h-11 w-full items-center justify-center gap-2 rounded-xl bg-lime text-sm font-semibold text-forest transition hover:bg-lime-soft disabled:cursor-not-allowed disabled:opacity-60"
              >
                {busy === "email" ? (
                  <Loader2 className="h-4 w-4 animate-spin" aria-hidden="true" />
                ) : (
                  <ArrowRight className="h-4 w-4" aria-hidden="true" />
                )}
                Sign in
              </button>
            </form>

            {phase === "denied" ? (
              <button
                type="button"
                onClick={() => void session.signOut()}
                className="mt-4 flex w-full items-center justify-center gap-2 text-xs font-medium text-sage transition hover:text-cream"
              >
                <LogOut className="h-3.5 w-3.5" aria-hidden="true" />
                Sign out and use another account
              </button>
            ) : null}
          </>
        )}

        <p className="mt-8 text-center text-[0.68rem] leading-relaxed text-sage-dim">
          Admin routes require a verified Firebase ID token and an active managed role.
        </p>
      </div>
    </main>
  );
}

function GoogleMark() {
  return (
    <svg viewBox="0 0 24 24" className="h-4 w-4" aria-hidden="true">
      <path
        fill="#EA4335"
        d="M12 10.2v3.9h5.5c-.24 1.3-1.7 3.8-5.5 3.8a6 6 0 0 1 0-12c1.7 0 2.9.7 3.6 1.4l2.5-2.4A9.6 9.6 0 0 0 12 2a10 10 0 1 0 0 20c5.8 0 9.6-4 9.6-9.7 0-.7-.1-1.2-.2-1.7H12Z"
      />
    </svg>
  );
}
