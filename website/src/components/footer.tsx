import Image from "next/image";
import { ArrowUpRight, Mail } from "lucide-react";
import { Logo } from "@/components/ui/logo";
import { site } from "@/lib/site";

const productLinks = [
  { label: "Features", href: "#features" },
  { label: "Themes", href: "#themes" },
  { label: "Our approach", href: "#approach" },
  { label: "How it works", href: "#how-it-works" },
  { label: "Benefits", href: "#benefits" },
];

const companyLinks = [
  { label: "FAQ", href: "#faq" },
  { label: "Contact", href: `mailto:${site.email}` },
  { label: "Press & early access", href: `mailto:${site.email}?subject=${encodeURIComponent("Nudgey press & early access")}` },
];

export function Footer({ homeBase = "" }: { homeBase?: string }) {
  const sectionHref = (href: string) =>
    href.startsWith("#") ? `${homeBase}${href}` : href;

  return (
    <footer className="relative overflow-hidden border-t border-white/[0.06] bg-canvas-deep">
      <div
        aria-hidden="true"
        className="absolute -right-40 -top-32 h-[30rem] w-[30rem] rounded-full bg-emerald/[0.04] blur-[110px]"
      />

      <div className="container-x relative pt-16 sm:pt-20">
        <div className="grid gap-12 pb-14 md:grid-cols-[1.5fr_1fr_1fr_1fr] md:gap-10">
          <div className="max-w-sm">
            <a
              href={homeBase ? `/${homeBase === "/" ? "" : homeBase}#top` : "#top"}
              aria-label="Nudgey — back to top"
              className="inline-block rounded-lg"
            >
              <Logo />
            </a>
            <p className="mt-5 text-[0.84rem] leading-relaxed text-sage">
              A calmer phone, and a little more life outside it. Nudgey is an
              Android-first digital-wellbeing companion built around small,
              intentional moments.
            </p>
            <a
              href={`mailto:${site.email}`}
              className="mt-5 inline-flex items-center gap-2 text-[0.8rem] font-medium text-cream/75 transition hover:text-lime"
            >
              <Mail className="h-3.5 w-3.5 text-lime/70" strokeWidth={1.7} aria-hidden="true" />
              {site.email}
            </a>
          </div>

          <div>
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.2em] text-sage-dim">
              Product
            </p>
            <ul className="mt-5 space-y-3">
              {productLinks.map((link) => (
                <li key={link.label}>
                  <a
                    href={sectionHref(link.href)}
                    className="link-underline text-[0.82rem] text-cream/65 transition hover:text-cream"
                  >
                    {link.label}
                  </a>
                </li>
              ))}
            </ul>
          </div>

          <div>
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.2em] text-sage-dim">
              Company
            </p>
            <ul className="mt-5 space-y-3">
              {companyLinks.map((link) => (
                <li key={link.label}>
                  <a
                    href={sectionHref(link.href)}
                    className="link-underline text-[0.82rem] text-cream/65 transition hover:text-cream"
                  >
                    {link.label}
                  </a>
                </li>
              ))}
            </ul>
          </div>

          <div>
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.2em] text-sage-dim">
              Legal
            </p>
            <ul className="mt-5 space-y-3">
              <li>
                <a
                  href={site.privacyUrl}
                  target="_blank"
                  rel="noreferrer noopener"
                  className="link-underline inline-flex items-center gap-1.5 text-[0.82rem] text-cream/65 transition hover:text-cream"
                >
                  Privacy Policy
                  <span className="sr-only"> (opens in a new tab)</span>
                  <ArrowUpRight className="h-3 w-3 text-sage-dim" strokeWidth={1.6} aria-hidden="true" />
                </a>
              </li>
              <li>
                <a
                  href={site.termsUrl}
                  target="_blank"
                  rel="noreferrer noopener"
                  className="link-underline inline-flex items-center gap-1.5 text-[0.82rem] text-cream/65 transition hover:text-cream"
                >
                  Terms of Service
                  <span className="sr-only"> (opens in a new tab)</span>
                  <ArrowUpRight className="h-3 w-3 text-sage-dim" strokeWidth={1.6} aria-hidden="true" />
                </a>
              </li>
              <li>
                <a
                  href={sectionHref("#get-started")}
                  className="link-underline text-[0.82rem] text-cream/65 transition hover:text-cream"
                >
                  Early access
                </a>
              </li>
            </ul>
          </div>
        </div>

        <div className="flex flex-col gap-4 border-t border-white/8 py-7 text-[0.7rem] text-sage-dim sm:flex-row sm:items-center sm:justify-between">
          <p>© {new Date().getFullYear()} Nudgey. All rights reserved.</p>
          <p className="flex flex-wrap items-center gap-x-4 gap-y-2">
            <span>Built with care for quieter days.</span>
            <span>Forest photography via Unsplash</span>
          </p>
        </div>
      </div>

      <div aria-hidden="true" className="pointer-events-none select-none overflow-hidden">
        <Image
          src="/images/brand/nudgey-wordmark.webp"
          alt=""
          width={2400}
          height={629}
          sizes="100vw"
          className="footer-wordmark mx-auto w-full"
        />
      </div>
    </footer>
  );
}
