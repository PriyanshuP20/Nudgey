"use client";

import Image from "next/image";
import { useAppTheme } from "@/components/app-theme";
import { cn } from "@/lib/utils";

export function Logo({
  className,
  wordmarkClassName,
  priority = false,
}: {
  className?: string;
  wordmarkClassName?: string;
  priority?: boolean;
}) {
  const { resolved } = useAppTheme();
  const ocean = resolved === "ocean";
  const mark = ocean
    ? "/images/brand/nudgey-mark-ocean-96.webp"
    : "/images/brand/nudgey-mark-96.webp";
  const glow = ocean ? "rgba(79,227,208,0.68)" : "rgba(24,200,120,0.7)";

  return (
    <span className={cn("inline-flex items-center gap-2.5", className)}>
      <span
        className="relative h-9 w-9 shrink-0 overflow-hidden rounded-[0.72rem] ring-1 ring-white/15"
        style={{ boxShadow: `0 0 26px -4px ${glow}` }}
      >
        <Image
          src={mark}
          alt=""
          fill
          sizes="36px"
          priority={priority}
          className="object-cover"
        />
      </span>
      <span
        className={cn(
          "font-display text-[1.32rem] font-extrabold leading-none tracking-[-0.05em] text-cream",
          wordmarkClassName,
        )}
      >
        Nudgey
      </span>
    </span>
  );
}
