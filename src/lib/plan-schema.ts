import { beginnerPlan } from "@/content/plan";
import { photos } from "@/content/photos";
import { site } from "@/content/site";

/**
 * JSON-LD for the free plan page: the article, where it sits on the site, and its FAQ
 * word for word. The publisher node is defined on the home page and linked by @id.
 */
export function planStructuredData() {
  const url = `${site.url}${beginnerPlan.path}`;
  const publisher = { "@id": `${site.url}/#publisher` };
  return {
    "@context": "https://schema.org",
    "@graph": [
      {
        "@type": "Article",
        "@id": `${url}#article`,
        headline: beginnerPlan.h1.join(" "),
        description: beginnerPlan.description,
        image: photos[beginnerPlan.photo].src,
        inLanguage: "en-AU",
        datePublished: beginnerPlan.updated,
        dateModified: beginnerPlan.updated,
        author: publisher,
        publisher,
        mainEntityOfPage: url,
        about: { "@type": "Thing", name: "Calisthenics" },
      },
      {
        "@type": "BreadcrumbList",
        itemListElement: [
          { "@type": "ListItem", position: 1, name: "Home", item: site.url },
          { "@type": "ListItem", position: 2, name: "Free plan", item: url },
        ],
      },
      {
        "@type": "FAQPage",
        "@id": `${url}#faq`,
        mainEntity: beginnerPlan.faq.map((item) => ({
          "@type": "Question",
          name: item.q,
          acceptedAnswer: { "@type": "Answer", text: item.a },
        })),
      },
    ],
  };
}
