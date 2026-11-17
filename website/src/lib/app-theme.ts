export type AppThemeChoice = "system" | "forest" | "white" | "dark";
export type ResolvedAppTheme = Exclude<AppThemeChoice, "system">;

export type AppScreenKey =
  | "home"
  | "focus"
  | "activities"
  | "missions"
  | "progress"
  | "streak"
  | "notifications";

export const appThemeChoices: AppThemeChoice[] = [
  "system",
  "forest",
  "white",
  "dark",
];

export const appThemeLabels: Record<AppThemeChoice, string> = {
  system: "System",
  forest: "Forest",
  white: "White",
  dark: "Dark",
};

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

/** Mirrors ThemeChoice.resolve in the app: SYSTEM → White / Dark. */
export function resolveSystemTheme(systemDark: boolean): ResolvedAppTheme {
  return systemDark ? "dark" : "white";
}
