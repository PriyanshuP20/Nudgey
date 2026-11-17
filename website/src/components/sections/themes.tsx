"use client";

import { Check, Leaf, Monitor, Moon, Sun, Waves } from "lucide-react";
import {
  appThemeChoices,
  appThemeLabels,
  type AppThemeChoice,
} from "@/lib/app-theme";
import { useAppTheme } from "@/components/app-theme";
import { SectionHeading } from "@/components/ui/section-heading";
import { Reveal } from "@/components/ui/reveal";
import { ThemedPhoneFrame } from "@/components/ui/themed-phone-frame";
import { cn } from "@/lib/utils";

const themeDescriptions: Record<AppThemeChoice, string> = {
  system: "Follows your device",
  forest: "Deep & grounded",
  ocean: "Fluid & luminous",
  white: "Light & open",
  dark: "Quiet & minimal",
};

const themeSwatches: Record<AppThemeChoice, string> = {
  system: "bg-[linear-gradient(90deg,#F8FAF6_50%,#151817_50%)]",
  forest: "bg-[linear-gradient(135deg,#D0F477,#0B2B20)]",
  ocean: "bg-[linear-gradient(135deg,#8BFFF2,#02121F)]",
  white: "bg-[#F8FAF6]",
  dark: "bg-[#151817]",
};

const themeIcons = {
  system: Monitor,
  forest: Leaf,
  ocean: Waves,
  white: Sun,
  dark: Moon,
} as const;

export function Themes() {
  const { choice, resolved, setChoice } = useAppTheme();
  const resolvedLabel = appThemeLabels[resolved];
  const activeLabel =
    choice === "system" ? `System · ${resolvedLabel}` : resolvedLabel;

  const halo = "theme-halo";

  return (
    <section
      id="themes"
      className="relative isolate overflow-hidden border-t border-white/[0.05] bg-canvas-deep py-24 sm:py-32 lg:py-40"
    >
      <div
        aria-hidden="true"
        className="absolute left-1/2 top-0 h-px w-[70%] -translate-x-1/2 bg-gradient-to-r from-transparent via-white/10 to-transparent"
      />
      <div
        aria-hidden="true"
        className="absolute -left-32 top-1/4 h-[30rem] w-[30rem] rounded-full bg-emerald/[0.045] blur-[120px]"
      />

      <div className="container-x relative">
        <div className="grid gap-14 lg:grid-cols-[0.9fr_1.1fr] lg:items-center lg:gap-16 xl:gap-24">
          <div className="max-w-xl">
            <SectionHeading
              eyebrow="05 — Themes"
              title={
                <>
                  Five moods.
                  <br className="hidden sm:block" /> One calmer you.
                </>
              }
              copy="Themes are not an afterthought in Nudgey. Choose how the whole experience feels — this website and every app screen follow, from your first pause to the world you grow."
            />

            <Reveal delay={0.2}>
              <div
                role="group"
                aria-label="Choose the Nudgey theme"
                className="mt-9 grid grid-cols-2 gap-2.5 sm:max-w-lg sm:grid-cols-3"
              >
                {appThemeChoices.map((option) => {
                  const Icon = themeIcons[option];
                  const active = choice === option;

                  return (
                    <button
                      key={option}
                      type="button"
                      onClick={() => setChoice(option)}
                      aria-pressed={active}
                      aria-label={`Switch the website and app to the ${appThemeLabels[option]} theme`}
                      className={cn(
                        "group relative flex min-h-[6.6rem] flex-col justify-between rounded-2xl border p-4 text-left transition-[background-color,border-color,box-shadow] duration-300",
                        active
                          ? "border-lime/35 bg-lime/[0.065] shadow-[0_18px_50px_-28px_rgba(208,244,119,0.45)]"
                          : "border-white/8 bg-white/[0.018] hover:border-white/16 hover:bg-white/[0.035]",
                      )}
                    >
                      <div className="flex w-full items-center justify-between gap-2">
                        <span className="flex items-center gap-2.5">
                          <span
                            className={cn(
                              "h-3.5 w-3.5 rounded-full border border-white/20 shadow-[0_0_14px_rgba(208,244,119,0.12)]",
                              themeSwatches[option],
                            )}
                            aria-hidden="true"
                          />
                          <span className="font-display text-[0.93rem] font-semibold tracking-[-0.02em] text-cream">
                            {appThemeLabels[option]}
                          </span>
                        </span>
                        <span
                          className={cn(
                            "grid h-6 w-6 place-items-center rounded-full border transition",
                            active
                              ? "border-lime/25 bg-lime/10 text-lime"
                              : "border-white/12 bg-white/[0.03] text-sage group-hover:text-cream",
                          )}
                        >
                          {active ? (
                            <Check className="h-3 w-3" strokeWidth={2.2} aria-hidden="true" />
                          ) : (
                            <Icon className="h-3 w-3" strokeWidth={1.7} aria-hidden="true" />
                          )}
                        </span>
                      </div>
                      <p className="mt-3 text-[0.68rem] leading-snug text-sage">
                        {option === "system" && active
                          ? `Following device · ${resolvedLabel}`
                          : themeDescriptions[option]}
                      </p>
                    </button>
                  );
                })}
              </div>
            </Reveal>

            <Reveal delay={0.28}>
              <p
                role="status"
                aria-live="polite"
                className="mt-5 flex items-start gap-2 text-[0.7rem] text-sage-dim"
              >
                <span className="mt-[0.22rem] h-1.5 w-1.5 shrink-0 rounded-full bg-lime shadow-[0_0_10px_rgba(208,244,119,0.8)]" />
                Previewing the {activeLabel} theme across this website and every app screen.
              </p>
            </Reveal>
          </div>

          <Reveal delay={0.12}>
            <div className="relative">
              <div
                aria-hidden="true"
                className={cn(
                  "absolute left-1/2 top-1/2 h-[80%] w-[80%] -translate-x-1/2 -translate-y-1/2 rounded-full blur-[100px] transition-colors duration-700",
                  halo,
                )}
              />
              <div
                data-on-dark
                className="product-stage relative min-h-[33rem] overflow-hidden rounded-[2.75rem] border border-white/8 p-5 shadow-[0_40px_120px_-40px_rgba(0,0,0,0.9)] sm:min-h-[39rem] sm:p-7"
              >
                <div
                  aria-hidden="true"
                  className="absolute inset-0 bg-[radial-gradient(ellipse_at_72%_34%,rgba(208,244,119,0.08),transparent_55%)]"
                />
                <div className="noise-overlay" aria-hidden="true" />

                <div className="relative z-10 flex items-center justify-between gap-4">
                  <span className="inline-flex items-center gap-2 text-[0.62rem] font-semibold uppercase tracking-[0.2em] text-sage-dim">
                    <span className="h-1.5 w-1.5 rounded-full bg-lime shadow-[0_0_10px_rgba(208,244,119,0.8)]" />
                    Live app preview
                  </span>
                  <span className="rounded-full border border-white/10 bg-white/[0.04] px-3 py-1.5 text-[0.62rem] font-semibold text-cream/75 backdrop-blur-md">
                    {activeLabel}
                  </span>
                </div>

                <div className="relative mt-8 h-[27rem] sm:h-[31rem]">
                  <div className="absolute right-[3%] top-0 w-[53%] max-w-[14rem] sm:right-[5%] sm:max-w-[15rem]">
                    <ThemedPhoneFrame
                      screen="home"
                      alt="Nudgey Home screen showing the selected app theme"
                      sizes="(max-width: 1024px) 45vw, 260px"
                      glow={false}
                    />
                  </div>
                  <div className="absolute bottom-0 left-[2%] w-[38%] max-w-[10.5rem] -rotate-3 sm:left-[4%] sm:max-w-[11rem]">
                    <ThemedPhoneFrame
                      screen="progress"
                      alt="Nudgey Progress screen showing the selected app theme"
                      sizes="(max-width: 1024px) 32vw, 190px"
                      glow={false}
                    />
                  </div>

                  <div
                    aria-hidden="true"
                    className="glass absolute bottom-[13%] right-[3%] hidden w-[9.5rem] -rotate-2 rounded-2xl p-3.5 sm:block"
                  >
                    <p className="text-[0.56rem] font-semibold uppercase tracking-[0.16em] text-sage-dim">
                      One choice
                    </p>
                    <p className="mt-1.5 font-display text-[0.82rem] font-semibold leading-snug text-cream">
                      Every screen follows.
                    </p>
                  </div>
                </div>
              </div>
            </div>
          </Reveal>
        </div>

        <Reveal delay={0.2}>
          <p className="mt-14 max-w-md text-[0.78rem] leading-relaxed text-sage-dim">
            <span className="font-medium text-cream/70">System</span> follows
            your device&apos;s light or dark appearance. Your selection carries
            across this website and the entire Nudgey app.
          </p>
        </Reveal>
      </div>
    </section>
  );
}
