"use server";

import { headers } from "next/headers";
import { recordEvent } from "@/lib/analytics";
import { isSkillChoice } from "@/lib/waitlist/repository";
import { clientIp, signUp } from "@/lib/waitlist/signup";
import { sourcePage } from "@/lib/waitlist/source";

export type WaitlistState = {
  status: "idle" | "success" | "error";
  message: string;
  /** Set on success: the address just added, so the follow-up question can go with it. */
  email?: string;
};

export type SkillState = { status: "idle" | "success" | "error" };

/**
 * The beta list form. Server Actions are public POST endpoints, so every input is
 * treated as hostile; the shared signUp() does the rate limiting and validation, and
 * Next.js already rejects cross-origin calls.
 */
export async function joinWaitlist(_prev: WaitlistState, formData: FormData): Promise<WaitlistState> {
  const requestHeaders = await headers();
  const page = sourcePage(requestHeaders.get("referer"), requestHeaders.get("host"));
  const result = await signUp(formData, { page }, { ip: clientIp(requestHeaders.get("x-forwarded-for")) });
  if (!result.ok) {
    return { status: "error", message: result.message };
  }
  if (result.saved) {
    await recordEvent("waitlist_signup", { page }, requestHeaders);
  }
  const email = formData.get("email");
  return {
    status: "success",
    message: "You're on the beta list. We'll email you when your invite is ready.",
    // Echoed back to the person who typed it, and only when it was really saved.
    email: result.saved && typeof email === "string" ? email : undefined,
  };
}

/**
 * The one question after joining: which skill they want first. It goes through the
 * same signUp() as the form (rate limit, validation, bot check), so it can't be used
 * to do anything the form can't. The skill must be one of ours or nothing is saved.
 */
export async function chooseSkill(_prev: SkillState, formData: FormData): Promise<SkillState> {
  const skill = formData.get("skill");
  if (!isSkillChoice(skill)) {
    return { status: "error" };
  }
  const requestHeaders = await headers();
  const page = sourcePage(requestHeaders.get("referer"), requestHeaders.get("host"));
  const result = await signUp(formData, { page, skill }, { ip: clientIp(requestHeaders.get("x-forwarded-for")) });
  if (!result.ok) {
    return { status: "error" };
  }
  if (result.saved) {
    await recordEvent("skill_choice", { page, skill }, requestHeaders);
  }
  return { status: "success" };
}
