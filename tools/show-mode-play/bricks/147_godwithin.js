// VERBATIM EXTRACT from BANNON_v150.live.html (live host snapshot, see live_build_census.json)
// script block 147 of 274, 5805 chars, sha256 181b48e83f7f08af…
// DO NOT EDIT the body below; the harness loads it as-is.

window.BANNON_GODWITHIN = (function(){
  let active=false, target=null, poll=null;
  const banner=()=>document.getElementById('gwBanner');
  const box=()=>document.getElementById('gwInteract');
  function nearestNPC(){ const fs=(typeof fighters!=='undefined')?fighters:window.fighters; if(!fs||!fs.length) return null;
    const me=fs.find(f=>f.isPlayer)||fs[0]; let best=null,bd=2.4;
    for(const f of fs){ if(f===me||!f||f.hp<=0) continue; const d=Math.hypot((f.x-me.x),(f.z-me.z)); if(d<bd){bd=d;best=f;} } return best; }
  function nameOf(f){ try{ return ((f.opts&&f.opts.name)||f.name||'').toString(); }catch(e){ return 'SOMEONE'; } }
  function showInteract(f){ const b=box(); if(!b) return; target=f; b.querySelector('.gw-who').textContent=nameOf(f).replace(/_/g,' ');
    b.style.display='flex'; }
  function hideInteract(){ const b=box(); if(b) b.style.display='none'; target=null; }
  function tick(){ if(!active) return; if(typeof gameState!=='undefined' && gameState!=='fight'){ return; }
    const f=nearestNPC(); if(f && f!==target) showInteract(f); else if(!f && target) hideInteract(); }
  // WHERE GOD WITHIN BEGINS. It used to drop you straight into the ARENA, mid-match — you entered an
  // open-world roam mode already standing in a wrestling ring, which is the wrong frame entirely.
  // MDickie's games start you somewhere you LIVE: a hotel room, a house, a cell. You walk out of it
  // into the world. This picks a home location the same way — an MDickie interior if one is loaded,
  // else a built-in indoor env — and only ever falls back to the arena if there is nothing else.
  var HOME_RX = /HOTEL|HOUSE|APARTMENT|ROOM|HOME|MOTEL|BEDROOM|TRAILER|FLAT|LODGE/i;
  function homeEnv(){
    try{
      var E=(window.BANNON_ENVIRONMENTS&&window.BANNON_ENVIRONMENTS.ENVS)||[];
      var loc=E.filter(function(e){ return HOME_RX.test(String(e.id)+' '+String(e.name||'')); })[0];
      if(loc) return loc.id;
      // no dwelling in the loaded world — any indoor MDickie interior beats standing in a ring
      var inside=E.filter(function(e){ return /LOC_/.test(String(e.id)) &&
        /OFFICE|BACKSTAGE|GYM|BAR|STORE|SHOP|CLUB|HALL|LOBBY/i.test(String(e.id)+' '+String(e.name||'')); })[0];
      if(inside) return inside.id;
      if(E.some(function(e){ return e.id==='BACKSTAGE'; })) return 'BACKSTAGE';
    }catch(e){}
    return null;
  }
  function start(){
    // enter the world at HOME, not in the ring — spawn the persona, roam out from there
    try{ const roster=(typeof BANNON_ROSTER!=='undefined'&&BANNON_ROSTER.length)?BANNON_ROSTER:null;
      const me='BANNON'; let foe='VIPER'; try{ const U=window.BANNON_UNIVERSE&&window.BANNON_UNIVERSE.get&&window.BANNON_UNIVERSE.get();
        if(U){ const rv=(window.BANNON_UNIVERSE.rivalsOf?window.BANNON_UNIVERSE.rivalsOf(U,me):[])||[]; if(rv[0]) foe=rv[0]; } }catch(e){}
      window.MATCH_SETUP={p1Name:me,p2Name:foe,p1Control:'YOU',p2Control:'AI',type:'ONEVONE'};
      window.__godWithinRoam=true;
      // set the environment BEFORE the world builds, or buildArena puts you in the ring
      var home=homeEnv();
      if(home){ window.CURRENT_ENV=home; window.__godWithinHome=home; }
      if(typeof startFight==='function') startFight();
      // buildArena reads CURRENT_ENV; if the world was already built, rebuild it into the home
      try{ if(home && window.BANNON_ENVIRONMENTS && window.BANNON_ENVIRONMENTS.buildCurrent) window.BANNON_ENVIRONMENTS.buildCurrent(); }catch(e){}
      try{ if(typeof announce==='function'){
        var lbl=String(home||'').replace(/^LOC_/,'').replace(/_/g,' ') || 'somewhere quiet';
        announce('THE GOD WITHIN', 'you wake up in '+lbl.toLowerCase());
      } }catch(e){}
    }catch(e){}
    active=true; const b=banner(); if(b) b.style.display='block';
    if(poll) clearInterval(poll); poll=setInterval(tick, 400);
    try{ if(window.BANNON_STORY && window.BANNON_STORY.log) window.BANNON_STORY.log('Entered the God Within.'); }catch(e){}
    return true;
  }
  function stop(){ active=false; if(poll){clearInterval(poll);poll=null;} hideInteract(); const b=banner(); if(b) b.style.display='none'; window.__godWithinRoam=false;
    // the world stops when you leave it — otherwise the clock keeps running, needs keep draining
    // and you come back to a starved man three days later for no reason you were shown.
    try{ if(window.BANNON_LIFE&&window.BANNON_LIFE.stop) window.BANNON_LIFE.stop(); }catch(e){}
    try{ if(window.BANNON_LIFE_UI) window.BANNON_LIFE_UI.close(); }catch(e){} }
  function talk(){ if(!target) return; const nm=nameOf(target); const me='BANNON';
    let line='...'; try{ if(window.BANNON_PROMOS && window.BANNON_PROMOS.line) line=window.BANNON_PROMOS.line(me,nm); }catch(e){}
    try{ if(window.BANNON_STORY && window.BANNON_STORY.changeRel) window.BANNON_STORY.changeRel(me,nm,+4); }catch(e){}
    try{ if(typeof announce==='function') announce(line||('You size up '+nm.replace(/_/g,' ')), me); }catch(e){}
    hideInteract(); }
  function challenge(){ if(!target) return; try{ if(typeof announce==='function') announce('CHALLENGE!', nameOf(target).replace(/_/g,' ')); }catch(e){}
    try{ target._challenged=true; }catch(e){}          // THIS npc wakes into combat; others stay passive
    window.__godWithinRoam=false; hideInteract(); }   // the fighter is already live — combat proceeds
  function wireBtns(){ const b=box(); if(!b || b.__wired) return; b.__wired=true;
    ['TALK','CHALLENGE','LEAVE'].forEach(lbl=>{ const btn=document.createElement('button'); btn.textContent=lbl;
      btn.onclick=()=>{ if(lbl==='TALK')talk(); else if(lbl==='CHALLENGE')challenge(); else { hideInteract(); } };
      b.appendChild(btn); }); }
  try{ wireBtns(); }catch(e){}
  return { start, stop, talk, challenge, isActive:()=>active, nearestNPC };
})();
