"use client";

import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useRef,
  useState,
} from "react";
import Image from "next/image";
import { Check, Copy, Mail, X } from "lucide-react";
import { motion, useReducedMotion } from "motion/react";
import { useLenis } from "lenis/react";
import { useAppTheme } from "@/components/app-theme";
import { site } from "@/lib/site";

const EarlyAccessContext = createContext<{ open: () => void } | null>(null);

export function useEarlyAccess() {
  const value = useContext(EarlyAccessContext);
  if (!value) {
    throw new Error("useEarlyAccess must be used inside EarlyAccessProvider");
  }
  return value;
}

const mailtoHref = `mailto:${site.email}?subject=${encodeURIComponent(
  "Nudgey early access",
)}&body=${encodeURIComponent(
  "Hi Nudgey team,\n\nI'd love to join the early-access list for Nudgey on Android.\n\nThanks!",
)}`;

export function EarlyAccessProvider({
  children,
}: {
  children: React.ReactNode;
}) {
  const [isOpen, setIsOpen] = useState(false);
  const { resolved } = useAppTheme();
  const mark =
    resolved === "ocean"
      ? "/images/brand/nudgey-mark-ocean-192.webp"
      : "/images/brand/nudgey-mark-192.webp";
  const markGlow =
    resolved === "ocean"
      ? "rgba(79,227,208,0.68)"
      : "rgba(24,200,120,0.7)";
  const [copyStatus, setCopyStatus] = useState<
    "idle" | "copied" | "failed"
  >("idle");
  const dialogRef = useRef<HTMLDialogElement>(null);
  const reduceMotion = useReducedMotion();
  const lenis = useLenis();

  const open = useCallback(() => {
    setCopyStatus("idle");
    setIsOpen(true);
  }, []);

  const close = useCallback(() => setIsOpen(false), []);

  useEffect(() => {
    const dialog = dialogRef.current;
    if (!dialog) return;

    if (isOpen && !dialog.open) {
      dialog.showModal();
    }

    if (!isOpen && dialog.open) {
      dialog.close();
    }
  }, [isOpen]);

  useEffect(() => {
    const dialog = dialogRef.current;
    if (!dialog) return;

    const handleClose = () => setIsOpen(false);
    dialog.addEventListener("close", handleClose);
    return () => dialog.removeEventListener("close", handleClose);
  }, []);

  useEffect(() => {
    if (!isOpen) return;

    const dialog = dialogRef.current;

    const handleKeyDown = (event: KeyboardEvent) => {
      if (event.key === "Escape") {
        event.preventDefault();
        setIsOpen(false);
        return;
      }

      if (event.key !== "Tab" || !dialog) return;

      const focusables = Array.from(
        dialog.querySelectorAll<HTMLElement>(
          'a[href], button:not([disabled]), [tabindex]:not([tabindex="-1"])',
        ),
      ).filter((element) => element.getClientRects().length > 0);

      if (!focusables.length) return;

      const first = focusables[0];
      const last = focusables[focusables.length - 1];
      const activeElement = document.activeElement as HTMLElement | null;

      if (
        event.shiftKey &&
        (activeElement === first || !dialog.contains(activeElement))
      ) {
        event.preventDefault();
        last.focus();
      } else if (
        !event.shiftKey &&
        (activeElement === last || !dialog.contains(activeElement))
      ) {
        event.preventDefault();
        first.focus();
      }
    };

    window.addEventListener("keydown", handleKeyDown);
    return () => window.removeEventListener("keydown", handleKeyDown);
  }, [isOpen]);

  useEffect(() => {
    if (!isOpen) return;

    const previousOverflow = document.body.style.overflow;
    document.body.style.overflow = "hidden";
    lenis?.stop();

    return () => {
      document.body.style.overflow = previousOverflow;
      lenis?.start();
    };
  }, [isOpen, lenis]);

  useEffect(() => {
    if (copyStatus !== "copied") return;
    const timeout = window.setTimeout(() => setCopyStatus("idle"), 2200);
    return () => window.clearTimeout(timeout);
  }, [copyStatus]);

  const copyEmail = async () => {
    let copied = false;

    if (navigator.clipboard && window.isSecureContext) {
      try {
        await navigator.clipboard.writeText(site.email);
        copied = true;
      } catch {
        copied = false;
      }
    }

    // Clipboard API can be unavailable or blocked in embedded/older browsers.
    // Keep a no-permission fallback so the button always does something useful.
    if (!copied) {
      const textarea = document.createElement("textarea");
      textarea.value = site.email;
      textarea.setAttribute("readonly", "");
      textarea.style.cssText =
        "position:fixed;top:0;left:-9999px;width:1px;height:1px;opacity:0;";
      document.body.appendChild(textarea);
      textarea.select();
      textarea.setSelectionRange(0, site.email.length);
      try {
        copied = document.execCommand("copy");
      } catch {
        copied = false;
      }
      textarea.remove();
    }

    setCopyStatus(copied ? "copied" : "failed");
  };

  return (
    <EarlyAccessContext.Provider value={{ open }}>
      {children}

      <dialog
        ref={dialogRef}
        aria-labelledby="early-access-title"
        className="m-auto w-[calc(100%-2rem)] max-w-[34rem] overflow-visible rounded-[2rem] bg-transparent p-0 text-left text-cream outline-none"
        onClick={(event) => {
          if (event.target === dialogRef.current) close();
        }}
        onCancel={(event) => {
          event.preventDefault();
          close();
        }}
      >
        <motion.div
          initial={reduceMotion ? false : { opacity: 0, y: 20, scale: 0.975 }}
          animate={isOpen ? { opacity: 1, y: 0, scale: 1 } : { opacity: 0, y: 12, scale: 0.985 }}
          transition={{ duration: 0.4, ease: [0.16, 1, 0.3, 1] }}
          className="glass-deep relative overflow-hidden rounded-[2rem] p-7 shadow-[0_50px_140px_-30px_rgba(0,0,0,0.95)] sm:p-9"
          onClick={(event) => event.stopPropagation()}
        >
          <div
            aria-hidden="true"
            className="pointer-events-none absolute -right-24 -top-28 h-64 w-64 rounded-full bg-emerald/20 blur-[80px]"
          />
          <div className="noise-overlay" />

          <button
            type="button"
            onClick={close}
            aria-label="Close early access dialog"
            className="absolute right-4 top-4 z-10 grid h-9 w-9 place-items-center rounded-full border border-white/10 bg-white/5 text-cream/70 transition hover:bg-white/10 hover:text-cream"
          >
            <X className="h-4 w-4" aria-hidden="true" />
          </button>

          <div className="relative">
            <div
              className="relative h-14 w-14 overflow-hidden rounded-2xl ring-1 ring-white/15"
              style={{ boxShadow: `0 0 36px -4px ${markGlow}` }}
            >
              <Image
                src={mark}
                alt=""
                fill
                sizes="56px"
                className="object-cover"
              />
            </div>

            <p className="eyebrow mt-6">
              <span className="eyebrow-dot" aria-hidden="true" />
              Early access
            </p>
            <h2
              id="early-access-title"
              className="display-lg mt-4 max-w-sm text-[2rem] sm:text-[2.4rem]"
            >
              A calmer phone is closer than you think.
            </h2>
            <p className="copy-base mt-4 max-w-md">
              Nudgey is in active development on Android. Want a nudge when
              the first public build is ready? Send us a note — no list, no
              noise.
            </p>

            <div className="mt-7 flex flex-col gap-3 sm:flex-row">
              <a
                href={mailtoHref}
                className="btn-sheen group inline-flex h-12 items-center justify-center gap-2.5 rounded-full bg-lime px-6 text-[0.85rem] font-semibold text-forest transition hover:bg-lime-soft"
              >
                <Mail className="h-4 w-4" strokeWidth={1.8} aria-hidden="true" />
                Email for early access
              </a>
              <button
                type="button"
                onClick={copyEmail}
                className="inline-flex h-12 items-center justify-center gap-2.5 rounded-full border border-white/12 bg-white/[0.04] px-5 text-[0.82rem] font-semibold text-cream/85 transition hover:border-white/20 hover:bg-white/[0.08]"
              >
                {copyStatus === "copied" ? (
                  <Check className="h-4 w-4 text-lime" aria-hidden="true" />
                ) : (
                  <Copy className="h-4 w-4" aria-hidden="true" />
                )}
                {copyStatus === "copied" ? "Copied" : "Copy email"}
              </button>
            </div>

            <p
              role="status"
              aria-live="polite"
              className="mt-2 min-h-4 text-[0.7rem] leading-relaxed text-sage-dim"
            >
              {copyStatus === "copied"
                ? "Email copied to clipboard."
                : copyStatus === "failed"
                  ? "Select the email address below to copy it manually."
                  : ""}
            </p>

            <p className="mt-2 text-[0.72rem] leading-relaxed text-sage-dim">
              This opens your email app. You can also reach the Nudgey team at{" "}
              <span className="select-all break-all font-medium text-cream/75">
                {site.email}
              </span>
              .
            </p>

            <div className="mt-7 flex items-center justify-between gap-4 border-t border-white/8 pt-5 text-[0.72rem] text-sage-dim">
              <a
                href={site.privacyUrl}
                target="_blank"
                rel="noreferrer noopener"
                className="link-underline text-sage transition hover:text-cream"
              >
                Privacy Policy
              </a>
              <span>Android-first · Local-first</span>
            </div>
          </div>
        </motion.div>
      </dialog>
    </EarlyAccessContext.Provider>
  );
}
