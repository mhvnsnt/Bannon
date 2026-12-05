
// ============================================================================
// BANNON_DESK — the commentary team at the announce table (2026-11-22, i4).
// The desk seats the 3-person commentary team behind the MDickie announce
// desk at the v1 spot (0,0,-5.4) during matches. Roles + models come
// from assets/data/commentary_teams.json (the i4 role file — the roster lane
// owns model_sources.json and the roster, NOT this); the FALLBACK below is
// the same 3 seats so the desk still builds when the JSON is unreachable
// (downloaded single-file HTML offline). Pattern mirrors BANNON_REF: a
// procedural suited figure stands in instantly, the real GLB swaps in when
// it loads, and a failed load keeps the procedural figure (never an empty
// seat). Cody Callahan's TWO suit models SWITCH at the desk (Mars ~12:03):
// both suit GLBs preload and the seat flips between them — once per new
// match (bell) and on demand via window.BANNON_DESK.switchSuit().
// CODY CALLAHAN IS NOT CODY RHODES (Mars ~12:38): the desk Cody is the book
// character (CODY_CALLAHAN); Rhodes's 2K26 suit is his entrance alt only.
// The desk is STANDING in v1 — the MDickie desk is only ~0.28 m tall, so a
// seated pose would float over it; a taller broadcast desk + chairs + seated
// poses is arena-side work (the 2K26 arena kit has no announce-table GLB).
// Additive: spawns only during fights, zero effect when absent.
// ============================================================================
(function(){
  // ---- fallback seats (assets/data/commentary_teams.json overrides) ----
  var FALLBACK_SEATS = [
    { seat:1, role:'play_by_play', key:'MICHAEL_COLE', label:'Michael Cole',
      url:'assets/models/2k26/michael_cole/default_attire.glb', height:1.75, x:0, yaw:0 },
    { seat:2, role:'color', key:'CODY_CALLAHAN', label:'Cody Callahan',
      url:'assets/models/CODY_sober_repaired.glb', height:1.84, x:0.7, yaw:0,
      switch:{ mode:'alternate_per_match', attires:[
        { id:'sober', label:'Sober', url:'assets/models/CODY_sober_repaired.glb' },
        { id:'stressed', label:'Stressed', url:'assets/models/CODY_stressed_repaired.glb' } ] } },
    { seat:3, role:'color', key:'COREY_GRAVES', label:'Corey Graves',
      url:'assets/models/2k26/corey_graves/default_attire.glb', height:1.85, x:-0.7, yaw:0 }
  ];
  var DESK_POS = { x:0, z:-5.4 };      // v1 standing-team anchor (the ANNOUNCE_DESK weapon spawn moved to the real desk at +Z; #440 re-seats the team there)
  var SEAT_BEHIND = 0.75;              // seats stand this far behind the desk back edge
  var FLOOR_Y = -0.85;                 // ringside floor level (same as the props)
  var D = { teams:null, built:false, groups:[], seats:[], suit:'sober',
            _lastGS:null, _lastBell:null, _bellSeen:false, _flippedBell:null, _bobT:0 };
  try{ var _s = localStorage.getItem('bannonDeskSuit'); if(_s==='sober'||_s==='stressed') D.suit=_s; }catch(e){}
  function seatDefs(){
    try{
      var s = D.teams && D.teams.commentary && D.teams.commentary.seats;
      // JSON seats use bannon_key/model_url/working_label/height_m; the
      // module reads key/url/label/height — normalize here (i4c fix: the
      // raw JSON seats left Cole/Graves with url undefined, so their GLBs
      // never loaded and the seats stayed procedural).
      if (s && s.length) return s.map(function(d){
        return { seat:d.seat, role:d.role, key:d.bannon_key||d.key,
                 label:d.working_label||d.label, url:d.model_url||d.url,
                 height:d.height_m||d.height, x:d.x, yaw:d.yaw, switch:d.switch };
      });
    }catch(e){}
    return FALLBACK_SEATS;
  }
  function saveSuit(){ try{ localStorage.setItem('bannonDeskSuit', D.suit); }catch(e){} }
  // ---- procedural suited figure (instant stand-in; GLB replaces it) ----
  function buildProcFigure(suitCol){
    var g = new THREE.Group();
    var suit = new THREE.MeshStandardMaterial({ color:suitCol||0x1c2733, roughness:0.85 });
    var shirt = new THREE.MeshStandardMaterial({ color:0xe8e8e8, roughness:0.9 });
    var skin = new THREE.MeshStandardMaterial({ color:0xd9a066, roughness:0.6 });
    var slacks = new THREE.MeshStandardMaterial({ color:0x14141a, roughness:0.9 });
    var torso = new THREE.Mesh(new THREE.CylinderGeometry(0.17,0.15,0.55,10), suit); torso.position.y=1.12; g.add(torso);
    var chest = new THREE.Mesh(new THREE.BoxGeometry(0.2,0.3,0.06), shirt); chest.position.set(0,1.22,0.12); g.add(chest);
    var head = new THREE.Mesh(new THREE.SphereGeometry(0.115,10,8), skin); head.position.y=1.55; g.add(head);
    for(var s=-1;s<=1;s+=2){
      var leg = new THREE.Mesh(new THREE.CylinderGeometry(0.06,0.055,0.82,8), slacks); leg.position.set(0.09*s,0.43,0); g.add(leg);
      var arm = new THREE.Mesh(new THREE.CylinderGeometry(0.045,0.04,0.52,8), suit); arm.position.set(0.23*s,1.12,0); arm.rotation.z=0.22*s; g.add(arm);
    }
    g.traverse(function(o){ if(o.isMesh){ o.castShadow=true; } });
    return g;
  }
  // ---- GLB load + scale-to-height (same shape as BANNON_REF.tryRefGLB) ----
  function loadGLB(url, height, onOk){
    if (typeof THREE==='undefined' || !THREE.GLTFLoader) return;
    try{
      new THREE.GLTFLoader().load(url, function(gltf){
        try{
          var m = gltf.scene;
          var bb = new THREE.Box3().setFromObject(m);
          var h = Math.max(0.01, bb.max.y - bb.min.y);
          m.scale.setScalar(height / h);
          bb.setFromObject(m);
          m.position.y -= bb.min.y;   // feet to the seat-group origin
          m.traverse(function(o){ if(o.isMesh){ o.castShadow=true; } });
          onOk(m);
        }catch(e){ try{ console.log('[BANNON_DESK] GLB swap failed ('+url+'): '+(e&&e.message)); }catch(_){} }
      }, undefined, function(err){
        try{ console.log('[BANNON_DESK] GLB load failed ('+url+'), keeping procedural: '+(err&&err.message||err)); }catch(_){}
      });
    }catch(e){}
  }
  function applySuit(){
    var c = D.seats[1];   // seat 2 is always Callahan
    if (!c || !c.models) return;
    var show = D.suit;
    Object.keys(c.models).forEach(function(id){
      if (c.models[id]) c.models[id].visible = (id === show);
    });
    c.activeUrl = (c.def.switch && c.def.switch.attires || []).filter(function(a){ return a.id===show; })[0];
    c.activeUrl = c.activeUrl ? c.activeUrl.url : c.def.url;
    if (c.group) c.group.userData.deskSuit = show;
  }
  function switchSuit(){
    D.suit = (D.suit === 'sober') ? 'stressed' : 'sober';
    saveSuit();
    applySuit();
    try{ console.log('[BANNON_DESK] Callahan suit -> ' + D.suit); }catch(e){}
    return D.suit;
  }
  function build(){
    if (D.built || typeof THREE==='undefined' || typeof scene==='undefined') return;
    var defs = seatDefs();
    D.seats = [];
    defs.forEach(function(def, idx){
      var g = new THREE.Group();
      var suitCol = (def.key==='CODY_CALLAHAN') ? 0x2a3550 : (def.key==='MICHAEL_COLE' ? 0x1c2733 : 0x241a2a);
      var proc = buildProcFigure(suitCol);
      g.add(proc);
      g.position.set(DESK_POS.x + (def.x||0), FLOOR_Y, DESK_POS.z - SEAT_BEHIND);
      g.rotation.y = def.yaw || 0;
      g.userData.deskSeat = def.seat;
      g.userData.deskKey = def.key;
      scene.add(g);
      var seat = { def:def, group:g, proc:proc, loaded:false, models:null, activeUrl:def.url };
      D.seats[idx] = seat;
      D.groups.push(g);
      if (def.switch && def.switch.attires && def.switch.attires.length > 1){
        // Callahan: preload BOTH suits, toggle visibility for an instant switch
        seat.models = {};
        def.switch.attires.forEach(function(a){
          loadGLB(a.url, def.height || 1.84, function(m){
            m.visible = (a.id === D.suit);
            g.add(m);
            seat.models[a.id] = m;
            if (seat.proc){ g.remove(seat.proc); seat.proc = null; }
            seat.loaded = true;
            applySuit();
          });
        });
      } else {
        loadGLB(def.url, def.height || 1.8, function(m){
          if (seat.proc){ g.remove(seat.proc); seat.proc = null; }
          g.add(m);
          seat.loaded = true;
        });
      }
    });
    D.built = true;
    try{ console.log('[BANNON_DESK] desk built — ' + D.seats.length + ' seats behind the announce table (suit: ' + D.suit + ')'); }catch(e){}
  }
  function bellAt(){
    try{
      if (window.BANNON_SHOWCASE_MATCH && window.BANNON_SHOWCASE_MATCH.status){
        var st = window.BANNON_SHOWCASE_MATCH.status();
        return st && st.bellAt ? st.bellAt : null;
      }
    }catch(e){}
    return null;
  }
  function fpel(f){ try{ return f.worldJoint('pelvis'); }catch(e){ return null; } }
  function update(dt){
    try{
      if (typeof fighters==='undefined' || !fighters || fighters.length<2){ setVisible(false); D._lastGS=null; return; }
      var gs = (typeof gameState!=='undefined') ? gameState : null;
      var fighting = (gs==='fight' || gs==='fighting');
      if (!fighting){ setVisible(false); D._lastGS=gs; return; }
      var wasBuilt = D.built;
      build();
      if (!D.built){ D._lastGS=gs; return; }
      setVisible(true);
      // suit alternation: flip once per NEW match. Primary trigger is the
      // showcase bell; the fight-transition trigger covers manual matches
      // (only while no bell has ever been seen, so the two never double-flip;
      // and only when the desk was already built — the first match of a
      // session keeps the stored suit, it does not flip on build).
      var b = bellAt();
      if (b){
        D._bellSeen = true;
        if (D._lastBell && b !== D._lastBell && D._flippedBell !== b){
          D._flippedBell = b;
          switchSuit();
        }
        D._lastBell = b;
      } else if (wasBuilt && D._lastGS && D._lastGS!=='fight' && D._lastGS!=='fighting' && !D._bellSeen){
        switchSuit();
      }
      D._lastGS = gs;
      // idle life: gentle bob + a slow lean of attention toward the action
      D._bobT += dt;
      var mx=0, mz=0, n=0;
      for (var i=0;i<fighters.length;i++){ var p=fpel(fighters[i]); if(!p) continue; mx+=p.x; mz+=p.z; n++; }
      if (n){ mx/=n; mz/=n; }
      D.seats.forEach(function(seat, idx){
        if (!seat.group) return;
        seat.group.position.y = FLOOR_Y + Math.sin(D._bobT*1.3 + idx*2.1)*0.008;
        if (n){
          var w = Math.atan2(mx - seat.group.position.x, mz - seat.group.position.z);
          var dyaw = w - (seat.def.yaw||0);
          dyaw = dyaw - 2*Math.PI*Math.round(dyaw/(2*Math.PI));
          dyaw = Math.max(-0.35, Math.min(0.35, dyaw));
          var target = (seat.def.yaw||0) + dyaw;
          seat.group.rotation.y += (target - seat.group.rotation.y)*Math.min(1, dt*1.5);
        }
      });
    }catch(e){}
  }
  function setVisible(v){
    D.groups.forEach(function(g){ if(g) g.visible=v; });
  }
  function setAnchor(x, z){
    // arena lane hook: re-point the desk if the table moves (no code edit here)
    DESK_POS.x = x; DESK_POS.z = z;
    D.seats.forEach(function(seat){
      if (!seat.group) return;
      seat.group.position.x = DESK_POS.x + (seat.def.x||0);
      seat.group.position.z = DESK_POS.z - SEAT_BEHIND;
    });
    try{ console.log('[BANNON_DESK] anchor -> ('+x+', '+z+')'); }catch(e){}
  }
  function status(){
    return {
      built: D.built,
      visible: !!(D.groups[0] && D.groups[0].visible),
      anchor: { x:DESK_POS.x, z:DESK_POS.z },
      suit: D.suit,
      seats: D.seats.map(function(seat){
        var s = { seat:seat.def.seat, key:seat.def.key, label:seat.def.label,
                  role:seat.def.role, url:seat.activeUrl, loaded:seat.loaded,
                  usingGLB: !!(!seat.proc && seat.loaded) };
        if (seat.models) s.suitsLoaded = { sober:!!seat.models.sober, stressed:!!seat.models.stressed };
        return s;
      })
    };
  }
  // role data: the JSON file overrides the fallback when it serves (same
  // seats at land time; a later JSON edit applies on the next page load).
  try{
    if (typeof fetch === 'function'){
      fetch('assets/data/commentary_teams.json').then(function(r){
        if (!r || !r.ok) throw new Error('HTTP ' + (r && r.status));
        return r.json();
      }).then(function(j){
        if (j && j.commentary && j.commentary.seats && j.commentary.seats.length){
          D.teams = j;
          try{ console.log('[BANNON_DESK] role data loaded from commentary_teams.json'); }catch(e){}
        }
      }).catch(function(){ /* offline single-file: fallback seats stand */ });
    }
  }catch(e){}
  var last = performance.now();
  setInterval(function(){ var n=performance.now(); var dt=Math.min(0.08,(n-last)/1000); last=n; update(dt); }, 33);
  window.BANNON_DESK = { status:status, switchSuit:switchSuit, setAnchor:setAnchor,
                         seats:function(){ return D.seats; }, groups:function(){ return D.groups; } };
  console.log('%c[BANNON_DESK] commentary desk armed — Cole / Callahan (suits switch) / Graves','color:#7CFC00');
})();
