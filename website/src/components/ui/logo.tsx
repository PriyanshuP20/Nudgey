import Image from "next/image";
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
  return (
    <span className={cn("inline-flex items-center gap-2.5", className)}>
      <span className="relative h-9 w-9 shrink-0 overflow-hidden rounded-[0.72rem] shadow-[0_0_26px_-4px_rgba(24,200,120,0.7)] ring-1 ring-white/15">
        <Image
          src="/images/brand/nudgey-mark-96.webp"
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
