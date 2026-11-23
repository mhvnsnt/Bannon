#!/usr/bin/env python3
"""Splice ONLY the 18 D1 rows into the pristine base HTMLs (hunt-72 batch D1).

Why not a full regen: the f74d7506 base HTMLs are NOT generator-canonical —
a full regen would (a) reorder the EDGE library rows + BRET_HART/GOLDBERG
default rows and (b) rename MELISSA_KENNEDY's 3 library rows from her canon
name to the working label "STEPHANIE MCMAHON (CHYNA BUILD)" (the #268 lane
hand-wrote those rows; the generator derives display names from `name`).
Neither change is D1's to make. So: take the generator's own output for the
18 D1 rows + the brick, and splice them into the pristine base, leaving every
existing row byte-identical.

Inputs:
  /tmp/d1_base_v150.html, /tmp/d1_base_v150.src.html  (pristine base)
  wiring_root/BANNON_v150.html, wiring_root/BANNON_v150.src.html (full regen)
  wiring_root/src/data/model_sources.json (new JSON, for the brick)
Outputs: wiring_root/*.html overwritten with the spliced versions.
"""
import json
import re
import sys

sys.path.insert(0, "/home/hatch/workspace/bannon-hunt-72/batch-d1/wiring_root/tools/models")
import gen_model_wiring as gen  # noqa: E402

D1_KEYS = ["JOHN_FORD", "AKON_WARRIOR", "KENJI_SAITO", "HIKARU_ARASHI",
           "HEATH_BROKER", "GHOST_OF_LAHORE", "GREAT_WHITE_NORTH",
           "HARDCORE_HARRY", "FINANCE_DEMON", "ASTRID", "AUDITOR_PRIME",
           "AUDITOR_SECOND", "CELTIC_FURY", "CHIP", "DICE", "GENERAL_VANCE",
           "LADY_RHIANNON", "LION_OF_PUNJAB"]


def extract_rows(regen_text):
    s = regen_text.index("const CHAR_MODEL_DEFAULTS = {")
    e = regen_text.index("\n};", s)
    dblk = regen_text[s:e]
    s2 = regen_text.index("const MODEL_LIBRARY = [")
    e2 = regen_text.index("\n];", s2)
    lblk = regen_text[s2:e2]
    drows, lrows = [], []
    for key in D1_KEYS:
        m = re.search(r"^  %s:\{url:'[^']*',name:'(?:[^'\\]|\\.)*'\},?$" % key,
                      dblk, re.M)
        assert m, "no default row for %s in regen" % key
        drows.append(m.group(0))
        ms = [mm.group(0) for mm in re.finditer(
            r"^  \{ name:'(?:[^'\\]|\\.)*', url:'[^']*', charKey:'%s' \},?$" % key,
            lblk, re.M)]
        assert len(ms) == 1, "%s: %d library rows in regen" % (key, len(ms))
        lrows.append(ms[0])
    return drows, lrows


def splice_block(text, start_marker, end_marker, rows):
    s = text.index(start_marker)
    e = text.index(end_marker, s)
    block = text[s:e]
    # Rows are appended at the end of the block, after the last row line.
    # The block ends with the last row + optional blank line(s).
    stripped = block.rstrip("\n")
    assert stripped.endswith("},") or stripped.endswith("}"), \
        "unexpected block tail: %r" % stripped[-80:]
    new_block = stripped + "\n" + "\n".join(rows) + "\n"
    return text[:s] + new_block + text[e:]


def main():
    data = json.load(open(
        "/home/hatch/workspace/bannon-hunt-72/batch-d1/wiring_root/src/data/model_sources.json",
        encoding="utf-8"))
    for fname in ("BANNON_v150.html", "BANNON_v150.src.html"):
        base = open("/tmp/d1_base_%s" % fname.replace("BANNON_v150", "v150"),
                    encoding="utf-8").read()
        regen = open("/home/hatch/workspace/bannon-hunt-72/batch-d1/wiring_root/%s"
                     % fname, encoding="utf-8").read()
        drows, lrows = extract_rows(regen)
        out = splice_block(base, "const CHAR_MODEL_DEFAULTS = {", "\n};",
                           drows)
        out = splice_block(out, "const MODEL_LIBRARY = [", "\n];", lrows)
        log = []
        out = gen.apply_brick(out, data, log)
        assert log == ["brick: replaced BANNON_MODEL_SOURCES brick with current JSON"], log
        dest = ("/home/hatch/workspace/bannon-hunt-72/batch-d1/wiring_root/%s"
                % fname)
        open(dest, "w", encoding="utf-8").write(out)
        print("%s: spliced %d defaults + %d library rows, brick replaced "
              "(%d bytes)" % (fname, len(drows), len(lrows),
                             len(out.encode("utf-8"))))


if __name__ == "__main__":
    main()
