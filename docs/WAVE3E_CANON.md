# WAVE-3e CANON — Jeff Hardy / Lita / Road Dogg / Stephanie McMahon / Triple H

Wave-3e conversion batch (2026-11-21, Hunt B remainder): five community
mods converted through the fixed mcd2glb pipeline, gated 6/6 (both gates),
wired as MAIN attires. All five are CONFIRMED book characters. Mappings
from HUNT_LIST.md (#11, #14, #19, #18, plus the Triple X entry) as
corrected by PR #205.

## Jeff Hardy → Jett Gnarly (The Coven)

- **Book character:** Jett Gnarly. Faction: The Coven. Book 5 Pt 2
  Ch. 55: "He wore neon armbands, baggy pants, and his face was painted
  with phosphorescent roots."
- **Mod:** Smokey's 2K26 "Jeff Hardy RAW '02" (PWM free). Purple hair,
  blue face paint, white tank top, black baggy pants, white slashed arm
  sleeve. One attire. The mod ships in a test slot
  (XXX_Jeff_Hardy_Test, no numbered slot) — wired by name, not slot.
- **Default:** RAW '02 is a PLACEHOLDER default. The hunt list's true
  default is 1999–2001 Team Xtreme; it becomes the default when it lands.
  RAW '02 is the oldest Jeff Hardy in hand.

## Lita → Luna (The Coven)

- **Book character:** Luna. Faction: The Coven. Book 5 Pt 2 Ch. 55:
  "She wore low-rise baggy cargo pants with the straps loose, a mesh
  top, and had bright red hair."
- **Mod:** legitboss11221's 2K25 "Lita June 2, 2001" (PWM free, slot
  707). Bright red hair, baggy cargo pants, thong straps. One attire.
- **Default:** June 2001 IS the true default era (2000–2001 Team
  Xtreme) — NOT a placeholder.

## Road Dogg → The Dogg (The Administration / D-Generation Sex)

- **Book character:** The Dogg. Faction: The Administration /
  D-Generation Sex. Book 6 Pt 2 line 1301: "D-Generation Sex (Nighter,
  X-Kid, Dogg, Ass Man)."
- **Mod:** pudabrown's 2K23 "Road Dogg DX 99" (PWM free, .mdl, slot
  795). Black DX shirt and pants with green/white DX logos, black hat.
  One attire.
- **Default:** DX '99 is a PLACEHOLDER default. The hunt list's true
  default is 1996–1998 (The Roadie → Road Dogg, DX); it becomes the
  default when it lands. DX '99 is the oldest Road Dogg in hand.

## Stephanie McMahon → Melissa Kennedy (The Administration)

- **Book character:** Melissa Kennedy. Faction: The Administration
  (Books 5 Pt 1 + Pt 2, 6 Pt 2). Melissa is a MIX of Stephanie
  McMahon and Chyna together (Mars, 2026-11-21 ~12:48) — solved by
  body-morphing Stephanie with the 2K files' body morphs on the
  in-game model, NOT by making a third character; that morph work is
  the body-morph-unlock lane's, not this PR's. Chyna stays her OWN
  separate character (name TBD — Mars's call). This PR wires the
  Stephanie model as Melissa Kennedy.
- **Mods:** legitboss11221's 2K25 "Stephanie McMahon RAW March 25,
  2002" (PWM free, slot 147) is the default — black top, black arm
  bands, knee pads and boots. AlcLegacy's 2K24 "Stephanie McMahon
  2018" (WM16 pack, .mdl, slot 147) is the later attire — maroon
  halter top, black flared pants.
- **Default:** 2002 is the default (oldest Stephanie in hand). The hunt
  list's true default for the Stephanie half is 1999–2001.

## Triple H → Triple X / Lars Van Horn (The Administration / D-Generation Sex)

- **Book character:** Triple X / Lars Van Horn. Faction: The
  Administration / D-Generation Sex.
- **Mod:** AlcLegacy's 2K24 "Triple H Night of Champions 2008" (WM16
  pack, PWM free, .mdl, slot 418). Bare chest, black trunks with the
  silver HHH logo, elbow pads, white wrist tape, knee pads and boots.
  One attire.
- **Default:** NOC 2008 is the default ON THIS BRANCH ONLY — Triple H
  already has a roster entry with an existing default on another
  unmerged branch. At merge time his existing default stays and NOC
  2008 becomes an additional attire; the merge never demotes it (see
  WAVE3E_CONVERSION.md).

## Status / numbers

All five are status `canon` with null numerology/astrology (book
characters — the manifest has 0,0,0, same as the JOEMASHUPS and
wave-2/3a/3c/3g book characters).
