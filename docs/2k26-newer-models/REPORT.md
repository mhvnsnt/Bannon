# Newer-Models Hunt — Full Report (2026-11-22)

**Scope:** all 209 wrestlers in the moveset creator (155 KoC2 + 98 VPW2, 44 in
both), deduped by person. For each: find the newest available model from more
recent games or modding communities. KoC2/VPW2 models STAY as later attires —
the newer model becomes the FRONT/default attire. Nothing is replaced or deleted.

**Full per-wrestler table:** `newer_models.csv` (209 rows) + `table.json`.

## 1. PRIORITY DEEP-DIVE — Era attires on modern models (Mars, ~07:14)

Mars's rule: the old-era looks get applied onto the NEWEST model. The three
cases he named were hunted first. Full detail in `deepdive.md`.

**NAKAMURA — young short-haired KoC2-era look (orange boots, silver pants):
NO mod exists.** All 21 Nakamura character mods on PWM are 2015-or-later era
(long hair) or WWE-era. Closest, both free and downloaded: "Shinsuke Nakamura
(NOAH)" by JackCrimsonCAWs (2K23, black/red bodysuit, long hair — preview
eye-checked) and "SHINSUKE NAKAMURA '15-19 PACK" by SES_HEAD (2K25, 6 attires).
The young look must be BUILT on the 2K26 stock model (charId 630).

**VADER — KoC2-era (2004 NJPW) gear: NO mod exists.** Closest, "Big Van Vader
& Harley Race '93-'94" by thomasjlewis8 (2K25), is LISTED but its Google Drive
source 404s on both endpoints — dead, not downloadable. Breezus's Vader RAW '12
(2K26) is already in hand. The 2004 NJPW gear must be BUILT on stock 337.

**BLACK TIGER — red scorpion tights: NO mod exists.** Only artifact: Dimma's
2K19 mask (black/gold, mask-only, author warns it crashes for some) —
downloaded. No full character, no red scorpion tights, nothing for 2K23+.
Must be BUILT — natural base is the 2K26 Eddie Guerrero stock model (Eddie was
Black Tiger II).

## 2. SUMMARY COUNTS (209 wrestlers)

| Outcome | Count |
|---|---|
| In WWE 2K26 stock (model exists; file recovery via FitGirl unpack) | 7 |
| Newer free mod DOWNLOADED — 2K26/2K25/2K24/2K23 | 10 |
| Older free mod DOWNLOADED — 2K19 fallback (still far better than KoC2/VPW2) | 34* |
| Older free mod found, download FAILED (MEGA block — retry later) | 1 |
| Patreon-gated (exists, not free) | 1 |
| Nothing newer exists anywhere (PWM + web spot-check) | 112 |
| Game-original character (no real-world counterpart) | 43 |
| Unverified (likely the wrong character) | 1 |

\* 33 direct downloads + Power Warrior, who shares Kensuke Sasaki's mod (same
person). Minoru Suzuki's 2K19 mod exists but its MEGA link is IP-blocked
(EBLOCKED) — retry in a few hours.

**52 of 209 have a newer-model path** (7 stock + 10 newer mods + 35 older
mods, of which 34 are downloaded and 1 awaits a retry).
**112 real wrestlers have nothing newer** — their KoC2/VPW2 model stays the
front attire until a mod appears or a model is built. **43 are game-originals**
(VPW2 fictional characters + generic trainees) with no real counterpart to hunt.

## 3. THE 7 IN 2K26 STOCK

Nakamura (630), Vader (337), Great Muta (1117), Keiji Mutoh (1117 — same
charId as Muta, same person), AKIRA / Akira Tozawa (707), D-Lo Brown (1328),
Jamal (1301). Verified against the PR #234 stock audit (535 named charIds).
Caveat: all stock .mcds are NOT in any accessible CAK — recovery is via the
FitGirl unpack (Bannon side owns). Never claimed in-hand. In-hand fallbacks:
Great Muta 2K25 mod (ThaGreatMuta, slot 1109, from the earlier pull), Vader
RAW '12 2K26 mod (Breezus, from the Nov 21 refresh), Nakamura NOAH 2K23 +
'15-19 PACK 2K25 (downloaded this lane).

## 4. THE 10 NEWER-MOD WINS (2K26/2K25/2K24/2K23)

| Wrestler | Mod | Author | Game | Date | PWM id | DLs |
|---|---|---|---|---|---|---|
| Kenta Kobashi | KENTA KOBASHI | les2theuniverse | 2K26 | 2026-05-23 | 14056 | 114 |
| Low Ki | KAVAL '10 | thirteen | 2K26 | 2026-10-19 | 14487 | 118 |
| The Gladiator (= Mike Awesome) | Extreme Invitational Pack | JackCrimsonCAWs | 2K26 | 2026-11-11 | 14597 | 30 |
| Vansack Acid (= Trent Acid) | Extreme Invitational Pack | JackCrimsonCAWs | 2K26 | 2026-11-11 | 14597 | 30 |
| Big John Tenta | Earthquake (2 ATTIRES) | Breezus | 2K25 | 2025-06-04 | 12966 | 743 |
| Jushin Thunder Liger | JUSHIN THUNDER LIGER | WhereTheFdidTheEgo | 2K25 | 2025-08-23 | 13245 | 699 |
| Hiroshi Tanahashi | Hiroshi Tanahashi | rahmanrefat16 | 2K24 | 2024-08-13 | 11932 | 838 |
| KENTA | Kenta '23 | gg | 2K23 | 2023-12-31 | 10797 | 937 |
| Masahiro Chono | Masahiro Chono | tkn57 | 2K23 | 2023-12-23 | 10751 | 188 |
| Scott Norton | Scott Norton | tkn57 | 2K23 | 2023-10-12 | 10466 | 283 |

Notes: the Extreme Invitational Pack covers both Gladiator and Acid — contents
VERIFIED on download: Mike Awesome (2 variants, slot 111) + Trent Acid (slot
128), each with profile JSON + roster image; the pack also contains Brain
Damage, Sabu, Sawyer Wreck, and Super Dragon. For Tenta, "Earthquake (2
ATTIRES)" was picked over the newer-dated "Golga" mod
(same author/game) because Golga is the masked Oddities joke persona, not the
main Tenta model. KENTA's 2K26 "KENTA KOBASHI" hit is the WRONG person (that's
Kenta Kobashi) — KENTA's real best is the 2K23 mod.

## 5. THE 35 OLDER-MOD WINS (2K19 fallback)

All 2K19 unless noted. These are still a ~10x polygon jump over KoC2 (3.4k
tris) and ~25x over VPW2 (0.8k). Dimma's 2K19 Japanese-wrestler series covers
most of them:

Abdullah The Butcher (rahmanrefat16), Black Tiger — mask only (Dimma, see §1),
Buchanan / Bull Buchanan (Joe), C.W. Anderson (mindolo2712 — a 2K24 model
backported to 2K19), Gedo (Dimma), Giant Baba (Dimma), Hirooki Goto (Dimma),
Hiroyoshi Tenzan (Dimma), Jado (Dimma), KAZ Hayashi (Dimma), Katsuhiko
Nakajima V2 (Dimma), Katsuyori Shibata (MODERN) (Dimma), Kensuke Sasaki V2
(Dimma — also covers Power Warrior, same person), Koji Kanemoto (Dimma),
Masakatsu Funaki (Joe), Masato Tanaka (Dimma), Minoru Suzuki (No One —
DOWNLOAD FAILED, MEGA EBLOCKED, retry later),
Mohammed Yone (Dimma), Naomichi Marufuji (CLASSIC) (Dimma), Riki Choshu
(Dimma), Ryusuke Taguchi (Dimma), Satoshi Kojima (Dimma), Shinya Hashimoto
(Dimma), Takao Omori (Dimma), Takashi Sugiura V2 (Dimma), Takeshi Morishima
(Dimma), Takeshi Rikio (Dimma), Tatsumi Fujinami (Dimma), Toru Yano (Dimma),
Toshiaki Kawada (Dimma), Yoshihiro Takayama (Dimma), Yoshinari Ogawa (Dimma),
Yoshinobu Kanemaru (Dimma), Yuji Nagata (Dimma).

## 6. THE GAPS

**112 real wrestlers with nothing newer.** The biggest names with no 2K mod
anywhere: Antonio Inoki, Bruiser Brody, Stan Hansen, Akira Taue, Jun Akiyama,
Genichiro Tenryu, Hiroshi Hase, Josh Barnett, Steve Corino, Gary Albright,
Johnny Smith, Tom Howard, El Samurai, Kendo Kashin, Shinjiro Otani, Tomohiro
Ishii, Wataru Inoue, Manabu Nakanishi, Tadao Yasuda, Takashi Iizuka, Super
Strong Machine, George Hines, Mike Barton (Bart Gunn), Naofumi Yamamoto
(Yoshi Tatsu), Daisuke Ikeda, Jun Kasai, Masayuki Kono, Minoru Tanaka,
Tatsuhito Takaiwa, and ~80 more (full list in the CSV). Web spot-checks for
the biggest names found no 2K mods outside PWM either — only Fire Pro Workshop
edits (2D data, not 3D models), TEW data, and CAWs.

**1 Patreon-gated:** Mitsuharu Misawa — 2K25 mod by Discovery (Patreon/Discord)
+ 2K23 mod by BANTAM (paid commission). NOT downloaded (free-only rule). Worth
a free-release watch like the Saturn watch.

**1 unverified:** The Predator — "The Predator" by CaW Life (2K19, PWM id
4191) has no preview and no details, and the author makes Mortal Kombat
characters, so it is most likely the movie alien, not the KoC2 wrestler. Not
counted as a win.

**43 game-originals** (VPW2 fictional characters + generic trainees) have no
real counterpart — their KoC2/VPW2 model is their only attire. Listed in the
CSV with status "game-original".

## 7. QUALITY ORDERING (measured, not guessed)

Triangle counts measured from the model files (GLB JSON chunk / OBJ faces):
- **KoC2 GLBs: 2,732–3,614 tris, mean 3,374** (155/155 measured)
- **VPW2 OBJs: 786–864 tris, mean 834** (98/98 measured)
- **2K mods:** tri counts measurable only after .mcd/.pac → GLB conversion
  (not done in this lane); by generation, 2K26/25/24/23 models are typically
  30k–100k+ tris and 2K19 models 20k–40k — an order of magnitude above KoC2.

Attire order per wrestler (in the CSV's `quality_ordered_attires` column):
newest/highest-poly model FIRST → KoC2/VPW2 mid → 3JS procedural DEAD LAST.
For the 44 KoC2+VPW2 overlaps, KoC2 (~3.4k) sits ahead of VPW2 (~0.8k).

## 8. ERA ATTIRES ON MODERN MODELS (Mars's generalization, ~07:15)

For every wrestler, the old-game attire should be kept as an ALTERNATE attire
on the newest model. Status per wrestler is in the CSV's `era_attire_status`
column. Reality check: **almost no mod pairs a modern model with the old-game
attire.** The exceptions found:
- **KENTA:** "KENTA 2003" by Dimma (2K19, PWM id 9923) IS the KoC2-era look on
  a 2K19 model — the one true era-attire match in the survey. (The main KENTA
  pick is the 2K23 "Kenta '23"; the 2003 mod is the era alternate.)
- **Naomichi Marufuji (CLASSIC)** and **Katsuyori Shibata (MODERN)** — Dimma's
  era labels suggest era-specific looks, but whether they match the KoC2-era
  attire needs a preview check at conversion time.
- Everything else: **needs build via the customization engine** — the old
  attire (from the KoC2/VPW2 render) recreated on the new model. The three
  priority cases (§1) are the test cases.

## 9. DOWNLOADS

**Total: 44 mods downloaded, 1,705,636,408 bytes (~1.59 GiB), all verified on
disk (archive integrity + SHA-256 manifests, re-checked OK).** All in
`~/workspace/joemashups-pull/sources/pwm-free/` (92 → 133 entries this lane;
other concurrent lanes also added files there). No quota errors despite the
workspace sitting at ~143G logical.

Deep-dive downloads (3 mods, 203,469,847 B):
- SHINSUKE_NAKAMURA_NOAH_by_JackCrimsonCAWs_2K23.zip (9,507,313 B)
- SHINSUKE_NAKAMURA_15-19_PACK_by_SES_HEAD_2K25.rar (154,501,231 B)
- BLACK_TIGER_MASK_by_Dimma_2K19.rar (39,461,303 B)
- Manifest: `~/workspace/joemashups-pull/DEEPDIVE-2026-11-22.sha256`

Newer downloads (9 mods, 772,959,967 B — 9/9, zero failures):
- EARTHQUAKE_2_ATTIRES_by_Breezus_2K25/ (dir, 68,948,197 B, slot 1525)
- HIROSHI_TANAHASHI_by_rahmanrefat16_2K24.7z (32,313,213 B, slot 610)
- JUSHIN_THUNDER_LIGER_by_WhereTheFdidTheEgo_2K25.zip (118,240,535 B)
- KENTA_23_by_gg_2K23.rar (20,544,112 B, slot 984)
- KENTA_KOBASHI_by_les2theuniverse_2K26/ (dir, 84,125,019 B, baseModel.mcd present)
- KAVAL_10_by_thirteen_2K26.zip (133,191,006 B, includes colorways)
- MASAHIRO_CHONO_by_tkn57_2K23.rar (28,054,074 B, slot 486)
- SCOTT_NORTON_by_tkn57_2K23.rar (58,901,783 B, slot 726)
- EXTREME_INVITATIONAL_PACK_by_JackCrimsonCAWs_2K26.zip (228,642,028 B, 337 files)
- Manifest: `~/workspace/joemashups-pull/HUNT-NEWER-2026-11-22.sha256` (10 lines)

Older downloads (32 of 33, 729,206,594 B — all 31 Drive links worked first
try; see the manifest for the full list + hashes):
- Manifest: `~/workspace/joemashups-pull/HUNT-OLDER-2026-11-22.sha256` (32 lines)
- Run log + results: `~/workspace/joemashups-pull/hunt-older-2026-11-22.log`,
  `hunt-older-2026-11-22.results.tsv`
- Re-runnable driver (for the Suzuki retry):
  `~/workspace/joemashups-pull/hunt-older-download.sh`

The one failure: **Minoru Suzuki** (2K19, No One) — MEGA `EBLOCKED, User
blocked` 3x. IP-level anonymous block, not a dead link; typically lifts after
a few hours. Retry later from this VM or another IP / a logged-in MEGA account.

## 10. METHOD + HONESTY NOTES

- **Sources checked, in order:** (1) 2K26 stock audit (Bannon PR #234, 535
  named charIds); (2) PWM public API — 390 search terms (full name + last name
  + aliases), up to 300 results per term, 2,050 raw items, filtered to
  category=character with the name in title/tags as whole tokens; (3) already
  in hand (pwm-free/ 89 entries + 57 converted 2K26 GLBs — only 2 in-hand
  matches, both stock wrestlers); (4) web spot-checks for the biggest
  no-result names (Misawa, Inoki, Brody, Hansen, Taue, Akiyama, Tsuruta) and
  for the deep-dive three.
- **False positives caught and excluded:** Ludwig Kaiser (≠ KoC2 Kaiser),
  KENTA KOBASHI (≠ KENTA), Mortal Kombat Scorpion + Scorpio Sky (≠ 2 Cold
  Scorpio), "scorpionix" tag substring matches, the Jeff Hardy port that
  "replaces Nakamura", the Incineroar joke listing, the Fire Pro Steam
  Workshop edits (2D data, not 3D models), a fan-fiction Fandom wiki claiming
  Inoki/Brody in 2K24 (ignored — the real stock audit says otherwise).
- **Coverage limits:** 3 search terms hit the 300-result cap ('Ace', 'Joe',
  'Man') — re-checked with direct full-name searches (Johnny Ace: 0 items;
  Joe Doering: 0; Wolf Man/King Joe are fictional). PWM is the main hub; mods
  living only on Discord/Patreon or dead links are not visible to this survey
  except where the web spot-checks caught them (Misawa).
- **Dead sources found:** Vader '93-'94 2K25 (Drive folder 404s twice).
  Two dead sources total this lane including the earlier Mark Henry NOD case.
- **Tool lessons (for future lanes):** `unar` is NOT a reliable RAR5 tester —
  it failed 4 files on a good KENTA rar that real `unrar t` (v7.0.7, installed
  this lane) reports All OK; all 29 older rars were re-checked with `unrar t`
  (0 fails) after this was found. `megadl` CANNOT download MEGA folders whose
  nodes carry multi-pair `k` fields (Kobashi folder) — the custom downloader
  `~/workspace/joemashups-pull/mega_folder_dl.py` (direct MEGA API + top-down
  key resolution) recovers them; saved for future lanes. Tools installed this
  lane from apt cache: megatools 1.11.1, unrar 7.0.7, p7zip-full/7zip 23.01 —
  note they do NOT survive a VM replacement.
- **No repo pushes, no merges, no game wiring in this lane** — survey +
  downloads + report only. Landing into the repo/game is a follow-up after
  Mars sees the report.
- **Disk:** workspace measured 138G logical at ~07:00, 143G at ~13:00 (quota
  ~143G) — downloads were budgeted against ~5G headroom; the download lanes
  were told to stop on any quota error.

## Files

- `newer_models.csv` — the 209-row per-wrestler table (the deliverable)
- `table.json` — same table as JSON
- `deepdive.md` — the three priority cases in full detail
- `candidates.json` — all PWM candidates per wrestler (with alternates)
- `pwm_search_raw.json` — raw bulk search results (390 terms, 2,050 items)
- `deepdive_raw.json` — raw deep-dive search results
- `tris_koc2.json` / `tris_vpw2.json` — measured triangle counts
- `roster209.json` / `roster209_names.txt` — the deduped 209 roster
- `stock535.json` / `stock_hits.json` — 2K26 stock audit parse + the 7 hits
- `download_list.json` — the 42 mods queued for download
- `filter_bulk.py` / `build_table.py` / `tricount.py` / `bulk_search.py` / `pwm.py` — the lane's scripts
