import type { GuideSlug } from "./guides";
import type { PhotoKey } from "./photos";

/**
 * Workouts by muscle group, at /workouts/<slug>.
 *
 * Every exercise, rep range and cue comes from the app's coach so the site and the app
 * never disagree:
 * - exercises and ranges: mobile/core/.../coach/ExerciseCatalogue.kt
 * - cues: mobile/core/.../coach/ExerciseGuides.kt and AdvancedGuides.kt
 * - sets, rest and when to move up: docs/app/COACH-ENGINE.md
 * Change them there first, then here, and bump `updated`.
 */
export const WORKOUT_SLUGS = ["back", "legs"] as const;
export type WorkoutSlug = (typeof WORKOUT_SLUGS)[number];

/** One exercise in the list, easiest first. */
export type WorkoutExercise = {
  name: string;
  /** Reps or seconds to aim for, as the app sets it. */
  target: string;
  /** The muscles it works most, in a few words. */
  works: string;
  cue: string;
  kit?: string;
};

/**
 * One line of the ready-made session, with a version either side so anyone can use it.
 * Every name must be one of the page's exercises (tested). No `easier` means it's the first step.
 */
export type SessionLine = { start: string; easier?: string; harder: string; sets: string; rest: string };

export type Workout = {
  slug: WorkoutSlug;
  /** The muscle group, as a short label. */
  name: string;
  /** Under 60 characters. The number in it must match `exercises.length` (tested). */
  title: string;
  /** 120 to 160 characters. */
  description: string;
  h1: [string, string];
  eyebrow: string;
  /** 35 to 70 words, written to stand alone. */
  answer: string;
  photo: PhotoKey;
  photoPosition?: string;
  /** ISO date this page was last checked against the app. */
  updated: string;
  facts: { label: string; value: string }[];
  session: { title: string; lede: string; lines: SessionLine[]; note: string };
  exercises: WorkoutExercise[];
  /** Short rules for making it harder over time. */
  progress: { title: string; body: string }[];
  faq: { q: string; a: string }[];
  /** The skill guide this workout builds towards, when there is one. */
  guide?: GuideSlug;
};

/** The same rules the app and the free plan use, worded once. */
const progress: Workout["progress"] = [
  {
    title: "Start where the low number is hard",
    body: "Pick the version you can do for the bottom of its range with good form. If you can't reach it, go one easier.",
  },
  {
    title: "Add one rep at a time",
    body: "When every set hits your target and it didn't feel hard, aim for one more rep per set next time. For holds, add five seconds.",
  },
  {
    title: "Move up at the top of the range",
    body: "When all your sets reach the top number, switch to the harder version and start again at the bottom of its range.",
  },
];

export const workouts: Workout[] = [
  {
    slug: "back",
    name: "Back",
    title: "Calisthenics Back Workout: 10 Exercises, No Weights",
    description:
      "A calisthenics back workout with a bar or rings: ten exercises from dead hangs to front lever rows, a ready-made session, and when to move up a level.",
    h1: ["Calisthenics", "back workout"],
    eyebrow: "Workout · Back and biceps",
    answer:
      "Train your back with two kinds of pull: hanging from a bar (pull-ups and the moves that lead to them) and pulling yourself to a low bar (Australian rows). Do three sets of each, twice a week, with two minutes of rest between sets. Start at the version you can do today, and move up when you reach the top of its range.",
    photo: "backWorkout",
    photoPosition: "50% 30%",
    updated: "2026-12-01",
    facts: [
      { label: "Exercises", value: "10, easiest first" },
      { label: "Session", value: "About 30 minutes" },
      { label: "Kit", value: "A pull-up bar and a low bar or rings" },
      { label: "Works", value: "Lats, upper back, biceps, grip" },
    ],
    session: {
      title: "One session, twice a week.",
      lede: "Leave at least a day between back sessions. Warm up with a few easy hangs and rows first. Each line has an easier and a harder version, so pick the one that fits you today.",
      lines: [
        { start: "Scapular pull-up", easier: "Dead hang", harder: "Slow negative pull-up", sets: "3 × 5 to 10", rest: "90 s" },
        { start: "Pull-up", easier: "Slow negative pull-up", harder: "Chest-to-bar pull-up", sets: "3 × 3 to 8", rest: "2 min" },
        { start: "Australian row", easier: "Australian row, knees bent", harder: "Archer row", sets: "3 × 6 to 12", rest: "2 min" },
        { start: "Dead hang", harder: "Scapular pull-up", sets: "2 × 10 to 30 s", rest: "90 s" },
      ],
      note: "Stop each set with one or two good reps left. Chin-ups can stand in for pull-ups on the second line. If your grip gives out before your back does, finish with the hang anyway: grip grows with it.",
    },
    exercises: [
      {
        name: "Dead hang",
        target: "10 to 30 seconds",
        works: "Grip, shoulders",
        cue: "Grip just wider than your shoulders, arms fully straight. Keep your shoulders active so they don't creep up to your ears.",
        kit: "Pull-up bar",
      },
      {
        name: "Australian row, knees bent",
        target: "6 to 12 reps",
        works: "Upper back, biceps",
        cue: "Hang under a low bar or rings with your knees bent and body straight. Pull your chest to the bar, squeezing your shoulder blades together.",
        kit: "Low bar or rings",
      },
      {
        name: "Scapular pull-up",
        target: "5 to 10 reps",
        works: "Lower traps, lats",
        cue: "From a straight-arm hang, pull your shoulder blades down and back. Your body rises a few centimetres and your elbows stay straight.",
        kit: "Pull-up bar",
      },
      {
        name: "Australian row",
        target: "6 to 12 reps",
        works: "Upper back, rear shoulders, biceps",
        cue: "Legs straight, body in one line from head to heels. Pull your chest to the bar, then lower until your arms are straight. Walk your feet forward to make it harder.",
        kit: "Low bar or rings",
      },
      {
        name: "Slow negative pull-up",
        target: "3 to 5 reps",
        works: "Lats, biceps",
        cue: "Step up so your chin is over the bar. Lower for 3 to 5 seconds, all the way to straight arms, then step back up rather than pulling.",
        kit: "Pull-up bar",
      },
      {
        name: "Chin-up",
        target: "3 to 8 reps",
        works: "Lats, biceps",
        cue: "Palms facing you, hands about shoulder width. Pull until your chin is over the bar and lower all the way. Your biceps help more than in a pull-up, so most people find it a little easier.",
        kit: "Pull-up bar",
      },
      {
        name: "Pull-up",
        target: "3 to 8 reps",
        works: "Lats, upper back, biceps",
        cue: "Start from straight arms with your shoulders pulled down. Pull your chest towards the bar until your chin is over it. No kicking or swinging.",
        kit: "Pull-up bar",
      },
      {
        name: "Chest-to-bar pull-up",
        target: "3 to 8 reps",
        works: "Lats, upper back, biceps",
        cue: "Pull higher than a normal pull-up, until your chest touches the bar. Lean back a little at the top, then lower all the way to straight arms.",
        kit: "Pull-up bar",
      },
      {
        name: "Archer row",
        target: "5 to 10 reps each side",
        works: "Upper back, one arm at a time",
        cue: "Hands wide. Row towards one hand while the other arm stays straight, body in one line from heels to head. Lower all the way, then switch sides.",
        kit: "Low bar or rings",
      },
      {
        name: "Tuck front lever row",
        target: "5 to 8 reps",
        works: "Lats, core",
        cue: "Hang with straight arms, knees tucked and back level with the floor. Pull the bar to your stomach without letting your hips drop, then lower slowly.",
        kit: "Pull-up bar or rings",
      },
    ],
    progress,
    faq: [
      {
        q: "Can you build a strong back with only calisthenics?",
        a: "Yes, as long as the work keeps getting harder. Pull-ups and rows load your back with your own bodyweight, and harder versions like archer rows and tuck front lever rows keep the load climbing long after a regular pull-up feels easy.",
      },
      {
        q: "What if I can't do a pull-up yet?",
        a: "Start with the first five exercises here: dead hangs, knee-bent rows, scapular pull-ups, Australian rows and slow negatives. Together they build the strength for your first pull-up. The pull-up guide breaks that into five stages, each with a test to pass.",
      },
      {
        q: "Can I train my back without a pull-up bar?",
        a: "Partly. A sturdy table edge, rings over a door or branch, or a low rail at a park all work for rows. A bar opens up the hanging work. With nothing at all, a resistance band lets you do seated rows.",
      },
      {
        q: "How often should I do a back workout?",
        a: "Twice a week, with at least a day between. Your back needs about a day and a half to recover from a hard session, which is how the Levitx coach spaces pulling work too.",
      },
    ],
    guide: "pull-up",
  },
  {
    slug: "legs",
    name: "Legs",
    title: "Calisthenics Leg Workout: 10 Exercises, No Weights",
    description:
      "A calisthenics leg workout with no weights: ten exercises from squats to pistol squats, a ready-made session, and clear tests for when to move up a level.",
    h1: ["Calisthenics", "leg workout"],
    eyebrow: "Workout · Legs and glutes",
    answer:
      "A bodyweight leg workout needs two things: a squat for your quads and a hip hinge for your glutes and hamstrings. Do both on two legs first, then move to one leg at a time, which is how you keep it hard without weights. Three sets of each, twice a week, with two minutes of rest between sets.",
    photo: "legWorkout",
    photoPosition: "50% 60%",
    updated: "2026-12-01",
    facts: [
      { label: "Exercises", value: "10, easiest first" },
      { label: "Session", value: "About 35 minutes" },
      { label: "Kit", value: "A chair, a towel and a smooth floor" },
      { label: "Works", value: "Quads, glutes, hamstrings" },
    ],
    session: {
      title: "One session, twice a week.",
      lede: "Leave at least a day between leg sessions. Warm up with a few easy squats and bridges first. Each line has an easier and a harder version, so pick the one that fits you today.",
      lines: [
        { start: "Bodyweight squat", easier: "Squat to a chair", harder: "Split squat", sets: "3 × 10 to 20", rest: "2 min" },
        { start: "Bulgarian split squat", easier: "Split squat", harder: "Pistol squat to a chair", sets: "3 × 6 to 12 each side", rest: "2 min" },
        { start: "Glute bridge", harder: "Single-leg deadlift", sets: "3 × 10 to 20", rest: "90 s" },
        { start: "Sliding leg curl", easier: "Glute bridge", harder: "Nordic curl negative", sets: "3 × 6 to 12", rest: "2 min" },
      ],
      note: "One-leg exercises count each side, so finish all your reps on the weaker leg first, then match them on the other.",
    },
    exercises: [
      {
        name: "Squat to a chair",
        target: "8 to 15 reps",
        works: "Quads, glutes",
        cue: "Feet shoulder width apart in front of a chair. Sit back until you just touch it, then stand without rocking. Knees follow your toes.",
        kit: "A chair",
      },
      {
        name: "Glute bridge",
        target: "10 to 20 reps",
        works: "Glutes, hamstrings",
        cue: "Lie on your back, knees bent, feet flat near your hips. Push through your heels and squeeze your glutes, then pause at the top without arching your lower back.",
      },
      {
        name: "Bodyweight squat",
        target: "10 to 20 reps",
        works: "Quads, glutes",
        cue: "Feet about shoulder width, toes turned out a little. Sit down between your heels as deep as you can with a flat back. Heels stay down.",
      },
      {
        name: "Split squat",
        target: "8 to 12 reps each side",
        works: "Quads, glutes",
        cue: "Long stance, back heel up. Drop your back knee straight down towards the floor, then push through the front heel to stand.",
      },
      {
        name: "Bulgarian split squat",
        target: "6 to 12 reps each side",
        works: "Quads, glutes",
        cue: "Rear foot on a chair, front foot well forward. Lower straight down until your front thigh is about level. Front knee follows your toes.",
        kit: "A chair or bench about knee height",
      },
      {
        name: "Single-leg deadlift",
        target: "8 to 12 reps each side",
        works: "Hamstrings, glutes, balance",
        cue: "Stand on one leg with a soft knee. Hinge at the hips, reaching the other leg back as your chest lowers. Back flat, hips square. Touch a wall if balance limits you.",
      },
      {
        name: "Sliding leg curl",
        target: "6 to 12 reps",
        works: "Hamstrings",
        cue: "Lie on your back with heels on towels, hips lifted. Pull your heels towards your hips while keeping the hips up, then slide back out slowly.",
        kit: "Smooth floor and towels",
      },
      {
        name: "Pistol squat to a chair",
        target: "4 to 8 reps each side",
        works: "Quads, glutes, balance",
        cue: "Stand on one leg in front of a chair, other leg out in front. Sit back slowly until you touch the chair, then stand on the one leg without rocking.",
        kit: "A chair",
      },
      {
        name: "Nordic curl negative",
        target: "3 to 6 reps",
        works: "Hamstrings",
        cue: "Kneel with your heels hooked under something that won't move. Keep a straight line from knees to head and lower forward as slowly as you can, then catch yourself with your hands.",
        kit: "Somewhere to anchor your heels, a cushion",
      },
      {
        name: "Pistol squat",
        target: "3 to 6 reps each side",
        works: "Quads, glutes, balance",
        cue: "One leg out in front, arms forward for balance. Sit all the way down on the standing leg with your heel flat, then stand without letting the knee cave in.",
      },
    ],
    progress,
    faq: [
      {
        q: "Can you build leg strength without weights?",
        a: "Yes, but two-legged squats get easy fast. The way to keep your legs working hard is to move to one leg at a time: split squats, Bulgarian split squats, then pistol squats. Each roughly doubles the load on the working leg.",
      },
      {
        q: "How do I train my hamstrings without equipment?",
        a: "Glute bridges and single-leg deadlifts need nothing. Sliding leg curls need a towel on a smooth floor. Nordic curl negatives are the hardest, and they need something solid to hook your heels under. Expect sore hamstrings after the first few sessions.",
      },
      {
        q: "Are calisthenics leg workouts good for knee pain?",
        a: "Often they're a gentle place to start, because you control the depth. Squat to a chair and stop above any pain. Pain that is sharp or lasts after the session is a reason to stop and see a physiotherapist.",
      },
      {
        q: "How often should I train legs?",
        a: "Twice a week, with at least a day between. That's enough for steady progress and leaves your legs fresh for everything else. The Levitx coach spaces leg work the same way.",
      },
    ],
  },
];

export function getWorkout(slug: string): Workout | undefined {
  return workouts.find((w) => w.slug === slug);
}

export const workoutHub = {
  title: "Calisthenics Workouts by Muscle Group, No Weights",
  description:
    "Free calisthenics workouts for each muscle group, with every exercise from easiest to hardest, a ready-made session and when to move up a level.",
  h1: ["Workouts,", "by muscle group."],
  lede: "Each workout lists its exercises from easiest to hardest and gives you a session to start today, with an easier and a harder version of every line.",
};
