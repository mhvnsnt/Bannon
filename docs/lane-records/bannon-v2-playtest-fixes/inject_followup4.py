#!/usr/bin/env python3
"""Follow-up #4: AI roll-up on an idle player + pin 3-count never ending the match.

Run 6 proved both:
- BANNON_PINS runs its own setInterval (33ms, outside updateAI). Its VULNERABLE
  list included 'idle' and 'walk', so the CPU rolled P1 up for merely standing
  near it — 3 pins in one run, each zeroing P1's hp.
- The pin's 3-count set victim.hp = 0 directly, bypassing applyDamage (empty
  DMGLOG) AND the KO check (no per-frame KO check exists), so the match never
  ended — P1 just lay at 0hp and regenerated (112.5/probe from REGEN_RATE).
Fix: roll-ups need a genuinely hurt opponent; a 3-count declares the winner
like every other KO path (same 1600ms delayed declareWinner).
Applies identical edits to fixed_BANNON_v150.html and fixed_BANNON_v150.src.html.
"""
import sys

OLD_VULN = "var VULNERABLE = /^(stagger|stun|groggy|walk|idle|running|rebound|dazed|winded)$/i;"
NEW_VULN = ("var VULNERABLE = /^(stagger|stun|groggy|dazed|winded)$/i;  "
            "// v2-playtest: a roll-up needs a genuinely hurt opponent — 'idle'/'walk' let the CPU roll up a man just standing there (run 6: P1 flattened 3x for walking up to the CPU)")

OLD_PIN = """        if (refCount >= countTo && !escaped) {
          victim.hp = 0;"""
NEW_PIN = """        if (refCount >= countTo && !escaped) {
          victim.hp = 0;
          // v2-playtest: a 3-count IS the finish — declare the winner like every other KO path.
          // Before this the pin zeroed hp without ending the match (no per-frame KO check exists),
          // so the pinned fighter just lay at 0hp and regenerated (run 6: P1 pinned 3x, match never ended).
          if (!victim._koTriggered){ victim._koTriggered = true; setTimeout(function(){ try{ declareWinner(attacker); }catch(e){} }, 1600); }"""

for path in ("fixed_BANNON_v150.html", "fixed_BANNON_v150.src.html"):
    s = open(path, encoding="utf-8").read()
    if s.count(OLD_VULN) != 1:
        sys.exit(f"{path}: VULNERABLE anchor count {s.count(OLD_VULN)} (want 1)")
    if s.count(OLD_PIN) != 1:
        sys.exit(f"{path}: pin anchor count {s.count(OLD_PIN)} (want 1)")
    s = s.replace(OLD_VULN, NEW_VULN).replace(OLD_PIN, NEW_PIN)
    open(path, "w", encoding="utf-8").write(s)
    print(path, "patched (2 edits)")
print("follow-up #4 injected into both fixed files")
