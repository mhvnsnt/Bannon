# Decrypted-program wiring (2026-11-21)

**Branch:** `muse/decrypted-wiring` vs `muse/web-upgrade` · **Lane:** bannon-decrypted-wiring
**Status:** wiring PR — bricks + generated runtime JSONs + TS join module + harness.
No data files from other PRs are copied here.

The decrypted program (2026-11-21) decoded four bodies of 2K26 data into the
repo as open PRs. This PR wires ALL of them into the game — every one loadable,
looked up, and joined at runtime — without duplicating their data files.

## What is wired where

| Source PR | Data | Wiring in this PR | Runtime API |
|---|---|---|---|
| #227 SDB (714,104 strings) | `assets/data/wwe2k26-sdb/*.strings.json` | `BANNON_SDB2K26` brick | `BANNON_SDB2K26.get/getOrion/phrase/selfTest` |
| #197 MyGM stars (StarPhrases) | `assets/modes/wwe2k26-mygm-stars.json` | read by the SDB brick (embedded 63-row fallback) | `BANNON_SDB2K26.phrase(charId)` |
| #224 jtables (14,440 parts) | `src/data/caw2k26-parts.ts` | `BANNON_CAW2K26_PARTS` brick + `assets/creation/wwe2k26-caw-parts.json` (generated) + `src/data/caw2k26-parts-wiring.ts` | `BANNON_CAW2K26_PARTS.partsByCategory/partByHash/search` |
| #210 CAW (54 categories) | `src/data/caw2k26.ts`, `assets/creation/wwe2k26-caw-catalog.json` | parts brick reads the catalog for placement; attaches as `BANNON_2K26_CREATION.parts` | — |
| #231 AnimIT clips (97 landed) | `assets/moves/2k26/clips-animit/*.json` + linkage | `BANNON_CLIPS2K26` brick + `assets/moves/2k26/clip-joint-hashes.json` (generated) | `BANNON_CLIPS2K26.moveClips/loadClipAnim` |
| #226 Island content (408 files) | `assets/data/godwithin/island.json` + `island/*.json` | `BANNON_ISLAND_CONTENT` brick | `BANNON_ISLAND_CONTENT.quest/character/dialogue/applyPatches` |
| #196 Island brick | `tools/godwithin-island/BANNON_GODWITHIN_ISLAND.js` | patched live by the content brick (101A faction, DCS metadata, NPCs) | `BANNON_ISLAND_CONTENT.applyPatches()` |

## Design rules (all four bricks)

- **Lazy, never at boot.** ENG.strings.json is 8.5 MB, the move linkage 3.5 MB.
  Nothing loads until `ensure()` is called. Getters return null/[] until loaded.
- **Missing data is a clean false, never a throw.** Every brick works (degraded)
  when its data PRs haven't merged yet — verified by the harness's all-404 run.
- **Feature-detect peers.** The parts brick attaches to the #210 creation brick
  only if present; the island brick patches #196's tables only if present; the
  island dialogue call delegates to the SDB brick only if present.
- **No on-screen UI.** These bricks add no panels, no text, no announce calls —
  the Presentation Standard is untouched. (The island brick's `panel()` belongs
  to PR #196, not this PR.)
- **Kill switches:** `window.BANNON_SDB2K26_ENABLED=false`,
  `window.BANNON_CAW2K26_PARTS_ENABLED=false`,
  `window.BANNON_CLIPS2K26_ENABLED=false`,
  `window.BANNON_ISLAND_CONTENT_ENABLED=false`.

## Verified joins (measured by the harness, not asserted)

- **SDB:** ENG 112,310 strings; 4 known move-name IDs resolve (Spear 1347023978,
  Suplex 315326906, Sharpshooter 978258772, Sweet Chin Music 3973874651);
  StarPhrases 63/63 resolve (Rock/Becky/Hogan phrases verbatim); Orion 6,679
  strings with real dialogue lines. The embedded fallback table resolves 63/63
  too (verified with the #197 file withheld). 15 charIds have multiple phrases
  (232 has six).
- **Parts:** 14,440 parts, 54 categories, per-category counts match #224's
  counts file 54/54. partByHash round-trips. The names file (not landed yet)
  404s cleanly; registerNames() overrides display.
- **Clips:** manifest 97 clips / 26 motions / 71,106,320 bytes; joint hashes
  name 175 joints; 3 sampled clips validate (96–99% tracks named, exactly 1
  unnamed prop/IK track each); moveClips(24) shows landed clips; motion 23
  (Ground Reversal) is correctly a SYSTEM motion (nonmove file, not the CAM
  linkage).
- **Island:** 16 stories, 40 named characters (32 via Play_ slots + 7 referees
  via catalog + the player), 5,199 DCS nodes, 3,021 play lines. Patches onto a
  stub #196 brick: 101A faction anarchy→tradition with evidence, DCS metadata
  on both stub quests, NPCs +37 (one duplicate name, Dolores Hex, deduped);
  second run applies 0 (idempotent). Dialogue resolves through the SDB brick.

Harness: `node tools/decrypted-wiring/harness.cjs` — **84/84 PASS** (2026-11-21).
It runs the bricks in a Node vm sandbox against an overlay of the dependency
PRs' files (see the harness header for the layout). The overlay is workdir
state, not committed.

## Generated files (this PR's only data)

- `assets/creation/wwe2k26-caw-parts.json` (14,440 parts) — the engine cannot
  fetch TypeScript, so the #224 TS catalog gets a runtime JSON form. Built by
  `tools/decrypted-wiring/build_parts_json.py` from #224's TS + #210's
  category table, applying #224's own itemId/display scheme byte-for-byte.
  Rebuildable; the script fails loudly if counts diverge.
- `assets/moves/2k26/clip-joint-hashes.json` (175 FNV-1a-64 → joint name) —
  built by `tools/decrypted-wiring/build_joint_hashes.py` from PR #217's
  universal-rig bone table. AnimIT tracks carry only hashes; this is the
  lookup. Verified: FNV-1a-64 over these names resolves 25/26 tracks on
  motion 24 (the miss is the known prop/IK track).

## Explicit seams (NOT this PR — do not mistake them for done work)

- **Clip retarget is pending.** `BANNON_CLIPS2K26.toBannonClip()` returns
  `{ok:false, reason:'retarget-pending'}`. Decoded clips are in 2K26 skeleton
  space (166 joints); playing one in Bannon needs FK + rotation-frame retarget
  (animation pipeline's job). The brick never touches `loadClipFor` or
  `STUDIO.clips`, so an unretargeted clip can never reach a match by accident.
  The 166-vs-175 joint discrepancy (AnimIT skeleton vs universal rig) is
  unresolved — the 9 extra names in the hash map simply never match a track.
- **Part names are pending.** The name-pass lane (bannon-sdb-namepass) joins
  real names onto parts via the f13 hash. This PR defines the interface it
  lands into: `Caw2k26PartNameMap` (`{f13hash: name}`) in
  `src/data/caw2k26-parts-wiring.ts`, `registerNames()` on the brick, and the
  best-effort fetch of `assets/creation/wwe2k26-caw-part-names.json`. Until
  then, display is #224's fallback ("<Label> #<partId|recN>"). itemIds are
  stable and do not change when names land.
- **Island dialogue words are pending their join.** The DCS graphs name
  speakers/audio events but no dialogue text; the words live in ENG_Orion.sdb.
  `BANNON_ISLAND_CONTENT.dialogue(id)` resolves an ID through the SDB brick
  once the DCS-node → Orion-string-ID join exists (name-pass follow-up #1).
  No dialogue text is invented anywhere in this PR.
- **Numbered move names are NOT in the SDB** ("Spear 16" etc. — base names
  only). The movesets lane owns that join; `move_id` does not map to SDB ids.

## Merge order + conflicts

This PR depends on (but does not include): #227, #224, #231, #226 for data;
#210 and #196 for peer bricks; #197 for the StarPhrases file (fallback
embedded, so #197 is optional). Merge order among the data PRs does not
matter to this PR — each brick feature-detects its files. Known conflicts
to resolve at merge time (not this PR's): #196 and #226 both add
`assets/data/godwithin/island.json` — take #226's version (decoded superset);
#210 and #224 both add `tools/caw2k26/decode_jtables.py` — keep both sides'
  work (different decoders). This PR touches no file any dependency PR touches
  except the two engine HTMLs (brick appends, before `</html>`).

## 99 vs 97 (clip count, resolved)

`assets/moves/2k26/clips-animit/` holds 99 files on PR #231's branch, but 2
are metadata (`clips-manifest.json`, `decode-report.json`). Landed clips: 97
(52 first batch + 45 bf03), matching PR #231's doc. The brick reads the
manifest, so it counts clips, not files.

## Files in this PR

- `tools/bricks-2k26/BANNON_SDB2K26.html` — SDB lookup brick
- `tools/bricks-2k26/BANNON_CAW2K26_PARTS.html` — CAW parts brick
- `tools/bricks-2k26/BANNON_CLIPS2K26.html` — clips lookup brick
- `tools/bricks-2k26/BANNON_ISLAND_CONTENT.html` — Island content brick
- `assets/creation/wwe2k26-caw-parts.json` — generated runtime parts catalog
- `assets/moves/2k26/clip-joint-hashes.json` — generated joint-hash map
- `src/data/caw2k26-parts-wiring.ts` — TS join module (React layer)
- `tools/decrypted-wiring/build_parts_json.py` — parts JSON generator
- `tools/decrypted-wiring/build_joint_hashes.py` — joint-hash generator
- `tools/decrypted-wiring/append_bricks_decrypted.py` — engine append script
- `tools/decrypted-wiring/harness.cjs` — 84-check vm harness
- `docs/DECRYPTED-WIRING.md` — this doc
- `BANNON_v150.src.html` + `BANNON_v150.html` — 4 bricks appended (identical bytes)
