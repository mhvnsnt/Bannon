# UNLOCK — what 2K26 locks down that Bannon unlocks

Mars's directive (2026-11-20 ~22:22): in Bannon, **every model is editable**
— face morph, body morph, hairstyles, facial hair, attire parts — even the
in-game models 2K26 locks down. This doc names exactly what 2K26 locks and
how Bannon unlocks each one. The live table is in
`tools/bricks-2k26/BANNON_2K26_CREATION.html` (UNLOCKS); the readable
record is `assets/creation/wwe2k26-creation-unlock.json`.

## The locks (grounded in community evidence)

| # | What | 2K26 | Evidence |
|---|------|------|----------|
| 1 | Hairstyle on a stock superstar | **LOCKED** — base-game superstar models cannot have hairstyles edited, only created characters via mods or CC | Facebook thread (Oba Femi hair, 2026-02-26) |
| 2 | Face morph on a stock superstar | **LOCKED** — face editing is CAW-only | 2K26 patch 1.07 notes: CAS Face/Body menus exist for CAWs only |
| 3 | Body morph on a stock superstar | **LOCKED** — height/weight/body locked | PC trainer (codesprince.com, 2026-03-19) exists precisely to bypass it |
| 4 | Attire parts on a stock superstar | **LOCKED** — stock attires are fixed sets | 2K26 attire editing is a CAW feature |
| 5 | Facial hair on a stock superstar | **LOCKED** — goatee/mustache/sideburns are CAW-only categories | GOATEE / MUSTACHE / SIDEBURNS are CAW-only jtable categories |
| 6 | Gender / NPC / attribute edits | **LOCKED** | PC trainer exists precisely because the game locks height/gender/NPCs/attributes |

## The unlocks (wired in `BANNON_2K26_CREATION`)

| # | What | Bannon | How (real engine hook) |
|---|------|--------|------------------------|
| 1 | Hairstyle | **UNLOCKED** | `applyHair` + 31-style cycler (`HAIR_LIST`) on any bound model; two-tone supported |
| 2 | Face morph | **UNLOCKED** | GNM Face Lab (`openGnmFace`) opens on any charKey — 38 morph axes, saved per character |
| 3 | Body morph | **UNLOCKED** | DNA shape keys + 12 morph sliders incl. the 6 NEW ones (back, buttocks, armsUpper, armsLower, legsUpper, legsLower), restyled live via `restyleFighter`, saved via `BANNON_DNA.save` |
| 4 | Attire parts | **UNLOCKED** | Attire slots (ring1/ring2/entrance1/entrance2 per character) + attire cycler (`ATTIRE_LIST`) + DNA palette, on any bound model |
| 5 | Facial hair | **UNLOCKED** | Beard GLB parts where a character has them (e.g. JAGER beard attires) + Face Lab morphs. Part-level picks (goatee/mustache/sideburns styles) need the jtable part names — pending the decode |
| 6 | Gender / NPC / attributes | **UNLOCKED** | DNA base (male/female) + spec + AI DNA profile on any model |

## How the unlock works (the mechanism)

1. **Bind any model** — `bindEditTarget(name)` binds real identity +
   moveset + GLB for any roster name (stock, community mod, or ours).
   Fallback: `MATCH_SETUP.p1Name` + `__cawEditTarget`.
2. **Sculpt editor** — the CAW front door's own `startEditor` path
   (`#cawBtn` click, else `openModelLab`) opens body + attire editing
   on the bound fighter.
3. **Face Lab** — `openGnmFace(charKey)` opens the 38-axis face studio
   on any character key. It was never CAW-gated — the brick just routes
   every model to it.
4. **Hair** — `applyHair(fighter, style, color)` + the 31-style list.
5. **Save** — `BANNON_DNA.save(name, fighter)` persists the whole recipe
   (shape + spec + model URL + GNM face). Stock models edit in place and
   save as DNA recipes — nothing needs a CAW slot.

## Honest limits

- **GLB morph-target coverage:** the 6 new sliders write DNA shape keys
  on every model, but a GLB only morphs where its own morph-target set
  has a matching target. The procedural body morphs everywhere. The 2K26
  universal-rig morph mapping is a follow-up.
- **Part-level picks** (individual hairstyles by 2K26 name, individual
  attire pieces, facial-hair styles) need the jtable part names — pending
  the FlatBuffers decode (`tools/caw2k26/decode_jtables.py`, pending
  approval). The categories + Bannon mappings are landed; the part lists
  are not decoded yet.
- **No model GLBs are wired in by this PR.** The 119 flipped-UV GLBs
  flagged by the render-fix lane (PR #198) stay out until the
  re-conversion lane lands them. Models are referenced by ID/path only.
