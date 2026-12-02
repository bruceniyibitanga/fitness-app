# 0010: Exercise demos are drawn in the app, and filmed clips can replace them one at a time

**Status:** Accepted, December 2026. The maintainer chose "figure now, clips later".

## Context

Every exercise needs a demonstration. Before this, about 200 exercises shared 26 photos, so most had nothing showing how the move looks. Premium apps (Thenx, Caliverse, Freeletics) show a clip for every move, and for calisthenics it matters: the gap between a row, a curl and a triceps extension under the same bar is all in the body angle and the elbows.

The options were filming every exercise (the best result, but weeks of the maintainer's time and nothing until then), licensing a stock library (a yearly cost, a different look, and poor cover of skill moves like levers and the planche), or drawing them.

## Decision

**A figure drawn from poses, in the pure Kotlin core.** `app.levitx.core.demo` holds a side-on (or front-on) figure with real proportions, a loop of key poses per exercise, and the kit around it. In-between frames keep every limb its true length: a hand or foot that stays put is held there and the limb is solved to reach it, a free limb swings through the angles between, and the body pivots about whatever stays still. The phone draws it on a `Canvas`, one draw per frame, with no recomposition and no assets.

- **Every exercise has one.** A test fails the build if a ladder exercise, skill gate or cardio or mobility move has no demo, or if a demo names an exercise that doesn't exist. Exercises the side view can't tell apart (chin-up and pull-up) share one; the cues say what differs.
- **Every demo is checked, not just looked at.** Tests check that limbs keep their length in every frame, that contacts don't slip, and that nothing sinks through the floor. Galleries in the screenshot previews show them by eye.
- **Motion respects the phone's setting.** With animations off, the figure shows the hardest point of the move, still.
- **Where it shows:** the exercise page, above the first set of each exercise, the next exercise during rest, and the move under way in a cardio or mobility timer.

**Clips later.** `ExerciseDemo` is the one composable that decides what to show for an exercise. When a filmed clip exists for an exercise, it goes there, ahead of the figure. A video player is added with the first clip, not before, so the app doesn't carry a dependency it doesn't use.

## Consequences

- Nothing to download, works offline, and the same on the watch later (the core is shared).
- A stick figure is less real than video. It's honest about form, not about effort, and it can't show a curved spine (cat-cow is approximate).
- Getting a pose right is code, so changes need a look at the previews. The physical checks catch most mistakes.
- Clips, when filmed, should be side-on to match, about 4 to 6 seconds, looping, muted, a plain background, under 1 MB each, with the person's face not needed. They are kept in the app, not streamed, so nothing is fetched while training.
