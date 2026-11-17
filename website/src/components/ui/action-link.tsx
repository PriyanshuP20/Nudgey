"use client";

import { ArrowUpRight } from "lucide-react";
import {
  motion,
  useMotionValue,
  useReducedMotion,
  useSpring,
} from "motion/react";
import type { ReactNode } from "react";
import { cn } from "@/lib/utils";

type Variant = "primary" | "secondary" | "ghost";
type Size = "md" | "lg";

type CommonProps = {
  children: ReactNode;
  variant?: Variant;
  size?: Size;
  className?: string;
  icon?: ReactNode;
  magnetic?: boolean;
};

type LinkProps = CommonProps & {
  href: string;
  onClick?: () => void;
  external?: boolean;
  ariaLabel?: string;
};

type ButtonProps = CommonProps & {
  href?: undefined;
  onClick: () => void;
  ariaLabel?: string;
};

const variants: Record<Variant, string> = {
  primary:
    "btn-sheen bg-lime text-forest shadow-[0_14px_50px_-16px_rgba(208,244,119,0.65)] hover:bg-lime-soft",
  secondary:
    "border border-white/15 bg-white/[0.035] text-cream hover:border-white/25 hover:bg-white/[0.075]",
  ghost:
    "border border-transparent text-cream/90 hover:text-lime px-0",
};

const sizes: Record<Size, string> = {
  md: "h-11 px-5 text-[0.82rem]",
  lg: "h-[3.35rem] px-7 text-[0.9rem]",
};

export function ActionLink(props: LinkProps | ButtonProps) {
  const {
    children,
    variant = "primary",
    size = "md",
    className,
    icon,
    magnetic = true,
    ariaLabel,
  } = props;
  const reduceMotion = useReducedMotion();
  const x = useMotionValue(0);
  const y = useMotionValue(0);
  const springX = useSpring(x, { stiffness: 240, damping: 22, mass: 0.35 });
  const springY = useSpring(y, { stiffness: 240, damping: 22, mass: 0.35 });

  const handleMove = (event: React.PointerEvent<HTMLElement>) => {
    if (!magnetic || reduceMotion || event.pointerType !== "mouse") return;
    const bounds = event.currentTarget.getBoundingClientRect();
    x.set((event.clientX - bounds.left - bounds.width / 2) * 0.16);
    y.set((event.clientY - bounds.top - bounds.height / 2) * 0.16);
  };

  const reset = () => {
    x.set(0);
    y.set(0);
  };

  const classes = cn(
    "group inline-flex select-none items-center justify-center gap-2.5 rounded-full font-semibold leading-none transition-[background-color,border-color,color,box-shadow] duration-300",
    variants[variant],
    variant === "ghost" ? "h-10 text-[0.82rem]" : sizes[size],
    className,
  );

  const content = (
    <>
      <span>{children}</span>
      <span className="transition-transform duration-300 ease-out group-hover:-translate-y-0.5 group-hover:translate-x-0.5">
        {icon ?? <ArrowUpRight className="h-4 w-4" strokeWidth={1.8} aria-hidden="true" />}
      </span>
    </>
  );

  const motionProps = {
    style: { x: springX, y: springY },
    onPointerMove: handleMove,
    onPointerLeave: reset,
    whileTap: reduceMotion ? undefined : { scale: 0.975 },
    className: classes,
  };

  if (props.href) {
    return (
      <motion.a
        {...motionProps}
        href={props.href}
        onClick={props.onClick}
        aria-label={ariaLabel}
        {...(props.external
          ? { target: "_blank", rel: "noreferrer noopener" }
          : {})}
      >
        {content}
      </motion.a>
    );
  }

  return (
    <motion.button
      {...motionProps}
      type="button"
      onClick={props.onClick}
      aria-label={ariaLabel}
    >
      {content}
    </motion.button>
  );
}
