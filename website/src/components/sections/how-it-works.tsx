import Image from "next/image";
import { Compass, Pause, Sprout } from "lucide-react";
import { howItWorks } from "@/lib/site";
import { SectionHeading } from "@/components/ui/section-heading";
import { Reveal } from "@/components/ui/reveal";

const stepIcons = {
  pause: Pause,
  compass: Compass,
  sprout: Sprout,
} as const;

function StepVisual({ index }: { index: number }) {
  if (index === 0) {
    return (
      <div className="relative mt-7 flex h-[7.5rem] items-center justify-center overflow-hidden rounded-2xl border border-white/[0.06] bg-white/[0.02]">
        <div className="animate-breathe absolute h-24 w-24 rounded-full border border-lime/15" />
        <div className="absolute h-16 w-16 rounded-full border border-emerald/20" />
        <div className="relative flex h-10 w-10 items-center justify-center rounded-full bg-lime/10">
          <span className="h-2.5 w-2.5 rounded-full bg-lime shadow-[0_0_18px_rgba(208,244,119,0.8)]" />
        </div>
        <span className="absolute bottom-3 text-[0.55rem] font-semibold uppercase tracking-[0.2em] text-sage-dim">
          One breath
        </span>
      </div>
    );
  }

  if (index === 1) {
    return (
      <div className="relative mt-7 flex h-[7.5rem] flex-col justify-center gap-2 overflow-hidden rounded-2xl border border-white/[0.06] bg-white/[0.02] px-5">
        <div className="flex items-center justify-between rounded-full border border-white/8 bg-canvas/40 px-3.5 py-2.5">
          <span className="text-[0.64rem] font-semibold text-cream/80">Focus session</span>
          <span className="rounded-full bg-lime/15 px-2 py-0.5 text-[0.52rem] font-bold text-lime">25 min</span>
        </div>
        <div className="flex items-center justify-between rounded-full border border-white/8 bg-canvas/40 px-3.5 py-2.5">
          <span className="text-[0.64rem] font-semibold text-cream/80">Go for a walk</span>
          <span className="rounded-full bg-emerald/15 px-2 py-0.5 text-[0.52rem] font-bold text-emerald">5 min</span>
        </div>
        <span className="absolute right-3 top-2 text-[0.5rem] uppercase tracking-[0.2em] text-sage-dim">
          Pick one
        </span>
      </div>
    );
  }

  return (
    <div className="relative mt-7 flex h-[7.5rem] items-center justify-center overflow-hidden rounded-2xl border border-white/[0.06] bg-[radial-gradient(ellipse_at_center,rgba(24,200,120,0.12),transparent_70%)]">
      <Image
        src="/images/art/sapling-glow-sm.webp"
        alt=""
        width={900}
        height={750}
        className="h-auto w-36 drop-shadow-[0_0_30px_rgba(208,244,119,0.2)]"
      />
      <div className="absolute bottom-3 left-5 right-5">
        <div className="h-1 overflow-hidden rounded-full bg-white/10">
          <div className="h-full w-[36%] rounded-full meter-fill" />
        </div>
      </div>
    </div>
  );
}

export function HowItWorks() {
  return (
    <section
      id="how-it-works"
      className="relative isolate overflow-hidden border-t border-white/[0.05] bg-canvas-deep py-24 sm:py-32 lg:py-40"
    >
      <div
        aria-hidden="true"
        className="absolute inset-0 bg-[radial-gradient(ellipse_at_50%_0%,rgba(24,200,120,0.09),transparent_52%)]"
      />
      <div
        aria-hidden="true"
        className="absolute -right-48 top-1/3 h-[34rem] w-[34rem] rounded-full bg-lime/[0.03] blur-[110px]"
      />

      <div className="container-x relative">
        <SectionHeading
          align="center"
          eyebrow="06 — How it works"
          title={
            <>
              Make mindfulness part of
              <br className="hidden sm:block" /> your everyday routine.
            </>
          }
          copy="A simple loop you can return to, whether you have five minutes or fifty. No streak punishment. No perfect week required."
        />

        <div className="relative mt-16 sm:mt-20">
          <div
            aria-hidden="true"
            className="absolute left-[16.65%] right-[16.65%] top-[2.1rem] hidden h-px bg-[linear-gradient(90deg,rgba(208,244,119,0.05),rgba(208,244,119,0.28),rgba(24,200,120,0.25),rgba(24,200,120,0.05))] md:block"
          />

          <div className="grid gap-12 md:grid-cols-3 md:gap-8 lg:gap-12">
            {howItWorks.map((step, index) => {
              const Icon = stepIcons[step.icon];

              return (
                <Reveal key={step.number} delay={index * 0.08}>
                  <div className="relative">
                    <div className="flex items-center gap-4 md:flex-col md:items-start">
                      <div className="relative z-10 grid h-[4.2rem] w-[4.2rem] shrink-0 place-items-center rounded-full border border-lime/18 bg-canvas-deep shadow-[0_0_40px_-12px_rgba(24,200,120,0.55)]">
                        <div className="grid h-12 w-12 place-items-center rounded-full bg-lime/[0.08] text-lime">
                          <Icon className="h-5 w-5" strokeWidth={1.6} aria-hidden="true" />
                        </div>
                        <span className="absolute -right-1 -top-1 grid h-5 w-5 place-items-center rounded-full border border-white/10 bg-canvas-soft font-display text-[0.55rem] font-bold text-cream/70">
                          {step.number}
                        </span>
                      </div>
                      <div>
                        <p className="text-[0.62rem] font-semibold uppercase tracking-[0.2em] text-lime/75 md:mt-6">
                          Step {step.number}
                        </p>
                        <h3 className="mt-2 font-display text-[1.65rem] font-bold tracking-[-0.04em] text-cream">
                          {step.title}
                        </h3>
                      </div>
                    </div>
                    <p className="mt-4 max-w-xs text-[0.88rem] leading-relaxed text-sage md:mt-3">
                      {step.description}
                    </p>
                    <StepVisual index={index} />
                  </div>
                </Reveal>
              );
            })}
          </div>
        </div>

        <Reveal delay={0.24}>
          <div className="mx-auto mt-16 flex w-fit items-center gap-3 rounded-full border border-white/8 bg-white/[0.025] px-5 py-3 text-center text-[0.72rem] text-sage-dim">
            <Sprout className="h-3.5 w-3.5 text-lime/70" strokeWidth={1.7} aria-hidden="true" />
            Come back whenever you need to. Nudgey will be here.
          </div>
        </Reveal>
      </div>
    </section>
  );
}
