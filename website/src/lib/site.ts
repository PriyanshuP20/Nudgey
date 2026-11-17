export const site = {
  name: "Nudgey",
  tagline: "A little more mindful. Every day.",
  url: "https://nudgey-littlebridge.web.app",
  description:
    "Nudgey is a calm digital-wellbeing companion that turns autopilot scrolling into a small, intentional pause. Focus sessions, mindful activities, missions, and progress — without guilt.",
  email: "littlebridge.team@gmail.com",
  privacyUrl: "https://nudgey-littlebridge-privacy.web.app",
  termsUrl: "https://nudgey-littlebridge-terms.web.app",
};

export const navLinks = [
  { label: "Features", href: "#features" },
  { label: "Themes", href: "#themes" },
  { label: "How it works", href: "#how-it-works" },
  { label: "Benefits", href: "#benefits" },
  { label: "FAQ", href: "#faq" },
];

export const approachSteps = [
  {
    id: "notice",
    number: "01",
    title: "Notice the autopilot",
    description:
      "A gentle nudge arrives at the moment you would have opened the feed — no alarm, no lecture. Just a quiet chance to notice where your attention went.",
    screenKey: "notifications",
    screenAlt: "Nudgey notifications showing a mindful break reminder and activity suggestions",
    caption: "A reminder that feels like a friend",
    icon: "bell",
  },
  {
    id: "pause",
    number: "02",
    title: "Take one small pause",
    description:
      "Start a focus session and let a calm timer hold the space. Pause, resume, or finish early. The point is not perfection — it is a little room to breathe.",
    screenKey: "focus",
    screenAlt: "Nudgey focus timer in progress with a forest background",
    caption: "Twenty-five minutes that are yours",
    icon: "timer",
  },
  {
    id: "choose",
    number: "03",
    title: "Choose something better",
    description:
      "When focus is not the answer, try something instead. A walk, a page, a song, a stretch: small real-world activities that feel good offline.",
    screenKey: "activities",
    screenAlt: "Nudgey Try something instead screen with mindful activity suggestions",
    caption: "A better next step than the feed",
    icon: "leaf",
  },
  {
    id: "grow",
    number: "04",
    title: "Let it grow",
    description:
      "Completed moments become focus time, streaks, missions, and a Focus Tree that grows with you. Quiet proof that small choices add up.",
    screenKey: "streak",
    screenAlt: "Nudgey progress screen showing a streak calendar and Focus Tree",
    caption: "Progress you can actually feel",
    icon: "sprout",
  },
] as const;

export const howItWorks = [
  {
    number: "01",
    title: "Pause",
    description:
      "Recognize the moment you are about to drift. Nudgey gives you a gentle way out of autopilot.",
    icon: "pause",
  },
  {
    number: "02",
    title: "Choose",
    description:
      "Start a focus session or pick a small activity that fits the time and energy you have.",
    icon: "compass",
  },
  {
    number: "03",
    title: "Grow",
    description:
      "Return, repeat, and watch your focus time, streak, and Focus Tree grow over time.",
    icon: "sprout",
  },
] as const;

export const benefits = [
  {
    title: "Focus time",
    description: "See the real minutes you protected, measured from completed sessions — never inflated.",
    icon: "timer",
  },
  {
    title: "Daily streaks",
    description: "Build consistency without punishment. Miss a day and simply begin again.",
    icon: "calendar",
  },
  {
    title: "Small goals",
    description: "Set a daily session goal that scales into weekly and monthly intentions.",
    icon: "target",
  },
  {
    title: "A growing tree",
    description: "Your Focus Tree grows through stages as you put in focused time. A living record of small wins.",
    icon: "sprout",
  },
] as const;

export const faqs = [
  {
    question: "Is Nudgey a screen-time blocker?",
    answer:
      "No. Nudgey is a supportive companion, not a restrictive blocker. It does not shame you for scrolling or punish you for missing a day. It offers a small, positive next step: a focus session, a mindful activity, or a gentle reminder to begin again.",
  },
  {
    question: "Do I need an account to use it?",
    answer:
      "Nudgey is local-first by default. Core focus sessions and progress live on your device, and an account is optional. If you choose to sign in, your progress can follow you across devices.",
  },
  {
    question: "What happens when I miss a day?",
    answer:
      "Nothing dramatic. Nudgey is built for returning, not for punishment. There are no shame-based streak penalties or public leaderboards — just an honest view of your progress and an easy way back in.",
  },
  {
    question: "What are missions and the Focus Tree?",
    answer:
      "Missions are small challenges that reward healthy digital habits with XP and levels. The Focus Tree is a visual record of your consistency that grows through stages as you put in focused time. Both are based on real completed sessions.",
  },
  {
    question: "Is my data private?",
    answer:
      "Nudgey is privacy-conscious by design. Core focus sessions and progress are stored locally, an account is optional, and usage access is only requested when it is genuinely useful. There are no social feeds or public leaderboards.",
  },
  {
    question: "Which platforms are supported?",
    answer:
      "Nudgey is Android-first today, with shared Kotlin Multiplatform foundations for iOS in development. Join the early-access list and we will send the first public build when it is ready.",
  },
] as const;
