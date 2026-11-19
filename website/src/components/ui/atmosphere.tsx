"use client";

import { useAppTheme } from "@/components/app-theme";
import { cn } from "@/lib/utils";

const particleSeeds = [
  { left: "7%", top: "68%", size: 3, delay: 0.2, duration: 15, opacity: 0.55 },
  { left: "16%", top: "82%", size: 2, delay: 4.8, duration: 18, opacity: 0.45 },
  { left: "24%", top: "62%", size: 4, delay: 2.5, duration: 14, opacity: 0.6 },
  { left: "38%", top: "78%", size: 2, delay: 7.2, duration: 17, opacity: 0.35 },
  { left: "49%", top: "71%", size: 3, delay: 3.1, duration: 16, opacity: 0.5 },
  { left: "58%", top: "86%", size: 2, delay: 9.4, duration: 19, opacity: 0.4 },
  { left: "67%", top: "64%", size: 4, delay: 1.4, duration: 15, opacity: 0.5 },
  { left: "75%", top: "79%", size: 2, delay: 6.2, duration: 18, opacity: 0.4 },
  { left: "84%", top: "70%", size: 3, delay: 8.4, duration: 14, opacity: 0.55 },
  { left: "92%", top: "84%", size: 2, delay: 3.8, duration: 17, opacity: 0.35 },
  { left: "31%", top: "90%", size: 2, delay: 11.2, duration: 20, opacity: 0.3 },
  { left: "63%", top: "93%", size: 3, delay: 5.6, duration: 16, opacity: 0.35 },
];

export function Particles({ className }: { className?: string }) {
  const { resolved } = useAppTheme();
  const glow =
    resolved === "ocean"
      ? "rgba(79,227,208,0.62)"
      : "rgba(208,244,119,0.6)";
  return (
    <div
      aria-hidden="true"
      className={cn("pointer-events-none absolute inset-0 overflow-hidden", className)}
    >
      {particleSeeds.map((particle, index) => (
        <span
          key={index}
          className="absolute rounded-full"
          style={{
            left: particle.left,
            top: particle.top,
            width: particle.size,
            height: particle.size,
            opacity: particle.opacity,
            backgroundColor: glow,
            boxShadow: `0 0 10px ${glow}`,
            animation: `particle-rise ${particle.duration}s linear ${particle.delay}s infinite`,
          }}
        />
      ))}
    </div>
  );
}

function Leaf({
  className,
  style,
  flip = false,
}: {
  className?: string;
  style?: React.CSSProperties;
  flip?: boolean;
}) {
  return (
    <svg
      viewBox="0 0 32 40"
      fill="none"
      className={cn("h-auto w-8", className)}
      style={{ ...style, transform: flip ? "scaleX(-1)" : undefined }}
      aria-hidden="true"
    >
      <path
        d="M16 2.5C9.5 9 5.5 16.8 6.7 27.2c7.2 2.4 14.5-.5 18.9-7.6C29.4 13 24.3 6.2 16 2.5Z"
        fill="currentColor"
        fillOpacity="0.85"
      />
      <path
        d="M9.5 31.5c1.2-8.6 5-16.7 11.7-23.4"
        stroke="rgba(4,16,12,0.42)"
        strokeWidth="1.2"
        strokeLinecap="round"
      />
    </svg>
  );
}

export function DriftingLeaves({
  className,
  count = 4,
}: {
  className?: string;
  count?: number;
}) {
  const leaves = [
    {
      left: "8%",
      top: "-6%",
      size: "w-7",
      delay: "0s",
      duration: "24s",
      color: "text-lime/45",
      flip: false,
    },
    {
      left: "70%",
      top: "-8%",
      size: "w-9",
      delay: "7s",
      duration: "30s",
      color: "text-emerald/40",
      flip: true,
    },
    {
      left: "88%",
      top: "-4%",
      size: "w-6",
      delay: "14s",
      duration: "27s",
      color: "text-lime/30",
      flip: false,
    },
    {
      left: "42%",
      top: "-9%",
      size: "w-8",
      delay: "20s",
      duration: "34s",
      color: "text-emerald/30",
      flip: true,
    },
    {
      left: "24%",
      top: "-5%",
      size: "w-6",
      delay: "4s",
      duration: "28s",
      color: "text-lime/25",
      flip: false,
    },
    {
      left: "56%",
      top: "-7%",
      size: "w-7",
      delay: "17s",
      duration: "25s",
      color: "text-lime/35",
      flip: true,
    },
  ].slice(0, count);

  return (
    <div
      aria-hidden="true"
      className={cn("pointer-events-none absolute inset-0 overflow-hidden", className)}
    >
      {leaves.map((leaf, index) => (
        <Leaf
          key={index}
          flip={leaf.flip}
          className={cn("absolute blur-[0.2px]", leaf.size, leaf.color)}
          style={{
            left: leaf.left,
            top: leaf.top,
            animation: `leaf-drift ${leaf.duration} linear ${leaf.delay} infinite`,
          }}
        />
      ))}
    </div>
  );
}

function Bubble({
  className,
  style,
}: {
  className?: string;
  style?: React.CSSProperties;
}) {
  return (
    <span
      className={cn(
        "absolute rounded-full border border-lime/30 bg-lime/[0.06]",
        className,
      )}
      style={style}
      aria-hidden="true"
    >
      <span className="absolute left-[22%] top-[18%] h-1 w-1 rounded-full bg-white/60" />
    </span>
  );
}

export function DriftingBubbles({
  className,
  count = 4,
}: {
  className?: string;
  count?: number;
}) {
  const bubbles = [
    { left: "9%", size: "h-3 w-3", delay: "0s", duration: "19s", opacity: 0.7 },
    { left: "22%", size: "h-5 w-5", delay: "6s", duration: "27s", opacity: 0.5 },
    { left: "39%", size: "h-2 w-2", delay: "11s", duration: "21s", opacity: 0.8 },
    { left: "57%", size: "h-4 w-4", delay: "3s", duration: "25s", opacity: 0.6 },
    { left: "73%", size: "h-6 w-6", delay: "14s", duration: "31s", opacity: 0.45 },
    { left: "88%", size: "h-3 w-3", delay: "8s", duration: "23s", opacity: 0.65 },
  ].slice(0, count);

  return (
    <div
      aria-hidden="true"
      className={cn("pointer-events-none absolute inset-0 overflow-hidden", className)}
    >
      {bubbles.map((bubble, index) => (
        <Bubble
          key={index}
          className={bubble.size}
          style={{
            left: bubble.left,
            bottom: "-6%",
            opacity: bubble.opacity,
            animation: `bubble-rise ${bubble.duration} linear ${bubble.delay} infinite`,
          }}
        />
      ))}
    </div>
  );
}

/** Ocean gets rising bubbles; the other themes keep the drifting leaves. */
export function DriftingAtmosphere({
  className,
  count = 4,
}: {
  className?: string;
  count?: number;
}) {
  const { resolved } = useAppTheme();
  return resolved === "ocean" ? (
    <DriftingBubbles count={count} className={className} />
  ) : (
    <DriftingLeaves count={count} className={className} />
  );
}

export function LightShafts({ className }: { className?: string }) {
  return (
    <div
      aria-hidden="true"
      className={cn("pointer-events-none absolute inset-0 overflow-hidden", className)}
    >
      <div className="absolute -top-[28%] right-[4%] h-[135%] w-[42%] rotate-[19deg] bg-[linear-gradient(180deg,rgba(208,244,119,0.16),rgba(24,200,120,0.05)_45%,transparent_80%)] blur-3xl" />
      <div className="absolute -top-[22%] right-[24%] h-[115%] w-[12%] rotate-[18deg] bg-[linear-gradient(180deg,rgba(226,255,160,0.2),rgba(208,244,119,0.03)_55%,transparent_82%)] blur-2xl" />
      <div className="absolute -top-[20%] left-[18%] h-[90%] w-[18%] -rotate-[16deg] bg-[linear-gradient(180deg,rgba(24,200,120,0.08),transparent_70%)] blur-3xl" />
    </div>
  );
}
