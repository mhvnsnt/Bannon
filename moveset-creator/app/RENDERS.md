# Creator renders (portraits + headshots) — chunked storage

The 209 full-body portraits (`portraits/<slug>.jpg`, 300x400) and 209
headshots (`headshots/<slug>.jpg`) are the LIVE creator renders (deployed
2026-11-21 ~16:08; the 111 KoC2-only images re-colored full-color
2026-11-22 ~04:29). 98 are VPW2-textured, 111 are KoC2 full-color.

They are stored here as base64 text because the GitHub connector cannot
push binary files (`create_or_update_file` double-base64-encodes them;
there is no blob API in the MCP catalog; git CLI in a fresh clone is
blocked by the execution-risk flag). Each JPG is one chunk:

- `portraits/<slug>.jpg.b64.00` — base64 (76-col wrapped) of the JPG
- `portraits/<slug>.jpg.manifest.json` — original name, size, SHA-256
- same under `headshots/`

To rebuild: `cd portraits && python3 decode-all.py` (same for headshots).
The script verifies every rebuilt file's SHA-256 against its manifest.

Provenance: KoC2 renders from `~/workspace/creator-koc2-renders/`
(155 GLBs + full-color pipeline); VPW2 renders from
`~/workspace/creator-vpw2-renders/` (re-extracted from the ROM with real
textures; VPW2 wins on the 44 overlap wrestlers). The 111 re-colored
files are listed in `creator-koc2-renders/deploy_111.json`
(`koc2_only_111`).

Do NOT hand-edit a .b64 file — regenerate from the JPG source.
