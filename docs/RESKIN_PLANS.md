# Gap-list item 5 — reskin plans (owner-approved 2026-11-22)

Applies `applyReskinPlan()` (`src/data/arena_reskin.ts`): pure function, original
untouched, history preserved. Rule throughout: **nothing ships looking like the
source. No JCW / WWE / Call of Duty / Nuketown branding anywhere.** All three
specs live in `bannon-gap5/arenas/` with the plan embedded as `reskinPlan`;
this file is the human-readable copy. Branding art: 20/20 surfaces per brand at
exact target px, PIL-verified (see `bannon-branding/INDEX.md` gap-5 note).

## 1. NETFED — JCW Lunacy → NETFED

- **Source:** JCW LUNACY community 2K26 arena profile by T-MAX (profile data
  only — `JCW LUNACY_.arenaprofile`, SMALL VENUE, NORMAL, menu image 12,
  announcer DISABLED, logo NONE, show MAIN EVENT, 58 fields). **No JCW geometry
  file in hand** (the arenas-free-pack zip on disk is a failed Google Drive
  warning page, not an archive). Built from the 2K26 ring kit + profile data.
- **Target:** NETFED, "GONE VIRAL", `#2980f0`, Warehouse, FourSided 18 ft.
- **Palette:** primary/accent/mat/ropes/trim `#2980f0` / `#2980f0` / `#2c2420` /
  `#2980f0` / `#2980f0`.
- **LogoSwap:** mat → `bannon-branding/netfed/03-mat-centre` (1024×1024);
  apron → `04/05/06` (1024×256); tron → `11-titantron` (1024×512); barricade →
  `14-barricade` (1024×768); stage → `13-stage-ramp` (1024×512).
- **NameSwap:** "JCW LUNACY" → "NETFED"; show "MAIN EVENT" → NetFed event
  booking (no book weekly exists — GAP).
- **TrimSwap:** source trim/LED colour → `#2980f0`.
- **Profile logo field:** NONE (already NONE in the source profile).
- **What is stripped:** JCW / Juggalo Championship Wrestling name and any indie
  branding carried by the source pack. Announcer DISABLED is kept — it fits an
  indie streamed show, not a bug to fix.

## 2. PROVING GROUND — GM Construct → PROVING GROUND

- **Source:** GM CONSTRUCT community 2K26 arena profile (`GM_CONSTRUCT.arenaprofile`,
  SMALL VENUE, NORMAL, menu image 12, announcer MIKE ROME, logo **CURRENT WWE
  LOGO**, show none, variant of slot 670, 58 fields). A construct/template arena,
  not a branded show arena. **No geometry file in hand.** Built from the 2K26 ring
  kit + profile data.
- **Target:** PROVING GROUND, "PROVE IT", `#7f8c8d` (tron `#9aa7a8`), Gym,
  FourSided 20 ft.
- **Palette:** primary/accent/mat/ropes/trim `#7f8c8d` / `#7f8c8d` / `#2c2420` /
  `#7f8c8d` / `#7f8c8d`.
- **LogoSwap:** mat → `bannon-branding/proving/03-mat-centre` (1024×1024);
  apron → `04/05/06` (1024×256); tron → `11-titantron` (1024×512); barricade →
  `14-barricade` (1024×768); stage → `13-stage-ramp` (1024×512).
- **NameSwap:** "GM CONSTRUCT" → "PROVING GROUND".
- **TrimSwap:** source trim/LED colour → `#7f8c8d`.
- **Profile logo field:** CURRENT WWE LOGO → **NONE** on Bannon export (the one
  WWE-logo value in this item; the reskin rule).
- **What is stripped:** the WWE logo field, the "GM Construct" construct name,
  and the MIKE ROME announcer association (announcer is a Bannon-side choice;
  the source announcer is not carried over as canon).

## 3. SANDLOT — Nuketown → SANDLOT (Bannon-original, free only)

- **Source:** NONE. Nuketown is a **paid $10/mo Patreon mod by Prince** (Call of
  Duty map rebuilt as a 2K26 arena). It was **NOT pulled, NOT bought, and no
  Nuketown files are used**. There is no Nuketown profile among the 37 — the
  spec is a fresh Bannon custom on the SMALL VENUE / NORMAL template.
- **Target:** SANDLOT, "BACKYARD WARFARE", `#b8862f` (tron `#8a6a2a`), Backyard,
  FourSided 16 ft (487.7 cm).
- **Palette:** primary/accent/mat/ropes/trim `#b8862f` / `#b8862f` / `#2c2420` /
  `#b8862f` / `#b8862f`.
- **LogoSwap:** blank canvas mat → `bannon-branding/sandlot/03-mat-centre`
  (1024×1024); blank apron → `04/05/06` (1024×256); blank screen →
  `11-titantron` (1024×512); plain guardrail → `14-barricade` (1024×768);
  plain yard → `13-stage-ramp` (1024×512).
- **NameSwap:** "Nuketown (paid mod, not used)" → "SANDLOT" (a label swap only —
  nothing is imported from the mod).
- **TrimSwap:** none → canon accent `#b8862f`.
- **Profile logo field:** NONE.
- **What is stripped:** nothing to strip — this is a Bannon-original outdoor /
  backyard arena (fence, truck, tables, trash can, 2×4, crowbar, chairs) built
  from the 2K26 ring kit + real props in hand. **No Call of Duty branding, no
  Nuketown geometry, no Nuketown files anywhere.** The paid Nuketown mod stays
  on the watchlist, unpulled.

## Verification per arena

- Screenshot before/after (arena catalog harness
  `tools/harness/arena_catalog_capture.cjs`) — NOT yet run; needs a build with
  these specs wired in.
- Grep-check that no WWE/JCW/COD/Nuketown string or logo texture ships in the
  built arena — pending the same wiring step.
- `.arenaprofile` hygiene: logo field NONE on every Bannon export; picker shows
  Bannon preset names only.
