"""Wire the Mangle Cactus attires into the repo files (API-route prep).

1. Copy the CACTUS_JACK entry VERBATIM from the wave3a branch's
   model_sources.json into the web-upgrade one (PR #222 is unmerged, so
   web-upgrade has no Cactus yet — this PR must be self-contained).
2. Add the two Mangle attires (classic -> ring2, alternate -> entrance2;
   the alt generator only reads ring1/entrance1/ring2/entrance2) +
   model_sources rows + a bio note.
3. Run the REFRESHING gen_model_wiring.py (wave3a's version, with NEW_CANON
   trimmed to the characters this JSON actually has — the web-upgrade
   skipping version never wires characters added after the first run).
   The trimmed NEW_CANON unions with PR #222's at merge time (as the
   generator's own comment anticipates).

Usage: python3 wire_mangle.py
Inputs: api_tree/ (from api_fetch.py). Outputs: api_tree/src/data/
model_sources.json (updated), api_tree/BANNON_v150.html + .src.html
(wired), api_tree/tools/models/gen_model_wiring.py (refreshing version).
"""
import json
import os
import re
import subprocess
import sys

WORK = os.path.dirname(os.path.abspath(__file__))
TREE = os.path.join(WORK, "api_tree")

CLASSIC_GLB = "assets/models/2k26/cactus_jack/cactus_jack_classic.glb"
ALT_GLB = "assets/models/2k26/cactus_jack/cactus_jack_alternate.glb"

MANGLE_BIO_NOTE = (" Mangle customizations (2026-11-21, muse/mangle-customize):"
                   " Classic (flannel vest + WANTED tee + ripped jeans + brown"
                   " boots) and Alternate (black studded vest + THE ICON MANGLE"
                   " skull tee + chained pants + spiked bands + barbed-wire"
                   " boot), retextured from Mars's concept art on the No Way"
                   " Out base. Mangle (Mankind, stock 246) + Guy Hate (Dude"
                   " Love, stock 247) wait on the FitGirl unpack for their"
                   " .mcds.")


def main():
    wu = json.load(open(os.path.join(TREE, "src/data/model_sources.json")))
    w3 = json.load(open(os.path.join(TREE, "wave3a_model_sources.json")))
    w3_cactus = next(c for c in w3["characters"] if c["key"] == "CACTUS_JACK")
    assert not any(c["key"] == "CACTUS_JACK" for c in wu["characters"]), \
        "web-upgrade already has CACTUS_JACK — re-check the base"
    cactus = json.loads(json.dumps(w3_cactus))  # verbatim copy
    # add the Mangle attires (4-slot schema: ring1/ring2/entrance1/entrance2)
    cactus["attires"]["ring2"] = {"glb": CLASSIC_GLB,
                                  "label": "Classic - Icon Mangle"}
    cactus["attires"]["entrance2"] = {"glb": ALT_GLB,
                                      "label": "Alternate - Icon Mangle"}
    cactus["model_sources"].append({
        "attire": "Classic - Icon Mangle",
        "game": "WWE 2K25 (pudabrown mod, Mangle retexture)",
        "glb": CLASSIC_GLB, "measured_height_m": 2.003,
        "rig": "329-joint 2K25", "rigged": True, "scale": 1.0,
        "status": "rigged"})
    cactus["model_sources"].append({
        "attire": "Alternate - Icon Mangle",
        "game": "WWE 2K25 (pudabrown mod, Mangle retexture)",
        "glb": ALT_GLB, "measured_height_m": 2.003,
        "rig": "329-joint 2K25", "rigged": True, "scale": 1.0,
        "status": "rigged"})
    cactus["bio"] = cactus["bio"] + MANGLE_BIO_NOTE
    wu["characters"].append(cactus)
    with open(os.path.join(TREE, "src/data/model_sources.json"), "w") as f:
        json.dump(wu, f, ensure_ascii=False, indent=2)
        f.write("\n")
    print(f"model_sources.json: {len(wu['characters'])} characters "
          f"(+CACTUS_JACK with 4 attires)")

    # refreshing generator, NEW_CANON trimmed to the chars this JSON has
    gen = open(os.path.join(TREE, "wave3a_gen_model_wiring.py")).read()
    gen = gen.replace(
        "NEW_CANON = ['KIKO_TANAKA', 'VAIN_ABEL', 'BUFFALO_BILL',\n"
        "             'KEVIN_NASH', 'THE_ROCK', 'CHRIS_JERICHO', 'SCOTT_STEINER',\n"
        "             'CACTUS_JACK', 'TITUS_ONEIL',\n"
        "             'STING']",
        "NEW_CANON = ['KIKO_TANAKA', 'VAIN_ABEL', 'BUFFALO_BILL',\n"
        "             'CACTUS_JACK']  # mangle lane: only the chars this\n"
        "             # branch's JSON has (the other wave-3a keys live on\n"
        "             # PR #222; the merge-time union is the end state)")
    assert "'CACTUS_JACK']" in gen, "NEW_CANON trim failed"
    # strip the now-stale Sting comment block attached to NEW_CANON
    gen = re.sub(r"  # wave 3a follow-up \(2026-11-21\): Sting was\n"
                 r"(  # .*\n)+", "", gen)
    with open(os.path.join(TREE, "tools/models/gen_model_wiring.py"),
              "w") as f:
        f.write(gen)
    print("generator: refreshing version, NEW_CANON trimmed to CACTUS_JACK")

    # run the generator against the api tree
    r = subprocess.run([sys.executable,
                        os.path.join(TREE, "tools/models/gen_model_wiring.py"),
                        TREE], capture_output=True, text=True)
    print(r.stdout)
    if r.returncode != 0:
        print(r.stderr)
        raise SystemExit("generator failed")
    # verify the wiring landed in both HTML files
    for fname in ("BANNON_v150.html", "BANNON_v150.src.html"):
        text = open(os.path.join(TREE, fname), encoding="utf-8").read()
        for needle in ("CACTUS_JACK:{url:'assets/models/2k26/cactus_jack/"
                       "cactus_jack_default.glb'",
                       "CACTUS JACK · Classic - Icon Mangle",
                       "CACTUS JACK · Alternate - Icon Mangle",
                       "CACTUS_JACK: [ {id:'CACTUS_JACK_entrance1'",
                       '"CACTUS_JACK":2.003'):
            assert needle in text, f"{fname}: missing {needle[:60]}"
        print(f"{fname}: Cactus wiring verified (default + library + "
              f"alts + heights)")
    print("WIRE DONE")


if __name__ == "__main__":
    main()
