
// ============================================================================
// ATTACK / BLOCK / HURT / STUMBLE POSES  +  MESH RENDER
// ============================================================================
Fighter.prototype.startAttack = function(move){
  if (this.state==='attack' && this.attackPhase < ((this.isPlayer && this.stamina > (this.maxStamina||100)*0.2) ? 0 : 0.6)) return false;   // v133: zero gate for player while stamina holds — instant chain; gassed = 0.6
  if (this.ragdoll || this.state==='down' || this.state==='getup' || this.state==='grabbed' || this.state==='deliver' || this.state==='ropeexit') return false; // v101.5: ropeexit added
  if (this.stamina < 8) return false;
  this.state = 'attack';
  this.stateTime = 0;
  this.attackData = move;
  this.attackPhase = 0;
  this.hitLanded = false;
  // DISTANCE-AWARE REACH: lock the extension this strike will use based on range NOW.
  // close target -> short punch; far target -> full extension to reach.
  const opp = this.opponent();
  const dist = opp ? Math.abs(opp.x - this.x) : 1.4;
  const isKick = move.limb.includes('KICK') || move.limb==='KNEE';
  const maxR = isKick ? 1.35 : 1.05;
  this.atkReach = clamp((dist - 0.45) / 1.4, 0.45, 1.0) * maxR + 0.18; // peak forward extension
  this.atkStamina = this.stamina; // strength sampled at launch (tired = weaker)
  this.atkLoaded = !!move._loaded;
  this.hitConnected = false;
  this._whiffed = false;
  // PER-THROW VARIATION — no two strikes identical (timing, angle, depth, recovery)
  this.atkVary = {
    spd:    0.88 + Math.random()*0.26,      // speed jitter
    windup: 0.80 + Math.random()*0.45,      // load depth
    zspread:(Math.random()-0.5)*0.09,       // lateral aim wobble
    yoff:   (Math.random()-0.5)*0.10,       // target-height wobble
    recover:0.85 + Math.random()*0.35,      // recovery speed
    lead:   0.20 + Math.random()*0.10       // when the hips fire
  };
  const cost = (move.staminaCost || (move.power*0.14 + 6)) * (move._loaded?1.5:1);
  this.stamina = Math.max(0, this.stamina - cost*0.5);
  return true;
};

Fighter.prototype.poseAttack = function(dt){
  const m = this.attackData;
  var CW=(typeof DIRECTOR!=='undefined'&&DIRECTOR.combat)?DIRECTOR.combat:{}; var cwf=function(k){return CW[k]==null?1:CW[k];};
  // stamina-scaled speed — tired fighters throw slower
  const stamF = 0.35 + 0.65*Math.min(1.0,(this.atkStamina!=null?this.atkStamina:this.stamina)/(this.maxStamina||100)); // v101
  const vary = this.atkVary || {spd:1,windup:1,zspread:0,yoff:0,recover:1,lead:0.25};
  const profileSpd = this.speedMultiplier || 1.0;
  // UFC weight tuning: mass slows the swing (normalized at 1.0 so mid-card is untouched)
  const massSpd = clamp(1 - 0.12*((this.strikeMass ? this.strikeMass() : 1) - 1), 0.85, 1.08);
  const spd = (0.5 + m.speed/100 * 1.6) * stamF * (m._loaded?0.78:1) * vary.spd * cwf('speed') * STRIKE.speed * profileSpd * massSpd;
  // recovery is allowed to be a touch faster/slower per throw
  const _adr = (window.ADRENALINE===false)?1:(1 + (this.adrenaline||0)/100*0.22);
  const _crash = (this._adrCrash>0)?0.72:1;
  let phaseStep = dt * spd * 2.2 * _adr * _crash * (this.attackPhase>0.55 ? vary.recover*STRIKE.recover : 1);
  // ── A CAPTURE PLAYS AT ITS OWN SPEED, NOT THE MOVE TIMER'S ────────────────────────────────
  // OWNER: "the animations are happening at so fast speeds that u can't see the animations on
  // strikes happening". He is exactly right and this line is why.
  //
  // attackPhase runs 0 -> 1 in about 0.45s (dt * 2.2), which is the correct life of a PROCEDURAL
  // jab. But `p` is then handed straight to studioApplyClipPose as the clip's phase, which maps the
  // WHOLE CAPTURE onto that 0.45s window. So the capture plays at (clip.dur / 0.45)x:
  //     a 2.15s capture (JUNGLE_JUICE)      -> 4.8x speed
  //     a 4.22s capture (TIGER_FEINT_KICK)  -> 9.4x speed
  //     an 11s FBX bake (DOUBLESUPLEX)      -> 24x  = a single-frame blur
  // Every mocap capture we own has been fast-forwarded into invisibility. Fixing the bone-name
  // resolution earlier made the clips REACH the skeleton; it could not make them watchable, because
  // they were still being played at up to twenty-four times speed.
  //
  // When a move carries a clip, the phase now advances at the CLIP's rate instead: one playback over
  // the capture's own duration, clamped into a window that still reads as a wrestling move (a 0.2s
  // capture is not stretched to a crawl, an 11s one is not allowed to stop the match). The strike's
  // own speed stats still scale it, so a fast fighter still throws faster — only the BASE rate now
  // comes from the animation rather than from a constant that knows nothing about it.
  // window.CLIP_RATE=false reverts to the old constant.
  try{
    var _rc = (m && m.clip && window.__studioClip) ? window.__studioClip(m.clip) : null;
    if (window.CLIP_RATE !== false && _rc){
      const _cd = _rc.dur || 0;
      if (_cd > 0.05){
        const _lo = (window.CLIP_MIN_DUR != null ? window.CLIP_MIN_DUR : 0.34);
        const _hi = (window.CLIP_MAX_DUR != null ? window.CLIP_MAX_DUR : 1.50);
        const _play = Math.max(_lo, Math.min(_hi, _cd));
        // keep the per-fighter speed feel: spd is ~1 for an average striker, so this stays honest
        phaseStep = dt * (spd * _adr * _crash) / _play;
      }
    }
  }catch(_e){}
  this.attackPhase = Math.min(1, Math.max(0, this.attackPhase + phaseStep)); // v101 guard NaN/neg
  const p = this.attackPhase;
  // phases: windup (0-0.3), strike (0.3-0.55), recover (0.55-1)
  const isLeft = m.limb.includes('LEFT') || m.limb==='KNEE';
  const isKick = m.limb.includes('KICK') || m.limb==='KNEE';
  const isHead = m.limb==='HEADBUTT';
  const isElbow = m.limb==='ELBOW';

  // UFC BASE GUARD under every strike — hands stay at chin until the striking arm fires
  this.J.pelvis.set(0, 0.88, 0);
  // v7: 3-segment spine base in attack
  this.J.spineLow.set(0, 1.04, 0);
  this.J.spineMid.set(0.03, 1.20, 0);
  this.J.chest.set(0.08, 1.28, 0);
  this.J.head.set(0.04, 1.63, 0);
  // WIDER SHOULDERS in attack — deltoids roll forward hard into the shot
  this.J.shL.set(0.04, 1.36, 0.22); this.J.shR.set(0.04, 1.36, -0.22);
  this.J.clavL.set(0.02, 1.34, 0.13); this.J.clavR.set(0.02, 1.34,-0.13);
  this.J.hipL.set(0.02, 0.875, 0.15); this.J.hipR.set(-0.02, 0.865, -0.15);
  // NON-STRIKING HAND SNAPS TO JAW — the rear/lead guard tucks tight on every attack
  // This is the defining visual of high-level boxing/MMA: the off-hand NEVER floats
  this.J.haL.set(0.20, 1.50, 0.14); this.J.haR.set(0.18, 1.50, -0.11);
  this.J.elL.set(0.15, 1.13, 0.20); this.J.elR.set(0.13, 1.10, -0.20);

  // strike reach curve: windup back (depth varies), then snap forward, then recoil
  const wd = -0.15 * vary.windup * cwf('windup') * STRIKE.windup;
  let reach;
  if (p < 0.3) reach = wd * (p/0.3);                                   // load
  else if (p < 0.55) reach = lerp(wd, 1.0, smoothstep((p-0.3)/0.25));  // fire
  else reach = lerp(1.0, 0, smoothstep((p-0.55)/0.45));                // recover

  // hit registration mid-strike
  // MULTI-HIT. A WWE strong strike / strike-grapple is ONE animation containing SEVERAL contacts —
  // overhand right, then a forearm, then the clinch lands — not a combo string of separate presses.
  // The engine only ever knew how to land one hit per move, at a fixed 0.42-0.58 window, so any move
  // like that could only ever register its first contact. `m.hits[]` gives each contact its own
  // phase, limb and power; moves without it take the original single-hit path untouched.
  // Recover the contact list by NAME as well as off the object. Something between startAttack and
  // here shallow-copies a STRIKE move without carrying hits[] — STO (a GRAPPLE) and SWANTON (a DIVE)
  // both kept theirs while STRONG STRIKE COMBO arrived stripped and fell to the single-hit path,
  // landing 1 contact where 3 were authored. Looking the move up by name makes that unloseable.
  var _hits = (m && m.hits && m.hits.length) ? m.hits
            : (m && m.name && window.__authoredHits && window.__authoredHits[m.name]) || null;
  if (_hits && _hits.length) {
    if (!this._hitFlags || this._hitFlags.__move !== m) this._hitFlags = { __move: m };
    for (var _hi = 0; _hi < _hits.length; _hi++) {
      var _h = _hits[_hi];
      if (p >= _h.t && p <= _h.t + 0.10 && !this._hitFlags[_hi]) {
        this._hitFlags[_hi] = true;
        this.hitLanded = true;                       // keep the legacy flag honest for other systems
        // each contact registers as its own hit with its own limb and power, so BANNON_IMPACT's
        // kinetic model reads the right limb velocity for THAT beat rather than the move's average
        var _sub = Object.assign({}, m, { limb: _h.limb || m.limb, power: _h.power || m.power, _hitIndex: _hi });
        try{ if(window.PHYS_STRIKE && window.RK_BODY && window.BPHYS && window.BPHYS.physStrike) window.BPHYS.physStrike(this, _sub); }catch(e){}
        registerHit(this, _sub);
        // a strike that ENDS IN a clinch does not recover to guard — it hands off to the grapple
        if (_h.type === 'grapple' && m.endsIn === 'CLINCH') {
          try{ this._pendingClinch = true; }catch(e){}
        }
      }
    }
  } else if (p >= 0.42 && p <= 0.58 && !this.hitLanded) {
    this.hitLanded = true;
    if(window.PHYS_STRIKE && window.RK_BODY && window.BPHYS && window.BPHYS.physStrike) window.BPHYS.physStrike(this, m);
    registerHit(this, m);
  }
  // ── WHICH CAPTURE THIS MOVE PLAYS ────────────────────────────────────────────────────────────
  // Three separate lines used to do this — the moveset editor's equipped clip, then
  // combat_clip_map.json, then __slotClipRotate — and the LAST one won unconditionally, so a
  // variety layer overwrote a limb-matched choice with whatever the fighter happened to have in a
  // coarse slot. MEASURED: FIRE JAB (a LEFT JAB) played CrotchChop / HurricaneRana / FaceGouge on
  // three consecutive throws, RIP UPPERCUT played Drop Kick, OVERHAND LEFT played
  // SchoolBoySuperkick, and LEO CROSS played NOTHING five times running even though
  // __combatClipFor('LEO CROSS') returns 'Combo Punch' on demand and that capture was resident.
  //
  // One call now, one order of authority (player's equipped choice > the limb/trajectory map >
  // variety), and variety may only substitute a capture whose ENGINE fits the move's own limb.
  // See BANNON_CLIP_FIT. Damage, timing, reach and every other tuned number are untouched — only
  // which capture the body plays changes.
  if (m && window.__resolveMoveClip){ try{ var _rv = window.__resolveMoveClip(this, m); if (_rv) m.clip = _rv; }catch(_e){} }
  // (VARIETY still happens — __slotClipRotate is step 3 inside __resolveMoveClip above. It used to
  // be a fourth, unconditional line here, which is precisely how it came to overwrite the map's
  // limb-matched pick with a kick on a jab.)
  // LAZY-LOAD a mapped clip that isn't in STUDIO yet (the #1 reason mapped moves fell back to
  // procedural: the clip was named on the move but never loaded). Next rep plays the real mocap.
  if (m && m.clip && window.loadClipFor && !(window.__studioClip && window.__studioClip(m.clip))){ try{ window.loadClipFor(m.clip); }catch(_e){} }
  // BANNON STUDIO: custom clip drives the body while hit/damage above stays as-is
  // resolve through __studioClip, never verbatim — the combat map hands us "Drop Kick (1)" and the
  // clip is banked as DROP_KICK_1. Verbatim missed on 100% of moves (measured: 72 fired, 0 played).
  var _mc = (m && m.clip && window.__studioClip) ? window.__studioClip(m.clip) : null;
  if (_mc) { studioApplyClipPose(this, _mc, p); return; }

  // KINETIC CHAIN — UFC/MMA grade: hips fire first (weight transfer), torso whips after,
  // then the shoulder drives through, arm extends last. The OFF-HAND TUCKS TO JAW as power fires.
  // Sequence: hip → torso → shoulder → elbow snap → fist extension
  const drive = isLeft ? 1 : -1;
  // Hip fire leads by vary.lead (default ~0.23) — the pelvis ROTATES before the arm moves
  const hipFire    = smoothstep(clamp((p - vary.lead) / 0.28, 0, 1));
  // Shoulder drive follows the hip by ~1 frame (0.05s) — the classic kinetic chain gap
  const shDrive    = smoothstep(clamp((p - vary.lead - 0.05) / 0.28, 0, 1));
  // Chest whip is last of the body rotation — thoracic follows lumbar
  const chestWhip  = smoothstep(clamp((p - vary.lead - 0.10) / 0.28, 0, 1));

  // WEIGHT SHIFT: body drives into the shot, not away from it
  const wshift = Math.max(0, reach) * 0.09 * cwf('weight');
  // v101: forward pelvis translation drives the body weight INTO the punch (not just rotation)
  // This is the Euphoria/UFC 'commit to the shot' feeling — the center of mass actually moves
  const _fwdDrive = Math.max(0, reach) * 0.038 * (m._loaded ? 1.35 : 1.0);
  // HIP ROTATION — rear hip fires forward on the striking side; lead hip stays
  const hipRot = hipFire * 0.28 * drive * cwf('hip');
  this.J.pelvis.set(wshift - 0.02 + _fwdDrive * Math.sign(drive||1), 0.88, hipRot); // v101: mass commits forward
  // v7 3-SEGMENT SPINE KINETIC CHAIN: lumbar fires with hips, thoracic lags behind, creates whip
  // This is the #1 visual of pro strikes — the S-curve spine wave
  const lumbRot = hipFire * 0.18 * drive;           // lumbar twists with hips
  const thoracicRot = chestWhip * 0.24 * drive;     // thoracic WHIPS after
  this.J.spineLow.set(wshift*0.5 - 0.01, 1.04, lumbRot);
  this.J.spineMid.set(wshift*0.7 + 0.02, 1.20, (lumbRot+thoracicRot)*0.5);
  // CHEST: torso whips through, shoulder on striking side drives forward HARD
  // The shoulder dip on the striking side (head goes toward the shot) is a key visual
  const chestFwd = 0.08 + Math.max(0, reach) * 0.12;
  const chestRot = (hipFire * 0.10 + chestWhip * 0.18) * drive * cwf('hip');
  this.J.chest.set(chestFwd, 1.28, chestRot);
  this.lean = reach * 0.16 * cwf('weight');

  // STRIKING SHOULDER drives forward and DOWN into the shot (the shoulder dip)
  const strikeSh = isLeft ? 'shL' : 'shR';
  const guardSh  = isLeft ? 'shR' : 'shL';
  const strikeCl = isLeft ? 'clavL' : 'clavR';
  const guardCl  = isLeft ? 'clavR' : 'clavL';
  const shDip = shDrive * 0.06;  // the shoulder dips as the arm extends
  const shFwd = shDrive * 0.13;  // v118: stronger shoulder/clavicle protraction — the girdle drives the fist forward (real reach + shoulder/clavicle articulation), so distance comes from the chain, not from over-stretching the arm
  this.J[strikeSh].set(0.04 + shFwd, 1.36 - shDip, drive > 0 ? 0.22 : -0.22);
  // v7: clavicle elevation on the striking side (clavicle rises as arm elevates)
  const clavElev = shDrive * 0.05;
  this.J[strikeCl].set(0.02 + shFwd*0.6, 1.34 + clavElev, drive > 0 ? 0.13 : -0.13);
  // GUARD SHOULDER stays back and up — the rotation RAISES the guard side
  this.J[guardSh].set(0.04 - shFwd * 0.3, 1.36 + shDip * 0.5, drive > 0 ? -0.22 : 0.22);
  this.J[guardCl].set(0.02, 1.345, drive > 0 ? -0.13 : 0.13);

  // GUARD HAND SNAPS TO JAW on the non-striking side as power fires
  // At peak extension the off-hand is GLUED to the cheek — textbook UFC
  const jawSnap = smoothstep(clamp((p - 0.20) / 0.25, 0, 1));
  const guardHa = isLeft ? 'haR' : 'haL';
  const guardEl = isLeft ? 'elR' : 'elL';
  const guardZ  = isLeft ? -0.10 : 0.14;
  this.J[guardHa].set(lerp(0.18, 0.16, jawSnap), lerp(1.48, 1.52, jawSnap), guardZ);
  this.J[guardEl].set(lerp(0.13, 0.11, jawSnap), lerp(1.10, 1.13, jawSnap), isLeft ? -0.19 : 0.19);

  const ext = 0.22 + reach * (this.atkReach!=null?this.atkReach:0.72) * STRIKE.reach;   // distance-aware extension
  const trajLift = (h)=> h==='HIGH'?1.55 : h==='LOW'?0.55 : h==='GROUND'?0.30 : 1.15;
  const ty = trajLift(m.height);

  // FLYING / JUMPING / DIVING — leap off the ground toward the target
  const fly = (m.traj==='FLYING'||m.traj==='JUMPING'||m.traj==='DIVING');
  this.airLift = fly ? Math.sin(clamp(p,0,1)*Math.PI) * 0.3 : 0;   // small snappy hop, not floaty
  if (fly && p>0.15 && p<0.6){
    const opp = this.opponent();
    if (opp){
      const d = Math.hypot(opp.x-this.x, opp.z-this.z);
      if (d > 1.0){ const f=this.forward(); this.x+=f.x*dt*2.6; this.z+=f.z*dt*2.6; }
    }
  }

  if (isKick && m.limb!=='KNEE') {
    // kicking foot drives forward/up
    const kf = isLeft ? 'ftL' : 'ftR';
    const kk = isLeft ? 'knL' : 'knR';
    const kh = isLeft ? 'hipL' : 'hipR';
    let kx = ext, ky = ty - 0.4, kz = isLeft ? 0.10 : -0.10;
    if (m.traj==='SWEEP') { ky = 0.12; kx = ext*1.1; }
    if (m.traj==='SPINNING') { kx = ext*1.05; ky = 1.25; this.J.chest.set(chestFwd, 1.28, reach*0.5*(isLeft?1:-1)); }
    this.J[kf].set(kx*1.08, Math.max(0.06,ky), kz);   // foot extends further
    this.J[kk].set(kx*0.52, ky*0.55+0.32, kz*1.05);   // knee bends more naturally
    // plant other foot
    const of = isLeft?'ftR':'ftL', ok=isLeft?'knR':'knL';
    this.J[of].set(0.02,0.05, isLeft?-0.16:0.16);
    this.J[ok].set(0.10,0.45, isLeft?-0.14:0.14);
    // arms balance
    this.J.haL.set(0.10,1.30,0.30); this.J.haR.set(0.10,1.30,-0.30);
    this.solveFootIKPlanted(isLeft?'R':'L', dt);
  } else if (m.limb==='KNEE') {
    const kk = isLeft?'knL':'knR', kh=isLeft?'hipL':'hipR', kf=isLeft?'ftL':'ftR';
    if (m.limb==='KNEE'){                                                  // KNEE strike: chambered — knee leads, foot trails
      this.J[kk].set(ext*0.8, 0.85 + reach*0.25, isLeft?0.08:-0.08);
      this.J[kf].set(ext*0.4, 0.35, isLeft?0.10:-0.10);
    } else {                                                               // KICK: the FOOT is the strike apex; knee bends naturally between hip and foot, never backward
      const hiK = m.height==='HIGH', loK = m.height==='LOW';
      const fy = hiK ? (1.12 + reach*0.35) : loK ? 0.30 : 0.78;
      this.J[kf].set(ext*(hiK?1.0:0.88), fy, isLeft?0.10:-0.10);
      this.J[kk].set(ext*0.5, Math.max(0.60, fy*0.55+0.33), isLeft?0.09:-0.09);
    }
    this.J[kh].set(0,0.84, isLeft?0.13:-0.13);
    this.solveFootIKPlanted(isLeft?'R':'L', dt);
  } else {
    // hand strike — IK-reach toward the opponent's ACTUAL target zone (head/chest/pelvis)
    const ha = isLeft?'haL':'haR', el=isLeft?'elL':'elR', sh=isLeft?'shL':'shR';
    let aimJoint = m.height==='HIGH'?'head' : m.height==='LOW'?'pelvis' : 'chest';
    // grounded strikes aim at the zone's actual body part on the downed opponent (verlet-true)
    if (m.height==='GROUND') aimJoint = m._groundZone==='HEAD'?'head' : m._groundZone==='FEET'?'knR' : 'chest';
    // CHAMBER (guard position): hands at chin, elbows down — the START of every punch
    const gx=0.22, gy=1.50, gz=isLeft?0.14:-0.11;   // chin-level guard (not chest-level)
    let tx=ext, ty2=ty, tz=isLeft?0.10:-0.10;
    const opp2=this.opponent();
    if (opp2){
      const wp=opp2.worldJoint(aimJoint);
      const f=this.facing, dx=wp.x-this.x, dz=wp.z-this.z;
      const lx = dx*Math.cos(f) - dz*Math.sin(f);
      const lz = dx*Math.sin(f) + dz*Math.cos(f);
      const maxReach=Math.min((this.atkReach!=null?this.atkReach:0.8)+0.72, 0.90);   // v118: HARD-CAP to the arm's real reach (~0.90 from center). Was 1.52 — the hand targeted ~2x past arm length, so the bone-length clamp yanked it back EVERY frame: that was both the "punch barely reaches" AND the jitter/shaking at full extension (arm fighting its own clamp). Now it extends fully to a REACHABLE point — reach via the kinetic chain + step-in, not via over-stretching.
      tx  = clamp(lx*1.02, 0.22, maxReach);
      // v114 MID-SWING TARGET TRACKING: during the drive phase (0.3-0.7),
      // the hand target lerps toward where the opponent actually is right now.
      // This makes the arm "hunt" the target if they move — not a locked trajectory.
      const opp = this.opponent ? this.opponent() : null;
      if (opp && p > 0.28 && p < 0.72 && !m._locked){
        const oppLocalX = Math.hypot(opp.x - this.x, (opp.z||0) - (this.z||0));
        const trackAmt  = (p - 0.28) / 0.44;           // 0→1 during drive phase
        const trackStr  = Math.sin(trackAmt * Math.PI) * 0.25;  // bell curve peak at 0.5
        tx = tx + (clamp(oppLocalX - 0.2, 0, maxReach) - tx) * trackStr;
      }
      tz  = clamp(lz, -0.55, 0.55) + vary.zspread + (isLeft?0.05:-0.05);
      ty2 = clamp(wp.y + vary.yoff, m.height==='GROUND'?0.10:0.4, 1.85);   // grounded shots reach the mat
    }
    const rr = clamp(reach,0,1);
    let hx = lerp(gx, tx, rr), hy = lerp(gy, ty2, rr), hz = lerp(gz, tz, rr);
    const arc = Math.sin(Math.min(1,rr)*Math.PI);
    if (m.traj==='HOOK'){
      // Hook CIRCLES around the guard — wide lateral sweep, elbow leads, hand arrives last
      hz += (isLeft?0.78:-0.78)*arc;
      hx -= 0.32*arc;
      hy += 0.02*arc - 0.05*(1-arc);   // slight dip mid-arc so it travels around not over
      // elbow leads the hook visually
      this.J[el].set(hx*0.45 + (isLeft?0.18:-0.18)*arc, (hy+1.18)*0.50 + 0.06*arc, hz*1.65);
    } else if (m.traj==='UPPERCUT'){
      // Uppercut: hand DROPS low in windup, DRIVES upward from the floor
      const windDip = clamp(1 - rr*3.5, 0, 1);   // only present during windup
      hy += -0.52*arc + 0.42*rr - 0.28*windDip;  // dip LOW, then rise hard
      hx -= 0.22*arc;
      hz += (isLeft?0.12:-0.12)*arc;
      // elbow tucks inward and low — classic uppercut chamber
      this.J[el].set(hx*0.70, Math.max(0.55, hy*0.65 + 0.18*rr), hz*0.90);
    } else if (m.traj==='OVERHAND'){
      // Overhand: arcs HIGH first then CHOPS down over the top
      hy += 0.68*arc*(1 - rr*0.55);   // peaks high mid-swing then drops
      hx -= 0.14*arc;
      hz += (isLeft?0.22:-0.22)*arc;
      // elbow flares OUT and UP — the overhand is a looping bomb
      this.J[el].set(hx*0.50 + (isLeft?0.14:-0.14)*arc, (hy+1.22)*0.52 + 0.10*arc, hz*1.45);
    } else if (m.traj==='SPINNING'){
      hz += (isLeft?0.68:-0.68)*arc;
      this.J.chest.set(chestFwd, 1.28, reach*0.9*(isLeft?1:-1));
    }
    if (m.traj==='FLYING'){
      const fl = Math.sin(Math.min(1,rr)*Math.PI);
      this.J.ftR.set(-0.55*fl, 0.30+0.25*fl, -0.16); this.J.knR.set(-0.25*fl, 0.50+0.15*fl, -0.14);
      this.J.ftL.set( 0.18*fl, 0.22+0.30*fl,  0.16); this.J.knL.set( 0.22*fl, 0.55+0.25*fl,  0.14);
    }
    if (isElbow) { hx = lerp(gx, tx*0.62, rr); }
    if (isHead)  { this.J.head.set(0.05+reach*0.4, 1.62, 0); }
    this.J[ha].set(hx, hy, hz);
    // v120 PATCH E: ELBOW DRIVE — real two-bone IK with a trajectory-specific pole vector instead
    // of a midpoint average (the old `(hx*elbowBehind, (hy+1.18)*0.5, ...)` line locked the elbow
    // to ride as a dependent fraction of the hand position, which is why it never visibly bent or
    // extended — a literal "turnstile arm" rotating rigidly from the shoulder). The pole vector is
    // what makes the elbow swing and extend like a real joint: straight punches drive the pole
    // nearly flat (elbow trails low & tight, full extension at peak), hooks rotate the pole outward
    // (elbow leads wide), uppercuts drop the pole hard (elbow drives up from underneath).
    let _poleX = -0.55, _poleY = -0.20, _poleZ = isLeft ? 0.22 : -0.22;
    if (m.traj==='HOOK'){ _poleX = -0.15; _poleY = -0.05; _poleZ = isLeft ? 0.85 : -0.85; }
    else if (m.traj==='UPPERCUT'){ _poleX = -0.30; _poleY = -0.90; _poleZ = isLeft ? 0.15 : -0.15; }
    else if (m.traj==='OVERHAND'){ _poleX = -0.20; _poleY = 0.55; _poleZ = isLeft ? 0.30 : -0.30; }
    else if (isElbow){ _poleX = -0.10; _poleY = -0.10; _poleZ = isLeft ? 0.60 : -0.60; }
    // pole vector ramps in with extension — at chamber (rr=0) elbow sits in neutral guard bend,
    // at full extension (rr=1) the pole fully commits so the joint genuinely opens up
    const _poleRamp = smoothstep(clamp(rr,0,1));
    this._twoBoneIK(sh, el, ha, this.uArmLen, this.fArmLen,
      {x: lerp(-0.40, _poleX, _poleRamp), y: lerp(0.50, _poleY, _poleRamp), z: lerp(isLeft?0.18:-0.18, _poleZ, _poleRamp)});
    // feet planted, weight forward with proper hip hinge
    this.ftTgtL.set(0.06 + reach*0.12, 0.05, 0.17);
    this.ftTgtR.set(0.04 - reach*0.05, 0.05, -0.17);
    this.J.ftL.set(this.ftTgtL.x,0.05,this.ftTgtL.z); this.J.ftR.set(this.ftTgtR.x,0.05,this.ftTgtR.z);
    this.J.knL.set(this.ftTgtL.x*0.5+0.09,0.46,0.15); this.J.knR.set(this.ftTgtR.x*0.5+0.09,0.46,-0.15);
    
    if (!m.traj || m.traj==='STRAIGHT'){
      // straights: elbow stays tight behind the hand, not flared
      this.J[el].set(hx*0.58, (hy+1.20)*0.50, hz*1.10);
    }
  }
  // WHIFF — a committed power shot that misses carries you off balance
  // v75: stronger whiff — more overextension, arm swings past, body turns with the momentum, recovery longer
  if (p>0.55 && !this.hitConnected && !this._whiffed && (m.power>52 || this.atkLoaded)){
    this._whiffed = true;
    const _whiffPow = clamp(m.power/100, 0.5, 1.0);
    this.poise = clamp((this.poise||100) - 22*_whiffPow, 0, 100);
    const fw=this.forward();
    // lurch forward with the swing
    this.x = this.x + fw.x*(0.14 + _whiffPow*0.10);
    this.z = this.z + fw.z*(0.14 + _whiffPow*0.10);
    if (this._zoneClamp) this._zoneClamp();
    else { this.x = clamp(this.x, -ARENA_HALF, ARENA_HALF); this.z = clamp(this.z, -ARENA_HALF_Z, ARENA_HALF_Z); }
    this.lean = 0.32 + _whiffPow*0.12;
    // arm swings PAST target — hand overshoots; body rotates with the momentum for a beat
    const _wSide = m.limb==='jab'||m.limb==='cross'?1:0;
    if (_wSide) {
      // punch whiff: punch arm swings wide, body rotates
      const _ha = m.limb==='jab'?'haL':'haR', _el = m.limb==='jab'?'elL':'elR';
      const _wz = m.limb==='jab'?-0.10:0.10;
      if(this.J[_ha]){ this.J[_ha].tgt.x += fw.x*0.18; this.J[_ha].tgt.z += _wz*_whiffPow*1.4; }
      if(this.J[_el]){ this.J[_el].tgt.x += fw.x*0.10; }
      this.J.chest.tgt.x += fw.x*0.08;
    }
    if (this.kickWobble) this.kickWobble('body', fw.x, -0.12*_whiffPow, fw.z, 1.4 + _whiffPow*0.4);
    // on heavy whiffs (haymakers/power shots) enter a brief stumble-recovery state
    if (_whiffPow > 0.75 && this.crumple < 0.4){
      this.crumple = clamp(this.crumple + 0.18, 0, 0.6);
      if (this.enterStumble && Math.random() < 0.45) this.enterStumble(fw.x, m.power*0.25);
    }
  }
  // ===== GROUNDED ZONE DELIVERY (2K26 ground game) — the whole BODY changes per zone, not just the
  // arm arc. HEAD = mounted hammer: drop toward a knee over the head, torso pitches down, the shot
  // bombs from above. FEET = leg attack: upright with a forward hinge, chopping down onto the legs.
  // SIDE = rib drop: deep dip + lateral hinge so the shot swings down across the ribs.
  if (m.height==='GROUND' && m._groundZone){
    const _gz = m._groundZone, _dip = Math.sin(Math.min(1,p)*Math.PI);   // deepest at mid-strike
    if (_gz==='HEAD'){
      const _drop = (isKick?0.14:0.34)*_dip;
      this.J.pelvis.tgt.y -= _drop; this.J.spineLow.tgt.y -= _drop*0.92; this.J.spineMid.tgt.y -= _drop*0.84;
      this.J.chest.tgt.y  -= _drop*0.78; this.J.chest.tgt.x += 0.15*_dip;
      this.J.head.tgt.y   -= _drop*0.72; this.J.head.tgt.x  += 0.18*_dip;
      if (!isKick){   // rear leg kneels beside the head, lead foot stays planted wide
        const _rk=isLeft?'knR':'knL', _rf=isLeft?'ftR':'ftL', _rz=isLeft?-0.15:0.15;
        this.J[_rk].set(-0.05, lerp(0.42, 0.16, _dip), _rz);
        this.J[_rf].set(-0.30, 0.05, _rz*1.15);
      }
    } else if (_gz==='FEET'){
      const _hinge = 0.15*_dip;   // upright leg attack — hinge over the legs, slight sit into the chop
      this.J.chest.tgt.x += _hinge; this.J.head.tgt.x += _hinge*1.25;
      this.J.pelvis.tgt.y -= 0.08*_dip; this.J.spineMid.tgt.x += _hinge*0.55;
    } else {          // SIDE — rib drop: dip + lateral hinge across the downed torso
      const _side = isLeft?1:-1;
      this.J.pelvis.tgt.y -= 0.16*_dip; this.J.spineLow.tgt.y -= 0.14*_dip;
      this.J.chest.tgt.y  -= 0.12*_dip; this.J.chest.tgt.x += 0.11*_dip; this.J.chest.tgt.z += _side*0.09*_dip;
      this.J.spineMid.tgt.z += _side*0.055*_dip;
      this.J.head.tgt.y   -= 0.10*_dip; this.J.head.tgt.z += _side*0.11*_dip;
    }
  }
  this.solveArmIK();

  if (p >= 1) this.endAttack();
};

Fighter.prototype.solveFootIKPlanted = function(which, dt){
  // keep the non-kicking foot glued
  const ft = which==='L'?'ftL':'ftR', kn=which==='L'?'knL':'knR';
  const z = which==='L'?0.16:-0.16;
  this.J[ft].set(0.04,0.05,z);
  this.J[kn].set(0.12,0.45,z*0.9);
};

Fighter.prototype.endAttack = function(){
  const m = this.attackData;
  this.airLift = 0;
  if (m && m.follow==='ADVANCE') this.x += this.dir * 0.25;
  else if (m && m.follow==='RETREAT') this.x -= this.dir * 0.3;
  if (this._zoneClamp) this._zoneClamp(); else this.x = clamp(this.x, -ARENA_HALF, ARENA_HALF);
  if (m && m.follow==='CHAIN NEXT') this.comboWindow = 0.45;
  this.state = 'idle';
  this.stateTime = 0;
  this.attackData = null;
  this.attackPhase = 0;
};

Fighter.prototype.poseBlock = function(dt){
  this.breathPhase += dt*1.5;
  const b = Math.sin(this.breathPhase)*0.008;
  // UFC BLOCK: FULL high guard — both fists at temples, elbows TOGETHER at center line,
  // chin tucked into chest, forward lean into the threat. Lomachenko/Canelo shell guard.
  this.J.pelvis.set(-0.06, 0.86+b, 0);
  this.J.chest.set(0.04, 1.26+b, 0);
  this.J.head.set(-0.02, 1.59, 0);    // chin tucked
  this.J.shL.set(0.06,1.36,0.22); this.J.shR.set(0.06,1.36,-0.22);
  // Both hands at EYE level covering the temples — full shell
  // y=1.62 is above shoulder (1.36), so IK places elbows down-and-in = shield wall ✓
  this.J.haL.set(0.18, 1.62, 0.08);  this.J.haR.set(0.18, 1.62, -0.08);
  this.J.hipL.set(0,0.80,0.15); this.J.hipR.set(0,0.80,-0.15);
  this.ftTgtL.set(0.0,0.05,0.18); this.ftTgtR.set(-0.08,0.05,-0.16);
  this.J.ftL.set(0,0.05,0.18); this.J.ftR.set(-0.08,0.05,-0.16);
  this.J.knL.set(0.08,0.44,0.16); this.J.knR.set(0.0,0.44,-0.15);
  this.solveArmIK();
};

// quick light reaction — a flinch, fighter stays composed (small hits)
Fighter.prototype.poseFlinch = function(dt){
  const r = this.hitReaction || {height:'MID',power:20};
  const p = clamp(this.stateTime/0.22, 0, 1);
  const k = Math.sin(p*Math.PI) * clamp(r.power/120, 0.04, 0.14);
  // base guard — chin-level
  this.J.pelvis.set(-k*0.2,0.88,0); this.J.chest.set(0.08,1.28,0);
  this.J.shL.set(0.04,1.36,0.22); this.J.shR.set(0.04,1.36,-0.22);
  this.J.haL.set(0.22,1.50,0.14); this.J.haR.set(0.20,1.50,-0.11);
  this.J.elL.set(0.16,1.13,0.20); this.J.elR.set(0.14,1.10,-0.20);
  this.J.hipL.set(0.02,0.875,0.15); this.J.hipR.set(-0.02,0.865,-0.15);
  if (r.height==='HIGH'){
    const _tr = r.traj||'STRAIGHT';
    if (_tr==='HOOK'||_tr==='SPINNING'){
      // head snaps SIDEWAYS and slightly up — hook goes across the jaw
      const sgn = (r.dir>=0)?1:-1;
      this.J.head.set(-k*0.6, 1.64+k*0.18, sgn*k*1.85);
      this.J.chest.set(0.04, 1.27, sgn*k*0.55);
    } else if (_tr==='UPPERCUT'){
      // head snaps STRAIGHT UP AND BACK — chin lifted off the floor
      this.J.head.set(-k*1.2, 1.64+k*0.72, (this.hurtZ||0)*0.3);
      this.J.chest.set(0.04-k*0.3, 1.28+k*0.12, 0);
    } else if (_tr==='OVERHAND'){
      // head DRIVEN DOWN and forward — overhand drops the chin
      this.J.head.set(k*0.8, 1.64-k*0.55, (this.hurtZ||0)*0.4);
      this.J.chest.set(0.04+k*0.5, 1.28-k*0.22, 0);
    } else {
      // STRAIGHT: head snaps back as before
      this.J.head.set(-k*1.6, 1.64+k*0.3, (this.hurtZ||0));
      this.J.chest.set(0.04, 1.28, (this.hurtZ||0)*0.5);
    }
  }
  else if (r.height==='LOW'){ this.J.pelvis.set(0,0.90-k*0.6,0); this.J.head.set(0.06,1.64,0); }
  else { this.J.chest.set(0.04 - k*0.5,1.27,0); this.J.head.set(-k*0.4,1.62,0); }
  this.solveFootIK(dt,false); this.solveArmIK();
  if (this.stateTime > 0.22){ this.state='idle'; this.stateTime=0; this.hitReaction=null; }
};

// stronger reaction — head snaps / body folds / legs buckle, half-step back
Fighter.prototype.poseHurt = function(dt){
  const r = this.hitReaction || {height:'MID',power:50};
  const t = this.stateTime;
  
  const _stam = this.stamina != null ? this.stamina : 100;
  const _poise = this.poise != null ? this.poise : 100;
  const _vuln = 1 + (1 - (_stam / 100)) * 0.8 + (1 - (_poise / 100)) * 0.6; 
  
  const _baseDur = 0.42 * (1 + (r.power / 200) * _vuln);
  const p = clamp(t / _baseDur, 0, 1);
  
  const recoil = Math.sin(p*Math.PI) * clamp(0.12 + (r.power/300) * _vuln, 0.12, 0.65);
  const zT = (this.hurtZ||0) * _vuln;
  const part = r.part || (r.height==='HIGH'?'head': r.height==='LOW'?'legL':'ribL');

  this.J.hipL.set(-recoil*0.3,0.865,0.15); this.J.hipR.set(-recoil*0.3,0.865,-0.15);
  this.J.shL.set(-recoil*0.4,1.34,0.22);  this.J.shR.set(-recoil*0.4,1.34,-0.22);

  if (r.height==='HIGH'){
    const _tr = r.traj||'STRAIGHT';
    const sgn = (r.dir>=0)?1:-1;
    if (_tr==='HOOK'||_tr==='SPINNING'){
      this.J.pelvis.set(-recoil*0.2, 0.89, sgn*recoil*0.3);
      this.J.chest.set(-recoil*0.4, 1.26, sgn*recoil*0.9 + zT*0.5);
      this.J.head.set(-recoil*0.7, 1.65+recoil*0.2, sgn*recoil*2.4 + zT*1.2);
      this.J.haL.set(0.08, 1.12, 0.28+sgn*recoil*0.2);
      this.J.haR.set(0.10, 1.14, -0.28+sgn*recoil*0.2);
    } else if (_tr==='UPPERCUT'){
      this.J.pelvis.set(-recoil*0.5, 0.88, 0);
      this.J.chest.set(-recoil*0.8, 1.26+recoil*0.15, zT*0.4);
      this.J.head.set(-recoil*1.6, 1.70+recoil*0.65, zT*0.8);
      this.J.haL.set(0.06, 1.08, 0.30); this.J.haR.set(0.08, 1.10, -0.30);
      this.J.elL.set(-0.02, 0.96, 0.26); this.J.elR.set(-0.02, 0.96, -0.26);
    } else if (_tr==='OVERHAND'){
      this.J.pelvis.set(-recoil*0.3, 0.88, 0);
      this.J.chest.set(recoil*0.4, 1.24-recoil*0.28, zT*0.5);
      this.J.head.set(recoil*0.8, 1.58-recoil*0.65, zT*1.2);
      this.J.haL.set(0.12, 1.18, 0.24); this.J.haR.set(0.14, 1.20, -0.24);
      this.J.elL.set(0.02, 1.04, 0.22); this.J.elR.set(0.02, 1.04, -0.22);
    } else {
      this.J.pelvis.set(-recoil*0.5,0.88,0);
      this.J.chest.set(-recoil*0.8,1.26, zT*0.6);
      this.J.head.set(-recoil*2.2,1.66+recoil*0.5, zT*1.8);
      const clutch = smoothstep(clamp(p*2,0,1));
      this.J.haL.set(lerp(0.16, 0.12, clutch), lerp(1.24, 1.56, clutch), 0.14);
      this.J.haR.set(lerp(0.14, 0.10, clutch), lerp(1.26, 1.58, clutch), -0.14);
      this.J.elL.set(-0.02, 1.08, 0.22); this.J.elR.set(-0.02, 1.08, -0.22);
    }
  } else if (r.height==='LOW'){
    this.J.pelvis.set(0.04,0.85-recoil*1.4,0);
    this.J.chest.set(0.14,1.18-recoil*1.0,0);
    this.J.head.set(0.18,1.50-recoil*0.9,0);
    const legSide = (part==='legR') ? -1 : 1;
    const clutch = smoothstep(clamp(p*2,0,1));
    if(legSide>0){ this.J.haL.set(lerp(0.10,0.06,clutch), lerp(1.08,0.60,clutch), lerp(0.24,0.20,clutch)); this.J.haR.set(0.10,1.06,-0.24); }
    else { this.J.haR.set(lerp(0.10,0.06,clutch), lerp(1.08,0.60,clutch), lerp(-0.24,-0.20,clutch)); this.J.haL.set(0.10,1.06,0.24); }
    this.J.elL.set(0,0.92,0.24); this.J.elR.set(0,0.92,-0.24);
  } else {
    this.J.pelvis.set(-recoil*0.4,0.86,0);
    this.J.chest.set(0.08-recoil*0.6,1.19-recoil*0.5, zT*0.5);
    this.J.head.set(0.14-recoil*0.7,1.48-recoil*0.4, zT*0.8);
    const clutch = smoothstep(clamp(p*2.5,0,1));
    const ribSide = (part==='ribR') ? -1 : 1;
    if(ribSide>0){
      this.J.haL.set(lerp(0.08,0.14,clutch), lerp(1.10,1.00,clutch), lerp(0.22,0.12,clutch));
      this.J.elL.set(-0.02,0.96,0.20);
      this.J.haR.set(0.16,1.38,-0.14); this.J.elR.set(0.08,1.14,-0.20);
    } else {
      this.J.haR.set(lerp(0.08,0.14,clutch), lerp(1.10,1.00,clutch), lerp(-0.22,-0.12,clutch));
      this.J.elR.set(-0.02,0.96,-0.20);
      this.J.haL.set(0.16,1.38,0.14); this.J.elL.set(0.08,1.14,0.20);
    }
  }
  this.solveFootIK(dt, false);
  // v121: STANCE BREAK / CATCH-STEP — a real shot breaks your base, it doesn't just snap the head.
  // The feet stagger backward and the hips ride onto the heels, scaled by the shot's power, so the body
  // ABSORBS the hit with its stance (UFC/Neckbreaker weight) instead of recoiling from rooted feet.
  // solveFootIK set the feet fresh this frame, so these += can't accumulate; heavy shots read as a stumble-step.
  const _stag = clamp((r.power||0)/120, 0, 1) * Math.sin(p*Math.PI);
  if (_stag > 0.01){
    const _bk = -0.10 - _stag*0.30;
    if (this.J.ftR) this.J.ftR.tgt.x += _bk;       if (this.J.ftL) this.J.ftL.tgt.x += _bk*0.5;
    if (this.J.knR) this.J.knR.tgt.x += _bk*0.7;   if (this.J.knL) this.J.knL.tgt.x += _bk*0.4;
    if (this.J.pelvis) this.J.pelvis.tgt.x += _bk*0.35;
  }
  this.solveArmIK();
  if (t > _baseDur + 0.02) { this.state='idle'; this.stateTime=0; this.hitReaction=null; }
};;

// STUMBLE — heavy, upright-but-losing-balance. Windmilling arms, catch-steps,
// progressive sag as crumple builds. Recover if left alone; collapse if crumple maxes.
Fighter.prototype.enterStun = function(power){
  this.state = 'stun'; this.stateTime = 0;
  this.flailPhase = rand(0,TAU);
  this.poise = Math.min(this.poise, 28);
  this.stunDur = clamp(0.7 + power/100*0.8, 0.7, 1.6);
  this.vx = clamp(this.vx, -0.8, 0.8);
};

// STUN — dazed, head lolling, guard sagging, woozy sway. Distinct from stumble (balance is ok,
// the LIGHTS are out). Very vulnerable; another clean hit drops them.
Fighter.prototype.poseStun = function(dt){
  this.flailPhase += dt*6;
  const a = this.flailPhase;
  const woozy = Math.sin(a)*0.06, woozy2 = Math.cos(a*0.7)*0.05;
  this.J.pelvis.set(-0.04+woozy*0.4, 0.87, woozy*0.5);
  this.J.chest.set(0.0+woozy*0.6, 1.24, woozy2);
  this.J.head.set(woozy*1.4, 1.58, woozy2*1.8 + Math.sin(a*1.3)*0.05); // head lolls
  if (this.hitReaction && (this.hitReaction.traj==='UPPERCUT'||this.hitReaction.limb==='KNEE')){
    // uppercut/knee stun: head lolls BACKWARD, body arches, knees buckle more
    this.J.head.set(woozy*0.8 - 0.18, 1.56 + Math.abs(woozy)*0.3, woozy2*1.4);
    this.J.pelvis.set(-0.06+woozy*0.3, 0.84, woozy*0.4);
    this.J.knL.set(0.12, 0.38, 0.15); this.J.knR.set(0.08, 0.38, -0.15);
  }
  this.J.shL.set(0,1.30,0.20); this.J.shR.set(0,1.30,-0.20);
  // guard sags low
  this.J.haL.set(0.16,1.05+woozy,0.22); this.J.haR.set(0.16,1.08-woozy,-0.22);
  this.J.elL.set(0.06,0.95,0.22); this.J.elR.set(0.06,0.95,-0.22);
  this.J.hipL.set(0,0.80,0.13); this.J.hipR.set(0,0.80,-0.13);
  // feet shuffle to stay standing
  this.ftTgtL.set(0.02+woozy*0.3,0.05,0.16); this.ftTgtR.set(-0.04-woozy*0.3,0.05,-0.16);
  this.J.ftL.set(this.ftTgtL.x,0.05,0.16); this.J.ftR.set(this.ftTgtR.x,0.05,-0.16);
  this.J.knL.set(0.10,0.42,0.15); this.J.knR.set(0.06,0.42,-0.15);
  this.solveArmIK();
  if (this.stateTime > (this.stunDur||1.0)){
    this.state='idle'; this.stateTime=0; this.hitReaction=null;
    this.poise = Math.max(this.poise, 35);
  }
};

Fighter.prototype.enterStumble = function(dir, power){
  this.state = 'stumble'; this.stateTime = 0;
  this.stumbleDir = dir;
  this.flailPhase = rand(0,TAU);
  this.vx = clamp(this.vx + dir * (0.7 + power/100*1.3), -2.4, 2.4);
  this.crumple = clamp(this.crumple + power/90, 0, 1);
  // v114 AUTONOMOUS CATCH-STEP: procedural back foot plants to catch the reeling weight.
  // The leg fires BEFORE the stumble animation — it's a neural reflex, not a keyframe.
  // Heavy stumble = bigger step; light stumble = smaller step.
  if (this.J){
    const stepAmt = Math.min(0.14, 0.05 + power/100 * 0.10);
    const catchFt = dir > 0 ? 'ftR' : 'ftL';   // foot in reel direction steps back
    const catchKn = dir > 0 ? 'knR' : 'knL';
    if (this.J[catchFt]){
      this.J[catchFt].tgt.x += dir * stepAmt * 0.8;
      this.J[catchFt].tgt.y += 0.035;   // brief lift
    }
    if (this.J[catchKn]) this.J[catchKn].tgt.y -= 0.04 * (power/100);
    // Spine also reacts: upper body pitches AWAY from the fall direction (counterbalance)
    if (this.J.chest)    this.J.chest.tgt.x    -= dir * 0.06 * (power/100);
    if (this.J.spineMid) this.J.spineMid.tgt.x -= dir * 0.04 * (power/100);
    if (this.J.head)     this.J.head.tgt.x     -= dir * 0.08 * (power/100);
  }
};

Fighter.prototype.poseStumble = function(dt){
  this.flailPhase += dt * 13;
  const sag = this.crumple;
  const reel = Math.sin(this.stateTime*8) * (0.05 + sag*0.04) * (1-sag*0.4);
  const lb = this.stumbleDir;
  const back = -0.18 - sag*0.20;
  const a = this.flailPhase;

  // torso trails backward / sags
  this.J.pelvis.set(back*0.4, 0.88 - sag*0.30, reel*0.6);
  this.J.chest.set(back*0.9, 1.26 - sag*0.34, reel*1.2);
  this.J.head.set(back*1.3, 1.60 - sag*0.30, reel*1.8);
  this.J.shL.set(back*0.5, 1.32-sag*0.3, 0.22); this.J.shR.set(back*0.5, 1.32-sag*0.3, -0.22);

  // CLUTCH-TO-INJURY phase: first 0.18s — one hand goes to the hurt spot, then the windmill takes over
  const clutchFade = clamp(1 - this.stateTime/0.18, 0, 1);
  const windmillBlend = 1 - clutchFade;
  const part = this.hitReaction ? (this.hitReaction.part||'ribL') : 'ribL';
  const clutchHandL = (part==='ribL'||part==='armL') ? 1 : 0;

  const windL_x = back + Math.cos(a)*0.28, windL_y = 1.30 + Math.sin(a)*0.30, windL_z = 0.30 + Math.sin(a*0.7)*0.06;
  const windR_x = back + Math.cos(a+Math.PI)*0.28, windR_y = 1.30 + Math.sin(a+Math.PI)*0.30, windR_z = -0.30 - Math.sin(a*0.7)*0.06;
  const clutchL_x = 0.08, clutchL_y = 0.98, clutchL_z = 0.14;   // hand clutches the body
  const clutchR_x = 0.08, clutchR_y = 0.98, clutchR_z = -0.14;

  if(clutchHandL){
    this.J.haL.set(lerp(windL_x,clutchL_x,clutchFade), lerp(windL_y,clutchL_y,clutchFade), lerp(windL_z,clutchL_z,clutchFade));
    this.J.haR.set(windR_x, windR_y, windR_z);
  } else {
    this.J.haL.set(windL_x, windL_y, windL_z);
    this.J.haR.set(lerp(windR_x,clutchR_x,clutchFade), lerp(windR_y,clutchR_y,clutchFade), lerp(windR_z,clutchR_z,clutchFade));
  }
  this.J.elL.set(back*0.5, 1.08, 0.26); this.J.elR.set(back*0.5, 1.08, -0.26);
  this.J.hipL.set(0, 0.80-sag*0.28, 0.13); this.J.hipR.set(0, 0.80-sag*0.28, -0.13);

  // catch-steps — discrete plant-and-HOLD, not a continuous metronome.
  const stepBias = -0.10 - sag*0.10;
  // BUG (long-reported): the old code recomputed sin(stateTime*7) every frame
  // and snap-toggled both feet between two fixed positions on its sign — for
  // the entire stumble duration the feet kept flip-flopping every ~0.45s,
  // which read as the body bobbling in place ("wobble back and forth with
  // feet at the OK point") rather than actually stumbling. Real stagger
  // recovery (Euphoria, UFC, RDR2) takes one or two catch-steps to find a new
  // base of support, then HOLDS that plant while the torso settles — it does
  // not keep re-stepping in place. Fixed: a small state machine below takes
  // exactly one catch-step on stumble entry (toward the fall direction), a
  // possible second one ~0.4s later only if still unsteady, and otherwise
  // holds the planted foot position for the rest of the stumble.
  if (this._stumbleCatchT === undefined || this.stateTime < 0.02){
    this._stumbleCatchT = 0;
    this._stumbleCatchStep = 0;
    this._stumbleCatchSide = (lb >= 0) ? 1 : -1;   // first catch steps toward the fall direction
    this._stumbleCatchBlend = 1;                    // start "settled" so frame 1 doesn't pop
    this._stumbleCatchStart = { L:{x:this.ftTgtL.x,y:this.ftTgtL.y,z:this.ftTgtL.z}, R:{x:this.ftTgtR.x,y:this.ftTgtR.y,z:this.ftTgtR.z} };
  }
  this._stumbleCatchT += dt;
  const wantStep1 = this._stumbleCatchStep === 0 && this._stumbleCatchT > 0.06;
  const wantStep2 = this._stumbleCatchStep === 1 && this._stumbleCatchT > 0.40 && (sag > 0.25 || this.poise < 55);
  if (wantStep1 || wantStep2){
    this._stumbleCatchStep++;
    if (wantStep2) this._stumbleCatchSide *= -1;   // second catch alternates feet; first already set above
    this._stumbleCatchStart = { L:{x:this.ftTgtL.x,y:this.ftTgtL.y,z:this.ftTgtL.z}, R:{x:this.ftTgtR.x,y:this.ftTgtR.y,z:this.ftTgtR.z} };
    this._stumbleCatchBlend = 0;
  }
  const leadIsL = this._stumbleCatchSide > 0;
  const leadX = stepBias + 0.16, braceX = stepBias - 0.04;
  const targetL = leadIsL ? {x:leadX, y:0.05, z:0.20} : {x:braceX, y:0.05, z:0.14};
  const targetR = leadIsL ? {x:braceX, y:0.05, z:-0.14} : {x:leadX, y:0.05, z:-0.20};
  this._stumbleCatchBlend = clamp((this._stumbleCatchBlend||0) + dt/0.12, 0, 1);   // 0.12s smooth plant, then holds
  const _cse = smoothstep(this._stumbleCatchBlend);
  this.ftTgtL.set(lerp(this._stumbleCatchStart.L.x,targetL.x,_cse), lerp(this._stumbleCatchStart.L.y,targetL.y,_cse), lerp(this._stumbleCatchStart.L.z,targetL.z,_cse));
  this.ftTgtR.set(lerp(this._stumbleCatchStart.R.x,targetR.x,_cse), lerp(this._stumbleCatchStart.R.y,targetR.y,_cse), lerp(this._stumbleCatchStart.R.z,targetR.z,_cse));
  this.J.ftL.set(this.ftTgtL.x,this.ftTgtL.y,this.ftTgtL.z);
  this.J.ftR.set(this.ftTgtR.x,this.ftTgtR.y,this.ftTgtR.z);
  this.J.knL.set(this.ftTgtL.x*0.5+0.06, 0.42-sag*0.18, 0.15);
  this.J.knR.set(this.ftTgtR.x*0.5+0.06, 0.42-sag*0.18, -0.15);
  this.solveArmIK();

  if (this.crumple >= 1 || this.hp <= 0){ this.crumpleToRagdoll(this.stumbleDir); return; }
  this.poise = clamp(this.poise + dt*8, 0, 100);
  this.crumple = Math.max(0, this.crumple - dt*0.35);
  if (this.stateTime > 0.55 && this.crumple < 0.35 && this.poise > 32){
    this.state='idle'; this.stateTime=0; this.hitReaction=null;
    this.stepPhaseL=1; this.stepPhaseR=1;
  } else if (this.stateTime > 1.8){
    this.crumpleToRagdoll(this.stumbleDir);
  }
};

// ---- MESH RENDER from joint springs ----
// ===== RING ROPES — spring sim so they bow & shake from fighters pressing or being thrown into them =====
// ===== ROPE COUPLING (P4 environmental euphoria): bodies catch, lean, and REBOUND off the ropes =====
window.ROPE_CATCH = window.ROPE_CATCH!=null ? window.ROPE_CATCH : 14;    // spring stiffness pushing a body back into the ring
window.ROPE_REB   = window.ROPE_REB!=null   ? window.ROPE_REB   : 0.55;  // energy kept on an Irish-whip rebound
/* ============================================================================
   AI VISION — structured live-state inspection, baked into the game itself.
   Any AI (Claude, Gemini, Opus, etc.) working on this file can call
   window.AI_VISION.dump() to get a JSON snapshot of exactly what the engine
   sees RIGHT NOW: every joint position for every fighter, current pose/state,
   getup stage, body proportions, active errors, and ragdoll/physics status.
   No screenshot needed — the game reports its own internals as data.

   window.AI_VISION.dump()        -> JSON snapshot (also returned, not just logged)
   window.AI_VISION.skeleton(on)  -> toggle 3D wireframe skeleton overlay
   window.AI_VISION.label(on)     -> toggle floating joint-name labels
   window.AI_VISION.watch(j)      -> console.table-style per-frame log of one joint
   ============================================================================ */
window.AI_VISION = (function(){
  let skeletonOn=false, labelsOn=false, watchJoint=null;
  let skelGroup=null, labelEl=null;

  function fighterState(f, idx){
    if(!f) return null;
    const joints={};
    for(const j of JOINTS){ const s=f.J&&f.J[j]; joints[j]= s? [+s.pos.x.toFixed(3), +s.pos.y.toFixed(3), +s.pos.z.toFixed(3)] : null; }
    let metrics=null; try{ metrics=f.measureBody?f.measureBody():f.metrics; }catch(e){}
    return {
      idx, name:f.name||('P'+(idx+1)),
      state:f.state, stateTime:+ (f.stateTime||0).toFixed(3),
      getupStage:f.getupStage, getupFrame:GETUP_FRAMES[f.getupStage]||'(out of range '+f.getupStage+')',
      ragdoll:!!f.ragdoll, hp:f.hp, stamina:f.stamina, poise:f.poise,
      pos:[+ (f.x||0).toFixed(3), +(f.z||0).toFixed(3)],
      joints, metrics
    };
  }

  function dump(){
    const snap = {
      t: +(performance.now()/1000).toFixed(2),
      gameState, currentRound,
      fighters: (typeof fighters!=='undefined'?fighters:[]).map(fighterState),
      errors: (window.__ERRLOG||[]).slice(-10),
      tune: { timeScale:TUNE.timeScale, pace:(window.SIM_PACE!=null?window.SIM_PACE:1.8) }
    };
    console.log('[AI_VISION]', JSON.stringify(snap, null, 2));
    // also mirror to a DOM node so it can be read via outerHTML/devtools without console access
    let el=document.getElementById('aiVisionDump');
    if(!el){ el=document.createElement('pre'); el.id='aiVisionDump';
      el.style.cssText='position:fixed;left:0;top:0;width:1px;height:1px;overflow:hidden;opacity:0;pointer-events:none;';
      document.body.appendChild(el); }
    el.textContent = JSON.stringify(snap);
    return snap;
  }

  // ---- 3D skeleton overlay: draws a line between every JOINT pair that has a
  // defined parent (using REST as the bone-chain reference), plus a sphere at
  // each joint. Colors flag anomalies: red = joint missing/NaN, green = normal,
  // yellow = the joint currently being watch()ed.
  const BONES = [
    ['pelvis','spineLow'],['spineLow','spineMid'],['spineMid','chest'],['chest','head'],
    ['chest','clavL'],['clavL','scapL'],['scapL','shL'],['shL','elL'],['elL','faTwL'],['faTwL','wrL'],['wrL','haL'],
    ['chest','clavR'],['clavR','scapR'],['scapR','shR'],['shR','elR'],['elR','faTwR'],['faTwR','wrR'],['wrR','haR'],
    ['pelvis','hipL'],['hipL','knL'],['knL','ankL'],['ankL','ftL'],
    ['pelvis','hipR'],['hipR','knR'],['knR','ankR'],['ankR','ftR']
  ];
  function buildSkeleton(){
    if(skelGroup) return skelGroup;
    skelGroup = new THREE.Group(); skelGroup.name='AI_VISION_SKELETON';
    scene.add(skelGroup);
    return skelGroup;
  }
  function refreshSkeleton(){
    if(!skeletonOn || !skelGroup) return;
    while(skelGroup.children.length) skelGroup.remove(skelGroup.children[0]);
    const flist = (typeof fighters!=='undefined'?fighters:[]);
    flist.forEach((f,idx)=>{
      if(!f||!f.J) return;
      const base = f.model ? f.model.position : {x:f.x||0,y:0,z:f.z||0};
      const fx = (f.model?f.model.position.x:(f.x||0));
      const fz = (f.model?f.model.position.z:(f.z||0));
      const col = idx===0 ? 0x7CFC00 : 0x66ccff;
      // bones
      BONES.forEach(([a,b])=>{
        const A=f.J[a], B=f.J[b]; if(!A||!B) return;
        const bad = !isFinite(A.pos.x)||!isFinite(A.pos.y)||!isFinite(A.pos.z)||!isFinite(B.pos.x)||!isFinite(B.pos.y)||!isFinite(B.pos.z);
        const geom=new THREE.BufferGeometry().setFromPoints([
          new THREE.Vector3(fx+A.pos.x, A.pos.y, fz+A.pos.z),
          new THREE.Vector3(fx+B.pos.x, B.pos.y, fz+B.pos.z)
        ]);
        const mat=new THREE.LineBasicMaterial({color: bad?0xff2222:col});
        skelGroup.add(new THREE.Line(geom, mat));
      });
      // joints
      JOINTS.forEach(j=>{
        const J=f.J[j]; if(!J) return;
        const bad = !isFinite(J.pos.x)||!isFinite(J.pos.y)||!isFinite(J.pos.z);
        const isWatched = (watchJoint===j);
        const geom=new THREE.SphereGeometry(isWatched?0.025:0.012,6,6);
        const mat=new THREE.MeshBasicMaterial({color: bad?0xff2222:(isWatched?0xffee00:col)});
        const sph=new THREE.Mesh(geom,mat);
        sph.position.set(fx+(bad?0:J.pos.x), bad?1.8:J.pos.y, fz+(bad?0:J.pos.z));
        skelGroup.add(sph);
      });
    });
  }

  function ensureLabelLayer(){
    if(labelEl) return labelEl;
    labelEl=document.createElement('div');
    labelEl.id='aiVisionLabels';
    labelEl.style.cssText='position:fixed;left:6px;top:6px;max-width:46vw;max-height:70vh;overflow:auto;'+
      'background:#0a0e08e6;color:#9bdc8b;font:9px var(--f-ui);padding:6px;border:1px solid #7CFC00;'+
      'border-radius:4px;z-index:99996;white-space:pre;pointer-events:none;';
    document.body.appendChild(labelEl);
    return labelEl;
  }
  function refreshLabels(){
    if(!labelsOn) return;
    const el=ensureLabelLayer();
    const flist=(typeof fighters!=='undefined'?fighters:[]);
    let out='AI_VISION  t='+(performance.now()/1000).toFixed(1)+'  state='+gameState+'\n';
    flist.forEach((f,idx)=>{
      if(!f) return;
      out+='\n['+(f.name||'P'+(idx+1))+'] state='+f.state+' getup='+f.getupStage+'('+(GETUP_FRAMES[f.getupStage]||'?')+') rag='+(!!f.ragdoll)+' hp='+(f.hp|0)+'\n';
      if(watchJoint && f.J && f.J[watchJoint]){
        const s=f.J[watchJoint].pos;
        out+='  WATCH '+watchJoint+': x='+s.x.toFixed(3)+' y='+s.y.toFixed(3)+' z='+s.z.toFixed(3)+'\n';
      }
      // flag any NaN/undefined joints right in the overlay
      const bad=[]; for(const j of JOINTS){ const s=f.J&&f.J[j]&&f.J[j].pos; if(!s||!isFinite(s.x)||!isFinite(s.y)||!isFinite(s.z)) bad.push(j); }
      if(bad.length) out+='  \u26a0 BAD JOINTS: '+bad.join(', ')+'\n';
    });
    if(window.__ERRLOG && window.__ERRLOG.length) out+='\nLAST ERRORS:\n'+window.__ERRLOG.slice(-5).join('\n');
    el.textContent=out;
  }

  // called every frame from loop() — cheap no-ops if both overlays are off
  function tick(){
    if(skeletonOn) refreshSkeleton();
    if(labelsOn) refreshLabels();
  }

  return {
    dump,
    skeleton(on){ skeletonOn = (on!==undefined)?!!on:!skeletonOn; if(skeletonOn) buildSkeleton(); else if(skelGroup){ scene.remove(skelGroup); skelGroup=null; } return skeletonOn; },
    label(on){ labelsOn=(on!==undefined)?!!on:!labelsOn; if(!labelsOn && labelEl){ labelEl.remove(); labelEl=null; } return labelsOn; },
    watch(j){ watchJoint=j||null; return watchJoint; },
    tick,
    JOINTS, BONES, get GETUP_FRAMES(){ return GETUP_FRAMES; }   /* v13 FIX: defer ref — const GETUP_FRAMES (line ~3247) is in TDZ at load; reading it here threw and aborted the block, leaving applyShape/applyMesh undefined => pucks */
  };
})();
window.coupleRopes = function(f, dt){ try{
  if (!f || f.perchCorner || (f.airT||0)>0) return;
  if (f.zone && f.zone!=='RING') return;          // ropes only catch bodies that are IN the ring
  const RX=window.__ringRX, RZ=window.__ringRZ; if (RX==null) return;
  // ===== BRICK 4: CORNER POST SMASH — ragdoll bodies collide with the turnbuckle posts (manifesto: fully physical environment) =====
  if (f.ragdoll && f.V){ const PR=0.085;
    for (const sx of [-1,1]) for (const sz of [-1,1]){ const px=sx*RX, pz=sz*RZ;
      for (const k in f.V){ const v=f.V[k].pos; const dx=v.x-px, dz=v.z-pz; const d2=dx*dx+dz*dz;
        if (d2 < PR*PR && d2>1e-6){ const d=Math.sqrt(d2), nx=dx/d, nz=dz/d, pen=PR-d;
          v.x+=nx*pen; v.z+=nz*pen;
          const vp=f.V[k].prev; if(vp){ const vx=v.x-vp.x, vz=v.z-vp.z, vn=vx*nx+vz*nz;
            if (vn<0){ vp.x+=nx*vn*1.5; vp.z+=nz*vn*1.5;
              if (vn<-0.045){ camShake=Math.max(camShake,0.25); if(k==='head'&&f.hp!=null) f.hp=Math.max(1,f.hp-2); } } } } } } }
  // v123 WIDE ROPE RADIUS: was inset=0.10 (a fighter could get within 10cm of the rope line before
  // any pushback at all — reads as "no rope presence until you hit an invisible wall"). Now a real
  // graduated buffer: soft pushback STARTS at 0.42 from the rope line and ramps in smoothly as you
  // get closer, full elastic resistance only at the rope itself. This is the "wide radius of sensed
  // pushback" feel — the ropes have actual presence and width, not a thin trigger threshold.
  // HAMMER-THROW IRISH WHIP (WWE-2K26): holding the whip/RUN input puts extra body momentum into the
  // whip — the harder you're sprinting when you hit the ropes, the harder you're shot back out. reb
  // scales up to HAMMER_THROW_MULT with held runCharge. Also honored when an opponent was whipped with
  // held input (f._hammerWhip set at the whip). Toggle window.HAMMER_THROW.
  const inset=0.42, k=window.ROPE_CATCH;
  const _hmMul=(window.HAMMER_THROW!==false) ? (1 + ((window.HAMMER_THROW_MULT||1.7)-1) * Math.max((f.runCharge||0), (f._hammerWhip?1:0))) : 1;
  const reb=window.ROPE_REB * _hmMul;
  let ox=0, oz=0;
  if (f.x >  RX-inset) ox = f.x-(RX-inset); else if (f.x < -(RX-inset)) ox = f.x+(RX-inset);
  if (f.z >  RZ-inset) oz = f.z-(RZ-inset); else if (f.z < -(RZ-inset)) oz = f.z+(RZ-inset);
  if (!ox && !oz){ f._ropeLean=0; return; }
  const over=Math.hypot(ox,oz); f._ropeLean=over;
  // Graduated push: soft/light in the outer part of the buffer, ramps up to full strength near the rope —
  // this is what makes it FEEL like a wide elastic radius instead of a hard wall at a fixed distance.
  const _depthFrac = Math.min(1, over / inset);            // 0 at the edge of the buffer, 1 at the rope line
  const _rampedK = k * (0.25 + 0.75 * _depthFrac * _depthFrac);   // quadratic ramp: gentle far out, firm at the rope
  const push=Math.min(over,0.5)*_rampedK*dt;
  if (ox){ f.x -= Math.sign(ox)*push;
    if ((f.vx||0)*Math.sign(ox) > 0.8){ f.vx = -f.vx*reb; f.reboundT = 0.28; } }     // launched into the ropes -> shot back out (Irish whip)
  if (oz){ f.z -= Math.sign(oz)*push;
    if ((f.vz||0)*Math.sign(oz) > 0.8){ f.vz = -f.vz*reb; f.reboundT = 0.28; } }
  if (f.ragdoll && f.V){                                                              // downed body RESTS against the ropes instead of sliding out
    for (const j of ['pelvis','chest','head']){ const n=f.V[j]; if(!n) continue;
      if (Math.abs(n.pos.x)>RX-inset){ const s=Math.sign(n.pos.x); n.pos.x=s*(RX-inset); n.old.x=n.pos.x+(n.pos.x-n.old.x)*0.4; }
      if (Math.abs(n.pos.z)>RZ-inset){ const s=Math.sign(n.pos.z); n.pos.z=s*(RZ-inset); n.old.z=n.pos.z+(n.pos.z-n.old.z)*0.4; } } }
  if (window.ropeHit) window.ropeHit(f.x, f.z, Math.min(2.4, 0.5 + over*3 + Math.abs(f.vx||0)*0.4 + Math.abs(f.vz||0)*0.4));   // ropes visually WHIP under the load
}catch(e){} };
window.__ringRopes = window.__ringRopes || [];
window.updateRopes = function(dt){
  const RR=window.__ringRopes; if(!RR||!RR.length) return;
  dt=Math.min(dt||0.016, 0.033); const K=190, D=11;
  const fs=(typeof fighters!=='undefined')?fighters:[];
  for(let i=0;i<RR.length;i++){ const r=RR[i];
    for(let j=0;j<fs.length;j++){ const f=fs[j]; if(!f) continue; const fx=f.x||0, fz=f.z||0;
      if(r.run==='x'){ if(Math.abs(fx)<r.ext+0.25 && Math.abs(fz-r.rz)<0.5){ const press=Math.abs(fz)-(Math.abs(r.rz)-0.10); if(press>0) r.v += Math.sign(r.rz||1)*press*26*dt; } }
      else          { if(Math.abs(fz)<r.ext+0.25 && Math.abs(fx-r.rx)<0.5){ const press=Math.abs(fx)-(Math.abs(r.rx)-0.10); if(press>0) r.v += Math.sign(r.rx||1)*press*26*dt; } }
    }
    const _cap=(window.ROPE_MAX_DISP!=null?window.ROPE_MAX_DISP:0.34);   // v69: tighter cap — rope holds its rest line, doesn't swing out from under a springboard
    r.v += (-K*r.d - D*r.v)*dt; r.d += r.v*dt; if(Math.abs(r.d)>_cap) { r.d=_cap*Math.sign(r.d); r.v*=0.4; }
    if(r.ax==='z') r.m.position.set(r.rx, r.ry-Math.abs(r.d)*0.22, r.rz+r.d);
    else           r.m.position.set(r.rx+r.d, r.ry-Math.abs(r.d)*0.22, r.rz);
  }
};
window.ropeHit = function(x,z,power){ const RR=window.__ringRopes; if(!RR) return; power=power||1;
  for(let i=0;i<RR.length;i++){ const r=RR[i];
    if(r.run==='x'){ if(Math.abs(x)<r.ext+0.3 && Math.abs(z-r.rz)<0.7) r.v += Math.sign(r.rz||1)*power*0.7; }
    else           { if(Math.abs(z)<r.ext+0.3 && Math.abs(x-r.rx)<0.7) r.v += Math.sign(r.rx||1)*power*0.7; } }
};

// procedural SKIN texture (cached, shared) — mottle + pore noise on a neutral base so per-fighter skin color still tints it.
// Turns the flat 'plastic' read into flesh without any GLB/image asset. Editable: applyFighterSpec still sets material.color.
window.__bannonSkinTex = function(){
  if(window.__skinTex!==undefined) return window.__skinTex;
  try{
    // 512x512 — higher res for close-up model reads
    const c=document.createElement('canvas'); c.width=c.height=512; const x=c.getContext('2d');

    // 1. BASE — neutral warm mid-tone (skin color tints this multiplicatively in Three.js)
    x.fillStyle='#c4b8a8'; x.fillRect(0,0,512,512);

    // 2. SUBSURFACE SCATTER APPROXIMATION — warm red/orange bleed in thinner areas
    // (ears, nose bridge, knuckles, pecs) — fake SSS like WWE 2K uses in its skin shader
    const sssGrad = x.createRadialGradient(256,256,20,256,256,300);
    sssGrad.addColorStop(0,'rgba(200,90,50,0.07)');
    sssGrad.addColorStop(0.5,'rgba(180,60,30,0.04)');
    sssGrad.addColorStop(1,'rgba(140,40,10,0.0)');
    x.fillStyle=sssGrad; x.fillRect(0,0,512,512);

    // 3. MUSCLE DEFINITION — baked lightmap blobs simulating pec/lat/delt highlights
    // (these read as muscle shading from the key light in-engine)
    const muscleHighlights=[
      {cx:170,cy:200,rx:80,ry:55,a:0.055},  // left pec
      {cx:340,cy:200,rx:80,ry:55,a:0.055},  // right pec
      {cx:256,cy:145,rx:55,ry:35,a:0.04},   // upper chest/clavicle
      {cx:120,cy:220,rx:40,ry:60,a:0.045},  // left delt
      {cx:392,cy:220,rx:40,ry:60,a:0.045},  // right delt
      {cx:256,cy:300,rx:35,ry:50,a:0.03},   // ab column highlight
    ];
    muscleHighlights.forEach(({cx,cy,rx,ry,a})=>{
      const g=x.createRadialGradient(cx,cy,0,cx,cy,Math.max(rx,ry));
      g.addColorStop(0,'rgba(255,240,220,'+a+')');
      g.addColorStop(1,'rgba(255,240,220,0)');
      x.save(); x.scale(rx/Math.max(rx,ry), ry/Math.max(rx,ry));
      x.fillStyle=g; x.beginPath(); x.arc(cx*(Math.max(rx,ry)/rx),cy*(Math.max(rx,ry)/ry),Math.max(rx,ry),0,7); x.fill();
      x.restore();
    });

    // 4. PORE / SKIN GRAIN — two passes: coarse pores + fine micro-texture
    for(let i=0;i<2400;i++){
      const r=2+Math.random()*18, gx2=Math.random()*512, gy2=Math.random()*512;
      const v=Math.round(185+(Math.random()*2-1)*22);
      const g=x.createRadialGradient(gx2,gy2,0,gx2,gy2,r);
      g.addColorStop(0,'rgba('+v+','+Math.round(v*0.85)+','+Math.round(v*0.72)+',0.38)');
      g.addColorStop(1,'rgba('+v+','+Math.round(v*0.85)+','+Math.round(v*0.72)+',0)');
      x.fillStyle=g; x.beginPath(); x.arc(gx2,gy2,r,0,7); x.fill();
    }
    const id=x.getImageData(0,0,512,512), d=id.data;
    for(let i=0;i<d.length;i+=4){
      const n=(Math.random()*2-1)*7; d[i]+=n; d[i+1]+=n*0.8; d[i+2]+=n*0.6;
    }
    x.putImageData(id,0,0);

    // 4b. SUB-DERMAL VEINS — faint bluish branching lines (forearms/temples/hands read vascular up
    // close — a modern-skin tell UFC/2K lean on). Very low alpha so per-fighter skin colour dominates.
    x.strokeStyle='rgba(96,112,140,0.05)'; x.lineWidth=1.1; x.lineCap='round';
    for(let v=0; v<16; v++){
      let vx=Math.random()*512, vy=Math.random()*512, ang=Math.random()*6.283;
      x.beginPath(); x.moveTo(vx,vy);
      const seg=4+((Math.random()*4)|0);
      for(let s=0;s<seg;s++){ ang+=(Math.random()*2-1)*0.7; vx+=Math.cos(ang)*(8+Math.random()*16); vy+=Math.sin(ang)*(8+Math.random()*16); x.lineTo(vx,vy);
        if(Math.random()<0.4){ x.stroke(); x.beginPath(); x.moveTo(vx,vy); } }   // occasional branch break
      x.stroke();
    }

    // 5. SWEAT LAYER — scattered specular blobs simulating perspiration on skin surface
    x.globalCompositeOperation='screen';
    for(let i=0;i<80;i++){
      const sx=Math.random()*512, sy=Math.random()*512;
      const sr=1.5+Math.random()*4;
      const sg=x.createRadialGradient(sx,sy,0,sx,sy,sr);
      sg.addColorStop(0,'rgba(255,255,255,0.18)');
      sg.addColorStop(0.5,'rgba(200,220,255,0.08)');
      sg.addColorStop(1,'rgba(200,220,255,0)');
      x.fillStyle=sg; x.beginPath(); x.arc(sx,sy,sr,0,7); x.fill();
    }
    x.globalCompositeOperation='source-over';

    const t=new THREE.Texture(c);
    t.needsUpdate=true;
    t.wrapS=t.wrapT=THREE.RepeatWrapping;
    t.repeat.set(2,2);
    t.anisotropy=4;
    window.__skinTex=t; return t;
  }catch(e){ window.__skinTex=null; return null; }
};

// procedural SKIN NORMAL MAP (cached, shared) — pore dimples + fine grain baked into a tangent-space
// normal map so the smooth body surface catches the key/rim/IBL lights as real skin micro-relief
// instead of a flat sheen. No image asset: a height field is built from pore/grain noise, then
// converted to normals via a Sobel gradient. This is the single biggest "plastic -> flesh" upgrade
// once the body finally has UVs to sample it with.
window.__bannonSkinNormal = function(){
  if(window.__skinNrm!==undefined) return window.__skinNrm;
  try{
    const S=256, c=document.createElement('canvas'); c.width=c.height=S; const x=c.getContext('2d');
    // HEIGHT FIELD — mid-grey base, pore dimples (darker = lower), fine grain
    x.fillStyle='#808080'; x.fillRect(0,0,S,S);
    for(let i=0;i<3000;i++){ const r=1+Math.random()*4, px=Math.random()*S, py=Math.random()*S, d=Math.round(60+Math.random()*40);
      const g=x.createRadialGradient(px,py,0,px,py,r); g.addColorStop(0,'rgba('+d+','+d+','+d+',0.55)'); g.addColorStop(1,'rgba(128,128,128,0)');
      x.fillStyle=g; x.beginPath(); x.arc(px,py,r,0,7); x.fill(); }
    { const hid=x.getImageData(0,0,S,S), hd=hid.data; for(let i=0;i<hd.length;i+=4){ const n=(Math.random()*2-1)*11; hd[i]+=n; hd[i+1]+=n; hd[i+2]+=n; } x.putImageData(hid,0,0); }
    // HEIGHT -> NORMAL via Sobel (wrap at edges so the tiling stays seamless)
    const src=x.getImageData(0,0,S,S).data, out=x.createImageData(S,S), od=out.data;
    const Hh=(ix,iy)=>{ ix=(ix+S)%S; iy=(iy+S)%S; return src[(iy*S+ix)*4]/255; };
    const strength=2.4;
    for(let iy=0;iy<S;iy++) for(let ix=0;ix<S;ix++){
      const dx=(Hh(ix-1,iy)-Hh(ix+1,iy))*strength, dy=(Hh(ix,iy-1)-Hh(ix,iy+1))*strength;
      let nx=dx, ny=dy, nz=1; const il=1/Math.hypot(nx,ny,nz); nx*=il; ny*=il; nz*=il;
      const o=(iy*S+ix)*4; od[o]=Math.round((nx*0.5+0.5)*255); od[o+1]=Math.round((ny*0.5+0.5)*255); od[o+2]=Math.round((nz*0.5+0.5)*255); od[o+3]=255;
    }
    x.putImageData(out,0,0);
    const t=new THREE.Texture(c); t.needsUpdate=true; t.wrapS=t.wrapT=THREE.RepeatWrapping; t.repeat.set(3,4); t.anisotropy=4;
    window.__skinNrm=t; return t;
  }catch(e){ window.__skinNrm=null; return null; }
};

// MAIME FACE PAINT (canon: assets/reference/maime_photos, corrected out of the red stage light) —
// hand-painted white base, black jagged "M" on the forehead, blacked-out eye sockets with tear/drip
// streaks down the cheeks, black lips with downturned corners. Drawn rough on purpose: the photos are
// smeared grease paint, not vinyl. Mapped to the head sphere's UVs (face centre at u=0.5).
window.__maimePaintTex = function(){
  if(window.__maimeTex!==undefined) return window.__maimeTex;
  try{
    const W=512,H=256,c=document.createElement('canvas'); c.width=W; c.height=H; const x=c.getContext('2d');
    // white base with patchy coverage (grease-paint streaks) over a skin-ish under tone
    x.fillStyle='#caa27e'; x.fillRect(0,0,W,H);
    x.fillStyle='#e6e1d6'; x.fillRect(W*0.28,0,W*0.44,H);                       // painted zone = front of the head
    for(let i=0;i<260;i++){ const px=W*0.28+Math.random()*W*0.44, py=Math.random()*H, r=3+Math.random()*10;
      x.fillStyle='rgba(255,252,245,'+(0.10+Math.random()*0.22)+')'; x.beginPath(); x.arc(px,py,r,0,7); x.fill(); }
    x.strokeStyle='rgba(120,100,84,0.20)';
    for(let i=0;i<24;i++){ x.beginPath(); const sx=W*0.30+Math.random()*W*0.40, sy=Math.random()*H; x.moveTo(sx,sy); x.lineTo(sx+(Math.random()*30-15), sy+30+Math.random()*40); x.stroke(); }
    const ink=(a)=>{ x.fillStyle='rgba(16,12,12,'+a+')'; x.strokeStyle='rgba(16,12,12,'+a+')'; };
    // sphere v: 1=crown. forehead band ~v0.24-0.34 of canvas from top; eyes ~0.40; lips ~0.62 (canvas y = (1-v)*H)
    // jagged "M" on the forehead
    ink(0.92); x.lineWidth=7; x.lineJoin='miter'; x.beginPath();
    x.moveTo(W*0.455,H*0.30); x.lineTo(W*0.475,H*0.22); x.lineTo(W*0.50,H*0.30); x.lineTo(W*0.525,H*0.22); x.lineTo(W*0.545,H*0.30); x.stroke();
    // brows: heavy asymmetric slashes
    x.lineWidth=11; x.beginPath(); x.moveTo(W*0.40,H*0.40); x.lineTo(W*0.475,H*0.365); x.stroke();
    x.beginPath(); x.moveTo(W*0.525,H*0.36); x.lineTo(W*0.60,H*0.40); x.stroke();
    // eye sockets: rough black patches
    const socket=(cx)=>{ x.beginPath(); x.ellipse(cx,H*0.455,W*0.043,H*0.058,0,0,7); x.fill();
      for(let i=0;i<5;i++){ x.beginPath(); x.ellipse(cx+(Math.random()*14-7),H*0.455+(Math.random()*8-4),W*0.03,H*0.04,Math.random(),0,7); x.fill(); } };
    ink(0.95); socket(W*0.44); socket(W*0.56);
    // tear/drip streaks down the cheeks (2-3 per eye, wobbling, thinning)
    const drip=(sx,len,w0)=>{ let px=sx, py=H*0.50; x.lineCap='round';
      for(let s=0;s<6;s++){ const ny=py+len/6, nx=px+(Math.random()*8-4); x.lineWidth=Math.max(1.5,w0*(1-s/6)); x.beginPath(); x.moveTo(px,py); x.lineTo(nx,ny); x.stroke(); px=nx; py=ny; } };
    ink(0.9); drip(W*0.425,H*0.30,6); drip(W*0.455,H*0.22,4); drip(W*0.555,H*0.34,6); drip(W*0.585,H*0.20,4);
    // lips: wide black smear, corners dragged DOWN, chin shadow
    ink(0.95); x.beginPath(); x.ellipse(W*0.50,H*0.635,W*0.052,H*0.030,0,0,7); x.fill();
    x.lineWidth=8; x.beginPath(); x.moveTo(W*0.448,H*0.635); x.lineTo(W*0.425,H*0.695); x.stroke();
    x.beginPath(); x.moveTo(W*0.552,H*0.635); x.lineTo(W*0.575,H*0.695); x.stroke();
    ink(0.35); x.beginPath(); x.ellipse(W*0.50,H*0.71,W*0.03,H*0.02,0,0,7); x.fill();
    const t=new THREE.CanvasTexture(c); window.__maimeTex=t; return t;
  }catch(e){ window.__maimeTex=null; return null; }
};

// ============================ CONTINUOUS BODY — one procedural skin surface deformed by the rig (no GLB) ============================
// Vertices are recomputed every frame straight from the corrected joints (fighter._rj) — no skeleton binding, so it renders
// predictably. Tapered tubes (V-torso, limbs, neck->head) form one smooth flesh-shaded mesh that bends with the fighter and
// morphs with the creator. Opt-in (window.SMOOTH_BODY) so it never risks the working segmented body. Face features overlay on top.
if (window.SMOOTH_BODY===undefined) {
  let _savedSkinPref = null;
  try{ _savedSkinPref = localStorage.getItem('ifc_smoothBody'); }catch(e){}
  window.SMOOTH_BODY = (_savedSkinPref===null) ? true : (_savedSkinPref==='1');   // continuous anatomical skin is the default (toggle with the SKIN button); remembers your choice after that
}
window.BBODY = (function(){
  const N=(window.BBODY_N!=null?window.BBODY_N:28);   // v155: 20->28 radial — rounder cross-sections (crowd instanced, budget freed). Live-tunable window.BBODY_N.
  // rings: [centerSpec, rSide] = circular, or [centerSpec, rSide, rDepth] = ELLIPTICAL (rSide = side-to-side girth, rDepth = front-to-back).
  // Athletic build from the walking-sim ratios: broad chest, flatter depth, narrow waist (real V-taper), arms with bicep/forearm mass.
  const TUBES=[
    // TORSO: pelvis -> NARROW WAIST -> broad chest -> traps to the neck (elliptical = ribcage, not a cylinder)
    // cap = close the far (last-ring) end; capStart = close the near (ring-0) end. EVERY tube is now
    // closed at both visible ends so you can't see into the hollow interior ("mushroom cup") where a
    // limb meets the torso/pelvis or at the neck — the open sockets get buried inside the adjacent
    // volume by overlap, so the caps seal the seam instead of reading as stubs.
    { cap:true, capStart:true, rings:[ ['pelvis',0.175,0.145], [['pelvis','chest',0.40],0.140,0.115], [['pelvis','chest',0.72],0.205,0.150], ['chest',0.265,0.165], [['chest','neck',0.45],0.165,0.130] ] },
    { cap:true, capStart:true, rings:[ [['pelvis','chest',0.12],0.165,0.135], ['pelvis',0.185,0.150], [['hipL','hipR',0.5],0.175,0.150], [['chest','pelvis',1.22],0.120,0.105] ] }, // pelvic basin
    // NECK: cervical column through the real joint -> head ball
    // NECK+TRAPEZIUS YOKE: the base ring flares WIDE (0.155) into the traps so the neck grows out of a
    // sloping trapezius instead of sitting on a flat shoulder shelf ("neck stuck on"). It narrows fast
    // to a real neck (0.078) then the head. Elliptical (wider side-to-side than front-back) = a yoke,
    // not a cone. This is the neck->shoulder->torso anatomy that was missing.
    // ...then a REAL SKULL: jaw ring (narrower side-to-side, deeper front-back), cranium ring (width <
    // depth — skulls are oval, not spheres), tapering crown. Face morphs scale these per-ring (see
    // ringGirth ti===2): jaw width/length and skull width/length are now honest sliders.
    { cap:true, capStart:true, rings:[ [['chest','neck',0.42],0.170,0.140], [['chest','neck',0.62],0.110,0.098], ['neck',0.080,0.076], [['neck','head',0.45],0.084,0.082], [['neck','head',0.78],0.096,0.108], ['head',0.106,0.124], [['neck','head',1.32],0.080,0.092] ] },
    // ARMS: broad deltoid cap -> THICK biceps -> elbow -> forearm -> wrist -> hand (more mass + taper)
    // hand: past the wrist the tube FLATTENS and WIDENS into a real palm + knuckle plate (wide
    // side-to-side, thin front-back) instead of tapering into a ball nub — the articulated finger
    // chains (seg.fingersL/R, keepVisible) grow out of the knuckle ring.
    { cap:true, capStart:true, rings:[ [['shL','chest',0.32],0.122], ['shL',0.108], [['shL','elL',0.18],0.110], [['shL','elL',0.58],0.086], ['elL',0.074], ['faTwL',0.070], ['wrL',0.054,0.046], ['haL',0.062,0.044], [['elL','haL',1.25],0.056,0.032] ] },
    { cap:true, capStart:true, rings:[ [['shR','chest',0.32],0.122], ['shR',0.108], [['shR','elR',0.18],0.110], [['shR','elR',0.58],0.086], ['elR',0.074], ['faTwR',0.070], ['wrR',0.054,0.046], ['haR',0.062,0.044], [['elR','haR',1.25],0.056,0.032] ] },
    // LEGS: thick quad -> knee -> calf taper -> ankle -> foot
    // foot: after the ankle the tube turns FORWARD (local +x) into an instep + toe, flattened wide/low,
    // so it reads as a foot/boot instead of a ball stub. fy lowers it to the mat, fz widens the sole.
    { cap:true, capStart:true, rings:[ [['hipL','pelvis',0.30],0.126,0.116], ['hipL',0.118,0.108], [['hipL','knL',0.35],0.114,0.102], ['knL',0.078], [['knL','ftL',0.30],0.070], ['ankL',0.058,0.066], [{j:'ankL',fx:0.08,fy:-0.05,fz:0.005},0.052,0.072], [{j:'ankL',fx:0.19,fy:-0.07,fz:0.005},0.038,0.060] ] },
    { cap:true, capStart:true, rings:[ [['hipR','pelvis',0.30],0.126,0.116], ['hipR',0.118,0.108], [['hipR','knR',0.35],0.114,0.102], ['knR',0.078], [['knR','ftR',0.30],0.070], ['ankR',0.058,0.066], [{j:'ankR',fx:0.08,fy:-0.05,fz:-0.005},0.052,0.072], [{j:'ankR',fx:0.19,fy:-0.07,fz:-0.005},0.038,0.060] ] },
  ];
  // Only the FACE + hair stay as overlay segments. The old crude equipment meshes (box boots,
  // the lampshade trunks cylinder, the waistband ring, gloves, wraps) are NOT kept — they're now
  // PAINTED onto the smooth body as trunk/boot regions (see regionForTube/paint), so the silhouette
  // is one clean continuous body instead of the smooth mesh poking through stamped-on crude shapes.
  // brow + headBand are flat box panels that read as a visor stuck on the forehead — drop them on the
  // smooth body (the head's own form + a subtle brow can come from sculpt later). Keep eyes/nose/mouth/ears/hair.
  const FACE_KEEP={jaw:0,nose:0,noseBridge:0,earL:0,earR:0,mouth:0,eyeL:0,eyeR:0,hair:0,maskUpper:0,maskJaw:0,dreads:0,tie:0};
  function center(f,c){ const J=f._rj; if(!J) return null;
    if(typeof c==='string'){ const v=J[c]; return v?[v.x,v.y,v.z]:null; }
    // {j, fx, fy, fz}: a joint plus a LOCAL offset. Local +x is the character's forward (root rotation
    // carries facing), so fx pushes a point ahead of the joint — used to grow a real forward-pointing
    // foot out of the ankle, which has no toe joint in the rig.
    if(c && c.j!==undefined){ const v=J[c.j]; if(!v) return null; return [v.x+(c.fx||0), v.y+(c.fy||0), v.z+(c.fz||0)]; }
    const a=J[c[0]], b=J[c[1]], t=c[2]; if(!a||!b) return null;
    return [a.x+(b.x-a.x)*t, a.y+(b.y-a.y)*t, a.z+(b.z-a.z)*t]; }
  // LONGITUDINAL SUBDIVISION — the authored rings are sparse (5-8 per limb), which is what made
  // the body read as faceted tubes. We tessellate SUB extra rings between every authored pair at
  // build time (linear centerline so limbs stay true to the skeleton, smoothstep radius so the
  // taper is continuous), then computeVertexNormals over the denser surface — turning the blocky
  // tubes into smooth anatomy. All the shaping functions (relief/fat/fem/ink/scar/region) are still
  // sampled in AUTHORED ring-space via a fractional index (d/SUB), so every CAW morph is unchanged,
  // just evaluated at finer resolution. Cheap: ~3k verts total across the whole body.
  const SUB=(window.BBODY_SUB!=null?window.BBODY_SUB:7);   // v155: 4->7 longitudinal — finer taper + more morph resolution on joint bends. Live-tunable window.BBODY_SUB.
  let LAYOUT=null;
  function layout(){ if(LAYOUT) return LAYOUT; const tubes=[]; let off=0; const idx=[];
    for(let ti=0;ti<TUBES.length;ti++){ const T=TUBES[ti], M=T.rings.length, DM=(M-1)*SUB+1, start=off;
      for(let i=0;i<DM-1;i++){ const a=start+i*N, b=start+(i+1)*N;
        for(let k=0;k<N;k++){ const k2=(k+1)%N; idx.push(a+k,a+k2,b+k2, a+k,b+k2,b+k); } }
      off+=DM*N; let apex=-1, apex0=-1;
      if(T.cap){ apex=off; off++; const last=start+(DM-1)*N; for(let k=0;k<N;k++){ const k2=(k+1)%N; idx.push(last+k,last+k2,apex); } }
      if(T.capStart){ apex0=off; off++; const first=start; for(let k=0;k<N;k++){ const k2=(k+1)%N; idx.push(first+k2,first+k,apex0); } }   // reversed winding so the near-end cap faces outward
      tubes.push({start:start,M:M,DM:DM,apex:apex,apex0:apex0}); }
    LAYOUT={tubes:tubes,count:off,index:idx,SUB:SUB}; return LAYOUT; }
  function build(f){ if(f._bmesh) return; const L=layout(); const geo=new THREE.BufferGeometry();
    geo.setAttribute('position', new THREE.BufferAttribute(new Float32Array(L.count*3),3)); geo.setIndex(L.index.slice());
    geo.setAttribute('color', new THREE.BufferAttribute(new Float32Array(L.count*3).fill(0.8),3));   // per-vertex skin/attire colour
    // UVs (topological, set once): u wraps around each ring, v runs the length of the tube. Without
    // these the skin albedo + normal maps had no coordinates and sampled a single texel — which is a
    // big reason the body read as flat plastic. Now pore/grain/SSS detail and the normal map actually
    // project onto the surface and catch the rim/key lights as skin.
    { const uv=new Float32Array(L.count*2);
      for(let ti=0;ti<L.tubes.length;ti++){ const TB=L.tubes[ti], DM=TB.DM, start=TB.start;
        for(let d=0;d<DM;d++){ const vv=d/Math.max(1,DM-1); for(let k=0;k<N;k++){ const vi=(start+d*N+k)*2; uv[vi]=k/N; uv[vi+1]=vv; } }
        if(TB.apex>=0){ uv[TB.apex*2]=0.5; uv[TB.apex*2+1]=1; }
        if(TB.apex0>=0){ uv[TB.apex0*2]=0.5; uv[TB.apex0*2+1]=0; } }
      geo.setAttribute('uv', new THREE.BufferAttribute(uv,2)); }
    let mat; try{
      // vertexColors drives the actual albedo (skin on bare regions, fabric on clothed regions) so
      // attire shows on the continuous body. Skin-grade PBR: warm subsurface emissive so shadowed
      // flesh reads translucent (cheap SSS) not plastic; a procedural NORMAL MAP adds pore/skin
      // micro-relief that catches the lights, the single biggest "plastic -> flesh" upgrade.
      mat=new THREE.MeshStandardMaterial({color:0xffffff, vertexColors:true, roughness:0.58, metalness:0.0, emissive:new THREE.Color(0x1a0c07), emissiveIntensity:0.42, envMapIntensity:0.95, flatShading:false, side:THREE.DoubleSide});
      const st=window.__bannonSkinTex&&window.__bannonSkinTex(); if(st){ mat.map=st; mat.roughness=0.6; }
      const nm=window.__bannonSkinNormal&&window.__bannonSkinNormal(); if(nm){ mat.normalMap=nm; mat.normalScale=new THREE.Vector2(0.5,0.5); }
    }catch(e){ mat=new THREE.MeshStandardMaterial({color:0xffffff, vertexColors:true}); }
    const mesh=new THREE.Mesh(geo,mat); mesh.castShadow=true; mesh.frustumCulled=false; mesh.visible=false;
    f.root.add(mesh); f._bmesh=mesh; f._bgeo=geo; f._needPaint=true; }

  // Region a continuous-body tube/ring belongs to — matches the ATTIRE_SEGS region
  // keys so the same attire styles dress both the segmented and continuous bodies.
  function regionForTube(ti, i, M){
    if(ti===1) return 'trunks';                          // pelvic basin tube = briefs/trunks
    if(ti===0) return 'torso';
    if(ti===2) return 'head';
    if(ti===3||ti===4) return 'arms';
    if(ti===5||ti===6){ const r=i/Math.max(1,M-1);       // ratio so it's robust to ring count
      if(r<=0.12) return 'trunks';                       // very top of the thigh = leg of the trunks
      if(r>=0.60) return 'boots';                        // ankle + foot region = the boot
      return (r<=0.34)?'legsUpper':'legsLower'; }
    return 'skin';
  }
  // TATTOO ink coverage 0..1 for a vertex, by placement style (which body zones it covers).
  function _ink(style, ti, i, M, a){
    if(!style || style==='NONE') return 0;
    const front=Math.max(0,-Math.cos(a)), back=Math.max(0,Math.cos(a));
    switch(style){
      case 'LEFT_SLEEVE':  return ti===3?1:0;
      case 'RIGHT_SLEEVE': return ti===4?1:0;
      case 'SLEEVES':      return (ti===3||ti===4)?1:0;
      case 'HALF_SLEEVE':  return (ti===3 && i<=Math.floor(M*0.55))?1:0;
      case 'CHEST':        return (ti===0 && i>=Math.floor(M*0.55) && front>0.25)?1:0;
      case 'BACK':         return (ti===0 && i>=Math.floor(M*0.4)  && back>0.25)?1:0;
      case 'CHEST_BACK':   return (ti===0 && i>=Math.floor(M*0.45) && (front>0.25||back>0.25))?1:0;
      case 'TORSO':        return ti===0?1:0;
      case 'LEGS':         return (ti===5||ti===6)?1:0;
      case 'NECK':         return (ti===2 && i<=2)?1:0;
      case 'FULL':         return (ti===0||ti===3||ti===4||ti===5||ti===6)?0.92:0;
      default: return 0;
    }
  }
  // SCAR mark 0..1 — narrow lines (a few adjacent verts) so they read as cuts not patches.
  function _scar(style, ti, i, M, a, k){
    if(!style || style==='NONE') return 0;
    const front=Math.max(0,-Math.cos(a)), kk=((k%N)+N)%N;
    if(style==='FACE')  return (ti===2 && i>=M-2 && front>0.35 && kk>=Math.floor(N*0.46) && kk<=Math.floor(N*0.56))?1:0; // cheek/brow slash
    if(style==='CHEST') return (ti===0 && Math.round(i)===Math.floor(M*0.72) && front>0.3 && kk<=2)?1:0;                 // pec slash
    if(style==='BACK')  return (ti===0 && i>=Math.floor(M*0.45) && Math.max(0,Math.cos(a))>0.3 && (kk%6)===0)?1:0;       // back lashes
    if(style==='BODY')  return ((ti===0 && Math.round(i)===Math.floor(M*0.5) && front>0.3 && (kk%5)===0) || (ti===3 && Math.round(i)===2 && kk<=1))?1:0;
    return 0;
  }
  // Paint skin + attire + tattoos/scars into the vertex colours.
  function paint(f){
    if(!f._bgeo) return; const col=f._bgeo.attributes.color; if(!col) return; const arr=col.array; const L=layout();
    const sp=f.spec||{};
    const skin=new THREE.Color(sp.skin!=null?sp.skin:(f.opts&&f.opts.skin!=null?f.opts.skin:0xc99873));
    const prim=new THREE.Color(sp.trunk!=null?sp.trunk:(f.opts&&f.opts.col!=null?f.opts.col:0x202028));
    const sec =new THREE.Color(sp.accent!=null?sp.accent:(f.opts&&f.opts.accent!=null?f.opts.accent:0xffb000));
    const ink =new THREE.Color(sp.tattooColor!=null?sp.tattooColor:0x141019);
    const scarC=new THREE.Color(sp.scarColor!=null?sp.scarColor:0xd8a98f);
    const tat=sp.tattooStyle||'NONE', tInt=(sp.tattooStrength!=null?sp.tattooStrength:0.72);
    const scr=sp.scarStyle||'NONE';
    const style=f._attireStyle||'TRUNKS';
    const cfg=(window.ATTIRE_STYLES&&window.ATTIRE_STYLES[style])||{primary:[],secondary:[]};
    const primR=new Set(cfg.primary||[]), secR=new Set(cfg.secondary||[]);
    // trunks/briefs always wear the primary colour (the waist + leg of the gear); boots are a dark
    // rubber unless the style explicitly recolours the lower leg. Everything else falls through to
    // the style's primary/secondary region sets, then bare skin.
    const bootC=new THREE.Color(sp.bootColor!=null?sp.bootColor:0x14141a);
    const colorFor=(reg)=> reg==='trunks' ? prim
      : reg==='boots' ? (secR.has('legsLower')?sec:bootC)
      : (primR.has(reg)?prim : (secR.has(reg)?sec : skin));
    function setV(vi, ti, i, M, k){
      const reg=regionForTube(ti,i,M); const c=colorFor(reg); let r=c.r,g=c.g,b=c.b;
      if(c===skin){   // tattoos/scars only on bare skin (hidden under fabric)
        const a=k/N*6.2831853;
        const ia=_ink(tat,ti,i,M,a); if(ia>0){ const t=ia*tInt; r=r*(1-t)+ink.r*t; g=g*(1-t)+ink.g*t; b=b*(1-t)+ink.b*t; }
        const sa=_scar(scr,ti,i,M,a,k); if(sa>0){ const t=sa*0.6; r=r*(1-t)+scarC.r*t; g=g*(1-t)+scarC.g*t; b=b*(1-t)+scarC.b*t; }
      }
      arr[vi]=r; arr[vi+1]=g; arr[vi+2]=b;
    }
    for(let ti=0;ti<L.tubes.length;ti++){ const TB=L.tubes[ti], M=(TUBES[ti].rings.length), DM=TB.DM, start=TB.start;
      for(let d=0;d<DM;d++){ const ai=d/L.SUB; for(let k=0;k<N;k++){ setV((start+d*N+k)*3, ti,ai,M,k); } }
      if(TB.apex>=0){ setV(TB.apex*3, ti, M-1, M, 0); }
      if(TB.apex0>=0){ setV(TB.apex0*3, ti, 0, M, 0); } }
    col.needsUpdate=true;
  }
  window.TATTOO_LIST=['NONE','LEFT_SLEEVE','RIGHT_SLEEVE','HALF_SLEEVE','SLEEVES','CHEST','BACK','CHEST_BACK','TORSO','LEGS','NECK','FULL'];
  window.SCAR_LIST=['NONE','FACE','CHEST','BACK','BODY'];
  const _u=new THREE.Vector3(), _v=new THREE.Vector3(), _d=new THREE.Vector3(), _ref=new THREE.Vector3();
  // GIRTH MORPH — make the CONTINUOUS skin actually respond to the create-a-fighter
  // sliders (build + per-part size in f.shape). Without this the visible body ignored
  // every morph because it was built from fixed tube radii — the whole reason the
  // creation suite looked like it did nothing. neutral (shape=default, build=1) -> 1.0.
  function _part(f, part, dflt, useBuild){ const sh=f.shape||{}; const B=useBuild?((f.spec&&f.spec.build!=null)?+f.spec.build:1):1; const v=(sh[part]!=null?+sh[part]:dflt); return B*(v/dflt); }
  function _mul(f, part){ const sh=f.shape||{}; return (sh[part]!=null?+sh[part]:1); }   // free multiplier, default 1 (no build)
  // Per-axis girth: returns {s:sideWidth, d:frontDepth} so a part can be wide-but-flat
  // (broad shoulders, wide hips) or thick (a gut) independently — the deep WWE-2K/
  // Cyberpunk knobs. Every part is its OWN value: make a guy with huge arms and a
  // tiny waist, or a small-waist/big-hips/big-thigh frame, freely.
  function ringGirth(f, ti, i, M){
    if(ti===0){ // torso: lower=waist, top=shoulders/traps, mid=chest
      if(i<=1){ const w=_part(f,'waist',0.86,true); return {s:w*_mul(f,'waistW'), d:w*_mul(f,'waistD')}; }
      if(i>=M-1){ const s=_part(f,'shoulders',1.20,true); return {s:s*_mul(f,'shoulderW'), d:s}; }
      const c=_part(f,'chest',1.12,true); return {s:c*_mul(f,'chestW'), d:c*_mul(f,'chestD')};
    }
    if(ti===1){ const h=_part(f,'hips',1.0,true); return {s:h*_mul(f,'hipW'), d:h*_mul(f,'hipD')}; }  // pelvis -> HIPS (own axis)
    if(ti===2){ const r=i/Math.max(1,M-1);                         // neck tube: 0=trap yoke .. 1=crown
      const FM=(k)=>{ const sh=f.shape||{}; return sh[k]!=null?+sh[k]:1; };
      if(r<0.55){ const n=_part(f,'neck',1.0,false); return {s:n*_mul(f,'neckW'), d:n*_mul(f,'neckD')}; }  // traps/neck: own W/D axes (bull neck vs pencil neck)
      const hd=_part(f,'head',0.70,false);
      if(r<0.75) return {s:hd*FM('faceJawW'), d:hd*FM('faceJawL')};                     // jaw/lower face
      return {s:hd*FM('faceSkullW'), d:hd*FM('faceSkullL')};                            // cranium/crown
    }
    if(ti===3||ti===4){ const r=i/Math.max(1,M-1);              // arm: delt -> bicep -> forearm -> hand, each its own slider
      let v; if(r<=0.18) v=_part(f,'shoulders',1.20,true);
      else if(r<=0.50) v=_part(f,'arms',1.05,true)*_mul(f,'bicepW');
      else if(r<=0.80) v=_part(f,'forearms',1.0,true)*_mul(f,'forearmW');
      else v=_part(f,'hands',0.82,false)*_mul(f,'handS');
      return {s:v,d:v}; }
    if(ti===5||ti===6){ const r=i/Math.max(1,M-1);              // leg: thigh -> knee blend -> calf -> foot
      if(r<=0.30){ const b=_part(f,'thighs',1.06,true); return {s:b*_mul(f,'thighW'), d:b}; }   // thigh keeps its own W axis
      let v; if(r<=0.45) v=(_part(f,'thighs',1.06,true)+_part(f,'calves',1.0,true))*0.5;         // knee = smooth thigh/calf blend
      else if(r<=0.68){ const c=_part(f,'calves',1.0,true); return {s:c*_mul(f,'calfW'), d:c}; } // calf gets its own W axis (diamond calves)
      else v=_part(f,'feet',1.0,false)*_mul(f,'footS');
      return {s:v,d:v}; }
    return {s:1,d:1};
  }
  // GLUTES / SEAT — projects the back of the pelvis (and upper-thigh backs) outward.
  // Scales with the 'glutes' slider (1=neutral) and rounds higher/perkier on female
  // frames, so BBL / curvy / venusian builds are reachable; men get a normal seat.
  function _glute(f, ti, i, M, a){
    const g=_mul(f,'glutes'); const back=Math.max(0,Math.cos(a)); if(back<=0) return 0;
    const fem=_bodyComp(f).fem;
    if(ti===1){ const round=back*back; return (0.030*g + 0.030*(g-1) + fem*0.035*g) * round; }   // seat on the pelvic basin
    if((ti===5||ti===6) && i<=1){ return (0.018*(g-1) + fem*0.018*g) * back; }                    // upper-ham fullness
    // LATS / V-TAPER (ti 0 upper torso): back-side wings that fade toward the waist. Lives here (not
    // _relief) because it's a SIZE morph — it must not be gated by muscle definition like the cuts are.
    if(ti===0){ const hi=i/Math.max(1,M-1); if(hi>0.45){ const side=Math.abs(Math.sin(a));
      return side*back*2.0*0.055*(hi-0.45)/0.55*(_mul(f,'lats')-1); } }
    return 0;
  }
  // BODY COMPOSITION — three independent axes so the roster spans real 2026 body
  // types, not just "cut fighter": muscularity (muscle definition), bodyFat (soft
  // mass + suppresses the cut), and fem (female shaping). Read off f.shape with
  // sensible defaults; the create-a-fighter sliders + per-character map drive them.
  function _bodyComp(f){ const sh=f.shape||{};
    return {
      musc: (sh.muscularity!=null?+sh.muscularity:(sh.musc!=null?+sh.musc:0.55)),
      fat:  (sh.bodyFat!=null?+sh.bodyFat:0.32),
      fem:  (sh.fem!=null?clamp(+sh.fem,0,1):0)
    };
  }
  // ANATOMICAL RELIEF — muscle carved into the smooth tube: pecs + sternum split, ab
  // blocks with a linea-alba groove, spine valley + erector ridges, bicep/tricep, quad/
  // calf. Only as visible as the fighter is muscular AND lean (abs vanish under fat),
  // and softened on female frames. a=PI -> front, a=0 -> back (vertical torso).
  function _relief(f, ti, i, M, a){
    const cs=Math.cos(a); const front=Math.max(0,-cs), back=Math.max(0,cs);
    const center=Math.exp(-Math.pow(a-Math.PI,2)/0.018);
    const spine =Math.exp(-Math.pow(((a+Math.PI)%(2*Math.PI))-Math.PI,2)/0.03);
    if(ti===0){ let r=0; const side=Math.abs(Math.sin(a));
      if(i>=Math.floor(M*0.55)){ r += front*0.030 - center*0.020*front; }
      else { r += front*0.014*(0.5+0.5*Math.cos(i*3.4)) - center*0.013*front; }
      r -= spine*0.020;
      r += back*0.012*Math.exp(-Math.pow(Math.abs(a)-0.34,2)/0.02);
      // TRAPEZIUS: on the top ring(s), pack mass at the BACK + SIDES so the shoulder shelf slopes up
      // into the neck yoke instead of the neck sitting on a flat plate. This is the delt/trap surface
      // blend — the connective anatomy between neck, shoulder and torso. TRAPS slider scales the yoke.
      if(i>=M-1.6){ const trap=back*0.55 + side*0.45; r += trap*(0.010+0.045*(i-(M-1.6))/1.6)*_mul(f,'traps'); }
      return r;
    }
    if(ti===1) return -spine*0.010;
    // v155 ANATOMICAL ARM RELIEF (uses the new SUB=7 density): deltoid cap + biceps peak + triceps
    // horseshoe + brachioradialis. rr=position along limb (0 shoulder..1 hand), a=angle (front=-cos).
    if(ti===3||ti===4){ const rr=i/Math.max(1,M-1); let r=0;
      const delt=Math.exp(-Math.pow(rr-0.10,2)/0.010);
      const bi  =Math.exp(-Math.pow(rr-0.42,2)/0.018)*front;
      const tri =Math.exp(-Math.pow(rr-0.44,2)/0.022)*back;
      const fore=Math.exp(-Math.pow(rr-0.72,2)/0.020)*(front*0.7+0.3);
      r += delt*0.022 + bi*0.026 + tri*0.020*(0.6+0.4*Math.cos(a*2)) + fore*0.014;
      // v156 ELBOW CREASE: a shallow flexor groove at the joint (rr~0.50, front/anterior) so the arm
      // FOLDS at the elbow instead of bulging as one continuous tube (the "straw" collapse). The paired
      // olecranon (elbow point) rise on the back keeps the joint reading as a real hinge, not a kink.
      const elb=Math.exp(-Math.pow(rr-0.50,2)/0.0045);
      r -= elb*front*0.015; r += elb*back*0.008;
      return r;
    }
    // v155 ANATOMICAL LEG RELIEF: quad sweep + hamstring + twin gastrocnemius calf heads + tibia ridge.
    if(ti===5||ti===6){ const rr=i/Math.max(1,M-1); let r=0;
      const quad=Math.exp(-Math.pow(rr-0.22,2)/0.020)*front;
      const ham =Math.exp(-Math.pow(rr-0.20,2)/0.024)*back;
      const calf=Math.exp(-Math.pow(rr-0.66,2)/0.016)*back*(0.7+0.3*Math.cos(a*2));
      const shin=Math.exp(-Math.pow(rr-0.66,2)/0.020)*front*0.5;
      r += quad*0.024 + ham*0.022 + calf*0.022 + shin*0.010;
      // v156 KNEE CREASE: popliteal groove at the BACK of the joint (rr~0.50) + patella (kneecap) rise
      // on the FRONT, so the knee folds as a hinge with a real cap instead of a smooth straw.
      const kn=Math.exp(-Math.pow(rr-0.50,2)/0.0045);
      r -= kn*back*0.016; r += Math.exp(-Math.pow(rr-0.50,2)/0.006)*front*0.011;
      return r;
    }
    return 0;
  }
  // SOFT MASS — body fat rounds the silhouette: belly bulge (low-front torso, strongest
  // near the waist), flank/love-handles, fuller hips/seat, softer limbs. Independent of
  // muscle, so a heavyweight can be soft-powerful and a cruiserweight lean-cut.
  function _fat(f, ti, i, M, a){ const fat=_bodyComp(f).fat; if(fat<=0.02) return 0;
    const front=Math.max(0,-Math.cos(a)), side=Math.abs(Math.sin(a)), low=1-i/Math.max(1,M-1);
    if(ti===0) return fat*front*(0.05*low+0.014) + fat*side*0.016*low;   // gut + flanks
    if(ti===1) return fat*0.028;                                          // seat/hips
    if(ti===3||ti===4) return fat*0.013;                                  // softer arms
    if(ti===5||ti===6) return fat*0.020*(i<=2?1:0.5);                     // thighs > calves
    return 0;
  }
  // FEMALE SHAPING — chest (soft front lobes instead of pec slabs), narrower waist with
  // fuller hips/glutes. Scales with fem (0=male .. 1=female), blends with everything else.
  function _fem(f, ti, i, M, a){ const fem=_bodyComp(f).fem; if(fem<=0.02) return 0;
    const front=Math.max(0,-Math.cos(a)), side=Math.abs(Math.sin(a));
    if(ti===0){ if(i>=Math.floor(M*0.55)) return fem*0.05*_mul(f,'bust')*front*(0.55+0.45*Math.cos((a-Math.PI)*3)); // bust lobes x independent BUST slider (0.6 athletic-flat .. 1.6 pronounced)
      return -fem*0.012*side; }                                          // nipped waist
    if(ti===1) return fem*0.034*side + fem*0.012;                        // hips/glutes
    if((ti===5||ti===6)&&i<=2) return fem*0.020;                         // upper-thigh
    return 0;
  }
  // FACE SCULPT relief — features carved INTO the skull surface (2K-style), not stuck-on boxes:
  // cheekbone side bulges, chin projection, brow ridge, nose-bridge mass. All default-1 sliders
  // (zero effect at neutral); r = position along the neck tube (0 traps .. 1 crown).
  function _face(f,ti,i,M,a){ if(ti!==2) return 0; const r=i/Math.max(1,M-1); if(r<0.55) return 0;
    const FM=k=>{const sh=f.shape||{};return sh[k]!=null?+sh[k]:1;};
    const front=Math.max(0,-Math.cos(a)), side=Math.abs(Math.sin(a));
    const g=(c,w)=>Math.exp(-((r-c)*(r-c))/(w*w));
    let v=0;
    v += side *g(0.74,0.10)*0.032*(FM('faceCheek')-1);          // zygomatic cheekbones
    v += front*g(0.62,0.08)*0.036*(FM('faceChin')-1);           // chin point fwd/receding
    v += front*g(0.88,0.07)*0.028*(FM('faceBrow')-1);           // brow ridge shelf
    v += front*g(0.80,0.06)*0.016*(FM('faceNose')-1);           // nose-bridge mass
    return v;
  }
  // Muscle definition is only as strong as (muscularity x leanness), softened for women.
  function reliefScale(f){ const c=_bodyComp(f); return Math.max(0, c.musc*(1 - c.fat*0.85)) * (1 - c.fem*0.4); }

  function update(f){ if(!f._bmesh||!f._rj) return; const L=layout(), pos=f._bgeo.attributes.position.array, SB=L.SUB;
    const _def = (window.MUSCLE_RELIEF===false)?0:reliefScale(f);
    for(let ti=0;ti<L.tubes.length;ti++){ const T=TUBES[ti], TB=L.tubes[ti], M=T.rings.length, DM=TB.DM, start=TB.start;
      // 1) AUTHORED rings: real skeleton centers + morph-scaled radii (one per authored ring)
      const C=[],R=[];
      for(let i=0;i<M;i++){ const c=center(f,T.rings[i][0]); if(!c) return; C.push(c); const rr=T.rings[i]; const mg=ringGirth(f,ti,i,M); R.push([rr[1]*mg.s, (rr[2]!=null?rr[2]:rr[1])*mg.d]); }
      // 2) DENSE rings: linear center (limbs stay true to bone) + smoothstep radius (continuous taper)
      const DC=[],DR=[],DAI=[];
      for(let d=0;d<DM;d++){ const fi=d/SB, s=Math.min(M-2,Math.floor(fi)), tt=fi-s, ss=tt*tt*(3-2*tt);
        DC.push([ C[s][0]+(C[s+1][0]-C[s][0])*tt, C[s][1]+(C[s+1][1]-C[s][1])*tt, C[s][2]+(C[s+1][2]-C[s][2])*tt ]);
        DR.push([ R[s][0]+(R[s+1][0]-R[s][0])*ss, R[s][1]+(R[s+1][1]-R[s][1])*ss ]);
        DAI.push(fi); }
      // 3) emit each dense ring. PARALLEL-TRANSPORT FRAME: instead of recomputing the ring basis
      // from a world reference each ring (which snaps 90° when a limb crosses the vertical/horizontal
      // threshold — the starburst/twist spikes you saw on bent arms), seed the frame once at the base
      // ring, then carry it forward by removing the new tangent's component from the previous frame
      // (Gram-Schmidt). The cross-section then rotates minimally and continuously along the tube.
      let pux=0,puy=0,puz=0,haveFrame=false;
      for(let d=0;d<DM;d++){ let ax,ay,az;
        if(d===0){ ax=DC[1][0]-DC[0][0]; ay=DC[1][1]-DC[0][1]; az=DC[1][2]-DC[0][2]; }
        else if(d===DM-1){ ax=DC[d][0]-DC[d-1][0]; ay=DC[d][1]-DC[d-1][1]; az=DC[d][2]-DC[d-1][2]; }
        else { ax=DC[d+1][0]-DC[d-1][0]; ay=DC[d+1][1]-DC[d-1][1]; az=DC[d+1][2]-DC[d-1][2]; }
        _d.set(ax,ay,az); if(_d.lengthSq()<1e-9)_d.set(0,1,0); _d.normalize();
        if(!haveFrame){
          if(Math.abs(_d.y)>0.9)_ref.set(1,0,0); else _ref.set(0,1,0);
          _u.crossVectors(_d,_ref); if(_u.lengthSq()<1e-9)_u.set(1,0,0); _u.normalize(); haveFrame=true;
        } else {
          _u.set(pux,puy,puz); const dot=_u.x*_d.x+_u.y*_d.y+_u.z*_d.z;
          _u.x-=_d.x*dot; _u.y-=_d.y*dot; _u.z-=_d.z*dot;
          if(_u.lengthSq()<1e-9){ if(Math.abs(_d.y)>0.9)_ref.set(1,0,0); else _ref.set(0,1,0); _u.crossVectors(_d,_ref); }
          _u.normalize();
        }
        _v.crossVectors(_u,_d).normalize();
        pux=_u.x; puy=_u.y; puz=_u.z;
        const rS=DR[d][0], rD=DR[d][1], cx=DC[d][0], cy=DC[d][1], cz=DC[d][2], vo=(start+d*N)*3, ai=DAI[d];
        for(let k=0;k<N;k++){ const a=k/N*6.2831853;
          // muscle (scaled by definition) + soft fat mass + female shaping + glutes/seat — sampled in
          // AUTHORED ring-space (ai = fractional authored index) so every CAW morph is unchanged.
          const rel = _def*_relief(f,ti,ai,M,a) + _fat(f,ti,ai,M,a) + _fem(f,ti,ai,M,a) + _glute(f,ti,ai,M,a) + _face(f,ti,ai,M,a);
          const ca=Math.cos(a)*(rS+rel), sa=Math.sin(a)*(rD+rel);
          pos[vo+k*3]=cx+_u.x*ca+_v.x*sa; pos[vo+k*3+1]=cy+_u.y*ca+_v.y*sa; pos[vo+k*3+2]=cz+_u.z*ca+_v.z*sa; } }
      if(TB.apex>=0){ const d=DM-1, ao=TB.apex*3; _d.set(DC[d][0]-DC[d-1][0],DC[d][1]-DC[d-1][1],DC[d][2]-DC[d-1][2]); if(_d.lengthSq()<1e-9)_d.set(0,1,0); _d.normalize();
        // rounder end-cap: extend the apex only ~half a radius so hands/feet read as a soft dome
        // instead of a sharp cone-spike (the points that poked out at the hands in a tight guard).
        const rA=DR[d][0]*0.5; pos[ao]=DC[d][0]+_d.x*rA; pos[ao+1]=DC[d][1]+_d.y*rA; pos[ao+2]=DC[d][2]+_d.z*rA; }
      if(TB.apex0>=0){ const ao=TB.apex0*3; _d.set(DC[1][0]-DC[0][0],DC[1][1]-DC[0][1],DC[1][2]-DC[0][2]); if(_d.lengthSq()<1e-9)_d.set(0,1,0); _d.normalize();
        const rA=DR[0][0]*0.5; pos[ao]=DC[0][0]-_d.x*rA; pos[ao+1]=DC[0][1]-_d.y*rA; pos[ao+2]=DC[0][2]-_d.z*rA; } }   // near-end cap: extend backward from ring 0
    // GRAB-EVENT VOLUMETRIC DEFORMATION (biomech spec §B): while held, the attacker's hands press
    // INTO the flesh — vertices inside the grip radius compress toward the contact point (radial
    // falloff Φ(d)=1-d/R), an annulus around it bulges out (displaced tissue), and the somatic pulse
    // Ψ = sin(ωt)·S_t rides on top (cardiac spikes under stress). Cleared the frame the hold ends.
    if (f.state!=='grabbed' && f._gripPts) f._gripPts=null;
    if (f.state==='grabbed' && f._gripPts && f._gripPts.p){
      const G=f._gripPts, R=0.15, RO=R*1.6, RO2=RO*RO;
      const pulse=Math.sin(G.t*9.0)*0.010*(0.3+0.7*G.St);
      for(const g of G.p){ if(!g) continue;
        for(let vi=0;vi<L.count;vi++){ const o=vi*3;
          const dx=pos[o]-g.x, dy=pos[o+1]-g.y, dz=pos[o+2]-g.z; const d2=dx*dx+dy*dy+dz*dz;
          if(d2>=RO2 || d2<1e-8) continue;
          const d=Math.sqrt(d2), ux=dx/d, uy=dy/d, uz=dz/d;
          let k;
          if(d<R){ const phi=1-d/R; k = -(0.045*G.amp*phi) + pulse*phi; }          // dig: compress toward the grip
          else   { const t=(d-R)/(RO-R); k = 0.016*G.amp*(1-t) + pulse*(1-t)*0.5; } // rim: displaced-tissue bulge
          pos[o]+=ux*k; pos[o+1]+=uy*k; pos[o+2]+=uz*k;
        } }
    }
    f._bgeo.attributes.position.needsUpdate=true; f._bgeo.computeVertexNormals(); }
  function setHidden(f,hide){ if(!f.seg) return; for(const k in f.seg){ if(k==='aura'||k in FACE_KEEP) continue; const m=f.seg[k]; if(!m) continue;
    if(m.userData && m.userData.keepVisible){ m.visible=true; continue; }   // explicit keep (e.g. Maime's painted face shell)
    // finger/thumb chains live in (possibly nested) arrays — plain `m.visible=` skipped them, so the
    // crude little cylinders stayed visible over the smooth hand and read as a grid blob. Recurse.
    if(Array.isArray(m)){ const walk=(x)=>{ if(Array.isArray(x)) x.forEach(walk); else if(x&&x.visible!==undefined) x.visible=(x.userData&&x.userData.keepVisible)?true:!hide; }; walk(m); continue; }
    if(m.visible!==undefined) m.visible=!hide; } }
  // Hide EVERYTHING procedural (continuous body + every seg incl face + finger arrays). Used when a
  // GLB model replaces this fighter — otherwise the procedural body renders INSIDE the imported model
  // and you see it poking through ("the glb gets ate up by the in-game model").
  function hideAllProc(f){
    if(f._bmesh) f._bmesh.visible=false;
    if(!f.seg) return;
    for(const k in f.seg){ if(k==='aura') continue; const m=f.seg[k]; if(!m) continue;
      if(Array.isArray(m)){ const walk=(x)=>{ if(Array.isArray(x)) x.forEach(walk); else if(x&&x.visible!==undefined) x.visible=false; }; walk(m); continue; }
      if(m.visible!==undefined) m.visible=false; }
  }
  return {
    sync:function(f){
      if(f.model || (f._charModelRequested && !f._forceProc)){ hideAllProc(f); return; }   // LOAD GATE: a GLB that is COMING hides the smooth skin too — sync() re-showed _bmesh every frame while loading, which is the procedural body Mars was actually seeing (setProcVisible only ever hid the segmented segs)
      const on=!!window.SMOOTH_BODY;
      if(on && !f._bmesh) build(f);
      if(f._bmesh) f._bmesh.visible=on;
      setHidden(f, on && !!f._bmesh);
      if(on && f._bmesh){ update(f);
        // THERMODYNAMIC EXUDATION (godmode/BIOMECHANICAL_SIMULATION_SPEC.md §C): autonomic saturation
        // S_t from exertion (drained stamina) + damage; sweat-slick skin = roughness mixed toward wet
        // (0.58 -> ~0.18) with specular/env pop rising — hot organic tissue instead of constant matte.
        try{ const St = Math.min(1, Math.max(0, 1-(f.stamina||100)/(f.maxStamina||100))*0.7 + Math.max(0, 1-(f.hp||1)/(f.maxHp||1))*0.3);
          f._bmesh.material.roughness = 0.58 - 0.40*St;
          f._bmesh.material.envMapIntensity = 0.95 + 0.65*St; }catch(_){}
        if(f._needPaint || f._attireDirty){ paint(f); f._needPaint=false; f._attireDirty=false; } } },
    paint:function(f){ paint(f); },
    recolor:function(f){ if(f._bmesh){ f._attireDirty=true; } }   // repaint vertex colours on next sync
  };
})();

// ============================ FIGHTER DNA — parametric procedural fighters (roster + creator foundation) ============================
// BANNON's body is already a ~50-part anatomical figure. Rather than swap the whole rig across stacks (which would shatter the
// physics, per the merge notes), we make THAT body parametric: a spec drives build (muscle bulk) + full palette, applied LIVE with
// no rebuild. applyMesh only positions the muscle masses, so a one-time scale on them persists. This is the literal backbone of the
// roster (distinct clones with style-matched characteristics) and, later, the create-a-fighter / customize suite.
// Repaint an eyeball's iris to any colour (CAW eye colour drives the actual iris, not just the glow).
// Same sclera/iris/pupil/catchlight scheme as the constructor's mkEye, callable live from applyFighterSpec.
window.__paintEye = function(mesh, irisHex){
  try{ if(!mesh||!mesh.geometry||typeof THREE==='undefined') return; const g=mesh.geometry, pos=g.attributes.position; if(!pos) return;
    const n=pos.count, cols=new Float32Array(n*3);
    const scl=new THREE.Color(0xf1efe8), iris=new THREE.Color(irisHex), pup=new THREE.Color(0x070707), cat=new THREE.Color(0xf8f9ff), t=new THREE.Vector3();
    for(let i=0;i<n;i++){ t.set(pos.getX(i),pos.getY(i),pos.getZ(i)).normalize(); const d=t.x;
      let c = d>0.94?pup:(d>0.70?iris:scl); if(d>0.5&&t.y>0.52&&t.z>0.12) c=cat;
      cols[i*3]=c.r; cols[i*3+1]=c.g; cols[i*3+2]=c.b; }
    g.setAttribute('color', new THREE.BufferAttribute(cols,3));
    if(mesh.material){ mesh.material.vertexColors=true; if(mesh.material.emissive) mesh.material.emissive.setHex(irisHex); mesh.material.needsUpdate=true; }
  }catch(e){}
};
// ===== CAW/DNA -> imported-GLB bridge (the AAA-model shaping path) =====
// The creation suite + DNA store shape in f.shape. On the PROCEDURAL body those drive swept-tube
// gaussians (topology-ceilinged). On an imported high-poly GLB they must drive the mesh's BLENDSHAPES
// (morphTargetInfluences) + bone scale — that's how a 2K/UFC-grade mesh becomes CAW-customizable
// instead of a fixed mannequin. This name-matches our shape keys to whatever the GLB's morph targets
// are called (chest->"Chest"/"pecs"/"chestSize"...), writing into userData.shapeMorphs which the
// per-frame morph apply folds in. Bone-scale keys (height/limbs) scale the rig's spine/arm/leg bones.
// CANONICAL DNA -> BLENDSHAPE NAMING CONTRACT. The authored base GLB (Blender/forge) MUST name its
// shape keys exactly these strings; the bridge then does an exact, deterministic match (no guessing).
// Full artist checklist: docs/GLB_shapekey_spec.md. Fuzzy synonyms below remain a fallback for
// third-party meshes that don't follow the contract.
window.DNA_TO_MORPH = {
  // physique (0..1 sliders drive directly)
  muscularity:'Body_Muscular', bodyFat:'Body_Gut', fem:'Body_Feminine',
  // per-region size (slider 0.4..2.3, neutral 1 -> influence above 1)
  chest:'Chest_Size', bust:'Bust_Size', arms:'Arms_Size', forearms:'Forearms_Size',
  shoulders:'Shoulders_Size', traps:'Traps_Size', waist:'Waist_Size', hips:'Hips_Size',
  glutes:'Glutes_Size', thighs:'Thighs_Size', calves:'Calves_Size', neck:'Neck_Size',
  hands:'Hands_Size', feet:'Feet_Size', head:'Head_Size',
  // face sculpt
  faceJawW:'Jaw_Width', faceJawL:'Jaw_Length', faceSkullW:'Skull_Width', faceSkullL:'Skull_Length',
  faceCheek:'Cheek_Size', faceChin:'Chin_Projection', faceBrow:'Brow_Ridge', faceBrowW:'Brow_Width',
  faceNose:'Nose_Size', faceNoseL:'Nose_Length', faceEye:'Eye_Size', faceEyeSpread:'Eye_Spread',
  faceEyeH:'Eye_Height', faceMouthW:'Mouth_Width', faceMouthH:'Mouth_Height', faceLips:'Lip_Fullness',
  faceEars:'Ear_Size', faceEarH:'Ear_Height'
};
window.__SHAPE_MORPH_SYN = {
  muscularity:['muscul','muscle','buff','ripped','definition','abs','swole'],
  bodyFat:['fat','belly','weight','heavy','gut','soft','bulk'],
  fem:['fem','female','gender','feminine','curv'],
  chest:['chest','pec'], bust:['bust','breast'],
  arms:['bicep','upperarm','arms'], forearms:['forearm'],
  shoulders:['shoulder','delt'], traps:['trap','yoke'],
  waist:['waist','stomach'], hips:['hip'], glutes:['glute','butt','seat'],
  thighs:['thigh','quad'], calves:['calf','calve'], neck:['neck'],
  hands:['hand'], feet:['foot','feet'], head:['headsize','skullsize'],
  faceJawW:['jaw'], faceSkullW:['skull','cranium'], faceCheek:['cheek','zygo'], faceChin:['chin'],
  faceBrow:['brow'], faceNose:['nose'], faceEye:['eye'], faceMouthW:['mouth'], faceLips:['lip']
};
// __refreshModelSeg(f) — MODEL-PROPORTIONED SKELETON (deform fix). Measure a
// bound GLB's own segment lengths (world meters, at the bind fit scale) into
// f._modelSeg, keyed by CHILD J joint. The retarget's own bone map
// (userData.mapped) resolves the model bones, so this works for any rig the
// mapper supports — no per-character numbers, no name guessing. Returns false
// (and clears _modelSeg) when the model has no mappable skeleton or is an
// auto-rig (which IS the REST body already, so the idealized blocks stay right
// for it). Called from applyShapeMorphs (bind + slider edits) so it never
// goes stale.
window.__refreshModelSeg = function(f){
  try{
    const m=f&&f.model; if(!m||!m.userData||!Array.isArray(m.userData.mapped)||m.userData.autoRig){ if(f) f._modelSeg=null; return false; }
    m.updateMatrixWorld(true);
    const _v=new THREE.Vector3();
    const _pos=function(b){ if(!b) return null; b.getWorldPosition(_v); return {x:_v.x,y:_v.y,z:_v.z}; };
    const _byFrom={};
    for(let i=0;i<m.userData.mapped.length;i++){ const mp=m.userData.mapped[i]; if(!mp||!mp.bone||!mp.fromJ) continue; if(!_byFrom[mp.fromJ]) _byFrom[mp.fromJ]=mp.bone; }
    // chest: prefer the neck bone (spine-top) over the clavicles (sternum)
    for(let i=0;i<m.userData.mapped.length;i++){ const mp=m.userData.mapped[i]; if(mp&&mp.fromJ==='chest'&&mp.toJ==='head'){ _byFrom.chest=mp.bone; break; } }
    const J={};
    J.chest=_pos(_byFrom.chest); J.head=_pos(_byFrom.neck);
    J.shL=_pos(_byFrom.shL); J.elL=_pos(_byFrom.elL); J.haL=_pos(_byFrom.wrL);
    J.shR=_pos(_byFrom.shR); J.elR=_pos(_byFrom.elR); J.haR=_pos(_byFrom.wrR);
    J.hipL=_pos(_byFrom.hipL); J.knL=_pos(_byFrom.knL); J.ftL=_pos(_byFrom.ankL);
    J.hipR=_pos(_byFrom.hipR); J.knR=_pos(_byFrom.knR); J.ftR=_pos(_byFrom.ankR);
    // pelvis: the parent of the spine bone mapped from the pelvis
    const _sp=_byFrom.pelvis;
    J.pelvis=(_sp&&_sp.parent&&_sp.parent.isBone)?_pos(_sp.parent):null;
    const _LK=[['chest','pelvis'],['head','chest'],['shL','chest'],['elL','shL'],['haL','elL'],
      ['shR','chest'],['elR','shR'],['haR','elR'],['hipL','pelvis'],['knL','hipL'],['ftL','knL'],
      ['hipR','pelvis'],['knR','hipR'],['ftR','knR']];
    const seg={};
    for(let i=0;i<_LK.length;i++){ const a=J[_LK[i][1]], b=J[_LK[i][0]];
      if(!a||!b){ f._modelSeg=null; return false; }
      const d=Math.hypot(b.x-a.x,b.y-a.y,b.z-a.z);
      if(!(d>0.05&&d<1.2)){ f._modelSeg=null; return false; }
      seg[_LK[i][0]]=d; }
    f._modelSeg=seg; return true;
  }catch(e){ try{ if(f) f._modelSeg=null; }catch(_){} return false; }
};
window.applyShapeMorphs = function(f){
  try{
    const m=f&&f.model; if(!m||!m.userData) return;
    // Refresh the model's measured segment lengths BEFORE any scaling, so the
    // pose-target skeleton (_cj) follows the model's own proportions.
    try{ if(window.__refreshModelSeg) window.__refreshModelSeg(f); }catch(_){}
    // AUTO SHAPES DON'T SCULPT REAL MODELS (deform fix): a shape assigned
    // automatically — archetype preset (ARCHE_SHAPE) or roster template — was
    // authored for the normalized procedural body. A real GLB already IS the
    // character's build; applying the preset on top double-applies the bulk
    // (measured: powerhouse shoulders 1.50 -> chest vertices x2.17, spine
    // bones x1.12 compounding to x1.57 down the chain). Only user-authored
    // shapes (forged CAW, DNA, CREATE sliders) sculpt a GLB.
    if(f._shapeAuto && !f._forgedLook){ m.userData.shapeMorphs={}; return; }
    const sh=f.shape||{}, SYN=window.__SHAPE_MORPH_SYN;
    // 1) BLENDSHAPES — name-match shape keys to the GLB's morph targets
    if(m.userData.morphMap){
      const norm=(s)=>String(s).toLowerCase().replace(/[^a-z0-9]/g,'');
      const names=(m.userData.morphNames||[]).map(n=>({raw:n,n:norm(n)}));
      const MAP=window.DNA_TO_MORPH||{};
      const out={};
      const keys=new Set(Object.keys(MAP).concat(Object.keys(SYN)));
      for(const key of keys){ let v=sh[key]; if(v==null) continue;
        // 0..1 sliders (musc/fat/fem) drive directly; size sliders center at 1 -> influence above neutral
        const infl=(key==='muscularity'||key==='bodyFat'||key==='fem') ? Math.max(0,Math.min(1,+v)) : Math.max(0,Math.min(1,(+v)-1));
        if(infl<=0.001) continue;
        // EXACT canonical name first (the authored-GLB contract), fuzzy synonyms only as fallback
        let matched=false;
        if(MAP[key]){ const target=norm(MAP[key]); for(const nn of names){ if(nn.n===target){ out[nn.raw]=Math.max(out[nn.raw]||0, infl); matched=true; } } }
        if(!matched && SYN[key]){ for(const nn of names){ if(SYN[key].some(s=>nn.n.indexOf(s)>=0)) out[nn.raw]=Math.max(out[nn.raw]||0, infl); } }
      }
      m.userData.shapeMorphs=out;   // per-frame morph apply folds this in
    }
    // 2) BONE SCALE — height/limb proportion onto the rig (restQuat/restScale captured at bind)
    const bones=m.userData.boneByName; if(bones){
      const H=+sh.height||1, AL=+sh.armLen||1, LL=+sh.legLen||1, TL=+sh.torsoLen||1;
      const setScale=(re,val)=>{ if(val===1) return; for(const bk in bones){ if(re.test(bk.toLowerCase())){ const b=bones[bk], rs=(b.userData&&b.userData.restScale)||{x:1,y:1,z:1}; b.scale.set(rs.x*val, rs.y*val, rs.z*val); } } };
      if(H!==1) setScale(/spine|hips|pelvis|root/, H);          // overall stature via the core chain
      if(AL!==1) setScale(/(upper ?arm|forearm|lowerarm|elbow)/, AL);
      if(LL!==1) setScale(/(upleg|thigh|calf|shin|lowerleg|knee)/, LL);
      if(TL!==1) setScale(/(spine|chest|torso)/, TL);
    }
    // Re-measure after any bone scaling, so _modelSeg tracks user-authored
    // proportion changes (forged/CAW heights) instead of going stale.
    try{ if(window.__refreshModelSeg) window.__refreshModelSeg(f); }catch(_){}
  }catch(e){}
};
window.applyFighterSpec = function(f, spec){
  try{
    if(!f || !f.seg) return;
    f.spec = Object.assign(f.spec||{}, spec||{});
    if(!f.shape) f.shape = {};
    const S=f.seg, sp=f.spec, sh=f.shape;
    const B=(sp.build!=null?sp.build:1);
    const DFLT={head:0.70, hands:0.82, shoulders:1.20, chest:1.12, waist:0.86, arms:1.05, thighs:1.06};   // ~8-head heroic: smaller cranial node, ~3-head deltoid span, V-taper waist, hands ~face-length (live HEAD/HANDS sliders in CREATE)
    const P=(k)=> (sh[k]!=null?sh[k]:(DFLT[k]!=null?DFLT[k]:1));               // per-part visual size (WWE-2K morph)
    // SET (not multiply) every persistent mass to build*partSize so live sliders never compound
    const MAP=[ ['deltL','shoulders'],['deltR','shoulders'],['traps','shoulders'],
      ['pecL','chest'],['pecR','chest'],['lat','chest'],
      ['bicepL','arms'],['bicepR','arms'],['elCapL','arms'],['elCapR','arms'],
      ['fmassL','forearms'],['fmassR','forearms'],
      ['gloveL','hands'],['gloveR','hands'],['thumbL','hands'],['thumbR','hands'],
      ['abs','waist'],['glute','waist'],['hipCapL','waist'],['hipCapR','waist'],
      ['quadL','thighs'],['quadR','thighs'],['kneeL','thighs'],['kneeR','thighs'],
      ['calfL','calves'],['calfR','calves'],
      ['bootL','feet'],['bootR','feet'],['ankleL','feet'],['ankleR','feet'],
      ['head','head'],['jaw','head'],['brow','head'],['nose','head'],['earL','head'],['earR','head'],['eyeL','head'],['eyeR','head'] ];
      // NOTE: 'hair' deliberately NOT scaled here — the hairstyle system (applyHair)
      // owns the hair mesh shape so styles aren't flattened back to a uniform blob.
    for(let i=0;i<MAP.length;i++){ const m=S[MAP[i][0]]; if(m&&m.scale){ const s=B*P(MAP[i][1]); m.scale.set(s,s,s); } }
    // FACE SCULPT overlay — independent face-feature scaling on top of the uniform
    // head size, so a face can actually be shaped (jaw width/length, brow ridge,
    // nose size, cheek/ear). These persist because applyMesh only re-positions
    // these segs (never re-scales them), so the sculpt rides the head every frame.
    const FM=(k)=> (sh[k]!=null?+sh[k]:1);
    if(S.jaw && S.jaw.scale){ const b=S.jaw.scale.x; S.jaw.scale.set(b*FM('faceJawW'), S.jaw.scale.y*FM('faceJawL'), b*FM('faceJawW')); }
    if(S.brow && S.brow.scale){ S.brow.scale.y*=FM('faceBrow'); S.brow.scale.x*=FM('faceBrowW'); }
    if(S.nose && S.nose.scale){ const n=FM('faceNose'); S.nose.scale.set(S.nose.scale.x*n, S.nose.scale.y*FM('faceNoseL'), S.nose.scale.z*n); }
    if(S.earL && S.earL.scale){ const e=FM('faceEars'); S.earL.scale.multiplyScalar(e); if(S.earR) S.earR.scale.multiplyScalar(e); }
    if(S.eyeL && S.eyeL.scale){ const e=FM('faceEye'); S.eyeL.scale.multiplyScalar(e); if(S.eyeR) S.eyeR.scale.multiplyScalar(e); }
    if(S.mouth && S.mouth.scale){ S.mouth.scale.x *= FM('faceMouthW'); S.mouth.scale.z *= FM('faceLips'); }
    const setCol=(mesh,c)=>{ if(mesh&&mesh.material&&c!=null){ try{ mesh.material.color.setHex(c); }catch(e){} } };
    if(sp.skin!=null) setCol(S.head, sp.skin);                 // skin == muscle material (whole body)
    const trunkC=(sp.trunk!=null?sp.trunk:sp.col); if(trunkC!=null) setCol(S.trunks, trunkC);
    const bandC=(sp.band!=null?sp.band:sp.accent);  if(bandC!=null)  setCol(S.band,  bandC);
    const gloveC=(sp.glove!=null?sp.glove:sp.accent); if(gloveC!=null) setCol(S.gloveL, gloveC);
    if(sp.boot!=null) setCol(S.bootL, sp.boot);
    if(sp.hair!=null) setCol(S.hair, sp.hair);
    if(sp.eye!=null && S.eyeL){ try{ window.__paintEye(S.eyeL, sp.eye); if(S.eyeR) window.__paintEye(S.eyeR, sp.eye); }catch(e){} }
    f._specBuild=B; if(sp.name!=null) f.specName=sp.name;
    // continuous body colour now lives in vertex colours (skin + attire) — flag for repaint
    // instead of tinting the whole material (which would override the per-region attire).
    if(f._bmesh){ f._attireDirty=true; }
    // AAA path: if this fighter is an imported high-poly GLB, drive its blendshapes + bone scale
    // from the same shape state (so the creation suite / DNA sculpts the real mesh, not just the tube body).
    if(f.model && window.applyShapeMorphs) window.applyShapeMorphs(f);
  }catch(e){ console.warn('[BANNON] applyFighterSpec failed', e); }
};
window.restyleFighter = function(f){ window.applyFighterSpec(f, {}); };   // re-apply current spec+shape (live slider hook)
// starter roster / templates — distinct PROPORTIONS (shape) + builds + palettes matched to a fighting style
window.BANNON_ROSTER = [
  { name:'BANNON', style:'allrounder', build:1.00, shape:{} },                                                                          // default base
  { name:'TITAN',  style:'powerhouse', build:1.34, skin:0x9a6b46, trunk:0x222633, accent:0xc0c4cc, band:0x8890a0, boot:0x15151a, hair:0x0a0a0a, eye:0xff2200,
    shape:{ height:1.10, chest:1.35, shoulders:1.4, arms:1.3, waist:1.15, thighs:1.25, calves:1.15, armLen:1.02 } },
  { name:'VIPER',  style:'striker',    build:0.84, skin:0xc98d5a, trunk:0x102015, accent:0x33ff88, band:0x1a3326, boot:0x0d1a12, hair:0x101010, eye:0x33ff88,
    shape:{ height:1.06, legLen:1.12, armLen:1.08, chest:0.92, arms:0.9, calves:1.05, waist:0.9 } },                                     // lean, long-limbed
  { name:'GOLEM',  style:'grappler',   build:1.52, skin:0x7d7f86, trunk:0x2a1a10, accent:0xff7a1a, band:0x3a2410, boot:0x1a1208, hair:0x050505, eye:0xff7a1a,
    shape:{ height:1.18, chest:1.5, shoulders:1.55, arms:1.45, forearms:1.3, hands:1.25, waist:1.3, thighs:1.4, calves:1.25, legLen:0.96 } },// giant
  { name:'RONIN',  style:'technical',  build:0.96, skin:0xd9b487, trunk:0x301015, accent:0xff3355, band:0x33121a, boot:0x1a0d10, hair:0x18120c, eye:0xffd9a8,
    shape:{ height:1.0, armLen:1.03, legLen:1.03 } },
  { name:'ZEPHYR', style:'capoeira',   build:0.90, skin:0x6b4a2e, trunk:0x152030, accent:0x44aaff, band:0x1a2633, boot:0x0d1420, hair:0x0a0a0a, eye:0x44aaff,
    shape:{ height:1.04, legLen:1.16, thighs:1.1, calves:1.12, arms:0.88, chest:0.9 } }                                                  // dancer's legs
];
window.applyTemplate = function(f, t){ if(!f||!t) return; f.shape = Object.assign({}, t.shape||{}); window.applyFighterSpec(f, t); };

// ============================================================================
// BANNON DNA — the CAW "DNA payload" schema + save/load (owner's runtime-CAW
// architecture). A character is NOT saved as a 3D file — it is a lightweight JSON
// RECIPE that reshapes a base mesh at spawn: morph slider values + proportion
// (bone-scale) values + palette/attire/identity. This is ENGINE-AGNOSTIC — the same
// schema that drives the procedural body today maps 1:1 onto a base GLB tomorrow
// (shape morph keys -> mesh.morphTargetInfluences, proportion keys ->
// skeleton.bones[i].scale, colours -> the OffscreenCanvas texture composite). It is
// the exact contract the UE5/Unity port consumes. See docs/DNA_SCHEMA.md.
window.BANNON_DNA = (function(){
  const V = 1;
  // Which f.shape keys are PROPORTION/bone-length (map to bone.scale in a rigged
  // mesh) vs everything else = MASS/FACE morphs (map to morphTargetInfluences).
  const BONE_KEYS = ['height','armLen','legLen','torsoLen'];
  const _clone = (o)=>{ const r={}; if(o) for(const k in o){ const v=o[k]; if(typeof v==='number'||typeof v==='string'||typeof v==='boolean') r[k]=v; } return r; };

  // capture(f) -> the DNA recipe (deep, value-only clone; no live refs/3D data)
  function capture(f){
    if(!f) return null;
    const sp=_clone(f.spec);
    const shape=_clone(f.shape);
    const boneScale={}, morphs={};
    for(const k in shape){ if(BONE_KEYS.indexOf(k)>=0) boneScale[k]=shape[k]; else morphs[k]=shape[k]; }
    return {
      v:V,
      name:(f.specName||sp.name||(f.opts&&f.opts.name)||'FIGHTER'),
      base:(shape.fem!=null && +shape.fem>0.5)?'female':'male',   // which base mesh the recipe reshapes
      shape:shape,              // full morph state (procedural body reads this directly)
      morphs:morphs,            // GLB path: -> mesh.morphTargetInfluences (mass + face)
      boneScale:boneScale,      // GLB path: -> skeleton.bones[i].scale (length/proportion)
      spec:sp,                  // palette + attireStyle + hairStyle + ink + style + name
      // v157 IMPORT->TEMPLATE: the bound model rides in the recipe (URL only, never mesh data).
      // idb: URLs persist via the BLIB IndexedDB library on this device; assets/ + embedded: travel anywhere.
      model:(f.modelUrl?{url:f.modelUrl}:undefined),
      // v161e GNM FACE: the scan-grade face recipe (38 morph influences from the FACE LAB) rides in
      // the DNA — engine-agnostic (maps 1:1 onto gnm_head.glb morphTargetInfluences in any engine).
      gnmFace:(function(){ try{ const nm=(f.specName||(f.opts&&f.opts.name)||'').toUpperCase();
        return (window.BANNON_GNM_FACE&&window.BANNON_GNM_FACE.facesFor)?(window.BANNON_GNM_FACE.facesFor(nm)||undefined):undefined; }catch(e){ return undefined; } })()
    };
  }
  // apply(f, dna) -> reshape a live fighter from a recipe (procedural body today)
  function apply(f, dna){
    if(!f||!dna) return false;
    try{
      f.shape = Object.assign({}, dna.shape || Object.assign({}, dna.boneScale, dna.morphs));
      f._shapeAuto=false;   // user-applied DNA is user-authored (deform fix)
      const sp = Object.assign({}, dna.spec||{}); if(dna.name && sp.name==null) sp.name=dna.name;
      if(window.applyFighterSpec) window.applyFighterSpec(f, sp); else f.spec=sp;
      // repaint hairstyle + two-tone gradient (applyFighterSpec owns colours, not the hair mesh)
      if(window.applyHair && (sp.hairStyle||sp.hair2!=null)) window.applyHair(f, sp.hairStyle||f._hairStyle||'SHORT', (sp.hair!=null?sp.hair:undefined));
      if(dna.name){ f.specName=dna.name; }
      // v157 IMPORT->TEMPLATE: recipes that carry a model REBIND it (auto-rig path handles the rest),
      // so a saved import template restores as a complete character, not just sliders.
      try{
        if(dna.model && dna.model.url && f.modelUrl!==dna.model.url && typeof loadFighterModel==='function' && typeof fighters!=='undefined' && fighters){
          var _sd=(fighters[0]===f)?'p1':(fighters[1]===f)?'p2':null;
          if(_sd) loadFighterModel(_sd, dna.model.url, dna.name||'model');
        }
      }catch(_e){}
      // v161e GNM FACE round-trip: a recipe carrying a face restores it into the FACE LAB store,
      // keyed to the recipe's name — the face travels with the DNA across devices/engines.
      if(dna.gnmFace){ try{ const _fk='bannon_gnm_faces'; const _fm=JSON.parse(localStorage.getItem(_fk)||'{}');
        _fm[String(dna.name||'FIGHTER').toUpperCase()]=dna.gnmFace; localStorage.setItem(_fk, JSON.stringify(_fm)); }catch(_e2){} }
      return true;
    }catch(e){ console.warn('[BANNON_DNA] apply failed', e); return false; }
  }
  function exportJSON(f){ try{ return JSON.stringify(capture(f)); }catch(e){ return null; } }
  function importJSON(f, json){ try{ return apply(f, (typeof json==='string')?JSON.parse(json):json); }catch(e){ console.warn('[BANNON_DNA] import parse failed', e); return false; } }

  // localStorage persistence — a named DNA library, tiny (recipes, not meshes)
  const STORE='bannonDNA';
  function _db(){ try{ return JSON.parse(localStorage.getItem(STORE)||'{}')||{}; }catch(e){ return {}; } }
  function _write(db){ try{ localStorage.setItem(STORE, JSON.stringify(db)); }catch(e){} }
  function save(name, f){ if(!name||!f) return false; const db=_db(); db[name.toUpperCase()]=capture(f); _write(db); return true; }
  // v157 IMPORT->TEMPLATE: called by the device-import flow after a successful bind — every imported
  // model instantly becomes a persistent, named CAW starter template (WWE-2K "create from a base").
  window.__importAsTemplate = function(side, name){ try{
    var f=(typeof fighterFor==='function')?fighterFor(side):null; if(!f||!name) return false;
    var key=('IMPORT '+name).toUpperCase();
    save(key, f);
    if(window.toast) window.toast('★ Saved as CAW template: '+key); else console.log('[DNA] import template saved:',key);
    return true;
  }catch(e){ return false; } };
  function load(name, f){ const db=_db(); const dna=db[(name||'').toUpperCase()]; if(!dna) return false; return f?apply(f,dna):dna; }
  function list(){ return Object.keys(_db()); }
  function remove(name){ const db=_db(); delete db[(name||'').toUpperCase()]; _write(db); }

  try{ if(window.MANIFESTO&&window.MANIFESTO.register) window.MANIFESTO.register({ key:'caw.dna', kind:'creation',
    summary:'DNA-payload CAW: a character saves as a lightweight JSON recipe (morph sliders + bone-scale + palette/attire), engine-agnostic — reshapes the procedural body today and maps 1:1 onto a base GLB (morphTargetInfluences + bone.scale + texture composite) for the AAA/native-engine path',
    call:'window.BANNON_DNA.capture/apply/save/load/export/import' }); }catch(_){}
  return { V, BONE_KEYS, capture, apply, export:exportJSON, import:importJSON, save, load, list, remove };
})();

// Archetype physique presets (same shape-space as BANNON_ROSTER) so every
// character — including the new canon cast that has no hand-authored template —
// gets a distinct silhouette instead of the one default body in different colours.
window.ARCHE_SHAPE = {
  powerhouse:{ build:1.40, shape:{ height:1.12, chest:1.42, shoulders:1.50, arms:1.32, forearms:1.20, hands:1.12, waist:1.06, thighs:1.32, calves:1.20, neck:1.30 } },
  brawler:   { build:1.20, shape:{ height:1.05, chest:1.24, shoulders:1.32, arms:1.20, forearms:1.12, waist:0.98, thighs:1.14, calves:1.06, neck:1.18 } },
  technician:{ build:1.02, shape:{ height:1.02, chest:1.06, shoulders:1.16, arms:1.02, waist:0.86, thighs:1.04, calves:1.00 } },
  highFlyer: { build:0.90, shape:{ height:1.00, legLen:1.12, chest:0.98, shoulders:1.06, arms:0.94, waist:0.80, thighs:1.00, calves:1.12 } },
  enigma:    { build:1.10, shape:{ height:1.04, chest:1.14, shoulders:1.22, arms:1.08, waist:0.88, thighs:1.10, calves:1.05, neck:1.12 } },
  freeAgent: { build:1.08, shape:{ height:1.00, chest:1.14, shoulders:1.22, arms:1.08, waist:0.85, thighs:1.08, calves:1.04 } }
};

// applyForgeMorphs — make a fighter's body actually reflect who they are. Routes
// through the proven applyTemplate/applyFighterSpec path (so physics/hit-detection
// stay intact). Priority: (1) a character forged in the creative suite gets its
// real morph sliders; (2) a hand-authored BANNON_ROSTER template (GOLEM the giant,
// TITAN the powerhouse, etc.); (3) an archetype-derived physique for everyone else.
window.applyForgeMorphs = function(f){
  if(!f || !window.applyFighterSpec) return;
  const key = (typeof vlook==='function' ? vlook(f) : (f.opts&&f.opts.name)||'BANNON').toUpperCase();
  // 1) forged character from the creative suite
  let forged=null; try{ forged=(window.__FORGED_CACHE||[]).find(c=>(c.id||c.displayName||'').toUpperCase()===key); }catch(_){}
  if(forged && forged.rawShape){
    // A character built in the CAW: replay its EXACT shape + spec so it looks in
    // a match precisely as it did in the editor (body morph, face sculpt, colors).
    try{ f.shape = Object.assign({}, forged.rawShape); window.applyFighterSpec(f, forged.rawSpec||{}); }catch(_){}
    if(forged.rawSpec && forged.rawSpec.style){ try{ f.style = forged.rawSpec.style; }catch(_){} }
    f._forgedLook=true; return;
  }
  if(forged){
    const b=forged.body||{}, sk=forged.skin||{}, at=forged.attire||{}, ec=forged.engineConfig||{};
    const m=(v,d)=>(v!=null?v:d), musc=m(b.muscularity,0.5), fat=m(b.bodyFat,0.4);
    const t={
      build: 0.85 + musc*0.6 + m(b.mass,0.5)*0.2,
      skin:  (sk.baseColor!=null?sk.baseColor:undefined),
      trunk: (at.primaryColor!=null?at.primaryColor:undefined),
      accent:(at.accentColor!=null?at.accentColor:undefined),
      shape:{
        height: 0.96 + m(b.height,0.5)*0.28,
        chest: 1.12*m(b.chest,1)*(0.9+musc*0.4), shoulders: 1.20*m(b.shoulders,1)*(0.9+musc*0.45),
        arms: 1.05*m(b.arms,1)*(0.9+musc*0.4), forearms: m(b.forearms,1),
        waist: 0.86*m(b.waist,1)*(0.92+fat*0.5), thighs: 1.06*m(b.thighs,1)*(0.9+musc*0.35),
        calves: m(b.calves,1), neck: m(b.neck,1)*(0.95+musc*0.3),
        head: (ec.facialMorphs&&ec.facialMorphs.headScale?ec.facialMorphs.headScale*0.7:0.70)
      }
    };
    window.applyTemplate(f, t); f._forgedLook=true; return;
  }
  // 2) hand-authored roster template
  let tpl=null; try{ tpl=(window.BANNON_ROSTER||[]).find(r=>r.name===key); }catch(_){}
  if(tpl){ window.applyTemplate(f, tpl); f._shapeAuto=true; return; }
  // 3) archetype-derived physique for the rest (new canon characters)
  const meta=(window.CHAR_META&&window.CHAR_META[key])||{};
  const a=window.ARCHE_SHAPE[meta.archetype||'freeAgent']||window.ARCHE_SHAPE.freeAgent;
  window.applyTemplate(f, Object.assign({}, a, { skin: meta.skin, trunk: meta.col, accent: meta.accent }));
  // _shapeAuto (deform fix): this shape was assigned automatically, not authored
  // for this model's mesh — the GLB sculpt + bone-scale paths skip it.
  f._shapeAuto=true;
};

// ── ATTIRE SYSTEM ───────────────────────────────────────────────────────────
// Clothing variety so fighters aren't all in the same trunks. The muscle masses
// share ONE skin material, so to "dress" a limb/torso we swap those segs onto a
// per-fighter CLONED fabric material (the covered parts read as cloth, the rest
// stay skin). A second fabric material gives 2-tone outfits. Reversible: any seg
// not covered by the chosen style is restored to the skin material.
window.ATTIRE_SEGS = {
  legsUpper:['thighL','thighR','kneeL','kneeR'],
  legsLower:['shinL','shinR','calfL','calfR','ankleL','ankleR'],
  torso:['torso','abdomen','pecL','pecR','abs','lat','traps'],
  arms:['uArmL','uArmR','bicepL','bicepR','fArmL','fArmR'],
  head:['head','jaw','brow','nose']
};
// Each style = which regions are primary fabric / which are secondary (2-tone).
window.ATTIRE_STYLES = {
  TRUNKS:      { primary:[],                              secondary:[] },                 // bare — classic trunks only
  MMA_SHORTS:  { primary:['legsUpper'],                   secondary:[] },                 // shorts to the knee
  CARGO_PANTS: { primary:['legsUpper','legsLower'],       secondary:[] },                 // full pants, bare top
  LONG_TIGHTS: { primary:['legsUpper','legsLower'],       secondary:[] },                 // full-length tights
  TIGHTS_2TONE:{ primary:['legsUpper'],                   secondary:['legsLower'] },       // 2-tone tights (thigh/shin split)
  VEST:        { primary:['torso'],                       secondary:[] },                 // bare arms, vest/tank top
  RASHGUARD:   { primary:['torso','arms'],                secondary:[] },                 // MMA rashguard (alias of long-sleeve, distinct name)
  SINGLET:     { primary:['torso','legsUpper'],           secondary:[] },                 // torso + upper-leg suit
  SINGLET_2TONE:{primary:['torso'],                       secondary:['legsUpper','legsLower'] }, // amateur singlet, 2-tone tights
  LONG_SLEEVE: { primary:['torso','arms'],                secondary:[] },                 // long-sleeve shirt
  JACKET:      { primary:['torso','arms'],                secondary:['legsUpper','legsLower'] }, // jacket over pants (2-tone)
  STREETWEAR:  { primary:['torso','arms'],                secondary:['legsUpper','legsLower'] }, // shirt + pants (2-tone)
  GI:          { primary:['torso','arms','legsUpper'],    secondary:['legsLower'] },       // martial-arts gi (jacket + pants)
  BODYSUIT:    { primary:['torso','arms','legsUpper','legsLower'], secondary:[] },         // full luchador suit
  BODYSUIT_2TONE:{primary:['torso','legsUpper'],          secondary:['arms','legsLower'] },// 2-tone full suit
  MASKED_VEST: { primary:['torso'],                       secondary:['head'] },            // vest + mask
  MASKED_SUIT: { primary:['torso','arms','legsUpper','legsLower'], secondary:['head'] }    // suit + mask (head = accent)
};
window.ATTIRE_LIST = Object.keys(window.ATTIRE_STYLES);

window.applyAttire = function(f, style, primaryColor, secondaryColor){
  if(!f || !f.seg || typeof THREE==='undefined') return;
  const S=f.seg, skin=f.skinMat;
  if(!skin) return;
  try{
    // lazily create this fighter's two fabric materials (cloned off the trunks look)
    if(!f._fabricA){ f._fabricA = (S.trunks&&S.trunks.material&&S.trunks.material.clone)? S.trunks.material.clone() : new THREE.MeshStandardMaterial({roughness:0.62, metalness:0.04}); }
    if(!f._fabricB){ f._fabricB = f._fabricA.clone(); }
    if(primaryColor!=null){ try{ f._fabricA.color.setHex(primaryColor); }catch(_){ } }
    if(secondaryColor!=null){ try{ f._fabricB.color.setHex(secondaryColor); }catch(_){ } }
    const cfg = window.ATTIRE_STYLES[style] || window.ATTIRE_STYLES.TRUNKS;
    const primSet=new Set(), secSet=new Set();
    (cfg.primary||[]).forEach(r=> (window.ATTIRE_SEGS[r]||[]).forEach(s=>primSet.add(s)));
    (cfg.secondary||[]).forEach(r=> (window.ATTIRE_SEGS[r]||[]).forEach(s=>secSet.add(s)));
    // every clothing-capable seg: assign fabric if covered, else restore to skin
    Object.keys(window.ATTIRE_SEGS).forEach(function(region){
      window.ATTIRE_SEGS[region].forEach(function(name){
        const m=S[name]; if(!m) return;
        if(primSet.has(name)) m.material=f._fabricA;
        else if(secSet.has(name)) m.material=f._fabricB;
        else if(m.material===f._fabricA || m.material===f._fabricB) m.material=skin;   // only un-dress what WE dressed (don't clobber eyes/hair)
      });
    });
    f._attireStyle = style;
    f._attireDirty = true;   // repaint the continuous body's vertex colours to match
  }catch(_){ }
};

// ── HAIRSTYLE SYSTEM ────────────────────────────────────────────────────────
// The hair is a sphere over the skull (kept visible over the continuous body).
// Reshaping its scale + visibility gives distinct silhouettes — bald, buzz, afro,
// mohawk, long, etc. applyFighterSpec no longer touches hair scale, so these stick.
window.HAIRSTYLES = {
  BALD:    { vis:false, s:[1,1,1] },
  BUZZ:    { vis:true,  s:[1.02,0.48,1.02] },
  FADE:    { vis:true,  s:[1.0,0.6,1.0] },
  CREW:    { vis:true,  s:[1.0,0.68,1.0] },
  SHORT:   { vis:true,  s:[1.06,0.8,1.06] },
  CAESAR:  { vis:true,  s:[1.1,0.74,1.1] },
  FLATTOP: { vis:true,  s:[1.06,1.0,1.04] },
  SLICKBACK:{vis:true,  s:[1.0,0.82,1.12] },
  POMPADOUR:{vis:true,  s:[1.0,1.05,0.92] },
  SPIKY:   { vis:true,  s:[1.08,1.12,1.08] },
  CURLY:   { vis:true,  s:[1.28,1.16,1.28] },
  AFRO:    { vis:true,  s:[1.42,1.34,1.42] },
  MOHAWK:  { vis:true,  s:[0.4,1.45,1.18] },
  TOPKNOT: { vis:true,  s:[0.82,1.12,0.82] },
  MANBUN:  { vis:true,  s:[0.9,1.06,0.95] },
  PONYTAIL:{ vis:true,  s:[0.92,1.1,1.05] },
  CORNROWS:{ vis:true,  s:[1.06,0.62,1.08] },
  LONG:    { vis:true,  s:[1.14,1.22,1.2] },
  DREADS:  { vis:true,  s:[1.2,1.3,1.2] },
  // added set
  HIGH_TOP:  { vis:true, s:[1.05,1.4,1.02] },   // tall flat-top box
  WAVES:     { vis:true, s:[1.04,0.54,1.04] },  // short tight waves
  TWISTS:    { vis:true, s:[1.22,1.18,1.22] },  // voluminous twist-out
  BRAIDS:    { vis:true, s:[0.95,1.06,1.2] },   // back-swept braids
  FROHAWK:   { vis:true, s:[0.56,1.5,1.24] },   // afro-mohawk
  TAPER:     { vis:true, s:[1.02,0.86,1.06] },  // taper fade, fuller top
  BOWL:      { vis:true, s:[1.18,0.96,1.18] },  // rounded bowl
  SHAGGY:    { vis:true, s:[1.2,1.06,1.16] },   // messy medium
  UNDERCUT:  { vis:true, s:[0.86,1.16,1.06] },  // long top, shaved sides
  QUIFF:     { vis:true, s:[1.0,1.12,0.94] },   // front volume
  LOCS_HIGH: { vis:true, s:[1.1,1.36,1.1] },    // piled high locs
  WIDOWS_PEAK:{vis:true, s:[0.98,0.82,1.1] }    // slicked, pointed hairline
};
window.HAIR_LIST = Object.keys(window.HAIRSTYLES);
window.applyHair = function(f, style, hairColor){
  if(!f || !f.seg || !f.seg.hair) return;
  const h = window.HAIRSTYLES[style] || window.HAIRSTYLES.SHORT;
  const hm = f.seg.hair;
  hm.visible = h.vis !== false;
  hm.scale.set(h.s[0]*0.95, h.s[1]*0.95, h.s[2]*0.95);   // ~skull-hugging base
  if(hairColor!=null && hm.material){ try{ hm.material.color.setHex(hairColor); }catch(_){ } }
  f._hairStyle = style;
  // TWO-TONE HAIR (WWE-2K26 parity): a second colour blended root->tip via vertex colours, with a
  // blend POINT (0..1 along the hair height) and SHARPNESS. Reads f.spec so no caller needs updating;
  // when spec.hair2 is unset the hair stays the single base colour (material.vertexColors off).
  try{
    const sp = f.spec||{};
    const g = hm.geometry;
    if(sp.hair2!=null && g && g.attributes && g.attributes.position && typeof THREE!=='undefined'){
      const pos = g.attributes.position, n = pos.count;
      if(!g.boundingBox) g.computeBoundingBox();
      const minY = g.boundingBox.min.y, maxY = g.boundingBox.max.y, span = (maxY-minY)||1;
      const cRoot = new THREE.Color(hairColor!=null?hairColor:0x222222);
      const cTip  = new THREE.Color(sp.hair2);
      const blend = (sp.hairBlend!=null?+sp.hairBlend:0.55);        // where roots give way to tips
      const sharp = (sp.hairSharp!=null?+sp.hairSharp:0.25);        // transition width (small = sharp)
      const cols = new Float32Array(n*3), tmp = new THREE.Color();
      for(let i=0;i<n;i++){
        const t=(pos.getY(i)-minY)/span;                           // 0 root .. 1 tip
        const w=Math.max(0,Math.min(1,(t-(blend-sharp))/(2*sharp||0.001)));  // smooth ramp across the blend band
        tmp.copy(cRoot).lerp(cTip, w*w*(3-2*w));                   // smoothstep
        cols[i*3]=tmp.r; cols[i*3+1]=tmp.g; cols[i*3+2]=tmp.b;
      }
      g.setAttribute('color', new THREE.BufferAttribute(cols,3));
      if(hm.material){ hm.material.vertexColors=true; hm.material.needsUpdate=true; }
    } else if(hm.material && hm.material.vertexColors){            // hair2 cleared -> back to single tone
      hm.material.vertexColors=false; hm.material.needsUpdate=true;
      if(g && g.attributes && g.attributes.color) g.deleteAttribute('color');
    }
  }catch(_){ }
};
// Per-character hairstyles so the roster reads distinctly; archetype fallback for the rest.
window.CHAR_HAIR = {
  BANNON:'SHORT', VIPER:'FADE', KAGE:'TOPKNOT', BRUTUS:'BALD', ZEPHYR:'AFRO', MORTUS:'LONG',
  TITAN:'FADE', GOLEM:'BALD', RONIN:'TOPKNOT', CAIN_ELIAS:'LONG', ATLAS_VANCE:'CAESAR',
  STICK_UP:'DREADS', FINXSSE:'AFRO', RED_CLOUD:'LONG', CASSIAN_THORNE:'POMPADOUR',
  SOMBRA_NEGRA:'BUZZ', MAIME:'LONG', QUEEN_TYNESHIA:'LONG', KARMA:'PONYTAIL'
};
window.hairFor = function(name){
  const k=String(name||'').toUpperCase();
  if(window.CHAR_HAIR[k]) return window.CHAR_HAIR[k];
  const meta=(window.CHAR_META&&window.CHAR_META[k])||{};
  return ({powerhouse:'BALD',brawler:'FADE',technician:'CAESAR',highFlyer:'AFRO',enigma:'LONG',freeAgent:'SHORT'})[meta.archetype||'freeAgent']||'SHORT';
};

// Signature ink/scars per character so the roster reads lived-in, not blank.
window.CHAR_INK = {
  BANNON:{tattoo:'RIGHT_SLEEVE'}, MAIME:{tattoo:'FULL',scar:'FACE'},   // Maime: covered + scarred, unhinged
  STICK_UP:{tattoo:'SLEEVES'}, FINXSSE:{tattoo:'LEFT_SLEEVE'}, CAIN_ELIAS:{tattoo:'CHEST_BACK',scar:'BACK'},
  SOMBRA_NEGRA:{tattoo:'BACK'}, RONIN:{tattoo:'HALF_SLEEVE'}, BRUTUS:{scar:'CHEST'}, GOLEM:{scar:'BODY'},
  TITAN:{tattoo:'CHEST'}, ATLAS_VANCE:{tattoo:'NECK'}
};

// ── BODY COMPOSITION — every fighter a distinct real body type, not all shredded.
// musc = muscle definition, fat = soft mass (rounds the body, hides abs),
// fem = female shaping (0 male .. 1 female). Mix freely for infinite body types.
window.CHAR_BODY = {
  BANNON:{musc:0.72,fat:0.18}, VIPER:{musc:0.6,fat:0.14}, KAGE:{musc:0.55,fat:0.12},
  BRUTUS:{musc:0.55,fat:0.44},                 // beefy bruiser — soft power, not cut
  ZEPHYR:{musc:0.5,fat:0.14}, MORTUS:{musc:0.62,fat:0.3},
  TITAN:{musc:0.7,fat:0.3},                     // big and muscular
  GOLEM:{musc:0.42,fat:0.52},                   // massive soft colossus
  RONIN:{musc:0.6,fat:0.2},
  CAIN_ELIAS:{musc:0.76,fat:0.22}, ATLAS_VANCE:{musc:0.66,fat:0.2}, STICK_UP:{musc:0.55,fat:0.26},
  FINXSSE:{musc:0.72,fat:0.1},                  // ripped high-flyer
  RED_CLOUD:{musc:0.6,fat:0.36},                // big-bodied
  CASSIAN_THORNE:{musc:0.8,fat:0.12},           // flawless physique
  SOMBRA_NEGRA:{musc:0.62,fat:0.15},
  MAIME:{musc:0.72,fat:0.14},                   // Bannon's unhinged alter-ego — harder, leaner version of the same frame
  QUEEN_TYNESHIA:{musc:0.5,fat:0.28,fem:1,hips:1.4,glutes:1.55,waist:0.78},  // curvy powerful queen — small waist, big hips/seat
  KARMA:{musc:0.58,fat:0.16,fem:1,hips:1.18,glutes:1.28,waist:0.82}          // lean athletic female (distinct from Tyneshia)
};
// ALT ATTIRES — a character can be played in a different character's LOOK while
// keeping their own moves (canon: Bannon can wear the "Maime" unhinged alter-ego
// look). Maime also remains a standalone selectable character with his own moves.
window.CHAR_ALTS = {
  // Heavyweight is a GLB attire (see CHAR_ALT_MODELS.BANNON) — kept out of here so it's not double-listed.
  BANNON: [ { id:'MAIME', label:'Maime · Unhinged' } ],
  // Stick-Up's civilian/human persona — the man (Andrew Curtis) beneath the government "Cyborg Stick-Up"
  // weapon. Same fighter, unmasked human look (canon: Book 2 origin before the Cyborg Project).
  STICK_UP: [ { id:'ANDREW_CURTIS', label:'Andrew Curtis · Human' } ]
};
// GLB ALTERNATE ATTIRES (attire 2, 3, …) — the owner's banked per-character attire GLBs, wired as
// selectable looks. Picking one loads that GLB (real 3D attire), not a procedural recolor. id = the
// model basename under assets/models/, label = the display name.
window.CHAR_ALT_MODELS = {
  // BANNON body-type alt attire (SAME character). LABEL FIX (owner): the "BANNON_muscular" GLB is
  // actually the FAT/heavier body — labeled HEAVYWEIGHT. The DEFAULT BANNON.glb (lean) is the true
  // MUSCULAR build, so it stays the default. The floating mini-model + bust satellites Tripo baked
  // into the GLB were STRIPPED (tools/model_diag/strip_satellites.cjs keeps the largest welded
  // component, preserving the 16-bone skin + texture); this now loads the clean single body.
  BANNON:          [ {id:'BANNON_HEAVYWEIGHT',label:'Heavyweight',url:'assets/models/BANNON_muscular_skinned.glb'}, {id:'BANNON_entrance1',label:'Muscular',url:'assets/models/BANNON_muscular_skinned.glb'}, {id:'BANNON_ring2',label:'Repaired',url:'assets/models/BANNON_repaired.glb'}, {id:'BANNON_entrance2',label:'Muscular Rig28',url:'assets/models/BANNON_muscular_rig28.glb'}],
  // JAGER — owner supplied the CLEAN-SHAVEN body as his DEFAULT after flagging that the first
  // model's beard was far thicker than his. The bearded one is kept as an attire rather than
  // deleted (owner LAW: never drop generated content), and it also measures worse: skinqa 0.1361
  // FAIL against the no-beard body's 0.1133 WEAK, same donor rig, same pipeline.
  // JAGER casual/manager/street attire — trench coat, shaved. The owner uploaded it as a SEPARATE
  // body rather than a costume swap, so it is an alt MODEL, not a tint.
  JAGER:           [ {id:'JAGER_beard',label:'Bearded',url:'assets/models/JAGER_beard_repaired.glb'}, {id:'JAGER_coat',label:'Street / Manager',url:'assets/models/JAGER_coat.glb'}, {id:'JAGER_entrance1',label:'Trench Coat',url:'assets/characters/jager/jager_attire03.glb'}, {id:'JAGER_ring2',label:'No Beard',url:'assets/characters/jager/jager_attire02.glb'}, {id:'JAGER_legacy',label:'Jager (Legacy)',url:'assets/models/JAGER.glb'}],
  CAIN_ELIAS:      [ {id:'CAIN_ELIAS_ring',label:'Ring Gear',url:'assets/models/CAIN_ELIAS_ring_repaired.glb'}, {id:'CAIN_ELIAS_snakeskin',label:'Snakeskin',url:'assets/models/CAIN_ELIAS_snakeskin_repaired.glb'}, {id:'CAIN_ELIAS_godwithin',label:'God Within',url:'assets/models/CAIN_ELIAS_godwithin_repaired.glb'}, {id:'CAIN_ELIAS_entrance1',label:'Ring / Entrance Gear',url:'assets/characters/cain_elias/cain_elias_attire03.glb'}, {id:'CAIN_ELIAS_ring2',label:'Snakeskin',url:'assets/characters/cain_elias/cain_elias_attire04.glb'}, {id:'CAIN_ELIAS_entrance2',label:'God Within',url:'assets/characters/cain_elias/cain_elias_attire05.glb'}, {id:'CAIN_ELIAS_legacy',label:'Wrestling Gear (Legacy)',url:'assets/models/CAIN_ELIAS_gear_repaired.glb'}],
  CIPHER:          [ {id:'CIPHER_minion',label:'Minion',url:'assets/models/CIPHER_minion_repaired.glb'}, {id:'CIPHER_feral',label:'Feral',url:'assets/models/CIPHER_feral_v2.glb'} ],
  CODY:            [ {id:'CODY_sober',label:'Sober',url:'assets/models/CODY_sober_repaired.glb'}, {id:'CODY_stressed',label:'Stressed',url:'assets/models/CODY_stressed_repaired.glb'} ],
  EDWIN_KENNEDY:   [ {id:'EDWIN_KENNEDY_unchained',label:'Unchained',url:'assets/models/EDWIN_KENNEDY_unchained_v2.glb'}, {id:'EDWIN_KENNEDY_entrance1',label:'Unchained',url:'assets/characters/edwin_kennedy/edwin_kennedy_attire01.glb'}, {id:'EDWIN_KENNEDY_legacy',label:'Mustached Mogul (Legacy)',url:'assets/models/EDWIN_KENNEDY_repaired.glb'}],
  MASTER_SENSEI:   [ {id:'MASTER_SENSEI_rose',label:'Rose',url:'assets/models/MASTER_SENSEI_rose_repaired.glb'}, {id:'MASTER_SENSEI_legacy',label:'Sauce (Legacy)',url:'assets/models/MASTER_SENSEI_repaired.glb'}],
  ONYX:            [ {id:'ONYX_corset',label:'Corset',url:'assets/models/ONYX_corset_repaired.glb'}, {id:'ONYX_straightjacket',label:'Straightjacket',url:'assets/models/ONYX_straightjacket_repaired.glb'}, {id:'ONYX_street',label:'Street',url:'assets/models/ONYX_street_repaired.glb'} ],
  PABLO:           [ {id:'PABLO_goldenbull',label:'Golden Bull',url:'assets/models/PABLO_goldenbull_repaired.glb'}, {id:'PABLO_blackreign',label:'Black Reign',url:'assets/models/PABLO_blackreign_repaired.glb'}, {id:'PABLO_entrance1',label:'Black Reign',url:'assets/characters/pablo/pablo_attire02.glb'}, {id:'PABLO_legacy',label:'Minotaur (Legacy)',url:'assets/models/PABLO_repaired.glb'}],
  STATIC:          [ {id:'STATIC_alt',label:'Attire 2',url:'assets/models/STATIC_alt_repaired.glb'} ],
  TITAN:           [ {id:'TITAN_unmasked',label:'Unmasked',url:'assets/models/TITAN_unmasked_repaired.glb'}, {id:'TITAN_white',label:'White',url:'assets/models/TITAN_white_v2.glb'}, {id:'TITAN_entrance1',label:'White Mask',url:'assets/characters/titan/titan_attire02.glb'}, {id:'TITAN_ring2',label:'Legacy',url:'assets/models/TITAN.glb'}, {id:'TITAN_entrance2',label:'Legacy White Mask',url:'assets/models/TITAN_white.glb'}, {id:'TITAN_legacy',label:'Titan (Legacy)',url:'assets/models/TITAN_v2.glb'} ],
  TRIPLE_XXX:      [ {id:'TRIPLE_XXX_trunks',label:'Trunks',url:'assets/models/TRIPLE_XXX_trunks_repaired.glb'}, {id:'TRIPLE_XXX_tights',label:'Tights',url:'assets/models/TRIPLE_XXX_tights_repaired.glb'}, {id:'TRIPLE_XXX_suit',label:'Suit',url:'assets/models/TRIPLE_XXX_suit_repaired.glb'} ],
  TYNESHIA:        [ {id:'TYNESHIA_street',label:'Street',url:'assets/models/TYNESHIA_street_repaired.glb'} ],
  WRECK_PATTERSON: [ {id:'WRECK_PATTERSON_attire2',label:'Attire 2',url:'assets/models/WRECK_PATTERSON_attire2_repaired.glb'}, {id:'WRECK_PATTERSON_attire3',label:'Attire 3',url:'assets/models/WRECK_PATTERSON_attire3_repaired.glb'}, {id:'WRECK_PATTERSON_godwithin',label:'God Within',url:'assets/models/WRECK_PATTERSON_godwithin_repaired.glb'}, {id:'WRECK_PATTERSON_entrance1',label:'God Within Demon',url:'assets/characters/wreck_patterson/wreck_patterson_attire03.glb'}, {id:'WRECK_PATTERSON_ring2',label:'Grim Reaper Tee',url:'assets/characters/wreck_patterson/wreck_patterson_attire02.glb'}, {id:'WRECK_PATTERSON_legacy',label:'Wreck Patterson (Legacy)',url:'assets/models/WRECK_PATTERSON.glb'}],
  // --- imported attires (web-upgrade models lane, 2026-11-19) — generated, see tools/models/gen_model_wiring.py ---
  TARZANIAN_DEVIL: [ {id:'TARZANIAN_DEVIL_legacy',label:'Tarzanian Devil (Legacy)',url:'assets/models/TARZANIAN_DEVIL_skinned.glb'} ],
  KIKO_TANAKA: [ {id:'KIKO_TANAKA_entrance1',label:'Unrobed / Rave',url:'assets/characters/kiko_tanaka/kiko_tanaka_attire02.glb'}, {id:'KIKO_TANAKA_ring2',label:'Robed / Hooded',url:'assets/characters/kiko_tanaka/kiko_tanaka_attire01.glb'} ],
  STICK_UP: [ {id:'STICK_UP_entrance1',label:'Mean / Robotic',url:'assets/characters/cyborg_stick_up/cyborg_stick_up_attire02.glb'}, {id:'STICK_UP_legacy',label:'Jackboy (Legacy)',url:'assets/models/STICKUP_HQ.glb'} ],
  VAIN_ABEL: [ {id:'VAIN_ABEL_entrance1',label:'Half-Mask / Horror of the Haze',url:'assets/characters/vain_abel/vain_abel_attire04.glb'}, {id:'VAIN_ABEL_ring2',label:'Attire 2',url:'assets/characters/vain_abel/vain_abel_attire02.glb'}, {id:'VAIN_ABEL_entrance2',label:'Attire 3',url:'assets/characters/vain_abel/vain_abel_attire03.glb'} ],
  PANTERA: [ {id:'PANTERA_entrance1',label:'Leo Man (Rigged)',url:'assets/characters/pantera/pantera_attire02.glb'} ],
  YUKIHYO: [ {id:'YUKIHYO_entrance1',label:'Bobcat Pride',url:'assets/characters/yukihyo/yukihyo_attire02.glb'}, {id:'YUKIHYO_ring2',label:'Tiger King',url:'assets/characters/yukihyo/yukihyo_attire03.glb'} ],
  KRONOS: [ {id:'KRONOS_entrance1',label:'TimberWolf',url:'assets/characters/kronos/kronos_attire02.glb'} ],
  MICHIKO: [ {id:'MICHIKO_entrance1',label:'Attire 2',url:'assets/characters/michiko/michiko_attire02.glb'} ],
  DOC_FRANK: [ {id:'DOC_FRANK_entrance1',label:'Post-Transform',url:'assets/characters/doc_frank/doc_frank_attire01.glb'}, {id:'DOC_FRANK_ring2',label:'Transformed',url:'assets/characters/doc_frank/doc_frank_attire03.glb'} ],
  // --- original cast attires (web-upgrade coverage lane, 2026-11-19) — generated, see tools/models/gen_model_wiring.py ---
  BRUTUS: [ {id:'BRUTUS_ring2',label:'Rigged',url:'assets/models/BRUTUS.glb'} ],
  SCOTT_HALL: [ {id:'SCOTT_HALL_entrance1',label:'Kilt',url:'assets/models/2k26/scott_hall/scott_hall_kilt.glb'}, {id:'SCOTT_HALL_ring2',label:'Lone Wolf',url:'assets/models/2k26/scott_hall/scott_hall_lone_wolf.glb'}, {id:'SCOTT_HALL_entrance2',label:'nWo',url:'assets/models/2k26/scott_hall/scott_hall_nwo.glb'} ],
  GRAVE: [ {id:'GRAVE_entrance1',label:'Street Clothes',url:'assets/models/2k20/gangrel/gangrel_gear_full.glb'} ],
  BIG_E: [ {id:'BIG_E_entrance1',label:'Outfit',url:'assets/models/2k26/big_e/big_e_outfit.glb'}, {id:'BIG_E_ring2',label:'2012',url:'assets/models/2k26/big_e/big_e_2012.glb'} ],
  CM_PUNK: [ {id:'CM_PUNK_entrance1',label:'WM42',url:'assets/models/2k26/cm_punk/cm_punk_wm42.glb'}, {id:'CM_PUNK_ring2',label:'Default Attire',url:'assets/models/2k26/cm_punk/default_attire.glb'}, {id:'CM_PUNK_entrance2',label:'WM41 2025',url:'assets/models/2k26/cm_punk/wm41_2025.glb'} ],
  RANDY_ORTON: [ {id:'RANDY_ORTON_entrance1',label:'Rated RKO',url:'assets/models/2k26/randy_orton/randy_orton_rated_rko.glb'}, {id:'RANDY_ORTON_ring2',label:'Retro Polo',url:'assets/models/2k26/randy_orton/randy_orton_retro_polo.glb'}, {id:'RANDY_ORTON_entrance2',label:'Retro Tee',url:'assets/models/2k26/randy_orton/randy_orton_retro_tee.glb'} ],
  BRON_BREAKKER: [ {id:'BRON_BREAKKER_entrance1',label:'Outfit',url:'assets/models/2k26/bron_breakker/bron_breakker_outfit.glb'} ],
  KENDAL_GREY: [ {id:'KENDAL_GREY_entrance1',label:'Outfit',url:'assets/models/2k26/kendal_grey/kendal_grey_outfit.glb'} ],
  ROMAN_REIGNS: [ {id:'ROMAN_REIGNS_entrance1',label:'WM42',url:'assets/models/2k26/roman_reigns/roman_reigns_wm42.glb'}, {id:'ROMAN_REIGNS_ring2',label:'WM41 2025',url:'assets/models/2k26/roman_reigns/wm41_2025.glb'} ],
  PAC: [ {id:'PAC_entrance1',label:'NXT Neville',url:'assets/models/2k26/pac/pac_nxt_neville.glb'}, {id:'PAC_ring2',label:'Outfit',url:'assets/models/2k26/pac/pac_26_outfit.glb'} ],
  TITUS_ONEIL: [ {id:'TITUS_ONEIL_entrance1',label:'Suit',url:'assets/models/2k26/titus_oneil/titus_oneil_suit.glb'}, {id:'TITUS_ONEIL_ring2',label:'2019',url:'assets/models/2k26/titus_oneil/titus_oneil_2019.glb'} ],
  RIC_FLAIR: [ {id:'RIC_FLAIR_entrance1',label:'Bash At The Beach 97',url:'assets/models/2k26/ric_flair/ric_flair_bash_at_the_beach_97.glb'}, {id:'RIC_FLAIR_ring2',label:'Great American Bash 97',url:'assets/models/2k26/ric_flair/ric_flair_great_american_bash_97.glb'}, {id:'RIC_FLAIR_entrance2',label:'Clash Of The Champions Xxxi',url:'assets/models/2k26/ric_flair/ric_flair_clash_of_the_champions_xxxi.glb'} ],
  CACTUS_JACK: [ {id:'CACTUS_JACK_entrance1',label:'No Way Out',url:'assets/models/2k26/cactus_jack/cactus_jack_nowayout.glb'}, {id:'CACTUS_JACK_ring2',label:'Classic - Icon Mangle',url:'assets/models/2k26/cactus_jack/cactus_jack_classic.glb'}, {id:'CACTUS_JACK_entrance2',label:'Alternate - Icon Mangle',url:'assets/models/2k26/cactus_jack/cactus_jack_alternate.glb'} ],
  STING: [ {id:'STING_entrance1',label:'vs Thomas Rich 1991',url:'assets/models/2k26/sting/sting_vs_rich91.glb'}, {id:'STING_ring2',label:'Clash of the Champions XV',url:'assets/models/2k26/sting/sting_cotc_xv.glb'}, {id:'STING_entrance2',label:'NJPW vs Rick Rude',url:'assets/models/2k26/sting/sting_njpw_rude.glb'} ],
  OSPREAY: [ {id:'OSPREAY_entrance1',label:'White & Purple',url:'assets/models/2k19/osprey/osprey_white_purple.glb'}, {id:'OSPREAY_ring2',label:'Entrance — Red & Black',url:'assets/models/2k19/osprey/osprey_entrance_rb.glb'}, {id:'OSPREAY_entrance2',label:'Entrance — White & Purple',url:'assets/models/2k19/osprey/osprey_entrance_wp.glb'} ],
  PENTAGON_JR: [ {id:'PENTAGON_JR_entrance1',label:'2K25',url:'assets/models/2k26/penta/penta_2k25.glb'} ],
  SHANE_MCMAHON: [ {id:'SHANE_MCMAHON_entrance1',label:'Summerslam 2000',url:'assets/models/2k26/shane/shane_summerslam_2000.glb'}, {id:'SHANE_MCMAHON_ring2',label:'KOTR 2001',url:'assets/models/2k26/shane/shane_kotr_2001.glb'}, {id:'SHANE_MCMAHON_entrance2',label:'WM X7',url:'assets/models/2k26/shane/shane_wm_x7.glb'} ],
  FINN_BALOR: [ {id:'FINN_BALOR_entrance1',label:'Demon 20',url:'assets/models/2k26/finn_balor/finn_balor_demon_20.glb'} ],
  BRAY_WYATT: [ {id:'BRAY_WYATT_entrance1',label:'2013',url:'assets/models/2k26/bray_wyatt/bray_wyatt_2013.glb'}, {id:'BRAY_WYATT_ring2',label:'2018',url:'assets/models/2k26/bray_wyatt/bray_wyatt_2018.glb'}, {id:'BRAY_WYATT_entrance2',label:'2023',url:'assets/models/2k26/bray_wyatt/bray_wyatt_2023.glb'} ],
  BRODIE_LEE: [ {id:'BRODIE_LEE_entrance1',label:'40104',url:'assets/models/2k19/brodie_lee/brodie_lee_40104.glb'}, {id:'BRODIE_LEE_ring2',label:'Grix 40102',url:'assets/models/2k19/brodie_lee/brodie_grix_40102.glb'}, {id:'BRODIE_LEE_entrance2',label:'Grix 40104',url:'assets/models/2k19/brodie_lee/brodie_grix_40104.glb'} ],
  THE_FIEND: [ {id:'THE_FIEND_entrance1',label:'Joe',url:'assets/models/2k26/fiend/fiend_joe.glb'}, {id:'THE_FIEND_ring2',label:'Joe 2k23',url:'assets/models/2k26/fiend/fiend_joe_2k23.glb'} ],
  LUKE_HARPER: [ {id:'LUKE_HARPER_entrance1',label:'Zeepybee 2k22',url:'assets/models/2k26/luke_harper/luke_harper_zeepybee_2k22.glb'} ],
  RYBACK: [ {id:'RYBACK_entrance1',label:'2013 Jj',url:'assets/models/2k26/ryback/ryback_2013_jj.glb'}, {id:'RYBACK_ring2',label:'2016',url:'assets/models/2k26/ryback/ryback_2016.glb'} ],
  SKIP_SHEFFIELD: [ {id:'SKIP_SHEFFIELD_entrance1',label:'90902',url:'assets/models/2k19/skip_sheffield/skip_sheffield_90902.glb'}, {id:'SKIP_SHEFFIELD_ring2',label:'90904',url:'assets/models/2k19/skip_sheffield/skip_sheffield_90904.glb'} ],
  LOCOMOTIVE: [ {id:'LOCOMOTIVE_entrance1',label:'Albert 2000',url:'assets/models/2k26/locomotive/locomotive_albert_2000.glb'}, {id:'LOCOMOTIVE_ring2',label:'Tensai 2012',url:'assets/models/2k26/locomotive/locomotive_tensai_2012.glb'}, {id:'LOCOMOTIVE_entrance2',label:'Giant Bernard',url:'assets/models/2k26/locomotive/locomotive_giant_bernard.glb'} ],

  BRET_HART: [ {id:'BRET_HART_entrance1',label:'1997',url:'assets/models/2k26/bret_hart/bret_hart_1997.glb'} ],
  EDGE: [ {id:'EDGE_entrance1',label:'Edge 00 Coat',url:'assets/models/2k19/edge/edge_00_coat.glb'}, {id:'EDGE_ring2',label:'Camo',url:'assets/models/2k19/edge/edge_camo_default.glb'}, {id:'EDGE_entrance2',label:'Blue',url:'assets/models/2k19/edge/edge_9pack_blue_default.glb'} ],

  STEPHANIE_MCMAHON: [ {id:'STEPHANIE_MCMAHON_entrance1',label:'Wm16 2018',url:'assets/models/2k26/stephanie_mcmahon/stephanie_mcmahon_wm16_2018.glb'} ],

  CHRIS_BENOIT: [ {id:'CHRIS_BENOIT_entrance1',label:'Attire10',url:'assets/models/2k26/chris_benoit/chris_benoit_attire10.glb'}, {id:'CHRIS_BENOIT_ring2',label:'Attire2',url:'assets/models/2k26/chris_benoit/chris_benoit_attire2.glb'}, {id:'CHRIS_BENOIT_entrance2',label:'Attire3',url:'assets/models/2k26/chris_benoit/chris_benoit_attire3.glb'} ],
  GORGON: [ {id:'GORGON_entrance1',label:'Big Daddy V',url:'assets/models/2k26/gorgon/gorgon_big_daddy_v.glb'}, {id:'GORGON_ring2',label:'Big Daddy Voodoo',url:'assets/models/2k26/gorgon/gorgon_big_daddy_voodoo.glb'}, {id:'GORGON_entrance2',label:'Viscera 1999',url:'assets/models/2k26/gorgon/gorgon_viscera_1999.glb'} ],
  THE_MIZ: [ {id:'THE_MIZ_entrance1',label:'Miz26',url:'assets/models/2k26/the_miz/the_miz_miz26.glb'}, {id:'THE_MIZ_ring2',label:'Miz26 Notcursed',url:'assets/models/2k26/the_miz/the_miz_miz26_notcursed.glb'} ],

  AGENT_CANUCK: [ {id:'AGENT_CANUCK_entrance1',label:'Gedo KoC2',url:'assets/models/2k26/agent_canuck/agent_canuck_gedo_koc2.glb'} ],
  CAPTAIN_UNITY: [ {id:'CAPTAIN_UNITY_entrance1',label:'Judgement Day',url:'assets/models/2k26/captain_unity/captain_unity_judgement_day.glb'}, {id:'CAPTAIN_UNITY_ring2',label:'No Way Out',url:'assets/models/2k26/captain_unity/captain_unity_no_way_out.glb'} ],
  X_KID: [ {id:'X_KID_entrance1',label:'X PAC 2022',url:'assets/models/2k26/x_kid/x_kid_xpac_2022.glb'} ],
  VINCE_M: [ {id:'VINCE_M_entrance1',label:'1998 Suit',url:'assets/models/2k26/vince_m/vince_m_1998_suit.glb'}, {id:'VINCE_M_ring2',label:'1980s Announcer',url:'assets/models/2k26/vince_m/vince_m_1980s_announcer.glb'} ],

  AJ_STYLES: [ {id:'AJ_STYLES_entrance1',label:'NWA-TNA Nov \'02',url:'assets/models/2k26/aj_styles/aj_styles_nov_02.glb'}, {id:'AJ_STYLES_ring2',label:'Unbreakable \'05',url:'assets/models/2k26/aj_styles/aj_styles_unbreakable_05.glb'}, {id:'AJ_STYLES_entrance2',label:'Bound For Glory \'05',url:'assets/models/2k26/aj_styles/aj_styles_bfg_05.glb'}, {id:'AJ_STYLES_legacy',label:'September 2025',url:'assets/models/2k26/aj_styles/aj_styles_default.glb'} ],
  RED_CLOUD: [ {id:'RED_CLOUD_ring2',label:'Tatanka (Alt)',url:'assets/models/2k26/red_cloud/red_cloud_tatanka_2k19_alt.glb'} ],
  MELISSA_KENNEDY: [ {id:'MELISSA_KENNEDY_entrance1',label:'Chyna Hair',url:'assets/models/2k26/melissa_kennedy/melissa_kennedy_hairswap.glb'}, {id:'MELISSA_KENNEDY_ring2',label:'Stephanie→Chyna Blend',url:'assets/models/2k26/melissa_kennedy/melissa_kennedy_blend.glb'} ],
  IRON_TUSK: [ {id:'IRON_TUSK_entrance1',label:'Hawk NWA Entrance',url:'assets/models/2k19/iron_tusk/iron_tusk_hawk_nwa_entrance.glb'} ],
  CODY_RHODES: [ {id:'CODY_RHODES_entrance1',label:'Suit',url:'assets/models/2k26/cody_rhodes/suit.glb'} ],
  NIA_JAX: [ {id:'NIA_JAX_entrance1',label:'Queen of the Ring 2024',url:'assets/models/2k26/nia_jax_2019/queen_of_the_ring_2024__bakedfile01.glb'} ],
  SHINSUKE_NAKAMURA: [ {id:'SHINSUKE_NAKAMURA_entrance1',label:'2K23 Entrance',url:'assets/models/2k19/shinsuke_nakamura/shinsuke_nakamura_50604.glb'}, {id:'SHINSUKE_NAKAMURA_ring2',label:'KoC2 Era 2004',url:'assets/models/2k19/shinsuke_nakamura/shinsuke_nakamura_era_koc2.glb'} ],

};
window.altModelUrl = function(charKey, altId){ const list=(window.CHAR_ALT_MODELS||{})[String(charKey||'').toUpperCase()]||[]; const e=list.find(a=>a.id===altId); return e?e.url:null; };
window.altsFor = function(name){
  const k=String(name||'').toUpperCase();
  // 'Default' = the character's AAA GLB model (never the procedural body). The procedural/Three.js body
  // is relegated to the LAST option ('Retro') — an opt-in legacy/nostalgia attire, so it's never seen
  // during normal play/testing unless deliberately picked.
  // Attire layers, in order: Default (AAA GLB) -> character alts -> MDickie Base (a shared low-poly
  // MDickie-style base body mapped to the character by archetype/real-wrestler inspiration — a rung
  // ABOVE the procedural body, for anyone who otherwise only has the legacy look) -> Retro (procedural).
  // order: Default (main GLB) -> GLB alternate attires (attire 2,3,…) -> persona/recolor alts ->
  // MDickie Base -> Retro (procedural).
  const glbAttires = (window.CHAR_ALT_MODELS && window.CHAR_ALT_MODELS[k]) ? window.CHAR_ALT_MODELS[k].map(a=>({id:a.id,label:a.label,glb:true,url:a.url})) : [];
  return [{ id:null, label:'Default (Attire 1)' }].concat(glbAttires, window.CHAR_ALTS[k]||[], [{ id:'MDICKIE', label:'MDickie Base' }, { id:'PROCEDURAL', label:'Procedural (legacy)' }]);
};

window.bodyCompFor = function(name){
  const k=String(name||'').toUpperCase();
  if(window.CHAR_BODY[k]) return window.CHAR_BODY[k];
  const meta=(window.CHAR_META&&window.CHAR_META[k])||{};
  return ({powerhouse:{musc:0.62,fat:0.3},brawler:{musc:0.55,fat:0.38},technician:{musc:0.62,fat:0.2},highFlyer:{musc:0.68,fat:0.12},enigma:{musc:0.55,fat:0.2},freeAgent:{musc:0.65,fat:0.2}})[meta.archetype||'freeAgent']||{musc:0.6,fat:0.22};
};
// Seed a fighter's body-composition onto f.shape (defaults only — never overrides a
// value the create-a-fighter sliders or a forged spec already set).
window.applyBodyComp = function(f){
  if(!f) return; f.shape=f.shape||{};
  const key=(typeof vlook==='function'?vlook(f):(f.opts&&f.opts.name)||'BANNON').toUpperCase();
  let forged=null; try{ forged=(window.__FORGED_CACHE||[]).find(c=>(c.id||c.displayName||'').toUpperCase()===key); }catch(_){}
  const b=(forged&&forged.body)||null;
  if(f.shape.muscularity==null) f.shape.muscularity=(b&&b.muscularity!=null)?b.muscularity:window.bodyCompFor(key).musc;
  if(f.shape.bodyFat==null)     f.shape.bodyFat   =(b&&b.bodyFat!=null)?b.bodyFat:window.bodyCompFor(key).fat;
  const bc=window.bodyCompFor(key);
  const femV=(b&&b.fem!=null)?b.fem:bc.fem;
  if(femV!=null && f.shape.fem==null) f.shape.fem=femV;
  // hips/glutes/waist: the character's OWN composition wins over the generic archetype
  // template (so a curvy/BBL queen keeps her small waist + big hips, not the powerhouse
  // default). src = forged spec, else CHAR_BODY entry; only override when explicitly set.
  ['hips','glutes','waist','bust'].forEach(function(k){ const v=(b&&b[k]!=null)?b[k]:bc[k]; if(v!=null) f.shape[k]=v; });
  // PER-CHARACTER FACE: each roster member's skull/jaw signature (CHAR_FACE) seeds the face sliders
  // so no two heads are the same shape — CAW/forged values still win when explicitly set.
  try{ const cf=(window.CHAR_FACE&&window.CHAR_FACE[key])||null;
    if(cf) for(const k in cf){ if(f.shape[k]==null) f.shape[k]=cf[k]; } }catch(_){}
};
// Face-shape signatures (jaw width/length, skull width/length, brow/nose accents where set): a
// distinct skull for every named character instead of one shared ball head.
window.CHAR_FACE = {
  BANNON:{faceJawW:1.10,faceJawL:1.06,faceSkullW:1.0,faceSkullL:1.04},  MAIME:{faceJawW:1.04,faceJawL:1.10,faceSkullW:0.97,faceSkullL:1.06},
  GOLEM:{faceJawW:1.28,faceJawL:1.12,faceSkullW:1.18,faceSkullL:1.0},   TITAN:{faceJawW:1.22,faceJawL:1.05,faceSkullW:1.12,faceSkullL:1.02},
  VIPER:{faceJawW:0.90,faceJawL:1.05,faceSkullW:0.94,faceSkullL:1.10},  KAGE:{faceJawW:0.92,faceJawL:0.98,faceSkullW:0.95,faceSkullL:1.05},
  BRUTUS:{faceJawW:1.25,faceJawL:1.15,faceSkullW:1.10,faceSkullL:0.98}, ZEPHYR:{faceJawW:0.94,faceJawL:1.0,faceSkullW:0.96,faceSkullL:1.08},
  MORTUS:{faceJawW:1.08,faceJawL:1.18,faceSkullW:1.0,faceSkullL:1.12},  RONIN:{faceJawW:1.0,faceJawL:1.02,faceSkullW:0.98,faceSkullL:1.06},
  CAIN_ELIAS:{faceJawW:1.12,faceJawL:1.08,faceSkullW:1.04,faceSkullL:1.05}, ATLAS_VANCE:{faceJawW:1.16,faceJawL:1.04,faceSkullW:1.08,faceSkullL:1.0},
  STICK_UP:{faceJawW:0.96,faceJawL:1.06,faceSkullW:0.96,faceSkullL:1.08}, FINXSSE:{faceJawW:1.02,faceJawL:1.0,faceSkullW:1.0,faceSkullL:1.05},
  RED_CLOUD:{faceJawW:1.14,faceJawL:1.10,faceSkullW:1.05,faceSkullL:1.06}, CASSIAN_THORNE:{faceJawW:0.98,faceJawL:1.08,faceSkullW:0.97,faceSkullL:1.10},
  SOMBRA_NEGRA:{faceJawW:1.06,faceJawL:1.02,faceSkullW:1.0,faceSkullL:1.03},
  QUEEN_TYNESHIA:{faceJawW:0.88,faceJawL:0.98,faceSkullW:0.94,faceSkullL:1.05}, KARMA:{faceJawW:0.86,faceJawL:0.96,faceSkullW:0.92,faceSkullL:1.06},
  TIGHTROPE:{faceJawW:0.85,faceJawL:0.95,faceSkullW:0.92,faceSkullL:1.08},
  STAN_COMBS:{faceJawW:1.18,faceJawL:1.14,faceSkullW:1.10,faceSkullL:1.0}, EDWIN_KENNEDY:{faceJawW:1.20,faceJawL:1.10,faceSkullW:1.06,faceSkullL:1.02},
  AKON_WARRIOR:{faceJawW:1.15,faceJawL:1.06,faceSkullW:1.06,faceSkullL:1.02}, HEATH_BROKER:{faceJawW:0.94,faceJawL:1.08,faceSkullW:0.96,faceSkullL:1.10},
  CAPTAIN_UNITY:{faceJawW:1.12,faceJawL:1.0,faceSkullW:1.04,faceSkullL:1.0}, YORKSHIRE_GRIT:{faceJawW:1.20,faceJawL:1.16,faceSkullW:1.08,faceSkullL:0.98}
};
// body diversity: female builds get their OWN bust values (pronounced .. athletic-flat), per the
// owner's "some sexy, some regular, less pronounced" direction. Seeded via CHAR_BODY.
try{ if(window.CHAR_BODY){ if(window.CHAR_BODY.QUEEN_TYNESHIA) window.CHAR_BODY.QUEEN_TYNESHIA.bust=1.35;
  if(window.CHAR_BODY.KARMA) window.CHAR_BODY.KARMA.bust=1.0;
  if(window.CHAR_BODY.TIGHTROPE) window.CHAR_BODY.TIGHTROPE.bust=0.72; } }catch(_){}

window._rosterIdx = window._rosterIdx||0;
window.cycleRosterP2 = function(){
  try{
    if(typeof fighters==='undefined' || !fighters[1]) return null;
    window._rosterIdx=(window._rosterIdx+1)%window.BANNON_ROSTER.length;
    const t=window.BANNON_ROSTER[window._rosterIdx];
    window.applyTemplate(fighters[1], t);
    return t.name;
  }catch(e){ return null; }
};

// ============================ CREATION SUITE — WWE-2K-style create/customize (morph + attire + save/load) ============================
// Lineage baked in: WWF War Zone (1998, first complex CAW) -> Attitude (deeper) -> WWE 2K morph suite (per-part body morphing,
// templates, attire, hair, save slots). Tekken-style cosmetic pass = editing the pre-made roster in the same panel. Created
// fighters persist to localStorage (works from the downloaded HTML in a browser). Hidden drawer; covers no existing gameplay UI.
(function(){
  const PROP=[['height','HEIGHT',0.75,1.35],['armLen','ARM LENGTH',0.7,1.4],['legLen','LEG LENGTH',0.7,1.4],['torsoLen','TORSO LENGTH',0.7,1.4]];
  const BODY=[['shoulders','SHOULDERS'],['traps','TRAPS / YOKE'],['chest','CHEST'],['bust','BUST'],['arms','UPPER ARMS'],['forearms','FOREARMS'],['hands','HANDS'],['waist','WAIST / GUT'],['hips','HIPS'],['glutes','GLUTES / SEAT'],['thighs','THIGHS'],['calves','CALVES'],['feet','FEET'],['head','HEAD']];
  // per-axis WIDTH vs DEPTH knobs (default 1 = neutral) — wide-but-flat shoulders,
  // wide hips, tiny-deep waist, etc. The "disproportionate body" controls.
  const AXES=[['shoulderW','SHOULDER WIDTH'],['chestW','CHEST WIDTH'],['chestD','CHEST DEPTH'],['waistW','WAIST WIDTH'],['waistD','WAIST DEPTH'],['hipW','HIP WIDTH'],['hipD','HIP DEPTH'],['thighW','THIGH WIDTH'],
    ['neckW','NECK WIDTH'],['neckD','NECK DEPTH'],['lats','LATS / V-TAPER'],['bicepW','BICEP PEAK'],['forearmW','FOREARM GIRTH'],['calfW','CALF WIDTH'],['handS','HAND SIZE'],['footS','FOOT SIZE']];
  const COLZ=[['skin','SKIN'],['hair','HAIR'],['trunk','TRUNKS'],['accent','GLOVES/ACCENT'],['band','WAISTBAND'],['boot','BOOTS'],['eye','EYE GLOW']];
  const STYLES=['allrounder','powerhouse','striker','grappler','technical','capoeira','brawler','luchador'];
  // STYLES above are cosmetic archetype LABELS shown on the button — they are not
  // GUARD_STYLES keys. Previously the button wrote the lowercase label directly
  // into f.style, which the live poseGuard code reads as a GUARD_STYLES key
  // (uppercase: ORTHODOX/PHILLY_SHELL/MUAY_THAI/LUCHA/BRAWLER/KARATE/TECHNICIAN/
  // CAPOEIRA) — so every selection except a lucky exact-case match silently
  // resolved to nothing and the guard fell through to whatever default applied.
  // Map each cosmetic label to the real guard key it should actually drive.
  const STYLE_TO_GUARD = {
    allrounder:'ORTHODOX', powerhouse:'BRAWLER', striker:'MUAY_THAI',
    grappler:'TECHNICIAN', technical:'TECHNICIAN', capoeira:'CAPOEIRA',
    brawler:'BRAWLER', luchador:'LUCHA'
  };
  let targetIdx=0; const syncers=[];
  const F=()=> (typeof fighters!=='undefined' && fighters[targetIdx]) ? fighters[targetIdx] : null;
  const hex=(n)=>'#'+(n>>>0&0xffffff).toString(16).padStart(6,'0');
  const int=(s)=>parseInt(s.slice(1),16);
  function curCol(f,key){ try{ const S=f.seg; if(key==='skin')return S.head.material.color.getHex(); if(key==='hair')return S.hair.material.color.getHex(); if(key==='trunk')return S.trunks.material.color.getHex(); if(key==='accent')return S.gloveL.material.color.getHex(); if(key==='band')return S.band.material.color.getHex(); if(key==='boot')return S.bootL.material.color.getHex(); if(key==='eye')return S.eyeL.material.emissive.getHex(); }catch(e){} return 0x888888; }

  function build(){
    if(document.getElementById('cawWrap')) return;
    const btn=document.createElement('button'); btn.id='cawBtn'; btn.textContent='⛹ CREATE';
    btn.style.cssText='position:fixed;bottom:calc(env(safe-area-inset-bottom,0px) + 12px);left:12px;z-index:99999;background:#140b07ee;color:#ffd9a8;border:1px solid #ff7a1a;border-radius:8px;padding:9px 13px;font:bold 12px var(--f-ui);letter-spacing:1px;cursor:pointer;box-shadow:0 4px 16px #000a;';
    const wrap=document.createElement('div'); wrap.id='cawWrap';
    wrap.style.cssText='position:fixed;left:0;right:0;bottom:0;height:54%;z-index:99998;background:#0d0907f7;border-top:2px solid #ff7a1a;box-shadow:0 -10px 30px #000c;color:#ffd9a8;font:12px var(--f-ui);overflow-y:auto;-webkit-overflow-scrolling:touch;display:none;padding:0 14px calc(env(safe-area-inset-bottom,0px) + 28px);';
    const hdr=document.createElement('div'); hdr.style.cssText='display:flex;align-items:center;justify-content:space-between;position:sticky;top:0;background:#0d0907;padding:10px 0 8px;margin-bottom:6px;border-bottom:1px solid #ff7a1a55;z-index:3;';
    const htl=document.createElement('div'); htl.innerHTML='\u26F9 CREATE / CUSTOMIZE<div style="color:#c98;font-size:9px;letter-spacing:0.5px;font-weight:normal;margin-top:2px;">live 3D preview above \u00b7 drag to edit \u00b7 \uD83C\uDFA5 orbit/zoom</div>'; htl.style.cssText='color:#ff7a1a;font-weight:bold;letter-spacing:1px;font-size:12px;';
    const hx=document.createElement('button'); hx.textContent='\u2715 DONE'; hx.style.cssText='background:#2a1208;color:#ffd9a8;border:1px solid #ff7a1a;border-radius:6px;padding:8px 13px;cursor:pointer;font:bold 11px var(--f-ui);flex:none;';
    hdr.appendChild(htl); hdr.appendChild(hx); wrap.appendChild(hdr);
    let open=false;
    function closeDrawer(){ open=false; wrap.style.display='none'; if(typeof exitCreatePreview==='function') exitCreatePreview(); try{ if(gameState==='menu' && typeof show==='function') show('mainMenu'); }catch(e){} }
    hx.onclick=closeDrawer;
    btn.onclick=()=>{ if(open){ closeDrawer(); } else { open=true; wrap.style.display='block'; wrap.scrollTop=0; syncAll(); if(typeof enterCreatePreview==='function') enterCreatePreview(targetIdx); } };

    // ===== WWE-2K26-STYLE LAYOUT: sticky topbar (title + edit-target + category tabs) over ONE active
    // panel at a time. Replaces the old single 90-slider scroll — same controls, organized + navigable. =====
    const top=document.createElement('div'); top.style.cssText='position:sticky;top:0;background:#0d0907;z-index:5;';
    top.appendChild(hdr);   // re-parent the header into the topbar
    // EDIT TARGET — always visible; applies to whichever tab you're on
    const trow=document.createElement('div'); trow.style.cssText='display:flex;gap:6px;margin:0 0 6px;';
    const mkT=(i,txt)=>{ const b=document.createElement('button'); b.textContent=txt; b.style.cssText='flex:1;background:#1a0e08;color:#ffd9a8;border:1px solid #7CFC00;border-radius:5px;padding:6px;cursor:pointer;font:bold 11px var(--f-ui);'; b.onclick=()=>{ targetIdx=i; for(const x of trow.children) x.style.background='#1a0e08'; b.style.background='#2a3a10'; syncAll(); if(open && typeof enterCreatePreview==='function') enterCreatePreview(i); }; return b; };
    const t0=mkT(0,'PLAYER 1'), t1=mkT(1,'PLAYER 2'); t0.style.background='#2a3a10'; trow.appendChild(t0); trow.appendChild(t1); top.appendChild(trow);
    // CATEGORY TABS
    const tabBar=document.createElement('div'); tabBar.style.cssText='display:flex;gap:4px;overflow-x:auto;-webkit-overflow-scrolling:touch;padding-bottom:1px;border-bottom:1px solid #ff7a1a55;';
    const bodyc=document.createElement('div'); bodyc.style.paddingTop='4px';
    const panels={}, tabBtns={};
    const TABS=[['BODY','#ff7a1a'],['FACE','#c084fc'],['LOOK','#c084fc'],['INK','#c084fc'],['INFO','#7CFC00'],['PRESET','#ff7a1a'],['SAVE','#7CFC00']];
    let cur=null;
    function showTab(id){ for(const k in panels) panels[k].style.display=(k===id?'block':'none'); for(const k in tabBtns){ const on=(k===id), c=tabBtns[k]._c; tabBtns[k].style.background=on?c+'2e':'#140b07'; tabBtns[k].style.color=on?'#fff':'#c98'; tabBtns[k].style.borderColor=on?c:'#ff7a1a33'; } wrap.scrollTop=0; }
    TABS.forEach(([id,c])=>{ const b=document.createElement('button'); b._c=c; b.textContent=id; b.style.cssText='flex:none;background:#140b07;color:#c98;border:1px solid #ff7a1a33;border-radius:7px 7px 0 0;padding:8px 12px;cursor:pointer;font:bold 11px var(--f-ui);letter-spacing:1px;'; b.onclick=()=>showTab(id); tabBtns[id]=b; tabBar.appendChild(b);
      const p=document.createElement('div'); p.style.display='none'; panels[id]=p; bodyc.appendChild(p); });
    top.appendChild(tabBar); wrap.appendChild(top); wrap.appendChild(bodyc);

    // helpers now append into the ACTIVE tab panel (cur) instead of the flat scroll
    const H=(t,c)=>{ const d=document.createElement('div'); d.textContent=t; d.style.cssText='color:'+(c||'#ff7a1a')+';font-weight:bold;letter-spacing:1px;margin:13px 0 6px;border-bottom:1px solid '+(c||'#ff7a1a')+'44;padding-bottom:3px;font-size:11px;'; (cur||wrap).appendChild(d); };
    const slider=(key,label,min,max,isShape,visual)=>{
      const d=document.createElement('div'); d.style.margin='7px 0';
      const l=document.createElement('div'); l.style.marginBottom='2px'; const val=document.createElement('b'); val.style.color='#ff7a1a'; l.textContent=label+' '; l.appendChild(val);
      const s=document.createElement('input'); s.type='range'; s.min=min; s.max=max; s.step=0.01; s.style.cssText='width:100%;accent-color:#ff7a1a;';
      const rd=()=>{ const f=F(); if(!f) return 1; if(isShape){ return (f.shape&&f.shape[key]!=null)?f.shape[key]:1; } return (f.spec&&f.spec.build!=null)?f.spec.build:1; };
      const upd=()=>{ s.value=rd(); val.textContent=(+s.value).toFixed(2); };
      s.oninput=()=>{ const f=F(); if(f){ if(isShape){ if(!f.shape)f.shape={}; f.shape[key]=+s.value; f._shapeAuto=false; } else { if(!f.spec)f.spec={}; f.spec.build=+s.value; } if(visual||!isShape) window.restyleFighter(f); } val.textContent=(+s.value).toFixed(2); };
      d.appendChild(l); d.appendChild(s); (cur||wrap).appendChild(d); syncers.push(upd);
    };
    const colorRow=(key,label)=>{
      const d=document.createElement('div'); d.style.cssText='display:flex;align-items:center;justify-content:space-between;margin:6px 0;';
      const l=document.createElement('span'); l.textContent=label; const c=document.createElement('input'); c.type='color'; c.style.cssText='width:46px;height:24px;border:1px solid #ff7a1a55;background:none;cursor:pointer;';
      const upd=()=>{ const f=F(); if(f) c.value=hex(curCol(f,key)); };
      c.oninput=()=>{ const f=F(); if(f){ if(!f.spec)f.spec={}; f.spec[key]=int(c.value); window.restyleFighter(f); } };
      d.appendChild(l); d.appendChild(c); (cur||wrap).appendChild(d); syncers.push(upd);
    };
    // cycle-button row (attire / hair / tattoo placement / scars) — retargets into cur
    const mkCycle=(label,specKey,listGetter,dflt,apply)=>{
      const row=document.createElement('div'); row.style.cssText='display:flex;align-items:center;justify-content:space-between;margin:6px 0;';
      const lb=document.createElement('span'); lb.textContent=label; const bt=document.createElement('button'); bt.style.cssText='background:#1a0e08;color:#ff7a1a;border:1px solid #ff7a1a55;border-radius:4px;padding:4px 8px;cursor:pointer;min-width:120px;';
      bt.onclick=()=>{ const f=F(); if(!f)return; if(!f.spec)f.spec={}; const list=listGetter()||[dflt]; let i=list.indexOf(f.spec[specKey]||dflt); i=(i+1)%list.length; f.spec[specKey]=list[i]; bt.textContent=list[i].replace(/_/g,' '); if(apply) apply(f,list[i]); else if(window.restyleFighter) window.restyleFighter(f); };
      syncers.push(()=>{ const f=F(); bt.textContent=((f&&f.spec&&f.spec[specKey])||dflt).replace(/_/g,' '); });
      row.appendChild(lb); row.appendChild(bt); (cur||wrap).appendChild(row);
    };
    // key->label lookups so grouped body sliders reuse the exact labels + ranges of the flat list
    const BL=Object.fromEntries(BODY), AL=Object.fromEntries(AXES);
    const sB=(k)=> slider(k, BL[k]||k, 0.4, 2.3, true, true);   // per-part size
    const sA=(k)=> slider(k, AL[k]||k, 0.55, 1.9, true, true);  // per-axis width/depth

    // ---------- BODY tab (proportions + physique + per-region morph) ----------
    cur=panels.BODY;
    H('PROPORTIONS');
    PROP.forEach(p=> slider(p[0],p[1],p[2],p[3],true,false));   // skeletal (per-frame applyShape)
    H('PHYSIQUE');
    slider('build','OVERALL BUILD',0.7,1.6,false,true);
    H('TORSO');
    ['shoulders','traps','chest','bust','waist'].forEach(sB);
    ['shoulderW','chestW','chestD','waistW','waistD','neckW','neckD','lats'].forEach(sA);
    H('ARMS');
    ['arms','forearms','hands'].forEach(sB);
    ['bicepW','forearmW','handS'].forEach(sA);
    H('LEGS & HIPS');
    ['hips','glutes','thighs','calves','feet'].forEach(sB);
    ['hipW','hipD','thighW','calfW','footS'].forEach(sA);
    H('DEFINITION');
    slider('neck','NECK',0.6,1.6,true,true);                    // neck thickness
    slider('muscularity','MUSCULARITY  (definition)',0,1,true,true);   // abs/pecs/cuts \u2014 only show when lean
    slider('bodyFat','BODY FAT  (soft mass)',0,1,true,true);            // belly/softness, hides the cut
    slider('fem','FRAME  MASC \u2194 FEM',0,1,true,true);        // 0 male wedge -> 1 female hourglass (ribcage/waist/pelvis/glute)
    // ---------- FACE tab (skull + feature sculpt, grouped) ----------
    cur=panels.FACE;
    // GNM SCAN-GRADE HEAD — integrated into CAW face creation (WWE-2K "Face Photo/Morph" slot).
    // Opens the Google-GNM parametric head editor scoped to the CHARACTER currently being edited,
    // instead of floating on its own hub tile. The 38 scan axes save into that character's DNA.
    H('SCAN-GRADE HEAD (GNM)','#c084fc');
    (function(){ const d=document.createElement('div'); d.style.margin='7px 0';
      const b=document.createElement('button'); b.textContent='👤 EDIT GNM HEAD (38 scan axes)';
      b.style.cssText='width:100%;background:#1a1226;color:#d9b3ff;border:1px solid #c084fc;border-radius:6px;padding:10px;cursor:pointer;font:bold 11px var(--f-ui);letter-spacing:1px;';
      b.onclick=()=>{ try{ const f=(typeof F==='function')?F():null; const nm=(f&&(f.specName||(f.opts&&f.opts.name)))||'BANNON';
        if(window.openGnmFace) window.openGnmFace(nm); else (window.toast||alert)('GNM face editor loading…'); }catch(e){} };
      const note=document.createElement('div'); note.textContent='scan-grade parametric face — saves into this character’s DNA'; note.style.cssText='color:#9a8;font-size:9px;margin-top:3px;';
      d.appendChild(b); d.appendChild(note); (cur||wrap).appendChild(d); })();
    H('SKULL','#c084fc');
    slider('head','HEAD SIZE',0.55,1.3,true,true);
    slider('faceSkullW','SKULL WIDTH',0.7,1.4,true,true);
    slider('faceSkullL','SKULL LENGTH',0.7,1.4,true,true);
    H('JAW · CHEEKS · BROW','#c084fc');
    slider('faceJawW','JAW WIDTH',0.6,1.6,true,true);
    slider('faceJawL','JAW LENGTH',0.7,1.5,true,true);
    slider('faceCheek','CHEEKBONES',0.6,1.7,true,true);
    slider('faceChin','CHIN PROJECTION',0.6,1.7,true,true);
    slider('faceBrow','BROW RIDGE',0.6,1.7,true,true);
    slider('faceBrowW','BROW WIDTH',0.7,1.4,true,true);
    H('NOSE · EARS','#c084fc');
    slider('faceNose','NOSE SIZE',0.6,1.6,true,true);
    slider('faceNoseL','NOSE LENGTH',0.7,1.6,true,true);
    slider('faceEars','EAR SIZE',0.6,1.6,true,true);
    slider('faceEarH','EAR HEIGHT',0.4,1.9,true,true);
    H('EYES','#c084fc');
    slider('faceEye','EYE SIZE',0.6,1.7,true,true);
    slider('faceEyeSpread','EYE SPREAD',0.7,1.5,true,true);
    slider('faceEyeH','EYE HEIGHT',0.5,1.8,true,true);
    H('MOUTH','#c084fc');
    slider('faceMouthW','MOUTH WIDTH',0.6,1.6,true,true);
    slider('faceMouthH','MOUTH HEIGHT',0.5,1.8,true,true);
    slider('faceLips','LIP FULLNESS',0.7,1.8,true,true);

    // ---------- LOOK tab (colours + attire + hair) ----------
    cur=panels.LOOK;
    H('COLOURS','#c084fc');
    COLZ.forEach(c=> colorRow(c[0],c[1]));
    H('ATTIRE & HAIR','#c084fc');
    mkCycle('ATTIRE','attireStyle',()=>window.ATTIRE_LIST||['TRUNKS'],'TRUNKS',(f,v)=>{ if(window.applyAttire) window.applyAttire(f, v, (f.spec.trunk!=null?f.spec.trunk:0x202028), (f.spec.accent!=null?f.spec.accent:0xffb000)); });
    mkCycle('HAIRSTYLE','hairStyle',()=>window.HAIR_LIST||['SHORT'],'SHORT',(f,v)=>{ if(window.applyHair) window.applyHair(f, v, (f.spec.hair!=null?f.spec.hair:undefined)); });
    // TWO-TONE HAIR (WWE-2K26 parity) — a second tip colour + blend point. Reapplies applyHair which
    // reads f.spec.hair2/hairBlend/hairSharp and paints a root->tip vertex gradient.
    (function(){
      const reHair=(f)=>{ if(window.applyHair) window.applyHair(f, (f.spec&&f.spec.hairStyle)||f._hairStyle||'SHORT', (f.spec&&f.spec.hair!=null?f.spec.hair:undefined)); };
      const t2=document.createElement('div'); t2.style.cssText='display:flex;align-items:center;justify-content:space-between;margin:6px 0;';
      const t2l=document.createElement('span'); t2l.textContent='HAIR TIP (2-TONE)'; const t2c=document.createElement('input'); t2c.type='color'; t2c.style.cssText='width:46px;height:24px;border:1px solid #ff7a1a55;background:none;cursor:pointer;';
      const off=document.createElement('button'); off.textContent='OFF'; off.title='clear two-tone'; off.style.cssText='margin-left:6px;background:#2a0e08;color:#ff9;border:1px solid #ff7a1a55;border-radius:4px;padding:2px 7px;cursor:pointer;font:10px var(--f-ui);';
      t2c.oninput=()=>{ const f=F(); if(f){ if(!f.spec)f.spec={}; f.spec.hair2=int(t2c.value); reHair(f); } };
      off.onclick=()=>{ const f=F(); if(f&&f.spec){ delete f.spec.hair2; reHair(f); } };
      syncers.push(()=>{ const f=F(); t2c.value=hex((f&&f.spec&&f.spec.hair2!=null)?f.spec.hair2:0x888888); });
      const wrapc=document.createElement('span'); wrapc.style.cssText='display:flex;align-items:center;'; wrapc.appendChild(t2c); wrapc.appendChild(off);
      t2.appendChild(t2l); t2.appendChild(wrapc); cur.appendChild(t2);
      const bl=document.createElement('div'); bl.style.margin='7px 0';
      const bll=document.createElement('div'); bll.style.marginBottom='2px'; const blv=document.createElement('b'); blv.style.color='#ff7a1a'; bll.textContent='HAIR BLEND POINT '; bll.appendChild(blv);
      const bs=document.createElement('input'); bs.type='range'; bs.min=0.1; bs.max=0.9; bs.step=0.01; bs.style.cssText='width:100%;accent-color:#ff7a1a;';
      bs.oninput=()=>{ const f=F(); if(f){ if(!f.spec)f.spec={}; f.spec.hairBlend=+bs.value; reHair(f); } blv.textContent=(+bs.value).toFixed(2); };
      syncers.push(()=>{ const f=F(); const v=(f&&f.spec&&f.spec.hairBlend!=null)?f.spec.hairBlend:0.55; bs.value=v; blv.textContent=(+v).toFixed(2); });
      bl.appendChild(bll); bl.appendChild(bs); cur.appendChild(bl);
    })();

    // ---------- INFO tab (name + style) ----------
    cur=panels.INFO;
    H('IDENTITY','#7CFC00');
    const nrow=document.createElement('div'); nrow.style.cssText='display:flex;align-items:center;gap:6px;margin:6px 0;';
    const nlab=document.createElement('span'); nlab.textContent='NAME'; const nin=document.createElement('input'); nin.type='text'; nin.maxLength=16; nin.style.cssText='flex:1;background:#1a0e08;color:#ffd9a8;border:1px solid #ff7a1a55;border-radius:4px;padding:4px 6px;font:12px var(--f-ui);';
    nin.oninput=()=>{ const f=F(); if(f){ if(!f.spec)f.spec={}; f.spec.name=nin.value; f.specName=nin.value; } };
    syncers.push(()=>{ const f=F(); if(f) nin.value=(f.specName||(f.spec&&f.spec.name)||''); });
    nrow.appendChild(nlab); nrow.appendChild(nin); wrap.appendChild(nrow);
    const srow=document.createElement('div'); srow.style.cssText='display:flex;align-items:center;justify-content:space-between;margin:6px 0;';
    const slab=document.createElement('span'); slab.textContent='STYLE'; const sb=document.createElement('button'); sb.style.cssText='background:#1a0e08;color:#ff7a1a;border:1px solid #ff7a1a55;border-radius:4px;padding:4px 8px;cursor:pointer;min-width:110px;';
    sb.onclick=()=>{ const f=F(); if(!f)return; if(!f.spec)f.spec={}; let i=STYLES.indexOf(f.spec.style||'allrounder'); i=(i+1)%STYLES.length; const lbl=STYLES[i]; f.spec.style=lbl; f.style=STYLE_TO_GUARD[lbl]||'ORTHODOX'; sb.textContent=lbl; };
    syncers.push(()=>{ const f=F(); sb.textContent=(f&&f.spec&&f.spec.style)||'allrounder'; });
    srow.appendChild(slab); srow.appendChild(sb); wrap.appendChild(srow);
    // ---------- SAVE tab: DNA recipe + fighter slots ----------
    cur=panels.SAVE;
    H('DNA  (portable recipe)','#7CFC00');
    const dnaRow=document.createElement('div'); dnaRow.style.cssText='display:flex;gap:6px;flex-wrap:wrap;margin:6px 0;';
    const dnaBtn=(txt,cb)=>{ const b=document.createElement('button'); b.textContent=txt; b.style.cssText='flex:1;min-width:78px;background:#0e1a08;color:#bfffa8;border:1px solid #7CFC00;border-radius:5px;padding:7px 6px;cursor:pointer;font:bold 10px var(--f-ui);'; b.onclick=cb; return b; };
    dnaRow.appendChild(dnaBtn('★ SAVE DNA',()=>{ const f=F(); if(!f)return; const nm=(f.specName||(f.spec&&f.spec.name)||'FIGHTER'); window.BANNON_DNA.save(nm,f); (window.toast?window.toast('DNA saved: '+nm):console.log('[DNA] saved',nm)); }));
    dnaRow.appendChild(dnaBtn('⭳ LOAD DNA',()=>{ const f=F(); if(!f)return; const names=window.BANNON_DNA.list(); if(!names.length){ console.log('[DNA] no saved DNA'); return; } const nm=prompt('Load DNA:\n'+names.join(', '), names[0]); if(nm&&window.BANNON_DNA.load(nm,f)){ syncAll(); console.log('[DNA] loaded',nm); } }));
    dnaRow.appendChild(dnaBtn('⧉ EXPORT',()=>{ const f=F(); if(!f)return; const j=window.BANNON_DNA.export(f); if(j){ try{ navigator.clipboard&&navigator.clipboard.writeText(j); }catch(_){} prompt('DNA JSON (copied — paste to share):', j); } }));
    dnaRow.appendChild(dnaBtn('⧉ IMPORT',()=>{ const f=F(); if(!f)return; const j=prompt('Paste DNA JSON:'); if(j&&window.BANNON_DNA.import(f,j)){ syncAll(); console.log('[DNA] imported'); } }));
    cur.appendChild(dnaRow);

    // ---------- INK tab (tattoos + scars) ----------
    cur=panels.INK;
    H('TATTOOS','#c084fc');
    mkCycle('PLACEMENT','tattooStyle',()=>window.TATTOO_LIST,'NONE');
    const tcRow=document.createElement('div'); tcRow.style.cssText='display:flex;align-items:center;justify-content:space-between;margin:6px 0;';
    const tcLab=document.createElement('span'); tcLab.textContent='TATTOO COLOR'; const tc=document.createElement('input'); tc.type='color'; tc.style.cssText='width:46px;height:24px;border:1px solid #ff7a1a55;background:none;cursor:pointer;';
    tc.oninput=()=>{ const f=F(); if(f){ if(!f.spec)f.spec={}; f.spec.tattooColor=int(tc.value); if(window.restyleFighter) window.restyleFighter(f); } };
    syncers.push(()=>{ const f=F(); tc.value=hex((f&&f.spec&&f.spec.tattooColor!=null)?f.spec.tattooColor:0x141019); });
    tcRow.appendChild(tcLab); tcRow.appendChild(tc); cur.appendChild(tcRow);
    H('SCARS','#c084fc');
    mkCycle('SCARS','scarStyle',()=>window.SCAR_LIST,'NONE');

    // ---------- SAVE tab (fighter slots; DNA is above) ----------
    cur=panels.SAVE;
    H('SAVE / LOAD');
    const sv=document.createElement('button'); sv.textContent='💾 SAVE FIGHTER'; sv.style.cssText='width:100%;background:#102a10;color:#7CFC00;border:1px solid #7CFC00;border-radius:5px;padding:7px;cursor:pointer;margin-bottom:6px;';
    const sel=document.createElement('select'); sel.style.cssText='width:100%;background:#1a0e08;color:#ffd9a8;border:1px solid #ff7a1a55;border-radius:4px;padding:5px;margin-bottom:5px;';
    const lrow=document.createElement('div'); lrow.style.cssText='display:flex;gap:6px;';
    const ld=document.createElement('button'); ld.textContent='LOAD'; ld.style.cssText='flex:1;background:#1a0e08;color:#ffd9a8;border:1px solid #ff7a1a;border-radius:5px;padding:6px;cursor:pointer;';
    const del=document.createElement('button'); del.textContent='DELETE'; del.style.cssText='flex:1;background:#2a0e08;color:#ff7777;border:1px solid #ff4444;border-radius:5px;padding:6px;cursor:pointer;';
    function listSaved(){ try{ return JSON.parse(localStorage.getItem('bannon_caw_list')||'[]'); }catch(e){ return []; } }
    function refreshSaved(){ sel.innerHTML=''; listSaved().forEach(nm=>{ const o=document.createElement('option'); o.value=nm; o.textContent=nm; sel.appendChild(o); }); }
    sv.onclick=()=>{ const f=F(); if(!f) return; const nm=((nin.value||f.specName||'FIGHTER').trim())||'FIGHTER'; try{ const l=listSaved(); if(l.indexOf(nm)<0) l.push(nm); localStorage.setItem('bannon_caw_list',JSON.stringify(l)); localStorage.setItem('bannon_caw_'+nm, JSON.stringify({spec:f.spec||{}, shape:f.shape||{}}));
        // BRIDGE: register the creation into the live roster so it appears on the
        // character-select screen and fights exactly as it was sculpted, and mirror
        // it to the always-on daemon's forge (cloud-persisted) when reachable.
        try{
          const key=nm.toUpperCase().replace(/[^A-Z0-9]/g,'_'); const sp=f.spec||{}, shp=f.shape||{};
          const styleToArche={powerhouse:'powerhouse',grappler:'powerhouse',brawler:'brawler',striker:'highFlyer',capoeira:'highFlyer',technical:'technician',allrounder:'freeAgent',luchador:'highFlyer'};
          const entry={ id:key, displayName:nm, archetype:styleToArche[sp.style]||'freeAgent', faction:'Forged', forged:true,
            skin:{ baseColor:(sp.skin!=null?sp.skin:0xc8987a) },
            attire:{ primaryColor:(sp.trunk!=null?sp.trunk:0x202028), accentColor:(sp.accent!=null?sp.accent:0xffb000) },
            rawSpec:Object.assign({},sp,{name:nm}), rawShape:Object.assign({},shp) };
          window.__FORGED_CACHE=(window.__FORGED_CACHE||[]).filter(c=>(c.id||'').toUpperCase()!==key); window.__FORGED_CACHE.push(entry);
          localStorage.setItem('bannonForged', JSON.stringify(window.__FORGED_CACHE));
          if(window.BANNON_DAEMON&&window.BANNON_DAEMON.forgeCreate){ window.BANNON_DAEMON.forgeCreate({ displayName:nm, archetype:entry.archetype, faction:'Forged', skin:{baseColor:entry.skin.baseColor}, attire:entry.attire }); }
        }catch(_){ }
        refreshSaved(); sel.value=nm; sv.textContent='✓ SAVED → ROSTER'; setTimeout(()=>sv.textContent='💾 SAVE FIGHTER',1400); }catch(e){} };
    ld.onclick=()=>{ const nm=sel.value; if(!nm) return; try{ const d=JSON.parse(localStorage.getItem('bannon_caw_'+nm)||'null'); const f=F(); if(d&&f){ f.shape=Object.assign({},d.shape||{}); window.applyFighterSpec(f, d.spec||{}); syncAll(); } }catch(e){} };
    del.onclick=()=>{ const nm=sel.value; if(!nm) return; try{ const l=listSaved().filter(x=>x!==nm); localStorage.setItem('bannon_caw_list',JSON.stringify(l)); localStorage.removeItem('bannon_caw_'+nm); refreshSaved(); }catch(e){} };
    lrow.appendChild(ld); lrow.appendChild(del);
    cur.appendChild(sv); cur.appendChild(sel); cur.appendChild(lrow);
    refreshSaved();

    showTab('BODY');   // 2K default: open on the Body tab
    document.body.appendChild(btn); document.body.appendChild(wrap);
    window.__cawSync=syncAll;
  }
  function syncAll(){ for(let i=0;i<syncers.length;i++){ try{ syncers[i](); }catch(e){} } }
  if(document.readyState!=='loading') build(); else window.addEventListener('DOMContentLoaded', build);
})();

// SKELETAL CORRECTION — default anatomy (real proportions) + creator morph, baked into ONE corrected skeleton (this._cj)
// that PHYSICS (stepAR targets via animJoint), HIT-DETECTION + GRAPPLES (worldJoint), and RENDER (applyMesh g) all read.
// Built fresh each frame from the spring positions — never mutates this.J, so nothing accumulates frame-over-frame.
// Runs in update() right after the pose sets this.J and before physics + render, so the body collides/hits where it looks.
Fighter.prototype.applyShape = function(){
  if (this.airLift && this.root && !this.ragdoll) {
    this.root.rotation.set(this._airPitch||0, this.facing, this.spin||0, 'YXZ');
  }
  const J=this.J; if(!J||!J.pelvis){ this._cj=null; return; }
  const C={}; for(const k of JOINTS) C[k]=J[k].pos.clone();
  const p=C.pelvis,c=C.chest,h=C.head,shL=C.shL,shR=C.shR,elL=C.elL,elR=C.elR,haL=C.haL,haR=C.haR,
        hipL=C.hipL,hipR=C.hipR,knL=C.knL,knR=C.knR,ftL=C.ftL,ftR=C.ftR;
  // ----- MODEL-PROPORTIONED SKELETON (deform fix): when a real GLB is bound,
  // its own measured segment lengths (this._modelSeg, captured at bind) ARE the
  // corrected skeleton — the pose keeps the J DIRECTIONS, the lengths come from
  // the model. The idealized blocks below are skipped for model fighters: they
  // reshape the skeleton toward a normalized body the model does not have
  // (measured: shoulders +0.10 m, legs +0.14 m, height x1.12 on top of the
  // bind fit scale — the retarget then aims the model's bones at targets its
  // own limbs cannot reach).
  const _ms=this._modelSeg;
  if(_ms){
    const _LK=[['chest','pelvis'],['head','chest'],['shL','chest'],['elL','shL'],['haL','elL'],
      ['shR','chest'],['elR','shR'],['haR','elR'],['hipL','pelvis'],['knL','hipL'],['ftL','knL'],
      ['hipR','pelvis'],['knR','hipR'],['ftR','knR']];
    for(let _li=0;_li<_LK.length;_li++){ const _cj2=_LK[_li][0], _pj=_LK[_li][1], _len=_ms[_cj2];
      const _a=C[_pj], _b=C[_cj2]; if(!_a||!_b||!(_len>0)) continue;
      const _dx=_b.x-_a.x, _dy=_b.y-_a.y, _dz=_b.z-_a.z, _d=Math.hypot(_dx,_dy,_dz);
      if(_d<1e-6) continue; const _k=_len/_d;
      _b.x=_a.x+_dx*_k; _b.y=_a.y+_dy*_k; _b.z=_a.z+_dz*_k; }
  }
  if(!_ms){
  // ----- DEFAULT ANATOMY: wider shoulders & hips, athletic stance, longer legs (feet stay planted) -----
  { const SW=0.05, HW=0.058, ST=0.045, LEG=0.14;   // v149: LEG 0.10->0.14 — taller, longer-legged frame toward the 7-7.6 head target (feet stay planted)
    shL.z+=SW; shR.z-=SW; elL.z+=SW; elR.z-=SW; haL.z+=SW*0.9; haR.z-=SW*0.9;          // shoulders ~2 head-widths; arms ride out
    hipL.z+=HW; hipR.z-=HW; knL.z+=HW; knR.z-=HW; ftL.z+=HW+ST; ftR.z-=HW+ST;          // hips wider; feet to an athletic stance
    for(const v of [p,c,h,shL,shR,elL,elR,haL,haR,hipL,hipR]) v.y+=LEG;                // raise pelvis & everything above -> longer legs
    knL.y+=LEG*0.5; knR.y+=LEG*0.5;                                                    // knees rise, keeping the bend
  }
  // ----- CREATOR MORPH: height / torso length / arm length / leg length (live-tunable in the creation suite) -----
  { const shp=this.shape;
    if(shp){
      const H=+shp.height||1, T=+shp.torsoLen||1, AL=+shp.armLen||1.08, LL=+shp.legLen||1;   // arms default LONGER -> visible reach in punches (ARM LENGTH slider still rules)
      if(H!==1||T!==1||AL!==1||LL!==1){
        const footY=Math.min(ftL.y,ftR.y);
        const upper=[c,h,shL,shR,elL,elR,haL,haR];                                     // everything above the pelvis rides together
        if(H!==1){ for(const v of [p,c,h,shL,shR,elL,elR,haL,haR,hipL,hipR,knL,knR,ftL,ftR]) v.y=footY+(v.y-footY)*H; }
        if(T!==1){ const dy=(c.y-p.y)*(T-1); for(const v of upper) v.y+=dy; }           // lengthen trunk; neck length unchanged, shoulders stay attached
        const ext=(b,e,f)=>{ e.x=b.x+(e.x-b.x)*f; e.y=b.y+(e.y-b.y)*f; e.z=b.z+(e.z-b.z)*f; };
        if(AL!==1){ ext(shL,elL,AL); ext(elL,haL,AL); ext(shR,elR,AL); ext(elR,haR,AL); }
        if(LL!==1){ ext(hipL,knL,LL); ext(knL,ftL,LL); ext(hipR,knR,LL); ext(knR,ftR,LL); }
      }
    }
  }
  } // end if(!_ms) — model fighters keep their own proportions (deform fix)
  // ----- SPINAL TORQUE: the torso turns INTO a strike (pelvis -> chest -> fist kinetic transfer), peaking at contact -----
  if(this.state==='attack' && this.attackData){
    const ph=Math.min(1,Math.max(0,this.attackPhase||0)), env=Math.sin(ph*Math.PI);          // 0 -> peak mid-strike -> 0
    const lm=this.attackData.limb||'', isK=(lm.indexOf('KICK')>=0||lm==='KNEE');
    const tw=((lm.indexOf('LEFT')>=0)?-1:1) * env * (isK?0.16:0.30) * (window.SPINE_TQ!=null?window.SPINE_TQ:1);                          // radians; live SPINE TORQUE control (deepened: real shots torque the trunk)
    if(Math.abs(tw)>0.001){ const cs=Math.cos(tw), sn=Math.sin(tw), px=p.x, pz=p.z;
      const rot=(v)=>{ const dx=v.x-px, dz=v.z-pz; v.x=px+dx*cs+dz*sn; v.z=pz-dx*sn+dz*cs; };  // rotate the upper body about the pelvic axis
      rot(c); rot(h); rot(shL); rot(shR); rot(elL); rot(elR); rot(haL); rot(haR); }
    // WEIGHT TRANSFER: drive the COM forward off the rear foot INTO the shot, peaking at contact (reversible: window.STR_WEIGHT)
    { const drv = env * 0.055 * (isK?0.6:1) * (window.STR_WEIGHT!=null?window.STR_WEIGHT:1) * (this.dir||1);
      p.x += drv; c.x += drv*0.7; h.x += drv*0.5; }
  }
  // ----- FULL-BODY HIT FOLLOW-THROUGH: whip -> loose lag -> settle (UFC head snap + Gang Beasts looseness), rides _cj so every mode shows it -----
  const hk=this.hitKick;
  if (hk && hk.t>0 && hk.T>0){
    const e=Math.sin(Math.min(1,1-hk.t/hk.T)*Math.PI);        // rise to peak, settle out
    const w=1+Math.cos((hk.T-hk.t)*26)*(window.LOOSE!=null?window.LOOSE:0.22);                  // Gang-Beasts looseness — live LOOSENESS control
    const m=hk.mag*e*w, dx=hk.dx||1;
    const sh=(v,f,dy)=>{ v.x+=dx*m*f; if(dy) v.y+=m*dy; };
    if (hk.reg==='h'){ sh(h,1.35,-0.35); sh(c,0.55); sh(shL,0.5); sh(shR,0.5); sh(elL,0.8); sh(elR,0.8); sh(haL,0.95); sh(haR,0.95); sh(p,-0.12); }   // head snaps, arms ride loose, hips counter
    else if (hk.reg==='b'){ sh(c,0.9,-0.5); sh(h,0.7,-0.25); sh(shL,0.6); sh(shR,0.6); sh(elL,0.7); sh(elR,0.7); sh(p,0.25,-0.1); }                   // body shot: FOLD over it
    else { sh(p,0.6,-0.6); sh(c,0.3); sh(h,0.45); }                                                                                                    // leg: level drops, trunk sways late
  }
  // REAL WEIGHT: COM sway over the planted foot + plant-dip on every footfall — mass you can SEE
  { const _ws=this._wSwayZ||0, _sd=this._stepDip||0;
    if (_ws||_sd){ p.z+=_ws; c.z+=_ws*0.55; h.z+=_ws*0.30; p.y-=_sd; c.y-=_sd*0.7; h.y-=_sd*0.5; }
    const _ml=this._mvLean||0; if (_ml){ p.x+=_ml*0.4; c.x+=_ml; h.x+=_ml*1.25; } }
  if (C.neck){ C.neck.x=c.x+(h.x-c.x)*0.52; C.neck.y=c.y+(h.y-c.y)*0.52; C.neck.z=c.z+(h.z-c.z)*0.52; }   // cervical rides chest->head through whips, torque, everything
  // ALL intermediate anatomy joints ride their anchors in EVERY posed state — old keyframes never knew them
  { const D2=(j,a,b,t)=>{ const Ja=C[a],Jb=C[b],Jj=C[j]; if(!Ja||!Jb||!Jj) return;
      Jj.x=Ja.x+(Jb.x-Ja.x)*t; Jj.y=Ja.y+(Jb.y-Ja.y)*t; Jj.z=Ja.z+(Jb.z-Ja.z)*t; };
    D2('spineLow','pelvis','chest',0.34); D2('spineMid','pelvis','chest',0.67);
    D2('clavL','chest','shL',0.45);  D2('clavR','chest','shR',0.45);
    D2('scapL','chest','shL',0.60);  D2('scapR','chest','shR',0.60);
    D2('faTwL','elL','haL',0.50);    D2('faTwR','elR','haR',0.50);
    D2('wrL','elL','haL',0.85);      D2('wrR','elR','haR',0.85);
    D2('ankL','knL','ftL',0.88);     D2('ankR','knR','ftR',0.88); }
  this._cj = C;
};

Fighter.prototype.applyMesh = function(){
  const J = this.J;
  const useWob = !this.ragdoll;
  // POWERED-RAGDOLL RENDER BLEND: physics is ALWAYS on (bodies simulate, collide, drive knockdowns), but the DRAWN
  // pose blends between the clean animation skeleton (perfect knees/forearms, no jitter/droop) and the live physics
  // bodies. Calm controlled states render clean; a strike or knockdown punches the blend to physics for a visceral
  // reaction, then it settles back. This gives correct models WHILE every physics system stays active.
  const _arOn = (!window.EDITOR_PREVIEW && !this.ragdoll && ((typeof ACTIVE_RAG!=='undefined' && ACTIVE_RAG) || window.RK_BODY) && this._arV);
  const _controlled = (this.state==='idle'||this.state==='walk'||this.state==='run'||this.state==='attack'||this.state==='block'||this.state==='guard'||this.state==='grab'||this.state==='deliver'||this.grappling);
  if(this._physBlend==null) this._physBlend=0;
  if(this._physBlend>0) this._physBlend = Math.max(0, this._physBlend*(window.RK_BLEND_DECAY!=null?window.RK_BLEND_DECAY:0.90) - 0.01);   // settle back to the clean pose over ~0.3s after a hit
  const _TH=(window.RK_BLEND_TH!=null?window.RK_BLEND_TH:0.16);          // deviation (m) at which a sudden disturbance fully shows physics even in a controlled state
  const _bl=(window.RK_BLEND!=null?window.RK_BLEND:1);                   // master: 1=powered-ragdoll blend, 0=raw physics (old look)
  const g = (n)=>{
    if(_arOn && this._arV[n]){
      const phys=this.root.worldToLocal(this._arV[n].pos.clone());
      const tgt=(this._cj && this._cj[n])? this._cj[n] : (J[n]?J[n].pos:null);
      if(_bl && tgt){
        const dx=phys.x-tgt.x, dy=phys.y-tgt.y, dz=phys.z-tgt.z, dev=Math.hypot(dx,dy,dz);
        const _DZ=(window.RK_BLEND_DEADZONE!=null?window.RK_BLEND_DEADZONE:0.025); // v101.3: ignore small rest-jitter deviation so it can't leak constant sag into standing poses
        let wd=Math.min(1,Math.max(0,dev-_DZ)/(_TH-_DZ)); wd=wd*wd*(3-2*wd);                   // smoothstep: sudden big knock punches through
        let w = _controlled ? this._physBlend : 1;        // v146: controlled fighting renders the CLEAN animated skeleton (limbs attached, real poses); physics only blends in from an actual impact (_physBlend, set on hits/knockdown) and decays back. Passive ragdoll drift no longer flails the render.
        let ox=tgt.x+dx*w, oy=tgt.y+dy*w, oz=tgt.z+dz*w;
        const SM=(window.RK_RENDER_SMOOTH!=null?window.RK_RENDER_SMOOTH:0.25);   // v144: was 0.4 — lowered so limbs don't visibly float/lag ("lerping") behind the body now that the source jitter is fixed
        if(SM>0 && !this._teleporting){ this._rsm=this._rsm||{}; const s=this._rsm[n]; if(s && w>0.05){ ox=s.x*SM+ox*(1-SM); oy=s.y*SM+oy*(1-SM); oz=s.z*SM+oz*(1-SM);} this._rsm[n]={x:ox,y:oy,z:oz}; }   // v146: smooth ONLY when physics is blended in (w>0.05) — clean animation renders crisp, no lag
        if(useWob){ const wb=this.wob[n]; return new THREE.Vector3(ox+wb.x, oy+wb.y, oz+wb.z); }
        return new THREE.Vector3(ox,oy,oz);
      }
      return phys;
    }
    const base=(!this.ragdoll && this._cj && this._cj[n])? this._cj[n] : J[n].pos; if(!useWob) return base.clone(); const w=this.wob[n]; return new THREE.Vector3(base.x+w.x, base.y+w.y, base.z+w.z); };
  const pts = {};
  for (const n of JOINTS) {
    pts[n] = g(n);
  }
  // Rigid relaxation solver for the visual skeleton (pts) to kill any bone-stretch on rendering
  const targetLen = (a, b) => {
    const ta = (this._cj && this._cj[a]) ? this._cj[a] : J[a].pos;
    const tb = (this._cj && this._cj[b]) ? this._cj[b] : J[b].pos;
    return Math.hypot(ta.x - tb.x, ta.y - tb.y, ta.z - tb.z);
  };
  const linkPt = (a, b, dist, stiff = 1.0) => {
    const pa = pts[a], pb = pts[b];
    if (!pa || !pb) return;
    const dx = pb.x - pa.x, dy = pb.y - pa.y, dz = pb.z - pa.z;
    const cur = Math.hypot(dx, dy, dz) || 1e-4;
    const f = (cur - dist) / cur * stiff * 0.5;
    const ox = dx * f, oy = dy * f, oz = dz * f;
    if (a === 'pelvis') {
      pb.x -= ox * 2; pb.y -= oy * 2; pb.z -= oz * 2;
    } else {
      pa.x += ox; pa.y += oy; pa.z += oz;
      pb.x -= ox; pb.y -= oy; pb.z -= oz;
    }
  };
  for (let it = 0; it < 3; it++) {
    for (let b = 0; b < BONES.length; b++) {
      const [a, c] = BONES[b];
      // Skip cross braces in the visual clamp to keep physics from warping joints
      if (a === 'shL' && c === 'shR') continue;
      if (a === 'hipL' && c === 'hipR') continue;
      if (a === 'pelvis' && c === 'shL') continue;
      if (a === 'pelvis' && c === 'shR') continue;
      if (a === 'clavL' && c === 'clavR') continue;
      if (a === 'scapL' && c === 'scapR') continue;
      
      const d = targetLen(a, c);
      linkPt(a, c, d, 0.98);
    }
  }
  // v147: HARD bone-length cap on the FINAL rendered skeleton — guarantees no continuous-tube can stretch
  // into a "thread". If a bone exceeds 1.10x its rest length, the loose (child) end is snapped back along the
  // bone toward the body. Covers EVERY bone incl. the shoulder/hip girdle braces. Only acts when over-stretched,
  // so normal poses are untouched. Since there is no intended dismemberment, limbs must never visibly separate.
  for (let b = 0; b < BONES.length; b++) {
    const [a, c] = BONES[b];
    const pa = pts[a], pc = pts[c]; if (!pa || !pc) continue;
    const rest = targetLen(a, c), cap = rest * 1.10;
    const dx = pc.x - pa.x, dy = pc.y - pa.y, dz = pc.z - pa.z;
    const cur = Math.hypot(dx, dy, dz);
    if (cur > cap && cur > 1e-5) { const s = cap / cur; pc.x = pa.x + dx * s; pc.y = pa.y + dy * s; pc.z = pa.z + dz * s; }
  }
  const p=pts['pelvis'], c=pts['chest'], h=pts['head'];   // v148: RESTORED — v147's clamp edit dropped this line; applyMesh uses p/c/h below, throwing "p is not defined" -> quarantine -> invisible pucks
  const shL=pts['shL'],shR=pts['shR'],elL=pts['elL'],elR=pts['elR'],haL=pts['haL'],haR=pts['haR'];
  const hipL=pts['hipL'],hipR=pts['hipR'],knL=pts['knL'],knR=pts['knR'],ftL=pts['ftL'],ftR=pts['ftR'];
  const s = this.seg;
  const lp=(a,b,t)=>({x:a.x+(b.x-a.x)*t, y:a.y+(b.y-a.y)*t, z:a.z+(b.z-a.z)*t});
  const put=(m,P,ox,oy,oz)=>{ m.position.set(P.x+(ox||0),P.y+(oy||0),P.z+(oz||0)); m.updateMatrix(); };

  // (DEFAULT ANATOMY + CREATOR MORPH now baked into the corrected skeleton this._cj by applyShape() —
  //  physics, hit-detection, grapples AND render all read the same corrected body via worldJoint/animJoint/g.)
  const _hs = (s.head && s.head.scale && s.head.scale.x) ? s.head.scale.x : 1;   // head size -> face features track it
  // v7: full corrected skeleton including new joints (fallback to existing joints for old poses)
  const _cj=this._cj;

  const clavL = pts['clavL'];
  const clavR = pts['clavR'];
  const scapL = pts['scapL'];
  const scapR = pts['scapR'];
  const faTwL = pts['faTwL'];
  const faTwR = pts['faTwR'];
  const wrL   = pts['wrL'];
  const wrR   = pts['wrR'];
  const ankL  = pts['ankL'];
  const ankR  = pts['ankR'];
  const spineLow = pts['spineLow'];
  const spineMid = pts['spineMid'];

  this._rj = {pelvis:p, chest:c, head:h, neck:{x:c.x+(h.x-c.x)*0.52,y:c.y+(h.y-c.y)*0.52,z:c.z+(h.z-c.z)*0.52}, p:p, c:c, h:h, shL:shL,shR:shR,elL:elL,elR:elR,haL:haL,haR:haR,hipL:hipL,hipR:hipR,knL:knL,knR:knR,ftL:ftL,ftR:ftR,
    clavL, clavR, scapL, scapR, faTwL, faTwR, wrL, wrR, ankL, ankR, spineLow, spineMid};  // full 2K skeleton for continuous body tubes

  // ===== CORE: thoracic wedge -> compressed waist -> pelvic basin (no barrel; M/F via shape.fem) =====
  const fem = (this.shape && this.shape.fem!=null) ? clamp(+this.shape.fem,0,1) : 0;   // 0 = male wedge, 1 = female hourglass
  const lum = lp(p,c,(window.LUMBAR_H!=null?window.LUMBAR_H:0.36));    // SPLIT CORE: lumbar hinge — live LUMBAR HINGE control
  orientCyl(s.torso, lum.x,lum.y,lum.z, c.x,c.y,c.z, 1);
  const ribLen = Math.max(0.2, Math.hypot(c.x-lum.x, c.y-lum.y, c.z-lum.z));   // lp() returns a plain {x,y,z} — no Vector3 methods on it
  s.torso.scale.set(0.335*(1 - fem*0.12), ribLen*1.22, 0.230*(1 - fem*0.05));  // wider clavicle span matches broader REST shoulders
  if (s.abdomen){
    orientCyl(s.abdomen, p.x,p.y+0.015,p.z, lum.x,lum.y+0.02,lum.z, 1);
    const waistS=(this.shape&&this.shape.waist!=null)?+this.shape.waist:1;
    const abLen = Math.max(0.12, Math.hypot(lum.x-p.x, lum.y-p.y, lum.z-p.z));
    s.abdomen.scale.set(0.252*waistS*(1 - fem*0.16), abLen*1.34, 0.198*waistS*(1 - fem*0.10));  // WAIST slider = real waist; fem pinches it harder
  }
  // v7: SPINE ERECTOR MASS — visible thoracic ridge (improves the back silhouette for rear-facing moves)
  if (s.spineBar){ orientCyl(s.spineBar, spineLow.x-0.06,spineLow.y,spineLow.z, spineMid.x-0.06,spineMid.y,spineMid.z, 1); s.spineBar.scale.y=Math.max(0.1,Math.hypot(spineMid.x-spineLow.x,spineMid.y-spineLow.y,spineMid.z-spineLow.z)); }
  put(s.traps, c, -0.05, 0.06, 0);
  put(s.pecL,  c,  0.105, -0.02,  0.088);              // pec mass rests ON the upper ribs, front plane
  put(s.pecR,  c,  0.105, -0.02, -0.088);
  put(s.lat,   lp(p,c,0.58), -0.01, 0, 0);             // lateral ribcage, upper-mid
  put(s.abs,   lp(p,c,0.34), 0.065, 0, 0);             // ab wall drops in toward the belt line (size = WAIST slider)
  // v7: CLAVICLE BARS — the collarbone pop that gives athletes that broad upper-chest look
  if (s.clavBarL){ orientCyl(s.clavBarL, c.x,c.y,c.z, clavL.x,clavL.y,clavL.z, 1); s.clavBarL.scale.y=Math.max(0.04,Math.hypot(clavL.x-c.x,clavL.y-c.y,clavL.z-c.z)); }
  if (s.clavBarR){ orientCyl(s.clavBarR, c.x,c.y,c.z, clavR.x,clavR.y,clavR.z, 1); s.clavBarR.scale.y=Math.max(0.04,Math.hypot(clavR.x-c.x,clavR.y-c.y,clavR.z-c.z)); }
  // PELVIS BASIN — curved bowl wrapping the hips; iliac crest is the clothing-lock boundary
  const pelW = 0.272*(1 + fem*0.34);                   // male pelvis stays narrower than the deltoid span; female pelvis >= shoulders
  put(s.glute, p, -0.075 - fem*0.035, -0.03, 0);       // posterior counter-mass shifts back on the female frame
  orientCyl(s.trunks, p.x,p.y+0.06,p.z, p.x,p.y-0.22,p.z, 1);   // basin spans iliac crest -> upper thigh
  s.trunks.scale.x = pelW; s.trunks.scale.z = 0.212*(1 + fem*0.16);   // geom (1.05->0.82) tapers inward so the shorts WRAP, not float
  put(s.band, p, 0, 0.06, 0); s.band.scale.set(pelW*0.98, 0.05, 0.212*(1+fem*0.16)*0.98);  // waistband snapped to the crest, hugging the basin top

  // HEAD / FACE (local +x = forward) — offsets scale with head size so features stay attached when head is morphed
  // v152 FACE PLACEMENT morphs (position-only — applyMesh must NEVER re-scale face segs, the sculpt
  // scaling lives in applyFighterSpec): faceEyeSpread = inter-ocular distance, faceEyeH = eye height,
  // faceMouthH = mouth height, faceEarH = ear height — the "feature placement" 2K axes on top of the
  // feature-size sliders (faceEars/faceEye/faceMouthW/faceLips) and the skull-geometry sculpt.
  const _fx=(k)=>{ const sh=this.shape||{}; return sh[k]!=null?+sh[k]:1; };
  put(s.head, h);
  put(s.jaw,  h,  0.045*_hs, -0.10*_hs, 0);
  put(s.brow, h,  0.075*_hs,  0.05*_hs, 0);
  put(s.nose, h,  0.150*_hs, -0.02*_hs, 0);
  put(s.earL, h, -0.02*_hs,   0.0 + 0.04*_hs*(_fx('faceEarH')-1),  0.135*_hs); put(s.earR, h, -0.02*_hs, 0.0 + 0.04*_hs*(_fx('faceEarH')-1), -0.135*_hs);
  put(s.mouth,h,  0.150*_hs, -0.050*_hs*_fx('faceMouthH'), 0);                                        // mouth on the lower FACE; H slider slides it chin-ward/nose-ward
  put(s.eyeL, h,  0.140*_hs,  0.020*_hs + 0.03*_hs*(_fx('faceEyeH')-1),  0.062*_hs*_fx('faceEyeSpread')); put(s.eyeR, h, 0.140*_hs, 0.020*_hs + 0.03*_hs*(_fx('faceEyeH')-1), -0.062*_hs*_fx('faceEyeSpread')); // eyes mid-face; spread = inter-ocular
  put(s.hair, h, -0.060*_hs,   0.120*_hs,  0);                                                         // hair RAISED into a cap on top/back so the forehead + face are clear (was a helmet to the brow)
  // FACE GEAR placement (canon sketch): metallic 3/4 mask hugs the face; jaw plate floats BELOW it
  // with a visible slot; dread strands hang from the back/side of the skull, leaving the face arc open.
  // gear scale from the SPEC (build x head slider), NOT seg.head.scale — Maime's painted face SHELL
  // inflates the head mesh 1.5x, which was blowing the dreads up into planks and shoving the eyes out.
  const _hsg=(((this.spec&&this.spec.build!=null)?+this.spec.build:1) * ((this.shape&&this.shape.head!=null)?+this.shape.head:0.70));
  if (s.maskUpper && s.maskUpper.visible){ const _ms=_hsg/0.70;
    put(s.maskUpper, h, 0.040*_hsg, 0.005*_hsg, 0); s.maskUpper.scale.setScalar(_ms);
    put(s.maskJaw,   h, 0.052*_hsg, -0.040*_hsg, 0); s.maskJaw.scale.setScalar(_ms);
    // dark eye SOCKETS sit ON the mask shell (sketch: big black almond openings in the metal)
    put(s.eyeL, h, 0.238*_hsg, 0.020*_hsg, 0.058*_hsg); put(s.eyeR, h, 0.238*_hsg, 0.020*_hsg, -0.058*_hsg);   // proud of the shell surface
    s.eyeL.scale.set(_ms*0.45,_ms*0.85,_ms*1.7); s.eyeR.scale.set(_ms*0.45,_ms*0.85,_ms*1.7); }   // thin fwd, WIDE across -> horizontal almond sockets
  else if (s.head && s.head.userData && s.head.userData.keepVisible){ const _ms=_hsg/0.70;
    // FACE PAINT (no mask): eyes sit ON the painted shell inside the black sockets
    put(s.eyeL, h, 0.176*_hsg, 0.018*_hsg, 0.052*_hsg); put(s.eyeR, h, 0.176*_hsg, 0.018*_hsg, -0.052*_hsg);
    s.eyeL.scale.set(_ms*0.4,_ms*0.7,_ms*1.1); s.eyeR.scale.set(_ms*0.4,_ms*0.7,_ms*1.1); }
  if (s.dreads && s.dreads.length && s.dreads[0].visible){ const _ms=_hsg/0.70, rr=0.118*_ms;
    if (this._dreadsUp){
      // MAIME (photos): freeform twist SPIKES standing UP/outward from the crown — messy, varied
      // lean + length per strand — instead of hanging locs. Deterministic per-index jitter.
      for(let i=0;i<s.dreads.length;i++){ const d=s.dreads[i], n=s.dreads.length;
        const a=(i/n)*Math.PI*2 + (i%3)*0.35;
        const lean=0.34 + ((i*2654435761)%97)/97*0.55;                 // 0.34..0.89 rad outward lean
        const L=(d.userData.dreadLen||0.3)*0.62*_ms;                   // shorter than the hanging locs
        const sx=Math.cos(a)*Math.sin(lean), sz=Math.sin(a)*Math.sin(lean), sy=Math.cos(lean);
        d.position.set(h.x + Math.cos(a)*0.05*_ms + sx*L*0.5, h.y + 0.085*_ms + sy*L*0.5, h.z + Math.sin(a)*0.05*_ms + sz*L*0.5);
        d.rotation.set(Math.sin(a)*lean, 0, -Math.cos(a)*lean);
        d.scale.set(_ms*0.85, _ms*0.62, _ms*0.85); }
    } else {
      // HANGING LOCS (Bannon): a Cylinder's default axis is +Y (vertical). The old code left
      // rotation=(0,0,0), so every dread stood as a VERTICAL cylinder clustered at the skull — a
      // picket-fence of spikes shooting off the head (the "deformed models" the owner saw). FIX:
      // orient each loc to DRAPE down-and-outward from its scalp anchor (align +Y to the hang dir),
      // so they read as hanging dreadlocks, not spikes. Anchor the TOP at the scalp; extend down.
      const _yUp=(window.__dreadUp||(window.__dreadUp=new THREE.Vector3(0,1,0)));
      const _q=(window.__dreadQ||(window.__dreadQ=new THREE.Quaternion()));
      const _dir=(window.__dreadD||(window.__dreadD=new THREE.Vector3()));
      for(let i=0;i<s.dreads.length;i++){ const d=s.dreads[i], n=s.dreads.length;
        const a=(115 + i*(130/(Math.max(2,n)-1)))*Math.PI/180;          // BACK arc only (115°..245°) — behind the head, never over the face
        const ax=Math.cos(a)*rr, az=Math.sin(a)*rr, len=(d.userData.dreadLen||0.3);
        // hang straight DOWN with a slight uniform BACKWARD lean (-x is behind; the fighter faces +x).
        // the per-strand scalp anchor (ax,az) gives the side-to-side spread, so the locs drape parallel
        // down the back/sides instead of fanning out into spikes.
        _dir.set(-0.16, -1.0, 0).normalize();
        _q.setFromUnitVectors(_yUp, _dir);                              // point the loc's +Y along the hang direction
        d.quaternion.copy(_q);
        const topY=h.y + 0.02*_ms;                                      // anchor the TOP at the back of the scalp
        d.position.set(h.x + ax + _dir.x*len*0.5*_ms, topY + _dir.y*len*0.5*_ms, h.z + az + _dir.z*len*0.5*_ms);
        d.scale.setScalar(_ms); } } }
  // NECKTIE: hangs from the collar down the chest front, riding the torso (chest -> pelvis line)
  if (s.tie && s.tie.visible){
    const tx=(c.x+p.x)*0.5 + 0.155, ty=c.y*0.62 + p.y*0.38, tz=(c.z+p.z)*0.5;
    put(s.tie, {x:tx, y:ty, z:tz});
    s.tie.scale.y = Math.max(0.6, (c.y-p.y)*2.4);
    s.tie.rotation.set(0, 0, (p.x-c.x)*0.4); }
  orientCyl(s.neck, c.x,c.y,c.z, h.x,h.y,h.z, 1);
  s.neck.scale.y = Math.max(0.12, Math.hypot(h.x-c.x,h.y-c.y,h.z-c.z)*0.62);
  { const _nh=(this.shape&&this.shape.height)?+this.shape.height:1; const _nk=(this.shape&&this.shape.neck!=null)?+this.shape.neck:1; s.neck.scale.x=s.neck.scale.z=_nh*_nk; }  // neck thickness = height x its own NECK slider

  // ARMS — deltoid -> bicep -> forearm -> wrap -> glove
  put(s.deltL, shL); put(s.deltR, shR);
  orientCyl(s.uArmL, shL.x,shL.y,shL.z, elL.x,elL.y,elL.z, 1);
  orientCyl(s.uArmR, shR.x,shR.y,shR.z, elR.x,elR.y,elR.z, 1);
  put(s.bicepL, lp(shL,elL,0.45)); put(s.bicepR, lp(shR,elR,0.45));
  put(s.elCapL, elL); put(s.elCapR, elR);
  orientCyl(s.fArmL, elL.x,elL.y,elL.z, haL.x,haL.y,haL.z, 1);
  orientCyl(s.fArmR, elR.x,elR.y,elR.z, haR.x,haR.y,haR.z, 1);
  // v7: forearm twist mass visible at ~35% of forearm (pronator teres bulge)
  if(s.faTwMassL) put(s.faTwMassL, faTwL); if(s.faTwMassR) put(s.faTwMassR, faTwR);
  put(s.fmassL, lp(elL,haL,0.35)); put(s.fmassR, lp(elR,haR,0.35));
  // v7: wrist segments (pisiform / ulnar styloid pop)
  if(s.wristL) put(s.wristL, wrL); if(s.wristR) put(s.wristR, wrR);
  const wlA=lp(elL,haL,0.70), wlB=lp(elL,haL,0.95); orientCyl(s.wrapL, wlA.x,wlA.y,wlA.z, wlB.x,wlB.y,wlB.z, 1.05);
  const wrA=lp(elR,haR,0.70), wrB=lp(elR,haR,0.95); orientCyl(s.wrapR, wrA.x,wrA.y,wrA.z, wrB.x,wrB.y,wrB.z, 1.05);
  put(s.gloveL, haL); put(s.gloveR, haR);
  put(s.thumbL, haL, 0.05, 0.02, 0.05); put(s.thumbR, haR, 0.05, 0.02, -0.05);

  // LEGS — hip/glute -> quad -> knee -> calf -> ankle/boot
  put(s.hipCapL, hipL); put(s.hipCapR, hipR);
  orientCyl(s.thighL, hipL.x,hipL.y,hipL.z, knL.x,knL.y,knL.z, 1);
  orientCyl(s.thighR, hipR.x,hipR.y,hipR.z, knR.x,knR.y,knR.z, 1);
  put(s.quadL, lp(hipL,knL,0.45), 0.04,0,0); put(s.quadR, lp(hipR,knR,0.45), 0.04,0,0);
  put(s.kneeL, knL); put(s.kneeR, knR);
  orientCyl(s.shinL, knL.x,knL.y,knL.z, ftL.x,ftL.y,ftL.z, 1);
  orientCyl(s.shinR, knR.x,knR.y,knR.z, ftR.x,ftR.y,ftR.z, 1);
  put(s.calfL, lp(knL,ftL,0.40), -0.04,0,0); put(s.calfR, lp(knR,ftR,0.40), -0.04,0,0);
  // v7: ankle = talocrural joint (lateral malleolus visible bump)
  put(s.ankleL, ankL, 0,0.02,0); put(s.ankleR, ankR, 0,0.02,0);
  put(s.bootL, ftL, 0.04,0,0); put(s.bootR, ftR, 0.04,0,0);
  if (typeof setFootPose==='function'){ const _flrY=((typeof RING!=='undefined'&&RING.floorY!=null)?RING.floorY:0)+0.05; setFootPose(s.bootL, knL, null, ftL, _flrY, true); setFootPose(s.bootR, knR, null, ftR, _flrY, false); } // v101.4: real foot articulation

  // Position premium character apparel accents dynamically
  if (s.beltBuckle) put(s.beltBuckle, p, 0.125, 0.05, 0);
  if (s.headBand) put(s.headBand, h, 0.035*_hs, 0.055*_hs, 0);
  if (s.deltPadL) put(s.deltPadL, shL, 0, 0, 0);
  if (s.deltPadR) put(s.deltPadR, shR, 0, 0, 0);
  if (s.kneePadL) put(s.kneePadL, knL, 0.02, 0, 0);
  if (s.kneePadR) put(s.kneePadR, knR, 0.02, 0, 0);
  if (s.wristPadL) put(s.wristPadL, wrL, 0, 0, 0);
  if (s.wristPadR) put(s.wristPadR, wrR, 0, 0, 0);

  // squash/stretch on torso when attacking impact
  if (this.squash !== 1) {
    s.torso.scale.x *= this.squash; s.torso.scale.z *= this.squash;
    s.torso.scale.y *= (2-this.squash);
    if (s.abdomen){ const aq=1+(this.squash-1)*(window.AB_GIVE!=null?window.AB_GIVE:1.6);     // lumbar softness — live AB GIVE control
      s.abdomen.scale.x *= aq; s.abdomen.scale.z *= aq; s.abdomen.scale.y *= (2-aq); }
  }
  // hit flash tint
  const ef = this.flash;
  for (const k in s) {
    const mat = s[k].material;
    if (mat && mat.emissive && k!=='aura' && k!=='eyeL' && k!=='eyeR') {
      mat.emissive.setRGB(ef*0.9, ef*0.2, ef*0.1);
    }
  }
  s.aura.position.set(p.x, p.y+0.3, p.z);
  if (this.model && typeof updateFighterModel==='function') updateFighterModel(this);
  if (window.BBODY) { try{ window.BBODY.sync(this); }catch(e){} }   // continuous skin mesh (opt-in)

  // --- DYNAMIC MATERIAL SWEAT RENDERING & GLOSS ---
  if (this.skinMat) {
    const exhaustLevel = this.stamina ? (100 - this.stamina) / 100 : 0;
    const targetRoughness = THREE.MathUtils.lerp(0.42, 0.18, exhaustLevel); // Sweat drops roughness to skin reflections
    const targetMetalness = THREE.MathUtils.lerp(0.0, 0.35, exhaustLevel);   // Sweat glosses skin highlights
    this.skinMat.roughness = THREE.MathUtils.lerp(this.skinMat.roughness, targetRoughness, 0.05);
    this.skinMat.metalness = THREE.MathUtils.lerp(this.skinMat.metalness, targetMetalness, 0.05);
    // NO needsUpdate — see the note in applyMesh. roughness/metalness are uniforms. skinMat is
    // SHARED across every body segment, so one bump here dirtied dozens of meshes at once, every
    // frame, for every fighter.
  }
  if (this.muscleMat && this.muscleMat !== this.skinMat) {
    const exhaustLevel = this.stamina ? (100 - this.stamina) / 100 : 0;
    const targetRoughness = THREE.MathUtils.lerp(0.42, 0.18, exhaustLevel);
    const targetMetalness = THREE.MathUtils.lerp(0.0, 0.35, exhaustLevel);
    this.muscleMat.roughness = THREE.MathUtils.lerp(this.muscleMat.roughness, targetRoughness, 0.05);
    this.muscleMat.metalness = THREE.MathUtils.lerp(this.muscleMat.metalness, targetMetalness, 0.05);
  }

  // --- CUMULATIVE PROBABILITY BLOOD dripping ---
  if (this.isBleeding && Math.random() < 0.04) {
    if (window.__addStainDecal) {
      window.__addStainDecal(h.x, h.z, 0.45 + Math.random() * 0.4, false);
    } else {
      window.dispatchEvent(new CustomEvent('spawn-decal', { detail: { x: h.x, z: h.z, type: 'blood' } }));
    }
  }
};

Fighter.prototype.updateShadow = function(){
  const wp = this.ragdoll ? this.V.pelvis.pos : this.worldJoint('pelvis');
  this.shadow.position.set(wp.x, RING.floorY + 0.02, wp.z);
  const h = clamp(wp.y, 0.2, 1.5);
  const sc = lerp(0.7, 1.15, (1.5-h)/1.3);
  this.shadow.scale.set(sc,sc,sc);
  this.shadow.material.opacity = lerp(0.25, 0.55, (1.5-h)/1.3);
};

Fighter.prototype.updateAura = function(dt){
  // character aura glow removed by design (momentum shows on the HUD bar instead)
  this.aura = 0;
  if (this.seg.aura) this.seg.aura.visible = false;
  this.squash = lerp(this.squash, 1, dt*9);   // squash/stretch decay (still used on impact)
};
