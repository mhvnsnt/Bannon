#!/usr/bin/env python3
"""build-bf01-manifests.py — prepare the bf01 moveset + .mcd-handoff push (lane k).

Runs ON the Oracle VM after pull-bf01-only.sh completes. Builds push
manifests (Bannon + WWE-2k-repo) for push_vm.py:
  - 13 raw create-moveset .jsfbs -> assets/reference/wwe2k26/create-moveset/raw/
  - 13 decoded JSON dumps -> assets/reference/wwe2k26/create-moveset/decoded/
  - bf01 .mcd handoff doc -> assets/reference/wwe2k26/bf01-mcd-handoff.md
    (built from /data/2k/extracted/k-bf01-mcd-handoff.txt: 1,237 VM paths)
  - README for the create-moveset dir.

Usage: python3 build-bf01-manifests.py
Writes: /data/2k/extracted/manifest-bf01-bannon.json,
        /data/2k/extracted/manifest-bf01-wwe.json,
        /data/2k/extracted/pr-k-bf01.md,
        /data/2k/extracted/bf01-mcd-handoff.md
"""
import json
import os

EXTRACTED = "/data/2k/extracted"
SUBSETS = "/data/2k/extracted/2k26-subsets/bakedfile01"
MOVESET_DIR = os.path.join(SUBSETS, "UI/Projects/2K21_CREATE/create_moveset")
DECODED_DIR = os.path.join(EXTRACTED, "bf01-moveset-decoded")
HANDOFF_TXT = os.path.join(EXTRACTED, "k-bf01-mcd-handoff.txt")

FILES_13 = [
    "CAM_ai_attributes.jsfb", "CAM_attributes.jsfb",
    "moveset_ai_select.jsfb", "moveset_combo_select.jsfb",
    "moveset_copy_from_superstar.jsfb", "moveset_help.jsfb",
    "moveset_mainmenu.jsfb", "moveset_mainmenu_combo.jsfb",
    "moveset_practice_match_options.jsfb", "moveset_preview_moves.jsfb",
    "moveset_superstar_nameplate_placement.jsfb",
    "moveset_swap_moves_replace.jsfb", "moveset_swap_moves_select.jsfb",
]


def main():
    files = []
    for name in FILES_13:
        raw = os.path.join(MOVESET_DIR, name)
        dec = os.path.join(DECODED_DIR, name + ".dump.json")
        assert os.path.exists(raw), f"missing raw {raw}"
        assert os.path.exists(dec), f"missing decoded {dec}"
        files.append((raw, f"assets/reference/wwe2k26/create-moveset/raw/{name}"))
        files.append((dec, f"assets/reference/wwe2k26/create-moveset/decoded/{name}.dump.json"))
    print(f"moveset files: {len(files)} (13 raw + 13 decoded)")

    # handoff md from the staged-paths txt
    lines = open(HANDOFF_TXT).read().splitlines()
    header = [l for l in lines if l.startswith("#")]
    paths = [l for l in lines if l.endswith(".mcd")]
    assert len(paths) == 1237, f"expected 1237 .mcd paths, got {len(paths)}"
    from collections import Counter
    by_top = Counter(p.split("/2k26-subsets/bakedfile01/")[1].split("/")[0] for p in paths)
    handoff_md = os.path.join(EXTRACTED, "bf01-mcd-handoff.md")
    with open(handoff_md, "w") as f:
        f.write("# bf01 .mcd handoff — lane (k), 2026-11-22\n\n")
        f.write("Source: bakedfile01.cak re-extracted from fg-01.bin (WWE 2K26 "
                "[FitGirl HV Repack] v1.06) on bannon-oracle-vm; CAK sha256 "
                "460f29af... verified, then deleted (streaming).\n\n")
        f.write("Staged on the VM under `/data/2k/extracted/2k26-subsets/bakedfile01/`.\n\n")
        f.write("**Owners:** models lane (b) for `Characters/*`; arena-files lane "
                "(e2) for `Arena/` + `Props/` + `Belts/` + `Audience/`. "
                "Lane (k) does NOT convert .mcds.\n\n")
        f.write(f"**Counts:** 1,237 total = 110 already staged "
                f"(36 Arena + 36 Characters + 38 Props, size-verified) + "
                f"1,127 pulled by lane (k) (Props 744, Belts 288, "
                f"Characters 73, Audience 22).\n\n")
        f.write("By top folder: " + ", ".join(f"{k} {v}" for k, v in sorted(by_top.items())) + ".\n\n")
        f.write("## Staged paths (VM)\n\n```\n")
        f.write("\n".join(paths))
        f.write("\n```\n")
    files.append((handoff_md, "assets/reference/wwe2k26/bf01-mcd-handoff.md"))
    print(f"handoff md written: {len(paths)} paths")

    readme = os.path.join(EXTRACTED, "create-moveset-README.md")
    open(readme, "w").write(
        "# 2K26 create-a-moveset layout files (bf01)\n\n"
        "The 13 create-a-moveset screen-layout `.jsfb` files from "
        "`UI/Projects/2K21_CREATE/create_moveset/` in bakedfile01.cak "
        "(FitGirl v1.06 re-extract, lane (k), 2026-11-22).\n\n"
        "- `raw/` — the 13 original .jsfb files (6.5 MB).\n"
        "- `decoded/` — FlatBuffers dumps via `tools/jsfb_dump.py` "
        "(lane (f)'s decoder, PR #325). file_id `Scre` (screen layouts).\n\n"
        "Every missing creator feature has its layout file here: swap move "
        "(`moveset_swap_moves_select` / `moveset_swap_moves_replace`), "
        "practice play (`moveset_practice_match_options`), combo screen "
        "(`moveset_combo_select`, `moveset_mainmenu_combo`), AI attributes "
        "(`CAM_ai_attributes`, `moveset_ai_select`), copy-from-superstar "
        "(`moveset_copy_from_superstar`), move previews "
        "(`moveset_preview_moves`).\n"
    )
    files.append((readme, "assets/reference/wwe2k26/create-moveset/README.md"))

    pr_body = """2K26 bf01: create-a-moveset layouts + .mcd handoff (lane k)

bakedfile01.cak re-extracted from fg-01.bin (FitGirl v1.06) on
bannon-oracle-vm (sha256 460f29af... verified, CAK deleted after pull).

- The 13 create-a-moveset layout .jsfbs (raw + FlatBuffers-decoded JSONs)
  under assets/reference/wwe2k26/create-moveset/ — every missing creator
  feature has its layout file here (swap move, practice play, combo
  screen, AI attributes, copy-from-superstar, move previews).
- bf01 .mcd handoff doc (1,237 arena/props/belts .mcds staged on the VM;
  110 were already staged, 1,127 pulled by this lane). Models lane (b)
  owns Characters/* conversion; arena-files lane (e2) owns the rest.
  This lane does NOT convert .mcds.

Part of Mars's 100% unpack order (2026-11-22). Same files land in
WWE-2k-repo under the same paths (two-repo order).
"""
    open(os.path.join(EXTRACTED, "pr-k-bf01.md"), "w").write(pr_body)

    commit_msg = """2K26 bf01: create-a-moveset layouts + .mcd handoff (lane k)

13 create-moveset .jsfb layouts (raw + decoded JSONs) from bf01 +
handoff doc for the 1,237 staged arena/props/belts .mcds.
Part of Mars's 100% unpack order (2026-11-22)."""

    def build_manifest(branch, base, ckpt):
        return {
            "branch": branch, "base": base, "checkpoint": ckpt, "workers": 4,
            "commits": [
                {"message": commit_msg,
                 "files": [{"local": l, "repo": r} for l, r in files]},
            ],
            "pr": {"title": "2K26 bf01: create-a-moveset layouts + .mcd handoff (lane k)",
                   "body_file": os.path.join(EXTRACTED, "pr-k-bf01.md")},
        }

    json.dump(build_manifest("muse/k-bf01-moveset", "muse/web-upgrade",
                             os.path.join(EXTRACTED, "push-k-bf01-bannon.json")),
              open(os.path.join(EXTRACTED, "manifest-bf01-bannon.json"), "w"), indent=1)
    json.dump(build_manifest("muse/k-bf01-moveset", "main",
                             os.path.join(EXTRACTED, "push-k-bf01-wwe.json")),
              open(os.path.join(EXTRACTED, "manifest-bf01-wwe.json"), "w"), indent=1)
    print("manifests written: manifest-bf01-bannon.json, manifest-bf01-wwe.json")


if __name__ == "__main__":
    main()
