# Nudgey website

The marketing site for Nudgey — a calm, immersive product story built with
Next.js, Tailwind CSS, Motion, and Lenis. It is exported as a fully static site
and deployed to Firebase Hosting.

**Live:** https://nudgey-littlebridge.web.app

## Stack

- Next.js 16 (App Router, static export)
- TypeScript
- Tailwind CSS 4
- Motion for React
- Lenis for smooth wheel scrolling (desktop, with reduced-motion support)
- Lucide icons
- Self-hosted Manrope + Inter (WOFF2, from the app's brand system)

## Run locally

```bash
npm install
npm run dev
```

Open http://localhost:3000.

## Build and preview the production export

```bash
npm run build
npm run preview
```

`next build` writes the static site to `out/`.

## Deploy to Firebase Hosting

The site deploys to the existing default Firebase Hosting site for the
`nudgey-littlebridge` project:

```bash
npm run deploy
```

This runs the production build and then:

```bash
firebase deploy --only hosting --project nudgey-littlebridge
```

The legal pages are deployed separately from `../web/legal` to the
`nudgey-littlebridge-privacy` and `nudgey-littlebridge-terms` sites.

## Admin dashboard

`/admin` is a client-only Firebase-authenticated dashboard for the remote config
platform. It reads the backend admin API; the backend, not the UI, is the
authorization boundary.

1. Copy the public config template:
   ```bash
   cp .env.example .env.local
   ```
   `NEXT_PUBLIC_FIREBASE_*` is public client configuration. Point
   `NEXT_PUBLIC_API_BASE_URL` at `http://localhost:8080` for a local backend.
2. The signed-in Firebase user needs an active `admin` role. Grant the first one
   from the repository root:
   ```bash
   DATABASE_URL=... scripts/grant_admin.sh <firebase-uid>
   ```
3. Add the dashboard origins to the backend allowlist if you use a custom
   domain: `DASHBOARD_ORIGINS=https://your-origin.example`. The defaults already
   include `localhost:3000`, the Firebase Hosting site, and the auth domain.
4. Deploy with `npm run deploy`. Environment variables are inlined at build
   time for a static export, so they must be present before building.

## Project structure

```text
src/app/                 App shell, fonts, global design tokens
src/components/          Navigation, footer, early-access dialog
src/components/sections/ Hero, problem, approach, product, themes, process, benefits, FAQ, CTA
src/components/ui/       Buttons, phone frames, reveals, atmosphere
src/lib/site.ts          Copy, navigation, feature and FAQ data
public/images/           App screenshots, brand art, forest photography
public/og/               Social sharing image
scripts/                 Headed/headless visual QA helpers
```

## Content and asset sources

- **App screenshots** are authentic Nudgey captures rendered in a **9:20
  standard-phone frame (1080×2400)**. The home, focus, activities, missions,
  progress, streak, and notification screens were captured from the connected
  LG Wing phone in the three visual themes the website exposes — **Forest, White, and Dark** — and
  the System option follows the visitor's OS preference, exactly matching the
  app's `ThemeChoice` logic. The Android system navigation bar was removed and
  every screen is framed at a true 1080×2400 ratio. No UI was fabricated or
  redesigned.
- The hero, product section, dedicated **Themes** chapter, and mobile menu
  include a **Theme** switcher: System · Forest · Ocean · White · Dark. The selection is
  applied at `html[data-site-theme]`, so the whole marketing site changes —
  canvas, type, glass, nav, photography scrims, and every phone screen. **System**
  follows the visitor's light/dark OS preference (White or Dark). The choice is
  stored under `nudgey-website-app-theme` and restored before first paint.
- **Theme parity:** the website mirrors five of the Android app's seven themes (System, Forest,
  Ocean, White/Simple Light, Dark/Plain Dark). Ocean uses the supplied screen set in
  `public/images/screens/ocean` plus an Ocean art pack in `public/images/art/ocean-*`. Ocean Light,
  Simple Light, Charcoal, and Plain Dark are app-only for now.
- Themes are data-driven: add an entry to `appThemeChoices`/`appThemeLabels`, a screen folder, a CSS
  token block, and (optionally) an art override. Fire and Space can follow the same pattern.
- **App artwork** (forest backgrounds, saplings, notification art) is from the
  app's Compose resources.
- **Brand icon** is the approved Mindful Pause artwork; it is not recolored or
  redrawn.
- **Forest photography** is from Unsplash and is credited in the footer.
- Copy reflects the app's README and brand system. There are no invented
  download links, ratings, testimonials, or usage statistics.

## Accessibility & performance notes

- Respects `prefers-reduced-motion`; Lenis smooth scrolling is disabled for
  reduced-motion visitors and touch devices use native scrolling.
- Semantic landmarks, skip link, visible focus rings, labelled tabs, accessible
  accordions, native modal dialog, and descriptive image alternatives.
- Transform/opacity animations; lazy-loaded below-the-fold images; responsive
  WebP assets; self-hosted WOFF2 fonts; no client-side analytics.
