# Handoff: owner-requested source integration

This is a handoff for an owner-assigned agent or person.

The owner (mhvnsnt) has repeatedly asked for the items below. He says he has permission from the people involved, and he says they need to be done. BannonBot is not doing them itself, so they need an owner-assigned agent or person.

## Items

- **Wire WWE 2K26 / 2K source and systems into Bannon.** This includes gameplay, controls and timing, character creation and body templates (some are already in [mhvnsnt/western-heart](https://github.com/mhvnsnt/western-heart)), camera logic and angles, entrances, lighting and environment, and other new 2K26 features.
- **Wire in the newer Wrestling Empire / MDickie world and files.**
- **Pull in files from Neckbreaker: Visceral Pro Wrestling and Ultra Violence Pro Wrestling if obtained.**

## Current state for whoever picks this up

- The target engine is UE5 + Lyra, mobile-first (owner decision, Nov 19, 2026).
- The Three.js web build `BANNON_v150.html` is legacy.
- Open PRs: [#95](https://github.com/mhvnsnt/Bannon/pull/95) (zone height fix) and [#96](https://github.com/mhvnsnt/Bannon/pull/96) (entrance sequence). Neither is merged.
- The struggle/botch lifts PR is in progress.
- The Unreal migration plan is in progress.

### Local copies of related files on the shared box

As of 2026-11-19 (America/New_York):

- `/workspace/wwe2k19` — present on the box.
- `/workspace/wt-sweep2` (teardown dirs `wwe-2k`, `wwe2k19`, `wwe2k20`, `wwe2k22`, `wwe-wrestlemania-xix`, `wwf-no-mercy`) — not present on the box at this writing. These were the last known paths; confirm before assuming the trees are gone.
- `/workspace/gre-fp` — present. The firepro and wrestling-empire teardowns are at `/workspace/gre-fp/teardown/firepro` and `/workspace/gre-fp/teardown/wrestling-empire`.
