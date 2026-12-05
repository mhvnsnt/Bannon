Round-3 images landing, arcade half (survey S2) — 70 files / 15.5 MB, pure additions.

Contents:
- Fight-move proof shots (43) -> `moveset-creator/shots/fight-move/` — creator practice-player evidence (v13/v14 + baseline + animit4022). Flat names per S2's plan.
- Preview-clips VM verification shots (15) -> `moveset-creator/shots/preview-clips/` (subdir layout preserved: shots/, shots-vm/, shots-vm2/, shots-vm3/, shots-vm4/) — the neither-subset for the preview-clips bank (landed #520).
- Features portraits (12) -> `moveset-creator/archive/features/app/portraits/` — third-encode portraits (Misawa/Kobashi/Kawada...), genuinely new (match nothing in the repo).

Coordinator rulings applied (round-3 land-everything):
- F3: the 5 shots-v12/ rows DROPPED (v12 SUPERSEDED per the program HANDOFF) — 48 -> 43 fight-move shots.
- F1: the 10 preview-clips shots already in Bannon DROPPED (byte-identical to `docs/evidence/vm-sweep-2026-11-22-round2/preview-clips-harness/shots/`, re-verified 10/10 by blob SHA against the fresh base head) — no second copy.
- F2: the 9 urban-reign/shots DROPPED here — they land with PC-3 in western-heart (a later lane), one place only.

Dest-collision fix (found by this lane, not in S2's manifest): S2's flat layout collides for 11 v14 run1/run3 pairs — same basename, DIFFERENT bytes (distinct captures from two runs, both S2-LAND). The run3 copies land as `v14-run3-<name>.png` so no evidence is lost; the run1 copies keep the plain names.

Source: round-3 survey S2 manifest + plan (`survey/round3/images/`). All dests verified absent on the base head at push time.
