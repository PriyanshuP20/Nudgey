export type AppThemeChoice = "system" | "forest" | "ocean" | "white" | "dark";
export type ResolvedAppTheme = Exclude<AppThemeChoice, "system">;

export type AppScreenKey =
  | "home"
  | "focus"
  | "activities"
  | "missions"
  | "progress"
  | "streak"
  | "notifications";

export const DEFAULT_APP_THEME: AppThemeChoice = "forest";

export const appThemeChoices: AppThemeChoice[] = [
  "system",
  "forest",
  "ocean",
  "white",
  "dark",
];

export const appThemeLabels: Record<AppThemeChoice, string> = {
  system: "System",
  forest: "Forest",
  ocean: "Ocean",
  white: "White",
  dark: "Dark",
};

export function isAppThemeChoice(value: string | null): value is AppThemeChoice {
  return Boolean(value && appThemeChoices.includes(value as AppThemeChoice));
}

const screenFiles: Record<AppScreenKey, string> = {
  home: "home.webp",
  focus: "focus_in_progress.webp",
  activities: "activity_landing.webp",
  missions: "missions.webp",
  progress: "progress_overview.webp",
  streak: "progress_streak.webp",
  notifications: "notifications_granted_feed.webp",
};

export function appScreenSrc(
  screen: AppScreenKey,
  theme: ResolvedAppTheme,
): string {
  return `/images/screens/${theme}/${screenFiles[screen]}`;
}

/** Shared artwork slots. Add a theme by adding a map entry, not by editing sections. */
export type AppArtName =
  | "hero"
  | "heroMobile"
  | "calm"
  | "portrait"
  | "path"
  | "sapling"
  | "saplingGlow"
  | "saplingGlowSm"
  | "notifBreak"
  | "notifCompleted";

const forestArt: Record<AppArtName, string> = {
  hero: "/images/art/forest-hero.webp",
  heroMobile: "/images/art/forest-hero-mobile.webp",
  calm: "/images/art/forest-calm.webp",
  portrait: "/images/art/forest-portrait.webp",
  path: "/images/art/forest-path.webp",
  sapling: "/images/art/sapling.webp",
  saplingGlow: "/images/art/sapling-glow.webp",
  saplingGlowSm: "/images/art/sapling-glow-sm.webp",
  notifBreak: "/images/art/notif-break.webp",
  notifCompleted: "/images/art/notif-completed.webp",
};

const themeArt: Partial<Record<ResolvedAppTheme, Partial<Record<AppArtName, string>>>> = {
  ocean: {
    hero: "/images/art/ocean-hero.webp",
    heroMobile: "/images/art/ocean-hero-mobile.webp",
    calm: "/images/art/ocean-calm.webp",
    portrait: "/images/art/ocean-portrait.webp",
    path: "/images/art/ocean-path.webp",
    sapling: "/images/art/ocean-sapling.webp",
    saplingGlow: "/images/art/ocean-sapling-glow.webp",
    saplingGlowSm: "/images/art/ocean-sapling-glow-sm.webp",
    notifBreak: "/images/art/ocean-notif-break.webp",
    notifCompleted: "/images/art/ocean-notif-completed.webp",
  },
};

export function appArtSrc(name: AppArtName, theme: ResolvedAppTheme): string {
  return themeArt[theme]?.[name] ?? forestArt[name];
}

/**
 * Phone chrome per theme. Ocean screenshots are 3:5, so the frame uses that
 * aspect; Forest/White/Dark keep the original 9:20 frame.
 */
export const appThemePhone: Record<
  ResolvedAppTheme,
  { aspectClass: string; glow: string; bezel: string }
> = {
  forest: {
    aspectClass: "aspect-[9/20]",
    glow: "rgba(24,200,120,0.24)",
    bezel: "#020c08",
  },
  ocean: {
    aspectClass: "aspect-[3/5]",
    glow: "rgba(79,227,208,0.28)",
    bezel: "#02121f",
  },
  white: {
    aspectClass: "aspect-[9/20]",
    glow: "rgba(24,200,120,0.24)",
    bezel: "#020c08",
  },
  dark: {
    aspectClass: "aspect-[9/20]",
    glow: "rgba(24,200,120,0.24)",
    bezel: "#020c08",
  },
};

/** Mirrors ThemeChoice.resolve in the app: SYSTEM → White / Dark. */
export function resolveSystemTheme(systemDark: boolean): ResolvedAppTheme {
  return systemDark ? "dark" : "white";
}
