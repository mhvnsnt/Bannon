#!/usr/bin/env python3
"""inject_gamefeel.py — inject the BANNON_GAMEFEEL brick + its wiring into
BOTH engine files (BANNON_v150.html and BANNON_v150.src.html).

Physics + game-feel pull-in lane, 2026-11-19. Idempotent: re-running
replaces the brick block in place and skips surgical edits already applied.

WHAT IT DOES (identical text in both files — every anchor below was verified
present in both before this injector was written):
  1. BANNON_GAMEFEEL brick (from tools/physics/bricks/BANNON_GAMEFEEL.js):
     appended after the `// === BANNON_FRONTEND — END ===` marker, before the
     final </script>. Canonical source is the .js file — never hand-edit the
     brick inside the HTML.
  2. Trauma shake consumers (2 per file): the white-noise camShake lines in
     updateRoamCamera + updateCamera call BANNON_GAMEFEEL.sample(dt) for
     smooth-noise trauma offsets, falling back to the old white noise when
     the brick is absent or disabled.
  3. Hit-stop law call sites (4 routed per file): the strike path (inside
     applyDamage — EVERY applyDamage call, strikes and dives alike), the KO
     path, the slam release, and the juggle path (juggleHit deals damage
     directly, so it routes with its own dmg) call triggerLaw() with the
     law's inputs; without the brick they run the original ad-hoc durations
     (the fallback IS the original line, byte for byte).
     Three more strike-path freezes are SKIPPED when the brick is present
     (original line kept as the fallback): the dive's extra 0.12s (its
     applyDamage already routed through the law), the "contact polish"
     freeze, and the weapon-weight freeze — all three fire AFTER applyDamage
     in the same hit, so with the brick they would only compete with the
     law's freeze (longest-wins); the law's freeze is >= them in every case
     except the dive's flat 0.12s, which the law now replaces with a
     power-scaled freeze. The one-off beats keep their own freezes by
     design: mat-landing impact (0.025+mag*0.10), block (0.04), ring toss
     (0.10 / 0.08 x2) — they are not hits, so the hit law does not govern
     them. Full inventory: 12 triggerHitStop call sites per file, all
     accounted for (4 routed, 3 skipped-with-brick, 5 untouched beats).
  4. Slow-mo (2 per file): the main-loop head scales dt by 0.08 while
     slowMoT lasts, and the BPHYS step scales by the same factor (otherwise
     the Rapier bodies would run full-speed through the slow-mo).

VERIFICATION: the brick is node --check'ed standalone, and after injection
every <script> block of each HTML file is extracted (html.parser — script
is CDATA, so document.write('<script...') strings inside cannot confuse
it) and node --check'ed as one concatenation. A syntax error fails the run
before anything is written... (no: the check runs AFTER writing, on the
written files, and reports failure loudly — the injector never silently
leaves a broken file; re-running it after a fix re-applies cleanly).

Usage:
  python3 tools/physics/inject_gamefeel.py [--check]
  --check verifies anchors + syntax without writing.
"""
import re
import subprocess
import sys
import tempfile
from html.parser import HTMLParser
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent.parent
BRICK = REPO / "tools" / "physics" / "bricks" / "BANNON_GAMEFEEL.js"
FILES = [REPO / "BANNON_v150.html", REPO / "BANNON_v150.src.html"]

BRICK_START = "// === BANNON_GAMEFEEL — START ==="
BRICK_END = "// === BANNON_GAMEFEEL — END ==="
APPEND_AFTER = "// === BANNON_FRONTEND — END ==="

# ── surgical edits: (anchor, replacement, expected_count) ───────────────────
# Every anchor below is the ORIGINAL engine text, verified identical in both
# files. Every replacement keeps the original behaviour as its fallback.
EDITS = [
    (
        "trauma shake consumers (x2)",
        "  if (camShake>0.001){ sx=(Math.random()-0.5)*camShake; sy=(Math.random()-0.5)*camShake; camShake*=0.85; }",
        "  if (camShake>0.001 || (window.BANNON_GAMEFEEL&&window.BANNON_GAMEFEEL.enabled&&window.BANNON_GAMEFEEL.trauma>0.001)){ var _gfShake=(window.BANNON_GAMEFEEL&&window.BANNON_GAMEFEEL.enabled)?window.BANNON_GAMEFEEL.sample(dt):null; if(_gfShake){ sx=_gfShake.x; sy=_gfShake.y; }else{ sx=(Math.random()-0.5)*camShake; sy=(Math.random()-0.5)*camShake; } camShake*=0.85; }",
        2,
    ),
    (
        "strike-path hit-stop law",
        "  triggerHitStop((0.05 + impact/650) * STRIKE.hitstop);",
        "  if (window.BANNON_GAMEFEEL) window.BANNON_GAMEFEEL.triggerLaw({ damage: dmg, finisher: window.BANNON_GAMEFEEL.isFinisherMove(move), ko: false }); else triggerHitStop((0.05 + impact/650) * STRIKE.hitstop);",
        1,
    ),
    (
        "KO-path hit-stop law",
        "    triggerHitStop(0.12 + severity*0.05 + (flashKO?0.08:0));",
        "    if (window.BANNON_GAMEFEEL) window.BANNON_GAMEFEEL.triggerLaw({ damage: dmg, finisher: window.BANNON_GAMEFEEL.isFinisherMove(move), ko: true }); else triggerHitStop(0.12 + severity*0.05 + (flashKO?0.08:0));",
        1,
    ),
    (
        "slam-path hit-stop law",
        "  camShake=Math.max(camShake, (heavy?0.7:0.4) + (s.isBridge?0.25:0)); triggerHitStop(heavy?0.10:0.06);",
        "  camShake=Math.max(camShake, (heavy?0.7:0.4) + (s.isBridge?0.25:0)); if (window.BANNON_GAMEFEEL) window.BANNON_GAMEFEEL.triggerLaw({ damage: s.dmg, finisher: false, ko: true }); else triggerHitStop(heavy?0.10:0.06);",
        1,
    ),
    (
        "juggle-path hit-stop law",
        "  camShake = Math.max(camShake, 0.2); triggerHitStop(0.045);",
        "  camShake = Math.max(camShake, 0.2); if (window.BANNON_GAMEFEEL) window.BANNON_GAMEFEEL.triggerLaw({ damage: dmg, finisher: window.BANNON_GAMEFEEL.isFinisherMove(move), ko: false }); else triggerHitStop(0.045);",
        1,
    ),
    (
        "dive extra freeze skipped with brick (applyDamage already routed)",
        "  camShake=Math.max(camShake,0.8); triggerHitStop(0.12); chromAb=0.7; flashScreen&&flashScreen(0.3);",
        "  camShake=Math.max(camShake,0.8); if (!window.BANNON_GAMEFEEL) triggerHitStop(0.12); chromAb=0.7; flashScreen&&flashScreen(0.3);",
        1,
    ),
    (
        "contact-polish freeze skipped with brick (law already set it)",
        "  triggerHitStop(0.03 + cu*0.085);                 // heavier shots freeze the frame longer (snap/weight)",
        "  if (!window.BANNON_GAMEFEEL) triggerHitStop(0.03 + cu*0.085);                 // heavier shots freeze the frame longer (snap/weight) — skipped with the brick: the hit-stop law in applyDamage already set the freeze",
        1,
    ),
    (
        "weapon-weight freeze skipped with brick (law already set it)",
        "  triggerHitStop(0.03*_ww + cu*0.05*_ww);",
        "  if (!window.BANNON_GAMEFEEL) triggerHitStop(0.03*_ww + cu*0.05*_ww);   // skipped with the brick: the hit-stop law in applyDamage already set the freeze",
        1,
    ),
    (
        "slow-mo dt scale (loop head)",
        "  dt *= TUNE.timeScale;",
        "  dt *= TUNE.timeScale;\n  // BANNON_GAMEFEEL slow-mo (finisher-KO): the frame runs at 0.08x while slowMoT lasts (counted down by real dt).\n  if (window.BANNON_GAMEFEEL && window.BANNON_GAMEFEEL.slowMoT > 0){ window.BANNON_GAMEFEEL.slowMoT = Math.max(0, window.BANNON_GAMEFEEL.slowMoT - dt); dt *= 0.08; }",
        1,
    ),
    (
        "slow-mo BPHYS step scale",
        "window.BPHYS.step(Math.min((_n-window.__bpwT)/1000,0.05)*_pace);",
        "window.BPHYS.step(Math.min((_n-window.__bpwT)/1000,0.05)*_pace*(window.BANNON_GAMEFEEL&&window.BANNON_GAMEFEEL.slowMoT>0?0.08:1));",
        1,
    ),
]


def node_check(code: str, label: str) -> None:
    with tempfile.NamedTemporaryFile("w", suffix=".js", delete=False) as f:
        f.write(code)
        tmp = f.name
    r = subprocess.run(["node", "--check", tmp], capture_output=True, text=True)
    Path(tmp).unlink(missing_ok=True)
    if r.returncode != 0:
        print(f"SYNTAX FAIL ({label}):\n{r.stderr}")
        sys.exit(1)


class ScriptExtractor(HTMLParser):
    """Collects inline <script> bodies. html.parser treats script as CDATA,
    so '<script' inside document.write() strings cannot confuse it."""

    def __init__(self):
        super().__init__(convert_charrefs=False)
        self.scripts = []
        self._cur = None

    def handle_starttag(self, tag, attrs):
        if tag == "script":
            d = dict(attrs)
            if "src" not in d and d.get("type", "text/javascript") in (
                "text/javascript", "application/javascript", ""):
                self._cur = []

    def handle_data(self, data):
        if self._cur is not None:
            self._cur.append(data)

    def handle_endtag(self, tag):
        if tag == "script" and self._cur is not None:
            self.scripts.append("".join(self._cur))
            self._cur = None


def check_file_syntax(path: Path) -> None:
    ext = ScriptExtractor()
    ext.feed(path.read_text())
    joined = "\n;\n".join(ext.scripts)
    node_check(joined, str(path))
    print(f"  syntax OK: {path.name} ({len(ext.scripts)} script blocks)")


def inject(path: Path, brick_src: str, check_only: bool) -> None:
    text = path.read_text()
    orig = text
    name = path.name

    # ── brick block (replace in place if present, else append) ──────────────
    if BRICK_START in text:
        text = re.sub(
            re.escape(BRICK_START) + r".*?" + re.escape(BRICK_END),
            brick_src.rstrip("\n"),
            text,
            count=1,
            flags=re.DOTALL,
        )
        print(f"  {name}: brick replaced in place")
    else:
        assert APPEND_AFTER in text, f"{name}: append anchor missing"
        text = text.replace(APPEND_AFTER, APPEND_AFTER + "\n" + brick_src.rstrip("\n"), 1)
        print(f"  {name}: brick appended")

    # ── surgical edits ──────────────────────────────────────────────────────
    for label, anchor, repl, count in EDITS:
        have_repl = text.count(repl)
        # Anchors that live INSIDE an already-applied replacement do not count:
        # the loop-head replacement starts with its own anchor line, so a
        # naive count re-applies the edit on every run (duplicated the slow-mo
        # block 2026-11-19). Strip replacements first, then count bare anchors.
        stripped = text.replace(repl, "")
        have_anchor = stripped.count(anchor)
        if have_repl == count and have_anchor == 0:
            print(f"  {name}: {label} — already applied, skipped")
            continue
        if have_anchor != count:
            print(f"  {name}: {label} — ANCHOR DRIFT: found {have_anchor} bare, "
                  f"expected {count} (replacement present {have_repl}x). STOP.")
            sys.exit(1)
        # Replace ONLY the bare anchors (never the ones inside replacements).
        parts = text.split(repl)
        for i, p in enumerate(parts):
            if anchor in p:
                parts[i] = p.replace(anchor, repl)
        text = repl.join(parts)
        print(f"  {name}: {label} — applied ({count}x)")

    if text == orig:
        print(f"  {name}: no changes")
        return
    if check_only:
        print(f"  {name}: --check: changes would be written ({len(text) - len(orig):+d} bytes)")
        return
    path.write_text(text)
    print(f"  {name}: written ({len(text) - len(orig):+d} bytes)")


def main() -> None:
    check_only = "--check" in sys.argv
    brick_src = BRICK.read_text()
    assert brick_src.startswith(BRICK_START), "brick file must start with the START marker"
    assert BRICK_END in brick_src, "brick file must contain the END marker"
    node_check(brick_src, "brick standalone")
    print("brick standalone syntax OK")
    for f in FILES:
        inject(f, brick_src, check_only)
    if not check_only:
        for f in FILES:
            check_file_syntax(f)
    print("done" if not check_only else "check done (no writes)")


if __name__ == "__main__":
    main()
