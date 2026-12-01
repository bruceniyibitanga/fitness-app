import type { Metadata } from "next";
import Link from "next/link";
import { workoutHub, workouts } from "@/content/workouts";
import { workoutHubStructuredData } from "@/lib/workout-schema";
import { JsonLd } from "@/components/JsonLd";
import { Header } from "@/components/layout/Header";
import { Footer } from "@/components/layout/Footer";
import { PhotoFill } from "@/components/ui/PhotoFill";

export const metadata: Metadata = {
  title: workoutHub.title,
  description: workoutHub.description,
  alternates: { canonical: "/workouts" },
  openGraph: { type: "website", url: "/workouts", title: workoutHub.title, description: workoutHub.description },
};

/** The workouts hub: a ruled header, then each workout as a photo card. */
export default function WorkoutsPage() {
  return (
    <>
      <JsonLd data={workoutHubStructuredData(workouts)} />
      <Header />
      <main>
        <header className="border-b border-line">
          <div className="rail cell pt-36 md:pt-40">
            <nav aria-label="Breadcrumb" className="mono text-[10px] text-muted">
              <ol className="flex items-center gap-x-2.5">
                <li>
                  <Link href="/" className="inline-flex min-h-11 items-center hover:text-text">
                    Home
                  </Link>
                </li>
                <li aria-hidden="true">/</li>
                <li aria-current="page">Workouts</li>
              </ol>
            </nav>
            <h1 className="figure intro intro-2 mt-10 text-[clamp(56px,8vw,128px)] leading-[0.88]">
              {workoutHub.h1[0]}
              <br />
              <span className="text-accent">{workoutHub.h1[1]}</span>
            </h1>
            <p className="intro intro-3 mt-8 max-w-[560px] text-lg leading-relaxed text-soft">{workoutHub.lede}</p>
          </div>
        </header>
        <section aria-label="The workouts" className="border-b border-line">
          <ul className="rail grid gap-px bg-line md:grid-cols-2">
            {workouts.map((workout, i) => (
              <li key={workout.slug}>
                <Link href={`/workouts/${workout.slug}`} className="group on-photo zoom relative block h-[420px] overflow-hidden bg-surface md:h-[520px]">
                  <div className="absolute inset-0 transition-transform duration-[900ms] ease-[cubic-bezier(.2,.7,.1,1)] group-hover:scale-[1.04]">
                    <PhotoFill photo={workout.photo} sizes="(min-width: 768px) 50vw, 100vw" position={workout.photoPosition} />
                  </div>
                  <div aria-hidden="true" className="shade-up absolute inset-0" />
                  <div className="absolute inset-x-0 bottom-0 p-6">
                    <p className="mono text-[10px] text-muted">
                      <b className="font-medium text-accent">{String(i + 1).padStart(2, "0")} · </b>
                      {workout.exercises.length} exercises · No weights
                    </p>
                    <h2 className="mt-2 text-[32px] leading-none font-[750] tracking-[-0.02em] [font-stretch:90%]">{workout.name}</h2>
                    <p className="mono mt-3.5 text-[11px] text-accent">
                      See the workout <span aria-hidden="true">→</span>
                    </p>
                  </div>
                </Link>
              </li>
            ))}
          </ul>
        </section>
      </main>
      <Footer />
    </>
  );
}
