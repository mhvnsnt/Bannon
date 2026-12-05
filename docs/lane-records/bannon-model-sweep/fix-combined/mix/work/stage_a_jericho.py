#!/usr/bin/env python3
"""Stage A (jericho): fetch + SHA verify + seam/poke/gate BEFORE + render BEFORE."""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import mixlib as M

KEY = "jericho"
F = M.FILES[KEY]
before = os.path.join(M.WORK, "cur_jericho_before.glb")
fixed = os.path.join(M.STAGING, F["slug"] + ".glb")

print(f"=== {F['shipped']} ===", flush=True)
M.fetch_verified(F["shipped"], F["sha"], before)
print(f"  size {os.path.getsize(before)}", flush=True)

rb = M.scan_seam(before, F["shipped"])
sb = M.seam_summary(rb)
print(f"  seam before: {len(sb)} coincident pairs, flips={rb.get('total_flips')}", flush=True)
for p, v in sorted(sb.items(), key=lambda kv: -kv[1]["max"]):
    print(f"    {p}: mean {v['mean']:.2f} max {v['max']:.2f} qual={v['qual']}", flush=True)

gb = M.gate(before)
print(f"  gate before exit={gb['exit']}", flush=True)
print("  " + gb["out"].replace("\n", "\n  "), flush=True)

pb = M.poke(before)
print(f"  poke before: status={pb.get('status')} exposed={pb.get('n_exposed')} "
      f"regions={pb.get('regions')} diag={pb.get('diagnosis')}", flush=True)

M.render(before, F["slug"] + "_before")
M.crops(F["slug"], "before")
print("  rendered before + crops", flush=True)

M.update_result(KEY, shipped=F["shipped"], sha=F["sha"], slug=F["slug"],
                scan_before=sb, flips_before=rb.get("total_flips"),
                gate_before=gb, poke_before=pb, stage="A_before_done")
print("STAGE A DONE", flush=True)
