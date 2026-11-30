"use client";

import { useActionState, useId } from "react";
import { chooseSkill, joinWaitlist, type SkillState, type WaitlistState } from "@/app/actions/waitlist";
import { waitlistCopy } from "@/content/site";

const initialState: WaitlistState = { status: "idle", message: "" };
const noAnswer: SkillState = { status: "idle" };

/** The choices for the follow-up question. Values match SKILL_CHOICES on the server. */
const SKILLS = [
  { value: "pull-up", label: "First pull-up" },
  { value: "muscle-up", label: "Muscle-up" },
  { value: "handstand", label: "Handstand" },
  { value: "front-lever", label: "Front lever" },
  { value: "planche", label: "Planche" },
] as const;

/**
 * One optional question after joining. A tap answers it; ignoring it costs nothing.
 * The answer tells us which guides and app paths to build next.
 */
function SkillQuestion({ email }: { email: string }) {
  const [state, action, pending] = useActionState(chooseSkill, noAnswer);
  if (state.status === "success") {
    return <p className="mono mt-4 text-[11px] text-muted">Noted. Thanks.</p>;
  }
  return (
    <form action={action} className="mt-4 border-t border-line pt-4">
      <input type="hidden" name="email" value={email} />
      <fieldset disabled={pending}>
        <legend className="mono text-[11px] text-muted">Which skill do you want first?</legend>
        <div className="mt-3 flex flex-wrap gap-2">
          {SKILLS.map((skill) => (
            <button
              key={skill.value}
              type="submit"
              name="skill"
              value={skill.value}
              className="min-h-11 cursor-pointer border border-tick px-4 text-[14px] hover:border-accent hover:text-accent disabled:cursor-wait disabled:opacity-70"
            >
              {skill.label}
            </button>
          ))}
        </div>
      </fieldset>
      {state.status === "error" ? (
        <p role="alert" className="mt-2.5 text-[13px] text-accent">
          That didn&apos;t save. You&apos;re still on the list.
        </p>
      ) : null}
    </form>
  );
}

export function WaitlistForm({ className = "" }: { className?: string }) {
  const [state, action, pending] = useActionState(joinWaitlist, initialState);
  const id = useId();
  const inputId = `${id}-email`;
  const hintId = `${id}-hint`;

  if (state.status === "success") {
    return (
      <div role="status" className={`border border-accent bg-surface/90 px-5 py-4 ${className}`}>
        <p className="mono text-[11px] text-accent">You&apos;re on the list</p>
        <p className="mt-1.5 text-[15px] leading-snug">{state.message}</p>
        {state.email ? <SkillQuestion email={state.email} /> : null}
      </div>
    );
  }

  const isError = state.status === "error";

  return (
    <form action={action} className={className} noValidate>
      <label htmlFor={inputId} className="mono mb-2.5 block text-[11px] text-muted">
        {waitlistCopy.label}
      </label>
      <div className="flex flex-wrap border border-tick bg-bg">
        <input
          id={inputId}
          name="email"
          type="email"
          required
          maxLength={254}
          autoComplete="email"
          inputMode="email"
          placeholder={waitlistCopy.placeholder}
          aria-invalid={isError}
          aria-describedby={hintId}
          className="h-14 min-w-0 flex-[1_1_220px] bg-transparent px-4 text-base text-text placeholder:text-faint focus-visible:outline-offset-[-2px]"
        />
        {/* Honeypot: hidden from people and screen readers, tempting to bots. */}
        <div aria-hidden="true" className="absolute -left-[9999px] h-px w-px overflow-hidden">
          <label>
            Company
            <input name="company" type="text" tabIndex={-1} autoComplete="off" />
          </label>
        </div>
        <button
          type="submit"
          disabled={pending}
          className="button-accent h-14 grow cursor-pointer px-6 text-[15px] disabled:cursor-wait disabled:opacity-70 sm:grow-0"
        >
          {pending ? "Adding you…" : waitlistCopy.button}
        </button>
      </div>
      <p id={hintId} aria-live="polite" className={`mt-2.5 text-[13px] ${isError ? "text-accent" : "text-muted"}`}>
        {isError ? state.message : waitlistCopy.hint}
      </p>
    </form>
  );
}
