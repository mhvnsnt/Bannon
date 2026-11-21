#!/usr/bin/env python3
"""Build proof/harness.html: both bricks + a minimal stage + driver API.
The harness loads the REAL brick files (same code that ships) and exposes
window.__proof = { playEntrance, playVictory, entranceState, victoryState,
status, composeEntrance, composeVictory } for the Playwright shoot script.
"""
import os

W = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BRICKS = os.path.join(W, 'repo-files', 'tools', 'bricks-2k26')
OUT = os.path.join(W, 'proof', 'harness.html')

with open(os.path.join(BRICKS, 'BANNON_2K26_ENTRANCE.html')) as f:
    ent = f.read()
with open(os.path.join(BRICKS, 'BANNON_2K26_VICTORY.html')) as f:
    vic = f.read()

html = """<!DOCTYPE html>
<html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>2K26 Entrance + Victory proof harness</title>
<style>
  *{box-sizing:border-box} body{margin:0;background:#050508;color:#eee;font-family:system-ui,sans-serif}
  #stage{position:relative;height:100vh;overflow:hidden;background:radial-gradient(ellipse at 50% 0%,#1a1a2e 0%,#050508 70%)}
  #tron{position:absolute;top:12px;left:50%;transform:translateX(-50%);width:86%;height:150px;background:#111;border:2px solid #c9a227;border-radius:8px;display:flex;flex-direction:column;align-items:center;justify-content:center;text-align:center;padding:8px}
  #tron .t1{font-size:22px;font-weight:800;color:#ffd700;letter-spacing:1px}
  #tron .t2{font-size:12px;color:#9fd8ff;margin-top:4px}
  #ramp{position:absolute;top:180px;left:50%;transform:translateX(-50%);width:70%;height:26px;background:linear-gradient(90deg,#222,#444,#222);border-radius:4px}
  #ring{position:absolute;top:230px;left:50%;transform:translateX(-50%);width:92%;height:220px;border:3px solid #888;border-radius:6px;background:#15151f}
  #ring .mat{position:absolute;inset:10px;background:#1d1d2b;border:1px solid #333;display:flex;align-items:center;justify-content:center;font-size:13px;color:#888}
  #walker{position:absolute;top:236px;left:50%;transform:translateX(-50%);font-size:44px;transition:left 1s linear}
  #hud{position:absolute;top:470px;left:0;right:0;padding:0 12px;font-size:13px;color:#aaa}
  #hud b{color:#fff}
</style></head>
<body>
<div id="stage">
  <div id="tron"><div class="t1" id="tron-name">BANNON</div><div class="t2" id="tron-sub">2K26 Entrance + Victory — proof harness</div></div>
  <div id="ramp"></div>
  <div id="ring"><div class="mat">RING</div></div>
  <div id="walker">&#x1F93C;</div>
  <div id="hud"><b>Proof harness.</b> The player overlay at the bottom is the brick's own UI: beat, camera cut, pyro cue, lighting chase. Drive it with window.__proof.</div>
</div>
__ENTRANCE_BRICK__
__VICTORY_BRICK__
<script>
window.__proof = {
  status: function(){ return { entrance: window.BANNON_2K26_ENTRANCE.status(), victory: window.BANNON_2K26_VICTORY.status() }; },
  playEntrance: function(fighter, opts){
    var p = window.BANNON_2K26_ENTRANCE.play(fighter, opts || {});
    var t = window.BANNON_2K26_ENTRANCE.titantronFor(fighter.charId2k26 || fighter.charId);
    var ts = window.BANNON_2K26_ENTRANCE.tronSetupFor(fighter.charId2k26 || fighter.charId);
    document.getElementById('tron-name').textContent = (t ? t.name.replace(/_/g,' ') : (fighter.name || 'ENTRANCE'));
    document.getElementById('tron-sub').textContent = (ts ? ('movie ' + ts.key) : 'no tron setup') + ' · motion ' + (opts && opts.motionId ? opts.motionId : '?');
    return !!p;
  },
  playVictory: function(winner, opts){
    var p = window.BANNON_2K26_VICTORY.play(winner, opts || {});
    document.getElementById('tron-name').textContent = 'WINNER — ' + (winner.name || ('Wrestler ' + winner.wrestlerId));
    var v = window.BANNON_2K26_VICTORY.victoryFor(winner);
    document.getElementById('tron-sub').textContent = v ? ('face ' + v.face + ' · heel ' + v.heel + ' · title ' + v.titleFace + '/' + v.titleHeel) : 'no victory row';
    return !!p;
  },
  entranceState: function(){ return window.BANNON_2K26_ENTRANCE.playerState(); },
  victoryState: function(){ return window.BANNON_2K26_VICTORY.playerState(); },
  stopAll: function(){ window.BANNON_2K26_ENTRANCE.stop(); window.BANNON_2K26_VICTORY.stop(); },
  openEntranceEditor: function(f){ return !!window.BANNON_2K26_ENTRANCE.openEditor(f); },
  openVictoryEditor: function(f){ return !!window.BANNON_2K26_VICTORY.openEditor(f); },
  composeEntrance: function(o){ return window.BANNON_2K26_ENTRANCE.compose(o || {}); },
  composeVictory: function(o){ return window.BANNON_2K26_VICTORY.compose(o || {}); },
  timeline: function(id){ return window.BANNON_2K26_ENTRANCE.timeline(id); }
};
</script>
</body></html>
"""
html = html.replace('__ENTRANCE_BRICK__', ent).replace('__VICTORY_BRICK__', vic)
with open(OUT, 'w') as f:
    f.write(html)
print('wrote', OUT, os.path.getsize(OUT), 'bytes')
