# WAVE-2 CANON — Scott Hall / Boogeyman / Ricochet

Wave-2 conversion batch (2026-11-21): three community mods converted through
the fixed mcd2glb pipeline, gated 9/9, wired as MAIN attires. All three are
CONFIRMED book characters — no proposals in this batch. Mappings from
HUNT_LIST.md (#4, #32, #33) as corrected by PR #205.

## Scott Hall → Vato (NWC core, "The Bad Guy")

- **Book character:** Vato. Faction: NWC. Book 6 Pt 2 (NWC), Book 5 Pt 2 +
  Book 6 Pt 1. Manifest: "The Bad Guy / Razor Ramon Archetype".
- **Mod:** Jeb's 2K26 "SCOTT HALL '98 PACK" (PWM free, slot 396) — 7 attires,
  new head sculpt. Default (Wolfpac red/black flame vest + trunks, red boots),
  Lone Wolf (black/white drip vest, "Hall" trunks), NWO (black "The Outsiders"
  photo shirt), Wolfpac Red (red "Hall" trunks), Wolfpac Black (black "Hall"
  trunks), White nWo (white nWo tee, black pants, bandana), Kilt (black nWo
  shirt, kilt, bandana, long hair).
- **Default:** the pack's Default (Wolfpac flames) is a PLACEHOLDER. The hunt
  list's true default is 1992–95 WWF Razor Ramon (gold chains, toothpick,
  vest); the '98 nWo looks are the key later attires. When a Razor Ramon model
  lands, it becomes the default and the Wolfpac default demotes.
- **Note:** all 6 baseModel.mcd files in the pack are byte-identical — the
  "2017" folder label is the modder's working name, not a different body.

## The Boogeyman → Papa Bones ("The Voodoo King")

- **Book character:** Papa Bones. Guards a medallion. Book 6 Pt 2 line 470:
  "Papa Bones (The Voodoo King / Boogeyman Archetype)". NOT in the manifest.
- **Mod:** Breezus's 2K26 "THE BOOGEYMAN '05" (PWM free, slot 970) — the '05
  debut attire (red face paint, black spots, clock pendant). This IS the hunt
  list's DEFAULT era (2005–2007 WWE debut).
- **Gate note:** the Boogeyman's face is painted, not skin-toned, so the
  gate's A2 face skin check is N/A for him (head UVs land on 40% skin — dark
  red paint + black spots). UV orientation is proven by thigh/chest/shin
  (74%/100%/100%) + the render look-check. See verify_gate.py (painted-face
  rule) + WAVE2_CONVERSION.md.

## Ricochet → The Aerialist (dual archetype)

- **Book character:** The Aerialist. Book 6 Pt 2 line 1492: "'The Aerialist'
  (Will Ospreay / Ricochet Archetype)". "The Aerialist is untouchable. He
  uses the ladder like a trampoline." NOT in the manifest.
- **Mod:** j_m_s's 2K25 "RICOCHET PWG ERA" (PWM free, slot 1312 — reuses
  Carmelo Hayes's slot, same slot-reuse pattern as the Edge mod reusing Billy
  Gunn's). This IS the DEFAULT for the Ricochet half (2010s PWG / Lucha
  Underground).
- **FLAGGED for Mars:** one canon character, TWO real-person models — the
  Will Ospreay half (2016–2019 NJPW junior = Ospreay-half default) is still
  to come. Same pattern as The Algorithm (Logan Paul + Austin Theory).
  Ricochet's entry carries canon_name "The Aerialist" now; Ospreay's will
  share it when it lands.

## Status / numbers

All three are status `canon` with null numerology/astrology (book
characters — the manifest has 0,0,0, same as the JOEMASHUPS book characters).
