# Playability evidence — 2026-11-20 (SNAPSHOT, lane still running)

Mars (2026-11-20 ~08:50) played the live build on his phone and found it
UNPLAYABLE: procedural Three.js stuff still shows first, the crowd takes
forever and shows kit characters, the screen flashes black, wrestler models
are invisible at match start and never appear, and the game froze when he
tried to fight.

This is a snapshot of the playability lane's completed evidence as of the
2026-11-20 repo sweep (~15:05 UTC). The lane is STILL RUNNING — the final
repro report and the fix are not done. A follow-up sweep lands those.

## What's here

- `DIAGNOSIS.md` — diagnosis + fix design (working notes; repro was still
  running when written).
- `evidence/repro/` — phone-viewport repro (412x915, Slow 4G, CPU 2x):
  boot/menu/select/fight screenshots + session video
  (`repro_phone_small.webm` — the lane replaced the original 30 MB
  recording with a smaller re-encode during the sweep; confirm the file is
  finished before relying on it).
- `evidence/repro2/` — second repro run: boot screenshot +
  `repro_report.json` (phase: menu — run in progress at snapshot time).
  Its session video was removed by the lane during the sweep.
- `repro/repro_phone.cjs`, `repro_phone2.cjs` — the repro scripts.

## Headline numbers (repro 1)

- Boot to menu: **98.3s** (boot screen claims "about half a minute").
- Tap PLAY/QUICK FIGHT → select screen: **246s** — the page is effectively
  unresponsive for ~4 minutes after the tap. This alone is the "game FROZE"
  experience Mars reported.

## NOT included

- `fix/bannon_kaykit.js` — the in-progress crowd fix; stays in
  `~/workspace/bannon-playability/fix/` until the lane finishes.
- `repro/live/` — a local copy of the live build (BANNON_v150.html +
  vendor three.js) used as the repro harness; the live build is already in
  this repo, so the copy is not duplicated here.
- Final `repro_report.json` for repro 1 — not written yet at snapshot
  time; follow-up sweep.
