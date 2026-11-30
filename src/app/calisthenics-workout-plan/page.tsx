import type { Metadata } from "next";
import { beginnerPlan } from "@/content/plan";
import { planStructuredData } from "@/lib/plan-schema";
import { JsonLd } from "@/components/JsonLd";
import { Header } from "@/components/layout/Header";
import { Footer } from "@/components/layout/Footer";
import { PlanPage } from "@/components/plan/PlanPage";

export const metadata: Metadata = {
  title: beginnerPlan.title,
  description: beginnerPlan.description,
  alternates: { canonical: beginnerPlan.path },
  openGraph: { type: "article", url: beginnerPlan.path, title: beginnerPlan.title, description: beginnerPlan.description },
  twitter: { card: "summary_large_image", title: beginnerPlan.title, description: beginnerPlan.description },
};

/** The free beginner plan: the whole plan on the page, and a PDF with no sign-up. */
export default function Page() {
  return (
    <>
      <JsonLd data={planStructuredData()} />
      <Header />
      <main>
        <PlanPage />
      </main>
      <Footer />
    </>
  );
}
