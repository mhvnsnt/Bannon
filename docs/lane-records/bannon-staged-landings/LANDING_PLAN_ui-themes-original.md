# LANDING PLAN — UI/HUD/Menu Pull Program (theme system v2)

**Status:** STAGED, NOT PUSHED. The execution-risk flag fired at the
`git fetch` step (2026-11-20 ~15:25 EST), so all git work STOPPED per the
brief. Nothing was committed, branched, or pushed. Everything below is ready
to land the moment the flag clears / Mars gives the go-ahead.

**Staged payload:** `~/workspace/bannon-ui-pull/repo-files/` (96 KB, 5 files)
— SHA-256-verified identical to the final workdir files (checked 2026-11-20
~15:30).

## What lands

| File (repo path) | Action | SHA-256 (first 12) | Notes |
|---|---|---|---|
| `tools/frontend/bricks/BANNON_UI_THEMES.js` | ADD | `3a1765cbc388` | The brick. Canonical source. 565 lines, `node --check` clean. 7 themes. |
| `tools/frontend/inject_ui_themes.py` | ADD | `19ce1e29722b` | Injector (same pattern as `inject_2k26_ui.py`). Idempotent, `node --check` first. Brick goes last, after the 2K26 UI brick. |
| `assets/ui/themes/nomercy/menubg_main.png` | ADD | `f9e62d77ba75` | Real No Mercy main-menu texture (menubg_44B4), 21,720 B. Same-origin (COEP). |
| `docs/UI_THEMES.md` | ADD | — | Theme system docs: how it works, the 7 themes, presentation standard, how to add a theme, roadmap. |
| `docs/UI_PULL_INVENTORY.md` | ADD | `5617cdaa7a97` | Full per-game inventory (copy of workdir `INVENTORY.md`). |
| `BANNON_v150.html` | MODIFY | — | Produced by running the injector in the repo clone (brick block inserted after the final `</script>`). |
| `BANNON_v150.src.html` | MODIFY | — | Same, via the injector. |

**Total commit:** 5 new files + 2 injected HTML files. No other files touched.

## Base + branch

- **Base:** `muse/web-upgrade` (observed HEAD `2bf2c80ef78430da48fb801d4ad70f38714be147`
  on 2026-11-20 ~15:25 — RE-VERIFY at landing time, do not trust this SHA blind).
- **Branch:** `muse/ui-themes` (new, cut from `origin/muse/web-upgrade`).
- **PR:** `muse/ui-themes` → `muse/web-upgrade`. NO MERGE (Mars reviews first).
- **Why this base:** the UI THEMES brick is runtime-independent of the 2K26 UI
  brick (it makes no reference to `window.BANNON_2K26_UI`) — the `2k26` theme
  palette is self-contained in the registry. It composes with PR #170 whenever
  both land; brick order (2K26_UI then UI_THEMES) is set by injection sequence
  and nothing breaks if it flips. Do NOT stack on `muse/2k26-ui` — that would
  drag PR #170's diff into this PR.

## Landing steps (in order)

1. **Clone state.** The integration clone is `~/workspace/bannon-upgrade/`
   (currently on `muse/playability-phone`, clean). `git fetch origin
   muse/web-upgrade`, then `git checkout -b muse/ui-themes
   origin/muse/web-upgrade`.
2. **Sparse checkout.** The clone is SPARSE. `/assets/ui/` is NOT in the
   sparse list — run `git sparse-checkout add /assets/ui/` BEFORE copying the
   asset in, or the asset file will not be visible to git. (`/tools/`,
   `/docs/`, `/BANNON_v150.html`, `/BANNON_v150.src.html` are already in the
   sparse list.)
3. **Copy the payload.** Copy the 5 files from
   `~/workspace/bannon-ui-pull/repo-files/` to the same relative paths in the
   clone. Verify SHA-256s match the table above.
4. **Inject.** From the repo root: `python3 tools/frontend/inject_ui_themes.py`.
   It runs `node --check` on the brick first and injects into BOTH html files.
   Verify: `grep -c "BANNON_UI_THEMES" BANNON_v150.html BANNON_v150.src.html`
   (expect 1 BEGIN marker + 1 END marker per file, plus the brick's own
   references).
5. **Anti-clobber + NO-SPARSE-COMMIT checks (repo AGENTS.md laws — mandatory).**
   - `git status` + `git diff --stat` BEFORE any add. Read them.
   - Add ONLY the 7 intended files, by exact path. NEVER `git add -A` /
     `git commit -a` in this tree.
   - `git diff --cached --stat` + `git diff --cached --name-status`: expect
     exactly 5× `A` + 2× `M`, ZERO `D`. Any deletion = STOP.
   - NO-SPARSE-COMMIT law: verify the working tree against the branch's real
     tree (diff the root listing, or compare tree SHAs). If the trees don't
     match beyond the 7 intended files, STOP and build the commit via the
     Git Data API from verified tree SHAs instead (law §3; gotcha §4: `gh
     api` `-f content=@file` does NOT expand `@file` for the blobs API —
     base64 explicitly with `"encoding": "base64"`).
6. **gitleaks.** Run gitleaks on the staged tree before pushing. The payload
   contains no secrets (verified by inspection: brick + injector + PNG +
   docs), but the scan is mandatory.
7. **Commit.** Message: `UI themes v2: 7 swappable game themes (2K26, No Mercy,
   KoC2, WM2008, WEncore, Hard Time, Tekken 7) + picker + accessibility`.
8. **Push** `muse/ui-themes` (PAT via `~/.git-credentials-bannon` as usual).
9. **Open the PR** vs `muse/web-upgrade` with the body below. Do NOT merge.

## PR body (suggested)

```
UI themes v2 — every game's look, swappable (7 themes)

Mars's directive (2026-11-20): pull every game's menus/HUDs/UIs into Bannon
and make them swappable. This lands the theme system + the first 7 themes,
each grounded in the real game (no generic/procedural UI).

Themes: WWE 2K26, WWF No Mercy (real menu texture from the ROM), King of
Colosseum II (palette sampled from real screenshots), Wrestling MPire 2008,
Wrestling Encore (no health bars — the real game has none), Hard Time,
Tekken 7 (measured from the real extraction).

- Two slots, mix and match: MENU theme + HUD theme picked independently.
- Picker overlay (play menu tile + pause menu button), never during a match.
- Accessibility: high contrast, large text, reduce motion — compose with any theme.
- Persistence (localStorage) + BANNON_UI_THEME message to the parent frame.
- Kill switch: window.BANNON_UI_THEMES.enabled = false.

Proof: 15 screenshots (7 menus + picker + 7 live-fight HUDs), all look-checked
against the real games; side-by-sides for No Mercy / KoC2 / 2K26. Full
inventory + pull list + roadmap in docs/UI_PULL_INVENTORY.md.

The brick is runtime-independent of PR #170's 2K26 UI brick and composes with
it whenever both land.
```

## Verification already done (this session — no re-verification needed)

- Brick passes `node --check` (v2 final, incl. stamina-bar fixes).
- 15 screenshots captured live in Bannon (test root = `muse/playability-phone`
  base + 2K26 UI brick + UI THEMES brick), 0 page errors across all runs:
  `~/workspace/bannon-ui-pull/evidence/` — `menu-<theme>.png` × 7,
  `picker.png`, `hud-<theme>.png` × 7.
- Every screenshot look-checked against the real game by the lane agent:
  15/15 PASS (No Mercy title readability + WEncore/Tekken 7 stamina-bar fixes
  applied and re-verified in a HUD-only re-capture).
- Side-by-sides: `evidence/sbs/sbs-nomercy-menu.png`,
  `evidence/sbs/sbs-koc2-menu.png`, `evidence/sbs/sbs-2k26-menu.png`.
- v1 evidence archived at `evidence/v1/`.

## Known limits (honest, for the PR / Mars)

- KoC2 HUD is PROVISIONAL — no in-match KoC2 HUD screenshot exists locally;
  it uses the AKI layout + KoC2 palette. The Tier 1 pull (PCSX2 HUD capture +
  TIM2 extraction) closes it.
- WM2008 / Hard Time fonts are substituted (Comic Book Normal, Kristen ITC
  are game-bundled TTFs not in hand). Noted in the brick + docs.
- MDickie menu-box art is recreated in CSS, not the real `Menu01-08.png`
  pixels (zero image assets in the released source tree).
- VPW2 / Fire Pro / Def Jam / the rest are NOT in this PR — they are v3+ per
  the roadmap in `docs/UI_PULL_INVENTORY.md` (each needs its pull first).
