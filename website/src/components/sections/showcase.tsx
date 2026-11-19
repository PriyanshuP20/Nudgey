"use client";

import Image from "next/image";
import type { ElementType } from "react";
import {
  ArrowUpRight,
  Award,
  Bell,
  CalendarDays,
  Check,
  Clock3,
  Leaf,
  ListChecks,
  Sparkles,
  Sprout,
  Target,
  Timer,
} from "lucide-react";
import { SectionHeading } from "@/components/ui/section-heading";
import { Reveal } from "@/components/ui/reveal";
import { ParallaxPhone } from "@/components/ui/parallax-phone";
import { AppThemeSwitcher } from "@/components/app-theme";
import { useAppTheme } from "@/components/app-theme";
import { appArtSrc } from "@/lib/app-theme";
import { cn } from "@/lib/utils";

type Feature = {
  id: string;
  number: string;
  label: string;
  title: string;
  description: string;
  bullets: string[];
  icon: ElementType;
  reverse?: boolean;
};

const features: Feature[] = [
  {
    id: "focus",
    number: "01",
    label: "Focus sessions",
    title: "Twenty-five minutes that are yours.",
    description:
      "Start a focus session from Home, a mission, or a gentle reminder. The timer holds the space — and you can pause, resume, or finish early without judgment.",
    bullets: [
      "A calm, full-screen focus timer",
      "Custom session lengths and break rhythms",
      "Optional Do Not Disturb and ongoing reminder",
    ],
    icon: Timer,
  },
  {
    id: "activities",
    number: "02",
    label: "Mindful activities",
    title: "A better next step than opening the feed.",
    description:
      "When focus is not the answer, try something instead. Choose from a curated library of real-world activities across Move, Create, Unwind, Learn, and Connect.",
    bullets: [
      "Ten small activities, from five minutes upward",
      "Search, filters, favorites, and saved picks",
      "Timed sessions that end with a gentle completion",
    ],
    icon: Leaf,
    reverse: true,
  },
  {
    id: "missions",
    number: "03",
    label: "Missions",
    title: "Small wins, made visible.",
    description:
      "Daily, weekly, and special missions turn healthy habits into something you can actually finish. Earn XP, level up, and let the small stuff add up.",
    bullets: [
      "Missions for focus, breaks, and healthier habits",
      "XP, levels, and rewards for real progress",
      "Step-by-step guidance and a direct Start Focus action",
    ],
    icon: ListChecks,
  },
  {
    id: "progress",
    number: "04",
    label: "Progress",
    title: "See the quiet progress add up.",
    description:
      "Focus time, sessions, streaks, and goals — all in one honest view. Every number comes from completed sessions, never from inflated estimates.",
    bullets: [
      "Focus time and session charts by week or month",
      "Streak calendar, milestones, and daily goals",
      "A Focus Tree that grows through stages with you",
    ],
    icon: Target,
    reverse: true,
  },
  {
    id: "nudges",
    number: "05",
    label: "Nudges",
    title: "A nudge, not a nag.",
    description:
      "Timely reminders feel like a friend checking in, not another alert to dismiss. Choose what you hear about, and change your mind whenever you like.",
    bullets: [
      "Permission-aware notifications you opt into",
      "A gentle prompt when a mindful break might help",
      "Start focus, or dismiss — no guilt either way",
    ],
    icon: Bell,
  },
];

function FeatureCopy({ feature }: { feature: Feature }) {
  const Icon = feature.icon;

  return (
    <div className="max-w-xl">
      <Reveal>
        <div className="flex items-center gap-3">
          <span className="grid h-9 w-9 place-items-center rounded-full border border-lime/18 bg-lime/[0.07] text-lime">
            <Icon className="h-4 w-4" strokeWidth={1.7} aria-hidden="true" />
          </span>
          <span className="text-[0.68rem] font-semibold uppercase tracking-[0.2em] text-lime/85">
            {feature.number} — {feature.label}
          </span>
        </div>
      </Reveal>
      <Reveal delay={0.08}>
        <h3 className="display-lg mt-6">{feature.title}</h3>
      </Reveal>
      <Reveal delay={0.16}>
        <p className="copy-base mt-5 max-w-lg text-[0.98rem]">{feature.description}</p>
      </Reveal>
      <Reveal delay={0.22}>
        <ul className="mt-7 space-y-3.5">
          {feature.bullets.map((bullet) => (
            <li key={bullet} className="flex items-start gap-3 text-[0.86rem] leading-relaxed text-sage">
              <span className="mt-0.5 grid h-4 w-4 shrink-0 place-items-center rounded-full border border-lime/25 bg-lime/[0.08] text-lime">
                <Check className="h-2.5 w-2.5" strokeWidth={2.5} aria-hidden="true" />
              </span>
              {bullet}
            </li>
          ))}
        </ul>
      </Reveal>
      <Reveal delay={0.3}>
        <a
          href="#how-it-works"
          className="group mt-8 inline-flex items-center gap-2 text-[0.8rem] font-semibold text-cream/80 transition hover:text-lime"
        >
          See how it fits into your day
          <ArrowUpRight
            className="h-3.5 w-3.5 text-lime/70 transition-transform duration-300 group-hover:-translate-y-0.5 group-hover:translate-x-0.5"
            strokeWidth={1.8}
            aria-hidden="true"
          />
        </a>
      </Reveal>
    </div>
  );
}

function FocusVisual() {
  return (
    <div className="relative mx-auto min-h-[34rem] w-full max-w-[34rem] sm:min-h-[40rem]">
      <div
        aria-hidden="true"
        className="absolute left-1/2 top-1/2 h-[24rem] w-[24rem] -translate-x-1/2 -translate-y-1/2 rounded-full border border-emerald/15 sm:h-[32rem] sm:w-[32rem]"
      />
      <div
        aria-hidden="true"
        className="absolute left-1/2 top-1/2 h-[18rem] w-[18rem] -translate-x-1/2 -translate-y-1/2 rounded-full border border-lime/10 sm:h-[24rem] sm:w-[24rem]"
      />
      <div
        aria-hidden="true"
        className="absolute left-1/2 top-1/2 h-[12rem] w-[12rem] -translate-x-1/2 -translate-y-1/2 rounded-full bg-emerald/10 blur-[70px] sm:h-[16rem] sm:w-[16rem]"
      />
      <span
        aria-hidden="true"
        className="absolute left-[12%] top-[20%] h-1.5 w-1.5 rounded-full bg-lime shadow-[0_0_16px_rgba(208,244,119,0.9)]"
      />
      <span
        aria-hidden="true"
        className="absolute bottom-[22%] right-[10%] h-1 w-1 rounded-full bg-emerald shadow-[0_0_14px_rgba(24,200,120,0.9)]"
      />

      <div className="relative mx-auto w-[54%] max-w-[15.5rem]">
        <ParallaxPhone
          screen="focus"
          alt="Nudgey focus session in progress, with a countdown timer and ocean background"
          distance={32}
          rotate={1}
          sizes="(max-width: 1024px) 52vw, 320px"
        />
      </div>

      <div className="glass absolute left-0 top-[18%] hidden w-[10.5rem] -rotate-3 rounded-2xl p-4 sm:-left-4 sm:w-[11.5rem] lg:block">
        <div className="flex items-center gap-2">
          <span className="grid h-7 w-7 place-items-center rounded-full bg-lime/12 text-lime">
            <Clock3 className="h-3.5 w-3.5" strokeWidth={1.7} aria-hidden="true" />
          </span>
          <p className="text-[0.62rem] font-semibold uppercase tracking-[0.14em] text-sage-dim">
            Focus time
          </p>
        </div>
        <p className="mt-3 font-display text-[1.9rem] font-bold leading-none tracking-[-0.06em] text-cream">
          25:00
        </p>
        <p className="mt-1.5 text-[0.68rem] text-sage">A little room to breathe.</p>
      </div>

      <div className="glass absolute bottom-[14%] right-0 hidden w-[11.5rem] rotate-2 rounded-2xl p-4 sm:-right-4 lg:block">
        <p className="font-display text-[0.88rem] font-semibold leading-snug text-cream">
          &ldquo;Discipline today, freedom tomorrow.&rdquo;
        </p>
        <div className="mt-3 flex items-center gap-2 text-[0.6rem] font-medium uppercase tracking-[0.14em] text-sage-dim">
          <Leaf className="h-3 w-3 text-lime/70" strokeWidth={1.7} aria-hidden="true" />
          A gentle reminder
        </div>
      </div>
    </div>
  );
}

function ActivityCard({
  image,
  title,
  meta,
  className,
}: {
  image: string;
  title: string;
  meta: string;
  className?: string;
}) {
  return (
    <div
      className={cn(
        "glass overflow-hidden rounded-2xl p-2.5 shadow-[0_30px_70px_-25px_rgba(0,0,0,0.9)]",
        className,
      )}
    >
      <div className="relative h-24 w-full overflow-hidden rounded-xl">
        <Image src={image} alt="" fill sizes="220px" className="object-cover" />
        <div className="absolute inset-0 bg-gradient-to-t from-canvas/60 to-transparent" />
      </div>
      <div className="px-1.5 pb-1 pt-3">
        <p className="text-[0.78rem] font-semibold text-cream">{title}</p>
        <p className="mt-1 text-[0.62rem] text-sage-dim">{meta}</p>
      </div>
    </div>
  );
}

function ActivitiesVisual() {
  const { resolved } = useAppTheme();
  return (
    <div className="relative mx-auto min-h-[34rem] w-full max-w-[34rem] sm:min-h-[40rem]">
      <div
        aria-hidden="true"
        className="absolute inset-y-10 right-0 w-[72%] overflow-hidden rounded-[2rem] border border-white/[0.05] opacity-25"
      >
        <Image
          src={appArtSrc("path", resolved)}
          alt=""
          fill
          sizes="(max-width: 1024px) 70vw, 500px"
          className="object-cover"
        />
        <div className="absolute inset-0 bg-gradient-to-t from-canvas via-transparent to-canvas/30" />
      </div>

      <div className="absolute right-[2%] top-[10%] w-[50%] max-w-[14.5rem] sm:right-[6%]">
        <ParallaxPhone
          screen="activities"
          alt="Nudgey Try something instead screen with a featured mindful walk"
          distance={40}
          rotate={-2}
          sizes="(max-width: 1024px) 44vw, 280px"
        />
      </div>

      <div className="absolute left-0 top-[23%] w-[44%] max-w-[13rem] -rotate-3 sm:left-[2%]">
        <ActivityCard
          image={appArtSrc("path", resolved)}
          title="Go for a walk"
          meta="Move · 5 min · Any time"
        />
      </div>

      <div className="absolute bottom-[12%] left-[8%] w-[42%] max-w-[12rem] rotate-2 sm:left-[14%]">
        <ActivityCard
          image={appArtSrc("sapling", resolved)}
          title="Listen to music"
          meta="Unwind · 10 min · Low energy"
        />
      </div>

      <div className="absolute bottom-[9%] right-[4%] flex items-center gap-2 rounded-full border border-white/10 bg-canvas/70 px-4 py-2 text-[0.65rem] font-semibold uppercase tracking-[0.14em] text-cream/70 backdrop-blur-md">
        <Sparkles className="h-3 w-3 text-lime" strokeWidth={1.7} aria-hidden="true" />
        Real-world resets
      </div>
    </div>
  );
}

function MissionsVisual() {
  const { resolved } = useAppTheme();
  return (
    <div className="relative mx-auto min-h-[34rem] w-full max-w-[34rem] sm:min-h-[40rem]">
      <div
        aria-hidden="true"
        className="absolute right-0 top-[2%] h-[28rem] w-[28rem] rounded-full bg-emerald/[0.07] blur-[90px] sm:h-[34rem] sm:w-[34rem]"
      />
      <Image
        src={appArtSrc("saplingGlowSm", resolved)}
        alt=""
        width={900}
        height={750}
        className="absolute -right-2 top-[4%] w-[30%] max-w-[9rem] drop-shadow-[0_0_45px_rgba(208,244,119,0.22)]"
      />

      <div className="absolute right-[6%] top-[14%] w-[52%] max-w-[15rem]">
        <ParallaxPhone
          screen="missions"
          alt="Nudgey Missions screen with daily missions, XP, and level progress"
          distance={30}
          rotate={1.5}
          sizes="(max-width: 1024px) 48vw, 300px"
        />
      </div>

      <div className="glass absolute left-0 top-[30%] hidden w-[12.5rem] -rotate-2 rounded-2xl p-4 sm:-left-2 lg:block">
        <div className="flex items-center justify-between gap-3">
          <div className="flex items-center gap-2">
            <span className="grid h-7 w-7 place-items-center rounded-full bg-lime/12 text-lime">
              <Award className="h-3.5 w-3.5" strokeWidth={1.7} aria-hidden="true" />
            </span>
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.14em] text-sage-dim">
              Small wins
            </p>
          </div>
          <span className="rounded-full bg-lime px-2 py-0.5 text-[0.58rem] font-bold text-forest">
            +50 XP
          </span>
        </div>
        <p className="mt-3 font-display text-[1.02rem] font-semibold leading-snug text-cream">
          Focus for 25 minutes.
        </p>
        <p className="mt-1 text-[0.68rem] leading-relaxed text-sage-dim">
          One mission at a time.
        </p>
        <div className="mt-3 h-1 overflow-hidden rounded-full bg-white/10">
          <div className="h-full w-[42%] rounded-full meter-fill" />
        </div>
      </div>

      <div className="glass absolute bottom-[12%] left-[6%] hidden w-[10.5rem] rotate-2 rounded-2xl p-3.5 sm:left-[12%] lg:block">
        <div className="flex items-center gap-2">
          <Sprout className="h-4 w-4 text-lime" strokeWidth={1.7} aria-hidden="true" />
          <span className="text-[0.62rem] font-semibold uppercase tracking-[0.14em] text-sage-dim">
            Level 1 · Seedling
          </span>
        </div>
        <div className="mt-3 h-1.5 overflow-hidden rounded-full bg-white/10">
          <div className="h-full w-[18%] rounded-full meter-fill" />
        </div>
        <p className="mt-2 text-[0.6rem] text-sage-dim">Grow at your own pace.</p>
      </div>
    </div>
  );
}

function ProgressVisual() {
  return (
    <div className="relative mx-auto min-h-[35rem] w-full max-w-[36rem] sm:min-h-[42rem]">
      <div
        aria-hidden="true"
        className="absolute inset-0 rounded-[2.5rem] bg-[radial-gradient(ellipse_at_50%_30%,rgba(208,244,119,0.09),transparent_60%)]"
      />
      <div className="absolute right-0 top-0 w-[54%] max-w-[16rem]">
        <ParallaxPhone
          screen="progress"
          alt="Nudgey Progress overview with focus metrics and Focus Tree"
          distance={28}
          rotate={2}
          sizes="(max-width: 1024px) 52vw, 330px"
        />
      </div>

      <div className="absolute bottom-0 left-0 w-[42%] max-w-[12rem] -rotate-3">
        <ParallaxPhone
          screen="streak"
          alt="Nudgey streak calendar showing consistent focus days"
          distance={44}
          rotate={-2}
          sizes="(max-width: 1024px) 38vw, 240px"
        />
      </div>

      <div className="glass absolute right-[2%] bottom-[10%] hidden w-[10.5rem] rotate-2 rounded-2xl p-4 sm:right-[8%] lg:block">
        <div className="flex items-center gap-2">
          <CalendarDays className="h-3.5 w-3.5 text-lime" strokeWidth={1.7} aria-hidden="true" />
          <span className="text-[0.6rem] font-semibold uppercase tracking-[0.15em] text-sage-dim">
            Consistency
          </span>
        </div>
        <p className="mt-2.5 font-display text-[1.05rem] font-semibold leading-snug text-cream">
          A gentle view of your days.
        </p>
        <p className="mt-1.5 text-[0.62rem] leading-relaxed text-sage-dim">
          Return, repeat, begin again.
        </p>
      </div>

      <div className="absolute left-[6%] top-[9%] hidden items-center gap-2 rounded-full border border-white/10 bg-canvas/70 px-3.5 py-2 text-[0.6rem] font-semibold uppercase tracking-[0.15em] text-cream/65 backdrop-blur-md sm:flex">
        <Target className="h-3 w-3 text-lime" strokeWidth={1.7} aria-hidden="true" />
        Goals that fit your day
      </div>
    </div>
  );
}

function NotificationCard({
  image,
  eyebrow,
  title,
  copy,
  actions,
  className,
}: {
  image: string;
  eyebrow: string;
  title: string;
  copy: string;
  actions: [string, string];
  className?: string;
}) {
  const { resolved } = useAppTheme();
  const mark =
    resolved === "ocean"
      ? "/images/brand/nudgey-mark-ocean-96.webp"
      : "/images/brand/nudgey-mark-96.webp";
  return (
    <div className={cn("glass-deep w-full rounded-2xl p-3", className)}>
      <div className="flex items-center gap-2 px-1">
        <span className="relative h-5 w-5 overflow-hidden rounded-md ring-1 ring-white/15">
          <Image src={mark} alt="" fill sizes="20px" className="object-cover" />
        </span>
        <span className="text-[0.56rem] font-medium text-sage-dim">{eyebrow}</span>
        <span className="ml-auto text-[0.52rem] text-sage-dim/70">now</span>
      </div>
      <div className="mt-2.5 flex gap-2.5">
        <div className="relative h-[4.6rem] w-[36%] shrink-0 overflow-hidden rounded-lg">
          <Image src={image} alt="" fill sizes="100px" className="object-cover" />
        </div>
        <div className="min-w-0 flex-1 py-1">
          <p className="font-display text-[0.82rem] font-semibold leading-snug text-cream">
            {title}
          </p>
          <p className="mt-1 text-[0.6rem] leading-snug text-sage-dim">{copy}</p>
        </div>
      </div>
      <div className="mt-2.5 flex gap-2 px-0.5 pb-0.5">
        <span className="rounded-full border border-lime/25 bg-lime/10 px-3 py-1 text-[0.56rem] font-semibold text-lime">
          {actions[0]}
        </span>
        <span className="rounded-full border border-white/10 bg-white/[0.03] px-3 py-1 text-[0.56rem] font-semibold text-cream/55">
          {actions[1]}
        </span>
      </div>
    </div>
  );
}

function NudgesVisual() {
  const { resolved } = useAppTheme();
  return (
    <div className="relative mx-auto mt-14 flex w-full max-w-[58rem] flex-col items-center gap-6 lg:block lg:min-h-[38rem]">
      <div
        aria-hidden="true"
        className="absolute left-1/2 top-1/2 h-[30rem] w-[30rem] -translate-x-1/2 -translate-y-1/2 rounded-full bg-emerald/[0.07] blur-[90px]"
      />

      <div className="relative order-2 w-[54%] max-w-[12.5rem] lg:absolute lg:left-1/2 lg:top-1/2 lg:w-[40%] lg:max-w-[13rem] lg:-translate-x-1/2 lg:-translate-y-1/2">
        <ParallaxPhone
          screen="notifications"
          alt="Nudgey notification center with mindful break reminders and gentle updates"
          distance={26}
          sizes="(max-width: 1024px) 58vw, 260px"
        />
      </div>

      <div className="relative order-1 w-full max-w-[22rem] -rotate-2 lg:absolute lg:left-0 lg:top-[8%] lg:w-[38%] lg:max-w-[17rem] lg:-rotate-3">
        <NotificationCard
          image={appArtSrc("notifBreak", resolved)}
          eyebrow="Mindful Break · now"
          title="Time for a mindful break?"
          copy="Step away, breathe, and do something that feels good."
          actions={["Start Focus", "Dismiss"]}
        />
      </div>

      <div className="relative order-3 w-full max-w-[22rem] rotate-2 lg:absolute lg:bottom-[6%] lg:right-0 lg:w-[36%] lg:max-w-[16rem] lg:rotate-3">
        <NotificationCard
          image={appArtSrc("notifCompleted", resolved)}
          eyebrow="Focus Mode · now"
          title="Great job!"
          copy="You completed a 25-minute focus session."
          actions={["View Progress", "Start Another"]}
        />
      </div>

      <div className="absolute bottom-[12%] left-[3%] hidden items-center gap-2 rounded-full border border-white/10 bg-canvas/70 px-4 py-2 text-[0.62rem] font-semibold uppercase tracking-[0.14em] text-cream/65 backdrop-blur-md lg:flex">
        <Bell className="h-3 w-3 text-lime" strokeWidth={1.7} aria-hidden="true" />
        Your choice, every time
      </div>
    </div>
  );
}

function FeatureVisual({ id }: { id: string }) {
  switch (id) {
    case "focus":
      return <FocusVisual />;
    case "activities":
      return <ActivitiesVisual />;
    case "missions":
      return <MissionsVisual />;
    case "progress":
      return <ProgressVisual />;
    case "nudges":
      return <NudgesVisual />;
    default:
      return null;
  }
}

export function Showcase() {
  return (
    <section id="features" className="relative overflow-hidden bg-canvas">
      <div
        aria-hidden="true"
        className="absolute left-1/2 top-0 h-px w-[70%] -translate-x-1/2 bg-gradient-to-r from-transparent via-white/10 to-transparent"
      />

      <div className="container-x pt-24 sm:pt-32 lg:pt-40">
        <div className="flex flex-col gap-8 lg:flex-row lg:items-end lg:justify-between">
          <SectionHeading
            eyebrow="04 — The product"
            title={
              <>
                A quieter way to
                <br className="hidden sm:block" /> use your phone.
              </>
            }
            copy="Five small tools, one calm loop. Nudgey gives your attention somewhere better to go — without turning your phone into a battleground."
            className="max-w-2xl"
          />

          <div className="hidden xl:block">
            <AppThemeSwitcher />
          </div>
        </div>

        <div className="mt-10 flex flex-wrap gap-x-6 gap-y-2 border-y border-white/[0.06] py-4 text-[0.68rem] font-medium uppercase tracking-[0.16em] text-sage-dim">
          {features.map((feature, index) => (
            <a
              key={feature.id}
              href={`#feature-${feature.id}`}
              className="group inline-flex items-center gap-2 transition hover:text-cream"
            >
              <span className="text-lime/60">{feature.number}</span>
              {feature.label}
              {index < features.length - 1 && (
                <span className="ml-4 hidden h-1 w-1 rounded-full bg-white/15 sm:block" aria-hidden="true" />
              )}
            </a>
          ))}
        </div>
      </div>

      <div className="container-x">
        {features.map((feature, index) => {
          const isNudges = feature.id === "nudges";

          return (
            <article
              key={feature.id}
              id={`feature-${feature.id}`}
              className={cn(
                "relative border-t border-white/[0.065]",
                index === 0 && "border-t-0",
                isNudges ? "py-24 sm:py-32" : "py-20 sm:py-28 lg:py-36",
              )}
            >
              {isNudges ? (
                <>
                  <div className="mx-auto max-w-2xl text-center">
                    <Reveal>
                      <div className="flex items-center justify-center gap-3">
                        <span className="grid h-9 w-9 place-items-center rounded-full border border-lime/18 bg-lime/[0.07] text-lime">
                          <Bell className="h-4 w-4" strokeWidth={1.7} aria-hidden="true" />
                        </span>
                        <span className="text-[0.68rem] font-semibold uppercase tracking-[0.2em] text-lime/85">
                          {feature.number} — {feature.label}
                        </span>
                      </div>
                    </Reveal>
                    <Reveal delay={0.08}>
                      <h3 className="display-lg mt-6">{feature.title}</h3>
                    </Reveal>
                    <Reveal delay={0.16}>
                      <p className="copy-base mx-auto mt-5 max-w-lg text-[0.98rem]">
                        {feature.description}
                      </p>
                    </Reveal>
                  </div>
                  <NudgesVisual />
                  <Reveal delay={0.1}>
                    <ul className="mx-auto mt-12 grid max-w-3xl gap-3 text-left sm:grid-cols-3">
                      {feature.bullets.map((bullet) => (
                        <li
                          key={bullet}
                          className="flex items-start gap-2.5 border-t border-white/8 pt-3 text-[0.78rem] leading-relaxed text-sage"
                        >
                          <Check className="mt-0.5 h-3 w-3 shrink-0 text-lime" strokeWidth={2.2} aria-hidden="true" />
                          {bullet}
                        </li>
                      ))}
                    </ul>
                  </Reveal>
                </>
              ) : (
                <div className="grid items-center gap-16 lg:grid-cols-2 lg:gap-12 xl:gap-20">
                  <div className={cn(feature.reverse ? "lg:order-2" : "lg:order-1")}>
                    <FeatureCopy feature={feature} />
                  </div>
                  <div
                    className={cn(
                      "relative",
                      feature.reverse ? "lg:order-1" : "lg:order-2",
                    )}
                  >
                    <FeatureVisual id={feature.id} />
                  </div>
                </div>
              )}
            </article>
          );
        })}
      </div>
    </section>
  );
}
