"use client";

import { useEffect, useRef, useState } from "react";
import { AnimatePresence, motion, useReducedMotion } from "motion/react";
import { ArrowUpRight, Menu, X } from "lucide-react";
import { useLenis } from "lenis/react";
import { navLinks, site } from "@/lib/site";
import { cn } from "@/lib/utils";
import { Logo } from "@/components/ui/logo";
import { ActionLink } from "@/components/ui/action-link";
import { AppThemeSwitcher } from "@/components/app-theme";
import { useEarlyAccess } from "@/components/early-access";

const sectionIds = navLinks.map((link) => link.href.replace("#", ""));

export function Navbar({ homeBase = "" }: { homeBase?: string }) {
  const [scrolled, setScrolled] = useState(false);
  const [menuOpen, setMenuOpen] = useState(false);
  const [active, setActive] = useState<string>("");
  const reduceMotion = useReducedMotion();
  const { open } = useEarlyAccess();
  const lenis = useLenis();
  const menuRef = useRef<HTMLDivElement>(null);
  const toggleRef = useRef<HTMLButtonElement>(null);

  useEffect(() => {
    const update = () => {
      const y = window.scrollY;
      setScrolled(y > 20);
      if (y < 220) setActive("");
    };
    update();
    window.addEventListener("scroll", update, { passive: true });
    return () => window.removeEventListener("scroll", update);
  }, []);

  useEffect(() => {
    const elements = sectionIds
      .map((id) => document.getElementById(id))
      .filter((element): element is HTMLElement => Boolean(element));

    if (!elements.length) return;

    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            setActive(`#${entry.target.id}`);
          }
        });
      },
      { rootMargin: "-30% 0px -58% 0px", threshold: 0 },
    );

    elements.forEach((element) => observer.observe(element));
    return () => observer.disconnect();
  }, []);

  useEffect(() => {
    if (!menuOpen) return;

    const previousOverflow = document.body.style.overflow;
    document.body.style.overflow = "hidden";
    lenis?.stop();
    window.setTimeout(() => menuRef.current?.focus(), 60);

    const handleKeyDown = (event: KeyboardEvent) => {
      if (event.key === "Escape") {
        setMenuOpen(false);
        toggleRef.current?.focus();
        return;
      }

      if (event.key !== "Tab" || !menuRef.current) return;

      const panelFocusables = Array.from(
        menuRef.current.querySelectorAll<HTMLElement>(
          'a[href], button:not([disabled]), [tabindex]:not([tabindex="-1"])',
        ),
      );
      const focusables = [
        toggleRef.current,
        ...panelFocusables,
      ].filter((element): element is HTMLElement => Boolean(element));

      if (!focusables.length) return;

      const first = focusables[0];
      const last = focusables[focusables.length - 1];
      const activeElement = document.activeElement as HTMLElement | null;

      if (!event.shiftKey && activeElement === last) {
        event.preventDefault();
        first.focus();
      } else if (event.shiftKey && activeElement === first) {
        event.preventDefault();
        last.focus();
      }
    };

    window.addEventListener("keydown", handleKeyDown);

    return () => {
      document.body.style.overflow = previousOverflow;
      lenis?.start();
      window.removeEventListener("keydown", handleKeyDown);
    };
  }, [menuOpen, lenis]);

  const openEarlyAccess = () => {
    setMenuOpen(false);
    open();
  };

  const sectionHref = (href: string) =>
    href.startsWith("#") ? `${homeBase}${href}` : href;
  const homeHref = homeBase ? "/" : "#top";

  return (
    <>
      <header className="pointer-events-none fixed inset-x-0 top-0 z-50 px-3.5 pt-3 sm:px-6 sm:pt-4">
        <div
          data-scrolled={scrolled || menuOpen}
          className="liquid-toolbar pointer-events-auto mx-auto flex h-[4.2rem] w-full max-w-[84rem] items-center px-3 sm:px-4"
        >
          <div className="relative z-10 flex w-full items-center justify-between gap-4">
            <a
              href={homeHref}
              aria-label="Nudgey — back to top"
              className="shrink-0 rounded-xl"
              onClick={() => setMenuOpen(false)}
            >
              <Logo priority />
            </a>

            <nav aria-label="Primary" className="hidden items-center gap-0.5 lg:flex">
              {navLinks.map((link) => (
                <a
                  key={link.href}
                  href={sectionHref(link.href)}
                  aria-current={active === link.href ? "location" : undefined}
                  className={cn(
                    "relative isolate rounded-full px-3.5 py-2 text-[0.79rem] font-medium transition-colors duration-300",
                    active === link.href
                      ? "text-cream"
                      : "text-cream/62 hover:bg-white/[0.045] hover:text-cream",
                  )}
                >
                  {active === link.href && (
                    <motion.span
                      layoutId="liquid-nav-active"
                      aria-hidden="true"
                      className="absolute inset-0 -z-10 rounded-full border border-white/10 bg-white/[0.07] shadow-[inset_0_1px_0_rgba(255,255,255,0.18),0_4px_14px_-8px_rgba(0,0,0,0.65)]"
                      transition={
                        reduceMotion
                          ? { duration: 0 }
                          : { type: "spring", stiffness: 360, damping: 34 }
                      }
                    />
                  )}
                  <span className="relative">{link.label}</span>
                </a>
              ))}
            </nav>

            <div className="hidden items-center gap-4 lg:flex">
              <a
                href={sectionHref("#approach")}
                className="link-underline text-[0.78rem] font-medium text-cream/60 transition hover:text-cream"
              >
                Our approach
              </a>
              <span aria-hidden="true" className="h-5 w-px bg-white/10" />
              <ActionLink onClick={openEarlyAccess}>Get Nudgey</ActionLink>
            </div>

            <div className="flex items-center gap-3">
              <div className="hidden md:block lg:hidden">
                <ActionLink onClick={openEarlyAccess}>Get Nudgey</ActionLink>
              </div>
              <button
                ref={toggleRef}
                type="button"
                onClick={() => setMenuOpen((current) => !current)}
                aria-expanded={menuOpen}
                aria-controls="mobile-menu"
                aria-label={menuOpen ? "Close menu" : "Open menu"}
                className="grid h-10 w-10 shrink-0 place-items-center rounded-full border border-white/15 bg-white/[0.06] text-cream shadow-[inset_0_1px_0_rgba(255,255,255,0.2),0_6px_18px_-10px_rgba(0,0,0,0.7)] backdrop-blur-md transition hover:bg-white/12 lg:hidden"
              >
                {menuOpen ? (
                  <X className="h-5 w-5" aria-hidden="true" />
                ) : (
                  <Menu className="h-5 w-5" aria-hidden="true" />
                )}
              </button>
            </div>
          </div>
        </div>
      </header>

      <AnimatePresence>
        {menuOpen && (
          <motion.div
            id="mobile-menu"
            ref={menuRef}
            role="dialog"
            aria-modal="true"
            aria-label="Site menu"
            tabIndex={-1}
            initial={reduceMotion ? false : { opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            transition={{ duration: 0.35, ease: [0.16, 1, 0.3, 1] }}
            className="fixed inset-0 z-40 flex flex-col overflow-y-auto bg-canvas-deep px-6 pb-8 pt-28 outline-none lg:hidden"
          >
            <div className="pointer-events-none absolute inset-0 overflow-hidden">
              <div className="absolute -right-24 top-20 h-72 w-72 rounded-full bg-emerald/10 blur-[90px]" />
              <div className="absolute -left-20 bottom-10 h-64 w-64 rounded-full bg-lime/5 blur-[80px]" />
            </div>

            <nav aria-label="Mobile primary" className="relative flex flex-col">
              {navLinks.map((link, index) => (
                <motion.a
                  key={link.href}
                  href={sectionHref(link.href)}
                  onClick={() => setMenuOpen(false)}
                  initial={reduceMotion ? false : { opacity: 0, y: 14 }}
                  animate={{ opacity: 1, y: 0 }}
                  transition={{
                    duration: 0.45,
                    delay: 0.05 + index * 0.05,
                    ease: [0.16, 1, 0.3, 1],
                  }}
                  className="group flex items-center justify-between border-b border-white/8 py-5 font-display text-[1.8rem] font-bold tracking-[-0.04em] text-cream/90 transition hover:text-lime"
                >
                  {link.label}
                  <ArrowUpRight
                    className="h-5 w-5 text-cream/30 transition group-hover:text-lime"
                    strokeWidth={1.6}
                    aria-hidden="true"
                  />
                </motion.a>
              ))}
            </nav>

            <div className="relative mt-auto space-y-5 pt-10">
              <motion.div
                initial={reduceMotion ? false : { opacity: 0, y: 12 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ duration: 0.45, delay: 0.24 }}
              >
                <AppThemeSwitcher />
              </motion.div>
              <motion.button
                type="button"
                onClick={openEarlyAccess}
                initial={reduceMotion ? false : { opacity: 0, y: 12 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ duration: 0.45, delay: 0.28 }}
                className="btn-sheen flex h-[3.4rem] w-full items-center justify-center gap-2 rounded-full bg-lime text-[0.9rem] font-semibold text-forest"
              >
                Get Nudgey
                <ArrowUpRight className="h-4 w-4" strokeWidth={1.8} aria-hidden="true" />
              </motion.button>
              <div className="flex items-center justify-between gap-4 text-[0.68rem] text-sage-dim">
                <a href={`mailto:${site.email}`} className="link-underline truncate hover:text-cream">
                  {site.email}
                </a>
                <a
                  href={site.privacyUrl}
                  target="_blank"
                  rel="noreferrer noopener"
                  className="link-underline shrink-0 hover:text-cream"
                >
                  Privacy
                </a>
              </div>
            </div>
          </motion.div>
        )}
      </AnimatePresence>
    </>
  );
}
