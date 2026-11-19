import type { Metadata, Viewport } from "next";
import localFont from "next/font/local";
import "./globals.css";
import { Providers } from "./providers";
import { site } from "@/lib/site";
import { DEFAULT_APP_THEME, appThemeChoices } from "@/lib/app-theme";

const manrope = localFont({
  src: [
    { path: "../fonts/manrope_semibold.woff2", weight: "600", style: "normal" },
    { path: "../fonts/manrope_bold.woff2", weight: "700", style: "normal" },
    { path: "../fonts/manrope_extra_bold.woff2", weight: "800", style: "normal" },
  ],
  variable: "--font-manrope",
  display: "swap",
  fallback: ["ui-sans-serif", "system-ui", "sans-serif"],
});

const inter = localFont({
  src: [
    { path: "../fonts/inter_regular.woff2", weight: "400", style: "normal" },
    { path: "../fonts/inter_medium.woff2", weight: "500", style: "normal" },
    { path: "../fonts/inter_semibold.woff2", weight: "600", style: "normal" },
  ],
  variable: "--font-inter",
  display: "swap",
  fallback: ["ui-sans-serif", "system-ui", "sans-serif"],
});

export const metadata: Metadata = {
  metadataBase: new URL(site.url),
  title: {
    default: "Nudgey — Make room for what matters.",
    template: "%s — Nudgey",
  },
  description: site.description,
  applicationName: site.name,
  category: "productivity",
  keywords: [
    "Nudgey",
    "digital wellbeing",
    "mindful scrolling",
    "focus app",
    "screen time",
    "mindfulness",
    "Android focus app",
    "healthy screen habits",
  ],
  authors: [{ name: "Nudgey" }],
  creator: "Nudgey",
  alternates: {
    canonical: "/",
  },
  icons: {
    icon: [{ url: "/images/brand/favicon-32.png", sizes: "32x32", type: "image/png" }],
    apple: [{ url: "/images/brand/apple-touch-icon.png", sizes: "180x180", type: "image/png" }],
    shortcut: "/images/brand/favicon-32.png",
  },
  manifest: "/site.webmanifest",
  openGraph: {
    type: "website",
    locale: "en_US",
    url: site.url,
    siteName: "Nudgey",
    title: "Nudgey — Make room for what matters.",
    description:
      "A little more mindful. Every day. Turn autopilot scrolling into a small, intentional pause.",
    images: [
      {
        url: "/og/nudgey-og-ocean.jpg",
        width: 1200,
        height: 630,
        alt: "Nudgey — make room for what matters under the ocean.",
      },
    ],
  },
  twitter: {
    card: "summary_large_image",
    title: "Nudgey — Make room for what matters.",
    description:
      "A calm digital-wellbeing companion. Less scrolling, more living.",
    images: ["/og/nudgey-og-ocean.jpg"],
  },
  robots: {
    index: true,
    follow: true,
    googleBot: {
      index: true,
      follow: true,
      "max-image-preview": "large",
      "max-snippet": -1,
    },
  },
};

export const viewport: Viewport = {
  width: "device-width",
  initialScale: 1,
  themeColor: "#02121F",
  colorScheme: "light dark",
};

const themeInitScript = `
(function () {
  try {
    var key = "nudgey-website-app-theme";
    var validChoices = ${JSON.stringify(appThemeChoices)};
    var choice = window.localStorage.getItem(key);
    if (validChoices.indexOf(choice) === -1) {
      choice = ${JSON.stringify(DEFAULT_APP_THEME)};
    }
    var resolved = choice === "system"
      ? (window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "white")
      : choice;
    var root = document.documentElement;
    root.dataset.siteTheme = resolved;
    root.dataset.themeChoice = choice;
    root.style.colorScheme = resolved === "white" ? "light" : "dark";

    if (
      resolved !== "forest" &&
      (window.location.pathname === "/" || window.location.pathname === "/index.html")
    ) {
      var preload = document.createElement("link");
      preload.rel = "preload";
      preload.as = "image";
      preload.href = "/images/screens/" + resolved + "/home.webp";
      document.head.appendChild(preload);
    }
  } catch (_) {}
})();
`;

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html
      lang="en"
      suppressHydrationWarning
      data-site-theme="ocean"
      data-theme-choice="ocean"
      className={`${manrope.variable} ${inter.variable}`}
    >
      <head>
        <script dangerouslySetInnerHTML={{ __html: themeInitScript }} />
      </head>
      <body className="bg-canvas font-sans text-cream antialiased">
        {/* Lightning CSS currently emits only the Safari-prefixed
            backdrop-filter for our targets. Keep the standard property too
            so Chromium and Firefox get real glass, not just a tinted pane. */}
        <style
          dangerouslySetInnerHTML={{
            __html: `
              .liquid-toolbar {
                -webkit-backdrop-filter: blur(28px) saturate(180%);
                backdrop-filter: blur(28px) saturate(180%);
              }
              .glass {
                -webkit-backdrop-filter: blur(20px);
                backdrop-filter: blur(20px);
              }
              .glass-deep {
                -webkit-backdrop-filter: blur(22px);
                backdrop-filter: blur(22px);
              }
              dialog::backdrop {
                -webkit-backdrop-filter: blur(10px);
                backdrop-filter: blur(10px);
              }
            `,
          }}
        />
        <a
          href="#main"
          className="sr-only focus:not-sr-only focus:fixed focus:left-4 focus:top-4 focus:z-[100] focus:rounded-full focus:bg-lime focus:px-5 focus:py-3 focus:text-sm focus:font-semibold focus:text-forest"
        >
          Skip to content
        </a>
        <Providers>{children}</Providers>
      </body>
    </html>
  );
}
