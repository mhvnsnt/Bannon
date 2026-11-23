# Bannon — KoC2 pre-cracked pull-in + crack prep record

- Date: 2026-11-22/23 EST. Owner order 2026-11-22: already-decoded FIRST; crack/decode ONLY where no pre-cracked version exists. No buying, no paywall bypass, no pirated downloads.
- Headline, stated honestly: **NO already-decoded KoC2 motion exists anywhere free. 0 clips pulled, 0 clips wired, 0 KoC2 moves play in a real match.** What this lane did instead: (a) proved that with fresh searches, (b) ran the crack prep further than any prior lane — downloaded the real KoC2 ELF from the user's own PR #1814 branch, corrected the 0x1189B8 cross-reference, and mapped the MotionBase loader region — and (c) wired ONLY the verified non-motion data into a brick whose motion lookup refuses MISSING, with headless tests passing.

## 1. Pre-cracked search — result: NOTHING found

Searched, all 2026-11-22/23, free sources only:

| Source | Query / method | Result |
|---|---|---|
| GitHub repo search | "King of Colosseum 2 motion MVS" | 0 repos |
| GitHub code search | "KC2FIRE" | 28 hits: only `King_of_Colosseum_2_Tool.py` (bartlomiejduda/Tools — a 000/001 archive extractor, textures/models only, no motion decode) and the XeNTaXBackup forum mirror. No motion decoder, no decoded clips. |
| GitHub code search | "koc2 MVS motion" (earlier lane) | 0 usable hits |
| Web search | "King of Colosseum 2 MVS motion decoded animation extractor" | Only game-database pages (150+ wrestlers / 2,800+ moves marketing copy), YouTube gameplay, and an unrelated H.264 motion-vector tool. Nothing decoded. |
| Web search | "King of Colosseum 2 motion files decoded moveset github" | Neoseeker FAQ/move list (human-transcribed text, names only), XentaxWiki 000/001 archive spec, ResHax TIM2 thread. Nothing decoded. |
| Web search | "King_of_Colosseum_2_Tool.py Xentax ResHax skstylez motion" | ResHax, skstylez, Oct 2025: TIM2 texture decompression works; LZSS recompression does NOT (textures fail to load, models crash on re-inject). Separate "King of Colosseum 2 Model Format" thread: head models to OBJ, unfinished. **No motion work at all in the whole public KoC2 modding scene.** |
| Web search | "King of Colosseum PS2 animation extractor Noesis motion" | Noesis/TIM2 texture viewing only; no animation extractor. PCSX2 rates the game playable (serial SLPM-65602) — emulation, not a decode. |
| PWM API / workspace | `~/workspace/pwm-scratch`, prior pull-in lanes | No KoC2 entry; prior lanes already recorded 0 decoded. |

What "2,800+ moves" means: marketing copy (TechPlay/IGDB/CritScore), NOT an extracted count. Do not use it as a clip total. The Neoseeker move list is text names/IDs only — usable for name mapping later, not motion.

## 2. Inventory — what KoC2 material exists (verified this lane unless noted)

### In `~/workspace`
- `bannon-predecoded/koc2-000-001-spec-notes.md` — XentaxWiki 000/001 archive spec only. No data, no tool downloaded there.
- `bannon-vm-unblock-prep/koc2/koc2_motionbase.py` — Route A script (Capstone MIPS64 + pyelftools). Venv at `bannon-vm-unblock-prep/koc2-venv/` (Capstone 5.0.7, pyelftools — verified working this lane; the venv lives at `koc2-venv/`, NOT `koc2/koc2-venv/` as one old doc says).
- `bannon-all-games-tekken-vpw2-koc2.md` §3 + `bannon-all-clips-100/other-banks.md` §4 — prior inventory (0 decoded, routes A/B/C).
- **New this lane, `bannon-precracked-koc2/work/`:** real ELF `SLPM_656.02` (3,048,408 B, sha256 `824ef43ea1083527d681e861aef341048e8380a19dd02e7917b9c1a648ab34fe`), 13 sample MVS files, disassembly logs + scripts (`xref_scan.py`, `disasm_region.py`, `disasm2.py`, `xref-scan.log`, `motionbase-run1.log`, `region-118800.log`, `eval-2fe7d0.log`).

### In western-heart PR #1814 (open, not merged; branch `muse/koc2-raw`, head `22bbad2c77c1`, 103 commits — re-verified via connector this lane)
- 81,672 files. Four ISOs, each 47 × 99 MB pieces + `.manifest.json` (JP `7daa1f8c…`, kactusken v0.2 `8184f07a…`, M2 English `e3febfb1…`, M3 hybrid `45193305…`).
- Extracted ISO filesystem at `raw/king-of-colosseum-2/jp/iso/` — contains the ELF `SLPM_656.02` (3,048,408 B) + `SYSTEM.CNF` (57 B) + `DATA/` + `MODULES/`.
- Extracted archives at `raw/king-of-colosseum-2/jp/kc2firemvs/` — MVS files as `fileNNNNN.bin` (file00000 = 2,284 B, file00001 = 535 B, file00002 = 1,818 B, file00003 = 3,082 B, …).
- Teardown at `teardown/king-of-colosseum-2/`: `MVS-FORMAT.md` (16,660 files, 8,205 distinct contents, sizes 197–12,503 B, mean 2,392, median 2,063), `MOVESET-FORMAT.md`, `FILE-02010-FORMAT.md`, `TEARDOWN.md`, `VERIFY-LOG.md`, `WORKLOG.md`. Spike LZSS cracked; 20,182 compressed files decode to catalogued sizes. Parsed data: 363-wrestler roster, music table, commentary script, threshold/grade tables.

### In Bannon repo `mhvnsnt/Bannon` (verified live via GitHub connector this lane)
- `assets/moves/ik/koc2/` on **main**: README.md (2,149 B) + manifest.json (3,602 B) only. Coverage full 0 / partial 0 / gap "all". 16,660 MVS files, 8,205 distinct contents, 271 moveset slots with no move table.
- `assets/moves/koc2-roster.json` on **main**: 429 entries / 363 distinct wrestlers (source KC2FIRE.000 file 02010, Shift-JIS names). Verified by reading the file this lane.
- `assets/moves/koc2-moveset-slots.json` (271 slots), `koc2-systems.json`, `koc2-text-data.json`, `assets/moves/vpw2-koc2/move_library.json` (1,764,807 B) — prior-lane verified. **This lane could NOT re-verify the slots file: a live connector fetch timed out (180 s) on 2026-11-23.** Count carried as prior-verified, flagged as such in the brick.
- `assets/models/koc2/` does **NOT exist on main** (connector 404; anonymous raw fetch also 404 because Bannon is private — do not mistake that 404 for "file missing from the repo"). It exists on branch **`muse/web-upgrade`** with exactly 5 GLBs, verified this lane: masato_iida_hashimoto.glb 461,524 B; raja_ascendant_blue_krishna.glb 482,544 B; ryuji_tatsu_tenryu.glb 461,760 B; shaolin_shadow_nakajima.glb 464,984 B; slick_willy_inoue.glb 461,296 B. Plus 6 character subdirs (black_tiger, ghost_of_lahore, great_white_north, hammer, hardcore_harry, zenith) and hunt72 index JSONs.

## 3. Crack prep — how far this lane actually got (Route A)

All work used the user's own ELF from PR #1814 (public repo, free) and the venv Capstone/pyelftools. No decode was faked; no joint data was produced.

### 3a. The 0x1189B8 correction — the prior xref was a misread
- Running the prior `koc2_motionbase.py` against the REAL ELF: **0x1189B8 NOT FOUND** as a data address — 0 raw-pointer hits, 0 lui+low-half hits for target 0x1189B8 (`motionbase-run1.log`).
- ELF layout (verified): 2 PT_LOAD; `.text` vaddr 0x100000, 2,239,092 B; `.rodata` 0x3a5000, 252,440 B; entry 0x100008; ELF32 LSB MIPS-III, statically linked, stripped.
- String scan found the real anchors in `.rodata`: `MotionBase` at file 0x2a9be0 → vaddr **0x3a8be0**; `BasicMotion` 0x3a8bf0; `ExtraMotion` 0x3a8c10; `ExtraEditMotion` 0x3a8c00; `MotionCommand` 0x3a84c0; `kc2fire.mvs` 0x3d72c0; `kc2fire.afs` 0x3d72b0; `kc2fire.dir` 0x3d72a0; three `(a/b/c) invalid motion_type(%d)-N` strings near 0x3e0770.
- Generalised xref scan (`xref_scan.py`, `xref-scan.log`): **0x1189B8 is a CODE address** — `lui $a0, 0x3b` at 0x1189B8, followed at 0x1189bc by `addiu $a0, $a0, -0x7420`, i.e. 0x3b0000 − 0x7420 = **0x3a8be0 = the "MotionBase" string**. The prior lane recorded the instruction's own address as if it were the referenced data address. The correct xref target is 0x3a8be0, referenced from code at 0x118994 and 0x1189b8.

### 3b. MotionBase init function — mapped, 0x118970
- Enclosing function starts **0x118970** (`lw $v0,-0x5ef4($gp)` guard; `addiu $sp,$sp,-0x10`; `sd $ra,($sp)`), returns at 0x1189d8 (`jr $ra`).
- What it does (disassembly `region-118800.log`): calls 0x28b178 twice with chunk IDs **0x7d6 (2006)** and **0x7d7 (2007)** (a0=1, a1=0, a3=0), then calls **0x2894c0** with the "MotionBase" string (0x118994–0x11899c) and the "BasicMotion" string (0x1189b8–0x1189c0), storing the returned pointers at gp−0x4dc4 and gp−0x4dc0, and gp−0x4dc8 = BasicMotion pointer + 0x10. So 0x2894c0 is the chunk-name lookup and 0x28b178 is a chunk loader/index call — both are the next functions to reverse.
- Sibling functions in the same cluster use the same pattern: BasicMotion use at 0x118ae0, ExtraEditMotion at 0x118c54, ExtraMotion at 0x118d98, MotionCommand at 0x111d90 (which builds 5 entries of 0x14 bytes, stride 0x380, fields 0x1c/0x20/1). The chunk tables live at gp−0x4dbc (count) and the 0x3f0000-based base (0x3f0000−0xbf0 region, 0x7f entries zeroed at 0x1189e0+).
- Also in the cluster at 0x118928: a small checksum-like loop (lb + addu + subu over a1 bytes) returning a3 — possibly the chunk checksum/validation used on load.

### 3c. Motion evaluator function — found, 0x2fe7d0
- The `invalid motion_type` dispatch code (0x2fe280 / 0x2fe4a0) calls **0x2fe7d0** repeatedly. 0x2fe7d0 has a real prologue (`addiu $sp,$sp,-0xb0`, saves fp/s0–s7, `eval-2fe7d0.log`).
- It reads a large wrestler/motion struct (offsets 0x6cc, 0x820, 0x830, 0x140, 0x5a0), does fixed-point interpolation (`mult`, `sra`/`sll` by 1 and 4, `andi $t2,$s5,1`), and indexes tables by `sll $t0,$t9,2` / `sll $a0,$a0,5`. It looks like the per-frame motion evaluator/blender, NOT a bitstream reader (no lbu/sllv bit-extraction loop in the first 0x130 bytes). Note: Capstone in MIPS64 mode chokes on some PS2-specific encodings in this function (`.byte` gaps at 0x2fe850, 0x2fe8a8, 0x2fe8c8, 0x2fe8d8 — likely `mult` with accumulator / MMI ops); use MIPS32 + PS2 MMI decoding or Ghidra with the PS2 language for a clean listing.
- The actual MVS bitstream reader is still unidentified. Candidates to trace next: callees of 0x2fe7d0, the 0x2894c0/0x28b178/0x28b108 functions, and any function that takes an MVS file pointer and loops with lbu + sllv.

### 3d. MVS sample check — the byte-1 = frame-count claim is now DOUBTFUL
- Downloaded 13 real MVS files from PR #1814 (`work/mvs-sample/`). All end in 0x00 (bitstream padding, confirmed). Entropy 6.75–7.51 bits/byte — compressed/encrypted-looking, consistent with a bitstream.
- **Challenge to the prior survey:** file00000–file00003 share identical header bytes (b0=0xeb, b1=218, b2=0x00, b3=0x02, b5=9, b6=0x06, b7=0x90) but sizes 2,284 / 535 / 1,818 / 3,082 B. If byte 1 were a frame count, the 535 B file would carry 218 frames at 2.45 B/frame while the 2,284 B file carries the same 218 frames at 10.5 B/frame. file00000 and file00001 share a 137-byte common prefix, then diverge. So byte 1 is more likely a motion-group/type ID (or a shared header for a family), NOT a frame count — OR the first MVS files are not per-move motions. The prior fit (size ≈ 596 + 16.1×byte1, r=0.83, n=10,784 dominant combo) needs re-fitting against the full 16,660 with header family as a covariate before anyone uses byte 1 as frames. **Known-plaintext Route B: still no suitable known piece.** A static/idle motion has not been identified; the smallest sample (535 B) is not trivially static.

### 3e. What is still needed for the crack (exact next steps)
1. Disassemble 0x2894c0 (chunk-name lookup), 0x28b178 (chunk loader, IDs 0x7d6/0x7d7), 0x28b108, 0x28b0b8 — in Ghidra (PS2 MIPS language) or Capstone MIPS32, since MIPS64 mode mis-decodes PS2 ops.
2. Trace callees of evaluator 0x2fe7d0; find the function that consumes an MVS buffer (look for lbu + sllv + table-driven branch).
3. Re-fit the MVS header statistics on all 16,660 files (needs the full `kc2firemvs/` set — 13 samples are not enough) with header family as a covariate; test byte 1 as group ID vs frame count.
4. Then file 01999 (WrestlerData, 2,285-byte records) to map moveset slots → MVS files → move names — only after the bitstream reads.
5. Machine/files needed: this VM is enough (110 GB free, venv Capstone 5.0.7 + pyelftools working); Ghidra would help but is not installed. Inputs are all in hand in PR #1814 — no new download, no purchase.

## 4. What was wired — non-motion brick only

- Brick: `~/workspace/bannon-precracked-koc2/koc2-nonmotion-brick.js` (node --check clean). Registry of verified non-motion data only: roster 429/363, gap manifest (16,660 MVS, 0 coverage), 5 GLBs with sizes (web-upgrade branch), slots count 271 flagged prior-verified, crack state with the 0x1189B8 correction.
- `lookupMotion()` returns `{status:'MISSING', clips:0}` for EVERY id — it cannot return a clip because none exists. `lookupRosterEntry()` bounds-checks 0–428. `listModels()` marks every model MODEL_ONLY_NO_MOTION.
- Headless test: `~/workspace/bannon-precracked-koc2/koc2-nonmotion-brick-test.cjs` — **ALL PASS, 10/10, exit 0** (run 2026-11-23).
- Status: **DRAFT, not landed.** Not in the Bannon repo, not appended to the engine, not proven in a match — and it cannot be, for motion: there is no motion to prove. No Finn/Big Cass render was made: rendering KoC2 motion would require invented motion, which the owner order forbids. The `bannon-precracked-pull-in-show/koc2/` render directory was NOT created for the same reason (no real clips to render).

## 5. What plays in a real match now — NOTHING from KoC2 (prove each)

- KoC2 clips decoded: **0**. KoC2 clips in Bannon repo: **0**. KoC2 moves wired to the match engine: **0**. No render, no MP4, no stills exist because there is no motion to render. The brick's tests prove the refusal, not a playback.
- What IS real and usable today: the roster (429 entries), the slot count (271), the 5 character models (web-upgrade branch only) — data and models, no motion.

## 6. Blockers, in plain words

- **The motion files are written in a code nobody has cracked yet.** 16,660 MVS files sit in the user's own PR #1814, the archive around them is understood, and this lane got as far as the loader's front door (MotionBase init at 0x118970, evaluator at 0x2fe7d0) — but the bitstream reader itself is still unidentified, so no KoC2 motion can be read at all. That is the whole blocker; everything else is ready.
- **The old cross-reference was wrong.** 0x1189B8 is an instruction address inside the init function, not the address of the MotionBase data. Anyone following the old note will search for a pointer that does not exist. The corrected target is the string at 0x3a8be0.
- **The byte-1 = frame-count idea is probably wrong.** Four files share byte 1 = 218 with wildly different sizes, so do not build a decoder that treats byte 1 as frames.
- No pre-cracked version exists anywhere free — the public KoC2 scene (ResHax/Xentax, Oct 2025) has only texture/model work, no motion work. There is nothing to pull in.

## Sources (exact paths)

- ELF + MVS samples + logs: `~/workspace/bannon-precracked-koc2/work/` (SLPM_656.02, mvs-sample/file*.bin, xref-scan.log, motionbase-run1.log, region-118800.log, eval-2fe7d0.log, xref_scan.py, disasm_region.py, disasm2.py)
- Brick + test: `~/workspace/bannon-precracked-koc2/koc2-nonmotion-brick.js`, `~/workspace/bannon-precracked-koc2/koc2-nonmotion-brick-test.cjs`
- Prior inventory: `~/workspace/bannon-all-games-tekken-vpw2-koc2.md` §3, `~/workspace/bannon-all-clips-100/other-banks.md` §4, `~/workspace/bannon-predecoded/koc2-000-001-spec-notes.md`
- Repo sources: western-heart PR #1814 (`muse/koc2-raw`, head 22bbad2c77c1) — `raw/king-of-colosseum-2/jp/iso/SLPM_656.02`, `raw/king-of-colosseum-2/jp/kc2firemvs/`, `teardown/king-of-colosseum-2/MVS-FORMAT.md`; Bannon main `assets/moves/ik/koc2/`, `assets/moves/koc2-roster.json`; Bannon `muse/web-upgrade` `assets/models/koc2/` (5 GLBs)
- Public scene: ResHax "King of Colosseum 2 TIM2 Compression" (skstylez, Oct 2025), XentaxWiki King of Colosseum II 000 001, Neoseeker KoC2 FAQ/Move List v1.0 (text only)
