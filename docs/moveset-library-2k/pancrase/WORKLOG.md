# Pancrase 3 — WORKLOG (Child B)

Task (Mars, 2026-11-20 ~08:59 EST): movesets for Masakatsu Funaki, Minoru Suzuki,
Yoshiki Takahashi — VPW2 in hand, NO KoC2 moveset. Pull from other games; build
from pooled library only if a guy has no usable game moveset anywhere.
Workdir: `~/workspace/moveset-library-2k/pancrase/`. No pushes. No ROMs/ISOs in repos.

## 2026-11-20 ~09:05–09:30 — appearance verification (all verified against real sources)

| Game | Year | Funaki | Suzuki | Takahashi | Source |
|---|---|---|---|---|---|
| Virtual Pro Wrestling (PS1) | 1996 | YES (#14) | YES (#21) | not in 52-char list (secrets unchecked) | GameFAQs FAQ by HanoiRocks |
| Virtual Pro Wrestling 64 (N64) | 1997 | YES (own slot) | YES (slot shared w/ Takahashi as alt) | YES (Suzuki slot alt costume) | GameFAQs FAQ by billwood661; SmackDown Hotel; Wikipedia roster |
| Virtual Pro Wrestling 2 (N64) | 2000 | YES slot 85 | YES slot 87 | YES slot 86 | side-by-side.json (extracted) |
| King of Colosseum Red (PS2) | 2002 | YES (2 edits) | YES (1 edit) | YES (2 edits) | Giant Bomb, SmackDown Hotel, Critical Club rosters; Neoseeker FAQ v5.0 |
| King of Colosseum Green (PS2) | 2003 | import-only | import-only | import-only | combine-discs import from Red; not native roster |
| King of Colosseum II (PS2) | 2004 | NO (cut) | NO (cut) | NO (cut) | side-by-side.json koc2_name null |
| Fire Pro Wrestling Returns (PS2) | 2005 | YES (P: Legend) | YES (P: Pancrase Mission) | YES (P: Pancrasism) | SmackDown Hotel roster |
| Wrestle Kingdom (PS2/X360) | 2005 | NO | YES as "Minoru" | NO | Giant Bomb roster |
| Wrestle Kingdom 2 (PS2) | 2007 | YES (Legend) | YES as "Minoru" | NO | Wikipedia + Fandom rosters; SuperCheats character guide |
| Fire Pro Wrestling World (Steam) | 2017 | edits only | edits only | edits only | NOT official roster; Steam Workshop VPW2 Roster collection (community edits) |
| Toukon Retsuden series | 1995–2002 | NO | NO | NO | NJPW-licensed; all three outside NJPW in that window (Funaki left 1989, Suzuki left 1989/returned 2003, Takahashi never NJPW) |

CAREFUL (verified): Masakatsu Funaki (Pancrase) is NOT Shoichi Funaki (WWE).
Funaki b. 1969-03-13; Takahashi b. 1969-03-13 (same birthday — real, both);
Suzuki b. 1968-06-17. (Wikipedia.)

## Sources pulled so far
- VPW2: full named move lists extracted from side-by-side.json (Funaki 40,
  Suzuki 40, Takahashi 41 named distinct; 107 total moves each incl. unnamed).
- KoC Red FAQ/Movelist v5.0 (Jerrold Ng, Neoseeker): Specials 1–4 + Finisher
  for each, Normal + Extra edits where they exist. PARTIAL movelist — no full
  per-wrestler moveset FAQ exists publicly (searched GameFAQs/Neoseeker).
- Wrestle Kingdom 2 character guide (SuperCheats, "American Balloon" 2007):
  Funaki finisher Palm-strikes / super Choke Sleeper; Minoru (Suzuki) finisher
  Minoru Special 2 / super Wrist Clutch Fisherman Buster.
- archive.org item ps2-isos-and-translations VERIFIED to hold
  "King of Colosseum - Shin Nippon x Zen Nippon x Pancrase Disc (Japan).7z"
  (2,272,091,892 bytes).

## Next
- Build funaki.json / suzuki.json / takahashi.json from VPW2 + KoC Red FAQ + WK2.
- KoC Red ISO probe on Oracle VM (download 7z, extract, list, look for wrestler
  data file, test KoC2-tool adaptation; DELETE ISO+7z after).
- Fire Pro Returns: investigate moveset extraction route (freem's FPR tools are
  save-based/WIP; default-roster data route TBD).

## 2026-11-20 ~09:15–09:35 — JSONs built (VPW2 + KoC Red FAQ + WK2)
- Builder: `build_jsons.py` (reads side-by-side.json; KoC Red FAQ + WK2 data
  transcribed verbatim from the Neoseeker FAQ v5.0 / SuperCheats guide).
- funaki.json: 48 moves (40 VPW2 + 6 KoC Red + 2 WK2). Finishers: Back Sleeper
  (KoC Red), Choke Sleeper + Palm-strikes (WK2). Signatures: 5.
- suzuki.json: 46 moves (40 VPW2 + 4 KoC Red + 2 WK2). Finishers: Side Anklelock
  (KoC Red), Minoru Special 2 + Wrist Clutch Fisherman Buster (WK2). Sig: 3.
- takahashi.json: 47 moves (41 VPW2 + 6 KoC Red, no WK2 — not in WK2).
  Finisher: Front Neck Lock (KoC Red). Signatures: 5.
- Validated: unique names per file, every move has >=1 source with
  game/origin/categories; built_moves: [] (none needed).
- Note: KoC Red FAQ spells it "Side Ankle Lock" (Funaki) vs "Side Anklelock"
  (Suzuki) — kept verbatim per wrestler; parent normalization can merge.
- pancrase-SOURCES.md written (full citation list + negative results).

## 2026-11-20 ~09:35 — KoC Red disc probe (Oracle VM, in progress)
- archive.org 7z verified via metadata API (2,272,091,892 bytes).
- Shipped kc2_extract.py + koc2_lzss.py + kactusken pak.py/afs.py to ~/kocred/.
- Probe script: download 7z -> extract ISO -> list -> extract DATA/* -> delete
  7z+ISO -> hexdump DATA headers -> kc2_extract --index-only on each pack.
- Download running (~3.2 MB/s, ~11 min total).

## 2026-11-20 ~09:30–09:56 — DISK STATUS (follow-up from 2K-spec lane)

### Oracle VM (bannon-oracle-vm, 132.145.194.139) — 100% FULL, do not use
- At probe start ~09:05: 193G total, 180G used, **14G free**.
- During the ~11-min KoC Red download, other lanes' writes consumed ~11G;
  curl failed at 1,947 MB of 2,166 MB ("Failure writing output to destination");
  7z reported "Unexpected end of archive". Partial 7z deleted by the probe script.
- After: 191G used / **2.0G free, 100%**. Follow-up check ~09:30: **192G used /
  1.2G free, 100%**. Largest consumers: /data/2k 113G, /home/ubuntu 33G,
  /data/alt-sources 22G, /data/wmxix 4.2G, /data/koc2 2.7G.
- No KoC Red files exist anywhere on the Oracle VM (searched /data +
  /home/ubuntu, maxdepth 3). My ~/kocred/ holds only the 4 tool files
  (kc2_extract.py, koc2_lzss.py, pak.py, afs.py) + empty stage logs.
- /data/alt-sources/ contains a `firepro` dir (contents not listed) plus
  casual-pro-wrestling, gang-beasts, tekken7, wwe2k19/20/22, etc.

### Local sandbox VM — filesystem OK, QUOTA saturated (the binding constraint)
- /home/hatch: /dev/mapper/rv 150G, 103G used, **48G avail** (df) — but writes
  fail intermittently with EDQUOT (errno 122, "Disk quota exceeded").
- /tmp is tmpfs 512M (400M avail) — first local download attempt died there
  at 333 MB.
- Quota trips observed: 425 MB (first local download), 659 MB (second),
  688 MB (chunked retry, +29 MB in ~20 s before curl exit 23), plus two
  small file writes (~15 KB script, ~1 KB edits) failed then succeeded on
  retry after ~60 s. Headroom oscillates around zero as other lanes
  write/delete; biggest local consumers are other lanes' dirs
  (koc2-english 47G, unreal-engine 42G, grok-declined-items 14G,
  bannon-glb-copy 13G) — NOT touched.
- Background processes are unreliable here: a foreground exec was SIGTERM-killed
  at the ~180 s dispatch timeout, and a setsid/nohup-detached download script
  died ~2 min after launch (log cut mid-line, no exit record).

## 2026-11-20 ~09:40–09:56 — KoC Red disc pull: BLOCKED ON DISK (final)
- Attempts: (1) Oracle VM download — filled the disk, failed at 1,947/2,166 MB.
  (2) Local /tmp — tmpfs too small. (3) Local home, background — killed at
  dispatch timeout (partial 66 MB). (4) Local home, detached resume —
  died ~2 min in (partial 659 MB). (5) Local home, foreground chunk
  (curl --max-time 170, resume) — EDQUOT after +29 MB (partial 688 MB).
- Peak need is ~6.7 GB (2.1G 7z + ~4.6G ISO + DATA workspace); quota headroom
  is ~0–30 MB at a time. NOT feasible until quota relief (repo sweep freeing
  local disk, or another machine with room).
- Partial red.7z (687,890,432 bytes) DELETED 2026-11-20 ~09:55 to free quota
  headroom; probe.log kept in kocred-work/. Retry recipe for the parent:
  `curl -L -C - -o red.7z 'https://archive.org/download/ps2-isos-and-translations/King%20of%20Colosseum%20-%20Shin%20Nippon%20x%20Zen%20Nippon%20x%20Pancrase%20Disc%20%28Japan%29.7z'`
  (expect 2,272,091,892 bytes), then /tmp/kocred_local3.sh stages (7z extract,
  ISO list, DATA/* extract, delete 7z+ISO, kc2_extract --index-only probes).
- The deliverable does NOT depend on this pull: KoC Red signatures/finishers
  are already in the JSONs from FAQ v5.0. A successful pull would add FULL
  KoC Red movesets (~100 moves/wrestler) as a new source — the format
  adaptation (KoC Red's wrestler-data file vs KoC2's rosterdb.py format) is
  still unproven work even after the download succeeds.

## 2026-11-20 ~09:37–09:56 — SPEC.md §4 reshape + M1 enrichment (v2 JSONs)
- Read sibling SPEC.md §4 (library entry format) + §2.2 (VPW2 category →
  2K26 slot ranges) + §3 (naming: source-game prefix on collisions only).
- KEY FIND: the M1 VPW2 files (bannon-verify-and-complete/lanes/moves-m1/
  build/assets/moves/vpw2/) carry FULL combat + animation data per move
  (damage, spirit gain/drain, attack/defense params, body-part damage,
  anim_id, file_id, clip ref, clip_frames, receiver clip, toki1 timing) —
  keyed by the ROM's FAKE names. Slot identity verified by height +
  special-grapple fingerprint:
  - slot 85 = toshikatsu_uraki.json (182 cm, Spiral Bomb) = Funaki (file 02A4)
  - slot 86 = yoshinobu_takihashi.json (180 cm, no Spiral Bomb) = Takahashi (0344)
  - slot 87 = hikaru_susaki.json (178 cm/85 kg, Takedown to Ultimate Punching,
    move names "Minoru Suzuki Front Kick (Right)") = Suzuki (031E)
- M1 covers ALL side-by-side names (s-b-s-only: [] for all three) + 3 real
  taunts each (Beckon Audience, Clapping, Peace Guts Pose) added as moves.
  M1-only numeric labels ('022' etc.) and generic menu labels ('Strong Attack
  B', 'Front Special Grapple' as a move name) are NOT real names — recorded
  under vpw2_unnamed_slots with menu_item/anim_id for later naming from clips.
- Reshaper: reshape_spec.py (v1 JSONs backed up to v1/). Each move is a SPEC
  §4.1 entry: library_id (vpw2_/kocred_/wk2_ + slug), display_name (bare —
  NO cross-game collisions within scope, verified programmatically; library
  build re-checks globally per §3), source block, naming {collision, aka},
  mapping_2k26 {slot_range, slot_situation, slot_strength, slot, bannon_slot
  (from M1 where available), role}, combat + animation (M1 data for VPW2;
  null-with-reason for FAQ-only KoC Red/WK2 — no invented values).
- Slot assignment: §2.2 ranges + §2.3 strength order, narrowest range first,
  finishers/signatures claim their range first (a generic strike overflowing
  is fine, a finisher overflowing is wrong). Working ranges for SPEC §1.4
  "~N" entries: downed [60,69], ground [80,89], apron [132,141], taunts
  [276,285] — provisional pending G2's official map. Reversals → slot null,
  role reversal; combo strikes → combo_linkers, slot null.
- CORRECTION (v2): Takahashi's KoC Red finisher Front Neck Lock was "Standing
  Strike" in v1 (FAQ position word) — it is a standing front CHOKEHOLD, now
  mapped as Front Grapple [12,22], slot 12. Override recorded in
  reshape_spec.py (KOCRED_OVERRIDE) + in the entry's notes.
- v2 counts (validated: no moves lost, unique library_id/display_name per
  file, every move has source + bannon_slot + combat/animation blocks, all
  finishers/signatures slotted, slots unique):
  - funaki.json: 51 moves (VPW2 43 / KoC Red 6 / WK2 2), 38 slotted,
    30 clip-linked slotted, unslotted 13 (6 reversal, 5 combo, 2 overflow:
    Kneel Kick, Kick), assigned36 8.
  - suzuki.json: 49 moves (VPW2 43 / KoC Red 4 / WK2 2), 38 slotted,
    32 clip-linked, unslotted 11 (6 reversal, 5 combo, 0 overflow),
    assigned36 6.
  - takahashi.json: 50 moves (VPW2 44 / KoC Red 6 / WK2 0), 38 slotted,
    32 clip-linked, unslotted 12 (6 reversal, 5 combo, 1 overflow: Kick),
    assigned36 6.
- built_moves: [] still — no moves built from the pooled library (none needed).
- Nothing pushed (per task); everything staged in ~/workspace/moveset-library-2k/pancrase/
  for the parent / repo sweep.
