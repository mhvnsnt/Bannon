# Bannon — ring types across the 17 canon brands

- Date: 2026-11-22
- Repo: `mhvnsnt/Bannon` (private), head `eb352e4`
- Method: GitHub read tools only + public web search. No code changes, no downloads.
- Sources: `bannon-ottr-promotions-arenas.md`, `bannon-branded-rings-rebrand.md`,
  `bannon-creator-freedom.md`, `bannon-systems-physics-mechanics.md`,
  `unreal/Content/Data/Arenas/modhunt_six_sided_ring.json` (read in full),
  `docs/2K26_ARENAS.md`, `BannonArenaDefinition.h/.cpp` (via code search).

## Status labels

- **OWNER-CONFIRMED** — the owner said so, 2026-11-22.
- **BOOK-GROUNDED** — stated in an OTTR book / canon summary.
- **REPO-GROUNDED** — stated in a repo file, not in the books.
- **PROPOSED (owner-choice)** — a proposal for the owner to confirm; not book, not repo.
- **VERIFIED IN REPO** / **VIDEO-ONLY** / **NOT FOUND** — for mods and geometry.

## 0. The owner's decision, locked in

**LUCHA ETERNAL can use a six-sided ring, even though the books never said so — confirmed as canon, 2026-11-22.**
The books never say Lucha Eternal / El Jefe's Temple uses one; the earlier files
correctly flagged that as "not documented, owner decision needed". The owner has
now decided: it can use one. That is the new canon for the ring-type assignment,
not a book fact, and it is labelled that way below.

Out of the 17, **two or three promotions can use a six-sided ring** (owner,
2026-11-22). The owner also asked for four-sided, six-sided, eight-sided, a
UFC-style octagon, and any other ring types/sides that exist as mods.

## 1. Ring-type inventory — what actually exists

### 1.1 Four-sided (standard) — VERIFIED IN REPO, in the game

The default for every promotion. Real geometry in hand: the 4 2K19 GLB arena
sets (RAW `arstadium00029` 162,604 tris, SmackDown `arstadium00022`,
WrestleMania `arstadium00011`, NXT), the 37 2K26 `.arenaprofile` presets, and
Bannon's procedural web ring (7.0 × 5.0 m deck). UE `FBannonArenaSpec`:
`Shape = FourSided`, `InsideRopesCm` 426.7–609.6 (14–20 ft, validated).

### 1.2 Six-sided (hexagon) — VERIFIED IN REPO (two rings) + VIDEO-ONLY (two mods)

| Ring | Source / status | Geometry |
|---|---|---|
| **SIXSIDED_BANNON** — Bannon's own | **VERIFIED IN REPO.** `unreal/Content/Data/Arenas/modhunt_six_sided_ring.json`, `promotionKey: BANNON`, tagline "SIX-SIDED RING - TNA-STYLE HEXAGON", accent `#ff7a1a`. Builder `assets/reference/modhunt/glb/rings/build_sixsided_ring.py` → `sixsided_ring.glb`, 6 meshes, 2,592 verts, 864 tris, 76,972 B, Bannon orange ropes/pads, Blender EEVEE render `assets/reference/modhunt/renders/sixsided_ring.png`. 18 ft corner-to-corner (548.64 cm), 9 ft (274.3 cm) per side, 6 posts, 3 ropes at 20/38/56 in, mat 40 in above floor. | In repo, procedural GLB |
| **FACE_CLUB_6** — Def Jam Vendetta recomp | **VERIFIED IN REPO, GPL-3.0.** `assets/reference/defjam-vendetta-recomp/six-sided-ring/` — `arena.json`, `vendetta_ring.cpp/.h`, `model.arena`, `picture.png`. Hexagon math ported from `vendetta_ring.cpp`. Wired as the base six-sided variant in `BANNON_CREATE_ARENA_2K26`; Bannon's own ring is the fallback/custom variant. Bigger — 7.0 m across the flats, matching Bannon's deck width. | In repo |
| **AAA six-sided** — yellow, BARDAHL, teal ropes | **VIDEO-ONLY.** Oct 14–15 2026 footage, shared on X by Titavius, Nov 4 post credits `@ChucketCharls64 and team`. **No download link found** anywhere (prowrestlingmods.io, Patreon, X, Facebook/Instagram reels). Do not list as pulled. | Unknown (2K26 mod, likely `.cak` / Tribute) |
| **IMPACT six-sided** — blue ropes, IMPACT apron | **VIDEO-ONLY.** Same Oct 14–16 2026 footage/source as AAA. **No download link found.** | Unknown |
| TNA iMPACT! PS2 ISO | Future reference only — on the Oracle VM (`/home/ubuntu/sourcing/tna/tna-impact-ps2.rar`), disk freeze blocks pulling authentic TNA geometry. Not in hand. | — |

Hex physics in Bannon today: the in-engine brick renders six-sided rings
procedurally, scaled ×1.20 (DJV) / ×1.75 (TNA) to contain Bannon's 7×5 m
gameplay rect, and wraps the rope functions (`__ringRX`/`__ringRZ`). Full hex
physics (corner climbs, dives, turnbuckle logic) is flagged as follow-up in
`docs/2K26_ARENAS.md` — not done.

### 1.3 Eight-sided (octagon) ring — NOT FOUND as a 2K26 mod, NOT in repo

- **No eight-sided wrestling-ring mod was found** for WWE 2K26 in web search
  (2026-11-22). No eight-sided ring exists in the Bannon repo either — code
  search for "eight" in ring contexts returns nothing (the hits are VPW2
  romanisation notes and a Box3D cylinder doc).
- **Real-world, it does exist as a product:** the FightBro Octagon Ring
  (https://fightbro.com/products/competition-octagon-ring) — an eight-sided
  footprint with **ring ropes and traditional corner posts instead of cage
  panels**, "the presence of an octagon with the open sightlines and classic
  feel of a ring", 7.1 m / 8.8 m / 10.5 m corner-to-corner, $18,000–$35,000.
  That is the real-world template for an eight-sided *ring* (ropes), as
  distinct from an eight-sided *cage* (mesh panels).
- **Bannon route, no mod needed:** generalise the in-hand six-sided builder
  (`build_sixsided_ring.py`, pure Python + numpy, writes glTF 2.0 directly)
  from 6 sides to N sides — 8 posts, 8 turnbuckle pads, 24 rope segments,
  octagon mat. Same pattern, same validation (`validate_glb.py`), same
  containment scaling as the hex brick. This is a build, not a pull.

### 1.4 UFC-style octagon — CAGE, not a ring — BOOK-GROUNDED + UE spec, no GLB

- **Book:** OCTAGON League is Jager's teenage MMA cage (`canon/05a:12`).
  `octagon.json`: octagon cage, 914.4 cm (30 ft across — UFC size).
- **UE spec:** `EBannonRingShape::Octagon`, `InsideRopesCm` max 914.4 cm
  (vs 609.6 cm for roped rings), explicitly "an octagon cage is measured
  across (UFC: 30 ft)".
- **Not in the web build:** `RING_GLB_B64` / `OCTAGON_GLB_B64` are undefined,
  so every web arena uses the procedural ring and the "octagon" switch falls
  back to the ring (`docs/arenas/ARENA_CATALOG.md`). No octagon GLB is
  embedded anywhere in the repo.
- **Distinction to keep:** an octagon **cage** has mesh panels / fence, 6 ft
  high, no ropes, no turnbuckles — that is the UFC form and the book form.
  An octagon **ring** has ropes and posts on an eight-sided footprint —
  that is the FightBro form (§1.3). They are two different fight spaces, and
  a promotion can have one, the other, or both. Do not call the cage a ring.

### 1.5 Other ring types / structures in the repo and books

| Type | Status | Detail |
|---|---|---|
| **War Games — two rings, one cage** | **BOOK-GROUNDED** (Bk 4), no build | 50-person "War Games" Tournament Turmoil on the Tower roof, Warden Jack Slade's stipulation. An event structure, not a promotion house ring. The Dynasty has no arena JSON yet. |
| **VOID DOJO — no ropes, no posts** | **REPO-GROUNDED** (`theme_void_dojo.json`) | Bare elevated deck, floating emissive cubes instead of a crowd. A theme, not a promotion. |
| **The Pit — steel cable ropes** | **BOOK-GROUNDED** (Bk 5, `canon/05a:83`) | "Triple X Pedigree onto the steel cable ropes". Four-sided, 18 ft, but the *rope type* is different. UE spec already has `RopeType` (Taped/Cable/Barbed/Fence/None) — cable is a spec field, not live in the web tab. |
| **Per-side ropes** (one side barbed wire, one side no ropes, one side light tubes) | **DESIGN-ONLY** (Ultra Violence / Gackdaw) | No code to pull; Ultra Violence is unreleased. Bannon's `Create-A-Ring` (PR #118, open) is the vehicle. |
| **Ring destruction** (mat → boards → barbed-wire netting) | **DESIGN-ONLY** (Ultra Violence) | New system, needs a design doc first. |
| **4- vs 6-sided choice** | **DESIGN-ONLY, both games** | Neckbreaker (Steam 3083730, TBA) and Casual Pro Wrestling both offer a four- or six-sided ring choice in their creation suites. That is the industry pattern Bannon is following: ring shape as a creator choice, not a fixed per-promotion fact. |
| **Three-sided / five-sided / seven-sided rings** | **NOT FOUND** | No mod, no repo file, no real-world promotion uses one. Do not invent them. The N-sided builder could make one, but there is no reason to. |
| **Boxing ring (4-sided, no apron skirt, different ropes)** | Not a separate type in Bannon | Bannon's 4-sided ring covers it; a boxing variant would be a branding/rope change, not a new shape. |

## 2. Assignments — all 17 brands

### 2.1 The six-sided three (owner: two or three promotions)

| # | Promotion | Ring | Status | Reason |
|---|---|---|---|---|
| 1 | **LUCHA — Lucha Eternal** (`#e67e22` / tron `#ffd24a`) | **Six-sided, 18 ft corner-to-corner** | **OWNER-CONFIRMED 2026-11-22** | Real-world parallel recorded in the repo: LUCHA's parallel is explicitly "AAA/CMLL — bright, masks, chaos", and AAA really does use a six-sided ring. The books never said it — the owner confirmed it anyway. Source geometry: the AAA six-sided mod when/if a download lands (video-only today); until then, build it from the in-hand `SIXSIDED_BANNON` geometry + LUCHA branding (orange/gold, LUCHA ETERNAL apron/mat/tron). |
| 2 | **BANNON — The Core** (`#ff7a1a`, "THE ARCHITECT") | **Six-sided, 18 ft corner-to-corner** | **PROPOSED — repo-grounded, owner to confirm** | This is the strongest second pick because it is *already* assigned in the repo: the in-hand six-sided arena JSON is `promotionKey: BANNON`, tagline "SIX-SIDED RING - TNA-STYLE HEXAGON", Bannon orange. The house promotion gets the house hex ring as its special-event / flagship variant (its everyday ring stays four-sided 20 ft — see §2.2). No book fact is claimed for this; the grounding is the repo file itself. |
| 3 | **SHINOBI — Shinobi 99** (`#39ff14`, "LEVEL 99") | **Six-sided, 18 ft corner-to-corner** | **PROPOSED — owner-choice, weakest of the three** | The rebrand file already proposed Face Club → SHINOBI (neon club arena; SHINOBI's parallel is "FMW/Michinoku — neon deathmatch"). Level 99 / Neon Olympus is the futuristic, anything-goes promotion, so a hex ring reads as a future/alternate form there. This is an owner-choice proposal, not book-grounded — if the owner only wants two six-sided promotions, drop this one and keep LUCHA + BANNON. |

**Count check:** LUCHA (confirmed) + BANNON (proposed) + SHINOBI (proposed) = 3,
inside the owner's "two or three". If the owner confirms only LUCHA + BANNON,
that is 2 — also inside the range. **Do not assign a fourth six-sided ring.**

### 2.2 The eight-sided one

| Promotion | Ring | Status | Reason |
|---|---|---|---|
| **OCTAGON — Octagon League** (`#11cfff`, "NO ESCAPE") | **Eight-sided RING (ropes), 30 ft across, PLUS the octagon CAGE (book house form)** | **PROPOSED — owner-choice for the ring; the cage is BOOK-GROUNDED** | OCTAGON is the only promotion whose identity *is* the eight-sided shape. The cage is its book house form (Jager's MMA cage fights). The eight-sided ring is the wrestling version of the same footprint — FightBro-style, ropes and posts on an octagon — so OCTAGON can host both MMA (cage) and wrestling (ring) in the same shape. Build it by generalising `build_sixsided_ring.py` to 8 sides; no mod exists to pull. |

**Alternate eight-sided candidate, if the owner wants a second one:**
**SANDLOT** (backyard, 16 ft) — a DIY backyard eight-sided ring fits the
backyard-warfare identity, and a backyard build is the one place a
non-standard shape needs no in-world justification. This is owner-choice only;
do not assign it unless the owner says so.

### 2.3 The octagon (cage) — one promotion, book-grounded

| Promotion | Ring | Status | Reason |
|---|---|---|---|
| **OCTAGON — Octagon League** | **Octagon CAGE, 914.4 cm / 30 ft across, mesh panels, no ropes** | **BOOK-GROUNDED** | `canon/05a:12`, Jager's teenage MMA cage fights; `octagon.json`; UE `Octagon` shape, max 914.4 cm. This is the house form. The eight-sided ring in §2.2 is an *additional* variant for the same promotion, not a replacement. |

No other promotion gets the octagon cage. It is OCTAGON's identity.

### 2.4 Everyone else — four-sided, with the two rope-type exceptions

| Brand | Ring | Size | Status / note |
|---|---|---|---|
| AWE — Apex Wrestling Entertainment | Four-sided | 20 ft | Standard. Flagship spectacle. |
| JPCW — Japan Proresu Championship Wrestling | Four-sided | 20 ft | Standard. Strong style. |
| NWC | Four-sided | 18 ft | Standard. |
| BUC — Bannon Underground Championship | Four-sided | 20 ft | Standard. (BANNON the promotion, above, is the six-sided one — BUC stays four-sided.) |
| RISING — Rising Sun Circuit | Four-sided | 20 ft | Standard. King's Road. |
| MAPLE — Maple Chain | Four-sided | 20 ft | Standard. |
| IRONDOJO — Iron Dojo | Four-sided | 18 ft | Standard. Shoot-style. |
| SANDLOT | Four-sided | 16 ft | Standard, smallest. Alternate eight-sided candidate (§2.2) — owner-choice only. |
| LEGACY — Legacy Territories | Four-sided | 18 ft | Standard. Territory days. |
| NETFED | Four-sided | 18 ft | Standard. |
| PROVING — The Proving Ground | Four-sided | 20 ft | Standard. Developmental. |
| STICKUP — Stick-Up Cult | Four-sided | 18 ft | Standard. Slaughterhouse. |
| HOLLYWOOD | Four-sided | 20 ft | Standard. Box office. |
| **The Pit** (canon-only, Jack Slade — not one of the 17, listed for completeness) | **Four-sided, 18 ft, STEEL CABLE ROPES** | 18 ft | **BOOK-GROUNDED** rope type (`canon/05a:83`). Same side count, different ropes. `canon_the_pit.json` exists in Unreal, not in the web build. |

**Totals:** 17 brands = 13 four-sided standard + LUCHA six-sided (confirmed)
+ BANNON six-sided (proposed) + SHINOBI six-sided (proposed) + OCTAGON
octagon cage + eight-sided ring variant (proposed). The Pit sits outside the
17 as a canon-only steel-cable four-sided ring.

## 3. Ring-type filter for the 17-brands artifact

Add a **Ring type** filter to `bannon-17-canon-brands-arenas` alongside the
existing ring-type filters, with these values (counts are for the assignments
above, proposals included):

| Filter | Brands |
|---|---|
| Four-sided (13) | AWE, JPCW, NWC, BUC, RISING, MAPLE, IRONDOJO, SANDLOT, LEGACY, NETFED, PROVING, STICKUP, HOLLYWOOD |
| Six-sided (3) | LUCHA **(confirmed)**, BANNON **(proposed)**, SHINOBI **(proposed)** |
| Eight-sided ring (1) | OCTAGON **(proposed)** |
| Octagon cage (1) | OCTAGON **(book)** |
| Steel cable ropes (1, outside the 17) | The Pit **(book)** |

Each brand card must show its ring type with its status label — LUCHA's
six-sided ring is labelled **owner-confirmed**, BANNON's and SHINOBI's
**proposed**, OCTAGON's cage **book**, its eight-sided ring **proposed**.
A proposed assignment must never be shown as book-confirmed.

## 4. What to build, in order

1. **Confirm the proposals** — BANNON six-sided (repo-grounded, strong),
   SHINOBI six-sided (weakest, droppable), OCTAGON eight-sided ring
   (build, not pull). One owner yes/no per row.
2. **LUCHA six-sided ring, from in-hand geometry** — rebrand
   `sixsided_ring.glb` with LUCHA colours/logo/apron/tron (registry slots
   for LUCHA); do not wait for the AAA mod download (video-only, no link).
3. **Generalise the builder to N sides** — `build_sixsided_ring.py` →
   8-sided variant for OCTAGON (8 posts, 8 pads, 24 rope segments), same
   validation, same containment scaling as the hex brick (recompute the
   ×1.20 / ×1.75-style containment for the 7×5 m rect at 8 sides).
4. **Octagon cage GLB** — the UE spec exists, no GLB is embedded; build or
   pull a procedural octagon cage (8 posts, mesh panels, gate) so the web
   build stops falling back to the ring for OCTAGON.
5. **Wire ring shape into the creator** — shape picker in the Ring tab
   (FourSided / SixSided / Octagon / None, per `bannon-creator-freedom.md`
   A10), with hex/octagon physics follow-up (corner climbs, dives,
   turnbuckle logic) and the `test_brick_logic.cjs` containment check
   re-run for the 8-sided rect.
6. **The Pit cable ropes** — wire `RopeType: Cable` into the live web tab
   when The Pit's arena is built for the web (it is Unreal-only today).

## 5. Gaps / owner decisions (do not guess)

1. Confirm BANNON six-sided — yes or no.
2. Confirm SHINOBI six-sided — yes or no (dropping it leaves 2 six-sided
   promotions, still in range).
3. Confirm OCTAGON eight-sided ring — yes or no; and whether SANDLOT also
   gets one.
4. AAA / IMPACT six-sided downloads — still video-only, no link found;
   they sit on the paid/watchlist until a free link surfaces.
5. TNA iMPACT! PS2 ISO geometry — disk-blocked on the Oracle VM.
6. War Games two-ring cage and the Dynasty Labyrinth arenas — no arena
   JSON yet; an event structure, not a house-ring assignment.
