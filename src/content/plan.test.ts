import { describe, expect, it } from "vitest";
import { beginnerPlan, ladderFor } from "./plan";
import { photos } from "./photos";

const words = (text: string) => text.trim().split(/\s+/).length;
const allText = (value: unknown): string[] =>
  typeof value === "string" ? [value] : Array.isArray(value) ? value.flatMap(allText) : value && typeof value === "object" ? Object.values(value).flatMap(allText) : [];

describe("beginner plan", () => {
  it("has search-friendly title and description lengths", () => {
    expect(beginnerPlan.title.length).toBeLessThanOrEqual(60);
    expect(beginnerPlan.description.length).toBeGreaterThanOrEqual(120);
    expect(beginnerPlan.description.length).toBeLessThanOrEqual(160);
  });

  it("answers the question in 35 to 70 words", () => {
    expect(words(beginnerPlan.answer)).toBeGreaterThanOrEqual(35);
    expect(words(beginnerPlan.answer)).toBeLessThanOrEqual(70);
  });

  it("points every session line at a ladder that exists, each once", () => {
    const ids = beginnerPlan.session.lines.map((line) => line.ladder);
    expect(new Set(ids).size).toBe(ids.length);
    for (const id of ids) expect(ladderFor(id).rungs.length).toBeGreaterThanOrEqual(3);
    expect(ids.sort()).toEqual(beginnerPlan.ladders.map((l) => l.id).sort());
  });

  it("gives every rung a target with a number and a cue", () => {
    const rungs = [...beginnerPlan.ladders.flatMap((l) => l.rungs), ...beginnerPlan.hang.rungs];
    for (const rung of rungs) {
      expect(rung.target, rung.name).toMatch(/\d+ to \d+ (reps|seconds)/);
      expect(rung.cue.length, rung.name).toBeGreaterThan(20);
    }
    expect(new Set(rungs.map((r) => r.name)).size).toBe(rungs.length);
  });

  it("keeps every FAQ answer under 60 words", () => {
    expect(beginnerPlan.faq.length).toBeGreaterThanOrEqual(4);
    for (const item of beginnerPlan.faq) expect(words(item.a), item.q).toBeLessThanOrEqual(60);
  });

  it("links sources over https and uses a photo that exists", () => {
    for (const source of beginnerPlan.sources) expect(source.href).toMatch(/^https:\/\//);
    expect(photos[beginnerPlan.photo]).toBeDefined();
  });

  it("has a valid review date and no em dashes", () => {
    expect(beginnerPlan.updated).toMatch(/^\d{4}-\d{2}-\d{2}$/);
    for (const text of allText(beginnerPlan)) expect(text).not.toContain("—");
  });
});
