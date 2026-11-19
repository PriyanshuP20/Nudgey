"use client";

import { useRef, useState } from "react";
import Image from "next/image";
import { AnimatePresence, motion, useReducedMotion } from "motion/react";
import { useAppTheme } from "@/components/app-theme";
import { appArtSrc } from "@/lib/app-theme";
import { ArrowDown, Bell, Clock3, Leaf, Sprout } from "lucide-react";
import { approachSteps } from "@/lib/site";
import { SectionHeading } from "@/components/ui/section-heading";
import { ThemedPhoneFrame } from "@/components/ui/themed-phone-frame";
import { cn } from "@/lib/utils";

const stepIcons = {
  bell: Bell,
  timer: Clock3,
  leaf: Leaf,
  sprout: Sprout,
} as const;

export function Approach() {
  const [activeIndex, setActiveIndex] = useState(0);
  const reduceMotion = useReducedMotion();
  const { resolved } = useAppTheme();
  const tabRefs = useRef<Array<HTMLButtonElement | null>>([]);
  const activeStep = approachSteps[activeIndex];
  const ActiveIcon = stepIcons[activeStep.icon];

  const handleKeyDown = (event: React.KeyboardEvent, index: number) => {
    let nextIndex = index;

    if (event.key === "ArrowDown" || event.key === "ArrowRight") {
      nextIndex = (index + 1) % approachSteps.length;
    } else if (event.key === "ArrowUp" || event.key === "ArrowLeft") {
      nextIndex = (index - 1 + approachSteps.length) % approachSteps.length;
    } else if (event.key === "Home") {
      nextIndex = 0;
    } else if (event.key === "End") {
      nextIndex = approachSteps.length - 1;
    } else {
      return;
    }

    event.preventDefault();
    setActiveIndex(nextIndex);
    tabRefs.current[nextIndex]?.focus();
  };

  return (
    <section
      id="approach"
      className="relative isolate overflow-hidden border-y border-white/[0.05] bg-canvas-mid py-24 sm:py-32 lg:py-40"
    >
      <div
        aria-hidden="true"
        className="absolute -left-52 top-0 h-[46rem] w-[46rem] rounded-full bg-emerald/[0.06] blur-[130px]"
      />
      <div
        aria-hidden="true"
        className="absolute right-0 top-1/3 h-[30rem] w-[24rem] rounded-full bg-lime/[0.035] blur-[110px]"
      />

      <div className="container-x relative">
        <div className="flex flex-col gap-6 lg:flex-row lg:items-end lg:justify-between">
          <SectionHeading
            eyebrow="03 — The Nudgey way"
            title={
              <>
                One small nudge can
                <br className="hidden sm:block" /> change your day.
              </>
            }
            copy="A supportive loop, not a strict rulebook. Nudgey helps you notice the moment, make a different choice, and let the good parts add up."
            className="max-w-2xl"
          />
          <div className="hidden items-center gap-2 text-[0.65rem] font-semibold uppercase tracking-[0.2em] text-sage-dim lg:flex">
            <span>Select a step</span>
            <ArrowDown className="h-3.5 w-3.5 text-lime/60" aria-hidden="true" />
          </div>
        </div>

        <div className="mt-14 grid gap-10 lg:grid-cols-[1.02fr_0.98fr] lg:gap-16 xl:gap-24">
          <div className="order-2 lg:order-1 lg:pt-4">
            <div
              role="tablist"
              aria-label="The four steps of a Nudgey moment"
              aria-orientation="vertical"
              className="border-t border-white/8"
            >
              {approachSteps.map((step, index) => {
                const Icon = stepIcons[step.icon];
                const isActive = index === activeIndex;

                return (
                  <button
                    key={step.id}
                    ref={(element) => {
                      tabRefs.current[index] = element;
                    }}
                    type="button"
                    role="tab"
                    id={`approach-tab-${step.id}`}
                    aria-selected={isActive}
                    aria-controls="approach-panel"
                    tabIndex={isActive ? 0 : -1}
                    onClick={() => setActiveIndex(index)}
                    onKeyDown={(event) => handleKeyDown(event, index)}
                    className="group relative block w-full border-b border-white/8 py-6 text-left sm:py-7"
                  >
                    <span
                      aria-hidden="true"
                      className={cn(
                        "absolute left-0 top-0 h-px meter-fill transition-all duration-500",
                        isActive ? "w-full opacity-100" : "w-0 opacity-0",
                      )}
                    />
                    <div className="flex items-start gap-5">
                      <span
                        className={cn(
                          "mt-1 font-display text-[0.7rem] font-bold tabular-nums tracking-[0.08em] transition-colors duration-300",
                          isActive ? "text-lime" : "text-sage-dim",
                        )}
                      >
                        {step.number}
                      </span>
                      <div className="flex-1">
                        <div className="flex items-center gap-3">
                          <span
                            className={cn(
                              "grid h-8 w-8 shrink-0 place-items-center rounded-full border transition-all duration-300",
                              isActive
                                ? "border-lime/25 bg-lime/10 text-lime"
                                : "border-white/8 bg-white/[0.025] text-sage-dim group-hover:text-sage",
                            )}
                          >
                            <Icon className="h-3.5 w-3.5" strokeWidth={1.7} aria-hidden="true" />
                          </span>
                          <h3
                            className={cn(
                              "font-display text-[1.2rem] font-bold tracking-[-0.035em] transition-colors duration-300 sm:text-[1.35rem]",
                              isActive
                                ? "text-cream"
                                : "text-cream/50 group-hover:text-cream/80",
                            )}
                          >
                            {step.title}
                          </h3>
                        </div>
                        <AnimatePresence initial={false}>
                          {isActive && (
                            <motion.div
                              initial={reduceMotion ? false : { height: 0, opacity: 0 }}
                              animate={{ height: "auto", opacity: 1 }}
                              exit={reduceMotion ? undefined : { height: 0, opacity: 0 }}
                              transition={{ duration: 0.4, ease: [0.16, 1, 0.3, 1] }}
                              className="overflow-hidden"
                            >
                              <p className="mt-3 max-w-md pl-11 text-[0.88rem] leading-relaxed text-sage">
                                {step.description}
                              </p>
                            </motion.div>
                          )}
                        </AnimatePresence>
                      </div>
                    </div>
                  </button>
                );
              })}
            </div>

            <p className="mt-6 pl-11 text-[0.72rem] leading-relaxed text-sage-dim">
              No guilt. No streak punishment. Start again whenever you need to.
            </p>
          </div>

          <div
            id="approach-panel"
            role="tabpanel"
            aria-labelledby={`approach-tab-${activeStep.id}`}
            className="relative order-1 lg:order-2 lg:sticky lg:top-28"
          >
            <div
              data-on-dark
              className="product-stage relative overflow-hidden rounded-[2.25rem] border border-white/8 p-5 shadow-[0_40px_120px_-40px_rgba(0,0,0,0.9)] sm:p-8"
            >
              <div
                aria-hidden="true"
                className="absolute inset-0 opacity-30"
              >
                <Image
                  src={appArtSrc("portrait", resolved)}
                  alt=""
                  fill
                  sizes="(max-width: 1024px) 100vw, 40vw"
                  className="object-cover object-center [filter:saturate(.75)]"
                />
              </div>
              <div
                aria-hidden="true"
                className="absolute inset-0 bg-[linear-gradient(180deg,rgba(4,17,12,0.5),rgba(4,17,12,0.45)_40%,rgba(4,17,12,0.92))]"
              />
              <div className="noise-overlay" aria-hidden="true" />

              <span
                aria-hidden="true"
                className="absolute -left-2 -top-8 font-display text-[10rem] font-extrabold leading-none tracking-[-0.08em] text-white/[0.035] sm:text-[13rem]"
              >
                {activeStep.number}
              </span>

              <div className="relative flex min-h-[30rem] flex-col items-center justify-center py-4 sm:min-h-[35rem]">
                <div className="relative w-[50%] max-w-[14rem]">
                  <AnimatePresence mode="wait" initial={false}>
                    <motion.div
                      key={activeStep.id}
                      initial={reduceMotion ? false : { opacity: 0, y: 18, scale: 0.985 }}
                      animate={{ opacity: 1, y: 0, scale: 1 }}
                      exit={reduceMotion ? undefined : { opacity: 0, y: -14, scale: 0.99 }}
                      transition={{ duration: 0.5, ease: [0.16, 1, 0.3, 1] }}
                    >
                      <ThemedPhoneFrame
                        screen={activeStep.screenKey}
                        alt={activeStep.screenAlt}
                        sizes="(max-width: 1024px) 40vw, 280px"
                      />
                    </motion.div>
                  </AnimatePresence>
                </div>

                <AnimatePresence mode="wait" initial={false}>
                  <motion.div
                    key={`badge-${activeStep.id}`}
                    initial={reduceMotion ? false : { opacity: 0, y: 12 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={reduceMotion ? undefined : { opacity: 0, y: -8 }}
                    transition={{ duration: 0.4, ease: [0.16, 1, 0.3, 1] }}
                    className="glass absolute right-0 top-[16%] flex max-w-[11rem] -rotate-2 items-center gap-2.5 rounded-xl px-3 py-2.5 sm:right-2"
                  >
                    <span className="grid h-7 w-7 place-items-center rounded-full bg-lime/12 text-lime">
                      <ActiveIcon className="h-3.5 w-3.5" strokeWidth={1.7} aria-hidden="true" />
                    </span>
                    <span className="text-[0.64rem] font-semibold leading-tight text-cream/90">
                      {activeStep.caption}
                    </span>
                  </motion.div>
                </AnimatePresence>

                <div className="relative mt-8 flex items-center gap-2 rounded-full border border-white/10 bg-forest/60 px-4 py-2 backdrop-blur-md">
                  <span className="h-1.5 w-1.5 rounded-full bg-lime shadow-[0_0_8px_rgba(208,244,119,0.8)]" />
                  <span className="text-[0.62rem] font-semibold uppercase tracking-[0.16em] text-cream/70">
                    Step {activeStep.number} of 04
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
  );
}
