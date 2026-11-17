import type { ReactNode } from "react";
import { cn } from "@/lib/utils";
import { Eyebrow } from "@/components/ui/eyebrow";
import { Reveal } from "@/components/ui/reveal";

export function SectionHeading({
  eyebrow,
  title,
  copy,
  align = "left",
  className,
  titleClassName,
}: {
  eyebrow: string;
  title: ReactNode;
  copy?: ReactNode;
  align?: "left" | "center";
  className?: string;
  titleClassName?: string;
}) {
  return (
    <div
      className={cn(
        "max-w-3xl",
        align === "center" && "mx-auto text-center",
        className,
      )}
    >
      <Reveal>
        <Eyebrow>{eyebrow}</Eyebrow>
      </Reveal>
      <Reveal delay={0.08}>
        <h2 className={cn("display-xl mt-6", titleClassName)}>{title}</h2>
      </Reveal>
      {copy && (
        <Reveal delay={0.16}>
          <p
            className={cn(
              "copy-lg mt-6 max-w-2xl",
              align === "center" && "mx-auto",
            )}
          >
            {copy}
          </p>
        </Reveal>
      )}
    </div>
  );
}
