# BLOCKED — lane (d) AUDIO, full WWE 2K26 pull

Updated 2026-11-22 ~12:50 UTC. What the disk limits (and other blockers) keep out of this lane, and what would unblock each item.

## 1. The fuller pull — blocked on disk (local + VM)

Pulled so far (v1): 16 `.pck` files (~150 MB) from fg-03 → 541 usable `.wem` → 511 decoded WAVs → 13 clips wired (0.74 MB). The rest of fg-03 (27.36 GB total) is NOT pulled:

| Group | Size | Contents | Why it matters |
|---|---|---|---|
| lines_* (57 files) | 20.24 GiB | commentary lines | commentary stingers (priority 4) |
| ra_1.pck | ~1.6 GiB | ring announcer streams | ring introductions |
| orion_1.pck | ~680 MB | Orion (Create-A-Wrestler?) streams | CAW audio |
| music_3..8.pck | ~1.3 GiB | remaining entrance themes | full theme library |
| game_mode_1..8.pck | ~700 MB | game-mode streams | mode-specific audio |
| crowdchants_lines_1.pck | ~86 MB | crowd chant streams | chant beds |

Blocker: local quota ~143 GB logical, ~7 GB headroom at last measure; VM has ~24 GB free but is shared with sibling lanes (texmodels, fitgirl unpack, raw-push) and the parent pause rule (no extraction if VM free < ~5 GB). A selective commentary pull (a few hundred MB of lines_1.pck) is possible in a later batch; the full 20 GB commentary set is not.

Unblocker: the +200 GB Oracle expansion (authorized by Mars, trial credits) — blocked on the locked Oracle account (too many 2FA attempts 2026-11-22 05:43); only path is Reset Password, needs Mars's explicit approval (main chat owns). Once the VM has room, the remaining `.pck` files can be extracted in batches and the selective pull extended (commentary first).

## 2. No ring bell found in the pulled set

All bell candidates (dur 1–6 s, decay > 0.3) turned out to be noise bursts (spectral flatness 0.34–0.81; a real bell is tonal, flatness < 0.25, with a long harmonic decay). No bell in the 511 decoded files. The bell likely lives in game_mode_1..8 / orion_1 (unpulled, see §1) or among the 35 undecodable Opus files (§3).

Workaround: the brick has no bell hook in v1 (declareWinner fires a crowd pop instead). When a bell clip lands, it plugs into the clip table + a declareWinner/startFight cue.

## 3. 35 Opus `.wem` files undecodable with the current vgmstream build

35 files use fmt 0x3041 (OPUSWW, Wwise Opus). vgmstream decodes OPUSWW only through its FFmpeg path (`ffmpeg_decoder_custom_opus.c`); this build was configured `-DUSE_FFMPEG=OFF` (the FFmpeg path builds FFmpeg from source — heavy). libopus-dev is installed locally, but vgmstream's CMake only uses it via the FFmpeg path, so a rebuild with the same flags did not help (verified 2026-11-22 ~12:30 UTC).

Unblocker: rebuild vgmstream with `-DUSE_FFMPEG=ON` (or decode the 35 files with a standalone Wwise-Opus decoder). Low priority — 500+ Vorbis SFX suffice for v1.

## 4. Per-superstar theme assignment — blocked on event-name mapping

Wwise shipping banks carry hashed IDs, not names. The music bank references 550 distinct `.wem` IDs across music_1..8, but which theme belongs to which superstar is not recoverable from the banks alone (no event names, no string table). v1 themes join the entrance pool (random pick per entrance); `assignEntrance` mappings are supported by the brick for when mappings exist.

Unblocker: content identification (listen + label, or match themes against known recordings) — a manual/labeling pass, not a tooling gap.

## 5. Live browser verification — needs the parent (this lane has no browser)

This lane is a subagent and cannot run the live browser. The brick is verified by node syntax check + a 29/29 vm harness, but the real-browser check (sound plays, no console errors, no missing-file 404s for wired clips) must be arranged by the parent/coordinator. Verification conditions are in the final report.

## 6. Pre-existing conditions (not blockers for this lane)

- The PPP/MHERO modules (#23–32 in `src/modules/manifest.json`) exist as files + manifest entries but are NOT inlined in either `BANNON_v150.src.html` or `BANNON_v150.html` on this branch (verified 2026-11-22). The C2 lane owns that drift; the audio brick does not depend on those modules and splices after the last inlined module (BANNON_WH_PHYSICS).
- The committed src is ~2,920 lines behind the dist (pre-existing drift) — the brick lands by hand-splice, not rebuild, per the established pattern.
