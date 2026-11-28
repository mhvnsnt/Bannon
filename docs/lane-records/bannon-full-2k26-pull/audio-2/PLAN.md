# Audio lane (d2) — continuation of lane (d), 2K26 full pull

Workdir: `~/workspace/bannon-full-2k26-pull/audio-2/`
Parent: full-2K26-pull coordinator. Order: Mars 2026-11-22 ~10:06 — 100% unpack.
Started: 2026-11-22 ~10:15 EST (15:15 UTC).

## Lane (d) recap (18/90 .pck pulled, PR #336 merged)

Batch 1: crowds.pck, crowds_1.pck, sfx.pck, sfx_1.pck, music.pck,
game_mode.pck, orion.pck, ra.pck.
Batch 2: story.pck, crowdchants_lines.pck, lines.pck, lines_ms.pck,
lines_pses.pck, lines_psms.pck, lines_ss.pck, ssvo_lines.pck.
Batch 3: music_1.pck, music_2.pck.
Wired v1: 23 clips (3 beds, 3 pops, 7 hits, 10 themes). The 18 .pck stay
staged KEEP on the VM at /data/2k/extracted/2k26/sound/.

## This lane's batches (stream-pck2.sh, on the VM)

| Batch | .pck files | Bytes | Contents targeted |
|---|---|---|---|
| A | crowdchants_lines_1, ssvo_lines_1, lines_tsms, lines_ps, music_3, game_mode_2 | ~390 MB | chants, superstar VO, commentary probe, ps bank header, themes, bell hunt |
| B | lines_1, lines_psms_1 | ~459 MB | English commentary streams (first pack) + psms streams |
| C | lines_2, music_5 | ~477 MB | more commentary + more themes |
| D | lines_bs, lines_ts | ~404 MB | standalone commentary packs (bank+streams in one file) |

## Method (differs from lane (d): LOCAL QUOTA IS OVER THE LINE)

Local workspace is 148G apparent vs ~143 GiB quota — NOTHING heavy lands
locally. All decode/analysis/conversion runs ON THE VM
(`~/audio2/` there: pipeline2.py + pck_extract.py + opusww2ogg.py +
analyze.py + bnk_extract_media.py + vgmstream-cli). Only the final small
.ogg clips + features JSONs come back via scp. Per batch: extract .pck
-> pipeline2.py analyze -> pipeline2.py pick -> scp out/ back ->
pipeline2.py clean (deletes extracted .wem; .pck stay staged KEEP).

## v2 module plan (extends BANNON_AUDIO_2K26, same file)

- Chant beds (chant_bed_1..3): second looping layer, fades in at high heat.
- Chant pops (chant_pop_1..2): crowdReaction big-intensity variants.
- Commentary (comm_01..N): stinger lines on big moments (finisher connect,
  winner, huge pop) with an 8 s cooldown; beds duck while a line plays.
- Superstar VO (vo_01..N): plays on entrance (jukebox entrance wrap).
- Bell (bell_1, if found in game_mode_2): declareWinner + match start.
- Themes 11..20 from music_3/music_5 (numbering continues v1).
- Extra hits (hit_heavy_4..5) + pop_4 if game_mode_2 yields them.

## Landing (land_pr2.py — ADAPTED from lane (d)'s land_pr.py)

- v1 module already exists in manifest + dist, so v2 REPLACES: the dist
  splice swaps the exact v1 module bytes for v2 bytes (abort if the v1
  bytes aren't found verbatim — another lane may have touched the block);
  the manifest entry is updated in place (lines + moduleSourceSha256).
- Branch muse/audio-2k26-v2 vs muse/web-upgrade. Data API only; verify
  base file SHAs at PUSH time (head moves fast). Clips-manifest.json is
  the FULL merged manifest (v1 rows fetched fresh + v2 rows appended).

## Status log

- 15:15 UTC: workdir created; lane (d) tools copied; batches planned.
- 15:2x UTC: SSH to the VM failing — banner exchange timeouts; raw nc
  probe returned "Exceeded MaxStartups" (sshd unauthenticated pool full —
  many lanes connecting at once). Retrying with quiet gaps between attempts.
- 15:59 UTC: SSH recovered (banner arrived; load avg was 11.8/64.9/97.6 —
  sshd was starved by VM load). Lane (k) bf01 unarc finished 16:02.
  Disk 17-22G free (volatile — other lanes freeing/eating).
- 16:03 UTC: batch A extraction launched in tmux (audio2-fg03).
  ffmpeg installed on the VM via apt (exit 0). vgmstream-cli copied over,
  libs OK. numpy 1.26.4 present on VM.
- 16:24 UTC: batch A 4/6 landed (crowdchants_lines_1, game_mode_2,
  lines_ps, lines_tsms — all exact sizes); music_3 mid-write; ssvo_lines_1
  pending. v2 module drafted (clip tables to fill after picks);
  harness extended for v2; splice2.py + land_pr2.py written.
- 16:29 UTC: batch A COMPLETE 6/6 (unarc exit 0). Disk 22.8G.
- 16:32 UTC: batch B extract + batch A analysis launched in parallel.
  Batch A analysis: 1,379 .wem decoded, 0 failed (chants 254, ssvo 370,
  tsms 115, ps 0 [bank header only], music_3 52, game_mode_2 588).
- 16:54 UTC: batch B COMPLETE 2/2 (lines_1, lines_psms_1). Batch B
  analysis: 3,397 .wem, 0 failed (lines_1 933, lines_psms_1 2,464).
  Batch C extract + batch B analysis launched in parallel.
- 17:0x UTC: wave-1 pick: 31 clips; chant_bed rule fixed (crest<12
  matched 0/252 chants — chants run crest 15-21; relaxed to crest<22,
  dur>=8, sustain>0.8) + dedupe of double-shipped chant audio -> +3
  chant beds. WAVE-1 TOTAL: 34 clips, 9.21 MB (16 comm, 6 VO, 5 themes,
  3 chant beds, 2 chant pops, 1 bell, 1 huge pop). BELL FOUND: wem
  78856878 (game_mode_2, flatness 0.135, decay 0.48) — first bell in hand.
- 17:xx UTC: PR #363 (muse/audio-2k26-v2, commit 2c54e55d) MERGED as
  01a1b60ff01ef47df874e9412206783ec2fad7da. Verified on origin: head ==
  merge sha; 58 entries under assets/audio/2k26 (57 .ogg); module
  23,078 B with bell/comm/themes; manifest 57 rows. Branch deleted.
  Harness 44/44; 34/34 clips ffprobe-clean.
- Wave 2 (v3 PR) in progress: batch C (lines_2, music_5) extracting;
  batch D (lines_bs, lines_ts) queued next. Counters for v3 pick:
  themes continue at 16, comm at 17.
- 17:28 UTC: batch C COMPLETE 2/2 (lines_2, music_5). Analysis: 1,108
  .wem, 0 failed (lines_2 1,058, music_5 50). fg-04 + a bf01 job took the
  unarc slot, so batch D queued; v3 landed from C alone.
- 17:xx UTC: PR #368 (muse/audio-2k26-v3, commit 534f8b8e) MERGED as
  09f1ebbdeaabab0bcc468fa1b01c655791c37fff. 9 clips (4 comm 17-20,
  5 themes 16-20). Verified: 67 entries (66 .ogg), manifest 66 rows.
- 17:55 UTC: unarc slot freed; batch D launched.
- 18:21 UTC: batch D COMPLETE 2/2 (lines_bs, lines_ts). Analysis: 1,853
  .wem, 0 failed (lines_bs 1,194, lines_ts 659). Pick: 8 comm 21-28.
- 18:xx UTC: PR #375 (muse/audio-2k26-v4, commit 91126c1e) MERGED as
  d3b3257b7f5afd287949e4168bb9a4c8c48d9217. Verified: 75 entries
  (74 .ogg), manifest 74 rows, module 24,306 B. The v4 land's first
  attempt aborted cleanly on the push-time head check (base moved
  26ecb51b -> 3bc237e5 mid-run); re-run landed. Harness v4: 44/44
  (the heat-pin check needed a convergence poll instead of a fixed
  700ms sleep under sandbox load — harness fix, not a module change).

## FINAL (lane d2 complete, 2026-11-22 ~18:35 UTC)

- Pulled 12 new .pck (1.73 GB) in 4 batches, all verified (size + AKPK):
  A crowdchants_lines_1, ssvo_lines_1, lines_tsms, lines_ps, music_3,
  game_mode_2; B lines_1, lines_psms_1; C lines_2, music_5;
  D lines_bs, lines_ts. fg-03 total pulled: 30/90 .pck (2.08 GB).
- Decoded 7,737 .wem, 0 failed (Vorbis via vgmstream, Opus via
  opusww2ogg.py + ffmpeg, all on the VM — local quota is over the line).
- Wired 51 new clips (20.5 MB): 28 commentary, 10 themes, 6 superstar
  VO, 3 chant beds, 2 chant pops, 1 ring bell (wem 78856878 — first bell
  in hand; lane (d) found none), 1 huge pop. Game total now 74 clips.
- PRs merged: #363 v2 (01a1b60f), #368 v3 (09f1ebbd), #375 v4 (d3b3257b).
- Remaining: 60 .pck / 25.27 GB (see report). Next-priority pulls for a
  d3 lane: lines_3 (commentary), music_4 (themes, 412 MB), music_6/7/8,
  game_mode_1/3..8 (bell variants + mode audio), lines_ps_1 (play-by-play
  commentary — 516 MB), lines_tses (232 MB standalone). ra_1 (1.6 GB) +
  orion_1 (680 MB) + the big lines_ps_* packs stay expansion-gated in
  practice (each ~0.5-0.85 GB; pullable one at a time when VM free > ~10G).
- Tools left on the VM: ~/audio2/ (pipeline2.py + decoders + vgmstream-cli
  + ffmpeg installed via apt) and /data/2k/extracted/stream-pck2.sh
  (batchD done; a d3 lane adds batchE/F... to the same script).
- Live browser check still owed (all three PRs): sound plays, no console
  errors, no 404s for wired clips — coordinator arranges (no browser here).
