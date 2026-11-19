# Promo & Cinematic Kit: inputs for Bannon (Off The Top Rope)

This repo's characters can go through the **Promo & Cinematic Kit** in money-machine-hq: [https://github.com/mhvnsnt/money-machine-hq/tree/main/tracks/promo-cinematic-kit](https://github.com/mhvnsnt/money-machine-hq/tree/main/tracks/promo-cinematic-kit) (worked example: [How El Toro de Oro was made](https://github.com/mhvnsnt/money-machine-hq/tree/main/tracks/promo-cinematic-kit/HOW-EL-TORO-WAS-MADE.md)). It makes **character promos and commercials, FMV-style intros, in-game cutscenes (pre-rendered or real-time), Titantron loops and trailers.**

## The pipeline, in short
1. **Rig check:** a rigged GLB → run this game's skin-weight/bind repair → probe sheet. Don't animate a broken or unrigged mesh.
2. **Shot list:** pick a template (`shot-templates/` in the kit) and time every shot to the second.
3. **Music** is written to the cut times (seeded, -14 LUFS, true peak ≤ -1 dBTP), or the owner's own track.
4. **Render:** headless fixed-frame Three.js/React-Three-Fiber + Playwright (no foot sliding: walk speed matched to the clip).
5. **Graphics:** cards and lower thirds drawn in code (Pillow + OFL fonts). **Every word comes from the canon file.** Gaps are labelled PLACEHOLDER.
| Input | Where |
|---|---|
| Rigged character GLBs | El Toro de Oro (`EL_TORO_DE_ORO.glb`, 58 bones) and the Bannon cast models, including Muse's 46 repaired models. **Note:** these and the rest of the game are not on `main` right now (see below). |
| Canon / lore file | `canon/00_cast_and_world.md`. **Every on-screen word comes from here.** It was the source for the El Toro de Oro sample. |
| Environments | The game's ring/arena scene (the El Toro sample used the game's ring + ring light) |

**⚠ Heads-up for the owner:** commit `d971e337` ("Archive Google Drive folders…", merged in PR #63 on Oct 12) **removed 299 files from `main`**, including `canon/00_cast_and_world.md` and the game source. The files still exist in history (for example on `Branch-2` and at commit `23e3a9d`), so nothing is lost. Until `main` is restored, take the inputs from there.

**Note:** El Toro de Oro is the kit's worked example. Its Titantron template is the proven one.

## Rules
- Use only original or commercially licensed characters, environments and motion in anything released or sold. Studied or teardown material is never a promo input.
- Never invent canon, and never generate a new face for an existing character. Use the owner's own voice only, never a cloned voice.
