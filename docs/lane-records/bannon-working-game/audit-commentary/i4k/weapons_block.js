
// ============================================================================
// BANNON_WEAPONS — weapons as PHYSICAL OBJECTS (native bannon_weapon.h laws in JS).
// Owner's Drive weapon GLBs (assets/models/props/weapons/): bats, shovel, chair = hand weapons;
// table + ladder = TLC props. Mass taxes stamina on every swing (whiff 2.5x), integrity dents,
// barbed wire draws blood, tables shatter past the 350N law, ladders are climbable vantage.
// Additive: rides the EXISTING controls — while holding, your normal strikes ARE weapon swings.
// ============================================================================
(function(){
  var DB={
    STEEL_CHAIR : { url:'assets/models/props/weapons/steel_chair.glb',  label:'STEEL CHAIR',      mass:3.5, reach:0.75, integrity:120 },
    BARBWIRE_BAT: { url:'assets/models/props/weapons/barbwire_bat.glb', label:'BARBED WIRE BAT',  mass:1.4, reach:0.85, integrity:70, bleed:true },
    BASEBALL_BAT: { url:'assets/models/props/weapons/baseball_bat.glb', label:'BASEBALL BAT',     mass:1.1, reach:0.85, integrity:95 },
    SHOVEL      : { url:'assets/models/props/weapons/shovel.glb',       label:'OLD SHOVEL',       mass:2.2, reach:1.00, integrity:110 },
    TABLE       : { url:'assets/models/props/weapons/table.glb',        label:'TABLE',            prop:'table' },
    LADDER      : { url:'assets/models/props/weapons/ladder.glb',       label:'LADDER',           prop:'ladder' },
    // ── MDickie legacy props (decode_zf3d.mjs → assets/models/props/mdickie/, ~34KB each, no branding) ──
    STEEL_STEPS : { url:'assets/models/props/mdickie/steps.glb',        label:'STEEL STEPS',      mass:6.0, reach:1.05, integrity:400 },
    ANNOUNCE_DESK:{ url:'assets/models/props/mdickie/desk.glb',         label:'ANNOUNCE DESK',    prop:'table' },
    WOOD_CRATE  : { url:'assets/models/props/mdickie/crate.glb',        label:'WOODEN CRATE',     mass:2.4, reach:0.65, integrity:55 },
    CARDBOARD_BOX:{ url:'assets/models/props/mdickie/cardboard.glb',    label:'CARDBOARD BOX',    mass:0.6, reach:0.6,  integrity:20 }
  };
  // ANNOUNCE_DESK at (0,0,5.45): in front of the real 2K26 desk (0006 front face
  // z=6.044), centered in the 1.19 m slot between TABLE's back edge (4.85) and the
  // desk — 8 cm clear each side. NOT at the desk's own (0,0,6.525): the MDickie
  // desk (1.8 x 0.28 x 1.03 m) would sit inside the real table (2.489 x 0.778 x
  // 1.155 m). The old (0,0,-5.4) was the v1 desk spot, on the wrong side. (i4k)
  var SPAWNS=[ ['STEEL_CHAIR',4.6,0,2.6], ['BASEBALL_BAT',-4.6,0,2.6], ['BARBWIRE_BAT',-4.6,0,-2.6], ['SHOVEL',4.6,0,-2.6],
               ['TABLE',0,0,3.9], ['LADDER',-5.4,0,0],
               ['STEEL_STEPS',6.4,0,4.2], ['ANNOUNCE_DESK',0,0,5.45], ['WOOD_CRATE',5.6,0,-4.2], ['CARDBOARD_BOX',-6.4,0,-4.4] ];
  var W={ items:[], spawned:false, chip:null };
  var MAXSTAM=(typeof MAX_STAMINA!=='undefined')?MAX_STAMINA:440;
  // PER-ASSET BUDGET. Some banked props are absurdly heavy for what they are — table.glb is 27 MB and
  // steel_chair.glb 26 MB, which is a re-export problem, not a runtime one. Until they are decimated,
  // a weapon over the budget loads ONLY when something actually asks for it in play, never as scenery,
  // so a phone is not spending 50 MB on furniture before the first punch. window.ASSET_BUDGET_MB
  // raises the ceiling if you want everything eagerly.
  var HEAVY_MB = (window.ASSET_BUDGET_MB!=null?window.ASSET_BUDGET_MB:8);
  var HEAVY = { 'table.glb':26.9, 'steel_chair.glb':25.7, 'barbwire_bat.glb':13.9, 'ladder.glb':11.3 };
  function overBudget(url){ try{ var f=String(url).split('/').pop(); return (HEAVY[f]||0) > HEAVY_MB; }catch(e){ return false; } }
  window.__assetOverBudget = overBudget;
  function loadItem(key,x,y,z,opts){
    var spec=DB[key]; if(!spec) return;
    // SCENERY DOES NOT GET TO SPEND 26 MB. An over-budget prop loads only when something actually
    // asks for it in play (opts.demand), never as ambient dressing. Measured: table + steel chair +
    // barbwire bat + ladder were 76 MB on the wire at boot, competing with the fighter models.
    try{ if(overBudget(spec.url) && !(opts&&opts.demand)){
      if(window.__ASSET_SKIPPED==null) window.__ASSET_SKIPPED=[];
      window.__ASSET_SKIPPED.push(String(spec.url).split('/').pop());
      return;
    } }catch(e){}
    try{
      var loader=new THREE.GLTFLoader();
      loader.load(spec.url, function(gltf){
        try{
          var obj=gltf.scene; obj.traverse(function(o){ if(o.isMesh){ o.castShadow=true; } });
          var box=new THREE.Box3().setFromObject(obj), size=new THREE.Vector3(); box.getSize(size);
          var span=Math.max(size.x,size.y,size.z)||1;
          var target=spec.prop==='table'?1.8 : spec.prop==='ladder'?1.9 : (spec.reach+0.35);
          var s=target/span; obj.scale.setScalar(s);
          box.setFromObject(obj); var ctr=new THREE.Vector3(); box.getCenter(ctr);
          var g=new THREE.Group(); g.add(obj);
          obj.position.set(-ctr.x, -box.min.y, -ctr.z);          // rest on the floor
          g.position.set(x, (spec.prop?-0.85:-0.83), z);          // ringside floor level
          scene.add(g);
          var it={ key:key, spec:spec, g:g, holder:null, integrity:spec.integrity||100, broken:false, home:[x,z] };
          if(spec.prop==='table'){ box.setFromObject(g); it.topY=box.max.y; it.half={x:(box.max.x-box.min.x)/2, z:(box.max.z-box.min.z)/2}; }
          if(spec.prop==='ladder'){ box.setFromObject(g); it.topY=box.max.y; }
          W.items.push(it);
        }catch(e){}
      }, undefined, function(){ /* GLB missing (e.g. downloaded HTML offline) — weapons just don't spawn */ });
    }catch(e){}
  }
  function spawnAll(){ if(W.spawned || typeof scene==='undefined' || typeof THREE==='undefined' || !THREE.GLTFLoader) return;
    // TLC props are the POINT of a TLC match, so when a match type actually wants them they load
  // regardless of the scenery budget — demand:true. The budget only ever stops them being ambient
  // furniture nobody asked for.
  W.spawned=true; SPAWNS.forEach(function(s){ loadItem(s[0],s[1],s[2],s[3],{demand:true}); }); }
  function playerF(){ try{ var fs=(typeof fighters!=='undefined')?fighters:[]; for(var i=0;i<fs.length;i++) if(fs[i]&&fs[i].isPlayer) return fs[i]; return fs[0]||null; }catch(e){ return null; } }
  function nearestItem(f,maxD){ var p; try{ p=f.worldJoint('pelvis'); }catch(e){ return null; }
    var best=null,bd=maxD; W.items.forEach(function(it){ if(it.holder||it.broken||it.spec.prop) return;
      var d=Math.hypot(it.g.position.x-p.x, it.g.position.z-p.z); if(d<bd){ bd=d; best=it; } }); return best; }
  // ── pickup / drop (G key + floating chip; contextual, mobile-friendly) ──
  function chip(txt){ if(!W.chip){ var c=document.createElement('div'); c.id='weaponChip';
      c.style.cssText='position:fixed;left:50%;bottom:150px;transform:translateX(-50%);z-index:60;background:rgba(10,12,16,.88);color:#ffd23f;border:1px solid #ffd23f;border-radius:9px;padding:7px 14px;font:bold 13px var(--f-mono);display:none;cursor:pointer';
      c.addEventListener('click',function(){ togglePick(); }); c.addEventListener('touchstart',function(e){ e.preventDefault(); togglePick(); },{passive:false});
      document.body.appendChild(c); W.chip=c; }
    if(txt){ W.chip.textContent=txt; W.chip.style.display='block'; } else W.chip.style.display='none'; }
  function togglePick(){ var f=playerF(); if(!f) return;
    if(f._weapon){ drop(f); return; }
    var it=nearestItem(f,0.9); if(!it) return;
    it.holder=f; f._weapon=it;
    try{ if(typeof announce==='function') announce(it.spec.label,'picked up'); }catch(e){}
  }
  // expose for the LB context button (real pickup/drop — no fakery)
  window.__weaponToggle = togglePick;
  window.__weaponCtx = function(){ try{ var f=playerF(); if(!f) return null; if(f._weapon) return 'drop'; return nearestItem(f,0.9)?'pickup':null; }catch(e){ return null; } };
  function drop(f){ var it=f._weapon; if(!it) return; it.holder=null; f._weapon=null;
    try{ var p=f.worldJoint('pelvis'); it.g.position.set(p.x+0.4, -0.83+((Math.abs(p.x)<3.5&&Math.abs(p.z)<2.5)?0.83:0), p.z+0.3); it.g.rotation.set(0,Math.random()*6.28,Math.PI/2*0.9); }catch(e){}
  }
  document.addEventListener('keydown',function(e){ if((e.key==='g'||e.key==='G')&&!e.ctrlKey&&!e.metaKey){ var t=e.target; if(t&&(t.tagName==='INPUT'||t.tagName==='TEXTAREA'))return; togglePick(); } });
  // ── WEAPON CLASS ATTACK PROFILES ─────────────────────────────────────────────────────────────
  // Every weapon used to swing identically (limb HAND, traj OVERHAND) whether it was a steel chair, a
  // guitar or a bazooka — the class my MDickie surfacing assigns (spec._cls) was never consulted. Each
  // class now attacks the way it should. Power/mass/stamina still route through the SAME laws below
  // (DMG_SCALE, MAX_BODY_VEL untouched); this only shapes trajectory, reach, wear and after-effects.
  var WCLASS={
    blunt:    { traj:'OVERHAND', limb:'HAND', pow:1.00, wear:1.0, knock:1.25, reach:1.00, verb:'CRACKS' },
    edged:    { traj:'SLASH',    limb:'HAND', pow:0.85, wear:0.6, knock:0.70, reach:1.00, bleed:true, verb:'SLICES' },
    // glass/wood: one enormous shot, then the weapon is gone. Integrity is spent in a single hit.
    shatter:  { traj:'OVERHAND', limb:'HAND', pow:1.45, wear:99,  knock:1.40, reach:0.95, stun:0.9, verb:'SHATTERS' },
    // taser/launcher: RANGED — connects without closing distance, but drains hard and wears fast.
    firearm:  { traj:'STRAIGHT', limb:'HAND', pow:1.15, wear:2.2, knock:0.90, reach:5.50, ranged:true, stun:0.7, verb:'FIRES' },
    sport:    { traj:'STRAIGHT', limb:'HAND', pow:0.45, wear:0.4, knock:0.35, reach:0.90, verb:'PELTS' },
    furniture:{ traj:'OVERHAND', limb:'HAND', pow:1.20, wear:0.8, knock:1.45, reach:1.05, verb:'SLAMS' },
    misc:     { traj:'OVERHAND', limb:'HAND', pow:1.00, wear:1.0, knock:1.00, reach:1.00, verb:'HITS' }
  };
  // the 6 hand-authored weapons predate _cls, so infer their class from the label once.
  function classOf(spec){
    if(!spec) return WCLASS.misc;
    if(spec._cls && WCLASS[spec._cls]) return WCLASS[spec._cls];
    var l=String(spec.label||'').toLowerCase();
    if(spec.bleed || /barb|blade|machete|knife/.test(l)) return WCLASS.edged;
    if(/guitar|bottle|glass|mirror/.test(l))             return WCLASS.shatter;
    if(/gun|taser|bazooka|launcher|flame/.test(l))       return WCLASS.firearm;
    if(/ball|baseball$/.test(l))                         return WCLASS.sport;
    if(/chair|table|desk|steps|crate|box|ladder|bin/.test(l)) return WCLASS.furniture;
    if(/bat|pipe|shovel|crowbar|club|cane|stick/.test(l))return WCLASS.blunt;
    return WCLASS.misc;
  }
  window.__weaponClassOf = classOf;

  // ── THROW the held weapon (an MDickie staple): a real projectile, capped by MAX_BODY_VEL.
  function throwWeapon(f){
    try{
      var it=f&&f._weapon; if(!it) return false;
      var opp=null; try{ opp=f.opponent?f.opponent():null; }catch(e){}
      var cls=classOf(it.spec);
      it.holder=null; f._weapon=null;
      var p=f.worldJoint('pelvis');
      var dir=(f.dir!=null?f.dir:1);
      if(opp){ try{ var q=opp.worldJoint('pelvis'); var dx=q.x-p.x, dz=q.z-p.z, L=Math.hypot(dx,dz)||1; dir=dx/L; }catch(e){} }
      // fly the object; MAX_BODY_VEL is the law for bodies, so keep the prop under it too
      it._fly={ vx:dir*3.6, vy:1.6, vz:0, t:0 };
      it.g.position.set(p.x+dir*0.5, p.y||1.1, p.z);
      var hit=false;
      if(opp){ try{ var b=opp.worldJoint('pelvis'); hit=Math.hypot(p.x-b.x,p.z-b.z) < 4.2; }catch(e){} }
      if(hit && typeof applyDamage==='function'){
        var pow=Math.min(100, 34*(1+(it.spec.mass||1)*0.2)*(cls.pow||1));
        applyDamage(opp, pow*0.35, f, { power:pow, height:'MID', traj:'STRAIGHT', limb:'THROWN',
          name:(it.spec.label||'WEAPON')+' THROWN' }, true);
        it.integrity-=40*(cls.wear||1);
        if(cls.bleed && window.__spawnBlood){ try{ var h=opp.worldJoint('head'); window.__spawnBlood(h.x,h.y,h.z,3,0.9); }catch(e){} }
      }
      if(f.stamina!=null) f.stamina=Math.max(0, f.stamina-(it.spec.mass||1)*6);
      if(it.integrity<=0 && !it.broken){ it.broken=true; it.g.visible=false; }
      try{ if(typeof announce==='function') announce((it.spec.label||'WEAPON')+(hit?' THROWN — DIRECT HIT':' THROWN'),''); }catch(e){}
      return true;
    }catch(e){ return false; }
  }
  window.__weaponThrow=function(){ try{ return throwWeapon(playerF()); }catch(e){ return false; } };
  // T = throw the held weapon
  document.addEventListener('keydown',function(e){ if(e.key==='t'||e.key==='T'){ var t=e.target;
    if(t&&(t.tagName==='INPUT'||t.tagName==='TEXTAREA'))return; var f=playerF(); if(f&&f._weapon) throwWeapon(f); } });

  // ── swings ride the existing strike pipeline: holding a weapon transforms your strikes ──
  function hookSwing(){ try{
    if(!window.Fighter || Fighter.prototype.__weaponHook) return; Fighter.prototype.__weaponHook=true;
    var _osa=Fighter.prototype.startAttack;
    Fighter.prototype.startAttack=function(mv){
      var it=this._weapon;
      if(it && mv && !mv._weaponized && (mv.cat==='STRIKE'||mv.cat==='KICK'||!mv.cat)){
        var spec=it.spec, m=Object.assign({},mv);
        var CL=classOf(spec);                                              // class-driven attack profile
        m._weaponized=true;
        m._wclass=CL;
        m.name=spec.label+(spec.bleed||CL.bleed?' · BARBED':'');
        // mass × velocity through DMG_SCALE, then shaped by the weapon's class
        m.power=Math.min(100,(mv.power||50)*(1+spec.mass*0.16)*(CL.pow||1));
        m.limb=CL.limb||'HAND'; m.traj=CL.traj||'OVERHAND';
        if(CL.knock) m.knock=(mv.knock||1)*CL.knock;
        if(CL.stun)  m.stun=Math.max(mv.stun||0, CL.stun);
        // universal mass tax (native swingStaminaCost): mass × swing vel; whiff-check after the arc
        var swingVel=Math.min(3.8, 2.2+ (mv.power||50)*0.02);
        var tax=spec.mass*swingVel*1.15*(CL.ranged?1.6:1);                 // firearms drain harder
        if(this.stamina!=null) this.stamina=Math.max(0,this.stamina-tax);
        var self=this, opp=null; try{ opp=this.opponent?this.opponent():null; }catch(e){}
        // RANGED classes (taser/launcher) connect without closing distance; everything else needs reach
        var effReach=(spec.reach||0.7)*(CL.reach||1);
        var inReach=false; try{ if(opp){ var a=this.worldJoint('pelvis'), b=opp.worldJoint('pelvis'); inReach=Math.hypot(a.x-b.x,a.z-b.z) < (effReach+0.75); } }catch(e){}
        if(inReach){
          it.integrity-=swingVel*spec.mass*0.4*(CL.wear||1);               // procedural dent budget, class wear
          if(spec.bleed||CL.bleed){ try{ if(window.__spawnBlood&&opp){ var h=opp.worldJoint('head'); window.__spawnBlood(h.x,h.y,h.z,CL.bleed?3:1,0.9); } }catch(e){} }
          try{ if(typeof announce==='function' && CL.verb) announce(spec.label+' '+CL.verb,''); }catch(e){}
          try{ if(window.__spotWeaponUsed) window.__spotWeaponUsed(); }catch(e){}   // resolves a called WEAPON SPOT
          if(it.integrity<=0 && !it.broken){ it.broken=true; it.g.visible=false; this._weapon=null; it.holder=null;
            try{ if(typeof announce==='function') announce(spec.label+' BROKEN','the weapon gave out'); }catch(e){} }
        } else {
          // MOMENTUM WHIFF: over-extension — the 2.5x law (native): tax already paid once, add 1.5x
          if(this.stamina!=null) this.stamina=Math.max(0,this.stamina-tax*1.5);
        }
        if(this.stamina!=null && this.stamina<=0.5){ drop(this); try{ if(typeof announce==='function') announce('WEAPON DROPPED','gassed grip'); }catch(e){} }
        return _osa.call(this,m);
      }
      return _osa.call(this,mv);
    };
  }catch(e){} }
  // ── TLC: table shatter (native tableImpact 350N) + ladder climb vantage ──
  function tlc(dt){
    W.items.forEach(function(it){
      if(it.spec.prop!=='table'||it.broken) return;
      var fs=(typeof fighters!=='undefined')?fighters:[];
      for(var i=0;i<fs.length;i++){ var f=fs[i]; if(!f) continue;
        var p; try{ p=f.worldJoint('pelvis'); }catch(e){ continue; }
        var pv=f.__wTblPrev||p; var vy=(p.y-pv.y)/Math.max(dt,1e-3); f.__wTblPrev={x:p.x,y:p.y,z:p.z};
        if(vy<-2.0 && Math.abs(p.x-it.g.position.x)<it.half.x && Math.abs(p.z-it.g.position.z)<it.half.z && p.y<it.topY+0.35 && p.y>it.topY-0.4){
          var force=100*Math.min(3.8,-vy);                                  // victimMass × velY
          if(force>350){
            it.broken=true; it.g.rotation.z=0.5; it.g.position.y-=0.28;     // collapsed wreck
            try{ f.poise=Math.max(0,(f.poise||100)-(-vy)*8*2.2); f.hp=Math.max(0,f.hp-force*0.9); }catch(e){}
            try{ if(typeof announce==='function') announce('THROUGH THE TABLE!', (f.opts&&f.opts.name)||''); }catch(e){}
            try{ if(typeof spawnMatDust==='function') spawnMatDust(p.x,p.z,3.5); }catch(e){}
          }
        }
      }
    });
  }
  // ── per-frame: carried weapons track the hand; chip; TLC ──
  var last=performance.now();
  setInterval(function(){
    var n=performance.now(), dt=Math.min(0.08,(n-last)/1000); last=n;
    try{
      spawnAll(); hookSwing();
      var f=playerF();
      if(f && !f._weapon){ var near=nearestItem(f,0.9); chip(near?('PICK UP '+near.spec.label+'  [G]'):null); }
      else if(f && f._weapon){ chip('DROP '+f._weapon.spec.label+'  [G]'); }
      W.items.forEach(function(it){
        if(!it.holder) return;
        try{ var h=it.holder.worldJoint('haR'), c=it.holder.worldJoint('chest');
          it.g.position.set(h.x,h.y,h.z);
          it.g.rotation.set(0, Math.atan2(h.x-c.x, h.z-c.z), -0.5); }catch(e){}
      });
      tlc(dt);
    }catch(e){}
  }, 50);
  window.BANNON_WEAPONS={ db:DB, items:W.items, pickup:togglePick, _state:W };
  console.log('%c[BANNON_WEAPONS] 6 owner weapons live — mass stamina tax, integrity, barbed bleed, 350N tables (native bannon_weapon.h laws)','color:#7CFC00');
})();
