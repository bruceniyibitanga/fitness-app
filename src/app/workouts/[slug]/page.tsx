import type { Metadata } from "next";
import { notFound } from "next/navigation";
import { WORKOUT_SLUGS, getWorkout } from "@/content/workouts";
import { photos } from "@/content/photos";
import { workoutStructuredData } from "@/lib/workout-schema";
import { JsonLd } from "@/components/JsonLd";
import { Header } from "@/components/layout/Header";
import { Footer } from "@/components/layout/Footer";
import { WorkoutPage } from "@/components/workouts/WorkoutPage";

// Only the listed workouts exist; anything else is a 404 rather than a render attempt.
export const dynamicParams = false;

export function generateStaticParams() {
  return WORKOUT_SLUGS.map((slug) => ({ slug }));
}

export async function generateMetadata({ params }: PageProps<"/workouts/[slug]">): Promise<Metadata> {
  const workout = getWorkout((await params).slug);
  if (!workout) return {};
  const url = `/workouts/${workout.slug}`;
  return {
    title: workout.title,
    description: workout.description,
    alternates: { canonical: url },
    openGraph: {
      type: "article",
      url,
      title: workout.title,
      description: workout.description,
      images: [{ url: photos[workout.photo].src, alt: photos[workout.photo].alt }],
    },
    twitter: { card: "summary_large_image", title: workout.title, description: workout.description },
  };
}

export default async function Page({ params }: PageProps<"/workouts/[slug]">) {
  const workout = getWorkout((await params).slug);
  if (!workout) notFound();
  return (
    <>
      <JsonLd data={workoutStructuredData(workout)} />
      <Header />
      <main>
        <WorkoutPage workout={workout} />
      </main>
      <Footer />
    </>
  );
}
