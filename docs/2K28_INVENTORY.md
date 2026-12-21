# 2K28 moves zip inventory — mhvnsnt/Bannon

Checked 2026-12-14 via GitHub connector reads only (`get_file_contents`,
`search_code`, `search_issues`, `list_commits`), at repo ref
`0070f393e5ffbcd08fa1b2e73244f10b3b60e87e`.

## The zip — verified

| Field | Value |
|---|---|
| Exact path | `imports/incoming/2k moves 2k28.zip` |
| Size | **76,314,806 bytes** = 76.3 MB (decimal) = 72.78 MiB |
| Git blob SHA | `95fcf5c06b8d3e26bf7f451980310f860fb08fc1` |
| Download URL | https://raw.githubusercontent.com/mhvnsnt/Bannon/0070f393e5ffbcd08fa1b2e73244f10b3b60e87e/imports/incoming/2k%20moves%202k28.zip |
| State | Packed, untouched, unwired — no extracted twin in the repo listing |

## `imports/incoming/` — full listing (3 files, nothing else)

| File | Bytes | MB / MiB | Blob SHA |
|---|---:|---|---|
| `2k moves 2k28.zip` | 76,314,806 | 76.3 / 72.78 | `95fcf5c06b8d3e26bf7f451980310f860fb08fc1` |
| `modly-main.zip` | 24,457,062 | 24.5 / 23.32 | `13c968932cc9aa647e43e4fb040faa393c182e8b` |
| `uploads_files_147201_Steel_Steps.zip` | 90,380 | 0.09 / 0.09 | `c77182b90dda21a1b920401096de5ef39c6e0d3b` |

Parent `imports/` also holds `MANIFEST.md` plus dirs `bannonengine/`,
`codedummy/`, `incoming/`, `kinetic-sandbox/`, `kinetic-sandbox-v2/`,
`m-craft/`, `m-craft-v2/`, `modly/`. The MANIFEST describes the folded-in
projects (modly, kinetic-sandbox, m-craft, bannonengine, codedummy) and
**does not mention `incoming/` or the 2k28 zip at all**.

## What is it / who added it / intended use

- **Provenance (commit history for the exact path, 4 commits):**
  1. `f9e84e80ec` — 2026-07-12 08:34 UTC, author `bannon-drive-sync`:
     "drive-sync: new files from the owner's Drive folder (auto)".
     This is the earliest commit touching the file — it arrived by the
     automatic Drive sync, not by a hand-written commit with notes.
  2. `b38a93e9c5` — 2026-10-05, "Muse": video-machine commit (touched the path).
  3. `d971e337a9` — 2026-10-12, "Ashes": PR #63 archive commit that
     accidentally deleted 9,006 files including this one.
  4. `77c82ed64a` — 2026-10-14, `mhvnsnt`: restore of the 9,005 files.
- **Repo docs/code references:** `search_code` for `2k28`, `2K28`,
  `"2k moves"`, and `"imports/incoming"` each returned 0 items **but with
  `incomplete_results: true`** (the repo is too large for complete code
  search), so "no references" is not proven by search alone — it is
  corroborated by `imports/MANIFEST.md` not mentioning it and by the local
  audits below finding 0 refs in the game file. `search_issues` for `2k28`
  returned 0 with `incomplete_results: false` (that one is complete).
- **What it is:** contents are **unverified** — nobody has listed inside
  the zip. The filename says a 2K moves pack labelled "2k28"; that is a
  label, not a verified contents list. Do not claim clip count/format
  until `unzip -l` runs.
- **Intended use (from local pack audits, not repo docs):**
  `UNPACKED_RETAIL_QUEUE.md` ranks it **P1 #1** in the extraction queue —
  "unpack, inventory clips, wire any not already in `assets/moves/clips/`.
  Smallest effort, direct moves." `REPO_UNPACKED_AUDIT.md` lists it as
  "packed, untouched", 0 refs in `BANNON_v150.html`.
  `GAMEPLAY_MODELS_PLAN.md`: "Moves first: 2k28 zip (72.78MB)…".

## Extraction step (next action)

1. Download the zip from the raw URL above (76.3 MB — one file, no parts).
2. Record `sha256sum` of the downloaded zip.
3. `unzip -l` first — full entry census (count, extensions, sizes)
   **before** extracting anything; that listing is the real inventory.
4. Extract to a staging folder, census clip formats, diff against
   `assets/moves/clips/` so only genuinely new moves get wired.
5. Wire the new clips into the moves library / Bannon-play pack, then
   delete the local staging copy once the wired copies verify.

## `assets/retargeted-2k26rig/` — top-level structure

205 entries: **204 files + 1 dir (`renders/`)**. Correction to the
"204 GLB parts" shorthand: only **194 files are GLB parts**; the other
10 files are 5 `*_REASSEMBLY.md` + 5 `*_report.json`. Total top-level
file bytes: **401,099,823** (401.1 MB / 382.52 MiB). Parts are
2,097,152 bytes (2 MiB) each except each GLB's final part.

Five Bannon models retargeted onto the 2K26 universal rig (175 joints,
per `cain_elias_REASSEMBLY.md`, which also gives the reassembly recipe
`cat <name>_2k26rig.glb.part* > <name>_2k26rig.glb` + expected SHA-256):

| Model | Parts | Part range | Reassembled bytes | MiB |
|---|---:|---|---:|---:|
| `cain_elias_2k26rig.glb` | 45 | part00–part44 | 92,437,688 | 88.2 |
| `cornerstone_2k26rig.glb` | 52 | part00–part51 | 108,638,156 | 103.6 |
| `kinpo_2k26rig.glb` | 41 | part00–part40 | 85,261,812 | 81.3 |
| `michiko_2k26rig.glb` | 51 | part00–part50 | 106,005,444 | 101.1 |
| `titan_2k26rig.glb` | 5 | part00–part04 | 8,737,872 | 8.3 |
| **Total** | **194** | | **401,080,972** | **382.5** |

Plus per model: `<name>_REASSEMBLY.md` (763–811 bytes) and
`<name>_report.json` (1,506–5,766 bytes).

`renders/` — 15 PNGs, 4,904,541 bytes total: for each of the 5 models,
`<name>_2k26rig_posed_front.png`, `<name>_2k26rig_rest_front.png`, and
`<name>_orig_rest_front.png` (before/after proof shots).

State: chunked GLBs, never reassembled in repo, 0 refs in the game file
(local audits). Reassembly is a plain `cat` of parts in order plus the
SHA-256 check in each REASSEMBLY.md.
