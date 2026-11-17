"use client";

import { useEffect, useSyncExternalStore } from "react";
import { Leaf, Monitor, Moon, Sun } from "lucide-react";
import type { LucideIcon } from "lucide-react";
import {
  appThemeChoices,
  appThemeLabels,
  resolveSystemTheme,
  type AppThemeChoice,
  type ResolvedAppTheme,
} from "@/lib/app-theme";
import { cn } from "@/lib/utils";

const STORAGE_KEY = "nudgey-website-app-theme";
const DEFAULT_CHOICE: AppThemeChoice = "forest";
const listeners = new Set<() => void>();

const themeColors: Record<ResolvedAppTheme, string> = {
  forest: "#061B14",
  white: "#F8FAF6",
  dark: "#0B0C0B",
};

function isThemeChoice(value: string | null): value is AppThemeChoice {
  return Boolean(value && appThemeChoices.includes(value as AppThemeChoice));
}

function readStoredChoice(): AppThemeChoice {
  if (typeof window === "undefined") return DEFAULT_CHOICE;
  try {
    const stored = window.localStorage.getItem(STORAGE_KEY);
    return isThemeChoice(stored) ? stored : DEFAULT_CHOICE;
  } catch {
    return DEFAULT_CHOICE;
  }
}

function resolveChoice(choice: AppThemeChoice): ResolvedAppTheme {
  if (choice !== "system") return choice;
  if (typeof window === "undefined") return "white";
  return resolveSystemTheme(
    window.matchMedia("(prefers-color-scheme: dark)").matches,
  );
}

/** Applies the resolved theme to the document so the whole site switches. */
function applySiteTheme(choice: AppThemeChoice, resolved: ResolvedAppTheme) {
  if (typeof document === "undefined") return;
  const root = document.documentElement;
  root.dataset.siteTheme = resolved;
  root.dataset.themeChoice = choice;
  root.style.colorScheme = resolved === "white" ? "light" : "dark";

  const meta = document.querySelector<HTMLMetaElement>(
    'meta[name="theme-color"]',
  );
  if (meta) meta.content = themeColors[resolved];
}

// Read once in the browser so a returning visitor gets their last choice
// immediately. The server snapshot remains Forest for a stable first paint.
let currentChoice: AppThemeChoice = readStoredChoice();

function subscribeToChoice(callback: () => void) {
  listeners.add(callback);
  return () => listeners.delete(callback);
}

function getChoiceSnapshot() {
  return currentChoice;
}

function setChoice(next: AppThemeChoice) {
  currentChoice = next;
  applySiteTheme(next, resolveChoice(next));
  try {
    window.localStorage.setItem(STORAGE_KEY, next);
  } catch {
    // The preview still works without persistence.
  }
  listeners.forEach((listener) => listener());
}

function subscribeToSystem(callback: () => void) {
  if (typeof window === "undefined") return () => {};
  const media = window.matchMedia("(prefers-color-scheme: dark)");
  media.addEventListener("change", callback);
  return () => media.removeEventListener("change", callback);
}

function getSystemSnapshot() {
  if (typeof window === "undefined") return true;
  return window.matchMedia("(prefers-color-scheme: dark)").matches;
}

function getServerSystemSnapshot() {
  return true;
}

export function useAppTheme() {
  const choice = useSyncExternalStore(
    subscribeToChoice,
    getChoiceSnapshot,
    () => DEFAULT_CHOICE,
  );
  const systemDark = useSyncExternalStore(
    subscribeToSystem,
    getSystemSnapshot,
    getServerSystemSnapshot,
  );
  const resolved: ResolvedAppTheme =
    choice === "system" ? resolveSystemTheme(systemDark) : choice;

  return { choice, resolved, setChoice };
}

/**
 * Keeps html[data-site-theme] and the browser chrome colour in sync with the
 * shared theme store. The inline head script handles the first paint.
 */
export function SiteThemeSync() {
  const { choice, resolved } = useAppTheme();

  useEffect(() => {
    applySiteTheme(choice, resolved);
  }, [choice, resolved]);

  return null;
}

const themeIcons: Record<AppThemeChoice, LucideIcon> = {
  system: Monitor,
  forest: Leaf,
  white: Sun,
  dark: Moon,
};

export function AppThemeSwitcher({
  className,
  compact = false,
}: {
  className?: string;
  compact?: boolean;
}) {
  const { choice, resolved, setChoice: chooseTheme } = useAppTheme();

  return (
    <div
      className={cn("flex flex-col gap-2", className)}
      data-app-theme-switcher
    >
      <div className="flex items-center gap-2 text-[0.6rem] font-semibold uppercase tracking-[0.18em] text-sage-dim">
        <span>Theme</span>
        {choice === "system" && (
          <span className="normal-case tracking-normal text-sage-dim/80">
            · {appThemeLabels[resolved]}
          </span>
        )}
      </div>

      <div
        role="group"
        aria-label="Nudgey theme"
        className={cn(
          "flex w-fit items-center gap-0.5 rounded-full border border-white/10 bg-white/[0.035] p-1 shadow-[inset_0_1px_0_rgba(255,255,255,0.08)] backdrop-blur-md",
          compact && "p-0.5",
        )}
      >
        {appThemeChoices.map((option) => {
          const Icon = themeIcons[option];
          const active = choice === option;

          return (
            <button
              key={option}
              type="button"
              onClick={() => chooseTheme(option)}
              aria-pressed={active}
              aria-label={`Switch the whole website and app to the ${appThemeLabels[option]} theme`}
              title={
                option === "system"
                  ? "Follow this device's light or dark appearance"
                  : `Switch the website and app to the ${appThemeLabels[option]} theme`
              }
              className={cn(
                "inline-flex h-8 items-center gap-1.5 rounded-full px-2 text-[0.63rem] font-semibold transition-[background-color,color,box-shadow] duration-300 sm:px-2.5 sm:text-[0.67rem]",
                active
                  ? "bg-lime text-forest shadow-[0_4px_18px_-6px_rgba(208,244,119,0.65)]"
                  : "text-sage hover:bg-white/[0.06] hover:text-cream",
              )}
            >
              <Icon className="h-3 w-3" strokeWidth={1.9} aria-hidden="true" />
              <span>{appThemeLabels[option]}</span>
            </button>
          );
        })}
      </div>

      <span className="sr-only" aria-live="polite">
        Viewing the {appThemeLabels[resolved]} theme across the website and app
      </span>
    </div>
  );
}
