import type { Metadata } from "next";
import { beginnerPlan } from "@/content/plan";
import { footer, site } from "@/content/site";
import { LogoMark } from "@/components/layout/Logo";

/**
 * The printable beginner plan behind the free PDF. Not meant to be browsed: it's laid
 * out as two A4 sheets and printed to PDF by scripts/build-plans.mjs. Hidden from
 * search (the PDF and the real page are what should be found), and always on white
 * paper whatever theme the visitor picked.
 */
export const metadata: Metadata = {
  title: `Calisthenics Workout Plan for Beginners · ${site.name}`,
  robots: { index: false, follow: false },
};

const WEEKS = [1, 2, 3, 4, 5, 6];
const DAYS = ["Session 1", "Session 2", "Session 3"];
const url = `${site.url.replace(/^https?:\/\//, "")}${beginnerPlan.path}`;

export default function PlanSheet() {
  const plan = beginnerPlan;
  return (
    <main className="sheet">
      {/* Sheet 1: the plan, the session and the rules. */}
      <section className="sheet-page">
        <SheetHeader />
        <p className="mono mt-12 text-[9px] text-accent">Free plan · Beginner · 6 weeks</p>
        <h1 className="display mt-3 text-[54px] leading-[0.92]">
          {plan.h1[0]} {plan.h1[1]}
          <span className="text-accent">.</span>
        </h1>
        <p className="mt-5 max-w-[580px] text-[12px] leading-relaxed text-soft">{plan.answer}</p>

        <h2 className="mono mt-8 text-[9px] text-muted">The session · three times a week, a rest day between</h2>
        <table className="mt-3 w-full border-collapse text-left text-[11.5px]">
          <thead>
            <tr className="mono border-b border-text text-[8px] text-muted">
              <th className="py-2 font-normal">Movement</th>
              <th className="py-2 font-normal">My exercise</th>
              <th className="w-14 py-2 font-normal">Sets</th>
              <th className="w-16 py-2 font-normal">Rest</th>
            </tr>
          </thead>
          <tbody>
            {plan.session.lines.map((line) => (
              <tr key={line.ladder} className="border-b border-line">
                <td className="display py-3 text-[17px] leading-none">{line.movement}</td>
                <td className="py-3 pr-6">
                  <span className="block border-b border-tick pt-3" />
                </td>
                <td className="mono py-3 text-[9px]">{line.sets}</td>
                <td className="mono py-3 text-[9px]">{line.rest}</td>
              </tr>
            ))}
          </tbody>
        </table>
        <p className="mt-2.5 text-[10px] text-muted">{plan.session.note}</p>

        <h2 className="mono mt-8 text-[9px] text-muted">When to make it harder</h2>
        <ol className="mt-3 grid grid-cols-2 gap-x-6 gap-y-4 text-[10.5px]">
          {plan.rules.items.map((rule, i) => (
            <li key={rule.title} className="border-t border-line pt-2.5">
              <p className="font-bold">
                <span className="mono mr-2 text-[8px] text-accent">{String(i + 1).padStart(2, "0")}</span>
                {rule.title}
              </p>
              <p className="mt-1 leading-snug text-muted">{rule.body}</p>
            </li>
          ))}
        </ol>

        <h2 className="mono mt-8 text-[9px] text-muted">The six weeks</h2>
        <ul className="mt-3 grid grid-cols-4 gap-4 text-[10px]">
          {plan.weeks.items.map((week) => (
            <li key={week.weeks} className="border border-line p-3">
              <p className="mono text-[7.5px] text-muted">{week.weeks}</p>
              <p className="display mt-1 text-[15px] leading-none">{week.title}</p>
              <p className="mt-2 leading-snug text-muted">{week.body}</p>
            </li>
          ))}
        </ul>
        <SheetFooter page={1} />
      </section>

      {/* Sheet 2: the ladders and a six-week log. */}
      <section className="sheet-page">
        <SheetHeader />
        <h2 className="display mt-8 text-[28px] leading-none">The ladders</h2>
        <p className="mt-2 text-[10px] text-muted">
          Easiest first. Start on the first one you can do for the low number. Move up when all three sets reach the high number.
        </p>
        <div className="mt-4 grid grid-cols-3 gap-x-5 gap-y-4">
          {[...plan.ladders, { id: "hang", name: "With a bar", rungs: plan.hang.rungs }].map((ladder) => (
            <div key={ladder.id}>
              <p className="display border-b border-text pb-1.5 text-[15px] leading-none">{ladder.name}</p>
              <ol className="text-[9.5px]">
                {ladder.rungs.map((rung, i) => (
                  <li key={rung.name} className="flex gap-2 border-b border-line py-1.5">
                    <span className="mono pt-px text-[7px] text-accent">{i + 1}</span>
                    <span>
                      {rung.name}
                      <span className="mono block text-[7px] text-muted">{rung.target}</span>
                    </span>
                  </li>
                ))}
              </ol>
            </div>
          ))}
        </div>

        <h2 className="display mt-7 text-[28px] leading-none">Six-week log</h2>
        <table className="mt-3 w-full border-collapse text-[10px]">
          <thead>
            <tr className="mono text-left text-[8px] text-muted">
              <th className="w-16 border-b border-text py-2 font-normal" />
              {DAYS.map((day) => (
                <th key={day} className="border-b border-text py-2 pl-2 font-normal">{day}</th>
              ))}
            </tr>
          </thead>
          <tbody>
            {WEEKS.map((week) => (
              <tr key={week}>
                <td className="mono border-b border-line py-2 align-top text-[8px] text-muted">
                  Week {week}
                  {week === 6 ? <span className="block text-accent">Lighter</span> : null}
                </td>
                {DAYS.map((day) => (
                  <td key={day} className="h-[50px] border-b border-l border-line px-2 align-top">
                    <span className="mono text-[7px] text-faint">Exercise · reps per set</span>
                  </td>
                ))}
              </tr>
            ))}
          </tbody>
        </table>
        <p className="mt-4 text-[10px] text-soft">
          Want this to adjust itself? Levitx sets every target and moves you up when you&apos;ve earned it. In beta testing on
          Android and Wear OS. Early access: {site.url.replace(/^https?:\/\//, "")}
        </p>
        <SheetFooter page={2} />
      </section>
    </main>
  );
}

function SheetHeader() {
  return (
    <div className="flex items-center justify-between border-b border-text pb-3">
      <p className="flex items-center gap-2">
        <span className="text-accent">
          <LogoMark size={14} />
        </span>
        <span className="mono text-[9px] tracking-[0.22em]">{site.name}</span>
      </p>
      <p className="mono text-[8px] text-muted">{url}</p>
    </div>
  );
}

function SheetFooter({ page }: { page: number }) {
  return (
    <div className="mt-auto flex items-end justify-between gap-8 border-t border-line pt-3 text-[8.5px] leading-snug text-muted">
      <p className="max-w-[420px]">{footer.disclaimer}</p>
      <p className="mono shrink-0 text-[8px]">{page} / 2</p>
    </div>
  );
}
