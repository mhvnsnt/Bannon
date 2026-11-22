# SOURCES — 2K moveset hunt (Child A, 2026-11-20)

Every pre-made part checked for the 2K moveset library spec: what it
is, where it came from, license if stated, and what it covers / leaves
out. Hunt order followed the pre-made-parts-first rule: GitHub repos +
releases first, then modding community, then wikis/forums.

## Saved locally

| Source | File here | Origin | License / terms |
|---|---|---|---|
| Genesis User Guide v1.05 (2K19 bible: POFO offsets, moveset format, CH PAC layout, slots, chunk0.def) | `sources/2k/genesis-user-guide.pdf` (961,920 B, 8 pp.) | GitHub `2KLive/Genesis`, commit `f7dba894` (repo created 2026-01-04; 11 releases; binary-only, no source in repo) | Fan-made tool; "Not affiliated with 2K, Visual Concepts, WWE." No license file in repo. |
| WWE 2K26 v1.06 moveset tables (7 `.jsfb` files, 9.7 MB) | `work/vm-data/*.jsfb` | Oracle VM `/data/2k/extracted/2k26-subsets/` (FitGirl v1.06 repack → Aurora CAK Foundry extraction; sourcing lane) | Game data, extracted for Mars's own use (he owns the series on Xbox). Never commit whole-game binaries to any repo. |
| Bannon `moveset2k.ts` (109-slot system) | `work/moveset2k.ts` | GitHub `mhvnsnt/Bannon`, branch `wwe2k-wireup`, fetched 2026-11-20 | Mars's own repo. |
| 2K26 CAK catalogs (5 files) | Lane workdir `~/workspace/bannon-verify-and-complete/lanes/sourcing-2k25-2k26/bakedfileXX-catalog.json.gz` | Sourcing lane (Aurora CAK Foundry headless list) | Catalogs only (paths/sizes/hashes), no game content. |

## Checked, used as reference (not saved — link + notes)

| Source | What it is | Where | Verdict |
|---|---|---|---|
| AuroraForge / Aurora CAK Foundry | CAK packager/unpackager source for 2K22–2K26; Animation Converter (2K19→2K26 cross-gen); Animation Toolchain; PAC19 tools; mod loaders. Release 2.1.14 (Beta 4, 2026-11-01). NT100 2.2.19 Linux tarball also on VM. | `github.com/davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool` (404 via API 2026-11-20 — repo renamed/moved or visibility changed; Patreon post confirms v1.7.5 at that path) + auroraforge.live; **source already on VM** at `/data/2k/tools/cak-src/` + `cak-foundry-src.zip`, indexed by `SOURCE-INDEX.json` | **Adopted — the CAK layer.** GPL-3.0 (per sourcing lane, SHA-256 verified). Covers FDIR v9.3 (2K25) + v9.9 (2K26). The Animation Converter/Toolchain sources (SOURCE-INDEX entries) are NOT yet downloaded — first thing to get for gap G4. |
| Genesis (2KLive) | All-in-one 2K19 modding suite: Pofo editor, Moveset editor (18 categories), Entrance editor, String editor, GFX injection, JSON portability. | `github.com/2KLive/Genesis` — repo holds ONLY README + User Guide PDF; the app is binary releases (11 releases). Patreon: 2KLIVE. | **Adopted as the 2K19 reference.** User Guide saved locally. No source to reuse; the PDF's byte offsets + format notes are the value. Moveset editor's 18 category NAMES are not listed in the README or guide. |
| Data Editor (Cave Waverider / "Caveman") | The classic Java tool for `.moveset`/`.pofo`/`.team_info`/`.attire_names` (2K15–2K19+); ships stock templates. | Smacktalks threads (2K15/2K17 Data Editor threads); no GitHub repo found. | Reference for the older formats. 2K20 movesets 3,424 B / wrestler info 956 B (Smacktalks "State of modding" thread). |
| "WWE 2K17 Data Breakdown and Analysis" (Cave Waverider) | Byte-by-byte breakdown of `.pofo`, `.moveset`, `.team_info` files. | Smacktalks (linked from the 2K17 info thread, topic 67375). | Reference for pre-2K20 formats. Not fetched in full — the Genesis guide covers the same ground for 2K19. |
| WrestleMINUS | 2K19/2K20 file explorer: PAC/CAK extraction, DDS + baseline files from bakedfiles, YOBJ/YANM views. | Smacktalks ("WrestleMINUS for 2K20 V2.4.0.0" thread, links to GitHub); GitHub search API returned 502s during this hunt, repo path not re-verified. | Reference. W4 lane already read its `AnimationView.vb` (it does NOT decode YANM keyframe values). Superseded for CAK work by Aurora CAK Foundry. |
| CakeTools (HanleysFramer / nothanley) | CAK archive tool for 2K20 (v0.976a alpha): insert/import/export/replace in `.cak`, basic MDL ops, 3DS Max scripts. | `github.com/nothanley/CakeTools-AlphaPreview` (moved from `HanleysFramer/`); repo now holds only README + template bakedfile06–09.cak files (41,527 B each); tool binary was in Releases. Smacktalks topic 74500. | Reference. Alpha, unmaintained since ~2021. Superseded by Aurora CAK Foundry for 2K26. |
| Smacktalks tutorials (2K22 character data series) | charactermapping.jsfb tutorial; charprofiletable.roster.jsfb alt-attire tutorial; "jsfb files" discussion ("no tool to open them… only HxD"). | smacktalks.org topics 77748, 77811, 74911. | Reference. Confirmed the community had NOT decoded `.jsfb` structure — the FlatBuffers finding in SPEC §1.2 is new work. The 2K22 charactermapping sheet (Google Sheets, linked in topic 77748) lists character IDs incl. Kane 107. |
| KaikoClanworth1/wwe-svr2011-pc (v2.1.0, Oct 2026) | SvR2011 PC port + Mod Maker: ports superstars/moves/arenas from SvR 2007–2K17 ISOs, FBX import/export, Pac editor, move packs. | `github.com/KaikoClanworth1/wwe-svr2011-pc` | Not used for this spec (SvR2011-era, not 2K26) but notable: a working moveset-porting implementation across the SvR/2K17 line. Worth a look if the editor ever targets pre-2K19 games. |
| iMrBurn/wwe2k15-pc (v0.3.4-beta, Nov 2026) | WWE 2K15 PC launcher/renderer project. | `github.com/iMrBurn/wwe2k15-pc` | Not used (2K15 only). Noted for completeness. |
| FlatBuffers (Google) | Serialization format — the `.jsfb` format (SPEC §1.2). | `github.com/google/flatbuffers` (Apache-2.0); docs at flatbuffers.dev. | **Adopted as the parse model.** The `.jsfb` identification was verified by parsing, not assumed. |
| Xentax / ZenHAX / TCRF | Community format wikis/forums. | Searched via web for `.jsfb` + moveset formats; no dedicated 2K26 moveset doc found. | Nothing found that the Smacktalks/GitHub hunt didn't already cover. |
| western-heart `tools/wwe/` (Mars's own) | `pac_unpack.py`, `yobj.py`, `yobj_to_gltf.py`, `yanm_decode.py`, `yanm_to_gltf.py`, `docs/PAC-FORMAT.md`, `docs/YOBJ-YANM.md` (PRs #1763, #1775). | GitHub `mhvnsnt/western-heart`, `tools/wwe/`. | **Adopted — the 2K19 toolchain.** Already in hand; W4 lane verified it. Covers PAC/YOBJ/YANM, not CAK/JSFB. |

## Rejected / not pursued

- **Steam purchase of 2K25/2K26:** ruled out per parent (Mars doesn't own them on Steam; do not buy).
- **archive.org for 2K25/2K26:** verified absent by the sourcing lane.
- **Xbox copies:** not Play Anywhere; can't be extracted.
- **Re-decoding CAK from scratch:** not done — Aurora CAK Foundry source was already on the VM and proven.
- **Re-decoding PAC/YOBJ/YANM:** not done — western-heart `tools/wwe/` already does it.

## Hunt log (what was searched, when)

- 2026-11-20 ~09:05: GitHub MCP `search_repositories` for "WWE 2K DataEditor" + "WrestleMINUS" — both 502 (transient API errors, retried once, still 502). Fell back to web search + direct repo reads via `get_file_contents`, which worked.
- 2026-11-20 ~09:05–09:15: web searches — "WWE 2K DataEditor GitHub moveset editor", "WrestleMINUS GitHub WWE 2K20 bakedfile extractor", "smacktalks moveset file format byte breakdown Cave Waverider", `"jsfb" file format WWE 2K flatbuffer`. Found Genesis, Aurora Forge, CakeTools, Data Editor threads, Smacktalks jsfb tutorials, SvR2011-pc, wwe2k15-pc.
- Direct repo reads: `2KLive/Genesis` (README + PDF listing), `nothanley/CakeTools-AlphaPreview` (root listing), `davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool` (404 — noted above).
