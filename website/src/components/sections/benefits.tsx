"use client";

import Image from "next/image";
import { motion, useReducedMotion } from "motion/react";
import { useAppTheme } from "@/components/app-theme";
import { appArtSrc } from "@/lib/app-theme";
import {
  CalendarDays,
  Flame,
  Sprout,
  Target,
  Timer,
  TrendingUp,
} from "lucide-react";
import { benefits } from "@/lib/site";
import { SectionHeading } from "@/components/ui/section-heading";
import { Reveal } from "@/components/ui/reveal";
import { ParallaxPhone } from "@/components/ui/parallax-phone";

const benefitIcons = {
  timer: Timer,
  calendar: CalendarDays,
  target: Target,
  sprout: Sprout,
} as const;

export function Benefits() {
  const reduceMotion = useReducedMotion();
  const { resolved } = useAppTheme();

  return (
    <section
      id="benefits"
      className="relative isolate overflow-hidden bg-canvas py-24 sm:py-32 lg:py-40"
    >
      <div aria-hidden="true" className="benefits-photo-wrap absolute inset-0">
        <Image
          src={appArtSrc("calm", resolved)}
          alt=""
          fill
          sizes="100vw"
          className="benefits-photo object-cover object-[center_60%]"
        />
      </div>
      <div aria-hidden="true" className="benefits-scrim absolute inset-0" />
      <div
        aria-hidden="true"
        className="absolute left-[8%] top-[20%] h-[30rem] w-[30rem] rounded-full bg-emerald/[0.05] blur-[110px]"
      />
      <div className="noise-overlay" aria-hidden="true" />

      <div className="container-x relative">
        <SectionHeading
          eyebrow="07 — The benefits"
          title={
            <>
              Celebrate the
              <br className="hidden sm:block" /> little wins.
            </>
          }
          copy="Not a leaderboard. Not a score to protect. Just a clear, honest view of the time you gave back to yourself."
          className="max-w-2xl"
        />

        <div className="mt-16 grid gap-14 lg:grid-cols-[1fr_1.02fr] lg:items-start lg:gap-20">
          <div className="grid gap-x-10 gap-y-8 sm:grid-cols-2">
            {benefits.map((benefit, index) => {
              const Icon = benefitIcons[benefit.icon];

              return (
                <Reveal key={benefit.title} delay={index * 0.06}>
                  <div className="border-t border-white/10 pt-5">
                    <div className="flex items-center gap-3">
                      <span className="grid h-8 w-8 place-items-center rounded-full border border-lime/15 bg-lime/[0.06] text-lime">
                        <Icon className="h-3.5 w-3.5" strokeWidth={1.7} aria-hidden="true" />
                      </span>
                      <h3 className="font-display text-[1.08rem] font-semibold tracking-[-0.025em] text-cream">
                        {benefit.title}
                      </h3>
                    </div>
                    <p className="mt-3 text-[0.85rem] leading-relaxed text-sage">
                      {benefit.description}
                    </p>
                  </div>
                </Reveal>
              );
            })}

            <Reveal delay={0.3} className="sm:col-span-2">
              <div className="mt-2 flex items-start gap-3 rounded-2xl border border-lime/12 bg-lime/[0.035] px-4 py-4">
                <TrendingUp className="mt-0.5 h-4 w-4 shrink-0 text-lime/80" strokeWidth={1.7} aria-hidden="true" />
                <p className="text-[0.78rem] leading-relaxed text-sage">
                  <span className="font-semibold text-cream/85">Measured, not exaggerated.</span>{" "}
                  Focus time comes from completed sessions. When there is no
                  prior data to compare against, Nudgey says so.
                </p>
              </div>
            </Reveal>
          </div>

          <div className="relative mx-auto min-h-[38rem] w-full max-w-[38rem] lg:min-h-[42rem]">
            <div
              aria-hidden="true"
              className="absolute left-[8%] top-[4%] h-[28rem] w-[28rem] rounded-full bg-[radial-gradient(ellipse_at_center,rgba(208,244,119,0.12),transparent_65%)] blur-3xl"
            />
            <div className="absolute right-0 top-0 w-[54%] max-w-[16rem]">
              <ParallaxPhone
                screen="streak"
                alt="Nudgey Progress streak calendar and consistency milestones"
                distance={32}
                rotate={2}
                sizes="(max-width: 1024px) 54vw, 320px"
              />
            </div>

            <motion.div
              initial={reduceMotion ? false : { opacity: 0, y: 20 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true, margin: "-80px" }}
              transition={{ duration: 0.8, ease: [0.16, 1, 0.3, 1] }}
              className="glass-deep absolute bottom-[4%] left-0 w-[74%] max-w-[19rem] -rotate-2 overflow-hidden rounded-[1.75rem]"
            >
              <div className="relative h-[9.5rem] overflow-hidden bg-[radial-gradient(ellipse_at_60%_45%,rgba(208,244,119,0.2),transparent_65%)]">
                <Image
                  src={appArtSrc("saplingGlow", resolved)}
                  alt=""
                  fill
                  sizes="300px"
                  className="object-contain object-bottom drop-shadow-[0_0_30px_rgba(208,244,119,0.2)]"
                />
                <div className="absolute inset-x-0 bottom-0 h-20 bg-gradient-to-t from-canvas-deep to-transparent" />
              </div>
              <div className="relative p-5 pt-1">
                <div className="flex items-center justify-between gap-3">
                  <div>
                    <p className="font-display text-[1.08rem] font-semibold tracking-[-0.03em] text-cream">
                      Your Focus Tree
                    </p>
                    <p className="mt-0.5 text-[0.66rem] text-sage-dim">
                      Grows with every focused moment.
                    </p>
                  </div>
                  <span className="rounded-full border border-lime/20 bg-lime/10 px-2.5 py-1 text-[0.55rem] font-semibold uppercase tracking-[0.12em] text-lime">
                    Level 1
                  </span>
                </div>
                <div className="mt-4 flex items-center gap-2.5">
                  <Flame className="h-3.5 w-3.5 text-lime/80" strokeWidth={1.7} aria-hidden="true" />
                  <div className="h-1 flex-1 overflow-hidden rounded-full bg-white/10">
                    <div className="h-full w-[22%] rounded-full meter-fill" />
                  </div>
                  <span className="text-[0.58rem] font-medium text-sage-dim">Seedling</span>
                </div>
                <p className="mt-3 text-[0.6rem] leading-relaxed text-sage-dim">
                  There is no perfect pace. Just your pace.
                </p>
              </div>
            </motion.div>

            <div className="glass absolute bottom-[10%] right-[2%] hidden w-[10.5rem] rotate-3 rounded-2xl p-4 sm:block">
              <p className="text-[0.58rem] font-semibold uppercase tracking-[0.16em] text-sage-dim">
                Daily intention
              </p>
              <p className="mt-2 font-display text-[0.95rem] font-semibold leading-snug text-cream">
                A little more you.
              </p>
              <div className="mt-3 flex gap-1.5">
                <span className="h-1.5 flex-1 rounded-full bg-lime/70" />
                <span className="h-1.5 flex-1 rounded-full bg-white/10" />
                <span className="h-1.5 flex-1 rounded-full bg-white/10" />
              </div>
            </div>
          </div>
        </div>

        <Reveal delay={0.1}>
          <blockquote className="mx-auto mt-20 max-w-3xl text-center">
            <p className="font-display text-[1.5rem] font-semibold leading-snug tracking-[-0.035em] text-cream/85 sm:text-[1.8rem]">
              &ldquo;You do not need a perfect week.
              <span className="text-lime"> You need a way back.</span>&rdquo;
            </p>
          </blockquote>
        </Reveal>
      </div>
    </section>
  );
}
