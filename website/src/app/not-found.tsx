import type { Metadata } from "next";
import Image from "next/image";
import { Navbar } from "@/components/navbar";
import { Footer } from "@/components/footer";
import { Eyebrow } from "@/components/ui/eyebrow";
import { ActionLink } from "@/components/ui/action-link";

export const metadata: Metadata = {
  title: "Page not found",
  robots: {
    index: false,
    follow: false,
  },
};

export default function NotFound() {
  return (
    <>
      <Navbar homeBase="/" />
      <main
        id="main"
        tabIndex={-1}
        className="relative isolate flex min-h-[85svh] items-center overflow-hidden bg-canvas pb-24 pt-32 outline-none"
      >
        <Image
          src="/images/art/forest-calm.webp"
          alt=""
          fill
          sizes="100vw"
          className="final-photo object-cover object-[center_55%]"
        />
        <div aria-hidden="true" className="final-scrim absolute inset-0" />
        <div className="noise-overlay" aria-hidden="true" />

        <div className="container-x relative text-center">
          <Eyebrow className="justify-center">404 — A quiet detour</Eyebrow>
          <h1 className="display-xl mx-auto mt-7 max-w-3xl">
            This path has gone quiet.
          </h1>
          <p className="copy-lg mx-auto mt-6 max-w-lg">
            The page you were looking for is not here. Take a breath, and head
            back to somewhere green.
          </p>
          <div className="mt-9 flex flex-col items-center justify-center gap-3 sm:flex-row">
            <ActionLink href="/">Back to Nudgey</ActionLink>
            <ActionLink href="/#features" variant="secondary">
              Explore the product
            </ActionLink>
          </div>
        </div>
      </main>
      <Footer homeBase="/" />
    </>
  );
}
