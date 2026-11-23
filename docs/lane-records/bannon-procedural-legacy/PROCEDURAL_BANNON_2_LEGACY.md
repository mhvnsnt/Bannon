# Procedural Bannon #2 — legacy attire (owner 2026-11-21)

**Order (Mars, 2026-11-21 ~13:20, via the arcade chat):** save the generic
procedural BANNON rig body — the one from the animation proof videos — as a
legacy attire, "procedural Bannon number two", way at the BACK of the attire
list. It must never appear in the game unless the player deliberately chooses
it as an attire.

## Which body

`assets/models/BANNON_repaired.glb` (1,073,172 B; 58 bones, 1 skinned mesh,
13,560 verts — `docs/rig_proof/rig_sweep.json`). Tripo canon BANNON body:
steel mask + blond dreads + vale tudo trunks (`MODEL_LIBRARY` identity note).

Confirmed as the proof-video body three ways:

1. **Pipeline** — the proof renderer loads exactly this file:
   `koc2-vpw2-moveside/anim-side-by-side/work/compose.py:41`
   (`GLB = models/BANNON_repaired.glb`), and `proof_render_v2.py` renders
   BOTH sides of every proof with `compose.GLB`.
2. **Visual** — a frame pulled from `renders/sbs-v2/german-suplex.mp4`
   (@1.0s) shows the same body as `docs/rig_proof/BANNON_repaired.png`:
   brown muscular skin, long blond dreads, black trunks/wristbands/boots.
3. **File** — the GLB is on `muse/web-upgrade` at
   `assets/models/BANNON_repaired.glb` (200, 1,073,172 B, verified live).

## Where it sits

BANNON's attire list (`altsFor('BANNON')`), 9 slots:

| Slot | Attire | Id |
|---|---|---|
| 1 | Default (Attire 1) — `BANNON_rigged.glb` | `null` |
| 2 | Heavyweight | `BANNON_HEAVYWEIGHT` |
| 3 | Muscular | `BANNON_entrance1` |
| 4 | Repaired (`BANNON_repaired.glb`) | `BANNON_ring2` |
| 5 | Muscular Rig28 | `BANNON_entrance2` |
| 6 | Maime · Unhinged | `MAIME` |
| 7 | MDickie Base | `MDICKIE` |
| 8 | Procedural (legacy) — the Three.js continuous body | `PROCEDURAL` |
| **9** | **Procedural Bannon #2** (`BANNON_repaired.glb`) | **`BANNON_PROCEDURAL_2`** |

Slot 9 of 9 — after every real attire AND after the existing procedural
fallback. The attire cycler reaches it only on the 8th click from Default;
one more click wraps back to Default.

## How it works (no new machinery)

- The entry lives in `CHAR_ALT_MODELS.BANNON`, so the existing fight-setup
  path resolves it: `altModelUrl()` → `_altModelUrl` →
  `loadFighterModel(sd, url, 'Attire')` — the GLB loads as an attire, the
  fighter keeps BANNON's name and moves, and `_hideProc()` hides the
  procedural body so nothing renders on top of the model.
- `altsFor()` filters `BANNON_PROCEDURAL_2` OUT of the GLB-attire run and
  appends it after `PROCEDURAL` for BANNON only. Every other character's
  list is byte-identical to before.
- Nothing touches the default path: `CHAR_MODEL_DEFAULTS.BANNON` is still
  `assets/models/BANNON_rigged.glb`, and picking a character still resets
  the attire to Default (`assign()` sets `sel[side+'Alt']=null`). There is
  no random-attire path anywhere in the engine (verified by grep: no
  `Math.random` near any attire/alt code, no `p1Alt`/`p2Alt` assignment
  outside setup/select plumbing).
- The select preview goes through the same resolution (`spawnPreview()`
  builds `MATCH_SETUP` with the chosen alt and calls `startFight()`), so
  the preview shows the real model by default and this body only when the
  last slot is deliberately picked.

## Note: the same GLB already appears mid-list

`BANNON_ring2` ('Repaired', slot 4) already points at
`BANNON_repaired.glb`. It is KEPT — owner LAW: never drop generated
content — and URL duplication is already the pattern in this very list
(`BANNON_muscular_skinned.glb` appears twice: Heavyweight + Muscular).
Slot 4 is the mid-list attire; slot 9 is the deliberate legacy pick. If
Mars wants the mid-list one removed later, that's his call.

## Verification

Harness: `tools/procedural-legacy/harness.cjs` — extracts the real
`CHAR_ALTS` / `CHAR_ALT_MODELS` / `altModelUrl` / `altsFor` code from the
edited HTML files and runs them in Node (no browser). **44/44 PASS, exit 0,
on both `BANNON_v150.html` and `BANNON_v150.src.html`**:

- order exact (9 entries, last = Procedural Bannon #2, glb + correct URL)
- `PROCEDURAL` directly before it (slot 8/9); `Repaired` untouched
- `altModelUrl` resolves the new id; default model untouched
- VIPER / JAGER / a no-alt character unchanged (no `PROCEDURAL_2` anywhere)
- fight-setup simulation: pick loads the GLB as attire, keeps BANNON's
  name/moves, never forces the proc body; Default loads no alt URL;
  `PROCEDURAL` still forces the proc body; Heavyweight still resolves
- cycler simulation: reached only at click 8 (last slot); wraps to Default
- the id occurs exactly 3× per file (entry, filter, tail push); no
  default-path reference

The splice is byte-identical in both HTML files (same edited region,
verified by diff); the only changes vs `muse/web-upgrade` are the two
edits above (+16/−4 lines per file). Gitleaks: no leaks found (diff +
new files scanned). No deletions.

## Owed

In-game verification on the next deploy (pick BANNON, cycle the attire to
the last slot, confirm the proof-video body appears in the preview and in
the fight, and that Default still shows the real model). The harness proves
the wiring; only a live deploy proves the render.
