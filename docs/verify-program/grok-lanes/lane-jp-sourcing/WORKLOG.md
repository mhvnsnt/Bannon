# WORKLOG — Lane D: Japanese wrestling sourcing / VPW2 priority

Owner: Mars (mhvnsnt). Bannon branch: `muse/owner-jp-sourcing`.
Western-heart branch: `muse/jp-sourcing`. Workdir:
`~/workspace/grok-declined-items/lane-jp-sourcing/`.

## 2026-11-19

- 09:28 EST — Lane D assigned: Japanese wrestling games + everywhere else.
  Read Bannon AGENTS.md, HANDOFF_OWNER_REQUESTED_SOURCE_INTEGRATION.md,
  full-pull INVENTORY.md, western-heart TERABOX-MANIFEST.md.
- 09:30 EST — PRIORITY REDIRECT from Mars: Virtual Pro Wrestling 2 is TOP
  PRIORITY 1, before the broader list. Scope: pull LITERALLY EVERYTHING
  from VPW2, decode/decrypt whatever it takes (explicit override of the
  no-decoding constraint). KoC2 is Lane E — do not touch.
- Research (web): ranked Japanese games by community standing — VPW2 #1
  (Cagematch 9.75, AJ Styles's pick), KoC II, Wrestle Kingdom 1/2, Fire Pro
  Returns, Toukon Retsuden, All Star Pro Wrestling I–III, Rumble Roses/XX,
  WCW/nWo Revenge, Giant Gram 2000, TNA iMPACT!, Legends of Wrestling,
  WWF Attitude. Also: VPWStudio/AKI-Club standing, Fire Pro modding
  (PWGR current, Carlzilla deprecated), prowrestlingmods.io, SmackTalks.
- Archive.org verification (live API): VPW2 clean ROM + Freem Edition;
  KoC Green ISO; Wrestle Kingdom (English); Fire Pro World fallback
  confirmed; Fire Pro Returns / Toukon / Giant Gram / Revenge NOT on IA
  as games; ASPW I+II PS2 Classic rars; Rumble Roses USA CHD + XX rar.
- Steam app IDs verified via store API: AEW Fight Forever 1913210,
  RetroMania 1252300, Action Arcade Wrestling 1072100, WrestleQuest
  1867510, Neckbreaker 3083730, Pro Wrestling X 297310, TEW 2013 529700,
  2K Battlegrounds 1142100. Ultra Violence NOT on Steam.
- VPW2 ROM obtained (archive.org item
  virtual-pro-wrestling-2-freem-edition-20210128), SHA1-verified
  82dd25a044689eab57ab362fe10c0da6388c217a. ROM stays in workdir only.
- Cloned VPWStudio (a6452ff3), vpw2 decomp (bc8d5795), menubg, vpw2romid,
  vpwspal. Compiled akitext/akiarc/menubg/aki_lzss from decomp tools/.
- Census: 13,090 files, 21,895,527 decoded bytes, 13,090/13,090 verified.
  File table @ 0x1310F40, data base 0x152DF0, 1-based IDs. Gotcha: asmik
  LZSS misfires on anim files — only decode when the table bit is set.
- Bulk extraction: 6,291 anims (NPY), 2,470 models (OBJ), 2,146 textures
  (PNG), 5,848 text strings (AkiText, Shift_JIS), 56 archives (947
  entries).
- Arena format cracked: F3DEX2 index/vertex pairs, either order; 9 arena
  /stage OBJs assembled (Budokan, Tokyo Dome, AKI Hall, Stadium, Dome
  Road Stage, Checks and Trophy, VPW2 Stage, 2x Locker Room); 230 arena
  textures decoded. 4 unpaired vertex buffers in 00A1 kept as point
  groups (topology is implicit in game code).
- MenuBackgrounds: 8 PNGs 320x240 via menubg (tool writes output next to
  the list file's basename — pass a bare filename, not a path).
- Sound: 8 PtrTablesV2 banks, 516 WAVs (1,008.2s), 19 .sng sequences.
  VADPCM decode ported from the No Mercy lane's full_pass.py. Table 8 has
  no .tbl blob; .tbl blobs recorded raw (role not decoded).
- Roster/moveset: 130 wrestler defs (all named — profile_index is a
  STRING index, not a pair index; first fix got this wrong), 17 stables
  (members are 1-based SLOT numbers, not ID2s — proven on all 3 AJPW
  stables vs the 2000 FAQ), 396 costumes (49 bytes each, option names
  from AkiText 006A), Toki1 6,291 entries, move damage 2,302 records,
  weapon damage 100, edit damage 1,010, reversals (6, bit-packed),
  edit-mode moves, 101 params/moveset pairs (98/130 wrestlers linked),
  BitPacking + MasterMoveMods blobs, 4 blood masks -> PNG.
- Fonts: large 3,260 glyphs (24x21, terminator exactly at EOF), small
  3,264 (16x13), 3,254 char codes (3,253 decode as Shift_JIS — matches
  VPWStudio's "3253" comment).
- Move map: 4,813 move anims (4,079 named, 102 categories) + 1,478
  system anims, AnimID = fid - 0x2056, Toki1 timing joined. Emerald
  Flowsion = AnimID 1740/1741.
- Hidden 25 (No Mercy lane steer): 23/25 mapped to VPW2 slots via
  stable order + FAQ columns (7 direct real-name, 16 via stable/FAQ,
  corroborated by pun fake-names). Raven + Big Show NOT in VPW2 — no
  FAQ/Wikipedia entry; recorded unmapped. Head models (face/neck/head
  triples) matched by label and verified on disk for all 23. Mask files
  listed for the 4 masked wrestlers. Body-part selection table is game
  code VPWStudio doesn't document — recorded gap.
- 1-based verification (vpw2_verify.py): ALL CHECKS PASSED. Offsets agree
  across DefaultGameData.cs, NA2J.txt, extract_baserom.sh. 1-based type
  verification 0 failures / 8,872; 0-based 36 failures + 5/5 sampled
  files provably shifted (0-based fid N == 1-based fid N+1).
- Gitleaks 8.24.3 installed to ~/workspace/bin.

## Gaps / open items
- Moveset/params bit-packing: no parser exists (same gap as No Mercy).
  Raw dumps + manifest only. Decoding it would also settle Raven/Big
  Show and give per-wrestler move lists.
- Sng -> MIDI/audio: needs SubDrag's N64MidiTool (Windows GUI).
- .tbl sound blobs: role not decoded.
- Per-wrestler body-part model selection: game code, not in VPWStudio.
- Arena texture<->piece assignment lives in game code (UVs in texel
  space).
- TeraBox state + Mars's Steam library: cannot check from sandbox
  (browser-gated).

## Push staging + approval timeout (2026-11-19 afternoon)
- Staging tree: stage-wh/teardown/virtual-pro-wrestling-2/ (28,321
  files, 196 MB, hard links — same layout as No Mercy: no extracted/
  subdir). Gitleaks clean. No file >100 MB.
- PUSH TOOL LIMIT FOUND: /opt/hatch/bin/github push-files builds a
  UTF-8 snapshot and REJECTS binary files (first attempt failed on
  roster/blood_face.png). Per the brief, binaries get flagged to the
  coordinator instead of pushed from this lane.
- Text pushes prepared (all UTF-8 verified):
  push-manifests/push1-text.paths (57 files: catalogue, csv, census,
  tools/*.py, roster/moveset/text/fonts JSONs + animations manifest),
  push2-models.paths (4,941 OBJ/.vc), push3-arenas.paths (18 OBJ/.vc).
  Binaries flagged (22,305 files): animations/clips/*.npy 6,291,
  textures/*.png 2,146, arena-textures/*.png 230, sound/ 559,
  raw/*.bin 13,090, archives/*.bin 947, menubg/*.png 8,
  roster/blood_*.png 4, fonts/*_atlas.png 2, moveset/*.bin 7,
  text/*.txt 19 (Shift_JIS, JSON equivalents in push 1).
- PUSH 1 ATTEMPTED 2026-11-19 ~14:53 EST: approval card TIMED OUT after
  ~30 min (approval_expired, approval_id
  connector-attempt-f74959cdb0e7007206483a4464e87a945a6669ea83e110581ae056de1a2edfd7).
  NOTHING was pushed. Do NOT retry until Mars is watching / parent
  re-authorizes. The card may remain available for future work.
- Bannon staging prepared (NOT pushed): stage-bannon/docs/jp-sourcing/
  (6 files, gitleaks clean, all UTF-8): VPW2-MOVESET-LAYER.md,
  VPW2-FEEL-TARGET.md, HIDDEN-25.md, JAPANESE-GAMES-RESEARCH.md,
  STEAM-RUNBOOK-ADDENDUM.md, vpw2-moveset-summary.json (326 signature
  moves). Manifest: push-manifests/bannon-jp-sourcing.paths.
- BROWSER-QUEUE.md written (prowrestlingmods.io, SmackTalks, Aurora
  Forge, TeraBox state, Steam library check).
