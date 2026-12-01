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
export const WORKOUT_SLUGS = ["chest", "back", "legs", "core"] as const;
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
    slug: "chest",
    name: "Chest",
    title: "Calisthenics Chest Workout: 12 Exercises, No Weights",
    description:
      "A calisthenics chest workout with no weights: twelve exercises from wall push-ups to dips and one-arm push-ups, a ready-made session, and when to move up.",
    h1: ["Calisthenics", "chest workout"],
    eyebrow: "Workout · Chest, shoulders and triceps",
    answer:
      "Train your chest with two presses: push-ups, which you can make easier on a wall or a box and harder with your feet raised, and dips on parallel bars. Do three sets of each, twice a week, with two minutes of rest. Start at the push-up you can do for six good reps, and move up when every set reaches twelve.",
    photo: "chestWorkout",
    photoPosition: "50% 35%",
    updated: "2026-12-01",
    facts: [
      { label: "Exercises", value: "12, easiest first" },
      { label: "Session", value: "About 25 minutes" },
      { label: "Kit", value: "A wall, a box and parallel bars" },
      { label: "Works", value: "Chest, shoulders, triceps" },
    ],
    session: {
      title: "One session, twice a week.",
      lede: "Leave at least a day between chest sessions. Warm up your wrists and shoulders with a few easy push-ups first. Each line has an easier and a harder version, so pick the one that fits you today.",
      lines: [
        { start: "Push-up", easier: "Knee push-up", harder: "Decline push-up", sets: "3 × 6 to 12", rest: "2 min" },
        { start: "Dip", easier: "Slow negative dip", harder: "Ring dip", sets: "3 × 5 to 10", rest: "2 min" },
        { start: "Incline push-up", easier: "Wall push-up", harder: "Push-up", sets: "2 × 6 to 12", rest: "90 s" },
      ],
      note: "The last line is a lighter finisher: use a version two steps easier than your first line and stop each set with two reps left. No dip bars? Do a third set of the first line instead.",
    },
    exercises: [
      {
        name: "Wall push-up",
        target: "6 to 12 reps",
        works: "Chest, shoulders, triceps",
        cue: "Hands on the wall at shoulder height, a little wider than your shoulders. Lean in a straight line from heels to head and bend until your nose nearly touches the wall. Step further back to make it harder.",
        kit: "A wall",
      },
      {
        name: "Incline push-up",
        target: "6 to 12 reps",
        works: "Chest, shoulders, triceps",
        cue: "Hands on a sturdy box or bench about knee height, body in one straight line. Lower until your chest is a fist's width from the edge, elbows at about 45 degrees from your body.",
        kit: "A box or bench about knee height",
      },
      {
        name: "Knee push-up",
        target: "6 to 12 reps",
        works: "Chest, shoulders, triceps",
        cue: "Knees down, but keep a straight line from knees to head. Lower until your chest is a fist's width from the floor, elbows at about 45 degrees.",
      },
      {
        name: "Push-up",
        target: "6 to 12 reps",
        works: "Chest, shoulders, triceps",
        cue: "Hands under your shoulders, body in one straight line. Lower until your chest is a fist's width from the floor, elbows at about 45 degrees, not flared out.",
      },
      {
        name: "Decline push-up",
        target: "6 to 12 reps",
        works: "Upper chest, shoulders, triceps",
        cue: "Feet on a box about shin height, hands under your shoulders. Lower until your chest is a fist's width from the floor without letting your hips sag. Raise your feet to knee height to make it harder.",
        kit: "A box or step",
      },
      {
        name: "Ring push-up",
        target: "6 to 12 reps",
        works: "Chest, shoulders, triceps, stabilisers",
        cue: "Rings a few centimetres off the floor, body in a straight line. Lower until your chest is level with your hands, rings close to your ribs, then press up and turn the rings out a little at the top.",
        kit: "Rings",
      },
      {
        name: "Slow negative dip",
        target: "3 to 5 reps",
        works: "Lower chest, triceps, shoulders",
        cue: "Start at the top with straight arms and your shoulders pulled down. Lower for 3 to 5 seconds until your shoulders are just below your elbows, then step back up rather than pressing.",
        kit: "Dip bars or parallel bars",
      },
      {
        name: "Dip",
        target: "5 to 10 reps",
        works: "Lower chest, triceps, shoulders",
        cue: "Lean forward slightly with your shoulders pulled down, away from your ears. Lower until your shoulders are just below your elbows, then press back to straight arms. Stop short of the bottom if the front of your shoulders hurts.",
        kit: "Dip bars or parallel bars",
      },
      {
        name: "Ring dip",
        target: "5 to 10 reps",
        works: "Chest, triceps, shoulders, stabilisers",
        cue: "Start in a support hold with the rings close to your sides and arms locked. Lower until your shoulders are below your elbows, keeping the rings in, then press up without them drifting out. Hold a steady 30-second support first.",
        kit: "Rings",
      },
      {
        name: "Archer push-up",
        target: "4 to 8 reps each side",
        works: "Chest and triceps, one side at a time",
        cue: "Hands wide. Lower towards one hand while the other arm slides out straight, body rigid and hips level. Press back up and switch sides.",
      },
      {
        name: "Pseudo-planche push-up",
        target: "5 to 10 reps",
        works: "Front shoulders, chest, triceps",
        cue: "Hands by your waist, fingers turned out, shoulders leaning well past your hands. Keep the lean as you lower with your elbows close to your body. The more you lean, the harder it gets, so warm up your wrists first.",
      },
      {
        name: "One-arm push-up, feet wide",
        target: "3 to 6 reps each side",
        works: "Chest, triceps, core",
        cue: "Feet wide, one hand under your chest and the other behind your back. Lower with your body square to the floor without twisting. Bring your feet closer together as it gets easier.",
      },
    ],
    progress,
    guide: "planche",
    faq: [
      {
        q: "Can you build your chest with only push-ups?",
        a: "Yes, as long as they keep getting harder. In one trial, push-up variations built as much strength as bench pressing when the load was matched (Kotarsky et al. 2018). Raising your feet, moving to rings and training one arm at a time is how you add load without a barbell.",
      },
      {
        q: "How much of my bodyweight is a push-up?",
        a: "About 64% at the bottom of a standard push-up, measured on force plates (Ebben et al. 2011). Hands on a knee-height box drops it to about 41%, knees on the floor to about 49%, and feet on a knee-height box raises it to about 74%. The push-up calculator works out your number in kilograms.",
      },
      {
        q: "How do I work my upper chest without weights?",
        a: "Decline push-ups, with your feet on a box, shift more of the work towards your upper chest and the front of your shoulders. Dips do the opposite and load the lower chest more, so the session in this workout covers both.",
      },
      {
        q: "Are dips bad for your shoulders?",
        a: "Not for most people, if you build up to them. Start with slow negatives, stop when your shoulders are just below your elbows, and stop short of that if the front of your shoulder hurts. The Levitx coach uses the same rule.",
      },
      {
        q: "How often should I train chest?",
        a: "Twice a week, with at least a day between. The Levitx coach leaves 36 hours before it trains the same movement hard again, which works out as one rest day on any normal schedule.",
      },
    ],
  },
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
  {
    slug: "core",
    name: "Core",
    title: "Calisthenics Core Workout: 11 Exercises, No Weights",
    description:
      "A calisthenics core workout with no weights: eleven exercises from planks to dragon flags, a ready-made session, and clear tests for when to move up a level.",
    h1: ["Calisthenics", "core workout"],
    eyebrow: "Workout · Abs and core",
    answer:
      "Bodyweight core training is mostly about stopping your lower back from arching: holds like the plank and hollow body first, then leg raises, lying down and then hanging from a bar. Do three sets of each, twice a week. Start with the version you can hold or repeat for the bottom of its range, and move up from there.",
    photo: "coreWorkout",
    photoPosition: "50% 30%",
    updated: "2026-12-01",
    facts: [
      { label: "Exercises", value: "11, easiest first" },
      { label: "Session", value: "About 15 minutes" },
      { label: "Kit", value: "A floor and a pull-up bar" },
      { label: "Works", value: "Abs, hip flexors, deep core" },
    ],
    session: {
      title: "Fifteen minutes, twice a week.",
      lede: "Do it at the end of a strength session or on its own, with a day between. Each line has an easier and a harder version, so pick the one that fits you today.",
      lines: [
        { start: "Hollow body hold", easier: "Plank", harder: "Tuck L-sit hold", sets: "3 × 15 to 40 s", rest: "90 s" },
        { start: "Hanging knee raise", easier: "Lying leg raise", harder: "Hanging leg raise", sets: "3 × 6 to 12", rest: "90 s" },
        { start: "Dead bug", harder: "Hollow body hold", sets: "2 × 8 to 12 each side", rest: "60 s" },
      ],
      note: "No bar? Swap the hanging line for lying leg raises. For holds, add five seconds a session until you reach the top number.",
    },
    exercises: [
      {
        name: "Plank",
        target: "20 to 45 seconds",
        works: "Abs, deep core",
        cue: "Forearms under your shoulders, body in one straight line. Squeeze your glutes and brace like you're about to be poked in the stomach. Don't let your hips sag or pike up.",
      },
      {
        name: "Dead bug",
        target: "8 to 12 reps each side",
        works: "Abs, deep core",
        cue: "On your back, arms up, knees bent at 90 degrees above your hips. Lower the opposite arm and leg slowly, keeping your lower back on the floor, then return and switch sides.",
      },
      {
        name: "Hollow body hold",
        target: "15 to 40 seconds",
        works: "Abs, hip flexors",
        cue: "Lower back pressed into the floor the whole time. Lift your shoulders and legs, arms reaching past your ears. Bend your knees to make it easier, but never let your lower back lift.",
      },
      {
        name: "Lying leg raise",
        target: "8 to 15 reps",
        works: "Lower abs, hip flexors",
        cue: "Lie flat, hands under your hips, legs straight. Lift your legs to vertical while your lower back stays down, then lower slowly and stop before your back arches.",
      },
      {
        name: "Hanging knee raise",
        target: "6 to 12 reps",
        works: "Abs, hip flexors, grip",
        cue: "Hang with your shoulders active and your body still. Bring your knees up to your chest by curling your hips, then lower slowly without swinging.",
        kit: "Pull-up bar",
      },
      {
        name: "Tuck L-sit hold",
        target: "10 to 20 seconds",
        works: "Abs, hip flexors, triceps",
        cue: "Hands beside your hips, arms locked straight. Push down to lift your hips and bring your knees to your chest, shoulders pushed away from your ears.",
        kit: "Dip bars, push-up handles or two sturdy chairs",
      },
      {
        name: "Hanging leg raise",
        target: "5 to 10 reps",
        works: "Abs, hip flexors, grip",
        cue: "Hang with your shoulders active. Lift straight legs to at least hip height by curling your hips, then lower slowly without swinging.",
        kit: "Pull-up bar",
      },
      {
        name: "Toes to bar",
        target: "5 to 10 reps",
        works: "Abs, hip flexors, lats",
        cue: "Hang with straight arms and your shoulders pulled down. Lift your legs, straight or nearly, until your toes touch the bar. Lower slowly and stop the swing before the next rep.",
        kit: "Pull-up bar",
      },
      {
        name: "L-sit hold",
        target: "10 to 20 seconds",
        works: "Abs, hip flexors, triceps",
        cue: "Hands beside your hips, arms locked and shoulders pushed down. Lift your legs straight out in front, level with the floor, toes pointed and thighs squeezed.",
        kit: "Dip bars, parallettes or two sturdy chairs",
      },
      {
        name: "Tuck dragon flag negative",
        target: "3 to 5 reps",
        works: "Whole front of the body",
        cue: "Lie on a bench or the floor holding something solid behind your head. Roll up onto your upper back with your knees tucked, then lower as one piece. Your lower back stays off the floor until the very end.",
        kit: "Something solid to hold: a heavy bench, post or bolted rail",
      },
      {
        name: "Dragon flag negative",
        target: "3 to 5 reps",
        works: "Whole front of the body",
        cue: "Like the tuck version, but with your legs straight. Lower your body in a straight line from shoulders to toes. If you bend at the hips it stops counting, so tuck again.",
        kit: "Something solid to hold: a heavy bench, post or bolted rail",
      },
    ],
    progress,
    guide: "front-lever",
    faq: [
      {
        q: "Will this workout give me visible abs?",
        a: "It will make your core stronger and the muscles a little thicker. Whether you can see them comes down mostly to body fat, which training alone changes slowly. The strength is worth having either way: it carries over to every lever, handstand and leg raise.",
      },
      {
        q: "Is the plank enough for core strength?",
        a: "It's the right place to start, but once you can hold it for 45 seconds it stops getting harder. Move to the hollow body hold, then leg raises, which work the same muscles with a longer lever.",
      },
      {
        q: "Can I train my core without a pull-up bar?",
        a: "Yes, up to a point. Planks, dead bugs, hollow body holds and lying leg raises need only a floor, and the L-sit works on two sturdy chairs. The hanging raises need a bar, and they're where most people find the next step after lying leg raises.",
      },
      {
        q: "How often should I train my core?",
        a: "Twice a week is enough for steady progress, with a day between. Treat it like any other muscle group: the Levitx coach plans core work with the same rest rules as everything else.",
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
