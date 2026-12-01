import type { Workout } from "@/content/workouts";
import { workoutHub } from "@/content/workouts";
import { photos } from "@/content/photos";
import { site } from "@/content/site";

const publisher = { "@id": `${site.url}/#publisher` };

function breadcrumbs(items: { name: string; url: string }[]) {
  return {
    "@type": "BreadcrumbList",
    itemListElement: items.map((item, i) => ({ "@type": "ListItem", position: i + 1, name: item.name, item: item.url })),
  };
}

/** JSON-LD for one workout: the article, where it sits, its exercises in order, and its FAQ word for word. */
export function workoutStructuredData(workout: Workout) {
  const url = `${site.url}/workouts/${workout.slug}`;
  return {
    "@context": "https://schema.org",
    "@graph": [
      {
        "@type": "Article",
        "@id": `${url}#article`,
        headline: workout.h1.join(" "),
        description: workout.description,
        image: photos[workout.photo].src,
        inLanguage: "en-AU",
        datePublished: workout.updated,
        dateModified: workout.updated,
        author: publisher,
        publisher,
        mainEntityOfPage: url,
      },
      {
        "@type": "ItemList",
        "@id": `${url}#exercises`,
        name: `${workout.name} exercises, easiest first`,
        itemListOrder: "https://schema.org/ItemListOrderAscending",
        itemListElement: workout.exercises.map((exercise, i) => ({ "@type": "ListItem", position: i + 1, name: exercise.name })),
      },
      breadcrumbs([
        { name: "Home", url: site.url },
        { name: "Workouts", url: `${site.url}/workouts` },
        { name: workout.name, url },
      ]),
      {
        "@type": "FAQPage",
        "@id": `${url}#faq`,
        mainEntity: workout.faq.map((item) => ({ "@type": "Question", name: item.q, acceptedAnswer: { "@type": "Answer", text: item.a } })),
      },
    ],
  };
}

export function workoutHubStructuredData(all: Workout[]) {
  const url = `${site.url}/workouts`;
  return {
    "@context": "https://schema.org",
    "@graph": [
      {
        "@type": "CollectionPage",
        "@id": `${url}#page`,
        name: workoutHub.title,
        description: workoutHub.description,
        url,
        inLanguage: "en-AU",
        publisher,
        hasPart: all.map((w) => ({ "@type": "Article", headline: w.h1.join(" "), url: `${url}/${w.slug}` })),
      },
      breadcrumbs([
        { name: "Home", url: site.url },
        { name: "Workouts", url },
      ]),
    ],
  };
}
