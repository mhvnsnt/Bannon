2K26 mechanics-data spec (arcade fight/move program, Lane D) — SPEC DOC, not engine code: what the decoded WWE 2K26 files say about combat mechanics.

Contents (841 lines, ~8,300 words): §1 source inventory (17 sources, measured counts), §2 what Bannon already had (cited, not duplicated), §3 grapple positions (full 358-slot situation map), §4 timing windows (60 fps; durations by role; contact/release phases), §5 move sequencing (combo linkers, reversals, phase/outcome vocabulary), §6 weight/damage audit (headline: no damage, weight, momentum, or stamina values exist in any decoded file), §7 gaps G1–G20, §8 discrepancies D1–D8, §9 evidence index (API branch + blob SHA per source). Every claim labeled FILE / INFERENCE / BANNON-ALREADY.

Destination `docs/2k26-mechanics/` is the NEW home, Bannon-confirmed 2026-11-23 ~19:43. Pure addition. Bannon's Phase 2 wiring lane implements from this spec once it lands.

Notes from the lane: `moveset-library-2k/SPEC.md` is unrecoverable from the repo (absent locally, branch doesn't exist, path 404s on main/web-upgrade/wrestling-arcade); its slot table survives in `fill_movesets.py` and is quoted in the spec. If any lane holds a copy of SPEC.md, it should land under `docs/2k26-mechanics/` with this spec.

Source handoff: `handoffs/HANDOFF-fight-move-spec-2026-11-23.md`. Full detail: `~/workspace/arcade-fight-move-2k26/lane-mechanics/HANDOFF.md`.
