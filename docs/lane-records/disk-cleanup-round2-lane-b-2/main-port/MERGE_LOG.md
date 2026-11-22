# p-engine merge log — PR #287

**PR:** https://github.com/mhvnsnt/Bannon/pull/287 (open, mergeable, vs `muse/web-upgrade`)
**Branch:** `muse/port-238-engine` @ `cfb15dba233ba435e3e4ac28ac7352702a123d4f`
**Tree:** `4d3f148e1aca11abe36efb0b8ee11bb3e88dd96d` (242 root entries — full, not sparse)
**Merge inputs:** base `d47ebc26`, main `a27baf73`, web-upgrade `1d016530`
(merged twice: first vs `2765971d`, then re-merged after the head moved to
`1d016530` — the intermediate engine delta was 9 small hunks, none overlapping
main's. The `2765971d` merge is in `scratch/resolved.html`; the landed merge
is `scratch/resolved2.html` / `resolved2.src.html`.)

## Blobs (verified on origin by SHA)
- `BANNON_v150.html` — `d6f5cc29bb2b466c4825fbec414bb8f0fd425508` (5,594,386 B, 83,766 lines)
- `BANNON_v150.src.html` — `f83d31cb88177c2ad6cdb3dba53b9f6853d06de9` (5,583,201 B, 83,509 lines)
- PR diff vs web-upgrade head: +118/−18 in each file (exactly main's net contribution).

## Hunks
- base→main: 15 hunks/file (30 total). base→web (`1d016530`): 32 html + 31 src (63 total).
- **91 auto-merged, 2 hand-resolved** (1 per file, same logical conflict).

## Hand-resolved hunks (log)
### H1 — `BANNON_v150.html`, tail append before `</html>` (merged lines 81423–84248)
### H2 — `BANNON_v150.src.html`, same tail append (merged lines 81166–83991)
- Base had NOTHING at the anchor (empty diff3 base section) — both sides appended.
- Main's side: 479 lines, the 2K ROPES brick only.
- Web's side: 2,343 lines, 5 bricks: 2K ROPES, 2K26 SDB STRINGS, 2K26 CAW PARTS,
  2K26 CLIPS, 2K26 ISLAND CONTENT.
- Verified: main's 479 lines are BYTE-IDENTICAL to the first 479 lines of web's
  side (both files). Resolution: took the WEB side whole. Zero content lost
  from either side. Each brick present exactly once in both merged files.

## Verification (all local, zero extra API calls beyond landing)
- Multiset check both directions, both files: every main-added and web-added
  line present; 0 unexplained additions, 0 unexplained deletions.
- Line-count identities exact: html 81046+579+2620−479=83766; src 80993+579+2416−479=83509.
- All 5 playtest markers present once each in both files: FIX YOUR TIMESTEP,
  Default quality follows the DEVICE, KEEP THE HARD-CAMERA SIDE CLEAR,
  refusedRunningCaptureOnStandingStrike, MENU-ONLY CREATION BUTTONS.
- JS syntax: 256/256 script blocks parse per file (vm.Script); the 1 flagged
  block is a pre-existing `document.write('<script…')` extraction artifact,
  byte-identical in base/main/web — untouched by the merge.
- Secret scan: gitleaks NOT installed; pattern grep (ghp_, github_pat_, AKIA,
  xox*, private keys, sk-, AIza) = 0 matches; new-lines-only credential
  assignment grep = 0 matches.
- Note: #245's "twist 23→1" has NO delta in the engine files (twist count 113
  in base/main/web/merged alike) — it lives in another file / another lane.

## Build check (honest result: FAILS, pre-existing, not introduced here)
- `node scripts/build_web.cjs --check` on the merged pair: FAIL (exit 1).
- Same check on web-upgrade head `1d016530`: FAIL with BYTE-IDENTICAL drift
  hunks (2): (1) line 8266, 1-char TITAN trailing-space diff (dist-only edit
  from the Titan split); (2) 1 blank line (65896 head / 65938 merged — shift
  of exactly +42 = main's net insertions before that point).
- Main head passes --check (BUILD UP TO DATE, 1 module). Modules used for the
  check were fetched from web-upgrade `2765971d` (manifest: editor.js +
  canon_model_alias.js); the drift comparison used the SAME modules for head
  and merged, so the "identical drift" conclusion holds regardless.
- The merge was NOT used to fix the drift — out of scope; reconcile owns it.

## Dropped / blocked
- Nothing dropped. Nothing blocked. No force-push, no rebase.
- Rate limit at landing: 136/5000 when the head-move was detected; reset
  01:20 UTC restored the budget; 3948/5000 remaining at final verification.
  Total API calls this lane (resume): ~20.
