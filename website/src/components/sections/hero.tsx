"use client";

/* The hero background uses a <picture> element for art direction: a lighter
   crop for mobile and the full landscape asset for larger screens. */
import { useRef } from "react";
import Image from "next/image";
import { useAppTheme } from "@/components/app-theme";
import { appArtSrc } from "@/lib/app-theme";
import { motion, useReducedMotion, useScroll, useTransform } from "motion/react";
import { Bell, Leaf, Play, Waves } from "lucide-react";
import { Eyebrow } from "@/components/ui/eyebrow";
import { ActionLink } from "@/components/ui/action-link";
import { ThemedPhoneFrame } from "@/components/ui/themed-phone-frame";
import { AppThemeSwitcher } from "@/components/app-theme";
import { DriftingAtmosphere, LightShafts, Particles } from "@/components/ui/atmosphere";

export function Hero() {
  const ref = useRef<HTMLElement>(null);
  const reduceMotion = useReducedMotion();
  const { resolved } = useAppTheme();
  const { scrollYProgress } = useScroll({
    target: ref,
    offset: ["start start", "end start"],
  });

  const backgroundY = useTransform(scrollYProgress, [0, 1], ["0%", "14%"]);
  const copyY = useTransform(scrollYProgress, [0, 1], [0, 60]);
  const phoneY = useTransform(scrollYProgress, [0, 1], [0, -55]);
  const backgroundOpacity = useTransform(scrollYProgress, [0, 1], [1, 0.65]);

  return (
    <section
      ref={ref}
      id="top"
      className="relative isolate min-h-[100svh] overflow-hidden bg-canvas"
    >
      <motion.div
        aria-hidden="true"
        style={reduceMotion ? undefined : { y: backgroundY, opacity: backgroundOpacity }}
        className="absolute -inset-[7%]"
      >
        <picture>
          <source
            media="(max-width: 767px)"
            srcSet={appArtSrc("heroMobile", resolved)}
          />
          <img
            src={appArtSrc("hero", resolved)}
            alt=""
            fetchPriority="high"
            decoding="async"
            className="hero-photo absolute inset-0 h-full w-full scale-[1.03] object-cover object-[62%_center]"
          />
        </picture>
      </motion.div>

      <div
        aria-hidden="true"
        className="hero-wash absolute inset-0"
      />
      <div aria-hidden="true" className="hero-glow absolute inset-0" />
      <div aria-hidden="true" className="hero-fade-top absolute inset-x-0 top-0 h-32" />
      <div aria-hidden="true" className="hero-fade-bottom absolute inset-x-0 bottom-0 h-52" />

      <LightShafts className="light-shafts bottom-auto h-[100svh]" />
      <Particles className="bottom-auto h-[100svh]" />
      <DriftingAtmosphere count={5} className="bottom-auto h-[100svh]" />
      <div className="noise-overlay" aria-hidden="true" />

      <div className="container-x relative flex min-h-[100svh] items-center pb-24 pt-28 sm:pt-36 lg:pb-32">
        <div className="grid w-full items-center gap-10 lg:grid-cols-[1.02fr_0.98fr] lg:gap-5 xl:gap-12">
          <motion.div
            style={reduceMotion ? undefined : { y: copyY }}
            className="relative z-10 max-w-[44rem]"
          >
            <motion.div
              initial={reduceMotion ? false : { y: 18 }}
              animate={{ y: 0 }}
              transition={{ duration: 0.8, delay: 0.1, ease: [0.16, 1, 0.3, 1] }}
            >
              <Eyebrow className="rounded-full border border-lime/15 bg-lime/[0.055] px-4 py-2 backdrop-blur-md">
                Your mindfulness companion
              </Eyebrow>
            </motion.div>

            <motion.h1
              initial={reduceMotion ? false : { y: 28 }}
              animate={{ y: 0 }}
              transition={{ duration: 1, delay: 0.2, ease: [0.16, 1, 0.3, 1] }}
              aria-label="Your time deserves more than another scroll."
              className="display-hero mt-6 sm:mt-8"
            >
              <span className="block">Your time</span>
              <span className="block">deserves</span>
              <span className="block text-cream/40">more than</span>
              <span className="relative inline-block text-lime-glow sm:whitespace-nowrap">
                another scroll.
                <span
                  aria-hidden="true"
                  className="absolute -right-4 -top-1.5 hidden h-2.5 w-2.5 rounded-full bg-lime shadow-[0_0_20px_rgba(208,244,119,0.9)] sm:block"
                />
              </span>
            </motion.h1>

            <motion.p
              initial={reduceMotion ? false : { y: 20 }}
              animate={{ y: 0 }}
              transition={{ duration: 0.9, delay: 0.38, ease: [0.16, 1, 0.3, 1] }}
              className="copy-lg mt-5 max-w-[31rem] text-[1.02rem] sm:mt-7 sm:text-[1.15rem]"
            >
              Make room for what matters. Build healthier screen habits with
              small, intentional moments.
            </motion.p>

            <motion.div
              initial={reduceMotion ? false : { y: 20 }}
              animate={{ y: 0 }}
              transition={{ duration: 0.9, delay: 0.5, ease: [0.16, 1, 0.3, 1] }}
              className="mt-7 flex flex-col gap-3 sm:mt-9 sm:flex-row sm:items-center"
            >
              <ActionLink href="#features" size="lg">
                Explore Nudgey
              </ActionLink>
              <ActionLink
                href="#how-it-works"
                variant="secondary"
                size="lg"
                icon={<Play className="h-3.5 w-3.5 fill-current" strokeWidth={1.5} aria-hidden="true" />}
              >
                Discover how it works
              </ActionLink>
            </motion.div>

            <motion.div
              initial={reduceMotion ? false : { y: 10 }}
              animate={{ y: 0 }}
              transition={{ duration: 1, delay: 0.75 }}
              className="mt-7 flex flex-wrap items-center gap-x-4 gap-y-3 text-[0.64rem] font-medium uppercase tracking-[0.14em] text-sage-dim sm:mt-10 sm:gap-x-6 sm:text-[0.72rem] sm:tracking-[0.16em]"
            >
              <span className="inline-flex items-center gap-2">
                <span className="h-1 w-1 rounded-full bg-emerald" aria-hidden="true" />
                Android-first
              </span>
              <span className="inline-flex items-center gap-2">
                <span className="h-1 w-1 rounded-full bg-emerald" aria-hidden="true" />
                Local-first
              </span>
              <span className="inline-flex items-center gap-2">
                {resolved === "ocean" ? <Waves className="h-3 w-3 text-lime/70" strokeWidth={1.7} aria-hidden="true" /> : <Leaf className="h-3 w-3 text-lime/70" strokeWidth={1.7} aria-hidden="true" />}
                No social feed
              </span>
            </motion.div>

            <div className="mt-7">
              <AppThemeSwitcher />
            </div>
          </motion.div>

          <motion.div
            initial={reduceMotion ? false : { y: 40, scale: 0.97 }}
            animate={{ y: 0, scale: 1 }}
            transition={{ duration: 1.2, delay: 0.35, ease: [0.16, 1, 0.3, 1] }}
            style={reduceMotion ? undefined : { y: phoneY }}
            className="relative mx-auto w-full max-w-[36rem] lg:max-w-none"
          >
            <div
              aria-hidden="true"
              className="hero-phone-halo absolute left-1/2 top-1/2 h-[74%] w-[86%] -translate-x-1/2 -translate-y-1/2 rounded-full blur-3xl"
            />
            <div
              aria-hidden="true"
              className="absolute left-1/2 top-[5%] h-[92%] w-[76%] -translate-x-1/2 rounded-[50%] border border-lime/10"
            />

            <div className="relative mx-auto w-[64%] max-w-[18rem] sm:w-[56%] sm:max-w-[19rem] lg:w-[68%] lg:max-w-[20rem]">
              <div className="relative [transform:perspective(1400px)_rotateY(-5deg)_rotateZ(1.2deg)] lg:[transform:perspective(1500px)_rotateY(-9deg)_rotateZ(1.8deg)]">
                <div className="animate-float-soft">
                  <ThemedPhoneFrame
                    screen="home"
                    alt="Nudgey Home screen with a Start Focus card, focus stats, and mindful activity suggestions"
                    priority
                    sizes="(max-width: 640px) 52vw, (max-width: 1024px) 36vw, 360px"
                  />
                </div>
              </div>

              <motion.div
                aria-hidden="true"
                initial={reduceMotion ? false : { opacity: 0, x: -18, y: 10 }}
                animate={{ opacity: 1, x: 0, y: 0 }}
                transition={{ duration: 0.9, delay: 0.9, ease: [0.16, 1, 0.3, 1] }}
                className="glass absolute -left-[24%] top-[15%] w-[10.5rem] -rotate-3 rounded-2xl p-3.5 sm:-left-[28%] sm:w-[11.5rem] sm:p-4 lg:-left-[30%]"
              >
                <div className="flex items-center justify-between">
                  <span className="text-[0.56rem] font-semibold uppercase tracking-[0.18em] text-lime/80">
                    Focus mode
                  </span>
                  <span className="relative flex h-1.5 w-1.5">
                    <span className="absolute inline-flex h-full w-full animate-ping rounded-full bg-lime opacity-50" />
                    <span className="relative inline-flex h-1.5 w-1.5 rounded-full bg-lime" />
                  </span>
                </div>
                <p className="mt-2 font-display text-[2rem] font-bold leading-none tracking-[-0.06em] text-cream">
                  25:00
                </p>
                <p className="mt-1.5 text-[0.64rem] leading-snug text-sage">
                  Time that is yours.
                </p>
                <div className="mt-3 h-1 overflow-hidden rounded-full bg-white/10">
                  <div className="h-full w-[38%] rounded-full meter-fill" />
                </div>
              </motion.div>

              <motion.div
                aria-hidden="true"
                initial={reduceMotion ? false : { opacity: 0, x: 18, y: 12 }}
                animate={{ opacity: 1, x: 0, y: 0 }}
                transition={{ duration: 0.9, delay: 1.05, ease: [0.16, 1, 0.3, 1] }}
                className="glass absolute -bottom-[5%] -left-[18%] w-[12.4rem] rotate-2 rounded-2xl p-3.5 sm:-left-[25%] sm:w-[13.5rem] sm:p-4 lg:-left-[28%]"
              >
                <div className="flex items-start gap-2.5">
                  <span className="grid h-7 w-7 shrink-0 place-items-center rounded-full bg-lime/15 text-lime">
                    <Bell className="h-3.5 w-3.5" strokeWidth={1.8} aria-hidden="true" />
                  </span>
                  <div>
                    <p className="text-[0.7rem] font-semibold leading-tight text-cream">
                      Time for a mindful break
                    </p>
                    <p className="mt-1 text-[0.63rem] leading-snug text-sage">
                      You&apos;ve been scrolling a while. Try a short walk?
                    </p>
                  </div>
                </div>
                <div className="mt-3 flex items-center gap-3 text-[0.62rem] font-semibold">
                  <span className="rounded-full bg-lime px-3 py-1 text-forest">Start now</span>
                  <span className="text-sage-dim">Not now</span>
                </div>
              </motion.div>

              <div
                aria-hidden="true"
                className="absolute -right-[20%] top-[27%] w-[30%] max-w-[6.5rem] select-none"
              >
                <Image
                  src={appArtSrc("saplingGlowSm", resolved)}
                  alt=""
                  width={900}
                  height={750}
                  className="h-auto w-full drop-shadow-[0_0_40px_rgba(208,244,119,0.35)]"
                />
              </div>
            </div>
          </motion.div>
        </div>
      </div>

      <div className="absolute bottom-7 left-1/2 hidden -translate-x-1/2 flex-col items-center gap-3 lg:flex">
        <span className="text-[0.6rem] font-semibold uppercase tracking-[0.26em] text-sage-dim">
          Scroll to explore
        </span>
        <span className="relative h-11 w-px overflow-hidden bg-white/15">
          <span className="animate-scroll-cue absolute inset-x-0 top-0 h-4 bg-lime" />
        </span>
      </div>
    </section>
  );
}
