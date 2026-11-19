"use client";

import Image from "next/image";
import { Leaf, Waves } from "lucide-react";
import { useAppTheme } from "@/components/app-theme";
import { appArtSrc } from "@/lib/app-theme";
import { Eyebrow } from "@/components/ui/eyebrow";
import { Reveal } from "@/components/ui/reveal";
import { ActionLink } from "@/components/ui/action-link";
import { useEarlyAccess } from "@/components/early-access";
import { DriftingAtmosphere, Particles } from "@/components/ui/atmosphere";

export function FinalCta() {
  const { open } = useEarlyAccess();
  const { resolved } = useAppTheme();
  const mark =
    resolved === "ocean"
      ? "/images/brand/nudgey-mark-ocean-192.webp"
      : "/images/brand/nudgey-mark-192.webp";
  const markGlow =
    resolved === "ocean"
      ? "rgba(79,227,208,0.68)"
      : "rgba(24,200,120,0.75)";

  return (
    <section
      id="get-started"
      className="relative isolate overflow-hidden bg-canvas py-28 sm:py-36 lg:py-48"
    >
      <div aria-hidden="true" className="absolute inset-0">
        <Image
          src={appArtSrc("calm", resolved)}
          alt=""
          fill
          sizes="100vw"
          className="final-photo object-cover object-[center_58%]"
        />
      </div>
      <div aria-hidden="true" className="final-scrim absolute inset-0" />
      <div
        aria-hidden="true"
        className="final-glow absolute left-1/2 top-[42%] h-[26rem] w-[36rem] -translate-x-1/2 -translate-y-1/2 rounded-full blur-[100px]"
      />
      <Particles />
      <DriftingAtmosphere count={4} />
      <div className="noise-overlay" aria-hidden="true" />

      <div className="container-x relative flex flex-col items-center text-center">
        <Reveal>
          <div className="relative mb-8">
            <div className="animate-breathe absolute -inset-6 rounded-[2rem] border border-lime/15" />
            <div
              className="relative h-[4.6rem] w-[4.6rem] overflow-hidden rounded-[1.35rem] ring-1 ring-white/20"
              style={{ boxShadow: `0 0 70px -6px ${markGlow}` }}
            >
              <Image
                src={mark}
                alt=""
                fill
                sizes="74px"
                className="object-cover"
              />
            </div>
          </div>
        </Reveal>

        <Reveal delay={0.08}>
          <Eyebrow className="justify-center">A little more mindful. Every day.</Eyebrow>
        </Reveal>

        <Reveal delay={0.14}>
          <h2 className="display-xl mt-7 max-w-4xl text-[clamp(2.8rem,6vw,5.4rem)] leading-[0.98]">
            Be present.
            <br />
            <span className="text-lime-glow">Be intentional.</span>
          </h2>
        </Reveal>

        <Reveal delay={0.22}>
          <p className="copy-lg mx-auto mt-7 max-w-lg">
            Your next mindful moment starts with one small step. Make room for
            what matters.
          </p>
        </Reveal>

        <Reveal delay={0.3}>
          <div className="mt-10 flex flex-col items-center gap-3 sm:flex-row">
            <ActionLink onClick={open} size="lg">
              Get started with Nudgey
            </ActionLink>
            <ActionLink
              href="#top"
              variant="secondary"
              size="lg"
              icon={resolved === "ocean" ? <Waves className="h-3.5 w-3.5 text-lime/80" strokeWidth={1.7} aria-hidden="true" /> : <Leaf className="h-3.5 w-3.5 text-lime/80" strokeWidth={1.7} aria-hidden="true" />}
            >
              Explore the experience
            </ActionLink>
          </div>
        </Reveal>

        <Reveal delay={0.38}>
          <p className="mt-7 text-[0.68rem] font-medium uppercase tracking-[0.2em] text-sage-dim">
            Android-first · Local-first · Coming soon
          </p>
        </Reveal>
      </div>
    </section>
  );
}
