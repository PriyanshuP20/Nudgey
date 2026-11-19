import { Eyebrow } from "@/components/ui/eyebrow";
import { Reveal } from "@/components/ui/reveal";
import { DriftingAtmosphere } from "@/components/ui/atmosphere";

export function Breath() {
  return (
    <section
      aria-label="A mindful pause"
      className="relative isolate overflow-hidden bg-canvas py-32 sm:py-40 lg:py-48"
    >
      <div className="pointer-events-none absolute inset-0 flex items-center justify-center">
        <div className="animate-breathe h-[22rem] w-[22rem] rounded-full border border-lime/10 sm:h-[30rem] sm:w-[30rem]">
          <div className="absolute left-1/2 top-1/2 h-40 w-40 -translate-x-1/2 -translate-y-1/2 rounded-full bg-emerald/15 blur-[60px]" />
        </div>
        <div
          className="animate-breathe absolute h-[14rem] w-[14rem] rounded-full border border-emerald/15 sm:h-[19rem] sm:w-[19rem]"
          style={{ animationDelay: "-2.5s" }}
        />
        <div className="absolute h-[7rem] w-[7rem] rounded-full bg-lime/[0.055] blur-[45px]" />
      </div>

      <DriftingAtmosphere count={3} />

      <div className="container-x relative text-center">
        <Reveal>
          <Eyebrow className="justify-center">02 — The pause</Eyebrow>
        </Reveal>
        <Reveal delay={0.1}>
          <h2 className="display-xl mx-auto mt-7 max-w-3xl">
            One small pause is enough to change the next hour.
          </h2>
        </Reveal>
        <Reveal delay={0.18}>
          <p className="copy-lg mx-auto mt-6 max-w-xl">
            Not a detox. Not a reset. Just a breath, a choice, and a little
            room to come back to yourself.
          </p>
        </Reveal>
        <Reveal delay={0.28}>
          <div className="mx-auto mt-10 flex items-center justify-center gap-3 text-[0.65rem] font-semibold uppercase tracking-[0.24em] text-sage-dim">
            <span className="h-px w-10 bg-gradient-to-r from-transparent to-lime/40" />
            Breathe in
            <span className="h-1 w-1 rounded-full bg-lime/70" />
            Breathe out
            <span className="h-px w-10 bg-gradient-to-l from-transparent to-lime/40" />
          </div>
        </Reveal>
      </div>
    </section>
  );
}
