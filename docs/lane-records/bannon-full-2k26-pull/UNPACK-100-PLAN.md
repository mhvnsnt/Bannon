# 100% WWE 2K26 Unpack Program — Plan

Mars's order (2026-11-22 ~10:06): get ALL of WWE 2K26 unpacked, wired up, and merged — 100%, not 5%.
fg-03 (sound, 27 GB) and fg-04 (exe layer) are now IN SCOPE. The gates stand (expansion for
bf100 + fg-02; DODI for bf51 + the four behind it). The arcade side is hunting PRE-EXTRACTED
2K26 content (GitHub repos + releases first, modding communities, archive.org, file hosts)
mapped against the blocked Tier 4 CAKs — finds come over to this program and get pulled in
under the standing decrypted-first rule.

Source of truth for the FitGirl state: ~/workspace/bannon-fitgirl-unpack/PROGRESS.md.
Repack: "WWE 2K26 v1.06 + 6 DLCs [Monkey Repack]", FitGirl #6636. 4 bins, 138.67 GB unpacked.
VM: bannon-oracle-vm (132.145.194.139). SSH ONLY via the HTTP CONNECT tunnel.
VM free space measured 2026-11-22 ~09:48: 23G. Local workspace quota: OVER the ~143 GiB line
(144.3 GiB measured ~09:34) — stage on the VM, push small pieces, clear on landing.

## Per-piece status (14 v1.06 CAKs + fg-03 + fg-04)

| Piece | Bin | Size | Test | Extract | Catalog | Wire status | Gate / owner |
|---|---|---|---|---|---|---|---|
| bf00 | fg-01 | 249 B | CLEAN | stub staged | n/a | n/a | DONE |
| bf01 | fg-01 | 4.32 GB | CLEAN | DONE 18:58 UTC, then DELETED (Nov 21 re-extract; a Nov 20 extraction also happened) | 41,298 files | 3,156 files / 876 MB subsets ALREADY on VM (Nov 20) — lane (k) inventories them FIRST; re-extract only for what's missing (13 layout .jsfbs + 1,237 .mcds if not in subsets) | CHECK SUBSETS FIRST — lane (k) |
| bf02 | fg-01 | 5.3 MB | CLEAN | DONE, staged KEEP | 197 .jsfb | tables decoded (lane f, PR #325) | CAK file → both repos — lane (k) |
| bf03 | fg-01 | 2.04 GB | CLEAN | animit lane, clips pulled, deleted | exists | clips in hand (97 landed + 5,263 convertible prepped); 3,379 files / 908 MB subsets ALREADY on VM (Nov 20) — include in the desk check | desk check — lane (k) |
| bf50 | fg-01 | 6.4 KB | CLEAN | DONE, staged KEEP | 89 (sound manifest) | manifest cross-checked vs fg-03: PERFECT | CAK file → both repos — lane (k) |
| bf51 | fg-01 | 12.89 GB | CORRUPT | FAILED (genuine, ~20% in, NOT trailing) | — | — | DODI-gated (needs expansion for ~100+ GB download) OR arcade-hunt bypass |
| bf52 | fg-01 | 2.20 GB | CLEAN ("t" exit 0 per SOURCING doc 2026-11-20) | EXTRACTED 2026-11-20 (exit 0, exact size, FDIR confirmed) — TEXTURES ONLY, 0 .mcd | 2,515 files (extraction catalog, key 4130873468) | 364 files / 971 MB subsets pulled + verified; remaining 90 Characters folders (~3.9 GB) + UI/Assets (2.16 GB) need a re-extract | RE-EXTRACTABLE — decisive re-test queued with lane (k) (see fg-01/bf51 discrepancy below) |
| bf56 | fg-02 | 12.88 GB | CLEAN | QUEUED (all-3-in-one "x") | — | — | expansion-gated (needs ~33G free) OR hunt bypass |
| bf57 | fg-02 | 12.85 GB | CLEAN | QUEUED (all-3-in-one "x") | — | — | expansion-gated OR hunt bypass |
| bf60 | fg-01 | ? (~37.84 GB for 52/60/61/80) | ? | BLOCKED (behind bf51) | — | — | DODI-gated OR hunt bypass |
| bf61 | fg-01 | ? | ? | BLOCKED (behind bf51) | — | — | DODI-gated OR hunt bypass |
| bf80 | fg-01 | ? | ? | BLOCKED (behind bf51) | — | — | DODI-gated OR hunt bypass |
| bf90 | fg-02 | 5.45 GB | CLEAN | QUEUED (all-3-in-one "x") | 219 (ALL .bk2 fullscreen movies, 0 .mcd) | movies = entrance/video content; wiring owner TBD | expansion-gated (all-3 run) OR hunt bypass |
| bf100 | fg-01 | 22.26 GB | CLEAN | ABORTED on disk (9.9 GB in, other lanes ate ~11 GB mid-run) | — | — | expansion-gated; opportunistic window at ≥26G free — lane (k) watches |
| fg-03 | fg-03 | 27.36 GB (90 .pck) | CLEAN ("t" exit 0) | enumerated; selective pulls done (18/90 .pck, lane d) | bf50 manifest | 23 clips wired (lane d, PR #336) | full extraction expansion-gated; selective pulls continue — lane (d2) |
| fg-04 | fg-04 | 0.78 GB (166 files) | CLEAN ("t" exit 0) | enumerated | — | NOTHING pulled yet | EXTRACT NOW (fits in 23G) — lane (k) |
| 15th CAK (Patch 1.10, ~4 GB) | — | ~4 GB | — | — | — | — | NOT in FitGirl (v1.06 repack). Source TBD — Steam depot conflicts with Mars's rule; arcade hunt may find it |

Unpacked total: 138.67 GB. Extracted + catalogued so far: ~6.37 GB (bf00/01/02/03/50) ≈ 4.6% by bytes.

## OPEN DISCREPANCY — fg-01/bf51 integrity, Nov 20 vs Nov 21 (2026-11-22 ~11:50)

The SOURCING doc (Nov 20) says fg-01's "t" test passed exit 0 (01:02 UTC) AND bf52's "x"
exited 0 THROUGH bf51's position (03:52 UTC, file complete, FDIR confirmed). PROGRESS.md
(Nov 21) says bf51 is corrupt ×6 deterministic (decisive "x" failed at ~2.5 GB, 19:21 UTC)
+ fg-01.bin md5 matches (corruption as-authored). Both can't be right about the same bin —
the difference must be environmental (Nov 21 ran under extreme RAM/disk load; FreeArc's
"archive data corrupted" fires for ANY decompressor failure, incl. OOM kills of srep).
DECISIVE TEST queued with lane (k): re-run the bf52 "x" NOW (2.2 GB, fits). Exit 0 +
complete file = files 8-11 may all be reachable from fg-01 and the DODI calculus changes;
failure at bf51's point = PROGRESS.md stands. Do NOT re-test bf51 itself (settled).

## Key mechanics (proven, from PROGRESS.md — do not re-derive)

- One unarc job at a time. stream-cak.sh has the gate (refuses if another unarc is running).
- Launch via tmux, output to a file (wineserver holds SSH pipes open forever).
- Every fg-01 "x" takes ~21 min (whole-block walk to bf51's corruption) and ends with the
  bf51 error (exit 255) regardless of target — the script's fallback (file complete +
  nonzero exit → WARNING + continue) handles it.
- fg-02 is ONE solid block (31.18 GB) at ~4.1 MB/s — one unfiltered "x" for all 3 CAKs
  (~2 h). Do NOT run 3 separate filtered runs.
- bf51's corruption is IN THE REPACK AS AUTHORED (fg-01.bin md5 matches fitgirl-bins.md5
  exactly — SETTLED, do not re-verify). Torrent repair will NOT help. bf52/60/61/80 are
  unreachable via "x" while bf51's block is corrupt. Recovery = DODI repack or Steam
  (Steam needs Mars's ruling — conflicts with "2K26 NOT from Steam").
- NEVER touch qBittorrent (parent/downloads lane owns it). NEVER delete other lanes' work.
- bf100's kill procedure (if disk drops mid-run): SIGTERM unarc, SIGKILL the timeout
  wrapper survivor, delete the partial. See PROGRESS.md "bf100 ABORTED".

## Executable NOW (no expansion needed)

1. **fg-04 extract** (~0.78 GB out) — lane (k). Catalog the 166 files; pull decodable data
   into the repo (DenuvOwO bypass SOURCE .rar, coldclient configs, achievements.json,
   items.json, .ini/.txt configs, 0.sfv); push the exe (709 MB) into BOTH repos in
   ≤100MB pieces (25MB blob-API pieces). Exe analysis (strings, data refs) is a
   follow-up workstream — scope it after the extract lands.
2. **bf01 re-extract** (4.32 GB) — lane (k). Pull the 13 create-moveset layout .jsfbs
   (UI/Projects/2K21_CREATE/create_moveset/) + the 1,237 arena/props/belts .mcds.
   Stage on VM; hand the .mcds to the wiring lanes via a handoff file (do NOT convert
   them in this lane — (b)/(e2) own conversion). Delete the CAK after pulling.
3. **bf02 + bf50 CAK files → both repos** (5.3 MB + 6.4 KB) — lane (k). Trivial push.
4. **Selective fg-03 .pck pulls** — lane (d2), following lane (d)'s proven model
   (single-file "x", decode with opusww2ogg.py, wire into BANNON_AUDIO_2K26).
   Priority after lane (d)'s 18 .pck: commentary lines, more crowd, music, story.
5. **bf03 desk check** — lane (k). Compare bf03's catalog (repo copy) against what
   lanes pulled (animit clips) and report what remains.
6. **bf100 disk watch** — lane (k). If VM free ≥ 26G sustained, run bf100 via
   stream-cak.sh with the one-unarc gate; monitor; kill cleanly if disk drops.
   Do NOT force it — one attempt per window, then re-queue.

## Gated (unblockers)

- **Expansion (+200 GB, console step pending, main chat owns it, Mars's 2FA)** unblocks:
  bf100, fg-02 all-3-in-one (bf56/bf57/bf90), fg-03 full extraction, the DODI download.
- **DODI repack download** (~100+ GB, 10-13 peers, staged paused in qB) unblocks:
  bf51 + bf52/60/61/80. Needs the expansion first (disk).
- **Arcade-side pre-extracted hunt** (running, arcade chat owns finding) bypasses:
  ANY Tier 4 CAK content it finds already extracted. Receiver: lane (b) for .mcd
  models, lane (k) for non-model finds. Decrypted-first rule: pull finds in FIRST,
  ahead of any re-pull.

## Wiring owners (extraction ≠ wired)

- .mcd models (stock) → lane (b); personas → lane (i); arena/props .mcds → lane (e2).
- AnimIT clips → lane (c) conversion + working-game combat (in-browser play).
- Movesets/tables → lane (f) (bf02 done; more tables as CAKs land).
- Audio → lane (d)/(d2). Arenas/crowd files → lane (e2) + crowd/arena program (in-game).
- Exe layer → lane (k) extracts + catalogs; analysis follow-up TBD.
- .bk2 movies (bf90) → wiring owner TBD (entrance videos).

## The 7 in-stock models (pull list the moment any Tier 4 CAK lands)

Nakamura 630, Vader 337, Great Muta 1117, Tozawa 707, D-Lo Brown 1328, Jamal 1301,
Keiji Mutoh 1117 (Mutoh + Muta share charId 1117 — 7 names, 6 charIds).
Source: ~/workspace/koc2-newer-models/newer_models.csv (status exists-in-2K26-stock-needs-unpack).
