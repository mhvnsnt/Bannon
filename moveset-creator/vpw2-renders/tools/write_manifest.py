#!/usr/bin/env python3
"""Write renders/manifest.json for the VPW2 roster renders.

roster-id -> {vpw2, name, full, head, status, reason, notes}
status: ok (both files exist and are non-empty) or failed.
"""
import json, os

WD = "/home/hatch/workspace/creator-vpw2-renders"
mapping = json.load(open(f"{WD}/work/mapping.json"))

# known per-wrestler caveats (pipeline notes, not failures)
NOTES = {
    # D11 boots: Upper Leg textures are transparent knee bands (layered
    # in-game); boot upper_legs ignored in assembly, legs stay skin/attire.
    'masakatsu-funaki': 'D11 boots: transparent knee-band upper-leg layer not applied (legs show attire/skin)',
    'nobuhiro-takama': 'D11 boots: transparent knee-band upper-leg layer not applied (legs show attire/skin)',
    # tall-neck variants: variant-0 neck swapped in (see assemble_all.py)
    'hiro-saito': 'long-hair variant 1: normal-height neck swapped in (tall neck reads as giraffe neck in front portrait)',
    'kazuo-yamazaki': 'long-hair variant 1: normal-height neck swapped in (tall neck reads as giraffe neck in front portrait)',
    'riki-choshu': 'long-hair variant 1: normal-height neck swapped in (tall neck reads as giraffe neck in front portrait)',
    'shinya-hashimoto': 'long-hair variant 1: normal-height neck swapped in (tall neck reads as giraffe neck in front portrait)',
    'king-kong-freddie': 'long-hair variant 11: normal-height neck swapped in (tall neck reads as giraffe neck in front portrait)',
    'scott-norton': 'long-hair variant 11: normal-height neck swapped in (tall neck reads as giraffe neck in front portrait)',
    # game-faithful: VPW2 default costume 0 has Facepaint 0 for Muta
    'great-muta': 'game-faithful: VPW2 default costume has no face paint (Facepaint byte 0); his paint is not in costume 0 data',
}

man = {}
n_full = n_head = n_ok = 0
for rid, v in sorted(mapping.items(), key=lambda kv: kv[1]['vpw2']):
    full = f"renders/{rid}.jpg"
    head = f"renders/{rid}-head.jpg"
    full_ok = os.path.exists(f"{WD}/{full}") and os.path.getsize(f"{WD}/{full}") > 0
    head_ok = os.path.exists(f"{WD}/{head}") and os.path.getsize(f"{WD}/{head}") > 0
    n_full += full_ok
    n_head += head_ok
    if full_ok and head_ok:
        status, reason = "ok", ""
        n_ok += 1
    else:
        missing = [n for n, ok in (("full-body", full_ok), ("headshot", head_ok)) if not ok]
        status, reason = "failed", f"missing: {', '.join(missing)}"
    entry = {"vpw2": v['vpw2'], "name": v['name'],
             "full": full if full_ok else None,
             "head": head if head_ok else None,
             "status": status, "reason": reason}
    if v.get('mask'):
        entry["masked"] = True
        entry.setdefault("notes", []).append(
            "mask model mapping is a best-effort hypothesis (verified visually on Liger)")
    if rid in NOTES:
        entry.setdefault("notes", []).append(NOTES[rid])
    man[rid] = entry

with open(f"{WD}/renders/manifest.json", "w") as f:
    json.dump(man, f, indent=2)
print(f"wrote renders/manifest.json: {len(man)} wrestlers, "
      f"full-body {n_full}, headshots {n_head}, both ok {n_ok}")
