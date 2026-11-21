# 2K move IK data (`assets/moves/ik/2k/`)

Per-move IK / positioning / reaction data for the 175-move Bannon DataTable,
derived from real WWE 2K19 motion clips (YANM keyframe decode). K2 lane,
2026-11-19. Branch `muse/k2-2k-move-study`.

## Coverage (against the 175-move DataTable)

- **FULL 3** — solo taunts (attacker IK complete; positioning/reaction N/A, no receiver exists).
- **PARTIAL 138** — attacker + receiver IK and receiver reaction present; attacker↔receiver
  relative **positioning unavailable** (J_Hips Part B root motion is undecoded; see below).
- **GAP 34** — no defensible 2K19 mapping. No clip data was invented; each gap file records
  the specific reason, the nearest 2K19 motions, and a review candidate where one exists.

Full report (counts, explicit lists, selection rules, findings): lane report
`K2_2K_IK.md` in the verify-and-complete workspace (`lanes/moves-k2/`).

## File schema (`<move_id>.json`)

- `move_id`, `display_name`, `base_name` — pulled moves KEEP their original 2K19 names;
  the display name gets a "(2K19)" parenthetical where the same base name also exists in
  another source's move set (VPW2 / No Mercy). Several DT moves share one 2K19 motion and
  therefore share its display name — see `shared_motion_with`; that is intentional.
- `source` — `2k19` or null (gap).
- `datatable_ref` — DisplayName / MoveClass / PositionGroup / FromPosition / EngineKey / Description.
- `coverage`, `gap_reason`, `flags` — flags include `ambiguous_primary` (tied on every
  measured dimension), `variant_override`, `low_confidence`, `root_frame_ambiguous_attacker/receiver`,
  `shared_source_motion`, and match-specific flags (flavor_name, lift_phase_differs, pin_unconfirmed, ...).
- `source_game_clips` — motion key/name/ID, variant, attacker + receiver yanm file / path /
  yma / seq / take / frames / duration / param dir, pair summary (shared event frames, facing),
  and alternate candidate motions.
- `bannon_clip` — the Bannon-side clip reference for side-by-side review: `wired` (a
  `library_move` entry in the sibling's `moveset_sources.json`), `mapped` (a `move_clip_map.json`
  entry only — treat as a hint, M2 judged the map weak), or `none` (no Bannon clip wired yet).
- `ik` — lean 22-bone FK over the YANM Part A rotation tracks (W4-validated math, 60 fps
  assumed): joint-angle series stats, spine inclination, head/foot height above hips, reach,
  sampled keyframes (0/25/50/75/100% + fall-onset + max-inclination frames). Positions in cm,
  file coordinates (up = −Y, ground Y=0).
- `positioning` — status `unavailable` for paired moves (see blocker), `n/a` for solo taunts.
  Carries what exists: facing yaw per performer and their difference, the shared param event
  frames (candidate sync/impact frames, semantics unverified), and the raw event tables.
- `reaction` — receiver sell/fall metrics (fall onset at inclination >45°, max inclination +
  frame, end state, sell duration). Rotation-based: no descent or bounce is measurable
  without root motion.
- `mapping` — how the 2K19 motion was chosen: method (direct_name / nm_chain / session_label /
  engine_key / flavor_rename / ...), engine key, NM chain name where applicable, take-match
  flag, ambiguity + tied candidates, variant override + reason, note, full candidate list.

## Known limitations (stated in every file)

- **No root motion:** figures animate in place; hips height is constant; falls are measured by
  spine inclination + head height relative to the hips, not by descent. Decoding J_Hips Part B
  is the single unlock that would move all 138 PARTIAL moves to FULL.
- **Knee angles read ~176° constant** (knee blocks undecoded).
- **Lying prone/supine is not decided** (knee test dead in v1; toe test confounded by sell-rolls).
- **Root-frame flip:** some clips store J_Hips Part A in a frame rotated 180° about the pitch
  axis. The extractor applies a start-state veto + start/end scoring rule (139 of 279 clips
  flipped); 77 clips across 68 moves are flagged `root_frame_ambiguous` and need visual
  confirmation.
- **2K22 contributes 0 moves:** the bf00 `.anims` files are undecoded MINA6 containers and the
  `.jsfb` tables are binary — a new reverse-engineering job, not YANM.

## What needs Mars's side-by-side confirmation

36 ambiguous primaries (tied candidates listed in each file), 10 low-confidence matches,
77 root-frame-ambiguous clips, and the flagged judgment calls (release-vs-bridge german,
pin-unconfirmed spin-out powerbomb, name/key conflict on moonsault_verdict). The files flag
them; they are not resolved by fiat.
