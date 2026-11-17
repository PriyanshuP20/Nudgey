"use client";

import { useEffect } from "react";
import { ReactLenis, useLenis } from "lenis/react";
import { useReducedMotion } from "motion/react";
import { EarlyAccessProvider } from "@/components/early-access";
import { SiteThemeSync } from "@/components/app-theme";

function HistoryScrollRestoration() {
  const lenis = useLenis();

  useEffect(() => {
    if (!("scrollRestoration" in window.history)) return;
    const previous = window.history.scrollRestoration;
    window.history.scrollRestoration = "manual";
    return () => {
      window.history.scrollRestoration = previous;
    };
  }, []);

  useEffect(() => {
    const restore = () => {
      const hash = window.location.hash;

      if (!hash) {
        lenis?.scrollTo(0, { immediate: true });
        return;
      }

      const target = document.getElementById(
        decodeURIComponent(hash.slice(1)),
      );
      if (target) {
        lenis?.scrollTo(target, { immediate: true });
      } else {
        lenis?.scrollTo(0, { immediate: true });
      }
    };

    window.addEventListener("popstate", restore);
    return () => window.removeEventListener("popstate", restore);
  }, [lenis]);

  return null;
}

export function Providers({ children }: { children: React.ReactNode }) {
  const reduceMotion = useReducedMotion();

  return (
    <ReactLenis
      root
      options={{
        autoRaf: true,
        lerp: 0.095,
        smoothWheel: !reduceMotion,
        syncTouch: false,
        wheelMultiplier: 1,
        touchMultiplier: 1.4,
        anchors: true,
      }}
    >
      <HistoryScrollRestoration />
      <SiteThemeSync />
      <EarlyAccessProvider>{children}</EarlyAccessProvider>
    </ReactLenis>
  );
}
