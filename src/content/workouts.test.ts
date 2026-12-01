import { describe, expect, it } from "vitest";
import { WORKOUT_SLUGS, getWorkout, workoutHub, workouts } from "./workouts";
import { GUIDE_SLUGS } from "./guides";
import { photos } from "./photos";
import { longDate } from "@/lib/dates";

const words = (s: string) => s.trim().split(/\s+/).length;

/** Every piece of text on a workout page, for the house-style checks. */
function allText(w: (typeof workouts)[number]): string[] {
  return [
    w.title,
    w.description,
    w.eyebrow,
    w.answer,
    ...w.h1,
    ...w.facts.flatMap((f) => [f.label, f.value]),
    w.session.title,
    w.session.lede,
    w.session.note,
    ...w.session.lines.flatMap((l) => [l.start, l.easier ?? "", l.harder, l.sets, l.rest]),
    ...w.exercises.flatMap((e) => [e.name, e.target, e.works, e.cue, e.kit ?? ""]),
    ...w.progress.flatMap((r) => [r.title, r.body]),
    ...w.faq.flatMap((f) => [f.q, f.a]),
  ];
}

describe("workouts", () => {
  it("has exactly one entry per slug, in slug order", () => {
    expect(workouts.map((w) => w.slug)).toEqual([...WORKOUT_SLUGS]);
  });

  it.each(workouts)("$slug has search-sized title and description", (w) => {
    expect(w.title.length).toBeLessThanOrEqual(60);
    expect(w.description.length).toBeGreaterThanOrEqual(120);
    expect(w.description.length).toBeLessThanOrEqual(160);
  });

  it.each(workouts)("$slug title's exercise count matches the list", (w) => {
    const count = Number(w.title.match(/(\d+) Exercises/)?.[1]);
    expect(count).toBe(w.exercises.length);
    expect(w.facts.find((f) => f.label === "Exercises")?.value).toMatch(new RegExp(`^${w.exercises.length},`));
  });

  it.each(workouts)("$slug answer stands alone at snippet length", (w) => {
    expect(words(w.answer)).toBeGreaterThanOrEqual(35);
    expect(words(w.answer)).toBeLessThanOrEqual(70);
  });

  it.each(workouts)("$slug gives every exercise a numbered target and unique name", (w) => {
    for (const e of w.exercises) expect(e.target).toMatch(/\d/);
    expect(new Set(w.exercises.map((e) => e.name)).size).toBe(w.exercises.length);
  });

  it.each(workouts)("$slug session only names exercises that are on the page", (w) => {
    const names = new Set(w.exercises.map((e) => e.name));
    for (const line of w.session.lines) {
      expect(names).toContain(line.start);
      expect(names).toContain(line.harder);
      if (line.easier) expect(names).toContain(line.easier);
    }
  });

  it.each(workouts)("$slug session steps go the right way: easier comes before, harder after", (w) => {
    const rank = new Map(w.exercises.map((e, i) => [e.name, i]));
    for (const line of w.session.lines) {
      const start = rank.get(line.start)!;
      expect(rank.get(line.harder)!).toBeGreaterThan(start);
      if (line.easier) expect(rank.get(line.easier)!).toBeLessThan(start);
    }
  });

  it.each(workouts)("$slug has a real photo, guide and review date", (w) => {
    expect(photos[w.photo]).toBeDefined();
    if (w.guide) expect(GUIDE_SLUGS).toContain(w.guide);
    expect(w.updated).toMatch(/^\d{4}-\d{2}-\d{2}$/);
    expect(w.faq.length).toBeGreaterThanOrEqual(3);
  });

  it.each(workouts)("$slug follows house style: no em dashes, no hype", (w) => {
    for (const text of allText(w)) {
      expect(text).not.toMatch(/—/);
      expect(text).not.toMatch(/\b(ultimate|unlock|transform|journey|game-changer)\b/i);
    }
  });

  it("finds workouts by slug and rejects unknown ones", () => {
    expect(getWorkout("back")?.name).toBe("Back");
    expect(getWorkout("chest")).toBeUndefined();
    expect(getWorkout("")).toBeUndefined();
  });

  it("keeps the hub inside search limits", () => {
    expect(workoutHub.title.length).toBeLessThanOrEqual(60);
    expect(workoutHub.description.length).toBeGreaterThanOrEqual(120);
    expect(workoutHub.description.length).toBeLessThanOrEqual(160);
  });
});

describe("longDate", () => {
  it("formats ISO dates without time-zone drift", () => {
    expect(longDate("2026-12-01")).toBe("1 December 2026");
    expect(longDate("2026-01-31")).toBe("31 January 2026");
  });
});
