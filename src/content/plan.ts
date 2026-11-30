import type { PhotoKey } from "./photos";

/**
 * The free beginner plan at /calisthenics-workout-plan, and its printable PDF.
 *
 * Every exercise, rep range and rule here comes from the app's own coach, so the page
 * and the app never disagree:
 * - ladders and ranges: mobile/core/.../coach/ExerciseCatalogue.kt
 * - cues: mobile/core/.../coach/ExerciseGuides.kt
 * - sets, rest, progression and the lighter week: docs/app/COACH-ENGINE.md
 * If one of those changes, change it here and bump `updated`.
 */

/** One step on a ladder: the exercise, what to aim for, and the cue that matters most. */
export type PlanRung = { name: string; target: string; cue: string; kit?: string };

/** One movement's exercises, from easiest to hardest. */
export type PlanLadder = { id: string; name: string; trains: string; rungs: PlanRung[]; note?: string };

/** One line of the session table. `ladder` is the id of the ladder it's picked from. */
export type SessionLine = { ladder: string; movement: string; sets: string; rest: string };

export type PlanWeek = { weeks: string; title: string; body: string };

export const beginnerPlan = {
  path: "/calisthenics-workout-plan",
  /** The PDF, built by scripts/build-plans.mjs from /calisthenics-workout-plan/print. */
  file: "/plans/levitx-beginner-calisthenics-plan.pdf",
  /** Under 60 characters, for the browser tab and search results. */
  title: "Free Calisthenics Workout Plan for Beginners (PDF)",
  /** 120 to 160 characters. */
  description:
    "A free 6-week calisthenics plan for beginners: three full-body sessions a week, every exercise with an easier and harder version and a clear test for moving up.",
  h1: ["Calisthenics workout plan", "for beginners"],
  eyebrow: "Free plan · No sign-up",
  /** When the plan was last checked against the app. ISO date. */
  updated: "2026-11-30",
  photo: "pushStart" as PhotoKey,
  /** 35 to 70 words, written to stand alone as the answer to "what should a beginner do?". */
  answer:
    "Train three days a week with a rest day between. Each session has five exercises: a push, a pull, a squat, a hip hinge and a core hold. Do three sets of each. Every exercise sits on a ladder, so you start at the version you can do today and move up when you pass its test. After five weeks, take one lighter week, then repeat.",
  facts: [
    { label: "Length", value: "6 weeks, then repeat" },
    { label: "Sessions", value: "3 a week, about 40 minutes" },
    { label: "Kit", value: "A floor, a wall and a chair" },
    { label: "Level", value: "Starts below a push-up" },
  ],
  session: {
    title: "One session, three times a week.",
    lede: "Monday, Wednesday and Friday works, and so does any three days with a rest day between. Warm up for five minutes first: brisk walking, arm circles and a few easy reps of each exercise.",
    lines: [
      { ladder: "push", movement: "Push", sets: "3", rest: "2 min" },
      { ladder: "pull", movement: "Pull", sets: "3", rest: "2 min" },
      { ladder: "squat", movement: "Squat", sets: "3", rest: "2 min" },
      { ladder: "hinge", movement: "Hip hinge", sets: "3", rest: "2 min" },
      { ladder: "core", movement: "Core", sets: "3", rest: "90 s" },
    ] satisfies SessionLine[],
    note: "Stop each set with one or two good reps left. A set where your form falls apart doesn't count.",
  },
  ladders: [
    {
      id: "push",
      name: "Push",
      trains: "Chest, shoulders, triceps",
      rungs: [
        { name: "Wall push-up", target: "6 to 12 reps", cue: "Lean in a straight line from heels to head. Step further from the wall to make it harder." },
        { name: "Knee push-up", target: "6 to 12 reps", cue: "Knees down, straight line from knees to head. Chest a fist's width from the floor." },
        { name: "Push-up", target: "6 to 12 reps", cue: "Hands under your shoulders, elbows at about 45 degrees, body in one straight line." },
        { name: "Push-up, feet raised", target: "6 to 12 reps", cue: "Feet on a low step. Same straight line, same depth.", kit: "A step" },
        { name: "Archer push-up", target: "4 to 8 reps each side", cue: "Hands wide. Lower towards one hand while the other arm slides out straight." },
      ],
      note: "With a sturdy box or bench, push-ups with your hands raised fit between these: a high box before knee push-ups, a low one before full push-ups.",
    },
    {
      id: "pull",
      name: "Pull",
      trains: "Back, biceps, grip",
      rungs: [
        { name: "Australian row, knees bent", target: "6 to 12 reps", cue: "Hang under a low bar or rings, body straight, and pull your chest to it.", kit: "Low bar or rings" },
        { name: "Australian row", target: "6 to 12 reps", cue: "Legs straight, heels on the floor. Squeeze your shoulder blades together at the top.", kit: "Low bar or rings" },
        { name: "Australian row, feet raised", target: "6 to 12 reps", cue: "Feet on a chair. Lower until your arms are straight every rep.", kit: "Low bar or rings" },
      ],
      note: "Pulling is the one movement that needs kit: something to hang from or pull against. Rings over a door or branch, a doorway bar or a low rail at a park all work. With only a band, do seated band rows for 10 to 15 reps. With a pull-up bar, add the hang work below. With nothing yet, do the other four and add pulling when you can.",
    },
    {
      id: "squat",
      name: "Squat",
      trains: "Quads, glutes",
      rungs: [
        { name: "Squat to a chair", target: "8 to 15 reps", cue: "Sit back until you just touch the chair, then stand without rocking." },
        { name: "Bodyweight squat", target: "10 to 20 reps", cue: "Sit down between your heels as deep as you can with a flat back. Heels stay down." },
        { name: "Split squat", target: "8 to 12 reps each side", cue: "Long stance, back heel up. Drop your back knee straight down." },
        { name: "Bulgarian split squat", target: "6 to 12 reps each side", cue: "Rear foot on a chair. Lower until your front thigh is about level.", kit: "A chair" },
        { name: "Pistol squat to a chair", target: "4 to 8 reps each side", cue: "On one leg, sit back slowly until you touch the chair, then stand without rocking.", kit: "A chair" },
      ],
    },
    {
      id: "hinge",
      name: "Hip hinge",
      trains: "Glutes, hamstrings",
      rungs: [
        { name: "Glute bridge", target: "10 to 20 reps", cue: "Push through your heels and squeeze your glutes. Pause at the top without arching your back." },
        { name: "Single-leg glute bridge", target: "8 to 15 reps each side", cue: "One foot down. Lift your hips level and don't let one side drop." },
        { name: "Single-leg deadlift", target: "8 to 12 reps each side", cue: "Soft knee, flat back. Reach the other leg back as your chest lowers. Touch a wall if balance limits you." },
        { name: "Sliding leg curl", target: "6 to 12 reps", cue: "Heels on towels, hips lifted. Pull your heels in and slide out slowly.", kit: "Smooth floor, towels" },
      ],
    },
    {
      id: "core",
      name: "Core",
      trains: "Abs, lower back",
      rungs: [
        { name: "Plank", target: "20 to 45 seconds", cue: "Forearms under your shoulders. Squeeze your glutes and don't let your hips sag." },
        { name: "Hollow body hold", target: "15 to 40 seconds", cue: "Lower back pressed into the floor the whole time. Bend your knees to make it easier." },
        { name: "Tuck L-sit hold", target: "10 to 20 seconds", cue: "Arms locked, push down to lift your hips and bring your knees to your chest. Easier on two sturdy chairs." },
      ],
    },
  ] satisfies PlanLadder[],
  /** Extra pulling for anyone with a pull-up bar. It's also the start of the first pull-up. */
  hang: {
    title: "Got a pull-up bar? Add this.",
    lede: "Do it after your rows, three sets, twice a week. It's the first half of the road to a pull-up.",
    rungs: [
      { name: "Dead hang", target: "10 to 30 seconds", cue: "Arms straight, shoulders active. Don't let them creep up to your ears." },
      { name: "Scapular pull-up", target: "5 to 10 reps", cue: "From a hang, pull your shoulder blades down and back. Elbows stay straight." },
      { name: "Slow negative pull-up", target: "3 to 5 reps", cue: "Step up so your chin is over the bar, then lower for 3 to 5 seconds." },
    ] satisfies PlanRung[],
  },
  rules: {
    title: "When to make it harder.",
    lede: "This is the part most plans leave out. Four rules cover it.",
    items: [
      {
        title: "Find your rung in week one",
        body: "On the last set of each exercise, do as many good reps as you can. If you reach the top of the range, move up a rung next session. If you can't reach the bottom, move down one.",
      },
      {
        title: "Add one rep at a time",
        body: "If you hit your target on all three sets and it didn't feel hard, aim for one more rep per set next session. For holds, add five seconds.",
      },
      {
        title: "Move up at the top of the range",
        body: "When all three sets reach the top number, move to the next rung and start again at the bottom of its range.",
      },
      {
        title: "Ease back after two short sessions",
        body: "If you fall short of your target two sessions in a row, drop it by a rep. It isn't going backwards. It's how the next jump sticks.",
      },
    ],
  },
  weeks: {
    title: "Six weeks, then go again.",
    items: [
      { weeks: "Week 1", title: "Find your level", body: "End each exercise with a best-effort set to place yourself on each ladder. Expect to change rungs." },
      { weeks: "Weeks 2 to 5", title: "Build", body: "Three sets at your target. Add a rep when the rules say so. Move up a rung when you top out." },
      { weeks: "Week 6", title: "Lighter week", body: "Same exercises, two sets each, stopping about four reps short. You'll come back stronger for it." },
      { weeks: "After", title: "Repeat or pick a skill", body: "Run the six weeks again from your new rungs, or point the pulling work at your first pull-up." },
    ] satisfies PlanWeek[],
  },
  offer: {
    title: "Or let Levi run it for you.",
    body: "Levitx is this plan with a coach attached. Levi tests where you are, sets every target, moves you up when you've earned it and eases off when you say a session was hard. It's in beta testing on Android and Wear OS. Leave your email for early access.",
  },
  faq: [
    {
      q: "How many days a week should a beginner do calisthenics?",
      a: "Three, with a rest day between sessions. That gives each muscle group about two days to recover before it works hard again, which is what this plan and the Levitx coach are built around.",
    },
    {
      q: "Can I do this plan with no equipment?",
      a: "Four of the five movements need only a floor, a wall and a chair. Pulling needs something to hang from or pull against, such as rings, a doorway bar or a low rail at a park. Start with the other four and add pulling when you can.",
    },
    {
      q: "What if I can't do a single push-up?",
      a: "Start with wall push-ups. When you can do three sets of 12, move to knee push-ups, then full push-ups. The same idea runs through every exercise in the plan: there's always an easier version to start from.",
    },
    {
      q: "Can you build muscle with calisthenics alone?",
      a: "Yes, as long as the work keeps getting harder. In one trial, people who progressed through harder push-up variations got stronger about as well as people who bench pressed. That's why every exercise here has a harder version to move to.",
    },
    {
      q: "How long does each session take?",
      a: "About 40 minutes: five minutes to warm up, then five exercises of three sets with up to two minutes of rest between sets. Short on time? Do two sets of each and you'll be done in about half an hour.",
    },
    {
      q: "What should I do after the six weeks?",
      a: "Run it again from the rungs you've reached, or pick a skill. Most people aim for their first pull-up next, and the hang work in this plan is the start of it.",
    },
  ],
  /** Shown at the foot of the page, and linked from the claims they support. */
  sources: [
    {
      label: "Kotarsky et al. 2018, progressive calisthenic push-up training vs bench press",
      href: "https://doi.org/10.1519/JSC.0000000000002345",
    },
    {
      label: "Singer et al. 2024, rest between sets and muscle growth",
      href: "https://doi.org/10.3389/fspor.2024.1429789",
    },
  ],
};

/** The ladder a session line points at. Throws if content is edited into an inconsistent state. */
export function ladderFor(id: string): PlanLadder {
  const ladder = beginnerPlan.ladders.find((l) => l.id === id);
  if (!ladder) throw new Error(`No ladder called ${id}`);
  return ladder;
}
