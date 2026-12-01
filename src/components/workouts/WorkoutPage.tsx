import Link from "next/link";
import type { Workout } from "@/content/workouts";
import { workouts } from "@/content/workouts";
import { beginnerPlan } from "@/content/plan";
import { getGuide } from "@/content/guides";
import { NumberedTitle } from "@/components/ui/NumberedTitle";
import { MaskedPhoto } from "@/components/ui/MaskedPhoto";
import { FaqList } from "@/components/ui/FaqList";
import { WaitlistForm } from "@/components/waitlist/WaitlistForm";
import { GuideCard } from "@/components/guides/parts";
import { longDate } from "@/lib/dates";

const num = (n: number) => String(n).padStart(2, "0");

/** A stable in-page id for an exercise card, so the session table can link to it. */
export function exerciseAnchor(name: string): string {
  return name
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, "-")
    .replace(/^-|-$/g, "");
}

/**
 * A workout for one muscle group, on the same ruled grid as the guides: the answer, a
 * session with an easier and a harder version of every line, every exercise from
 * easiest to hardest, how to progress, questions, and where to go next.
 */
export function WorkoutPage({ workout }: { workout: Workout }) {
  return (
    <article>
      <Header workout={workout} />
      <Session workout={workout} n={num(1)} />
      <Exercises workout={workout} n={num(2)} />
      <Progress workout={workout} n={num(3)} />
      <Offer n={num(4)} />
      <section aria-labelledby="faq-title" className="border-b border-line">
        <div className="rail cell grid gap-12 md:grid-cols-[minmax(0,0.8fr)_minmax(0,1.2fr)]">
          <NumberedTitle id="faq-title" n={num(5)} label="Questions" title={`${workout.name} questions.`} className="md:sticky md:top-24 md:self-start" />
          <FaqList items={workout.faq} name="workout-faq" />
        </div>
      </section>
      <Next workout={workout} n={num(6)} />
      <p className="rail cell py-8 text-[13px] leading-relaxed text-faint md:py-10">
        Last reviewed {longDate(workout.updated)}. The exercises, rep ranges and progression rules are the ones the Levitx coach uses. This
        is general training advice, not medical advice. If something hurts in a way that isn&apos;t effort, stop and see a doctor or
        physiotherapist.
      </p>
    </article>
  );
}

function Header({ workout }: { workout: Workout }) {
  return (
    <header className="grid border-b border-line md:min-h-[80svh] md:grid-cols-[minmax(0,1fr)_minmax(0,44vw)]">
      <div className="inset-left flex flex-col justify-end pt-32 pr-[clamp(20px,4vw,48px)] pb-14 md:pb-[clamp(56px,8vh,104px)]">
        <nav aria-label="Breadcrumb" className="mono text-[10px] text-muted">
          <ol className="flex flex-wrap items-center gap-x-2.5">
            <li>
              <Link href="/" className="inline-flex min-h-11 items-center hover:text-text">
                Home
              </Link>
            </li>
            <li aria-hidden="true">/</li>
            <li>
              <Link href="/workouts" className="inline-flex min-h-11 items-center hover:text-text">
                Workouts
              </Link>
            </li>
            <li aria-hidden="true">/</li>
            <li aria-current="page" className="text-text">
              {workout.name}
            </li>
          </ol>
        </nav>
        <p className="mono intro mt-10 text-[11px] text-muted">{workout.eyebrow}</p>
        <h1 className="figure intro intro-2 mt-6 text-[clamp(48px,6.2vw,100px)] leading-[0.9]">
          {workout.h1[0]}
          <br />
          <span className="text-accent">{workout.h1[1]}</span>
        </h1>
        <p className="intro intro-3 mt-8 max-w-[560px] text-lg leading-relaxed text-soft">{workout.answer}</p>
        <a href="#session" className="button-accent intro intro-3 mt-10 inline-flex min-h-13 w-fit items-center gap-3 px-7 text-[15px]">
          Start with the session <span aria-hidden="true">↓</span>
        </a>
      </div>
      <MaskedPhoto
        photo={workout.photo}
        sizes="(min-width: 768px) 44vw, 100vw"
        onLoad
        priority
        position={workout.photoPosition}
        frame="aspect-[4/5] md:aspect-auto md:min-h-[480px] md:flex-1"
        className="md:flex md:flex-col md:pt-[104px]"
      />
    </header>
  );
}

/** Links an exercise name to its card further down the page. */
function ExerciseLink({ name }: { name: string }) {
  return (
    <a href={`#${exerciseAnchor(name)}`} className="underline decoration-tick underline-offset-4 hover:text-accent hover:decoration-accent">
      {name}
    </a>
  );
}

function Session({ workout, n }: { workout: Workout; n: string }) {
  const { session, facts } = workout;
  return (
    <section id="session" aria-labelledby="session-title" className="scroll-mt-8 border-b border-line">
      <div className="rail">
        <dl className="grid grid-cols-2 gap-px border-b border-line bg-line md:grid-cols-4">
          {facts.map((fact) => (
            <div key={fact.label} className="bg-bg p-[clamp(20px,2.4vw,32px)]">
              <dt className="mono text-[10px] text-muted">{fact.label}</dt>
              <dd className="mt-2 text-[17px] leading-snug font-medium">{fact.value}</dd>
            </div>
          ))}
        </dl>
        <div className="cell">
          <NumberedTitle id="session-title" n={n} label="The session" title={session.title} />
          <p className="reveal mt-6 max-w-[620px] text-[16px] leading-relaxed text-muted">{session.lede}</p>
          <div className="reveal mt-10 overflow-x-auto">
            <table className="w-full min-w-[640px] border-collapse text-left text-[15px]">
              <caption className="sr-only">The {workout.name.toLowerCase()} session, with an easier and a harder version of each exercise</caption>
              <thead>
                <tr className="mono border-b border-text text-[10px] text-muted">
                  <th scope="col" className="py-3 pr-4 font-normal">Start with</th>
                  <th scope="col" className="py-3 pr-4 font-normal">Sets × reps</th>
                  <th scope="col" className="py-3 pr-4 font-normal">Rest</th>
                  <th scope="col" className="py-3 pr-4 font-normal">Easier</th>
                  <th scope="col" className="py-3 font-normal">Harder</th>
                </tr>
              </thead>
              <tbody>
                {session.lines.map((line) => (
                  <tr key={line.start} className="border-b border-line align-baseline">
                    <th scope="row" className="py-4 pr-4 font-bold">
                      <ExerciseLink name={line.start} />
                    </th>
                    <td className="mono py-4 pr-4 text-[12px]">{line.sets}</td>
                    <td className="mono py-4 pr-4 text-[12px]">{line.rest}</td>
                    <td className="py-4 pr-4 text-muted">{line.easier ? <ExerciseLink name={line.easier} /> : "The first step"}</td>
                    <td className="py-4 text-muted">
                      <ExerciseLink name={line.harder} />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <p className="mt-5 max-w-[620px] text-[14px] leading-relaxed text-muted">{session.note}</p>
        </div>
      </div>
    </section>
  );
}

function Exercises({ workout, n }: { workout: Workout; n: string }) {
  return (
    <section aria-labelledby="exercises-title" className="border-b border-line">
      <div className="rail">
        <div className="cell pb-10 md:pb-10">
          <NumberedTitle id="exercises-title" n={n} label="The exercises" title="Easiest first." />
        </div>
        <ol className="grid gap-px border-t border-line bg-line md:grid-cols-2">
          {workout.exercises.map((exercise, i, all) => (
            <li
              key={exercise.name}
              id={exerciseAnchor(exercise.name)}
              // An odd count would leave an empty cell in the two-column grid, so the last card spans both.
              className={`reveal scroll-mt-8 bg-bg p-[clamp(24px,3vw,40px)] ${all.length % 2 === 1 && i === all.length - 1 ? "md:col-span-2" : ""}`}
            >
              <div className="flex items-baseline justify-between gap-6">
                <p className="mono text-[11px] text-accent">{num(i + 1)}</p>
                <p className="mono text-[11px] text-text">{exercise.target}</p>
              </div>
              <h3 className="mt-3 text-[24px] leading-tight font-bold tracking-[-0.02em]">{exercise.name}</h3>
              <p className="mono mt-2 text-[10px] text-muted">Works: {exercise.works}</p>
              <p className="mt-4 max-w-[480px] text-[15px] leading-relaxed text-muted">{exercise.cue}</p>
              {exercise.kit ? <p className="mono mt-3 text-[10px] text-faint">Needs: {exercise.kit}</p> : null}
            </li>
          ))}
        </ol>
      </div>
    </section>
  );
}

function Progress({ workout, n }: { workout: Workout; n: string }) {
  return (
    <section aria-labelledby="progress-title" className="border-b border-line">
      <div className="rail">
        <div className="cell pb-10 md:pb-10">
          <NumberedTitle id="progress-title" n={n} label="Progress" title="When to make it harder." />
        </div>
        <ol className="grid gap-px border-t border-line bg-line md:grid-cols-3">
          {workout.progress.map((rule, i) => (
            <li key={rule.title} className="reveal bg-bg p-[clamp(24px,3vw,40px)]">
              <p className="mono text-[10px] text-accent">{num(i + 1)}</p>
              <h3 className="mt-3 text-[22px] leading-tight font-bold tracking-[-0.015em]">{rule.title}</h3>
              <p className="mt-3 text-[15px] leading-relaxed text-muted">{rule.body}</p>
            </li>
          ))}
        </ol>
      </div>
    </section>
  );
}

function Offer({ n }: { n: string }) {
  return (
    <section aria-labelledby="offer-title" className="border-b border-line bg-surface">
      <div className="rail cell grid items-end gap-x-12 gap-y-10 md:grid-cols-2">
        <div>
          <NumberedTitle id="offer-title" n={n} label="The app" title="Let Levi pick the version." />
          <p className="reveal mt-6 max-w-[460px] text-[16px] leading-relaxed text-muted">
            Levitx tests where you are, picks the right version of every exercise, sets your targets and moves you up when you&apos;ve
            earned it. It&apos;s in beta testing on Android and Wear OS. Leave your email for early access.
          </p>
        </div>
        <WaitlistForm className="reveal" />
      </div>
    </section>
  );
}

/** The free plan, the related skill guide and the other workouts. */
function Next({ workout, n }: { workout: Workout; n: string }) {
  const guide = workout.guide ? getGuide(workout.guide) : undefined;
  const others = workouts.filter((w) => w.slug !== workout.slug);
  return (
    <section aria-labelledby="next-title" className="border-b border-line">
      <div className="rail">
        <div className="cell pb-10 md:pb-10">
          <NumberedTitle id="next-title" n={n} label="Keep going" title="Put it in a full week." />
        </div>
        <ul className="grid gap-px border-t border-line bg-line md:grid-cols-2">
          <li className="bg-bg p-[clamp(24px,3vw,40px)]">
            <p className="mono text-[10px] text-muted">Free plan · No sign-up</p>
            <h3 className="mt-3 text-[24px] leading-tight font-bold tracking-[-0.02em]">
              <Link href={beginnerPlan.path} className="hover:text-accent">
                The free beginner plan
              </Link>
            </h3>
            <p className="mt-3 max-w-[460px] text-[15px] leading-relaxed text-muted">
              Three full-body sessions a week, with push, pull, legs and core in each. The PDF needs no email.
            </p>
          </li>
          {others.map((other) => (
            <li key={other.slug} className="bg-bg p-[clamp(24px,3vw,40px)]">
              <p className="mono text-[10px] text-muted">Workout</p>
              <h3 className="mt-3 text-[24px] leading-tight font-bold tracking-[-0.02em]">
                <Link href={`/workouts/${other.slug}`} className="hover:text-accent">
                  {other.h1.join(" ")}
                </Link>
              </h3>
              <p className="mt-3 max-w-[460px] text-[15px] leading-relaxed text-muted">{other.description}</p>
            </li>
          ))}
        </ul>
        {guide ? (
          <div className="border-t border-line">
            <GuideCard guide={guide} heading="h3" sizes="100vw" className="h-[320px] md:h-[380px]" />
          </div>
        ) : null}
      </div>
    </section>
  );
}
