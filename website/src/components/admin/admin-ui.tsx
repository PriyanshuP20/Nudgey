import type { ReactNode } from "react";
import { cn } from "@/lib/utils";

export function Card({
  children,
  className,
}: {
  children: ReactNode;
  className?: string;
}) {
  return (
    <section
      className={cn(
        "rounded-2xl border border-white/10 bg-white/[0.035] p-5 shadow-[0_18px_60px_-40px_rgba(0,0,0,0.9)]",
        className,
      )}
    >
      {children}
    </section>
  );
}

export function CardTitle({
  children,
  action,
}: {
  children: ReactNode;
  action?: ReactNode;
}) {
  return (
    <div className="mb-4 flex items-center justify-between gap-3">
      <h2 className="font-display text-sm font-semibold uppercase tracking-[0.16em] text-cream/80">
        {children}
      </h2>
      {action}
    </div>
  );
}

export function Stat({
  label,
  value,
  hint,
  tone = "default",
}: {
  label: string;
  value: ReactNode;
  hint?: string;
  tone?: "default" | "lime" | "danger" | "warn";
}) {
  const valueTone =
    tone === "lime"
      ? "text-lime"
      : tone === "danger"
        ? "text-red-300"
        : tone === "warn"
          ? "text-amber-300"
          : "text-cream";
  return (
    <div className="rounded-2xl border border-white/10 bg-white/[0.03] px-4 py-4">
      <p className="text-[0.68rem] font-medium uppercase tracking-[0.16em] text-sage-dim">
        {label}
      </p>
      <p className={cn("mt-2 font-display text-2xl font-semibold", valueTone)}>{value}</p>
      {hint ? <p className="mt-1 text-xs text-sage">{hint}</p> : null}
    </div>
  );
}

export function Badge({
  children,
  tone = "neutral",
}: {
  children: ReactNode;
  tone?: "neutral" | "lime" | "danger" | "warn" | "muted";
}) {
  const tones = {
    neutral: "border-white/12 bg-white/[0.06] text-cream/80",
    lime: "border-lime/30 bg-lime/10 text-lime",
    danger: "border-red-400/30 bg-red-400/10 text-red-300",
    warn: "border-amber-300/30 bg-amber-300/10 text-amber-200",
    muted: "border-white/8 bg-transparent text-sage-dim",
  } as const;
  return (
    <span
      className={cn(
        "inline-flex items-center gap-1.5 rounded-full border px-2.5 py-1 text-[0.68rem] font-medium",
        tones[tone],
      )}
    >
      {children}
    </span>
  );
}

export function EmptyState({ children }: { children: ReactNode }) {
  return (
    <div className="rounded-xl border border-dashed border-white/10 px-4 py-8 text-center text-sm text-sage">
      {children}
    </div>
  );
}

export function ErrorBanner({
  message,
  onRetry,
}: {
  message: string;
  onRetry?: () => void;
}) {
  return (
    <div className="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-red-400/25 bg-red-400/[0.08] px-4 py-3 text-sm text-red-200">
      <span>{message}</span>
      {onRetry ? (
        <button
          type="button"
          onClick={onRetry}
          className="rounded-lg border border-red-300/30 px-3 py-1.5 text-xs font-medium text-red-100 hover:bg-red-300/10"
        >
          Retry
        </button>
      ) : null}
    </div>
  );
}

export function Spinner() {
  return (
    <span
      aria-label="Loading"
      className="inline-block h-4 w-4 animate-spin rounded-full border-2 border-white/20 border-t-lime"
    />
  );
}

export function Skeleton({ className }: { className?: string }) {
  return <div className={cn("animate-pulse rounded-xl bg-white/[0.06]", className)} />;
}
