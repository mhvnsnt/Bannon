# Handoff docs — land-everything rounds 2 + 3 (fresh)

Fresh round-2 + round-3 handoff documentation for the land-everything program
(arcade half). **Supersedes the 13 Nov-22 handoff docs + INDEX, which were
never pushed and are stale — do not land those.**

## What lands (34 files, all additions, `docs/handoffs/round2-round3/`)

**6 fresh docs (written 2026-11-24 ~17:00 EST from the full record in
`LANDING-LOG.md` + surveys + lane workdirs + handoff notes):**

- `ROUND-3-INDEX.md` — the main doc: every file/group added in rounds 2+3
  with repo path, PR number, branch, head SHA, merge commit, and what it is
  (129,640 files across 35 PRs, both repos).
- `HELD-ITEMS.md` — held items + why: secrets never landed (`.env` PAT,
  mega-breezus.log key fragment), MPersona + concretedragon HOLD, 418 JPGs
  (DUPE 418/418, S2 proof), renders/F4 HOLD, PPP HOLD, Tekken HOLD, licensed
  Morpheme (Bannon half), corporate-branded arena textures (superseded by the
  rebrand — NEVER land), vpw2-hidden25-renders data loss, 94 GB FitGirl zeros
  (Mars's call), 12,561 post-transfer files.
- `DECISIONS.md` — D1–D8, F1–F5, inventory D1–D5 (incl. the D2/D5 rulings),
  deconfliction rule, Drive destinations, the coverage rule for merges, the
  instruction-gate body fix for western-heart PRs. Includes a numbering
  warning — four D-series collide; each section is labeled by source.
- `DRIVE-STATE.md` — the 5TB Drive state: 2K26-source verified intact (9,319
  objects / 326,721,001,798 B), the 7 pending upload jobs (U1–U7, ~13.83 GiB),
  the SHARED-CLIENT QUOTA BLOCK (two attempts stopped 2026-11-24, quota flaps
  minute-to-minute — do NOT re-attempt on the shared client), the
  dedicated-OAuth-client path (needs Mars's sign-in), resume-kit location.
- `OPEN-QUESTIONS.md` — #166 merge plan (merge-last, awaiting parent go-ahead
  — do NOT act), #544 port question (unanswered), mirror-flip ruling pending
  with Mars, BANNON_XFER_MESH vector-bone flag, stale clip-map flag,
  retargeting the 7,458 clips as the next pass, B2's disclosed defects
  (TELEPORT on 3 clips, 3 traverse solos FLAG, moveId gaps), the
  arcade/Bannon boundary.
- `PR-INVENTORY.md` — every arcade-side PR with state (merged + merge commit,
  or open + handed to sweep), both repos, verified via API at push time.

**5 generated Drive manifests** (`drive-manifests/`, from
`lane-drive-round3/`): U2 gallery-anim, U4 games, U5 arcade-roms, U6 aki-n64
intermediates, U7 urban-reign intermediates. (U1/U3 manifests already live in
the repo via #493/#503.)

**23 Drive-evidence files** (`drive-evidence/`, from
`lane-drive-complete/evidence/`, 6.5 MB): the 2K26-source transfer evidence —
corrected MANIFEST, DRIVE-TRANSFER-STATUS.md, bigfiles.sha256, inventory
TSVs, the 12,561-file post-transfer list, fixed scripts + originals, 10
rclone logs.

## Verification

- Every file verified by blob SHA on origin after pushing (see the
  handoff-docs lane's verify step; counts in the landing log).
- No secrets anywhere in this push: no tokens, no keys, no share URLs with
  key fragments (mega-breezus.log is described by filename + reason only).
  No `.env` / `.git` / credentials. Secret-scanned before pushing.
- Identical copies kept in the coordinator workdir at
  `lane-handoffs-round3/`.

## Merge

**Do NOT merge this PR here — the coordinator merges arcade PRs after
verifying.** This is the last piece before the all-up signal to the sweep;
#166 merge + Drive uploads remain gated (parent go-ahead / Mars decision).
