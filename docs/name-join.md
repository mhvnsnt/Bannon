# Bannon clips — Lane F: the name join

Date: 2026-11-23. Snapshot time for all counts below: **~13:38–13:41 UTC** (08:38–08:41 EST).
The decode lane is still running, so clip counts move upward; the join is
re-runnable (`bannon-clips-all/regenerate-join.py`, same dir).

## Verdict in one paragraph

**The name join is CRACKED — but only halfway, and the file itself was never
missing.** `move-clip-linkage.json` (the AnimIT move DB linkage, 3,500,441 B)
is already on `main` at `assets/moves/2k26/move-clip-linkage.json`,
byte-identical to the workspace copy (git blob SHA `f92de02e…` both sides).
It maps clip hash → move → name, and that join is validated. Applied to the
decoded stock clips on disk it names **2,923 of 5,988 clips (48.8%)** —
504 by exact clip hash (8.4%) plus 2,419 by decoded motion ID (validated
100% precision on 397 verifiable firings, 0 false positives). **3,065 clips
(51.2%) stay unnamed**, never guessed. The binding constraint is no longer
a missing file: the linkage only holds clip records for **26 banks**, and
until minutes ago the decode lane had decoded **zero** of them. The moment
one verified bank (`MotionArea_42550_42850.clips`) decoded, hash hits jumped
109 → 504. Decoding the other 25 verified banks is what grows the join.

## 1. What the linkage file actually is

Source (per `assets/moves/2k26/linkage-index.json`, on main, read whole):
WWE 2K26 v1.06 — `CAMMoveData.jsfb` + `MotionAreaData.jsfb` +
`Animation/*.clips` + `Animation/CaeAdvanced/*.adefs`. Method: CAMMoveData
f1 == motion ID; MotionAreaData range → MotionArea file; clip record header
u32 @ 0x08 == motion ID (verified on all 4,543 MotionArea records: 100%
inside their file range). CaeAdvanced: `.adefs` clip names → FNV-1a-64 →
clip ID (1,634/1,634 refs resolve).

Local copy: `_live-proof-scratch/move-clip-linkage.json`, 3,500,441 B,
sha256 `8a35d28c…` (identical second copy at
`bannon-audit-live/probes/move-clip-linkage.json`, same sha256).

Contents, counted from the file (not from records):

| Measure | Count |
|---|---|
| Move-ID keys | 8,167 (range 20–100,000) |
| Keys with ≥1 real (non-`TBD`) name | 6,792 (83.2%) |
| Keys with zero real names | 1,375 (16.8%): 1,292 exactly `['TBD']`, 83 `[]` |
| Keys with exactly 1 real name | 6,400 |
| Keys with 2+ real names | 392 (+1 key with 925 — see below) |
| Clip records (clip hash + file + index + frames + tracks) | 4,829 unique hashes, on 932 moves |
| Moves with clip records (`verified`) | 932 |
| Moves file-known only (bank file known, no clip records) | 7,224 |
| Cae-only moves | 8 |
| Unlinked moves | 3: 65535, 68214, 100000 |
| Distinct clip files named | 303 MotionArea banks, motion space 20–63,101 (41,515 IDs) |
| Gaps in that motion space (no clip file) | 51 gaps, 21,567 IDs — incl. 25,311–26,999 (so bank 26000–26500 is NOT covered) and 45,951–49,999 |

The **65535 entry is a catch-all, not a move**: status `unlinked`, 926
names (reactions/reversals/system moves), no clips, no area. Per
linkage-index, those clips likely live in `reversals.clips` (2,432 records,
no header motion IDs) and their names are unknown (SDB outer-encrypted).
**Any clip joined to 65535 stays unnamed** — taking the first of its 926
names would be fabrication.

Coverage of the MotionArea motion-ID range 10,330–65,535: 7,390 of the 8,167
keys fall in it, but keys are cheap — only the 932 `verified` moves carry
clip records, and those span just **26 banks** (listed in §5). The
`file-known` 7,224 moves name a bank file but give no per-clip hash, so they
cannot name a decoded clip by themselves.

## 2. Repo state (checked live via GitHub connector, 2026-11-23)

- **main**, `assets/moves/2k26/` — 8 entries: `adefs-catalog.json`
  (1,384,227 B), `clip-catalog.json` (2,061,547 B),
  `clip-joint-hashes.json` (7,104 B), `clips-animit/` (97 landed clips),
  `linkage-index.json` (2,049 B), `motion-areas.json` (49,965 B),
  `move-clip-linkage.json` (3,500,441 B, blob `f92de02e69d30415b3557502d7b7cf03080fc58c`
  — **identical to the workspace copy by `git hash-object`**),
  `nonmove-motion-clips.json` (353,187 B).
- **muse/web-upgrade**, same dir — 15 entries: the same 8 **plus 7 maps
  that exist ONLY on web-upgrade**: `animit-clip-map.json` (4,792,566 B),
  `animit-move-map.json` (4,807,786 B), `animit-motion-map.json`
  (4,012,082 B), `animit-move-slots.json` (1,648,531 B),
  `animit-coverage.json` (3,813 B), `k26-baked-manifest.json` (50,841 B),
  `k26-clip-roles.json` (35,784 B).
- `animit-coverage.json` (web-upgrade, read whole, SHA `5d892c3f…`) is a
  **census, not a join table**: 11,372 clip rows (MotionArea 8,312 /
  CaeAdvanced 707 / reversals 2,353); library moves 8,321; distinct motion
  IDs 6,792; motion resolved 8,454 / unresolved 2,918; 5,890 records'
  banks not extracted; 2,211 reversals unidentified; 5,277 records
  decoded/parsed; 97 landed. Full-bank total is an estimate (73,986–84,138
  distinct clips), not a count.
- The 4 big animit maps are **unreadable from this workspace**: MCP
  `get_file_contents` refuses files ≥ ~1.38 MB ("too large to display"),
  the raw download URLs carry a redacted token, `gh` CLI is not logged in,
  and GitHub code search returns 0 hits for a known clip hash
  (`97408759413911FF`) — the big JSONs are not indexed. They can only be
  read on a machine with a repo checkout (VM) or after they merge to main.
  This was already established by the decode-gaps lane; re-confirmed here.
  **They are the one unexamined lead**: `animit-clip-map.json` (11,372 clip
  rows) and `animit-motion-map.json` (8,459 motion rows, 1,224 verified,
  1,879 with clip records — more than the linkage's 932) may widen the join
  beyond what is measured below. Until someone reads them on the VM, that
  is an open question, not a finding.

## 3. The join, applied to decoded stock clips

Universe: every decoded 2K26 stock MotionArea clip JSON on disk —
`bannon-2k26-extract-batch/motionarea-mega/decoded/` +
`bannon-2k26-extract-batch/motionarea/decoded/`. Snapshot 13:38 UTC:
**5,988 unique clip hashes** (5,028 mega + 960 motionarea). Decode
manifest at the time: 54 bank records / 48 unique banks of 78 total
(25,454 entries per `bank-checks.json`). The decode lane was still running
(~10–12 files/min; disk was 5,211 mega files by 13:40 UTC), so re-run the
script for current numbers.

Two join routes were tested against each other on the same clips:

### Route A — clip hash → linkage clip record → move → name (VALIDATED)

The decoded clip hash (filename) matches a `clip_id` in the linkage
(`0x`-prefixed, strip the prefix — an early 0-overlap result in this lane
was my own `0x`-prefix bug, caught and corrected). Frames and tracks must
agree with the linkage record.

| | Count |
|---|---|
| Decoded clips whose hash is in the linkage | **504 / 5,988 = 8.42%** |
| Of those, frames + tracks agree | 502 / 504 |
| Frames agree, tracks differ | 2 / 504 — both "Dragon Screw" (linkage 26 tracks vs decoded 64; the decoded JSON carries 64 bones, so the decoder emits the full skeleton where the record counted 26; hash + frames are exact, name retained, flagged partial) |
| Of those, with a real name | 504 / 504 (100%) |
| Of those, with >1 candidate name | 18 (variant ambiguity, see §4) |

Why only 8.4%: the linkage's clip records cover 26 banks, and the decode
lane had decoded **0 of those 26** until 13:38 UTC, when
`MotionArea_42550_42850.clips` landed — hash hits jumped **109 → 504**
in one bank. The other 395 hits are almost all from that bank. The 109
pre-existing hits are cross-bank copies (a clip's data filed in two banks).

### Route B — decoded motion_id → linkage key → name (VALIDATED, with a caveat)

The decoder writes a `motion_id` per clip. Joining it straight to the
linkage key was first suspected wrong (in the 109-hit sample only 2/109
agreed with the hash route) — but that sample was dominated by cross-bank
copies whose motion IDs are not linkage keys at all. The decisive test on
the full 504 hash-verified clips:

| | Count |
|---|---|
| Hash hits where the motion-id route FIRES (motion_id is a linkage key) | 397 |
| Of those, motion-id name == hash name | **397 / 397 = 100%** |
| Of those, motion-id name ≠ hash name (proven false positive) | **0** |
| Hash hits where the motion-id route stays silent (motion_id not a key) | 107 |
| Motion-id-only named clips (not hash-verified) | 2,431 |
| Of those, motion_id 65535 catch-all (must stay unnamed) | 12 |

**Precision 100% (397/397), 0 false positives.** When the decoded motion
ID is a linkage key, the name it gives is the clip's true name. When it
isn't, the route stays silent instead of guessing. Mechanism (from
linkage-index + the data): the linkage key is the CAMMoveData move ID,
which equals the clip's motion ID in its home bank; cross-bank copies
carry a different local motion, which is (almost) never a linkage key —
e.g. bank 26000–26500 has 0 linkage keys, so its copies never false-fire.
Caveat: the 397 verified firings are bank-concentrated (395 from
`MotionArea_42550_42850.clips` + 2 KTFO from bank 26000). A future bank
could in principle file a copy under a slot number that is another move's
CAM ID; that has never been observed (0/397), but the motion-id route
should be hash spot-checked again each time a new bank decodes.

### Combined coverage (accepted names only)

| | Clips | % of 5,988 |
|---|---|---|
| Named by hash (Route A) | 504 | 8.4% |
| Named by motion ID only (Route B) | 2,419 | 40.4% |
| **Total accepted named** | **2,923** | **48.8%** |
| — of which single-name (clean, immediately wireable) | 2,519 | 42.1% |
| — of which multi-name (ambiguous variant, needs disambiguation) | 404 | 6.7% |
| **Unnamed (no route fires, or 65535 catch-all)** | **3,065** | **51.2%** |

Distinct motions in the decoded set: 1,534. Of those 949 are linkage keys,
907 with a real name. Unnamed clips split as: 2,826 whose motion_id is not
a linkage key at all, 202 whose linkage entry has no real name, 12
motion-65535, plus hash-silent remainder. (Motion-id join alone would claim
2,828 named; the 12 catch-all rows are subtracted, and 107 hash hits are
already inside the hash count — the table above is the deduplicated total.
The raw join table in `name-join-table.json` keeps all 2,935 raw named
rows including the 12 catch-all rows; the record's accepted total is 2,923.)

## 4. What does NOT work as a name source (checked, not assumed)

- **SDB strings** (`bannon-cas-sdb-eng.json`, 112,310 keys): commentary /
  tutorial / MyGM prose, keyed by 32-bit string hashes. Move names appear
  only inside sentences ("Perform a Carry Powerbomb…"). **0 of the 17
  proof-sample move names occur as substrings.** It can corroborate generic
  words (Powerbomb 65 hits, Suplex 130) but cannot join a clip to a name.
  Not a name source.
- **Motion-ID grouping / inheritance**: clips sharing a decoded motion_id
  are NOT always one move — motion 26132 in bank 26000 is both "Chest
  Stomps" and "Combination 5"; motion 26080 is both "Sit-Out Powerbomb 3"
  and "Sit-Out Last Ride Powerbomb 2"; motion 60134 is both "The Devil
  Inside 1" and "Alpamare Waterslide". Group-by-motion inheritance was
  computed (87 candidates) and **rejected** on this evidence.
- **First-name-of-list for multi-name entries**: 404 accepted-named clips
  have 2+ candidate names (e.g. `['Reversal - Running Knee Lift 4',
  'Running Knee Lift 4']`). The table records all candidates; picking one
  is a guess. Per linkage-index, "variant roles (M/F, attacker/receiver)
  are not yet labeled" — variant disambiguation is separate work (needs
  .adefs roles or skeleton/sex evidence per clip).
- **The 65535 catch-all**: 12 decoded clips (motion 65535) would take an
  arbitrary first name from a 925-name list. Left unnamed.

## 5. Proof sample (26 clips)

Hash-joined clips verified per-clip against the linkage record
(hash + frames + tracks) and SDB (0/17 corroborated — SDB is not a
verifier for stock move names, §4). Banks: 26000, 40900, mega (bank
unattributed in decoded JSONs), indiv2 pack banks.

| Clip hash | Name | Dec motion → link move | Frames | Tracks | Verdict |
|---|---|---|---|---|---|
| 97408759413911ff | KTFO | 50983 → 50983 | 365 = 365 | 64 = 64 | VERIFIED (both routes agree) |
| cba6a340dadf542c | KTFO | 50983 → 50983 | 365 = 365 | 64 = 64 | VERIFIED (both routes agree) |
| 15ef91bf9a7b1ba0 | Blue Thunder Bomb | 26073 → 50653 | 429 = 429 | 73 = 73 | VERIFIED |
| 160aa1bf9a91fe88 | Blue Thunder Bomb | 26073 → 50653 | 74 = 74 | 73 = 73 | VERIFIED |
| 01ce0be154ead3c3 | Shotgun Dropkick Combo | 40913 → 50851 | 536 = 536 | 73 = 73 | VERIFIED |
| 06c90aa33e01467d | Sit-Out Powerbomb 1 | 60161 → 50488 | 508 = 508 | 73 = 73 | VERIFIED |
| 08d57393c1368cf7 | Powerbomb 7 | 60082 → 50976 | 441 = 441 | 64 = 64 | VERIFIED |
| 1238f5e631bdb8f5 | Double Underhook DDT 1 | 60088 → 50647 | 233 = 233 | 26 = 26 | VERIFIED |
| 1ae2c16d2f27d984 | Last Shot 1 | 60135 → 33001 | 241 = 241 | 64 = 64 | VERIFIED |
| 256b4b8df3bb04e3 | The Devil Inside 1 | 60134 → 50385 | 443 = 443 | 73 = 73 | VERIFIED |
| 55597fbd3f3c9ce6 | Alpamare Waterslide | 60134 → 50588 | 376 = 376 | 26 = 26 | VERIFIED |
| 7256c4d9ff5d8426 | Chest Stomps | 26132 → 50574 | 253 = 253 | 73 = 73 | VERIFIED |
| 777ee630e438f0c7 | Combination 5 | 26132 → 50735 | 747 = 747 | 73 = 73 | VERIFIED |
| 8b63e5ee8f76855e | Sit-Out Last Ride Powerbomb 2 | 26080 → 50905 | 1011 = 1011 | 26 = 26 | VERIFIED |
| 9e97b0ffc7f22593 | Sit-Out Powerbomb 3 | 26080 → 50810 | 86 = 86 | 26 = 26 | VERIFIED |
| 7786fc41bfdbd498 | Dragon Screw | 40909 → 50446 | 277 = 277 | 64 vs 26 | PARTIAL (hash + frames exact; track-count differs, §3A) |
| 81d5c05bfc7cb50b | Dragon Screw | 40909 → 50446 | 277 = 277 | 64 vs 26 | PARTIAL (same) |
| 3facedf6f67e9f18 | Reversal - Running Knee Lift 4 / Running Knee Lift 4 | 40904 → (multi) | 226 | 73 | AMBIGUOUS VARIANT (move verified, variant unresolvable) |
| 3fb073f6f681b8a1 | Reversal - Running Knee Lift 4 / Running Knee Lift 4 | 40904 → (multi) | 244 | 73 | AMBIGUOUS VARIANT |
| f47165ffe95e355b | Reversal - Running Knee Lift 4 / Running Knee Lift 4 | 40904 → (multi) | 226 | 73 | AMBIGUOUS VARIANT |
| 003fe3a235a9be7c | (motion 65535 catch-all — 925 names) | 65535 → 65535 | — | — | UNRESOLVABLE, stays unnamed |
| 09407ed2725a37bf | (motion 65535 catch-all — 925 names) | 65535 → 65535 | — | — | UNRESOLVABLE, stays unnamed |
| 000448f5a8b99524 | Arms Spread 4 (motion-id route only) | 16706 → 16706 | — | — | NAMED VIA ROUTE B (route validated 397/397; no per-clip hash check exists) |
| 0050a2e272711339 | (no name) | 12903 → not a key | — | — | UNRESOLVABLE, stays unnamed |
| 76e57e8ee5ad49c2 | Deadeye 2 (pin) | 65232 (indiv2 pack) | — | — | NAMED VIA PACK TABLE (§6), not linkage |
| 955ede674d6995a0 | Bulldog Choke 1 | 65214 (indiv2 pack) | — | — | NAMED VIA PACK TABLE (§6), not linkage |

**Sample totals: verified 15 / partial 2 / ambiguous-variant 3 /
route-B-named 1 / unresolvable 3 / pack-named 2 / wrong 0.**
The sample spans banks 26000, 40900, mega-decoded, and indiv2 pack banks,
and covers the split-motion cases (26132, 26080, 60134) that kill
motion-group inheritance.

## 6. Pin + submission (verified, not wired)

From `bannon-decode-next-batch-scratch/indiv2/` (`progress.json`, 101 moves,
473 landed): **Deadeye 2 (pin) (FF)**, motion **65232**, 12 clips, PORTS
pack, 12 pass / 0 fail; **Bulldog Choke 1 (FF)**, motion **65214**, 12
clips, PORTS pack, 12 pass / 0 fail. Clip hashes confirmed on disk in
`indiv2/landed/` (exactly 12 each):

- Deadeye 2 (65232): 76E57E8EE5AD49C2, 77008A8EE5C425DE, 77008C8EE5C42944,
  77008D8EE5C42AF7, 77008E8EE5C42CAA, 77008F8EE5C42E5D, C20CFF85F2BCFE90,
  C20D0085F2BD0043, C20D0185F2BD01F6, C20D0285F2BD03A9, C20D0685F2BD0A75,
  C2281285F2D3E691.
- Bulldog Choke 1 (65214): 955EDE674D6995A0, 955EE0674D699906,
  955EE1674D699AB9, 955EE2674D699C6C, 955EE3674D699E1F, 955EE4674D699FD2,
  F4F78D5EF6D7A1D0, F4F78E5EF6D7A383, F4F7905EF6D7A6E9, F4F7925EF6D7AA4F,
  F4F7935EF6D7AC02, F4F7945EF6D7ADB5.

Neither motion is a linkage key (65232/65214 absent) and 0/24 hashes are
in the linkage or in the stock decoded set — they are pack-only clips,
named by the indiv2 pack table, not by the stock join. Neither is wired
into a match yet. Related: `bannon-modded-move-packs/adef-clip-map.json`
(35 mod moves, 135 clip hashes) overlaps the decoded stock set in 85 hashes
— those 85 are named by the pack table, independently of the linkage.

## 7. What it unblocks

- **2,519 clean single-name decoded clips** (42.1% of decoded stock) can
  be wired to moves now — moveset creator picks, grapple-delivery choices,
  strike picks — using the applied join table (`name-join-table.json`,
  same dir). 404 more are named but variant-ambiguous.
- The **hash route grows with the decode lane**: each linkage-verified
  bank decoded adds ~400 hash-named clips (bank 42550–42850 did exactly
  that). 25 verified banks remain: MotionArea_00020_00021,
  00021_00023, 00023_00028, 00028_00154, 00154_00155, 00155_00158,
  00158_00160, 00164_00168, 00168_00230, 00230_00240, 00240_00290,
  00290_00300, 00470_00491, 00491_00650, 00650_00705, 00705_00740,
  00760_00975, 00975_01000, 01000_01300, 01671_01700, 01776_01965,
  01965_02000, 33000_33200, 33400_33500, 50375_50990. The linkage's
  hash-join ceiling is its 4,829 clip records; the motion-id route adds
  on top wherever a decoded clip's motion is a linkage key.
- **What stays blocked**: the 3,065 unnamed clips (51.2%); variant roles
  (attacker/receiver, M/F) for the 404 multi-name clips; the 926
  65535 catch-all names (need `reversals.clips` + SDB outer decryption);
  the 1,375 TBD linkage entries (need the AnimIT move DB completed —
  CAMMoveData/AuroraForge on the VM, per the decrypt-all lane); and the
  unexamined web-upgrade-only animit maps (§2), which may already hold a
  wider join.

## 8. Landing plan (no repo writes made by this lane)

1. **The linkage file needs no landing** — it is already on main
   (blob-identical). Nothing to push for it.
2. **New artifact: the applied join table** — `name-join-table.json`
   (5,988 rows at this snapshot: `clip_hash, motion_id, frames, tracks,
   name, via [hash|motion_id|null], linkage_move_id, all_names`).
   Regenerate after each decode batch with `regenerate-join.py` (same
   dir; reads the two decoded dirs + the workspace linkage copy). Land via
   the merge route: connector push to `muse/web-upgrade` (suggested path
   `assets/moves/2k26/name-join-applied.json`), then the merge-424
   workflow / main merge, then auto-deploy. It is derived data, so it
   must be regenerated — never hand-edited.
3. **The 7 web-upgrade-only animit maps** reach main when PR #424 merges
   (they are already on web-upgrade). No separate push needed — but
   someone must read them on the VM first (§2) to check whether they
   widen the join; if they do, the join table gets a v2.
4. **Indiv2 pack names** (Deadeye/Bulldog + the other 99 indiv2 moves)
   land with the indiv2 clip landing, from `indiv2/progress.json` as the
   name source — not from the linkage.
5. **Wiring order**: wire the 2,519 clean single-name clips first; the
   404 multi-name clips only after variant disambiguation; never wire a
   65535 or TBD clip under a guessed name.

## 9. Coordination notes

- `~/workspace/bannon-decrypt-all.md` does **not** exist as a file; the
  decrypt-all coordinator's directory `~/workspace/bannon-decrypt-all/`
  does (`inventory.md`, `local-decodes.md`, etc.) and was read. It
  corroborates: linkage file present (8,167 keys, 6,792 named, 1,375 TBD,
  4,829 clip records), decode at 49/78 banks / 4,411 entries when it
  measured, and the join "usable-but-partial, not absent". No overlap in
  work: this lane started no decode runs and no decrypt runs.
- Decode lane was running throughout this lane (sibling resume,
  `decode_banks.py` + `decode_indiv2.py`); all clip counts above are a
  moving snapshot, timestamped 13:38–13:41 UTC 2026-11-23.
- Method note for future lanes: an early 0% hash-overlap result in this
  lane was a script bug (linkage `clip_id`s carry a `0x` prefix that was
  not stripped before comparison). The corrected join is in
  `regenerate-join.py`; do not re-derive from the buggy version.

## Files delivered by this lane

- `bannon-clips-all/name-join.md` (this record)
- `bannon-clips-all/name-join-table.json` (5,988-row applied join, snapshot 13:38 UTC)
- `bannon-clips-all/regenerate-join.py` (re-runnable join builder)
