// VERBATIM EXTRACT from BANNON_v150.live.html (live host snapshot, see live_build_census.json)
// script block 151 of 274, 12251 chars, sha256 f797700be3d6a887…
// DO NOT EDIT the body below; the harness loads it as-is.

// --- BANNON_ENVIRONMENTS: MDickie-style distinct physical environments ---
window.BANNON_ENVIRONMENTS = (function(){
  const ENVS = [
    { id:'ARENA', name:'Main Arena' },
    { id:'BACKSTAGE', name:'Backstage Hallways', color: 0x2a2a2e, wall: 0x44444a },
    { id:'PARKING', name:'Parking Lot', color: 0x111111, wall: 0x222222 },
    { id:'CITY', name:'City Streets', color: 0x1a1a1a, wall: 0x30343c, glb:'assets/models/env/mdickie/city_block.glb', glbScale:0.03, glbTiles:[[0,0,0],[0,0,12.2],[0,0,-12.2]],
      props:[ ['tree',-9,4,0.05], ['tree',9,-6,0.05], ['streetlight',-7,-2,0.05], ['streetlight',7,3,0.05], ['payphone',-10,1,0.05], ['bench',6,8,0.05], ['barrels',-6,-9,0.04] ] },
    { id:'JAIL', name:'The Yard (Jail)', color: 0x2a2824, wall: 0x3a3a42, glb:'assets/models/env/mdickie/jail_cell.glb', glbScale:0.03, glbTiles:[[-4,0,0],[0,0,0],[4,0,0]] },
    { id:'GYM', name:'Training Gym', color: 0x332b22, wall: 0x554433 }
  ];
  window.CURRENT_ENV = 'ARENA';

  // Load a banked MDickie environment GLB (decoded via tools/mdickie_scraper/*), tile it a few
  // times to make a roamable space, drop it on the roam floor. CDN fallback for APK/Pages.
  function loadEnvGLB(env){
    if(typeof THREE==='undefined' || !THREE.GLTFLoader || !env.glb) return;
    const tiles = env.glbTiles || [[0,0,0]];
    const place=(scn)=>{ try{
      const box=new THREE.Box3().setFromObject(scn), sz=new THREE.Vector3(); box.getSize(sz);
      // 'auto' = fit the biggest horizontal span to ~26 units so any MDickie location drops in roamable
      const s = (env.glbScale==='auto' || env.glbScale==null) ? (26/(Math.max(sz.x,sz.z)||26)) : env.glbScale;
      tiles.forEach(t=>{ const g=scn.clone(true); g.scale.setScalar(s);
        const b2=new THREE.Box3().setFromObject(g), mn=b2.min;
        g.position.set(t[0]-((b2.min.x+b2.max.x)/2), -mn.y, t[2]);
        g.traverse(o=>{ if(o.isMesh){ o.castShadow=true; o.receiveShadow=true; o.frustumCulled=false; } });
        arenaGroup.add(g); });
    }catch(e){} };
    const L=new THREE.GLTFLoader();
    L.load(env.glb, g=>place(g.scene), undefined, ()=>{
      const cdn=window.MODEL_CDN_BASE||'https://raw.githubusercontent.com/mhvnsnt/Bannon/main/';
      L.load(cdn+env.glb, g=>place(g.scene), undefined, ()=>{});
    });
    // scatter standalone city street props (tree/streetlight/payphone/bench/barrels)
    (env.props||[]).forEach(pr=>{ try{
      const url='assets/models/env/mdickie/city_props/'+pr[0]+'.glb';
      const put=(scn)=>{ try{ const g=scn.clone(true); g.scale.setScalar(pr[3]||0.04);
        const bb=new THREE.Box3().setFromObject(g); g.position.set(pr[1]-((bb.min.x+bb.max.x)/2), -bb.min.y, pr[2]-((bb.min.z+bb.max.z)/2));
        g.traverse(o=>{ if(o.isMesh){ o.castShadow=true; o.frustumCulled=false; } }); arenaGroup.add(g); }catch(e){} };
      const L2=new THREE.GLTFLoader();
      L2.load(url, g=>put(g.scene), undefined, ()=>{ const cdn=window.MODEL_CDN_BASE||'https://raw.githubusercontent.com/mhvnsnt/Bannon/main/'; L2.load(cdn+url, g=>put(g.scene), undefined, ()=>{}); });
    }catch(e){} });
  }

  function buildCurrent() {
    // `arenaGroup` is a top-level `let` (line ~11562), NOT a window property — the same trap as
    // `let fighters`. Assigning window.arenaGroup created a SEPARATE, empty object while every
    // `arenaGroup.add(...)` below still resolved to the lexical binding. So this function removed
    // the old arena from the scene and then immediately put THAT SAME OLD GROUP BACK, contents and
    // all, and built the venue into it. Nothing was ever cleared: pick an MDickie venue and you got
    // the venue geometry stacked inside the wrestling ring, and every further venue piled on top.
    // Measured: window.arenaGroup held 0 meshes after a venue load while the fetch returned 200.
    if (arenaGroup) {
      scene.remove(arenaGroup);
      try{ if(typeof disposeObject3D==='function') disposeObject3D(arenaGroup); }catch(e){}   // don't leak the old venue's GPU buffers
    }
    arenaGroup = new THREE.Group();          // the LEXICAL binding — what every add() below targets
    window.arenaGroup = arenaGroup;          // keep the window alias pointing at the real group
    scene.add(arenaGroup);
    
    const env = ENVS.find(e => e.id === window.CURRENT_ENV);
    if (!env || env.id === 'ARENA') return; // Fallback handled by monkeypatch
    
    scene.background = new THREE.Color(env.wall || 0x000000);
    scene.fog.color.setHex(env.wall || 0x000000);
    
    // Massive open floor for free roaming
    const floor = new THREE.Mesh(
      new THREE.PlaneGeometry(100, 100),
      new THREE.MeshStandardMaterial({ color: env.color||0x222222, roughness: 0.9, metalness: 0.1 })
    );
    floor.rotation.x = -Math.PI/2; 
    floor.position.y = 0; // Mat level is 0 for free roam
    floor.receiveShadow = true;
    arenaGroup.add(floor);
    
    // Real MDickie environment GLB (city block / jail) — falls back to boxes if it can't load.
    if (env.glb) { loadEnvGLB(env); }
    // Spawn environmental props based on zone
    if (env.id === 'BACKSTAGE') {
      spawnBlock(5, 5, 2, 2, 0x555555); // Vending machine
      spawnBlock(-5, 8, 4, 1, 0x333333); // Lockers
    } else if (env.id === 'PARKING') {
      spawnBlock(8, 0, 5, 2, 0x1111aa); // Car
      spawnBlock(-8, 5, 5, 2, 0xaa1111); // Car
    }
  }
  
  function spawnBlock(x, z, w, d, color) {
    const mesh = new THREE.Mesh(
      new THREE.BoxGeometry(w, 3, d),
      new THREE.MeshStandardMaterial({ color: color })
    );
    mesh.position.set(x, 1.5, z);
    mesh.castShadow = true;
    mesh.receiveShadow = true;
    arenaGroup.add(mesh);
  }

  return { ENVS, buildCurrent };
})();

// BANNON_WORLD — the full MDickie world: loads assets/models/env/mdickie/world/venues.json (49+
// locations, 13 vehicles, 74 props from Hard Time III / Infinite Lives, unity_extract --roots) and
// injects every LOCATION as a roamable God-Within environment (auto-scaled). Also exposes the venue
// list so matches/roam can pick any of them. Streams from CDN in the APK.
window.BANNON_WORLD = (function(){
  const st = { venues:null, locations:[], vehicles:[], props:[] };
  const BASE = 'assets/models/env/mdickie/world/';
  function inject(v){
    st.venues = v; const all = [];
    Object.keys(v.game||{}).forEach(g=>{ (v.game[g]||[]).forEach(it=>{ it._game=g; all.push(it); }); });
    st.locations = all.filter(x=>x.cat==='location');
    st.vehicles  = all.filter(x=>x.cat==='vehicle');
    st.props     = all.filter(x=>x.cat==='prop');
    // add locations to the roam env list (skip dup ids); id = uppercased name
    try{ const ENVS = window.BANNON_ENVIRONMENTS && window.BANNON_ENVIRONMENTS.ENVS;
      if(ENVS){ const have = new Set(ENVS.map(e=>e.id));
        st.locations.forEach(l=>{ const id='LOC_'+l.name.toUpperCase().replace(/[^A-Z0-9]/g,'_');
          if(have.has(id)) return; have.add(id);
          ENVS.push({ id, name:l.name, color:0x14161c, wall:0x20242c, glb:BASE+l.file, glbScale:'auto', glbTiles:[[0,0,0]] }); });
        console.log('%c[BANNON_WORLD] '+st.locations.length+' MDickie locations roamable, '+st.vehicles.length+' vehicles, '+st.props.length+' props','color:#7CFC00'); } }catch(e){}
  }
  (function load(){ try{ const cdn=window.MODEL_CDN_BASE||'https://raw.githubusercontent.com/mhvnsnt/Bannon/main/';
    fetch(BASE+'venues.json').then(r=>r.ok?r.json():Promise.reject()).catch(()=>fetch(cdn+BASE+'venues.json').then(r=>r.json()))
      .then(inject).catch(()=>{}); }catch(e){} })();
  return { list:(cat)=>cat?(st[cat+'s']||st[cat]||[]):st, url:(file)=>BASE+file };
})();

// Monkeypatch buildArena for environments
if (typeof buildArena === 'function') {
  const _origBuildArena = buildArena;
  window.buildArena = function() {
    if (window.CURRENT_ENV && window.CURRENT_ENV !== 'ARENA') {
      window.BANNON_ENVIRONMENTS.buildCurrent();
    } else {
      _origBuildArena();
    }
  };
}

// Monkeypatch _zoneClamp for free roam
if (typeof Fighter !== 'undefined' && Fighter.prototype._zoneClamp) {
  const _origZoneClamp = Fighter.prototype._zoneClamp;
  Fighter.prototype._zoneClamp = function() {
    if (window.CURRENT_ENV && window.CURRENT_ENV !== 'ARENA') {
      this.x = Math.max(-45, Math.min(45, this.x));
      this.z = Math.max(-45, Math.min(45, this.z));
    } else {
      _origZoneClamp.call(this);
    }
  };
}

// --- BANNON_RPG: God Within Skill Trees & Daemon Quest Chain ---
window.BANNON_RPG = (function(){
  const SKILL_TREE = {
    'striker': { name: 'Path of the Striker', desc: 'Increases hit-stop and strike damage by 20%.' },
    'grappler': { name: 'Path of the Grappler', desc: 'Increases lifting strength and submission torque.' },
    'highflyer': { name: 'Path of the Aerialist', desc: 'Increases dive velocity and reduces fall damage.' },
    'daemon': { name: 'Daemon Core', desc: 'The shadow path. Regain stamina by drawing blood.' }
  };
  
  const QUEST_CHAIN = [
    { id: 1, title: 'The Awakening', objective: 'Win a match using a weapon.', completed: false },
    { id: 2, title: 'Blood Ritual', objective: 'Bust an opponent wide open.', completed: false },
    { id: 3, title: 'The Offering', objective: 'Defeat a Hall of Famer.', completed: false },
    { id: 4, title: 'God Within', objective: 'Win the World Championship in God Within mode.', completed: false }
  ];

  function getPlayerRPG(name) {
    let u = window.UNI ? window.UNI().get() : null;
    if (!u) return null;
    if (!u.rpg) u.rpg = {};
    if (!u.rpg[name]) u.rpg[name] = { xp: 0, level: 1, skills: [], questProgress: 1 };
    return u.rpg[name];
  }

  function grantXP(name, amount) {
    let p = getPlayerRPG(name);
    if (!p) return;
    p.xp += amount;
    if (p.xp >= p.level * 1000) {
      p.level++;
      p.xp = 0;
      if (window.addEvent) window.addEvent(`${name} has leveled up to Level ${p.level}!`, 'rpg');
    }
    if (window.UNI) window.UNI().save(window.UNI().get());
  }
  
  function checkQuestObjective(name, eventType) {
    let p = getPlayerRPG(name);
    if (!p) return;
    let currentQuest = QUEST_CHAIN.find(q => q.id === p.questProgress);
    if (!currentQuest) return; // All quests done
    
    // Mock logic for quest checking
    let completed = false;
    if (currentQuest.id === 1 && eventType === 'weapon_win') completed = true;
    if (currentQuest.id === 2 && eventType === 'blood_drawn') completed = true;
    if (currentQuest.id === 3 && eventType === 'legend_defeated') completed = true;
    if (currentQuest.id === 4 && eventType === 'world_title_win') completed = true;
    
    if (completed) {
      if (window.addEvent) window.addEvent(`DAEMON QUEST COMPLETED: ${currentQuest.title}`, 'rpg');
      p.questProgress++;
      if (window.UNI) window.UNI().save(window.UNI().get());
    }
  }

  return { SKILL_TREE, QUEST_CHAIN, getPlayerRPG, grantXP, checkQuestObjective };
})();

// THIS PATCH USED TO BUILD THE WORLD TWICE, and it undid the "start at home" fix on the way past.
// It hard-set CURRENT_ENV='BACKSTAGE' and called buildArena() — a full environment build, GLB fetch
// and all — and THEN called the original start(), which sets CURRENT_ENV to the chosen home location
// and rebuilds. Two complete world builds, back to back, every time you entered God Within, with the
// first one thrown away. It is also why the mode felt like it dropped you backstage no matter what.
// The home-location choice belongs to BANNON_GODWITHIN.start(); this wrapper's only job now is to
// hand off to BANNON_LIFE, which decides where you actually wake up (home / a cell you have not
// finished / a hospital bed) and starts the clock.
if (window.BANNON_GODWITHIN) {
  const _origStart = window.BANNON_GODWITHIN.start;
  window.BANNON_GODWITHIN.start = function() {
    const r = _origStart ? _origStart() : true;
    try{
      if(window.BANNON_LIFE){
        const at = window.BANNON_LIFE.start({ me: (window.CAREER_ME || 'BANNON') });
        // BANNON_LIFE may put you somewhere the roam start did not (an unserved sentence outranks
        // going home), so let it move you rather than fighting it for the environment.
        if(at && at !== window.CURRENT_ENV) window.BANNON_LIFE.goTo(at, { mins:0 });
      }
    }catch(e){}
    return r;
  };
}
