# WAVE-3c CANON — AJ Styles / Ric Flair / The Miz / Karl Anderson

Wave-3c conversion batch (2026-11-21, Hunt C): four community mods
converted through the fixed mcd2glb pipeline, gated 6/6, wired as MAIN
attires. Three are CONFIRMED book characters. The Miz is a NEW character
(Mars 2026-11-21 decision, see below) — not a book character, name TBD.
Mappings from HUNT_LIST.md (#22, #25, #27) as corrected by PR #205.

## AJ Styles → The Phenom (The Shooters)

- **Book character:** The Phenom. Faction: The Shooters. Book 5 Pt 2.
  Manifest: "AJ Styles Archetype".
- **Mod:** NotJulian's 2K25 "AJ STYLES SEPTEMBER 2025" (PWM free, slot 610
  — basemodel made by JOEMASHUPS). Hooded black vest, black/gold P1 tights,
  "1" boot. One attire.
- **Default:** the 2025 look is a PLACEHOLDER. The hunt list's true default
  is 2002–2005 TNA AJ Styles; the 2025 look is the key later attire. When
  a TNA-era model lands, it becomes the default and the 2025 look demotes.

## Ric Flair → Donny Jr.

- **Book character:** Donny "The Wild Card" Slump Jr. (manifest: Donald
  Slump Jr.). Faction: The Administration. Book 6 Pt 2 line 424: "Donny
  Jr. (Ric Flair / Miz Archetype)" — Mars 2026-11-21 overrode the dual:
  Flair IS Donny Jr. alone (Donald Slump Jr.); the Miz half split off to
  a new character in The Saint's group (see below). Book 5 line 8184:
  "blending the entitlement of a political scion with the manic,
  robe-wearing showmanship of the Nature Boy."
- **Mod:** pudabrown's 2K26 "RIC FLAIR '97" (PWM free, slot 127) — 3 robes:
  Clash of the Champions XXXI 1995 (black butterfly robe, red shoes),
  Great American Bash '97 (red sequin-leaf robe, red shoes), Bash at the
  Beach '97 (royal blue sequin robe, black boots).
- **Default:** the '95 Clash robe is a PLACEHOLDER. The hunt list's true
  default is the 1980s NWA Nature Boy robe; the '95–'97
  robes are the key later attires.
- **Split (Mars 2026-11-21):** the Flair/Miz dual is over — Flair is
  Donny Jr. alone. The Miz '09 is now a new character in The Saint's
  group (see below); its wiring moved off Donny Jr. in a follow-up
  commit on this branch.

## The Miz → NEW character in The Saint's group (name TBD)

- **Book character:** none — NEW character, not from the books. Mars
  2026-11-21: split off from Donny Jr. (was the Miz half of the
  Flair/Miz dual). He is one of the outcast city street guys in The
  Saint's group — a rebellious street guy in the city. (The Saint IS
  the CM Punk-based character — not The Savior, who is Judas Messiah /
  Chris Jericho.)
- **Name:** TBD — Mars hasn't picked one. Wired under the working label
  The Miz (canon_name null, status candidate); the rename is a one-line
  change (canon_name + status + bio).
- **Mod:** NicolasSync's 2K25 "THE MIZ '09" (PWM free, slot 218 — reuses
  the 2019 Miz slot). Black sleeveless shirt, red/black/white Miz-logo
  shorts, black elbow pads with red stripes, red/black gloves, black hat
  with red Miz logo. One attire.
- **Default:** the '09 look is this character's default (2006–2010 era).
  (The 2K26 Miz '26 Mega mod is being fetched separately and
  becomes a later attire when it lands.)

## Karl Anderson → Gunner (The Shooters)

- **Book character:** Gunner. Faction: The Shooters. Book 5 Pt 2.
  Manifest: "Karl Anderson Archetype".
- **Mod:** Mark/Rampage's 2K23 "KARL ANDERSON G1 CLIMAX 22" (PWM free,
  slot 686 — reuses Bobby Roode's slot). Black Bullet Club shirt, blue
  trunks, blue Machine Gun kneepads, white wrist tape, white boots. One
  attire. (2K23 .mdl format — converted through the fixed converter's .mdl
  path; see WAVE3C_CONVERSION.md Fix 1.)
- **Default:** the G1 2012 look is a PLACEHOLDER. The hunt list's true
  default is 2014–2016 Bullet Club Anderson; the G1 2012 look is the
  earlier attire. When a Bullet Club-era model lands, it becomes the
  default.
- **Note:** this mod's Anderson is bald (no hair mesh in the source .mdl
  files); the real G1-2012 Anderson had short dark hair. Source-faithful
  as shipped; the Bullet Club-era model should carry hair.

## Status / numbers

Three are status `canon` with null numerology/astrology (book
characters — the manifest has 0,0,0, same as the JOEMASHUPS and wave-2
book characters). The Miz is status `candidate` (canon_name null —
name TBD, Mars's pick).
