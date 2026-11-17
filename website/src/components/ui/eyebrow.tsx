import { cn } from "@/lib/utils";

export function Eyebrow({
  children,
  className,
  dotClassName,
}: {
  children: React.ReactNode;
  className?: string;
  dotClassName?: string;
}) {
  return (
    <span className={cn("eyebrow", className)}>
      <span className={cn("eyebrow-dot", dotClassName)} aria-hidden="true" />
      {children}
    </span>
  );
}
