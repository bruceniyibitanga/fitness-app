import Link from "next/link";
import { nav, site } from "@/content/site";
import { LogoMark } from "./Logo";
import { ThemeToggle } from "./ThemeToggle";

export function Header() {
  return (
    <header className="absolute inset-x-0 top-0 z-10">
      <nav aria-label="Main" className="wrap flex min-h-[88px] flex-wrap items-center justify-between gap-x-8 gap-y-3">
        <Link href="/" className="flex min-h-11 items-center gap-3">
          <span className="text-accent">
            <LogoMark />
          </span>
          <span className="mono text-[13px] font-medium tracking-[0.24em]">{site.name}</span>
          {/* The app is in closed beta testing. The tag says so; people still sign up for early access. */}
          <span className="mono border border-accent px-1.5 py-0.5 text-[9px] text-accent">Beta</span>
        </Link>
        <div className="flex flex-wrap items-center gap-x-6 gap-y-1">
          {nav.map((item) => (
            <Link key={item.href} href={item.href} className="mono hidden py-3.5 text-[11px] text-soft transition-colors hover:text-text md:inline">
              {item.label}
            </Link>
          ))}
          <ThemeToggle />
          <Link href="/#join" className="button-accent inline-flex min-h-11 items-center px-5 text-sm">
            Get early access
          </Link>
        </div>
      </nav>
    </header>
  );
}
