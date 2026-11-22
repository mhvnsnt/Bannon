# LANDING instructions — pull lane E (hair / cloth / texture)

The lane was flag-blocked from all git operations (see PULL.md), so this
package was NOT branched, committed, or PR'd. The coordinator (or a lane
with a clean git path) lands it with the steps below.

## Package

Workdir: `~/workspace/bannon-pullin-all/pull-hair-texture/package/`
(2 files, repo-relative paths, 108,376 bytes total)

| Repo path | Bytes | sha256 |
|---|---|---|
| `tools/bricks-2k26/BANNON_CUSTOMIZE_HAIR_TEXTURE.html` | 96,291 | `6d7652574e2aaa80d5c7da7ea447d5869ff1875a8a2e8308f9126ea607a4261f` |
| `tools/bricks-2k26/BANNON_CUSTOMIZE_HAIR_TEXTURE.md` | 12,085 | `742ae19b6669301593fadf4267be1cc4756d63154b88aff406763207c89e510a` |

Verify hashes after copying, before committing.

## Steps

1. Branch from `muse/web-upgrade` (Bannon repo):
   `muse/pullin-hair-texture` (suggested name).
2. Copy the two files to `tools/bricks-2k26/` (ADD ONLY — no other
   changes; per the anti-clobber laws, read `git status` + the diff stat
   before committing and confirm the diff is exactly these 2 additions,
   0 deletions).
3. Run **gitleaks** before push (the lane could not run it — no git
   access). The brick contains no credentials by inspection.
4. Syntax-check the brick once more after copy:
   `python3 -c` extract `<script>…</script>` → `node --check`.
   (Was clean at handoff; re-verify — cheap.)
5. Commit (message names the additions; no deletions to name) and push.
   No force-push, no rebase of pushed work.
6. Open the PR vs `muse/web-upgrade`. Suggested title:
   **"Pull-in E: hair/cloth/texture — VRM spring bones + texture-customizer + GroomLab cards"**
   Body: point at the brick .md for the interface; note the engine gap
   (v1.1.0 consults face/body providers only — the arcade calls
   `HT.hair.listHair/applyHair` directly until the engine consults
   `'hair'`); note HairDeck blocked on GPU.
7. Verify every blob on origin after push (per lane rules).
8. Notify: pull-in coordinator (STATE.md), customization lane (engine
   `'hair'` provider consult gap), arcade side (EDIT screens call the
   direct API; `mountEditor` is the embeddable texture editor).

## Dependencies / ordering

- The brick works standalone (no-ops honestly without the engine), but
  its value lands with the CUSTOMIZE engine v1.1.0, which is itself
  still unlanded (no branch/PR at lane time — the customization lane
  owns that landing). Either order works; load the hair brick AFTER
  `BANNON_CUSTOMIZE.html`, or call `BANNON_HAIR_TEXTURE.tryRegister()`
  after the engine loads.
- No other pull-in lane's files are touched; no conflicts expected
  (2 new files under `tools/bricks-2k26/`).

## Evidence (not landed)

- Node harness: `proof/harness.js` → 56/56 (`proof/harness.log`).
- Browser proof: `proof/proof.html` + Playwright → 16/16, screenshot
  `renders/proof-page.png` (eye-checked).
- Source snapshots + specs: `sources/`.
