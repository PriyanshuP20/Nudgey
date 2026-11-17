"use client";

import { useRef } from "react";
import { motion, useReducedMotion, useScroll, useTransform } from "motion/react";
import {
  Bell,
  Clock3,
  Heart,
  Home,
  MessageCircle,
  MousePointerClick,
  Play,
  RefreshCw,
  Search,
  Send,
  User,
} from "lucide-react";
import { SectionHeading } from "@/components/ui/section-heading";
import { PhoneFrame } from "@/components/ui/phone-frame";
import { cn } from "@/lib/utils";

const signs = [
  {
    icon: MousePointerClick,
    title: "It opens before you decide.",
    copy: "The feed lives one thumb-tap away, waiting in the same familiar place.",
  },
  {
    icon: RefreshCw,
    title: "The end never arrives.",
    copy: "There is always another post, another video, another reason to stay.",
  },
  {
    icon: Clock3,
    title: "The moment quietly passes.",
    copy: "The walk, the page, the evening — they wait a little longer.",
  },
];

const feedCards = [
  {
    gradient: "from-[#17392b] via-[#0d2a1f] to-[#081913]",
    shape: "left-[12%] top-[18%] h-24 w-24 rounded-full bg-lime/15 blur-2xl",
  },
  {
    gradient: "from-[#123043] via-[#0b1f2a] to-[#07130f]",
    shape: "right-[18%] top-[30%] h-20 w-20 rounded-[45%] bg-cyan-300/10 blur-2xl",
  },
  {
    gradient: "from-[#2b2114] via-[#1b1710] to-[#0a100c]",
    shape: "left-[38%] top-[22%] h-16 w-16 rounded-full bg-amber-300/10 blur-xl",
  },
];

function FeedScreen() {
  return (
    <div className="absolute inset-0 overflow-hidden bg-[#050c09]">
      <div className="flex items-center justify-between px-5 pt-3 text-[0.52rem] font-medium text-white/50">
        <span>9:41</span>
        <span className="flex items-center gap-1">
          <span className="flex items-end gap-[2px]" aria-hidden="true">
            <span className="h-1 w-[2px] rounded-sm bg-white/50" />
            <span className="h-1.5 w-[2px] rounded-sm bg-white/50" />
            <span className="h-2 w-[2px] rounded-sm bg-white/50" />
            <span className="h-2.5 w-[2px] rounded-sm bg-white/50" />
          </span>
          <span className="ml-1 h-2 w-4 rounded-[3px] border border-white/40 p-[1px]">
            <span className="block h-full w-2/3 rounded-[1px] bg-white/45" />
          </span>
        </span>
      </div>

      <div className="mt-4 flex items-center justify-between px-5">
        <span className="font-display text-[1.2rem] font-bold tracking-[-0.04em] text-white/90">
          For you
        </span>
        <span className="flex items-center gap-3 text-white/35">
          <Search className="h-3.5 w-3.5" strokeWidth={1.7} aria-hidden="true" />
          <Bell className="h-3.5 w-3.5" strokeWidth={1.7} aria-hidden="true" />
        </span>
      </div>

      <div className="mt-3 h-px bg-white/[0.07]" />

      <div className="relative mt-3 h-[calc(100%-6.5rem)] overflow-hidden">
        <div className="animate-feed-scroll space-y-3 px-4">
          {[0, 1, 2, 3, 4, 5].map((index) => {
            const card = feedCards[index % feedCards.length];
            return (
              <div
                key={index}
                className="rounded-xl border border-white/[0.06] bg-white/[0.028] p-3"
              >
                <div className="flex items-center gap-2">
                  <div className="h-6 w-6 rounded-full bg-[linear-gradient(135deg,#1d5b3f,#d0f477)] opacity-80" />
                  <div className="h-1.5 w-16 rounded-full bg-white/20" />
                  <div className="ml-auto flex gap-[3px]">
                    <span className="h-[3px] w-[3px] rounded-full bg-white/40" />
                    <span className="h-[3px] w-[3px] rounded-full bg-white/40" />
                    <span className="h-[3px] w-[3px] rounded-full bg-white/40" />
                  </div>
                </div>
                <div
                  className={cn(
                    "relative mt-2.5 aspect-[4/3] overflow-hidden rounded-lg bg-gradient-to-br",
                    card.gradient,
                  )}
                >
                  <div className={cn("absolute blur-2xl", card.shape)} />
                  <div className="absolute inset-0 bg-[linear-gradient(115deg,rgba(255,255,255,0.08),transparent_45%)]" />
                  {index % 3 === 1 && (
                    <span className="absolute left-1/2 top-1/2 grid h-8 w-8 -translate-x-1/2 -translate-y-1/2 place-items-center rounded-full border border-white/20 bg-black/20 backdrop-blur-sm">
                      <Play className="h-3 w-3 fill-white/70 text-white/70" aria-hidden="true" />
                    </span>
                  )}
                </div>
                <div className="mt-2.5 flex items-center gap-3 text-white/35">
                  <Heart className="h-3.5 w-3.5" strokeWidth={1.6} aria-hidden="true" />
                  <MessageCircle className="h-3.5 w-3.5" strokeWidth={1.6} aria-hidden="true" />
                  <Send className="h-3.5 w-3.5" strokeWidth={1.6} aria-hidden="true" />
                </div>
                <div className="mt-2 h-1.5 w-3/4 rounded-full bg-white/14" />
                <div className="mt-1.5 h-1.5 w-1/2 rounded-full bg-white/[0.09]" />
              </div>
            );
          })}
        </div>
        <div className="pointer-events-none absolute inset-x-0 bottom-0 h-24 bg-gradient-to-t from-[#050c09] via-[#050c09]/80 to-transparent" />
      </div>

      <div className="absolute inset-x-0 bottom-0 flex items-center justify-around border-t border-white/[0.06] bg-[#07110d]/95 px-5 py-3 text-white/30">
        <Home className="h-4 w-4 text-white/60" strokeWidth={1.7} aria-hidden="true" />
        <Search className="h-4 w-4" strokeWidth={1.7} aria-hidden="true" />
        <span className="grid h-6 w-6 place-items-center rounded-md border border-white/15">
          <Play className="h-2.5 w-2.5 fill-white/50 text-white/50" aria-hidden="true" />
        </span>
        <Heart className="h-4 w-4" strokeWidth={1.7} aria-hidden="true" />
        <User className="h-4 w-4" strokeWidth={1.7} aria-hidden="true" />
      </div>
    </div>
  );
}

export function Problem() {
  const ref = useRef<HTMLElement>(null);
  const reduceMotion = useReducedMotion();
  const { scrollYProgress } = useScroll({
    target: ref,
    offset: ["start end", "end start"],
  });

  const phoneY = useTransform(scrollYProgress, [0, 1], [50, -40]);
  const phoneRotate = useTransform(scrollYProgress, [0, 1], [-2.5, 2.5]);
  const notificationY = useTransform(scrollYProgress, [0, 1], [25, -60]);
  const notificationY2 = useTransform(scrollYProgress, [0, 1], [-30, 35]);

  return (
    <section
      ref={ref}
      id="problem"
      className="relative isolate overflow-hidden bg-canvas-deep py-24 sm:py-32 lg:py-40"
    >
      <div
        aria-hidden="true"
        className="site-grid absolute inset-0"
      />
      <div
        aria-hidden="true"
        className="absolute -left-40 top-1/4 h-[36rem] w-[36rem] rounded-full bg-emerald/[0.055] blur-[120px]"
      />
      <div
        aria-hidden="true"
        className="absolute -right-32 bottom-0 h-[30rem] w-[30rem] rounded-full bg-lime/[0.035] blur-[110px]"
      />
      <div className="noise-overlay" aria-hidden="true" />

      <div className="container-x relative">
        <div className="grid items-center gap-20 lg:grid-cols-[0.92fr_1.08fr] lg:gap-16 xl:gap-24">
          <div className="max-w-xl">
            <SectionHeading
              eyebrow="01 — The noise"
              title={
                <>
                  Somehow, five minutes
                  <br className="hidden sm:block" /> became an hour.
                </>
              }
              copy="It is not a willpower problem. The feed is simply very good at its job: keeping you there for one more."
            />

            <div className="mt-10 space-y-0 border-t border-white/8">
              {signs.map((sign) => {
                const Icon = sign.icon;
                return (
                  <div
                    key={sign.title}
                    className="grid grid-cols-[2.25rem_1fr] gap-4 border-b border-white/8 py-5"
                  >
                    <span className="mt-0.5 grid h-8 w-8 place-items-center rounded-full border border-white/10 bg-white/[0.035] text-sage">
                      <Icon className="h-3.5 w-3.5" strokeWidth={1.7} aria-hidden="true" />
                    </span>
                    <div>
                      <p className="font-display text-[1rem] font-semibold tracking-[-0.02em] text-cream/90">
                        {sign.title}
                      </p>
                      <p className="mt-1 text-[0.83rem] leading-relaxed text-sage-dim">
                        {sign.copy}
                      </p>
                    </div>
                  </div>
                );
              })}
            </div>

            <blockquote className="mt-8 border-l border-lime/40 pl-5">
              <p className="font-display text-[1.15rem] font-semibold leading-snug tracking-[-0.025em] text-cream/85">
                There is nothing wrong with you. You are just giving a very
                persuasive feed your full attention.
              </p>
            </blockquote>
          </div>

          <motion.div
            style={
              reduceMotion
                ? undefined
                : { y: phoneY, rotate: phoneRotate }
            }
            className="relative mx-auto w-full max-w-[34rem] px-6 sm:px-10 lg:px-4"
          >
            <div
              aria-hidden="true"
              className="absolute left-1/2 top-1/2 h-[85%] w-[85%] -translate-x-1/2 -translate-y-1/2 rounded-full bg-[radial-gradient(ellipse_at_center,rgba(24,200,120,0.16),transparent_65%)] blur-3xl"
            />

            <div className="relative mx-auto w-[60%] max-w-[16rem] sm:w-[54%] sm:max-w-[17rem]">
              <PhoneFrame glow={false} className="opacity-95">
                <FeedScreen />
              </PhoneFrame>

              <div className="pointer-events-none absolute -inset-8 rounded-[3rem] border border-white/[0.04]" />

              <motion.div
                style={reduceMotion ? undefined : { y: notificationY }}
                className="glass absolute -left-[36%] top-[18%] w-[10.5rem] -rotate-3 rounded-xl p-3 sm:-left-[44%] sm:w-[12rem] sm:p-3.5"
              >
                <div className="flex items-center gap-2">
                  <span className="grid h-6 w-6 place-items-center rounded-full bg-white/8 text-cream/70">
                    <MessageCircle className="h-3 w-3" strokeWidth={1.8} aria-hidden="true" />
                  </span>
                  <div className="flex-1">
                    <p className="text-[0.66rem] font-semibold leading-tight text-cream/90">
                      New message
                    </p>
                    <p className="mt-0.5 text-[0.58rem] text-sage-dim">
                      from a friend
                    </p>
                  </div>
                  <span className="h-1.5 w-1.5 rounded-full bg-lime" />
                </div>
              </motion.div>

              <motion.div
                style={reduceMotion ? undefined : { y: notificationY2 }}
                className="glass absolute -right-[30%] top-[42%] w-[10rem] rotate-3 rounded-xl p-3 sm:-right-[38%] sm:w-[11rem] sm:p-3.5"
              >
                <div className="flex items-center gap-2">
                  <span className="grid h-6 w-6 place-items-center rounded-full bg-lime/15 text-lime">
                    <Bell className="h-3 w-3" strokeWidth={1.8} aria-hidden="true" />
                  </span>
                  <div>
                    <p className="text-[0.66rem] font-semibold leading-tight text-cream/90">
                      12 new notifications
                    </p>
                    <p className="mt-0.5 text-[0.58rem] text-sage-dim">
                      while you were here
                    </p>
                  </div>
                </div>
              </motion.div>

              <motion.div
                style={reduceMotion ? undefined : { y: notificationY }}
                className="glass absolute -right-[24%] bottom-[12%] w-[9.5rem] -rotate-2 rounded-xl p-3 sm:-right-[28%] sm:w-[10.5rem]"
              >
                <p className="text-[0.64rem] font-semibold leading-snug text-cream/90">
                  Just one more?
                </p>
                <div className="mt-2 h-1.5 overflow-hidden rounded-full bg-white/10">
                  <div className="h-full w-[82%] rounded-full meter-fill" />
                </div>
                <p className="mt-1.5 text-[0.55rem] uppercase tracking-[0.14em] text-sage-dim">
                  The feed never ends
                </p>
              </motion.div>
            </div>

            <p className="relative mt-10 text-center text-[0.68rem] uppercase tracking-[0.2em] text-sage-dim">
              The endless scroll, illustrated
            </p>
          </motion.div>
        </div>

        <div className="mx-auto mt-24 flex max-w-xl flex-col items-center text-center sm:mt-32">
          <span
            aria-hidden="true"
            className="h-14 w-px bg-gradient-to-b from-transparent via-lime/35 to-lime/60"
          />
          <p className="mt-6 font-display text-[1.35rem] font-semibold tracking-[-0.03em] text-cream/85 sm:text-[1.55rem]">
            You do not need more willpower.
            <br />
            <span className="text-sage">You need a better moment to choose.</span>
          </p>
        </div>
      </div>
    </section>
  );
}
