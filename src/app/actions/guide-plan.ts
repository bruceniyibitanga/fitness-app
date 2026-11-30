"use server";

import { headers } from "next/headers";
import { getGuide, isGuideSlug } from "@/content/guides";
import { recordEvent } from "@/lib/analytics";
import { clientIp, signUp } from "@/lib/waitlist/signup";
import { sourcePage } from "@/lib/waitlist/source";

export type PlanState = {
  status: "idle" | "success" | "error";
  message: string;
  /** Set on success. Always one of the plan files in guides.ts, never anything from the request. */
  file?: string;
};

/**
 * The free plan form on each guide. The guide comes from a hidden field, so it's checked
 * against the allowlist before anything else; the download link is looked up from our own
 * content, never echoed back from the request.
 */
export async function requestGuidePlan(_prev: PlanState, formData: FormData): Promise<PlanState> {
  const slug = formData.get("guide");
  if (!isGuideSlug(slug)) {
    return { status: "error", message: "Something went wrong. Refresh the page and try again." };
  }

  const requestHeaders = await headers();
  const page = sourcePage(requestHeaders.get("referer"), requestHeaders.get("host"));
  const result = await signUp(formData, { guide: slug, page }, { ip: clientIp(requestHeaders.get("x-forwarded-for")) });
  if (!result.ok) {
    return { status: "error", message: result.message };
  }
  if (result.saved) {
    await recordEvent("plan_request", { page, guide: slug }, requestHeaders);
  }

  return {
    status: "success",
    message: "Your plan is ready. We'll also email you when your beta invite is ready.",
    file: getGuide(slug)?.plan.file,
  };
}
