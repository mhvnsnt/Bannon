#!/usr/bin/env python3
"""BANNON AUDIT FIXES — splice script.

Applies the audit-fix text edits + appends the audit fragments to the live
engine copy, producing BANNON_v150.auditfix.html (+ .src.html twin).

Base:  ~/workspace/bannon-audit-live/BANNON_v150.live.html
        83,977 lines, 5,614,597 B, md5 0618d0393f373a2964d370ae9e124fc9
Output: ~/workspace/bannon-audit-all/fixes/BANNON_v150.auditfix.html
        ~/workspace/bannon-audit-all/fixes/BANNON_v150.auditfix.src.html (twin)

Conventions (same bar as the fixes lane):
- Every exact-string edit is asserted to occur EXACTLY ONCE before replacing.
  Any miss fails loudly; never a silent partial splice.
- The two big dead-code deletions (C14, C15) use anchored span deletion
  instead of exact strings: their blank lines carry trailing spaces that
  make a verbatim paste fragile. The span is asserted by start/end anchors
  plus must-contain / must-not-contain checks.
- Fragments are appended as <script> blocks before the last </html> with
  <!-- BANNON AUDIT · <NAME> --> markers, each exactly once.
- Run: python3 splice_audit_fixes.py
  The script verifies the base md5, applies edits, appends fragments,
  writes both outputs, and prints a per-edit report. Exit non-zero on
  any failed assertion.

MERGE-JOB NOTE: this splice is proven against the LIVE copy. The merge job
applies it AFTER the playability + performance splices on the anim-live
engine; anchor compatibility with that combined engine must be re-verified
there (the combined engine is 6,622,245 B; see RECORD.md § "Merge notes").
If an anchor misses on the combined engine, the script fails loudly —
do NOT force it through.
"""
import hashlib, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
BASE = os.path.expanduser('~/workspace/bannon-audit-live/BANNON_v150.live.html')
BASE_MD5 = '0618d0393f373a2964d370ae9e124fc9'
OUT = os.path.join(HERE, 'BANNON_v150.auditfix.html')
OUT_SRC = os.path.join(HERE, 'BANNON_v150.auditfix.src.html')

FRAGMENTS = [
    ('AUDIT A1 BELL', '_frag_AUDIT_A1_BELL.js'),
    ('AUDIT A2 FALLS', '_frag_AUDIT_A2_FALLS.js'),
    ('AUDIT A5 INPUT', '_frag_AUDIT_A5_INPUT.js'),
    ('AUDIT A6 AI', '_frag_AUDIT_A6_AI.js'),
    ('AUDIT A12 FINISHER', '_frag_AUDIT_A12_FINISHER.js'),
    ('AUDIT A13 FEEDBACK', '_frag_AUDIT_A13_FEEDBACK.js'),
    ('AUDIT A18 TAUNT', '_frag_AUDIT_A18_TAUNT.js'),
    ('AUDIT R2 PREBAKE', '_frag_AUDIT_R2_PREBAKE.js'),
    ('AUDIT R3 TRON', '_frag_AUDIT_R3_TRON.js'),
    ('AUDIT R4 BBODY', '_frag_AUDIT_R4_BBODY.js'),
    ('AUDIT R5 DIRECTOR', '_frag_AUDIT_R5_DIRECTOR.js'),
    ('AUDIT R6 CLIPS', '_frag_AUDIT_R6_CLIPS.js'),
    ('AUDIT R7 LAZY', '_frag_AUDIT_R7_LAZY.js'),
]

# (id, old, new) — old must occur EXACTLY ONCE.
EDITS = []

def edit(eid, old, new):
    EDITS.append((eid, old, new))

# ---------------------------------------------------------------------------
# SPAN DELETIONS (C14, C15) — anchored start/end, asserted by content.
# ---------------------------------------------------------------------------
# C15: delete the FIRST BANNON_ITEMS IIFE (L45280-45340). The second copy
# (L45781+) is byte-identical and is the live one; the first only shadows it.
C15_START = "/* ===== AI-Studio module: BANNON_ITEMS (salvaged from rescue branch) ===== */"
C15_END = "  };\n})();"
C15_MUST_CONTAIN = ["function spawnWeapon(type, x, z)", "function dropWeapon(fighter)",
                    "const WEAPONS = ["]
C15_MUST_NOT_CONTAIN = ["BANNON_NEWS"]

# C14: delete startEntrance / updateEntrance (L45379-45407). Zero callers;
# entrances run through BANNON_WALKOUT + SEQ + BANNON_ENTRANCE.play.
C14_START = "  function startEntrance(fighter) {"
C14_END = "is ready for action!`, 'entrance');\n        }\n    }\n  }"
C14_MUST_CONTAIN = ["function updateEntrance(fighter)", "entrance_stage", "entrance_apron",
                    "entrance_ring"]

def apply_span_delete(src, eid, start, end, must_contain, must_not_contain, replacement):
    i = src.find(start)
    assert i >= 0, "%s: start anchor not found" % eid
    assert src.find(start, i + 1) < 0, "%s: start anchor not unique" % eid
    j = src.find(end, i)
    assert j >= 0, "%s: end anchor not found" % eid
    j += len(end)
    span = src[i:j]
    for m in must_contain:
        assert m in span, "%s: span missing %r" % (eid, m)
    for m in must_not_contain:
        assert m not in span, "%s: span wrongly contains %r" % (eid, m)
    return src[:i] + replacement + src[j:], len(span)

# ---------------------------------------------------------------------------
# A1 (M0) — bell gate: reset persistence + running-branch ceiling.
# (breakout feedback + stuck watchdog live in _frag_AUDIT_A1_BELL.js)
# ---------------------------------------------------------------------------
edit('A1-1 phase resetSeen var',
"""  var t0 = 0, presEnd = 0, sawEntrance = false, held = null, bellAt = 0, breakouts = 0;""",
"""  var t0 = 0, presEnd = 0, sawEntrance = false, held = null, bellAt = 0, breakouts = 0, resetSeen = 0;""")

edit('A1-2 phase reset persistence',
"""      if (S.match === 'ACTIVE' && g !== 'fight' && g !== 'pause'){
        if (g === 'winner' || g === 'roundend'){ S.match = 'FINISHED'; S.combat = 'POST_MATCH'; }
        else { S.match = 'IDLE'; S.pres = 'NONE'; S.combat = 'NONE'; }
        held = null; log('match over / left (' + g + ')');
        return;
      }""",
"""      if (S.match === 'ACTIVE' && g !== 'fight' && g !== 'pause'){
        // AUDIT A1: one stray gameState read must not nuke a live match —
        // require 3 consecutive ticks (300 ms) before resetting.
        if (++resetSeen < 3){ log('reset seen ' + resetSeen + '/3 (' + g + ')'); return; }
        resetSeen = 0;
        if (g === 'winner' || g === 'roundend'){ S.match = 'FINISHED'; S.combat = 'POST_MATCH'; }
        else { S.match = 'IDLE'; S.pres = 'NONE'; S.combat = 'NONE'; }
        held = null; log('match over / left (' + g + ')');
        return;
      }
      resetSeen = 0;""")

edit('A1-3 phase running-branch ceiling',
"""      if (running){ presEnd = 0; return; }               // a normal entrance is on screen: wait""",
"""      // AUDIT A1: even a running entrance must ring by the ceiling — a stuck
      // sequence can never hold the bell hostage.
      if (running){
        if (t0 && now() - t0 >= CEIL_MS) ring('ceiling (sequence stuck)');
        presEnd = 0; return;
      }               // a normal entrance is on screen: wait""")

# ---------------------------------------------------------------------------
# A2 (C1/C2) — pinfall / submission ends the match.
# Fall finish lives in _frag_AUDIT_A2_FALLS.js (__bannonFallFinish, 1.6 s
# deferral, sets _fallen, clears _koTriggered, calls declareWinner).
# ---------------------------------------------------------------------------
edit('A2-1 pin 3-count finishes',
"""          if (typeof announce === 'function') announce('referee: ' + (_WORD[countTo] || countTo) + ' PINNED!', attacker.opts && attacker.opts.name || 'BANNON');
          try{ if(window.BANNON_PINS) BANNON_PINS._fall(attacker, victim, PM); }catch(e){}""",
"""          if (typeof announce === 'function') announce('referee: ' + (_WORD[countTo] || countTo) + ' PINNED!', attacker.opts && attacker.opts.name || 'BANNON');
          // AUDIT A2: a fall finishes the match (MATCHRULES: falls, submissions
          // and count-outs finish matches — not the meter).
          if (typeof window.__bannonFallFinish === 'function') window.__bannonFallFinish(attacker, victim, 'PIN');
          try{ if(window.BANNON_PINS) BANNON_PINS._fall(attacker, victim, PM); }catch(e){}""")

edit('A2-2 PIN-type 3-count finishes',
"""        if (type === 'PIN' && victim){
          // trigger knockdown/KO
          if (victim.hp !== undefined) victim.hp = Math.max(0, victim.hp - 180);
          if (typeof announce === 'function') announce('1 … 2 … 3', attacker.opts&&attacker.opts.name||'BANNON');""",
"""        if (type === 'PIN' && victim){
          // trigger knockdown/KO
          if (victim.hp !== undefined) victim.hp = Math.max(0, victim.hp - 180);
          if (typeof announce === 'function') announce('1 … 2 … 3', attacker.opts&&attacker.opts.name||'BANNON');
          // AUDIT A2: a fall finishes the match.
          if (typeof window.__bannonFallFinish === 'function') window.__bannonFallFinish(attacker, victim, 'PIN');""")

edit('A2-3 SUBMISSION-match tapout finishes',
"""          if (window.MATCH_SETUP && MATCH_SETUP.matchType==='SUBMISSION'){
            if (victim.hp !== undefined) victim.hp = 0;
            if (typeof announce === 'function') announce('TAP OUT', (attacker.opts&&attacker.opts.name)||'');""",
"""          if (window.MATCH_SETUP && MATCH_SETUP.matchType==='SUBMISSION'){
            if (victim.hp !== undefined) victim.hp = 0;
            if (typeof announce === 'function') announce('TAP OUT', (attacker.opts&&attacker.opts.name)||'');
            // AUDIT A2: a tapout finishes the match.
            if (typeof window.__bannonFallFinish === 'function') window.__bannonFallFinish(attacker, victim, 'SUBMISSION');""")

edit('A2-4 any-match tapout finishes (clock expiry is just damage)',
"""          } else if (victim.hp !== undefined) victim.hp = Math.max(0, victim.hp - 120);""",
"""          } else if (victim.hp !== undefined) victim.hp = Math.max(0, victim.hp - 120);
          // AUDIT A2: a tapout finishes the match in ANY match type
          // (MATCHRULES: submissions finish matches — not the meter). A 4.4 s
          // clock expiry with no tap is just damage, not a finish.
          if (subTapped && typeof window.__bannonFallFinish === 'function') window.__bannonFallFinish(attacker, victim, 'SUBMISSION');""")

edit('A2-5 regen skips fallen fighters',
"""      var f = F[i]; if (!f) continue;
      if (f.hp == null) continue;""",
"""      var f = F[i]; if (!f) continue;
      if (f.hp == null) continue;
      if (f._fallen) continue;   // AUDIT A2: a fallen man does not regenerate back to life""")

edit('A2-6 resetForRound clears _fallen',
"""  this.downRest = 0; this._koTriggered = false; this.hitReaction = null;""",
"""  this.downRest = 0; this._koTriggered = false; this._fallen = false; this.hitReaction = null;""")

# ---------------------------------------------------------------------------
# A4 (C4) — quit-after-KO: a deferred declareWinner must not fire after the
# player has gone to the menu. One guard here covers every deferred KO site
# plus the fall finishes (A2).
# ---------------------------------------------------------------------------
edit('A4 declareWinner menu guard',
"""function declareWinner(winner){ endRound(winner); }""",
"""function declareWinner(winner){ if (typeof gameState !== 'undefined' && gameState === 'menu') return; endRound(winner); }  // AUDIT A4: quit during the 1.6 s deferral must not resurrect the winner screen""")

# ---------------------------------------------------------------------------
# A5 (F1) — PLAY AS P2 routing: the nine `const p = fighters[0]` input sites
# plus the reversal ticker and the two keyboard reversal callers.
# __playerFighter() (fragment A5) returns the isPlayer fighter, or null in
# AI-vs-AI (never falls back to fighters[0]). The typeof guard keeps the
# old behaviour if the fragment is ever absent.
# ---------------------------------------------------------------------------
_PF = "window.__playerFighter ? window.__playerFighter() : fighters[0]"
_PF_FN = "(typeof window.__playerFighter==='function')?window.__playerFighter():fighters[0]"

edit('A5-1 readPlayerInput',
"""function readPlayerInput(dt){
  const p = fighters[0];""",
"""function readPlayerInput(dt){
  const p = %s;""" % _PF)

edit('A5-2 performTaunt',
"""window.performTaunt = function(dir){
  const p = fighters[0];""",
"""window.performTaunt = function(dir){
  const p = %s;""" % _PF)

edit('A5-3 playerAttack',
"""function playerAttack(kind){
  const p = fighters[0];""",
"""function playerAttack(kind){
  const p = %s;""" % _PF)

edit('A5-4 keydown v sub handler',
"""      const p = fighters[0];
      if (p){
        const opp = p.opponent ? p.opponent() : (fighters[1]||null);""",
"""      const p = %s;
      if (p){
        const opp = p.opponent ? p.opponent() : (fighters[1]||null);""" % _PF)

edit('A5-5 getZoneContext',
"""    function getZoneContext(){
      const p = fighters[0];""",
"""    function getZoneContext(){
      const p = %s;""" % _PF)

edit('A5-6 updateGrapHUD',
"""    function updateGrapHUD(){
      const p = fighters[0];""",
"""    function updateGrapHUD(){
      const p = %s;""" % _PF)

edit('A5-7 finisherReady flash',
"""            const p = fighters[0];
            const fr = document.getElementById('finisherReady');""",
"""            const p = %s;
            const fr = document.getElementById('finisherReady');""" % _PF)

edit('A5-8 ZONE fire()',
"""    const fire = (e)=>{
      e.preventDefault(); markTouch();
      const p = fighters[0];""",
"""    const fire = (e)=>{
      e.preventDefault(); markTouch();
      const p = %s;""" % _PF)

edit('A5-9 callTagPartner',
"""      const p = fighters[0];
      if (!p || !p.isPlayer) return;""",
"""      const p = %s;
      if (!p || !p.isPlayer) return;""" % _PF)

edit('A5-10 reversal ticker prompt',
"""    const p=fighters[0];
    // prompt: show over the PLAYER when an incoming strike is in the reversal window""",
"""    const p=%s;
    // prompt: show over the PLAYER when an incoming strike is in the reversal window""" % _PF_FN)

edit('A5-11 block-button reversal',
"""      if (kind==='block'){ heldBtns['block']=true; if(window.__tryReversal) window.__tryReversal(fighters&&fighters[0]); }""",
"""      if (kind==='block'){ heldBtns['block']=true; if(window.__tryReversal) window.__tryReversal((typeof window.__playerFighter==='function')?window.__playerFighter():(fighters&&fighters[0])); }""")

edit('A5-12 keyboard reversal',
"""    if ((e.key==='Shift'||e.key.toLowerCase()==='h') && !e.repeat && typeof fighters!=='undefined' && fighters) window.__tryReversal(fighters[0]);""",
"""    if ((e.key==='Shift'||e.key.toLowerCase()==='h') && !e.repeat && typeof fighters!=='undefined' && fighters) window.__tryReversal(%s);""" % _PF_FN)

# ---------------------------------------------------------------------------
# A6 (F2/C8) — the eight live:false types: flip the three that ARE armed
# (LADDER/CASKET/INFERNO have STIPS entries; the in-file comment says
# BANNON_BREAK made them real but live:false was never flipped) and refuse
# the rest at csStart with a clear message instead of starting a broken
# match. Owner question, flagged not decided: hide/disable the live:false
# types vs keep "(soon)".
# ---------------------------------------------------------------------------
edit('A6-1 LADDER live',
"""    { id:'LADDER',       label:'LADDER MATCH',        live:false },""",
"""    { id:'LADDER',       label:'LADDER MATCH',        live:true  },   // AUDIT A6: STIPS-armed, flipped live""")

edit('A6-2 CASKET live',
"""    { id:'CASKET',       label:'CASKET',              live:false },""",
"""    { id:'CASKET',       label:'CASKET',              live:true  },   // AUDIT A6: STIPS-armed, flipped live""")

edit('A6-3 INFERNO live',
"""    { id:'INFERNO',      label:'INFERNO',             live:false },""",
"""    { id:'INFERNO',      label:'INFERNO',             live:true  },   // AUDIT A6: STIPS-armed, flipped live""")

edit('A6-4 csStart refuses non-live types',
"""  document.getElementById('csStart').addEventListener('click', function(){
    var mode = MODES[sel.modeIdx].id;""",
"""  document.getElementById('csStart').addEventListener('click', function(){
    var mode = MODES[sel.modeIdx].id;
    // AUDIT A6: a type marked live:false has no engine behind it — refuse
    // with a clear message and stay on select instead of starting a
    // match that cannot work. (TAG/GAUNTLET/IQUIT/STRETCHER/KOTP.)
    var _mt = MATCH_TYPES[sel.typeIdx];
    if (_mt && !_mt.live){
      try{ if (typeof announce === 'function') announce(_mt.label + ' IS NOT IN THE GAME YET', 'coming soon — pick a live match type'); }catch(e){}
      return;
    }""")

# ---------------------------------------------------------------------------
# A3 (C3) — pause freezes the pin/sub minigames. Both ticks are wall-clock
# driven, so the guard freezes the clock bases too: the first tick after
# resume must not jump the needle, the hold clock, or the count.
# ---------------------------------------------------------------------------
edit('A3-1 sub tick pause guard',
"""      if (!meter._subActive){ clearInterval(tick); return; }
      needlePos += vel * dir;
      if (needlePos >= trackW){ needlePos = trackW; dir = -1; }
      if (needlePos <= 0){ needlePos = 0; dir = 1; }
      needle.style.left = (needlePos / trackW * 100) + '%';
      ticks++;""",
"""      if (!meter._subActive){ clearInterval(tick); return; }
      // AUDIT C3: pause freezes the minigame — the needle does not move,
      // the hold clock does not advance, and the dt base is frozen so the
      // first tick after resume does not jump.
      if (typeof gameState !== 'undefined' && gameState !== 'fight'){
        meter._subLastT = performance.now();
        meter._subT0 = (meter._subT0 || performance.now()) + 20;
        return;
      }
      needlePos += vel * dir;
      if (needlePos >= trackW){ needlePos = trackW; dir = -1; }
      if (needlePos <= 0){ needlePos = 0; dir = 1; }
      needle.style.left = (needlePos / trackW * 100) + '%';
      ticks++;""")

edit('A3-2 pin tick pause guard',
"""      if (!meter._subActive){ clearInterval(tick); return; }
      
      needlePos += vel * dir;""",
"""      if (!meter._subActive){ clearInterval(tick); return; }
      // AUDIT C3: pause freezes the count — the ref clock is wall-based
      // (_pinLastT), so freeze the base or the first tick after resume
      // would jump the count by up to 100 ms.
      if (typeof gameState !== 'undefined' && gameState !== 'fight'){ meter._pinLastT = performance.now(); return; }
      
      needlePos += vel * dir;""")

# ---------------------------------------------------------------------------
# A7 (C5/F11) — pause menu double-wire: the first binding (openCreator /
# openTuneLab) is dead — those buttons moved to the main-menu hub — while
# the second binding opens the real panels. Delete the first two lines.
# ---------------------------------------------------------------------------
edit('A7 delete dead pause _wire lines',
"""  _wire('btnPauseMoves',  typeof openCreator==='function'?openCreator:null);
  _wire('btnPauseModels', typeof openModelLab==='function'?openModelLab:null);
  _wire('btnPauseTune',   typeof openTuneLab==='function'?openTuneLab:null);""",
"""  // AUDIT A7: btnPauseMoves / btnPauseTune first bindings deleted — dead
  // (creator + tune lab moved to the main-menu hub); the second binding
  // below opens the real panels.
  _wire('btnPauseModels', typeof openModelLab==='function'?openModelLab:null);""")

# ---------------------------------------------------------------------------
# A14 (F8) — submission meter: honest hint, no leaked listeners, no
# double-fire into zoneAction().
# ---------------------------------------------------------------------------
edit('A14-1 sub hint wording',
"""tapHint.textContent = 'TAP ZONE BUTTON RAPIDLY TO ESCAPE'""",
"""tapHint.textContent = 'TIME IT — TAP ZONE WHEN THE NEEDLE IS IN THE GREEN'  // AUDIT A14: escape is needle-in-green timing, not mashing""")

edit('A14-2 resolved path cleans escape listeners',
"""        clearInterval(tick);
        meter.classList.remove('active');
        meter._subActive = false;
        if (type === 'PIN' && victim){""",
"""        clearInterval(tick);
        meter.classList.remove('active');
        meter._subActive = false;
        if (meter._cleanEscape) meter._cleanEscape();   // AUDIT A14: the resolved path leaked the escape listeners (startPin's endPin already does this)
        if (type === 'PIN' && victim){""")

edit('A14-3 escape path uses _cleanEscape',
"""        if (escapeBtn) escapeBtn.removeEventListener('mousedown', onEscape);""",
"""        if (meter._cleanEscape) meter._cleanEscape();   // AUDIT A14: was mousedown-only — touchstart + keydown leaked""")

edit('A14-4 fire() must not fall through to zoneAction during a minigame',
"""      const ctx = getZoneContext();

      // --- PIN COVER & GROUND MECHANICS ---""",
"""      const ctx = getZoneContext();

      // AUDIT A14: while a pin/sub meter is live, ZONE taps belong to the
      // meter's own onEscape handler — fire() must not fall through to
      // zoneAction() (ring exit / climb) mid-minigame.
      { var _m = document.getElementById('subMeter'); if (_m && _m._subActive) return; }

      // --- PIN COVER & GROUND MECHANICS ---""")

# ---------------------------------------------------------------------------
# A8 (F9) — LB tag: refuse unless the match is a tag match. TAG has no
# engine yet, so this refuses always today; the gate lifts automatically
# when TAG goes live.
# ---------------------------------------------------------------------------
edit('A8 callTagPartner TAG gate',
"""      if (p._tagCD && performance.now() - p._tagCD < 3000) return; // 3s cooldown""",
"""      if (p._tagCD && performance.now() - p._tagCD < 3000) return; // 3s cooldown
      // AUDIT A8: LB is a TAG button — it must not summon partners in a
      // singles match. TAG has no engine yet, so this refuses always until
      // TAG goes live; the gate lifts automatically then.
      if (typeof MATCH_SETUP === 'undefined' || !MATCH_SETUP || MATCH_SETUP.matchType !== 'TAG'){
        try{ if (typeof announce === 'function') announce('TAG MATCHES ARE NOT IN THE GAME YET', 'LB calls a tag partner — only in tag matches'); }catch(e){}
        return;
      }""")

# ---------------------------------------------------------------------------
# A15 (F10) — MOD+LB with a weapon in hand throws it (keyboard has T).
# ---------------------------------------------------------------------------
edit('A15 MOD+LB throws weapon',
"""      const fire = (e)=>{ e.preventDefault(); try{ markTouch && markTouch(); }catch(_){}
        let did=false;
        try{ if(window.__weaponCtx && window.__weaponCtx()){ window.__weaponToggle && window.__weaponToggle(); did=true; } }catch(_){}""",
"""      const fire = (e)=>{ e.preventDefault(); try{ markTouch && markTouch(); }catch(_){}
        let did=false;
        // AUDIT A15: MOD+LB with a weapon in hand THROWS it (keyboard has T).
        try{ if (window.heldBtns && window.heldBtns['mod'] && window.__weaponCtx && window.__weaponCtx()==='drop' && window.__weaponThrow){ window.__weaponThrow(); did=true; } }catch(_){}
        try{ if(!did && window.__weaponCtx && window.__weaponCtx()){ window.__weaponToggle && window.__weaponToggle(); did=true; } }catch(_){}""")

# ---------------------------------------------------------------------------
# F4 — the stick works during entrances: the fighter walks with the player
# while the presentation runs. Strikes still need the breakout
# (playerAttack's own gate is unchanged), so this is movement only.
# Owner question, flagged not decided: entrance-movement intent.
# ---------------------------------------------------------------------------
edit('F4 stick during entrances',
"""    if (_combat) readPlayerInput(dt);   // v117: read input on the REAL frame clock so controls stop lagging behind the slowed combat sim (SIM_PACE 0.85). AI + physics stay weighty on sdt; player intent/locomotion read crisp. Revert to sdt if you want input slowed to match.""",
"""    // AUDIT F4: the stick works during entrances — the walking man moves
    // with the player while the presentation runs. Strikes still need the
    // breakout (playerAttack's gate is unchanged): movement only.
    var _auditPF = null; try{ _auditPF = (typeof window.__playerFighter === 'function') ? window.__playerFighter() : ((typeof fighters !== 'undefined') ? fighters[0] : null); }catch(e){}
    var _auditEntering = !!(_auditPF && _auditPF._entering && _auditPF._entryPhase);
    if (_combat || _auditEntering) readPlayerInput(dt);   // v117: read input on the REAL frame clock so controls stop lagging behind the slowed combat sim (SIM_PACE 0.85). AI + physics stay weighty on sdt; player intent/locomotion read crisp. Revert to sdt if you want input slowed to match.""")

# ---------------------------------------------------------------------------
# C11 — restore: a saved finite timer needs its 1 s countdown re-armed,
# but ONLY when the CURRENT rules are finite (IRONMAN or a set limit).
# When the rules are INF today, startRound already wrote '∞' and a stale
# saved number must not overwrite it.
# ---------------------------------------------------------------------------
edit('C11 restore timer re-arm',
"""        if (s.roundTimer) {
          roundTimer = s.roundTimer;
          const tEl = document.getElementById('timer');
          if (tEl) tEl.textContent = roundTimer;
        }""",
"""        if (s.roundTimer) {
          // AUDIT C11: only restore a finite timer when the CURRENT rules
          // are finite. When the rules are INF today, startRound already
          // wrote '∞' and there is no countdown to re-arm.
          var _fin = (window.MATCH_SETUP && MATCH_SETUP.matchType==='IRONMAN') ||
            (window.MATCH_RULES && window.MATCH_RULES.time != null && window.MATCH_RULES.time !== 'INF');
          if (_fin){
            roundTimer = s.roundTimer;
            const tEl = document.getElementById('timer');
            if (tEl) tEl.textContent = roundTimer;
            if (roundTimerInterval) clearInterval(roundTimerInterval);
            roundTimerInterval = setInterval(()=>{
              if (gameState!=='fight') return;
              if (window.__officialMatch === false) return;
              roundTimer--;
              const _tEl=document.getElementById('timer');
              _tEl.textContent = roundTimer;
              if (roundTimer<=10) _tEl.classList.add('warning'); else _tEl.classList.remove('warning');
              if (roundTimer<=0){ clearInterval(roundTimerInterval); timeUp(); }
            },1000);
          }
        }""")

# ---------------------------------------------------------------------------
# C12 — the ARENA CREATOR and ENTRANCE hub tiles work (they cycle presets /
# open the entrance editor); the "soon" class/badge lies. Remove it.
# ---------------------------------------------------------------------------
edit('C12 arena creator tile',
"""      <button class="hub-tile soon" id="btnHubArenaEd"><span class="hub-ico">🛠️</span><span class="hub-lbl">ARENA CREATOR</span></button>""",
"""      <button class="hub-tile" id="btnHubArenaEd"><span class="hub-ico">🛠️</span><span class="hub-lbl">ARENA CREATOR</span></button>""")

edit('C12 entrance tile',
"""      <button class="hub-tile soon" id="btnHubEntrance"><span class="hub-ico">🎆</span><span class="hub-lbl">ENTRANCE</span></button>""",
"""      <button class="hub-tile" id="btnHubEntrance"><span class="hub-ico">🎆</span><span class="hub-lbl">ENTRANCE</span></button>""")

# ---------------------------------------------------------------------------
# B2 — one version authority: delete the three competing badge writers and
# CODEX's title/badge writes; extend bumpVersion's sweep to the footer's
# leading "v77 · …" token. BANNON_VERSION ('v160') stays the single source;
# the merge job stamps __BANNON_BUILD__ and bumps the literal version.
# ---------------------------------------------------------------------------
edit('B2-1 delete v77 badge writer',
"""  // Update version badge
  const vb=document.getElementById('ver-badge'); if(vb) vb.textContent='BANNON v77';""",
"""  // AUDIT B2: deleted competing badge writer — bumpVersion() owns the badge.""")

edit('B2-2 delete v78 badge writer',
"""const vb = document.getElementById('ver-badge'); if(vb) vb.textContent = 'BANNON v78';""",
"""// AUDIT B2: deleted competing badge writer — bumpVersion() owns the badge.""")

edit('B2-3 delete v118 badge writer',
"""  const vb=document.getElementById('ver-badge'); if(vb) vb.textContent='BANNON v118';""",
"""  // AUDIT B2: deleted competing badge writer — bumpVersion() owns the badge.""")

edit('B2-4 CODEX stops writing title/badge',
"""  function paint(){
    try{ document.title='BANNON — FIGHTER '+ver(); }catch(e){}
    var b=document.getElementById('ver-badge');
    if(!b){ b=document.createElement('div'); b.id='ver-badge';
      b.style.cssText='position:fixed;top:2px;right:6px;z-index:99999;font:bold 9px var(--f-ui);color:#ffb000;opacity:0.55;pointer-events:none;text-shadow:0 0 4px #000;';
      (document.body||document.documentElement).appendChild(b); }
    b.textContent='BANNON '+ver();
  }""",
"""  // AUDIT B2: CODEX no longer writes the title or the version badge —
  // BANNON_VERSION / bumpVersion() is the single source of truth.
  function paint(){ /* version is owned by bumpVersion() */ }""")

edit('B2-5 bumpVersion sweep catches the footer token',
"""    document.querySelectorAll('div,span').forEach(el => {
      const tx = (el.textContent||'').trim();
      if (/^v\\d{2,3}$/.test(tx) || /^BANNON v\\d{2,3}$/.test(tx))
        el.textContent = el.textContent.replace(/v\\d+/, V);
    });""",
"""    document.querySelectorAll('div,span').forEach(el => {
      const tx = (el.textContent||'').trim();
      if (/^v\\d{2,3}$/.test(tx) || /^BANNON v\\d{2,3}$/.test(tx))
        el.textContent = el.textContent.replace(/v\\d+/, V);
      // AUDIT B2: the menu footer starts with a bare version token
      // ("v77 · WWE 2K26 CONTROLS …") — rewrite the leading token too.
      else if (/^v\\d{2,3}\\s/.test(tx))
        el.textContent = el.textContent.replace(/^v\\d{2,3}/, V);
    });""")

# ---------------------------------------------------------------------------
# B3 — white pixel block: entrance smoke is untextured square points growing
# to ~2.1 m, additive — a large white pixelated block. Fix: a shared
# soft-dot sprite for all FX points, smoke on NormalBlending, smoke size
# capped at 0.9. Pyro sparks keep AdditiveBlending (small, brief) and also
# get the soft dot via _pts.
# ---------------------------------------------------------------------------
edit('B3-1 _pts soft-dot sprite + blend param',
"""  function _pts(n, color, size){ if(typeof THREE==='undefined'||typeof scene==='undefined') return null;
    const g=new THREE.BufferGeometry(); const pos=new Float32Array(n*3); g.setAttribute('position',new THREE.BufferAttribute(pos,3));
    const m=new THREE.PointsMaterial({ color:color, size:size||0.14, transparent:true, opacity:1, depthWrite:false, blending:THREE.AdditiveBlending });
    const p=new THREE.Points(g,m); p.frustumCulled=false; scene.add(p); return p; }""",
"""  // AUDIT B3: points with no map render as hard squares — the entrance
  // smoke grew into a large white pixelated block. One shared soft-dot
  // sprite (radial gradient) makes every FX point round and soft.
  var _softDotTex = null;
  function _softDot(){ if (_softDotTex) return _softDotTex;
    try{ var c=document.createElement('canvas'); c.width=64; c.height=64; var x=c.getContext('2d');
      var g=x.createRadialGradient(32,32,0,32,32,32); g.addColorStop(0,'rgba(255,255,255,1)'); g.addColorStop(0.4,'rgba(255,255,255,0.6)'); g.addColorStop(1,'rgba(255,255,255,0)');
      x.fillStyle=g; x.fillRect(0,0,64,64);
      _softDotTex = new THREE.CanvasTexture(c); }catch(e){ return null; }
    return _softDotTex; }
  function _pts(n, color, size, blend){ if(typeof THREE==='undefined'||typeof scene==='undefined') return null;
    const g=new THREE.BufferGeometry(); const pos=new Float32Array(n*3); g.setAttribute('position',new THREE.BufferAttribute(pos,3));
    const m=new THREE.PointsMaterial({ color:color, size:size||0.14, transparent:true, opacity:1, depthWrite:false, blending:(blend||THREE.AdditiveBlending), map:_softDot(), alphaTest:0.01 });
    const p=new THREE.Points(g,m); p.frustumCulled=false; scene.add(p); return p; }""")

edit('B3-2 smoke on NormalBlending',
"""  function smokePuff(x,z){ const P=_pts(40,0x555555,0.5);""",
"""  function smokePuff(x,z){ const P=_pts(40,0x555555,0.5,THREE.NormalBlending);  // AUDIT B3: grey smoke is not additive fire — additive grey adds up to white""")

edit('B3-3 smoke size cap',
"""e.P.material.opacity=Math.max(0,e.life*0.6); e.P.material.size+=0.02;""",
"""e.P.material.opacity=Math.max(0,e.life*0.6); e.P.material.size=Math.min(0.9, e.P.material.size+0.02);  // AUDIT B3: was unbounded (~2.1 m)""")

# ---------------------------------------------------------------------------
# B6 — no crowd: onArenaBuilt hid the old crowd BEFORE build() ran, so a
# failed 2K build left NO crowd at all. Reorder: only hide the old crowd
# once the 2K group is confirmed built and visible; on failure the old
# crowd stays. (Deeper cause — build() return, bowl transform, seat data —
# is the sourcing lane's open hunt per §9; this reorder guarantees a crowd
# is always visible either way.)
# ---------------------------------------------------------------------------
edit('B6 onArenaBuilt reorder',
"""    setOldCrowdVisible(false);
    if (build()){
      if (group) group.visible = true;
    }""",
"""    // AUDIT B6: never hide the old crowd until the 2K crowd is confirmed
    // built — build() can return false (no parent), and hiding first left
    // matches with NO crowd at all. The old crowd stays until the 2K group
    // exists and is visible; if the build fails, it stays visible.
    if (build()){
      if (group) group.visible = true;
      setOldCrowdVisible(false);
    } else {
      setOldCrowdVisible(true);
    }""")

# ---------------------------------------------------------------------------
# B7 — HUD overlap: #cawBtn (CREATE) and #ap-chip (AUTOPILOT) both sit
# bottom-left; the in-match HUD is never hidden when returning to the menu
# (setHud is select-screen-local; show('mainMenu') never hid it).
# ---------------------------------------------------------------------------
edit('B7-1 show() hides the match HUD on menu/winner screens',
"""  try{ if(id==='mainMenu') document.body.classList.remove('match-live'); }catch(e){}   // leaving a match -> creation/dev tools reachable on the menu again""",
"""  try{ if(id==='mainMenu') document.body.classList.remove('match-live');
    // AUDIT B7: the in-match HUD (#hud, #mobileControls, top-right buttons,
    // keyboard hints) was left visible behind the menu — hide it here.
    // Every route back into a match passes through the select screen, whose
    // setHud('') restores it; startFight restores it too (see below).
    if(id==='mainMenu' || id==='winnerMenu'){ ['hud','mobileControls','topRightBtns','kb-hints'].forEach(function(h){ var e=document.getElementById(h); if(e) e.style.display='none'; }); }
  }catch(e){}   // leaving a match -> creation/dev tools reachable on the menu again""")

edit('B7-2 startFight restores the match HUD',
"""  if (typeof clearActiveFightState==='function') clearActiveFightState();
  // (re)build fighters""",
"""  if (typeof clearActiveFightState==='function') clearActiveFightState();
  // AUDIT B7: restore the match HUD (show('mainMenu') hides it; rematch and
  // direct startFight paths bypass the select screen's setHud('')). Skipped
  // for select-screen previews, which must stay HUD-free.
  try{ if (!window.__PREVIEW_BUILD){ ['hud','mobileControls','topRightBtns','kb-hints'].forEach(function(h){ var e=document.getElementById(h); if(e) e.style.display=''; }); } }catch(e){}
  // (re)build fighters""")

edit('B7-3 ap-chip moves to top-right (was bottom-left, on top of CREATE)',
"""position:fixed;left:12px;bottom:calc(12px + env(safe-area-inset-bottom,0));z-index:9998;""",
"""position:fixed;right:6px;top:24px;z-index:9998;  /* AUDIT B7: was bottom-left, overlapping #cawBtn (CREATE) — now top-right below the ver-badge */""")

# ---------------------------------------------------------------------------
# R1/R10 — teardown dispose: remove() alone leaks GPU + physics state across
# rebuilds (every roster tap calls startFight). Drop the physics bodies,
# dispose the procedural body + shadow, and release only the GLB skeleton's
# bone textures — never shared GLB geometry/material (SkeletonUtils.clone
# shares them with the parse cache). _bmesh is disposed explicitly: the tag
# path re-parents it to arenaGroup, so disposing f.root alone would miss it.
# ---------------------------------------------------------------------------
_R1_BLOCK = """    // AUDIT R1/R10: remove() alone leaks GPU + physics state across
    // rebuilds (every roster tap calls startFight). Drop the physics
    // bodies, dispose the procedural body + shadow, and release only the
    // GLB skeleton's bone textures — never shared GLB geometry/material.
    // scene.remove is KEPT: disposeObject3D frees GPU resources but does
    // not detach the object. _bmesh is detached from its parent explicitly
    // (the tag path re-parents it to arenaGroup, outside f.root).
    try{ if (window.BPHYS){ window.BPHYS.dropAR(f); window.BPHYS.dropKD(f); } }catch(e){}
    try{ if (f._bmesh && window.disposeObject3D) window.disposeObject3D(f._bmesh); }catch(e){}
    try{ if (f._bmesh && f._bmesh.parent) f._bmesh.parent.remove(f._bmesh); }catch(e){}
    try{ if (f.root){ if (window.disposeObject3D) window.disposeObject3D(f.root); scene.remove(f.root); } }catch(e){}
    try{ if (f.shadow){ if (window.disposeObject3D) window.disposeObject3D(f.shadow); scene.remove(f.shadow); } }catch(e){}
    if(f.model){ try{ scene.remove(f.model); f.model.traverse(function(o){ try{ if (o.skeleton) o.skeleton.dispose(); }catch(e){} }); }catch(e){} f.model=null; }"""

edit('R1-1 startFight teardown dispose',
"""  for (const f of fighters){ scene.remove(f.root); scene.remove(f.shadow); if(f.model){ try{scene.remove(f.model);}catch(e){} f.model=null; } }""",
"""  for (const f of fighters){
%s
  }""" % _R1_BLOCK)

edit('R1-2 restore teardown dispose',
"""        for (const f of fighters) {
          scene.remove(f.root);
          scene.remove(f.shadow);
          if (f.model) { try { scene.remove(f.model); } catch(e){} }
        }""",
"""        for (const f of fighters) {
%s
        }""" % _R1_BLOCK.replace("    // AUDIT", "          // AUDIT").replace("\n    try{", "\n          try{").replace("\n    if(f.model)", "\n          if(f.model)"))

# ---------------------------------------------------------------------------
# R4 — BBODY dirty check: gate update(f) on the fragment helper
# (__bbodySkipUpdate). Roughness/paint lines stay outside the skip.
# ---------------------------------------------------------------------------
edit('R4 BBODY sync gate',
"""      if(on && f._bmesh){ update(f);""",
"""      if(on && f._bmesh){ if(!(window.__bbodySkipUpdate && window.__bbodySkipUpdate(f))) update(f);  // AUDIT R4: skip the re-morph when the pose hash is unchanged""")

# ---------------------------------------------------------------------------
# R7 — lazy-load the 4 eager JSONs (2.04 MB) off the boot path. Each eager
# load becomes an exposed ensure function, NOT called at eval; the R7
# fragment wires the first-use triggers. Fail-open everywhere.
# ---------------------------------------------------------------------------
edit('R7-1 core.json lazy head',
"""    window.__coreClipsReady = (async function(){""",
"""    window.__ensureCoreClips = function(){ if (window.__coreClipsReady) return window.__coreClipsReady; return (window.__coreClipsReady = (async function(){  // AUDIT R7: lazy — loads on first clip request, not at eval""")

edit('R7-2 core.json lazy tail',
"""      return 0;
    })();

    try {
        if (window.MANIFESTO) window.MANIFESTO.register({
            key: 'mocap.bulk_load',""",
"""      return 0;
    })()); };

    try {
        if (window.MANIFESTO) window.MANIFESTO.register({
            key: 'mocap.bulk_load',""")

edit('R7-3 moveset_sources lazy',
"""  load();
  // the roster module may load after this brick; retry the wrap until it sticks""",
"""  // AUDIT R7: lazy — the registry loads on first use (see _frag_AUDIT_R7_LAZY.js), not at eval.
  window.__ensureMovesetSources = function(){ if (loaded) return; load(); };
  // the roster module may load after this brick; retry the wrap until it sticks""")

edit('R7-4 variant_manifest lazy',
"""  load();

  window.BANNON_MOVE_VARIANTS = {""",
"""  // AUDIT R7: lazy — loads on first variant lookup, not at eval.
  window.__ensureVariantManifest = function(){ if (ST.manifest) return; load(); };

  window.BANNON_MOVE_VARIANTS = {""")

edit('R7-5 clips_available lazy head',
"""  (function loadAvail(){""",
"""  window.__ensureClipAvail = function(){ if (AVAIL) return; (function loadAvail(){  // AUDIT R7: lazy — loads on first __clipExists / clip load, not at eval""")

edit('R7-6 clips_available lazy tail',
"""  })();
  var KEYF = function(n){ return String(n||'').toUpperCase().replace(/[^A-Z0-9]/g, '_'); };""",
"""  })(); };
  var KEYF = function(n){ return String(n||'').toUpperCase().replace(/[^A-Z0-9]/g, '_'); };""")

edit('R7-7 clipExists triggers lazy load',
"""  function clipExists(c){
    if (!AVAIL) return true;                       // manifest not in yet — never block on a race
    return !!(AVAIL[c] || AVAIL[KEYF(c)]);
  }""",
"""  function clipExists(c){
    // AUDIT R7: first use triggers the lazy manifest load (fail-open until in).
    if (typeof window.__ensureClipAvail === 'function') window.__ensureClipAvail();
    if (!AVAIL) return true;                       // manifest not in yet — never block on a race
    return !!(AVAIL[c] || AVAIL[KEYF(c)]);
  }""")

# ---------------------------------------------------------------------------
# R8 — persist 6 s -> 60 s; HUD census on a separate 2 s throttle (the
# 500 ms FPS sample window is unchanged).
# ---------------------------------------------------------------------------
edit('R8-1 persist 60s',
"""  setInterval(function(){ if (ST.armed && ST.fps > 0) persist(); }, 6000);""",
"""  setInterval(function(){ if (ST.armed && ST.fps > 0) persist(); }, 60000);  // AUDIT R8: 6 s -> 60 s (localStorage write + full census every 6 s)""")

edit('R8-2 census 2s throttle',
"""        if (ST.hud && ST.hud.style.display !== 'none'){
          var c = census();
          ST.hud.textContent = ST.fps.toFixed(0) + ' FPS  ' + (TIERS[ST.tier || 0] || {}).name +
            '  ' + c.calls + ' calls  ' + (c.tris / 1000).toFixed(0) + 'k tri  ' +
            c.litLights + '/' + c.lights + 'L ' + c.shadowLights + 'S  ' + c.casters + ' cast';
          ST.hud.style.color = ST.fps >= 45 ? '#7CFC00' : ST.fps >= 25 ? '#ffd9a8' : '#ff6b6b';
        }""",
"""        if (ST.hud && ST.hud.style.display !== 'none'){
          // AUDIT R8: census() is a full scene traverse — throttle it to
          // 2 s. The 500 ms FPS sample window above is unchanged.
          var _nowC = (typeof performance !== 'undefined' && performance.now) ? performance.now() : Date.now();
          if (!ST._lastCensus || (_nowC - ST._lastCensus) >= 2000){
            ST._lastCensus = _nowC;
            var c = census();
            ST.hud.textContent = ST.fps.toFixed(0) + ' FPS  ' + (TIERS[ST.tier || 0] || {}).name +
              '  ' + c.calls + ' calls  ' + (c.tris / 1000).toFixed(0) + 'k tri  ' +
              c.litLights + '/' + c.lights + 'L ' + c.shadowLights + 'S  ' + c.casters + ' cast';
            ST.hud.style.color = ST.fps >= 45 ? '#7CFC00' : ST.fps >= 25 ? '#ffd9a8' : '#ff6b6b';
          }
        }""")

# ---------------------------------------------------------------------------
# R9 — allocation scratch vectors. worldJoint's return vector is NOT hoisted
# (it IS the return value; callers may hold it — aliasing risk). R5 already
# removes 60/frame of its calls when idle.
# ---------------------------------------------------------------------------
edit('R9-1 Spring3 hoisted scratch',
"""// ---- Critically damped spring (frame-rate independent, never explodes) ----
class Spring3 {""",
"""// ---- Critically damped spring (frame-rate independent, never explodes) ----
// AUDIT R9: hoisted scratch — one shared zero vector for the trauma-buffer
// decay (was one fresh Vector3 per joint-step, purely to represent zero)
// and one shared half-life map (was a fresh 19-key object per step).
const _SPRING_ZERO = new THREE.Vector3(0, 0, 0);
const _SPRING_HL_MAP = {pelvis:0.14,chest:0.14,spineMid:0.13,spineLow:0.13,head:0.10,neck:0.10,shL:0.09,shR:0.09,hipL:0.09,hipR:0.09,elL:0.07,elR:0.07,knL:0.07,knR:0.07,haL:0.05,haR:0.05,ftL:0.05,ftR:0.05};
class Spring3 {""")

edit('R9-2 Spring3 trauma lerp uses shared zero',
"""      owner.traumaBuffer[name].lerp(new THREE.Vector3(0, 0, 0), dt * 8);""",
"""      owner.traumaBuffer[name].lerp(_SPRING_ZERO, dt * 8);""")

edit('R9-3 Spring3 in-step _HL_MAP deleted',
"""    const _HL_MAP = {pelvis:0.14,chest:0.14,spineMid:0.13,spineLow:0.13,head:0.10,neck:0.10,shL:0.09,shR:0.09,hipL:0.09,hipR:0.09,elL:0.07,elR:0.07,knL:0.07,knR:0.07,haL:0.05,haR:0.05,ftL:0.05,ftR:0.05};
""",
"""""")

edit('R9-4 Spring3 hl lookup uses hoisted map',
"""    let hl = (this.name && _HL_MAP[this.name]) ? _HL_MAP[this.name] : halfLife;""",
"""    let hl = (this.name && _SPRING_HL_MAP[this.name]) ? _SPRING_HL_MAP[this.name] : halfLife;""")

edit('R9-5 camera pos lerp scratch',
"""  camPos.lerp(V3(ox, tgtY, oz), clamp(dt*lerpSpeedPos, 0, 1));""",
"""  if (!window.__auditCamPos) window.__auditCamPos = V3(0,0,0);
  camPos.lerp(window.__auditCamPos.set(ox, tgtY, oz), clamp(dt*lerpSpeedPos, 0, 1));  // AUDIT R9: scratch vector, not a fresh V3 per frame""")

edit('R9-6 camera look lerp scratch',
"""  camLook.lerp(V3(midX, lookHeight, midZ), clamp(dt*lerpSpeedLook, 0, 1));""",
"""  if (!window.__auditCamLook) window.__auditCamLook = V3(0,0,0);
  camLook.lerp(window.__auditCamLook.set(midX, lookHeight, midZ), clamp(dt*lerpSpeedLook, 0, 1));  // AUDIT R9: scratch vector, not a fresh V3 per frame""")

edit('R9-7 camShot lerps scratch',
"""      camPos.lerp(V3(_shot.px, _shot.py, _shot.pz), _w);
      camLook.lerp(V3(_shot.lx, _shot.ly, _shot.lz), _w);""",
"""      camPos.lerp(window.__auditCamPos.set(_shot.px, _shot.py, _shot.pz), _w);
      camLook.lerp(window.__auditCamLook.set(_shot.lx, _shot.ly, _shot.lz), _w);  // AUDIT R9: same scratch vectors""")

edit('R9-8 facial scratch hoist',
"""  const _origApplyMesh = Fighter.prototype.applyMesh;""",
"""  // AUDIT R9: scratch vectors for the facial intercept (was 3 fresh Vector3s
  // per applyMesh call, consumed immediately by addScaledVector).
  const _AUDIT_FWD = new THREE.Vector3(), _AUDIT_RGT = new THREE.Vector3(), _AUDIT_UP = new THREE.Vector3();
  const _origApplyMesh = Fighter.prototype.applyMesh;""")

edit('R9-9 facial scratch use',
"""      const localForward = new THREE.Vector3(0, 0, 1).applyQuaternion(hq);
      const localRight = new THREE.Vector3(1, 0, 0).applyQuaternion(hq);
      const localUp = new THREE.Vector3(0, 1, 0).applyQuaternion(hq);""",
"""      const localForward = _AUDIT_FWD.set(0, 0, 1).applyQuaternion(hq);
      const localRight = _AUDIT_RGT.set(1, 0, 0).applyQuaternion(hq);
      const localUp = _AUDIT_UP.set(0, 1, 0).applyQuaternion(hq);""")

# ---------------------------------------------------------------------------
# R11 — ERRLOG cap (200, drop oldest) + dedupe consecutive console.warns.
# ---------------------------------------------------------------------------
edit('R11-1 ERRLOG cap',
"""window.__logErr=function(tag,e){ try{ const s=tag+': '+((e&&e.message)||e)+(e&&e.stack?(' | '+String(e.stack).split('\\n')[1]||''):''); window.__ERRLOG.push(s);""",
"""window.__logErr=function(tag,e){ try{ const s=tag+': '+((e&&e.message)||e)+(e&&e.stack?(' | '+String(e.stack).split('\\n')[1]||''):''); window.__ERRLOG.push(s);
  // AUDIT R11: cap the log at 200 entries (drop oldest).
  while (window.__ERRLOG.length > 200) window.__ERRLOG.shift();""")

edit('R11-2 ERRLOG warn dedupe',
"""  try{ console.warn('[BANNON]', s); }catch(__){}""",
"""  // AUDIT R11: do not spam console.warn for repeats of the same message —
  // warn on change, or every 50th repeat.
  var _last = window.__ERRLOG_LAST || '';
  var _rep = (s === _last) ? ((window.__ERRLOG_REP || 0) + 1) : 0;
  window.__ERRLOG_REP = _rep;
  if (s !== _last || _rep % 50 === 0){ try{ console.warn('[BANNON]', s); }catch(__){} }
  window.__ERRLOG_LAST = s;""")

# ---------------------------------------------------------------------------
# R12 — resize debounce (250 ms trailing) on both listeners.
# ---------------------------------------------------------------------------
edit('R12-1 resize debounce camera/fx',
"""  window.addEventListener('resize', ()=>{
    camera.aspect=window.innerWidth/window.innerHeight; camera.updateProjectionMatrix();
    renderer.setSize(window.innerWidth, window.innerHeight);
    const fc=document.getElementById('fxCanvas'); fc.width=window.innerWidth; fc.height=window.innerHeight;
  });""",
"""  // AUDIT R12: 250 ms trailing debounce — a drag used to re-size the
  // renderer + fx canvas on every intermediate event.
  window.addEventListener('resize', (function(){ var _t=0; return function(){ clearTimeout(_t); _t=setTimeout(function(){
    camera.aspect=window.innerWidth/window.innerHeight; camera.updateProjectionMatrix();
    renderer.setSize(window.innerWidth, window.innerHeight);
    const fc=document.getElementById('fxCanvas'); fc.width=window.innerWidth; fc.height=window.innerHeight;
  }, 250); }; })());""")

edit('R12-2 resize debounce composer/bloom',
"""    window.addEventListener('resize', function(){
      try{
        if(window.__composer) window.__composer.setSize(window.innerWidth, window.innerHeight);
        if(window.__bloom && window.__bloom.setSize) window.__bloom.setSize(window.innerWidth, window.innerHeight);
      }catch(e){}
    });""",
"""    // AUDIT R12: 250 ms trailing debounce — same drag storm as the camera listener.
    window.addEventListener('resize', (function(){ var _t=0; return function(){ clearTimeout(_t); _t=setTimeout(function(){
      try{
        if(window.__composer) window.__composer.setSize(window.innerWidth, window.innerHeight);
        if(window.__bloom && window.__bloom.setSize) window.__bloom.setSize(window.innerWidth, window.innerHeight);
      }catch(e){}
    }, 250); }; })());""")

# ---------------------------------------------------------------------------
# MAIN
# ---------------------------------------------------------------------------
def main():
    with open(BASE, 'r', encoding='utf-8', errors='replace') as f:
        src = f.read()
    md5 = hashlib.md5(src.encode('utf-8')).hexdigest()
    assert md5 == BASE_MD5, "base md5 mismatch: got %s, want %s" % (md5, BASE_MD5)
    print("base OK: %d bytes, md5 %s" % (len(src), md5))

    # Span deletions first (C15, C14).
    for eid, start, end, must_c, must_nc, repl in [
        ('C15 delete first BANNON_ITEMS copy', C15_START, C15_END,
         C15_MUST_CONTAIN, C15_MUST_NOT_CONTAIN,
         "/* AUDIT C15: first BANNON_ITEMS copy deleted — byte-identical second\n   copy below is the live one; the first only shadowed it. */"),
        ('C14 delete startEntrance/updateEntrance', C14_START, C14_END,
         C14_MUST_CONTAIN, [],
         "  // AUDIT C14: startEntrance/updateEntrance deleted — dead code, zero\n  // callers; entrances run through BANNON_WALKOUT + SEQ + BANNON_ENTRANCE.play."),
    ]:
        src, n = apply_span_delete(src, eid, start, end, must_c, must_nc, repl)
        print("PASS span %-42s (%d chars removed)" % (eid, n))

    # Exact-string edits, each asserted exactly once.
    for eid, old, new in EDITS:
        n = src.count(old)
        assert n == 1, "%s: anchor occurs %d times (want exactly 1)" % (eid, n)
        src = src.replace(old, new, 1)
        print("PASS edit %-42s" % eid)

    # Append fragments before the last </html>.
    assert src.count('</html>') >= 1, "no </html> found"
    blocks = []
    for name, fname in FRAGMENTS:
        path = os.path.join(HERE, fname)
        with open(path, 'r', encoding='utf-8') as f:
            code = f.read()
        marker = "<!-- BANNON AUDIT · %s -->" % name
        assert marker not in src, "marker already present: %s" % marker
        blocks.append("%s\n<script>\n%s\n</script>" % (marker, code))
    idx = src.rfind('</html>')
    src = src[:idx] + "\n".join(blocks) + "\n" + src[idx:]

    # Verify every marker exactly once.
    for name, _ in FRAGMENTS:
        marker = "<!-- BANNON AUDIT · %s -->" % name
        assert src.count(marker) == 1, "marker %s occurs %d times" % (marker, src.count(marker))
    print("PASS fragments: %d appended, each marker exactly once" % len(FRAGMENTS))

    for out in (OUT, OUT_SRC):
        with open(out, 'w', encoding='utf-8') as f:
            f.write(src)
    print("WROTE %s (%d bytes)" % (OUT, len(src)))
    print("WROTE %s (twin)" % OUT_SRC)
    print("ALL AUDIT SPLICE CHECKS PASSED: %d span deletions + %d edits + %d fragments"
          % (2, len(EDITS), len(FRAGMENTS)))

if __name__ == '__main__':
    try:
        main()
    except AssertionError as e:
        print("SPLICE FAILED: %s" % e, file=sys.stderr)
        sys.exit(1)


