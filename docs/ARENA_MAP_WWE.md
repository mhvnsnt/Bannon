# Bannon arenas → WWE arenas: the mapping

Plain-language version: Bannon's arenas are getting real. The old procedural
ring is archived (`archive/procedural-legacy/`), and the real WWE arena assets
arrive later from the Steam downloads. This doc is the map that says which WWE
arena drops into which Bannon slot — so when the assets land, everyone knows
where they go.

## What Bannon actually has today

Bannon does not have a list of named venues. What it has is **one ring with
three themes**, plus a few special stages. The three themes come from the
game's own arena switch (`arenaIdx` in the web engine, `EBannonRingTheme` in
`unreal/Source/BannonCore/Public/BannonArena.h`):

- **Fire** — the default arena (arenaIdx 0). Orange-red accent `#ff4500`,
  floor `#2a1a14`, deck `#26262e`, chrome posts `#888894`, mat `#2c2420`,
  BANNON center logo on the mat.
- **Cold** — the blue variant (arenaIdx 1). Blue accent `#00bbff`, mat `#1e2830`.
- **Void** — the purple variant (arenaIdx 2). Purple accent `#9966ff`, mat `#0c0a18`.

Plus:

- **God Within open stage** — no ring at all, an open stage with a soft outer
  wall (`EBannonArenaMode::Open`). The roam-mode hub (`docs/GOD_WITHIN_mode.md`).
- **Backyard / Hardcore** — a mode with low-budget, environment-first arena
  rules (`MANIFEST.md`). Not a named venue — a style of show.
- **Stick Up entrance stage** — entrance dressing (pink LED pillars, tron,
  ramp) from `stages/stickup-entrance-arena/arena.ts`. Stage pieces, not a
  full venue.
- **King's Road Gold** — a mat preset in the arena creator, not an arena.
  Same for Canvas Noir, Madison Square Blue, and Metallic Mech Grid — those
  are mat styles.

## The mapping

**Honest note first:** nothing in Bannon's docs or code says any Bannon arena
was based on a specific WWE arena. There is no written record of "Fire was
based on X". The only WWE-adjacent name anywhere in the arena code is the
"Madison Square Blue" mat color — a nod in a color name, not a mapping. So
every WWE row below is **unconfirmed — needs Mars's call**. The "suggested
slot" column is a suggestion for what kind of WWE venue would fit that Bannon
slot — it is not evidence, and Mars decides.

| Bannon arena | WWE arena it maps to | What the WWE arena fills (slot) | Reskin note — what makes it Bannon's, not WWE's | Confidence |
|---|---|---|---|---|
| Fire — Bannon home arena (default) | unconfirmed — needs Mars's call | Suggested slot: the flagship weekly show arena (a RAW-scale venue — big stage, big tron). | Keep the fire look: orange-red `#ff4500` accent, dark mat `#2c2420`, BANNON center mat logo, fire floor tones. The WWE branding comes off; the Bannon branding goes on. | Low — no evidence in repo; Mars decides |
| Cold | unconfirmed — needs Mars's call | Suggested slot: the second weekly show arena (a SmackDown-scale venue). | Same ring, cold blue `#00bbff` accent. BANNON branding throughout. | Low — no evidence in repo; Mars decides |
| Void | unconfirmed — needs Mars's call | Suggested slot: the big-event / pay-per-view arena (a WrestleMania-scale venue — stadium-scale stage and entrance). | Deep purple `#9966ff` accent, dark floor, full pyro. BANNON branding throughout. | Low — no evidence in repo; Mars decides |
| God Within open stage | unconfirmed — needs Mars's call | No WWE equivalent — WWE arenas are rings; this is an open stage with no ring. Suggested: leave it Bannon-only; no WWE arena drops in here. | Nothing to reskin from — this one is Bannon's own from the start. | Low — no evidence in repo; Mars decides |
| Backyard / Hardcore | unconfirmed — needs Mars's call | Suggested slot: the small, rowdy, extreme venue (an ECW-style venue in spirit — bare bones, loud crowd). | Keep it rough: wooden fence barricades, no ramp, no pyro. Bannon's own backyard, not a copy of anyone else's. | Low — no evidence in repo; Mars decides |
| Stick Up entrance stage | unconfirmed — needs Mars's call | Not a venue — maps to entrance/stage pieces (tron, LED pillars, ramp), not to a whole arena. | Keep the hot pink `#ff2d95` LED look. The pieces drop into any Bannon arena's entrance. | Low — no evidence in repo; Mars decides |

## Approved rebrands — gap list item 5 (APPROVED 2026-11-22, free-only)

Owner approval 2026-11-22 (gap list item 5 in the branded-rings rebrand
notes): the three community-mod parallels below are approved as Bannon
canon rebrands. None of the three sources is WWE and none is from the
books — they are community 2K26 mod packs (JCW Lunacy, GM Construct) and
a paid community arena (Nuketown). **Free-only: do not pay for anything.**
Nuketown's paid source was NOT pulled; Sandlot is a free-only
Bannon-original equivalent. Targets live in `src/data/arena_reskin.ts`
(`BANNON_ARENA_TARGETS`: `netfed`, `proving`, `sandlot`).

| Branded source | → Bannon canon brand | Ring | Palette / tagline |
|---|---|---|---|
| JCW Lunacy (T-MAX community 2K26 mod pack) | **NETFED** | 18 ft | Accent `#2980f0` — GONE VIRAL. NETFED parallel is "GCW/internet indies — chaotic spot-fests"; announcer DISABLED fits an indie show. |
| GM Construct (community 2K26 mod pack) | **PROVING GROUND** | 20 ft | Accent `#7f8c8d` — PROVE IT. A construct/template arena, not a branded show arena. |
| Nuketown (Prince, Call of Duty map) | **SANDLOT** | 16 ft | Accent `#b8862f` — BACKYARD WARFARE. Paid source ($10/mo Patreon) NOT pulled; free-only Bannon-original equivalent. |

## Things that are NOT arena mappings

- **The company palettes** (`tools/generative/world/ring_variants.py`: HOUSE
  plus COMPANY_01–06) are placeholder color slots, not arenas. The owner's
  palettes for the 6 canon companies are still pending — no names or colors
  have been invented for them, and none are invented here.
- **The PPV shows** (Genesis, Bloodbath, Apex Predator, God Within in
  `src/lib/storyEngine.ts`) are show names, not venues. A show can run in any
  arena.
- **The promotions** (AWE + JPCW in `docs/SURROUNDING_GAME.md`) are
  companies, not venues.

## The reskin pipeline — reskinning is a step in the creator, not an afterthought

When a WWE arena asset lands, it goes through the reskin step before it ever
reaches a match. The pipeline lives in `src/data/arena_reskin.ts`, and the
arena creator has a Reskin panel that runs it:

1. **Pick the source** — which WWE arena this started from (a slot from the
   WWE list: RAW, SmackDown, NXT, WrestleMania, SummerSlam, Royal Rumble,
   Madison Square Garden, ECW-style).
2. **Pick the target** — which Bannon arena it becomes (Fire, Cold, Void,
   God Within, Backyard, Stick Up).
3. **Set the Bannon palette** — main color, accent, mat, ropes, trim. The
   default is Bannon's house palette (the Fire theme).
4. **Swap the names** — the WWE name becomes the Bannon name.
5. **Swap the logos** — the WWE logos come off the mat, apron, tron,
   barricade, and stage; Bannon logos (uploaded in the creator) go on.
6. **Swap the trim and decals** — banners, ring-post dressing, decals.
7. **Preview the plan, then apply it.** The plan is a `ReskinPlan` — a
   recipe. `applyReskinPlan()` is a pure function: settings in, new settings
   out, original untouched. The arena remembers what it was reskinned from,
   so the history is never lost.

The rule is simple: **nothing ships looking like WWE.** A WWE arena asset is
raw material. What the player sees is a Bannon arena.

## Status

The actual WWE arena assets come later from the Steam downloads on the Oracle
VM; this mapping is what they drop into. Until they land, the Reskin panel's
WWE slots are venue types, not usable assets — a slot only becomes usable
once its asset is actually in the repo.

## Reference material already in the repo (2026-11-19 full pull)

- **WrestleMania XIX arenas** (`assets/stages/wmxix/`, `docs/WMXIX-ARENAS.md`):
  40 OBJ point clouds (0 faces — not playable stages) + 1,167 PNG textures
  (aprons, mats, trons, barricades). Identities are "likely", unconfirmed.
  `ring.obj` is the first facing target. The textures are reskin reference:
  they show what a WWE arena's dressing looks like, and the reskin pipeline
  strips the WWE logos before anything ships.
- **Urban Reign stages** (`assets/moves/urban-reign/stages/`): 7 decoded
  brawl arenas (back-alley / bar / rooftop / Chinatown / junkyard). These
  fit the Backyard / brawl slot, not the WWE ring slots (D6, Mars's call).
