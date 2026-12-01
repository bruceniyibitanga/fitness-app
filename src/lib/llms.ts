import { calculator, coach, faq, path, privacy, site, skills } from "@/content/site";
import { guides } from "@/content/guides";
import { beginnerPlan } from "@/content/plan";
import { workouts } from "@/content/workouts";

/**
 * A plain-text summary of Levitx for AI assistants and crawlers that read /llms.txt
 * (the proposal at llmstxt.org). Built from the same copy as the page, so the two can't drift.
 */
export function llmsText(): string {
  const lines = [
    `# ${site.name}`,
    "",
    `> ${site.description}`,
    "",
    `${site.name} is made by ${site.publisher.name} in ${site.publisher.city}, Australia. It runs on ${site.platforms.join(" and ")}.`,
    "",
    `## ${coach.eyebrow}`,
    `${coach.title} ${coach.body}`,
    ...coach.stories.map((s) => `- "${s.thought}" Levi: ${[s.reply.title, s.reply.line].filter(Boolean).join(". ")}`),
    ...coach.builtIn.tiles.map((t) => `- ${t.tag}: ${t.body}`),
    coach.note,
    "",
    "## How it works",
    ...path.steps.map((s) => `- ${s.title}: ${s.body}`),
    "",
    "## Skills",
    ...skills.items.map((s) => `- ${s.name}: ${s.range.toLowerCase()}`),
    "",
    `## [Free beginner plan](${site.url}${beginnerPlan.path})`,
    beginnerPlan.answer,
    ...beginnerPlan.ladders.map((l) => `- ${l.name}: ${l.rungs.map((r) => `${r.name} (${r.target})`).join(", then ")}.`),
    `PDF, no sign-up: ${site.url}${beginnerPlan.file}`,
    "",
    "## Skill guides",
    ...guides.flatMap((g) => [
      `### [${g.h1}](${site.url}/guides/${g.slug})`,
      g.answer,
      ...g.stages.map((s, i) => `${i + 1}. ${s.name}: pass with ${s.pass}.`),
      "",
    ]),
    "## Workouts by muscle group",
    ...workouts.flatMap((w) => [
      `### [${w.h1.join(" ")}](${site.url}/workouts/${w.slug})`,
      w.answer,
      ...w.exercises.map((e, i) => `${i + 1}. ${e.name}: ${e.target}.`),
      "",
    ]),
    "## Privacy",
    `${privacy.title} ${privacy.facts.join(", ")}. ${privacy.body}`,
    "",
    `## ${calculator.title}`,
    calculator.answer,
    `Source: ${calculator.source}`,
    "",
    "## FAQ",
    ...faq.items.flatMap((item) => [`### ${item.q}`, item.a, ""]),
    "## Links",
    `- [Home](${site.url}/)`,
    `- [Push-up weight calculator](${site.url}/#calculator)`,
    `- [Free beginner calisthenics plan](${site.url}${beginnerPlan.path})`,
    `- [Skill guides](${site.url}/guides)`,
    `- [Workouts by muscle group](${site.url}/workouts)`,
    `- [Privacy policy](${site.url}/privacy)`,
    `- [${site.publisher.name}](${site.publisher.url})`,
    "",
  ];
  return lines.join("\n");
}
