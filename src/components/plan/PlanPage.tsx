import Link from "next/link";
import { beginnerPlan, ladderFor, type PlanRung } from "@/content/plan";
import { guides } from "@/content/guides";
import { NumberedTitle } from "@/components/ui/NumberedTitle";
import { MaskedPhoto } from "@/components/ui/MaskedPhoto";
import { FaqList } from "@/components/ui/FaqList";
import { WaitlistForm } from "@/components/waitlist/WaitlistForm";
import { GuideCard } from "@/components/guides/parts";

const num = (n: number) => String(n).padStart(2, "0");

/** "30 November 2026" from an ISO date, without depending on the server's time zone. */
function longDate(iso: string): string {
  const [year, month, day] = iso.split("-").map(Number);
  const names = ["January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"];
  return `${day} ${names.at((month ?? 1) - 1)} ${year}`;
}

/**
 * The free beginner plan, on the same ruled grid as the home page and the guides.
 * The whole plan is readable on the page and the PDF needs no sign-up: this page is
 * here to be found, so nothing useful sits behind a form.
 */
export function PlanPage() {
  const plan = beginnerPlan;
  return (
    <article>
      <PlanHeader />
      <Session n={num(1)} />
      <Ladders n={num(2)} />
      <Rules n={num(3)} />
      <Weeks n={num(4)} />
      <Offer n={num(5)} />
      <section aria-labelledby="faq-title" className="border-b border-line">
        <div className="rail cell grid gap-12 md:grid-cols-[minmax(0,0.8fr)_minmax(0,1.2fr)]">
          <NumberedTitle id="faq-title" n={num(6)} label="Questions" title="Before you start." className="md:sticky md:top-24 md:self-start" />
          <FaqList items={plan.faq} name="plan-faq" />
        </div>
      </section>
      <Next n={num(7)} />
      <Sources />
    </article>
  );
}

function PlanHeader() {
  const plan = beginnerPlan;
  return (
    <header className="grid border-b border-line md:min-h-[88svh] md:grid-cols-[minmax(0,1fr)_minmax(0,44vw)]">
      <div className="inset-left flex flex-col justify-end pt-32 pr-[clamp(20px,4vw,48px)] pb-14 md:pb-[clamp(56px,8vh,104px)]">
        <nav aria-label="Breadcrumb" className="mono text-[10px] text-muted">
          <ol className="flex flex-wrap items-center gap-x-2.5">
            <li>
              <Link href="/" className="inline-flex min-h-11 items-center hover:text-text">
                Home
              </Link>
            </li>
            <li aria-hidden="true">/</li>
            <li aria-current="page" className="text-text">
              Free plan
            </li>
          </ol>
        </nav>
        <p className="mono intro mt-10 text-[11px] text-muted">{plan.eyebrow}</p>
        <h1 className="figure intro intro-2 mt-6 text-[clamp(44px,5.6vw,92px)] leading-[0.9]">
          {plan.h1[0]}
          <br />
          <span className="text-accent">{plan.h1[1]}</span>
        </h1>
        <p className="intro intro-3 mt-8 max-w-[560px] text-lg leading-relaxed text-soft">{plan.answer}</p>
        <div className="intro intro-3 mt-10 flex flex-wrap items-center gap-x-8 gap-y-4">
          <a href={plan.file} download className="button-accent inline-flex min-h-13 items-center gap-3 px-7 text-[15px]">
            Download the PDF <span aria-hidden="true">↓</span>
          </a>
          <p className="mono text-[10px] text-muted">Free · No email needed · Reviewed {longDate(plan.updated)}</p>
        </div>
      </div>
      <MaskedPhoto
        photo={plan.photo}
        sizes="(min-width: 768px) 44vw, 100vw"
        onLoad
        priority
        frame="aspect-[4/5] md:aspect-auto md:min-h-[480px] md:flex-1"
        className="md:flex md:flex-col md:pt-[104px]"
      />
    </header>
  );
}

/** The plan at a glance, then the one session as a table. */
function Session({ n }: { n: string }) {
  const { session, facts } = beginnerPlan;
  return (
    <section aria-labelledby="session-title" className="border-b border-line">
      <div className="rail">
        <dl className="grid grid-cols-2 gap-px border-b border-line bg-line md:grid-cols-4">
          {facts.map((fact) => (
            <div key={fact.label} className="bg-bg p-[clamp(20px,2.4vw,32px)]">
              <dt className="mono text-[10px] text-muted">{fact.label}</dt>
              <dd className="mt-2 text-[17px] leading-snug font-medium">{fact.value}</dd>
            </div>
          ))}
        </dl>
        <div className="cell grid gap-x-12 gap-y-10 md:grid-cols-[minmax(0,0.9fr)_minmax(0,1.1fr)]">
          <div>
            <NumberedTitle id="session-title" n={n} label="The session" title={session.title} />
            <p className="reveal mt-6 max-w-[440px] text-[16px] leading-relaxed text-muted">{session.lede}</p>
          </div>
          <div className="reveal">
            <table className="w-full border-collapse text-left text-[15px]">
              <caption className="sr-only">One session: five exercises, three sets each</caption>
              <thead>
                <tr className="mono border-b border-text text-[10px] text-muted">
                  <th scope="col" className="py-3 font-normal">Movement</th>
                  <th scope="col" className="py-3 font-normal">Start with</th>
                  <th scope="col" className="py-3 text-right font-normal">Sets</th>
                  <th scope="col" className="py-3 text-right font-normal">Rest</th>
                </tr>
              </thead>
              <tbody>
                {session.lines.map((line) => {
                  const first = ladderFor(line.ladder).rungs.at(0);
                  return (
                    <tr key={line.ladder} className="border-b border-line align-baseline">
                      <th scope="row" className="py-4 pr-4 font-bold">
                        <a href={`#${line.ladder}`} className="hover:text-accent">
                          {line.movement}
                        </a>
                      </th>
                      <td className="py-4 pr-4">
                        {first?.name}
                        <span className="mono mt-1 block text-[10px] text-muted">{first?.target}</span>
                      </td>
                      <td className="mono py-4 text-right text-[12px]">{line.sets}</td>
                      <td className="mono py-4 text-right text-[12px]">{line.rest}</td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
            <p className="mt-5 max-w-[520px] text-[14px] leading-relaxed text-muted">{session.note}</p>
          </div>
        </div>
      </div>
    </section>
  );
}

/** One rung: its place on the ladder, the exercise, the target and the cue. */
function Rung({ rung, at }: { rung: PlanRung; at: number }) {
  return (
    <li className="grid grid-cols-[40px_1fr] gap-3 border-t border-line py-5">
      <span className="mono pt-1 text-[11px] text-accent">{num(at + 1)}</span>
      <div>
        <div className="flex flex-wrap items-baseline justify-between gap-x-6 gap-y-1">
          <h4 className="text-[19px] leading-tight font-bold tracking-[-0.015em]">{rung.name}</h4>
          <p className="mono text-[11px] text-text">{rung.target}</p>
        </div>
        <p className="mt-2 max-w-[520px] text-[14.5px] leading-relaxed text-muted">{rung.cue}</p>
        {rung.kit ? <p className="mono mt-2 text-[10px] text-faint">Needs: {rung.kit}</p> : null}
      </div>
    </li>
  );
}

/** Every ladder from easiest to hardest. Start at the first rung you can do for the low number. */
function Ladders({ n }: { n: string }) {
  const { ladders, hang } = beginnerPlan;
  return (
    <section aria-labelledby="ladders-title" className="border-b border-line">
      <div className="rail">
        <div className="cell pb-10 md:pb-10">
          <NumberedTitle id="ladders-title" n={n} label="The ladders" title="Start on the rung you can do today." />
          <p className="reveal mt-6 max-w-[560px] text-[16px] leading-relaxed text-muted">
            Each movement runs from easiest to hardest. Pick the first one you can do for the low number with good form, and train it until
            you reach the high number on all three sets.
          </p>
        </div>
        <div className="grid gap-px border-t border-line bg-line md:grid-cols-2">
          {ladders.map((ladder) => (
            <section key={ladder.id} id={ladder.id} aria-labelledby={`${ladder.id}-title`} className="scroll-mt-8 bg-bg p-[clamp(24px,3vw,40px)]">
              <p className="mono text-[10px] text-muted">{ladder.trains}</p>
              <h3 id={`${ladder.id}-title`} className="figure mt-2 text-[40px] leading-none">
                {ladder.name}
              </h3>
              <ol className="mt-6 border-b border-line">
                {ladder.rungs.map((rung, i) => (
                  <Rung key={rung.name} rung={rung} at={i} />
                ))}
              </ol>
              {ladder.note ? <p className="mt-5 text-[14px] leading-relaxed text-muted">{ladder.note}</p> : null}
            </section>
          ))}
          <section aria-labelledby="hang-title" className="bg-surface p-[clamp(24px,3vw,40px)]">
            <p className="mono text-[10px] text-accent">Optional</p>
            <h3 id="hang-title" className="figure mt-2 text-[40px] leading-none">
              {hang.title}
            </h3>
            <p className="mt-4 text-[14.5px] leading-relaxed text-muted">{hang.lede}</p>
            <ol className="mt-6 border-b border-line">
              {hang.rungs.map((rung, i) => (
                <Rung key={rung.name} rung={rung} at={i} />
              ))}
            </ol>
          </section>
        </div>
      </div>
    </section>
  );
}

function Rules({ n }: { n: string }) {
  const { rules } = beginnerPlan;
  return (
    <section aria-labelledby="rules-title" className="border-b border-line">
      <div className="rail">
        <div className="cell pb-10 md:pb-10">
          <NumberedTitle id="rules-title" n={n} label="Progress" title={rules.title} />
          <p className="reveal mt-6 max-w-[560px] text-[16px] leading-relaxed text-muted">{rules.lede}</p>
        </div>
        <ol className="grid gap-px border-t border-line bg-line sm:grid-cols-2">
          {rules.items.map((rule, i) => (
            <li key={rule.title} className="reveal bg-bg p-[clamp(24px,3vw,40px)]">
              <p className="mono text-[10px] text-accent">{num(i + 1)}</p>
              <h3 className="mt-3 text-[22px] leading-tight font-bold tracking-[-0.015em]">{rule.title}</h3>
              <p className="mt-3 max-w-[460px] text-[15px] leading-relaxed text-muted">{rule.body}</p>
            </li>
          ))}
        </ol>
      </div>
    </section>
  );
}

function Weeks({ n }: { n: string }) {
  const { weeks } = beginnerPlan;
  return (
    <section aria-labelledby="weeks-title" className="border-b border-line">
      <div className="rail">
        <div className="cell pb-10 md:pb-10">
          <NumberedTitle id="weeks-title" n={n} label="The six weeks" title={weeks.title} />
        </div>
        <ol className="grid gap-px border-t border-line bg-line sm:grid-cols-2 md:grid-cols-4">
          {weeks.items.map((week) => (
            <li key={week.weeks} className="reveal bg-bg p-[clamp(24px,3vw,40px)]">
              <p className="mono text-[10px] text-muted">{week.weeks}</p>
              <h3 className="figure mt-2 text-[30px] leading-none">{week.title}</h3>
              <p className="mt-4 text-[14.5px] leading-relaxed text-muted">{week.body}</p>
            </li>
          ))}
        </ol>
      </div>
    </section>
  );
}

/** The one offer on the page: the same plan, run by the app. */
function Offer({ n }: { n: string }) {
  const { offer, file } = beginnerPlan;
  return (
    <section id="levi" aria-labelledby="offer-title" className="scroll-mt-8 border-b border-line bg-surface">
      <div className="rail cell grid items-end gap-x-12 gap-y-10 md:grid-cols-2">
        <div>
          <NumberedTitle id="offer-title" n={n} label="The app" title={offer.title} />
          <p className="reveal mt-6 max-w-[460px] text-[16px] leading-relaxed text-muted">{offer.body}</p>
          <p className="reveal mt-6 text-[14px] text-muted">
            Just want the plan?{" "}
            <a href={file} download className="text-text underline underline-offset-4 hover:text-accent">
              Download the PDF
            </a>
            .
          </p>
        </div>
        <WaitlistForm className="reveal" />
      </div>
    </section>
  );
}

/** Where to go next: the skill guides, as photo cards. */
function Next({ n }: { n: string }) {
  const picks = guides.filter((g) => g.slug === "muscle-up" || g.slug === "handstand" || g.slug === "front-lever");
  return (
    <section aria-labelledby="next-title" className="border-b border-line">
      <div className="rail">
        <div className="cell pb-10 md:pb-10">
          <NumberedTitle id="next-title" n={n} label="After the plan" title="Pick a skill to aim at." />
        </div>
        <ul className="grid gap-px border-t border-line bg-line sm:grid-cols-3">
          {picks.map((g) => (
            <li key={g.slug}>
              <GuideCard guide={g} heading="h3" sizes="(min-width: 640px) 33vw, 100vw" className="h-[380px] md:h-[440px]" />
            </li>
          ))}
        </ul>
      </div>
    </section>
  );
}

function Sources() {
  const { sources, updated } = beginnerPlan;
  return (
    <section aria-labelledby="sources-title" className="border-b border-line">
      <div className="rail cell py-10 md:py-12">
        <h2 id="sources-title" className="mono text-[10px] text-muted">
          Sources · Last reviewed {longDate(updated)}
        </h2>
        <ul className="mt-4 space-y-2 text-[14px] text-muted">
          {sources.map((source) => (
            <li key={source.href}>
              <a href={source.href} rel="noopener" className="underline underline-offset-4 hover:text-text">
                {source.label}
              </a>
            </li>
          ))}
        </ul>
        <p className="mt-5 max-w-[640px] text-[13px] leading-relaxed text-faint">
          The exercises, rep ranges and progression rules are the ones the Levitx coach uses. This plan is general training advice, not
          medical advice. If something hurts in a way that isn&apos;t effort, stop and see a doctor or physiotherapist.
        </p>
      </div>
    </section>
  );
}
