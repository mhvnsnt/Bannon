# Audio lane (d) — 2K26 sound inventory + selective pull plan

Lane workdir: `~/workspace/bannon-full-2k26-pull/audio/`
Sources: bf50 sound manifest (89 entries, `bakedfile50-catalog.json.gz`) +
fg-03 "t" enumeration (90 files, `logs/fg03-test.log`). Machine-readable
copy: `fg03-full-inventory.json` (90 rows, sizes from the bf50 manifest).

## Full inventory — 90 files, 27,357,571,004 B (25.48 GiB)

| Group | Files | Bytes | GiB | What it (probably) is |
|---|---|---|---|---|
| lines* (all variants) | 57 | 21,729,332,142 | 20.24 | Commentary / dialogue lines (the bulk of all 2K26 audio) |
| music* | 9 | 1,613,685,304 | 1.50 | Entrance themes + menu/show music |
| ra* | 2 | 1,614,651,379 | 1.50 | Ring-announcer lines (ra = ring announcer) |
| game_mode* | 9 | 803,105,237 | 0.75 | Mode-specific audio (MyGM/MyRISE/Universe?) |
| orion* | 2 | 679,525,295 | 0.63 | "Orion" bank (2K audio subsystem — TBD) |
| streaming_install | 1 | 590,559,426 | 0.55 | Install-time file — NOT in the bf50 runtime manifest |
| ssvo_lines* | 2 | 95,940,468 | 0.09 | Superstar voice-over lines |
| crowdchants_lines* | 2 | 86,579,335 | 0.08 | Crowd chants |
| sfx* | 2 | 84,317,960 | 0.08 | Sound effects — hits/impacts/UI |
| story* | 1 | 46,670,628 | 0.04 | Story-mode audio |
| crowds* | 2 | 4,469,736 | 0.00 | Crowd ambience beds |
| **TOTAL** | **90** | **27,357,571,004** | **25.48** | fg-03, tested CLEAN ("t" exit 0, 2026-11-21) |

Cross-check vs bf50 manifest: PERFECT — all 89 manifest files present in
fg-03, 0 missing; only `streaming_install.pck` is outside the manifest
(install-time, not runtime). The repack's sound set is COMPLETE by the
game's own manifest.

## Format findings (verified on real files, 2026-11-22)

- `.pck` = Wwise AKPK package. Parser: `pck_extract.py` (written from
  bnnm/wwiser-utils `wwise_pck_extractor.bms` v2 — pre-made spec, our code).
- Base `.pck` files hold `.bnk` soundbank definitions (event→sound maps);
  numbered `_1..` files hold the `.wem` streams. E.g. `crowds.pck` = 3 bnk
  + 0 wem; `crowds_1.pck` = 0 bnk + 19 wem.
- `.wem` = RIFF, fmt tag 0xFFFF = Wwise Vorbis, stereo, 48 kHz (mostly)
  / 32 kHz. ffmpeg CANNOT decode 0xFFFF (verified: "unknown codec") —
  decode needs vgmstream (built from source in `tools/vgmstream/`,
  `build/cli/vgmstream-cli`).
- `.bnk` files carry hashed IDs, not names (shipping Wwise banks) — clip
  labeling is by content analysis (duration/loudness/spectrum) + the
  bank's HIRC structure, not by name lookup.

## Selective pull plan (disk reality: ~8G local headroom, VM 5–26G volatile)

Priority order per the brief. fg-03 extraction is CHEAP per file once the
mask rule is known (bare basenames match; each file lands in seconds when
early in the block; the block walk is sequential so late files take longer
— the full 27 GB walk is ~25 min).

| Batch | Files | Bytes | Status |
|---|---|---|---|
| 1 | crowds.pck, crowds_1.pck, sfx.pck, sfx_1.pck, music.pck, game_mode.pck, orion.pck, ra.pck | ~95.7 MB | EXTRACTING (tmux audio-fg03, started 11:09 UTC) |
| 2 | story.pck, crowdchants_lines.pck, lines.pck, lines_ms.pck, lines_pses.pck, lines_psms.pck, lines_ss.pck, ssvo_lines.pck | ~53.6 MB | QUEUED (after batch 1; all small bank headers) |
| 3 (if themes need it) | music_1.pck (113 MB) — entrance themes live in music_1..8; pull the one(s) the music.pck bank references | ~113 MB ea | DECIDE after parsing music.pck's bank |
| 4 (if hits need it) | sfx_1.pck is already batch 1 (77 MB, all hit SFX) | — | covered by batch 1 |
| DEFERRED | lines_* (20.2 GB), ra_1 (1.6 GB), orion_1 (680 MB), music_2..8, game_mode_1..8, crowdchants_lines_1 (86 MB) | ~24.9 GB | Blocked on disk (see BLOCKED.md). Commentary stingers come from the small lines*.pck bank headers in batch 2 + selective _1 pulls later. |

## Pulled counts (updated as batches land)

- Batch 1 COMPLETE 2026-11-22 11:26 UTC: 8/8 .pck verified (95.7 MB) —
  crowds.pck, crowds_1.pck, sfx.pck, sfx_1.pck, music.pck, game_mode.pck,
  orion.pck, ra.pck. → 32 .bnk + 253 .wem + 288 complete embedded .wem =
  541 usable .wem → 511 decoded WAVs (30 Opus files failed at the time;
  see the Opus note below). Inventories: `inventory-batch1-partial.json`,
  `inventory-batch1-rest.json`, `inventory-bnk-media.json`, `features.json`,
  `flatness.json`.
- Batch 2 COMPLETE 2026-11-22 12:40 UTC: 8/8 .pck verified (53.6 MB) —
  story.pck, crowdchants_lines.pck, lines.pck, lines_ms.pck,
  lines_pses.pck, lines_psms.pck, lines_ss.pck, ssvo_lines.pck.
  → 13 banks + 14 story .wem (Vorbis, 41–177 s cinematic scores,
  `features-story.json`). Commentary banks hold 92,743 Sound objects
  (lines 51,378 / lines_ms 21,445 / lines_pses 8,361 / lines_psms 9,236 /
  lines_ss 2,323) — all streams live in the unpulled lines_1.pck etc.
- Batch 3 (music probe) COMPLETE 2026-11-22 12:56 UTC: music_1.pck
  (113,230,582 B) + music_2.pck (91,726,227 B) verified. → 85 .wem,
  ALL 85 referenced by the music bank (550 distinct IDs; the other 465
  live in music_3..8, unpulled). All 85 are fmt 0x3041 OPUSWW —
  decoded with the new `opusww2ogg.py` demuxer (see Tooling).
  `features-music.json`.
- Full inventory: 90 .pck / 27.36 GB. Pulled: 18 .pck / ~354 MB local
  (+ staged KEEP on the VM at /data/2k/extracted/2k26/sound/).

## Wired (v1) — the audio brick

- Module `src/modules/BANNON_AUDIO_2K26.js` (320 lines) + manifest entry
  + hand-spliced `BANNON_v150.html` (+320/-0) + 13 clips under
  `assets/audio/2k26/` (0.74 MB .ogg Vorbis q4, RMS/peak-normalized):
  3 crowd beds (heat tiers), 3 crowd pops, 7 hit sounds (2 light /
  2 med / 3 heavy). Clip manifest: `repo-files/assets/audio/2k26/clips-manifest.json`.
- Entrance themes: 10 real 2K26 themes (60–169 s each, wem IDs in
  `clips-manifest.json`), registered into the jukebox entrance + victory
  pools. No per-superstar mapping (hashed Wwise IDs; see BLOCKED.md §4).

## LANDED + MERGED 2026-11-22 14:27 UTC

- **PR #336** (https://github.com/mhvnsnt/Bannon/pull/336) — merged into
  `muse/web-upgrade` as commit `c1ad11da3e011f24292d12c937495dac95729722`
  (PR commit `d5afe9d9967894f1f05aa33e44692561de0c2edc`, branch
  `muse/audio-2k26-v1`, deleted after merge). +999/-0, 27 files, 22.04 MB.
  Base at landing: `d82585d247dba87b7a07c00c1c5b19cadef132d5`.
- Verified on origin after merge: head == c1ad11da; module file present
  (16,335 B, blob 4498e07c); assets/audio/2k26/ holds 24 entries
  (23 .ogg + clips-manifest.json); merged dist is 6,846,724 B and
  contains the module + theme rows.
- Verification done by this lane: node --check + 29/29 vm harness checks
  (hooks chain, hits/pops/beds/heat/jukebox/themes) + all 23 .ogg files
  ffprobe-clean with correct durations. LIVE BROWSER CHECK STILL OWED
  (this lane has no browser access) — conditions in the final report.
- Staging cleared after landing: local .pck + extracted .wem + WAVs
  deleted (~800 MB freed). The 18 .pck files stay staged KEEP on the VM
  (/data/2k/extracted/2k26/sound/) as the source for v2.
- No ring bell found in the pulled set (all candidates were noise bursts;
  see BLOCKED.md §2). No per-superstar theme mapping (hashed Wwise IDs;
  see BLOCKED.md §4) — themes join the entrance pool.

## Tooling (all in this workdir)

- `stream-pck.sh batch1|batch2` — fg-03 selective extraction (VM, tmux).
  MASK RULE: bare basenames match; `sound/...` paths do NOT.
- `probe-mask.sh` — the probe that proved the mask rule (WINNER: bare).
- `pck_extract.py` — AKPK → .bnk/.wem + JSON inventory.
- `tools/vgmstream/` — vgmstream source + build (vgmstream-cli decodes .wem).
  NOTE: built WITHOUT FFmpeg, so it cannot decode OPUSWW (fmt 0x3041).
- `opusww2ogg.py` — Wwise Opus .wem → standard Ogg Opus, written 2026-11-22
  from vgmstream's own source (seek-table frame sizes + Ogg page/CRC/TOC
  logic). Verified: 91.34 s theme demuxes clean, ffprobe + ffmpeg decode
  exact. This UNBLOCKED all 120 Opus files (85 music + 35 SFX).
- `analyze_music.py` — streaming demux+decode+feature analysis for the
  85 music .wems (one temp WAV at a time, disk-safe).
- `convert_picks.py` — v1 clip picks → normalized .ogg + clips-manifest.json.
- `harness-audio2k.cjs` — node vm harness for the brick (29/29 checks).
- `splice.py` — byte-exact hand-splice of the module into the dist.
