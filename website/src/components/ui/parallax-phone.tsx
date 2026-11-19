"use client";

import { useRef } from "react";
import { motion, useReducedMotion, useScroll, useTransform } from "motion/react";
import { PhoneFrame } from "@/components/ui/phone-frame";
import { useAppTheme } from "@/components/app-theme";
import {
  appScreenSrc,
  appThemeLabels,
  appThemePhone,
  type AppScreenKey,
} from "@/lib/app-theme";
import { cn } from "@/lib/utils";

export function ParallaxPhone({
  screen,
  alt,
  className,
  distance = 34,
  rotate = 0,
  priority = false,
  sizes,
}: {
  screen: AppScreenKey;
  alt: string;
  className?: string;
  distance?: number;
  rotate?: number;
  priority?: boolean;
  sizes?: string;
}) {
  const ref = useRef<HTMLDivElement>(null);
  const reduceMotion = useReducedMotion();
  const { resolved } = useAppTheme();
  const chrome = appThemePhone[resolved];
  const { scrollYProgress } = useScroll({
    target: ref,
    offset: ["start end", "end start"],
  });
  const y = useTransform(scrollYProgress, [0, 1], [distance, -distance]);

  return (
    <motion.div
      ref={ref}
      style={reduceMotion ? undefined : { y, rotate }}
      className={cn("relative", className)}
    >
      <PhoneFrame
        src={appScreenSrc(screen, resolved)}
        alt={`${alt} (${appThemeLabels[resolved]} theme)`}
        priority={priority}
        sizes={sizes}
        aspectClass={chrome.aspectClass}
        glowColor={chrome.glow}
        bezelColor={chrome.bezel}
      />
    </motion.div>
  );
}
