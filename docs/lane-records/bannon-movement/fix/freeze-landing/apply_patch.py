#!/usr/bin/env python3
"""Apply the FREEZE_FIX.md one-line patch to both engine files (splice, not rebuild:
the BPHYS module is inlined byte-identically into the dist, and a full rebuild would
pull in ~2,920 lines of pre-existing src/dist drift. The splice is provably
equivalent for this change — verified by the region diff)."""
import os, sys

BEFORE = "  function step(dt){ const w=window.__bpw; if(!w) return; _acc+=dt; let n=0; while(_acc>1/120 && n<5){ w.step(); _acc-=1/120; n++; } }"
AFTER = "  function step(dt){ const w=window.__bpw; if(!w) return; _acc+=dt; let n=0; while(_acc>1/120 && n<5){ try{ w.step(); }catch(e){ window.__rapierStepErrs=(window.__rapierStepErrs||0)+1; if(window.__rapierStepErrs<=3) console.warn('[BPHYS] world.step threw (caught, frame skipped):', e && e.message); _acc=0; break; } _acc-=1/120; n++; } }"

FILES = ["BANNON_v150.html", "BANNON_v150.src.html"]
os.makedirs("patched", exist_ok=True)
for name in FILES:
    with open(os.path.join("staging", name), "r", encoding="utf-8") as f:
        text = f.read()
    n = text.count(BEFORE)
    assert n == 1, f"{name}: BEFORE occurs {n}x, expected exactly 1"
    assert AFTER not in text, f"{name}: AFTER already present — patch already applied?"
    patched = text.replace(BEFORE, AFTER)
    with open(os.path.join("patched", name), "w", encoding="utf-8") as f:
        f.write(patched)
    print(f"{name}: patched 1 line")
print("PATCH APPLIED to both files")
