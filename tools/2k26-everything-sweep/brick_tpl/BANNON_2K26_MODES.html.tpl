<!-- BANNON · 2K26 MODES — WWE 2K26 Universe / MyGM / MyRISE / MyFACTION / Showcase / Tournament /
     The Island (Orion) / Performance Center / Promo data + hooks (2026-11-20, 2K26-everything sweep lane).
     APPEND-ONLY brick: registers 2K26's mode data as inventoried from the CAK catalogs — 167 Universe
     story actions, the 30 MyGM tables, MyRISE's 2,451 CurrentYear chapter files + pivotal choices,
     Showcase's 89 2K26 files, Tournament flow, Orion/Island's Worlds/Quests/Challenges/Ranks/Towers,
     the 13 Performance Center drills, and the Promo script types. Hooks the live Bannon systems where
     they exist (BANNON_UNIVERSE rivalries/results, BANNON_CAREER, BANNON_GODWITHIN roam, BANNON_CARDS);
     modes with no Bannon equivalent yet (MyGM, Showcase, Tournament) get a registry + hub panel so the
     build has the real 2K structure to grow into. Values inside unextracted .jsfb files are pending,
     never invented. The Island maps onto God Within free roam per Mars (2026-11-20 ~10:07).
     Kill switch: BANNON_2K26_MODES.setEnabled(false) (localStorage 'bannon_2k26_modes').
     Full data: assets/modes/wwe2k26-modes-registry.json. Status: BANNON_2K26_MODES.status(). -->
<script>
(function(){
'use strict';
/* __DATA_JSON__ */
var DATA = __DATA_JSON__;

var LS_STORE = 'bannon_2k26_modes';
var enabled = true;
try{ enabled = window.localStorage.getItem(LS_STORE) !== '0'; }catch(e){}

function universeActions(){ return DATA.universeActions.slice(); }
function actionVerb(a){
  var m = /UNI_Action_\d+_(.+)$/.exec(a);
  return m ? m[1] : a;
}
/* Run a Universe story action between two fighters: routes through
   BANNON_UNIVERSE rivalry hooks when present, otherwise records the beat. */
function startUniverseAction(actionId, a, b){
  if(!enabled) return null;
  var verb = actionVerb(actionId);
  var beat = { action:actionId, verb:verb, a:a, b:b, at:Date.now() };
  try{
    if(window.BANNON_UNIVERSE){
      if((verb === 'Attack' || verb === 'Ambush' || verb === 'Brawl' || verb === 'Disrespect') &&
         typeof window.BANNON_UNIVERSE.rivalry === 'function'){
        window.BANNON_UNIVERSE.rivalry(a, b, { heat: 1, via: actionId });
      }
    }
  }catch(e){}
  try{
    var log = JSON.parse(window.localStorage.getItem('bannon_2k26_universe_log') || '[]');
    log.push(beat);
    window.localStorage.setItem('bannon_2k26_universe_log', JSON.stringify(log.slice(-200)));
  }catch(e){}
  return beat;
}
function universeLog(){
  try{ return JSON.parse(window.localStorage.getItem('bannon_2k26_universe_log') || '[]'); }catch(e){ return []; }
}

/* ---- Modes hub (menu-only panel) ---- */
function openHub(modeId){
  if(!enabled) return null;
  var existing = document.getElementById('k26-modes-hub');
  if(existing) existing.remove();
  var panel = document.createElement('div');
  panel.id = 'k26-modes-hub';
  panel.style.cssText = 'position:fixed;inset:8% 6%;z-index:9999;background:#0d0d12;color:#eee;font-family:system-ui,sans-serif;border:2px solid #c9a227;border-radius:12px;padding:18px;overflow:auto;';
  var modes = [
    ['Universe', DATA.universeActions.length + ' story actions (Disrespect, Ambush, Attack, Brawl, Reversal, ...) — hooks BANNON_UNIVERSE rivalries.'],
    ['MyGM', DATA.mygmTables.length + ' data tables (Brands, Booking, Dramas, PowerCards, Perks, ShakeUps, Scouting, Trades, Hall of Fame, ...) — NEW in Bannon.'],
    ['MyRISE', DATA.myriseFiles + ' CurrentYear chapter files + pivotal choices (male/female) — maps onto BANNON_CAREER + BANNON_STORY Acts.'],
    ['MyFACTION', '757 UI paths + card/battle-pass systems — live-service mode; Bannon equivalent is BANNON_CARDS (offline collection).'],
    ['Showcase', DATA.showcaseFiles + ' 2K26 files (PNK showcase) + master/config — historical replays with objectives. NEW in Bannon.'],
    ['Tournament', 'Tournament flow screens + brackets — match-flow addition.'],
    ['The Island (Orion)', DATA.orionWorlds + ' worlds, ' + DATA.orionQuests + ' quests, challenges/ranks/towers — maps onto God Within free roam.'],
    ['Performance Center', DATA.drills.length + ' drills (' + DATA.drills.join(', ') + ') — tutorial content for BANNON_WARM/training.'],
    ['Promo', 'Promo scripts: ' + DATA.promos.join(', ') + '.']
  ];
  var cards = modes.map(function(mo){
    return '<div style="margin:8px 0;padding:12px;background:#181820;border:1px solid #333;border-radius:8px">' +
      '<b style="color:#ffd700">' + mo[0] + '</b><br><span style="color:#aaa;font-size:13px">' + mo[1] + '</span></div>';
  }).join('');
  var acts = DATA.universeActions.slice(0, 24).map(function(a){
    return '<button data-ua="'+a+'" style="margin:2px;padding:4px 8px;background:#222;color:#ddd;border:1px solid #444;border-radius:6px;font-size:12px">' + actionVerb(a) + '</button>';
  }).join('');
  panel.innerHTML =
    '<h2 style="margin:0 0 4px;color:#ffd700">Modes — WWE 2K26</h2>' +
    '<p style="margin:0 0 12px;color:#aaa;font-size:13px">2K26\'s mode structures, inventoried from the CAK catalogs. Values inside unextracted .jsfb files are pending — nothing invented.</p>' +
    cards +
    '<h3 style="color:#ffd700;margin:16px 0 6px">Universe actions (first 24 of ' + DATA.universeActions.length + ')</h3>' +
    '<div>' + acts + '</div>' +
    '<p style="color:#888;font-size:12px;margin-top:12px">Universe beats logged this session: ' + universeLog().length + '.</p>' +
    '<button id="k26mo-close" style="padding:10px 18px;background:#333;color:#fff;border:0;border-radius:8px">Close</button>';
  document.body.appendChild(panel);
  panel.querySelectorAll('[data-ua]').forEach(function(btn){
    btn.addEventListener('click', function(){
      var beat = startUniverseAction(btn.getAttribute('data-ua'), 'Player', 'Rival');
      if(beat && window.BANNON_UI && typeof window.BANNON_UI.showToast === 'function'){
        window.BANNON_UI.showToast('Universe: ' + beat.verb);
      }
    });
  });
  document.getElementById('k26mo-close').addEventListener('click', function(){ panel.remove(); });
  return panel;
}

window.BANNON_2K26_MODES = {
  universeActions: universeActions,
  startUniverseAction: startUniverseAction,
  universeLog: universeLog,
  mygmTables: function(){ return DATA.mygmTables.slice(); },
  drills: function(){ return DATA.drills.slice(); },
  promos: function(){ return DATA.promos.slice(); },
  counts: function(){ return { universeActions:DATA.universeActions.length, mygmTables:DATA.mygmTables.length,
    myriseFiles:DATA.myriseFiles, showcaseFiles:DATA.showcaseFiles,
    orionWorlds:DATA.orionWorlds, orionQuests:DATA.orionQuests, drills:DATA.drills.length }; },
  openHub: openHub,
  isEnabled: function(){ return enabled; },
  setEnabled: function(v){
    enabled = !!v;
    try{ window.localStorage.setItem(LS_STORE, enabled ? '1' : '0'); }catch(e){}
  },
  status: function(){
    return { enabled:enabled, universeActions:DATA.universeActions.length,
      mygmTables:DATA.mygmTables.length, myriseFiles:DATA.myriseFiles,
      showcaseFiles:DATA.showcaseFiles, orionWorlds:DATA.orionWorlds,
      orionQuests:DATA.orionQuests, drills:DATA.drills.length,
      beatsLogged:universeLog().length,
      hooks:{ universe:!!window.BANNON_UNIVERSE, career:!!window.BANNON_CAREER,
              godwithin:!!window.BANNON_GODWITHIN, cards:!!window.BANNON_CARDS } };
  }
};
try{ console.log('%c[BANNON_2K26_MODES] live — 2K26 Universe/MyGM/MyRISE/Showcase/Island/Performance Center/Promo', 'color:#ffd700'); }catch(e){}
})();
</script>
