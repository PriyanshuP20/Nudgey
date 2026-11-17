import Image from "next/image";
import type { ReactNode } from "react";
import { cn } from "@/lib/utils";

export function PhoneFrame({
  src,
  alt = "",
  className,
  priority = false,
  sizes = "(max-width: 768px) 60vw, 360px",
  glow = true,
  children,
}: {
  src?: string;
  alt?: string;
  className?: string;
  priority?: boolean;
  sizes?: string;
  glow?: boolean;
  children?: ReactNode;
}) {
  return (
    <div data-on-dark className={cn("relative", className)}>
      {glow && (
        <div
          aria-hidden="true"
          className="pointer-events-none absolute -inset-10 rounded-[4rem] bg-[radial-gradient(ellipse_at_center,rgba(24,200,120,0.24),transparent_68%)] blur-2xl"
        />
      )}

      <div className="relative aspect-[9/20] rounded-[2.75rem] border border-white/20 bg-[#020c08] p-[6px] shadow-[0_50px_120px_-40px_rgba(0,0,0,0.95),0_0_0_1px_rgba(255,255,255,0.04),inset_0_1px_0_rgba(255,255,255,0.22)]">
        <span
          aria-hidden="true"
          className="absolute -left-[2px] top-[19%] h-9 w-[3px] rounded-l-full bg-gradient-to-b from-white/25 to-white/5"
        />
        <span
          aria-hidden="true"
          className="absolute -left-[2px] top-[29%] h-14 w-[3px] rounded-l-full bg-gradient-to-b from-white/20 to-white/5"
        />
        <span
          aria-hidden="true"
          className="absolute -right-[2px] top-[24%] h-16 w-[3px] rounded-r-full bg-gradient-to-b from-white/20 to-white/5"
        />

        <div className="relative h-full w-full overflow-hidden rounded-[2.3rem] bg-canvas-soft">
          {src && (
            <Image
              src={src}
              alt={alt}
              fill
              sizes={sizes}
              priority={priority}
              data-theme-screen=""
              data-screen-theme={
                src.match(/\/screens\/(forest|white|dark)\//)?.[1]
              }
              className="object-cover object-top"
            />
          )}
          <div
            aria-hidden="true"
            className="pointer-events-none absolute inset-0 z-10 bg-[linear-gradient(118deg,rgba(255,255,255,0.13)_0%,rgba(255,255,255,0.02)_22%,transparent_38%,transparent_72%,rgba(255,255,255,0.04)_100%)]"
          />
          <div
            aria-hidden="true"
            className="pointer-events-none absolute inset-x-0 bottom-0 z-10 h-16 bg-gradient-to-t from-black/30 to-transparent"
          />
          {children}
        </div>
      </div>
    </div>
  );
}
