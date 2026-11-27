# Merge Log — Bannon bulk merge (2026-11-21)

Mars ordered 2026-11-21 ~13:08: get all the open things merging. A bulk-close swept Bannon
this morning (75 PRs, two batches 10:34 + 10:52 EST); re-open completed ~13:22 (all 75 open
again; only closed-unmerged left are the 4 old ones #42, #87, #89, #92 — stay closed).

## Rules in force
- Merge commits only; NO force-push, NO rebase of pushed work.
- #251 DO NOT MERGE (Miz default-at-merge '09 vs '26 is Mars's call).
- #186 superseded by #199 (do not merge #186).
- #231 v3 supersedes #169 v2 (do not merge v2 over v3).
- NEW_CANON must be the UNION across #198/#215/#221/#222/#259 (re-run generator after merging).
- #246 rules: Flair default STAYS starrcade_87 when #221 merges; Titus default REVERTS to
  the 2K24 port (PR #222) when #222 merges.
- #226 island.json conflict: take PR #226's version.
- RICOCHET default = first-merged stands (#215 Ricochet merged via #220; #259 appends without demoting).
- Do not merge DRAFT PRs or PRs with unresolved review comments asking for changes.
- If a merge's verification fails, STOP and report. If the execution-risk flag fires, STOP and report.

## Pre-merge state (verified via API)
- muse/web-upgrade head before #220: 2bf2c80ef78430da48fb801d4ad70f38714be147
- main head: a27baf730d32aa13b48df114813553b59b06b286
- Open PRs at start: 113 (99 vs web-upgrade, 3 vs main, 11 vs other bases, 0 drafts)
- western-heart: 0 PRs closed-unmerged on 2026-11-21 — no sweep there, nothing to re-open.

## Merged (in order)
1. #220 Integration (muse/claude-pickup-integration → muse/web-upgrade) — MERGED
   merge commit 31e09e01f1b7821dea672d7da3199382ecf1cd7f. Verified: PR closed+merged,
   web-upgrade head = 31e09e01, BANNON_v150.html (5,431,168 B) + .src.html (5,429,321 B) +
   docs/HANDOFF_TO_CLAUDE_MERGE.md (2,894 B) intact on web-upgrade.
   NOTE: merging #220 auto-marked 64 dependents as merged (open PRs 113 → 49), including
   #211 (re-convert 119 — MERGED via #220, merged_at 18:24:59Z), #169 (v2 linkage),
   #186 + #199 (God Within v1 + v2). Disk lane C's "#211 merges" gate is now satisfied.
2. #219 Trap Shinobi (muse/trap-shinobi-tekken8 → muse/web-upgrade) — MERGED
   merge commit 9ff50e9592a6bcd371590d11476e2d7dff8df107. Verified: trap_shinobi.glb +
   README.md + TEKKEN_PIPELINE.md + renders + .blend on web-upgrade.
3. #225 2K ropes (muse/web-upgrade-2kropes → muse/web-upgrade) — MERGED
   merge commit 4119456f93908ea50683e2449a5fce60cd8f9010. Verified PR closed+merged,
   web-upgrade head advanced.
4. #227 SDB strings (muse/sdb-decrypted-strings → muse/web-upgrade) — MERGED
   merge commit b54454a3ec68af4d93cfef861505ac7e0feab64a. Verified PR closed+merged,
   web-upgrade head advanced.
5. #236 mocap/retargetfix (muse/capture-mocap-gore-retargetfix → muse/web-upgrade) — MERGED
   merge commit 8c55583962062eb786163cc37dfa5642ea1766d8. Verified PR closed+merged,
   web-upgrade head advanced.
6. #232 roster completeness → muse/web-upgrade — MERGED (eca26455). Verified PR closed+merged.
7. #234 2K26 stock audit → muse/web-upgrade — MERGED (63446939). Verified PR closed+merged.
8. #240 disk-clear record → muse/web-upgrade — MERGED (73ad41cd). Verified PR closed+merged.
9. #244 disk-clear record → muse/web-upgrade — MERGED (43c50fb7). Verified PR closed+merged.
10. #242 → muse/web-upgrade — MERGED (6f407484). Verified PR closed+merged.
11. #243 → muse/web-upgrade — MERGED (6a5154eb). Verified PR closed+merged.
12. #228 disk-clear record → muse/web-upgrade — MERGED (88f44e1b). Verified PR closed+merged.
13. #230 disk-clear record → muse/web-upgrade — MERGED (4d8e6a3a). Verified PR closed+merged.
14. #233 disk-clear record → muse/web-upgrade — MERGED (e543f573). Verified PR closed+merged.
15. #235 disk-clear record → muse/web-upgrade — MERGED (960b624f). Verified PR closed+merged.
16. #250 disk-clear record → muse/web-upgrade — MERGED (f4185738). Verified PR closed+merged.
17. #253 disk-clear record → muse/web-upgrade — MERGED (7d8a82d3). Verified PR closed+merged.
18. #254 disk-clear record → muse/web-upgrade — MERGED (07e2ca72). Verified PR closed+merged.
19. #261 disk-clear record → muse/web-upgrade — MERGED (ebb4e48b). Verified PR closed+merged.
20. #252 canon→model alias → muse/web-upgrade — MERGED (21c8130d). Verified PR closed+merged.
21. #255 SDB name-pass → muse/web-upgrade — MERGED (908e89cc). Verified PR closed+merged.
22. #257 decrypted wiring → muse/web-upgrade — MERGED (a4349b4e). Verified PR closed+merged.
23. #226 Island.jsfb (Git Data API merge — island.json took #226's version per merge notes;
    other 7 files were new) — MERGED
    merge commit 654a80e529958dbf9195a89823ede36d9999ff35. Verified PR closed+merged,
    web-upgrade head advanced.
24. #246 Wave 3g Flair Starrcade '87 + Titus 2019/suit (muse/wave3g-lane5 → muse/web-upgrade)
    — MERGED via Git Data API (conflicted, 7 files resolved by hand)
    merge commit 7bd60afda7c2f921ac9c9d0b2c0db45f3ecf065e. Parents [654a80e5, 69f9e132].
    Verified: PR closed+merged, head = 7bd60afd, model_sources.json = 67e8cb20 (68 chars),
    ric_flair_starrcade_87.glb = fa95257c on web-upgrade.
    Resolutions (19 entries: 12 new + 7 conflicted):
    - BANNON_v150.html + .src.html: 5 conflicts each, byte-identical sets. C1 alts union
      (ours' coverage block + Titus suit row); C2 library union (TITAN rows + Titus rows);
      C3 THEORY/AWA/KINPO rows already auto-merged — resolved to empty + inserted the
      THEORY rigged row after the auto-merged static-4 row (avoids duplicates); C4
      defaults union (ours' 13 rows + Flair starrcade_87 + Titus 2019); C5 brick
      REGENERATED from merged model_sources.json (generator reproduces both sides'
      bricks byte-for-byte, so regeneration is provably correct). All 254 inline
      script blocks compile (vm.Script / SourceTextModule per block).
    - model_sources.json: structural JSON merge — ours' 66 chars + Flair/Titus appended
      (68 total, pure additions, byte-identical serialization round-trip).
    - dds_load.py: add/add IDENTICAL (1d091892) — take it.
    - texture_glbs.py: take THEIRS (superset: wave 3c/3g entries over ours).
    - verify_gate.py: ours (A5/A6 + UV wrap) + theirs' painted-face 75% rule spliced in
      (supersedes ours' old 50% whole-head rule). Compiles.
    - gen_model_wiring.py: 4 conflicts — docstring ours (superset); NEW_CANON UNION
      (21 entries); defaults logic ours + theirs' skip-if-not-in-JSON guard; brick
      logic ours (mid-file blank-line fix). Compiles.
    Flair default = starrcade_87 ✓; RICOCHET default unchanged (ricochet_pwg) ✓.
    NOTE: Titus default is 2019 here — REVERTS to the 2K24 port when #222 merges.
    DEFECT FOUND in this merge (fixed by #221's merge, entry 25): the HTML resolver
    glued 5 lines (missing line breaks at conflict boundaries — valid JS, so all
    checks passed) AND duplicated 12 rows (KIKO/STICK_UP/WRECK library rows ×7,
    PANTERA/KING_TYRANT/KRONOS/STAR/YUKIHYO defaults rows ×5 — base rows re-emitted
    by the C2/C4 union resolutions while the auto-merge had already placed them).
    The #246 gen_model_wiring.py (regex join) and JSON/Python resolutions are clean.
25. #221 Wave 3c AJ/Flair/Miz/Anderson (muse/wave3c-huntc → muse/web-upgrade)
    — MERGED via Git Data API (conflicted, 10 files resolved by hand)
    merge commit e49bde1b17cf4fcac0ad8fd3776166ec09394d77. Parents [7bd60afd, 391d1a26].
    Verified: PR closed+merged, head = e49bde1b, model_sources.json = f2d64def (71 chars),
    mcd.py = 01be8c57 (canonical .mdl fix), aj_styles_default.glb = 37cb5ed9.
    Resolutions (21 entries: 11 new + 10 conflicted):
    - mcd.py: take THEIRS — the canonical .mdl BONE fix (count at b+12, 32B records,
      0xFFFF skin sentinel). Ours lacked it entirely (pre-fix, drops .mdl skeletons).
    - dds_load.py / mcd2glb.py / render_fixed.py: identical both sides — take it.
    - texture_glbs.py: take OURS (wave-3g superset over theirs' wave-3c).
    - verify_gate.py: ours (A5/A6 + UV wrap + painted-face 75%) + theirs' .mdl
      mesh-name lookup ("body"/"head" spellings) spliced in. Compiles.
    - gen_model_wiring.py: 4 conflicts — docstring ours; NEW_CANON = ours' 21 MINUS
      THE_MIZ (he is status candidate now, so the candidate branch emits his row;
      #221's note documents Mars's split — leaving him in would double-emit) = 20
      entries + #221's NOTE comment; defaults logic ours (superset); brick logic
      THEIRS (separator-preserving blank-line fix, subsumes ours'). Compiles.
      (First attempt hit the line-join glue bug — fixed with a line-list join.)
    - model_sources.json: structural merge — ours' 68 + AJ/Karl/Miz appended (71);
      RIC_FLAIR merged per Mars's ruling: default STAYS starrcade_87, Clash robe →
      entrance2, Bash/GAB keep slots, 4 model_sources (default first), height 2.022.
      Theirs' own bio calls Clash a PLACEHOLDER default pending the '80s robe.
    - BANNON_v150.html + .src.html: 10 conflicts each (C1–C9 byte-identical; C10
      differs — src's brick lives at the auto-merged position, so src C10 resolves
      to empty + brick regenerated in place). C1 alts union + Flair alt row with
      Clash entrance2 (generator slot order ring1/entrance1/ring2/entrance2);
      C2/C3 theirs (AJ/Karl supersets); C4 Starrcade+3 robes+STICK_UP; C5 ours minus
      cross-conflict dups; C6 theirs (== ours un-glued); C7 +Miz lib row; C8 ours
      minus outside-dups minus C9 rows + AJ/Karl (NOT theirs' Clash default row);
      C9 theirs (STAR+Miz+YUKIHYO); C10 regenerated 71-char brick + heights.
      ALSO FIXED the #246 defects: all 5 glued lines split, all 12 duplicated rows
      deduped (verified: 0 library/defaults/alts duplicates). All 254 inline
      script blocks compile in both files. 'Stomp kick' ×2 is two different
      characters' move lists (pre-existing, legitimate) — left alone.
    Flair default = starrcade_87 ✓; RICOCHET default unchanged ✓; Miz default row
    present exactly once (candidate branch) ✓.
26. #222 Wave 3a Nash/Rock/Jericho/Steiner/Cactus/Titus/Sting (muse/wave3a-hunta →
    muse/web-upgrade) — MERGED via Git Data API (conflicted, 10 files resolved by hand)
    merge commit 87b5a42a2cb443c8799f6153bff832413f7beb70. Parents [e49bde1b, a2414301].
    RESUMED by the replacement coordinator (7a416336) after Mars's ~17:00 go-ahead
    ("Go ahead, merge them all") past the execution-risk flag that stopped the first
    coordinator. Head was still e49bde1b at resume (nothing merged in between; #225
    was already an ancestor via merge #3), so the prior resolution applied unchanged.
    Verified: PR closed+merged, head = 87b5a42a, model_sources.json = 344f85bf
    (77 chars), mcd.py = 01be8c57 (canonical fix preserved), sting_havoc89.glb =
    067a5305 (4,333,884 B), titus_oneil_default.glb = d96fcdf7 (4,914,064 B),
    BANNON_v150.html = 24b1e029 (resolved blob).
    Resolutions (49 entries: 39 new + 10 conflicted):
    - BANNON_v150.html + .src.html: prior coordinator's hand resolutions (10
      conflicts each, 0 duplicates, JS failure set identical to ours) — blobs
      created at resume (24b1e029 / 427a4ca3).
    - model_sources.json: structural merge — ours' 71 + 6 new chars (77 total);
      TITUS_ONEIL default REVERTED to the 2K24 port (titus_oneil_default.glb,
      3 models) per #246 rules; RIC_FLAIR default stays starrcade_87 (4 models).
    - gen_model_wiring.py: NEW_CANON = 26 entries (THE_MIZ stays out, NOTE kept).
    - texture_glbs.py: dict unions verified (blob 9ea21b82).
    - dds_load.py / mcd2glb.py: identical both sides — take it.
    - mcd.py / verify_gate.py: take OURS (canonical #221 fix / A5+A6+UV+75%).
    - transfer_rig.py: take THEIRS (implemented universal mode over our stub).
    Titus default = 2K24 port ✓; Flair default = starrcade_87 ✓.
27. #239 GTA Ronye + Kray-Z head/teef (muse/gta-ronye-krayz →
    muse/web-upgrade) — MERGED via Git Data API (conflicted, 4 files)
    merge commit 25eb65fb5708b35eb8141dd4e87cc431c8463905. Parents [87b5a42a, c775204d].
    Resolutions (18 entries: 14 new + 4 conflicted):
    - model_sources.json: merge-file CLEAN (blob 73414c4d, 78 chars, RONYE added,
      no dup keys). NOTE: merge3.py's gh() lacked the input_json kwarg, so the
      clean-merge blob path crashed on the first run — FIXED in merge3.py
      (gh now accepts input_json like api_merge.py's).
    - BANNON_v150.html + .src.html (3 conflicts each): C1 library = ours' 12 rows
      + RONYE row; C2 defaults = ours' 24 rows + RONYE row (base rows verified
      auto-merged elsewhere); C3 brick regenerated from the merged JSON
      (78 chars, RONYE 1.838m) — dist at C3, src C3 deleted (brick lives at
      ~66990 in src) and regenerated there. Library 211→212, defaults 94→95,
      zero new dups (MAIME defaults ×2 + BANNON/VIPER/BRUTUS lib dups are
      pre-existing in ours). Changed script blocks node --check OK.
    - gen_model_wiring.py: R1 docstring ours (superset); R2 NEW_CANON = ours' 26
      + RONYE (27); R3 theirs' %d brick-count fix (n_cand/n_num args already
      auto-merged); R4 defaults code ours (superset, 1c+1d). py_compile OK.
    Verified: PR closed+merged, head = 25eb65fb, model_sources.json = 73414c4d
    (78 chars), HTMLs = 78b49fda / d04de4f2 (resolved), gen_model_wiring.py =
    de4bed9d, ronye.glb = 3a04e190, kray_z_head.glb = a60eeeee,
    tools/gta/convert_ydd_glb.py = 2ac95595. KRAY_Z full body NOT in this PR
    (head+teef only) — lands via PR #276 (Jay-Z graft).
    Flair default = starrcade_87 ✓ (untouched); Titus default = 2K24 port ✓
    (untouched); RICOCHET default unchanged ✓.
28. #258 Mangle customize — Cactus classic + alternate (muse/mangle-customize →
    muse/web-upgrade) — MERGED via Git Data API (conflicted, 6 files)
    merge commit e8e42a7aaa30585d0c712697b0d37468d2124795. Parents [25eb65fb, fb6bdca0].
    Resolutions (32 entries: 28 new + 3 resolved + 1 coordinator-added fix):
    - model_sources.json: STRUCTURAL merge (line merge spanned 2449 lines) —
      ours' 78 chars + theirs' CACTUS_JACK updates only (+2 model_sources,
      +2 attires, bio = theirs' with Mangle appendix). TITAN/THEORY differ
      only because theirs == base and ours is newer — kept ours. Serialized
      indent=2/ensure_ascii=False with the RONYE \u2014 escapes restored
      (entry-span re-escape; the raw file mixes escaped RONYE + literal
      UTF-8 elsewhere); diff verified confined to the CACTUS_JACK entry.
    - BANNON_v150.html + .src.html (4 conflicts each): C1 attires = ours'
      block with the CACTUS_JACK line swapped for theirs' 3-attire line;
      C2 library = ours' 57 rows + Classic/Alternate rows only (Default/
      No Way Out already auto-merged at ~17647); C3 defaults = ours only;
      C4 brick regenerated from the merged JSON (78 chars, CACTUS 4 models).
      Library 212→214, defaults 95→95, zero new dups. Changed script
      blocks node --check OK.
    - gen_model_wiring.py: all 4 regions take OURS — resolved file is
      byte-identical to ours (de4bed9d), so NO entry was needed.
    - Both Cactus GLBs IDENTICAL (default 035d7a53, nowayout fc2e07a8) —
      no entries needed.
    - GAP-AUDIT FIX riding this merge: assets/creation/wwe2k26-caw-part-names.json
      (blob ca4655b9, 497,003 B, 14,404 f13→name entries, 0 collisions).
      The audit suggested a rename/alias of wwe2k26-caw-parts.named.json,
      but the loader (BANNON_CAW2K26_PARTS, registerNames(n.names || n))
      takes a FLAT {f13: name} map while .named.json is {_meta, parts[]} —
      an alias would have fixed the 404 without landing any names. Built
      the map form from the .named.json parts instead. PARTS + CATALOG
      files already exist in the tree, so ensure() reaches the NAMES fetch.
    Verified: PR closed+merged, head = e8e42a7a, model_sources.json =
    68560b4e (78 chars), HTMLs = 538a0813 / 358fa80d (resolved),
    gen_model_wiring.py = de4bed9d (unchanged), cactus classic = 11634fc4,
    alternate = 9fe34789, CAW names = ca4655b9, customize_mangle.py = 7288b19d.
    Flair default = starrcade_87 ✓ (untouched); Titus default = 2K24 port ✓
    (untouched); RICOCHET default unchanged ✓; CACTUS_JACK default unchanged ✓.
29. #260 2K26 ring kit — BANNON_RING_2K (muse/web-upgrade-2kring →
    muse/web-upgrade) — MERGED via Git Data API (2 files, both merge-file
    CLEAN) merge commit 2765971dbea443633e41e8c840f1419d5aa281f4.
    Parents [e8e42a7a, fd1eea59]. Merge-base e49bde1b (#221 head — much
    newer than the usual 2bf2c80e; tree-base-e49bde1b.tsv saved).
    Resolutions (24 entries: 21 new + 1 clean + 2 merged):
    - Both HTMLs merged cleanly (fd157592 / d1f8166a). VERIFIED THE BLOBS,
      not the .merged files: on the clean path merge3.py used to leave
      .merged as a copy of ours, and a first verification pass read those
      stale files and wrongly concluded the ring brick was lost. The blobs
      are correct (RING_2K ×7, RONYE ×4, CACTUS classic/alt ×4, library
      214, defaults 95, brick 78 chars/CACTUS 4 models, 0 markers).
      merge3.py FIXED: clean path now writes the result to .merged before
      creating the blob.
    - Clean file docs/HANDOFF_CURRENT_WORK.md: take theirs (1bc6ae42).
    - Ring-brick script blocks node --check OK in both files.
    Verified: PR closed+merged, head = 2765971d, HTMLs = fd157592 /
    d1f8166a, rope.glb = 6c0dc753, titantron.glb = 6f27fd39, ring_mat.glb =
    d7ce841f, BANNON_RING_2K.html = d76ad1ab, 17 arena GLBs in tree.
    In-game verification of the ring still owed (v3 deploy); Mars's
    ~18:57 ring source-truth order (posts/turnbuckles/ropes corrected
    from source) is follow-up work for the ring lane, not this merge.
30. #259 wave 3b characters, Titan split applied (muse/wave3b-huntbd →
    muse/web-upgrade) — MERGED via Git Data API (26 conflicted files: 18
    IDENTICAL + 4 resolved + 4 ADDADD) merge commit
    e67f1934b0ac3223e8a153f746a6ce614b1d6fa9. Parents [2765971d, 547d81fc].
    Re-classified after the split lane's commit 547d81fc (the pre-split
    partial work in merge259/ was stale for the 4 split-touched files;
    toolchain resolutions re-verified — SHAs unchanged).
    Resolutions (33 entries: 26 new + 7 resolved):
    - model_sources.json STRUCTURAL (3f8f9036): 78 → 86 chars. 8 new keys
      appended (ABYSS, GREAT_KHALI as-is, canon null/candidate; DAMIAN_PRIEST,
      MATT_HARDY, PENTAGON_JR, ROAD_WARRIOR_ANIMAL, SHANE_MCMAHON as-is;
      CHYNA corrected per Mars's 2026-11-21 Melissa ruling: canon_name null,
      status candidate, bio rewritten — she is her OWN character, Stephanie
      stays Melissa). KIKO_TANAKA = theirs whole (Muta default, Tripo kept
      as attires + legacy_default). RICOCHET = ours' identity/default
      (ricochet_pwg, first-merged-stands) + theirs' 4 Ospreay models/attires
      + bio union; the Aerialist split (Mars 2026-11-21: Ospreay IS The
      Aerialist, Ricochet splits out) is PENDING via the splits lane — both
      halves' models are wired here meanwhile. TITAN/THEORY = ours.
    - HTMLs (39f768ba / 716b45dd): content-dispatched resolver (resolve259.py).
      Library 214 → 232 (+18: KIKO Muta + 17 wave-3b rows), defaults 95 → 103
      (+8: CHYNA/PENTA/ANIMAL/MATT/SHANE/PRIEST/ABYSS/KHALI), brick regen
      (86 chars, KIKO 3 models, RICOCHET 5). KIKO default = Muta (theirs'
      row, matches merged JSON); RICOCHET default = PWG (ours stands).
      Zero new dups (lib dups only the 4 pre-existing, defaults dup only
      MAIME). Src attires-A took ours (theirs == base + one space).
      Edited script blocks node --check OK (5 dist / 4 src).
    - gen_model_wiring.py (e789f49a): R1/R3/R4 ours; NEW_CANON 27 → 32
      (theirs' 5 added; CHYNA EXCLUDED — candidate branch emits her row,
      keeping her in NEW_CANON would double-emit; NOTE added mirroring the
      THE_MIZ note).
    - Toolchain ADDADDs: mcd.py theirs bfbf64c5, texture_glbs.py ours
      9ea21b82 (no entry), pac_unpack.py theirs 64b32af1, verify_gate.py
      splice e54aed7b (theirs + ours' painted-face 75% rule).
    Verified: PR closed+merged, head = e67f1934, all 13 spot-checked SHAs on
    origin (HTMLs, JSON, gen, gate, mcd, texture_glbs, pac_unpack, Abyss /
    Khali / Muta / Ospreay / Shane GLBs). Tree 29,791 → 29,828.
    In-game verification owed (v3 deploy): 8 new characters + KIKO Muta
    default + Ospreay attires. OPEN: Aerialist split (splits lane), Chyna's
    canon name (Mars's call), WAVE3B_CHARACTERS.md stale "NOT PUSHED" line.
31. #275 wave 3b characters, Titan split applied (muse/wave3b-characters →
    muse/web-upgrade) — MERGED via the GitHub merge endpoint (mergeable,
    unstable; 14 files, +6,739/−2) merge commit
    1d016530fb1a4ef74b12703414fa677df66b14d5. Parents [e67f1934, 7d9fe156].
    the-titan.md rewritten (pre-3b models), abyss.md + great-khali.md new,
    registry split (15 wrestlers, 1,244 moves).
    Verified: PR closed+merged, head = 1d016530, abyss.md = 97244424,
    great-khali.md = b04e924a, the-titan.md = 6fefa77a. Tree 29,828 → 29,842.
32. #224 2K26 jtable decode (muse/jtable-decode-run → muse/web-upgrade) —
    MERGED via Git Data API (2 ADDADD conflicts, both take-theirs) merge
    commit b44ef25d5a51faf0985f1a4cc6bc87aaa0f9d720. Parents [1d016530,
    6133a307]. 54/54 jtables decoded, 14,440 parts.
    Resolutions (8 entries: 6 new + 2 theirs): README.md = theirs 02dc6449
    (ours + gate-cleared update + run record); decode_jtables.py = theirs
    623635b7 (all 15 of ours' functions + 2 new; the old root_vector failed
    on all 54 tables, theirs scans every root field; the old name-guessing
    emit-ts is superseded by field-map pins + ID-only entries — jtables
    carry no names). No ours-only content was lost.
    Verified: PR closed+merged, head = b44ef25d, all 5 spot-checked SHAs on
    origin (doc a5bb1ef6, parts.ts 30cdbd70, README 02dc6449, decoder
    623635b7, survey 62b8cdeb). Tree 29,842 → 29,848.
33. #231 AnimIT 2K26 clips v3 (muse/animit-k26-clips → muse/web-upgrade) —
    MERGED via Git Data API (4 ADDADD conflicts, all take-theirs) merge
    commit 39a4ac41c5315a7bc56abc8bde97799b6d18ff56. Parents [b44ef25d,
    b81e119a]. 97 clips landed; bf03 follow-up: 151 clip files, 11,343
    records (v3 supersedes #169 v2).
    Resolutions (122 entries: 118 new + 4 theirs): clip-catalog = theirs
    cf01c054 (ours' 147 files all present byte-identical + 4 bf03 files;
    fileCount 147→151, totalRecords 8,015→11,343); linkage-index = theirs
    7e957daf (only counts differ); move-clip-linkage = theirs f92de02e
    (8,167 move_ids, 738 differ ONLY in clip_files/status/clips — all
    upgrades file-known → verified, ZERO lossy changes); nonmove-motion-
    clips = theirs b3200c3f (ours + 6 motion_ids, 0 differing values).
    Verified: PR closed+merged, head = 39a4ac41, all 4 JSON SHAs on origin.
    Tree 29,848 → 29,970. NOTE: clips still not seen moving in Bannon
    (AnimIT 166-joint vs universal 175-joint mapping unresolved — Toxin
    lane owns it).
34. #287 main→web-upgrade port: engine (muse/port-238-engine →
    muse/web-upgrade) — MERGED via the GitHub merge endpoint (mergeable,
    unstable; 2 files, +236/−36) merge commit
    131f0d7177bb6b0042a4c36c060967acb72fa77a. Parents [39a4ac41, cfb15dba].
    Carries #238's phone playtest fixes: real-time match, phone-sized crowd,
    START reachable, clip-fit, camera clear. Port lane's 3-way engine merge
    (91 hunks auto, 2 hand-resolved, zero content lost either side).
    Verified: PR closed+merged, head = 131f0d71, HTMLs = d6f5cc29 /
    f83d31cb; spot-checked the merged dist blob — library 232, defaults 103,
    ABYSS + KIKO Muta defaults present, brick 86 chars, RING_2K ×8, 0
    markers. Tree unchanged (29,970). NOTE: `node scripts/build_web.cjs
    --check` still fails PRE-EXISTING (2 drift hunks) — reconcile owns it.
35. #280 main→web-upgrade port: systems (muse/port-main-systems →
    muse/web-upgrade) — MERGED via the GitHub merge endpoint (mergeable,
    unstable; 55 files) merge commit a38016ffa85376f8f773fa3c474e015e5ff2e6eb.
    Parents [131f0d71, 455d7486]. Verified: PR closed+merged, head =
    a38016ff. Tree 29,970 → 30,008.
36. #281 main→web-upgrade port: moves-b (muse/port-main-studies →
    muse/web-upgrade) — MERGED via the GitHub merge endpoint (mergeable,
    unstable; 1,340 files) merge commit
    217406bb82ca9bd08f4de24ba4fda8a9a3222158. Parents [a38016ff, 74483e70].
    Verified: PR closed+merged, head = 217406bb.
37. #282 main→web-upgrade port: moves-a (muse/port-main-movesets →
    muse/web-upgrade) — MERGED via the GitHub merge endpoint (mergeable,
    unstable; 410 files) merge commit b170d06e8e8b1c7d09f7c80ed68071754590ad0b.
    Parents [217406bb, 46b7afa9]. Verified: PR closed+merged, head = b170d06e.
38. #284 main→web-upgrade port: bios (muse/port-main-bios-canon →
    muse/web-upgrade) — MERGED via the GitHub merge endpoint (mergeable,
    unstable; 504 files) merge commit 7d845f0ce8b8fa0d13739e0bea97589fe2e5543e.
    Parents [b170d06e, 2d508d0a]. Verified: PR closed+merged, head = 7d845f0c.
39. #285 main→web-upgrade port: residual #238 (muse/port-238-residual →
    muse/web-upgrade) — MERGED via the GitHub merge endpoint (mergeable,
    unstable; 1,417 files) merge commit
    07efdcf27a2738d214d8bf16b514cc87bfc1dbae. Parents [7d845f0c, b4f384ae].
    Verified: PR closed+merged, head = 07efdcf2. Tree 30,008 → 33,771
    (+3,763 across #281/#282/#284/#285). PORT BATCH COMPLETE: all 6 port
    PRs merged (#280–#285 + #287); all 37 stranded main PRs now on
    web-upgrade.
40. #279 disk landing: packs (muse/disk-clear-c-packs → muse/web-upgrade) —
    MERGED via the GitHub merge endpoint (mergeable, unstable; 1,220 files,
    2K19 .pac sources, 5 commits) merge commit
    9270efa3357038cf6f2ca34fa471ece89b5805fe. Parents [07efdcf2, b6ddd661].
    Verified: PR closed+merged, head = 9270efa3. NOTE: the same packs also
    landed as WWE-2k-repo PR #1 (other repo — flagged to the parent, not
    this queue's merge).
41. #277 bannon-upgrade: NO CAPS change (muse/web-upgrade-no-caps →
    muse/web-upgrade) — MERGED via the GitHub merge endpoint (mergeable,
    unstable; 3 files) merge commit 17715d719a4c52b23c6f63d8f6b7105eb3f6067e.
    Parents [9270efa3, dc5d761c]. Verified: PR closed+merged, head =
    17715d71. Tree 33,771 → 35,028 (+1,257 across #279 + #277).
42. #218 2K26 arenas (muse/bannon-arenas-2k26 → muse/web-upgrade) — MERGED
    via Git Data API (61 conflicts: 57 IDENTICAL images + 3 clean merges +
    1 resolved) merge commit d19aa157eef6cb3e66c883abab7f2dfa6ff58659.
    Parents [17715d71, 3fc91f86]. Merge-base e3cec610 (not 2bf2c80e).
    18 arena presets + show branding.
    Resolutions (283 entries: 55 new + 224 clean + 4 resolved): dist HTML
    merged CLEAN (87140af8 — verified on the blob: library 232, defaults
    103, brick 86, ARENA_PRESETS ×51, 1 APPEARANCE block, 0 markers);
    docs/2K26_SHOWS.md clean (5494b2cd); capture_2k_arenas.cjs clean
    (c8fbbe9e, node --check OK); src HTML resolved all-ours (648cd2ff):
    C1 SkeletonUtils+Kaykit, C2 empty (theirs' 2,085-line APPEARANCE block
    is byte-identical to the copy already at 65885+ — taking it would
    duplicate the block), C3 studio close. Src verified: 1 APPEARANCE
    block, ropes comment + SkeletonUtils present, library 232, defaults
    103, brick 86.
    Verified: PR closed+merged, head = d19aa157, all 4 SHAs on origin.
    Tree 35,028 → 35,084. NOTE: live in-game arena screenshots still owed
    (5 failed boots / 6 failed captures at PR time).
43. #256 VM sweep C1 (muse/vm-sweep-c1-evidence-2026-11-21 →
    muse/web-upgrade) — MERGED via Git Data API (1 ADDADD conflict, take-
    ours) merge commit c2d6ab306da33d7a205dc9b0ff9cefa7201cfda1. Parents
    [d19aa157, 9fa66ceb]. Easymoves handoff + gamefeel/playtest evidence.
    Resolutions (182 entries, all new): the handoff doc
    docs/handoff/web-upgrade-easymoves.md = OURS (c947a0ef, 621 lines —
    the 2026-11-20 UNBOUNDING update; theirs is the older 2026-11-19
    384-line version, fully subsumed: same sections, older numbers, no
    unique content; ours carries theirs' "16/20 PASS" as V1 numbers +
    the yaw/Z-hinge root cause + the FRAME VERDICTS section). No entry
    needed for the doc.
    Verified: PR closed+merged, head = c2d6ab30, handoff doc = c947a0ef
    on origin. Tree 35,084 → 35,287.
44. #291 showcase match Toxin vs Locomotive
    (muse/showcase-toxin-locomotive → muse/web-upgrade) — MERGED via the
    GitHub merge endpoint (mergeable; 12 files) merge commit
    d9c00a1bb13e5ec9ff413094a73930d2eeb2974d. Parents [c2d6ab30,
    4dd9a597]. 5 new modules (perf_boot/match/frame, facepaint v2.0.0
    contact-driven, bannon_showcase_match + pin/sub finish hooks),
    manifest, hand-spliced dist HTML, 5 docs.
    Verified: PR closed+merged, head = d9c00a1b; modules
    bannon_showcase_match.js 02b1419e, facepaint.js 4c564baa,
    perf_boot.js 32f5d5c8, perf_frame.js 6e615492, perf_match.js
    08fce6c8, manifest 48fc7468, dist 903651bd — all confirmed on
    origin. Dist spot-check: 0 conflict markers, showcase brick 0→10,
    facepaint 12→30, library 240 / defaults 104 IDENTICAL to the
    pre-merge dist (c2d6ab30) — #291 introduced ZERO library/default
    changes. model_sources.json characters = 86. NOTE: JAGER has TWO
    CHAR_MODEL_DEFAULTS rows (like MAIME) — pre-existing at c2d6ab30,
    not introduced by #291; reconcile owns the dupe cleanup. Tree
    35,287 → 35,298. RUNTIME BLOCKER (not a merge blocker — movement
    lane owns it): the match FREEZES ~11s after the bell — Rapier
    `recursive use of an object…` then `memory access out of bounds`
    on fighter contact; no-contact run had ZERO errors. #269 gates the
    live v3 showcase button.
45. #264 2K skinning fix (muse/2k-skinning-fix → muse/web-upgrade) —
    MERGED via Git Data API (7 conflicts) merge commit
    60a89fbc858739c809ca484d02bef52843465418. Parents [d9c00a1b,
    a7e06bb5]. Merge-base 654a80e5. 28 entries (18 new + 3 clean + 7
    resolved). The canonical converter fix: bone rest Eulers are ZYX
    (converter read XYZ — every 2K skeleton was scrambled), pal>512
    skin drop fixed (guard now pal > len(self.bones)), top-4 weight
    truncation fixed by parent-redistribution, 2K bone map in the
    engine (2K models matched ZERO bones before).
    Resolutions: both HTMLs clean-merged via merge-file (dist
    5e94468e: SHOWCASE 10 + RIG_MAP 1 + facepaint 30, 0 markers; src
    7dadf74b); mcd.py take-theirs (75c3309d — theirs contains ours'
    0xFFFF sentinel block verbatim + the len(bones) guard);
    texture_glbs.py union (2f5fcacc — WORK ours/wave3g, HAIR_COLOR
    union + theirs' aj_styles/the_miz/karl_anderson, ric_flair keeps
    OURS' (0.78,0.62,0.35) Starrcade-'87 value, TEXTURE_ALIASES +
    FLAT_COLOR ours-superset); verify_gate.py union (a2f6496f — A7
    collision reconciled: 3b's A7 SKINNING holds the number, the
    skinning lane's check renumbered to A8 SKIN COMPLETE with its log
    keys + both checks called; body_name union incl. m_tights);
    AJ Styles + Flair Clash GLBs take-theirs (re-converted: AJ
    5.7M→6.7M B, skins restored; Flair same size, euler values fixed).
    All 3 resolved .py files py_compile-clean, 0 markers.
    Verified: PR closed+merged, head = 60a89fbc, all 28 entries match
    origin blobs. Tree 35,298 → 35,316. NOTE: #262's 3e A7 still to
    reconcile at its merge (third independent A7). Owed: fixed models
    seen in a real match (v3 deploy).
46. #296 wave 3i NXT / early-career (muse/wave3i-nxt → muse/web-upgrade)
    — MERGED via Git Data API (4 conflicts) merge commit
    b740b8b46efdb1f2914d2aeb47769cbcdb80be89. Parents [60a89fbc,
    68df28ac]. Merge-base d9c00a1b. 114 entries (107 new + 3 clean + 4
    resolved). 31 models, 8 NEW characters (Husky Harris, Ryback, Skip
    Sheffield, Bray Wyatt, The Fiend, Luke Harper, Brodie Lee, Trevor
    Lee); Finn Demon '20 + Big E '12 as free-slot alts, defaults
    unchanged. model_sources 86→94 chars.
    Resolutions: both HTMLs clean-merged via merge-file (dist
    481b5333: library 240→270, defaults 104→112, RIG_MAP 1 kept,
    SHOWCASE 10, 0 markers; src 99dbb096); mcd.py hand-resolved
    (6f8cc47f — palette guard keeps #264's len(self.bones), subsuming
    3i's 2000 cap, with 3i's Bray Joe 2013 evidence folded into the
    comment; BONE-variant detection + R8 fallback kept);
    texture_glbs.py HAIR_COLOR union (938b18ce — 3b + 3c entries).
    NOTE: first api_merge attempt failed (short 8-char PR-head SHA —
    API needs full 40 chars); orphan tree 1dbdbba8 created, no ref
    moved; retry with the full SHA succeeded (same tree SHA).
    Verified: PR closed+merged, head = b740b8b4, all 114 entries match
    origin blobs. Tree 35,316 → 35,423.
47. #265 wave 3f (muse/wave3f-lane4 → muse/web-upgrade) — MERGED via Git
    Data API (27 conflicts) merge commit
    cd3dd936d007436ec08d1aa3894621297cd19c2d. Parents [b740b8b4,
    bc49d8ad]. Merge-base 2bf2c80e. 52 entries (47 new + 5 resolved).
    28 GLBs: Bret Hart → Hitman ×2 (WM12 '96 default), Goldberg → Bill
    Dozer (ONE attire — slots 104+110 byte-identical), Shane KOTR '99 →
    Sam Kennedy (6th model, library-only, 4-slot cap), Edge → Razor ×24
    (Edge '00 default). model_sources 94→96 chars. NEW_CANON 32→34
    (BRET_HART, GOLDBERG; SHANE_MCMAHON + EDGE already in ours).
    Resolutions: both HTMLs resolved via resolve265.py with a 3-way
    STRUCTURAL rebuild of MODEL_LIBRARY / CHAR_MODEL_DEFAULTS /
    CHAR_ALT_MODELS (dist 38a9f914, src fc867bbc): library 258→286 pairs
    (+28 genuinely-new 3f rows; 38 stale base-era rows NOT resurrected;
    4 pre-existing dupes preserved, 0 new); defaults 106→108 (BRET_HART,
    GOLDBERG new; EDGE flips to edge_00_default per the placeholder rule;
    SHANE keeps WM Xv); alts 47→49 (BRET_HART, EDGE). model_sources.json
    (bb773da1): EDGE default flips Rated RKO → Edge '00 (25 models),
    SHANE keeps WM Xv + KOTR '99 6th model; serialization
    json.dumps(indent=2, ensure_ascii=False) byte-identical (RONYE
    escapes normalized by #296 — 0 \\u escapes in the file).
    gen_model_wiring.py (382930f9): NEW_CANON union 34.
    texture_glbs.py (ce2eb2fe): ours + 3f HAIR_COLOR entries (bret_hart,
    goldberg, shane_mcmahon). Other 5 ADDADDs take-ours whole (ours
    subsumes theirs in every case); 17 conflicts identical. Brick 96
    chars / 96 heights; RIG_MAP 1, SHOWCASE 10/0, FRONTEND counts
    unchanged, 0 markers.
    NOTE: the #259-style per-conflict HTML dispatch was REPLACED
    mid-merge — it introduced 28 duplicate library pairs (the two sides
    regenerated the library in different orders, so rows landed in both
    text segments and conflict sides). A splice-order bug in the first
    structural-rebuild run corrupted the dist (sections are NOT in
    lib<defs<alts order in the dist — alts is first); fixed by splicing
    latest-first by actual span position. Both bugs are now documented in
    AGENTS.md.
    Verified: PR closed+merged, head = cd3dd936, all 52 entries match
    origin blobs; model_sources.json on origin: 96 chars, EDGE =
    edge_00_default (25 models), SHANE = shane_wm_xv (6 models).
    Tree 35,423 → 35,489.
48. #303 movement v1.0.11 brick (muse/web-upgrade-movement →
    muse/web-upgrade) — MERGED via Git Data API (2 conflicts, both
    clean-merged via merge-file) merge commit
    90203e41f13f2c016db6e459cdeedc252af7f120. Parents [cd3dd936,
    fb4cad30]. Merge-base b740b8b4. 2 entries. Brick only: +1,368 lines
    per HTML, +2,736/−0 total; VM-verified 4/4 CLEAN (fighters get up
    5.4s before the bell vs 13s after on v1.0.9).
    Resolutions: both HTMLs clean-merged (dist 1fcfe58a, src 6b2a14ea;
    local git hash-object matches both blob SHAs). Verified in the
    merged files: v1.0.11 brick present (4 mentions, 15 BANNON_MOVEMENT,
    matching theirs exactly); #265 content intact (library 286 pairs,
    defaults 108, alts 49, EDGE=edge_00_default, brick 96 chars);
    0 markers.
    LINE-OF-RECORD CALL: the v1.0.11 incremental line is the record.
    #273's own BANNON_MOVEMENT.js (1,112-line full replacement) must
    FOLD v1.0.11's balance+rootFF changes in at ITS merge — landing both
    blindly would double-drive bodies. Do not let #273 clobber this
    brick.
    Verified: PR closed+merged, head = 90203e41, 2/2 entries match
    origin blobs. Tree 35,489 (no new files).
49. #266 crowd — real-body factory (muse/web-upgrade-2kcrowd-real →
    muse/web-upgrade) — MERGED via Git Data API (3 conflicts) merge
    commit 9678efb7199d2abb8b86d848c15a6de08dd4c40c. Parents [90203e41,
    758413ba]. Merge-base e49bde1b. 14 entries (11 new + 3 resolved).
    C_00 (child) textured GLB + BANNON_CROWD_2K_REAL brick as opt-in
    '2k-real' preview (1 of 14 bodies); SUPERSEDES #177 — do NOT merge
    #177.
    Resolutions (resolve266.py): the #266 brick carries #177's system
    verbatim + the real-model factory, but the branch appended it at the
    tail WITHOUT removing base's #177 brick — a naive concat would load
    the crowd system twice and the new brick's guard would refuse to
    install. So the BRICK itself was 3-way merged (theirs-new as
    current, base as base, ours as other; clean): 1,044 base + 355
    266-new + 23 ours-phone = 1,422 lines — ours' #287 phone fixes
    (device quality, hard-cam wedge, phone triangle budget) PRESERVED
    inside the new brick. Tail conflict resolved ours-only; the merged
    brick replaced the #177 brick span in place (dist 554df4af, src
    7a8ebab8). HANDOFF (65d7a421): ours' sections + theirs' crowd
    section. Verified in the resolved files: exactly 1 crowd header,
    SEAT_POSE/BODY REGISTRY/C_00 present, all 3 phone fixes present,
    RING_2K + v1.0.11 + SHOWCASE intact, library 286 / defaults 108 /
    alts 49 / brick 96 unchanged, 0 markers.
    Verified: PR closed+merged, head = 9678efb7, 14/14 entries match
    origin blobs. Tree 35,489 → 35,502.
50. #283 crowd faces (muse/web-upgrade-2kcrowd-faces →
    muse/web-upgrade) — MERGED via Git Data API merge commit
    5d7cd5e42f53a7ed4fa07a43944d751c2183bc6a. Parents [9678efb7,
    4082e85f]. Merge-base 758413ba (#266's head — the branch stacks on
    #266; compare confirmed ahead_by 1, the single face commit).
    84 entries (72 new + 12 clean). Real 2K26 head textures for all 14
    Audience bodies (64 .dds: color + normal, most _h1, Man _h2) +
    faced C_00 (78d4dfc9) + docs/evidence/tools.
    The 3 classify "conflicts" (both HTMLs + HANDOFF) took OURS with no
    entries: #283's commit doesn't touch those files at all (compare's
    75 files contain no HTMLs/HANDOFF) — the conflict flag is an
    artifact of the stacked PR + the #266 brick-merge resolutions
    differing from the branch. Verified on origin: dist still 554df4af,
    src still 7a8ebab8, faced C_00 78d4dfc9, C_00_h0_color.dds present.
    Verified: PR closed+merged, head = 5d7cd5e4, 84/84 entries match
    origin blobs. Tree 35,502 → 35,604.
51. #268 body-morph unlock (muse/body-morph-unlock → muse/web-upgrade)
    — MERGED via Git Data API (6 conflicts) merge commit
    f74d7506aef7b19f1573830de16b0348fb10f10d. Parents [5d7cd5e4,
    e902e755]. Merge-base 7bd60afd. 38 entries (35 new + 3 resolved).
    BANNON_BODY_MORPHS brick (donor-blend presets, runtime hair swap,
    12 2K26 regions) + Melissa Kennedy (Stephanie 2002 body-morphed
    toward Chyna @ 0.7, chyna_build default; blend + hairswap attires)
    + cap removals (layers 60 → ∞, images 96 → 2,000).
    Resolutions: both HTMLs clean-merged via merge-file (the brick
    append aligned), then a post-pass (resolve268_html.py) fixed two
    gaps the lane left — MELISSA had a default row but ZERO library
    rows (only MDICKIE lacks them), so the 3 rows were added
    (Chyna Build / Stephanie→Chyna Blend / Chyna Hair); and the brick
    was regenerated from the merged 97-char JSON (96 → 97 chars, 97
    heights, MELISSA 1.926 m). model_sources.json resolved
    structurally (resolve268.py): ours + MELISSA_KENNEDY appended at
    the end (the file is in historical append order, NOT sorted); the 7
    shared differing keys all keep ours (base-era theirs). The 3
    tsx/ts conflicts were IDENTICAL to web-upgrade (cap removals
    already in via another PR) — no entries. Verified in the resolved
    files: lib 289 / defs 109 / alts 49, brick 97/97, BODY_MORPHS 8,
    CROWD_2K_REAL + v1.0.11 + SHOWCASE intact, 4 pre-existing lib
    dupes only, 0 markers.
    FLAG (for #262's merge): MELISSA_KENNEDY lands as its own key.
    #262 carries STEPHANIE_MCMAHON — once both are in there are two
    keys for one character. Likely resolution: STEPHANIE_MCMAHON as
    the Melissa slot with the morphed GLB as default; reconcile at
    #262 (escalate if unsure — do not guess).
    Verified: PR closed+merged, head = f74d7506, 38/38 entries match
    origin blobs; model_sources.json on origin: 97 chars, MELISSA
    default = chyna_build (3 models). Tree 35,604 → 35,643.
52. #271 disk-clear mod files (muse/disk-clear-local → muse/web-upgrade)
    — MERGED via Git Data API merge commit
    3948aa6358035ce7d1d1d99d2004650d51b7c201. Parents [f74d7506,
    600dca35]. Merge-base 2bf2c80e (the branch point — 10 batch commits
    on the pre-integration head; the PR's declared base e49bde1b is
    WRONG). 210 entries, all new, 0 conflicts. 161 community mod
    downloads (6.13 GB, split ≤100 MB) + manifests/logs/reassemble.sh
    under lanes/mod-content-hunt/downloads/.
    CAUTION (for the record): the first classification used the PR's
    declared base e49bde1b and showed −15,697 "removed" files — a
    phantom: those files postdate the branch point (#220/#221 added
    them after 2bf2c80e), the lane deleted nothing. The GitHub
    endpoint merge would have been safe (true merge-base, purely
    additive diff) but cannot generate the diff (422, too long) — the
    Data API path was used. NEVER merge a PR whose declared base
    disagrees with its branch point without checking the commit
    history first.
    Verified: PR closed+merged, head = 3948aa63, 210/210 entries
    match origin blobs; 210 files under lanes/mod-content-hunt/
    downloads/, MANIFEST.tsv present. Tree 35,643 → 35,918.
53. #267 disk-clear-C records (muse/disk-clear-c-records →
    muse/web-upgrade) — MERGED via Git Data API merge commit
    c32ab70faddd5ff32a63acf82ff3a78aac0e8628. Parents [3948aa63,
    20f33ad6]. Merge-base 654a80e5 (via compare — the PR's declared
    base 7bd60afd is wrong again; see #271's note). 475 entries, all
    new, 0 conflicts. Disk-clear-C clearance records + manifests.
    Tree-diff cross-check confirmed classify exactly (+475 ~0 −0).
    Verified: PR closed+merged, head = c32ab70f, 475/475 entries
    match origin blobs. Tree 35,918 → 36,405.
54. #278 movesets 2K26-first (muse/movesets-2k26-first →
    muse/web-upgrade) — MERGED via Git Data API merge commit
    a623be0c702f2a36520a607b8abfe556363fe8d2. Parents [c32ab70f,
    e99d71ec]. Merge-base 25eb65fb. 6 entries, all new, 0 conflicts.
    Moveset priority ordering (2K26 front, other games' moves as
    switchable options, procedural last): moveset_2k26_index.json
    (33 chars), moveset_209_2k26.json, moveset_priority.json, builder
    + 2 docs. NOTE: does NOT clear the creator PENDING flag (driven
    by k26_landed, false for all 7 — clears only when the arcade side
    lands the real 66 MB library + flips k26_landed + redeploys).
    Verified: PR closed+merged, head = a623be0c, 6/6 entries match
    origin blobs. Tree 36,405 → 36,412.
55. #288 moveset index gap (muse/moveset-index-gap →
    muse/web-upgrade) — MERGED via Git Data API merge commit
    1c334552c91c89e1c135c3d33175dd38c1c06300. Parents [a623be0c,
    90cbc4e8]. Merge-base e99d71ec (#278's head — stacks on #278).
    1 entry. Adds Nakamura (630), Tozawa (707), Jamal (1301), D-Lo
    Brown (1328) to moveset_2k26_index.json (33→37 chars, 51→55
    charIds; verified by blob diff: 4 added, 0 removed, 0 changed).
    The other 5 files in the PR's /files list are #278's, already
    identical on web-upgrade — no entries. Does NOT clear the creator
    PENDING flag (k26_landed still false — see #278's note).
    Verified: PR closed+merged, head = 1c334552, 1/1 entries match
    origin blobs. Tree 36,412 (no new files).
56. #290 Algorithm split (muse/canon-split-algorithm →
    muse/web-upgrade) — MERGED via Git Data API merge commit
    bdbb03a2fbeeafc5c4b8034a37f85917af77a582. Parents [1c334552,
    7de503d8]. Merge-base 7d845f0c. 9 entries (3 new docs + 2 clean +
    3 resolved + 1 alias fix). Logan Paul keeps 'The Algorithm'
    (canon), Austin Theory splits out as his own character (canon
    null, 1 model, NOT merged with the roster `theory` entry);
    RICOCHET canon -> null (agrees with #292).
    Resolutions: model_sources.json clean-merged via merge-file
    (cc319166, blob matches merge3 exactly): 97 chars, the 11
    ours-new keys survive, 7 differing keys resolve correctly
    (AUSTIN_THEORY/LOGAN_PAUL/RICOCHET -> theirs; BIG_E/EDGE/
    FINN_BALOR/SHANE_MCMAHON -> ours). Both HTMLs: the single
    conflict was the brick + TH lines — regenerated from the merged
    JSON (resolve290.py); resolved HTMLs differ from ours in exactly
    ONE line each (the brick; TH byte-identical). RICOCHET keeps all
    5 models (Ospreay's 4 intact for #292).
    ALIAS FIX folded in (book-count lane, COUNT.md Wiring Fix):
    canon_model_alias.js 23 -> 26 rows — MOKK_GNARLY -> MATT_HARDY,
    SOMBRA_NEGRA -> DAMIAN_PRIEST, THE_MATADOR -> PENTAGON_JR (new),
    THE_MARINE -> JOHN_CENA replaced by JOHN_FORD -> JOHN_CENA (the
    game key is JOHN_FORD); header updated (LIVE 10 -> 14, FORWARD
    13 -> 12). All 4 target keys verified live with matching
    canon_names; node --check clean. Moves 4 canon characters off
    the procedural list with zero new models.
    Verified: PR closed+merged, head = bdbb03a2, 9/9 entries match
    origin blobs; origin JSON: 97 chars, AUSTIN_THEORY null /
    LOGAN_PAUL 'The Algorithm' / RICOCHET null (5 models). Tree
    36,412 → 36,416.
57. #292 Aerialist split (muse/canon-splits-retarget →
    muse/web-upgrade) — MERGED via Git Data API merge commit
    fb3fc0d7138f9a8810b4a61c48cf86a9e0d76ab4. Parents [bdbb03a2,
    d74d31b3]. Merge-base d19aa157. 13 entries (1 new + 6 clean +
    2 merge3-merged + 4 resolved). Ospreay IS The Aerialist (keyed
    OSPREAY, canon 'The Aerialist', 4 FKR 2K19 models, osprey_default
    default); Ricochet splits out as his own character (canon null,
    PWG only, 1 model). Also fixes the osprey_default.glb orphan
    from #259.
    Resolutions: model_sources.json — the single conflict was
    RICOCHET's bio (take THEIRS — ours describes the pre-split state);
    merged 98 chars, RICOCHET 1 model, OSPREAY 4, all 11 ours-new
    keys survive, re-serializes byte-identical. Both HTMLs (3
    conflicts each): library — take theirs' 4 WILL OSPREAY rows
    (charKey OSPREAY) AND delete ours' 4 'RICOCHET .' osprey rows
    (a later regen had renamed + re-sorted them under RICOCHET; the
    models moved to OSPREAY — leaving them would list the same 4
    GLBs under two characters); defaults — union (ours' 6 + OSPREAY);
    brick + TH regenerated from the merged JSON. gen_model_wiring.py
    — NEW_CANON union (theirs' OSPREAY + NOTE, ours' BRET_HART +
    GOLDBERG; py_compile clean). moveset_sources.json clean-merged
    via merge-file (2a0627a9): BOTH splits present — austin_theory +
    the_algorithm from ours (#290), ricochet (2k26, charId 822) +
    the_aerialist (OWED — 0 moves, no moveset in any held game) +
    chyna from theirs; 18 wrestlers. build_moveset_sources.py
    clean-merged (afec5e0c, py_compile clean).
    Verified in the resolved HTMLs: brick 98 / TH 98, lib 288 (net
    zero: -4 RICOCHET osprey +4 OSPREAY), defs 114 -> 115 (OSPREAY
    only), alts 36 (OSPREAY in, RICOCHET out), PWG row intact, the
    same 4 pre-existing lib dupes only, 0 new dupes. NOTE: these
    absolute counts (288/114/36) are measured with the resolver's
    regexes and differ from the #268 log's (289/109/49) — the
    DELTAS are exact; the absolute figures are a counting-method
    difference, not a loss.
    Verified: PR closed+merged, head = fb3fc0d7, 13/13 entries match
    origin blobs; origin JSON: 98 chars, OSPREAY 'The Aerialist'
    (4 models) / RICOCHET null (1 model). Tree 36,416 → 36,417.
58. #294 No Mercy + 2K19 + WMXIX (muse/pull-nm-2k19 →
    muse/web-upgrade) — MERGED via Git Data API merge commit
    42ade8dd22d2023c6c9695067e637eaa1027904e. Parents [fb3fc0d7,
    b3c4078b]. Merge-base c2d6ab30. 235 entries (232 new + 1 clean +
    2 resolved). Unified supplemental CAW catalog (3,043 parts),
    126 WMXIX wrestler OBJs, NM full-bank manifest (5,787 clips,
    545 converted), 2K19 motion manifest (1,000 .bins), CLIPS_NM_2K19
    + CUSTOMIZE_NM_2K19 bricks. NOTE: the NM .npy clip pack is NOT
    in this PR (held on an execution-risk flag — resumable builder
    at tools/nm-2k19/build_nm_clip_pack.py).
    Resolutions: both HTMLs had a single TAIL conflict — ours'
    BODY_MORPHS brick (272 lines) vs theirs' two bricks (715 lines)
    at the same tail anchor, base empty. Resolved by concat (ours
    first, resolve294.py). Verified in the resolved files: brick 98
    chars, BODY_MORPHS + CLIPS_NM_2K19 + CUSTOMIZE_NM_2K19 present,
    CROWD_2K_REAL + v1.0.11 (x3) + SHOWCASE (dist-only, as in ours)
    intact, 0 markers. The CUSTOMIZE_NM_2K19 providers no-op until
    the CUSTOMIZE engine (#306) merges.
    Verified: PR closed+merged, head = 42ade8dd, 235/235 entries
    match origin blobs. Tree 36,417 → 36,751.
59. #297 Wrestling Empire decompile port (muse/we-decompile-port →
    muse/web-upgrade) — MERGED via Git Data API merge commit
    6ccd27054bc3626f7856aff54885216e4caf1e0b. Parents [42ade8dd,
    4f0505af]. Merge-base 60a89fbc. 14 entries, all new, 0 conflicts.
    Character/Costume/Roster/Match Setup/Progress/World/Atlas/
    SaveData/Select logic ports + WE customize + God Within bridges
    (+7,738/−0).
    Verified: PR closed+merged, head = 6ccd2705, 14/14 entries match
    origin blobs. Tree 36,751 → 36,768.
60. #302 Locomotive perfected (muse/locomotive-perfected →
    muse/web-upgrade) — MERGED via Git Data API merge commit
    234414bf3d0953d104818ef699ac1a4d38961144. Parents [6ccd2705,
    b1002ecc]. Merge-base b740b8b4. 42 entries (37 new + 1 clean +
    4 resolved). FIRST perfected character: 7 attires on 2K26's real
    175-joint rig (named weight transfer from fixed Cody, morph
    targets 448/448 byte-identical), 98/98 real No Mercy moves + 4
    2K26 gap-fillers, match-verified 6/6 on phone conditions. The
    showcase match's Locomotive-model gate is now unblocked. NOTE:
    0/98 clips are converted to Bannon runtime clips yet (source-bank
    IDs; clip-lane follow-up).
    Resolutions: model_sources.json — append-point conflict (ours:
    BRET_HART + GOLDBERG + MELISSA; theirs: LOCOMOTIVE; OSPREAY
    merged cleanly elsewhere). Resolved by concat with a 4-space
    `},` closer (the re-serialization check caught a 2-space first
    attempt — entries sit at indent 4). Merged 99 chars, LOCOMOTIVE
    7 models, default albert_1999, re-serializes byte-identical.
    Both HTMLs — brick + TH regen from the merged JSON (LOCOMOTIVE's
    7 lib rows + def + alts merged cleanly). gen_model_wiring.py —
    NEW_CANON union (OSPREAY + NOTE + BRET_HART/GOLDBERG + LOCOMOTIVE)
    + the `skipped` defaults guard (theirs is a superset of ours —
    both sides made the same `k in by_key` change); the bonemap
    J_Chest/Spine2 guard merged cleanly; py_compile clean.
    Verified in the resolved HTMLs: brick 99 / TH 99, lib 295
    (288 + 7), defs 116, alts 37, same 4 pre-existing lib dupes only.
    Verified: PR closed+merged, head = 234414bf, 42/42 entries match
    origin blobs; 7 Locomotive GLBs on origin; origin JSON: 99 chars.
    Tree 36,768 → 36,806.
61. #269 wave 3h Locomotive (muse/wave3h-bloom → muse/web-upgrade) —
    MERGED via Git Data API merge commit
    28b8d64a08731d16b01168d04828542f6d7b99b9. Parents [234414bf,
    ba9df6d7]. Merge-base 654a80e5. 18 entries (13 new + 4 resolved
    tools + 1 theirs ADDADD). Entrance media (6 .bk2/.wem) +
    converter/tool fixes land; the GLBs + wiring are SUPERSEDED by
    #302 (taken as ours — verified #302's blobs survive on origin).
    Resolutions: both HTMLs + model_sources.json + 7 GLBs = OURS —
    verified #269's JSON changes are LOCOMOTIVE-only (0 existing keys
    changed) and its HTML changes are +7 LOCOMOTIVE lib rows / +1 def
    / +1 alts / 0 removed, all already in ours via #302 (the 7 HTML
    + 18 JSON markers are generated-section alignment noise from the
    diverged base — per-conflict dispatch would have been wrong
    here). mcd.py: c1 theirs (33B doc comment), c2 ours (superset
    _parse_bones — the 3i lane independently built the 33B detection
    plus v22/v23+X/v24x), c3 ours (len(self.bones) guard; theirs
    keeps the pal>512 bug). texture_glbs.py: c1 ours (WORK path),
    c2/c3/c4 unions (locomotive hair color, object1->attire alias,
    3h flat colors). verify_gate.py: c1 theirs (fuller A1 docstring),
    c2 union (theirs' n_joints==0 check + ours' parentage check).
    gen_model_wiring.py: both ours (full NEW_CANON union — theirs
    would wrongly add THE_MIZ, whose row the candidate branch emits;
    resolved blob identical to #302's). jboy_merge_part.py (ADDADD):
    THEIRS wholesale — strict superset, the JOINTS_1 remap fix
    (verified by full diff). texture_jboy_edge.py IDENTICAL. All 5
    resolved/took files py_compile clean.
    Verified: PR closed+merged, head = 28b8d64a, 18/18 entries match
    origin blobs; 6 entrance media files on origin; albert_1999 GLB
    still #302's blob c713b7cf. Tree 36,806 → 36,820.
62. #274 alt-sources (muse/alt-sources → muse/web-upgrade) — MERGED
    via the GitHub endpoint (PUT /pulls/274/merge, merge_method=merge),
    commit 87753af9389878e7cbfe2e267d080e2a277926bd. Parents
    [28b8d64a, 73af69b3]. Merge-base 2bf2c80e (same pre-integration
    branch point as #271; declared base unverified — the commit
    history shows 33 batch commits on 2bf2c80e). 32,586 files, all
    new, 0 changed, 0 removed, 0 conflicts (32,576 under
    alt-sources/ — FirePro, Human Fall Flat, Gang Beasts, TRAUMA,
    Toribash, 2K19, Red Faction Guerrilla, 2K22 — + 10 docs under
    docs/tools/alt-sources-push/).
    MERGE-PATH LESSON (record for future huge PRs): the Data API
    tree build CANNOT do this size — 8,000-entry batches 502, 1,000
    502, 400-entry batches start OK then 422-timeout ("input too
    large... build the tree incrementally, or build the commits in a
    local clone"). A blob:none local clone + read-tree -m ALSO
    failed: lazy promisor fetching ran 61 min then died on a
    disconnect. What worked: the ENDPOINT merge — first attempt 502,
    RETRY SUCCEEDED (mergeable=true by then). For merges >~10k
    files: use the endpoint merge and retry once on 502.
    VERIFICATION CAVEAT: the recursive tree API TRUNCATES at ~53,869
    entries (truncated:true) — the merged tree has ~73k entries, so
    a full-tree verification fetch is IMPOSSIBLE via that endpoint.
    Verified instead: PR closed+merged, head = 87753af9, parents
    correct; the truncated fetch confirmed 32,576/32,586 entries
    (the 10 "missing" were past the truncation cut — all 10 docs
    files confirmed individually via the contents API with exact
    SHAs); engine dist still e1e65338, model_sources.json still
    181284e5. TSV rebuilt INCREMENTALLY (old TSV + PR-head entries:
    blobs unioned, new-dir trees taken from the PR head, docs/ +
    docs/tools/ SHAs fetched from the merged tree — directory tree
    SHAs are NOT unionable, only blobs are; 296 shared paths differ
    because web-upgrade changed them post-branch-point, PR untouched
    — kept ours). Tree 36,820 → 73,249.
63. #316 freeze fix (muse/freeze-fix-rapier-step → muse/web-upgrade) —
    MERGED via Git Data API merge commit
    d4e67a2b306578915685b33405c7a23cd419083b. Parents [87753af9,
    c0eac8e1]. Merge-base 28b8d64a. 2 entries, both clean. Exactly
    ONE line per engine file: the w.step() call inside BPHYS.step
    wrapped in try/catch (count throws, log first 3, drop time debt,
    break substep loop) — the proven showcase-freeze mechanism
    (throw in world.step() kills Fighter.update for the frame;
    recurring = permanent freeze). Splice, not rebuild (BPHYS
    inlined byte-identically; a rebuild would pull in ~2,920 lines
    of pre-existing src/dist drift). Blobs match the PR body exactly
    (dist 5e50f796, src fb300a2a).
    NOTE: api_merge.py's merged-flag assertion FALSE-FAILED — the
    ref updated fine but GitHub's merged flag lagged ~15s; re-check
    after a delay before treating it as a failed merge. Also NOTE:
    the 2-entry tree build succeeded on the 73k-entry tree — the
    #274 timeouts were about ENTRY COUNT per call, not total tree
    size; small merges are unaffected.
    Verified: PR closed+merged, head = d4e67a2b, both blobs on
    origin with exact SHAs. Tree 73,249 (no new files).
64. #262 wave 3e (muse/wave3e-huntb → muse/web-upgrade) — MERGED via
    Git Data API merge commit
    385f624d22972b910335b9b9d15535ed1d06f1b5. Parents [d4e67a2b,
    c9f53250]. Merge-base 2bf2c80e (the declared base 63446939 is
    WRONG again — the branch is 3 commits on the pre-integration
    head). 18 entries (12 new + 6 resolved). Jeff Hardy (Jett
    Gnarly), Lita (Luna), Road Dogg (The Dogg), Stephanie McMahon
    (Melissa Kennedy), Triple H (Triple X) — 6 GLBs + wiring.
    Resolutions: model_sources.json STRUCTURAL (ours 99 + theirs' 5
    appended in theirs' order = 104; theirs changes 0 existing keys;
    tail-only diff; re-serializes byte-identical). Both HTMLs:
    section conflicts -> ours placeholder, then the #265 3-way
    STRUCTURAL rebuild (library order diverges) + brick/TH regen
    (104/104); lib 300->306 (+6), defs 112->117 (+5), alts 52->53
    (+1 STEPHANIE), dupes 4->4 (same pre-existing). Dist c6 (89-line
    IIFE region) -> ours (brick lives outside it); src c6 comment
    count -> ours (44); src c7 -> ours' Originals comment + regen.
    gen_model_wiring.py: c1/c3/c4/c5 ours, c2 NEW_CANON UNION
    (36 + 5 wave-3e = 41; all 5 are status canon with imported
    defaults; THE_MIZ/CHYNA/VINCE_M/MELISSA correctly stay out).
    mcd.py (ADDADD): OURS + theirs' 3e skin_remainder<0 guard —
    verified ours' v24 parser reads the SAME skeleton bytes as
    theirs' Variant B (idx/par/pos/rot offsets align; the layouts
    are a 4-byte shift of one stream; only the flags field differs
    by one record). mcd2glb.py: OURS wholesale (entire diff is
    #264's ZYX + redistribution vs pre-#264 code). texture_glbs.py:
    OURS + 3e hair colors (5) + ":skinned" strip + head2_color
    caruncle fallback + double-dot rstrip + combinations startswith.
    verify_gate.py: OURS wholesale — 3e's A7 IS ours' A8
    (check_skin_complete, identical logic); 3e's joints-range/
    zero-weight content is subsumed by ours' A1 (all JOINTS_* sets
    + n_joints==0 + parentage). The three-A7 reconciliation is
    COMPLETE: 3b's A7 holds the number, A8 == 3e's A7.
    dds_load.py IDENTICAL. All 3 resolved .py files py_compile clean.
    MELISSA / STEPHANIE — ESCALATED, NOT GUESSED (per the brief):
    both keys coexist (MELISSA_KENNEDY default chyna_build,
    STEPHANIE_MCMAHON default raw_2002, both canon_name "Melissa
    Kennedy" — a duplicate canon_name, flagged). The WIRING_NOTE
    default pointer was NOT applied: MELISSA_KENNEDY is an
    established ROSTER character (base-era _addChar, canon:true,
    THE PINK SLIP finisher, Administration + Degenerates
    memberships) while STEPHANIE_MCMAHON has NO _addChar anywhere,
    so deleting the MELISSA key would re-key roster/finisher/
    faction definitions on an inference, and the WIRING_NOTE's
    reading (Stephanie stays her own character) contradicts the
    "one slot" reading. Mars's call.
    FLAG (DLC lane): the 6 GLBs were converted with the PRE-#264
    converter (XYZ euler bug — bind pose fine, poses scrambled).
    Re-convert with the fixed converter is OWED as follow-up (3e
    sources are on disk in ~/workspace/joemashups-convert-wave3e/
    extracted/); NOT done in this merge — same defect class as all
    other pre-#264 waves (2/3a/3c/3d/3f/3g), which needs a dedicated
    re-conversion wave, not a merge-time block on #262 alone.
    Verified: PR closed+merged (merged flag lagged ~20s again),
    head = 385f624d, 18/18 entries match origin blobs via a
    top-down tree walk (the recursive tree API truncates past
    ~53,869 entries — the walk is the verification method for big
    trees now). TSV updated incrementally (73,249 -> 73,266).
65. #251 wave 3d (muse/wave3d-followup → muse/web-upgrade) — MERGED via
    Git Data API merge commit
    33c016b38073c36f85539b5770f9fe7b9f841026. Parents [385f624d,
    c92da918]. Merge-base 2bf2c80e (declared base correct this time
    — 2 commits on the pre-integration head). 43 entries (37 new +
    6 resolved). Gorgon x6, Benoit x20, Miz '26 x2, Funk, Gallows,
    Farooq, Bradshaw — 32 GLBs + wiring.
    Resolutions: model_sources.json STRUCTURAL (ours 104 + theirs'
    6 new keys appended in theirs' order = 110; theirs changes 0
    existing keys vs base). THE_MIZ MERGED per Mars's ruling
    (2026-11-21 ~17:20): '09 (the_miz_default.glb) STAYS the
    default — default + faction + target_height from OURS,
    model_sources = ours' 1 + theirs' 2, attires ring1='09,
    entrance1='26, ring2='26-notcursed (theirs' ring1 moved to
    ring2); bio = ours' + a '26 clause recording the ruling
    (theirs' bio's "default is Mars's call" note is stale — Mars
    has ruled). Both HTMLs: section conflicts -> ours placeholder,
    then the #265 3-way STRUCTURAL rebuild + brick/TH regen
    (110/110); lib 306->338 (+32), defs 117->123 (+6), alts 53->56
    (+3), dupes 4->4 (identical sets — NOTE: the first dupe check
    false-failed because it compared set-built LISTS, whose order
    is nondeterministic; compare SETS). THE_MIZ's alts row
    REGENERATED from the merged entry by the generator's own
    alt_entries rule (entrance1 + ring2) — theirs' row was buggy
    (TWO items both id'd THE_MIZ_entrance1, the notcursed one
    mislabeled) and would have been wrong either way (in theirs'
    JSON the '26-notcursed was the default, so their row lists
    only entrance1). gen_model_wiring.py: c1 ours (every theirs
    line is in ours), c2 NEW_CANON UNION 41 + 5 canon = 46
    (BRADSHAW, CHRIS_BENOIT, FAROOQ, GORGON, LUKE_GALLOWS) —
    THE_MIZ + TERRY_FUNK are CANDIDATES and stay OUT of NEW_CANON
    (the candidate branch emits their rows — the THE_MIZ
    precedent; the 3d lane put them in NEW_CANON and got duplicate
    rows), c3 ours + the 3d dict.fromkeys dedupe (comment corrected
    to the merged state), c4 ours (#264 bonemap block), c5 ours
    (separator-preserving brick replacement). mcd.py: OURS
    wholesale (theirs is the older 32B-fixed variant with the
    pal>512 bug, no cap/guard/BLENDINDICES/BONE-variant detection).
    mcd2glb.py: OURS wholesale (entire diff is #264's ZYX +
    redistribution vs pre-#264 code; theirs SHA identical to
    #262's). texture_glbs.py: OURS + 3d hair colors (7) + aliases
    (l_elbowpad->r_elbowpad, l/r_kneepads plural; l/r_wrists +
    l/r_kneepad flats already in ours). verify_gate.py: OURS
    wholesale (superset; the 3d N/A-region logic is already present
    via the Animal precedent). verify_gate_jboy.py: OURS + the 3d
    A2 fixes (N/A-region n_checked logic + painted-face N/A port —
    the JBOY gate falsely failed Terry Funk at 40% skin); keeps the
    3e check_skinning A7. dds_load.py IDENTICAL. All 3 resolved .py
    files py_compile clean.
    FLAG (same as #262): the 32 GLBs were converted with the
    PRE-#264 converter — re-convert is owed in the dedicated
    re-conversion wave, not a merge block.
    Verified: PR closed+merged (merged flag lagged ~25s again),
    head = 33c016b3, 43/43 entries match origin blobs via tree
    walk. TSV updated incrementally (73,266 -> 73,310).
66. #273 weapons + ladder finishers + physics (muse/weapons-physics
    → muse/web-upgrade) — MERGED **PARTIAL** via Git Data API merge
    commit d423186aec73d1e14cbb76efd923f3bb9df31b4d. Parents
    [33c016b3, bc9c6933]. Merge-base 2bf2c80e (declared base
    e49bde1b WRONG again). 130 entries (127 new + 3 resolved).
    LANDS: BANNON_WEAPONS_2K + BANNON_LADDER_FINISHERS modules, 60
    weapon GLBs + 60 gate JSONs, weapons-2k26.json, docs (incl.
    the physics design docs, preserved for the reconciliation
    lane), weapons harness. HELD OUT (2 files): src/modules/
    BANNON_MOVEMENT.js (v1.0.9) + src/modules/
    BANNON_ACTIVERAGDOLL.js (v1.0.0) — see the HOLD below.
    Resolutions: manifest TEXT SPLICE (the file mixes \\u2014
    escapes with raw em-dashes, so no json.dumps setting
    reproduces it — a re-serialize would normalize the escaping
    into a spurious diff): ours' 7 entries verbatim + theirs'
    WEAPONS_2K + LADDER_FINISHERS entries verbatim after EDITOR =
    9 modules (EDITOR, WEAPONS_2K, LADDER_FINISHERS, ALIAS,
    PERF_BOOT, PERF_MATCH, PERF_FRAME, FACEPAINT, SHOWCASE_MATCH).
    Dist: OURS + splice the WEAPONS (562 lines) + LADDER (436
    lines) bricks after the inlined EDITOR (byte-identical to the
    module files — verified). The merge3 dist conflict was NOT
    used: diff3 spuriously resynced inside the inserted blocks
    (ours' side is only 97 lines of the 2,361-line module region).
    Src: c1 OURS ONLY — diff3 misaligned (theirs' KAYKIT lines are
    the SAME lines ours already has at 471-472; taking both
    duplicated the script tag — caught by the build check); c2
    OURS (1-line TITAN trailing-space drift); c3 OURS (APPEARANCE
    brick differs by 1 blank line). Resolved src is byte-identical
    to head's src (all 3 conflicts -> ours). fb41d39c (src
    reconcile) SUPERSEDED per the PR comment.
    VERIFICATION (the strongest this session): a fresh local build
    from the resolved src + manifest + all 9 module files diffs
    against the hand-spliced dist in EXACTLY the 6 pre-existing
    drift hunks (alias-module staleness: the module file has 26
    rows, the dist's inlined copy 23 — reconcile lane's job — +
    1 blank line), byte-identical hunk-for-hunk with the HEAD
    baseline. The splice adds ZERO new drift. Harnesses re-run
    against PR-blob-verified inputs: weapons 63/63 PASS, ladder
    51/51 PASS.
    THE HOLD — line-of-record call (evidence): ours' dist/src
    ALREADY carry the BANNON_MOVEMENT v1.0.11 tail brick (#303,
    VM-verified 4/4 CLEAN — fighters get up 5.4s before the bell).
    #273's v1.0.9 module and the v1.0.11 brick share the SAME
    namespace (window.BANNON_MOVEMENT), the SAME kill switch
    (window.BANNON_MOVEMENT_OFF), and the SAME install-once guard
    (`if (window.BANNON_MOVEMENT && window.BANNON_MOVEMENT.
    __installed) return;`). v1.0.9 loads at the marker (~45061),
    v1.0.11 at the tail (~87030) — landing both means v1.0.9
    installs FIRST and v1.0.11's guard returns early: the PROVEN
    v1.0.11 fix would be silently dead, replaced by the UNVERIFIED
    v1.0.9 future (5 smoke attempts failed under VM load; zero
    live in-game verification). The reverse order is worse: AR
    replaces BPHYS.stepAR at ITS install, then v1.0.11's impulse
    layers would wrap AR's replacement — motors + impulses
    double-driving every body, plus AR sets gravity -9.81 while
    v1.0.11 was tuned at -30. There is NO mechanical fold: v1.0.9
    DELETES the impulse layers v1.0.11 reorders (rootFF-before-
    balance) and delegates stepAR to AR — the two designs disagree
    about HOW the body is driven. A real fold means verifying AR's
    PD drive reproduces the v1.0.11 outcomes LIVE — a physics-lane
    job, not a merge-time text edit. The v1.0.11 line stays the
    record. WEAPONS + LADDER are independent of the physics
    modules (WEAPONS: BANNON_WEAPONS/BANNON_PROPS soft + guarded;
    LADDER: BANNON_PROPS, defined before the marker) and land
    cleanly. The held modules stay on the branch
    muse/weapons-physics for the reconciliation lane; a PR comment
    documents the partial merge.
    Verified: PR closed+merged (merged flag lagged ~25s again),
    head = d423186a, 130/130 entries match origin blobs via tree
    walk; held modules confirmed ABSENT from head. TSV updated
    incrementally (73,310 -> 73,440).
67. #276 Jay-Z graft: Kray-Z full character (muse/gta-jayz-graft
    → muse/web-upgrade) — MERGED via Git Data API merge commit
    afc3bb98b031e270e36432a1de6c561ee48f97a0. Parents [d423186a,
    fa3d15ab]. Merge-base e49bde1b (the #221 merge; declared base
    87b5a42a is stale). 10 entries (5 new + 5 resolved). Kray-Z's
    head + teef grafted onto the Titus suit body
    (kray_z_default.glb, 1.96 m) as his default; procedural 3JS
    to the last attire slot. JSON structural (110 + KRAY_Z = 111
    chars; theirs also adds RONYE, but RONYE is already in ours
    BYTE-IDENTICAL via #239 — no duplicate; theirs changes 0
    existing keys; diff confined to the tail append).
    HTMLs: #265 3-way structural rebuild + brick/TH regen (111/111)
    — lib +1, defs +1, alts +0; diff vs ours confined to the 2 new
    rows + the 2 brick lines; dupe pairs 4 -> 4 (same pre-existing
    set). The KRAY_Z lib row's name contains an escaped apostrophe
    (Titus O\'Neil) — the LIB regex must handle \' inside the name
    (LIB_RE2 does). KRAY_Z's _addChar/finisher/faction lines are in
    the BASE already, identical in all three sides — no hand-added
    lines to carry. Brick comment count stays ours' 44 (KRAY_Z is
    canon, doesn't move n_cand/n_num; the count is already stale
    vs the JSON's 40 candidates by one from #251 — reconcile's job).
    Gen: ours + 'KRAY_Z' after the RONYE line; NEW_CANON 46 -> 47
    (no dupes; compiles). README (ADDADD): THEIRS wholesale — ours
    is #239's "HEAD PART ONLY" README ("no graft — Mars's call,
    still open"); theirs is the full-character graft README that
    supersedes it. Head/teef GLBs + 2 head renders IDENTICAL to
    ours (no entries). FLAG: the graft was built on the Titus suit
    GLB from wave 3g (pre-#264 converter) — same re-convert-wave
    flag as the other pre-#264 waves.
    Verified: PR closed+merged (merged flag lagged ~25s again),
    head = afc3bb98, 10/10 entries match origin blobs via tree
    walk. TSV updated incrementally (73,440 -> 73,445).
68. #306 customization engine (muse/customize-engine →
    muse/web-upgrade) — MERGED via Git Data API merge commit
    d174d8e3370c5ab995f49b785e1a1c6c456d47ca. Parents [afc3bb98,
    833cac63]. Merge-base b740b8b4 (the #296 merge — declared base
    correct this time). 66 entries (64 new + 2 resolved).
    BANNON_CUSTOMIZE brick v1.1.0 (kill switch, no UI): part swap,
    colors, logos (uncapped), face paint (31 real VPW2 designs),
    name, height, weight, face/body sculpt, body blends (delegates
    to #268), registerProvider plug-in point. The HTMLs each had
    ONE conflict: both sides appended bricks AFTER the closing
    </html> tag (the repo's brick convention) — ours' side (988
    lines) = the post-b740b8b4 tail bricks (BODY_MORPHS #268 +
    CUSTOMIZE_NM_2K19 providers #294 + CLIPS_NM_2K19 #294), theirs'
    side (2,203 lines) = the CUSTOMIZE engine brick. Resolution:
    ours' side + theirs' side (CUSTOMIZE last). Load order verified
    safe: CUSTOMIZE delegates body blends to #268's
    BANNON_BODY_MORPHS (earlier in the file), and the #294
    providers brick is LAZY (honest no-op while BANNON_CUSTOMIZE
    is absent; merges via .ensure() once the engine loads), so its
    position before the engine doesn't matter. The inlined brick is
    byte-identical in dist and src AND byte-identical to its source
    file tools/bricks-2k26/BANNON_CUSTOMIZE.html (101,753 chars).
    The brick is NOT a src/modules/ module — a hand-spliced brick
    like #291/#303. This closes the pull-in engine gap: setPart now
    falls through to parts/hair providers (harness 129/129 per the
    lane). In-game verification inside BANNON_v150.html still owed
    after the v3 deploy.
    Verified: PR closed+merged (merged flag lagged ~25s again),
    head = d174d8e3, 66/66 entries match origin blobs via tree
    walk. TSV updated incrementally (73,445 -> 73,514).
69. #298 hair/texture pull-in (muse/pullin-hair-texture →
    muse/web-upgrade) — MERGED via Git Data API merge commit
    9502da9256ff59ccca5a34f5565ac7efad328cc1. Parents [d174d8e3,
    fffb23b0]. Merge-base b740b8b4. 2 entries, both new, 0
    conflicts: tools/bricks-2k26/BANNON_CUSTOMIZE_HAIR_TEXTURE.html
    + .md (hair/texture providers for the CUSTOMIZE engine —
    callable now that #306 merged). No flag lag this time
    (api_merge printed VERIFIED immediately).
    Verified: PR closed+merged, head = 9502da92, 2/2 entries match
    origin blobs via tree walk. TSV updated incrementally
    (73,514 -> 73,516).
70. #301 WH grappling physics pull-in (muse/wh-physics-pullin →
    muse/web-upgrade) — MERGED via Git Data API merge commit
    c840cf2eb03759310bd14a6c4ddd945282667070. Parents [9502da92,
    25936b29]. Merge-base b740b8b4. 32 entries (30 new + 2
    clean-merged). 13 WH modules (COLLISION, CLOTH_XPBD,
    CLOTH_HAIR, HAIR_STRANDS, HAIR_SPRING, SPRINGBONES, CAPE,
    JIGGLE, CHRONOGRAPPLE, GRABHOLD, RAGDOLL, PROPS, PHYSICS) +
    cannon-es reference (Rapier port kept) + tools/harness +
    docs. Both "conflicts" merged CLEAN via merge3 — verified, not
    assumed: the merged manifest = ours' 9 + theirs' 13 = 22
    modules in the right order (build contract holds: 22 module
    .js files on disk = 22 manifest entries; the 5 .html files in
    src/modules/ are not modules); the merged dist = ours + ONE
    7,295-line insertion (the 13 WH modules inlined), zero
    deletions; all 13 modules' first-2KB appear verbatim in the
    merged dist; v1.0.11 intact (x1), WEAPONS + LADDER +
    CUSTOMIZE present; manifest mixed escaping preserved
    (merge3 is raw text, no re-serialize). The clean-merge blob
    SHAs match drive_merge3's (afb32af6 dist, 8af83660 manifest)
    — the clean-path trap checked by hash. ChronoGrapple advisory
    (per the PR body) carries over: it's reference, not the live
    grapple path.
    Verified: PR closed+merged (merged flag lagged ~25s again),
    head = c840cf2e, 32/32 entries match origin blobs via tree
    walk. TSV updated incrementally (73,516 -> 73,551).
71. #299 morph systems pull-in (muse/pull-morphs →
    muse/web-upgrade) — MERGED via Git Data API merge commit
    79587e8783f1ba0a5ab154f4b2b68116ba8b573b. Parents [c840cf2e,
    ef5f21b8]. Merge-base b740b8b4. 46 entries (44 new + 2
    resolved). BANNON_MORPHS brick (MakeHuman CC0 morph data +
    CharMorph/Vitruvian/Reom taxonomy + DD2 presets): face/body
    sculpt providers registering into CUSTOMIZE via
    registerProvider (guarded — no-ops if the engine is absent;
    CUSTOMIZE sits earlier in ours' tail, so it registers). The
    HTMLs each had ONE EOF-append conflict, but diff3 shaped them
    DIFFERENTLY: dist's text-before-conflict is ours' entire file
    with an EMPTY ours side and theirs' side = </html> + the brick
    (drop theirs' leading </html> — ours' is already in the text);
    src's text ends at ours' </html> with ours' 3,190-line tail in
    the conflict and theirs' side = the brick alone. Both resolve
    to ours + the 556-line MORPHS brick at EOF. The brick is
    byte-identical in dist and src AND byte-identical to its
    source file tools/bricks-2k26/BANNON_MORPHS.html (25,232
    chars). NOTE: append_bricks_morphs.py lands at the REPO ROOT
    (the lane's choice, not tools/ — recorded, not moved). No flag
    lag this time (VERIFIED immediately).
    Verified: PR closed+merged, head = 79587e87, 46/46 entries
    match origin blobs via tree walk. TSV updated incrementally
    (73,551 -> 73,600).
72. #300 PPP + M-Hero physics pull-in (muse/ppp-mhero-physics →
    muse/web-upgrade) — MERGED via Git Data API merge commit
    3c4231823083ef7e1b5f370d0e1a3bb224649683. Parents [79587e87,
    916fbe9c]. Merge-base b740b8b4. 74 entries (73 new + manifest).
    10 modules (PPP rig/XPBD/loaders/contact/contact-Jolt/body/
    fight/anim + M-Hero physics/customize), 40 M-Hero GLBs (the PR
    body's "33" is a doc error — the real count is 40), PPP mocap
    (flip.bvh + spring fits + events) + movesets, docs/tools. The
    ONLY conflict was the manifest: both sides appended entries
    after SHOWCASE_MATCH (ours the 13 WH, theirs the 10 PPP/MHERO)
    — resolved by TEXT SPLICE (text + ours' side + "    }," to
    close the last WH entry + theirs' side minus its leading "},"
    opener + text-after): 22 + 10 = 32 modules, ours' order first.
    The two entry groups use different field orders (WH
    alphabetical, PPP insertion order) and the file mixes \u2014
    escapes with raw em-dashes — all preserved verbatim by the
    splice. NOTE: this PR does NOT touch the dist or src — the 10
    modules land as source + manifest only; the dist rebuild that
    inlines them is owed at the v3 deploy. Build contract verified
    on the merged head: 32 .js files in src/modules/ = 32 manifest
    entries.
    Verified: PR closed+merged (merged flag lagged ~25s again),
    head = 3c423182, 74/74 entries match origin blobs via tree
    walk. TSV updated incrementally (73,600 -> 73,687).
73. #307 moves + retargeting (muse/retarget-moves →
    muse/web-upgrade) — MERGED via Git Data API merge commit
    77082bd486f282d90341ec9a35c2f14ca5e956ed. Parents [3c423182,
    3cf1df42]. Merge-base b740b8b4. 108 entries (104 new + 2 clean
    + 2 resolved). BANNON_RETARGET brick v1.0.0 fills the
    BANNON_CLIPS2K26.toBannonClip seam (the gap audit's #1 blocker
    — 97 AnimIT clips landed, zero playable; cross-skeleton Suplex
    mean error 0.029°) + animation_bridge retargeter + moves data
    + tools. Dist: the merge3 conflict was UNUSABLE (diff3
    resynced on a `<script>` line — ours' side is only the 37-line
    CLIPS NM header comment, theirs' side 1,762 lines ending
    mid-file with the ISLAND header) — resolved by SPLICE: theirs'
    dist change vs base is exactly ONE 1,760-line insertion (the
    RETARGET brick) after the CLIPS2K26 brick, right before the
    ISLAND header; spliced byte-identically into ours' dist before
    ours' ISLAND header (unique). Merged order: CLIPS2K26, CLIPS
    NM (#294), RETARGET, ISLAND. Load order safe: RETARGET fills
    CLIPS2K26's seam (earlier in the file); CLIPS NM explicitly
    does not retarget. Src: merge3 merged CLEAN (2af13459,
    hash-checked) — verified as exactly one 1,760-line insertion,
    byte-identical to the dist splice. 2 clean files
    (clip_conventions.json + clips_available.json) take theirs'
    SHAs.
    Verified: PR closed+merged (merged flag lagged ~25s again),
    head = 77082bd4, 108/108 entries match origin blobs via tree
    walk. TSV updated incrementally (73,687 -> 73,799).
74. #304 WH creation-suite pull-in (muse/wh-creation-suite →
    muse/web-upgrade) — MERGED via the GitHub ENDPOINT merge (PUT
    /pulls/304/merge), commit 555aa5b20c0aa04a7853956b9c02fee724a50b40.
    Parents [77082bd4, ae476973]. Merge-base b740b8b4. 1,968
    entries, ALL new, 0 conflicts, +870,811 lines (~115.8 MB):
    creation-suite systems from western-heart (1,965 assets files
    + 2 tools + 1 docs). The Data API path FAILED first: a single
    tree-create with base_tree + 1,968 entries 502s ("Server
    Error") — same ceiling as #274 (1,000-entry batches 502).
    The endpoint merge succeeded on the FIRST attempt (no 502
    retry needed this time). NOTE for future big merges: the Data
    API tree build tops out well below 1,968 entries against this
    73k-entry base tree — use the endpoint merge for anything over
    ~500 entries with no conflicts to resolve.
    Verified: PR closed+merged, head = 555aa5b2, 1,968/1,968
    entries match origin blobs via tree walk (132 dir trees
    walked). TSV updated incrementally (73,799 -> 75,892).
75. #308 Batch A (muse/wave3j-batch-a → muse/web-upgrade) — MERGED
    via the Data API (api_merge.py), commit
    5e46570419468d0444c33ad3f1fdace7e20643ac, merged_at
    2026-11-22T08:10:29Z. Parents [555aa5b2, 80095408].
    Merge-base b740b8b4. 26 entries (21 new + 5 resolved): 8
    procedural-only characters get real models as MAIN defaults
    (14 GLBs) — Crux, Vince M (x3), Captain Unity (x3), X-Kid
    (x2), Agent Canuck (Dimma + KoC2), Machine Tiger, Billy Gunn,
    Cold Frost (KoC2). JSON 111 -> 119 chars (theirs adds exactly
    the 8, changes 0 existing keys); NEW_CANON 47 -> 54 (VINCE_M
    stays OUT — candidate branch covers him, THE_MIZ precedent).
    HTMLs: structural rebuild, lib +14, defs +8, alts +4 (all 4
    new alts rows rule-verified against the generator's
    alt_entries), brick/TH regen 119/119, diff confined to exactly
    the 28 added rows + 2 regen lines (2 deletions = old brick/TH
    only), zero new dupes. gen: NEW_CANON union; bonemap guard
    kept as #302's exact-string form (verified present in head;
    #310 copied it verbatim — Batch A's regex guard is functionally
    equivalent). texture_glbs: +4 Batch A hair colors.
    KOC2 RE-STAGE AT MERGE TIME: the PR's Gedo/Hase KoC2 GLBs were
    FACE-ONLY textured (body 2,942 verts untextured on generic
    koc2mat, 38% textured) — re-staged from glb_fullcolor/
    (gedo.glb 235caf6b, hiroshi-hase.glb af5a115a; 19/19 prims
    textured, identical geometry + 55-joint rig, same proportions)
    at the same paths. The other 12 Batch A GLBs are FINE (their
    untextured verts are intentional flat-color materials). Full
    evidence in the PR comment.
    RESOLVER FIXES (carry forward): (1) the DEF_COMPACT/DEF_SPACED
    regexes must handle \' in names — the naive ([^']*) missed
    TITUS_ONEIL, STING, and CAPTAIN_UNITY (D\'LO BROWN); true defs
    count is 125, not the naive 123. (2) dist c6 was a diff3
    misalignment — ours' side was the texture() function, not the
    brick; the #251 dispatcher's brick-region-ours branch + the
    brick post-pass handled it. (3) diff3 auto-merged THEIRS' '45'
    brick comment into the src — normalized back to ours' '44'
    per the keep-ours precedent (true count is 46; reconcile owns
    it). The 3 yobj files were IDENTICAL to head — no entries
    (verified pre/post/PR all equal).
    Verified: PR closed+merged (merged-flag lag ~25s, as usual),
    head = 5e465704, 26/26 entries match origin blobs. TSV updated
    incrementally (75,892 -> 75,921; 21 new blobs + 8 new dirs).
76. #309 retro AJ Styles (muse/dlc-retro-aj → muse/web-upgrade) —
    MERGED via the Data API (api_merge.py), commit
    9eaca42fb95ac0d1794e7e0edd4c7196e3957605, merged_at
    2026-11-22T08:15:44Z. Parents [5e465704, 9ea7686d].
    Merge-base 90203e41 (the #303 merge — confirmed from the
    branch's commit history; the compare API 422s across #304's
    bulk, so ancestry was verified by commit inspection, not
    compare). 8 entries (5 new + 3 resolved): 4 Chep 2K23 AJ
    attires with the FIXED converter (June '02 new MAIN default,
    Nov '02, Unbreakable '05, BFG '05) + the retro-AJ doc. JSON
    stays 119 chars — AJ_STYLES replaced wholesale (ours == base
    for AJ); the PLACEHOLDER default flips (the Sept 2025 look was
    explicitly awaiting 2002-05 TNA AJ), Sept 2025 becomes
    legacy_default, height 1.988 -> 1.96. HTMLs: lib +4, defs AJ
    replaced (1 replacement, 0 new keys), alts +1 (AJ row
    rule-verified: entrance1 + ring2 + entrance2 + legacy), diff
    confined to exactly 3 deletions (brick/TH + old defs row) and
    9 additions. v1.0.11 movement brick verified intact (3 markers
    per file, BANNON_MOVEMENT count unchanged) — the lane's rebase
    onto 90203e41 held. Theirs' AJ defs row carries an escaped
    apostrophe (June \'02) — the fixed DEF regexes from #308
    caught it; the naive regex would have missed the replacement.
    Verified: PR closed+merged (flag lag ~25s), head = 9eaca42f,
    8/8 entries match origin blobs. TSV updated incrementally
    (75,921 -> 75,927; 5 new blobs + 1 new dir docs/models).
77. #289 DLC moveset index (muse/dlc-movesets-index →
    muse/web-upgrade) — MERGED via the Data API (api_merge.py),
    commit 2231d8d4b0a4bb80b69a15dcde9c88de683c5c43, merged_at
    2026-11-22T08:17:12Z. Parents [9eaca42f, 94dd945f]. 3 entries,
    ALL new, 0 conflicts: moveset_dlc_index.json (130 characters
    / 33,625 slots) + report + builder. CAVEAT (from the lane,
    carried here): only S1 DLC (4) + Joe Hendry (1) are
    CONFIRMED-DLC movesets; the other 125 are era/persona-grouped,
    not confirmed DLC.
    Verified: PR closed+merged (flag lag ~25s), head = 2231d8d4,
    3/3 entries match origin blobs. TSV updated incrementally
    (75,927 -> 75,930; 3 new blobs, 0 new dirs).
78. #312 ring assembly (muse/web-upgrade-ring-assembly →
    muse/web-upgrade) — MERGED via the Data API (api_merge.py),
    commit 1d0b47cc4d58a1427350a399e55306c6439fc022, merged_at
    2026-11-22T08:21:48Z. Parents [2231d8d4, d0f10612].
    Merge-base 5d7cd5e4 (the #283 merge). 12 entries (8 new + 4
    resolved): rings from real 2K26 parts the way 2K26's code
    assembles them + per-show Bannon branding/colors + real 2K26
    silver stairs + corrected barricades (measured 6.219/8.802/
    -8.559, replacing hand values off by up to 20cm).
    DIST RESOLVED BY SPLICE (#307 pattern): all 8 merge3 conflicts
    were diff3 misalignments (ours' sides were unrelated
    movement/studio code — incl. the v1.0.11 post-update block —
    theirs' were ring code). Theirs' dist change is exactly 14
    ring-module hunks (-31/+85) + the 721-line assembly brick;
    ours' ring region was byte-identical to base's (0 diff opcodes
    in a 1,210-line window), so the hunks applied mechanically at
    shift +10162, latest-first, with anchor verification on every
    hunk; the brick spliced before </html> (line 98541), matching
    the clean-merged src byte-identically. Diff vs ours is exactly
    -31/+806. Src + ring_2k_truth.cjs + BANNON_RING_2K.html merged
    CLEAN via merge3 (hashes match; src diff = exactly both sides'
    changes; the 2 tool files == theirs since ours never touched
    them). v1.0.11 intact (3 markers, BANNON_MOVEMENT count
    unchanged). In-game verification still owed after v3 deploy.
    Verified: PR closed+merged (flag lag ~25s), head = 1d0b47cc,
    12/12 entries match origin blobs. TSV updated incrementally
    (75,930 -> 75,938; 8 new blobs, 0 new dirs).
79. #315 Toxin perfected (muse/toxin-perfected →
    muse/web-upgrade) — MERGED via the Data API (batch_merge.py,
    2 batches 400+15), commit 7ffe5645524c5b948a3cfbfae7c8ca7746eb90fb,
    merged_at 2026-11-22T08:24:48Z. Parents [1d0b47cc, 15e97f72].
    415 entries (406 new + 7 GLB supersedes + 2 folded registries):
    all 7 Sting attires re-rigged with the FIXED converter (old
    rigs upside-down, J_Head 0.398m; fixed J_Head 1.776m, J_Foot_L
    0.099m), vector bone defect fixed (1,662 verts/attire),
    V1-V11 ALL PASS, A7 15/15. The 7 GLBs SUPERSEDE the old rigs
    at the same paths (#302 precedent); sting dir holds exactly 7
    blobs post-merge.
    REGISTRY FOLD (SOURCES.md merge notes, #278 precedent): the
    fragments landed as new files only, so the merge folded
    wrestlers.toxin into assets/moves/moveset_sources.json (18->19)
    and characters.toxin + source_keys.revenge into
    assets/moves/moveset_priority.json (294->295 chars,
    wwe_2k_legacy 3->4). Both live files reproduce byte-identically
    with json.dumps(indent=1, ensure_ascii=True) + newline — the
    fold is a pure append (sources: 0 deletions; priority: 3
    deletions = the procedural-comma + 2 counts lines). Toxin's
    default is his real Revenge moveset (primary revenge, order
    revenge/2k26/procedural). roster_movesets.json NOT touched:
    SOURCES.md leaves the generic STRIKER TOXIN fill replacement to
    the parent (COARSE merge only assigns clip-carrying slots and
    Toxin has no clips yet). 406 lane-record files under
    docs/lane-records/toxin-perfected/ (renders, strikes showcase,
    gates, moveset fragments + evidence).
    Verified: PR closed+merged (flag lag ~25s), head = 7ffe5645,
    415/415 entries match origin blobs via subtree tree-walks
    (toxin-perfected subtree 437 entries, not truncated). TSV
    updated incrementally (75,938 -> 76,376; 406 new blobs + 32
    new dirs).
80. #293 Hunt-72 batch D2 (muse/hunt72-d2 → muse/web-upgrade) —
    MERGED via the Data API, commit 4de3a9de4ae812e4372b9e717b63757e7bf35577,
    merged_at 2026-11-22T08:35:15Z. Parents [7ffe5645, 4d6b20c9].
    9 entries (5 new GLBs + 4 resolved): RAJA_ASCENDANT (KoC2
    Nakamura + blue Krishna re-skin), RYUJI_TATSU (KoC2 Tenryu),
    SHAOLIN_SHADOW (KoC2 Nakajima), SLICK_WILLY (KoC2 Inoue),
    MASATO_IIDA (KoC2 Hashimoto) — first KoC2 models in
    assets/models/koc2/. All 5 GLBs verified FULL-COLOR at merge
    time (100% of verts textured, 19/19 materials, 55 joints
    each — NOT the face-only glb_tex/ defect caught in #308).
    Merge-base c2d6ab30 (the PR's single commit's parent; the
    compare API returned a null merge base). JSON 119->124 chars
    (theirs adds exactly the 5, changes 0, removes 0); NEW_CANON
    54->59; library 353->358 pairs, defaults 133->138, alts 59
    (unchanged — all 5 are default-only). The #292 Aerialist
    split is already in ours; theirs predates it and the 3-way
    rebuild consults the base, so no pre-split rows resurrect.
    Diff confined to the 5 lib + 5 defs rows + brick/TH regen in
    both HTMLs (2 deletions = brick + TH only). Resolver fix:
    rebuild_sections now strips trailing blanks BEFORE appending,
    so a trailing blank in ours' block can't land mid-section
    (the first #293 run put a blank line before the new defs
    rows; fixed + re-run clean).
    Verified: PR closed+merged (flag lag ~25s), head = 4de3a9de,
    9/9 entries match origin blobs. TSV updated incrementally
    (76,376 -> 76,382; 5 new blobs + 1 new dir).
81. #295 Hunt-72 batch ZH (muse/hunt72-zenith-hammer →
    muse/web-upgrade) — MERGED via the Data API, commit
    95e6fce44f5b9a40ba42d586c756f381bf3fa72a, merged_at
    2026-11-22T08:38:45Z. Parents [4de3a9de, c6c7d3f6]. 9 entries
    (5 new + 4 resolved): ZENITH (Misawa, canon Emerald Ace) +
    HAMMER (Kobashi, canon The Hammer) — KoC2 full-color rigged
    GLBs (55 joints, 1.922 m), both verified full-color at merge
    time (100% of verts textured, 19/19 materials). Merge-base
    d9c00a1b (the #291 merge; the PR's single commit's parent).
    JSON 124->126 chars (theirs adds exactly the 2, changes 0);
    NEW_CANON 59->61; library 358->360 pairs, defaults 138->140,
    alts 59 (unchanged — both default-only). GLBs land in
    koc2/hammer/ + koc2/zenith/ subdirs (no collision with #293's
    top-level koc2/ GLBs). Diff confined to the 2 lib + 2 defs
    rows + brick/TH regen in both HTMLs. Note: the first resolver
    run appended the JSON entries in gen order (ZENITH, HAMMER)
    instead of theirs' file order (HAMMER, ZENITH) — corrected +
    re-run so the JSON order matches the HTML row order.
    Verified: PR closed+merged (flag lag ~25s), head = 95e6fce4,
    9/9 entries match origin blobs. TSV updated incrementally
    (76,382 -> 76,389; 5 new blobs + 2 new dirs).
82. #310 Hunt-72 Batch C (muse/hunt72-originals →
    muse/web-upgrade) — MERGED via the Data API, commit
    bb330b5903e41726ea66ff95da42595b4538992d, merged_at
    2026-11-22T08:44:25Z. Parents [95e6fce4, 94c37c2b]. 52 entries
    (47 new + 5 resolved): MARQUIS (Kushida 2K25), KARMA (Tyneshia
    street attire), SOLARIS_JUSTICE (Komander 2K23), RED_CLOUD
    (Tatanka 2K19 x2), MDICKIE_LEGEND (MDickie source model,
    static), CIERRA (Statlander 2K24), NEXUS_PRIME (Nanao Misaki
    2K25), BRISK_CJ (Lio Rush 2K22), BLUE_P6 (Keith Lee 2K24),
    CASSIAN_THORNE (Danielson 2K22) — 11 GLBs, all parsed at merge
    time. Merge-base 90203e41 (the #303 merge). JSON 126->136
    chars (theirs adds exactly the 10, changes 0 — merge3's clean
    auto-merge agrees on all 136 entries); roster.json 10 entries
    filled in (4 model fields each, null/absent in base — resolved
    roster == theirs' blob exactly, since ours == base); NEW_CANON
    61->71; library 360->371 pairs, defaults 140->150, alts
    59->60 (RED_CLOUD ring2, rule-verified). Theirs' bonemap guard
    is already in ours verbatim (#302 form) — gen is a NEW_CANON
    union only. drive_merge3 SKIPPED roster + gen (tree-base-
    90203e41.tsv is the minimal 3-line #309 map, so base=None for
    both) — both resolved structurally, not from .merged files.
    Disclosed by the lane, not defects: MDickie Legend is STATIC
    (0 joints, flat-color, scaled at load per the GOLEM precedent);
    Nanao is a 3-mesh robot (2,711 verts, no M_Body — gate A2
    replaced by a direct UV probe). Diff confined to the 11 lib +
    10 defs + 1 alts rows + brick/TH regen in both HTMLs.
    Verified: PR closed+merged (flag lag ~25s), head = bb330b59,
    52/52 entries match origin blobs. TSV updated incrementally
    (76,389 -> 76,451; 47 new blobs + 15 new dirs).
83. #311 Hunt-72 Batch B2 (muse/hunt72-celebs2 →
    muse/web-upgrade) — MERGED via the Data API, commit
    2c88154d65c85731830ab0716984e64b971e8be0, merged_at
    2026-11-22T08:50:53Z. Parents [bb330b59, 28dd5913]. 9 entries
    (5 new + 4 resolved): KRUSHA_P (Chris Bey), PRINCE (Carmelo
    Hayes MITB), CLUB_GOD (Keith Lee), SLIME (Trick Williams
    RR26) — 4 GLBs, all parsed at merge time (skinned, 128-274
    joints, textured 64-84%). Merge-base bdbb03a2 (the #290
    merge — the branch forward-merged it at 5413c716; verified as
    head's ancestor via the log: #292's parents are [bdbb03a2,
    d74d31b3]; the compare API 422s across the #304 bulk).
    tree-base-bdbb03a2.tsv built minimally (4 conflict paths'
    SHAs via the contents API) since no cache existed and a full
    recursive fetch would truncate. JSON 136->140 chars (theirs
    adds exactly the 4, changes 0); NEW_CANON 71->75; library
    371->375 pairs, defaults 150->154, alts 60->61. The alts +1
    is MELISSA_KENNEDY's row (entrance1 Chyna Hair + ring2
    Stephanie-Chyna Blend), rule-verified against the merged JSON
    — it fills the gap the #268 splice merge left (ours never had
    the row). Gen: NEW_CANON union only; theirs' regex bonemap
    guard is functionally equivalent to ours' #302 exact-string
    form on the current #264-form row, so ours stays per the #308
    precedent. Resolver fixes: the NEW_CANON union now inserts
    only theirs' lines introducing a NEW key (theirs' side also
    carried the 3f line, already in ours — the first run hit 77
    keys with BRET_HART/GOLDBERG duplicated) + a no-duplicates
    assertion on NEW_CANON. Diff confined to the 4 lib + 4 defs
    + 1 alts rows + brick/TH regen in both HTMLs.
    Verified: PR closed+merged (flag lag ~25s), head = 2c88154d,
    9/9 entries match origin blobs. TSV updated incrementally
    (76,451 -> 76,460; 5 new blobs + 4 new dirs).

## Skipped (do not merge)
- #251 wave3d-followup — UNHELD 2026-11-21 ~17:20 (Mars: Miz '09 is THE_MIZ's
  default; '26 must NOT become default). No longer skipped — merge after #262.
- #186 godwithin-we-dw — superseded/expanded by #199; content is in #199.

## To do (updated after #256, web-upgrade head c2d6ab30; queue updates 17:20–22:18)
- #288 moveset index gap (branch muse/moveset-index-gap @ 90cbc4e8, 1 file,
  mergeable, blob verified, gitleaks clean): adds Nakamura (630), Tozawa
  (707), Jamal (1301), D-Lo Brown (1328) to moveset_2k26_index.json
  (33→37 chars). STACKS on #278 (branched from muse/movesets-2k26-first
  because the index file 404s on web-upgrade) — merge #278 FIRST and
  #288's diff becomes exactly the 4 entries; if #288 merges first it
  supersedes #278. NOTE: this does NOT clear the creator PENDING flag
  (driven by k26_landed, false for all 7 — clears only when the arcade
  side lands the real 66MB library + flips k26_landed + redeploys).
- PORT BATCH COMPLETE (entries 34–39): all 6 port PRs merged (#287, #280,
  #281, #282, #284, #285); all 37 stranded main PRs now on web-upgrade.
  CAVEAT (standing): `node scripts/build_web.cjs --check` fails PRE-EXISTING
  on web-upgrade head (2 drift hunks: 1-char TITAN trailing space + 1 blank
  line), NOT introduced by the port; reconcile owns the fix.
- DISK LANDINGS DONE (entries 40–41): #279 + #277 merged.
  FLAG (standing): the packs ALSO landed as WWE-2k-repo PR #1 (same
  branch, 1,220/1,220 verified) — the OTHER repo; don't forget it (not
  this queue's merge — flag to the parent).
- #286 canon names v3 HELD (Mars ~20:39 — ZENITH COLLISION): "Zenith" is
  ALREADY his Misawa book character's name (canon name Emerald Ace), so
  #328 Tenzan CANNOT be Zenith — he needs a different canon name (Mars's
  call; asked). Do NOT merge until the ruling lands + the branch is amended
  (#328's name in the list + mapping file). Otherwise ready: branch
  muse/canon-481-approved @ 005f32c5, 3 files, mergeable/unstable, 3/3 blobs
  verified; all 481 APPROVED (#475 Low Ki → "Agent 67"; #12 Hammer + #13
  Emerald Ace + #214 Nobody confirmed; #11 → Mammoth; the Kazan question is
  SETTLED — Kazan is out, #328's new name TBD). Based at 1d016530.
  FLAG (not fixed by the PR): "Ronin" (#149 El Samurai) collides with the
  original character RONIN's display name — needs Mars's call when #149
  enters the game.
- #291 showcase match (Toxin vs Locomotive) NEXT — mergeable, branch
  muse/showcase-toxin-locomotive @ 4dd9a597, 12 files (5 bricks:
  perf_boot/match/frame, facepaint v2.0.0 contact-driven, showcase match +
  pin/sub finish hooks), 12/12 blobs verified. Built on parent 17715d71;
  head has since moved (d19aa157, c2d6ab30) — the lane hand-spliced the
  dist (build check fails pre-existing on HEAD by 3 hunks, preserved
  exactly); if the dist drifted,
  ~/workspace/bannon-showcase-match/integrate2.py redoes the splice
  mechanically. If #241's pin fix ever reaches web-upgrade, verify the pin
  path declares exactly once (this brick wraps _fall). RUNTIME BLOCKER
  (not a merge blocker — movement lane owns it): the match FREEZES ~11s
  after the bell — Rapier `recursive use of an object…` (16,536×) then
  `memory access out of bounds` (701×) on fighter contact; no-contact run
  had ZERO errors. #269 gates the live v3 showcase button.
- Conflicted web-upgrade PRs left (0 in the original batch): #218 + #256
  DONE. Canon names for Abyss/Khali still TBD — Mars's call, never invent.
  #198 skip (content already in via #220's d47ebc26 fix commit, a superset
  — flag as redundant).
  #222 DONE (entry 26): Titus default REVERTED to the 2K24 port.
  #239 DONE (entry 27): RONYE wired, 78 chars, NEW_CANON 27.
  #258 DONE (entry 28): CACTUS_JACK 4 models + CAW part-names fix.
  #260 DONE (entry 29): 2K26 ring kit, 17 arena GLBs.
  #259 DONE (entry 30): wave 3b, 86 chars, NEW_CANON 32.
  #275 DONE (entry 31): wave 3b characters/registry split.
  #224 DONE (entry 32): jtable decode, 54/54, 14,440 parts.
  #231 DONE (entry 33): AnimIT clips v3, 151 files, 11,343 records.
  #287 DONE (entry 34): port engine, #238 playtest fixes.
  #280–#285 DONE (entries 35–39): port batch complete (3,728 files).
  #279 + #277 DONE (entries 40–41): disk landings (1,223 files).
  #218 DONE (entry 42): 2K26 arenas, 18 presets.
  #256 DONE (entry 43): VM sweep C1 evidence.
- Mergeable web-upgrade PRs (check state before each): #264, #268, #265, #266,
  #271, #267, #278 (movesets 2K26-first, 6 new files, no conflicts, base head
  25eb65fb — merge via the GitHub merge endpoint, verify head after);
  #269 (6 conflict files — recipes in joemashups-convert-wave3h/REPORT.md);
  #274 (alt-sources — attempt in order, report if it can't merge); #262 (SPECIAL
  resolution: merged converter must carry BOTH sides' fixes — 3e's pal fix + base's
  3b 2K22 fix — regenerate + NEW_CANON union, never pick-one-side).
- #251 UNHELD (Mars ~17:20 Miz ruling: '09 is THE_MIZ's default, '26 must NOT
  become default — later attire / separate character, name TBD). Merge after #262.
- #273 (weapons/physics) — merge after the current queue. DIRTY, 3-file overlap
  (dist/src HTMLs + manifest.json); resolution path in PR comment 7070052631.
  WATCH: TWO v1.0.9 COLLISION — #273 ships physics lane's BANNON_MOVEMENT.js
  v1.0.9 (ForceBased PD); movement-fix lane is also building a v1.0.9
  (balance+rootFF). Do NOT let one clobber the other; fold/renumber at landing.
- #266 SUPERSEDES #177 — do NOT merge both (incl. on the #220 line).
  #121 likely redundant — VERIFY FIRST before any merge (gap audit).
  Arena-systems PR (lane 1f1ded8e) lands AFTER #260 + #266 (no PR number yet;
  landing was flag-blocked — needs Mars's go-ahead naming that lane).
- #283 crowd faces AFTER #266 (branch muse/web-upgrade-2kcrowd-faces @
  4082e85f, 75 files, 20.9 MB, 75/75 blobs verified): shows dirty but the
  lane's commit adds ZERO conflicts — every file it touches is
  #266-introduced, a new path, or WORKLOG.md (byte-identical at merge-base,
  base head, and #266 head); the dirt is entirely #266's diff vs the moved
  base. Merge note in the PR comment
  (https://github.com/mhvnsnt/Bannon/pull/283#issuecomment-7072003150). Once
  #266 merges, #283 shrinks to the single clean face commit.
- Parallel landings to check before finishing: Jay-Z graft PR #276
  (muse/gta-jayz-graft, open + conflicts, resolution guidance in PR comment —
  merge after #239, in dependency order); main→web-upgrade port lane running
  (Mars's go-ahead ~19:00) — its PRs join the queue as the parent flags them.
- Merge main PRs (#123, #166, #237) — flag explicitly.
- Stacked PRs (#116/#121 → wwe2k-wireup; #118/#130 → w5-northstars-wiring; #120 → w3-mdickie;
  #140 → w3-mdickie-ue; #144 → m5-physics-seam; #147/#148 → k2-2k-move-study; #229 →
  wrestling-arcade; #241 → claude-pickup-integration — retarget to web-upgrade after #220).
- Post-merge checks: NEW_CANON union, Flair/Titus defaults, RICOCHET default, island.json.
- Re-list open PRs before each batch — GitHub may auto-mark dependents as merged.

## 84. #313 MERGED — Hunt-72 unblocked-5 (2026-11-22 ~03:57 EST)

- **Commit:** `63072566f11cf4cac8c80ca2fc0b7b7a06abe0d5` (merged_at 2026-11-22T08:56:26Z). Base `2c88154d` (#311). Merge-base `fb3fc0d7` (the #292 merge).
- **Entries:** 28 (23 new + 5 resolved). THE_VANDAL (Hollywood Hogan '98), THE_CUBIST (Vader RAW '12), KID_GLIDE (Neville NXT), IRON_TUSK (Hawk NWA ×2), AIR_JORDAN (El Grande Americano, dark steel). All 6 GLBs parsed at merge time: skinned (1 skin each, 175–433 joints), textured 61–94% (Iron Tusk 2K19 GLBs 93–94%).
- **JSON:** 140 → 145 chars (theirs adds exactly the 5, changes 0). NEW_CANON 75 → 80 (all 5 canon). Library 375 → 381 pairs, defaults 154 → 159, alts 61 → 62 (IRON_TUSK entrance1, rule-verified). Diff confined to the 6 lib + 5 defs + 1 alts rows + brick/TH regen in both HTMLs (2 dels = brick+TH only).
- **texture_glbs:** union — ours + the unblocked-5 hair colors + the `"eye": "eye_l"` alias (Hogan mod ships no eye_color.dds). c2 needed brace handling: both sides carried the l_wrist_cs line + dict close; plain o+t would duplicate the line and double-close the dict.
- **mcd.py — OURS WHOLESALE (deliberate):** theirs' "union converter" is STALE. It carries only the wave-3h TWO-layout BONE detection (2K23 32B + 2K24 33B) and would REPLACE the base's wave-3i THREE-variant detection (v22 28B + v23 32B + v24 33B + pseudo-record handling), DROP the .mcd BONE count sanity cap (OOM guard), DROP the BLENDINDICES/BLENDWEIGHTS vertex-attribute skin path (2K22 .mdl skinning), and DROP the wave-3e skin_remainder guard. The #264 gap the lane meant to close is ALREADY closed on web-upgrade (#264 + #296). Verified: theirs adds NOTHING ours lacks — every theirs-only line belongs to the 2-layout branch, a strict subset of ours' detection. The merge3 auto-merge (413a52a7) applies theirs' replacement and was NOT used. No entry (resolution == head).
- **repair_skin.py:** byte-identical on both sides (b8624acf) — classify flagged it CONFLICT only because the minimal base map lacked the path (false conflict, same class as #310's roster/gen skips). No entry.
- **Gen:** NEW_CANON union only; theirs' bonemap guard is the same #302 form as ours — keep ours.
- **Verified:** 28/28 on origin. mcd.py + repair_skin.py confirmed unchanged from the pre-merge head. TSV 76,460 → 76,490 lines (23 new blobs + 7 new dirs).

## 85. #314 MERGED — Hunt-72 D1: 18 book characters (2026-11-22 ~04:06 EST)

- **Commit:** `2a31d48ec03c00225029a17de359185677ef5790` (merged_at 2026-11-22T09:05:11Z). Base `63072566` (#313). Merge-base `28b8d64a` (the #269 merge).
- **Entries:** 22 (18 new + 4 resolved). JOHN_FORD, AKON_WARRIOR, KENJI_SAITO, HIKARU_ARASHI, HEATH_BROKER, GHOST_OF_LAHORE, GREAT_WHITE_NORTH, HARDCORE_HARRY, FINANCE_DEMON, ASTRID, AUDITOR_PRIME, AUDITOR_SECOND, CELTIC_FURY, CHIP, DICE, GENERAL_VANCE, LADY_RHIANNON, LION_OF_PUNJAB. All 18 GLBs parsed at merge time: 2K26 ×12 (skinned, all prims, 130–809 joints, textured 54–95%); KoC2 ×3 (100% textured, 19/19 materials, 55 joints — genuinely full-color, NOT the face-only glb_tex defect); VPW2 ×3 (100% textured, 23/23 materials, 175 joints — real N64-part assembly). Rhiannon's injected skin present (19/19 prims skinned, 337 joints).
- **JSON:** 145 → 163 chars (theirs adds exactly the 18, changes 0). NEW_CANON 80 → 98 (all 18 canon). Library 381 → 399 pairs, defaults 159 → 177, alts 62 (unchanged — all 18 default-only). Diff confined to the 18 lib + 18 defs rows + brick/TH regen in both HTMLs (2 dels = brick+TH only). Ours' rows kept byte-identical per the D1 splice (a full regen would reorder EDGE/BRET_HART/GOLDBERG rows and rename MELISSA_KENNEDY's rows to STEPHANIE MCMAHON (CHYNA BUILD)).
- **Notes:** Celtic Fury rebuilt from Drew McIntyre Kilt '20 2K19 (the "Joe Hendry 2K26" source is actually Xia Brookside — no Joe Hendry model is in hand). VPW2 trio carries the known ~3–4cm joint-gap limit under large rotations (flat-cut N64 parts, inherent). Gen: NEW_CANON union only (1 conflict, no bonemap-guard conflict — base already carries #302's form).
- **Verified:** 22/22 on origin. TSV 76,490 → 76,527 lines (18 new blobs + 19 new dirs).

## 86. #305 MERGED — Wire 19 unwired 2K26 models (2026-11-22 ~04:11 EST)

- **Commit:** `d618345b7af805cf153dc39252b4af635630c97b` (merged_at 2026-11-22T09:10:34Z). Base `2a31d48e` (#314). Merge-base `b740b8b4` (the #296 merge; single commit, parent verified). NOTE: this PR was never steered to the coordinator — found on the final open-PR sweep after #314 (created 2026-11-22T04:36:38Z).
- **Entries:** 3 (0 new + 3 resolved). WIRING-ONLY: all 19 GLBs already exist in the repo tree (verified against tree-webupgrade-current.tsv — all present).
- **JSON:** 163 → 171 chars. Theirs adds exactly 8 (ALEXA_BLISS, BIANCA_BELAIR, CODY_RHODES, IYO_SKY, JEY_USO, LIV_MORGAN, NIA_JAX, RHEA_RIPLEY — all status candidate, canon null, NOT NEW_CANON) and changes CM_PUNK (+8 stock attires) + ROMAN_REIGNS (+1, ring2 WM41 2025); both defaults stay JOEMASHUPS. Ours == base for both changed keys (ours' 7 changed keys disjoint), so whole-entry swaps. The four women wire their __bakedfile01 files (complete models — the bakedfile03 files are attire-only, headless).
- **HTMLs:** library 399 → 418 pairs (+19), defaults 177 → 185 (+8), alts 62 → 64 (Cody + Nia new rows; Punk/Roman rows REGENERATED from the merged entries per the #251 rule — the structural rebuild keeps ours' rows for existing keys, so a post-rebuild regeneration step was added; theirs' expanded rows were auto-merged into the text segments by diff3 but the rebuild parses the .ours file). Diff confined to the 19 lib + 8 defs + 4 alts rows (2 new + 2 regenerated) + brick/TH regen in both HTMLs (4 dels = brick+TH + 2 regenerated alts rows).
- **Gen:** OURS WHOLESALE, no entry — theirs' only gen change is a REGEX bonemap guard (checks 'Chest' is already in the Spine2 row), functionally equivalent to ours' #302 exact-string guard on the current #264-form row (#308/#311 precedent). NEW_CANON unchanged at 98. Confirmed on the merged head: gen blob is still 7171b2d3 (the #314 blob).
- **Verified:** 3/3 on origin. TSV unchanged at 76,527 lines (3 blobs updated, 0 new).

## 87. #344 MERGED — Era-attires pipeline doc (2026-11-22 ~10:21 EST)

- **Commit:** `3508d72c13d9f13c49bac1e4a4b498bd0c87a593` (merged_at 2026-11-22T15:21:23Z). Base `dafa8b1c` (#340). Endpoint merge, mergeable=true (state unstable = known billing-failure CI).
- **Entries:** 1 file, pure addition: `docs/models/era-attires-pipeline.md` (+154/-0). No deletions. Verified merged on origin.

## 88. #321 MERGED — Other games 100%: wire tree-only bricks live (2026-11-22 ~10:22 EST)

- **Commit:** `dcad980fdba8c4e2d0f023e3a18567e2042b3924` (merged_at 2026-11-22T15:22:30Z). Base `ff2adb6a` (#320). Endpoint merge (mergeable read null/unknown at check time — GitHub recomputing after the head move — endpoint merge succeeded and verified).
- **Entries:** 3 files, pure additions: both engine files +10,482/-0 each (retarget auto-wire, hair, morphs, customization bricks spliced live), `tools/bricks-2k26/BANNON_RETARGET.html` +12/-0. No deletions. Verified merged on origin.

## 89. #323 MERGED — Other games 100%: vendor Jolt + three-mesh-bvh (2026-11-22 ~10:23 EST)

- **Commit:** `12d19e1f04badf5347dd31fd84c78393630d68df` (merged_at 2026-11-22T15:23:06Z). Base `ff2adb6a` (#320). Endpoint merge.
- **Entries:** 8 files, pure additions: both engine files +6/-0 each, `assets/vendor/jolt/` (Jolt 1.1.1 wasm-compat, LICENSE, VERSION-PIN.md), `assets/vendor/three-mesh-bvh/` (index.umd.js, LICENSE, VENDOR.md). No deletions. Verified merged on origin.

## 90. #324 MERGED — Book shows: finished arena + show for all 7 book shows (2026-11-22 ~10:35 EST)

- **Commit:** `4c3fb0d911c6424425d2fbaf9574785f9cce41e1` (Data API merge commit, parents `ecbb8dd1` + `3e2c8194`). Base `ff2adb6a` (#320). Endpoint merge 405'd (conflicts after #321) — resolved via merge3.py + api_merge.py.
- **Conflict:** exactly 1 diff3 conflict per engine file, both the EOF-append collision: ours added 10,470 lines (the #321 bricks) and theirs added 1,115 lines (the BANNON_BOOK_SHOWS brick) at the same anchor; base section empty. Resolved ours + theirs (resolve324.py). Line arithmetic closes exactly on both files (dist 104,335 + 11,135 + 1,115 = 116,585; src 93,629 + 10,789 + 1,115 = 105,533). diff ours-vs-merged = pure +1,115/-0 per file. Script-block open/close gap (19) is pre-existing in both sides, not introduced.
- **Entries:** 23 (2 resolved engine blobs + 21 new files: 7 show-arena JSONs, `data/bannon_book_shows.json`, `docs/BANNON_BOOK_SHOWS.md`, 7 arena renders, `tools/shows/*` ×4, `tools/harness/book_shows_truth.cjs`). Engine blob SHAs verified on origin post-merge (dist `02a1e01e…f1b2`, src `75ce27cc…b1c662`).
- **Note:** head moved mid-sweep — #346 (Penta '26 as Matador's third attire + v1.06 persona survey, `ecbb8dd1`) was merged by another lane at 15:26:09Z, between my #323 and #324 merges. Not a sweep PR; no collision.

## 91. #328 MERGED — Crowd placement fix (2026-11-22 ~11:5x EST)

- **Commit:** `b29d47b24c83360b84fad851d65fcbbedf4a73f6`. Base `2bc4c15c` (#350). The sweep lane's resume kit (merge328/) verified still valid against the moved head: engine blobs at `2bc4c15c` byte-identical to `4c3fb0d9` (dist `02a1e01e`, src `75ce27cc`), resolved-file SHAs matched the kit exactly (dist `97bae13f`, src `0c2bc646`), zero conflict markers, `BANNON_CROWD_PLACEMENT` present 7× per file, line counts 117,020/105,968, all 3 new-file paths still new (404). Blobs created via make_blob.py, entries-328.json (5 entries), api_merge. Verified on origin.

## 92. #332 MERGED — Crowd upgrade, all 14 real 2K26 bodies (2026-11-22 ~12:00 EST)

- **Commit:** `9aa375022163547b6744de481362e9a088f37ffa` (merged_at 2026-11-22T17:00:28Z). Parents `[b29d47b2, 58caef11]`. Endpoint merge (PUT /pulls/332/merge, merge_method=merge). The exec call timed out on session metadata but the merge RAN ANYWAY — verified by listing, never blind-retried (AGENTS.md lesson). Verified on origin.

## 93. #341 MERGED — Wire The Dogg, Jett Gnarly, Luna Gnarly + Chief Red Cloud (2026-11-22 ~12:05 EST)

- **Commit:** `53c9c5f345e68ba4953c9225c0b6d00dedd46a28` (merged_at 2026-11-22T17:05:47Z). Endpoint merge despite mergeable reading null/unknown (GitHub recomputing after the head move; #321 precedent). Verified on origin.

## 94. #331 MERGED — VADER/Mammoth (2026-11-22 ~12:21 EST)

- **Commit:** `076dbdec0a7dd6334e54f3b08896ab6df09a6d4b` (merged_at 2026-11-22T17:21:25Z). Merge-base `31aded41`. Manual era-PR merge: JSON + gen merged CLEAN (JSON blob `95e08371`, 220 chars = 219 ours + VADER, zero keys lost; gen blob `cc8f192e` == theirs, ours == base). Engines: 2 conflicts each (library tail rows + brick/TH lines together). resolve331.py: dispatch keep-ours for library + regen brick/TH, structural rebuild. lib 466 → 468 (+2 VADER pairs), defs 231 → 232, alts 64 → 65; alts row matches the generator rule; no new dupes; both GLBs present.
- **Entries:** dist `af9ce967`, src `25d2fd56`, JSON `95e08371`, gen `cc8f192e`, GLB vader_vpw2_2000.glb `63a42b3b`. Head had moved to `ee4dbca1` (#360, arena-crowd-data-2b, data/docs only) before the merge — all four file blobs verified byte-identical to the "ours" side, so the resolution stood; merged with base `ee4dbca1`. api_merge.py's final assert FAILED (branch head mismatch) because another lane's #361 merged 2 seconds later (17:21:27Z) — verified manually: `076dbdec` is the first parent of #361's commit `68c0802c`, PR #331 merged=True, all 5 blobs present at the new head. Lesson: verify by ancestry + blob presence, not exact head equality, under concurrent merges.

## 95. #339 MERGED — BLACK_TIGER/Onyx Stripe (2026-11-22 ~12:41 EST)

- **Commit:** `d9fef77d1553cd8e4914b2639f31d713d0bf4942` (merged_at 2026-11-22T17:41:05Z). Merge-base `c1ad11da`. Manual era-PR merge: JSON 1 conflict, gen 1 conflict, engines 4 conflicts each (alts/lib/defs tail rows + brick/TH). resolve339.py: JSON union (220 + BLACK_TIGER = 221 chars), gen NEW_CANON union (100 keys, VADER + BLACK_TIGER, no dupes, both era comments kept, ast.parse-verified), engines dispatch + structural rebuild (lib 468 → 470, defs 232 → 233, alts 65 → 66).
- **Stale dist:** head moved to `01a1b60f` (#363, audio-2k26-v2) which changed the dist blob (`af9ce967` → `860227a1`; src/JSON/gen unchanged) — re-ran the dist merge3 from the new head and re-resolved with resolve339_dist.py (diff vs new-ours +6/-2 lines only: the 4 BLACK_TIGER rows + brick/TH regen; audio content survives).
- **Entries:** dist `4eeea050`, src `a300b313`, JSON `15bdf53a`, gen `f8ec0d88`, GLBs `08a1bbe8` (black_tiger.glb, 4,397,644 B) + `0dc0cac7` (black_tiger_iv.glb, 420,520 B). api_merge call timed out on session metadata but RAN ANYWAY. Verified at the then-head `7ff916fd` (#367, whose first parent is `d9fef77d`): JSON/gen/GLB blobs intact; dist/src blobs changed by #367 as expected, but content-verified by downloading both engine blobs: BLACK_TIGER 2 lib rows + defs + alts rows present in both files, VADER rows intact, TH has `"BLACK_TIGER":1.973` and `"VADER":1.94`, brick has `"key":"BLACK_TIGER"`.

## 96. #342 MERGED — SHINSUKE_NAKAMURA/Hamlet True (2026-11-22 ~13:21 EST)

- **Commit:** `1f569c53854ca246ce3c5502605644ae199f8c0d` (merged_at 2026-11-22T18:21:08Z). Merge-base `dafa8b1c`. Manual era-PR merge: JSON 1 conflict, gen 1 conflict, engines 4 conflicts each. resolve342.py: JSON union (221 + SHINSUKE_NAKAMURA = 222 chars, blob `0f269418`), gen NEW_CANON union (101 keys, VADER + BLACK_TIGER + SHINSUKE_NAKAMURA, no dupes, all three era comments kept, ast.parse-verified), engines dispatch + structural rebuild (lib 470 → 473, defs 233 → 234, alts 66 → 67; alts row has entrance1 + ring2, rule-verified against alt_entries).
- **Head moved TWICE mid-merge:** #366 (2k26-textured-models) changed the dist only → v2 dist re-resolution (resolve342_dist.py, diff vs new-ours +7/-2); #370 (camera-fix-v3-tron-photo) changed BOTH engines → v3 re-resolution of both (resolve342_v3.py, +7/-2 each). JSON/gen merged files unchanged throughout, so only the engines were re-resolved. Merged with base `56c173ab` (#370).
- **Entries (8):** dist `ed6a090e`, src `bf94d2b1`, JSON `0f269418`, gen `7cc513ea`, GLBs `7e68bcb7` (50602, 11,338,564 B) + `111fcd34` (50604, 12,020,984 B) + `6e9953f6` (era_koc2, 11,583,868 B), tools/customize/apply_era_look.py `8fea2458`. 8/8 blobs verified at the merge head. TH has `"SHINSUKE_NAKAMURA":1.964`, VADER + BLACK_TIGER intact.

## 97. #322 MERGED — Other games 100%: splice the 10 PPP/M-Hero modules into the dist (2026-11-22 ~13:43 EST)

- **Commit:** `3bc237e5274a4d9b2ec4329903093745230c17ff` (merged_at 2026-11-22T18:43:01Z). Base `26ecb51b` (#373). Single-commit PR (`0701144c` on `ff2adb6a`), dist-only +9,038/-0, 77 commits behind at merge time — a 3-way merge would conflict everywhere, so spliced instead (splice322.py): base→theirs diff is a single contiguous 9,038-line insertion at the `BANNON_WH_PHYSICS — END` / `BANNON_RULES` anchor (verified by common prefix 55,967 + common suffix 48,369 lines), spliced onto the current dist right after the WH_PHYSICS END line. NOTE: 455 lines of later modules (incl. BANNON_AUDIO_2K26 from #363) now sit between the anchor and BANNON_RULES in the current dist — PPP goes right after the anchor, before them, reproducing the environment it was written against (nothing later depends on PPP; PPP depends only on what existed at `ff2adb6a`).
- **Modules (10):** PPP_RIG, PPP_XPBD, PPP_LOADERS, PPP_CONTACT, PPP_CONTACT_JOLT, PPP_BODY, PPP_FIGHT, PPP_ANIM, MHERO_PHYSICS, MHERO_CUSTOMIZE. Dist 117,227 → 126,265 lines; blob `8bd42dc4` (7,844,857 B), verified at the merge head. Dist rebuild from src still owed (per the PR's own commit message).

## 98. #358 MERGED — 2K26 full model audit, wave 1 (2026-11-22 ~13:53 EST)

- **Pushed + merged this session.** Push: `cd ~/workspace/bannon-2k26-model-audit && python3 push_pr.py` succeeded on the third attempt after the secondary rate limit cleared ~11:49 EST — commit `2f7f481141998d24008693c40f4c88373e7bcb4a`, branch `muse/2k26-model-audit-w1`, PR vs `muse/web-upgrade` (base `2bc4c15c`). The script's step-9 verification FAILED with "content mismatch on origin" for the JSON — a VERIFICATION ARTIFACT, not a bad push: the contents API truncates content for files >1MB (the JSON is 1,171,788 bytes). Verified properly by blob SHA: local `git hash-object` = `75f7190f57b5f347521bb4e8ecb9458594a387bd`, contents API at the branch returns the same SHA + size 1,171,788.
- **Merge commit:** `cbfe3adb90130770e710b7f5e1debb285263ed44` (merged_at 2026-11-22T18:53:30Z). Endpoint merge (mergeable read null/unknown — GitHub recomputing after the head move; #321/#341 precedent). 3 pure additions, all 3 paths 404 at the pre-merge head: `assets/data/2k26-model-audit-w1.json` (`75f7190f`, 1,171,788 B), `docs/2K26-HIDDEN-FINDS.md` (`4b6bd261`, 10,889 B), `docs/2K26-MODEL-AUDIT.md` (`7122be45`, 34,098 B). All 3 verified at the merge head, which is the current head.

## SWEEP 2026-11-22 ~10:06 (Mars: "don't hold any work hostage") — STATE

- **Sweep scope:** all open PRs vs `muse/web-upgrade` as of ~10:10 EST: #344, #342, #341, #339, #332, #331, #328, #324, #323, #322, #321 (+ #198 SKIP, content in via #220).
- **CI note:** all "unstable" states are the known repo-wide billing failure — verified via check-run annotation 137201303292 ("The job was not started because recent account payments have failed…"). Same 8 checks fail on every PR, including already-merged ones. Merges proceed on the established precedent.
- **Merged this sweep:** #344, #321, #323, #324 (entries 87–90 above).
- **#328 IN PROGRESS (blocked on GitHub secondary rate limit, see below):** merge3 done, 1 conflict per file, same EOF-append shape as #324 (ours 11,585 / base 0 / theirs 435). Resolved via resolve_eof_append.py with marker `BANNON_CROWD_PLACEMENT` (NOT `…_FIX` — the brick's window name has no `_FIX` suffix; the first attempt failed the marker assert and left the files unresolved — re-run with the right marker). Line arithmetic closes exactly (dist 104,498 + 12,087 + 435 = 117,020; src 93,792 + 11,741 + 435 = 105,968). diff ours-vs-merged = +435/-0 both files. Resolved files at `merge328/BANNON_v150.html.merged` + `.src.html.merged`; expected blob SHAs `97bae13f102cba6c4673f1457e854d6329bff29e` (dist) / `0c2bc646190e4e1d85cc0c2a3e17dfe616e1b75f` (src); POST bodies ready at `merge328/dist-body.json` + `src-body.json`; new-files TSV at `merge328/new-files.tsv` (3 files). Resume: create the 2 blobs, `python3 build_entries.py merge328/dist.sha merge328/src.sha merge328/new-files.tsv entries-328.json`, then `python3 api_merge.py 328 <current-head-full-sha> ee9a6deb63fb9685e9c70ce490a742d8b310b45d entries-328.json "Merge pull request #328 from mhvnsnt/muse/web-upgrade-crowd-placement-fix"`. NOTE: re-check the head before merging — if it moved past `4c3fb0d9`, the "ours" side is stale and merge3 must be re-run from the new head.
- **RATE LIMIT (2026-11-22 ~11:14 EST):** blob POSTs failed twice with HTTP/2 stream CANCEL, then curl returned "API rate limit exceeded for user ID 197314870" (secondary limit — core budget shows 2,435/5,000 remaining, core reset 2026-11-22T16:21:41Z). Per the hard-stop rule, all GitHub requests STOPPED for this attempt. Resume after the reset window; the secondary limit typically clears within minutes of the core reset.
- **Still to merge (all verified clean as of ~10:15 EST — RE-CHECK mergeable before each, the head moves):** endpoint candidates #332 (crowd all-14; deletions verified task-scoped — the "1 of 14 bodies, PREVIEW" code), #339 (Black Tiger; gen adds BLACK_TIGER to NEW_CANON), #341 (alias wiring; DIST-ONLY — .src.html not touched, src/dist drift note); manual resolutions #342 (Nakamura) + #331 (Vader) — all three era PRs append a NEW model_sources.json entry at the same tail position AND add one NEW_CANON key on the same gen line, so after the first merges the others conflict; resolve by union (JSON entries + NEW_CANON keys + structural engine rebuild); #322 (PPP dist splice, dist-only +9,038/-0 — re-splice the 10 modules onto the current dist at the `BANNON_WH_PHYSICS — END` / `BANNON_RULES` anchor).
- **Un-PR'd branches + final re-list:** NOT YET DONE (needs GitHub — do on resume). Also re-list open PRs on resume: #346 appeared mid-sweep, more may have landed.
- **Open PRs vs OTHER bases (out of sweep scope, for the parent):** #272/#270/#229 (wrestling-arcade — arcade side), #241 (claude-pickup-integration), #237/#166/#123 (main), #148/#147/#144/#140/#130/#121/#120/#118/#116 (stacked feature branches).

## SWEEP RESUME 2026-11-22 ~11:24–14:2x EST (lane ea4e2657) — STATE (SUPERSEDES THE 10:06 STATE ABOVE)

- **Rate limit:** GitHub SECONDARY limit persisted past the core reset (core 4,802/5,000, reset 11:21 EST; blob POSTs still 403'd at 11:28 and 11:41). CLEARED by ~11:49 EST — third audit-push attempt succeeded. Backoff filled with read-only prep (background `sleep` waiters get SIGTERM'd after ~64s — don't rely on them).
- **Sweep scope COMPLETE:** all 11 original PRs merged — #344, #321, #323, #324 (sweep lane, entries 87–90) + #328, #332, #341, #331, #339, #342, #322 (this resume lane, entries 91–97). Audit PR #358 pushed + merged (entry 98). **Head: `cbfe3adb90130770e710b7f5e1debb285263ed44` (#358, 2026-11-22T18:53:30Z).**
- **Merged this resume:** #328 (crowd placement), #332 (crowd all-14), #341 (Dogg/Jett/Luna/Chief Red Cloud wiring), #331 (VADER/Mammoth), #339 (BLACK_TIGER/Onyx Stripe), #342 (SHINSUKE_NAKAMURA/Hamlet True), #322 (PPP/M-Hero dist splice), #358 (audit wave 1). Roster JSON now 222 chars; NEW_CANON 101 keys; library 473 pairs; defaults 234; alts 67.
- **Concurrent-lane merges during this resume (not sweep PRs):** #350 (head at task start), #360, #361, #362, #363, #366, #367, #368, #370, #373. The head moved every few minutes — every merge re-checked the head + its four file blobs at push time (#331/#339/#342 all needed re-resolution or re-basing mid-merge; verify by ancestry + blob presence, never trust api_merge.py's head-equality assert under concurrent merges).
- **Still OPEN vs muse/web-upgrade (final re-list 2026-11-22 ~13:55 EST; NOT merged — outside the sweep scope, for the parent/coordinator to sequence):** #376 (2K26 100% handoff docs), #374 (fg-04 launcher layer, lane k), #372 (disk-cleanup lane B records), #371 (commentary desk: Cole/Callahan/Graves), #369 (ring steps from 2K26 PropsSet), #364 (John Ford face + hair fix — open + mergeable, renders shown to Mars ~13:26), #356 (FitGirl bf02+bf50 CAKs, lane k), #352 (2K26 combat data: 150 baked clips), #345 (handoff docs) + #198 SKIP (JOEMASHUPS — content in via #220). #348 (v3 ref colors) is CLOSED unmerged — superseded by #367 (merged by another lane); the deploy-hold on it is moot.
- **Un-PR'd branches check (DONE 2026-11-22 ~14:2x EST):** 200 branches total; 103 `muse/*` branches have no open PR. Compare vs web-upgrade head: **22 have commits NOT in web-upgrade** (all 646–665 commits behind — stale Nov 20–21 era work; 1–5 ahead each): a1-2k19-arenas (1), book-match-wiring (1), bookchar-numbers (2), community-cracked-rule (1), d4a-bios-a (2), d4b-bios-b (2), d4c-bios-c (1), deploy-2026-11-20 (2), industry-pull (1), k1-aki-move-study (1), k2-2k-move-study (1), k3-tekken-wmxix-koc2-study (2), koc2-vpw2-moveside (5), l1-canon-landing (1), m1-vpw2-movesets (2), m2-datatable-anim (2), m3-nomercy-moves (1), m4-wmxix-moves (1), mod-content-hunt (2), model-coverage (1), model-upgrade-sourcing (1), moveset-library-2k (3). The other 81 are fully merged (ahead=0). CAUTION: ahead>0 means the COMMITS aren't ancestors — the CONTENT may still be in via cherry-pick/re-application under different SHAs. Each of the 22 needs a per-branch content check before anyone PRs it; do not bulk-PR.
- **Follow-up steers NOT actioned by this lane (out of sweep scope — for the parent):** Black Tiger I + III push (re-base onto post-#339 head first; check the kit predates the real-mesh garment rebuild); Nakamura/NOAH swap PR queue (bases on the post-#342 head — that head now exists: `1f569c53` — and needs the landing lane's NOAH PR first).
- **Disk:** workspace was 148G logical vs ~143G quota at ~12:35 — OVER quota. All bulky merge intermediates cleaned after each merge (merge328/331/339/342/322 dirs now ≤2.3MB each; only .sha files + TSVs + resolvers kept). Measure with `du --apparent-size`, never df.

## 99. #376 MERGED — Docs: HANDOFF_2K26_100_PERCENT.md + CHECKPOINT.md (2026-11-22 ~14:42 EST)

- **Commit:** `2e654cfd04cb942e62f077e5ab4967a11e3d1ed6` (merged_at 2026-11-22T19:42:10Z). Endpoint merge. Docs only (3 files), based on the then-head `cbfe3adb`.
- **Verified:** merged=True on origin.

## 100. #378 MERGED — Docs: universal-rig master plan + coordination spec (2026-11-22 ~14:43 EST)

- **Commit:** `f4fc580b32dd0ce9fac05f53e38a760ad59c4316` (merged_at 2026-11-22T19:43:21Z). Endpoint merge. Docs only (3 files).
- **Verified:** merged=True on origin.

## 101. #379 MERGED — Lane B records part 2: disk-cleanup-round2 (2026-11-22 ~14:45 EST)

- **Commit:** `900bc5b8ac810b9b0d55235502f5cd8f31006d5c` (merged_at 2026-11-22T19:45:00Z). Endpoint merge. 107 files, records only.
- **Verified:** merged=True on origin.

## 102. #377 MERGED — Recover from Rapier borrow poison instead of freezing (2026-11-22 ~14:46 EST)

- **Commit:** `1f0ab339dcb503c4929dedbe8f3392fc42531869` (merged_at 2026-11-22T19:46:31Z). Endpoint merge. 3 files incl. both engine files; based on the then-head, clean.
- **Verified:** merged=True on origin.

## 103. #380 MERGED — Physics reconciliation: ONE physics (movement v1.2.0) (2026-11-22 ~14:48 EST)

- **Commit:** `664a4b2d5530ccb9c487517787ec63d6956fa074` (merged_at 2026-11-22T19:48:20Z). Endpoint merge. 7 files incl. both engine files; based on the then-head, clean.
- **Verified:** merged=True on origin.

## 104. #345 MERGED — Handoff docs: Bannon-side state, workstreams, rules, blockers (2026-11-22 ~14:49 EST)

- **Commit:** `be1fd17845d4239631ab01ba4d592e6b25e27e4c` (merged_at 2026-11-22T19:49:42Z). Endpoint merge. 7 files under docs/handoff/ (+1,253/−0).
- **Verified:** merged=True on origin.

## 105. #352 MERGED — 2K26 combat data: 150 baked clips from the 97 landed AnimIT clips (2026-11-22 ~14:51 EST)

- **Commit:** `bae0bede1272b09044b882f45222368420f37b51` (merged_at 2026-11-22T19:51:19Z). Endpoint merge. 100+ data files.
- **Verified:** merged=True on origin.

## 106. #356 MERGED — 2K26 FitGirl: bakedfile02 + bakedfile50 CAKs (lane k) (2026-11-22 ~14:53 EST)

- **Commit:** `89858ee498029c6f08454d0790f992e29357dc45` (merged_at 2026-11-22T19:53:04Z). Endpoint merge. 4 files.
- **Verified:** merged=True on origin.

## 107. #372 MERGED — Lane B records: disk-cleanup-round2 (2026-11-22 ~14:54 EST)

- **Commit:** `dc779a992ef9eac82697a9e9cad2f80cb2ce85e7` (merged_at 2026-11-22T19:54:42Z). Endpoint merge. 335 files, records only.
- **Verified:** merged=True on origin.

## 108. #374 MERGED — 2K26 fg-04 launcher layer: exe + decodable data (lane k) (2026-11-22 ~14:56 EST)

- **Commit:** `f5227122aec4f65a796c1012e235bc203603e43e` (merged_at 2026-11-22T19:56:16Z). Endpoint merge. 100+ files.
- **Verified:** merged=True on origin.

## 109. #371 MERGED — Commentary desk: Cole / Callahan (switching suits) / Graves (2026-11-22 ~14:57 EST)

- **Commit:** `8b6c928a6e773b3b0270a31d974dccaa740a6728` (merged_at 2026-11-22T19:57:54Z). Endpoint merge. 4 files incl. both engine files; clean despite the older base (`56c173ab`).
- **Verified:** merged=True on origin.

## 110. #369 MERGED — Ring steps: place both from the 2K26 PropsSet data (2026-11-22 ~14:59 EST)

- **Commit:** `94bc8a30a7cfb1402f6df388e06e6c5dff8d253a` (merged_at 2026-11-22T19:59:20Z). Endpoint merge. 8 files incl. both engine files; clean despite the older base (`83a2e3a1`).
- **Verified:** merged=True on origin.

## 111. #364 MERGED — John Ford face + hair fix (2026-11-22 ~15:40 EST)

- **Commit:** `832157db4d45b6b8b2bd4853020b37d8d91859b1` (merged_at 2026-11-22T20:40:14Z). Manual merge via merge3.py + api_merge.py (endpoint merge 405'd — mergeable=false; the steer warned the base move would conflict on the brick line). Merge-base `83a2e3a1` (the PR's parent); PR 1 ahead, 47 behind.
- **Files (8):** 5 clean takes (ours == base): registry.json → theirs `040e9174`, donors.json → theirs `0fe9ceec`, john_ford_default.glb → theirs `e460ddd0` (the fixed version), stubble_blonde.glb → theirs `1a4d66da` (new file; byte-identical to the old default, as designed), stubble.png → theirs `d1b18a81` (new file). 3 merge3'd: model_sources.json merged CLEAN (`7b466168` — 222 chars, SHINSUKE present, JF entry == theirs exactly, all non-JF entries == ours); both engines had exactly 2 conflicts each, same shape.
- **Engine conflicts:** hunk 1 = CHAR_ALT_MODELS tail — base empty, ours added SHINSUKE_NAKAMURA row, theirs added JOHN_FORD row → kept BOTH (ours first). Hunk 2 = BANNON_MODEL_SOURCES brick + CHAR_TARGET_HEIGHT — brick REGENERATED from the merged JSON (serialization verified byte-identical: `json.dumps(separators=(',', ':'), ensure_ascii=False)` reproduces ours' brick line exactly), TH line taken from ours (theirs == base there; ours added SHINSUKE_NAKAMURA:1.964). Resolver: `resolve364.py` (asserts: no markers, stubble_blonde 5 occurrences == theirs, both alts rows present once each, TH + brick carry SHINSUKE + JF ring2). Dist 128,309 → 128,311 lines (+2: alts row + library row); src 108,084 → 108,086. Blobs: dist `72ebf50c`, src `fb5bafea` (local `git hash-object` matches both).
- **Note:** the first endpoint-merge exec was interrupted with unknown outcome — verified by listing that it had NOT run (PR still open, mergeable=false) before proceeding with merge3; never blind-retried.
- **Verified:** all 8 blobs present at the merge head with exact SHAs.

## 112. #381 MERGED — Lane B records part 3: disk-cleanup-round2 (2026-11-22 ~15:46 EST)

- **Commit:** `a7d2b9679a6d3d12bd443282f10c05c948146075` (merged_at 2026-11-22T20:46:38Z). Endpoint merge. 196 files, records only. (Found on the mid-sweep re-list; also in the parent's STEER-SWEEP2-NEW-PRS.md.)
- **Verified:** merged=True on origin.

## 113. #383 MERGED — Lane B records part 4: disk-cleanup-round2 (2026-11-22 ~15:48 EST)

- **Commit:** `e2ed13ea8a26daafc8a4bbbcf16c10f40dae2d8c` (merged_at 2026-11-22T20:48:57Z). Endpoint merge. 36 files, records only. (Found on the mid-sweep re-list; also in the parent's STEER-SWEEP2-NEW-PRS.md.)
- **Verified:** merged=True on origin.

## 114. #384 MERGED — 2K26 bf01: create-a-moveset layouts + .mcd handoff (lane k) (2026-11-22 ~15:51 EST)

- **Commit:** `6f0e50d1cf8948318145befc1fb7c2c8f5eaaf8a` (merged_at 2026-11-22T20:51:18Z). Endpoint merge. (Found on the mid-sweep re-list.)
- **Verified:** merged=True on origin.

## 115. #385 MERGED — 2K26 full model audit, wave 2 (2026-11-22 ~16:10 EST)

- **Pushed + merged this session** (steer STEER-WAVE2-AUDIT-PUSH.md). Push script `~/workspace/bannon-2k26-model-audit/push_pr_w2.py` (adapted from the wave-1 script): HIDDEN-FINDS.md is an UPDATE (verified: the repo's wave-1 file is an exact prefix of the local 30,174 B file — pure append), the other two are new. Base `6f0e50d1` (#384 merge). Commit `f6df78f0dc3e05ca6418a95c9bca6edaf185053f`, branch `muse/2k26-model-audit-w2`.
- **Merge commit:** `3e65f2ab738e2092cc42db92bf7c7c60ca4258ad` (merged_at 2026-11-22T21:10:53Z). Endpoint merge.
- **Files (3):** `docs/2K26-HIDDEN-FINDS.md` (`95e65cb6`, 30,174 B — wave-2 section finds 21–44 + wave-1 corrections appended), `docs/2K26-MODEL-AUDIT-WAVE2.md` (`a8fb8314`, 11,814 B, new), `assets/data/2k26-model-audit-w2.json` (`89ff9abe`, 1,471,777 B, new — 937 entries, all with `wave2` blocks). Verified on origin BY BLOB SHA (contents API truncates >1MB files — wave 1's step-9 artifact).
- **Headline:** name join worked — 257 → 504 named of 937 charIds; 1343 = Chris Sabin, 453 = Jay Pierce, 969 = Piper Niven, 1097 = Matt Ador, Ava = Ava Moreno; sentinels 65529–65534 are DUMMY template profiles, not people.

## SWEEP 2 2026-11-22 ~14:35–16:1x EST (lane 56bca8e1) — STATE

- **Sweep scope COMPLETE:** 17 PRs merged — the 9 briefed (#364, #371, #369, #352, #345, #376, #374, #372, #356) + 4 found on the opening re-list (#377, #378, #379, #380) + 3 found on the mid-sweep re-list (#381, #383, #384) + wave-2 audit PR #385 (pushed + merged this session). 16 endpoint merges, 1 manual (#364). **Head: `3e65f2ab738e2092cc42db92bf7c7c60ca4258ad` (#385, 2026-11-22T21:10:53Z).**
- **Roster counts:** model_sources.json still 222 chars (no new characters this sweep); library +1 (JOHN_FORD stubble row), alts +1 (JOHN_FORD ring2) from #364. NEW_CANON unchanged at 101.
- **Rate limit:** core 4,936/5,000 at session end (reset 20:21 UTC replenished it). No secondary-limit events this session.
- **Still OPEN vs muse/web-upgrade (final re-list ~16:1x EST):** #382 (VM sweep: TNA Impact PS2 — DRAFT, pieces pending VM — do NOT merge until the lane marks it ready) + #198 SKIP (JOEMASHUPS — content in via #220). Nothing else open. The main-port lane (0c41b496) will open port PRs later — out of this sweep's scope.
- **HELD items (not actioned — preconditions unmet, for the parent/next sweep):**
  - **Black Tiger I + III push:** STILL HELD — the era-fix lane is actively working (files modified minutes before this check; bt_i/ii/iii tops + morphs in progress) and its real-mesh garment rebuild has NOT landed. Kit at `~/workspace/bannon-era-attires/black-tiger-versions/wiring/` predates the rebuild; re-base onto the post-#339 head when the hold lifts.
  - **Nakamura/NOAH swap PR:** STILL QUEUED — `assets/models/2k26/raja_ascendant/raja_ascendant_default.glb` is still 404 on web-upgrade (landing lane's NOAH PR not landed). The era GLB in the kit is current: v6 from the hair-fix lane (7,195,380 B, md5 ad32615ba059cb340e5f946bf6846d23). Push when the NOAH PR lands (kit: STEER-NAKAMURA-SWAP-QUEUE.md + splice_swap.py/verify_swap.py/PR_BODY.md).
- **Scope note (parent, ~15:49):** the merge sweep covers Bannon muse/web-upgrade ONLY — it does NOT cover western-heart PRs (separate repo; 43 open WH PRs are the arcade side's).
- **Disk:** merge364 intermediates cleaned after the merge (kept: .sha files, resolve364.py, entries-364.json, merged JSON). Measure with `du --apparent-size`, never df.

## 116. #391 MERGED — rings: wire six/eight-sided rings (2026-11-22 ~17:23 EST)

- **Commit:** `39413de49b265ed8f87f12200e6404180a58c021` (merged_at 2026-11-22T22:23:35Z). Endpoint merge by sweep-3 attempt 1 (lane 1b673e4b). 12 files, +1930/−7, base `2ce41ce0`, head `5dcbff89` (creator picker, N-sided brick, UE BuildRing, deploy lists).
- **Verified:** merged=True on origin (verified by sweep-3 attempt 2 during backfill — attempt 1 logged nothing before dying on a DB pool timeout ~17:40 EST).

## 117. #389 CLOSED UNMERGED — rings: wire six/eight-sided rings (DUPLICATE) (2026-11-22 ~17:24 EST)

- **Closed** 2026-11-22T22:24:42Z by sweep-3 attempt 1 (lane 1b673e4b) — duplicate of #391 (13 files, +2450/−7, base `3e65f2ab`, head `0ca9b326`). The dedup call from the sweep-3 brief: merge the complete one (#391), close the duplicate. #391's branch (muse/rings-wiring-2k) carried the creator picker + N-sided brick + UE BuildRing; #389's (muse/rings-nsided-wiring) was the overlapping earlier attempt.
- **Verified:** state=closed, merged=false on origin.

## CONCURRENT MERGE (not this sweep) — #396 MERGED — 2K26 models batch 2: 14 female refs + 5 pre-extracted (2026-11-22 ~17:42 EST)

- **Commit:** `9f27395b2121b42dd6fa69466dc0c6fee7af7838` (merged_at 2026-11-22T22:42:05Z). Merged by the landing lane (its own batch PR under Mars's landing authorization), NOT by the sweep. 23 files, +1237/−10, base `39413de4`, head `0105fd7e`. Batch: 14 female referee models + 5 pre-extracted (Goldust, Garcia, Eddie, HBK, Kelly) — the archive.org pre-extracted models landing.
- **Verified:** merged=True on origin; head after merge `9f27395b` (parents `39413de4` + `0105fd7e`).

## SWEEP 3 2026-11-22 ~17:23– EST (attempt 1: lane 1b673e4b, died ~17:40 on DB pool timeout; attempt 2: lane 80c1795c, spawned ~17:52)

- **Attempt 1 did:** merged #391 + closed #389 as duplicate, logged NOTHING. Attempt 2 backfilled entries 116–117 + the #396 concurrent-merge note above (all verified on origin first).
- **Queue at attempt-2 start (re-listed ~17:58 EST):** #386 Tripo #1 Kiko Tanaka default swap (3 files, +57/−19, base 3e65f2ab); #387 commentary desk JSON seat fields (2 files, +18/−2, mergeable=true); #388 roster + movesets for all 591 audit people (7 files, +47714/−18, state=DIRTY — manual merge); #392 Gap 5 rebrands (3 files, +34/−0); #393 Audio v5 (22 files, +288/−8, mergeable=true); #394 docs (19 files, +5107/−0); #395 hidden props registry (6 files, +29335/−0); #397 Bannon branding on every arena surface (18 files, +3304/−0, base 9f27395b = current head, mergeable=true). SKIP: #382 (DRAFT) + #198 (standing SKIP).
- **Head at attempt-2 start:** `9f27395b2121b42dd6fa69466dc0c6fee7af7838` (#396, 2026-11-22T22:42:04Z). Rate limit 3,910/5,000.

## 118. #397 MERGED — Bannon branding on every arena surface (2026-11-22 ~18:02 EST)

- **Commit:** `90d826154b29c4b15989712b8e4497f22eeb4ee2` (merged_at 2026-11-22T23:02:19Z). Endpoint merge. 18 files, +3304/−0, base `9f27395b` (= head at merge time), head `dcb3539e`. Generated hero art replaces all commercial marks on arena surfaces (Mars's ~10:20 arena order).
- **Verified:** merged=True on origin; branch head = merge commit; parents `9f27395b` + `dcb3539e`; 18 files on the merge commit.

## 119. #387 MERGED — Commentary desk: normalize JSON seat fields so desk GLBs load (2026-11-22 ~18:03 EST)

- **Commit:** `0698dc421da1bb10ee996eb21944bd05a2270f0d` (merged_at 2026-11-22T23:03:51Z). Endpoint merge. 2 files, +18/−2, base `3e65f2ab`, head `8edd486d`.
- **Verified:** merged=True on origin; branch head = merge commit.

## 120. #393 MERGED — Audio v5: 8 commentary stingers + 10 entrance themes (2026-11-22 ~18:04 EST)

- **Commit:** `63e7c58b7e191acbade35ca8895aa5d212661b2f` (merged_at 2026-11-22T23:04:07Z). Endpoint merge. 22 files, +288/−8, base `2ce41ce0`, head `6e520a1c` (lines_3, music_6, music_4).
- **Verified:** merged=True on origin; branch head = merge commit.

## 121. #394 MERGED — docs: hidden assets catalogues, Story Mode plan, missing arenas, Face Club/Shinobi, gap-5 rebrands, hidden-assets + match-engines bricks (2026-11-22 ~18:05 EST)

- **Commit:** `a3d9b36c96343c6c937c475a11b25f99b2f0c282` (merged_at 2026-11-22T23:05:13Z). Endpoint merge. 19 files, +5107/−0, base `2ce41ce0`, head `91cc4524`.
- **Verified:** merged=True on origin; branch head = merge commit.

## 122. #395 MERGED — hidden props: wire 819-prop registry into the game (2026-11-22 ~18:05 EST)

- **Commit:** `957c28e9d924fdfa9d5fd6c79890203894b5876a` (merged_at 2026-11-22T23:05:50Z). Endpoint merge. 6 files, +29335/−0, base `2ce41ce0`, head `13f4a8e0` (picker brick + PropsSet).
- **Verified:** merged=True on origin; branch head = merge commit.

## 123. #392 MERGED — Gap 5 rebrands approved (free-only) (2026-11-22 ~18:06 EST)

- **Commit:** `cd5e8fdee1b2dd674321d5555dafb130804f656e` (merged_at 2026-11-22T23:06:52Z). Endpoint merge (mergeable stayed `unknown` on the API — the endpoint merge itself is the probe; it went through clean). 3 files, +34/−0, base `2ce41ce0`, head `f18c35e1` (JCW Lunacy → NETFED, GM Construct → PROVING GROUND, Nuketown → SANDLOT).
- **Verified:** merged=True on origin; branch head = merge commit.

## 124. #400 MERGED — Body proportions: continuous pose drive (2K26-grounded fix, supersedes #333) (2026-11-22 ~18:15 EST)

- **Commit:** `76388e55c5ead0dd2bd5dbf55e10cb0845766f9d` (merged_at 2026-11-22T23:15:22Z). 2 files, +200/−26, base `cd5e8fde` (= head at merge time, right after #392), head `0e4c43cd`, branch `muse/body-proportions-fix`. Parallel-transport aim, _cj re-apply, H_ helper exclusion — the 2K26-grounded deform fix Mars ordered ~09:24; supersedes the #333 measured-lengths interim fix. Merged while attempt 2 was still alive (it died ~18:24) — by attempt 2 in its last minutes or directly by another lane; attempt 2 logged nothing for it before dying, so attempt 3 backfilled this entry.
- **Verified:** merged=True on origin; parents `cd5e8fde` + `0e4c43cd`; 2 files on the merge commit. Head after merge `76388e55`.

## SWEEP 3 2026-11-22 (attempt 3: lane af0ed8ea, spawned ~18:39 EST)

- **Attempt 2 did:** merged #397/#387/#393/#394/#395/#392 (entries 118–123, all endpoint merges, all verified) + backfilled entries 116–117 and the #396 concurrent-merge note. Died ~18:24 on a compaction timeout (infrastructure, not a task failure) before logging #400 or merging the rest of the queue.
- **Attempt 3 backfill:** entry 124 (#400, verified on origin first). Entries 116–117 + the #396 note re-verified present and correct.
- **Queue at attempt-3 start (verified ~18:26 EST, re-listed at spawn):** #386 Tripo #1 Kiko swap; #388 roster + movesets for all 591 audit people (state=DIRTY at ~17:58 — expect a manual merge); #398 Lane C PR1 (239 files, lane DONE ~18:38, settled, open + mergeable). SKIP: #382 (DRAFT) + #198 (standing SKIP). #399 targets muse/wrestling-arcade — out of scope.
- **Head at attempt-3 start:** `76388e55c5ead0dd2bd5dbf55e10cb0845766f9d` (#400, 2026-11-22T23:15:22Z). Rate limit 4,598/5,000.

## 125. #398 MERGED — Lane C (VM sweep round 2): land finished-lane harness evidence + a1 arena manifests (2026-11-22 ~18:44 EST)

- **Commit:** `6acbbaa1fd6bf15ca7fcdce90b1874d45d90ef33` (merged_at 2026-11-22T23:44:11Z). Endpoint merge. 239 files, +285163/−0, base `cd5e8fde`, head `5c69420b`, branch `muse/lane-c-vm-sweep-2026-11-22`. Lane C resume lane finished and the PR was settled (open + mergeable, 239/239 blob SHAs verified on origin by the arcade side; VM copies deleted, ~224 MB freed).
- **Verified:** merged=True on origin; parents `76388e55` + `5c69420b`; 239 files on the merge commit; branch head = merge commit.
- **README DIVERGENCE (flagged by the arcade side — record for future ports):** #398 creates `docs/evidence/vm-sweep-2026-11-22-round2/README.md` (3,379 B) on web-upgrade, and #399 creates the SAME path on `muse/wrestling-arcade` with DIFFERENT content (777 B). No merge conflict here (different bases — #398 is a new file on web-upgrade), but a future port/sync between the branches must RECONCILE/COMBINE the two README versions instead of clobbering one.

## 126. #386 MERGED — Tripo #1: Kiko Tanaka default swap + 4 library rows (2026-11-22 ~19:27 EST)

- **Commit:** `67fd4dbbcaf827b7e9648b96c40a00f0c14b8d80` (merged_at 2026-11-23T00:27:36Z). MANUAL merge (state=dirty, base `3e65f2ab`, head `63b996e7`). 3 files, +57/−19. model_sources.json merged CLEAN via merge3.py (diff3). Each HTML file had exactly ONE conflict: the 2-line `BANNON_MODEL_SOURCES` brick + `CHAR_TARGET_HEIGHT` block (minified single lines) — resolved STRUCTURALLY with resolve386.py: verified theirs changed ONLY the KIKO_TANAKA/JAGER/TARZANIAN_DEVIL entries vs base and ours touched none of them, then spliced theirs' entry bytes into ours' brick (no re-serialization, no float drift); heights line taken from ours (theirs==base). Kiko default now `kiko_tanaka_attire02.glb` (Tripo); Muta relabelled "Muta (2K25)" as ring2/legacy; + JAGER coat/repaired, TARZANIAN_DEVIL skinned, MAIME library rows.
- **Verified:** merged=True on origin; parents `6acbbaa1` + `63b996e7`; all 3 blob SHAs on the new head match the merged blobs exactly (dist `20c408f2`, src `1a20c4e6`, json `2a31f190`); 0 conflict markers; brick parses with 241 characters (ours' 19 post-base additions preserved); no duplicate library rows introduced.

## 127. #401 MERGED (by another lane, recorded here) — Land everything batch 1: 18 verified bricks (2026-11-22 ~19:39 EST)

- **Commit:** `c1fe9df86b20b3e46b9275e2699a0bcb9d2cf7c3` (merged_at 2026-11-23T00:39:51Z). Branch `muse/landing-everything-1`, head `a1e186cf`. 21 files, +11,362/−0, ALL under `tools/` (bricks-2k26 append fix, comebacks-multiman, diving-finishers, fill-gaps, moveset-creator, rings N-sided, show-mode wiring + created-arenas picker). NOT merged by sweep 3 — landed by the landing lane while #388 was being prepared. No files overlap the #388 merge set, so no re-work was needed (verified by SHA at push time, see #388 entry).

## 128. #403 MERGED (by another lane, recorded here) — Docs: consolidate 2026-11-22 handoff (2026-11-22 ~19:52 EST)

- **Commit:** `236f5ff6380e88e2182bfbd9939b2bef39512399` (merged_at 2026-11-23T00:52:49Z). Branch `muse/handoff-docs-consolidated`, head `95bbf75c`. 3 files: `docs/CHECKPOINT.md`, `docs/HANDOFF_2K26_100_PERCENT.md`, `docs/HANDOFF_CURRENT_WORK.md`. NOT merged by sweep 3 — landed while #388 was being prepared. No overlap with the #388 merge set (verified by SHA at push time).

## 129. #388 MERGED — Roster + movesets for all 591 audit people (2026-11-22 ~20:11 EST)

- **Commit:** `2bd33d7d470409e762fe61e4e4a1ec7f8ac4c58e` (merged_at 2026-11-23T01:11:57Z). MANUAL merge (state=dirty, base `3e65f2ab`, head `f28312e1`). 7 files, +47,714/−18. The 3 moveset files merged CLEAN via merge3.py (ours==base on all three, took theirs). `roster.json` + `model_sources.json` each had exactly ONE conflict — both sides appending entries at the end of the array — resolved as a UNION with resolve388.py (ours' entries + theirs' entries, ours wins collisions). Each HTML file had TWO conflicts in the brick region: the "Registers the N new characters" comment + the `BANNON_MODEL_SOURCES` brick / `CHAR_TARGET_HEIGHT` lines — resolved with resolve388_html.py (brick is the whole model_sources.json inlined as JSON; round-trip byte-equality verified before re-serializing; comment recomputed from the merged status counts).
- **HEAD MOVED DURING THE MERGE (caught by the push-time SHA check):** #401 + #403 landed while #388 was being prepared (head `67fd4dbb` → `236f5ff6`). The merge was REBASED onto `236f5ff6` — all 7 ours SHAs re-fetched at the new head and confirmed IDENTICAL (neither concurrent merge touched the #388 file set), so the prepared blobs stood unchanged. Merging onto the stale `67fd4dbb` would have silently reverted #401/#403.
- **Collisions (3, ours kept — real models beat #388's 1.88 m placeholder stubs):** `REFEREE_F_00` (referee_f_00/base.glb), `REFEREE_F_2_00` (referee_f_2_00/base.glb), `SHAWN_MICHAELS` (Survivor Series 1997 glb). Verified byte-equal to ours' entries in the merged file.
- **Verified:** merged=True on origin; parents `236f5ff6` + `f28312e1`; all 7 blob SHAs on the new head match the merged blobs exactly (dist `fd10e42b`, src `2266f1f0`, moveset_2k26_index `8bc17e9c`, moveset_priority `849c24f2`, roster_movesets `74e5ea4a`, model_sources `605e5b55`, roster `ae45d3da`); 0 conflict markers; merged model_sources.json = 738 characters (222 base + 19 ours + 500 theirs − 3 collisions), 738 unique keys, valid JSON; merged roster.json = 651 entries (82 + 1 Cody + 568), 0 collisions; merged brick == merged JSON character-for-character (738 chars); merged heights map = 738 keys; both HTML files pass `node --check` and execute to 738/738; #401's `tools/` files + #403's docs files confirmed present at the new head; comment line now reads "Registers the 612 new characters (607 roster candidates + 5 Numbered)".

## SWEEP 3 COMPLETE (2026-11-22 ~20:1x EST, attempt 3 lane af0ed8ea)

- **Final head:** `2bd33d7d470409e762fe61e4e4a1ec7f8ac4c58e` (#388 merge). Sweep-3 queue CLOSED: every PR in the brief is merged, skipped per standing rules, or out of scope.
- **Merged by sweep 3 (all attempts):** #391, #397, #387, #393, #394, #395, #392, #398, #386, #388 (10 merges) + #389 closed as #391's duplicate. **Merged concurrently by other lanes (recorded in this log):** #396, #400, #401, #403. **Skipped:** #382 (DRAFT), #198 (standing skip). **Not touched:** #399 (base `muse/wrestling-arcade`).
- **Final counts (head `2bd33d7d`, vs sweep-2 end `3e65f2ab`):** model_sources.json characters **738** (was 222, +516); roster.json entries **651** (was 82, +569); NEW_CANON keys **101** (unchanged); MODEL_LIBRARY **509 rows / 507 unique (name,url) pairs** (was 486/484, +23/+23); CHAR_MODEL_DEFAULTS **256 entries / 255 unique** (was 238, +18); CHAR_ALTS **2 entries** (unchanged); CHAR_ALT_MODELS **69 char keys / 155 alt entries, all unique** (was 68/153, +1/+2); brick characters **738**, heights keys **738**; comment "612 new characters (607 roster candidates + 5 Numbered)".
- **Pre-existing defects found while counting (NOT introduced by this sweep — both present in base `3e65f2ab`, follow-up fodder):** (1) `MAIME` appears TWICE in CHAR_MODEL_DEFAULTS (later entry wins at runtime; harmless but sloppy). (2) The library pair `('VADER · Vader RAW \\', 'assets/models/2k26/the_cubist/the_cubist_vader_raw_12.glb')` is listed twice in MODEL_LIBRARY (note the trailing backslash in the name — likely an escaped-quote artifact).
- **NEW OPEN QUEUE (arrived during sweep 3, NOT merged — needs a sweep 4 brief):** #406 (Arena parts from 2K26, lane g6), #407 (16-influence skins: lossless JOINTS_0..3 converter + gate A11, re-convert cactus_jack + torrie_wilson — CONVERTER change, needs the stale-union check against the live head), #409 (all mod-pack decoded clips — 135 AnimIT K26 JSONs), #411 (2K26 choosable bricks: 1,877 picker options across 28 systems). All open, non-draft, mergeable=null at last check (~20:1x EST). Mars ordered ~20:09 "merge everything clean → testable playable deployable build" — the parent should scope sweep 4 from that order + this queue.

## SWEEP 4 2026-11-22 ~20:30 EST (lane 5aa74446)

- **Queue at sweep-4 start (verified ~20:30 EST):** #406 arena parts g6; #407 16-influence converter + gate A11 (CONVERTER change — stale-union check required vs live head); #414 Black Tiger torso crush + real singlets (follow-up to #339); #415 Nakamura KoC2 era torso crush (follow-up to #342). All open, non-draft, mergeable=true, mergeable_state=unstable. SKIP: #382 (DRAFT) + #198 (standing SKIP). #399 targets muse/wrestling-arcade — out of scope.
- **Queue correction (parent, ~20:32 EST):** #409 + #411 were ALREADY merged by their own lanes before sweep 4 started (see concurrent-merge entries 130–133 below) — verified in head, NOT re-merged. #414 + #415 added to the queue in their place.
- **Head at sweep-4 start:** `81593c0f14bd9b86a99fe057887f95b3d240f705` (#409 merge, 2026-11-23T01:20:25Z). Rate limit 4,331/5,000.
- **Also in scope:** fix the two pre-existing dupes sweep 3 found (MAIME twice in CHAR_MODEL_DEFAULTS; the_cubist_vader_raw_12.glb twice in MODEL_LIBRARY) as a small fix-up commit on a sweep branch + PR, merged in this sweep.

## 130. #408 MERGED (by its own lane, recorded here) — Brawl Arenas: selectable picker brick (48 arenas) (2026-11-22 ~20:12 EST)

- **Commit:** `65c1041c6c46c0ff677d526250d40b9210153d12` (merged_at 2026-11-23T01:12:43Z). Branch `muse/brawl-arenas-2026-11-22`, head `01b9f9e4`. 2 files, +494/−0. NOT merged by sweep 4 — self-merged by its lane between sweep 3's end and sweep 4's start.
- **Verified:** merged=True on origin; commit is an ancestor of head `81593c0f`.

## 131. #411 MERGED (by its own lane, recorded here) — Land 2K26 choosable bricks: 1,877 picker options across 28 systems (2026-11-22 ~20:15 EST)

- **Commit:** `4f601c73ee2c6d9ca6ff6faab0b72cb7d7ecf589` (merged_at 2026-11-23T01:15:15Z). Branch `muse/choosable-2k26-bricks`, head `b1403db8`. 6 files, +1,342/−0. NOT merged by sweep 4 — self-merged by its lane between sweep 3's end and sweep 4's start.
- **Verified:** merged=True on origin; commit is an ancestor of head `81593c0f`.

## 132. #412 MERGED (by its own lane, recorded here) — CAW infinite: unlimited CAW slots, attire slots and layers (2026-11-22 ~20:15 EST)

- **Commit:** `55f4f1cec61ed24b15a67ce03ebfc607ce0b9db6` (merged_at 2026-11-23T01:15:58Z). Branch `muse/caw-infinite`, head `fdb4c472`. 3 files, +587/−0 (44/44 headless tests pass per title). NOT merged by sweep 4 — self-merged by its lane between sweep 3's end and sweep 4's start.
- **Verified:** merged=True on origin; commit is an ancestor of head `81593c0f`.

## 133. #409 MERGED (by its own lane, recorded here) — Land all mod-pack decoded clips — 135 AnimIT K26 JSONs (2026-11-22 ~20:20 EST)

- **Commit:** `81593c0f14bd9b86a99fe057887f95b3d240f705` (merged_at 2026-11-23T01:20:25Z). Branch `muse/all-animations-mod-moves`, head `bcec4533`. 141 files, +4,054/−9 (135 clip JSONs under assets/moves/2k26/clips-animit/ + clips-manifest.json + MOD_MOVES_REGISTRY.json + clips brick v1.1.0 + deploy lists + CHECKPOINT.md). NOT merged by sweep 4 — self-merged by its lane between sweep 3's end and sweep 4's start. Head at sweep-4 start.
- **Verified:** merged=True on origin; parents `55f4f1ce` (#412) + `bcec4533`; branch head = head `81593c0f`.

## 134. #406 MERGED — Arena parts from 2K26: real announce desk, bells, pedestal, entrance, lighting, fence, step types (lane g6) (2026-11-22 ~20:41 EST)

- **Commit:** `2cd0353ed4fc73f1662a11623aa33a031bfb8eab` (merged_at 2026-11-23T01:41:51Z). Endpoint merge. 39 files, +1,872/−0, zero deletions (merge gate clean). Base `81593c0f` (= head at merge time), head `3c35eb8b`, branch `muse/arena-parts-2k26-g6`. 29 arena GLBs under assets/reference/wwe2k26/glb/arena/ (ring bells, announcer tables + covers + monitors + chairs, stairs, desk/stage/production lights + rigs, entrance lift + curtain, chain-link fence, title-belt pedestal, Hollywood star door) + arena-parts brick in both engine files (+767 lines each) + docs/ARENA_PARTS_2K26.md + 6 evidence renders + tools/harness_arena_parts_2k26.py.
- **Verified:** merged=True on origin; parents `81593c0f` + `3c35eb8b`; 39 files on the merge commit; branch head = merge commit. Post-merge head check (verify_head.py): model_sources.json 738 characters / 738 unique keys; roster.json 651 entries; brick==JSON==738 in BOTH engine files, heights 738 keys; library 509 rows / 508 unique pairs; defaults 257 entries / 255 unique; alt_models 69 char keys / 155 alt entries; CHAR_ALTS 2 entries; node --check PASS on extracted scripts of both files (src needed the build-time `<!--@BANNON_MODULES@-->` placeholder stripped + .mjs for top-level await — extraction artifacts, not file defects); 0 conflict markers.
- **Counting correction vs sweep 3:** sweep 3 reported defaults 256 entries / 255 unique with MAIME the only dupe, and library 509/507. Re-counted at BOTH `2bd33d7d` and `2cd0353e` with row-level parsing: defaults are 257 entries / 255 unique with TWO dupes (JAGER + MAIME — the JAGER dupe was already present at `2bd33d7d`, sweep 3's method missed it); library is 509 rows / 508 unique pairs with ONE duped pair (the cubist Vader RAW '12 row, listed twice). All three dupes are pre-existing (in base `3e65f2ab` or earlier) and are fixed by this sweep's fix-up commit (see entry 138). Alt-model urls: 155 entries / 154 unique urls — one url shared across two char keys (legitimate sharing, not a dupe; verified during the fix-up).

## 135. #407 MERGED — 16-influence skins: lossless JOINTS_0..3 converter + gate A11, re-convert cactus_jack + torrie_wilson (2026-11-22 ~21:20 EST)

- **Commit:** `5c68dad1f20916eaba950e7d14f0cbe76b59995b` (merged_at 2026-11-23T02:20:26Z). Endpoint merge. 11 files, +9,082/−144. Base `236f5ff6` (#403), head `b0d27246`, branch `muse/16-influence-reconvert`. Converter emits ALL influences up to 16/vertex across JOINTS_0..3 (strongest first, only needed sets emitted); parent-walk redistribution survives only as the >16 fallback; gate A11 (influence complete) added to verify_gate.py + verify_gate_jboy.py; A1 structure check + vector-strip + YOBJ repair generalized from hardcoded sets 0+1 to ALL sets present; texture_glbs.py BIN-padding fix; docs/2k-skinning/16-INFLUENCE.md + 16-influence-audit.json; cactus_jack + torrie_wilson re-converted GLBs.
- **STALE-UNION CHECK (required — converter change; the #313 lesson):** CLEAN, verified by full diff, not by trust. (1) All 9 PR files: base blob SHAs == head blob SHAs at merge time (no concurrent change to any of them since base `236f5ff6`). (2) `tools/mcd2glb/mcd.py` (the parser carrying BONE detection / BLENDINDICES / OOM cap) is NOT touched by the PR — identical SHA `2d6320ea` on head and PR branch, so the head's parser stands untouched. (3) mcd2glb.py's −63 lines are the old top-4 selection code, replaced by the up-to-16 emission; vector-strip, degenerate-vert pinning, and parent-walk redistribution (as the >16 fallback) all preserved. (4) The gate/repair diffs only generalize JOINTS_0/1-only logic to all sets + add A11; removed lines are docstrings and the replaced JOINTS_0-only checks. (5) All 7 PR .py files pass `python -m py_compile`. (6) Both re-converted GLBs verified on disk: valid GLB v2, lengths consistent, JOINTS_0+JOINTS_1 present (cactus_jack 8,059,836 B / 16 meshes; torrie_wilson 14,658,120 B / 20 meshes).
- **HEAD MOVED DURING THE MERGE (caught by the pre-merge head check):** #419, #420, #417 landed while #407 was being checked (head `2cd0353e` → `8ef9656d`). The endpoint merge rebased onto `8ef9656d` automatically; none of the three touched #407's file set (verified: all 9 base SHAs == head SHAs at the new head too — the check ran against `2cd0353e` and the concurrent merges touched only tools/bricks-2k26, CAS, weapons/clips, docs). No re-work needed.
- **Verified:** merged=True on origin; parents `8ef9656d` + `b0d27246`; 11 files on the merge commit.

## 136. #419 MERGED (by its own lane, recorded here) — CAS reconciled: one swap rule set, beard carrier, picker wiring + hair growth + CAW infinite (2026-11-22 ~21:11 EST)

- **Commit:** `50d4aeb42f3dba620bbf2cb4452438703be069f8` (merged_at 2026-11-23T02:11:23Z). Branch `muse/cas-swap-reconciled`, head `a8befb51`. 21 files, +17,200/−0. NOT merged by sweep 4 — self-merged by its lane while #407 was being checked.
- **Verified:** merged=True on origin; commit is an ancestor of head `58ce1c4f`.

## 137. #420 MERGED (by its own lane, recorded here) — PWM haul wired: NETFED/PROVING GROUND rebrand, 13 textured weapons, 60 Tribute clip ranges (2026-11-22 ~21:12 EST)

- **Commit:** `5107af23a353da7e86205dc48ba97e66fce18b07` (merged_at 2026-11-23T02:12:18Z). Branch `muse/pwm-haul-wired`, head `fe981cae`. 10 files, +1,672/−0. NOT merged by sweep 4 — self-merged by its lane while #407 was being checked.
- **Verified:** merged=True on origin; commit is an ancestor of head `58ce1c4f`.

## 138. #417 MERGED (by its own lane, recorded here) — Append + wire all: Tier 0, show-mode, brawl, choosable, clips v1.1.0, CAW infinite (unified append_all.py) (2026-11-22 ~21:15 EST)

- **Commit:** `8ef9656dcc8831bb1d97f011fd1e6f91063a2c0d` (merged_at 2026-11-23T02:15:54Z). Branch `muse/append-wire-all`, head `ea900cc0`. 4 files, +725/−2. NOT merged by sweep 4 — self-merged by its lane while #407 was being checked. Was the head when #407 merged (see entry 135).
- **Verified:** merged=True on origin; commit is an ancestor of head `58ce1c4f`.

## 139. #422 MERGED (by its own lane, recorded here) — Tier 0 append pack: fixed append scripts + show-mode wiring + hidden-assets + N-sided ring bricks (coordinator lane D) (2026-11-22 ~21:26 EST)

- **Commit:** `58ce1c4f9e8f72a29fe1ddbf5b6280b9914e4174` (merged_at 2026-11-23T02:26:47Z). Branch `muse/content-tier0-append`, head `ca622535`. 7 files (docs/bannon-tier0-append-pack.md + 6 tools/bricks-2k26 files). Manual merge commit (parents `5c68dad1` + `ca622535`, no "Merge pull request" line — Data-API merge by coordinator lane D). NOT merged by sweep 4 — landed right after #407. Head at the time of this entry.
- **Verified:** merged=True on origin; parents `5c68dad1` (#407) + `ca622535`; branch head = head `58ce1c4f`.

## SWEEP 4 — QUEUE ADDITION (parent steer STEER-ADD-418.md, 2026-11-22 ~21:39 EST)

- **#418 ADDED** (real movesets for the 8 empty-moveset people — Heenan, Heyman, Cole, Chad Patton + 4 more; branch `muse/empty-movesets-8`, created 2026-11-23T02:06:40Z, open + mergeable, not self-merged). Queue order now: #406 ✓, #407 ✓, #414, #415, #418, then the dupe fix-up. New open PRs NOT in this queue (for a sweep 5): #416 (Creator: Create-A-Show + Create-An-Arena), #421 (Port main #347 — Port A), #423 (Audio v6).

## 140. #414 MERGED — Era fix: Black Tiger torso crush + real singlets + accuracy (follow-up to #339) (2026-11-22 ~21:53 EST)

- **Commit:** `c12f6a2bf3a3b5cea9d421ff3d59a26863612e34` (merged_at 2026-11-23T02:53:45Z). Endpoint merge. 8 files, +63/−10. Base `81593c0f`, head `2c266503`, branch `muse/era-fix-black-tiger`. Torso crush fixed at the source mesh (+16% chest morph, mid-torso dip gone, verified by measurement); singlets rebuilt as the REAL M_Tops garment mesh from Eddie's 2K22 attire (not painted textures — the real-clothing rule); designs corrected vs real-life photos; ring1 = real Black Tiger II (black singlet + black tights, gold wings, white tape), red scorpion tights demoted to ring5 as a creative alternate (no real-life evidence); ring2 relabelled Black Tiger III (KoC2) — the KoC2 model is Silver King's III, not Romero's IV; NEW ring3 Black Tiger I (Mark Rocco) + ring4 Black Tiger III (Silver King) GLBs + ring5 II red GLB; black_tiger.glb (default) rebuilt; gen_model_wiring.py alt_entries now iterates ring3/ring4/ring5 — FIXES the known toolchain gap (ring3+ attires missed the quick alts switcher).
- **Merge-gate check:** the −10 deletions are the two ring2 relabels + the bio rewrite + 3 HTML line swaps — all within the task's scope, no other characters touched. No deletions outside the task.
- **Verified:** merged=True on origin; parents `58ce1c4f` + `2c266503`; 8 files on the merge commit; branch head = merge commit. Post-merge head check (verify_head.py): model_sources.json 738 characters / 738 unique keys; roster.json 651 entries; brick==JSON==738 in BOTH engine files, heights 738 keys; library 512 rows / 511 unique pairs (+3 new Black Tiger GLBs; the one pre-existing cubist dupe persists for the fix-up); defaults 257/255 (JAGER + MAIME dupes persist for the fix-up); alt_models 69 char keys / 158 alt entries (+3 ring3/4/5 alts — the gen fix working); CHAR_ALTS 2 entries; node --check PASS on both files; 0 conflict markers.

## 141. #415 MERGED — Era fix: Nakamura KoC2 era torso crush (follow-up to #342) (2026-11-22 ~22:03 EST)

- **Commit:** `25243aaf0e12188964c6628360cfae5facb284b9` (merged_at 2026-11-23T03:03:33Z). Endpoint merge. 1 file, +0/−0 (binary GLB swap). Base `81593c0f`, head `ca348505`, branch `muse/era-fix-nakamura`. Replaces `assets/models/2k19/shinsuke_nakamura/shinsuke_nakamura_era_koc2.glb` with the torso-crush-fixed rebuild (the #342 era GLB). No JSON/HTML/wiring changes — the crush fix is mesh-only, so counts are unchanged from entry 140 by construction.
- **Verified:** merged=True on origin; parents `c12f6a2b` + `ca348505`; exactly 1 file on the merge commit; GLB blob SHA at the new head = `534fb3a5` = the PR version (base/head were both `6e9953f6` before the merge — no concurrent change to the file); branch head = merge commit.

## 142. #418 MERGED — Real movesets for the 8 empty-moveset people (Heenan, Heyman, Cole, Stephanie, Patton, staff, NPC, skeleton) (2026-11-22 ~22:12 EST)

- **Commit:** `fc0e9de4a726c0b0ff1cfb7296e013a118c4e965` (merged_at 2026-11-23T03:12:50Z). Endpoint merge. 12 files, +30,758/−99. Base `2cd0353e` (#406), head `2539b25c`, branch `muse/empty-movesets-8`. Fills the 8 empty movesets from the wave-2 audit (charIds 249, 273 Ring Bell Staff 2017, 274, 276, 374, 444, 554 Michael Cole, 663 Referee Chad Patton) + updates index.json, roster-2k26.json, gaps.md, README.md. Method (verified in the Cole file): base template = charId 1238 (Captain Lou Albano's shared 2K26 manager moveset, 283 slots) + hand-built custom slots (signature/finisher block 38–47 + situation-matched slots), every move a NAMED record in 2k26-moves.json (CAMMoveData) — no invented move IDs; the file is honest that the slots are hand-built, not decoded game data, and the decoded 36-vector/combos/paybacks are kept untouched.
- **Merge-gate check:** all 12 files: base blob SHAs == head blob SHAs at merge time (no concurrent change since base `2cd0353e`). The −99 deletions are the stub moveset contents being replaced by full movesets + the roster-2k26.json 24-line swap — all within the task's scope.
- **Verified:** merged=True on origin; parents `25243aaf` + `2539b25c`; 12 files on the merge commit; branch head = merge commit. All 10 JSON files parse as valid JSON at the new head (8 movesets 75,566–100,781 B each; index.json `2650aea8`; roster-2k26.json `eebb4514`). Post-merge head check (verify_head.py): model_sources.json 738 characters / 738 unique keys; src/data/roster.json 651 entries (ae45d3da); brick==JSON==738 in BOTH engine files, heights 738 keys; library 512 rows / 511 unique pairs; defaults 257/255; alt_models 69 char keys / 158 alt entries; CHAR_ALTS 2 entries; node --check PASS on both files; 0 conflict markers.

## ROSTER-CLOBBER INVESTIGATION (parent steer, 2026-11-22 ~22:16 EST) — NO CLOBBER, FALSE ALARM

- **Report:** the teams lane reported roster.json at head is 59 entries (blob `f1c97f84`), not the 651-entry post-#388 roster (blob `ae45d3da`), and that a merge after 01:39 UTC clobbered it.
- **Verdict: NO CLOBBER. The teams lane read the wrong path.** There are TWO roster.json files in the repo:
  - `src/data/roster.json` — the LIVE roster: blob `ae45d3da`, 750,515 B, **651 entries**, intact at head `fc0e9de4` (verified by this sweep at every head since `2cd0353e`: 2cd0353e, 58ce1c4f, c12f6a2b, fc0e9de4 — same blob every time). #388 wrote this path; no merge since has touched it.
  - `roster.json` (repo ROOT) — the blob the lane cited: `f1c97f84`, 94,758 B, **59 entries** (first entries Bannon, Cierra, Marquis). A STALE LEGACY copy, last modified 2026-11-21T06:19:43Z (merge PR #157) — untouched for 2+ days, predates #388 by a day. It was never clobbered; it was simply never updated when the roster moved to src/data/.
- **Engine check:** the engine HTML does NOT fetch either roster.json at runtime — the single `roster.json` mention in BANNON_v150.html is a code COMMENT ("Roster ids (roster.json) for the seeded characters"); the live roster is built from the inlined BANNON_MODEL_SOURCES brick + ROSTER_SPEC/ROSTER_ALL. Neither file is load-bearing at runtime, but src/data/roster.json is the canonical data file.
- **Registry check (all verified at head `fc0e9de4`, see entry 142):** model_sources 738/738 unique; library 512 rows / 511 unique pairs; defaults 257 entries / 255 unique; alts 69 char keys / 158 alt entries; CHAR_ALTS 2; brick==JSON==738 both files; heights 738. NOTHING regressed — no restore needed, no fix-up commit issued for this. (Note: the parent's steer quoted sweep-3 counts — library 509/507, defaults 256/255, alts 155/69 — which predate #414's +3 library rows / +3 alts and this sweep's recount corrections; the actuals above are current.)
- **FOLLOW-UP (for the parent, NOT done by this sweep):** the stale root `roster.json` is a trap — a second lane has now tripped on it. Recommend deleting it or syncing it to src/data/roster.json so no other lane reads the 59-entry copy as the roster. Left in place by this sweep (deletion is outside the sweep brief and other tooling may reference the path — needs a program decision, not a merge-sweep call).

## SWEEP 4 — QUEUE ADDITION 2 (parent steer, 2026-11-22 ~22:16 EST)

- **#434 ADDED** (Teams + factions system — 26 book teams, BANNON_TEAMS brick, purely additive, 4 files; branch `muse/teams-factions`, head `54687aba`, base `25243aaf`, open + mergeable). Queue order now: #406 ✓, #407 ✓, #414 ✓, #415 ✓, #418 ✓, #434, then the dupe fix-up.

## 143. #434 MERGED — Teams + factions system (2K26-style): roster Teams view, Universe team editor, book teams (2026-11-22 ~22:30 EST)

- **Commit:** `b8f8179062e46f10b22baa81ab86545859549460` (merged_at 2026-11-23T03:30:59Z). Endpoint merge. 4 files, +1,200/−0, purely additive. Base `25243aaf` (#415), head `54687aba`, branch `muse/teams-factions`. NEW assets/data/bannon_teams.json (26 book teams: The Alliance, Corporate Structure, Agents of Chaos & Temptation, Independent Variables, The Outsiders, D-Generation Sex [DX renamed per Book 6 line 63], The Cabinet, The Dynasty, The Masterpiece, The Dynasty Authority, The Bash Brothers, The Resistance, The Administration, The Iron Directorate, The Gallery, The Noise, The Pit, The Temple, The Subterranean League, The New Breed, The Temple Faction, The Gamer Regime, The Wizard Gang, Marquis & The Guardian, The Coven, NWC) + NEW assets/js/bannon_teams.js (BANNON_TEAMS brick: roster Teams view + Universe team editor) + 1-line script include in each engine file.
- **Merge-gate check:** both HTML files: base blob SHAs == head blob SHAs at merge time (no concurrent change since base `25243aaf`). Zero deletions.
- **Verified:** merged=True on origin; parents `fc0e9de4` + `54687aba`; 4 files on the merge commit; branch head = merge commit. bannon_teams.json parses as valid JSON at the new head (`428ffb3c`, 19,409 B, 26 teams); bannon_teams.js passes `node --check`. Counts unchanged from entry 142 by construction (no registry files touched) — confirmed again at the final head check (see sweep-4 summary).

## SWEEP 4 — QUEUE ADDITION 3 (parent steer, 2026-11-22 ~22:30 EST)

- **#435 ADDED** (canon matching batch 1 — NEW src/data/canon_matching.json, purely additive, 1,286 lines, 0 deletions; 25 people full treatment: 17 book fits + 8 originals). **#439 ADDED** (Raja/Nakamura fold — 8 files, +117/−101; folds SHINSUKE_NAKAMURA into RAJA_ASCENDANT, 738→737 chars; v6 era default; NOAH base ring1; blue Krishna HELD). Queue order now: #406 ✓, #407 ✓, #414 ✓, #415 ✓, #418 ✓, #434 ✓, #435, #439, then the dupe fix-up.
- **PR B HELD (explicit):** canon_patch_prB.json + push_pr_b.py in ~/workspace/bannon-canon-matching/ — do NOT run until Mars approves the Batch 1 names (the numerology is tied to unapproved names).
- **Survey owed:** all open PRs vs muse/web-upgrade, full list (the Raja lane notes #416 + #421 may touch the same engine files).

## 144. #435 MERGED — Canon matching Batch 1: canon_matching.json (25 proposals + 2 decided) (2026-11-22 ~22:36 EST)

- **Commit:** `834b723da1da03721e83b5356c28925c559618f2` (merged_at 2026-11-23T03:36:14Z). Endpoint merge. 1 file, +1,286/−0, purely additive (NEW src/data/canon_matching.json). Base `fc0e9de4` (#418), head `0bc64ae2`, branch `muse/canon-matching-batch1`. 27 entries (25 proposals + 2 Mars-decided), format bannon-canon-matching v1; the file itself states PROPOSALS are not canon until Mars approves them (DECIDED entries are Mars-ruled) — nothing in it changes live canon data. Classification summary over 529 targets; 7 need-new-entry; 9 flags. The 6 Book-5-purge-victim fits (Blitz, Avalanche, Pyro, Voltage, The Patriot, The Widowmaker) are flagged in the file + MEMORY as a question pending with Mars — merging the PROPOSALS file does not decide it.
- **Verified:** merged=True on origin; parents `b8f81790` + `0bc64ae2`; 1 file on the merge commit; branch head = merge commit. canon_matching.json parses as valid JSON at the new head (`3f446d36`, 43,775 B, 27 entries). Counts unchanged by construction (no registry files touched). PR B (numerology/astrology patch) stays HELD per the parent steer — NOT run.

## SWEEP 4 — QUEUE ADDITION 4 (parent steer, 2026-11-22 ~22:35 EST)

- **#428, #429, #430, #431 ADDED** (land-everything PRs, all open + mergeable, verified on origin, pure additions): #428 Kishin references (23 files, docs/kishin-references/); #429 full-sweep images + reports (193 files, assets/branding/ + docs/full-sweep-2026-11-21/); #430 gallery sheets v2 (16 files, docs/gallery/); #431 anim-proof videos (8 files, docs/evidence/anim-proof/). Queue order now: #406 ✓, #407 ✓, #414 ✓, #415 ✓, #418 ✓, #434 ✓, #435 ✓, #439, #428, #429, #430, #431, then the dupe fix-up. NOTE (parent): all four show mergeable_state unstable, but the failing checks fail identically on the base heads themselves (pre-existing repo-wide CI breakage, no branch protection) — same situation as #414/#415, not a blocker.

## 145. #439 MERGED — Raja is Nakamura: v6 era default, fold SHINSUKE_NAKAMURA into RAJA_ASCENDANT (2026-11-22 ~22:42 EST)

- **Commit:** `11329789e2022f1732a84fbb21c566d2ac35766b` (merged_at 2026-11-23T03:42:04Z). Endpoint merge. 8 files, +117/−101. Base `fc0e9de4` (#418), head `8db7f975`, branch `muse/raja-nakamura-fold`. Mars's ruling (~20:44): Nakamura IS Raja — one character. SHINSUKE_NAKAMURA folded out of model_sources.json + roster.json; RAJA_ASCENDANT canon_name "Raja", default = the v6 era GLB (NOAH base, long shaggy hair, silver/white pants, orange boots); NOAH base → ring1; ring2 2K23 Ring, ring3 KoC2 Era 2004 (2K23 Port), ring4 KoC2 2004, ring5 Krishna Blue (HELD, as a later attire per Mars's order). Roster entry renamed in place: id hamlet_true → raja, dna SHINSUKE_NAKAMURA_V1 → RAJA_ASCENDANT_V1, canon_name "Hamlet True" → "Raja", height 1.964 → 1.88, group WWE 2K26 → Independent. 3 new GLBs: raja_ascendant_default.glb (NOAH base, 5,279,968 B), raja_ascendant_era_koc2.glb (v6 era), shinsuke_nakamura_koc2.glb (KoC2, 407,600 B). gen_model_wiring.py +8/−2.
- **Merge-gate check:** the −101 deletions are the SHINSUKE entries + the Hamlet True labels — the fold itself, Mars-ordered, all within the task's scope. HTML files differed base-vs-head only by #434's 1-line script include (different region, no conflict — GitHub mergeable=true). model_sources.json, roster.json, gen_model_wiring.py: base SHAs == head SHAs.
- **Verified:** merged=True on origin; parents `834b723d` + `8db7f975`; 8 files on the merge commit; branch head = merge commit. Post-merge head check (verify_head.py): model_sources.json **737 characters / 737 unique keys** (738→737); roster.json 651 entries (net 0 — rename in place); brick==JSON==737 in BOTH engine files, heights 737 keys; library 515 rows / 514 unique pairs (+3 Raja GLBs); defaults 256 entries / 254 unique (SHINSUKE default removed; JAGER + MAIME dupes persist for the fix-up); alt_models 69 char keys / 162 alt entries (+4 folded attires); CHAR_ALTS 2 entries; node --check PASS on both files; 0 conflict markers. Era GLB md5 `ad32615ba059cb340e5f946bf6846d23` (7,195,380 B) — byte-identical to the swap lane's v6 build. All 3 new GLBs valid GLB v2. Grep of all four registry files at the new head: ZERO occurrences of "Hamlet True" or "SHINSUKE_NAKAMURA" — the fold is complete.

## 146. #428 MERGED — Land Kishin Liger reference set (docs/kishin-references) (2026-11-22 ~22:57 EST)

- **Commit:** `d0afaceceeb248de9991ddb02d65fa79b0ff9fc2` (merged_at 2026-11-23T03:57:11Z). Endpoint merge. 23 files, +56/−0, all added (docs/kishin-references/ — the 19 verified Kishin reference images + 2 contact sheets + REFERENCES.md from the Kishin reference work). Base `58ce1c4f`, head `4dc14b40`, branch `muse/land-kishin-references-2026-11-22`.
- **Verified:** merged=True on origin; parents `11329789` + `4dc14b40`; 23 files on the merge commit; branch head = merge commit. Counts unchanged by construction (docs/images only).

## 147. #429 MERGED — Landing: full-sweep images + reports (2026-11-21 batch) (2026-11-22 ~23:00 EST)

- **Commit:** `818818b819df73178109a38d824bff895e33efec` (merged_at 2026-11-23T04:00:42Z). Endpoint merge (mergeable was null/unknown at check time — GitHub computed it during the merge call; the merge itself succeeded cleanly). 193 files, +5,557/−0, ALL added (assets/branding/ + docs/full-sweep-2026-11-21/ — the google-pro-max consolidated report, 170-repo survey, 8 generative images). Base `c12f6a2b`, head `3193c3f3`, branch `muse/land-full-sweep-2026-11-22`.
- **Verified:** merged=True on origin; parents `d0afacec` + `3193c3f3`; 193 files on the merge commit; branch head = merge commit. Counts unchanged by construction (docs/images only).

## 148. #430 MERGED — Gallery v2: land version sheets + index (2026-11-22 ~23:03 EST)

- **Commit:** `6dbdbcdc4b502eca7a119e98b9313c964519b27a` (merged_at 2026-11-23T04:03:17Z). Endpoint merge. 16 files, +317/−0, all added (docs/gallery/ — version gallery v2 sheets + index). Base `c12f6a2b`, head `848da8a0`, branch `muse/land-gallery-v2-2026-11-22`.
- **Verified:** merged=True on origin; parents `818818b8` + `848da8a0`; 16 files on the merge commit; branch head = merge commit. Counts unchanged by construction (docs/images only).

## 149. #431 MERGED — Anim proof: land German Suplex proof videos (2026-11-22 ~23:05 EST)

- **Commit:** `f9494263af9efe76b1a40af5520d659f98d2be1e` (merged_at 2026-11-23T04:05:27Z). Endpoint merge (mergeable was null/unknown at check time — GitHub computed it during the merge call; the merge itself succeeded cleanly). 8 files, +0/−0, all added (docs/evidence/anim-proof/ — the 4 side-by-side German Suplex proof videos + frames). Base `c12f6a2b`, head `8de9e848`, branch `muse/land-anim-proof-2026-11-22`.
- **Verified:** merged=True on origin; parents `6dbdbcdc` + `8de9e848`; 8 files on the merge commit; branch head = merge commit. Counts unchanged by construction (video evidence only).

## SWEEP 4 — QUEUE ADDITION 5 (parent steer, 2026-11-22 ~23:02 EST)

- **#421 + #441 ADDED** (main port complete, ORDER MATTERS — A first, then B): #421 Port A (#347 alone — 49 entries incl. 39 repaired GLBs + engine pair structural splice with only the 4 genuine code hunks); #441 Port B (#349–#357 stacked on A's head — BANNON_K26 native 2K26 clip-playback brick, BANNON_SCULPT balloon guard, ring_mat.glb TAKE-THEIRS repair, #355 deploy-files union). #441 shows mergeable:false — EXPECTED (B stacks on A, not yet merged; head moved past A's base). Resolve B's engine conflicts at merge time; all port hunks documented for re-application in ~/workspace/bannon-main-port-2/PORT_LOG.md + merge_results_*.json (Port A 4 hunks, #351 hunk 2, #353 K26 brick, #354 2 hunks). Queue order now: #406 ✓, #407 ✓, #414 ✓, #415 ✓, #418 ✓, #434 ✓, #435 ✓, #439 ✓, #428 ✓, #429 ✓, #430 ✓, #431 ✓, #421, #441, then the dupe fix-up.

## 150. #421 MERGED (MANUAL) — Port main #347 (2K26 integration) to muse/web-upgrade — Port A (2026-11-22 ~23:3x EST)

- **Commit:** `467dac5de487255fe11722f5bacf9f354a12b63b` (merged via api_merge.py; PR closed + merged=True on origin). Manual merge — the PR was mergeable:false / dirty. Parents `f9494263` + `d9610f60`. 48 files on the merge commit.
- **WHY MANUAL (two conflicts, both resolved by design, not by git):**
  1. **torrie_wilson_default.glb — BINARY CONFLICT, KEEP OURS.** The port branch (built on 2cd0353e) carries main's torrie (`a7ac300a`, = main eb352e4b); the head carries #407's 16-influence re-conversion (`29fc8054`, merged AFTER the port branch was built). Merging the PR as-is would have REGRESSED the 16-influence conversion. Excluded torrie from the merge entries — the head's `29fc8054` stands. Verified at the new head.
  2. **Engine pair — STALE FINALS, RE-SPLICED.** The port branch's engine finals were built on 2cd0353e; the head has since gained #414 (Black Tiger ring3/4/5 + library rows), #434 (teams script include), #439 (Raja fold: 737-char brick). Taking the port's finals wholesale would have CLOBBERED all three. Re-applied Port A's 4 code hunks onto the CURRENT head's engine files with splice421.py (anchor-based, same markers as the port lane's splice_engine.py): verified theirs-vs-base is ONLY the 4 hunks (+35/−2 each), all additions belong to the hunks, merged-vs-ours is ONLY the 4 hunks, generated sections byte-identical to ours, brick line identical (737-char fold preserved), node --check PASS on both. New blobs: html `6c9ac43d`, src `c40df45a`.
- **Other 46 files — TAKE THEIRS (clean applies, verified):** 38 repaired GLBs (main's #347 versions; web-upgrade matched the pre-#347 base for all of them per the port lane's classification — the 126 diverged GLBs were KEEP OURS and are NOT in this PR), CLAUDE.md, docs/HANDOFF_CURRENT_WORK.md (union-append: head's content + main's Claude 2K26-integration section), docs/MUSE_HANDOFF_COMMERCIAL_GRADE.md, index.html + public/index.html (main's #347 index pair — root index is the stale v116 on web-upgrade; the v3 deploy rule about never deploying the root index still stands), tools/harness/render_truth.cjs, tools/harness/rig2k_probe.cjs (new), tools/model_diag/fix_2k_euler.cjs (new). All 6 modified non-GLB files verified SAME between base 2cd0353e and head f9494263 (no head-side changes to conflict); both new files verified absent at head. #419/#420/#417 file lists checked — zero overlap with #421's files.
- **Stale-union check (from the brief):** the port lane's PORT_LOG.md + merge_results_347.json document every diverged file: mcd.py KEEP OURS (main's is the stale wave-3h 2-layout BONE detection — the #313 regression; ours has wave-3i 3-variant + OOM cap), registries KEEP OURS (structural JSON union identical to ours), all 4 tool files + build_moveset_sources.py KEEP OURS (merge3 all-ours, byte-identical), manifest.json + clips-manifest + BANNON_CLIPS2K26.html KEEP OURS. The port does NOT regress the head anywhere.
- **Verified at 467dac5d (verify_head.py, verify-sweep4-421/):** model_sources 737/737, roster 651, brick==JSON 737 in BOTH engine files, heights 737, library 515/514 (cubist dupe — known fix-up item), defaults 256/254 (JAGER + MAIME dupes — known fix-up items), alts 69/162, CHAR_ALTS 2, node --check PASS both. Counts identical to the pre-port head — the port changed no registry counts, as designed. Spot blobs: austin_theory `6b55be14` (port), rig2k_probe.cjs present, torrie `29fc8054` (ours).

## SWEEP 4 — QUEUE ADDITION 6 (parent steer, 2026-11-22 ~23:37 EST)

- **#447 ADDED** (hidden 2K26 wire-up 100% + all 737 characters on the roster — branch muse/hidden-wireup-2k26, commit d08a0855, base f9494263, mergeable:true, 11/11 blob SHAs verified): roster 651 → 744 (+93), model_sources 737 (renames only), index +9, priority +39. Merge AFTER #421 + #441 (the port PRs keep ours' registries, so #447's registry changes land on top). Queue order now: ... #431 ✓, #421 ✓, #441, #447, then the dupe fix-up.

## 151. #441 MERGED (MANUAL) — Port main #349–#357 to muse/web-upgrade — Port B (2026-11-23 ~00:1x EST)

- **Commit:** `f35d1e47efc226d84e0ade2084bdc7ce94f352e8` (merged via api_merge.py; PR closed + merged=True on origin). Manual merge — the PR was mergeable:false / dirty (expected: B stacks on Port A's branch head d9610f60, and sweep 4 merged A as a different commit 467dac5d). Parents `467dac5d` + `e74b0878`. 17 files on the merge commit.
- **Entries (17 = Port B's incremental set from entries_port_b_*.json):**
  - **13 clean take-theirs** (head verified == each chain's starting point, or file absent): HANDOFF.md `913215f2` (#355 final), ring_mat__bakedfile01.glb `e00c4e3d`, big_e_outfit.glb `b9121176`, bron_breakker_outfit.glb `b675b9fd`, index.html + public/index.html `70752044` (#354 final), rig2k_probe.cjs `08a2afe9`, fix_skin_complete.cjs `f5f201b2` (new), ring_mat.glb `a8ada40c` (TAKE-THEIRS skin-complete repair — the v3 ring-mat-load fix), docs/HANDOFF_CURRENT_WORK.md `c1741242` (#357 final), k26_play_truth.cjs `d9012e70` (new), CLAUDE.md `b60314e3`, selection-all-verified.json `5f44eb89` (new — 932 moves / 4,829 clips).
  - **Engine pair — merge3 on Port A final** (base = Port A's finals `6d932382`/`72af5af9`, ours = head `6c9ac43d`/`c40df45a`, theirs = Port B finals `e62c8e55`/`57d27ad0`). CLEAN, no conflicts — the #265 failure mode does not apply here because theirs' generated sections are byte-identical to base's. Verified: merged-vs-ours is ONLY the Port B hunks (+149/−2: #351 hunk 2 — BPHYS.step rebuild line; #354 SCULPT guard +15 lines; #354 crowd wedge +6/−1; #353 BANNON_K26 126-line brick +1 at EOF); merged-vs-theirs is ONLY the head-side changes (#414 Black Tiger relabels, #434 teams include, #439 Raja fold); generated sections byte-identical to ours (484 lib / 238 defs / 81 alts by the splice regex); brick line md5-identical to ours; BANNON_K26 defined exactly once per file; node --check PASS both. New blobs: html `7db3699b`, src `2ce219ff`.
  - **Deploy files — merge3 + hand union, preserving #417.** #417 (merged AFTER the port branch point) changed BOTH deploy files, so taking Port B's blobs wholesale would have REGRESSED #417. merge3 gave 1 conflict each, both resolved as unions: bundle_apk_assets.cjs = theirs' #355 comment rewrite + ours' props comment + ours' 'assets/props/2k26' + theirs' 5 runtime folders (all 6 present, verified); build_deploy_tree.py = theirs' 5 folders in WHOLE_DIRS + ours' comment + ours' 3 dirs (assets/modes/matchtypes/creation) + ours' 5 EXTRA_FILES JSONs + theirs' docstring rewrite (all verified). node --check + py_compile PASS. New blobs: bundle `b5bf6789`, deploy `3c3620f6`.
- **Verified at f35d1e47 (verify_head.py, verify-sweep4-441/):** model_sources 737/737, roster 651, brick==JSON 737 in BOTH engine files, heights 737, library 515/514 (cubist dupe — known fix-up item), defaults 256/254 (JAGER + MAIME dupes — known fix-up items), alts 69/162, CHAR_ALTS 2, node --check PASS both (310 blocks — the K26 brick added one). Counts identical to the pre-port head — the port changed no registry counts, as designed. (First verify run was SIGTERM'd by a daemon/service restart ~00:0x; re-run completed clean.)
- **Main port COMPLETE on web-upgrade:** all 7 main merges (#347/#349/#351/#353/#354/#355/#357) now ported. BANNON_K26 native clip playback + BANNON_SCULPT balloon guard + skin-complete ring_mat + #355 deploy union + selection file are all in the head.

## SWEEP 4 — QUEUE ADDITION 7 (parent steer, 2026-11-22 ~23:54 EST)

- **#446 ADDED** (Pablo: exactly 3 Tripo attires up front + 2 Goldust reskins — branch muse/pablo-goldust-blackreign, commit cb979d02, base f9494263, mergeable:true, 6 files +73/−18, all blobs verified): merge AFTER #447 — #447 rewrites the same registry files (model_sources, roster, library, alts), so #446's PABLO rows may need re-splicing onto the post-#447 head; verify the PABLO rows + the 2 new GLB blobs at merge time. Keep the fixes: attire02 mislabel corrected ("Black Reign" → The Abstract), 3 dangling library rows + 3 dangling alts items + dead legacy_default pointer removed. Queue order now: ... #421 ✓, #441 ✓, #447, #446, then the dupe fix-up.

## 152. #447 MERGED — Hidden 2K26 wire-up 100% + all 737 characters on the roster (2026-11-23 ~00:2x EST)

- **Commit:** `b0a989435a48a7d80b7fc8274060164a82b1c644` (merged_at 2026-11-23T05:16:45Z). Endpoint merge (mergeable:true, state unstable — pre-existing CI breakage, not a blocker). 11 files, +7,090/−658. Base `f9494263`, head `d08a0855`, branch `muse/hidden-wireup-2k26`.
- **Verified:** merged=True on origin; parents `f35d1e47` + `d08a0855`; 11 files on the merge commit; branch head = merge commit. The endpoint merge succeeded cleanly despite the head having moved past the PR's base (#421/#441 changed the engine files' code regions; #447 changes only the brick/heights lines — different regions, git merged them).
- **Contents:** 36 renames (announcers/refs/managers/crew/staff) + TOM (822) as his own character + 1010–1015 cut block + 106 RKO lead bios; 40-team table + 107 DLC codenames + 61 referee era-looks as NEW data files (2k26-teams.json +1,395, 2k26-dlc-codenames.json +662, 2k26-referee-eras.json +487, 2k26-hidden-finds.json +271); moveset_2k26_index.json +302/−121 (index +9); moveset_priority.json +658/−69 (priority +39); model_sources.json +234/−234 (renames only); roster.json +3,020/−230 (651 → 744); engine pair +2/−2 each (brick + heights lines only — the renames).
- **BRICK LUSTER verified wired:** model_sources `characters[264]/key` = "BRICK_LUSTER"; roster entry id `brick_luster`, name "Brick Luster", dna "BRICK_LUSTER_V1", bio cites Mars's 2026-11-22 canon-name ruling + Brock '01 charId 264 + unique 254-slot moveset + exclusive move 54742; moveset index renames `2k26_264` → `brick_luster` with the era-attire note (343 modern + 1423 '13). (Note: model_sources.json is a dict with a `characters` LIST — a top-level key check for BRICK_LUSTER false-negatives; the key lives at characters[264].key.)
- **Verified at b0a98943 (verify_head.py, verify-sweep4-447/):** model_sources 737/737, roster **744** (+93 ✓), brick==JSON 737 in BOTH engine files, heights 737, library 515/514 (cubist dupe — known fix-up item), defaults 256/254 (JAGER + MAIME dupes — known fix-up items), alts 69/162, CHAR_ALTS 2, node --check PASS both (310 blocks).
- **Flags carried (Mars's call, NOT merge blockers — from the hidden lane):** 665 Daphanie LaShaunn vs Aja Smith — profile table says Daphanie, model files say Aja Smith; wired as Aja Smith (real GLB in hand). 822 is TOM (proven) but stays listed under the_aerialist until the split is ruled on — the_aerialist's registry moveset is actually TOM's. Doink the Clown appears twice on the roster (978 + 983). 2k26_274 bio/index still say 0 slots (PR #418 filled the moveset file, not the index — empty-movesets follow-up).
- **Scope note:** the +93 roster entries live in src/data/roster.json (the data registry); the engine's pickable roster is built from the inlined brick (737 chars) — the engine files only took the brick/heights rename lines. The engine does not fetch roster.json at runtime (established in the clobber investigation). Whether the 93 new roster entries surface as pickable fighters is a wiring question for the program, not this merge.

## 153. #446 MERGED (MANUAL) — Pablo: exactly 3 Tripo attires up front + Goldust reskins as later attires (2026-11-23 ~00:3x EST)

- **Commit:** `d9b2d580ec31e7010c123c1f3012292bc65f448b` (merged via api_merge.py; PR closed + merged=True on origin). Manual merge — the PR was mergeable:false / dirty (expected: #447 rewrote the same registry files after #446's base f9494263). Parents `b0a98943` + `cb979d02`. 6 files on the merge commit.
- **Entries (6):** engine pair (merge3 + surgical brick splice — see below), model_sources.json (structural PABLO replacement — see below), 3 NEW GLBs take-theirs (verified absent at head): pablo_goldust_abstract.glb `3d591050`, pablo_goldust_minotaur.glb `31e7cf23`, pablo_minotaur.glb `4a1fb7ee`.
- **model_sources.json — structural merge:** theirs-vs-base differs ONLY in PABLO (verified by parsed comparison); ours-vs-base differs in 103 keys (#447's renames) and PABLO is identical between base and ours (#447 didn't touch PABLO). Merged = ours with the PABLO entry replaced by theirs'. Round-trip verified first: json.dumps(indent=2, ensure_ascii=False) + trailing newline reproduces the file byte-identically, so the replacement preserves formatting. New blob `ed2b7c83`. Theirs' PABLO: default = Golden Bull attire01, ring1 Golden Bull, ring2 Minotaur, ring3 Abstract (Goldust), ring4 Goldust as-is, entrance1 The Abstract, entrance2 Minotaur Paint (Goldust); legacy_default null (dead pointer removed).
- **Engine pair — merge3 + surgical brick splice:** merge3 (base f9494263, ours b0a98943, theirs cb979d02) gave exactly 1 conflict per file — the brick + heights lines (adjacent, grouped into one block). Resolved with resolve446.py: brick = ours' line with theirs' PABLO character object spliced in verbatim (brace-matched span inside the `characters` array — the brick is the full model_sources structure, NOT a flat key map; an early assertion failure taught this: theirs-vs-base differs ONLY in PABLO, ours-vs-base in 103 #447 keys); heights = ours' line unchanged (PABLO's height is 1.95 on both sides). The non-conflicted #446 changes (library/defaults/alts rows) applied cleanly via merge3. Verified before merging: resolved-vs-ours is exactly #446's +7/−6; brick PABLO == merged model_sources PABLO (parsed equality); 6 PABLO library rows (Golden Bull, Abstract, Minotaur, Minotaur Paint, Abstract Goldust, Goldust); default = attire01 Golden Bull; alts = entrance1 The Abstract (mislabeled "Black Reign" corrected), ring2 Minotaur, entrance2 Minotaur Paint, ring3 Abstract Goldust; the 2 remaining "Black Reign" mentions are PABLO's bio prose, not a label; node --check PASS both. New blobs: html `1954dc50`, src `44c6d669`.
- **Verified at d9b2d580 (verify_head.py, verify-sweep4-446/):** model_sources 737/737, roster 744, brick==JSON 737 in BOTH engine files, heights 737, library **516/515** (net +1 — PABLO rows added, 3 dangling rows removed; cubist dupe remains — known fix-up item), defaults 256/254 (JAGER + MAIME dupes — known fix-up items), alts 69 char keys / **163** entries (+1 net), CHAR_ALTS 2, node --check PASS both (310 blocks).
- **Mars's-call flag carried (NOT changed by this merge):** the Golden Bull's chest bull is SILVER chrome, not gold (flagged by the Pablo lane, not changed). TNA Black Reign reskin was BUILT (rendered PASS) but NOT WIRED — show-first, awaiting Mars's approval.

## SWEEP 4 — QUEUE ADDITION 8 (parent steer, 2026-11-23 ~00:29 EST)

- **#451 ADDED** (default-upgrades batch 1 — branch muse/default-upgrades-batch1 @ 0819dd91, base f35d1e47, OPEN + CONFLICTING): 3 characters only (HAMMER, SHAOLIN_SHADOW, GHOST_OF_LAHORE get 2K defaults; old KoC2 defaults demote to ring2), +6 lines net per engine file, merge3-resolvable like #421/#441. The lane left a comment on the PR and the splice is deterministic via tools/splice_wiring.py in ~/workspace/bannon-default-upgrades/. Merge #446 first, then #451, then the dupe fixes. NOTE: #451's GHOST_OF_LAHORE shares its default GLB file with PYLON (Hashif Khan = Hashimoto's alter-ego, verified) — precedent exists (THE_CUBIST/VADER share a default GLB); the lane flagged it in the PR body for Mars's call, one-line revert if he wants a distinct Khan model. Merge it as filed.

## 154. #451 MERGED (MANUAL) — Default upgrades batch 1: 2K defaults for HAMMER, SHAOLIN_SHADOW, GHOST_OF_LAHORE (2026-11-23 ~00:5x EST)

- **Commit:** `0b0178c8404a3cfe598557ad64bd9ea5e42d8895` (merged via api_merge.py; PR closed + merged=True on origin). Manual merge — the PR was mergeable:false / dirty (expected: #447 + #446 rewrote the same registry files after #451's base f35d1e47). Parents `d9b2d580` + `0819dd91`. 6 files on the merge commit.
- **Entries (6):** engine pair (merge3 + surgical 3-key brick splice — see below), model_sources.json (structural 3-entry replacement — see below), 3 NEW GLBs take-theirs (verified absent at head): pylon_default.glb `54ba43a3`, shaolin_shadow_default.glb `5835d319`, hammer_default.glb `cc824563`.
- **model_sources.json — structural merge:** theirs-vs-base differs ONLY in GHOST_OF_LAHORE, HAMMER, SHAOLIN_SHADOW (verified by parsed comparison); ours-vs-base differs in 104 keys (#447's 103 + #446's PABLO); ZERO overlap. Merged = ours with the 3 entries replaced by theirs'. Round-trip format re-verified (indent=2, ensure_ascii=False + trailing newline reproduces the file byte-identically). New blob `f8735273`. Each of the 3: default = new 2K GLB, old KoC2 demoted to ring2 (GHOST: pylon_default / KoC2 ghost_of_lahore_default; HAMMER: hammer_default / KoC2 hammer_kobashi_koc2; SHAOLIN: shaolin_shadow_default / KoC2 shaolin_shadow_nakajima).
- **Engine pair — merge3 + surgical 3-key brick splice:** merge3 (base f35d1e47, ours d9b2d580, theirs 0819dd91) gave exactly 1 conflict per file — the brick + heights lines. Resolved with resolve451.py (resolve446.py generalized to 3 keys): brick = ours' line with theirs' 3 character objects spliced in verbatim (latest-first by span position); heights = ours' line with all 3 values spliced from theirs (the new 2K models have different measured heights: GHOST 1.922→1.9615, HAMMER 1.922→1.965, SHAOLIN 1.87→1.968). Verified before merging: resolved-vs-ours is exactly #451's +12/−6; brick entries == merged model_sources entries for all 3 keys (parsed equality); each character has 2 library rows (new 2K first, KoC2 second) and its default points at the new 2K GLB; node --check PASS both. New blobs: html `113cb54b`, src `b0b81f23`.
- **Verified at 0b0178c8 (verify_head.py, verify-sweep4-451/):** model_sources 737/737, roster 744, brick==JSON 737 in BOTH engine files, heights 737, library **519/518** (+3 new 2K rows; cubist dupe remains — known fix-up item), defaults 256/254 (JAGER + MAIME dupes — known fix-up items), alts **72** char keys (+3 — the upgraded chars gained alts blocks) / **166** entries (+3 KoC2 ring2 alts), CHAR_ALTS 2, node --check PASS both (310 blocks).
- **Mars's-call flag carried (merged AS FILED per the parent steer):** GHOST_OF_LAHORE shares its default GLB file with PYLON (Hashif Khan = Hashimoto's alter-ego, verified via profightdb/CAGEMATCH) — precedent exists (THE_CUBIST/VADER share a default GLB); the lane flagged it in the PR body for Mars's call, one-line revert if he wants a distinct Khan model.

## 155. #455 MERGED — Sweep 4 dupe fix-up: remove dead MAIME + JAGER defaults rows (2026-11-23 ~01:1x EST)

- **Commit:** `1b78c58651e37186ffd4f4bb44d504ff09be9312` (merged_at 2026-11-23T06:14:40Z). Endpoint merge (mergeable:true, state unstable — pre-existing CI breakage). 2 files, +0/−4. Branch `muse/sweep4-dupe-fixup`, commit `5862ad60`, base `0b0178c8`.
- **Verified:** merged=True on origin; parents `0b0178c8` + `5862ad60`; 2 files on the merge commit; branch head = merge commit.
- **Changes (runtime-preserving):** deleted the EARLIER of each duplicate key in CHAR_MODEL_DEFAULTS (in a JS object literal the later duplicate wins, so deleting the earlier changes no effective default): MAIME's `MAIME_repaired.glb` row (kept `MAIME.glb`); JAGER's `JAGER_repaired.glb` ("Young Jager") row (kept `jager_attire01.glb`, "JAGER · Model 1"). Applied identically to both engine files. Which JAGER SHOULD be the default is a content question for the program, not this fix-up.
- **NOT touched — the cubist library "dupe" is legitimate sharing:** the two cubist Vader rows carry DIFFERENT charKeys (THE_CUBIST vs VADER) — the same GLB file legitimately listed under two characters (the shared-GLB pattern, same as GHOST_OF_LAHORE/PYLON sharing a default GLB, and the same as the alt-model url sharing already classified as legitimate). They are two live rows in an ARRAY, not a dead duplicate key in an object. Removing one would silently drop the model from a character's library. The verifier will keep flagging the (name, url) pair — that flag is now a KNOWN-LEGITIMATE entry, not a defect. If the program later wants one row, that's a content decision (which character keeps the model), not a cleanup.
- **Verified at 1b78c586 (verify_head.py, verify-sweep4-fixup/):** model_sources 737/737, roster 744, brick==JSON 737 in BOTH engine files, heights 737, library 519/518 (cubist pair intact, documented above), defaults **254/254, dupes=[]** ✓, alts 72/166, CHAR_ALTS 2, node --check PASS both (310 blocks).

## SWEEP 4 — QUEUE ADDITION 9 (parent steer, 2026-11-23 ~01:11 EST)

- **#454 ADDED** (LOD Animal — OPEN + MERGEABLE, branch muse/lod-animal-hawk @ ae4c4822fe89, base 0b0178c8404a, 6 files +94/−8): wires THE_ANIMAL (new entry; default reuses the existing wave-3b GLB, ring2 is the new 2K19 JBOY NWA GLB) + adds IRON_TUSK ring2 "Hawk 2K23" (tkn57 2K23 GLB). The lane verified the splice on the fresh head (generator emitters byte-identical, embedded JSON == JSON, node --check OK). Merge after the dupe fixes (or whichever order is cleanest — mergeable against the current head). NOTE: ROAD_WARRIOR_ANIMAL already holds this same Animal model (geometrically identical) — the key split is Mars's call, flagged in the PR body, NOT to be folded unilaterally. Merge #454 as filed. Queue order now: ... #451 ✓, #455 (dupe fix-up) ✓, #454.

## 156. #454 MERGED — Legion of Doom: THE_ANIMAL wired + Hawk 2K23 attire (2026-11-23 ~01:2x EST)

- **Commit:** `09eb8c9982a7b93b1dfa8dc6396513e318b147c7` (merged_at 2026-11-23T06:19:34Z). Endpoint merge (mergeable:true, state unstable — pre-existing CI breakage). 6 files, +94/−8. Base `0b0178c8`, head `ae4c4822`, branch `muse/lod-animal-hawk`.
- **Verified:** merged=True on origin; parents `1b78c586` + `ae4c4822`; 6 files on the merge commit; branch head = merge commit. The endpoint merge succeeded cleanly despite the head having moved past the PR's base (the dupe fix-up #455 deleted 2 defaults rows in a different region than #454's additions).
- **Contents:** THE_ANIMAL wired as a NEW model_sources entry (default reuses the existing wave-3b GLB — the lane converted tkn57's 2K22 Animal from source and verified it geometrically identical to the repo GLB, 15 meshes / 35,530 verts / 54,991 tris / 207 joints; ring2 "Animal NWA" = NEW 2K19 JBOY GLB `the_animal_nwa.glb`, 663 joints, 1.952 m) + IRON_TUSK ring2 "Hawk 2K23" (NEW tkn57 2K23 GLB `iron_tusk_hawk_2k23.glb`, 130 joints, 1.967 m; Hawk's default stays NWA) + gen_model_wiring.py adds THE_ANIMAL to the era-attires list. Both new GLBs verified absent at head before merging.
- **Verified at 09eb8c99 (verify_head.py, verify-sweep4-454/):** model_sources **738/738** (THE_ANIMAL new ✓), roster 744 (unchanged — #454 does not touch roster.json; see scope note), brick==JSON **738** in BOTH engine files, heights 738, library **522/521** (+3: THE_ANIMAL ×2 + Hawk 2K23 ×1; cubist pair remains — documented legitimate sharing), defaults **255/255, dupes=[]** ✓, alts **73** char keys (+1 THE_ANIMAL) / **168** entries (+2), CHAR_ALTS 2, node --check PASS both (310 blocks).
- **Mars's-call flag carried (NOT folded):** ROAD_WARRIOR_ANIMAL already holds this same Animal model (geometrically identical) — the key split is Mars's call (Hank Heater/Spartan Cross precedent), flagged in the PR body, not folded unilaterally. Also carried from the lane: shoulder pads ANSWERED (the NWA ring gear never had pads — elbow pads, wrist tape, knee pads, boots, tights only; pads are entrance-only gear and the entrance .pac is unrecoverable — MediaFire RAR corrupt at source); THE_ANIMAL's faction is assumed "Agents of Chaos" (flagged); the NWA render has VISIBLE dark shoulder patches (v6-residual flips the lane called invisible — named to Mars by the main agent).
- **Scope note:** model_sources is now 738 characters while roster.json is 744 entries — the two registries count different things (model_sources = characters with model data; roster = playable entries incl. staff/refs/crew wired by #447). THE_ANIMAL has no roster.json entry yet; whether it needs one is a program question, not a merge defect.

## SWEEP 4 — FINAL OPEN-PR SURVEY (2026-11-23 ~01:2x EST, head 09eb8c99)

Full list of open PRs vs muse/web-upgrade. NONE of these were in the sweep-4 queue — none merged by this sweep. Sweep-5 candidates for the parent to scope.

| PR | Title | Branch | Created |
|----|-------|--------|---------|
| #453 | EUPHORIA active ragdoll + J_Opponent paired moves + clip-authored attack timing (lane j3d) | muse/euphoria-j3d | 05:41Z |
| #452 | Other games pass 2 PR-1 (data): NM registry merge, KoC2 curated rows, VPW2 fallbacks | muse/other-games-pass2-data | 05:29Z |
| #450 | Match flow: bell waits for entrances; stale match timers cannot leak into the next match | muse/match-flow-g2 | 05:06Z |
| #449 | Universal Rig W0: gate report + model_sources label refresh (45 entries) | muse/universal-rig-w0 | 04:51Z |
| #445 | D2 donor-blends: 11 characters wired (model-gap lane) | muse/model-gap-d2 | 04:12Z |
| #444 | Phone speed: tri budget — arena dedup, crowd LODs, static bake, decimation, deploy fix | muse/phone-speed-tri-budget | 04:04Z |
| #443 | Audio v7: 12 commentary stingers (fg-03 batches J+K) | muse/audio-2k26-v7 | 03:58Z |
| #442 | CAW templates: wire the 200 unnamed 2K26 template slots into Create-A-Wrestler | muse/caw-templates-2k26 | 03:54Z |
| #440 | Announce desk: real 2K26 table + seated commentary team (Cole/Graves/Cody) | muse/announce-desk-2k26 | 03:28Z |
| #438 | 2K26 combat engine: rev-5 wiring + blockers (lane a/a2) | muse/k26-combat-engine-pr2 | 03:25Z |
| #437 | Removable attire mid-match + spring-bone + twist-helper driver (lane j4c, brick v1.0.1) | muse/removable-attire-j4c | 03:24Z |
| #432 | 2K26 bf03 remainder: .jsfb raw + decoded + .mcd/.clips handoffs (lane k5) | muse/k5-bf03-remainder | 03:02Z |
| #423 | Audio v6: 10 themes + 7 bells + 1 pop (fg-03 batches G+H+I) | muse/audio-2k26-v6 | 02:22Z |
| #416 | Creator: Create-A-Show + Create-An-Arena from 2K26 parts (BANNON_CREATOR) | muse/creator-show-arena-2k26 | 01:41Z |
| #382 | VM sweep: TNA Impact PS2 — DRAFT, pieces pending VM git push | muse/tna-impact-ps2 | 2026-11-22 |
| #198 | JOEMASHUPS 2K26 mods — 23 free mods wired in | muse/joemashups-2k26 | 2026-11-21 |

16 open: 14 non-draft + #382 (DRAFT — standing skip) + #198 (standing skip). #416 and #423 were already known; the other 12 landed while sweep 4 was running. Notes for sweep 5: #444 is the phone-speed tri-budget work (top priority per Claude #357 — 617k tris vs ~150k budget); #449 touches model_sources labels (45 entries — check for conflicts with #447's renames); #445 wires 11 model-gap characters (registry changes — merge after any other registry PRs, with the structural splice pattern if conflicting).

## SWEEP 4 — SUMMARY (2026-11-23 ~01:2x EST)

**Final head:** `09eb8c9982a7b93b1dfa8dc6396513e318b147c7` (merge #454, 2026-11-23T06:19:34Z).

**Head progression (sweep 4):** 81593c0f (#409, sweep start) → 2cd0353e (#406) → 5c68dad1 (#407) → 58ce1c4f (#422, concurrent) → c12f6a2b (#414) → 25243aaf (#415) → fc0e9de4 (#418) → b8f81790 (#434) → 834b723d (#435) → 11329789 (#439) → d0afacec (#428) → 818818b8 (#429) → 6dbdbcdc (#430) → f9494263 (#431) → 467dac5d (#421) → f35d1e47 (#441) → b0a98943 (#447) → d9b2d580 (#446) → 0b0178c8 (#451) → 1b78c586 (#455, dupe fix-up) → 09eb8c99 (#454).

**Merged by sweep 4 (18):** #406, #407, #414, #415, #418, #434, #435, #439, #428, #429, #430, #431, #421 (MANUAL), #441 (MANUAL), #447, #446 (MANUAL), #451 (MANUAL), #454 — plus the sweep's own fix-up PR #455.
**Concurrent merges recorded (8):** #408, #411, #412, #409 (pre-sweep), #419, #420, #417, #422.
**Skipped (standing):** #382 (DRAFT), #198. Out of scope: #399 (different base).

**Final counts at 09eb8c99 (verify_head.py, verify-sweep4-454/):** model_sources **738** characters / 738 unique keys; roster.json **744** entries; brick==JSON **738** in BOTH engine files; heights 738 keys; MODEL_LIBRARY **522 rows / 521 unique pairs** (the 1 "dupe" is the cubist Vader row under THE_CUBIST and VADER — documented legitimate cross-character sharing, entry 155); CHAR_MODEL_DEFAULTS **255 entries / 255 unique, dupes=[]**; CHAR_ALT_MODELS **73** char keys / **168** alt entries; CHAR_ALTS 2 entries; node --check PASS on both engine files (310 blocks).

**Clobber investigation (entry per steer 3):** FALSE ALARM — no clobber. The 59-entry roster.json is the stale root `roster.json` (last modified 2026-11-21 in PR #157); the live `src/data/roster.json` was intact at every head checked. No restore needed. Follow-up owed: delete or sync the stale root roster.json (parent's call — a second lane has now tripped on it).

**PR B still HELD:** canon_patch_prB.json + push_pr_b.py in ~/workspace/bannon-canon-matching/ — do NOT run until Mars approves the Batch 1 names (numerology tied to unapproved names).

**Mars's-call flags carried from sweep-4 merges (NOT decided by this sweep):**
- 665 Daphanie LaShaunn vs Aja Smith (wired as Aja Smith — real GLB in hand).
- 822 TOM split ruling (stays listed under the_aerialist; the_aerialist's registry moveset is actually TOM's).
- Doink the Clown twice on the roster (978 + 983).
- Golden Bull's chest bull is SILVER chrome, not gold (Pablo lane flagged, not changed).
- TNA Black Reign reskin built but NOT wired (show-first).
- GHOST_OF_LAHORE shares its default GLB with PYLON (one-line revert available).
- Which JAGER should be the default (runtime keeps jager_attire01 "Model 1"; "Young Jager" was the dead earlier entry, now removed by #455).
- Black Tiger II red scorpion tights flip (real II black/gold wings is now default; red stays ring5 alternate).
- THE_ANIMAL vs ROAD_WARRIOR_ANIMAL key split (same model, geometrically identical — Hank Heater/Spartan Cross precedent).
- THE_ANIMAL's faction assumed "Agents of Chaos" (flagged by the LOD lane).
- Book-5-purge-victim fits (6: Blitz, Avalanche, Pyro, Voltage, The Patriot, The Widowmaker — fitting a legend there means they die in the purge).

**No deploy performed** (per brief). Post-sweep deploy + probe + playtest + v3 link handover is the parent's next step, at head 09eb8c99.
