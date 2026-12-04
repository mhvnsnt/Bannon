# Bannon — List 6: Sketchfab MMA Octagon + Eras .cak + OG Chamber + eight-sided real source

Date: 2026-11-22. Lane: Task 6 (subagent). Owner go-ahead to process packs already given — not re-asked.

## 0. Verdicts up front

| Item | Verdict |
|---|---|
| (a) Sketchfab MMA Octagon (wesamtufail) | **NOT downloaded — browser-only.** Free Sketchfab login required to download. Everything for a browser-capable lane is prepared in §1. It is a fenced MMA **cage**, not a roped ring — see §1.4. |
| (b) Eras ERAS.cak | **DONE — resume complete and VERIFIED.** `unrar t`: **All OK**, all 26 entries incl. `ERAS.cak`. sha256 `b7117bcf…fb04` (§2). The 24 `.arenaprofile` files are extracted and readable; `ERAS.cak` itself (1.97 GB) is verified but not yet extracted — that is CAK-lane work. |
| (c) OG Chamber zip | **Dead — confirmed a third time, and the canonical free source is dead too.** The PWM listing for the exact file points at a Drive file that now 404s and returns the same 1,652 B Google error page as the file on disk (§3). No live free copy found. The only unchecked mirror is the author's Patreon post, and only a browser lane may check whether its attachments are public — if they are paid-tier, stop: paid list, do not buy (§3.5). **Nothing is blocked:** the Chamber is already in hand via the Rev pack (§3.4). |
| (d) Eight-sided roped ring, real source | **Genuinely no real source anywhere found.** Search documented in §4 (PWM full-index re-check + web). Closest real thing is a physical product (FightBro Octagon Ring, $18k+, ropes on an 8-sided footprint). **The Bannon-original stand-in stays, labelled as Bannon-original.** |

---

## 1. (a) Sketchfab MMA Octagon by wesamtufail — BROWSER-ONLY, pack prepared

### 1.1 Exact identity (verified from the live Sketchfab page, crawled 2026-11-22 22:20 UTC)
- **Model page:** https://sketchfab.com/3d-models/mma-octagon-a7aef586a9c34fe789c9b2c4acb45588
- **Short link:** https://skfb.ly/oJM7W (same model; appears in the Union of Gnomes credits as the "MMA Octagon" credit)
- **Author:** wesamtufail
- **Stats (live page):** 3.7k triangles, 1.9k vertices, 2,950 downloads, 11,031 views, 55 likes. Published Jul 29th 2023. Description: "a simple mma octagon I made in blender". Tags: `mma`, `octagon`, `ufc`, `fighting-game`, `gameasset`, `gameready`, `ufc-cage`.
- **Licence:** **CC Attribution (CC-BY)** — shown on the page as "License: CC Attribution / Creative Commons Attribution", link to creativecommons.org. Attribution required; commercial use allowed under CC-BY 4.0. Credit line to ship: `MMA Octagon by wesamtufail, CC-BY 4.0, via Sketchfab`.
- **Download:** the page is a "Download Free 3D model" page. **A free Sketchfab login is required to download** — this is why this lane (generic subagent, no live browser) could NOT download it. Do not claim otherwise.

### 1.2 Browser-lane instructions (copy-paste)
1. Open https://sketchfab.com/3d-models/mma-octagon-a7aef586a9c34fe789c9b2c4acb45588 in the live browser.
2. Sign in with a free Sketchfab account (create one if needed — free tier only, no payment).
3. Click **Download 3D model**. Prefer **glTF** (`.glb`/`.gltf` + textures) if offered; otherwise take the original format (Blender source) and export glTF from Blender.
4. Save to `~/workspace/bannon-mods/sketchfab-mma-octagon-wesamtufail/` — do NOT put the raw download in the repo.
5. Verify on disk: `file` should report glTF/zip as appropriate; if glTF, confirm triangle count ≈ 3.7k (Blender import → Statistics, or `gltf-transform inspect`).
6. Record the downloaded filename, format, size, and sha256 in this file (§1.5) and in `bannon-2k26-mods-pull-in.md`.
7. **Re-skin before shipping:** strip any UFC branding; apply Bannon canon branding (OTTR books universe / BANNON game) per the owner branding rule. No UFC/WWE branding stays on a ring in Bannon.

### 1.3 Wiring plan (once the file lands)
- Convert to GLB if not already; measure with the existing `measure_glb.py` path (same as other ring GLBs).
- The model is an MMA **cage** (fence panels + posts). To serve as Bannon's eight-sided **roped** ring, it is a geometry/dimension reference only: the fence must be replaced by 3 rope runs + 8 turnbuckle pads + apron, following the N-sides generalisation of the vendetta ring math already in Bannon (`360/sides`, corner bands — see `bannon-2k26-mods-pull-in.md` §1.2–§1.4; `EBannonRingShape` already has `Octagon`).
- Register as an arena/ring preset beside `octagon.json` (the existing non-four-sided precedent). Real-world dimension reference: the FightBro physical octagon ring is 7.1 m corner-to-corner at its smallest size (§4.2) — use as a sanity check, not as gospel; UFC octagon is 30 ft diameter.
- Licence/attribution file: keep a `CREDITS-sketchfab-wesamtufail.md` next to the converted asset with the CC-BY credit line above.

### 1.4 Honesty note — what this model is NOT
The wesamtufail model is a fenced MMA cage, not a roped wrestling ring. Downloading it does **not** by itself give Bannon an eight-sided roped ring; it gives an eight-sided footprint + cage geometry at a shippable 3.7k tris. The roped-ring conversion is Bannon-original work. Do not present it to the owner as "the eight-sided ring, found".

### 1.5 Download record (to fill in by the browser lane)
- Status: NOT DOWNLOADED (this lane, 2026-11-22).
- Downloaded file: _pending_
- Format / size / sha256: _pending_
- Triangle count verified: _pending_

### 1.6 The 2.9M-tri UFC stadium — DO NOT DOWNLOAD as a ship asset
- **"UFC MMA Octogon Stadium v.2." by migueltaran**, https://skfb.ly/oOtyw (model id `e576040`), CC-BY, published Dec 3rd 2023. Page crawled 2026-11-16.
- **2.9M triangles, 1.5M vertices**, 2,567 downloads, 9,882 views, 153 likes. "UFC MMA Octogon Stadium v.2. model made in blender".
- **Not downloaded, and must not be downloaded as a ship asset** — 2.9M tris is ~780× the wesamtufail octagon and unusable on the phone target (617k tris for the whole kit is already the top priority). Reference only: it proves a full octagon stadium exists as CC-BY, but its only legitimate Bannon use would be stills/reference for arena dressing, never the shipped ring. The browser lane must not fetch it as part of this task.

---

## 2. (b) Eras ERAS.cak — RESUME COMPLETE, VERIFIED

### 2.1 What the file is (corrected)
- On-disk file `~/workspace/bannon-mods/eras-2k26-b4g.zip` is **not a zip at all — it is a RAR5 archive** (`Rar! 0x1A 0x07 0x01 0x00`, `file` reports "RAR archive data, v5"). The `.zip` extension is a mislabel from the original pull.
- Contents (26 entries): `ERAS 26 V4/ERAS.cak` (declared uncompressed **1,971,545,607 B**, compressed 1,588,441,548 B) + 24 `.arenaprofile` files (slots 801–824: BOSTON GARDEN 88, COLLISION IN KOREA 95, NWA ON TBS, RAW 93, WCW BASH AT THE BEACH 95, HALLOWEEN HAVOC 98/99, WCW MGM, WCW SATURDAY NIGHT 94/95, STARCAD
...[truncated 12127 chars]E 93, WORLD WAR 3, WRESTLEMANIA 1–12) + `ERAS '26 V4_20260705.sharesdb` (1,074 B).

### 2.2 Verification — before (this lane, 2026-11-22 22:19 UTC)
- `7z l`: `Type = Rar5`, `ERRORS: Unexpected end of archive`, `Physical Size = 1,588,452,261`, file on disk 533,102,592 B.
- `7z t`: `ERROR: Unsupported Method` on **all 26 entries**.
- `unrar t` (UNRAR 7.00 freeware): all 24 `.arenaprofile` + `.sharesdb` **OK**; `ERAS.cak` ran to 100% of available data, then `checksum error` + `Unexpected end of archive`. Total errors: 3. **Diagnosis: genuinely truncated, not corrupt** — the first 533 MB were intact.
- Note the 7z "Unsupported Method" red herring: 7z 23.01 cannot unpack this RAR5 at all (see §2.4). The pre-resume `unrar t` proved the method was fine and only the tail was missing.

### 2.3 Resume — DONE (this lane, 2026-11-22 22:20–22:24 UTC)
- Source: Google Drive file id `1AQoFwhB11f11P5kZ1RTwRA-zhrHAlnkD` ("ERAS 26 V4.rar", B4G.TV ERAS 2K26, 772 downloads on PWM), via `https://drive.usercontent.google.com/download?id=1AQoFwhB11f11P5kZ1RTwRA-zhrHAlnkD&export=download&confirm=t`.
- Pre-flight probe: HTTP **206 Partial Content**, `Accept-Ranges: bytes`, `Content-Range: bytes 533102592-1588452458/1588452459` — server total **1,588,452,459 B**, remaining **1,055,349,867 B**. Resume supported.
- Command (background, no timeout cap — the 300 s cap is what truncated the original pull):
  `curl -L -C - --retry 3 --retry-all-errors --retry-delay 10 --speed-time 120 --speed-limit 1000 -o eras-2k26-b4g.zip "<url above>"`
  Log: `~/workspace/bannon-mods/eras-resume-2026-11-22.log`. Speed was ~9 MB/s (far faster than the 0.5–2 MB/s the earlier lane saw); 100% in 4 min 08 s.
- Final size: **1,588,452,459 B** (exactly the server total). sha256: `b7117bcf8ad950df979162891ccb79ae43a6e21215cf15020c8f8b391070fb04`.
- **Note on the 202-byte gap:** 7z's "Physical Size" (1,588,452,261) is 202 B larger than the server total (1,588,452,459). This turned out to be a 7z accounting artifact, not missing data — `unrar t` passes clean (below). Do not chase the 202 B.

### 2.4 Verification — after (this lane, 2026-11-22 22:24 UTC)
- `unrar t eras-2k26-b4g.zip`: **All OK** — all 26 entries test OK, including `ERAS.cak` (ran 0→100%, OK). The earlier checksum error / unexpected end are gone.
- `7z t` still reports `Unsupported Method` on all 26 entries — **7z 23.01 limitation on this RAR5, not a file problem.** Future lanes: use `unrar` (present at `/usr/bin/unrar`) for this archive and for the other RAR5 packs (`tlc-2009-ses`, `wrestlemania-20`, `wrestlemania-42-heisenfick`); do not trust a 7z-only verdict on RAR5.
- Profiles extracted and readable: `unrar x` of the 24 `.arenaprofile` + `.sharesdb` to `~/workspace/bannon-mods/extracted/eras-2k26-b4g/ERAS 26 V4/` — **All OK**, 25 files. Spot-check: `WRESTLEMANIA 1_801.arenaprofile` begins `ProfileStart,801,DEFAULT,…` — valid arena-profile format, matching the known decoder.
- **Not done here:** `ERAS.cak` itself (1,971,545,607 B uncompressed) is verified but **not yet extracted** — extraction is CAK-lane work (CAK Foundry / sourcing lane), not this task. The 37 real 2K26 arena profiles already in `assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json` partly came from this pack's profiles; the `.cak` geometry is what the resume unblocks.
- **Follow-up for the parent lane:** `bannon-2k26-mods-pull-in.md` still says "PULLED-PARTIAL — 300 s curl cap cut it … Resume with `curl -C -`" and "only the ERAS resume is still outstanding". That line is now stale — update it to PULLED+VERIFIED with the sha256 above. The `eras-resume-2026-11-22.log` stays in `~/workspace/bannon-mods/` as the resume receipt.

---

## 3. (c) OG Chamber zip — DEAD, canonical free source dead too

### 3.1 The dead file on disk (re-confirmed this lane)
- `~/workspace/bannon-mods/og-elimination-chamber-fixed.zip`: **1,652 B, HTML document** (UTF-8, one 1,648-char line), `<title>Error 404 (Not Found)!!1</title>` — a Google error page, not an archive. `7z l` → "Is not archive". Untouched by this lane (still 1,652 B, mtime Nov 22 18:15).
- This is the **third confirmation** of deadness (2026-11-19 hunt, 2026-11-22 mods lane, this lane).

### 3.2 The canonical free source — found, and it is the same dead file
- Pro Wrestling Mods API (public client token from the site's own page source, same method as the 2026-11-22 lane) — search `chamber`:
  - **`OG Elimination Chamber (fixed cak)` — PWM id 14121, token `20260615211345150`, by PrinceRare**, category `matches`, WWE 2K26, 2026-06-15, 507 downloads, 2,230 views, approved/published. Page: https://prowrestlingmods.io/file/20260615211345150
  - Details text is word-for-word the Patreon post (§3.3): "the OG elimination chamber RETURNS! in WWE 2k26! … UPDATED: 6/18 … 6/19 UPDATE #3: fixed collision on right side of chamber."
  - Its download URL is a Google Drive file: `https://drive.google.com/file/d/1bWOUwI379UFEWxeJoA8HzOATndAsA8bb/view?usp=sharing` (Drive id `1bWOUwI379UFEWxeJoA8HzOATndAsA8bb`).
- **Download attempt this lane (2026-11-22 ~22:30 UTC):** `drive.usercontent.google.com/download?id=1bWOUwI379UFEWxeJoA8HzOATndAsA8bb&export=download&confirm=t` returns **HTTP 404**, and the body is **exactly 1,652 bytes of the same Google 404 HTML** as the file on disk. The Drive file has been deleted (or its sharing revoked) since the 507 downloads were recorded. The file on disk IS this PWM file — same dead bytes.
- So the "another legitimate free source" for this exact mod does not currently exist: the free index (PWM) points at a dead Drive file.

### 3.3 The author's Patreon post — the only other known source, status UNVERIFIED
- **"OG SOLID ELIMINATION CHAMBER (BIGGER FIGHT AREA)" by Prince (PrinceUnmatched)**, https://www.patreon.com/PrinceUnmatched/posts/og-solid-chamber-162990205 — same mod, same update text as the PWM listing.
- The page text fetch (2026-11-22 22:21 UTC) shows the post body and an "Attachments" heading but **no attachment links and no lock notice in the fetched text** — free-vs-paid status of the attachments could NOT be established from that fetch.
- **Browser-lane check only:** open the Patreon post in the live browser and see whether the attachments download without joining a paid tier. **If they are paid-tier, STOP — do not buy, do not bypass; record it as paid and put it on the paid-mods list (owner rule: paid stuff on a one-time list, do not keep checking).** Do not use any Patreon-bypass or re-upload site.
- Note the author name differs slightly between sources (Patreon "Prince" / PWM "PrinceRare") — same mod text, treated as the same author; if the browser lane finds otherwise, correct this.

### 3.4 Nothing is blocked — the Chamber is already in hand
- Per the prior lanes (and re-confirmed in the on-disk inventory): the **Rev Arenas Free Pack #1** (`~/workspace/bannon-mods/arenas-free-pack-1-rev.zip`, 533,574,431 B, verified) contains `ELIMINATION CHAMBER 2026_byRev.arenaprofile` + `Rev_Free_Pack_2026.cak` (532,799,912 B), already extracted to `~/workspace/bannon-mods/extracted/arenas-free-pack-1-rev/`.
- The OG (original-style) chamber structure itself is therefore a nice-to-have variant, not a blocker. **Do not build a Chamber because this link is dead** — build from the Rev pack + Props 2511/6312 (per `bannon-weapons-cages-matchtypes-menus-part-weapons.md` §1.2).
- Adjacent free chamber arena, NOT the same mod: `NIGHT OF CHAMPIONS 2023 + ELIMINATION CHMABER 2022` (TheRedWolf, PWM id 14284, arena, 2026-08-10) — a 2022 chamber arena, already catalogued in the pull-in doc's pullable list. It is not the OG structure `.cak` and was not pulled here.

---

## 4. (d) Eight-sided ROPED wrestling ring — no real source anywhere found

### 4.1 What was searched (this lane, 2026-11-22)
1. **Pro Wrestling Mods full index (PWM API, re-checked this lane):** `?search=` queries over all 2K uploads:
   - `octagon`: **3 total, none a ring, none 2K26** — "THIS IS LUCHA - AAA Pack" (character, 2K25), "Octagon Jr. GFX" (2K25), "UFC Mini Pack" (2K22). Confirms the 2026-11-22 lane.
   - `eight`: **106 rows, all scanned** — the only title hits for ring/arena/octagon are "PRINGLES MAN 2k24" (character; "ring" inside "PRINGLES") and "Sound Editor Ring Announcer" (sound). Neither is a ring. The rest are "heavyweight" substring matches (championships etc.).
   - `8 sided`: 0. `eight-sided`: 0. `eight sided`: 0. `octagonal`: 0. `hexagon`: 0. `six-sided`: 0. `six sided`: 0.
   - Conclusion: **zero eight-sided-ring mods and zero six-sided-ring mods exist on PWM**, the largest free 2K mod index. (A full-page sweep was started, then stopped once the `?search=` endpoint proved faster and complete for these terms; the targeted queries above are the record.)
2. **Web search — free 3D model libraries:**
   - Sketchfab "MMA Octagon" / "octagon wrestling ring": every eight-sided hit is an MMA **cage** (fence), not a roped ring. See §4.3.
   - CGTrader free "MMA Octagon": a cage (formats STL/OBJ/DAE/FBX/glTF; §4.3).
   - 3D Warehouse: "UFC Octagon", "MMA Octagon - Unified", "regulation UFC Octagon", "MMA Octagon cage" — all cages; plus a "TNA Wrestling - Six Sided Ring" (six-sided, SketchUp format, untested download path). No roped octagon.
   - 3DAssets.dev: "Octagonal Cage Panel" — cage panel (chained into an octagon), not ropes (§4.3).
   - Free3D / 3DExport / 3DMDB: "Octagon Fight Arena" (Free3D, MMA fight arena, polygon model — a cage), "UFC Style Octagon Arena" (3DExport), "UFC Octagon Ring" (3dsky) — all cages, none a roped wrestling ring.
   - RigModels "Wrestling Ring" (719,269 polys) and "Wrestling / Boxing Ring" (54,867 polys) — four-sided, and RigModels is a login-walled aggregator of uncertain provenance; not pursued.
3. **Web search — the physical world:** an eight-sided **roped** ring does exist as a real product (§4.2) — but as a physical ring for sale, not a 3D model. No downloadable model of it is offered.

### 4.2 Closest real equivalent — FightBro Octagon Ring (physical product, NOT a download)
- **FightBro Octagon Ring** — https://fightbro.com/products/competition-octagon-ring — "takes the eight-sided footprint of an MMA cage and replaces the panels with ring ropes and traditional corner posts, giving you the presence of an octagon with the open sightlines and classic feel of a ring."
- Prices: **$18,000 (7.1 m / 23 ft corner-to-corner), $25,000 (8.8 m / 29 ft), $35,000 (10.5 m / 34.5 ft)**; custom size listed at $9.99 as a quote placeholder. "Bulky goods cannot be purchased directly online, please contact us for a customized quote." Production ~2 weeks. Manufacturer claims 100+ cages/rings installed, including ONE Championship.
- **Use for Bannon:** reference dimensions only (smallest size 7.1 m corner-to-corner) and proof the concept is physically real. It is not a model source and must not be bought. Same for Pro Rings and Cages (https://www.proringsandcages.com/pro-mma-ring-20-x-20-complete-with-flooring/): "We build traditional square MMA rings as well as Hexagonal (6 sided) MMA rings. We can build an Octagon rings as well" — custom physical builds, $11,900 for a 20'×20' square package, octagon by quote.
- Also noted, not a source: a Facebook AI-concept video ("The Squared Circle", Kyle Nywening, 2026-08-28) of an 8-sided ring with 4 ropes and 8 turnbuckles inside a 24 ft outer octagonal mesh perimeter — **AI-generated concept render, Meta AI watermark, not a model and not real.**

### 4.3 Closest downloadable equivalents (all cages, none roped) — what was actually obtained
| Source | What it is | Licence / login | Status |
|---|---|---|---|
| Sketchfab "MMA Octagon" by wesamtufail (§1) | 8-sided MMA cage, 3.7k tris | CC-BY, **free login required** | Browser-only (§1.2) |
| Sketchfab "UFC MMA Octogon Stadium v.2." by migueltaran (§1.6) | Full octagon stadium, **2.9M tris** | CC-BY, login required | **Do NOT download as ship asset** |
| Sketchfab "MMA Octagon" by PixelPress [3b7419b] | "MMA Octagon" — actually a boxing speedbag model with PBR, 12.2k tris; mislabelled title, not a ring | (not pursued) | Not a ring |
| Sketchfab "MMA Octagon" by 3Dee [bd0bb3b] | Paid ("Buy Royalty Free") octagon | Paid | Not pursued (paid) |
| Sketchfab "VR MMA Octagon Cage Ring" by Leandro Nicolas [4123181] | VR cage ring, **1.2M tris**, NoAI | (licence not recorded) | Too heavy, not pursued |
| CGTrader free "MMA Octagon" — https://www.cgtrader.com/free-3d-models/sports/equipment/mma-octagon | MMA cage; STL 4 MB / OBJ 4.6 MB / DAE 3.94 MB / **FBX 1.27 MB / glTF 1.67 MB**; PBR textures, manifold, UV-unwrapped, CGT-verified FBX | Free model; author/licence NOT established from the fetched page text; CGTrader downloads normally need a free account | **Browser-lane verify** (author, licence, tri count) before use; do not present as a roped ring |
| 3DAssets.dev "Octagonal Cage Panel" (+ Boxing/Wrestling Ring) — https://3dassets.dev/assets?category=buildings&style=low-poly&page=34 | Chain-link cage panel with padded posts, "chaining into an octagon", **480 tris**; Boxing Ring 504 tris (4 posts, 3 rope runs); Wrestling Ring 376 tris (padded mat, taller posts) | **Free to use and modify in commercial projects without attribution** (stated on the page); self-contained .glb under 25 MB, CDN loadable, **no login** | **DOWNLOADED + VERIFIED this lane** (§4.4) |
| 3D Warehouse "TNA Wrestling - Six Sided Ring" | Six-sided ring, SketchUp format | Free (Trimble account normally needed to download) | Lead only, not pulled; six-sided, not eight-sided |

### 4.4 Actually obtained this lane — no-login octagon parts
In `~/workspace/bannon-mods/octagon-alternatives/` (public CDN, no login, licence as §4.3):
- `octagonal-cage-panel-18029.glb` — 25,452 B, valid glTF 2.0 binary, 3 meshes / 3 primitives, `KHR_mesh_quantization`. 8× chained = an octagon cage enclosure. **Cage panel, not ropes** — use as enclosure reference / cage-variant parts, not as the roped ring.
- `boxing-ring-18032.glb` — 28,276 B, valid glTF 2.0, 6 meshes / 6 primitives. Four-sided roped-ring reference (canvas, 4 posts, 3 rope runs).
- `wrestling-ring-18034.glb` — 21,472 B, valid glTF 2.0, 5 meshes / 5 primitives. Four-sided padded-mat ring reference.
- All three verified with `file` (glTF binary model, version 2) + GLB header/JSON parse. These are tiny reference parts, not the eight-sided roped ring itself.

### 4.5 Conclusion — the Bannon-original stand-in stays, labelled as such
- **No eight-sided roped wrestling ring exists as a downloadable real source in any free library, mod index, or web search performed (2026-11-19 hunt, 2026-11-22 mods lane, this lane).** Every eight-sided model found is an MMA cage (fence); every roped ring found is four-sided (or six-sided in the TNA case, which is a different shape and a SketchUp file).
- **Therefore the Bannon-original eight-sided ring stays as the stand-in, and stays labelled Bannon-original.** What already exists in Bannon (per `bannon-2k26-mods-pull-in.md` §1.2–§1.4, no repo checkout on this VM — not re-verified here): `EBannonRingShape { FourSided, SixSided, Octagon, None }`; `octagon.json` as the non-four-sided precedent; the vendetta `vendetta_ring.cpp` N-sides math (`360/sides`) generalises to 8 sides the same way it does to 6; the six-sided precedent is `assets/reference/modhunt/glb/rings/sixsided_ring.glb` (Bannon-original procedural GLB, 864 tris, built by `build_sixsided_ring.py`). The eight-sided equivalent is the same build path with `sides=8` — Bannon-original geometry, Bannon branding, no third-party claim.
- **Do not relabel it.** Do not present the wesamtufail cage, the CGTrader cage, or the 3dassets cage panels as "the real eight-sided ring" — they are cage references. If a real roped octagon model ever surfaces, it replaces the stand-in's geometry only; the stand-in's wiring (Octagon shape, 8 corners, rope physics) is already Bannon's.
- No further searching is scheduled for this item: three lanes (Nov 19, Nov 22, this lane) have now returned the same answer. Re-check only if a new source is named (e.g. a specific modder, game, or model page).

---

## 5. What was obtained this lane (files on disk)

| File | Size / check |
|---|---|
| `~/workspace/bannon-mods/eras-2k26-b4g.zip` (RAR5, was 533,102,592 B) | **1,588,452,459 B**, sha256 `b7117bcf8ad950df979162891ccb79ae43a6e21215cf15020c8f8b391070fb04`, `unrar t` All OK |
| `~/workspace/bannon-mods/eras-resume-2026-11-22.log` | curl resume receipt, 100% in 4:08 at ~9 MB/s |
| `~/workspace/bannon-mods/extracted/eras-2k26-b4g/ERAS 26 V4/` | 25 files extracted OK: 24 `.arenaprofile` (slots 801–824) + `.sharesdb` |
| `~/workspace/bannon-mods/octagon-alternatives/octagonal-cage-panel-18029.glb` | 25,452 B, valid glTF 2.0, 3 meshes |
| `~/workspace/bannon-mods/octagon-alternatives/boxing-ring-18032.glb` | 28,276 B, valid glTF 2.0, 6 meshes |
| `~/workspace/bannon-mods/octagon-alternatives/wrestling-ring-18034.glb` | 21,472 B, valid glTF 2.0, 5 meshes |
| `~/workspace/bannon-list6-sketchfab-eras-chamber-done.md` | This record |
| `~/workspace/bannon-mods/og-elimination-chamber-fixed.zip` | Unchanged, still 1,652 B dead HTML (kept as evidence) |

## 6. What remains blocked / browser-only, and exactly why

| # | Item | Why blocked | Next step (who) |
|---|---|---|---|
| 1 | Sketchfab MMA Octagon download (wesamtufail, §1) | Free Sketchfab login required; generic subagents have no live browser / sign-in | Browser-capable lane: §1.2 steps, then fill §1.5 |
| 2 | `ERAS.cak` extraction (1.97 GB) | Verified but not extracted — CAK-lane work, out of this task's scope | CAK Foundry / sourcing lane: `unrar x` then CAK→GLB like the 2K19 arenas; do NOT commit raw `.cak` to the repo |
| 3 | OG Chamber — Patreon attachments check | Page-text fetch could not establish free-vs-paid; only a live browser can see the attachment lock state | Browser lane: open the Patreon post (§3.3); if paid-tier, STOP and record as paid-list, do not buy, do not bypass |
| 4 | CGTrader MMA Octagon author/licence/tri count | Fetched page text did not include author, licence, or poly count | Browser lane: verify on the CGTrader page before any use; likely needs a free CGTrader account to download |
| 5 | Eight-sided roped ring, real source | Does not exist in any searched source (§4) — not a login problem, a non-existence problem | None scheduled. Bannon-original stand-in stays, labelled as such (§4.5) |
| 6 | `bannon-2k26-mods-pull-in.md` ERAS line is stale | It still says PULLED-PARTIAL / resume outstanding; this lane completed + verified it | Parent lane: update to PULLED+VERIFIED with the §2.3 sha256 |
