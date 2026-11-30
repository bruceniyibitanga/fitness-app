import "server-only";
import { track } from "@vercel/analytics/server";

/** The events the site records. Named here so a typo can't create a new one. */
export type SiteEvent = "waitlist_signup" | "plan_request" | "skill_choice";

/** What may ride along with an event: where it happened and which guide or skill. Never an email. */
export type EventDetail = { page?: string; guide?: string; skill?: string };

/**
 * Counts one event in Vercel Web Analytics, from the server.
 *
 * It's sent from the server action after the signup is saved, so ad blockers and
 * failed forms don't skew the numbers. Counting must never break a signup, so any
 * failure is logged and swallowed. The same facts are also saved with the contact
 * (see repository.ts), so the numbers survive even if this call is unavailable.
 */
export async function recordEvent(event: SiteEvent, detail: EventDetail, headers: Headers): Promise<void> {
  try {
    await track(event, { page: detail.page, guide: detail.guide, skill: detail.skill }, { headers });
  } catch (error) {
    console.error("[analytics] event not recorded:", error instanceof Error ? error.message : "unknown error");
  }
}
