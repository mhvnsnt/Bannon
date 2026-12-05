#!/usr/bin/env python3
"""Push the audit-591 roster+movesets lane as a PR via the GitHub Data API.

Steps: re-check base head + file SHAs (abort if the base moved since fetch),
create blobs, build tree, commit, branch, PR, verify blobs on origin.
Requires GH_TOKEN in the environment.
"""
import base64
import hashlib
import json
import os
import subprocess
import sys

WD = "/home/hatch/workspace/bannon-working-game/audit-roster/"
REPO = "mhvnsnt/Bannon"
BASE_BRANCH = "muse/web-upgrade"
NEW_BRANCH = "muse/audit-roster-591"
BASE_HEAD = "3e65f2ab738e2092cc42db92bf7c7c60ca4258ad"

FILES = [
    ("src/data/model_sources.json", "new_model_sources.json"),
    ("src/data/roster.json", "new_roster.json"),
    ("assets/moves/moveset_2k26_index.json", "new_moveset_2k26_index.json"),
    ("assets/moves/moveset_priority.json", "new_moveset_priority.json"),
    ("assets/moves/roster_movesets.json", "new_roster_movesets.json"),
    ("BANNON_v150.html", "new_BANNON_v150.html"),
    ("BANNON_v150.src.html", "new_BANNON_v150.src.html"),
]
CURMAP = {
    "src/data/model_sources.json": "current_model_sources.json",
    "src/data/roster.json": "current_roster.json",
    "assets/moves/moveset_2k26_index.json": "current_moveset_2k26_index.json",
    "assets/moves/moveset_priority.json": "current_moveset_priority.json",
    "assets/moves/roster_movesets.json": "current_roster_movesets.json",
    "BANNON_v150.html": "current_BANNON_v150.html",
    "BANNON_v150.src.html": "current_BANNON_v150.src.html",
}

COMMIT_MSG = """Roster + movesets for all 591 audit people (2K26 model audit wave 1)

Every one of the 591 audit people is now selectable as a fighter: 587
distinct fighters (4 audit entries fold onto existing fighters, see below).
Models come later -- 894 of 936 models are Tier-4 gated -- so model-less
characters fight on the shared archetype body with a stand-in look, and
their bios say so plainly. When the real model lands it becomes the
default and the stand-in moves to last.

  model_sources.json: 222 -> 722 characters (+500: 496 candidates, 4 canon)
  roster.json: 82 -> 650 entries (+568)
  moveset_2k26_index.json: 37 -> 498 characters (+461), charIds 55 -> 573
  moveset_priority.json: 295 -> 756 characters (+461)
  roster_movesets.json: 127 -> 689 sets (+562), assignments 77,952 -> 450,209
  BANNON_v150.html + .src.html: BANNON_MODEL_SOURCES brick ONLY (spliced
    with gen_model_wiring.py's own apply_brick; everything outside the brick
    is byte-identical -- the pre-existing library/defaults order drift is
    deliberately NOT in this PR).

Fighter keys: the moveset-set key is the key under which the fighter
appears in MOVESET_DB at runtime (canon key when the ms key is an alias
target and the canon key is a static fighter, else the ms key). All 13
alias-static-canon fighters already had sets; all 562 new sets are under
ms keys.

Folds (multiple audit people, one fighter -- no new entries for the
folded person):
  Eddie Guerrero (118) + Brock Lesnar (343) -> FINXSSE (Mars's blend;
    ruling still open, no separate Eddie/Brock fighters)
  Undertaker (103) + New Jack (1349) -> CAIN_ELIAS (canon-audit hybrid)
  Mick Foley (144) + Cactus Jack (245) -> CACTUS_JACK (Jack Slade)
  Booker T (108) + Booker T Announcer (1455) -> BOOKER_T (1455 has no
    moveset; its Bannon number 925 dangles unused)

Canon names are Mars's call only: canon_name stays null for the new 529.
Four canon people needed NEW model_sources entries and carry Mars-approved
names from the 481 list / the repo's own index: Behemoth (Andre), Low
Rider (D'Lo Brown), The Phoenix (Rey Fenix), Guy Hate (Dude Love).
Nakamura (630, audit label 'Shinsuke') resolves to the existing
SHINSUKE_NAKAMURA entry (canon Hamlet True) -- no duplicate fighter.
Kevin (335) is Kevin Nash and Brutus (1028) is Brutus Creed per the
wave-2 SDB name join; both get suffixed keys (KEVIN_335, BRUTUS_1028)
because the Western Heart KEVIN and Bannon's original BRUTUS already
own the bare keys. Cody Rhodes wired under CODY_RHODES; CODY_CALLAHAN
untouched (different person).

Wave-2 names: the wave-2 SDB join (PR #385, merged) resolved 221 of the
591; the verified real names are in the bios and the index 'real' field.
Working labels/keys stay wave-1 (wave 2 itself kept them).

NOT in this PR (flagged, not faked): the real 2K26 moves are indexed in
moveset_2k26_index.json but NOT pinned into the 439 roster_movesets
slots -- the 562 new sets are generated defaults from the repo's own
gen_roster_movesets.cjs (forked to read a JSON roster; the upstream
generator reads the engine HTML and would clobber the manual sets).
Pinning is owed work, same as for the existing 37 index characters.
The 91 audit people without a 2K26 moveset have no index entry and fight
on generated defaults. Michael Cole's 2K26 moveset file exists but the
decode records 0 assigned slots (a stub); he fights on his generated set.

Verified: all JSONs parse; existing entries byte-identical (prefix
assertions); every new index charId's moveset file exists in-repo (673);
brick syntax passes node --check; the brick's registration code executed
against engine stubs registers all 722 characters (713 new on the
roster) with 0 missing CHAR_META / MOVESET_DB / CHAR_ATTIRE entries.
Live phone-conditions playtest NOT done by this lane (no live browser)
-- owed before this is shown as playable.
"""

PR_BODY = """## Roster + movesets for all 591 audit people

Every one of the 591 audit people (2K26 model audit wave 1) is now selectable as a fighter — **587 distinct fighters**. Models come later (894 of 936 are Tier-4 gated); model-less characters fight on the shared archetype body with a stand-in look, and their bios say so plainly. When the real model lands it becomes the default and the stand-in moves to last.

| File | Before | After | Change |
|---|---|---|---|
| `src/data/model_sources.json` | 222 chars | 722 chars | +500 (496 candidates, 4 canon) |
| `src/data/roster.json` | 82 entries | 650 entries | +568 |
| `assets/moves/moveset_2k26_index.json` | 37 chars / 55 charIds | 498 chars / 573 charIds | +461 entries, +3 persona extensions |
| `assets/moves/moveset_priority.json` | 295 chars | 756 chars | +461 |
| `assets/moves/roster_movesets.json` | 127 sets / 77,952 assignments | 689 sets / 450,209 assignments | +562 sets |
| `BANNON_v150.html` + `.src.html` | — | — | **brick only** (see below) |

### How selectability works
The engine's select screen lists `MOVESET_DB` keys. The new `model_sources` entries (status `candidate` + `proc` data, or `canon` for the 4 approved names) are registered by the `BANNON_MODEL_SOURCES` brick into `CHAR_META` / `MOVESET_DB` / `ROSTER_SPEC` — the same path the existing candidates use. The brick was spliced with `gen_model_wiring.py`'s own `apply_brick()`; **everything outside the brick is byte-identical**. The full regen would also reorder the `MODEL_LIBRARY` + `CHAR_MODEL_DEFAULTS` sections (the current HTMLs are out of sync with the current JSON in section *order* — a pre-existing merge artifact, verified by a baseline regen). That reorder is deliberately NOT in this PR.

### Movesets
- **Index**: 500 of the 591 carry verified 2K26 movesets (all 573 charIds' files verified present in-repo). Persona-group members are included under the leader's index key (e.g. The Saint lists all 10 CM Punk charIds). 3 existing entries extended (The Boulder +1303, Vato +334, X-Kid +314).
- **Sets**: 562 new generated-default sets from the repo's own `gen_roster_movesets.cjs`, forked to read a JSON roster (the upstream generator reads the engine HTML and would clobber the manual sets — LOCOMOTIVE et al.). All 562 are under ms keys; every alias-static-canon fighter already had a set. Style spread is even (38 of 71 styles used, no single-style collapse).
- **NOT pinned (flagged, not faked)**: the real 2K26 moves are indexed but NOT pinned into the 439 `roster_movesets` slots — same owed work as for the existing 37 index characters. The 91 people without a 2K26 moveset have no index entry and fight on generated defaults. Michael Cole's moveset file exists but the decode records 0 assigned slots (a stub — verified against the local decode: 80 non-null leaves vs Graves's 2,903).

### Folds, collisions, and names
- **Folds** (one fighter, no new entries for the folded person): Eddie Guerrero (118) + Brock Lesnar (343) → FINXSSE (Mars's blend; ruling still open); Undertaker (103) + New Jack (1349) → CAIN_ELIAS; Mick Foley (144) + Cactus Jack (245) → CACTUS_JACK; Booker T (108) + Booker T Announcer (1455) → BOOKER_T. Bannon #925 (the announcer slot) dangles unused.
- **Brock Lesnar '01 (264)** is a *third* Brock slot (wave 2 identified him; unique moveset + exclusive finisher). He is kept as his own fighter for now — flagging for the coordinator whether he should also fold to FINXSSE.
- **Collisions**: Kevin (335) is Kevin Nash and Brutus (1028) is Brutus Creed (wave-2 SDB join) — both get suffixed keys (`KEVIN_335`, `BRUTUS_1028`) because the Western Heart KEVIN and Bannon's original BRUTUS own the bare keys (verified: the ms KEVIN bio is 'Master Soul', BRUTUS is 'Heavy iron hands' — different people).
- **Nakamura (630)**: audit label is just 'Shinsuke', but the existing index entry `shinsuke-nakamura` lists charId 630 and the repo's `SHINSUKE_NAKAMURA` entry (canon Hamlet True) is that person — resolved to the existing entry, roster id `hamlet_true`, no duplicate fighter.
- **Canon names are Mars's call only**: `canon_name` stays null for the new 529. The 4 new canon entries carry Mars-approved names from the 481 list / the repo's own index: Behemoth (Andre), Low Rider (D'Lo Brown), The Phoenix (Rey Fenix), Guy Hate (Dude Love). `NEW_CANON` untouched.
- **Cody Rhodes ≠ Cody Callahan**: Rhodes wired under `CODY_RHODES`; `CODY_CALLAHAN` untouched (different person, Book 2).
- **Wave-2 names**: the wave-2 SDB join (PR #385, merged) resolved 221 of the 591; verified real names are in the bios + index `real` field. Working labels/keys stay wave-1 — wave 2 itself kept them. Generic role tags (REFEREE ×4, SECURITY GUARD, WWE CREW, CUTSCENE WOMAN MODEL, set-men, MyRISE players) are *not* treated as personal names; those people stay 'identity unresolved'.
- **Khali/Abyss**: standalone fighters (`GREAT_KHALI`, `ABYSS`), not folded into TITAN.

### Verification performed
- All JSONs parse; existing entries byte-identical (prefix assertions on every file).
- Every new index charId's moveset file exists in-repo (673 files).
- Brick syntax passes `node --check`; the brick's registration code executed against engine stubs registers all 722 characters (713 new on the roster) with 0 missing `CHAR_META` / `MOVESET_DB` / `CHAR_ATTIRE` entries. Spot-checked: Michael Cole (announcer), Referee 00 2019, Anonymous GM, Roman Reigns, 2K26-106 (unnamed), Andre the Giant (canon), Nakamura, Kevin Nash, Brutus Creed, Cody Rhodes.
- All 587 fighter keys have a moveset set; all 500 new ms entries wire no files (gate-neutral — no PHANTOM/UNREACHABLE risk).
- No `NEW_CANON` change; no `canon_model_alias.js` change; root `roster.json` untouched (it looks stale vs `src/data/roster.json` — out of scope, flagging).

### Not verified (owed)
- **Live phone-conditions playtest**: this lane has no live browser. The roster showing the new people, selectability, and fighting with the generated sets still needs a real playtest before this is shown as playable.
- The model-wiring audit gate can't run locally without the asset tree; the new entries are gate-neutral by construction (no `default_model`, no `model_sources`).
"""


def gh(*args, input_file=None):
    cmd = ["gh", "api"] + list(args)
    if input_file:
        cmd += ["--input", input_file]
    r = subprocess.run(cmd, capture_output=True, text=True)
    if r.returncode != 0:
        print("GH API FAILED:", " ".join(cmd), file=sys.stderr)
        print(r.stderr[:2000], file=sys.stderr)
        sys.exit(1)
    return r.stdout


def gh_json(*args, input_file=None):
    return json.loads(gh(*args, input_file=input_file))


def main():
    token = os.environ.get("GH_TOKEN")
    if not token:
        print("GH_TOKEN not set", file=sys.stderr)
        sys.exit(1)

    # 1. Re-check base head
    head = gh_json(f"repos/{REPO}/git/refs/heads/{BASE_BRANCH}")
    head_sha = head["object"]["sha"]
    print("base head now:", head_sha)
    if head_sha != BASE_HEAD:
        print(f"BASE MOVED since fetch ({BASE_HEAD[:8]} -> {head_sha[:8]}). ABORTING — re-fetch first.",
              file=sys.stderr)
        sys.exit(2)
    print("base head unchanged since fetch OK")

    # 2. Verify each base file's SHA matches what we built from
    for path, cur in CURMAP.items():
        data = open(WD + cur, "rb").read()
        blob_sha = hashlib.sha1(b"blob %d\x00" % len(data) + data).hexdigest()
        info = gh_json(f"repos/{REPO}/contents/{path}?ref={BASE_BRANCH}")
        if info["sha"] != blob_sha:
            print(f"BASE FILE MOVED: {path} (origin {info['sha'][:8]} != local {blob_sha[:8]}). ABORTING.",
                  file=sys.stderr)
            sys.exit(2)
        print(f"base file OK: {path}")

    # 3. Create blobs
    blob_shas = {}
    for path, local in FILES:
        data = open(WD + local, "rb").read()
        body = {"content": base64.b64encode(data).decode(), "encoding": "base64"}
        bodyfile = WD + "blob_body.json"
        with open(bodyfile, "w") as f:
            json.dump(body, f)
        res = gh_json(f"repos/{REPO}/git/blobs", "-X", "POST", input_file=bodyfile)
        blob_shas[path] = res["sha"]
        print(f"blob created: {path} -> {res['sha'][:12]} ({len(data)} bytes)")
    os.unlink(WD + "blob_body.json")

    # 4. Build tree
    commit = gh_json(f"repos/{REPO}/git/commits/{head_sha}")
    base_tree = commit["tree"]["sha"]
    tree_entries = [{"path": p, "mode": "100644", "type": "blob", "sha": s}
                    for p, s in blob_shas.items()]
    bodyfile = WD + "tree_body.json"
    with open(bodyfile, "w") as f:
        json.dump({"base_tree": base_tree, "tree": tree_entries}, f)
    tree = gh_json(f"repos/{REPO}/git/trees", "-X", "POST", input_file=bodyfile)
    os.unlink(bodyfile)
    print("tree created:", tree["sha"][:12])

    # 5. Create commit
    bodyfile = WD + "commit_body.json"
    with open(bodyfile, "w") as f:
        json.dump({"message": COMMIT_MSG, "tree": tree["sha"], "parents": [head_sha]}, f)
    new_commit = gh_json(f"repos/{REPO}/git/commits", "-X", "POST", input_file=bodyfile)
    os.unlink(bodyfile)
    print("commit created:", new_commit["sha"])

    # 6. Create branch ref
    bodyfile = WD + "ref_body.json"
    with open(bodyfile, "w") as f:
        json.dump({"ref": f"refs/heads/{NEW_BRANCH}", "sha": new_commit["sha"]}, f)
    gh(f"repos/{REPO}/git/refs", "-X", "POST", input_file=bodyfile)
    os.unlink(bodyfile)
    print("branch created:", NEW_BRANCH)

    # 7. Verify blobs on origin before opening the PR
    for path, sha in blob_shas.items():
        info = gh_json(f"repos/{REPO}/contents/{path}?ref={NEW_BRANCH}")
        assert info["sha"] == sha, f"origin sha mismatch for {path}"
        print(f"verified on origin: {path} {sha[:12]}")

    # 8. Open PR
    bodyfile = WD + "pr_body.json"
    with open(bodyfile, "w") as f:
        json.dump({"title": "Roster + movesets for all 591 audit people (audit-591)",
                   "head": NEW_BRANCH, "base": BASE_BRANCH, "body": PR_BODY}, f)
    pr = gh_json(f"repos/{REPO}/pulls", "-X", "POST", input_file=bodyfile)
    os.unlink(bodyfile)
    print("PR OPENED:", pr["number"], pr["html_url"])


if __name__ == "__main__":
    main()
