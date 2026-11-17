"use client";

import { useState } from "react";
import { AnimatePresence, motion, useReducedMotion } from "motion/react";
import { ArrowUpRight, Mail, Plus } from "lucide-react";
import { faqs, site } from "@/lib/site";
import { Eyebrow } from "@/components/ui/eyebrow";
import { Reveal } from "@/components/ui/reveal";
import { cn } from "@/lib/utils";

export function Faq() {
  const [openIndex, setOpenIndex] = useState<number | null>(0);
  const reduceMotion = useReducedMotion();

  return (
    <section
      id="faq"
      className="relative isolate overflow-hidden border-t border-white/[0.05] bg-canvas-deep py-24 sm:py-32 lg:py-40"
    >
      <div
        aria-hidden="true"
        className="absolute -left-40 bottom-0 h-[28rem] w-[28rem] rounded-full bg-emerald/[0.045] blur-[110px]"
      />

      <div className="container-x relative grid gap-14 lg:grid-cols-[0.78fr_1.22fr] lg:gap-20">
        <div className="lg:sticky lg:top-28 lg:self-start">
          <Reveal>
            <Eyebrow>08 — Questions</Eyebrow>
          </Reveal>
          <Reveal delay={0.08}>
            <h2 className="display-xl mt-6">Questions, answered.</h2>
          </Reveal>
          <Reveal delay={0.16}>
            <p className="copy-base mt-5 max-w-sm">
              The short version: Nudgey is here to help, not to hover over your
              shoulder. If something is still unclear, just ask.
            </p>
          </Reveal>

          <Reveal delay={0.24}>
            <a
              href={`mailto:${site.email}?subject=${encodeURIComponent("A question about Nudgey")}`}
              className="group mt-8 inline-flex items-center gap-4 rounded-2xl border border-white/8 bg-white/[0.025] px-4 py-3.5 transition hover:border-lime/20 hover:bg-lime/[0.04]"
            >
              <span className="grid h-10 w-10 place-items-center rounded-full bg-lime/10 text-lime">
                <Mail className="h-4 w-4" strokeWidth={1.7} aria-hidden="true" />
              </span>
              <span>
                <span className="block text-[0.7rem] font-semibold uppercase tracking-[0.16em] text-sage-dim">
                  Still curious?
                </span>
                <span className="mt-0.5 block text-[0.82rem] font-medium text-cream/85">
                  Write to us
                </span>
              </span>
              <ArrowUpRight
                className="ml-2 h-4 w-4 text-sage-dim transition group-hover:-translate-y-0.5 group-hover:translate-x-0.5 group-hover:text-lime"
                strokeWidth={1.7}
                aria-hidden="true"
              />
            </a>
          </Reveal>
        </div>

        <div className="border-t border-white/10">
          {faqs.map((faq, index) => {
            const isOpen = openIndex === index;

            return (
              <div key={faq.question} className="border-b border-white/10">
                <h3>
                  <button
                    type="button"
                    onClick={() => setOpenIndex(isOpen ? null : index)}
                    aria-expanded={isOpen}
                    aria-controls={`faq-answer-${index}`}
                    id={`faq-question-${index}`}
                    className="group flex w-full items-start justify-between gap-6 py-6 text-left sm:py-7"
                  >
                    <span className="flex items-start gap-4">
                      <span className="mt-1 font-display text-[0.62rem] font-bold tabular-nums tracking-[0.08em] text-lime/70">
                        {String(index + 1).padStart(2, "0")}
                      </span>
                      <span
                        className={cn(
                          "font-display text-[1.05rem] font-semibold leading-snug tracking-[-0.025em] transition-colors duration-300 sm:text-[1.15rem]",
                          isOpen
                            ? "text-cream"
                            : "text-cream/65 group-hover:text-cream/90",
                        )}
                      >
                        {faq.question}
                      </span>
                    </span>
                    <span
                      className={cn(
                        "mt-0.5 grid h-8 w-8 shrink-0 place-items-center rounded-full border transition-all duration-300",
                        isOpen
                          ? "rotate-45 border-lime/25 bg-lime/10 text-lime"
                          : "border-white/10 bg-white/[0.025] text-sage-dim group-hover:border-white/20 group-hover:text-cream",
                      )}
                    >
                      <Plus className="h-3.5 w-3.5" strokeWidth={1.8} aria-hidden="true" />
                    </span>
                  </button>
                </h3>
                <AnimatePresence initial={false}>
                  {isOpen && (
                    <motion.div
                      id={`faq-answer-${index}`}
                      role="region"
                      aria-labelledby={`faq-question-${index}`}
                      initial={reduceMotion ? false : { height: 0, opacity: 0 }}
                      animate={{ height: "auto", opacity: 1 }}
                      exit={reduceMotion ? undefined : { height: 0, opacity: 0 }}
                      transition={{ duration: 0.4, ease: [0.16, 1, 0.3, 1] }}
                      className="overflow-hidden"
                    >
                      <p className="max-w-2xl pb-7 pl-8 text-[0.88rem] leading-relaxed text-sage sm:pl-9">
                        {faq.answer}
                      </p>
                    </motion.div>
                  )}
                </AnimatePresence>
              </div>
            );
          })}
        </div>
      </div>
    </section>
  );
}
