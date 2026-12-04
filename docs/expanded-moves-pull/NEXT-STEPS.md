# Next-Step Plan — Fresh Decoding & Extraction Work

**Date:** 2026-11-20
**Status:** PLAN ONLY — no heavy from-scratch decoding started (per Mars's
order: report the plan and wait).
**Companion docs:** `INVENTORY.md` (what exists), `PROVENANCE.md` (sources),
`WORKLOG.md` (search log).

Effort scale used below: **S** = days of focused work with pre-made parts
in hand; **M** = 1–3 weeks; **L** = a month or more, or needs original RE
with no format doc. These are rough estimates, not commitments.

---

## Tier 0 — No decoding needed (extraction/wiring only)

### 0a. Urban Reign → Bannon wiring [S–M]
- **What:** convert the already-decoded 1,151 moves / 3,357 motions into
  Bannon clips.
- **Blocker:** the missing **bone map** (`tools/moves/ur_bank_to_bannon.py`).
  Build it by mapping Urban Reign's skeleton to Bannon's rig (the 31
  fighters with native animation in game GLBs are the reference).
- **Needs Mars's call:** subset decision (D3) — which moves go in;
  verbatim vs Bannon-rename (D5).
- **Also owed:** per-fighter assignment of the 829 general-pool motions
  (runtime capture per the Phase-4 spec); the 5 P1 records (jump kicks,
  double air kick) need a live emulator capture — no source bank exists
  in the shipped disc.

### 0b. AKI N64 five — World Tour, VPW64, Revenge, WM2000, No Mercy [S]
- **What:** extract movesets with the SAME format VPW2 already uses.
- **Tools in hand:** VPWStudio (MIT, covers all six games), Marty
  Monero's format doc (animation = 4 B header + 98 B frames, 19 bones;
  moveset→animation formula), AKI Anvil, AKI-Club/vpw2 decomp. All in
  `~/workspace/koc2-vpw2-moveside/sources/aki/`.
- **Known counts:** No Mercy 1,626 base moves; VPW64 125 wrestlers.
- **Output:** movesets in the same shape as the VPW2 pull (Bannon PR
  #165), named per Mars's scheme (source game in the name on collision).
- **Note:** do NOT touch the running lanes' workdirs; this is new
  extraction work, read-only reference to the AKI sources.

---

## Tier 1 — Format documented, extraction + conversion needed

### 1a. Def Jam: Fight for NY animation extraction [M]
- **What:** extract fighter animations using the documented codecs, then
  convert to Bannon clips.
- **Docs in hand** (`sources/defjam/ffny-recomp-vyanhursky/docs/research/`):
  bank records, quaternion/scalar/vector codecs, curve 11 / curves 18–19 /
  curves 20–21, type 13, output context, authored-animation, behavior
  definitions + registration, Blazin' registration, M1/M2 motion audits,
  motion adapter ABI, core-table audit, table capacity, workshop/retail
  movesets, combat telemetry, disc layout.
- **Steps:** (1) clone the full vyanhursky repo on the Oracle VM (local
  quota blocks it — 78 MB repo); (2) write an extractor on the documented
  codecs; (3) convert to Bannon's clip format (AKI retarget already
  proven in Bannon's mocap pipeline; 2K bridge via
  `~/workspace/moveset-library-2k/SPEC.md` if the 2K direction is wanted);
  (4) verify against the Gorfus 30-combination movesets + the 68 Blazin'
  moves (transcribed in `sources/defjam/blazin-moves.md`).
- **Watch:** vyanhursky's roadmap (Takeover expansion, custom fighters)
  may deliver more pre-made parts — re-check before building.

### 1b. Def Jam Vendetta animation extraction [M]
- **What:** same goal as 1a, via the jcsix694 recomp's mod kit.
- **Docs in hand:** README, CHANGELOG, `tools/setup_game.py`,
  `tools/prepare_disc.py`, `tools/make_config.py`, `standard/mod.json`
  (`sources/defjam/vendetta-recomp-jcsix694/`). The mod kit + Blender
  plugin can AUTHOR animations frame by frame — meaning the format is
  understood well enough to round-trip.
- **Steps:** (1) clone the full repo on the Oracle VM (61 MB); (2) find
  the mod kit + Blender plugin in the release package / `Mod kit` folder
  (not obviously in the repo root — `settings-app/` is only the settings
  program); (3) extract + convert; (4) verify against the Witedawg
  movelist + the 82 Blazin' moves.
- **Bonus:** the six-sided ring (THE FACE CLUB SIX SIDES) is a named
  Bannon target — the recomp's arena mod is a pre-made part for it.

### 1c. Def Jam: The Takeover (PSP) [S–M, after 1a]
- **What:** apply the FFNY work to the PSP port (67 Blazin', same list
  minus Suspect).
- **Tools:** MODZARF's Spanish text-patch tool (Python, proves PSP file
  access); vyanhursky's planned Takeover expansion (watch first).
- **Note:** PSP containers differ from Xbox — expect a porting step, not
  a fresh format.

### 1d. Kurohyō 1 + 2 animation extraction [S–M]
- **What:** extract `pose` animations with the existing format library.
- **Tools in hand:** `mosamadeeb/kurohyo_lib` (MIT) — ELPK containers,
  `pose` (animations for skeletons + cameras), `mode` (models), `skel`
  (skeleton hierarchy), `base` (skeleton base transforms); plus
  `mosamadeeb/kurohyo_elpk_blender` (Blender addon) and
  CapitanRetraso/rELPKckr (ELPK unpacker). README pulled to
  `sources/aki/kurohyo/kurohyo_lib-README.md`.
- **Steps:** pull the library, extract `pose` clips, convert to Bannon
  format, verify against gameplay footage.
- **Value:** brawler strikes/grapples from a Yakuza-style engine — a
  different flavor from the wrestling games.

---

## Tier 2 — Same-family, verify format then extract

### 2a. Ultimate Muscle / Galactic Wrestling / Muscle Generations [M]
- **What:** test whether the N64 AKI move format applies to these
  GC/PS2/PSP games ("streamlined No Mercy engine" / "N64 wrestling
  engine given an anime licence").
- **Steps:** (1) get the games' files server-side (TeraBox/VM — never
  local, never in a repo); (2) compare the move/animation containers
  against the Monero N64 format doc; (3) if the format matches, extract
  with the VPWStudio/Monero tooling adapted for the new containers; if
  it diverges, document the delta and treat as fresh work.
- **Move DATA in hand:** SuperTriforce's Ultimate Muscle move list
  (`sources/aki/faqs/ultimate-muscle-move-list-supertriforce.txt`).
- **Value:** 30+ characters per game with wild signature finishers
  (Kinnikuman moves are exaggerated wrestling — good Bannon extras).

---

## Tier 3 — Fresh format work (no format doc exists)

### 3a. Backyard Wrestling `.rtt` animations [M–L]
- **What:** decode the `.rtt` animation format.
- **Leads in hand:** (1) Henchman800: "animations seem to be used per
  level as well. the games debug menu has an animation player and must
  be drawing the info from the .rtt file within the map folder" — the
  **debug-menu animation player is the oracle**: run it, observe which
  .rtt data drives which animation; (2) ResHax scripts for the archive
  (GAMEDATA.WAD unpacker), textures, and skeletal meshes — **LOGIN-GATED,
  not yet downloaded** (see 3a-i); (3) Models Resource has nearly all
  BYW1+2 models (.dae/.obj + textures) — skeletons are known, so .rtt
  is the missing piece, not the rig; (4) the format work may also apply
  to X-Men: Next Dimension and Mortal Kombat: Shaolin Monks (same
  Paradox PS2 engine; Shaolin Monks also uses GAMEDATA.WAD).
- **3a-i. FIRST STEP — get the ResHax scripts:** the three file pages
  (2767 WAD unpacker, 2768 textures, 2769 static mesh) + the skeletal
  mesh script (Blender 2.49b) need a ResHax login. **Needs a
  browser-task agent with a ResHax account, or Mars to provide one.**
  Do not create accounts unprompted. Exact URLs are in INVENTORY.md §3c.
- **Steps after that:** unpack GAMEDATA.WAD → locate .rtt files in map
  folders → correlate with the debug-menu animation player → decode the
  .rtt frame format → convert to Bannon clips → verify against the BYW1
  FAQ (31 wrestlers, 23 styles) and BYW2 guide (§4.8 Moves, 25 supermoves).

### 3b. AKI PS1 pair — Virtual Pro-Wrestling + WCW vs. the World [M–L]
- **What:** decode the PS1 AKI move/animation format.
- **Leads:** WCW vs. the World is the English version of the VPW
  lineage — PMPW lesson: work from the English version first, port
  everything portable, then decode what's left. Full per-wrestler move
  lists exist as FAQs (Donovan Keith / DragonFly Moon; QUE124) — the
  move DATA is fully known (~1,800–2,400 instances), only the animation
  format is unknown. The PS1 format is the ancestor of the N64 format,
  so the Monero N64 doc is the starting hypothesis for the layout.
- **Steps:** get the disc files server-side → locate the animation data
  → compare against the N64 format → decode the delta → extract →
  convert → verify against the FAQ move lists.

### 3c. Kinnikuman Muscle Grand Prix series [M–L]
- **What:** decode the MGP fighting-game engine's animation format.
- **Leads:** System 256 arcade hardware is PS2-based, so PS2 tooling may
  apply; the Korean text patch for MGP2 Tokumori (snake759494) proves
  PS2 file access and documents ~3,060 strings incl. technique names.
- **Value:** 16–33 wrestlers per game with a different engine flavor
  (Virtua-Fighter-style with throws). Lower priority than the grapple
  games — do after Tiers 0–2.

### 3d. Ready 2 Rumble Revolution (Wii) [L, lowest priority]
- **What:** decode the Wii boxing engine's animation format from scratch.
- **Leads:** none. No extraction work exists anywhere (GitHub + web
  searched). Boxing only — punches, dodges, Rumble combos.
- **Do last**, if at all — the value (boxing strikes) is covered better
  by other games in this inventory.

### 3e. Def Jam Icon [L, lowest priority]
- **What:** the EA Chicago engine is unrelated to AKI; the only recomp
  (PercAngle312/Icon-Recomp) is playtest-stage with no license.
- **Do last**, if at all. Watch the recomp — if it matures, revisit.

---

## Infrastructure notes

- **Local disk quota blocks big clones** (EDQUOT near ~103 GB usage).
  The full recomp repos (vyanhursky 78 MB, jcsix694 61 MB, comoria08
  4 MB, vh-ssantos 915 KB, thiagordsfx cloned OK at 27 MB) should be
  cloned on the **Oracle VM** (132.145.194.139) when needed — VM disk
  was 14 GB free as of ~10:00 on 2026-11-20. Batch remote work into few,
  long SSH calls (each may trigger an approval card).
- **Game files live server-side / in TeraBox only.** Never download
  ROMs/ISOs/whole-game binaries into this workdir or any repo.
- **No paid spending.** The GORILLA Def Jam 2K26 pack (paid) was NOT
  pulled; do not buy it without Mars's explicit approval.
- **Re-check for pre-made parts before starting any Tier 3 item.** The
  recomp scene is moving fast (vyanhursky v1.2.0 was Nov 19, 2026;
  jcsix694 v0.6.2 was Nov 6, 2026). A format doc that doesn't exist
  today may exist next month.
