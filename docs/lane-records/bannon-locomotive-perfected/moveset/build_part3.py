#!/usr/bin/env python3
"""Generate SOURCES.md — per-move provenance for the LOCOMOTIVE moveset."""
import json, os, sys
sys.path.insert(0, os.path.expanduser("~/workspace/bannon-locomotive-perfected/moveset"))
import build_part1 as P  # noqa: E402

WD = P.WD
NM, BY2K, link, TWO_K = P.NM, P.BY2K, P.link, P.TWO_K
CURATED, FILL = P.CURATED, P.FILL
entry = json.load(open(f"{WD}/locomotive_moveset.json"))
schema = json.load(open(f"{WD}/moveset_schema.json"))
schema_slots = {}
for c in schema["cats"]:
    for g in c["groups"]:
        for s in g["slots"]:
            schema_slots[s["id"]] = s

def src_short(name):
    if name in NM:
        r = NM[name]
        return f"NM 0x{r['anim_file_id']} (anim {r['anim_id']})"
    r = BY2K[name]
    return f"2K26 #{r['source']['move_id']} ({r['library_id']})"

def clip_short(name):
    return P.clip_of(name)

L = []
A = L.append

A("# LOCOMOTIVE moveset — sources\n")
A("")
A("**Character:** LOCOMOTIVE — Matt Bloom, Albert 1999 (default). "
  "Hand-built real moveset for the Locomotive-perfected lane; the rig work runs in parallel.\n")
A("**Companion file:** `locomotive_moveset.json` — the LOCOMOTIVE entry in "
  "`roster_movesets.json` format (fill slots + the 109 curated view + unfilled lists + "
  "move-clip-map additions). Merge it per the `_note` in that file.\n")
A("")
A("## Key facts\n")
A("")
A("- **Primary source: WWF No Mercy (N64, 2000), ROM moveset file `0x246`** "
  "(Albert) — 98 distinct moves, 119 slots, every move `clip_status: linked` to the "
  "western-heart NPY animation bank (5,787 clips). **All 98 are used in this set; none unused.**")
A("- **Cross-check: WWF WrestleMania 2000 (N64, 1999)** — 93 moves; 42 shared with No Mercy "
  "(normalized names), 51 WM2000-only. Every WM2000 move is `clip_status: gap` (no WM2000 NPY "
  "bank exists yet), so WM2000 is cross-check only — no WM2000 move is used as a clip. "
  "No Mercy wins every conflict (later game, fuller set).")
A("- **2K26 pooled library: 4 moves only, all gap-fillers.** Matt Bloom is NOT in WWE 2K26 "
  "stock — no 2K26-native moveset exists for him (confirmed: zero Bloom/Albert/Locomotive/"
  "A-Train/Tensai mentions in PR #278's `moveset_2k26_index.json`, 33 characters / 51 charIds). "
  "The 4 are: Sit-Out Powerbomb 1 (the Baldo Bomb, his real-life finisher — no Baldo Bomb "
  "exists in the 2K26 library and no powerbomb exists in either AKI set) + 3 leverage pins "
  "(School Boy 1, School Boy 3, 2K26 Small Package Hold — AKI has no pin moves at all).")
A("- **No invented moves, no placeholder names, no procedural fillers.** Every move traces to "
  "a No Mercy anim file id or a 2K26 library move id. Moves keep their original names, "
  "including the prefixed pooled forms (`No Mercy …`, `2K26 Small Package Hold`) and the one "
  "unnamed move kept as decoded (`No Mercy Unnamed Move 0x3C5E`, Enzigiri Kick Reversal).")
A("- **Slots are never renumbered.** The 109-slot curated view sits on the 439-slot fill "
  "model exactly as defined in `src/data/moveset2k.ts` (MOVESET_SLOTS) and `moveset_schema.json`.")
A("")
A("## PR #278 alignment (verified via the GitHub API, 2026-11-21)\n")
A("")
A("- PR [mhvnsnt/Bannon#278](https://github.com/mhvnsnt/Bannon/pull/278) "
  "(`muse/movesets-2k26-first` @ `e99d71ec`, base `muse/web-upgrade`) — branch name and head "
  "SHA confirmed through the API before fetching; both files fetched at that ref.")
A("- `moveset_2k26_index.json` (33 characters, 51 charIds): **Matt Bloom has no 2K26 charId** — "
  "no mention of Bloom / Albert / Locomotive / A-Train / Tensai anywhere in the file.")
A("- `moveset_priority.json` (294 characters): **LOCOMOTIVE is absent** — no entry under any key. "
  "The file's own rule still classifies him: he is a WWE person with no 2K26 moveset in hand, "
  "which is the file's `wwe_2k_legacy` class — precedent: `wildebeest`, `mokk_gnarly`, "
  "`sam_kennedy`, each `order: [\"no_mercy\", …]` with the note *\"WWE person with no 2K26 "
  "moveset in hand — needs older-2K (2K25/2K24/2K23) moveset data; own-game moves stay first "
  "until it lands\"* and `\"needs_2k_moveset\": true`. Recommended entry for LOCOMOTIVE: "
  "`class: wwe_2k_legacy`, `order: [\"no_mercy\", \"wm2k\", \"2k26\", \"procedural\"]`, "
  "`primary: no_mercy`, `needs_2k_moveset: true`. Flag to the priority lane to add him — "
  "this lane does not edit that file.")
A("- **Mars's 2026-11-21 ~17:27 refinement, applied:** characters from other games keep their "
  "movesets fully from their own games; WWE/2K people get WWE 2K movesets (2K26 first). Bloom "
  "is a WWE person — and his No Mercy / WrestleMania 2000 sets ARE WWE games (WWF, 1999–2000), "
  "so the AKI-primary structure is consistent with the refinement, not in tension with it: his "
  "own-game moves are WWE moves, they lead the set, and the 2K26 pooled equivalents sit where "
  "his own games have a genuine gap (finisher powerbomb, pins) or as switchable alternatives. "
  "Hand-tooled/procedural moves are nowhere in this set (none used).")
A("")
A("## Counts\n")
A("")
A("| | Filled | Total |")
A("|---|---|---|")
A("| Curated 109 view | **65** | 109 |")
A("| Fill slots | **109** | 439 (421 move slots + 18 AI sliders) |")
A("| Fill assignments | **209** | — |")
A("| Distinct moves | **102** | 98 No Mercy + 4 2K26 |")
A("| No Mercy moves used | **98 / 98** | 0 unused |")
A("")
A("For scale: the 2K26 build's median curated-109 fill across real 2K26 wrestlers is 75 "
  "(max 84, ceiling 91 — 18 curated slots have no 2K26 range at all). A 1999 AKI set has no "
  "carry system, no pins, no springboards and no match-type moves, so 65 is the honest "
  "ceiling for Albert's real data; every unfilled slot is named with its reason below.")
A("")
A("## Clip status — read this before merging\n")
A("")
A("Fill values in `locomotive_moveset.json` are **source-bank clip identifiers**, not Bannon "
  "runtime clips yet. This is deliberate: inventing `AKI_*` names for clips that do not exist "
  "would recreate the phantom references the 2026-11-20 repair cleaned out (3,754 of them).")
A("")
A("- **No Mercy (98 moves): `NOMERCY_ANIM_<fid>`** — the clip exists as a decoded NPY in the "
  "western-heart bank (`teardown/wwf-no-mercy/animations/clips/anim_<fid>.npy`). Convert with "
  "`tools/aki/aki_to_bannon.py` to play in-engine. **0/98 are converted to Bannon `AKI_*` "
  "clips yet** — verified by scanning all 1,414 banked clips' `_aki.file_id` values (only 46 "
  "AKI clips are banked at all, covering other wrestlers' signatures). None of Albert's 98 "
  "moves is among the 16 `move_clip_map_additions.json` playable-now entries.")
A("- **2K26 (4 moves): `2k26_<library_id>`** — the clip FILE is proven to exist in the CAK "
  "catalogs (`move-clip-linkage.json`, status `file-known`; the motion-ID join rule is verified "
  "on 4,543 records), but the file has not been extracted yet (Oracle VM disk). Only 194 of "
  "8,167 2K26 moves are `verified` with clip records in hand, and none of the 4 used here is "
  "among them — the verified set is almost all unnamed/system moves. Extraction + AnimIT "
  "conversion is the 2K26 clip lane's work.")
A("- **Receiver halves: none recorded.** 0/98 No Mercy moves carry a `recv_anim_file_id` in "
  "`source_clip_map.json` or a `recv` in `move_library.json`. The NPY bank may still hold the "
  "P2 halves (620 P1/P2 pairs were merged library-wide); pairing them is conversion-lane work.")
A("- **Do NOT run the clip audit expecting these values to resolve** until conversion lands. "
  "The `_move_clip_map` section in the JSON carries the display-name → clip entries for "
  "`assets/moves/move_clip_map.json` wiring once the clips exist.")
A("")
A("## Curated 109 — provenance\n")
A("")
A("One move per slot (first-fit curated view, same rule as the 2K26 build). "
  "Directional strike slots (up/down/left/right) are an editorial distribution of Albert's "
  "real strikes — AKI has no directional variants; the moves are his, the directions are "
  "assignment, not source data. Same for the face-up/face-down split of his standing ground "
  "attacks (AKI ground strikes do not distinguish orientation).")
A("")
A("| Slot | Move | Source | Clip | Clip status |")
A("|---|---|---|---|---|")
for slot in sorted(CURATED):
    name = CURATED[slot]
    if name is None:
        A(f"| {slot} | — | — | — | UNFILLED (see below) |")
    else:
        p = entry["_curated109"][slot]
        st = "linked (NPY)" if p["source"] == "no_mercy" else "2K26 file-known"
        A(f"| {slot} | {name} | {src_short(name)} | {p['clip']} | {st} |")
A("")
A("## Fill (439) — provenance\n")
A("")
A("Lists are the moves available in that situation (cap 0 = unlimited per the schema). "
  "Single-move slots serialize as a plain string, multi-move as a list — the fill's own convention.")
A("")
A("| Slot | Label | Moves (source) | Clip values |")
A("|---|---|---|---|")
for slot in sorted(FILL):
    label = schema_slots[slot]["label"]
    moves = " · ".join(f"{n} [{src_short(n)}]" for n in FILL[slot])
    clips = ", ".join(clip_short(n) for n in FILL[slot])
    A(f"| {slot} | {label} | {moves} | {clips} |")
A("")
A("## Unfilled curated slots (44 of 109)\n")
A("")
for slot in sorted(P.UNFILLED_109_REASONS):
    A(f"- **{slot}** — {P.UNFILLED_109_REASONS[slot]}")
A("")
A("## Unfilled fill slots (330 of 439)\n")
A("")
A("Grouped by category. The 18 `AI_*` slots are tendency sliders, not moves — no roster entry "
  "fills them. The 7 `CAF_*` slots are Create-A-Finisher parts, not source moves.")
A("")
from collections import defaultdict
groups = defaultdict(list)
for slot, info in sorted(entry["_unfilled439"].items()):
    groups[info["category"]].append((slot, info["label"], info["reason"]))
for cat in sorted(groups):
    A(f"### {cat} ({len(groups[cat])})\n")
    for slot, label, reason in groups[cat]:
        A(f"- **{slot}** ({label}) — {reason}")
    A("")
A("## WM2000 cross-check\n")
A("")
A("Normalized-name comparison (prefixes `WM2000 `/`No Mercy ` and trailing numbers stripped): "
  "42 WM2000 moves shared with No Mercy, 51 WM2000-only. All 93 WM2000 moves are `clip_status: "
  "gap` (no WM2000 NPY bank), so none is used. Notable WM2000-only moves that No Mercy lacks "
  "(kept as data, not used — no clip): Double Powerbomb (Irish Whip), Mountain Bomb, Fireman "
  "Carry to Pancake, Canadian Crossface Headlock, Indian Deathlock, Abdominal Stretch, "
  "Release German Suplex, Low Blow, Eye Rake on Ropes. If a WM2000 NPY bank is ever built, "
  "these are the first candidates to revisit — especially Double Powerbomb / Mountain Bomb, "
  "which would give Albert a powerbomb from his own games.")
A("")
A("## What changed vs the old LOCOMOTIVE entry\n")
A("")
A("The old entry (generator output, 2026-11-20 repair) filled 373/439 slots with 640 "
  "assignments — but the assignments were random clip names with no connection to Albert: "
  "`FaceGouge` in a dozen slots, `Dancing Twerk` as a carry pin, `Ginga Forward`/`Ginga "
  "Backward` capoeira moves, `Lola B Styperek` and `JUNGLE_JUICE` as pins, `Tombstone` and "
  "`WRESTLING_TOMBSTONE` as his light grapples. **All 640 assignments are replaced.** The new "
  "entry fills fewer slots (109) because it only claims slots Albert's real data supports — "
  "coverage drops, honesty rises to 100%.")
A("")
A("- **Corrected:** `_style` SHOOTER → POWERHOUSE (SHOOTER came from a `label/bio` generator "
  "guess; his set is a powerhouse set — 6 strong front grapples, 4 back grapples, moonsaults "
  "and power moves, no shoot-style holds); `_styleVia` → `moveset`. `_stance` CROUCH → WIDE "
  "(schema POWERHOUSE stance). `_gait` NORMAL → HEAVY (schema POWERHOUSE locomotion).")
A("- **Kept:** `_archetype` powerhouse (was already right); `_gaitRun` / `_gaitHurt` DELIBERATE "
  "(fits a 6'7\" 350 lb man; DELIBERATE is also the modal `_gaitHurt` value across the fill); "
  "`_pbMajor` PB_FREEZE / `_pbMajorV` FZ_TAPE / `_pbMinor` PB_OPPORTUNIST (paybacks are not "
  "moves and no source re-rolls them — out of this lane's scope, left as-is).")
A("- **Added:** `_sources: [\"no_mercy\", \"2k26\"]` (moveset_sources.json convention, as in the "
  "hand-built STONE_CORE / PERK_SPANGLED / WILDEBEEST entries).")
A("- **Dropped:** `_taunts`, `_ownedConditional`, `_skippedConditional` — generator bookkeeping "
  "about the old generated entry; the hand-built entries omit them, and their old values "
  "(2 / 29 / 34) describe an entry that no longer exists.")
A("- **Oddity in the source data, kept as decoded:** Albert's highest-damage AKI move is "
  "`Tiger Suplex '85 Pin` (damage 40, Back Special Grapple) — his ROM special. It is his "
  "FIN_2. His real-life finisher, the Baldo Bomb, is not in either AKI set, so it comes from "
  "the 2K26 library as Sit-Out Powerbomb 1 (FIN_1, 2K26-first per Mars's rule). If the "
  "Tiger Suplex turns out to be a decoder mislabel, FIN_2 is the slot to revisit — the data "
  "is recorded here as decoded, not second-guessed.")
A("")
A("## Follow-ups for the parent lane\n")
A("")
A("1. **Convert the 98 NPY clips** (`tools/aki/aki_to_bannon.py` over the western-heart bank) "
  "into Bannon `AKI_*` clips, then re-point the fill values at the converted names (or wire "
  "the `_move_clip_map` entries). Until then this moveset is data-complete but not playable.")
A("2. **Extract the 4 2K26 clip files** (all four sit in "
  "`Animation/Acts/Basic/MotionArea_50375_50990.clips`) and convert via AnimIT once the "
  "166↔175 joint mapping lands (Toxin lane owns it).")
A("3. **Resolve the fighting stance** — 8 Waiting Stance anims, none identified as the idle "
  "stance vs the taunts. The answer is in moveset file `0x246`'s stance slot (bitpack decoder "
  "or VPWStudio docs). `BS_STANCE` is deliberately unfilled until then; all 8 anims are used "
  "as taunts meanwhile.")
A("4. **Pair the receiver (P2) halves** for the two-performer moves — none are recorded in "
  "this batch's `source_clip_map.json` / `move_library.json`.")
A("5. **Flag LOCOMOTIVE to the priority lane** for `moveset_priority.json` (recommended: "
  "`wwe_2k_legacy`, `order: [\"no_mercy\", \"wm2k\", \"2k26\", \"procedural\"]`) and to the "
  "2K26-first lane: if older-2K (2K25/2K24/2K23) moveset data ever lands a Matt Bloom set, "
  "his `needs_2k_moveset` flag clears and the 2K set leads.")
A("6. **Carries are the biggest real gap** — no carry game at all (20 CARRY_* fill slots + "
  "6 curated carry slots unfilled). A future pass could add 2K26 pooled carry moves, but "
  "only with a source saying Albert does them; this lane did not pick any.")
A("")
A("## Sources (all read, none modified)\n")
A("")
A("- `bannon-tier0-moves/aki-n64-five/output/aki-n64-five/nomercy/albert.json` — No Mercy "
  "moveset file 0x246 (98 moves).")
A("- `bannon-tier0-moves/aki-n64-five/output/aki-n64-five/wm2k/albert.json` — WM2000 (93 moves).")
A("- `bannon-tier0-moves/aki-n64-five/output/aki-n64-five/source_clip_map.json` + "
  "`move_library.json` + `move_clip_map_additions.json` — clip linkage (NPY bank ids, recv, "
  "playable-now additions).")
A("- `bannon-2k26-movesets/out/library/2k26-moves.json` (14,999 records) + `slot-map.json` "
  "(358-slot map + Bannon-109 bridge) — 2K26 pooled library.")
A("- `bannon-2k26-clip-link/move-clip-linkage.json` (8,167 move ids) — 2K26 clip linkage "
  "(file-known vs verified).")
A("- `moveset-variants/2k26-mapping.json` + `mapping.json` — wrestler-level 2K26 mapping "
  "(no Bloom entry; confirms no 2K26 counterpart).")
A("- `moveset-library-2k/SPEC.md` — **MISSING** (not at the briefed path; the directory holds "
  "only `sources/` + `work/`). Slot semantics were taken from `slot-map.json` + "
  "`src/data/moveset2k.ts` (MOVESET_SLOTS) instead. The 2K26-movesets README cites the same "
  "SPEC path, so the file is genuinely absent from the workspace, not misplaced by this lane.")
A("- `bannon-upgrade/assets/moves/move_clip_map.json` + `clips_available.json` + `clips/` "
  "(1,414 banked clips, `_aki.file_id` metadata) + `tools/moves/build_moveset_sources.py` "
  "(COARSE bridge) + `src/data/moveset2k.ts` (109 curated slots) — read-only; note the "
  "checkout was removed by another lane mid-task (after these reads).")
A("- GitHub API (MCP, read-only): PR mhvnsnt/Bannon#278 verified (`muse/movesets-2k26-first` "
  "@ `e99d71ec`); `assets/moves/moveset_2k26_index.json` + `assets/moves/moveset_priority.json` "
  "fetched at that ref (local copies: `moveset_2k26_index_pr278.json`, "
  "`moveset_priority_pr278.json`).")
A("")

open(f"{WD}/SOURCES.md", "w").write("\n".join(L))
print("wrote SOURCES.md:", len("\n".join(L)), "bytes,",
      sum(1 for x in L if x.startswith("|")) , "table rows")
