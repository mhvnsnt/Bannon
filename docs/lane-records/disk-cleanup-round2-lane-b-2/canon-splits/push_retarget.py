#!/usr/bin/env python3
"""Push the canon-splits retarget (new branch + PR vs web-upgrade) and
the #262 follow-up commit (muse/wave3e-huntb), via the Git Data API
(Titan pattern).

NO-SPARSE-COMMIT: the retarget tree is built on the verified
web-upgrade head tree; the head is re-fetched first and the push aborts
if it moved AND any of the 12 base files changed (if the head moved but
all base blobs are unchanged, the same content is rebuilt on the new
base tree). No force. Every blob is verified on origin via the contents
API after the ref update.
"""
import hashlib
import json
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

sys.path.insert(0, "/home/hatch/workspace/bannon-canon-splits/retarget")
from gh import api, TOKEN, REPO, API  # noqa: E402

W = "/home/hatch/workspace/bannon-canon-splits/retarget/"

RETARGET_BRANCH = "muse/canon-splits-retarget"
RETARGET_BASE = "muse/web-upgrade"
# Verified at build time; re-fetched at push time (see main).
EXPECTED_HEAD = "d19aa157eef6cb3e66c883abab7f2dfa6ff58659"
EXPECTED_TREE = "1c597d1b9eb6a4d0b6daa19af4d8038448c1e8d0"

RETARGET_FILES = [
    ("src/data/model_sources.json", "out/model_sources.json"),
    ("BANNON_v150.html", "out/BANNON_v150.html"),
    ("BANNON_v150.src.html", "out/BANNON_v150.src.html"),
    ("tools/models/gen_model_wiring.py", "out/gen_model_wiring.py"),
    ("assets/models/2k26/roster-meta-wave3b.json",
     "out/roster-meta-wave3b.json"),
    ("tools/models/merge_wave3b_models.py", "out/merge_wave3b_models.py"),
    ("docs/model-mapping/WAVE3B_REPORT.md", "out/WAVE3B_REPORT.md"),
    ("assets/moves/moveset_sources.json", "out/moveset_sources.json"),
    ("tools/moves/build_moveset_sources.py", "out/build_moveset_sources.py"),
    ("docs/characters/wave3b/the-aerialist.md", "out/the-aerialist.md"),
    ("docs/characters/wave3b/ricochet.md", "out/ricochet.md"),
    ("docs/characters/wave3b/chyna.md", "out/chyna.md"),
    ("docs/characters/wave3b/WAVE3B_CHARACTERS.md",
     "out/WAVE3B_CHARACTERS.md"),
]

RETARGET_MESSAGE = """Canon splits retarget — Ospreay IS The Aerialist; Ricochet + Chyna stand alone (Mars 2026-11-21)

Retarget of the held #259/#275 split work onto web-upgrade (those PRs
merged mid-lane, 20:00 + 20:07 EST, before the split commits could land).

Mars's orders 2026-11-21 ~19:00-19:01: Ospreay IS The Aerialist;
Ricochet splits out as his own character (canon TBD); Chyna is her own
character (canon TBD); Melissa is Stephanie with a Chyna-type build via
2K26 body morphing.

- src/data/model_sources.json: RICOCHET (5 models, canon 'The
  Aerialist') splits into RICOCHET (canon null, PWG model only,
  Ricochet bio — own character, canon TBD) + OSPREAY (canon 'The
  Aerialist', Ospreay x4, Ospreay bio). osprey_default.glb was
  ORPHANED on web-upgrade (in model_sources, no attire slot — the
  #259 merge gave ring1 to PWG); it is OSPREAY's default + ring1
  again. CHYNA already split by the merge (canon null, candidate,
  split bio) — untouched. 86 -> 87 characters.
- BANNON_v150.html + BANNON_v150.src.html: surgical update with the
  generator's own functions (a full regen reorders 238 lines of
  pre-existing drift + regresses 4 display names — see PR body).
  7 lines out / 8 lines in per file, all Aerialist; brick + heights
  parse to the corrected JSON; node --check matches old exactly.
- tools/models/gen_model_wiring.py: OSPREAY joins NEW_CANON (canon
  char with an imported default needs the explicit row); apply_alts
  prunes rows for characters with no alt entries left (RICOCHET's
  stale Ospreay row); step-1c KeyError guard for NEW_CANON keys not
  in model_sources yet. The brick blank-line quirk was already fixed
  upstream on web-upgrade — no fix needed here.
- assets/moves/moveset_sources.json + tools/moves/build_moveset_sources.py:
  the_aerialist (Ricochet's 2K26 moveset, charId 822) -> ricochet;
  NEW the_aerialist for Ospreay (moveset OWED, 0 moves — nothing
  invented); chyna note -> morph wording. Round-trip verified
  (WAVE3B table reproduces the registry exactly, 10 entries);
  16 wrestlers, 1,244 moves unchanged.
- docs/characters/wave3b/: the-aerialist.md rewritten (Ospreay IS The
  Aerialist); ricochet.md new (own character, canon TBD);
  chyna.md rewritten (own character, canon TBD);
  WAVE3B_CHARACTERS.md counts updated (12 files, 11 wrestlers).
- assets/models/2k26/roster-meta-wave3b.json,
  tools/models/merge_wave3b_models.py, docs/model-mapping/WAVE3B_REPORT.md:
  the same split applied to the merge inputs + report (post-merge
  wording; chyna canon null + candidate + the landed bio, so a
  re-run reproduces the landed block).

No canon names invented: Ricochet's and Chyna's canon names are TBD —
Mars's call — in every file."""

W3E_BRANCH = "muse/wave3e-huntb"
W3E_HEAD = "dab3463cf975181b269e9ea353b3f66709e314cd"
W3E_TREE = "1794482a65a7691afe8d0cc276cec5fc20a68ab8"
W3E_FILES = [
    ("tools/models/merge_wave3e_models.py", "out3e/merge_wave3e_models.py"),
    ("docs/WAVE3E_CANON.md", "out3e/WAVE3E_CANON.md"),
]
W3E_MESSAGE = """Melissa split follow-up — merge_wave3e_models.py docstring + WAVE3E_CANON.md drop the old dual/blend language (Mars 2026-11-21 ~19:01)

Follow-up to dab3463c (Stephanie bio): the merge script's docstring
still said 'Stephanie McMahon + Chyna share ONE book character
(Melissa Kennedy, dual archetype)' and WAVE3E_CANON.md still called
Melissa 'a MIX of Stephanie McMahon and Chyna together' (Mars
~12:48). Both now match the ~19:01 ruling: Melissa IS Stephanie
McMahon with a Chyna-type build via 2K26 body morphing (PR #268);
Chyna is her own character (canon name TBD). Also fixes 'the
Stephanie half' -> 'Stephanie' in the Default bullet.

Doc/comment-only; no converter code touched."""


def git_blob_sha(content_bytes):
    h = hashlib.sha1()
    h.update(f"blob {len(content_bytes)}\0".encode("ascii"))
    h.update(content_bytes)
    return h.hexdigest()


def push_commit(branch, base_head, base_tree, files, message,
                create_branch=False):
    """Create blobs + tree + commit on base_head; create or fast-forward
    the branch ref. Returns the new commit SHA."""
    entries = []
    expected = {}
    for repo_path, local in files:
        content = open(W + local, "rb").read()
        sha = git_blob_sha(content)
        expected[repo_path] = sha
        blob = api("POST", f"/repos/{REPO}/git/blobs",
                   {"content": content.decode("utf-8"), "encoding": "utf-8"})
        assert blob["sha"] == sha, f"blob SHA mismatch for {repo_path}"
        entries.append({"path": repo_path, "mode": "100644",
                        "type": "blob", "sha": blob["sha"]})
        print(f"  blob {repo_path} {blob['sha'][:8]} ({len(content)} B) VERIFIED")

    tree = api("POST", f"/repos/{REPO}/git/trees",
               {"base_tree": base_tree, "tree": entries})
    print(f"  tree {tree['sha']}")
    new_commit = api("POST", f"/repos/{REPO}/git/commits",
                     {"message": message, "tree": tree["sha"],
                      "parents": [base_head]})
    print(f"  commit {new_commit['sha']}")
    if create_branch:
        api("POST", f"/repos/{REPO}/git/refs",
            {"ref": f"refs/heads/{branch}", "sha": new_commit["sha"]})
        print(f"  branch {branch} created at {new_commit['sha'][:8]}")
    else:
        api("PATCH", f"/repos/{REPO}/git/refs/heads/{branch}",
            {"sha": new_commit["sha"], "force": False})
        print(f"  ref {branch} -> {new_commit['sha'][:8]}")

    ok = True
    for repo_path, sha in expected.items():
        q = urllib.parse.quote(repo_path)
        got = api("GET", f"/repos/{REPO}/contents/{q}?ref={branch}")
        match = got.get("sha") == sha
        ok = ok and match
        print(f"  origin {'OK ' if match else 'FAIL'} {repo_path} "
              f"sha {got.get('sha', '?')[:8]}")
    ref2 = api("GET", f"/repos/{REPO}/git/ref/heads/{branch}")
    print(f"  head now: {ref2['object']['sha'][:8]} "
          f"(expected {new_commit['sha'][:8]})")
    if not ok or ref2["object"]["sha"] != new_commit["sha"]:
        raise SystemExit("ORIGIN VERIFICATION FAILED")
    print("  PUSH VERIFIED — all blobs on origin match")
    return new_commit["sha"]


def tree_blobs(tree_sha):
    tree = api("GET", f"/repos/{REPO}/git/trees/{tree_sha}?recursive=1")
    return {t["path"]: t["sha"] for t in tree["tree"] if t["type"] == "blob"}


def main():
    # ---- 1. Retarget: re-fetch web-upgrade head; rebuild on the live
    # base tree if the head moved but all base blobs are unchanged.
    ref = api("GET", f"/repos/{REPO}/git/ref/heads/{RETARGET_BASE}")
    head = ref["object"]["sha"]
    commit = api("GET", f"/repos/{REPO}/git/commits/{head}")
    tree_sha = commit["tree"]["sha"]
    print(f"web-upgrade head {head[:8]} tree {tree_sha[:8]}")
    if head != EXPECTED_HEAD:
        print(f"HEAD MOVED since build ({EXPECTED_HEAD[:8]} -> {head[:8]}); "
              "checking base blobs...")
        old_blobs = tree_blobs(EXPECTED_TREE)
        new_blobs = tree_blobs(tree_sha)
        moved = [p for p, _ in RETARGET_FILES
                 if p != "docs/characters/wave3b/ricochet.md"
                 and old_blobs.get(p) != new_blobs.get(p)]
        if moved:
            raise SystemExit(f"BASE FILES CHANGED on the new head: {moved} "
                             "— aborting, rebuild needed")
        print("  all 12 base blobs unchanged — rebuilding on the new "
              "base tree")
    else:
        assert tree_sha == EXPECTED_TREE
        print("  head/tree match the verified build base")

    print(f"\n== Retarget commit on {RETARGET_BRANCH} ==")
    retarget_sha = push_commit(RETARGET_BRANCH, head, tree_sha,
                               RETARGET_FILES, RETARGET_MESSAGE,
                               create_branch=True)

    # ---- 2. PR vs web-upgrade.
    pr_body = """Retarget of the held Aerialist + Melissa split work (commits A + B from the canon-splits lane) onto current web-upgrade. PRs #259 and #275 merged mid-lane (20:00 + 20:07 EST) before the split commits could land, so this PR applies the same finished, verified work to the merged tree.

Mars's orders 2026-11-21 ~19:00–19:01: Ospreay IS The Aerialist; Ricochet splits out as his own character (canon TBD); Chyna is her own character (canon TBD); Melissa is Stephanie McMahon with a Chyna-type build via 2K26 body morphing.

## What changes

- **Model split** (`src/data/model_sources.json`, 86 → 87 characters): RICOCHET (5 models, canon "The Aerialist") splits into RICOCHET (canon null, PWG model only, Ricochet bio — own character, canon TBD) + OSPREAY (canon "The Aerialist", Ospreay ×4, Ospreay bio). **Orphan fixed:** `osprey_default.glb` was in RICOCHET's `model_sources` but had NO attire slot on web-upgrade (the #259 merge gave ring1 to PWG and dropped it); it is OSPREAY's default + ring1 again — all 4 Ospreay GLBs land on OSPREAY with attire slots. CHYNA was already split by the merge (canon null, candidate, split bio) — untouched.
- **HTMLs** (`BANNON_v150.html` + `BANNON_v150.src.html`): 7 lines out / 8 lines in per file, all Aerialist (brick + heights literals, OSPREAY defaults row, 4 re-keyed library rows, OSPREAY alts row replacing RICOCHET's). **Surgical, not a full regen:** a full `gen_model_wiring.py` run on these HTMLs produces 238 position-mismatched lines of pre-existing reorder drift (the library rows aren't in JSON order — merges appended without regen), regresses 4 display names the merge hand-fixed ("WILL OSPREAY · …" → "RICOCHET · …"), and fixes a stale brick count comment ("23 new characters" → "36"). All pre-existing generator-sync drift, out of scope here — same call the Algorithm lane made (PR #290). The changed lines were computed with the generator's own functions (`brick_js`, `default_row`, `library_row`, `alt_entries`) from the corrected JSON.
- **Generator** (`tools/models/gen_model_wiring.py`): OSPREAY joins NEW_CANON (canon char with an imported default needs the explicit defaults row — without this the next regen would drop it); `apply_alts` prunes rows for characters with no alt entries left (RICOCHET's stale Ospreay row); step-1c KeyError guard for NEW_CANON keys not in `model_sources.json` yet. The held commit A fixed a pre-existing brick blank-line quirk — **no fix needed here: web-upgrade's `apply_brick` already preserves the separator (fixed upstream)**.
- **Registry** (`assets/moves/moveset_sources.json` + `tools/moves/build_moveset_sources.py`): `the_aerialist` (Ricochet's 2K26 moveset, charId 822, 28 moves) → `ricochet`; NEW `the_aerialist` for Ospreay (moveset OWED — 0 moves, nothing invented); `chyna` note → morph wording. 16 wrestlers, 1,244 moves unchanged.
- **Docs** (`docs/characters/wave3b/`): `the-aerialist.md` rewritten (Ospreay IS The Aerialist); `ricochet.md` NEW (own character, canon TBD); `chyna.md` rewritten (own character, canon TBD); `WAVE3B_CHARACTERS.md` counts updated (12 files, 11 wrestlers).
- **Merge inputs + report** (`roster-meta-wave3b.json`, `merge_wave3b_models.py`, `WAVE3B_REPORT.md`): the same split, post-merge wording. Roster-meta's chyna entry now carries canon null + status candidate + the LANDED bio, so a re-run reproduces the landed block.

## Overlap — coordinator, read this

**RICOCHET block: this PR's split supersedes the Algorithm PR's canon-only fix for RICOCHET (same canon outcome) and additionally creates OSPREAY; the coordinator must NOT take a 1-model RICOCHET block from either side (Ospreay models must survive).** PR #290 (Algorithm lane, `muse/canon-split-algorithm`) sets RICOCHET canon → null but keeps all 5 models on RICOCHET with a bio saying the Ospreay models "move to the OSPREAY key via a separate lane" — this PR is that lane. Both PRs agree on RICOCHET's canon (null) and status (canon); merge order either way works, but the merged RICOCHET block must be THIS PR's (PWG only) with OSPREAY alongside it — never #290's 5-model RICOCHET without OSPREAY, and never a 1-model RICOCHET with the Ospreay models dropped. (If #290 merges first, this PR's RICOCHET bio/models diff still applies cleanly on top; if this merges first, #290's RICOCHET hunk conflicts and the coordinator takes this block.)

## Verification

- `model_sources.json`: diff confined to the RICOCHET/OSPREAY span; all other 84 characters byte-identical as parsed JSON; "The Aerialist" appears exactly once (OSPREAY). The only remaining duplicate canon is "The Algorithm" (LOGAN_PAUL + AUSTIN_THEORY) — the sibling lane's split, PR #290, not touched here.
- HTMLs: brick + heights parse to exactly the corrected JSON in both files; RICOCHET keeps 1 library row (PWG), OSPREAY has 4; RICOCHET alts row gone, OSPREAY alts row present (3 non-default Ospreay models); `node --check` matches old exactly (dist rc=0; src rc=1 at line 1411, pre-existing).
- Registry: round-trip verified (corrected WAVE3B table reproduces the corrected registry exactly, 10 entries); render recipe reproduces the original entries byte-exactly; build script `py_compiles`.
- Secrets scan clean (grep-based, 15 files — gitleaks binary not installed on this VM, same as the Titan lane).
- No canon names invented: Ricochet's and Chyna's canon names are TBD — Mars's call — in every file.

## Out of scope / flagged

- The stale brick count comment ("23 new characters", true count 36) and the library/defaults row-order drift are pre-existing generator-sync issues — a generator-sync lane owns them, not this split.
- `WAVE3B_CHARACTERS.md` still says "STAGED, NOT PUSHED" + "PR blocked on the execution-risk flag" — stale (PR #275 is merged); left untouched, same as the Titan lane did.
"""
    pr = api("POST", f"/repos/{REPO}/pulls",
             {"title": "Canon splits retarget — Ospreay IS The Aerialist; "
                       "Ricochet + Chyna stand alone (Mars 2026-11-21)",
              "head": RETARGET_BRANCH, "base": RETARGET_BASE,
              "body": pr_body})
    print(f"\nPR created: #{pr['number']} {pr['html_url']}")

    # ---- 3. #262 follow-up on muse/wave3e-huntb.
    ref3 = api("GET", f"/repos/{REPO}/git/ref/heads/{W3E_BRANCH}")
    head3 = ref3["object"]["sha"]
    if head3 != W3E_HEAD:
        raise SystemExit(f"HEAD MOVED on {W3E_BRANCH}: {head3} != verified "
                         f"{W3E_HEAD} — aborting the follow-up push")
    commit3 = api("GET", f"/repos/{REPO}/git/commits/{head3}")
    if commit3["tree"]["sha"] != W3E_TREE:
        raise SystemExit(f"TREE MISMATCH on {W3E_BRANCH}")
    print(f"\n== #262 follow-up commit on {W3E_BRANCH} "
          f"(head {head3[:8]} verified) ==")
    w3e_sha = push_commit(W3E_BRANCH, head3, W3E_TREE, W3E_FILES,
                          W3E_MESSAGE, create_branch=False)

    print("\n===== DONE =====")
    print(f"retarget commit: {retarget_sha}")
    print(f"retarget PR: #{pr['number']} {pr['html_url']}")
    print(f"#262 follow-up commit: {w3e_sha}")


if __name__ == "__main__":
    main()
