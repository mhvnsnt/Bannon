#!/usr/bin/env python3
"""Append + wire ALL 2K26 bricks into BANNON_v150.html / BANNON_v150.src.html.

ONE script, ONE run, ONE source of truth. Supersedes (do not run alongside):
  * tools/bricks-2k26/append_bricks.py            (ORIGINAL — BUGGY, see below)
  * tools/bricks-2k26/append_bricks_modes.py
  * tools/bricks-2k26/append_bricks_creation.py
  * tools/bricks-2k26/append_bricks_choosable.py  (PR #411, superseded by this file)
  * tools/decrypted-wiring/append_bricks_decrypted.py
  * the show-mode lane's append_bricks_showmode.py

Run from the repo root, on the landing branch (muse/web-upgrade):
    python3 tools/bricks-2k26/append_all.py --check   # dry run first, always
    python3 tools/bricks-2k26/append_all.py          # then the real run
    python3 tools/bricks-2k26/append_all.py          # rerun: must report no changes

THE MARKER BUG (confirmed against the REAL live engine, 2026-11-23):
  The original append_bricks.py built markers from FILENAMES
  ("<!-- BANNON \u00b7 2K26_MODES", underscore). The bricks' real headers use
  SPACES ("<!-- BANNON \u00b7 2K26 MODES"). The old check therefore never matched
  and re-running it double-appends all five live bricks. This script uses an
  explicit EXACT_MARKERS table only — no derivation — and a GUARD aborts the
  run if a marker is not a substring of its own brick file.

THE SECOND BUG — CREATION PREFIX COLLISION (confirmed live):
  "<!-- BANNON \u00b7 2K26 CREATION" is a PREFIX of the live CREATION_EXT header
  ("<!-- BANNON \u00b7 2K26 CREATION SUITE EXTENDED", live line 79297), so the
  old check always matched and the CREATION brick would be SKIPPED FOREVER.
  Fix: marker "<!-- BANNON \u00b7 2K26 CREATION \u2014" (trailing em-dash, from the
  CREATION brick's own first line). Live proof the brick is absent:
  "window.BANNON_2K26_CREATION =" -> 0 hits.

INSERTION POINT — before </html>, NOT end-of-file (PR #196 pattern):
  The 9 bricks already live in the deployed engine all sit INSIDE the
  document, before the closing </html> (live lines 78794-82580; </html> is
  near the end of the 83,978-line file). append_bricks_choosable.py appended
  at EOF, AFTER </html> — diverging from every live brick. This script
  inserts before the LAST </html> (EOF fallback only if </html> is absent).

THE CLIPS UPGRADE (v1.0.0 live -> v1.1.0 in repo):
  The live engine already contains "<!-- BANNON \u00b7 2K26 CLIPS" x1, but it is
  v1.0.0 (97 stock clips). The repo brick is v1.1.0 (234 rows / 232 files /
  207.5 MB: the 97 stock clips + the 135 mod-pack clips from PR #409, merged
  to muse/web-upgrade 2026-11-23T01:20:25Z). An append-once check would SKIP
  v1.1.0 forever, so the clips entry is a REPLACE, not an append: the exact
  live v1.0.0 block (marker line through "// === BANNON_CLIPS2K26 \u2014 END ==="
  + "</script>") is swapped for the v1.1.0 file. The replace runs ONLY if its
  guard passes: assets/moves/2k26/clips-animit/clips-manifest.json exists AND
  the clips-animit dir holds >= 200 *.json files (232 after PR #409). If the
  guard fails the run SKIPs clips with a loud warning and still lands
  everything else (use --strict-clips to abort instead). If the clips marker
  is absent entirely, v1.1.0 is appended like any other brick.

THE JS WRAPS (brawl arenas + CAW infinite):
  PR #408 landed BANNON_BRAWL_ARENAS.js as a bare Node-style module and
  PR #412 landed src/data/caw-infinite.js the same way. Neither file assigns
  anything to window, and both end with a bare "module.exports = {...};",
  which in a browser <script> throws "ReferenceError: module is not
  defined" and exposes nothing. This script GENERATES the append fragments:
  the trailing module.exports statement is replaced (brace-matched, exactly
  once, must be the last statement) with a guarded export plus a window
  assignment (window.BANNON_BRAWL_ARENAS / window.BANNON_CAW_INFINITE).
  If that pattern is not found exactly once at end of file, the run ABORTS.

"Universe / MatchCreator / Island-enable" are NOT separate brick files:
  there is no BANNON_*_UNIVERSE.html, *_MATCHCREATOR.html or *_ISLAND_ENABLE
  file anywhere on muse/web-upgrade. Those systems ship INSIDE two bricks
  already in this list: BANNON_SHOW_MODE_WIRING (tools/show-mode-wiring/,
  covers Create-A-Show / Universe / MatchCreator tables / Island wiring) and
  BANNON_ISLAND_CONTENT (the Island data brick). The append order below
  puts Tier 0 data first, then SDB, then the live bricks (skipped), then the
  mode/creation bricks, then show-mode wiring, then Island content, then
  brawl, choosable, clips, CAW infinite.

Append order (data before its consumers):
  TIER0 -> SDB -> ENTRANCE -> CHAMPIONSHIPS -> MATCHTYPES -> CREATION_EXT
  -> MODES -> RENAMES -> MODE_SCREENS -> SETTINGS -> HUDS -> VICTORY
  -> CREATION -> SHOW MODE WIRING -> CREATED ARENAS SHOWS PICKER
  -> ISLAND CONTENT -> CAW PARTS -> BRAWL ARENAS (generated) -> CHOOSABLE
  x3 -> CLIPS v1.1.0 (replace) -> CAW INFINITE (generated)
  -> MOVESET CREATOR / HIDDEN ASSETS / RING NSIDED (optional, not landed)

Live-marker ground truth (fetched 2026-11-23 01:30 UTC from the deployed
build, 5,614,597 B, sha256 cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c,
Last-Modified 2026-11-22 16:49:46 GMT — stale, pre-dates these merges):
  already live x1 each (this script SKIPs them): SDB, ENTRANCE,
  CHAMPIONSHIPS, MATCH TYPES, CREATION SUITE EXTENDED, MODES, ISLAND
  CONTENT, CAW PARTS, CLIPS v1.0.0. SDB / ISLAND / CAW PARTS repo files are
  byte-identical to the live blocks, so skipping them loses nothing.
  absent (0 hits): TIER0, RENAMES, MODE SCREENS, SETTINGS, HUDS, VICTORY,
  CREATION (em-dash marker), SHOW MODE WIRING, CREATED ARENAS PICKER,
  CHOOSABLE x3, BRAWL ARENAS, CAW INFINITE, tier0-teams.json.
  A pre-flight ABORTS if any marker already occurs MORE THAN ONCE in an
  engine (a pre-existing double-append must be fixed by hand, not added to).
"""
import hashlib
import os
import re
import sys

# Exact marker per brick filename. Verified against the brick files on
# muse/web-upgrade (first lines, 2026-11-23) AND, for the live ones,
# against the deployed engine (each x1, see module docstring).
EXACT_MARKERS = {
    "BANNON_2K26_TIER0.html": "<!-- BANNON_2K26_TIER0",
    "BANNON_SDB2K26.html": "<!-- BANNON \u00b7 2K26 SDB STRINGS",
    "BANNON_2K26_ENTRANCE.html": "<!-- BANNON \u00b7 2K26 ENTRANCE",
    "BANNON_2K26_CHAMPIONSHIPS.html": "<!-- BANNON \u00b7 2K26 CHAMPIONSHIPS",
    "BANNON_2K26_MATCHTYPES.html": "<!-- BANNON \u00b7 2K26 MATCH TYPES",
    "BANNON_2K26_CREATION_EXT.html": "<!-- BANNON \u00b7 2K26 CREATION SUITE EXTENDED",
    "BANNON_2K26_MODES.html": "<!-- BANNON \u00b7 2K26 MODES",
    "BANNON_2K26_RENAMES.html": "<!-- BANNON \u00b7 2K26 RENAMES",
    "BANNON_2K26_MODE_SCREENS.html": "<!-- BANNON \u00b7 2K26 MODE SCREENS",
    "BANNON_2K26_SETTINGS.html": "<!-- BANNON \u00b7 2K26 SETTINGS",
    "BANNON_2K26_HUDS.html": "<!-- BANNON \u00b7 2K26 HUDS",
    "BANNON_2K26_VICTORY.html": "<!-- BANNON \u00b7 2K26 VICTORY",
    # Trailing em-dash is load-bearing: without it this marker is a prefix
    # of the CREATION_EXT header and the brick would be skipped forever.
    "BANNON_2K26_CREATION.html": "<!-- BANNON \u00b7 2K26 CREATION \u2014",
    # NOTE: path is tools/show-mode-wiring/, NOT tools/bricks-2k26/ and NOT
    # tools/show-mode/ — both of those paths do not exist on web-upgrade.
    "BANNON_SHOW_MODE_WIRING.html": "<!-- BANNON \u00b7 SHOW MODE WIRING",
    "BANNON_CREATED_ARENAS_SHOWS_PICKER.html": "<!-- BANNON_CREATED_ARENAS_SHOWS_PICKER.html",
    "BANNON_ISLAND_CONTENT.html": "<!-- BANNON \u00b7 2K26 ISLAND CONTENT",
    "BANNON_CAW2K26_PARTS.html": "<!-- BANNON \u00b7 2K26 CAW PARTS",
    "BANNON_CHOOSABLE_2K26.html": "<!-- BANNON \u00b7 CHOOSABLE 2K26",
    "BANNON_CHOOSABLE_CREATION.html": "<!-- BANNON \u00b7 CHOOSABLE CREATION",
    "BANNON_CHOOSABLE_CATALOGS.html": "<!-- BANNON \u00b7 CHOOSABLE CATALOGS",
    "BANNON_MOVESET_CREATOR.html": "BANNON_MOVESET_CREATOR \u2014 moveset-creator wiring",
    "BANNON_HIDDEN_ASSETS.html": "<!-- BANNON \u00b7 HIDDEN ASSETS",
    "BANNON_RING_NSIDED.html": "BANNON_RING_NSIDED \u2014 six-sided and eight-sided ring GLBs",
}


def marker_for(path):
    name = os.path.basename(path)
    if name in EXACT_MARKERS:
        return EXACT_MARKERS[name]
    stem = os.path.splitext(name)[0]
    return "<!-- BANNON \u00b7 " + stem.replace("BANNON_", "").replace("_", " ")


# (brick path, required?, fragment_only?)
# required=True  -> missing file ABORTS the run.
# required=False -> missing file prints SKIP (not landed yet) and continues.
# fragment_only=True -> a standalone-document copy is REFUSED, never
#   appended byte-identically (conversion owed: extract <script> first).
BRICKS = [
    ("tools/bricks-2k26/BANNON_2K26_TIER0.html", True, True),
    ("tools/bricks-2k26/BANNON_SDB2K26.html", True, True),
    ("tools/bricks-2k26/BANNON_2K26_ENTRANCE.html", True, True),
    ("tools/bricks-2k26/BANNON_2K26_CHAMPIONSHIPS.html", True, True),
    ("tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html", True, True),
    ("tools/bricks-2k26/BANNON_2K26_CREATION_EXT.html", True, True),
    ("tools/bricks-2k26/BANNON_2K26_MODES.html", True, True),
    ("tools/bricks-2k26/BANNON_2K26_RENAMES.html", False, True),
    ("tools/bricks-2k26/BANNON_2K26_MODE_SCREENS.html", False, True),
    ("tools/bricks-2k26/BANNON_2K26_SETTINGS.html", False, True),
    ("tools/bricks-2k26/BANNON_2K26_HUDS.html", False, True),
    ("tools/bricks-2k26/BANNON_2K26_VICTORY.html", False, True),
    ("tools/bricks-2k26/BANNON_2K26_CREATION.html", False, True),
    ("tools/show-mode-wiring/BANNON_SHOW_MODE_WIRING.html", True, True),
    ("tools/show-mode-wiring/BANNON_CREATED_ARENAS_SHOWS_PICKER.html", False, True),
    ("tools/bricks-2k26/BANNON_ISLAND_CONTENT.html", True, True),
    ("tools/bricks-2k26/BANNON_CAW2K26_PARTS.html", True, True),
    # BRAWL ARENAS + CHOOSABLE x3 + CLIPS + CAW INFINITE are handled below
    # (generated fragments / replace) but in this same order.
    ("tools/bricks-2k26/BANNON_CHOOSABLE_2K26.html", True, True),
    ("tools/bricks-2k26/BANNON_CHOOSABLE_CREATION.html", True, True),
    ("tools/bricks-2k26/BANNON_CHOOSABLE_CATALOGS.html", True, True),
    ("tools/bricks-2k26/BANNON_MOVESET_CREATOR.html", False, True),
    ("tools/bricks-2k26/BANNON_HIDDEN_ASSETS.html", False, True),
    ("tools/bricks-2k26/BANNON_RING_NSIDED.html", False, True),
]

# (source .js, generated marker, window global) — inserted in BRICKS order
# between CAW PARTS and CHOOSABLE (brawl) and after CLIPS (caw infinite).
JS_WRAPS = [
    ("tools/brawl-arenas/BANNON_BRAWL_ARENAS.js",
     "<!-- BANNON \u00b7 BRAWL ARENAS", "BANNON_BRAWL_ARENAS", "after_caw_parts"),
    ("src/data/caw-infinite.js",
     "<!-- BANNON \u00b7 CAW INFINITE", "BANNON_CAW_INFINITE", "after_clips"),
]

CLIPS_BRICK = "tools/bricks-2k26/BANNON_CLIPS2K26.html"
CLIPS_MARKER = "<!-- BANNON \u00b7 2K26 CLIPS"
CLIPS_END = "// === BANNON_CLIPS2K26 \u2014 END ===\n</script>"
CLIPS_MANIFEST = "assets/moves/2k26/clips-animit/clips-manifest.json"
CLIPS_DIR = "assets/moves/2k26/clips-animit"
CLIPS_MIN_FILES = 200  # 232 after PR #409 merged (97 stock + 135 mod)

ENGINES = ["BANNON_v150.html", "BANNON_v150.src.html"]

_COMMENT_RE = re.compile(r"<!--.*?-->", re.S)
_STANDALONE_RE = re.compile(r"<!DOCTYPE|<html[\s>]|<body[\s>]", re.I)


def is_standalone_doc(text):
    """True if the file is a full HTML document, not an append fragment.
    HTML comments are stripped first (a fragment may mention '<html>'
    inside a comment describing its own conversion)."""
    return bool(_STANDALONE_RE.search(_COMMENT_RE.sub("", text)))


def wrap_js_fragment(source_path, marker, window_name):
    """Generate an append fragment from a bare Node-style .js brick.

    Replaces the trailing `module.exports = {...};` (brace-matched, must
    be the last statement, exactly once) with a guarded export + a window
    assignment, so the code runs in a browser <script> instead of throwing
    `ReferenceError: module is not defined` and exposing nothing.
    """
    text = open(source_path, encoding="utf-8").read()
    if "require(" in text:
        print(f"ABORT: {source_path} uses require() — cannot be inlined "
              f"into a browser <script> as-is.", file=sys.stderr)
        return None
    idx = text.rfind("module.exports")
    if idx == -1 or text.count("module.exports") != 1:
        print(f"ABORT: {source_path}: expected exactly one module.exports, "
              f"found {text.count('module.exports')}.", file=sys.stderr)
        return None
    eq = text.find("=", idx)
    brace = text.find("{", eq)
    if brace == -1:
        print(f"ABORT: {source_path}: module.exports is not an object "
              f"literal.", file=sys.stderr)
        return None
    depth, i = 0, brace
    while i < len(text):
        ch = text[i]
        if ch == "{":
            depth += 1
        elif ch == "}":
            depth -= 1
            if depth == 0:
                break
        i += 1
    if depth != 0:
        print(f"ABORT: {source_path}: unbalanced braces in module.exports.",
              file=sys.stderr)
        return None
    obj = text[brace:i + 1]
    tail = text[i + 1:].strip()
    if tail not in (";", ""):
        print(f"ABORT: {source_path}: module.exports is not the last "
              f"statement (trailing text: {tail[:80]!r}).", file=sys.stderr)
        return None
    body = text[:idx].rstrip() + "\n"
    replacement = (
        "var __bannon_exports = " + obj + ";\n"
        "if (typeof module !== 'undefined' && module.exports) "
        "{ module.exports = __bannon_exports; }\n"
        "if (typeof window !== 'undefined') "
        "{ window." + window_name + " = __bannon_exports; }\n"
    )
    frag = (marker + " \u2014 generated append fragment from " + source_path +
            " (wrap: bare module.exports replaced with a guarded export +\n"
            "     window." + window_name + " assignment; see append_all.py).\n"
            "<script>\n" + body + replacement + "</script>\n")
    if marker not in frag or ("window." + window_name) not in frag:
        print(f"ABORT: generated fragment for {source_path} failed its "
              f"own marker/window check.", file=sys.stderr)
        return None
    return frag


def insert_before_close(text, brick):
    """Insert brick before the last </html>; fall back to EOF append."""
    idx = text.rfind("</html>")
    if idx == -1:
        if not text.endswith("\n"):
            text += "\n"
        return text + brick + ("" if brick.endswith("\n") else "\n")
    head, tail = text[:idx], text[idx:]
    if not head.endswith("\n"):
        head += "\n"
    return head + brick + ("" if brick.endswith("\n") else "\n") + "\n" + tail


def clips_guard_ok():
    """True when the PR #409 clip files are in this checkout."""
    if not os.path.exists(CLIPS_MANIFEST):
        print(f"  CLIPS guard: MISSING {CLIPS_MANIFEST} (PR #409 clips "
              f"not in this checkout)")
        return False
    if not os.path.isdir(CLIPS_DIR):
        print(f"  CLIPS guard: MISSING dir {CLIPS_DIR}")
        return False
    n = len([f for f in os.listdir(CLIPS_DIR) if f.endswith(".json")])
    print(f"  CLIPS guard: {CLIPS_DIR} holds {n} *.json "
          f"(need >= {CLIPS_MIN_FILES})")
    return n >= CLIPS_MIN_FILES


def main():
    check_only = "--check" in sys.argv
    strict_clips = "--strict-clips" in sys.argv
    # Ordered (path, marker, text) appends, with the two generated JS
    # fragments spliced into their positions.
    plan = []  # list of (kind, path, marker, text-or-None)
    standalone_owed = []
    for path, required, fragment_only in BRICKS:
        if not os.path.exists(path):
            if required:
                print(f"ABORT: required brick missing: {path}",
                      file=sys.stderr)
                return 1
            print(f"  SKIP (not landed yet): {path}")
            continue
        m = marker_for(path)
        text = open(path, encoding="utf-8").read()
        if m not in text:
            print(f"ABORT: marker {m!r} NOT FOUND inside its own brick "
                  f"file {path} \u2014 the marker table is wrong, fix it, "
                  f"do not run.", file=sys.stderr)
            return 1
        if fragment_only and is_standalone_doc(text):
            print(f"  SKIP (standalone doc, never appended byte-identically): "
                  f"{path} \u2014 extract <script> body into an append "
                  f"fragment first")
            standalone_owed.append(path)
            continue
        plan.append(("append", path, m, text))
        if path.endswith("BANNON_CAW2K26_PARTS.html"):
            src, mk, win, _ = JS_WRAPS[0]
            if not os.path.exists(src):
                print(f"ABORT: required brick missing: {src}",
                      file=sys.stderr)
                return 1
            frag = wrap_js_fragment(src, mk, win)
            if frag is None:
                return 1
            plan.append(("append", src, mk, frag))
    # Clips: replace v1.0.0 with v1.1.0 (or plain-append if absent).
    clips_text = None
    if not os.path.exists(CLIPS_BRICK):
        print(f"ABORT: required brick missing: {CLIPS_BRICK}",
              file=sys.stderr)
        return 1
    clips_text = open(CLIPS_BRICK, encoding="utf-8").read()
    if CLIPS_MARKER not in clips_text or "v1.1.0" not in clips_text:
        print(f"ABORT: {CLIPS_BRICK} is not the v1.1.0 brick "
              f"(marker/version check failed).", file=sys.stderr)
        return 1
    # CAW infinite fragment (after clips, last).
    src, mk, win, _ = JS_WRAPS[1]
    if not os.path.exists(src):
        print(f"ABORT: required brick missing: {src}", file=sys.stderr)
        return 1
    caw_frag = wrap_js_fragment(src, mk, win)
    if caw_frag is None:
        return 1

    clips_ok = clips_guard_ok()
    if not clips_ok and strict_clips:
        print("ABORT: --strict-clips and the clips guard failed.",
              file=sys.stderr)
        return 1

    for eng in ENGINES:
        if not os.path.exists(eng):
            print(f"SKIP (missing): {eng}")
            continue
        text = open(eng, encoding="utf-8", errors="surrogateescape").read()
        # Pre-flight: no marker may already occur more than once.
        all_markers = [m for (_k, _p, m, _t) in plan]
        all_markers.append(CLIPS_MARKER)
        all_markers.append(JS_WRAPS[1][1])
        bad = [(m, text.count(m)) for m in set(all_markers)
               if text.count(m) > 1]
        if bad:
            print(f"ABORT: {eng} already contains a marker MORE THAN ONCE "
                  f"(pre-existing double-append, fix by hand): {bad}",
                  file=sys.stderr)
            return 1
        added, skipped, replaced = [], [], []
        for kind, b, m, brick in plan:
            if m in text:
                print(f"  {eng}: already has {b}")
                skipped.append(b)
                continue
            if check_only:
                print(f"  {eng}: WOULD append {b}")
                added.append(b)
                continue
            text = insert_before_close(text, brick)
            added.append(b)
        # Clips step (replace if present, else append in order).
        if CLIPS_MARKER in text:
            if not clips_ok:
                print(f"  {eng}: CLIPS UPGRADE OWED (v1.0.0 stays) \u2014 "
                      f"guard failed, see above; re-run after PR #409 "
                      f"lands in this checkout")
                skipped.append(CLIPS_BRICK + " (v1.1.0 upgrade owed)")
            elif check_only:
                a = text.find(CLIPS_MARKER)
                b = text.find(CLIPS_END, a)
                if b != -1 and "BANNON_CLIPS2K26 v1.1.0" in text[a:b + len(CLIPS_END)]:
                    print(f"  {eng}: already has CLIPS v1.1.0")
                    skipped.append(CLIPS_BRICK)
                else:
                    print(f"  {eng}: WOULD replace CLIPS v1.0.0 -> v1.1.0")
                    replaced.append(CLIPS_BRICK)
            else:
                a = text.find(CLIPS_MARKER)
                b = text.find(CLIPS_END, a)
                if b == -1:
                    print(f"ABORT: {eng}: CLIPS block end marker "
                          f"{CLIPS_END!r} not found.", file=sys.stderr)
                    return 1
                b = b + len(CLIPS_END)
                if "BANNON_CLIPS2K26 v1.1.0" in text[a:b]:
                    print(f"  {eng}: already has CLIPS v1.1.0")
                    skipped.append(CLIPS_BRICK)
                else:
                    # clips_text ends with "</script>\n" and text[b:]
                    # starts with "\n" — together exactly the live
                    # blank-line layout, so the replace is byte-stable
                    # on rerun (a rstrip + "\n" here used to grow the
                    # file by one newline per run — caught by simulation).
                    text = text[:a] + clips_text + text[b:]
                    replaced.append(CLIPS_BRICK)
                    print(f"  {eng}: replaced CLIPS v1.0.0 -> v1.1.0")
        else:
            if check_only:
                print(f"  {eng}: WOULD append {CLIPS_BRICK} (v1.1.0)")
                added.append(CLIPS_BRICK)
            else:
                text = insert_before_close(text, clips_text)
                added.append(CLIPS_BRICK)
        # CAW infinite (generated fragment, after clips).
        if JS_WRAPS[1][1] in text:
            print(f"  {eng}: already has {JS_WRAPS[1][0]}")
            skipped.append(JS_WRAPS[1][0])
        elif check_only:
            print(f"  {eng}: WOULD append {JS_WRAPS[1][0]} (generated)")
            added.append(JS_WRAPS[1][0])
        else:
            text = insert_before_close(text, caw_frag)
            added.append(JS_WRAPS[1][0])
        if (added or replaced) and not check_only:
            open(eng, "w", encoding="utf-8",
                 errors="surrogateescape").write(text)
            print(f"  {eng}: appended {len(added)}, replaced "
                  f"{len(replaced)}, skipped {len(skipped)}, "
                  f"sha256={hashlib.sha256(text.encode('utf-8', 'surrogateescape')).hexdigest()[:16]}")
        elif not added and not replaced:
            print(f"  {eng}: no changes ({len(skipped)} already present)")
        else:
            print(f"  {eng}: check only \u2014 {len(added)} would append, "
                  f"{len(replaced)} would replace, {len(skipped)} present")
    if check_only:
        print("check only \u2014 nothing written")
    if standalone_owed:
        print(f"WARNING: {len(standalone_owed)} brick(s) need fragment "
              f"conversion before they can land: {', '.join(standalone_owed)}")
    print("done \u2014 verify with: git diff --stat + node --check on "
          "extracted scripts + phone census after redeploy")
    return 0


if __name__ == "__main__":
    sys.exit(main())
