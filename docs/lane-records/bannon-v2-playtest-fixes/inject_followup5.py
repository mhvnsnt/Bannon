#!/usr/bin/env python3
"""Follow-up #5: AI reversal roll fires once per attack, not once per 90ms tick.

Run 7 proved it: both of P1's attacks were reversed (announce showed REVERSAL!,
P1 went to 'stumble', registerHit never fired, 0 damage). The reversal brick's
setInterval runs on REAL time (90ms) while the attack runs on GAME time
(dt-clamped to 0.05s), so at 1fps the 0.10-0.40 phase window lasts 2-3 real
seconds and the CPU rolled ~25 times per attack (~95% reversal). On a 60fps
phone the window lasts ~0.13s (1-2 rolls, ~11-21%). One roll per attack is
frame-rate independent and matches the phone behaviour.
Applies identical edits to fixed_BANNON_v150.html and fixed_BANNON_v150.src.html.
"""
import sys

OLD = """    // AI reversal roll: defenders read the same window, chance scales with stamina
    for (const f of fighters){ if (!f || f.isPlayer || f.isDown()) continue;
      const atk=f.opponent&&f.opponent();
      if (atk && atk.state==='attack' && atk.attackData){ const ph=atk.attackPhase||0;
        if (ph>=0.10 && ph<=0.40 && Math.hypot(atk.x-f.x,atk.z-f.z)<=1.9 && (f._revCd||0)<=0){
          const chance=0.05 + 0.06*Math.min(1,(f.stamina||0)/(f.maxStamina||100));
          if (Math.random()<chance) window.__tryReversal(f);
        } } }"""

NEW = """    // AI reversal roll: defenders read the same window, chance scales with stamina.
    // v2-playtest: ONE roll per attack, not one per 90ms tick. This interval runs on REAL
    // time while the attack runs on GAME time (dt-clamped to 0.05s), so at 1fps the phase
    // window lasts 2-3 real seconds and the CPU rolled ~25 times per attack (~95% reversal
    // — run 7: both of P1's attacks reversed, zero hits landed). One roll per attack is
    // frame-rate independent and matches the 60fps phone behaviour (1-2 rolls).
    for (const f of fighters){ if (!f || f.isPlayer || f.isDown()) continue;
      const atk=f.opponent&&f.opponent();
      if (!atk || atk.state!=='attack' || !atk.attackData){ f._revRolledFor=null; continue; }
      const ph=atk.attackPhase||0;
      if (ph>=0.10 && ph<=0.40 && Math.hypot(atk.x-f.x,atk.z-f.z)<=1.9 && (f._revCd||0)<=0){
        if (f._revRolledFor!==atk.attackData){
          f._revRolledFor=atk.attackData;
          const chance=0.05 + 0.06*Math.min(1,(f.stamina||0)/(f.maxStamina||100));
          if (Math.random()<chance) window.__tryReversal(f);
        }
      } }"""

for path in ("fixed_BANNON_v150.html", "fixed_BANNON_v150.src.html"):
    s = open(path, encoding="utf-8").read()
    if s.count(OLD) != 1:
        sys.exit(f"{path}: reversal anchor count {s.count(OLD)} (want 1)")
    s = s.replace(OLD, NEW)
    open(path, "w", encoding="utf-8").write(s)
    print(path, "patched (1 edit)")
print("follow-up #5 injected into both fixed files")
