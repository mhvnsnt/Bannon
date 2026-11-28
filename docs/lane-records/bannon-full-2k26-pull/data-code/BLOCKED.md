# BLOCKED.md — lane (f) DATA + CODE (full 2K26 pull)

Updated 2026-11-22 ~12:10 EST. Items this lane could not close, with the
exact blocker and who owns the unblock.

## 1. Tier 4 CAKs — the big blocker (affects every table)

bf51 is genuinely corrupt in the FitGirl repack (md5-verified as authored);
bf52/60/61/80 sit behind it in fg-01; bf56/57/100 are clean but unextracted
(disk-gated). Consequence: only 170/796 base `.mcd`s resolve, 0/159 belt
model hashes resolve, 0 logo textures resolve, most `.bk2` paths unresolved.
The DODI 2K26 download (clean bf51) is queued behind the +200 GB Oracle
expansion, which needs the Oracle console. UPDATE 2026-11-22 ~07:04: the
account lock LIFTED on its own (temporary, ~1.5h — Mars was right, no
password reset needed); saved login accepted. Push still not landing.
UPDATE ~07:32: the sign-in retry FAILED on a browser-control failure
(login agent couldn't type, no push was sent, account NOT locked further).
Next step: Mars takes over the live browser himself to sign in + type the
code, then hands back for the resize + 8443 rule. **Owner: main chat / Mars.**

## 2. Params section semantics unlabeled

GameplayGroup (74 sections) and MotionParameterGroup (11 sections) are
landed as structural probes with exact values, but no schema ships with the
game, so section→system labels are unknown. Needs experimental mapping
(change a value, observe the game). **Owner: working-game program.**

## 3. CharProfile field semantics unlabeled

Same cause as (2): 922 profiles landed with exact values; attribute/AI
field labels need cross-referencing with gameplay. **Owner: working-game
program.**

## 4. PropsSet full decode (73 files)

Records are struct-heavy; the table walker misreads fields. Needs a
struct-aware parser. 2 structural samples decoded here; the program is
lane (e)'s. **Owner: lane (e) arena-files.**

## 5. ArenaDefinition files: 166/198 unextracted

Only the 32-file bf03 subset is in hand. The rest live in bf01 (41,298
files) and need extraction. **Owner: lane (e) arena-files.**

## 6. Costume UID derivation unidentified

CharacterMapping.f1 (costume UID, u32) joins CostumesTable at 99.6% but
its derivation is unknown — NOT FNV-1a 32 / CRC32 of any catalogued path,
NOT low/high 32 bits of f3/f5/f7. Blocks generating new costume UIDs from
paths. **Owner: unassigned (needs a hash-enthusiast pass).**

## 7. CharacterMapping f3/f4/f12 hashes unresolved

0/796 resolve — almost certainly Tier 4 CAK assets (face/skin texture
sets). Unblocks with (1).

## 8. 15th CAK number unidentified publicly

SteamDB proves the 15th CAK arrived Mar–May 2026 (Patch 1.10) — see
docs/2K26-CAK-CATALOG.md — but no public source names its number. Do NOT
guess. Resolves when someone with the current depot (or Aurora CAK Foundry
with a full install) lists the CAK filenames.

## 9. CAW 404 — live-deploy verification still pending

The branch file EXISTS (`assets/creation/wwe2k26-caw-part-names.json`,
landed by PR #258, merge e8e42a7a) and the engine references are correct —
no branch change was needed. The coordinator's 404 claim was stale (checked
the deployed site, which serves an older build). Remaining: a browser run
against a FRESH deploy from current head to confirm no 404 in the live
console. **Owner: parent coordinator (needs a browser agent + fresh deploy).**

## 10. PostProcess files (116) not yet decoded

Extracted from the bf03 subset but not decoded — lighting parameters for
the arena program. **Owner: lane (e) / arena program.**

## Resolved this lane (not blocked)

- CAK catalog located + verified exact (52,119 files / 60,706,841,120 B).
- 15th CAK timing resolved (Patch 1.10, May 2026 — Oct 28 hypothesis refuted).
- SDB fully decoded (PR #257) — verified, not redone.
- CAW part-names 404 — branch-fixed already (PR #258).
- Ring assembly — merged PR #312, not redone.
