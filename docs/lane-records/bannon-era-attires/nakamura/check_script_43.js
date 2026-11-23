
// ============================================================================
// MENU MANAGEMENT
// ============================================================================
const OVERLAYS = ['mainMenu','pauseMenu','winnerMenu','creator','modelLab','tuneLab','studio','director','animBrowser'];
const PREVIEW_OVERLAYS = ['creator','modelLab','tuneLab','studio','director','animBrowser','winnerMenu'];
function hideAll(){ OVERLAYS.forEach(id=>{ var el=document.getElementById(id); if(el){ el.classList.add('hidden'); el.classList.remove('preview-dock'); } }); if(typeof freecamExit==='function')freecamExit(); var _fb=document.getElementById('freecamBtn'); if(_fb)_fb.style.display='none'; }
function show(id){ hideAll(); var el=document.getElementById(id); if(!el) return; el.classList.remove('hidden'); if(PREVIEW_OVERLAYS.indexOf(id)>=0 && typeof fighters!=='undefined' && fighters && fighters.length) el.classList.add('preview-dock'); var _fb=document.getElementById('freecamBtn'); if(_fb)_fb.style.display=(PREVIEW_OVERLAYS.indexOf(id)>=0 && fighters && fighters.length)?'flex':'none';
  try{ if(id==='mainMenu') document.body.classList.remove('match-live'); }catch(e){}   // leaving a match -> creation/dev tools reachable on the menu again
}

function pauseGame(){ if(gameState==='fight'){ gameState='pause'; show('pauseMenu'); } }
function resumeGame(){ if(gameState==='pause'){ gameState='fight'; try{ document.body.classList.add('match-live'); }catch(e){} hideAll(); } }

// ---- CREATION-SUITE PREVIEW: pause combat, focus + clean-pose the edited fighter, persist every edit live ----
function enterCreatePreview(idx){
  if(typeof idx==='number' && typeof modelSel!=='undefined'){ modelSel = (idx===1)?'p2':'p1'; }   // freecam + preview follow the edit target
  if(window.__cawPrevState===undefined) window.__cawPrevState = gameState;                          // remember where we came from (BEFORE any spawn)
  // CREATE-FROM-MENU: if there's no live body to sculpt yet, spawn a neutral
  // preview pair. Combat never advances in 'caw' state (the loop holds the sim),
  // so this is purely a mannequin to morph — no match actually starts.
  try{
    if(typeof fighters==='undefined' || !fighters || !fighters.length){
      if(typeof startFight==='function'){ if(!window.MATCH_SETUP) window.MATCH_SETUP={p1Name:'BANNON',p2Name:'VIPER',p1Control:'YOU',p2Control:'CPU'}; startFight(); }
    }
    if(typeof roundTimerInterval!=='undefined' && roundTimerInterval){ clearInterval(roundTimerInterval); roundTimerInterval=null; }   // no countdown during sculpting
  }catch(e){}
  gameState='caw';                                                                                // frozen editor state — the loop holds the sim, edits stay on screen
  try{ const f=(typeof fighterFor==='function')?fighterFor(modelSel):(fighters&&fighters[0]);
       if(f && !f.ragdoll && typeof POSE!=='undefined' && POSE.stance){                              // drop into a clean neutral stance so the morph reads clearly
         for(const j of JOINTS) f.J[j].snap(POSE.stance[j][0],POSE.stance[j][1],POSE.stance[j][2]);
         f.state='idle'; f.stateTime=0; f.vx=0; f.vz=0; f.momentum=0;
         if(f.wob) for(const j of JOINTS){ const w=f.wob[j]; w.x=w.y=w.z=w.vx=w.vy=w.vz=0; } }
  }catch(e){}
  var _fb=document.getElementById('freecamBtn'); if(_fb)_fb.style.display='flex';                    // orbit / pinch-zoom the model while editing
  try{ if(typeof freecamEnter==='function' && (typeof FREECAM==='undefined' || !FREECAM.on)) freecamEnter(); }catch(e){}   // frame the fighter as a live 3D preview above the dock
}
function exitCreatePreview(){
  if(typeof FREECAM!=='undefined' && FREECAM.on && typeof freecamExit==='function') freecamExit();
  var _fb=document.getElementById('freecamBtn'); if(_fb)_fb.style.display='none';
  gameState = (window.__cawPrevState!==undefined)?window.__cawPrevState:'fight';                     // resume exactly where we paused
  window.__cawPrevState=undefined;
}
window.enterCreatePreview=enterCreatePreview; window.exitCreatePreview=exitCreatePreview;

// ── STEP 1 OF THE EDITOR: SELECTING A WRESTLER HAS TO ACTUALLY SELECT THEM ─────────────────────
// The CAW front door drew a 121-name roster grid, and picking a name did this:
//     window.MATCH_SETUP.p1Name = name;  window.__cawEditTarget = name;  startEditor();
// __cawEditTarget is READ NOWHERE in this file, and MATCH_SETUP.p1Name is only consumed by
// startFight() — i.e. the next match, not the editor. MEASURED: clicked VIPER out of the grid; the
// live p1 fighter was still BANNON, no model rebound, the model lab did not even open. So the
// character select was 121 buttons wired to a dead variable, which is exactly the broken flow the
// owner described: there was no Step 1.
//
// This is the missing bind. It goes through MATCH_SETUP + startFight because that is the ONE proven
// path that rebuilds a fighter with the right identity, moveset, spec, attire and GLB — renaming a
// live fighter does not rebind their model (_charModelRequested is a one-shot guard, banked lesson).
// enterCreatePreview then freezes it in 'caw' state, so this spawns a MANNEQUIN, never a match.
//   bindEditTarget('VIPER')            -> edit Viper, his own default attire
//   bindEditTarget('VIPER','MDICKIE')  -> edit Viper wearing the MDickie base (Step 2, attire)
function bindEditTarget(name, altKey){
  if(!name) return null;
  var key = String(name).toUpperCase().replace(/[^A-Z0-9]/g,'_');
  var cur = null;
  try{ cur = (fighters && fighters[0] && fighters[0].opts && fighters[0].opts.name) || null; }catch(e){}
  var curAlt = (window.MATCH_SETUP && window.MATCH_SETUP.p1Alt) || null;
  var wantAlt = altKey || null;
  // already the right man in the right gear -> just re-enter the preview, don't rebuild the world
  if(cur === key && curAlt === wantAlt){ try{ enterCreatePreview(0); }catch(e){} return fighters[0]; }
  var prev = window.MATCH_SETUP || {};
  window.MATCH_SETUP = {
    p1Name: key,
    p2Name: prev.p2Name || 'VIPER',
    p1Alt:  wantAlt,
    p2Alt:  prev.p2Alt || null,
    p1Control: 'YOU', p2Control: 'CPU'
  };
  window.__cawEditTarget = key;                     // now a real value with a real reader (below)
  try{ if(typeof startFight==='function') startFight(); }catch(e){}
  try{ if(typeof roundTimerInterval!=='undefined' && roundTimerInterval){ clearInterval(roundTimerInterval); roundTimerInterval=null; } }catch(e){}
  try{ enterCreatePreview(0); }catch(e){}
  try{ if(typeof refreshModelUI==='function') refreshModelUI(); }catch(e){}
  return (typeof fighters!=='undefined' && fighters) ? fighters[0] : null;
}
// STEP 2: put the selected wrestler in a different set of gear, keeping their name and moves.
// Reads the SAME __cawEditTarget the select step wrote, so the two steps are genuinely chained.
function setEditAttire(altKey){
  var who = window.__cawEditTarget ||
            (typeof fighters!=='undefined' && fighters && fighters[0] && fighters[0].opts && fighters[0].opts.name) || 'BANNON';
  return bindEditTarget(who, altKey || null);
}
window.bindEditTarget = bindEditTarget;
window.setEditAttire  = setEditAttire;

// ============================================================================
// MOVE CREATOR
// ============================================================================
const creatorSel = { category:'STRIKE', position:'STANDING', gpos:'STANDARD', limb:'LEFT JAB', traj:'STRAIGHT', height:'MID', style:'BOXING', follow:'RESET STANCE' };
function wireOptGroup(groupId, key){
  const group = document.getElementById(groupId);
  group.querySelectorAll('.opt-chip').forEach(chip=>{
    chip.addEventListener('click', ()=>{
      group.querySelectorAll('.opt-chip').forEach(c=>c.classList.remove('selected'));
      chip.classList.add('selected');
      creatorSel[key] = chip.dataset.v;
    });
  });
}
function renderFighterPicker(){
  const row = document.getElementById('opt-fighter');
  if (!row) return;
  const names = ['BANNON', ...OPPONENTS.map(o=>o.name)];
  row.innerHTML='';
  names.forEach(nm=>{
    const chip=document.createElement('button');
    chip.className='opt-chip'+(nm===creatorTarget?' selected':'');
    chip.textContent=nm; chip.dataset.v=nm;
    chip.addEventListener('click',()=>{ creatorTarget=nm; renderFighterPicker(); renderMoveList(); });
    row.appendChild(chip);
  });
}
function renderMoveList(){
  const list = document.getElementById('moveList');
  list.innerHTML='';
  const set = getMoves(creatorTarget);
  const _clipNames = (typeof STUDIO!=='undefined' && STUDIO.clips) ? Object.keys(STUDIO.clips) : [];
  
  if (_clipNames.length < 10) {
    const headerRow = document.createElement('div');
    const fbxBtn = document.createElement('button');
    fbxBtn.className = 'editor-btn';
    fbxBtn.style.background = '#ff7a1a';
    fbxBtn.style.width = '100%';
    fbxBtn.style.marginBottom = '8px';
    fbxBtn.textContent = 'LOAD 80+ FBX MOCAP LIBRARY';
    fbxBtn.onclick = () => {
       fbxBtn.textContent = 'LOADING...';
       if(window.BANNON_LOAD_FBX_LIBRARY) {
          window.BANNON_LOAD_FBX_LIBRARY().then(()=>{
             renderMoveList();
             if(typeof renderClipChips==='function') renderClipChips();
          });
       }
    };
    headerRow.appendChild(fbxBtn);
    list.appendChild(headerRow);
  }

  set.forEach((m,i)=>{
    const row=document.createElement('div'); row.className='move-row';
    row.innerHTML=`<div class="move-info"><div class="move-name">${m.name}</div>
      <div class="move-stats">${m.cat} · ${m.limb} · ${m.traj} · ${m.height} · PWR ${m.power} · SPD ${m.speed}</div></div>`;
    const del=document.createElement('button'); del.className='move-del'; del.textContent='✕';
    const _sel=document.createElement('select'); _sel.className='move-anim';
    const _op=document.createElement('option'); _op.value=''; _op.textContent='\u2699 procedural'; _sel.appendChild(_op);
    _clipNames.forEach(function(n){ const o=document.createElement('option'); o.value=n; o.textContent='\u25B6 '+n; _sel.appendChild(o); });
    _sel.value=(m.clip && _clipNames.indexOf(m.clip)>=0)?m.clip:'';
    _sel.addEventListener('change',function(){ m.clip=_sel.value||null; });
    row.appendChild(_sel);
    const ed=document.createElement('button'); ed.className='move-del'; ed.textContent='\u270E'; ed.title='Load into Forge to edit & save as a NEW move'; ed.style.marginRight='4px';
    ed.addEventListener('click',()=>{ loadMoveIntoForge(m); });
    row.appendChild(ed);
    del.style.transition = 'all 0.15s ease-out';
    del.addEventListener('click',()=>{
      if (del.textContent === '✕') {
        del.textContent = 'SURE?';
        del.style.background = '#ffb000';
        del.style.color = '#000';
        del.style.padding = '4px 8px';
        del.style.fontWeight = 'bold';
        setTimeout(() => {
          if (del.textContent === 'SURE?') {
            del.textContent = '✕';
            del.style.background = '';
            del.style.color = '';
            del.style.padding = '';
            del.style.fontWeight = '';
          }
        }, 3000);
      } else {
        if(set.length>1){
          const mName = m.name;
          set.splice(i,1);
          renderMoveList();
          if (typeof showToast === 'function') {
            showToast(`Move "${mName}" successfully deleted.`);
          }
        }
      }
    });
    row.appendChild(del);
    list.appendChild(row);
  });
}
function _forgeSel(rowId, val){ if(val==null)return; var row=document.getElementById(rowId); if(!row)return; var chips=row.querySelectorAll('.opt-chip'); for(var i=0;i<chips.length;i++){ if(chips[i].getAttribute('data-v')===val){ chips[i].click(); return; } } }
function _forgeSlider(id, val){ var el=document.getElementById(id); if(!el)return; el.value=val; try{ el.dispatchEvent(new Event('input')); }catch(e){} }
function loadMoveIntoForge(m){ if(!m)return;
  var nm=document.getElementById('moveName'); if(nm) nm.value=((m.name||'MOVE')+' V2').toUpperCase().slice(0,22);
  _forgeSel('opt-category', m.cat||'STRIKE'); _forgeSel('opt-position', m.position||'STANDING'); _forgeSel('opt-gpos', m.gpos||'STANDARD');
  _forgeSel('opt-limb', m.limb||'LEFT JAB'); _forgeSel('opt-traj', m.traj||'STRAIGHT'); _forgeSel('opt-height', m.height||'MID');
  _forgeSel('opt-style', m.style||'BOXING'); _forgeSel('opt-follow', m.follow||'RESET STANCE');
  _forgeSlider('sl-power', m.power!=null?m.power:50); _forgeSlider('sl-speed', m.speed!=null?m.speed:70); _forgeSlider('sl-stamina', m.staminaCost!=null?m.staminaCost:14);
  if(typeof window!=='undefined'){ 
    window.studioMoveClip = m.clip||null; 
    if (window.renderClipChips) window.renderClipChips();
  }
  try{ if(nm)nm.scrollIntoView({behavior:'smooth',block:'center'}); }catch(e){}
}
function openCreator(){ renderFighterPicker(); renderMoveList(); show('creator'); if(typeof renderClipChips==='function'){try{renderClipChips();}catch(e){}} gameState = (gameState==='fight'||gameState==='pause')?'pause_creator':'menu_creator'; }

// ============================================================================
// FIGHTER 3D MODELS — visual library + load rigged .glb at runtime, bind to our rig
// ============================================================================
const MODEL_LIBRARY = [
  { name:'Procedural (legacy)', url:null, builtin:true },
  // AAA authored bases — rigged GLBs whose blendshapes/bone-scale are driven by each character's
  // CAW/DNA via applyShapeMorphs (DNA_TO_MORPH contract). Opt-in per character/side; the procedural
  // body stays the default so attire/hair/face identity isn't lost until these carry textures.
  { name:'Wrestler Base (AAA)', url:'assets/models/wrestler_base.glb' },
  { name:'X Bot (dense)', url:'assets/models/xbot.glb' },
  // CANON authored bodies (Tripo, texture-baked). Named-part GLBs (pelvis/chest/head/…) that the
  // auto-rig binds to the fight skeleton — these are the correct AAA attires for the canon leads.
  // Identity verified by baked texture: BANNON = steel mask + blond dreads + vale tudo trunks;
  // MAIME = white skull facepaint + jeans/chains; MAIME (Tattered) = skull paint + tattered graphics.
  { name:'BANNON (canon)', url:'assets/models/BANNON_repaired.glb', charKey:'BANNON' },
  { name:'MAIME (canon)', url:'assets/models/MAIME_repaired.glb', charKey:'MAIME' },
  { name:'MAIME · Tattered', url:'assets/models/MAIME_tattered.glb', charKey:'MAIME' },
  // ONYX (new canon character) — darker-skinned woman, white chola/vamp facepaint, spiked corset.
  // *_skinned versions from OUR auto-rigger (tools/rigready/skin.cjs): ONE continuous mesh + 16-bone
  // Mixamo-named skeleton + smooth blended weights — deforms like Mixamo output, seams impossible.
  { name:'ONYX · Chola/Spiked', url:'assets/models/ONYX_skinned.glb', charKey:'ONYX' },
  { name:'ONYX · Corset/Vamp', url:'assets/models/ONYX_corset_skinned.glb', charKey:'ONYX' },
  { name:'BANNON · Heavyweight', url:'assets/models/BANNON_muscular_skinned.glb', charKey:'BANNON' },
  { name:'CODY · Wrestling Gear', url:'assets/models/CODY_gear_skinned.glb', charKey:'CODY_CALLAHAN' },
  // CAIN ELIAS "The Executioner" (canon, owner-made) — Undertaker-inspired: leather coat/tie entrance
  // gear + snakeskin-pants street attire. Auto-skinned (v4.2) from the owner's Tripo uploads.
  { name:'CAIN ELIAS · Ring/Entrance', url:'assets/models/CAIN_ELIAS_ring_repaired.glb', charKey:'CAIN_ELIAS' },
  { name:'CAIN ELIAS · Snakeskin', url:'assets/models/CAIN_ELIAS_snakeskin_repaired.glb', charKey:'CAIN_ELIAS' },
  { name:'STICK UP · Jackboy', url:'assets/models/STICKUP_HQ.glb', charKey:'STICK_UP' },
  { name:'CIPHER', url:'assets/models/CIPHER_repaired.glb', charKey:'CIPHER' },
  { name:'ECHO', url:'assets/models/ECHO_repaired.glb', charKey:'ECHO' },
  { name:'ONYX · Street', url:'assets/models/ONYX_street_repaired.glb', charKey:'ONYX' },
  { name:'ONYX · Straightjacket', url:'assets/models/ONYX_straightjacket_repaired.glb', charKey:'ONYX' },
  { name:'CODY · Sober', url:'assets/models/CODY_sober_repaired.glb', charKey:'CODY_CALLAHAN' },
  { name:'CODY · Stressed', url:'assets/models/CODY_stressed_repaired.glb', charKey:'CODY_CALLAHAN' },
  // CIPHER alt attires (owner-made, Onyx's stable) + CAIN ELIAS wrestling gear — auto-skinned v4.2.
  { name:'CIPHER · Minion', url:'assets/models/CIPHER_minion_repaired.glb', charKey:'CIPHER' },
  { name:'CIPHER · Feral', url:'assets/models/CIPHER_feral_v2.glb', charKey:'CIPHER' },
  { name:'CAIN ELIAS · Wrestling Gear', url:'assets/models/CAIN_ELIAS_gear_repaired.glb', charKey:'CAIN_ELIAS' },
  // 2026-07-12 owner drops: HALL NIGHTER (Book 6 canon, Showstopper/HBK archetype) + STATIC
  // (game-only, Onyx's stable — Enzo-style motor-mouth spitfire) with alt attire.
  { name:'HALL NIGHTER (canon)', url:'assets/models/HALL_NIGHTER_repaired.glb', charKey:'HALL_NIGHTER' },
  { name:'STATIC', url:'assets/models/STATIC_repaired.glb', charKey:'STATIC' },
  { name:'STATIC · Attire 2', url:'assets/models/STATIC_alt_repaired.glb', charKey:'STATIC' },
  // 2026-07-13 owner drop — new canon + stable models (auto-skinned v4.2, multi-attire):
  { name:'HOLLOW', url:'assets/models/HOLLOW_repaired.glb', charKey:'HOLLOW' },
  { name:'EDWIN KENNEDY · Mustached Mogul', url:'assets/models/EDWIN_KENNEDY_repaired.glb', charKey:'EDWIN_KENNEDY' },
  { name:'EDWIN KENNEDY · Unchained', url:'assets/models/EDWIN_KENNEDY_unchained_v2.glb', charKey:'EDWIN_KENNEDY' },
  { name:'PABLO · Minotaur (painted)', url:'assets/models/PABLO_repaired.glb', charKey:'PABLO' },
  { name:'PABLO · Golden Bull', url:'assets/models/PABLO_goldenbull_repaired.glb', charKey:'PABLO' },
  { name:'PABLO · Black Reign', url:'assets/models/PABLO_blackreign_repaired.glb', charKey:'PABLO' },
  { name:'QUEEN TYNESHIA · Ring Gear', url:'assets/models/TYNESHIA_repaired.glb', charKey:'QUEEN_TYNESHIA' },
  { name:'QUEEN TYNESHIA · Street/Manager', url:'assets/models/TYNESHIA_street_repaired.glb', charKey:'QUEEN_TYNESHIA' },
  { name:'TRIPLE XXX · Attire 1', url:'assets/models/TRIPLE_XXX_repaired.glb', charKey:'TRIPLE_XXX' },
  { name:'TRIPLE XXX · Blue Tights', url:'assets/models/TRIPLE_XXX_tights_repaired.glb', charKey:'TRIPLE_XXX' },
  { name:'TRIPLE XXX · Blue Trunks', url:'assets/models/TRIPLE_XXX_trunks_repaired.glb', charKey:'TRIPLE_XXX' },
  { name:'TRIPLE XXX · Suit/Manager', url:'assets/models/TRIPLE_XXX_suit_repaired.glb', charKey:'TRIPLE_XXX' },
  { name:'EL TORO DE ORO · Matador', url:'assets/models/EL_TORO_DE_ORO_repaired.glb', charKey:'EL_TORO_DE_ORO' },
  { name:'STAN "HONEY" COMBS · Ring Gear', url:'assets/models/STAN_COMBS_gear_repaired.glb', charKey:'STAN_COMBS' },
  // 2026-07-14 owner drop — new + game-only fighters (auto-skinned v4.4 A-pose rigger, decimated):
  { name:'VIPER · Default', url:'assets/models/VIPER.glb', charKey:'VIPER' },
  { name:'BRUTUS', url:'assets/models/BRUTUS_repaired.glb', charKey:'BRUTUS' },
  { name:'TITAN · Attire 1', url:'assets/models/TITAN_v2.glb', charKey:'TITAN' },
  { name:'TITAN · White/Masked', url:'assets/models/TITAN_white_v2.glb', charKey:'TITAN' },
  { name:'TITAN · Unmasked', url:'assets/models/TITAN_unmasked_repaired.glb', charKey:'TITAN' },
  { name:'KOBRA', url:'assets/models/KOBRA.glb', charKey:'KOBRA' },
  { name:'MASTER SENSEI · Sauce', url:'assets/models/MASTER_SENSEI_repaired.glb', charKey:'MASTER_SENSEI' },
  { name:'MASTER SENSEI · Rose', url:'assets/models/MASTER_SENSEI_rose_repaired.glb', charKey:'MASTER_SENSEI' },
  { name:'WRECK PATTERSON · Default', url:'assets/models/WRECK_PATTERSON.glb', charKey:'WRECK_PATTERSON' },
  { name:'WRECK PATTERSON · Title Tee', url:'assets/models/WRECK_PATTERSON_attire2_repaired.glb', charKey:'WRECK_PATTERSON' },
  { name:'WRECK PATTERSON · Graphic Tee', url:'assets/models/WRECK_PATTERSON_attire3_repaired.glb', charKey:'WRECK_PATTERSON' },
  { name:'WRECK PATTERSON · God Within', url:'assets/models/WRECK_PATTERSON_godwithin_repaired.glb', charKey:'WRECK_PATTERSON' },
  { name:'FINXSSE · NPC (No Problem Crashin)', url:'assets/models/NPC_FINXSSE_repaired.glb', charKey:'FINXSSE' },
  { name:'AARON RUBEN · Textbook', url:'assets/models/AARON_RUBEN.glb', charKey:'AARON_RUBEN' },
  { name:'CAIN ELIAS · God Within', url:'assets/models/CAIN_ELIAS_godwithin_repaired.glb', charKey:'CAIN_ELIAS' },
  { name:'King', url:'embedded:king' },
  { name:'Referee', url:'embedded:ref' },
  { name:'Chun-Li', url:'embedded:chunli' },
  { name:'Jin', url:'embedded:jin' },
  { name:'Robin Mask', url:'embedded:robinmask' },

  // --- imported models (web-upgrade models lane, 2026-11-19) — generated, see tools/models/gen_model_wiring.py ---
  // Static entries are display-only (they cannot articulate in-ring) and are labeled as such.
  { name:'CAIN ELIAS · WH Tripo attire 1', url:'assets/characters/cain_elias/cain_elias_attire01.glb', charKey:'CAIN_ELIAS' },
  { name:'CAIN ELIAS · WH Tripo attire 2 (static — display only)', url:'assets/characters/cain_elias/cain_elias_attire02.glb', charKey:'CAIN_ELIAS' },
  { name:'CAIN ELIAS · Ring / entrance / cutscene gear', url:'assets/characters/cain_elias/cain_elias_attire03.glb', charKey:'CAIN_ELIAS' },
  { name:'CAIN ELIAS · Snakeskin attire', url:'assets/characters/cain_elias/cain_elias_attire04.glb', charKey:'CAIN_ELIAS' },
  { name:'CAIN ELIAS · God Within enforcer', url:'assets/characters/cain_elias/cain_elias_attire05.glb', charKey:'CAIN_ELIAS' },
  { name:'EDWIN J. KENNEDY · Unchained (chains) attire 3', url:'assets/characters/edwin_kennedy/edwin_kennedy_attire01.glb', charKey:'EDWIN_KENNEDY' },
  { name:'EDWIN J. KENNEDY · Ring attire 1 Mustached Mogul', url:'assets/characters/edwin_kennedy/edwin_kennedy_attire02.glb', charKey:'EDWIN_KENNEDY' },
  { name:'JAGER · Model 1', url:'assets/characters/jager/jager_attire01.glb', charKey:'JAGER' },
  { name:'JAGER · No beard', url:'assets/characters/jager/jager_attire02.glb', charKey:'JAGER' },
  { name:'JAGER · Trench coat', url:'assets/characters/jager/jager_attire03.glb', charKey:'JAGER' },
  { name:'MASTER SENSEI · Goku Black / Rosé attire', url:'assets/characters/master_sensei/master_sensei_attire01.glb', charKey:'MASTER_SENSEI' },
  { name:'PABLO · Golden Bull gold attire', url:'assets/characters/pablo/pablo_attire01.glb', charKey:'PABLO' },
  { name:'PABLO · Black Reign attire', url:'assets/characters/pablo/pablo_attire02.glb', charKey:'PABLO' },
  { name:'TARZANIAN DEVIL · Attire 2', url:'assets/characters/tarzanian_devil/tarzanian_devil_attire01.glb', charKey:'TARZANIAN_DEVIL' },
  { name:'TITAN · Attire 1 (blue/yellow)', url:'assets/characters/titan/titan_attire01.glb', charKey:'TITAN' },
  { name:'TITAN · White mask (hi-res)', url:'assets/characters/titan/titan_attire02.glb', charKey:'TITAN' },
  { name:'TITAN · Legacy (masked)', url:'assets/models/TITAN.glb', charKey:'TITAN' },
  { name:'TITAN · Legacy (white mask)', url:'assets/models/TITAN_white.glb', charKey:'TITAN' },
  { name:'TITAN · Legacy (unmasked)', url:'assets/models/TITAN_unmasked.glb', charKey:'TITAN' },
  { name:'WRECK PATTERSON · Yellow title-fight tee', url:'assets/characters/wreck_patterson/wreck_patterson_attire01.glb', charKey:'WRECK_PATTERSON' },
  { name:'WRECK PATTERSON · Grim reaper tee', url:'assets/characters/wreck_patterson/wreck_patterson_attire02.glb', charKey:'WRECK_PATTERSON' },
  { name:'WRECK PATTERSON · God Within demon attire', url:'assets/characters/wreck_patterson/wreck_patterson_attire03.glb', charKey:'WRECK_PATTERSON' },
  { name:'KIKO TANAKA · Default', url:'assets/models/2k26/muta/muta_default.glb', charKey:'KIKO_TANAKA' },
  { name:'KIKO TANAKA · Robed / hooded (Tripo)', url:'assets/characters/kiko_tanaka/kiko_tanaka_attire01.glb', charKey:'KIKO_TANAKA' },
  { name:'KIKO TANAKA · Unrobed ghost Tanaka / Rave (Tripo)', url:'assets/characters/kiko_tanaka/kiko_tanaka_attire02.glb', charKey:'KIKO_TANAKA' },
  { name:'CYBORG STICK-UP · Attire 1 (human, full hair)', url:'assets/characters/cyborg_stick_up/cyborg_stick_up_attire01.glb', charKey:'STICK_UP' },
  { name:'CYBORG STICK-UP · Attire 2 (mean, robotic)', url:'assets/characters/cyborg_stick_up/cyborg_stick_up_attire02.glb', charKey:'STICK_UP' },
  { name:'VAIN ABEL · Attire 1', url:'assets/characters/vain_abel/vain_abel_attire01.glb', charKey:'VAIN_ABEL' },
  { name:'VAIN ABEL · Attire 2', url:'assets/characters/vain_abel/vain_abel_attire02.glb', charKey:'VAIN_ABEL' },
  { name:'VAIN ABEL · Attire 3', url:'assets/characters/vain_abel/vain_abel_attire03.glb', charKey:'VAIN_ABEL' },
  { name:'VAIN ABEL · Attire 4 Half-mask, Horror of the Haze', url:'assets/characters/vain_abel/vain_abel_attire04.glb', charKey:'VAIN_ABEL' },
  { name:'BUFFALO BILL · Attire 1 (static — display only)', url:'assets/characters/buffalo_bill/buffalo_bill_attire01.glb', charKey:'BUFFALO_BILL' },
  { name:'BUFFALO BILL · Attire 2 (static — display only)', url:'assets/characters/buffalo_bill/buffalo_bill_attire02.glb', charKey:'BUFFALO_BILL' },
  { name:'BUFFALO BILL · Attire 3 Ashes (hooded)', url:'assets/characters/buffalo_bill/buffalo_bill_attire03.glb', charKey:'BUFFALO_BILL' },
  { name:'KANYE WEST · Default — Champion hoodie (Kanye West Add-On Ped)', url:'assets/characters/ronye/ronye.glb', charKey:'RONYE' },   { name:'YOSHIMITSU · Default', url:'assets/characters/trap_shinobi/trap_shinobi.glb', charKey:'TRAP_SHINOBI' },
  { name:'PANTERA · Attire 1 Leo man (owner Tripo original) (static — display only)', url:'assets/characters/pantera/pantera_attire01.glb', charKey:'PANTERA' },
  { name:'PANTERA · Attire 1 Leo man rigged build', url:'assets/characters/pantera/pantera_attire02.glb', charKey:'PANTERA' },
  { name:'PANTERA · Attire 2 Leopard King (refit rig + 4-bone tail)', url:'assets/characters/pantera/pantera_attire03.glb', charKey:'PANTERA' },
  { name:'YUKIHYŌ · Attire 1', url:'assets/characters/yukihyo/yukihyo_attire01.glb', charKey:'YUKIHYO' },
  { name:'YUKIHYŌ · Attire 2 Bobcat Pride', url:'assets/characters/yukihyo/yukihyo_attire02.glb', charKey:'YUKIHYO' },
  { name:'YUKIHYŌ · Attire 3 Tiger King', url:'assets/characters/yukihyo/yukihyo_attire03.glb', charKey:'YUKIHYO' },
  { name:'KING TYRANT · Attire 1 White Tyrant', url:'assets/characters/king_tyrant/king_tyrant_attire01.glb', charKey:'KING_TYRANT' },
  { name:'KING TYRANT · Attire 2 Tyrant King (crown + cape) (static — display only)', url:'assets/characters/king_tyrant/king_tyrant_attire02.glb', charKey:'KING_TYRANT' },
  { name:'KING TYRANT · Attire 3 Black Snow (static — display only)', url:'assets/characters/king_tyrant/king_tyrant_attire03.glb', charKey:'KING_TYRANT' },
  { name:'KING TYRANT · Attire 4 Fight Gear (static — display only)', url:'assets/characters/king_tyrant/king_tyrant_attire04.glb', charKey:'KING_TYRANT' },
  { name:'STAR · Attire 1', url:'assets/characters/star/star_attire01.glb', charKey:'STAR' },
  { name:'STAR · Attire 2 (static — display only)', url:'assets/characters/star/star_attire02.glb', charKey:'STAR' },
  { name:'STAR · Attire 3 (static — display only)', url:'assets/characters/star/star_attire03.glb', charKey:'STAR' },
  { name:'KRONOS · Attire 1', url:'assets/characters/kronos/kronos_attire01.glb', charKey:'KRONOS' },
  { name:'KRONOS · Attire 2 TimberWolf', url:'assets/characters/kronos/kronos_attire02.glb', charKey:'KRONOS' },
  { name:'KRONOS · Attire 3 TimberWolf Fully Suited (static — display only)', url:'assets/characters/kronos/kronos_attire03.glb', charKey:'KRONOS' },
  { name:'THEORY · Attire 1 (static — display only)', url:'assets/characters/theory/theory_attire01.glb', charKey:'THEORY' },
  { name:'THEORY · Attire 2 (static — display only)', url:'assets/characters/theory/theory_attire02.glb', charKey:'THEORY' },
  { name:'THEORY · Attire 3 (static — display only)', url:'assets/characters/theory/theory_attire03.glb', charKey:'THEORY' },
  { name:'THEORY · Attire 4 (static — display only)', url:'assets/characters/theory/theory_attire04.glb', charKey:'THEORY' },
  { name:'THEORY · Attire 1 (rigged)', url:'assets/characters/theory/theory_attire01_rigged.glb', charKey:'THEORY' },
  { name:'AWA POP · Attire 1 (static — display only)', url:'assets/characters/awa_pop/awa_pop_attire01.glb', charKey:'AWA_POP' },
  { name:'AWA POP · Attire 2', url:'assets/characters/awa_pop/awa_pop_attire02.glb', charKey:'AWA_POP' },
  { name:'KINPO · Attire 1', url:'assets/characters/kinpo/kinpo_attire01.glb', charKey:'KINPO' },
  { name:'KINPO · Attire 2 (static — display only)', url:'assets/characters/kinpo/kinpo_attire02.glb', charKey:'KINPO' },
  { name:'MICHIKO · Attire 1', url:'assets/characters/michiko/michiko_attire01.glb', charKey:'MICHIKO' },
  { name:'MICHIKO · Attire 2', url:'assets/characters/michiko/michiko_attire02.glb', charKey:'MICHIKO' },
  { name:'BRUNO · Attire 1 Jack Sparrow (static — display only)', url:'assets/characters/bruno/bruno_attire01.glb', charKey:'BRUNO' },
  { name:'BRUNO · Attire 2 Sail the Sea', url:'assets/characters/bruno/bruno_attire02.glb', charKey:'BRUNO' },
  { name:'DOC FRANK · Attire 1 post-transform', url:'assets/characters/doc_frank/doc_frank_attire01.glb', charKey:'DOC_FRANK' },
  { name:'DOC FRANK · Attire 3 base', url:'assets/characters/doc_frank/doc_frank_attire02.glb', charKey:'DOC_FRANK' },
  { name:'DOC FRANK · Attire 3 transformed', url:'assets/characters/doc_frank/doc_frank_attire03.glb', charKey:'DOC_FRANK' },
  { name:'KEVIN · Attire', url:'assets/characters/kevin/kevin_attire01.glb', charKey:'KEVIN' },
  { name:'CORNERSTONE · Attire 1', url:'assets/characters/cornerstone/cornerstone_attire01.glb', charKey:'CORNERSTONE' },
  { name:'PURPLE RAIN · Attire 1', url:'assets/characters/purple_rain/purple_rain_attire01.glb', charKey:'PURPLE_RAIN' },
  { name:'SCIMITAR · Attire 1', url:'assets/characters/scimitar/scimitar_attire01.glb', charKey:'SCIMITAR' },
  { name:'SILVERTONGUE · Attire 1', url:'assets/characters/silvertongue/silvertongue_attire01.glb', charKey:'SILVERTONGUE' },
  { name:'SKULL · Attire 1', url:'assets/characters/skull/skull_attire01.glb', charKey:'SKULL' },
  { name:'ZUI · Attire 1 Drunken Monk', url:'assets/characters/zui/zui_attire01.glb', charKey:'ZUI' },
  { name:'PERK SPANGLED · No Mercy model, CPU-rigged', url:'assets/models/PERK_SPANGLED_rigged.glb', charKey:'PERK_SPANGLED' },
  { name:'PERK SPANGLED · No Mercy model, raw drop-in (static — display only)', url:'assets/models/dropins/PERK_SPANGLED.glb', charKey:'PERK_SPANGLED' },
  { name:'STONE CORE · No Mercy model, CPU-rigged', url:'assets/models/STONE_CORE_rigged.glb', charKey:'STONE_CORE' },
  { name:'STONE CORE · No Mercy model, raw drop-in (static — display only)', url:'assets/models/dropins/STONE_CORE.glb', charKey:'STONE_CORE' },
  { name:'O. GODD DAMME · No Mercy model, CPU-rigged', url:'assets/models/O_GODD_DAMME_rigged.glb', charKey:'O_GODD_DAMME' },
  { name:'O. GODD DAMME · No Mercy model, raw drop-in (static — display only)', url:'assets/models/dropins/O_GODD_DAMME.glb', charKey:'O_GODD_DAMME' },
  { name:'WILDEBEEST · No Mercy model, CPU-rigged', url:'assets/models/WILDEBEEST_rigged.glb', charKey:'WILDEBEEST' },
  { name:'WILDEBEEST · No Mercy model, raw drop-in (static — display only)', url:'assets/models/dropins/WILDEBEEST.glb', charKey:'WILDEBEEST' },
  { name:'BANNON · Rigged (UniRig)', url:'assets/models/BANNON_rigged.glb', charKey:'BANNON' },
  { name:'BANNON · Repaired rig', url:'assets/models/BANNON_repaired.glb', charKey:'BANNON' },
  { name:'BANNON · Muscular skinned', url:'assets/models/BANNON_muscular_skinned.glb', charKey:'BANNON' },
  { name:'BANNON · Muscular rig28', url:'assets/models/BANNON_muscular_rig28.glb', charKey:'BANNON' },
  { name:'BANNON · Muscular (static) (static — display only)', url:'assets/models/BANNON_muscular.glb', charKey:'BANNON' },
  { name:'BANNON · Muscular rig-ready (static) (static — display only)', url:'assets/models/BANNON_muscular_rigready.glb', charKey:'BANNON' },
  { name:'BANNON · Base (static) (static — display only)', url:'assets/models/BANNON.glb', charKey:'BANNON' },
  { name:'VIPER · Rigged', url:'assets/models/VIPER.glb', charKey:'VIPER' },
  { name:'KAGE · No Mercy + CAW parts-mix, CPU-rigged', url:'assets/models/KAGE_rigged.glb', charKey:'KAGE' },
  { name:'BRUTUS · Repaired rig', url:'assets/models/BRUTUS_repaired.glb', charKey:'BRUTUS' },
  { name:'BRUTUS · Rigged (meshopt)', url:'assets/models/BRUTUS.glb', charKey:'BRUTUS' },
  { name:'ZEPHYR · No Mercy + CAW parts-mix, CPU-rigged', url:'assets/models/ZEPHYR_rigged.glb', charKey:'ZEPHYR' },
  { name:'MORTUS · No Mercy + CAW parts-mix, CPU-rigged', url:'assets/models/MORTUS_rigged.glb', charKey:'MORTUS' },
  { name:'GOLEM · No Mercy + CAW parts-mix, CPU-rigged', url:'assets/models/GOLEM_rigged.glb', charKey:'GOLEM' },
  { name:'RONIN · No Mercy + CAW parts-mix, CPU-rigged', url:'assets/models/RONIN_rigged.glb', charKey:'RONIN' },
  { name:'ATLAS VANCE · No Mercy + CAW parts-mix, CPU-rigged', url:'assets/models/ATLAS_VANCE_rigged.glb', charKey:'ATLAS_VANCE' },
  { name:'AUSTIN THEORY · Vision', url:'assets/models/2k26/austin_theory/austin_theory_vision.glb', charKey:'AUSTIN_THEORY' },
  { name:'BIG E · NXT', url:'assets/models/2k26/big_e/big_e_nxt.glb', charKey:'BIG_E' },
  { name:'BIG E · Outfit', url:'assets/models/2k26/big_e/big_e_outfit.glb', charKey:'BIG_E' },
  { name:'BIG E · 2012', url:'assets/models/2k26/big_e/big_e_2012.glb', charKey:'BIG_E' },
  { name:'CM PUNK · Joemashups', url:'assets/models/2k26/cm_punk/cm_punk_joemashups.glb', charKey:'CM_PUNK' },
  { name:'CM PUNK · WM42', url:'assets/models/2k26/cm_punk/cm_punk_wm42.glb', charKey:'CM_PUNK' },
  { name:'EDGE · Rated RKO', url:'assets/models/2k26/edge/edge_rated_rko.glb', charKey:'EDGE' },
  { name:'FINN BÁLOR · 2026', url:'assets/models/2k26/finn_balor/finn_balor_2026.glb', charKey:'FINN_BALOR' },
  { name:'FINN BÁLOR · Demon 20', url:'assets/models/2k26/finn_balor/finn_balor_demon_20.glb', charKey:'FINN_BALOR' },
  { name:'JOHN CENA · SNME', url:'assets/models/2k26/john_cena/john_cena_snme.glb', charKey:'JOHN_CENA' },
  { name:'LOGAN PAUL · Vision', url:'assets/models/2k26/logan_paul/logan_paul_vision.glb', charKey:'LOGAN_PAUL' },
  { name:'RANDY ORTON · Retro', url:'assets/models/2k26/randy_orton/randy_orton_retro.glb', charKey:'RANDY_ORTON' },
  { name:'RANDY ORTON · Rated RKO', url:'assets/models/2k26/randy_orton/randy_orton_rated_rko.glb', charKey:'RANDY_ORTON' },
  { name:'RANDY ORTON · Retro Polo', url:'assets/models/2k26/randy_orton/randy_orton_retro_polo.glb', charKey:'RANDY_ORTON' },
  { name:'RANDY ORTON · Retro Tee', url:'assets/models/2k26/randy_orton/randy_orton_retro_tee.glb', charKey:'RANDY_ORTON' },
  { name:'RANDY ORTON · WM42', url:'assets/models/2k26/randy_orton/randy_orton_wm42.glb', charKey:'RANDY_ORTON' },
  { name:'TEST · Default', url:'assets/models/2k26/test/test_default.glb', charKey:'TEST' },
  { name:'BRON BREAKKER · Backlash', url:'assets/models/2k26/bron_breakker/bron_breakker_backlash.glb', charKey:'BRON_BREAKKER' },
  { name:'BRON BREAKKER · Outfit', url:'assets/models/2k26/bron_breakker/bron_breakker_outfit.glb', charKey:'BRON_BREAKKER' },
  { name:'EL GRANDE AMERICANO · Default', url:'assets/models/2k26/el_grande_americano/el_grande_americano_default.glb', charKey:'EL_GRANDE_AMERICANO' },
  { name:'ISHOWSPEED · WM42', url:'assets/models/2k26/ishowspeed/ishowspeed_wm42.glb', charKey:'ISHOWSPEED' },
  { name:'KELLY KELLY · Default', url:'assets/models/2k26/kelly_kelly/kelly_kelly_default.glb', charKey:'KELLY_KELLY' },
  { name:'KENDAL GREY · Default', url:'assets/models/2k26/kendal_grey/kendal_grey_default.glb', charKey:'KENDAL_GREY' },
  { name:'KENDAL GREY · Outfit', url:'assets/models/2k26/kendal_grey/kendal_grey_outfit.glb', charKey:'KENDAL_GREY' },
  { name:'NIC NEMETH · 2026', url:'assets/models/2k26/nic_nemeth/nic_nemeth_2026.glb', charKey:'NIC_NEMETH' },
  { name:'ROMAN REIGNS · Joemashups', url:'assets/models/2k26/roman_reigns/roman_reigns_joemashups.glb', charKey:'ROMAN_REIGNS' },
  { name:'ROMAN REIGNS · WM42', url:'assets/models/2k26/roman_reigns/roman_reigns_wm42.glb', charKey:'ROMAN_REIGNS' },
  { name:'RUSEV · WM42', url:'assets/models/2k26/rusev/rusev_wm42.glb', charKey:'RUSEV' },
  { name:'TORRIE WILSON · Default', url:'assets/models/2k26/torrie_wilson/torrie_wilson_default.glb', charKey:'TORRIE_WILSON' },
  { name:'PAC · 2026', url:'assets/models/2k26/pac/pac_26_default.glb', charKey:'PAC' },
  { name:'PAC · NXT Neville', url:'assets/models/2k26/pac/pac_nxt_neville.glb', charKey:'PAC' },
  { name:'PAC · Outfit', url:'assets/models/2k26/pac/pac_26_outfit.glb', charKey:'PAC' },
  { name:'THE BOOGEYMAN · Default', url:'assets/models/2k26/boogeyman/boogeyman_default.glb', charKey:'BOOGEYMAN' },
  { name:'RICOCHET · PWG', url:'assets/models/2k26/ricochet/ricochet_pwg.glb', charKey:'RICOCHET' },
  { name:'SCOTT HALL · Default', url:'assets/models/2k26/scott_hall/scott_hall_default.glb', charKey:'SCOTT_HALL' },
  { name:'SCOTT HALL · Kilt', url:'assets/models/2k26/scott_hall/scott_hall_kilt.glb', charKey:'SCOTT_HALL' },
  { name:'SCOTT HALL · Lone Wolf', url:'assets/models/2k26/scott_hall/scott_hall_lone_wolf.glb', charKey:'SCOTT_HALL' },
  { name:'SCOTT HALL · nWo', url:'assets/models/2k26/scott_hall/scott_hall_nwo.glb', charKey:'SCOTT_HALL' },
  { name:'SCOTT HALL · White nWo', url:'assets/models/2k26/scott_hall/scott_hall_white_nwo.glb', charKey:'SCOTT_HALL' },
  { name:'SCOTT HALL · Wolfpac Black', url:'assets/models/2k26/scott_hall/scott_hall_wolfpac_black.glb', charKey:'SCOTT_HALL' },
  { name:'SCOTT HALL · Wolfpac Red', url:'assets/models/2k26/scott_hall/scott_hall_wolfpac_red.glb', charKey:'SCOTT_HALL' },
  { name:'GANGREL · Default', url:'assets/models/2k20/gangrel/gangrel_default.glb', charKey:'GRAVE' },
  { name:'GANGREL · Street Clothes', url:'assets/models/2k20/gangrel/gangrel_gear_full.glb', charKey:'GRAVE' },
  { name:'RIC FLAIR · Starrcade 87', url:'assets/models/2k26/ric_flair/ric_flair_starrcade_87.glb', charKey:'RIC_FLAIR' },
  { name:'RIC FLAIR · Clash Of The Champions Xxxi', url:'assets/models/2k26/ric_flair/ric_flair_clash_of_the_champions_xxxi.glb', charKey:'RIC_FLAIR' },
  { name:'RIC FLAIR · Bash At The Beach 97', url:'assets/models/2k26/ric_flair/ric_flair_bash_at_the_beach_97.glb', charKey:'RIC_FLAIR' },
  { name:'RIC FLAIR · Great American Bash 97', url:'assets/models/2k26/ric_flair/ric_flair_great_american_bash_97.glb', charKey:'RIC_FLAIR' },
  { name:'TITUS O\'NEIL · Default', url:'assets/models/2k26/titus_oneil/titus_oneil_default.glb', charKey:'TITUS_ONEIL' },
  { name:'TITUS O\'NEIL · 2019', url:'assets/models/2k26/titus_oneil/titus_oneil_2019.glb', charKey:'TITUS_ONEIL' },
  { name:'TITUS O\'NEIL · Suit', url:'assets/models/2k26/titus_oneil/titus_oneil_suit.glb', charKey:'TITUS_ONEIL' },
  { name:'AJ STYLES · Default', url:'assets/models/2k26/aj_styles/aj_styles_default.glb', charKey:'AJ_STYLES' },
  { name:'KARL ANDERSON · Default', url:'assets/models/2k26/karl_anderson/karl_anderson_default.glb', charKey:'KARL_ANDERSON' },
  { name:'THE MIZ · Default', url:'assets/models/2k26/the_miz/the_miz_default.glb', charKey:'THE_MIZ' },
  { name:'CACTUS JACK · Default', url:'assets/models/2k26/cactus_jack/cactus_jack_default.glb', charKey:'CACTUS_JACK' },
  { name:'CACTUS JACK · No Way Out', url:'assets/models/2k26/cactus_jack/cactus_jack_nowayout.glb', charKey:'CACTUS_JACK' },
  { name:'CACTUS JACK · Classic - Icon Mangle', url:'assets/models/2k26/cactus_jack/cactus_jack_classic.glb', charKey:'CACTUS_JACK' },
  { name:'CACTUS JACK · Alternate - Icon Mangle', url:'assets/models/2k26/cactus_jack/cactus_jack_alternate.glb', charKey:'CACTUS_JACK' },
  { name:'CHRIS JERICHO · WrestleMania 28', url:'assets/models/2k26/chris_jericho/chris_jericho_wm28.glb', charKey:'CHRIS_JERICHO' },
  { name:'KEVIN NASH · Default', url:'assets/models/2k26/kevin_nash/kevin_nash_default.glb', charKey:'KEVIN_NASH' },
  { name:'SCOTT STEINER · Default', url:'assets/models/2k26/scott_steiner/scott_steiner_default.glb', charKey:'SCOTT_STEINER' },
  { name:'STING · Halloween Havoc \'89', url:'assets/models/2k26/sting/sting_havoc89.glb', charKey:'STING' },
  { name:'STING · vs Thomas Rich 1991', url:'assets/models/2k26/sting/sting_vs_rich91.glb', charKey:'STING' },
  { name:'STING · Clash of the Champions XV', url:'assets/models/2k26/sting/sting_cotc_xv.glb', charKey:'STING' },
  { name:'STING · NJPW vs Rick Rude', url:'assets/models/2k26/sting/sting_njpw_rude.glb', charKey:'STING' },
  { name:'STING · I Quit Match', url:'assets/models/2k26/sting/sting_iquit.glb', charKey:'STING' },
  { name:'STING · Halloween Havoc \'93', url:'assets/models/2k26/sting/sting_havoc93.glb', charKey:'STING' },
  { name:'STING · Superstar Poster', url:'assets/models/2k26/sting/sting_poster.glb', charKey:'STING' },
  { name:'THE ROCK · 2002', url:'assets/models/2k26/the_rock/the_rock_a0_2002.glb', charKey:'THE_ROCK' },
  { name:'ABYSS · Abyss', url:'assets/models/2k26/abyss/abyss_default.glb', charKey:'ABYSS' },
  { name:'CHYNA · Default', url:'assets/models/2k26/chyna/chyna_default.glb', charKey:'CHYNA' },
  { name:'DAMIAN PRIEST · Default', url:'assets/models/2k26/priest/priest_default.glb', charKey:'DAMIAN_PRIEST' },
  { name:'THE GREAT KHALI · Great Khali', url:'assets/models/2k26/khali/khali_default.glb', charKey:'GREAT_KHALI' },
  { name:'MATT HARDY · Default', url:'assets/models/2k26/matt_hardy/matt_hardy_default.glb', charKey:'MATT_HARDY' },
  { name:'WILL OSPREAY · Default', url:'assets/models/2k19/osprey/osprey_default.glb', charKey:'OSPREAY' },
  { name:'WILL OSPREAY · White & Purple', url:'assets/models/2k19/osprey/osprey_white_purple.glb', charKey:'OSPREAY' },
  { name:'WILL OSPREAY · Entrance — Red & Black', url:'assets/models/2k19/osprey/osprey_entrance_rb.glb', charKey:'OSPREAY' },
  { name:'WILL OSPREAY · Entrance — White & Purple', url:'assets/models/2k19/osprey/osprey_entrance_wp.glb', charKey:'OSPREAY' },
  { name:'PENTAGON JR. · Default', url:'assets/models/2k26/penta/penta_default.glb', charKey:'PENTAGON_JR' },
  { name:'PENTAGON JR. · 2K25', url:'assets/models/2k26/penta/penta_2k25.glb', charKey:'PENTAGON_JR' },
  { name:'ROAD WARRIOR ANIMAL · Default', url:'assets/models/2k26/animal/animal_default.glb', charKey:'ROAD_WARRIOR_ANIMAL' },
  { name:'SHANE MCMAHON · WM Xv', url:'assets/models/2k26/shane/shane_wm_xv.glb', charKey:'SHANE_MCMAHON' },
  { name:'SHANE MCMAHON · Summerslam 2000', url:'assets/models/2k26/shane/shane_summerslam_2000.glb', charKey:'SHANE_MCMAHON' },
  { name:'SHANE MCMAHON · KOTR 2001', url:'assets/models/2k26/shane/shane_kotr_2001.glb', charKey:'SHANE_MCMAHON' },
  { name:'SHANE MCMAHON · WM X7', url:'assets/models/2k26/shane/shane_wm_x7.glb', charKey:'SHANE_MCMAHON' },
  { name:'SHANE MCMAHON · Invasion', url:'assets/models/2k26/shane/shane_invasion.glb', charKey:'SHANE_MCMAHON' },
  { name:'BRAY WYATT · 2016', url:'assets/models/2k26/bray_wyatt/bray_wyatt_2016.glb', charKey:'BRAY_WYATT' },
  { name:'BRAY WYATT · 2013', url:'assets/models/2k26/bray_wyatt/bray_wyatt_2013.glb', charKey:'BRAY_WYATT' },
  { name:'BRAY WYATT · 2018', url:'assets/models/2k26/bray_wyatt/bray_wyatt_2018.glb', charKey:'BRAY_WYATT' },
  { name:'BRAY WYATT · 2023', url:'assets/models/2k26/bray_wyatt/bray_wyatt_2023.glb', charKey:'BRAY_WYATT' },
  { name:'BRAY WYATT · Joe 2013', url:'assets/models/2k26/bray_wyatt/bray_wyatt_joe_2013.glb', charKey:'BRAY_WYATT' },
  { name:'BRAY WYATT · Joe 2014', url:'assets/models/2k26/bray_wyatt/bray_wyatt_joe_2014.glb', charKey:'BRAY_WYATT' },
  { name:'BRAY WYATT · Joe 2018', url:'assets/models/2k26/bray_wyatt/bray_wyatt_joe_2018.glb', charKey:'BRAY_WYATT' },
  { name:'BRAY WYATT · Joe FFH', url:'assets/models/2k26/bray_wyatt/bray_wyatt_joe_ffh.glb', charKey:'BRAY_WYATT' },
  { name:'BRAY WYATT · Joe FFH Red', url:'assets/models/2k26/bray_wyatt/bray_wyatt_joe_ffh_red.glb', charKey:'BRAY_WYATT' },
  { name:'BRAY WYATT · Joe MGS House', url:'assets/models/2k26/bray_wyatt/bray_wyatt_joe_mgs_house.glb', charKey:'BRAY_WYATT' },
  { name:'BRAY WYATT · Joe Promo', url:'assets/models/2k26/bray_wyatt/bray_wyatt_joe_promo.glb', charKey:'BRAY_WYATT' },
  { name:'BRODIE LEE · 40102', url:'assets/models/2k19/brodie_lee/brodie_lee_40102.glb', charKey:'BRODIE_LEE' },
  { name:'BRODIE LEE · 40104', url:'assets/models/2k19/brodie_lee/brodie_lee_40104.glb', charKey:'BRODIE_LEE' },
  { name:'BRODIE LEE · Grix 40102', url:'assets/models/2k19/brodie_lee/brodie_grix_40102.glb', charKey:'BRODIE_LEE' },
  { name:'BRODIE LEE · Grix 40104', url:'assets/models/2k19/brodie_lee/brodie_grix_40104.glb', charKey:'BRODIE_LEE' },
  { name:'THE FIEND · 2k25 Port', url:'assets/models/2k26/fiend/fiend_2k25_port.glb', charKey:'THE_FIEND' },
  { name:'THE FIEND · Joe', url:'assets/models/2k26/fiend/fiend_joe.glb', charKey:'THE_FIEND' },
  { name:'THE FIEND · Joe 2k23', url:'assets/models/2k26/fiend/fiend_joe_2k23.glb', charKey:'THE_FIEND' },
  { name:'HUSKY HARRIS · Default', url:'assets/models/2k26/husky_harris/husky_harris_default.glb', charKey:'HUSKY_HARRIS' },
  { name:'LUKE HARPER · Bladez 2k24', url:'assets/models/2k26/luke_harper/luke_harper_bladez_2k24.glb', charKey:'LUKE_HARPER' },
  { name:'LUKE HARPER · Zeepybee 2k22', url:'assets/models/2k26/luke_harper/luke_harper_zeepybee_2k22.glb', charKey:'LUKE_HARPER' },
  { name:'RYBACK · 2013', url:'assets/models/2k26/ryback/ryback_2013.glb', charKey:'RYBACK' },
  { name:'RYBACK · 2013 Jj', url:'assets/models/2k26/ryback/ryback_2013_jj.glb', charKey:'RYBACK' },
  { name:'RYBACK · 2016', url:'assets/models/2k26/ryback/ryback_2016.glb', charKey:'RYBACK' },
  { name:'SKIP SHEFFIELD · Joe 2k23', url:'assets/models/2k26/skip_sheffield/skip_sheffield_joe_2k23.glb', charKey:'SKIP_SHEFFIELD' },
  { name:'SKIP SHEFFIELD · 90902', url:'assets/models/2k19/skip_sheffield/skip_sheffield_90902.glb', charKey:'SKIP_SHEFFIELD' },
  { name:'SKIP SHEFFIELD · 90904', url:'assets/models/2k19/skip_sheffield/skip_sheffield_90904.glb', charKey:'SKIP_SHEFFIELD' },
  { name:'TREVOR LEE · TNA 18', url:'assets/models/2k26/trevor_lee/trevor_lee_tna18.glb', charKey:'TREVOR_LEE' },
  { name:'LOCOMOTIVE · Albert 1999', url:'assets/models/2k26/locomotive/locomotive_albert_1999.glb', charKey:'LOCOMOTIVE' },
  { name:'LOCOMOTIVE · Albert 2000', url:'assets/models/2k26/locomotive/locomotive_albert_2000.glb', charKey:'LOCOMOTIVE' },
  { name:'LOCOMOTIVE · Tensai 2012', url:'assets/models/2k26/locomotive/locomotive_tensai_2012.glb', charKey:'LOCOMOTIVE' },
  { name:'LOCOMOTIVE · Giant Bernard', url:'assets/models/2k26/locomotive/locomotive_giant_bernard.glb', charKey:'LOCOMOTIVE' },
  { name:'LOCOMOTIVE · Prince Albert 2k18', url:'assets/models/2k26/locomotive/locomotive_prince_albert_2k18.glb', charKey:'LOCOMOTIVE' },
  { name:'LOCOMOTIVE · Prince Albert Tna', url:'assets/models/2k26/locomotive/locomotive_prince_albert_tna.glb', charKey:'LOCOMOTIVE' },
  { name:'LOCOMOTIVE · Albert Kanetaru', url:'assets/models/2k26/locomotive/locomotive_albert_kanetaru.glb', charKey:'LOCOMOTIVE' },

  { name:'BRET HART · Wrestlemania 12 96', url:'assets/models/2k26/bret_hart/bret_hart_wrestlemania_12_96.glb', charKey:'BRET_HART' },
  { name:'BRET HART · 1997', url:'assets/models/2k26/bret_hart/bret_hart_1997.glb', charKey:'BRET_HART' },
  { name:'EDGE · Edge 00', url:'assets/models/2k19/edge/edge_00_default.glb', charKey:'EDGE' },
  { name:'EDGE · Edge 00 Coat', url:'assets/models/2k19/edge/edge_00_coat.glb', charKey:'EDGE' },
  { name:'EDGE · Camo', url:'assets/models/2k19/edge/edge_camo_default.glb', charKey:'EDGE' },
  { name:'EDGE · Blue', url:'assets/models/2k19/edge/edge_9pack_blue_default.glb', charKey:'EDGE' },
  { name:'EDGE · Black', url:'assets/models/2k19/edge/edge_9pack_black_default.glb', charKey:'EDGE' },
  { name:'EDGE · Black Coat', url:'assets/models/2k19/edge/edge_9pack_black_coat.glb', charKey:'EDGE' },
  { name:'EDGE · Blue Coat', url:'assets/models/2k19/edge/edge_9pack_blue_coat.glb', charKey:'EDGE' },
  { name:'EDGE · Camo Jacket', url:'assets/models/2k19/edge/edge_camo_jacket.glb', charKey:'EDGE' },
  { name:'EDGE · Fuschia', url:'assets/models/2k19/edge/edge_9pack_fuschia_default.glb', charKey:'EDGE' },
  { name:'EDGE · Fuschia Coat', url:'assets/models/2k19/edge/edge_9pack_fuschia_coat.glb', charKey:'EDGE' },
  { name:'EDGE · Green', url:'assets/models/2k19/edge/edge_9pack_green_default.glb', charKey:'EDGE' },
  { name:'EDGE · Green Coat', url:'assets/models/2k19/edge/edge_9pack_green_coat.glb', charKey:'EDGE' },
  { name:'EDGE · Lightblue', url:'assets/models/2k19/edge/edge_9pack_lightblue_default.glb', charKey:'EDGE' },
  { name:'EDGE · Lightblue Coat', url:'assets/models/2k19/edge/edge_9pack_lightblue_coat.glb', charKey:'EDGE' },
  { name:'EDGE · Purple', url:'assets/models/2k19/edge/edge_9pack_purple_default.glb', charKey:'EDGE' },
  { name:'EDGE · Purple Coat', url:'assets/models/2k19/edge/edge_9pack_purple_coat.glb', charKey:'EDGE' },
  { name:'EDGE · Red', url:'assets/models/2k19/edge/edge_9pack_red_default.glb', charKey:'EDGE' },
  { name:'EDGE · Red Coat', url:'assets/models/2k19/edge/edge_9pack_red_coat.glb', charKey:'EDGE' },
  { name:'EDGE · Silver', url:'assets/models/2k19/edge/edge_9pack_silver_default.glb', charKey:'EDGE' },
  { name:'EDGE · Silver Coat', url:'assets/models/2k19/edge/edge_9pack_silver_coat.glb', charKey:'EDGE' },
  { name:'EDGE · White', url:'assets/models/2k19/edge/edge_9pack_white_default.glb', charKey:'EDGE' },
  { name:'EDGE · White Coat', url:'assets/models/2k19/edge/edge_9pack_white_coat.glb', charKey:'EDGE' },
  { name:'EDGE · Yellow', url:'assets/models/2k19/edge/edge_9pack_yellow_default.glb', charKey:'EDGE' },
  { name:'EDGE · Yellow Coat', url:'assets/models/2k19/edge/edge_9pack_yellow_coat.glb', charKey:'EDGE' },
  { name:'GOLDBERG · Default', url:'assets/models/2k26/goldberg/goldberg_default.glb', charKey:'GOLDBERG' },
  { name:'SHANE MCMAHON · King Of The Ring 99', url:'assets/models/2k26/shane_mcmahon/shane_mcmahon_king_of_the_ring_99.glb', charKey:'SHANE_MCMAHON' },

  { name:'MELISSA KENNEDY · Chyna Build', url:'assets/models/2k26/melissa_kennedy/melissa_kennedy_chyna_build.glb', charKey:'MELISSA_KENNEDY' },
  { name:'MELISSA KENNEDY · Stephanie→Chyna Blend', url:'assets/models/2k26/melissa_kennedy/melissa_kennedy_blend.glb', charKey:'MELISSA_KENNEDY' },
  { name:'MELISSA KENNEDY · Chyna Hair', url:'assets/models/2k26/melissa_kennedy/melissa_kennedy_hairswap.glb', charKey:'MELISSA_KENNEDY' },
  { name:'JEFF HARDY · Default', url:'assets/models/2k26/jeff_hardy/jeff_hardy_default.glb', charKey:'JEFF_HARDY' },
  { name:'LITA · Default', url:'assets/models/2k26/lita/lita_default.glb', charKey:'LITA' },
  { name:'ROAD DOGG · Default', url:'assets/models/2k26/road_dogg/road_dogg_default.glb', charKey:'ROAD_DOGG' },
  { name:'STEPHANIE MCMAHON · Raw 2002', url:'assets/models/2k26/stephanie_mcmahon/stephanie_mcmahon_raw_2002.glb', charKey:'STEPHANIE_MCMAHON' },
  { name:'STEPHANIE MCMAHON · Wm16 2018', url:'assets/models/2k26/stephanie_mcmahon/stephanie_mcmahon_wm16_2018.glb', charKey:'STEPHANIE_MCMAHON' },
  { name:'TRIPLE H · Noc 2008', url:'assets/models/2k26/triple_h/triple_h_noc_2008.glb', charKey:'TRIPLE_H' },
  { name:'BRADSHAW · Acolytes99', url:'assets/models/2k26/bradshaw/bradshaw_acolytes99.glb', charKey:'BRADSHAW' },
  { name:'CHRIS BENOIT · Default', url:'assets/models/2k26/chris_benoit/chris_benoit_default.glb', charKey:'CHRIS_BENOIT' },
  { name:'CHRIS BENOIT · Attire10', url:'assets/models/2k26/chris_benoit/chris_benoit_attire10.glb', charKey:'CHRIS_BENOIT' },
  { name:'CHRIS BENOIT · Attire2', url:'assets/models/2k26/chris_benoit/chris_benoit_attire2.glb', charKey:'CHRIS_BENOIT' },
  { name:'CHRIS BENOIT · Attire3', url:'assets/models/2k26/chris_benoit/chris_benoit_attire3.glb', charKey:'CHRIS_BENOIT' },
  { name:'CHRIS BENOIT · Attire4', url:'assets/models/2k26/chris_benoit/chris_benoit_attire4.glb', charKey:'CHRIS_BENOIT' },
  { name:'CHRIS BENOIT · Attire5', url:'assets/models/2k26/chris_benoit/chris_benoit_attire5.glb', charKey:'CHRIS_BENOIT' },
  { name:'CHRIS BENOIT · Attire6', url:'assets/models/2k26/chris_benoit/chris_benoit_attire6.glb', charKey:'CHRIS_BENOIT' },
  { name:'CHRIS BENOIT · Attire7', url:'assets/models/2k26/chris_benoit/chris_benoit_attire7.glb', charKey:'CHRIS_BENOIT' },
  { name:'CHRIS BENOIT · Attire8', url:'assets/models/2k26/chris_benoit/chris_benoit_attire8.glb', charKey:'CHRIS_BENOIT' },
  { name:'CHRIS BENOIT · Attire9', url:'assets/models/2k26/chris_benoit/chris_benoit_attire9.glb', charKey:'CHRIS_BENOIT' },
  { name:'CHRIS BENOIT · Attire1', url:'assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire1.glb', charKey:'CHRIS_BENOIT' },
  { name:'CHRIS BENOIT · Attire10', url:'assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire10.glb', charKey:'CHRIS_BENOIT' },
  { name:'CHRIS BENOIT · Attire2', url:'assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire2.glb', charKey:'CHRIS_BENOIT' },
  { name:'CHRIS BENOIT · Attire3', url:'assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire3.glb', charKey:'CHRIS_BENOIT' },
  { name:'CHRIS BENOIT · Attire4', url:'assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire4.glb', charKey:'CHRIS_BENOIT' },
  { name:'CHRIS BENOIT · Attire5', url:'assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire5.glb', charKey:'CHRIS_BENOIT' },
  { name:'CHRIS BENOIT · Attire6', url:'assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire6.glb', charKey:'CHRIS_BENOIT' },
  { name:'CHRIS BENOIT · Attire7', url:'assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire7.glb', charKey:'CHRIS_BENOIT' },
  { name:'CHRIS BENOIT · Attire8', url:'assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire8.glb', charKey:'CHRIS_BENOIT' },
  { name:'CHRIS BENOIT · Attire9', url:'assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire9.glb', charKey:'CHRIS_BENOIT' },
  { name:'FAROOQ · Default', url:'assets/models/2k26/farooq/farooq_default.glb', charKey:'FAROOQ' },
  { name:'BIG DADDY V · Mabel Wwf', url:'assets/models/2k26/gorgon/gorgon_mabel_wwf.glb', charKey:'GORGON' },
  { name:'BIG DADDY V · Big Daddy V', url:'assets/models/2k26/gorgon/gorgon_big_daddy_v.glb', charKey:'GORGON' },
  { name:'BIG DADDY V · Big Daddy Voodoo', url:'assets/models/2k26/gorgon/gorgon_big_daddy_voodoo.glb', charKey:'GORGON' },
  { name:'BIG DADDY V · Viscera 1999', url:'assets/models/2k26/gorgon/gorgon_viscera_1999.glb', charKey:'GORGON' },
  { name:'BIG DADDY V · Viscera 2006', url:'assets/models/2k26/gorgon/gorgon_viscera_2006.glb', charKey:'GORGON' },
  { name:'BIG DADDY V · Viscera Ministry', url:'assets/models/2k26/gorgon/gorgon_viscera_ministry.glb', charKey:'GORGON' },
  { name:'LUKE GALLOWS · Default', url:'assets/models/2k26/luke_gallows/luke_gallows_default.glb', charKey:'LUKE_GALLOWS' },
  { name:'TERRY FUNK · Default', url:'assets/models/2k26/terry_funk/terry_funk_default.glb', charKey:'TERRY_FUNK' },
  { name:'THE MIZ · Miz26 Notcursed', url:'assets/models/2k26/the_miz/the_miz_miz26_notcursed.glb', charKey:'THE_MIZ' },
  { name:'THE MIZ · Miz26', url:'assets/models/2k26/the_miz/the_miz_miz26.glb', charKey:'THE_MIZ' },
  { name:'JAY-Z · Default — Grey suit (Jay-Z head + teef grafted onto Titus O\'Neil suit body)', url:'assets/characters/kray_z/kray_z_default.glb', charKey:'KRAY_Z' },
  { name:'GEDO · Gedo', url:'assets/models/2k26/agent_canuck/agent_canuck_gedo.glb', charKey:'AGENT_CANUCK' },
  { name:'GEDO · Gedo KoC2', url:'assets/models/2k26/agent_canuck/agent_canuck_gedo_koc2.glb', charKey:'AGENT_CANUCK' },
  { name:'BILLY GUNN · AEW', url:'assets/models/2k26/ass_man_billy/billy_gunn.glb', charKey:'ASS_MAN_BILLY' },
  { name:'D\'LO BROWN · Fully Loaded', url:'assets/models/2k26/captain_unity/captain_unity_fully_loaded.glb', charKey:'CAPTAIN_UNITY' },
  { name:'D\'LO BROWN · Judgement Day', url:'assets/models/2k26/captain_unity/captain_unity_judgement_day.glb', charKey:'CAPTAIN_UNITY' },
  { name:'D\'LO BROWN · No Way Out', url:'assets/models/2k26/captain_unity/captain_unity_no_way_out.glb', charKey:'CAPTAIN_UNITY' },
  { name:'HIROSHI HASE · Hase KoC2', url:'assets/models/2k26/cold_frost/cold_frost_hase_koc2.glb', charKey:'COLD_FROST' },
  { name:'CHRISTIAN CAGE · Christian 2K22', url:'assets/models/2k26/crux/crux_christian_2k22.glb', charKey:'CRUX' },
  { name:'TOSHIAKI KAWADA · Kawada', url:'assets/models/2k26/machine_tiger/machine_tiger_kawada.glb', charKey:'MACHINE_TIGER' },
  { name:'X-PAC · Syxx 2K25', url:'assets/models/2k26/x_kid/x_kid_syxx_2k25.glb', charKey:'X_KID' },
  { name:'X-PAC · X PAC 2022', url:'assets/models/2k26/x_kid/x_kid_xpac_2022.glb', charKey:'X_KID' },
  { name:'VINCE MCMAHON · 1998', url:'assets/models/2k26/vince_m/vince_m_1998.glb', charKey:'VINCE_M' },
  { name:'VINCE MCMAHON · 1998 Suit', url:'assets/models/2k26/vince_m/vince_m_1998_suit.glb', charKey:'VINCE_M' },
  { name:'VINCE MCMAHON · 1980s Announcer', url:'assets/models/2k26/vince_m/vince_m_1980s_announcer.glb', charKey:'VINCE_M' },
  { name:'AJ STYLES · NWA-TNA June \'02', url:'assets/models/2k26/aj_styles/aj_styles_june_02.glb', charKey:'AJ_STYLES' },
  { name:'AJ STYLES · NWA-TNA Nov \'02', url:'assets/models/2k26/aj_styles/aj_styles_nov_02.glb', charKey:'AJ_STYLES' },
  { name:'AJ STYLES · Unbreakable \'05', url:'assets/models/2k26/aj_styles/aj_styles_unbreakable_05.glb', charKey:'AJ_STYLES' },
  { name:'AJ STYLES · Bound For Glory \'05', url:'assets/models/2k26/aj_styles/aj_styles_bfg_05.glb', charKey:'AJ_STYLES' },
  { name:'RAJA · Krishna Blue', url:'assets/models/koc2/raja_ascendant_blue_krishna.glb', charKey:'RAJA_ASCENDANT' },
  { name:'RYUJI TATSU · KoC2 Tenryu', url:'assets/models/koc2/ryuji_tatsu_tenryu.glb', charKey:'RYUJI_TATSU' },
  { name:'SHAOLIN SHADOW · KoC2 Nakajima', url:'assets/models/koc2/shaolin_shadow_nakajima.glb', charKey:'SHAOLIN_SHADOW' },
  { name:'SLICK WILLY · KoC2 Inoue', url:'assets/models/koc2/slick_willy_inoue.glb', charKey:'SLICK_WILLY' },
  { name:'MASATO IIDA · KoC2 Hashimoto (alt)', url:'assets/models/koc2/masato_iida_hashimoto.glb', charKey:'MASATO_IIDA' },
  { name:'HAMMER · Default', url:'assets/models/koc2/hammer/hammer_kobashi_koc2.glb', charKey:'HAMMER' },
  { name:'ZENITH · Default', url:'assets/models/koc2/zenith/zenith_misawa_koc2.glb', charKey:'ZENITH' },
  { name:'MARQUIS · Kushida (2K25 port)', url:'assets/models/2k26/marquis/marquis_kushida_2k25.glb', charKey:'MARQUIS' },
  { name:'KARMA · Street', url:'assets/models/2k26/karma/karma_default.glb', charKey:'KARMA' },
  { name:'SOLARIS JUSTICE · Komander', url:'assets/models/2k26/solaris_justice/solaris_justice_komander_2k23.glb', charKey:'SOLARIS_JUSTICE' },
  { name:'RED CLOUD · Tatanka', url:'assets/models/2k26/red_cloud/red_cloud_tatanka_2k19.glb', charKey:'RED_CLOUD' },
  { name:'RED CLOUD · Tatanka (Alt)', url:'assets/models/2k26/red_cloud/red_cloud_tatanka_2k19_alt.glb', charKey:'RED_CLOUD' },
  { name:'MDICKIE LEGEND · Classic (static — display only)', url:'assets/models/2k26/mdickie_legend/mdickie_legend_default.glb', charKey:'MDICKIE_LEGEND' },
  { name:'CIERRA · Kris Statlander \'21', url:'assets/models/2k26/cierra/cierra_statlander_2k24.glb', charKey:'CIERRA' },
  { name:'NEXUS PRIME · Nanao Misaki', url:'assets/models/2k26/nexus_prime/nexus_prime_nanao_2k25.glb', charKey:'NEXUS_PRIME' },
  { name:'BRISK CJ · Lio Rush WK17', url:'assets/models/2k26/brisk_cj/brisk_cj_lio_rush_2k22.glb', charKey:'BRISK_CJ' },
  { name:'BLUE P6 · Keith Lee AEW', url:'assets/models/2k26/blue_p6/blue_p6_keith_lee_2k24.glb', charKey:'BLUE_P6' },
  { name:'CASSIAN THORNE · Bryan Danielson', url:'assets/models/2k26/cassian_thorne/cassian_thorne_danielson_2k22.glb', charKey:'CASSIAN_THORNE' },
  { name:'KRUSHA P · Default', url:'assets/models/2k26/chris_bey/chris_bey_default.glb', charKey:'KRUSHA_P' },
  { name:'PRINCE · MITB', url:'assets/models/2k26/carmelo_hayes/carmelo_hayes_mitb.glb', charKey:'PRINCE' },
  { name:'CLUB GOD · Default', url:'assets/models/2k26/keith_lee/keith_lee_default.glb', charKey:'CLUB_GOD' },
  { name:'SLIME · Royal Rumble \'26', url:'assets/models/2k26/trick_williams/trick_williams_rr26.glb', charKey:'SLIME' },
  { name:'HOLLYWOOD HOGAN · Hollywood Hogan \'98', url:'assets/models/2k26/the_vandal/the_vandal_hollywood_hogan_98.glb', charKey:'THE_VANDAL' },
  { name:'VADER · Vader RAW \'12', url:'assets/models/2k26/the_cubist/the_cubist_vader_raw_12.glb', charKey:'THE_CUBIST' },
  { name:'ADRIAN NEVILLE · Neville NXT', url:'assets/models/2k26/kid_glide/kid_glide_neville_nxt.glb', charKey:'KID_GLIDE' },
  { name:'ROAD WARRIOR HAWK · Hawk NWA', url:'assets/models/2k19/iron_tusk/iron_tusk_hawk_nwa.glb', charKey:'IRON_TUSK' },
  { name:'ROAD WARRIOR HAWK · Hawk NWA Entrance', url:'assets/models/2k19/iron_tusk/iron_tusk_hawk_nwa_entrance.glb', charKey:'IRON_TUSK' },
  { name:'EL GRANDE AMERICANO · Dark Steel', url:'assets/models/2k26/air_jordan/air_jordan_americano_dark.glb', charKey:'AIR_JORDAN' },
  { name:'JOHN FORD · Marine-era', url:'assets/models/2k26/john_ford/john_ford_default.glb', charKey:'JOHN_FORD' },
  { name:'AKON WARRIOR · Umaga', url:'assets/models/2k26/akon_warrior/akon_warrior_default.glb', charKey:'AKON_WARRIOR' },
  { name:'KENJI SAITO · VPW2', url:'assets/models/vpw2/kenji_saito/kenji_saito_default.glb', charKey:'KENJI_SAITO' },
  { name:'HIKARU ARASHI · VPW2', url:'assets/models/vpw2/hikaru_arashi/hikaru_arashi_default.glb', charKey:'HIKARU_ARASHI' },
  { name:'HEATH BROKER · VPW2', url:'assets/models/vpw2/heath_broker/heath_broker_default.glb', charKey:'HEATH_BROKER' },
  { name:'GHOST OF LAHORE · KoC2', url:'assets/models/koc2/ghost_of_lahore/ghost_of_lahore_default.glb', charKey:'GHOST_OF_LAHORE' },
  { name:'GREAT WHITE NORTH · KoC2', url:'assets/models/koc2/great_white_north/great_white_north_default.glb', charKey:'GREAT_WHITE_NORTH' },
  { name:'HARDCORE HARRY · KoC2', url:'assets/models/koc2/hardcore_harry/hardcore_harry_default.glb', charKey:'HARDCORE_HARRY' },
  { name:'FINANCE DEMON · Chono', url:'assets/models/2k26/finance_demon/finance_demon_default.glb', charKey:'FINANCE_DEMON' },
  { name:'ASTRID · Maryse', url:'assets/models/2k26/astrid/astrid_default.glb', charKey:'ASTRID' },
  { name:'AUDITOR PRIME · Vince \'98', url:'assets/models/2k26/auditor_prime/auditor_prime_default.glb', charKey:'AUDITOR_PRIME' },
  { name:'AUDITOR SECOND · Blended Suit', url:'assets/models/2k26/auditor_second/auditor_second_default.glb', charKey:'AUDITOR_SECOND' },
  { name:'CELTIC FURY · Kilt \'20', url:'assets/models/2k26/celtic_fury/celtic_fury_default.glb', charKey:'CELTIC_FURY' },
  { name:'CHIP · Miz \'26', url:'assets/models/2k26/chip/chip_default.glb', charKey:'CHIP' },
  { name:'DICE · Miz \'26', url:'assets/models/2k26/dice/dice_default.glb', charKey:'DICE' },
  { name:'GENERAL VANCE · Rection', url:'assets/models/2k26/general_vance/general_vance_default.glb', charKey:'GENERAL_VANCE' },
  { name:'LADY RHIANNON · Paige', url:'assets/models/2k26/lady_rhiannon/lady_rhiannon_default.glb', charKey:'LADY_RHIANNON' },
  { name:'LION OF PUNJAB · Jinder \'21', url:'assets/models/2k26/lion_of_punjab/lion_of_punjab_default.glb', charKey:'LION_OF_PUNJAB' },
  { name:'CM PUNK · Default Attire', url:'assets/models/2k26/cm_punk/default_attire.glb', charKey:'CM_PUNK' },
  { name:'CM PUNK · Bad Blood 2024', url:'assets/models/2k26/cm_punk/bad_blood_2024.glb', charKey:'CM_PUNK' },
  { name:'CM PUNK · Mutiny', url:'assets/models/2k26/cm_punk/mutiny_faction.glb', charKey:'CM_PUNK' },
  { name:'CM PUNK · RAW 2026', url:'assets/models/2k26/cm_punk/raw_2026.glb', charKey:'CM_PUNK' },
  { name:'CM PUNK · RAW Netflix 2025', url:'assets/models/2k26/cm_punk/raw_netflix_2025.glb', charKey:'CM_PUNK' },
  { name:'CM PUNK · WarGames 2025', url:'assets/models/2k26/cm_punk/wargames_2025.glb', charKey:'CM_PUNK' },
  { name:'CM PUNK · WM41 2025', url:'assets/models/2k26/cm_punk/wm41_2025.glb', charKey:'CM_PUNK' },
  { name:'CM PUNK · AJ Lee Husband', url:'assets/models/2k26/cm_punk/aj_lee_husband.glb', charKey:'CM_PUNK' },
  { name:'ROMAN REIGNS · WM41 2025', url:'assets/models/2k26/roman_reigns/wm41_2025.glb', charKey:'ROMAN_REIGNS' },
  { name:'ALEXA BLISS · Default Attire', url:'assets/models/2k26/alexa_bliss_2019/default_attire.glb', charKey:'ALEXA_BLISS' },
  { name:'BIANCA BELAIR · Default Attire', url:'assets/models/2k26/bianca_belair_2019/default_attire__bakedfile01.glb', charKey:'BIANCA_BELAIR' },
  { name:'CODY RHODES · Default Attire', url:'assets/models/2k26/cody_rhodes/default_attire.glb', charKey:'CODY_RHODES' },
  { name:'CODY RHODES · Suit', url:'assets/models/2k26/cody_rhodes/suit.glb', charKey:'CODY_RHODES' },
  { name:'IYO SKY · Default Attire', url:'assets/models/2k26/iyo_sky/default_attire.glb', charKey:'IYO_SKY' },
  { name:'JEY USO · Default Attire', url:'assets/models/2k26/jey_uso_2019/default_attire.glb', charKey:'JEY_USO' },
  { name:'LIV MORGAN · Default Attire', url:'assets/models/2k26/liv_morgan_2019/default_attire__bakedfile01.glb', charKey:'LIV_MORGAN' },
  { name:'NIA JAX · Default Attire', url:'assets/models/2k26/nia_jax_2019/default_attire__bakedfile01.glb', charKey:'NIA_JAX' },
  { name:'NIA JAX · Queen of the Ring 2024', url:'assets/models/2k26/nia_jax_2019/queen_of_the_ring_2024__bakedfile01.glb', charKey:'NIA_JAX' },
  { name:'RHEA RIPLEY · Default Attire', url:'assets/models/2k26/rhea_ripley_2019/default_attire__bakedfile01.glb', charKey:'RHEA_RIPLEY' },
  { name:'BOOKER T · Announcer Attire', url:'assets/models/2k26/booker_t_announcer/announcer_attire.glb', charKey:'BOOKER_T' },
  { name:'COREY GRAVES · Default Attire', url:'assets/models/2k26/corey_graves/default_attire.glb', charKey:'COREY_GRAVES' },
  { name:'MICHAEL COLE · Default Attire', url:'assets/models/2k26/michael_cole/default_attire.glb', charKey:'MICHAEL_COLE' },
  { name:'MIKE ROME · Default Attire', url:'assets/models/2k26/mike_rome/default_attire.glb', charKey:'MIKE_ROME' },
  { name:'REFEREE 00 2019 · Base Model', url:'assets/models/2k26/referee_00_2019/base.glb', charKey:'REFEREE_00_2019' },
  { name:'REFEREE 10 2019 · Base Model', url:'assets/models/2k26/referee_10_2019/base.glb', charKey:'REFEREE_10_2019' },
  { name:'REFEREE 10 ECW OLDSCHOOL 2 · Base Model', url:'assets/models/2k26/referee_10_ecw_oldschool_2/base.glb', charKey:'REFEREE_10_ECW_OLDSCHOOL_2' },
  { name:'REFEREE 20 2019 · Base Model', url:'assets/models/2k26/referee_20_2019/base.glb', charKey:'REFEREE_20_2019' },
  { name:'REFEREE 2 00 · Base Model', url:'assets/models/2k26/referee_2_00/base.glb', charKey:'REFEREE_2_00' },
  { name:'REFEREE 2 10 · Base Model', url:'assets/models/2k26/referee_2_10/base.glb', charKey:'REFEREE_2_10' },
  { name:'REFEREE 2 20 · Base Model', url:'assets/models/2k26/referee_2_20/base.glb', charKey:'REFEREE_2_20' },
  { name:'REFEREE 2 30 · Base Model', url:'assets/models/2k26/referee_2_30/base.glb', charKey:'REFEREE_2_30' },
  { name:'REFEREE 2 40 · Base Model', url:'assets/models/2k26/referee_2_40/base.glb', charKey:'REFEREE_2_40' },
  { name:'REFEREE 2 50 · Base Model', url:'assets/models/2k26/referee_2_50/base.glb', charKey:'REFEREE_2_50' },
  { name:'REFEREE 2 80 SCRATCHLOGO2 · Base Model', url:'assets/models/2k26/referee_2_80_scratchlogo2/base.glb', charKey:'REFEREE_2_80_SCRATCHLOGO2' },
  { name:'REFEREE 2 90 BLOCKLOGO2 · Base Model', url:'assets/models/2k26/referee_2_90_blocklogo2/base.glb', charKey:'REFEREE_2_90_BLOCKLOGO2' },
  { name:'REFEREE 30 2019 · Base Model', url:'assets/models/2k26/referee_30_2019/base.glb', charKey:'REFEREE_30_2019' },
  { name:'REFEREE 40 2019 · Base Model', url:'assets/models/2k26/referee_40_2019/base.glb', charKey:'REFEREE_40_2019' },
  { name:'REFEREE 50 2019 · Base Model', url:'assets/models/2k26/referee_50_2019/base.glb', charKey:'REFEREE_50_2019' },
  { name:'REFEREE 60 2019 · Base Model', url:'assets/models/2k26/referee_60_2019/base.glb', charKey:'REFEREE_60_2019' },
  { name:'REFEREE 70 2019 · Base Model', url:'assets/models/2k26/referee_70_2019/base.glb', charKey:'REFEREE_70_2019' },
  { name:'REFEREE 80 2019 · Base Model', url:'assets/models/2k26/referee_80_2019/base.glb', charKey:'REFEREE_80_2019' },
  { name:'REFEREE 90 2019 · Base Model', url:'assets/models/2k26/referee_90_2019/base.glb', charKey:'REFEREE_90_2019' },
  { name:'REFEREE ADRIAN BUTLER · Default Attire', url:'assets/models/2k26/referee_adrian_butler/default_attire.glb', charKey:'REFEREE_ADRIAN_BUTLER' },
  { name:'REFEREE AJA SMITH · Default Attire', url:'assets/models/2k26/referee_aja_smith/default_attire.glb', charKey:'REFEREE_AJA_SMITH' },
  { name:'REFEREE CHAD PATTON · Default Attire', url:'assets/models/2k26/referee_chad_patton/default_attire.glb', charKey:'REFEREE_CHAD_PATTON' },
  { name:'REFEREE CHARLES ROBINSON · Default Attire', url:'assets/models/2k26/referee_charles_robinson/default_attire.glb', charKey:'REFEREE_CHARLES_ROBINSON' },
  { name:'REFEREE CHIP DANNING · Default Attire', url:'assets/models/2k26/referee_chip_danning/default_attire.glb', charKey:'REFEREE_CHIP_DANNING' },
  { name:'REFEREE DALLAS IRVIN · Default Attire', url:'assets/models/2k26/referee_dallas_irvin/default_attire.glb', charKey:'REFEREE_DALLAS_IRVIN' },
  { name:'REFEREE DANILO ANFIBIO · Default Attire', url:'assets/models/2k26/referee_danilo_anfibio/default_attire.glb', charKey:'REFEREE_DANILO_ANFIBIO' },
  { name:'REFEREE DAN ENGLER · Default Attire', url:'assets/models/2k26/referee_dan_engler/default_attire.glb', charKey:'REFEREE_DAN_ENGLER' },
  { name:'REFEREE DEREK SANDERS · Default Attire', url:'assets/models/2k26/referee_derek_sanders/default_attire.glb', charKey:'REFEREE_DEREK_SANDERS' },
  { name:'REFEREE EDDIE ORENGO · Default Attire', url:'assets/models/2k26/referee_eddie_orengo/default_attire.glb', charKey:'REFEREE_EDDIE_ORENGO' },
  { name:'REFEREE FELIX FERNANDEZ · Default Attire', url:'assets/models/2k26/referee_felix_fernandez/default_attire.glb', charKey:'REFEREE_FELIX_FERNANDEZ' },
  { name:'REFEREE F 10 · Base Model', url:'assets/models/2k26/referee_f_10/base.glb', charKey:'REFEREE_F_10' },
  { name:'REFEREE GARY WILSON · Default Attire', url:'assets/models/2k26/referee_gary_wilson/default_attire.glb', charKey:'REFEREE_GARY_WILSON' },
  { name:'REFEREE JASON AYERS · Default Attire', url:'assets/models/2k26/referee_jason_ayers/default_attire.glb', charKey:'REFEREE_JASON_AYERS' },
  { name:'REFEREE JEREMY MARCUS · Default Attire', url:'assets/models/2k26/referee_jeremy_marcus/default_attire.glb', charKey:'REFEREE_JEREMY_MARCUS' },
  { name:'REFEREE JESSIKA CARR · Default Attire', url:'assets/models/2k26/referee_jessika_carr/default_attire.glb', charKey:'REFEREE_JESSIKA_CARR' },
  { name:'REFEREE JOEY GONZALES · Default Attire', url:'assets/models/2k26/referee_joey_gonzales/default_attire.glb', charKey:'REFEREE_JOEY_GONZALES' },
  { name:'REFEREE JOHN CONE · Default Attire', url:'assets/models/2k26/referee_john_cone/default_attire.glb', charKey:'REFEREE_JOHN_CONE' },
  { name:'REFEREE ROD ZAPATA · Default Attire', url:'assets/models/2k26/referee_rod_zapata/default_attire.glb', charKey:'REFEREE_ROD_ZAPATA' },
  { name:'REFEREE RYAN TRAN · Default Attire', url:'assets/models/2k26/referee_ryan_tran/default_attire.glb', charKey:'REFEREE_RYAN_TRAN' },
  { name:'REFEREE SHAWN BENNETT · Default Attire', url:'assets/models/2k26/referee_shawn_bennett/default_attire.glb', charKey:'REFEREE_SHAWN_BENNETT' },
  { name:'REFEREE VICTORIA DERICCO · Default Attire', url:'assets/models/2k26/referee_victoria_dericco/default_attire.glb', charKey:'REFEREE_VICTORIA_DERICCO' },
  { name:'RING BELL STAFF · Base Model', url:'assets/models/2k26/ring_bell_staff_2017/base.glb', charKey:'RING_BELL_STAFF' },
  { name:'WADE BARRETT · Announcer Attire', url:'assets/models/2k26/wade_barrett_announcer/announcer_attire.glb', charKey:'WADE_BARRETT' },
  { name:'SHINSUKE NAKAMURA · 2K23 Ring', url:'assets/models/2k19/shinsuke_nakamura/shinsuke_nakamura_50602.glb', charKey:'SHINSUKE_NAKAMURA' },
  { name:'SHINSUKE NAKAMURA · 2K23 Entrance', url:'assets/models/2k19/shinsuke_nakamura/shinsuke_nakamura_50604.glb', charKey:'SHINSUKE_NAKAMURA' },
  { name:'SHINSUKE NAKAMURA · KoC2 Era 2004', url:'assets/models/2k19/shinsuke_nakamura/shinsuke_nakamura_era_koc2.glb', charKey:'SHINSUKE_NAKAMURA' },
];
const thumbFor = (url)=> (url && url.includes('readyplayer.me')) ? url.replace(/\.glb.*$/, '.png') + '?scene=fullbody-portrait-v1' : null;
const modelCfg = { animate:true };
const MODEL_CFG = { userScale:1 };
let modelSel = 'p1';   // which fighter the menu is editing
// DEFAULT = {} (no per-side override). The old {king/ref} default raced applyCharModels every
// match: the embedded models no longer exist, but the failed load still bumped the request
// ticket, so the stale-load guard DROPPED the real character GLB when it finished parsing —
// every fighter stayed procedural on every fresh device. (Root cause of "only seeing three.js".)
let CHOSEN_MODEL = (function(){ try{ var r=localStorage.getItem('bannonChosenModels'); if(r) return JSON.parse(r); }catch(e){} return {}; })();
const modelStatusText = { p1:'', p2:'' };
// ── ONE BONE-NAME RESOLVER FOR THE WHOLE ENGINE ──────────────────────────────────────────────
// Bone names arrive from four places that do not agree with each other: our own UniRig batch
// ("mixamorig:LeftArm" authored, "mixamorigLeftArm" after three.js strips the colon), Mixamo FBX
// captures ("mixamorig:LeftArm"), MDickie/Tripo imports ("J_Hips", "Bip01 L UpperArm") and the
// text-to-motion pipeline ("LeftArm"). Every consumer used to invent its own matching rule, and the
// clip-bone consumer used none at all. Normalise once, in one place: lowercase, then drop every
// character that is not a letter or a digit. "mixamorig:LeftArm", "mixamorigLeftArm",
// "MIXAMORIG_left_arm" and "mixamorig left arm" all collapse to "mixamorigleftarm".
// NOTE THE \d* — Mixamo re-exports a rig as `mixamorig9:Head` when more than one skeleton has passed
// through it, and this stripped only a bare `mixamorig`. `mixamorig9:Head` normalised to `9head`,
// matched nothing, and the FOLLOW-UP prefix pass does not start with a digit either, so those clips
// lost their ENTIRE CORE SKELETON — Head, Hips, Neck, Spine and all four limbs. Measured across the
// shipped set: 8 clips, every core bone unresolved on each. That is the fourth time in this file's
// history that two components spelled the same bone differently; the digit is now part of the prefix.
window.__normBoneKey = function(n){ return String(n==null?'':n).toLowerCase().replace(/^mixamorig\d+/,'mixamorig').replace(/[^a-z0-9]/g,''); };

// ── ONE CLIP RESOLVER, for the same reason there is one bone resolver ────────────────────────
// THIS IS THE THIRD TIME THE SAME DEFECT HAS COST US THE ANIMATIONS: two components spelling the
// same thing differently, with no translation layer between them.
//   1. clip BONE tracks wrote "mixamorig:LeftArm", boneByName held "mixamorigleftarm"  -> 0 of 79,493 resolved
//   2. the clip WORKER asked for the raw name, the loader wanted KEY form               -> 218 fell back
//   3. and here: __combatClipFor returns a HUMAN-READABLE name — measured, BODY KICK maps to
//      "Drop Kick (1)" — while STUDIO.clips is keyed in KEY form, DROP_KICK_1. So the verbatim
//      lookup `STUDIO.clips[m.clip]` misses on every single move.
// MEASURED in a live match: 72 moves fired, __combatClipFor resolved a name for them, 285 clips were
// resident, and withClip / residentWhenFired were BOTH ZERO. Not one capture played. Every bit of
// motion you were seeing was the procedural fallback — which is exactly why fixing the bone resolver,
// the playback rate and the blending still did not make combat look captured.
window.__studioClip = function(name){
  if (!name) return null;
  var S = null;
  try{ S = (typeof STUDIO !== 'undefined') ? STUDIO : null; }catch(e){}
  if (!S || !S.clips) return null;
  if (S.clips[name]) return S.clips[name];
  var base = String(name).replace(/\.fbx$/i, '');
  if (S.clips[base]) return S.clips[base];
  var key = base.toUpperCase().replace(/[^A-Z0-9]/g, '_');
  if (S.clips[key]) return S.clips[key];
  // collapse runs of underscores too: "Drop Kick (1)" -> DROP_KICK__1_ -> DROP_KICK_1
  var tight = key.replace(/_+/g, '_').replace(/^_|_$/g, '');
  if (S.clips[tight]) return S.clips[tight];
  // last resort: a case/punctuation-insensitive sweep, cached so it costs once per name
  var C = window.__clipAliasCache || (window.__clipAliasCache = {});
  if (name in C) return C[name] ? S.clips[C[name]] : null;
  var want = base.toLowerCase().replace(/[^a-z0-9]/g, '');
  for (var k in S.clips){
    if (k.toLowerCase().replace(/[^a-z0-9]/g, '') === want){ C[name] = k; return S.clips[k]; }
  }
  C[name] = null;
  return null;
};
// Build the index from an already-lowercased boneByName map. Also files a SUFFIX alias with the
// rig prefix removed, so a capture named "mixamorig:LeftArm" still finds a bone plainly called
// "LeftArm" on a non-Mixamo rig (and vice versa). Exact match always wins over the alias.
// CROSS-CONVENTION ALIASES, INVERTED FROM THE ENGINE'S OWN MOCAP_BONE_MAP — never a second table.
// 290 of the shipped clips use the MDickie rig convention, whose torso bone is `J_Chest`. That
// normalises to `chest`, the prefix pass strips the `j`, and a Mixamo skeleton has NO BONE CALLED
// CHEST — it has Spine1 and Spine2. So the TORSO TRACK WAS DROPPED on every one of those 290 clips
// and the census reported it as an ordinary miss. MOCAP_BONE_MAP already declares `spine2:'chest'`,
// `hips:'pelvis'`, `spine:'spineLow'`, `spine1:'spineMid'`, `leftarm:'shL'` and the rest; read the
// other way round that IS the alias table, so it is derived from the engine's own vocabulary rather
// than invented beside it. Applied only when the direct name misses, so nothing existing changes.
var _XCONV = { chest:'spine2', pelvis:'hips', spinelow:'spine', spinemid:'spine1',
               shl:'leftarm', shr:'rightarm', ell:'leftforearm', elr:'rightforearm',
               hal:'lefthand', har:'righthand', clavl:'leftshoulder', clavr:'rightshoulder',
               hipl:'leftupleg', hipr:'rightupleg', knl:'leftleg', knr:'rightleg',
               ftl:'leftfoot', ftr:'rightfoot' };
window.__buildBoneNorm = function(bones){
  var NX = {}, ALIAS = {}, k, nk, st;
  for(k in bones){
    nk = window.__normBoneKey(k);
    if(!NX[nk]) NX[nk] = bones[k];
    st = nk.replace(/^(mixamorig|bip0?1|armature|root|rig|j|c|def|org|mch)/,'');
    if(st && st!==nk && !ALIAS[st]) ALIAS[st] = bones[k];
  }
  for(k in ALIAS){ if(!NX[k]) NX[k] = ALIAS[k]; }
  for(k in _XCONV){ if(!NX[k] && NX[_XCONV[k]]) NX[k] = NX[_XCONV[k]]; }
  return NX;
};
// Resolve a clip/track bone name against a bound model. Returns the THREE.Bone or null.
window.__boneOf = function(model, name){
  if(!model || !model.userData) return null;
  var NX = model.userData.boneNorm;
  if(!NX){
    var BN = model.userData.boneByName; if(!BN) return null;
    NX = model.userData.boneNorm = window.__buildBoneNorm(BN);
  }
  // MEMO, positive AND negative. A capture carries ~50 finger tracks per key that our 28-joint rigs
  // will never have, and this is called for every track of every key of every clip on every frame —
  // measured 20,878 lookups in a 45s match. Without the negative half we would re-run two regex
  // passes per miss forever. `false` means "known miss", so `in` is the test, not truthiness.
  var C = model.userData.__boneMemo || (model.userData.__boneMemo = {});
  if(name in C) return C[name] || null;
  var nk = window.__normBoneKey(name);
  var hit = NX[nk] || NX[nk.replace(/^(mixamorig|bip0?1|armature|root|rig|j|c|def|org|mch)/,'')] || null;
  C[name] = hit || false;
  return hit;
};
// EXACT-NAME BONE MAP, tried BEFORE the substring table below.
// The substring table can only ever be as good as its first hit: 'lefthand' also matches
// "mixamorigLeftHandThumb1", 'head' also matches "N_Forehead_C_01". Those collisions are why the
// map was kept down to twelve safe tokens — and twelve tokens is why, MEASURED across idle, walk and
// attack, the HANDS, FEET, CLAVICLES and HEAD of every fighter showed a rotation change of exactly
// 0.00000 in every state. They were never wired to anything. A body whose hands, feet and head never
// move while the limbs swing is the action-figure look, precisely.
// Each row is [ [candidate names...], fromJoint, toJoint ]; the bone points from -> to.
// 2K RIG (BANNON_2K_RIG_MAP): the converted WWE 2K26 models ride the 175-joint universal rig with
// J_ names (J_Shoulder_L, J_Elbow_L, ...). Each entry's candidate list ends with its 2K bone, so the
// same retarget drives 2K models and Mixamo models — before this, a 2K model matched ZERO bones and
// held its bind pose as a frozen statue while the physics skeleton moved. The 2K spine maps
// J_Spine1->Spine, J_Spine2->Spine1, J_Chest->Spine2 (PR #217's retarget map).
const BONE_MAP_EXACT = [
  [['J_Clavicle_L','mixamorigLeftShoulder','LeftShoulder','shoulder_l','clavicle_l','L_Clavicle'],   'chest','shL'],
  [['J_Clavicle_R','mixamorigRightShoulder','RightShoulder','shoulder_r','clavicle_r','R_Clavicle'], 'chest','shR'],
  [['mixamorigLeftArm','LeftArm','upperarm_l','UpperArm_L','J_Shoulder_L'],     'shL','elL'],
  [['mixamorigRightArm','RightArm','upperarm_r','UpperArm_R','J_Shoulder_R'],   'shR','elR'],
  [['mixamorigLeftForeArm','LeftForeArm','lowerarm_l','ForeArm_L','J_Elbow_L'],   'elL','haL'],
  [['mixamorigRightForeArm','RightForeArm','lowerarm_r','ForeArm_R','J_Elbow_R'], 'elR','haR'],
  [['mixamorigLeftHand','LeftHand','hand_l','Hand_L','J_Wrist_L'],   'wrL','haL'],
  [['mixamorigRightHand','RightHand','hand_r','Hand_R','J_Wrist_R'], 'wrR','haR'],
  [['mixamorigLeftUpLeg','LeftUpLeg','thigh_l','UpLeg_L','J_Leg_L'],   'hipL','knL'],
  [['mixamorigRightUpLeg','RightUpLeg','thigh_r','UpLeg_R','J_Leg_R'], 'hipR','knR'],
  [['mixamorigLeftLeg','LeftLeg','calf_l','Leg_L','J_Knee_L'],   'knL','ftL'],
  [['mixamorigRightLeg','RightLeg','calf_r','Leg_R','J_Knee_R'], 'knR','ftR'],
  [['mixamorigLeftFoot','LeftFoot','foot_l','Foot_L','J_Foot_L'],   'ankL','ftL'],
  [['mixamorigRightFoot','RightFoot','foot_r','Foot_R','J_Foot_R'], 'ankR','ftR'],
  [['mixamorigSpine','Spine','spine_01','J_Spine1'],   'pelvis','spineMid'],
  [['mixamorigSpine1','Spine1','spine_02','J_Spine2'], 'spineLow','chest'],
  [['mixamorigSpine2','Spine2','spine_03','Chest','J_Chest'], 'spineMid','chest'],  // 'Chest' added web-upgrade models lane, 2026-11-19: Pantera's 22-joint WH rig names its chest bone 'Chest'
  [['mixamorigNeck','Neck','neck_01','J_Neck'],      'chest','head'],
  [['mixamorigHead','Head','head_01','J_Head'],      'neck','head']
];
const BONE_MAP = [
  ['leftarm','shL','elL'], ['leftforearm','elL','haL'],
  ['rightarm','shR','elR'], ['rightforearm','elR','haR'],
  ['leftupleg','hipL','knL'], ['leftleg','knL','ftL'],
  ['rightupleg','hipR','knR'], ['rightleg','knR','ftR'],
  ['spine2','pelvis','chest'], ['spine1','pelvis','chest'], ['spine','pelvis','chest'],
  ['neck','chest','head'],
  ['upper_arm.l','shL','elL'],['upperarm.l','shL','elL'],['upperarm_l','shL','elL'],['l_upperarm','shL','elL'],
  ['forearm.l','elL','haL'],['forearm_l','elL','haL'],['l_forearm','elL','haL'],['lowerarm.l','elL','haL'],
  ['upper_arm.r','shR','elR'],['upperarm.r','shR','elR'],['upperarm_r','shR','elR'],['r_upperarm','shR','elR'],
  ['forearm.r','elR','haR'],['forearm_r','elR','haR'],['r_forearm','elR','haR'],['lowerarm.r','elR','haR'],
  ['thigh.l','hipL','knL'],['thigh_l','hipL','knL'],['upperleg.l','hipL','knL'],['upper_leg.l','hipL','knL'],['l_thigh','hipL','knL'],
  ['shin.l','knL','ftL'],['shin_l','knL','ftL'],['calf.l','knL','ftL'],['lowerleg.l','knL','ftL'],['lower_leg.l','knL','ftL'],
  ['thigh.r','hipR','knR'],['thigh_r','hipR','knR'],['upperleg.r','hipR','knR'],['upper_leg.r','hipR','knR'],['r_thigh','hipR','knR'],
  ['shin.r','knR','ftR'],['shin_r','knR','ftR'],['calf.r','knR','ftR'],['lowerleg.r','knR','ftR'],['lower_leg.r','knR','ftR']
];
// custom maps for non-standard skeletons (token matched as substring of lowercased bone name)
const BONE_MAP_OVERRIDES = {
  jin: [
    ['arm left shoulder 2','shL','elL'], ['arm left elbow','elL','haL'],
    ['arm right shoulder 2','shR','elR'], ['arm right elbow','elR','haR'],
    ['leg left thigh','hipL','knL'], ['leg left knee','knL','ftL'],
    ['leg right thigh','hipR','knR'], ['leg right knee','knR','ftR'],
    ['spine lower','pelvis','chest'], ['head neck lower','chest','head'],
  ],

  chunli: [
    ['l upperarm','shL','elL'], ['l forearm','elL','haL'],
    ['r upperarm','shR','elR'], ['r forearm','elR','haR'],
    ['l thigh','hipL','knL'], ['l_knee','knL','ftL'],
    ['r thigh','hipR','knR'], ['r_knee','knR','ftR'],
    ['spine','pelvis','chest'], ['neck','chest','head']
  ]
};
// 'p1'..'p4' are the named slots; 'pN' generally is fighters[N-1] so bodies that arrive AFTER the
// bell — a run-in, a Royal Rumble entrant, a passer-by in the world — can use the same model path
// instead of being stuck with the procedural body. (They were: the only caller of the loader keyed
// off these four strings, so entrant five onwards never even requested a GLB.)
function fighterFor(side){
  if (side==='p1') return fighters[0];
  if (side==='p2') return fighters[1];
  if (side==='p3') return fighters[2];
  if (side==='p4') return fighters[3];
  var m = /^p(\d+)$/.exec(String(side||''));
  return m ? (fighters[(+m[1])-1] || null) : null;
}
/** Ask for THIS fighter's GLB, whoever they are and however late they arrived. */
function requestCharModel(f){
  try{
    if (!f || f.model || f._forceProc) return false;
    var i = fighters.indexOf(f); if (i < 0) return false;
    if (typeof applyCharModels !== 'function') return false;
    return applyCharModels('p' + (i+1)) !== false;
  }catch(e){ return false; }
}
window.requestCharModel = requestCharModel;
function setModelStatus(side,t){ modelStatusText[side]=t; if(side===modelSel){ const el=document.getElementById('modelStatus'); if(el) el.textContent=t; } refreshModelUI(); }
// ================================================================================================
// THE PROCEDURAL BODY IS NOT ALLOWED ON SCREEN UNLESS IT WAS CHOSEN. ONE RULE, ONE PLACE.
//
// OWNER, more times than any other complaint: "I keep saying I don't want to see procedural models
// unless that attire is selected but the procedural models keep appearing first and sometimes are
// the only thing that appear."
//
// I have fixed individual callers three separate times — removeFighterModel's keepHidden, the
// load-order gate, the select-screen double build — and he still sees it, because there is always
// one more caller. There are many places that show a body and only ONE function that does the
// showing. So the rule lives here and nothing above it can break it:
//
//   if a GLB has been REQUESTED for this fighter, the procedural body stays hidden. Full stop.
//   No timeout reveals it, no re-request flashes it, no wrapper overrides it, no failure reveals
//   it. Only a deliberate PROCEDURAL choice shows it.
//
// The only things that may show it: a fighter with no model requested at all, or PROCEDURAL attire
// chosen deliberately (_forceProc). A load that fails does NOT show it any more (load-order lane,
// 2026-11-19): _modelFailed stays as a diagnostic, and the loading indicator tells the player the
// model is unavailable. Slow, stalled or failed — the body never comes back on its own.
// window.PROC_FLASH=true restores the old behaviour for bisecting.
// ================================================================================================
function setProcVisible(f,vis){
  if (vis && window.PROC_FLASH !== true){
    try{
      if (f && f._charModelRequested && !f._forceProc){
        f.__procBlocked = (f.__procBlocked || 0) + 1;
        return;                       // his model is coming. He waits as himself, not as a tube.
      }
    }catch(e){}
  }
  for(const k in f.seg){ if(k==='aura')continue; if(f.seg[k]) f.seg[k].visible=vis; }
}
// Fully free a model's GPU memory (geometry + materials + textures + skeleton). Without this, every
// character/attire switch orphaned a 5-10MB GLB's buffers/textures -> GPU memory piled up -> the hard
// freeze + stray leftover meshes the owner saw on repeated select changes.
function disposeObject3D(obj){
  if(!obj || !obj.traverse) return;
  obj.traverse(function(o){
    try{ if(o.geometry && o.geometry.dispose) o.geometry.dispose(); }catch(e){}
    try{ if(o.material){ var mats=Array.isArray(o.material)?o.material:[o.material];
      mats.forEach(function(m){ if(!m)return; for(var k in m){ var v=m[k]; if(v&&v.isTexture&&v.dispose){ try{v.dispose();}catch(e){} } } if(m.dispose)m.dispose(); }); } }catch(e){}
    try{ if(o.skeleton && o.skeleton.dispose) o.skeleton.dispose(); }catch(e){}
  });
}
window.disposeObject3D = disposeObject3D;
// keepHidden=true means "a replacement model is already on its way" — do NOT reveal the procedural
// body on the way out.
//
// THIS IS THE "IT SWITCHES BACK TO PROCEDURAL" BUG, and it is one line.
// loadFighterModel() opens by calling removeFighterModel() to clear the old model, and this
// unconditionally did setProcVisible(f,true). So EVERY re-request of a model — entering character
// select, changing attire, the bell rebuilding the fighters — flashed the procedural tube body back
// on before the new GLB bound. Combined with the hide-on-bind timing that is exactly the sequence
// the owner keeps reporting: procedural, then GLB, then procedural again, then GLB. Four identities
// for one wrestler, none of them chosen.
// The procedural body is now revealed on exactly ONE occasion: a deliberate procedural choice
// (_forceProc). Never in the gap between two models, never on a failure, never on a stall.
function removeFighterModel(side, keepHidden){
  const f=fighterFor(side); if(!f) return;
  // a clear with no replacement coming also clears the in-flight dedupe marker, so a later
  // deliberate re-request is never refused
  if(!keepHidden){ try{ f._modelInFlight=null; f._modelInFlightAt=0; }catch(e){} }
  if(f.model){ try{scene.remove(f.model);}catch(e){} try{ disposeObject3D(f.model); }catch(e){} f.model=null; }
  f.modelUrl=null;
  // A CLEAR WITH NO REPLACEMENT COMING IS THE FAILURE SIGNAL — it records _modelFailed (diagnostic;
  // the models harness fails a case on it) but it NO LONGER reveals the procedural body (load-order
  // lane, 2026-11-19). A real 404 gets a LOADING-indicator "MODEL UNAVAILABLE", not a tube body:
  // the owner never sees the procedural body unless he deliberately chose it.
  if(!keepHidden){ try{ f._modelFailed = true; }catch(e){} }
  else { try{ f._modelFailed = false; }catch(e){} }
  if(f.seg && f._forceProc) setProcVisible(f,true);   // LOAD GATE: only a DELIBERATE procedural choice earns the body back
}
function applyChosenModels(){ ['p1','p2'].forEach(function(sd){ var ch=CHOSEN_MODEL&&CHOSEN_MODEL[sd]; var f=fighterFor(sd); if(!f || f.model || !ch || !ch.url) return;
  // NEVER stomp an in-flight character-model load: bumping the ticket makes the stale-load guard
  // drop the real GLB when it lands (THE procedural-fighters-only bug). Chosen model is a
  // fallback for sides with NO character model, not an override.
  if(f._charModelRequested) return;
  // self-heal stale saved choices pointing at embedded models that no longer ship in the file
  if(ch.url.indexOf('embedded:')===0){ var k=ch.url.slice(9); if(typeof FIGHTER_GLB_B64==='undefined' || !FIGHTER_GLB_B64[k]) return; }
  try{ loadFighterModel(sd, ch.url, ch.name); }catch(e){} }); }

// ===== UNIQUE PER-CHARACTER MODELS — each character carries its OWN .glb so the roster isn't a set
// of generic shared bodies. Keyed by character identity (name), persisted, and auto-loaded whenever
// that character fights on EITHER side. A model imported or AI-generated for "BANNON" then follows
// Bannon everywhere; another character gets a different unique model. Takes priority over the per-side
// CHOSEN_MODEL fallback. =====
// DEFAULT CHARACTER MODELS — the canon roster's AAA GLB bodies auto-load in a match so you fight AS
// the authored/skinned model, NOT the procedural three.js tube. Owner directive (2026-07-13): "tired
// of seeing all these three.js models — get the Tripo models appearing in game." Every char here has
// a banked skinned GLB (16-bone, geodesic + anatomical clamps). A user pick in the model menu still
// overrides (localStorage CHAR_MODEL wins). Add a row when a new canon model banks.
const CHAR_MODEL_DEFAULTS = {
  // owner-supplied Tripo model, rigged here by weight transfer from VIPER's 58-joint skeleton
  JAGER: { url:'assets/models/JAGER_repaired.glb', name:'Young Jager' },
  // BANNON: UniRig-rigged skinned mesh. Renders PERFECT (proven raw); the engine retarget was what
  // mangled it, so GLB_NATIVE_POSE now holds the model's own correct pose while calm (no bone-mangling)
  // and only physics-drives during action. Standing/idle/walking look right.
  BANNON:{url:'assets/models/BANNON_rigged.glb',name:'BANNON (canon)'},
  // MDickie fights AS his assembled WR3D body (decoded from his own game files, owner has
  // permission) — unskinned, so it goes through the rigid-chunk auto-rig path until UniRig'd.
  MDICKIE:{url:'assets/models/mdickie_char/MDICKIE_tinted.glb',name:'MDICKIE (WR3D)'},
  MAIME:{url:'assets/models/MAIME_repaired.glb',name:'MAIME (canon)'},
  MAIME:{url:'assets/models/MAIME.glb',name:'MAIME (canon)'},
  // JAGER — the Coven's scout. Owner's own generated body, ingested through
  // tools/models/ingest_character.sh: 1,978,239 tris -> 34,726 over four decimation passes, then
  // pre-scaled 0.978m -> 1.799m and given VIPER's proven 58-joint rig by weight transfer (mean
  // nearest-source distance 0.0170 m), then rescaled so the mesh fills its own skeleton
  // (bone/mesh ratio 1.055 -> 1.000). skinqa p95 0.1055 WEAK, rig continuity whole, 0 page errors.
  // The CLEAN-SHAVEN body is the default because the owner said the beard on the earlier generation
  // was far thicker than the character; the bearded and coat versions are attire.
  JAGER:{url:'assets/characters/jager/jager_attire01.glb',name:'JAGER · Model 1'},
  ONYX:{url:'assets/models/ONYX_skinned.glb',name:'ONYX'},
  CODY_CALLAHAN:{url:'assets/models/CODY_gear_skinned.glb',name:'CODY · Gear'},
  CAIN_ELIAS:{url:'assets/characters/cain_elias/cain_elias_attire01.glb',name:'CAIN ELIAS · Attire 1'},
  STICK_UP:{url:'assets/characters/cyborg_stick_up/cyborg_stick_up_attire01.glb',name:'CYBORG STICK-UP · Human / Full Hair'},
  FINXSSE:{url:'assets/models/NPC_FINXSSE_repaired.glb',name:'FINXSSE'},   // was procedural (pink) — real model exists, verified clean raw
  CIPHER:{url:'assets/models/CIPHER_rigged_repaired.glb',name:'CIPHER'},   // UniRig re-rig (22-joint, all limbs) — gate p95 0.027 vs 0.184; verified no action-smear
  ECHO:{url:'assets/models/ECHO_repaired.glb',name:'ECHO'},
  STATIC:{url:'assets/models/STATIC_repaired.glb',name:'STATIC'},
  HOLLOW:{url:'assets/models/HOLLOW_repaired.glb',name:'HOLLOW'},
  HALL_NIGHTER:{url:'assets/models/HALL_NIGHTER_repaired.glb',name:'HALL NIGHTER'},
  EDWIN_KENNEDY:{url:'assets/characters/edwin_kennedy/edwin_kennedy_attire02.glb',name:'EDWIN J. KENNEDY · Mustached Mogul'},
  // MELISSA KENNEDY — Stephanie McMahon 2002 body-morphed toward Chyna's build (Body_Chyna @ 0.7, face stays Stephanie's). The BANNON_BODY_MORPHS brick drives the blend; the GLB's default weight is 0.7. The 50/50 blend stays as an attire option.
  MELISSA_KENNEDY:{url:'assets/models/2k26/melissa_kennedy/melissa_kennedy_chyna_build.glb',name:'MELISSA KENNEDY · Chyna Build'},
  PABLO:{url:'assets/characters/pablo/pablo_attire01.glb',name:'PABLO · Golden Bull'},
  QUEEN_TYNESHIA:{url:'assets/models/TYNESHIA_repaired.glb',name:'QUEEN TYNESHIA'},
  TRIPLE_XXX:{url:'assets/models/TRIPLE_XXX_repaired.glb',name:'TRIPLE XXX'},
  EL_TORO_DE_ORO:{url:'assets/models/EL_TORO_DE_ORO_repaired.glb',name:'EL TORO DE ORO'},
  STAN_COMBS:{url:'assets/models/STAN_COMBS_gear_repaired.glb',name:'STAN COMBS'},
  // v159 owner drop (2026-07-14) — auto-load the freshly skinned + decimated AAA GLBs
  VIPER:{url:'assets/models/VIPER.glb',name:'VIPER'},
  BRUTUS:{url:'assets/models/BRUTUS_repaired.glb',name:'BRUTUS'},
  TITAN:{url:'assets/characters/titan/titan_attire01.glb',name:'TITAN · Attire 1'},
  KOBRA:{url:'assets/models/KOBRA.glb',name:'KOBRA'},
  MASTER_SENSEI:{url:'assets/characters/master_sensei/master_sensei_attire01.glb',name:'MASTER SENSEI · Goku Black / Rosé'},
  WRECK_PATTERSON:{url:'assets/characters/wreck_patterson/wreck_patterson_attire01.glb',name:'WRECK PATTERSON · Title-Fight Tee'},
  AARON_RUBEN:{url:'assets/models/AARON_RUBEN.glb',name:'AARON RUBEN'},
  // TARZANIAN DEVIL (2026-08-01). 28-joint UniRig skin, skinqa p95 0.0853 with all four limb bones
  // mapped — the same band as BANNON_rigged (0.0682), which is the model the game already ships as
  // the canon default. MEASURED, not assumed: an earlier note claimed he needed a height fix and a
  // ~90 degree yaw. BOTH WERE WRONG. tools/model_diag/pose_measure.cjs puts his shoulder axis on Z,
  // identical to BANNON_rigged and VIPER, and rendering all three from the same camera shows all
  // three in profile — he already faces the way the roster faces. The 0.98m bind height is likewise
  // a non-issue: the bind path measures true height off the bone world positions and applies
  // s = 1.78/hgt, then grounds the feet with yBase, so export scale never reaches the ring.
  TARZANIAN_DEVIL:{url:'assets/characters/tarzanian_devil/tarzanian_devil_attire01.glb',name:'TARZANIAN DEVIL · Attire 2'},

  // REMOVED 2026-07-25 — the "v160 UNIRIG PIPELINE PASS" block wired eight entries (GHOST, PHANTOM,
  // DEMON_X, LUNA_VEGA, SAMI_Z, JAXON_RYKER, BIG_BULL, COSMIC_DUST) that were DOUBLY dead: no GLB was
  // ever produced for any of them, AND none of them is a character in any registry (_addChar,
  // OPPONENTS, BANNON_ROSTER, CHAR_META). charModelFor() is keyed on a fighter's NAME, so nothing
  // could ever ask for them. They read as eight finished models and were eight lines of text.
  // scripts/model_wiring_audit.cjs --gate now blocks this class from coming back.

  // --- imported models (web-upgrade models lane, 2026-11-19) — generated, see tools/models/gen_model_wiring.py ---
  KIKO_TANAKA:{url:'assets/models/2k26/muta/muta_default.glb',name:'KIKO TANAKA · Default'},
  VAIN_ABEL:{url:'assets/characters/vain_abel/vain_abel_attire01.glb',name:'VAIN ABEL · Attire 1'},
  BUFFALO_BILL:{url:'assets/characters/buffalo_bill/buffalo_bill_attire03.glb',name:'BUFFALO BILL · Ashes (Hooded)'},
  SCOTT_HALL:{url:'assets/models/2k26/scott_hall/scott_hall_default.glb',name:'SCOTT HALL · Default'},
  BOOGEYMAN:{url:'assets/models/2k26/boogeyman/boogeyman_default.glb',name:'THE BOOGEYMAN · Default'},
  RICOCHET:{url:'assets/models/2k26/ricochet/ricochet_pwg.glb',name:'RICOCHET · PWG'},
  GRAVE:{url:'assets/models/2k20/gangrel/gangrel_default.glb',name:'GANGREL · Default'},
  AUSTIN_THEORY:{url:'assets/models/2k26/austin_theory/austin_theory_vision.glb',name:'AUSTIN THEORY · Vision'},
  BIG_E:{url:'assets/models/2k26/big_e/big_e_nxt.glb',name:'BIG E · NXT'},
  CM_PUNK:{url:'assets/models/2k26/cm_punk/cm_punk_joemashups.glb',name:'CM PUNK · Joemashups'},
  EDGE:{url:'assets/models/2k19/edge/edge_00_default.glb',name:'EDGE · Edge 00'},
  FINN_BALOR:{url:'assets/models/2k26/finn_balor/finn_balor_2026.glb',name:'FINN BÁLOR · 2026'},
  JOHN_CENA:{url:'assets/models/2k26/john_cena/john_cena_snme.glb',name:'JOHN CENA · SNME'},
  LOGAN_PAUL:{url:'assets/models/2k26/logan_paul/logan_paul_vision.glb',name:'LOGAN PAUL · Vision'},
  RANDY_ORTON:{url:'assets/models/2k26/randy_orton/randy_orton_retro.glb',name:'RANDY ORTON · Retro'},
  TEST:{url:'assets/models/2k26/test/test_default.glb',name:'TEST · Default'},
  AJ_STYLES:{url:'assets/models/2k26/aj_styles/aj_styles_june_02.glb',name:'AJ STYLES · NWA-TNA June \'02'},
  RIC_FLAIR:{url:'assets/models/2k26/ric_flair/ric_flair_starrcade_87.glb',name:'RIC FLAIR · Starrcade 87'},
  KARL_ANDERSON:{url:'assets/models/2k26/karl_anderson/karl_anderson_default.glb',name:'KARL ANDERSON · Default'},
  TITUS_ONEIL:{url:'assets/models/2k26/titus_oneil/titus_oneil_default.glb',name:'TITUS O\'NEIL · Default'},
  KEVIN_NASH:{url:'assets/models/2k26/kevin_nash/kevin_nash_default.glb',name:'KEVIN NASH · Default'},
  THE_ROCK:{url:'assets/models/2k26/the_rock/the_rock_a0_2002.glb',name:'THE ROCK · 2002'},
  CHRIS_JERICHO:{url:'assets/models/2k26/chris_jericho/chris_jericho_wm28.glb',name:'CHRIS JERICHO · WrestleMania 28'},
  SCOTT_STEINER:{url:'assets/models/2k26/scott_steiner/scott_steiner_default.glb',name:'SCOTT STEINER · Default'},
  CACTUS_JACK:{url:'assets/models/2k26/cactus_jack/cactus_jack_default.glb',name:'CACTUS JACK · Default'},
  STING:{url:'assets/models/2k26/sting/sting_havoc89.glb',name:'STING · Halloween Havoc \'89'},
  RONYE:{url:'assets/characters/ronye/ronye.glb',name:'KANYE WEST · Default — Champion hoodie'},   TRAP_SHINOBI:{url:'assets/characters/trap_shinobi/trap_shinobi.glb',name:'YOSHIMITSU · Default'},
  PENTAGON_JR:{url:'assets/models/2k26/penta/penta_default.glb',name:'PENTAGON JR. · Default'},
  ROAD_WARRIOR_ANIMAL:{url:'assets/models/2k26/animal/animal_default.glb',name:'ROAD WARRIOR ANIMAL · Default'},
  MATT_HARDY:{url:'assets/models/2k26/matt_hardy/matt_hardy_default.glb',name:'MATT HARDY · Default'},
  SHANE_MCMAHON:{url:'assets/models/2k26/shane/shane_wm_xv.glb',name:'SHANE MCMAHON · WM Xv'},
  DAMIAN_PRIEST:{url:'assets/models/2k26/priest/priest_default.glb',name:'DAMIAN PRIEST · Default'},
  LOCOMOTIVE:{url:'assets/models/2k26/locomotive/locomotive_albert_1999.glb',name:'LOCOMOTIVE · Albert 1999'},
  PANTERA:{url:'assets/characters/pantera/pantera_attire03.glb',name:'PANTERA · Leopard King'},
  YUKIHYO:{url:'assets/characters/yukihyo/yukihyo_attire01.glb',name:'YUKIHYŌ · Attire 1'},
  KING_TYRANT:{url:'assets/characters/king_tyrant/king_tyrant_attire01.glb',name:'KING TYRANT · White Tyrant'},
  STAR:{url:'assets/characters/star/star_attire01.glb',name:'STAR · Attire 1'},
  KRONOS:{url:'assets/characters/kronos/kronos_attire01.glb',name:'KRONOS · Attire 1'},
  THEORY:{url:'assets/characters/theory/theory_attire01_rigged.glb',name:'THEORY · Attire 1'},
  OSPREAY:{url:'assets/models/2k19/osprey/osprey_default.glb',name:'WILL OSPREAY · Default'},
  AWA_POP:{url:'assets/characters/awa_pop/awa_pop_attire02.glb',name:'AWA POP · Attire 2'},
  KINPO:{url:'assets/characters/kinpo/kinpo_attire01.glb',name:'KINPO · Attire 1'},
  MICHIKO:{url:'assets/characters/michiko/michiko_attire01.glb',name:'MICHIKO · Attire 1'},
  BRUNO:{url:'assets/characters/bruno/bruno_attire02.glb',name:'BRUNO · Sail the Sea'},
  DOC_FRANK:{url:'assets/characters/doc_frank/doc_frank_attire02.glb',name:'DOC FRANK · Base'},
  KEVIN:{url:'assets/characters/kevin/kevin_attire01.glb',name:'KEVIN · Attire'},
  CORNERSTONE:{url:'assets/characters/cornerstone/cornerstone_attire01.glb',name:'CORNERSTONE · Attire 1'},
  PURPLE_RAIN:{url:'assets/characters/purple_rain/purple_rain_attire01.glb',name:'PURPLE RAIN · Attire 1'},
  SCIMITAR:{url:'assets/characters/scimitar/scimitar_attire01.glb',name:'SCIMITAR · Attire 1'},
  SILVERTONGUE:{url:'assets/characters/silvertongue/silvertongue_attire01.glb',name:'SILVERTONGUE · Attire 1'},
  SKULL:{url:'assets/characters/skull/skull_attire01.glb',name:'SKULL · Attire 1'},
  ZUI:{url:'assets/characters/zui/zui_attire01.glb',name:'ZUI · Drunken Monk'},
  PERK_SPANGLED:{url:'assets/models/PERK_SPANGLED_rigged.glb',name:'PERK SPANGLED · No Mercy'},
  STONE_CORE:{url:'assets/models/STONE_CORE_rigged.glb',name:'STONE CORE · No Mercy'},
  O_GODD_DAMME:{url:'assets/models/O_GODD_DAMME_rigged.glb',name:'O. GODD DAMME · No Mercy'},
  WILDEBEEST:{url:'assets/models/WILDEBEEST_rigged.glb',name:'WILDEBEEST · No Mercy'},
  BRON_BREAKKER:{url:'assets/models/2k26/bron_breakker/bron_breakker_backlash.glb',name:'BRON BREAKKER · Backlash'},
  EL_GRANDE_AMERICANO:{url:'assets/models/2k26/el_grande_americano/el_grande_americano_default.glb',name:'EL GRANDE AMERICANO · Default'},
  ISHOWSPEED:{url:'assets/models/2k26/ishowspeed/ishowspeed_wm42.glb',name:'ISHOWSPEED · WM42'},
  KELLY_KELLY:{url:'assets/models/2k26/kelly_kelly/kelly_kelly_default.glb',name:'KELLY KELLY · Default'},
  KENDAL_GREY:{url:'assets/models/2k26/kendal_grey/kendal_grey_default.glb',name:'KENDAL GREY · Default'},
  NIC_NEMETH:{url:'assets/models/2k26/nic_nemeth/nic_nemeth_2026.glb',name:'NIC NEMETH · 2026'},
  ROMAN_REIGNS:{url:'assets/models/2k26/roman_reigns/roman_reigns_joemashups.glb',name:'ROMAN REIGNS · Joemashups'},
  RUSEV:{url:'assets/models/2k26/rusev/rusev_wm42.glb',name:'RUSEV · WM42'},
  TORRIE_WILSON:{url:'assets/models/2k26/torrie_wilson/torrie_wilson_default.glb',name:'TORRIE WILSON · Default'},
  PAC:{url:'assets/models/2k26/pac/pac_26_default.glb',name:'PAC · 2026'},
  THE_MIZ:{url:'assets/models/2k26/the_miz/the_miz_default.glb',name:'THE MIZ · Default'},
  ABYSS:{url:'assets/models/2k26/abyss/abyss_default.glb',name:'ABYSS · Abyss'},
  CHYNA:{url:'assets/models/2k26/chyna/chyna_default.glb',name:'CHYNA · Default'},
  GREAT_KHALI:{url:'assets/models/2k26/khali/khali_default.glb',name:'THE GREAT KHALI · Great Khali'},
  BRAY_WYATT:{url:'assets/models/2k26/bray_wyatt/bray_wyatt_2016.glb',name:'BRAY WYATT · 2016'},
  BRODIE_LEE:{url:'assets/models/2k19/brodie_lee/brodie_lee_40102.glb',name:'BRODIE LEE · 40102'},
  THE_FIEND:{url:'assets/models/2k26/fiend/fiend_2k25_port.glb',name:'THE FIEND · 2k25 Port'},
  HUSKY_HARRIS:{url:'assets/models/2k26/husky_harris/husky_harris_default.glb',name:'HUSKY HARRIS · Default'},
  LUKE_HARPER:{url:'assets/models/2k26/luke_harper/luke_harper_bladez_2k24.glb',name:'LUKE HARPER · Bladez 2k24'},
  RYBACK:{url:'assets/models/2k26/ryback/ryback_2013.glb',name:'RYBACK · 2013'},
  SKIP_SHEFFIELD:{url:'assets/models/2k26/skip_sheffield/skip_sheffield_joe_2k23.glb',name:'SKIP SHEFFIELD · Joe 2k23'},
  TREVOR_LEE:{url:'assets/models/2k26/trevor_lee/trevor_lee_tna18.glb',name:'TREVOR LEE · TNA 18'},

  // --- original cast defaults (web-upgrade coverage lane, 2026-11-19) — generated, see tools/models/gen_model_wiring.py ---
  KAGE:{url:'assets/models/KAGE_rigged.glb',name:'KAGE · No Mercy + CAW'},
  ZEPHYR:{url:'assets/models/ZEPHYR_rigged.glb',name:'ZEPHYR · No Mercy + CAW'},
  MORTUS:{url:'assets/models/MORTUS_rigged.glb',name:'MORTUS · No Mercy + CAW'},
  GOLEM:{url:'assets/models/GOLEM_rigged.glb',name:'GOLEM · No Mercy + CAW'},
  RONIN:{url:'assets/models/RONIN_rigged.glb',name:'RONIN · No Mercy + CAW'},
  ATLAS_VANCE:{url:'assets/models/ATLAS_VANCE_rigged.glb',name:'ATLAS VANCE · No Mercy + CAW'},

  BRET_HART:{url:'assets/models/2k26/bret_hart/bret_hart_wrestlemania_12_96.glb',name:'BRET HART · Wrestlemania 12 96'},
  GOLDBERG:{url:'assets/models/2k26/goldberg/goldberg_default.glb',name:'GOLDBERG · Default'},

  JEFF_HARDY:{url:'assets/models/2k26/jeff_hardy/jeff_hardy_default.glb',name:'JEFF HARDY · Default'},
  LITA:{url:'assets/models/2k26/lita/lita_default.glb',name:'LITA · Default'},
  ROAD_DOGG:{url:'assets/models/2k26/road_dogg/road_dogg_default.glb',name:'ROAD DOGG · Default'},
  STEPHANIE_MCMAHON:{url:'assets/models/2k26/stephanie_mcmahon/stephanie_mcmahon_raw_2002.glb',name:'STEPHANIE MCMAHON · Raw 2002'},
  TRIPLE_H:{url:'assets/models/2k26/triple_h/triple_h_noc_2008.glb',name:'TRIPLE H · Noc 2008'},

  GORGON:{url:'assets/models/2k26/gorgon/gorgon_mabel_wwf.glb',name:'BIG DADDY V · Mabel Wwf'},
  TERRY_FUNK:{url:'assets/models/2k26/terry_funk/terry_funk_default.glb',name:'TERRY FUNK · Default'},
  CHRIS_BENOIT:{url:'assets/models/2k26/chris_benoit/chris_benoit_default.glb',name:'CHRIS BENOIT · Default'},
  LUKE_GALLOWS:{url:'assets/models/2k26/luke_gallows/luke_gallows_default.glb',name:'LUKE GALLOWS · Default'},
  FAROOQ:{url:'assets/models/2k26/farooq/farooq_default.glb',name:'FAROOQ · Default'},
  BRADSHAW:{url:'assets/models/2k26/bradshaw/bradshaw_acolytes99.glb',name:'BRADSHAW · Acolytes99'},

  KRAY_Z:{url:'assets/characters/kray_z/kray_z_default.glb',name:'JAY-Z · Default — Grey suit'},

  CRUX:{url:'assets/models/2k26/crux/crux_christian_2k22.glb',name:'CHRISTIAN CAGE · Christian 2K22'},
  CAPTAIN_UNITY:{url:'assets/models/2k26/captain_unity/captain_unity_fully_loaded.glb',name:'D\'LO BROWN · Fully Loaded'},
  X_KID:{url:'assets/models/2k26/x_kid/x_kid_syxx_2k25.glb',name:'X-PAC · Syxx 2K25'},
  AGENT_CANUCK:{url:'assets/models/2k26/agent_canuck/agent_canuck_gedo.glb',name:'GEDO · Gedo'},
  MACHINE_TIGER:{url:'assets/models/2k26/machine_tiger/machine_tiger_kawada.glb',name:'TOSHIAKI KAWADA · Kawada'},
  ASS_MAN_BILLY:{url:'assets/models/2k26/ass_man_billy/billy_gunn.glb',name:'BILLY GUNN · AEW'},
  COLD_FROST:{url:'assets/models/2k26/cold_frost/cold_frost_hase_koc2.glb',name:'HIROSHI HASE · Hase KoC2'},
  VINCE_M:{url:'assets/models/2k26/vince_m/vince_m_1998.glb',name:'VINCE MCMAHON · 1998'},
  RAJA_ASCENDANT:{url:'assets/models/koc2/raja_ascendant_blue_krishna.glb',name:'RAJA · Krishna Blue'},
  RYUJI_TATSU:{url:'assets/models/koc2/ryuji_tatsu_tenryu.glb',name:'RYUJI TATSU · KoC2 Tenryu'},
  SHAOLIN_SHADOW:{url:'assets/models/koc2/shaolin_shadow_nakajima.glb',name:'SHAOLIN SHADOW · KoC2 Nakajima'},
  SLICK_WILLY:{url:'assets/models/koc2/slick_willy_inoue.glb',name:'SLICK WILLY · KoC2 Inoue'},
  MASATO_IIDA:{url:'assets/models/koc2/masato_iida_hashimoto.glb',name:'MASATO IIDA · KoC2 Hashimoto (alt)'},
  HAMMER:{url:'assets/models/koc2/hammer/hammer_kobashi_koc2.glb',name:'HAMMER · Default'},
  ZENITH:{url:'assets/models/koc2/zenith/zenith_misawa_koc2.glb',name:'ZENITH · Default'},
  MARQUIS:{url:'assets/models/2k26/marquis/marquis_kushida_2k25.glb',name:'MARQUIS · Kushida 2K25'},
  KARMA:{url:'assets/models/2k26/karma/karma_default.glb',name:'KARMA · Street'},
  SOLARIS_JUSTICE:{url:'assets/models/2k26/solaris_justice/solaris_justice_komander_2k23.glb',name:'SOLARIS JUSTICE · Komander'},
  RED_CLOUD:{url:'assets/models/2k26/red_cloud/red_cloud_tatanka_2k19.glb',name:'RED CLOUD · Tatanka'},
  MDICKIE_LEGEND:{url:'assets/models/2k26/mdickie_legend/mdickie_legend_default.glb',name:'MDICKIE LEGEND · Classic'},
  CIERRA:{url:'assets/models/2k26/cierra/cierra_statlander_2k24.glb',name:'CIERRA · Statlander \'21'},
  NEXUS_PRIME:{url:'assets/models/2k26/nexus_prime/nexus_prime_nanao_2k25.glb',name:'NEXUS PRIME · Nanao Misaki'},
  BRISK_CJ:{url:'assets/models/2k26/brisk_cj/brisk_cj_lio_rush_2k22.glb',name:'BRISK CJ · Lio Rush WK17'},
  BLUE_P6:{url:'assets/models/2k26/blue_p6/blue_p6_keith_lee_2k24.glb',name:'BLUE P6 · Keith Lee AEW'},
  CASSIAN_THORNE:{url:'assets/models/2k26/cassian_thorne/cassian_thorne_danielson_2k22.glb',name:'CASSIAN THORNE · Bryan Danielson'},
  KRUSHA_P:{url:'assets/models/2k26/chris_bey/chris_bey_default.glb',name:'KRUSHA P · Default'},
  PRINCE:{url:'assets/models/2k26/carmelo_hayes/carmelo_hayes_mitb.glb',name:'PRINCE · MITB'},
  CLUB_GOD:{url:'assets/models/2k26/keith_lee/keith_lee_default.glb',name:'CLUB GOD · Default'},
  SLIME:{url:'assets/models/2k26/trick_williams/trick_williams_rr26.glb',name:'SLIME · Royal Rumble \'26'},
  THE_VANDAL:{url:'assets/models/2k26/the_vandal/the_vandal_hollywood_hogan_98.glb',name:'HOLLYWOOD HOGAN · Hollywood Hogan \'98'},
  THE_CUBIST:{url:'assets/models/2k26/the_cubist/the_cubist_vader_raw_12.glb',name:'VADER · Vader RAW \'12'},
  KID_GLIDE:{url:'assets/models/2k26/kid_glide/kid_glide_neville_nxt.glb',name:'ADRIAN NEVILLE · Neville NXT'},
  IRON_TUSK:{url:'assets/models/2k19/iron_tusk/iron_tusk_hawk_nwa.glb',name:'ROAD WARRIOR HAWK · Hawk NWA'},
  AIR_JORDAN:{url:'assets/models/2k26/air_jordan/air_jordan_americano_dark.glb',name:'EL GRANDE AMERICANO · Dark Steel'},
  JOHN_FORD:{url:'assets/models/2k26/john_ford/john_ford_default.glb',name:'JOHN FORD · Marine-era'},
  AKON_WARRIOR:{url:'assets/models/2k26/akon_warrior/akon_warrior_default.glb',name:'AKON WARRIOR · Umaga'},
  KENJI_SAITO:{url:'assets/models/vpw2/kenji_saito/kenji_saito_default.glb',name:'KENJI SAITO · VPW2'},
  HIKARU_ARASHI:{url:'assets/models/vpw2/hikaru_arashi/hikaru_arashi_default.glb',name:'HIKARU ARASHI · VPW2'},
  HEATH_BROKER:{url:'assets/models/vpw2/heath_broker/heath_broker_default.glb',name:'HEATH BROKER · VPW2'},
  GHOST_OF_LAHORE:{url:'assets/models/koc2/ghost_of_lahore/ghost_of_lahore_default.glb',name:'GHOST OF LAHORE · KoC2'},
  GREAT_WHITE_NORTH:{url:'assets/models/koc2/great_white_north/great_white_north_default.glb',name:'GREAT WHITE NORTH · KoC2'},
  HARDCORE_HARRY:{url:'assets/models/koc2/hardcore_harry/hardcore_harry_default.glb',name:'HARDCORE HARRY · KoC2'},
  FINANCE_DEMON:{url:'assets/models/2k26/finance_demon/finance_demon_default.glb',name:'FINANCE DEMON · Chono'},
  ASTRID:{url:'assets/models/2k26/astrid/astrid_default.glb',name:'ASTRID · Maryse'},
  AUDITOR_PRIME:{url:'assets/models/2k26/auditor_prime/auditor_prime_default.glb',name:'AUDITOR PRIME · Vince \'98'},
  AUDITOR_SECOND:{url:'assets/models/2k26/auditor_second/auditor_second_default.glb',name:'AUDITOR SECOND · Blended Suit'},
  CELTIC_FURY:{url:'assets/models/2k26/celtic_fury/celtic_fury_default.glb',name:'CELTIC FURY · Kilt \'20'},
  CHIP:{url:'assets/models/2k26/chip/chip_default.glb',name:'CHIP · Miz \'26'},
  DICE:{url:'assets/models/2k26/dice/dice_default.glb',name:'DICE · Miz \'26'},
  GENERAL_VANCE:{url:'assets/models/2k26/general_vance/general_vance_default.glb',name:'GENERAL VANCE · Rection'},
  LADY_RHIANNON:{url:'assets/models/2k26/lady_rhiannon/lady_rhiannon_default.glb',name:'LADY RHIANNON · Paige'},
  LION_OF_PUNJAB:{url:'assets/models/2k26/lion_of_punjab/lion_of_punjab_default.glb',name:'LION OF PUNJAB · Jinder \'21'},
  ALEXA_BLISS:{url:'assets/models/2k26/alexa_bliss_2019/default_attire.glb',name:'ALEXA BLISS · Default Attire'},
  BIANCA_BELAIR:{url:'assets/models/2k26/bianca_belair_2019/default_attire__bakedfile01.glb',name:'BIANCA BELAIR · Default Attire'},
  CODY_RHODES:{url:'assets/models/2k26/cody_rhodes/default_attire.glb',name:'CODY RHODES · Default Attire'},
  IYO_SKY:{url:'assets/models/2k26/iyo_sky/default_attire.glb',name:'IYO SKY · Default Attire'},
  JEY_USO:{url:'assets/models/2k26/jey_uso_2019/default_attire.glb',name:'JEY USO · Default Attire'},
  LIV_MORGAN:{url:'assets/models/2k26/liv_morgan_2019/default_attire__bakedfile01.glb',name:'LIV MORGAN · Default Attire'},
  NIA_JAX:{url:'assets/models/2k26/nia_jax_2019/default_attire__bakedfile01.glb',name:'NIA JAX · Default Attire'},
  RHEA_RIPLEY:{url:'assets/models/2k26/rhea_ripley_2019/default_attire__bakedfile01.glb',name:'RHEA RIPLEY · Default Attire'},
  BOOKER_T:{url:'assets/models/2k26/booker_t_announcer/announcer_attire.glb',name:'BOOKER T · Announcer Attire'},
  COREY_GRAVES:{url:'assets/models/2k26/corey_graves/default_attire.glb',name:'COREY GRAVES · Default Attire'},
  MICHAEL_COLE:{url:'assets/models/2k26/michael_cole/default_attire.glb',name:'MICHAEL COLE · Default Attire'},
  MIKE_ROME:{url:'assets/models/2k26/mike_rome/default_attire.glb',name:'MIKE ROME · Default Attire'},
  REFEREE_00_2019:{url:'assets/models/2k26/referee_00_2019/base.glb',name:'REFEREE 00 2019 · Base Model'},
  REFEREE_10_2019:{url:'assets/models/2k26/referee_10_2019/base.glb',name:'REFEREE 10 2019 · Base Model'},
  REFEREE_10_ECW_OLDSCHOOL_2:{url:'assets/models/2k26/referee_10_ecw_oldschool_2/base.glb',name:'REFEREE 10 ECW OLDSCHOOL 2 · Base Model'},
  REFEREE_20_2019:{url:'assets/models/2k26/referee_20_2019/base.glb',name:'REFEREE 20 2019 · Base Model'},
  REFEREE_2_00:{url:'assets/models/2k26/referee_2_00/base.glb',name:'REFEREE 2 00 · Base Model'},
  REFEREE_2_10:{url:'assets/models/2k26/referee_2_10/base.glb',name:'REFEREE 2 10 · Base Model'},
  REFEREE_2_20:{url:'assets/models/2k26/referee_2_20/base.glb',name:'REFEREE 2 20 · Base Model'},
  REFEREE_2_30:{url:'assets/models/2k26/referee_2_30/base.glb',name:'REFEREE 2 30 · Base Model'},
  REFEREE_2_40:{url:'assets/models/2k26/referee_2_40/base.glb',name:'REFEREE 2 40 · Base Model'},
  REFEREE_2_50:{url:'assets/models/2k26/referee_2_50/base.glb',name:'REFEREE 2 50 · Base Model'},
  REFEREE_2_80_SCRATCHLOGO2:{url:'assets/models/2k26/referee_2_80_scratchlogo2/base.glb',name:'REFEREE 2 80 SCRATCHLOGO2 · Base Model'},
  REFEREE_2_90_BLOCKLOGO2:{url:'assets/models/2k26/referee_2_90_blocklogo2/base.glb',name:'REFEREE 2 90 BLOCKLOGO2 · Base Model'},
  REFEREE_30_2019:{url:'assets/models/2k26/referee_30_2019/base.glb',name:'REFEREE 30 2019 · Base Model'},
  REFEREE_40_2019:{url:'assets/models/2k26/referee_40_2019/base.glb',name:'REFEREE 40 2019 · Base Model'},
  REFEREE_50_2019:{url:'assets/models/2k26/referee_50_2019/base.glb',name:'REFEREE 50 2019 · Base Model'},
  REFEREE_60_2019:{url:'assets/models/2k26/referee_60_2019/base.glb',name:'REFEREE 60 2019 · Base Model'},
  REFEREE_70_2019:{url:'assets/models/2k26/referee_70_2019/base.glb',name:'REFEREE 70 2019 · Base Model'},
  REFEREE_80_2019:{url:'assets/models/2k26/referee_80_2019/base.glb',name:'REFEREE 80 2019 · Base Model'},
  REFEREE_90_2019:{url:'assets/models/2k26/referee_90_2019/base.glb',name:'REFEREE 90 2019 · Base Model'},
  REFEREE_ADRIAN_BUTLER:{url:'assets/models/2k26/referee_adrian_butler/default_attire.glb',name:'REFEREE ADRIAN BUTLER · Default Attire'},
  REFEREE_AJA_SMITH:{url:'assets/models/2k26/referee_aja_smith/default_attire.glb',name:'REFEREE AJA SMITH · Default Attire'},
  REFEREE_CHAD_PATTON:{url:'assets/models/2k26/referee_chad_patton/default_attire.glb',name:'REFEREE CHAD PATTON · Default Attire'},
  REFEREE_CHARLES_ROBINSON:{url:'assets/models/2k26/referee_charles_robinson/default_attire.glb',name:'REFEREE CHARLES ROBINSON · Default Attire'},
  REFEREE_CHIP_DANNING:{url:'assets/models/2k26/referee_chip_danning/default_attire.glb',name:'REFEREE CHIP DANNING · Default Attire'},
  REFEREE_DALLAS_IRVIN:{url:'assets/models/2k26/referee_dallas_irvin/default_attire.glb',name:'REFEREE DALLAS IRVIN · Default Attire'},
  REFEREE_DANILO_ANFIBIO:{url:'assets/models/2k26/referee_danilo_anfibio/default_attire.glb',name:'REFEREE DANILO ANFIBIO · Default Attire'},
  REFEREE_DAN_ENGLER:{url:'assets/models/2k26/referee_dan_engler/default_attire.glb',name:'REFEREE DAN ENGLER · Default Attire'},
  REFEREE_DEREK_SANDERS:{url:'assets/models/2k26/referee_derek_sanders/default_attire.glb',name:'REFEREE DEREK SANDERS · Default Attire'},
  REFEREE_EDDIE_ORENGO:{url:'assets/models/2k26/referee_eddie_orengo/default_attire.glb',name:'REFEREE EDDIE ORENGO · Default Attire'},
  REFEREE_FELIX_FERNANDEZ:{url:'assets/models/2k26/referee_felix_fernandez/default_attire.glb',name:'REFEREE FELIX FERNANDEZ · Default Attire'},
  REFEREE_F_10:{url:'assets/models/2k26/referee_f_10/base.glb',name:'REFEREE F 10 · Base Model'},
  REFEREE_GARY_WILSON:{url:'assets/models/2k26/referee_gary_wilson/default_attire.glb',name:'REFEREE GARY WILSON · Default Attire'},
  REFEREE_JASON_AYERS:{url:'assets/models/2k26/referee_jason_ayers/default_attire.glb',name:'REFEREE JASON AYERS · Default Attire'},
  REFEREE_JEREMY_MARCUS:{url:'assets/models/2k26/referee_jeremy_marcus/default_attire.glb',name:'REFEREE JEREMY MARCUS · Default Attire'},
  REFEREE_JESSIKA_CARR:{url:'assets/models/2k26/referee_jessika_carr/default_attire.glb',name:'REFEREE JESSIKA CARR · Default Attire'},
  REFEREE_JOEY_GONZALES:{url:'assets/models/2k26/referee_joey_gonzales/default_attire.glb',name:'REFEREE JOEY GONZALES · Default Attire'},
  REFEREE_JOHN_CONE:{url:'assets/models/2k26/referee_john_cone/default_attire.glb',name:'REFEREE JOHN CONE · Default Attire'},
  REFEREE_ROD_ZAPATA:{url:'assets/models/2k26/referee_rod_zapata/default_attire.glb',name:'REFEREE ROD ZAPATA · Default Attire'},
  REFEREE_RYAN_TRAN:{url:'assets/models/2k26/referee_ryan_tran/default_attire.glb',name:'REFEREE RYAN TRAN · Default Attire'},
  REFEREE_SHAWN_BENNETT:{url:'assets/models/2k26/referee_shawn_bennett/default_attire.glb',name:'REFEREE SHAWN BENNETT · Default Attire'},
  REFEREE_VICTORIA_DERICCO:{url:'assets/models/2k26/referee_victoria_dericco/default_attire.glb',name:'REFEREE VICTORIA DERICCO · Default Attire'},
  RING_BELL_STAFF:{url:'assets/models/2k26/ring_bell_staff_2017/base.glb',name:'RING BELL STAFF · Base Model'},
  WADE_BARRETT:{url:'assets/models/2k26/wade_barrett_announcer/announcer_attire.glb',name:'WADE BARRETT · Announcer Attire'},
  SHINSUKE_NAKAMURA:{url:'assets/models/2k19/shinsuke_nakamura/shinsuke_nakamura_50602.glb',name:'SHINSUKE NAKAMURA · 2K23 Ring'},

};
let CHAR_MODEL = (function(){ try{ var r=localStorage.getItem('bannonCharModels'); if(r) return JSON.parse(r); }catch(e){} return {}; })();
function charModelKey(f){ var n=(typeof fname==='function'?fname(f):(f&&f.opts&&f.opts.name))||''; return String(n).toUpperCase().replace(/[^A-Z0-9]/g,'_'); }
// user-saved binding wins; otherwise fall back to the canon default. Toggle off with AUTO_CHAR_MODELS=false.
window.AUTO_CHAR_MODELS = (window.AUTO_CHAR_MODELS!==undefined)?window.AUTO_CHAR_MODELS:true;
function charModelFor(ck){ if(!ck) return null; if(CHAR_MODEL[ck]&&CHAR_MODEL[ck].url) return CHAR_MODEL[ck];
  if(window.AUTO_CHAR_MODELS && CHAR_MODEL_DEFAULTS[ck]) return CHAR_MODEL_DEFAULTS[ck]; return null; }
// ===== MDICKIE BASE ATTIRE LAYER =====
// A shared, low-poly MDickie-STYLE base body per archetype — a rung above the procedural body for any
// character who otherwise only has the legacy look. The base GLBs are NOT in the repo (MDickie ships no
// per-character models; every wrestler is a shared base reskinned at runtime). Drop the base bodies in
// assets/models/mdickie_bases/<BASE>.glb (see docs/MDICKIE_BASES.md) and this layer lights up; until
// then, picking it degrades gracefully to the procedural body (no broken load). Mapping is by the
// character's archetype + gender, with named overrides for the real-wrestler-inspired canon roster.
window.MDICKIE_BASE_DIR = window.MDICKIE_BASE_DIR || 'assets/models/mdickie_bases/';
window.MDICKIE_BASES = window.MDICKIE_BASES || ['MONSTER','POWERHOUSE','TECHNICIAN','BRAWLER','CRUISER','LUCHADOR','SUIT','FEMALE','FEMALE_ATHLETIC','REFEREE'];
// named overrides: character key -> base (real-wrestler inspiration or a specific silhouette)
window.MDICKIE_MAP = Object.assign({
  VAIN_ABEL:'MONSTER', IRON_TUSK:'MONSTER', GRAVE:'MONSTER', MOKK_GNARLY:'MONSTER', KRUSHA_P:'MONSTER',
  TITAN:'MONSTER', GOLEM:'MONSTER', THE_BOULDER:'POWERHOUSE', EL_TORO_DE_ORO:'POWERHOUSE', BRUTUS:'POWERHOUSE',
  LOCOMOTIVE:'POWERHOUSE', KRAY_Z:'BRAWLER', JUDAS_MESSIAH:'TECHNICIAN', THE_SAINT:'TECHNICIAN',
  DRAKE_VANE:'TECHNICIAN', JOHN_FORD:'TECHNICIAN', THE_THINKER:'TECHNICIAN', THE_REPETITION:'TECHNICIAN',
  KID_GLIDE:'CRUISER', AIR_JORDAN:'CRUISER', THE_VELOCITY:'CRUISER', LUNA_GNARLY:'FEMALE_ATHLETIC',
  LUCHADOR_RELAMPAGO:'LUCHADOR', LUCHADOR_TRUENO:'LUCHADOR', REY_FUEGO:'LUCHADOR',
  TRIPLE_XXX:'POWERHOUSE', THE_BAD_GAL:'FEMALE', MELISSA_KENNEDY:'FEMALE', LADY_RHIANNON:'FEMALE',
  ASTRID:'FEMALE_ATHLETIC', QUEEN_TYNESHIA:'FEMALE', TIGHTROPE:'FEMALE_ATHLETIC',
  COMMENTATOR_MARKS:'SUIT', RING_ANNOUNCER:'SUIT', REFEREE:'REFEREE',
  COMMENTARY_VOICE_A:'SUIT', COMMENTARY_VOICE_B:'SUIT'
}, window.MDICKIE_MAP||{});
// REAL FILES for each base body. assets/models/mdickie_bases/ does not exist and never did, so every
// fighter routed through _mdickieBase resolved to a URL that 404s, failed the CDN retry too, and
// silently popped back to the procedural body — the archetype-base path did nothing at all. These are
// bodies that ARE in the repo, matched by build, so the fallback now actually lands on a wrestler.
window.MDICKIE_BASE_FILES = Object.assign({
  POWERHOUSE:      'assets/models/TITAN_v2.glb',
  BRAWLER:         'assets/models/BRUTUS_repaired.glb',
  TECHNICIAN:      'assets/models/CIPHER_rigged_repaired.glb',
  CRUISER:         'assets/models/VIPER.glb',
  LUCHADOR:        'assets/models/EL_TORO_DE_ORO_repaired.glb',
  FEMALE:          'assets/models/TYNESHIA_repaired.glb',
  FEMALE_ATHLETIC: 'assets/models/ONYX_skinned.glb',
  SUIT:            'assets/models/STAN_COMBS_gear_repaired.glb',
  REFEREE:         'assets/models/STAN_COMBS_gear_repaired.glb'
}, window.MDICKIE_BASE_FILES||{});
function mdickieBaseUrl(base){
  if(window.MDICKIE_BASE_FILES[base]) return window.MDICKIE_BASE_FILES[base];
  return window.MDICKIE_BASE_DIR + base + '.glb';        // if the base dir is ever populated, it wins
}
function mdickieBaseFor(charName){
  var k=String(charName||'').toUpperCase().replace(/[^A-Z0-9]/g,'_');
  if(window.MDICKIE_MAP[k]) return mdickieBaseUrl(window.MDICKIE_MAP[k]);
  var meta=(window.CHAR_META&&window.CHAR_META[k])||{};
  var body=(window.CHAR_BODY&&window.CHAR_BODY[k])||{};
  var base;
  if((body.fem||0) >= 0.5) base = (meta.archetype==='highFlyer'||meta.archetype==='technician') ? 'FEMALE_ATHLETIC' : 'FEMALE';
  else base = ({powerhouse:'POWERHOUSE', brawler:'BRAWLER', technician:'TECHNICIAN', striker:'BRAWLER',
                highFlyer:'CRUISER', enigma:'TECHNICIAN', freeAgent:'BRAWLER'})[meta.archetype||'freeAgent'] || 'BRAWLER';
  return mdickieBaseUrl(base);
}
window.mdickieBaseUrl = mdickieBaseUrl;
window.mdickieBaseFor = mdickieBaseFor;
function applyCharModels(only){ (only ? [only] : ['p1','p2','p3','p4']).forEach(function(sd){ var f=fighterFor(sd); if(!f||f.model) return; if(f._forceProc) return;
  // ── THE PROCEDURAL BODY MUST NEVER BE SEEN UNLESS IT WAS CHOSEN ──────────────────────────────
  // OWNER LAW, said repeatedly: "procedural model attires should not appear ever unless chose".
  // What he sees today: procedural body first, swaps to the GLB somewhere around character select,
  // swaps BACK to procedural, then back to the GLB once the match starts. Four visible identities
  // for one wrestler.
  //
  // THE HISTORY, because this has been flipped twice and must not be flipped a third time:
  //   v1 hid the procedural body the moment the async load was KICKED. Correct intent — but the GLB
  //      was measured binding 64 SECONDS after the bell while competing with 248 MB of other boot
  //      fetches, so you wrestled as an invisible man for a minute.
  //   v2 (this line, until now) reverted to hiding on BIND, and left `_hideProc` an EMPTY FUNCTION.
  //      That trades an invisible fighter for the procedural flash — which is the bug he keeps
  //      reporting. Neither is acceptable and the argument between them missed the real problem:
  //      A SIXTY-FOUR SECOND LOAD IS THE BUG. Hiding is not what needs fixing; latency is.
  //
  // v3, what this does now:
  //   * hide the procedural body the moment we know a GLB is coming (v1's correct intent), and
  //   * arm a WATCHDOG so a stuck load is VISIBLE: if the model has not bound, the loading
  //     indicator says STILL LOADING — the watchdog never reveals the procedural body
  //     (load-order lane, 2026-11-19: the old reveal fired on slow PARSES, not failures).
  //   * _bindFighterGltf's failure path records _modelFailed (diagnostic) and the loading
  //     indicator says MODEL UNAVAILABLE — a real 404 is covered without ever showing a tube.
  // The fighter is therefore either their GLB, or — while it loads — invisible with a LOADING
  // indicator. The procedural body appears only when deliberately chosen.
  // window.PROC_FLASH=true restores the old flashing behaviour if this ever needs bisecting.
  var _hideProc=function(){
    if(window.PROC_FLASH===true) return;
    try{ if(f.seg && typeof setProcVisible==='function') setProcVisible(f,false); }catch(e){}
    f._procHiddenAt = (typeof performance!=='undefined'?performance.now():Date.now());
    // ── THE WATCHDOG WAS THE BUG, NOT THE SAFETY NET ─────────────────────────────────────────
    // OWNER: "sometimes [the procedural models] are the only thing that appear."
    // This is why. It revealed the tube after 12 SECONDS OF SLOWNESS — and slowness is exactly
    // what his phone has. Measured: a GLB binds in 1.4s at 49 fps and 10.5s at 1.7 fps, because
    // GLTFLoader spreads its parse across frames. At the frame rate he was getting, the model
    // routinely crossed 12s, the watchdog fired, and the procedural body came up and STAYED up —
    // it never hid again once revealed. A timer cannot tell "slow" from "failed", and it was
    // making the call on the one it cannot see.
    // A REAL FAILURE is what should reveal the body, and removeFighterModel already knows about
    // those — every error path calls it without keepHidden, which now sets _modelFailed and lets
    // setProcVisible through. So this no longer reveals anything. It only reports, so a genuinely
    // stuck load is still visible in the console instead of being silent.
    // ── ...AND REPORT-ONLY WAS ALSO WRONG. OWNER, ON A BUILD WITH THIS CODE:
    //    "the glb models are not showing or rendering".
    // The claim above — "every error path calls removeFighterModel, so a real failure is covered" —
    // is only true of requests that FINISH. A request that HANGS never errors: no onError, no
    // onLoad, no _modelFailed, and because the ban above refuses to show the procedural body while
    // a model is "coming", the fighter is INVISIBLE FOR THE REST OF THE MATCH. On a phone on mobile
    // data a stalled connection is ordinary. I removed the safety net and left nothing behind it.
    //
    // A TIMER CANNOT TELL SLOW FROM FAILED — that part was right, and it is why the old 12s cutoff
    // fired on his phone. But PROGRESS can. GLTFLoader reports bytes as they arrive, so:
    //     bytes still arriving  -> slow. keep waiting, however long it takes.
    //     no bytes for STALL_MS -> hung. flag STALLED for the loading indicator and keep waiting —
    //     never show the body (load-order lane, 2026-11-19).
    // The check re-arms instead of firing once, so a load that stalls at 30s is caught too, and a
    // model that arrives late still supersedes the fallback (binding hides the procedural body).
    var _stall = (window.PROC_STALL_MS!=null ? window.PROC_STALL_MS : 9000);
    var _ceiling = (window.PROC_CEILING_MS!=null ? window.PROC_CEILING_MS : 60000);
    if(f._procWatchdog) clearInterval(f._procWatchdog);
    f._procWatchdog = setInterval(function(){
      try{
        if(f.model){ f._modelFailed = false; f._modelStalled = false; clearInterval(f._procWatchdog); f._procWatchdog=null; return; }
        var now = (typeof performance!=='undefined'?performance.now():Date.now());
        var P = f._modelProgress;
        // ── DOWNLOADED-AND-PARSING IS NOT STALLED ─────────────────────────────────────────────
        // MEASURED, and this is the last way a procedural body was still reaching the screen:
        // 2 frames out of 158, at t+10.75s, with the GLB arriving at t+12.6s and _modelFailed
        // left TRUE on a fighter who HAD his model. The download finished in under a second from
        // LOCAL files — and then onProgress went silent, because there are no progress events for
        // PARSING. GLTFLoader spreads a multi-megabyte parse across frames, which took 12.6s at
        // this frame rate. "No bytes for 9 seconds" is exactly what that looks like from outside.
        // Once loaded >= total the bytes are all here and nothing is hung; only the hard ceiling
        // applies from that point.
        if (P && P.total > 0 && P.loaded >= P.total){
          if (now - (f._procHiddenAt||now) < _ceiling) return;
        }
        var lastByte = (P && P.at) || f._procHiddenAt || now;
        var quiet = now - lastByte, total = now - (f._procHiddenAt||now);
        if(quiet < _stall && total < _ceiling) return;          // still downloading — slow is fine
        // LOAD GATE: a stall is NOT a failure and NEVER reveals the procedural body — the game
        // waits, the loading indicator says STILL LOADING, and a late model still takes over.
        // (The old code showed the tube here; at phone frame rates a slow PARSE looks exactly
        // like a stall, so this fired on healthy loads.) Keep watching — do not clear.
        if(!f._modelStalled){ f._modelStalled = true;
          console.warn('[BANNON] model for ' + ((f.opts&&f.opts.name)||'fighter') + ' STALLED — ' +
                       Math.round(quiet) + 'ms with no bytes (' + Math.round(total) + 'ms total). ' +
                       'Still waiting — the loading indicator shows it.'); }
      }catch(e){}
    }, 3000);
  };
  if(f._altModelUrl){ f._charModelRequested=true; _hideProc(); try{ loadFighterModel(sd, f._altModelUrl, 'Attire'); }catch(e){} return; }   // GLB alternate attire wins over the default model
  if(f._mdickieBase){ var mb=mdickieBaseFor(f._mdickieBase); f._charModelRequested=true; _hideProc(); try{ loadFighterModel(sd, mb, 'MDickie · '+f._mdickieBase); }catch(e){} return; }   // MDickie base attire (falls back to procedural if the base GLB isn't present)
  var ck=charModelKey(f); var cm=charModelFor(ck) || archetypeBodyFor(f, ck);
  if(cm&&cm.url){ f._charModelRequested=true; _hideProc(); try{ loadFighterModel(sd, cm.url, cm.name||ck); }catch(e){} } }); }

// ── EVERY WRESTLER GETS A REAL BODY ───────────────────────────────────────────────────────────
// OWNER: "procedural models are still appearing when not selected."
// CHAR_MODEL_DEFAULTS binds 27 characters. The roster is ~121. Everyone else — ZEPHYR, caught by
// the smoke harness as "has no GLB bound (run-in)", and ~90 more — fell straight through to the
// procedural body, in matches, run-ins, Universe and God Within. That is most of the roster.
// The layer meant to catch exactly this already existed and was DEAD: the MDickie base-attire
// system resolves to assets/models/mdickie_bases/<BASE>.glb, and that directory has never existed
// in this repo, so every archetype fallback 404'd back to procedural. It was written against
// assets that were never going to arrive.
// So point it at bodies we ACTUALLY SHIP. Each of these is a wired, rig-continuity-WHOLE, skinqa-
// PASSING model already bundled in the APK, chosen so the silhouette matches the archetype. This
// is precisely what MDickie itself does — a shared base body per build, reskinned per wrestler —
// and a real rigged body that plays real mocap beats a procedural one every time.
// Specific characters still win: this only ever runs when nothing else resolved.
window.ARCHETYPE_BODY = window.ARCHETYPE_BODY || {
  powerhouse: 'assets/models/BRUTUS_repaired.glb',
  monster:    'assets/models/TITAN_v2.glb',
  brawler:    'assets/models/WRECK_PATTERSON.glb',
  striker:    'assets/models/KOBRA.glb',
  technician: 'assets/models/AARON_RUBEN.glb',
  cruiser:    'assets/models/CIPHER_rigged_repaired.glb',
  luchador:   'assets/models/EL_TORO_DE_ORO_repaired.glb',
  enigma:     'assets/models/HOLLOW_repaired.glb',
  female:     'assets/models/TYNESHIA_repaired.glb',
  suit:       'assets/models/STAN_COMBS_gear_repaired.glb'
};
function archetypeBodyFor(f, ck){
  try{
    if (window.AUTO_CHAR_MODELS === false) return null;
    var A = window.ARCHETYPE_BODY || {};
    // gender first — putting every unmapped woman in a male body is worse than the procedural rig
    var g = (f && (f.gender || (f.opts && f.opts.gender) || '')).toString().toLowerCase();
    if (g === 'f' || g === 'female' || g === 'w') return { url: A.female, name: 'Base · Female' };
    // the MDickie override table already names a base for the characters it knows
    var named = (window.MDICKIE_MAP && ck && window.MDICKIE_MAP[ck]) || '';
    var k = String(named).toLowerCase();
    if (k === 'female_athletic') k = 'female';
    if (A[k]) return { url: A[k], name: 'Base · ' + named };
    var a = ((f && (f.archetype || (f.opts && f.opts.archetype) || f.style || '')) || '').toString().toLowerCase();
    for (var key in A) if (a.indexOf(key) >= 0) return { url: A[key], name: 'Base · ' + key };
    return { url: A.brawler, name: 'Base · default' };
  }catch(e){ return null; }
}
window.archetypeBodyFor = archetypeBodyFor;
function assignCharModel(charKey, url, name){ if(!charKey) return; charKey=charKey.toUpperCase(); try{ if(url){ CHAR_MODEL[charKey]={url:url,name:name||charKey}; } else { delete CHAR_MODEL[charKey]; } localStorage.setItem('bannonCharModels',JSON.stringify(CHAR_MODEL)); }catch(e){} }
// Bind the model currently shown on a side to that side's CHARACTER so it persists as theirs.
function assignCurrentModelToChar(side){ var f=fighterFor(side); if(!f) return; var ck=charModelKey(f);
  if(f.model&&f.modelUrl){ assignCharModel(ck, f.modelUrl, (CHOSEN_MODEL[side]&&CHOSEN_MODEL[side].name)||ck); setModelStatus(side,'★ Bound to '+ck+' — loads for this character everywhere.'); }
  else { assignCharModel(ck,null); setModelStatus(side,'Cleared '+ck+'’s model.'); } }
window.assignCurrentModelToChar=assignCurrentModelToChar; window.CHAR_MODEL=CHAR_MODEL;
function applyModelChoice(side, url, name){
  try{ CHOSEN_MODEL[side]= url?{url:url,name:name||''}:null; localStorage.setItem('bannonChosenModels',JSON.stringify(CHOSEN_MODEL)); }catch(e){}
  if(!url){ var _f0=fighterFor(side); if(_f0) _f0._forceProc=true; removeFighterModel(side); setModelStatus(side,'Procedural (legacy) — chosen.'); return; }
  var _f1=fighterFor(side); if(_f1) _f1._forceProc=false;   // LOAD GATE: a GLB pick is a deliberate GLB choice
  setModelStatus(side,'⏳ Tapped "'+(name||'model')+'" — downloading…');
  loadFighterModel(side, url, name);
}
function _bindFighterGltf(side, url, name, gltf, reqFighter, reqId){
  // LOAD GATE — PARSE CACHE: bank a pristine clone BEFORE bind mutates this scene (bind re-parents
  // meshes, adds auto-rig bones, recenters). Stale binds still bank — a dropped parse is never
  // wasted, which is what makes rapid select taps cheap. Cache binds (__fromCache) skip re-banking.
  try{ if(window.__glbCachePut) window.__glbCachePut(url, gltf); }catch(_e){}
  // PROC_HIDE_ON_BIND — hide the placeholder body only now that the real model exists. applyCharModels
  // used to hide it the instant the async load was KICKED; measured 64 s between that and the model
  // binding, so the fighter was invisible in the ring for a minute.
  try{ if(reqFighter && reqFighter.seg && typeof setProcVisible==='function') setProcVisible(reqFighter,false); }catch(e){}
  const f=fighterFor(side); if(!f) return;
  // STALE-LOAD GUARD (kills the orphan-clone bug): a GLB fetch/parse is async, so rapid character-select
  // taps or a startFight() rebuild can leave an EARLIER load resolving after a newer one already bound.
  // If this result is no longer the latest request for this fighter (or the fighter was replaced), drop
  // it — dispose the parsed scene and never add it. Only enforced when a ticket was threaded in.
  if(reqId!=null && (f!==reqFighter || f._modelReqId!==reqId)){
    try{ disposeObject3D(gltf.scene); }catch(e){} return;
  }
  try{
    const obj=gltf.scene; const bones={};
    obj.traverse(o=>{ if(o.isBone){ var _k=(o.name||'bone').toLowerCase(), _u=_k, _i=2; while(bones[_u]){ _u=_k+'~'+_i; _i++; } bones[_u]=o; o.userData.boneKey=_u; }
      if(o.isMesh){ o.castShadow=true; o.frustumCulled=false;
        // DOUBLE-SIDE imported model materials (fixes the "torn-mesh HOLE" on open-shell attire —
        // MAIME's tattered shirt, torn sleeves, capes, hair cards, open collars: single-sided
        // (FrontSide) exports show a void straight through at every open/torn edge because backfaces
        // aren't rendered. The geometry is all there; the interior faces just weren't drawn. Owner
        // canon meshes are UNTOUCHED — this is a render-state flag only.). window.GLB_DOUBLE_SIDE=false to revert.
        try{ if(window.GLB_DOUBLE_SIDE!==false){ var _m=o.material; if(Array.isArray(_m)) _m.forEach(mm=>{ if(mm) mm.side=THREE.DoubleSide; }); else if(_m) _m.side=THREE.DoubleSide; } }catch(_e){}
      } });
    const mapped=[];
    const key = (url.indexOf('embedded:')===0)?url.slice(9):null;
    const useMap = (key && BONE_MAP_OVERRIDES[key]) ? BONE_MAP_OVERRIDES[key] : BONE_MAP;
    // PASS 1 — exact normalised names. Unambiguous, so it can safely reach the bones the substring
    // pass never dared to (hands, feet, clavicles, head) without a finger bone or a "forehead" hijack.
    // Skipped for a model with a hand-authored BONE_MAP_OVERRIDES entry: that override is the answer.
    const _taken = new Set();
    if(useMap === BONE_MAP){
      const _nrm = window.__buildBoneNorm(bones);
      for(const [cands, fromJ, toJ] of BONE_MAP_EXACT){
        let b=null;
        for(const cn of cands){ const hit=_nrm[window.__normBoneKey(cn)]; if(hit && !_taken.has(hit)){ b=hit; break; } }
        if(b){ _taken.add(b); mapped.push({bone:b, fromJ, toJ}); }
      }
    }
    // PASS 2 — the original substring table, filling anything pass 1 did not claim. Unchanged
    // behaviour for every non-Mixamo skeleton (MDickie J_*, Bip01, Tripo autorigs).
    for(const [tok,fromJ,toJ] of useMap){ let b=null; for(const nm in bones){ if(nm.startsWith('h_')) continue; if(nm.includes(tok) && !_taken.has(bones[nm])){ b=bones[nm]; break; } } if(b){ _taken.add(b); mapped.push({bone:b, fromJ, toJ}); } }
    // robust size: union each mesh's geometry box (works for skinned meshes; setFromObject returns
    // a degenerate box for skinned meshes -> runaway scale -> the "giant" bug)
    obj.updateMatrixWorld(true);
    // measure TRUE size from skeleton bone world positions. skinned-mesh geometry boxes are
    // un-posed and wildly wrong (that was the "giant" bug). fall back to mesh box, then 1.8.
    const box=new THREE.Box3(); const _wp=new THREE.Vector3(); let _meas=false;
    obj.traverse(o=>{ if(o.isBone){ o.getWorldPosition(_wp); box.expandByPoint(_wp); _meas=true; } });
    let hgt;
    // THE BODY THE PLAYER SEES IS THE THING THAT MUST MEASURE ~1.78m, and normally the bone span is a
    // good proxy for it. It is NOT a good proxy when a file's SKELETON and its MESH are at different
    // scales, which is what a weight-transfer re-rig can produce: transfer_weights copies a proven
    // 1.88m skeleton onto a target mesh, and if the mesh was authored at a different scale the GLB
    // ships internally inconsistent. Skinning still looks right (the inverse bind matrices absorb it)
    // and skinqa still passes, so nothing upstream catches it — but the bone-based fit then scales
    // the RIG to 1.78 and leaves the visible body wherever it was.
    // MEASURED on TARZANIAN_DEVIL_skinned.glb: bind mesh 0.98m tall, skeleton spanning ~1.90m, so the
    // fit computed 0.9379 and he bound into the ring 0.92m tall — half a wrestler, next to a 1.78m
    // opponent. Cross-check the two and, when they disagree badly, believe the MESH.
    let _meshH = 0;
    try{
      const _mb=new THREE.Box3(), _tb=new THREE.Box3();
      obj.traverse(o=>{ if(o.isMesh && o.geometry){ if(!o.geometry.boundingBox) o.geometry.computeBoundingBox();
        if(o.geometry.boundingBox){ _tb.copy(o.geometry.boundingBox).applyMatrix4(o.matrixWorld); _mb.union(_tb); } } });
      if (isFinite(_mb.max.y-_mb.min.y)) _meshH=_mb.max.y-_mb.min.y;
    }catch(_e){}
    if (_meas && isFinite(box.max.y-box.min.y) && (box.max.y-box.min.y)>0.001){
      hgt=(box.max.y-box.min.y)*1.18;                      // bones span ankle->neck; pad for feet+skull
      // A bind-pose mesh box is the BODY (this is before any posing), so when it disagrees with the
      // rig by more than a third, the rig is the thing that is lying about the body's size.
      if (_meshH > 0.02 && (hgt/_meshH > 1.35 || _meshH/hgt > 1.35)){
        try{ console.warn('[model] rig/mesh scale mismatch in '+url+' — bones say '+hgt.toFixed(3)
          +'m, mesh says '+_meshH.toFixed(3)+'m; sizing to the MESH so the visible body is right'); }catch(_e){}
        hgt=_meshH;
      }
    } else {
      const mb=new THREE.Box3(), tmp=new THREE.Box3();
      obj.traverse(o=>{ if(o.isMesh && o.geometry){ if(!o.geometry.boundingBox) o.geometry.computeBoundingBox(); if(o.geometry.boundingBox){ tmp.copy(o.geometry.boundingBox).applyMatrix4(o.matrixWorld); mb.union(tmp); } } });
      box.copy(mb); hgt=box.max.y-box.min.y;
    }
    if(!isFinite(hgt) || hgt<=0.02) hgt=1.8;
    let s=((window.__targetHeightFor?window.__targetHeightFor(side):0)||1.78)/hgt; s=Math.max(0.005, Math.min(200, s));   // wide clamp; manual control refines
    // wrap in a container so we can fit-scale WITHOUT clobbering the model's own root transform
    const container=new THREE.Group(); container.add(obj);
    container.userData.fitScale=s;
    container.userData.minY=(isFinite(box.min.y)?box.min.y:0);
    const sc=s*(MODEL_CFG.userScale||1);
    container.scale.setScalar(sc);
    container.userData.yBase = -container.userData.minY*sc;
    // ===== RIGID AUTO-RIG for unrigged models (Goro-style chunks AND Tripo named-part GLBs) =====
    // Build a humanoid skeleton at the rig's rest layout (scaled to this mesh), attach each chunk to
    // its bone, and register the segments so the EXISTING retarget drives it. Gated to models that
    // ship NO skeleton, and fully guarded: any failure leaves the model exactly as-is.
    //   • Tripo exports ship named mesh nodes (pelvis/chest/head/shL/…) but ZERO Bones, so the old
    //     isBone-only bind dropped them in as a frozen "statue". We now detect those names and attach
    //     each part to its LIKE-NAMED joint (accurate pivots), auto-firing — no GORO_RIG flag needed.
    //   • Unnamed chunk meshes (true Goro case) still fall back to nearest-centroid; window.GORO_RIG
    //     forces that centroid path even when no named parts are present.
    try{
      var _JKEYS={pelvis:1,chest:1,head:1,shL:1,shR:1,elL:1,elR:1,haL:1,haR:1,hipL:1,hipR:1,knL:1,knR:1,ftL:1,ftR:1};
      var _partByName={}, _namedN=0;
      if(Object.keys(bones).length===0){
        obj.traverse(function(o){ if(o.isMesh && o.name){ var _n=o.name, _tail=_n.replace(/^.*[_.:]/,''); for(var _jk in _JKEYS){ if(_partByName[_jk]) continue; if(_n===_jk || _n.toLowerCase()===_jk.toLowerCase() || _tail===_jk || _tail.toLowerCase()===_jk.toLowerCase()){ _partByName[_jk]=o; _namedN++; break; } } } });
      }
      if(Object.keys(bones).length===0 && ((typeof window!=='undefined' && window.GORO_RIG===true) || _namedN>=6)){
        var _meshes0=[]; obj.traverse(function(o){ if(o.isMesh)_meshes0.push(o); });
        if(_meshes0.length){
          var _H=(isFinite(box.max.y-box.min.y)&&(box.max.y-box.min.y)>1e-4)?(box.max.y-box.min.y):1.6;
          var _cx=(box.min.x+box.max.x)/2, _cz=(box.min.z+box.max.z)/2, _by=(isFinite(box.min.y)?box.min.y:0), _scl=_H/1.60;
          var _Pw={}; for(var _j in REST){ var r=REST[_j]; _Pw[_j]=new THREE.Vector3(_cx+r[0]*_scl, _by+(r[1]-0.06)*_scl, _cz+r[2]*_scl); }
          var _BN={};
          var _links=[['pelvis',null],['chest','pelvis'],['head','chest'],['shL','chest'],['elL','shL'],['haL','elL'],['shR','chest'],['elR','shR'],['haR','elR'],['hipL','pelvis'],['knL','hipL'],['ftL','knL'],['hipR','pelvis'],['knR','hipR'],['ftR','knR']];
          _links.forEach(function(L){ var b=new THREE.Bone(); b.name='rig_'+L[0]; b.userData.boneKey='rig_'+L[0]; _BN[L[0]]=b; bones['rig_'+L[0]]=b; });
          _links.forEach(function(L){ var b=_BN[L[0]], pw=_Pw[L[0]]; if(L[1]){ var ppw=_Pw[L[1]]; b.position.set(pw.x-ppw.x, pw.y-ppw.y, pw.z-ppw.z); _BN[L[1]].add(b); } else { b.position.copy(pw); obj.add(b); } });
          [['pelvis','chest'],['chest','head'],['shL','elL'],['elL','haL'],['shR','elR'],['elR','haR'],['hipL','knL'],['knL','ftL'],['hipR','knR'],['knR','ftR']].forEach(function(seg){ if(_BN[seg[0]]) mapped.push({bone:_BN[seg[0]], fromJ:seg[0], toJ:seg[1]}); });
          container.updateMatrixWorld(true); obj.updateMatrixWorld(true);
          var _bw={}, _tv=new THREE.Vector3(); for(var _bj in _BN){ _BN[_bj].getWorldPosition(_tv); _bw[_bj]=_tv.clone(); }
          _meshes0.forEach(function(mesh){ try{
            // NAME MATCH first (Tripo named parts -> correct joint), else nearest-centroid (Goro).
            var _named=null; for(var _jk2 in _partByName){ if(_partByName[_jk2]===mesh){ _named=_BN[_jk2]; break; } }
            if(_named){ _named.attach(mesh); return; }
            if(!mesh.geometry.boundingBox)mesh.geometry.computeBoundingBox(); var _c=mesh.geometry.boundingBox.getCenter(new THREE.Vector3()); mesh.localToWorld(_c); var _best=null,_bd=Infinity; for(var _bj2 in _bw){ var _d=_c.distanceToSquared(_bw[_bj2]); if(_d<_bd){_bd=_d;_best=_BN[_bj2];} } if(_best)_best.attach(mesh);
          }catch(e){} });
          container.userData.autoRig=true; container.userData.namedRig=(_namedN>=6);
        }
      }
    }catch(e){}
    // ORIENTATION NORMALIZE: recenter the model's mass on X/Z so it sits on the pelvis point the engine
    // places it at each frame. Off-center Tripo exports otherwise orbit their own centroid (the "facing
    // wrong / drifting" look). Y is floored by yBase below; centered models shift ~0 (safe no-op).
    try{ if(isFinite(box.min.x)&&isFinite(box.max.x)){ var _ncx=(box.min.x+box.max.x)/2, _ncz=(box.min.z+box.max.z)/2; if(Math.abs(_ncx)>0.02||Math.abs(_ncz)>0.02){ obj.position.x-=_ncx; obj.position.z-=_ncz; obj.updateMatrixWorld(true); } } }catch(e){}
    container.userData.mapped = mapped; container.userData.url=url;
    try{ mapped.forEach(function(mp){ var _cs=mp.bone.children, _ch=null; for(var _i=0;_i<_cs.length;_i++){ if(_cs[_i].isBone){_ch=_cs[_i];break;} } if(!_ch&&_cs.length)_ch=_cs[0]; if(_ch){ var _lf=_ch.position.clone(); if(_lf.lengthSq()>1e-9) mp.localFwd=_lf.normalize(); } mp.isLimb=(mp.toJ!=='chest'&&mp.toJ!=='head'); }); }catch(e){}
    try{ container.userData.boneByName=bones; container.userData.mappedSet=new Set(mapped.map(x=>x.bone));
      // NORMALISED BONE INDEX. `bones` above is keyed by the LOWERCASED node name, and three.js has
      // already stripped the ':' out of a glTF node name — so a bone authored as "mixamorig:LeftArm"
      // is filed here as "mixamorigleftarm". Our baked captures write their tracks under the ORIGINAL
      // Mixamo spelling. Looking a clip's name up in `bones` verbatim therefore missed EVERY TIME.
      // MEASURED over a live match before this index existed: 79,493 clip-bone references, 0 resolved.
      // With the normalise-both-sides lookup below, 19,269 resolve — the remainder are finger bones
      // ("mixamorigLeftHandThumb1"...) which our 28-joint rigs genuinely do not have, so that is full
      // coverage of the skeleton we actually ship. This is THE reason mocap looked like a marionette:
      // the 17-point stick figure was reaching the body and the real bone rotations never were.
      container.userData.boneNorm = window.__buildBoneNorm(bones);
      for(var _bk in bones){ bones[_bk].userData.restQuat=bones[_bk].quaternion.clone(); bones[_bk].userData.restScale=bones[_bk].scale.clone(); }
      container.userData.boneOverrides=(typeof DIRECTOR!=='undefined' && DIRECTOR.boneStore && DIRECTOR.boneStore[url]) ? DIRECTOR.boneStore[url] : {};
      var _mMap={}, _mNames=[]; obj.traverse(function(o){ if(o.isMesh && o.morphTargetDictionary && o.morphTargetInfluences){ for(var _nm in o.morphTargetDictionary){ var _ix=o.morphTargetDictionary[_nm]; if(!_mMap[_nm]){_mMap[_nm]=[];_mNames.push(_nm);} _mMap[_nm].push({mesh:o,idx:_ix}); } } });
      container.userData.morphMap=_mMap; container.userData.morphNames=_mNames;
      container.userData.morphStore=(typeof DIRECTOR!=='undefined' && DIRECTOR.morphStore && DIRECTOR.morphStore[url]) ? DIRECTOR.morphStore[url] : {};
      if(typeof DIRECTOR!=='undefined' && DIRECTOR.partStore && DIRECTOR.partStore[url]){ var _hid=DIRECTOR.partStore[url]; container.traverse(function(o){ if(o.isMesh && _hid[o.name]) o.visible=false; }); }
    }catch(e){}
    // belt-and-suspenders: if this fighter somehow still holds a previous model, remove+dispose it
    // before adopting the new one so it can't linger in the scene as an orphan.
    if(f.model && f.model!==container){ try{ scene.remove(f.model); }catch(e){} try{ disposeObject3D(f.model); }catch(e){} }
    f.model=container; f.modelUrl=url; scene.add(container); setProcVisible(f,false);
    // the model is here — stand the fallback watchdog down so it can never un-hide the tube body
    // underneath a bound GLB (that was one of the "switches back to procedural" moments).
    try{ if(f._procWatchdog){ clearInterval(f._procWatchdog); f._procWatchdog=null; } }catch(e){}
    // release the network back to clip warming (BANNON_LOADORDER)
    try{ if(window.__loRelease) window.__loRelease(); }catch(e){}
    try{ f._modelInFlight = null; f._modelInFlightAt = 0; }catch(e){}   // in-flight dedupe: this one landed
    try{ if(window.applyShapeMorphs) window.applyShapeMorphs(f); }catch(_){}   // sculpt the fresh mesh to the fighter's current CAW/DNA shape
    _rigSense(side, name, bones, mapped, container, s);
  }catch(e){ setModelStatus(side,'⚠ Bind error. No model bound.'); removeFighterModel(side); }
}
function _rigSense(side, name, bones, mapped, container, s){
  try{
    var bc=Object.keys(bones).length, meshN=0, faceBones=0;
    container.traverse(function(o){ if(o.isMesh)meshN++; if(o.isBone){ var n=(o.name||'').toLowerCase(); if(n.indexOf('jaw')>=0||n.indexOf('face')>=0||n.indexOf('eye')>=0||n.indexOf('cheek')>=0||n.indexOf('lip')>=0||n.indexOf('brow')>=0||n.indexOf('tongue')>=0)faceBones++; } });
    var lr={armL:0,armR:0,legL:0,legR:0,spine:0};
    mapped.forEach(function(m){ var t=m.toJ; if(t==='elL'||t==='haL')lr.armL=1; if(t==='elR'||t==='haR')lr.armR=1; if(t==='knL'||t==='ftL')lr.legL=1; if(t==='knR'||t==='ftR')lr.legR=1; if(t==='chest'||t==='head')lr.spine=1; });
    var morphN=(container.userData.morphNames||[]).length, verdict;
    if(bc===0){ verdict='\u26a0 STATIC ('+meshN+' parts, no skeleton) \u2014 needs auto-rig'; }
    else if(mapped.length===0){ verdict='\u25b3 '+bc+' bones, none matched our rig \u2014 naming mismatch'; }
    else { var limbs=(lr.armL?1:0)+(lr.armR?1:0)+(lr.legL?1:0)+(lr.legR?1:0); verdict='\u2713 '+bc+' bones \u00b7 '+limbs+'/4 limbs '+(lr.spine?'+ spine':'(no spine)')+' driven'+(bc>150?' (dense)':''); }
    var face = (bc===0)?'':(faceBones>0?(' \u00b7 '+faceBones+' face bones'+(morphN?'':' (no morphs)')):(morphN?(' \u00b7 '+morphN+' morphs'):''));
    setModelStatus(side, verdict+' \u00b7 \u00d7'+s.toFixed(2)+face);
  }catch(e){ setModelStatus(side,'\u2713 Loaded "'+(name||'model')+'" \u2014 '+Object.keys(bones).length+' bones'); }
}
function loadFighterModel(side, url, name){
  const f=fighterFor(side); if(!f){ setModelStatus(side,'Start a fight first.'); return; }
  if(typeof THREE==='undefined' || !THREE.GLTFLoader){ setModelStatus(side,'⚠ 3D loader unavailable here.'); return; }
  url=(url||'').trim(); if(!url){ setModelStatus(side,'Paste a .glb URL first.'); return; }
  // ── DO NOT RE-REQUEST A MODEL THAT IS ALREADY ON ITS WAY ────────────────────────────────────
  // MEASURED by logging every request/remove for p1 through a real boot: the SAME url is requested
  // TWICE AT THE IDENTICAL MILLISECOND (t=38807 x2, then t=44892 x2), and the whole cycle repeats
  // because applyCharModels runs again a few seconds later. Each request bumps _modelReqId, and the
  // stale-load guard in _bindFighterGltf then THROWS AWAY the finished parse of the earlier one —
  // so the duplicate does not just waste a download of a multi-megabyte GLB, it cancels the request
  // that was about to succeed. First successful bind was at 62.9 SECONDS, which is why the 12s
  // watchdog fires and you see the built-in body standing in for half a minute.
  // If the same url is already in flight for this side, let it finish.
  if (f._modelInFlight === url && f._modelInFlightAt && (Date.now() - f._modelInFlightAt) < 45000){
    setModelStatus(side, '⏳ already loading "' + (name||'model') + '"…');
    return;
  }
  f._modelInFlight = url; f._modelInFlightAt = Date.now();
  // keepHidden: we are about to bind a replacement, so the procedural body must not be flashed back
  // on in the gap. Every failure path below calls removeFighterModel(side) with NO flag, which
  // records _modelFailed but no longer reveals the body (load-order lane) — the loading indicator
  // covers the failure instead.
  removeFighterModel(side, true);
  try{ if(f.seg && window.PROC_FLASH!==true) setProcVisible(f,false); }catch(e){}
  // stamp this request so a later load supersedes any still-in-flight one for this fighter (orphan-clone fix)
  const reqId = (f._modelReqId = (f._modelReqId||0) + 1);
  // LOAD GATE — PARSE CACHE: a URL parsed once is never parsed again. The preview -> match rebuild
  // used to re-parse every GLB (~12s at phone frame rates); a cached URL binds a fresh
  // SkeletonUtils.clone in milliseconds. The clone goes through the normal bind (same stale-load
  // guard, same sculpt), so a cache bind is indistinguishable from a fresh one — just fast.
  try{
    if(window.__glbCacheClone){
      var _cached = window.__glbCacheClone(url);
      if(_cached){ setModelStatus(side,'✓ "'+(name||'model')+'" (cached)'); setTimeout(function(){ _bindFighterGltf(side,url,name,{scene:_cached,__fromCache:true},f,reqId); },0); return; }
    }
  }catch(_e){}
  let loader; try{ loader=new THREE.GLTFLoader(); }catch(e){ setModelStatus(side,'⚠ Loader init failed.'); return; }
  // PERSISTENT device-imported model (IndexedDB blob) — no network
  if(url.indexOf('idb:')===0){ const nm=url.slice(4);
    if(typeof BLIB==='undefined'){ setModelStatus(side,'⚠ Library unavailable here.'); return; }
    BLIB.get(nm).then(buf=>{ if(!buf){ setModelStatus(side,'⚠ "'+nm+'" is not in the saved library (storage cleared?). Re-import it.'); return; }
      try{ loader.parse(buf,'',(gltf)=>_bindFighterGltf(side,url,nm,gltf,f,reqId),(err)=>{ setModelStatus(side,'⚠ Parse error on "'+nm+'".'); removeFighterModel(side); }); }
      catch(e){ setModelStatus(side,'⚠ Decode error on "'+nm+'".'); removeFighterModel(side); } })
    .catch(e=>{ setModelStatus(side,'⚠ Could not read the saved library.'); }); return; }
  // EMBEDDED model (baked into the file as base64) — parsed with no network, can't be blocked
  if(url.indexOf('embedded:')===0){
    const key=url.slice(9);
    const b64=(typeof FIGHTER_GLB_B64!=='undefined') && FIGHTER_GLB_B64[key];
    if(!b64){ setModelStatus(side,'⚠ Embedded model "'+key+'" not found.'); return; }
    try{ const buf=b64ToArrayBuffer(b64); loader.parse(buf, '', (gltf)=>_bindFighterGltf(side,url,name,gltf,f,reqId), (err)=>{ setModelStatus(side,'⚠ Parse error on "'+(name||key)+'".'); removeFighterModel(side); }); }
    catch(e){ setModelStatus(side,'⚠ Decode error on "'+(name||key)+'".'); removeFighterModel(side); }
    return;
  }
  loader.load(url, (gltf)=>_bindFighterGltf(side,url,name,gltf,f,reqId),
    // onProgress was `undefined` here. That threw away the ONLY signal that distinguishes a slow
    // download from a hung one, which is exactly what the procedural-body watchdog needs to decide
    // whether waiting longer is reasonable. Every byte now stamps a timestamp.
    (ev)=>{ try{ f._modelProgress = { loaded:(ev&&ev.loaded)||0, total:(ev&&ev.total)||0,
              at:(typeof performance!=='undefined'?performance.now():Date.now()) }; }catch(e){} },
    (err)=>{
      // CDN FALLBACK: a downloaded single-file HTML has no assets/ folder next to it — retry
      // relative asset URLs against the repo CDN so canon models load anywhere with internet.
      var _cdn = window.MODEL_CDN_BASE || 'https://raw.githubusercontent.com/mhvnsnt/Bannon/main/';
      if(!/^(https?:|idb:|embedded:|blob:|data:)/.test(url) && !url.startsWith(_cdn)){
        setModelStatus(side,'… local copy missing — streaming "'+(name||'model')+'" from the repo');
        loader.load(_cdn+url, (gltf)=>_bindFighterGltf(side,url,name,gltf,f,reqId), undefined,
          (e2)=>{ setModelStatus(side,'⚠ "'+(name||'model')+'" unavailable (no local file, CDN unreachable). No model bound.'); removeFighterModel(side); });
        return;
      }
      setModelStatus(side,'⚠ "'+(name||'model')+'" failed to load. No model bound.'); removeFighterModel(side); });
}
const _mUp=new THREE.Vector3(0,1,0), _mDir=new THREE.Vector3(), _mQ=new THREE.Quaternion(), _mPQ=new THREE.Quaternion();
const _invP=new THREE.Quaternion(), _dl=new THREE.Vector3(), _rfl=new THREE.Vector3(), _qd=new THREE.Quaternion(), _qw=new THREE.Quaternion(), _idQ=new THREE.Quaternion();
const _qw2=new THREE.Quaternion();   // scratch for the clip-vs-procedural blend (see the clip authority block)
const _DEG=Math.PI/180, LIM_LIMB=170*_DEG, LIM_SPINE=88*_DEG;
// clamp a target local quaternion to within maxRad of the bone's rest pose (kills 360-degree spin/flip artifacts; real poses never exceed this)
function _clampQ(t, r, maxRad){ let d=t.x*r.x+t.y*r.y+t.z*r.z+t.w*r.w; if(d<0)d=-d; if(d>1)d=1; const ang=2*Math.acos(d); if(ang>maxRad && ang>1e-3) t.slerp(r, 1-maxRad/ang); }
// ROLL-STABLE LIMB AIM (fixes the "spiral-collapse leg" bug): setFromUnitVectors gives an
// UNDEFINED roll about the aim axis, so a limb whose target is near-vertical can flip the wrong
// way (mirror-symmetric legs producing asymmetric collapse — verified: left thigh drove away from
// its target). Instead build FULL orthonormal frames for rest-fwd and target-dir sharing ONE up
// reference (the world axis least parallel to the aim), so the roll is deterministic. Output is the
// bone's LOCAL quaternion that points localFwd at targetLocalDir. Toggle window.STABLE_LIMB_AIM.
const _rbR=new THREE.Vector3(),_rbU=new THREE.Vector3(),_rbF=new THREE.Vector3(),
      _tbR=new THREE.Vector3(),_tbU=new THREE.Vector3(),_tbF=new THREE.Vector3(),
      _upH=new THREE.Vector3(),_rbM=new THREE.Matrix4(),_tbM=new THREE.Matrix4(),
      _rq0=new THREE.Quaternion(),_tq0=new THREE.Quaternion();
function _aimLocal(localFwd, targetLocalDir, outQ){
  _tbF.copy(targetLocalDir); if(_tbF.lengthSq()<1e-9){ outQ.identity(); return outQ; } _tbF.normalize();
  _rbF.copy(localFwd).normalize();
  const ax=Math.abs(_tbF.x),ay=Math.abs(_tbF.y),az=Math.abs(_tbF.z);            // up = axis least parallel to the aim
  if(ay<=ax&&ay<=az) _upH.set(0,1,0); else if(az<=ax&&az<=ay) _upH.set(0,0,1); else _upH.set(1,0,0);
  _tbR.crossVectors(_upH,_tbF); if(_tbR.lengthSq()<1e-6){ _upH.set(1,0,0); _tbR.crossVectors(_upH,_tbF); } _tbR.normalize(); _tbU.crossVectors(_tbF,_tbR);
  _rbR.crossVectors(_upH,_rbF); if(_rbR.lengthSq()<1e-6){ _upH.set(1,0,0); _rbR.crossVectors(_upH,_rbF); } _rbR.normalize(); _rbU.crossVectors(_rbF,_rbR);
  _tbM.makeBasis(_tbR,_tbU,_tbF); _rbM.makeBasis(_rbR,_rbU,_rbF);
  _tq0.setFromRotationMatrix(_tbM); _rq0.setFromRotationMatrix(_rbM);
  outQ.copy(_tq0).multiply(_rq0.invert());
  return outQ;
}
function updateFighterModel(f){
  const m=f.model; if(!m) return;
  const root = f.ragdoll ? f.V.pelvis.pos : f.worldJoint('pelvis');
  if(m.userData.fitScale){ const sc=m.userData.fitScale*(MODEL_CFG.userScale||1); m.scale.setScalar(sc); m.userData.yBase=-(m.userData.minY||0)*sc; }
  var _modelY = (m.userData.yBase||0)+TUNE.modelYOffset;
  // CLIP AUTHORITY (retarget fix): a driving clip owns the body's HEIGHT too. The pelvis
  // follow used to run only in fall states, so a clip-driven launch (Gore: pelvis 0.37)
  // left the mesh pinned at standing height while the rig dropped underneath it. The
  // follow term is ~0 while standing, so this only moves the model when the clip
  // actually drops (or raises) the pelvis. Same 120ms window as the pose stand-down.
  var _clipDriving = !!(f._clipDriveAt && (performance.now() - f._clipDriveAt) < 120);
  if(_clipDriving || f.ragdoll || f.state==='grabbed' || f.state==='down' || f.state==='getup' || f.state==='falling'){ _modelY += (root.y - (RING.floorY + 0.9)); }   // follow the rig: carry height, down to the mat, and RISE off the mat through getup
  m.position.set(root.x, _modelY, root.z);
  // GLB yaw offset: our canon rig batch authors its neutral FRONT on -X, so mapping f.facing onto the
  // model needs +π (a +π/2 offset left P1 staring at the hard cam and P2 showing its back). Per-model
  // override via userData.yawOffset for any future batch authored on a different forward axis.
  m.rotation.y = f.facing + (m.userData && m.userData.yawOffset!=null ? m.userData.yawOffset : 0);
  if(typeof DIRECTOR!=='undefined' && typeof fighters!=='undefined'){ var _dt=DIRECTOR.tf[(f===fighters[0])?'p1':'p2']; if(_dt){ m.rotation.y+=(_dt.yaw||0)*Math.PI/180; m.rotation.x=(_dt.pitch||0)*Math.PI/180; m.rotation.z=(_dt.roll||0)*Math.PI/180; m.position.y+=(_dt.y||0); if((_dt.scale||1)!==1) m.scale.multiplyScalar(_dt.scale); } }
  // NATIVE POSE (window.GLB_NATIVE_POSE, default ON for skinned GLBs): PROVEN — the raw models render
  // perfect; it's this per-bone physics retarget that mangles them (reversed arms/twist). So for a
  // SKINNED GLB in a calm state, DON'T drive the bones — leave the model in its own correct pose and
  // just follow the fighter's position/facing (set above). Physics-drive still runs for action states
  // (attack/grab/hurt/ragdoll) and for chunk-rigged/procedural models. This makes standing/moving LOOK
  // CORRECT now; a proper idle/locomotion clip layers on next.
  const _skinnedGLB = m.userData.mapped && !m.userData.autoRig;
  // MOVING IS NOT CALM (window.GLB_LOCOMOTION, default on). A fighter with locomotion intent or real
  // ground speed gets the retarget, so the walk cycle the engine is already computing actually
  // reaches the skeleton instead of being thrown away.
  var _spd = 0;
  try{ _spd = Math.hypot(f.vx||0, f.vz||0); }catch(_e){}
  var _locomoting = (window.GLB_LOCOMOTION!==false) &&
                    (Math.abs(f.wantMove||0) > 0.05 || _spd > 0.12 || f.running || f.state==='running');
  const _calm = !_clipDriving && !_locomoting && !(f.ragdoll || f.state==='attack' || f.state==='grab' || f.state==='grabbed' ||
                  f.state==='deliver' || f.state==='hurt' || f.state==='stumble' || f.state==='down' ||
                  f.state==='getup' || f.state==='dive' || f.state==='falling');
  // (_clipDriving: a clip-driven fighter is NOT calm — the native-pose hold used to swallow
  // every clip pose in a calm state, so the Gore's launch played on the rig while the mesh
  // stood in its bind pose. _clipDriving is the same 120ms clip-drive flag as the pelvis
  // follow above; the retarget below is the path live attack clips already use.)
  const _nativePose = (window.GLB_NATIVE_POSE!==false && _skinnedGLB && _calm);  // hold the model's own perfect pose (no retarget mangling) while standing/idling/walking
  if(_nativePose){
    // GROUNDING: the model holds its bind pose, so its feet don't follow the physics foot joints.
    // Snap the container up/down so the model's foot bones sit at the physics foot height (the stance
    // the ring is calibrated to) — fixes the model sinking ~9cm into the mat.
    try{
      m.updateMatrixWorld(true);
      const BN=m.userData.boneByName; let mfy=1e9;
      if(BN){ ['leftfoot','rightfoot','lefttoe','righttoe'].forEach(function(k){ for(var nm in BN){ if(nm.indexOf(k)>=0){ var v=new THREE.Vector3(); BN[nm].getWorldPosition(v); if(v.y<mfy)mfy=v.y; break; } } }); }
      // put the lowest foot bone at floorY + sole thickness (ankle-to-sole ~0.10) so the BOOT sits ON the
      // mat (not sinking, not floating). Tunable via window.GLB_SOLE.
      if(isFinite(mfy)&&mfy<1e8){ var floorY=(typeof RING!=='undefined'&&RING.floorY!=null)?RING.floorY:0; var sole=(window.GLB_SOLE!=null?window.GLB_SOLE:0.10); m.position.y += (floorY + sole - mfy); }
    }catch(e){}
  }
  if(!_nativePose && modelCfg.animate && m.userData.mapped && !(typeof FREEPOSE!=='undefined'&&FREEPOSE)){
    try{
      for(const mp of m.userData.mapped){
        // CLIP AUTHORITY, GENERALISED FROM THE GUARD THIS FILE ALREADY HAD.
        //
        // The `__driven` check below existed for ARMS ONLY. Everywhere else the retarget wrote the
        // bone and the clip block overwrote it a few lines later in the SAME FRAME — two authorities
        // on one transform, which is exactly the ownership conflict the pose ledger measures.
        // MEASURED once locomotion started playing a clip: walk clip authority 3% -> 83%, and
        // CONTESTED BONE-FRAMES 559 -> 2136. The clip won the bone and the fight got worse.
        //
        // Skipping the retarget on a clip-owned bone is provably a VISUAL NO-OP: the clip block
        // assigns `_b.quaternion.copy(rest * clip)` outright at full weight, so the retarget's write
        // was being discarded in the same frame regardless. Removing it changes nothing on screen,
        // removes the second writer, and saves the work.
        //
        // `__driven` is stamped at the END of the previous frame, so a clip's first frame still gets
        // one retarget write (a one-frame transition, not a fight), and the clip block CLEARS the
        // stamp every frame — so the moment a clip stops owning a bone the retarget resumes with no
        // extra bookkeeping. window.CLIP_AUTHORITY = false restores the old both-writers behaviour.
        if (window.CLIP_AUTHORITY !== false && mp.bone && m.userData.__driven &&
            m.userData.__driven[mp.bone.uuid] > 0.5) continue;
        // ARM-HOLD, REWRITTEN AS A FALLBACK RATHER THAN A GATE.
        //
        // It used to `continue` — skip the aim entirely and slerp the arm to its bind rest — for
        // elL/haL/elR/haR on any frame the fighter was not attacking. MEASURED in a live match:
        // that branch was taken on 361 of 361 idle frames and 335 of 335 WALK frames. 100%. The
        // engine computes a real contralateral arm swing in poseGuard and it was thrown away one
        // line before it reached the skeleton — which is exactly why the walk had no arm sway and
        // the body read as a puppet sliding around.
        //
        // The instability it was written for was the OLD setFromUnitVectors aim, whose roll is
        // ambiguous for a near-horizontal guard arm (that is the arm-reversal). STABLE_LIMB_AIM /
        // _aimLocal was added afterwards and fixes precisely that, so the blanket hold has been a
        // stale band-aid for a bug that no longer exists. Now:
        //   - a bone the CLIP drives this frame is left alone; the clip block below is its authority
        //   - otherwise the arm gets the real roll-stable aim, then a SANITY LEASH back toward rest
        //     (a partial blend, not a replacement) so it sways without ever being able to invert
        //   - the leash relaxes to nothing during an attack/grab so strikes commit fully
        // window.GLB_ARM_HOLD=false disables the leash entirely; ='hard' restores the old freeze.
        var _isArm=(mp.toJ==='elL'||mp.toJ==='haL'||mp.toJ==='elR'||mp.toJ==='haR');
        var _attacking=(f.state==='attack'||f.state==='grab'||f.state==='grabbed'||f.state==='deliver');
        var _armLeash=0;
        if(_isArm && mp.bone.userData.restQuat && window.GLB_ARM_HOLD!==false){
          if(window.GLB_ARM_HOLD==='hard' && !_attacking){ mp.bone.quaternion.slerp(mp.bone.userData.restQuat, 0.35); continue; }
          // __driven is stamped by the clip block at the END of the previous frame. A clip runs over
          // many frames, so last frame's ownership is this frame's ownership — and reading it costs one
          // property lookup instead of re-normalising every track name four times per fighter per frame.
          if(m.userData.__driven && m.userData.__driven[mp.bone.uuid] > 0.5) continue;
          _armLeash = _attacking ? 0 : (window.GLB_ARM_LEASH!=null ? window.GLB_ARM_LEASH : 0.25);
        }
        const a=f.worldJoint(mp.fromJ), b=f.worldJoint(mp.toJ);
        _mDir.set(b.x-a.x, b.y-a.y, b.z-a.z); if(_mDir.lengthSq()<1e-6) continue; _mDir.normalize();
        const par=mp.bone.parent; if(par) par.updateMatrixWorld(true);
        if(mp.localFwd){
          // BONE-AXIS AWARE for EVERY bone (limbs AND spine/chest/neck/head): point the bone's
          // actual rest axis at its segment, IN PARENT SPACE, so it follows the fighter's facing.
          // Kills the old world-locked spine/neck 'owl twist' (both fighters wrenched to one world heading).
          if(par){ par.getWorldQuaternion(_mPQ); _invP.copy(_mPQ).invert(); _dl.copy(_mDir).applyQuaternion(_invP); } else { _dl.copy(_mDir); }
          const _rlq=mp.bone.userData.restQuat||_idQ;
          if(mp.isLimb && window.STABLE_LIMB_AIM!==false){
            // roll-stable aim: deterministic frame-to-frame roll -> no spiral-collapse. _dl is in
            // parent space; localFwd is bone-local (== parent-space at rest for identity restQuat).
            _rfl.copy(mp.localFwd).applyQuaternion(_rlq);
            _aimLocal(_rfl, _dl, _qd);
            _qw.copy(_qd).multiply(_rlq);
          } else {
            _rfl.copy(mp.localFwd).applyQuaternion(_rlq);
            _qd.setFromUnitVectors(_rfl, _dl);
            _qw.copy(_qd).multiply(_rlq);
          }
          const _grapPose = (f.state==='grabbed'||f.state==='grab'||f.state==='deliver');
          // during a hold/throw, let the model COMMIT to the rig's slam/fold pose: wider bend + faster catch-up,
          // so the body actually lays back / folds instead of staying upright and re-facing (the 'spin' look).
          _clampQ(_qw, _rlq, _grapPose ? Math.min(168*_DEG, (mp.isLimb?LIM_LIMB:LIM_SPINE)+50*_DEG) : (mp.isLimb ? LIM_LIMB : LIM_SPINE));
          // SANITY LEASH (arms only, and only when no clip owns them): pull the aimed pose a fraction
          // of the way back toward rest. At 0.25 the arm keeps three quarters of its real swing — a
          // visible walk sway — while being structurally unable to end up behind the body. This is
          // what replaced the old all-or-nothing freeze.
          if(_armLeash > 0) _qw.slerp(_rlq, _armLeash);
          // DORMANT MEASUREMENT HOOK. The AIM is a local temporary, so the only way to ask "how far
          // behind its own target is the visible bone actually sitting" is from in here. Costs one
          // property lookup when nothing is listening; tools/harness/pose_ledger.cjs sets it.
          if(window.__PL_AIM) window.__PL_AIM(mp.bone, _qw, mp.isLimb, f);
          mp.bone.quaternion.slerp(_qw, _grapPose ? (mp.isLimb?0.7:0.62) : (mp.isLimb ? 0.4 : 0.3));
        } else if(mp.bone.userData.restQuat){
          // no child bone defines an axis -> hold the rest pose (never world-lock/twist)
          mp.bone.quaternion.slerp(mp.bone.userData.restQuat, 0.3);
        }
      }
    }catch(e){}
  }
  // ===== AUTO-FACS: drive the face from combat state using your saved bone expressions =====
  // Live-fight only (never fights you in the editor); touches FACE bones only; no-ops until you author
  // the matching names: NEUTRAL / ANGRY / PAIN / STUNNED / SMUG / HAPPY.
  if((typeof window==='undefined' || window.AUTO_FACS!==false) && typeof gameState!=='undefined' && gameState==='fight'){
    try{
      var _lib=(typeof DIRECTOR!=='undefined' && DIRECTOR.faceExprBones)||null;
      if(_lib){
        var _st=f.state, _hp=(f.hp||0)/(f.maxHp||1);
        var _opp=(typeof fighters!=='undefined')?(fighters[0]===f?fighters[1]:fighters[0]):null;
        var _ohp=_opp?((_opp.hp||0)/(_opp.maxHp||1)):1;
        var _fn='NEUTRAL';
        if(_st==='attack'||_st==='grab'||_st==='throw'||_st==='deliver'||_st==='getup') _fn='ANGRY';
        else if(_st==='hurt'||_st==='flinch'||_st==='grabbed') _fn='PAIN';
        else if(_st==='stun'||_st==='stumble') _fn='STUNNED';
        else if(_st==='falling'||_st==='down') _fn='PAIN';
        else { if(_ohp<=0)_fn='HAPPY'; else if(_ohp<0.3)_fn='SMUG'; else if(_hp<0.3)_fn='PAIN'; else _fn='NEUTRAL'; }
        if(_fn!==f._faceState){
          f._faceState=_fn; var _expr=_lib[_fn];
          if(_expr){
            if(!m.userData.boneOverrides)m.userData.boneOverrides={};
            var _ov=m.userData.boneOverrides, _FR=/jaw|lip|mouth|teeth|tongue|brow|cheek|eye|lid|nose|nostril|nasolabial|orbit|chin|forehead|temple|smile|frown|sneer|squint|blink|dimple|nasal/;
            for(var _ok in _ov){ if(_FR.test(_ok)) delete _ov[_ok]; }
            for(var _ek in _expr){ if(_FR.test(_ek)) _ov[_ek]=_expr[_ek]; }
          }
        }
      }
    }catch(e){}
  }
  if(m.userData.boneOverrides || m.userData.clipBones){ try{ var _bb=m.userData.boneByName||{}; var _ms=m.userData.mappedSet; var _rt=(modelCfg.animate && m.userData.mapped && m.userData.mapped.length);
    var _ov=m.userData.boneOverrides, _cb=m.userData.clipBones, _keys={};
    if(typeof FREEPOSE!=='undefined'&&FREEPOSE){ for(var _fk in _bb){ var _fb=_bb[_fk]; if(_fb.userData.restQuat)_fb.quaternion.copy(_fb.userData.restQuat); if(_fb.userData.restScale)_fb.scale.copy(_fb.userData.restScale); } }
    if(_ov)for(var _k1 in _ov)_keys[_k1]=1; if(_cb)for(var _k2 in _cb)_keys[_k2]=1;
    // CLIP BLEND WEIGHT — the clip fades IN at the head of a move and OUT at the tail instead of
    // hard-cutting to and from the procedural pose. studioApplyClipPose stamps clipW; anything that
    // forgets to (a manual boneOverride, the studio scrubber) reads as full authority, which is the
    // old behaviour. This is the follow-through that was missing: a strike used to snap back to guard
    // on the frame the clip ended.
    var _cw = (m.userData.clipW==null) ? 1 : Math.max(0, Math.min(1, m.userData.clipW));
    // Bones the CLIP owns this frame. Downstream passes (secondary motion, inertia, fatigue offsets)
    // read this so they layer on the clip instead of overwriting it.
    var _driven = m.userData.__driven || (m.userData.__driven = {});
    for(var _dk in _driven) delete _driven[_dk];
    for(var _bn in _keys){
      // NORMALISED LOOKUP, not a verbatim one. boneByName is keyed lowercased-and-colon-stripped;
      // clip tracks carry the original Mixamo spelling. The verbatim `_bb[_bn]` here resolved ZERO of
      // 79,493 clip-bone references in a measured match — every mocap rotation we have ever baked was
      // silently dropped on this line. See __buildBoneNorm above.
      var _b=_bb[_bn] || window.__boneOf(m, _bn); if(!_b) continue; var _o=(_ov&&_ov[_bn])||{}, _c=(_cb&&_cb[_bn])||{};
      var _eu=new THREE.Euler((_o.rx||0)+(_c.rx||0),(_o.ry||0)+(_c.ry||0),(_o.rz||0)+(_c.rz||0),'XYZ'); var _qq=new THREE.Quaternion().setFromEuler(_eu);
      // CLIP AUTHORITY. This used to be `_b.quaternion.multiply(_qq)` for any bone the physics
      // retarget also drives — so a mocap clip was COMPOUNDED on top of the procedural aim and the
      // two fought. Measured 51 degrees off rest on elR mid-clip; on screen that is a marionette
      // swinging its limbs at nothing. A clip is an authority: where it drives a bone, it replaces
      // the procedural aim (rest * clip) instead of stacking on it. Manual boneOverrides with NO clip
      // on the same bone keep the old additive behaviour, because those are authored offsets and are
      // meant to layer.
      var _clipDrives = !!(_c && (_c.rx||_c.ry||_c.rz));
      // AN ABSOLUTE-CONVENTION CAPTURE ALREADY CONTAINS THE REST ROTATION. Composing rest * clip for
      // one of those applies the rig's rest a second time — on a Mixamo thigh that is ~169 degrees
      // twice, which folds the leg up over the body. See __clipConvention above for how the family
      // is derived from the clip itself. Everything else (weight, crossfade, __driven) is unchanged.
      if(_clipDrives && m.userData.clipAbs && (_c.rx||_c.ry||_c.rz)){
        if(_cw >= 0.999) _b.quaternion.copy(_qq); else _b.quaternion.slerp(_qq, _cw);
        _driven[_b.uuid] = _cw;
      }
      else if(_clipDrives && _b.userData.restQuat){
        // rest * clip is the clip's own pose for this bone. _b.quaternion currently holds whatever the
        // procedural retarget put there this frame, so slerping toward the clip target BY THE WEIGHT is
        // a true per-bone crossfade between physics-aim and mocap — not a switch. At w=1 it is pure
        // clip (the old behaviour); at w=0 the procedural pose is untouched.
        _qw2.copy(_b.userData.restQuat).multiply(_qq);
        if(_cw >= 0.999) _b.quaternion.copy(_qw2); else _b.quaternion.slerp(_qw2, _cw);
        _driven[_b.uuid] = _cw;
      }
      else if(_rt && _ms && _ms.has(_b)){ _b.quaternion.multiply(_qq); }
      else if(_b.userData.restQuat){ _b.quaternion.copy(_b.userData.restQuat).multiply(_qq); }
      else { _b.quaternion.setFromEuler(_eu); }
      var _tx=(_o.tx||0)+(_c.tx||0), _ty=(_o.ty||0)+(_c.ty||0), _tz=(_o.tz||0)+(_c.tz||0); if(_tx||_ty||_tz||_b.userData._hadT){ if(_b.userData.restPos==null)_b.userData.restPos=_b.position.clone(); var _rp=_b.userData.restPos; _b.position.set(_rp.x+_tx,_rp.y+_ty,_rp.z+_tz); _b.userData._hadT=!!(_tx||_ty||_tz); }
      var _s=((_o.sc==null?1:_o.sc))*((_c.sc==null?1:_c.sc));
      var _sx=_s*((_o.sx==null?1:_o.sx))*((_c.sx==null?1:_c.sx)), _sy=_s*((_o.sy==null?1:_o.sy))*((_c.sy==null?1:_c.sy)), _sz=_s*((_o.sz==null?1:_o.sz))*((_c.sz==null?1:_c.sz));
      if(_b.userData.restScale){ _b.scale.set(_b.userData.restScale.x*_sx,_b.userData.restScale.y*_sy,_b.userData.restScale.z*_sz); } else { _b.scale.set(_sx,_sy,_sz); }
    } m.userData.clipBones=null; }catch(e){} }
  // ===== AUTOMATIC SECONDARY MOTION — cloth / hair / soft-tissue bones lag behind body motion (damped angular spring).
  //  Auto-detected by name on first frame; driven by the parent bone's world-position delta; scaled by the SOFT TISSUE dial (DIRECTOR.soft).
  //  Fully gated: models with no such bones (King, Goro parts) build an empty list and pay zero cost.
  if(m.userData.softBones===undefined){ var _sb=[]; var _SX=/cape|cloak|cloth|skirt|dress|hair|ponytail|braid|tail|robe|coat|frill|tassel|tassle|dangle|jiggle|soft|breast|bust|bosom|belly|gut|paunch|love|pec|pectoral|glute|booty|rump|jowl|wattle|squish|bounce|chain|scarf|fur|wing/; try{ m.traverse(function(o){ if(o.isBone){ var _nm=(o.name||'').toLowerCase(); if(_SX.test(_nm)){ _sb.push({b:o, rq:o.quaternion.clone(), ox:0,oz:0,vx:0,vz:0, pp:new THREE.Vector3(), init:false}); } } }); }catch(e){} m.userData.softBones=_sb; }
  var _soft=(typeof DIRECTOR!=='undefined'?(DIRECTOR.soft||0):0);
  if(_soft>0 && m.userData.softBones && m.userData.softBones.length){ var _SDT=0.016, _SWP=new THREE.Vector3(), _SE=new THREE.Euler(0,0,0,'XYZ'), _SQ=new THREE.Quaternion();
    for(var _si=0;_si<m.userData.softBones.length;_si++){ var _s=m.userData.softBones[_si]; if(!_s.b.parent)continue; _s.b.parent.getWorldPosition(_SWP);
      if(!_s.init){ _s.pp.copy(_SWP); _s.init=true; }
      var _ddx=_SWP.x-_s.pp.x, _ddy=_SWP.y-_s.pp.y, _ddz=_SWP.z-_s.pp.z; _s.pp.copy(_SWP);
      var _drX=(-_ddz*5.0)-(Math.abs(_ddy)*4.0), _drZ=_ddx*5.0;
      var _k=50, _c=8;
      _s.vx += (-_k*_s.ox - _c*_s.vx)*_SDT + _drX; _s.ox += _s.vx*_SDT; if(_s.ox>0.5)_s.ox=0.5; else if(_s.ox<-0.5)_s.ox=-0.5;
      _s.vz += (-_k*_s.oz - _c*_s.vz)*_SDT + _drZ; _s.oz += _s.vz*_SDT; if(_s.oz>0.5)_s.oz=0.5; else if(_s.oz<-0.5)_s.oz=-0.5;
      _SE.set(_s.ox*_soft, 0, _s.oz*_soft); _s.b.quaternion.copy(_s.rq).multiply(_SQ.setFromEuler(_SE));
    }
  }
  if(m.userData.morphMap){ try{ var _mmp=m.userData.morphMap, _mb=m.userData.morphStore||{}, _mc=m.userData.clipMorphs, _msh=m.userData.shapeMorphs||{};
    for(var _mn in _mmp){ var _mv=(_mb[_mn]||0)+((_mc&&_mc[_mn])||0)+(_msh[_mn]||0); if(_mv<0)_mv=0; if(_mv>1)_mv=1; var _mar=_mmp[_mn]; for(var _mi=0;_mi<_mar.length;_mi++){ var _me=_mar[_mi]; if(_me.mesh.morphTargetInfluences) _me.mesh.morphTargetInfluences[_me.idx]=_mv; } }
    m.userData.clipMorphs=null; }catch(e){} }
}
function curModelName(side){
  const f=fighterFor(side); const url=f&&f.modelUrl;
  if(!url){   // LOAD GATE: unbound no longer means "built-in body" — say what is actually true
    if(f && f._forceProc) return 'Procedural (legacy)';
    if(f && f._charModelRequested) return f._modelFailed ? 'Model unavailable' : 'Loading model\u2026';
    return 'No model';
  }
  const lib=MODEL_LIBRARY.find(x=>x.url===url); return lib?lib.name:'Custom model';
}
function renderModelGallery(){
  const g=document.getElementById('modelGallery'); if(!g) return;
  const f=fighterFor(modelSel); const activeUrl=f?f.modelUrl:null;
  g.innerHTML='';
  MODEL_LIBRARY.forEach(item=>{
    const card=document.createElement('div');
    card.className='model-card'+(item.builtin?' builtin':'')+(((activeUrl||null)===(item.url||null))?' active':'');
    const th=thumbFor(item.url);
    if(th){
      card.innerHTML='<div class="mc-fallback">🥊</div><img src="'+th+'" loading="lazy" onerror="this.style.display=\'none\'"><div class="mc-label">'+item.name+'</div>';
    } else {
      card.innerHTML='<div class="mc-fallback">👤</div><div class="mc-label">'+item.name+'</div>';
    }
    card.addEventListener('click', ()=>{ applyModelChoice(modelSel, item.url, item.name); });
    if(item.idb){ const _x=document.createElement('div'); _x.textContent='×'; _x.title='Remove from library'; _x.style.cssText='position:absolute;top:1px;right:5px;color:#ff5a3a;font-size:18px;font-weight:bold;cursor:pointer;z-index:3;line-height:1;'; _x.addEventListener('click',(ev)=>{ ev.stopPropagation(); if(typeof BLIB!=='undefined')BLIB.remove(item.url.slice(4)); }); card.style.position='relative'; card.appendChild(_x); }
    g.appendChild(card);
  });
}
function refreshModelUI(){
  const en=document.getElementById('modelEditName'), ec=document.getElementById('modelEditCur'), st=document.getElementById('modelStatus');
  if(en) en.textContent = modelSel==='p1'?'BANNON':'VIPER';
  if(ec) ec.textContent = curModelName(modelSel);
  if(st) st.textContent = modelStatusText[modelSel] || 'Tap a model to load it onto the selected fighter.';
  renderModelGallery();
}
function openModelLab(){
  show('modelLab'); gameState=(gameState==='fight'||gameState==='pause')?'pause_models':'menu_models';
  refreshModelUI();
}

const TUNE_BINDS=[];
function bindTune(id,get,set,fmt){
  const el=document.getElementById(id); if(!el) return;
  const lab=document.getElementById(id+'_v');
  TUNE_BINDS.push({el,lab,get,fmt});
  el.addEventListener('input',()=>{ const v=parseFloat(el.value); set(v); if(lab) lab.textContent=fmt(v); saveTune(); });
}
function refreshTune(){ TUNE_BINDS.forEach(b=>{ b.el.value=b.get(); if(b.lab) b.lab.textContent=b.fmt(b.get()); }); }
function wireTunePanel(){
  if(TUNE_BINDS.length) { refreshTune(); return; }
  bindTune('tune_time', ()=>TUNE.timeScale, v=>TUNE.timeScale=v, v=>v.toFixed(2)+'x');
  bindTune('tune_grav', ()=>GRAVITY, v=>GRAVITY=v, v=>v.toFixed(0));
  bindTune('tune_modely', ()=>TUNE.modelYOffset, v=>TUNE.modelYOffset=v, v=>v.toFixed(2));
  bindTune('tune_ringy', ()=>RING_CFG.yLift, v=>{ RING_CFG.yLift=v; if(ring3D&&ring3D.userData.baseY!=null) ring3D.position.y=ring3D.userData.baseY+v; }, v=>v.toFixed(2));
  bindTune('tune_push', ()=>TUNE.hitPush, v=>TUNE.hitPush=v, v=>v.toFixed(2)+'x');
  bindTune('tune_wob', ()=>TUNE.wobbleStiff, v=>TUNE.wobbleStiff=v, v=>v.toFixed(0));
  bindTune('tune_p1x', ()=>fighters[0]?fighters[0].x:0, v=>{ if(fighters[0]) fighters[0].x=v; }, v=>v.toFixed(2));
  bindTune('tune_p2x', ()=>fighters[1]?fighters[1].x:0, v=>{ if(fighters[1]) fighters[1].x=v; }, v=>v.toFixed(2));
  bindTune('tune_camy', ()=>CAM_CFG.height, v=>CAM_CFG.height=v, v=>v.toFixed(2));
  bindTune('grap_swing', ()=>GRAP.swing, v=>GRAP.swing=v, v=>v.toFixed(2));
  bindTune('grap_reach', ()=>GRAP.reach, v=>GRAP.reach=v, v=>v.toFixed(2));
  bindTune('grap_carryy',()=>GRAP.carryY, v=>GRAP.carryY=v, v=>v.toFixed(2));
  bindTune('grap_hoistflip', ()=>HOISTFLIP, v=>{ HOISTFLIP=v; if(typeof window!=='undefined')window.HOISTFLIP=v; }, v=> v<0?'NORMAL':'FLIPPED');
  bindTune('grap_heft', ()=>HEFT, v=>{ HEFT=v; if(typeof window!=='undefined')window.HEFT=v; }, v=>v.toFixed(2));
  bindTune('grap_tilt',  ()=>GRAP.tilt, v=>GRAP.tilt=v, v=>v.toFixed(2));
  bindTune('grap_bridge',()=>GRAP.bridge, v=>GRAP.bridge=v, v=>v.toFixed(2));
  bindTune('grap_gripz', ()=>GRAP.gripZ, v=>GRAP.gripZ=v, v=>v.toFixed(2));
  bindTune('knock_fall', ()=>KNOCK_FALL, v=>KNOCK_FALL=v, v=>v.toFixed(2));
  bindTune('rag_flat', ()=>RAG_FLAT, v=>RAG_FLAT=v, v=>v.toFixed(3));
  bindTune('rag_lie', ()=>RAG_LIE, v=>RAG_LIE=v, v=>v.toFixed(2));
  bindTune('rag_pull', ()=>RAGDOLL_PULL, v=>RAGDOLL_PULL=v, v=>v.toFixed(2));
  bindTune('rag_motor', ()=>RAG_MOTOR, v=>RAG_MOTOR=v, v=>v.toFixed(2));
  bindTune('rag_hit', ()=>RAG_HIT, v=>RAG_HIT=v, v=>v.toFixed(3));
  bindTune('rag_couple', ()=>RAG_COUPLE, v=>RAG_COUPLE=v, v=>v.toFixed(2));
  bindTune('rag_stam', ()=>RAG_STAM, v=>RAG_STAM=v, v=>v.toFixed(2));
  (function(){ var b=document.getElementById('arag_toggle'); if(b){ b.textContent='ACTIVE RAGDOLL: '+(ACTIVE_RAG?'ON':'OFF'); b.style.color=ACTIVE_RAG?'#7CFC00':''; b.addEventListener('click',function(){ ACTIVE_RAG=!ACTIVE_RAG; window.savePhysToggle('ACTIVE_RAG', ACTIVE_RAG); if(typeof fighters!=='undefined')fighters.forEach(function(f){ f._arSeed=false; }); this.textContent='ACTIVE RAGDOLL: '+(ACTIVE_RAG?'ON':'OFF'); this.style.color=ACTIVE_RAG?'#7CFC00':''; }); } })();
  bindTune('strike_speed', ()=>STRIKE.speed, v=>STRIKE.speed=v, v=>v.toFixed(2)+'x');
  bindTune('strike_reach', ()=>STRIKE.reach, v=>STRIKE.reach=v, v=>v.toFixed(2)+'x');
  bindTune('strike_windup', ()=>STRIKE.windup, v=>STRIKE.windup=v, v=>v.toFixed(2)+'x');
  bindTune('strike_recover', ()=>STRIKE.recover, v=>STRIKE.recover=v, v=>v.toFixed(2)+'x');
  bindTune('strike_hitstop', ()=>STRIKE.hitstop, v=>STRIKE.hitstop=v, v=>v.toFixed(2)+'x');
  bindTune('dive_arc', ()=>DIVE.arc, v=>DIVE.arc=v, v=>v.toFixed(2)+'x');
  bindTune('dive_dur', ()=>DIVE.dur, v=>DIVE.dur=v, v=>v.toFixed(2)+'x');
  bindTune('dive_spin', ()=>DIVE.spin, v=>DIVE.spin=v, v=>v.toFixed(2)+'x');
  bindTune('dive_spring', ()=>DIVE.spring, v=>DIVE.spring=v, v=>v.toFixed(2));
  const rb=document.getElementById('tune_reset'); if(rb) rb.addEventListener('click',()=>{ TUNE.timeScale=1;GRAVITY=-30;TUNE.modelYOffset=0;RING_CFG.yLift=0;TUNE.hitPush=1;TUNE.wobbleStiff=104;CAM_CFG.height=0;GRAP.swing=0.95;GRAP.carryY=0.22;GRAP.arc=0.48;GRAP.bridge=0.85;GRAP.reach=0;GRAP.tilt=0.60;GRAP.gripZ=0.11;KNOCK_FALL=1.4;RAG_LIE=0.11;RAG_FLAT=0.06;RAGDOLL_PULL=0.10;RAG_MOTOR=0.40;RAG_HIT=0.03;RAG_STAM=0.35;RAG_COUPLE=0.5;STRIKE.speed=1;STRIKE.reach=1;STRIKE.windup=1;STRIKE.recover=1;STRIKE.hitstop=1;DIVE.arc=1;DIVE.dur=1;DIVE.spin=1;DIVE.spring=0.4; if(ring3D&&ring3D.userData.baseY!=null)ring3D.position.y=ring3D.userData.baseY; refreshTune(); saveTune(); });
  const db=document.getElementById('tune_done'); if(db) db.addEventListener('click',()=> show('pauseMenu'));
  refreshTune();
}
function openTuneLab(){ show('tuneLab'); wireTunePanel(); }

function closeModelLab(){
  if(gameState==='pause_models'){ gameState='pause'; show('pauseMenu'); }
  else { gameState='menu'; show('mainMenu'); }
}

// ============================================================================
// INPUT EVENTS
// ============================================================================
function setupInput(){
  // keyboard
  window.addEventListener('keydown', e=>{
    const k = e.key.toLowerCase();
    keys[k]=true;
    if (gameState!=='fight'){
      if (k==='escape'||k==='p'){ if(gameState==='pause') resumeGame(); else if(gameState==='pause_models'||gameState==='menu_models') closeModelLab(); }
      return;
    }
    // ── WWE 2K26 KEYBOARD MAP ──
    // J = light attack (X/Square)    K = heavy attack (A/Cross)
    // L = grab (B/Circle)            SPACE = finisher/special (Y/Triangle)
    // U = uppercut combo             G = grapple (initiate)
    // SHIFT = dodge/reversal (LT mod)
    // TAB = ZONE (LB): context — ring exit, pin, sub, deliver, whip
    // V = submit (ground)            F = block
    // M = move forge                 ESC/P = pause
    if (k==='j') playerAttack('jab');
    else if (k==='k') playerAttack('cross');
    else if (k==='l') playerAttack('kick');
    else if (k===' '){ e.preventDefault(); playerAttack('special'); }
    else if (k==='u') playerAttack('uppercut');
    else if (k==='g') playerAttack('grab');
    else if (k==='t'){
      // TAUNT / IMPACT-TAUNT — direction from the held stick (up=crowd, down=disrespect, left=ginga,
      // right=spinaroony). In range these land as real strikes; out of range they're crowd taunts.
      let td='up';
      if (keys['s']||keys['arrowdown']) td='down';
      else if (keys['a']||keys['arrowleft']) td='left';
      else if (keys['d']||keys['arrowright']) td='right';
      else if (keys['w']||keys['arrowup']) td='up';
      window.performTaunt && window.performTaunt(td);
    }
    else if (k==='f'){ heldBtns['block']=true; }
    else if (k==='tab'){
      e.preventDefault();
      // ZONE — fires the same full context logic as the ZONE button
      const zBtn = document.getElementById('btnZone');
      if (zBtn) zBtn.dispatchEvent(new MouseEvent('mousedown', {bubbles:true}));
    }
    else if (k==='v'){
      // Submission — try against nearest downed opponent
      const p = fighters[0];
      if (p){
        const opp = p.opponent ? p.opponent() : (fighters[1]||null);
        if (opp && (opp.state==='down'||opp.ragdoll) && Math.hypot(opp.x-p.x,(opp.z||0)-(p.z||0)) < 1.3)
          window._v77StartSubmission && window._v77StartSubmission(p, opp, 'SUBMISSION');
      }
    }
    else if (k==='m') openCreator();
    else if (k==='escape'||k==='p') pauseGame();
  });
  window.addEventListener('keyup', e=>{
    const k = e.key.toLowerCase();
    keys[k]=false;
    if (k==='f') heldBtns['block']=false;
  });

  // touch detect
  function markTouch(){ if(!touchActive){ touchActive=true; document.body.classList.add('touch'); } }
  window.addEventListener('touchstart', markTouch, {once:true, passive:true});

  // joystick
  const js = document.getElementById('joystick');
  const knob = document.getElementById('joystickKnob');
  let jsId = null, jsCx=0, jsCy=0;
  const R = 38;
  function jsStart(e){
    const tch = e.changedTouches ? e.changedTouches[0] : e;
    jsId = e.changedTouches ? tch.identifier : 'mouse';
    const r = js.getBoundingClientRect();
    jsCx = r.left + r.width/2; jsCy = r.top + r.height/2;
    joy.active=true; jsMove(e);
  }
  function jsMove(e){
    if (!joy.active) return;
    let tch;
    if (e.changedTouches){ for(const t of e.changedTouches){ if(t.identifier===jsId){tch=t;break;} } if(!tch)return; }
    else tch=e;
    let dx=tch.clientX-jsCx, dy=tch.clientY-jsCy;
    const d=Math.hypot(dx,dy), max=46;
    if (d>max){ dx=dx/d*max; dy=dy/d*max; }
    knob.style.transform=`translate(${dx}px,${dy}px)`;
    joy.x = dx/max; joy.y = dy/max;
  }
  function jsEnd(){ joy.active=false; joy.x=0; joy.y=0; knob.style.transform='translate(0,0)'; jsId=null; }
  js.addEventListener('touchstart', e=>{e.preventDefault(); jsStart(e);}, {passive:false});
  js.addEventListener('touchmove', e=>{e.preventDefault(); jsMove(e);}, {passive:false});
  js.addEventListener('touchend', e=>{e.preventDefault(); jsEnd();}, {passive:false});
  js.addEventListener('mousedown', jsStart);
  window.addEventListener('mousemove', e=>{ if(joy.active&&jsId==='mouse') jsMove(e); });
  window.addEventListener('mouseup', ()=>{ if(jsId==='mouse') jsEnd(); });

  // forklift / crane stick (right side, used during grapples)
  const cs = document.getElementById('craneStick');
  const cknob = document.getElementById('craneKnob');
  let csId=null, csCx=0, csCy=0;
  function csStart(e){
    const tch = e.changedTouches ? e.changedTouches[0] : e;
    csId = e.changedTouches ? tch.identifier : 'mouse';
    const r = cs.getBoundingClientRect();
    csCx = r.left + r.width/2; csCy = r.top + r.height/2;
    joy2.active=true; csMove(e);
  }
  function csMove(e){
    if (!joy2.active) return;
    let tch;
    if (e.changedTouches){ for(const t of e.changedTouches){ if(t.identifier===csId){tch=t;break;} } if(!tch)return; }
    else tch=e;
    let dx=tch.clientX-csCx, dy=tch.clientY-csCy;
    const d=Math.hypot(dx,dy), max=42;
    if (d>max){ dx=dx/d*max; dy=dy/d*max; }
    cknob.style.transform=`translate(${dx}px,${dy}px)`;
    joy2.x = dx/max; joy2.y = dy/max;
  }
  function csEnd(){
    // APEX POSITION FLICK: when NOT steering a live hoist (grappleStage<2) or a midair dive, a decisive
    // flick of the persistent apex stick issues a WWE position command (turn / lift / tree-of-woe /
    // avalanche) via BANNON_APEX. During a hoist/dive the stick keeps its pitch/twist role (no hijack).
    try{
      const p=(typeof fighters!=='undefined'&&fighters)?fighters[0]:null;
      const hoisting=!!(p && p.grappling && p.grappleStage>=2) || document.body.classList.contains('airborne');
      const mag=Math.hypot(joy2.x,joy2.y);
      if(!hoisting && mag>0.6 && window.BANNON_APEX){
        const dir = Math.abs(joy2.x)>Math.abs(joy2.y) ? (joy2.x<0?'left':'right') : (joy2.y<0?'up':'down');
        window.BANNON_APEX.cmd(dir);
      }
    }catch(e){}
    joy2.active=false; joy2.x=0; joy2.y=0; cknob.style.transform='translate(0,0)'; csId=null;
    try{ const lbl=document.getElementById('craneLabel'); if(lbl && !document.body.classList.contains('grappling') && !document.body.classList.contains('airborne')) lbl.textContent='POSITION'; }catch(e){}
  }
  cs.addEventListener('touchstart', e=>{e.preventDefault(); csStart(e);}, {passive:false});
  cs.addEventListener('touchmove', e=>{e.preventDefault(); csMove(e);}, {passive:false});
  cs.addEventListener('touchend', e=>{e.preventDefault(); csEnd();}, {passive:false});
  cs.addEventListener('mousedown', csStart);
  window.addEventListener('mousemove', e=>{ if(joy2.active&&csId==='mouse') csMove(e); });
  window.addEventListener('mouseup', ()=>{ if(csId==='mouse') csEnd(); });

  // action buttons
  document.querySelectorAll('.act-btn').forEach(btn=>{
    const kind = btn.dataset.btn;
    const press = (e)=>{ e.preventDefault(); markTouch();
      if (window.__stunMash && fighters && fighters[0] && fighters[0].isDown()){ window.__stunMash(fighters[0]); return; }  // v154: mash any action to fight the stun clock
      if (kind==='block'){ heldBtns['block']=true; if(window.__tryReversal) window.__tryReversal(fighters&&fighters[0]); }
      else playerAttack(kind);
    };
    const release = (e)=>{ e.preventDefault(); if(kind==='block') heldBtns['block']=false; };
    btn.addEventListener('touchstart', press, {passive:false});
    btn.addEventListener('touchend', release, {passive:false});
    btn.addEventListener('mousedown', press);
    btn.addEventListener('mouseup', release);
  });

  // ZONE pill button — WWE 2K26 LB EQUIVALENT:
  // Context-sensitive: ring exit/apron/floor, climb corner, whip opponent into ropes/corner,
  // initiate submission (in grapple), trigger pin (opponent down), deliver carry, or roll out.
  // Updates the zone label to show what will happen before you press.
  (function(){
    const btn = document.getElementById('btnZone');
    const lbl = document.getElementById('zoneLabel');
    const grapHUD = document.getElementById('grappleHUD');
    const grapName = document.getElementById('grapplePosName');
    if(!btn) return;

    // Context label updater — runs every frame via the game loop hook
    function getZoneContext(){
      const p = fighters[0];
      if (!p) return 'ZONE';
      if (p.state === 'grab' && p.grappling && p.grappleStage >= 2){
        return 'ZONE: DELIVER SLAM';
      }
      if (p.state === 'grab' && p.grappling){
        return 'ZONE: SUBMISSION / REPOSITION';
      }
      if (p.grabTarget && p.grabTarget.state === 'down'){
        return 'ZONE: INITIATE SUBMISSION';
      }
      const opp = p.opponent ? p.opponent() : null;
      if (opp && opp.state === 'down' && Math.hypot(opp.x - p.x, (opp.z||0) - (p.z||0)) < 1.1){
        const isDownDir = (keys['s'] || keys['arrowdown'] || (joy.active && joy.y > 0.45));
        if (isDownDir) {
          return 'ZONE: PIN COVER';
        } else {
          return 'ZONE: DOWN+ZONE TO PIN';
        }
      }
      if (p.zone === 'APRON') return 'ZONE: APRON MOVE / RETURN';
      if (p.zone === 'FLOOR') return 'ZONE: ENTER RING';
      if (Math.abs(p.x) > ARENA_HALF * 0.82) return 'ZONE: EXIT RING / CORNER CLIMB';
      if (p.grappling || (opp && Math.hypot(opp.x - p.x) < 1.0)) return 'ZONE: IRISH WHIP / TOSS';
      return 'ZONE: RING';
    }

    // Grapple HUD update
    function updateGrapHUD(){
      const p = fighters[0];
      if (!p || !grapHUD || !grapName) return;
      if (p.grappling && p.grappleStage >= 2){
        grapHUD.classList.add('show');
        const posKey = p.grapplePos || 'STANDARD';
        const posData = (typeof GRAPPLE_POSITIONS !== 'undefined') ? GRAPPLE_POSITIONS[posKey] : null;
        grapName.textContent = posData ? posData.label : posKey;
      } else {
        grapHUD.classList.remove('show');
      }
    }

    // Hook into game loop for context updates
    const _origGameTick = window._v77_gameTick || null;
    if (!window._v77_zoneHookSet){
      window._v77_zoneHookSet = true;
      const origLoop = window._animLoop || null;
      // patch via requestAnimationFrame override on the update cycle
      window._v77_zoneUpdate = function(){
        try {
          if (gameState === 'fight' && fighters && fighters[0]){
            if (lbl) lbl.textContent = getZoneContext();
            updateGrapHUD();
            // Finisher ready flash
            const p = fighters[0];
            const fr = document.getElementById('finisherReady');
            if (fr){
              if (p && p.momentum >= 98){ fr.classList.add('show'); }
              else { fr.classList.remove('show'); }
            }
          } else {
            if (lbl) lbl.textContent = 'ZONE';
            if (grapHUD) grapHUD.classList.remove('show');
          }
        } catch(e){}
      };
    }

    const fire = (e)=>{
      e.preventDefault(); markTouch();
      const p = fighters[0];
      if (!p) return;
      const ctx = getZoneContext();

      // --- PIN COVER & GROUND MECHANICS ---
      const opp = p.opponent ? p.opponent() : null;
      if (opp && opp.state === 'down' && Math.hypot(opp.x - p.x, (opp.z||0) - (p.z||0)) < 1.1){
        const isDownDir = (keys['s'] || keys['arrowdown'] || (joy.active && joy.y > 0.45));
        if (isDownDir) {
          if (typeof startPin === 'function') {
            startPin(p, opp);
          } else {
            _v77StartSubmission(p, opp, 'PIN');
          }
        } else {
          _v77StartSubmission(p, opp, 'SUBMISSION');
        }
        btn.classList.add('armed'); setTimeout(()=>btn.classList.remove('armed'), 300);
        return;
      }

      // --- SUBMISSION (in grapple ground) ---
      if (p.grappling && p.grabTarget && p.grabTarget.state === 'down'){
        _v77StartSubmission(p, p.grabTarget, 'SUBMISSION');
        btn.classList.add('armed'); setTimeout(()=>btn.classList.remove('armed'), 300);
        return;
      }

      // --- DELIVER (carrying opponent) ---
      if (p.grappling && p.grappleStage >= 2 && typeof p._releaseSlam === 'function'){
        p._releaseSlam();
        btn.classList.add('armed'); setTimeout(()=>btn.classList.remove('armed'), 300);
        return;
      }

      // --- IRISH WHIP / TOSS into ropes (with HAMMER-THROW context, WWE-2K26) ---
      if (opp && p.grappling && p.grappleStage >= 1){
        if (opp.zone === 'RING'){
          // HELD whip/run input = a HAMMER THROW (more momentum). CLOSE to the ropes -> launch OVER THE TOP
          // out of the ring; FAR from the ropes -> the extra speed just buys an extra lap of rope bounces.
          const held = !!(window._runKeyHeld || (window.heldBtns && window.heldBtns['run']) || (p.runCharge||0) > 0.5);
          const dir  = (opp.x < 0 ? -1 : 1);                 // toward the nearest side rope
          const distToRope = ARENA_HALF - Math.abs(opp.x);   // how far the opp is from that rope
          p.grappling = false; p.grabTarget = null;
          if (p.root) p.root.userData.gripping = false;
          if (held && distToRope < 1.7){
            // OVER THE TOP ROPE — hammer-throw them out to the floor (mirrors zoneAction CASE 1 ringtoss)
            opp.grabbedBy = null;
            p.state='deliver'; p.stateTime=0; opp.state='grabbed'; opp.grappleStage=4;
            p.deliverFX='ringtoss'; p.deliverType='ringtoss'; p.deliverDir=dir; p._slamPending=true;
            const dmg = Math.round(58 * (0.5+difficulty*0.1) * DMG_SCALE/2.0);
            p._slam = { opp, type:'ringtoss', behind:false, d:dir, placeDir:dir,
                        vH:2.7, vV:1.0, downImp:-0.3, basePow:96, isBridge:false, dmg, land:'floor', ringToss:true, fromZone:'RING' };
            p._slamTarget = 1;
            p.hitKick = { T:0.26, t:0.26, dx:dir, mag:0.10, reg:'b' };
            opp.hitKick = { T:0.22, t:0.22, dx:dir, mag:0.09, reg:'b' };
            announce('HAMMER THROW — OVER THE TOP ROPE!', p.who ? p.who() : '');
            if (typeof camShake!=='undefined') camShake = Math.max(camShake||0, 0.5);
            if (typeof triggerHitStop==='function') triggerHitStop(0.08);
          } else {
            // send them running into the ropes; hammer throw = boosted launch + _hammerWhip flag so the
            // rope-rebound (window.HAMMER_THROW_MULT in the rope function) keeps more energy = extra bounce lap
            opp.vx = dir * (held ? 8.6 : 6.5);
            opp.reboundT = held ? 0.75 : 0.55;
            opp.reboundDir = { x: dir, z: 0 };
            opp.state='walk'; opp.running = true; opp.runCharge = 1;
            opp._hammerWhip = !!held;
            if (held) announce('HAMMER THROW!', p.who ? p.who() : '');
          }
        }
        btn.classList.add('armed'); setTimeout(()=>btn.classList.remove('armed'), 300);
        return;
      }

      // --- ZONE EXIT / APRON / FLOOR / CLIMB ---
      const did = p.zoneAction && p.zoneAction();
      btn.classList.add('held');
      if (did) { btn.classList.add('armed'); setTimeout(()=>btn.classList.remove('armed'), 280); }
      setTimeout(()=>btn.classList.remove('held'), 150);
    };
    btn.addEventListener('touchstart', fire, {passive:false});
    btn.addEventListener('mousedown', fire);
    // held-state tracking (separate from fire's one-shot tap actions) — read by
    // the corner-climb gate in the movement handler so "press toward corner + ZONE" works
    if (!window.heldBtns) window.heldBtns = {};
    const zoneDown = (e)=>{ window.heldBtns['zone'] = true; };
    const zoneUp   = (e)=>{ window.heldBtns['zone'] = false; };
    btn.addEventListener('touchstart', zoneDown, {passive:false});
    btn.addEventListener('touchend', zoneUp, {passive:false});
    btn.addEventListener('touchcancel', zoneUp, {passive:false});
    btn.addEventListener('mousedown', zoneDown);
    btn.addEventListener('mouseup', zoneUp);
    btn.addEventListener('mouseleave', zoneUp);

    // Zone label opacity — fade in when near context
    setInterval(()=>{
      try{
        if (gameState !== 'fight'){ if(lbl) lbl.style.opacity='0'; return; }
        window._v77_zoneUpdate && window._v77_zoneUpdate();
        if(lbl){
          const ctx = getZoneContext();
          lbl.style.opacity = ctx !== 'ZONE: RING' ? '1' : '0.35';
        }
      }catch(e){}
    }, 80);
  })();

  // TAUNT CLUSTER (touch) — 4 directional impact-taunts: up=crowd, down=disrespect, left=ginga,
  // right=spinaroony. In range they land as real strikes (our physics); out of range = crowd taunt.
  (function(){
    const cluster = document.getElementById('tauntCluster');
    if(!cluster) return;
    cluster.querySelectorAll('.taunt-btn').forEach(btn=>{
      const dir = btn.getAttribute('data-dir') || 'up';
      const fire = (e)=>{ e.preventDefault(); markTouch();
        window.performTaunt && window.performTaunt(dir);
        btn.classList.add('armed'); setTimeout(()=>btn.classList.remove('armed'), 280); };
      btn.addEventListener('touchstart', fire, {passive:false});
      btn.addEventListener('mousedown', fire);
    });
  })();

  // RUN pill button — hold to sprint (forces runCharge=1 while held; releasing decays naturally)
  (function(){
    const btn = document.getElementById('btnRun');
    if(!btn) return;
    const down = (e)=>{ e.preventDefault(); markTouch(); heldBtns['run']=true; btn.classList.add('held'); };
    const up   = (e)=>{ e.preventDefault(); heldBtns['run']=false; btn.classList.remove('held'); };
    btn.addEventListener('touchstart', down, {passive:false});
    btn.addEventListener('touchend',   up,   {passive:false});
    btn.addEventListener('mousedown',  down);
    btn.addEventListener('mouseup',    up);
    btn.addEventListener('mouseleave', up);
  })();

  // MOD pill button — hold = power modifier (loaded strikes, alternate grapple positions, repositioning).
  // IMPORTANT: MOD is NOT the block button — it must NOT trigger guard/defensive pose.
  // It injects into heldBtns['mod'] which is read only by playerAttack's powerMod check,
  // NOT by the blocking/guard check (which only reads heldBtns['block']).
  (function(){
    const btn = document.getElementById('btnMod');
    if(!btn) return;
    const down = (e)=>{ e.preventDefault(); markTouch(); heldBtns['mod']=true; btn.classList.add('held'); };
    const up   = (e)=>{ e.preventDefault(); heldBtns['mod']=false; btn.classList.remove('held'); };
    btn.addEventListener('touchstart', down, {passive:false});
    btn.addEventListener('touchend',   up,   {passive:false});
    btn.addEventListener('mousedown',  down);
    btn.addEventListener('mouseup',    up);
    btn.addEventListener('mouseleave', up);
  })();

  // ============================================================================
  // v77 DRAGGABLE UI — any HUD element with data-draggable can be repositioned.
  // topRightBtns is draggable by default. No UI ever overlaps permanently.
  // ============================================================================
  (function(){
    function makeDraggable(el){
      if (!el) return;
      let startX, startY, origLeft, origTop, origRight, origBottom;
      let dragging = false;
      function getXY(e){ return e.changedTouches ? {x:e.changedTouches[0].clientX, y:e.changedTouches[0].clientY} : {x:e.clientX, y:e.clientY}; }

      function onDown(e){
        if (e.target.tagName === 'BUTTON') return; // tap = button click, not drag start
        dragging = true;
        el.classList.add('dragging');
        const r = el.getBoundingClientRect();
        origLeft = r.left; origTop = r.top;
        const p = getXY(e);
        startX = p.x; startY = p.y;
        // switch to explicit positioning
        el.style.position = 'fixed';
        el.style.right = 'auto';
        el.style.bottom = 'auto';
        el.style.top = origTop + 'px';
        el.style.left = origLeft + 'px';
        e.preventDefault();
      }
      function onMove(e){
        if (!dragging) return;
        const p = getXY(e);
        const dx = p.x - startX, dy = p.y - startY;
        const newL = origLeft + dx, newT = origTop + dy;
        const vw = window.innerWidth, vh = window.innerHeight;
        const r = el.getBoundingClientRect();
        el.style.left = Math.max(0, Math.min(vw - r.width, newL)) + 'px';
        el.style.top  = Math.max(0, Math.min(vh - r.height, newT)) + 'px';
        e.preventDefault();
      }
      function onUp(){
        if (!dragging) return;
        dragging = false;
        el.classList.remove('dragging');
      }
      el.addEventListener('mousedown', onDown);
      el.addEventListener('touchstart', onDown, {passive:false});
      window.addEventListener('mousemove', onMove);
      window.addEventListener('touchmove', onMove, {passive:false});
      window.addEventListener('mouseup', onUp);
      window.addEventListener('touchend', onUp);
      el.title = 'Drag to reposition';
    }
    // Draggable: pause/moves cluster
    makeDraggable(document.getElementById('topRightBtns'));
  })();

  // ============================================================================
  // v77 SUBMISSION/PIN MINIGAME — WWE 2K26 style oscillating needle
  // ============================================================================
  window._v77StartSubmission = function(attacker, victim, type){
    const meter = document.getElementById('subMeter');
    const needle = document.getElementById('subNeedle');
    const zone = document.getElementById('subZone');
    const lbl = meter ? meter.querySelector('.sub-label') : null;
    const tapHint = meter ? meter.querySelector('.sub-tap') : null;
    if (!meter || !needle || !zone) return;
    if (meter._subActive) return; // already running
    meter._subActive = true;
    meter._subT0 = 0; meter._subLastT = 0;                     // real-time hold clock reset
    meter.classList.add('active');
    if (lbl) lbl.textContent = type === 'PIN' ? 'PIN ATTEMPT' : 'SUBMISSION';
    if (tapHint) tapHint.textContent = 'TAP ZONE BUTTON RAPIDLY TO ESCAPE';

    // Zone = the escape window (20% of track width, random start)
    const trackW = 256;
    const zoneW = 52;
    const zoneStart = 20 + Math.random() * (trackW - zoneW - 40);
    zone.style.left = (zoneStart/trackW*100) + '%';
    zone.style.width = (zoneW/trackW*100) + '%';

    let needlePos = 0;
    let vel = 2.2 + Math.random() * 1.4;  // px per tick (faster = harder)
    let dir = 1;
    let ticks = 0;
    const maxTicks = 220;  // hard ceiling only — the ORGANIC tap below usually decides first
    let escaped = false;
    // PHYSICAL TORQUE MODEL (native bannon_referee.h submissionStep): the UI drives real joint
    // torque -> rotation past the anatomical limit drains LOCAL limb HP -> the tap-out is
    // constraint failure (limb wrecked, or deep strain with no stamina left), not a timer.
    const subMx = (typeof MAX_STAMINA!=='undefined')?MAX_STAMINA:440;
    // hold-local stamina pool: you do NOT regen while someone cranks the joint — the engine's
    // idle regen would refill the victim mid-hold, so the pool only moves DOWN and is written
    // back each tick (min) so the rest of the engine sees the drain.
    let holdStam = (victim&&victim.stamina!=null)?victim.stamina:subMx*0.5;
    const subJoint = { rot:0, limit:1.2, limbHp:1000 };
    const crank01 = ()=>{ const m=(attacker&&attacker.momentum!=null)?attacker.momentum:50; return Math.min(1, 0.55+0.45*(m/100)); };
    const resist01 = ()=> Math.max(0, Math.min(1, holdStam/subMx));
    let subTapped = false;
    function subStep(dt){
      const cr=crank01(), rs=resist01();
      subJoint.rot = Math.max(0, subJoint.rot + (cr - rs*0.8)*1.5*dt);
      holdStam = Math.max(0, holdStam - (rs*22 + cr*6)*dt);                    // fighting the hold gasses
      if (victim && victim.stamina!=null) victim.stamina = Math.min(victim.stamina, holdStam);
      if (subJoint.rot > subJoint.limit){ subJoint.limbHp = Math.max(0, subJoint.limbHp - (subJoint.rot - subJoint.limit)*120*dt); }
      const strain = subJoint.rot / subJoint.limit;
      meter._subStrain = strain;                               // exposed for the landing decision + telemetry
      subTapped = (subJoint.limbHp<=0) || (strain>0.92 && holdStam < subMx*0.06);
      // deep strain squeezes the escape window — cranked joints are harder to slip
      if (strain>0.75 && zone && !zone._shrunk){ zone._shrunk=true; try{ zone.style.width=(parseFloat(zone.style.width)*0.6)+'%'; }catch(e){} }
    }

    const tick = setInterval(()=>{
      if (!meter._subActive){ clearInterval(tick); return; }
      needlePos += vel * dir;
      if (needlePos >= trackW){ needlePos = trackW; dir = -1; }
      if (needlePos <= 0){ needlePos = 0; dir = 1; }
      needle.style.left = (needlePos / trackW * 100) + '%';
      ticks++;
      // REAL-TIME dt: under CPU load (weak phones, heavy scenes) setInterval stretches — a
      // tick-count model would stretch the hold with it. Measure wall time, cap the step.
      const _now = performance.now();
      const _dt = Math.min(0.1, (_now - (meter._subLastT || _now)) / 1000);
      meter._subLastT = _now;
      if (type !== 'PIN') subStep(_dt || 0.02);                // torque only on holds, not covers
      // ROPE BREAK: a hold (not a cover) dies the moment either man reaches the ropes. BANNON_RULES
      // implemented this and nothing ever called it — so ropes meant nothing during a submission.
      if (type !== 'PIN' && !escaped && window.__bannonRopeBreak && window.__bannonRopeBreak(victim, attacker)){
        clearInterval(tick);
        meter.classList.remove('active');
        meter._subActive = false;
        if (meter._cleanEscape) meter._cleanEscape();
        if (typeof announce === 'function') announce('ROPE BREAK', 'the referee breaks the hold');
        try{ if(window.crowdReaction) window.crowdReaction(0.65); }catch(e){}
        try{ if(window.__spotRopeBreak) window.__spotRopeBreak(); }catch(e){}   // resolves a called SUBMISSION TEASE
        return;
      }
      const holdElapsed = (meter._subT0 = meter._subT0 || _now, (_now - meter._subT0) / 1000);
      if ((subTapped || holdElapsed >= 4.4) && !escaped){
        // hold resolved — but a hold that never built real strain doesn't "land" on a clock:
        // the fresh defender physically powers out instead (organic escape, no damage).
        if (type !== 'PIN' && !subTapped && (meter._subStrain||0) < 0.5){
          clearInterval(tick);
          meter.classList.remove('active');
          meter._subActive = false;
          if (meter._cleanEscape) meter._cleanEscape();
          if (typeof announce === 'function') announce('POWERED OUT', (victim.opts&&victim.opts.name)||'');
          return;
        }
        clearInterval(tick);
        meter.classList.remove('active');
        meter._subActive = false;
        if (type === 'PIN' && victim){
          // trigger knockdown/KO
          if (victim.hp !== undefined) victim.hp = Math.max(0, victim.hp - 180);
          if (typeof announce === 'function') announce('1 … 2 … 3', attacker.opts&&attacker.opts.name||'BANNON');
        } else if (victim){
          // v152 SUBMISSION MATCH: a landed submission IS the finish (tapout), not just damage
          if (window.MATCH_SETUP && MATCH_SETUP.matchType==='SUBMISSION'){
            if (victim.hp !== undefined) victim.hp = 0;
            if (typeof announce === 'function') announce('TAP OUT', (attacker.opts&&attacker.opts.name)||'');
          } else if (victim.hp !== undefined) victim.hp = Math.max(0, victim.hp - 120);
        }
      }
    }, 20);
    meter._subTick = tick;

    // Escape tap
    const escapeBtn = document.getElementById('btnZone');
    let tapCount = 0;
    function onEscape(ev){
      if (!meter._subActive) return;
      tapCount++;
      const nPct = needlePos / trackW;
      const zonePct = zoneStart / trackW;
      const zoneEndPct = (zoneStart + zoneW) / trackW;
      if (nPct >= zonePct - 0.02 && nPct <= zoneEndPct + 0.02){
        escaped = true;
        clearInterval(tick);
        meter.classList.remove('active');
        meter._subActive = false;
        if (escapeBtn) escapeBtn.removeEventListener('mousedown', onEscape);
      }
    }
    if (escapeBtn) escapeBtn.addEventListener('mousedown', onEscape);
    if (escapeBtn) escapeBtn.addEventListener('touchstart', onEscape, {passive:true});
    // Also keypress Z to escape on desktop
    function onKeyEscape(e){ if(e.key.toLowerCase()==='z') onEscape(e); }
    window.addEventListener('keydown', onKeyEscape);
    meter._cleanEscape = ()=>{
      if(escapeBtn){ escapeBtn.removeEventListener('mousedown', onEscape); escapeBtn.removeEventListener('touchstart', onEscape); }
      window.removeEventListener('keydown', onKeyEscape);
    };
  };

  window.startPin = function(attacker, victim){
    const meter = document.getElementById('subMeter');
    const needle = document.getElementById('subNeedle');
    const zone = document.getElementById('subZone');
    const lbl = meter ? meter.querySelector('.sub-label') : null;
    const tapHint = meter ? meter.querySelector('.sub-tap') : null;
    if (!meter || !needle || !zone) return;
    if (meter._subActive) return;

    // THE PIN'S OWN NUMBERS. BANNON_PINS resolves which of the 38 catalogue pins this is (lateral
    // press / schoolboy / La Magistral / feet on the ropes...) and leaves the row here before
    // calling. Without it we fall back to a plain lateral press so every legacy caller still works.
    var PM = (window.__pinMods || { label:'PIN COVER', kick:1, speed:1, lift:1, hold:0, illegal:false, cocky:false });
    window.__pinMods = null;
    // MATCH RULES decide the count, the rope break and whether the referee polices anything at all.
    var PR = (window.BANNON_PINS && BANNON_PINS.rules()) || { pinfall:true, count:3, ropeBreak:true, zoneOnly:true, dq:true };
    var countTo = Math.max(1, PR.count || 3);

    meter._subActive = true;
    meter.classList.add('active');
    meter._pinMods = PM; meter._pinRules = PR;

    if (lbl) lbl.textContent = String(PM.label || 'PIN COVER').toUpperCase();
    if (tapHint) {
      if (victim.isPlayer) {
        tapHint.textContent = "TAP ZONE BUTTON IN GREEN ZONE TO KICK OUT!";
      } else {
        tapHint.textContent = "AI UNDER THE PIN COVER";
      }
    }

    attacker.state = 'pinCover';
    attacker.stateTime = 0;
    attacker._pinTarget = victim;
    
    victim.state = 'pinnedDown';
    victim.stateTime = 0;
    victim._pinBy = attacker;
    try{ window.__refPin={a:attacker, v:victim}; }catch(e){}   // BANNON_REF moves in to count

    const trackW = 256;
    const victimHpRatio = clamp(victim.hp / (victim.maxHp || 10000), 0, 1);
    
    // PM.kick is the pin's escape difficulty: >1 = easier to kick out of (a cocky one-foot cover is
    // 1.45, feet-on-the-ropes is 0.55). It scales the green window directly, which is the only place
    // "how hard is this pin to escape" can honestly live.
    const zoneW = Math.max(10, Math.min(96, (14 + 75 * victimHpRatio) * (PM.kick || 1)));
    const zoneStart = 20 + Math.random() * Math.max(1, trackW - zoneW - 40);
    
    zone.style.background = 'rgba(0, 255, 110, 0.75)';
    zone.style.borderColor = '#00ffaa';
    zone.style.boxShadow = '0 0 15px rgba(0,255,170,0.5)';
    zone.style.left = (zoneStart / trackW * 100) + '%';
    zone.style.width = (zoneW / trackW * 100) + '%';

    let needlePos = 0;
    let speedMult = 2.0 + 3.0 * (1.0 - victimHpRatio); 
    let vel = speedMult;
    let dir = 1;
    let escaped = false;
    let refCount = 0;
    let refTimer = 0;

    const tick = setInterval(()=>{
      if (!meter._subActive){ clearInterval(tick); return; }
      
      needlePos += vel * dir;
      if (needlePos >= trackW){ needlePos = trackW; dir = -1; }
      if (needlePos <= 0){ needlePos = 0; dir = 1; }
      needle.style.left = (needlePos / trackW * 100) + '%';
      
      // LoS-GATED COUNT (native bannon_referee.h law): the count only advances while the ref is
      // up AND has a clear sightline to the pinned shoulders — bumped/blocked ref = no count.
      var refSees = !window.BANNON_REF || BANNON_REF.canCount(victim);
      var _pnow = performance.now();                            // real-time count clock (CPU-load proof)
      var _pdt = Math.min(100, _pnow - (meter._pinLastT || _pnow)); meter._pinLastT = _pnow;
      if (refSees){ refTimer += (_pdt || 20); meter._losWarned = false; }
      else if (!meter._losWarned){ meter._losWarned = true; try{ if(typeof announce==='function') announce(window.BANNON_REF&&BANNON_REF.isDown()?'NO REFEREE':'REF CAN\'T SEE IT','the count is held'); }catch(e){} }

      // ILLEGAL PIN — feet on the ropes, a handful of tights. The numbers are the best in the file
      // and the referee IS the cost: if he can see it AND this match type enforces DQ, he waves it
      // off. In a hardcore or triple-threat rules set (dq:false) nobody is checking, and it stands.
      if (PM.illegal && refSees && PR.dq && !escaped && !meter._waved){
        meter._waved = true;
        if (Math.random() < 0.55){
          try{ if(typeof announce==='function') announce('THE REFEREE SEES IT!','the count is waved off'); }catch(e){}
          try{ if(window.BANNON_RULES && BANNON_RULES.accrue) BANNON_RULES.accrue('ILLEGAL_PIN', attacker); }catch(e){}
          escaped = true; endPin('stagger'); return;
        }
      }
      // ROPE BREAK — a hand on the bottom rope stops the count dead. PM.hold>0 pins (roll-ups) are
      // deliberately exempt: you are rolled up in the middle of the ring, there is nothing to grab.
      if (PR.ropeBreak && !PM.hold && !escaped && refCount >= 1){
        try{
          var _half = (typeof ARENA_HALF!=='undefined') ? ARENA_HALF : 3.6;
          if (Math.abs(victim.x) > _half - 0.32 || Math.abs(victim.z||0) > (_half*0.72) - 0.32){
            try{ if(typeof announce==='function') announce('ROPE BREAK!','the hand is on the rope'); }catch(e){}
            escaped = true; endPin('stagger'); return;
          }
        }catch(e){}
      }
      // ROLL-UP EXPIRY — a schoolboy is not a cover. It buys you a fast count and then it is over,
      // which is exactly why they are dramatic instead of dominant.
      if (PM.hold > 0 && !escaped){
        meter._holdT = (meter._holdT || 0) + (_pdt || 20);
        if (meter._holdT >= PM.hold * 1000){
          try{ if(typeof announce==='function') announce('KICKED FREE','the roll-up is broken'); }catch(e){}
          escaped = true; endPin('stagger'); return;
        }
      }

      // PM.speed scales the beat between counts: a roll-up's ~0.5 means the referee is already
      // sliding into position as you roll through, which is the whole point of a surprise pin.
      if (refTimer >= 1500 * (PM.speed || 1)) {
        refTimer = 0;
        refCount++;
        var _WORD = ['','ONE!','TWO!!','THREE!!!','FOUR!!!','FIVE!!!'];
        if (refCount < countTo) {
          if (typeof announce === 'function') announce('referee: ' + (_WORD[refCount] || (refCount + '!')), attacker.opts && attacker.opts.name || 'BANNON');
        }
        if (refCount === countTo - 1) {
          // NEAR FALL is the classic run-in beat: somebody dives in to break up the count at two.
          // BANNON_RULES.triggerRunIn had been written and never called by anything — this is its
          // first real trigger, and BANNON_INTERFERENCE turns the returned name into an actual body.
          try{ if(window.BANNON_INTERFERENCE) window.BANNON_INTERFERENCE.maybe('NEAR_FALL', victim, attacker); }catch(e){}
          try{ if(window.BANNON_RATING_CREDIT) window.BANNON_RATING_CREDIT('nearFall', 1); }catch(e){}
        }
        if (refCount >= countTo && !escaped) {
          victim.hp = 0;
          if (typeof announce === 'function') announce('referee: ' + (_WORD[countTo] || countTo) + ' PINNED!', attacker.opts && attacker.opts.name || 'BANNON');
          try{ if(window.BANNON_PINS) BANNON_PINS._fall(attacker, victim, PM); }catch(e){}
          endPin('down');
        }
      }

      if (!victim.isPlayer && !escaped) {
        const nPct = needlePos / trackW;
        const zPct = zoneStart / trackW;
        const zEndPct = (zoneStart + zoneW) / trackW;
        if (nPct >= zPct - 0.03 && nPct <= zEndPct + 0.03) {
          const hitChance = 0.015 + 0.12 * victimHpRatio; 
          if (Math.random() < hitChance) {
            triggerKickout();
          }
        }
      }
    }, 20);
    meter._subTick = tick;

    // ONE teardown for every way a pin can end — three count, kick-out, rope break, roll-up expiry
    // and a waved-off illegal cover. Four call sites used to each unwind the state by hand, which is
    // how you end up with a fighter stuck in 'pinCover' forever after an edge case.
    function endPin(victimState){
      if (!meter._subActive) return;
      clearInterval(tick);
      meter.classList.remove('active');
      meter._subActive = false;
      meter._holdT = 0; meter._waved = false;
      if (meter._cleanEscape) meter._cleanEscape();
      attacker.state = 'idle';
      attacker.stateTime = 0;
      attacker._pinTarget = null;
      victim.state = victimState || 'stagger';
      victim.stateTime = 0;
      victim._pinBy = null;
      try{ window.__refPin = null; }catch(e){}
      try{ if(window.BANNON_PINS) BANNON_PINS._ended(attacker, victim); }catch(e){}
    }

    function triggerKickout(){
      if (!meter._subActive) return;

      const nPct = needlePos / trackW;
      const zonePct = zoneStart / trackW;
      const zoneEndPct = (zoneStart + zoneW) / trackW;

      if (nPct >= zonePct - 0.02 && nPct <= zoneEndPct + 0.02){
        escaped = true;
        endPin('stagger');
        if (typeof spawnMatDust === 'function') spawnMatDust(victim.x, victim.z, 2.5);
      } else {
        zone.style.background = 'rgba(230, 20, 20, 0.8)';
        setTimeout(() => {
          if (meter._subActive) zone.style.background = 'rgba(0, 255, 110, 0.75)';
        }, 150);
      }
    }

    const escapeBtn = document.getElementById('btnZone');
    function onEscape(ev){
      if (victim.isPlayer) {
        triggerKickout();
      }
    }
    if (escapeBtn) escapeBtn.addEventListener('mousedown', onEscape);
    if (escapeBtn) escapeBtn.addEventListener('touchstart', onEscape, {passive:true});
    
    function onKeyEscape(e){ 
      if(e.key.toLowerCase()==='z' || e.key.toLowerCase()==='tab' || e.key.toLowerCase()==='e') {
        onEscape(e); 
      }
    }
    window.addEventListener('keydown', onKeyEscape);
    
    meter._cleanEscape = ()=>{
      if(escapeBtn){ 
        escapeBtn.removeEventListener('mousedown', onEscape); 
        escapeBtn.removeEventListener('touchstart', onEscape); 
      }
      window.removeEventListener('keydown', onKeyEscape);
      zone.style.background = 'rgba(255,215,0,0.35)';
      zone.style.borderColor = 'var(--gold)';
      zone.style.boxShadow = 'none';
    };
  };

  // ============================================================================
  // v77 KEYBOARD — ZONE key (Tab) maps to ZONE button; also V=submission, P=pin
  // ============================================================================

  // top buttons
  document.getElementById('pauseBtn').addEventListener('click', ()=>{ if(gameState==='fight') pauseGame(); else if(gameState==='pause') resumeGame(); });
  document.getElementById('movesBtn').addEventListener('click', openCreator);

  // ── SESSION PERSISTENCE: save menu selections + round scores on every change ──────────────────
  // Restores automatically every time the file is opened — no manual save needed.
  const MATCH_KEY = 'BANNON_matchState_v73';
  const MATCH_ACTIVE_KEY = 'BANNON_matchActive_v1';

  function saveMatchState(){
    try{ localStorage.setItem(MATCH_KEY, JSON.stringify({
      arenaIdx, difficulty, opponentIdx: (typeof opponentIdx!=='undefined'?opponentIdx:0),
      p1Rounds: (typeof p1Rounds!=='undefined'?p1Rounds:0),
      p2Rounds: (typeof p2Rounds!=='undefined'?p2Rounds:0),
      currentRound: (typeof currentRound!=='undefined'?currentRound:1),
      // builder panel values (grapples, strikes, dives, styles) already saved by their own handlers
    })); }catch(e){}
  }

  function saveActiveFightState() {
    if (gameState !== 'fight' || !fighters || fighters.length < 2) return;
    try {
      localStorage.setItem(MATCH_ACTIVE_KEY, JSON.stringify({
        inFight: true,
        arenaIdx,
        difficulty,
        opponentIdx,
        currentRound,
        p1Rounds,
        p2Rounds,
        roundTimer,
        p1: {
          hp: fighters[0].hp,
          stamina: fighters[0].stamina,
          hpPerm: fighters[0].hpPerm,
          x: fighters[0].x,
          z: fighters[0].z
        },
        p2: {
          hp: fighters[1].hp,
          stamina: fighters[1].stamina,
          hpPerm: fighters[1].hpPerm,
          x: fighters[1].x,
          z: fighters[1].z
        }
      }));
    } catch(e) {}
  }

  function clearActiveFightState() {
    try {
      localStorage.removeItem(MATCH_ACTIVE_KEY);
    } catch(e) {}
  }

  function restoreActiveFightState() {
    try {
      const s = JSON.parse(localStorage.getItem(MATCH_ACTIVE_KEY) || 'null');
      if (s && s.inFight && s.opponentIdx != null && typeof OPPONENTS !== 'undefined' && OPPONENTS[s.opponentIdx]) {
        console.log('%c[v103 SYSTEM] Active Fight Restored: Resuming match progress seamlessly...', 'color:#00ffcc; font-weight:bold;');
        opponentIdx = s.opponentIdx;
        difficulty = s.difficulty !== undefined ? s.difficulty : difficulty;
        arenaIdx = s.arenaIdx !== undefined ? s.arenaIdx : arenaIdx;
        buildArena();
        
        for (const f of fighters) {
          scene.remove(f.root);
          scene.remove(f.shadow);
          if (f.model) { try { scene.remove(f.model); } catch(e){} }
        }
        fighters = [];
        
        const p1 = new Fighter(true, { col:0xcc3311, accent:0xffaa00, skin:0xd9a066, name:'BANNON' });
        const opp = OPPONENTS[opponentIdx];
        const p2 = new Fighter(false, { col:opp.col, accent:opp.accent, skin:opp.skin, name:opp.name, style:opp.style });
        fighters = [p1, p2];
        
        if (typeof applyCharModels==='function') applyCharModels();   // LOAD GATE: the resume path asked only for per-side chosen models — BANNON came back procedural. Character models first, as in startFight.
        if (typeof applyChosenModels==='function') applyChosenModels();
        comboCount = 0;
        updateCombo();
        
        currentRound = s.currentRound || 1;
        p1Rounds = s.p1Rounds || 0;
        p2Rounds = s.p2Rounds || 0;
        roundEnding = false;
        updateRoundPips();
        
        const on = document.getElementById('p2-name'); if (on) on.textContent = opp.name;
        const os = document.getElementById('p2-style'); if (os) os.textContent = opp.style;
        
        gameState = 'fight';
        hideAll();
        startRound();
        
        if (s.roundTimer) {
          roundTimer = s.roundTimer;
          const tEl = document.getElementById('timer');
          if (tEl) tEl.textContent = roundTimer;
        }
        
        if (s.p1 && fighters[0]) {
          fighters[0].hp = s.p1.hp;
          fighters[0].stamina = s.p1.stamina;
          fighters[0].hpPerm = s.p1.hpPerm || 0;
          fighters[0].x = s.p1.x;
          fighters[0].z = s.p1.z;
          fighters[0].root.position.set(s.p1.x, RING.floorY, s.p1.z);
        }
        if (s.p2 && fighters[1]) {
          fighters[1].hp = s.p2.hp;
          fighters[1].stamina = s.p2.stamina;
          fighters[1].hpPerm = s.p2.hpPerm || 0;
          fighters[1].x = s.p2.x;
          fighters[1].z = s.p2.z;
          fighters[1].root.position.set(s.p2.x, RING.floorY, s.p2.z);
        }
      }
    } catch(e) {
      console.warn('[v103 SYSTEM] Restore match state warning:', e);
    }
  }

  function loadMatchState(){
    try{ const s=JSON.parse(localStorage.getItem(MATCH_KEY)||'null'); if(!s) return;
      if(s.arenaIdx!=null){ arenaIdx=s.arenaIdx%ARENAS.length;
        const an=document.getElementById('arenaName'); if(an) an.textContent=ARENAS[arenaIdx]; buildArena(); }
      if(s.difficulty!=null){ difficulty=s.difficulty%3;
        const dn=document.getElementById('diffName'); if(dn) dn.textContent=(typeof DIFF_NAMES!=='undefined'?DIFF_NAMES[difficulty]:difficulty); }
      if(s.opponentIdx!=null && typeof OPPONENTS!=='undefined'){ window.__restoredOppIdx=s.opponentIdx%OPPONENTS.length;
        if(typeof opponentIdx!=='undefined') opponentIdx=window.__restoredOppIdx;
        const on=document.getElementById('oppName'); if(on&&OPPONENTS[s.opponentIdx%OPPONENTS.length]) on.textContent=OPPONENTS[s.opponentIdx%OPPONENTS.length].name; }
    }catch(e){}
  }
  // Auto-save when page hides (switch app, close tab, phone screen-off) — catches all close paths
  document.addEventListener('visibilitychange', ()=>{ if(document.hidden) { saveMatchState(); saveActiveFightState(); } });
  window.addEventListener('pagehide', ()=>{ saveMatchState(); saveActiveFightState(); });   // iOS Safari beforeunload doesn't fire; pagehide does
  window.addEventListener('beforeunload', ()=>{ saveMatchState(); saveActiveFightState(); });
  // Restore on startup
  loadMatchState();
  // ── HOOK MENU BUTTONS TO ALSO SAVE ────────────────────────────────────────────────────────────
  // menu buttons
  // RACE FIX: NEVER start a match before the character-select screen is defined + its roster is
  // populated. The old wiring fired startFight() directly (or as a fallback), which — when the
  // char-select module or ROSTER_ALL hadn't loaded yet — dropped you STRAIGHT INTO A MATCH and
  // skipped selection (or forced a back-and-retry to populate). This waits (up to ~6s) for readiness.
  window.openSelectWhenReady = function(tries){ tries=tries||0;
    var rosterReady=false; try{ rosterReady=(window.ROSTER_ALL && window.ROSTER_ALL().length>0); }catch(e){}
    if(typeof window.openCharacterSelect==='function' && rosterReady){ window.openCharacterSelect(); return; }
    if(tries>60){ if(typeof window.openCharacterSelect==='function'){ window.openCharacterSelect(); } return; }  // give up gracefully -> open anyway (no auto-match)
    setTimeout(function(){ window.openSelectWhenReady(tries+1); }, 100);
  };
  document.getElementById('btnFight').addEventListener('click', function(){ window.openSelectWhenReady(); });
  // ---- PLAY MODES submenu (MDickie-style: the actual game modes, split from creation/edit) ----
  (function(){
    const pm=document.getElementById('playMenu'), mm=document.getElementById('mainMenu');
    const _w=(id,fn)=>{ const b=document.getElementById(id); if(b) b.addEventListener('click', fn); };
    _w('btnPlay', ()=>{ if(pm) pm.classList.remove('hidden'); });
    _w('pmBack',  ()=>{ if(pm) pm.classList.add('hidden'); });
    _w('pmExhibition', ()=>{ if(pm)pm.classList.add('hidden'); window.openSelectWhenReady(); });   // wait for select — never auto-drop into a match
    _w('pmUniverse', ()=>{ if(pm)pm.classList.add('hidden'); if(window.openUniverse) window.openUniverse(); });
    // CAREER used to open a READ-ONLY TAB. Wrestling Empire's career is not a status page — it is
    // one wrestler living the days between shows, which is exactly what BANNON_LIFE already runs and
    // what nothing outside God Within ever started. BANNON_SEASON.career() enters that world as your
    // wrestler with the contract live and the diary carrying your bookings. The tab stays as the
    // fallback so the button is never dead if the module has not armed yet.
    _w('pmCareer', ()=>{ if(pm)pm.classList.add('hidden'); try{ window.CAREER_ME=window.CAREER_ME||'BANNON'; }catch(e){}
      if(window.BANNON_SEASON && window.BANNON_SEASON.career){ window.BANNON_SEASON.career(); return; }
      if(window.openUniverse){ window.openUniverse(); try{ document.querySelector('#uniTabs .uni-tab[data-tab="career"]').click(); }catch(e){} } });
    _w('pmFreeRoam', ()=>{ if(pm)pm.classList.add('hidden');
      if(window.BANNON_SEASON && window.BANNON_SEASON.freeRoam){ window.BANNON_SEASON.freeRoam(); return; }
      if(window.BANNON_GODWITHIN && window.BANNON_GODWITHIN.start) window.BANNON_GODWITHIN.start(); });
    _w('pmTraining', ()=>{ if(pm)pm.classList.add('hidden'); if(window.openUniverse){ window.openUniverse(); try{ document.querySelector('#uniTabs .uni-tab[data-tab="training"]').click(); }catch(e){} } });
    const _uniTab=(t)=>{ if(pm)pm.classList.add('hidden'); if(window.openUniverse){ window.openUniverse(); try{ document.querySelector('#uniTabs .uni-tab[data-tab="'+t+'"]').click(); }catch(e){} } };
    _w('pmPromotionsView', ()=>_uniTab('promotions'));
    _w('pmRoster', ()=>_uniTab('roster'));
    _w('pmHof', ()=>_uniTab('hof'));
    _w('pmGodWithin', ()=>{ if(pm)pm.classList.add('hidden'); if(window.BANNON_GODWITHIN && window.BANNON_GODWITHIN.start) window.BANNON_GODWITHIN.start(); else (window.toast||alert)('God Within roam mode loading…'); });
  })();
  // MAIN-MENU CREATION HUB (3×3): each tile opens its subsystem overlay. All null-guarded so a layout
  // change never throws. Moved here from the pause menu (they are not pause-appropriate).
  const _wire=(id,fn)=>{ const el=document.getElementById(id); if(el&&fn) el.addEventListener('click',fn); };
  _wire('btnHubSuperstar', typeof openModelLab==='function'?openModelLab:null);   // create-a-wrestler / CAW morph lives in the model lab
  _wire('btnHubMoves',     typeof openCreator==='function'?openCreator:null);     // MOVE FORGE
  _wire('btnHubModels',    typeof openModelLab==='function'?openModelLab:null);   // fighter model import/select
  _wire('btnHubTune',      typeof openTuneLab==='function'?openTuneLab:null);     // CREATIVE CONTROL
  _wire('btnHubArena',     ()=>{ 
    if (window.BANNON_ENVIRONMENTS) {
      let envs = window.BANNON_ENVIRONMENTS.ENVS;
      let cur = envs.findIndex(e => e.id === window.CURRENT_ENV);
      let nx = envs[(cur+1)%envs.length];
      window.CURRENT_ENV = nx.id;
      (window.toast||function(){})('Environment: ' + nx.name);
      if(window.buildArena) buildArena();
    } else {
      arenaIdx=(arenaIdx+1)%ARENAS.length; const an=document.getElementById('arenaName'); if(an)an.textContent=ARENAS[arenaIdx]; buildArena(); saveMatchState();
    }
  });
  _wire('btnHubArenaEd',   ()=>{ try{ const names=Object.keys(window.ARENA_PRESETS||{BANNON:1}); const cur=names.indexOf(window.ARENA_PRESET); const nx=names[(cur+1)%names.length]; if(window.setArenaPreset) window.setArenaPreset(nx); (window.toast||function(m){})('Arena: '+nx); const an=document.getElementById('arenaName'); if(an)an.textContent=nx; }catch(e){} });
  _wire('btnHubEntrance',  ()=>{ try{ if(window.BANNON_ENTRANCE_EDITOR) window.BANNON_ENTRANCE_EDITOR.open((window.MATCH_SETUP&&window.MATCH_SETUP.p1Name)||'BANNON'); }catch(e){} });
  // JUKEBOX controls (main menu music bar)
  _wire('btnMusicToggle',  ()=>{ const J=window.BANNON_JUKEBOX; if(!J) return; J.unlock(); const v=J.getVolume(); if(v>0){ J._mv=v; J.setVolume(0); const b=document.getElementById('btnMusicToggle'); if(b)b.textContent='♪ MUTED'; } else { J.setVolume(J._mv||0.55); J.menu(); const b=document.getElementById('btnMusicToggle'); if(b)b.textContent='♪ MUSIC'; } });
  _wire('btnMusicNext',    ()=>{ const J=window.BANNON_JUKEBOX; if(!J) return; J.unlock(); (J.next?J.next():J.menu()); });
  _wire('btnMatchMusic',   ()=>{ const J=window.BANNON_JUKEBOX; if(!J||!J.setMatchMusic) return; const on=J.setMatchMusic(!J.getMatchMusic());
    const b=document.getElementById('btnMatchMusic'); if(b) b.textContent='🎵 MATCH MUSIC: '+(on?'ON':'OFF');
    try{ if(window.BANNON_SETTINGS_MENU){ window.BANNON_SETTINGS_MENU.get().matchMusic=on; window.BANNON_SETTINGS_MENU.save(); } }catch(e){} });
  // reflect persisted state on the button at load
  try{ const _b=document.getElementById('btnMatchMusic'); const _J=window.BANNON_JUKEBOX; if(_b&&_J&&_J.getMatchMusic) _b.textContent='🎵 MATCH MUSIC: '+(_J.getMatchMusic()?'ON':'OFF'); }catch(e){}
  _wire('btnTrackMgr', ()=>{ try{ if(window.BANNON_JUKEBOX&&window.BANNON_JUKEBOX.openManager) window.BANNON_JUKEBOX.openManager(); }catch(e){} });
  _wire('btnMusicAdd',     ()=>{ const J=window.BANNON_JUKEBOX; if(J) J.addTrackPrompt(['menu','match']); });
  document.getElementById('btnArena').addEventListener('click', ()=>{ 
    if (window.BANNON_ENVIRONMENTS) {
      let envs = window.BANNON_ENVIRONMENTS.ENVS;
      let cur = envs.findIndex(e => e.id === window.CURRENT_ENV);
      let nx = envs[(cur+1)%envs.length];
      window.CURRENT_ENV = nx.id;
      document.getElementById('arenaName').textContent = nx.name.toUpperCase();
      if(window.buildArena) buildArena();
      saveMatchState();
    } else {
      arenaIdx=(arenaIdx+1)%ARENAS.length; document.getElementById('arenaName').textContent=ARENAS[arenaIdx]; buildArena(); saveMatchState(); 
    }
  });
  document.getElementById('btnDiff').addEventListener('click', ()=>{ difficulty=(difficulty+1)%3; document.getElementById('diffName').textContent=DIFF_NAMES[difficulty]; saveMatchState(); });
  document.getElementById('btnOpp').addEventListener('click', ()=>{ opponentIdx=(opponentIdx+1)%OPPONENTS.length; document.getElementById('oppName').textContent=OPPONENTS[opponentIdx].name; saveMatchState(); });

  document.getElementById('btnResume').addEventListener('click', resumeGame);
  document.getElementById('btnRematch').addEventListener('click', startFight);
  // (MOVE CREATOR / FIGHTER MODELS / CREATIVE CONTROL removed from the pause menu — now on the main
  // menu's CREATION SUITE hub. Guards below keep any lingering references safe.)
  _wire('btnPauseMoves',  typeof openCreator==='function'?openCreator:null);
  _wire('btnPauseModels', typeof openModelLab==='function'?openModelLab:null);
  _wire('btnPauseTune',   typeof openTuneLab==='function'?openTuneLab:null);

  const camBtn = document.getElementById('btnPauseCam');
  if (camBtn) {
    camBtn.innerHTML = 'CAMERA: ' + (CAM_CFG.mode === 'action' ? 'LURCHING' : 'BROADCAST') + ' <span class="arrow">▶</span>';
    camBtn.addEventListener('click', () => {
      CAM_CFG.mode = (CAM_CFG.mode === 'action') ? 'broadcast' : 'action';
      camBtn.innerHTML = 'CAMERA: ' + (CAM_CFG.mode === 'action' ? 'LURCHING' : 'BROADCAST') + ' <span class="arrow">▶</span>';
      saveTune();
    });
  }

  document.getElementById('btnDoneModels').addEventListener('click', closeModelLab);
  document.getElementById('modelClose').addEventListener('click', closeModelLab);
  document.querySelectorAll('#modelCharPick .opt-chip').forEach(chip=>chip.addEventListener('click',()=>{
    document.querySelectorAll('#modelCharPick .opt-chip').forEach(c=>c.classList.remove('selected'));
    chip.classList.add('selected'); modelSel=chip.dataset.v; refreshModelUI();
  }));
  document.getElementById('modelLoadCustom').addEventListener('click', ()=>loadFighterModel(modelSel, document.getElementById('modelUrlCustom').value));
  document.querySelectorAll('#opt-modelbind .opt-chip').forEach(chip=>chip.addEventListener('click',()=>{
    document.querySelectorAll('#opt-modelbind .opt-chip').forEach(c=>c.classList.remove('selected'));
    chip.classList.add('selected'); modelCfg.animate = (chip.dataset.v==='on');
  }));
  const _sizeSlider=document.getElementById('modelSizeSlider');
  if(_sizeSlider) _sizeSlider.addEventListener('input',()=>{ MODEL_CFG.userScale=parseFloat(_sizeSlider.value)||1; const el=document.getElementById('modelSizeVal'); if(el) el.textContent=MODEL_CFG.userScale.toFixed(2)+'\u00d7'; saveTune(); });
  let _fileSlot='fighter';
  document.querySelectorAll('#opt-fileslot .opt-chip').forEach(chip=>chip.addEventListener('click',()=>{ document.querySelectorAll('#opt-fileslot .opt-chip').forEach(c=>c.classList.remove('selected')); chip.classList.add('selected'); _fileSlot=chip.dataset.slot; }));
  const _mf=document.getElementById('modelFile');
  if(_mf) _mf.addEventListener('change',(e)=>{ const file=e.target.files&&e.target.files[0]; if(!file) return; setModelStatus(modelSel,'Loading '+file.name+'...'); const rd=new FileReader();
    var _isFbx=/\.fbx$/i.test(file.name);
    rd.onload=()=>{ try{
      if(_isFbx){
        // FBX (Mixamo / Blender export): FBXLoader.parse returns a Group synchronously; wrap as {scene}
        // so the shared bind path runs (real bones -> skinned path; else the named-part/chunk auto-rig).
        if(typeof THREE==='undefined' || !THREE.FBXLoader){ setModelStatus(modelSel,'\u26a0 FBX loader still initializing (or blocked) \u2014 try again in a moment, or export .glb.'); return; }
        var _fobj; try{ _fobj=new THREE.FBXLoader().parse(rd.result,''); }catch(err){ setModelStatus(modelSel,'Could not parse '+file.name+' ('+err.message+')'); return; }
        var _nf=file.name.replace(/\.fbx$/i,'');
        try{ _bindFighterGltf(modelSel,'idb:'+_nf, _nf, {scene:_fobj}); if(typeof BLIB!=='undefined'){ try{ BLIB.saveImported(_nf, rd.result.slice(0)); }catch(_e){} } if(window.__importAsTemplate)window.__importAsTemplate(modelSel,_nf); setModelStatus(modelSel,'Loaded '+file.name+' \u2014 use the size slider'); }catch(err){ setModelStatus(modelSel,'Bind failed: '+err.message); }
        return;
      }
      const loader=new THREE.GLTFLoader(); loader.parse(rd.result,'',(gltf)=>{
        if(_fileSlot==='ring'){ try{ loadCustomRing(gltf); setModelStatus(modelSel,'Ring loaded: '+file.name); }catch(err){ setModelStatus(modelSel,'Ring load failed'); } }
        else { try{ var _nm=file.name.replace(/\.(glb|gltf)$/i,''); _bindFighterGltf(modelSel,'idb:'+_nm, _nm, gltf); if(typeof BLIB!=='undefined'){ try{ BLIB.saveImported(_nm, rd.result.slice(0)); }catch(_e){} } if(window.__importAsTemplate)window.__importAsTemplate(modelSel,_nm); setModelStatus(modelSel,'Loaded '+file.name+' \u2014 use the size slider'); }catch(err){ setModelStatus(modelSel,'Bind failed: '+err.message); } }
      },(err)=>setModelStatus(modelSel,'Could not parse '+file.name)); }catch(err){ setModelStatus(modelSel,'Load error'); } };
    rd.readAsArrayBuffer(file); });
  document.getElementById('btnToMain').addEventListener('click', ()=>{ gameState='menu'; if(roundTimerInterval)clearInterval(roundTimerInterval); if(typeof clearActiveFightState==='function') clearActiveFightState(); show('mainMenu'); });
  // PAUSE > TOOLS — open the creation/dev panels that used to float on the match HUD. Reveal them
  // (drop match-live) then trigger the existing toggle so the real panel opens on top of the pause menu.
  (function(){ const _pt=(fn)=>{ try{ document.body.classList.remove('match-live'); }catch(e){} try{ fn(); }catch(e){} };
    const _b=(id,fn)=>{ const el=document.getElementById(id); if(el) el.addEventListener('click', ()=>_pt(fn)); };
    _b('btnPauseMoves', ()=>document.getElementById('moveLibToggle') && document.getElementById('moveLibToggle').click());
    _b('btnPauseAnims', ()=>document.getElementById('fbxImpToggle') && document.getElementById('fbxImpToggle').click());
    _b('btnPauseTune',  ()=>{ const bp=document.getElementById('bphysPanel'); const t=bp&&bp.querySelector('button'); if(t) t.click(); });
    _b('btnPauseMocap', ()=>document.getElementById('mcStudioBtn') && document.getElementById('mcStudioBtn').click());
    _b('btnPauseFreecam', ()=>{ if(window.freecamToggle) window.freecamToggle(); });
  })();
  document.getElementById('btnRematch2').addEventListener('click', startFight);
  document.getElementById('btnMainFromWin').addEventListener('click', ()=>{ gameState='menu'; if(typeof clearActiveFightState==='function') clearActiveFightState(); show('mainMenu'); });

  // creator wiring
  wireOptGroup('opt-category','category');
  wireOptGroup('opt-position','position');
  wireOptGroup('opt-gpos','gpos');
  wireOptGroup('opt-limb','limb');
  wireOptGroup('opt-traj','traj');
  wireOptGroup('opt-height','height');
  wireOptGroup('opt-style','style');
  wireOptGroup('opt-follow','follow');
  const slP=document.getElementById('sl-power'), slS=document.getElementById('sl-speed'), slSt=document.getElementById('sl-stamina');
  slP.addEventListener('input',()=>document.getElementById('powerVal').textContent=slP.value);
  slS.addEventListener('input',()=>document.getElementById('speedVal').textContent=slS.value);
  if (slSt) slSt.addEventListener('input',()=>document.getElementById('staminaVal').textContent=slSt.value);
  document.getElementById('btnAddMove').addEventListener('click', ()=>{
    const name=(document.getElementById('moveName').value||'CUSTOM').toUpperCase().slice(0,22);
    getMoves(creatorTarget).push({ name, cat:creatorSel.category, position:creatorSel.position, gpos:creatorSel.gpos, limb:creatorSel.limb, traj:creatorSel.traj,
      height:creatorSel.height, power:+slP.value, speed:+slS.value, staminaCost:slSt?+slSt.value:14, style:creatorSel.style, follow:creatorSel.follow, clip:(window.studioMoveClip||null) });
    renderMoveList();
    document.getElementById('moveName').value='NEW '+creatorSel.category;
  });
  function closeCreator(){
    if (gameState==='pause_creator'){ gameState='pause'; show('pauseMenu'); }
    else { gameState='menu'; show('mainMenu'); }
  }
  document.getElementById('btnDoneCreator').addEventListener('click', closeCreator);
  document.getElementById('creatorClose').addEventListener('click', closeCreator);

  // resize
  window.addEventListener('resize', ()=>{
    camera.aspect=window.innerWidth/window.innerHeight; camera.updateProjectionMatrix();
    renderer.setSize(window.innerWidth, window.innerHeight);
    const fc=document.getElementById('fxCanvas'); fc.width=window.innerWidth; fc.height=window.innerHeight;
  });
}

// ============================================================================
// INIT
// ============================================================================
function init(){
  buildScene();
  initCamVecs();
  if(typeof loadTune==='function') loadTune();
  initChrom();
  setupInput();
  // build idle fighters for menu backdrop
  fighters = [
    new Fighter(true, { col:0xcc3311, accent:0xffaa00, skin:0xd9a066, name:'BANNON' }),
    new Fighter(false, { col:OPPONENTS[0].col, accent:OPPONENTS[0].accent, skin:OPPONENTS[0].skin, name:OPPONENTS[0].name, style:OPPONENTS[0].style })
  ];
  // LOAD GATE (2026-11-19): the menu pair are real wrestlers, not mannequins. Before this, init()
  // NEVER asked for their GLBs, so the first thing on screen at boot was two procedural bodies —
  // and the select screen's first request only started when the player opened it. Asking here makes
  // the menu pair the boot preload: by the time the select screen opens, BANNON + VIPER are parsed
  // and cached, and the preview binds from the cache in milliseconds.
  try{ if(typeof applyCharModels==='function') applyCharModels(); }catch(e){}
  try{ if(typeof applyChosenModels==='function') applyChosenModels(); }catch(e){}
  show('mainMenu');
  if (typeof restoreActiveFightState === 'function') {
    restoreActiveFightState();
  }
  
// ============================================================================
// AAA PHYSICS ENHANCEMENT MODULE — SOVEREIGN ENGINE v2.0
// Forklift+Twist on EVERY grapple · Midair Yaw · Weight Impulse · Joint Limits
// ============================================================================

// ---- WEIGHT IMPULSE CONFIG ----
const AAA = {
  // Impact weight — how much mass drives through on connect
  heavyImpulse: 1.35,      // torso mass multiplier (> 1 = heavier feel)
  pistonKick: 0.9,         // rear-leg drive scalar on every power move
  
  // Universal forklift twist — fires on every grapple carry update
  forkliftTwist: true,
  twistTorque: 1.8,        // yaw angular impulse per second during carry
  twistDecay: 0.82,        // rotational damping per frame
  
  // Midair yaw control — active during any dive/perch state
  midairYaw: true,
  midairYawRate: 3.5,      // rad/s player-controlled yaw while airborne
  midairYawDecay: 0.88,
  
  // Joint stability (prevents self-clipping)
  jointDamp: 0.78,         // velocity damping for limb joints in verlet
  spineStiff: 1.25,        // spine stiffness multiplier
  
  // Camera drama
  slamShakeBoost: 1.4,     // extra cam shake on heavy slams
};

// Per-fighter runtime state for AAA physics
const _aaaState = new WeakMap();
function aaaGet(f) {
  if (!_aaaState.has(f)) {
    _aaaState.set(f, {
      twistVel: 0,     // current twist angular velocity
      yawVel: 0,       // midair yaw velocity
      pistonPhase: 0,  // leg piston oscillation
    });
  }
  return _aaaState.get(f);
}

// ---- FORKLIFT TWIST injection ----
// Patch into Fighter grapple carry update
const _origGrappleCarry = Fighter.prototype.updateGrappleCarry;
if (typeof _origGrappleCarry === 'function') {
  Fighter.prototype.updateGrappleCarry = function(dt) {
    _origGrappleCarry.call(this, dt);
    if (AAA.forkliftTwist && this.grappling && this.grappleStage >= 2) {
      const s = aaaGet(this);
      // Apply twist torque driven by crane stick input
      const twistIn = (this.isPlayer ? (joy2.x || 0) : (Math.random()-0.5)*0.3);
      s.twistVel += twistIn * AAA.twistTorque * dt;
      s.twistVel *= AAA.twistDecay;
      this.craneTwist = (this.craneTwist || 0) + s.twistVel * dt;
    }
  };
}

// ---- MIDAIR YAW injection ----
const _origUpdateAerial = Fighter.prototype.updateAerial;
if (typeof _origUpdateAerial === 'function') {
  Fighter.prototype.updateAerial = function(dt) {
    _origUpdateAerial.call(this, dt);
    if (AAA.midairYaw && (this.state === 'dive' || this.state === 'perch')) {
      const s = aaaGet(this);
      if (this.isPlayer) {
        // Player steers yaw with left stick x during aerial
        const steerX = (typeof keys !== 'undefined') ? 
          ((keys['ArrowLeft']||keys['KeyA']) ? -1 : (keys['ArrowRight']||keys['KeyD']) ? 1 : 0) : 0;
        s.yawVel += steerX * AAA.midairYawRate * dt;
      }
      s.yawVel *= AAA.midairYawDecay;
      this.facing = (this.facing || 0) + s.yawVel * dt;
      // Also boost spin during dive based on yaw
      if (this.state === 'dive' && Math.abs(s.yawVel) > 0.5) {
        this.spinVel = (this.spinVel || 0) + s.yawVel * 2.0 * dt;
      }
    }
  };
}

// ---- WEIGHT IMPULSE on hit ----
// Patch applyDamage to add piston-driven weight
const _origApplyDamage = (typeof applyDamage === 'function') ? applyDamage : null;
// We override at call sites via the verlet/knockback system instead:

// ---- JOINT STABILITY — patch verlet step ----
// Apply joint damping after each verlet integration to prevent self-clipping
const _origVerletStep = Fighter.prototype.stepVerlet;
if (typeof _origVerletStep === 'function') {
  Fighter.prototype.stepVerlet = function(dt) {
    _origVerletStep.call(this, dt);
    if (this.ragdoll && this.V) {
      // Damp limb velocities to prevent self-penetration jitter
      const damp = Math.pow(AAA.jointDamp, dt * 60);
      for (const [name, p] of Object.entries(this.V)) {
        if (!p || typeof p.vel === 'undefined') continue;
        // Extremities get more damping (hands, feet)
        const isExtrem = /ha[LR]|ft[LR]/.test(name);
        const d = isExtrem ? damp * 0.85 : damp;
        if (p.vel) { p.vel.x *= d; p.vel.y *= d; p.vel.z *= d; }
      }
      // Spine stiffness boost — pull chest toward natural alignment
      if (this.V.chest && this.V.pelvis) {
        const spring = AAA.spineStiff * dt * 12;
        const nat = { x: this.V.pelvis.pos.x + this.dir * 0.02,
                      y: this.V.pelvis.pos.y + 0.38,
                      z: this.V.pelvis.pos.z };
        this.V.chest.pos.x += (nat.x - this.V.chest.pos.x) * spring * 0.15;
      }
    }
  };
}

// ---- PISTON DRIVE on every strike ----
// Boost rear-leg impulse when attack lands
const _origTriggerHitStop = (typeof triggerHitStop === 'function') ? triggerHitStop : null;
if (_origTriggerHitStop) {
  // wrap to boost cam shake on heavy slams
  window._aaaTriggerHitStop = triggerHitStop;
  triggerHitStop = function(dur, isPowerMove) {
    _aaaTriggerHitStop(dur);
    if (isPowerMove) {
      camShake = Math.max(camShake, 0.6 * AAA.slamShakeBoost);
    }
  };
}

// ---- UNIVERSAL GRAPPLE: airborne gyro on the APEX joystick ----
// v151: this used to ALSO re-drive craneLift/craneTwist from joy2 during grapples (grappleStage>=2),
// duplicating the base readPlayerInput forklift handler AND Fighter.prototype.updateGrappleCarry's
// twistVel injection below — same WeakMap accumulator (aaaGet(p).twistVel) getting incremented by
// BOTH this wrapper and updateGrappleCarry every frame but decayed only once, plus craneLift being
// stepped twice per frame from two different formulas. That's what made the forklift/crane stick
// feel oversensitive/erratic ("doesn't work correctly"). Removed the duplicate grapple branch —
// the base handler (readPlayerInput's own grappleStage>=2 block) and updateGrappleCarry already
// own craneLift/craneTwist exclusively.
const _origReadPlayerInput = (typeof readPlayerInput === 'function') ? readPlayerInput : null;
if (_origReadPlayerInput) {
  readPlayerInput = function(dt) {
    _origReadPlayerInput(dt);
    const p = fighters && fighters[0];
    if (!p) return;
    if (p.airLift > 0.1 || (p.root && p.root.position.y > RING.floorY + 0.1)) {
      // Airborne Gyro on APEX Joystick
      if (joy2) {
        if (Math.abs(joy2.y) > 0.1) p._airPitch = (p._airPitch||0) - joy2.y * 2.8 * dt; // Pitch
        if (Math.abs(joy2.x) > 0.1) p.spin = (p.spin||0) + joy2.x * 2.8 * dt; // Roll/Spin
      }
    }
  };
}

// ---- ANNOUNCE AAA MODE ----
console.log('%c✅ SOVEREIGN AAA Physics v2.0 — Forklift·Twist·Midair·JointStability', 
  'color:#00ff88;font-size:14px;font-weight:bold;background:#111;padding:4px 8px');
// ============================================================================
// END AAA PHYSICS ENHANCEMENT
// ============================================================================

if (window.BANNON_LOAD_ARENA_ASSETS) { window.BANNON_LOAD_ARENA_ASSETS(); }
if (window.BANNON_LOAD_CHARACTER_ASSETS) { window.BANNON_LOAD_CHARACTER_ASSETS(); }
if (window.__v121Optimizer) {}

requestAnimationFrame(loop);
}
init();

// v97 FIX: auto-clear any HEAL quarantine on updateProcedural caused by the
// now-fixed stale bob/breath variable names. Fires after init() so the
// HEAL object is guaranteed to exist. Belt-and-suspenders: also fires 500ms
// later in case a late-loading swarm block re-quarantines before settling.
(function _v97HealRestore(){
  function _tryRestore(){
    try{
      if(window.HEAL && typeof window.HEAL.restore==='function'){
        window.HEAL.restore('updateProcedural');
        window.HEAL.restore('poseGuard');
        // Clear the yellow banner if it's showing the quarantine message
        const b=document.getElementById('heal-banner')||document.querySelector('.heal-status');
        if(b && b.textContent && b.textContent.includes('QUARANTINED')) b.style.display='none';
      }
    }catch(e){}
  }
  _tryRestore();
  setTimeout(_tryRestore, 500);
  setTimeout(_tryRestore, 1200);
})();

// ============================================================================
// CINEMATIC RENDER MODULE — color pipeline + image-based lighting + bloom + impact punch
// Self-contained, runs after init(). Everything is guarded: if post-processing
// scripts didn't load, the game renders directly with the upgraded materials and
// NO errors. Strictly-better: never worse than before.
// ============================================================================
(function setupCinematic(){
  if (typeof THREE==='undefined' || typeof renderer==='undefined' || !renderer || !scene || !camera) return;

  // ---- 1. 2K COLOR PIPELINE — UFC/2K-grade rendering ----
  try{
    // Pixel ratio: up to 2.5x on mobile (covers most 2K screens), 2.0x cap on desktop
    const isMobile = /Android|iPhone|iPad/i.test(navigator.userAgent);
    const dprCap = isMobile ? 2.5 : 2.0;
    renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, dprCap));
    renderer.outputEncoding      = THREE.sRGBEncoding;
    renderer.toneMapping         = THREE.ACESFilmicToneMapping;
    renderer.toneMappingExposure = 1.18;
    renderer.shadowMap.enabled   = true;
    renderer.shadowMap.type      = THREE.PCFSoftShadowMap;
    renderer.shadowMap.autoUpdate = true;
    try { renderer.physicallyCorrectLights = true; } catch(e){}
  }catch(e){ console.warn('[BANNON] color pipeline partial', e); }
  window.__baseFov = camera.fov || 50;
  window.__camPunch = window.__camPunch || 0;

  // ---- 2. IMAGE-BASED LIGHTING — gives the new PBR materials something to reflect ----
  let _pmrem=null;
  function buildEnvTex(idx){
    // 2K env: 128x512 for sharper reflections, richer gradient stops, multi-light specular pops
    const C=document.createElement('canvas'); C.width=128; C.height=512;
    const g=C.getContext('2d');
    // Arena presets: 0=fire/warm, 1=cold/blue, 2=void/purple
    const pal = idx===1 ? ['#2a4a60','#0d2035','#030810','#0a1828','#aae4ff','#5bbfff']
              : idx===2 ? ['#251540','#120a28','#06031a','#0d0818','#c8a0ff','#8855ff']
              :           ['#4a3020','#221008','#060200','#1a0c04','#ffeaaa','#ff9a40'];
    // Sky: 3 stops
    const grd=g.createLinearGradient(0,0,0,512);
    grd.addColorStop(0.0, pal[0]); grd.addColorStop(0.4, pal[1]); grd.addColorStop(1.0, pal[2]);
    g.fillStyle=grd; g.fillRect(0,0,128,512);
    // Floor reflection bounce (warm low glow)
    g.globalCompositeOperation='lighter';
    const fg=g.createLinearGradient(0,380,0,512);
    fg.addColorStop(0,'rgba(0,0,0,0)'); fg.addColorStop(1, pal[3]+'cc');
    g.fillStyle=fg; g.fillRect(0,0,128,512);
    // Key light: sharp hot spot (simulates octabox above ring)
    const rg=g.createRadialGradient(64,90,2, 64,90,88);
    rg.addColorStop(0, pal[4]); rg.addColorStop(0.35, pal[5]+'88'); rg.addColorStop(1,'rgba(0,0,0,0)');
    g.fillStyle=rg; g.fillRect(0,0,128,300);
    // Rim light: narrow strip right (side light — makes skin POP on 2K)
    const rim=g.createRadialGradient(110,200,2, 110,200,55);
    rim.addColorStop(0, pal[5]+'aa'); rim.addColorStop(1,'rgba(0,0,0,0)');
    g.fillStyle=rim; g.fillRect(0,0,128,512);
    g.globalCompositeOperation='source-over';
    const tex=new THREE.CanvasTexture(C);
    tex.mapping=THREE.EquirectangularReflectionMapping;
    return tex;
  }
  function refreshEnv(){
    try{
      if(!_pmrem){ _pmrem=new THREE.PMREMGenerator(renderer); _pmrem.compileEquirectangularShader(); }
      const idx=(typeof arenaIdx!=='undefined')?arenaIdx:0;
      const src=buildEnvTex(idx);
      const env=_pmrem.fromEquirectangular(src).texture;
      const prev=scene.environment;
      scene.environment=env;
      if(prev && prev.dispose){ try{ prev.dispose(); }catch(e){} }
      src.dispose();
    }catch(e){ console.warn('[BANNON] IBL env skipped', e); }
  }
  refreshEnv();
  // re-tint the env whenever the arena is (re)built
  if(typeof buildArena==='function'){
    const _ba=buildArena;
    buildArena=function(){ const r=_ba.apply(this,arguments); try{ refreshEnv(); }catch(e){} return r; };
  }

  // ---- 3. BLOOM (guarded) — glow on emissive ropes, eyes, sparks, lights ----
  window.__bloomEnabled = true;
  function setupBloom(){
    if(!THREE.EffectComposer || !THREE.RenderPass || !THREE.UnrealBloomPass || !THREE.ShaderPass){
      console.warn('[BANNON] post-processing scripts not present — bloom off, direct render');
      return false;
    }
    try{
      // A PHONE IS THE ONE PLACE THIS SHOULD BE LOWEST, AND IT WAS THE HIGHEST. This read
      //     Math.min(devicePixelRatio, isMobile ? 2.5 : 2.0)
      // so a handset — the device with the weakest GPU and the smallest screen, where extra pixels
      // are least visible — got a BIGGER post-processing buffer than a desktop. At dpr 2.5 that is
      // 6.25x the screen's pixels through the whole chain, five bloom mips included.
      // 1.5 on mobile, and BANNON_PERF lowers it further per tier from here (it now owns the
      // composer's ratio, which it never did before).
      const pxRatio = Math.min(window.devicePixelRatio||1, /Android|iPhone|iPad/i.test(navigator.userAgent)?1.5:2.0);
      const composer=new THREE.EffectComposer(renderer);
      composer.setPixelRatio(pxRatio);
      composer.setSize(window.innerWidth, window.innerHeight);
      composer.addPass(new THREE.RenderPass(scene, camera));
      // Bloom: tighter threshold (only true emissives — ropes, eyes, impact flashes), higher strength for the rope LED pop
      const bloom=new THREE.UnrealBloomPass(new THREE.Vector2(window.innerWidth*pxRatio, window.innerHeight*pxRatio), 1.35, 0.52, 0.72);
      composer.addPass(bloom);
      // ---- v153 BROADCAST GRADE (ported from the palmier shader suite: HighlightsShadows +
      // GradeCurves + Vignette + Grain collapsed into one cheap pass) — the WWE/UFC broadcast look:
      // filmic tone curve, lifted shadows, gentle S-curve contrast, warmth, edge vignette, live film
      // grain. Toggle window.BROADCAST_GRADE, tune window.GRADE.{sat,con,warm,vig,grain,shadow}.
      window.BROADCAST_GRADE = (window.BROADCAST_GRADE!==undefined) ? window.BROADCAST_GRADE : true;
      window.GRADE = window.GRADE || { sat:1.12, con:0.35, warm:0.035, vig:0.32, grain:0.028, shadow:0.045 };
      const gradeShader = {
        uniforms: { tDiffuse:{value:null}, uTime:{value:0}, uOn:{value:1},
          uSat:{value:1.12}, uCon:{value:0.35}, uWarm:{value:0.035}, uVig:{value:0.32}, uGrain:{value:0.028}, uShadow:{value:0.045} },
        vertexShader: 'varying vec2 vUv; void main(){ vUv=uv; gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.0); }',
        fragmentShader: [
          'uniform sampler2D tDiffuse; uniform float uTime,uOn,uSat,uCon,uWarm,uVig,uGrain,uShadow;',
          'varying vec2 vUv;',
          'float hash(vec2 p){ return fract(sin(dot(p, vec2(127.1,311.7)))*43758.5453); }',
          'void main(){',
          '  vec3 c = texture2D(tDiffuse, vUv).rgb;',
          '  if(uOn<0.5){ gl_FragColor=vec4(c,1.0); return; }',
          '  float l = dot(c, vec3(0.2126,0.7152,0.0722));',
          '  c += uShadow*(1.0-smoothstep(0.0,0.5,l));',                              // shadow lift (HighlightsShadows)
          '  c = (c*(2.51*c+vec3(0.03)))/(c*(2.43*c+vec3(0.59))+vec3(0.14));',        // filmic tone curve (highlight rolloff)
          '  l = dot(c, vec3(0.2126,0.7152,0.0722));',
          '  c = mix(vec3(l), c, uSat);',                                             // saturation (GradeCurves)
          '  c = mix(c, c*c*(3.0-2.0*c), uCon);',                                     // S-curve contrast
          '  c *= vec3(1.0+uWarm, 1.0, 1.0-uWarm);',                                  // warmth (color Wheels)
          '  float d = length(vUv-0.5)*1.4142;',
          '  c *= 1.0 - uVig*smoothstep(0.52, 1.05, d);',                             // vignette
          '  c += (hash(vUv*vec2(1920.0,1080.0)+fract(uTime)*13.7)-0.5)*uGrain;',     // film grain (Grain)
          '  gl_FragColor = vec4(clamp(c,0.0,1.0), 1.0);',
          '}'].join('\n')
      };
      const gradePass = new THREE.ShaderPass(gradeShader);
      composer.addPass(gradePass);
      window.__gradePass = gradePass;
      // ---- v153 QUALITY BAR / INSPIRATION STACK — the owner's canon, baked into the live soul ----
      // Every system is judged against these references. Physics-based creative freedom is the core
      // identity: degrees of freedom in combat, grappling, dives — never canned arcade animation.
      window.QUALITY_BAR = {
        combatPhysics : ['Steve Masson Neckbreaker: Visceral Pro Wrestling (active ragdoll, no two moves alike)',
                         'Endorphin Pro Wrestling (procedural full-body reactions)',
                         'EA UFC (weight transfer, strike drive, kinetic chain)'],
        moveDepth     : ['WWE 2K26 (moveset library, POSITIONS/zoning, creation suite)',
                         'Fire Pro Wrestling (per-move logic priority, deep edit/sim focus — NO timing-minigame grapples: lockups stay physics/stamina-resolved)',
                         'King of Colosseum / Japanese wrestling-sim lineage (stiff strike exchange, selling logic)'],
        sandboxBreadth: ['MDickie Wrestling Empire (breadth, chaos, roster sandbox)',
                         'Casual Pro Wrestling (approachable physics wrestling)'],
        brawlEnergy   : ['Urban Reign / Def Jam (environmental brawling, grab-anywhere freedom, multi-man chaos, momentum hype)'],
        storyDepth    : ['Tekken 5-era (per-character story depth + juggle physics — the REAL Tekken lessons, not arcade hit bloom)'],
        identity      : 'physics-based CREATIVE FREEDOM: degrees of freedom in physics combat/grappling/dives; additive-only; verify with the senses'
      };
      try{ if(window.MANIFESTO&&window.MANIFESTO.register) window.MANIFESTO.register({ key:'soul.qualityBar', kind:'canon',
        summary:'the inspiration stack every system is judged against (Neckbreaker/Endorphin/UFC physics · 2K26/FirePro/KoC move depth · MDickie/CasualPW breadth · UrbanReign/DefJam brawl energy · Tekken5 story+juggles) — physics-based creative freedom is the identity',
        call:'window.QUALITY_BAR' }); }catch(_){}
      setInterval(()=>{ try{ const G=window.GRADE, u=gradePass.uniforms;
        u.uOn.value = window.BROADCAST_GRADE?1:0; u.uTime.value=(performance.now()%100000)/1000;
        u.uSat.value=G.sat; u.uCon.value=G.con; u.uWarm.value=G.warm; u.uVig.value=G.vig; u.uGrain.value=G.grain; u.uShadow.value=G.shadow;
      }catch(_){} }, 100);
      // ---- REALITY CHECK pass (from the bannonengine_2 drop — the one real code asset in it) ----
      // God Within distortion: chromatic-aberration glitch + wave warp + local inversion at high
      // intensity. Fired by story beats ("The Anchor" moments, Maime leakage, daemon events) via
      // window.triggerRealityCheck(intensity[,holdSecs]) — intensity auto-decays back to clean.
      const realityShader = {
        uniforms: { tDiffuse:{value:null}, uTime:{value:0}, uAmt:{value:0} },
        vertexShader: 'varying vec2 vUv; void main(){ vUv=uv; gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.0); }',
        fragmentShader: [
          'uniform sampler2D tDiffuse; uniform float uTime; uniform float uAmt; varying vec2 vUv;',
          'void main(){',
          '  if(uAmt <= 0.001){ gl_FragColor = texture2D(tDiffuse, vUv); return; }',
          '  vec2 p = vUv + vec2(sin(uTime*10.0 + vUv.y*20.0)*0.05*uAmt, 0.0);',      // wave warp
          '  float off = uAmt * (sin(uTime*10.0)*0.01 + 0.006);',                     // RGB split
          '  float r = texture2D(tDiffuse, vec2(p.x+off, p.y)).r;',
          '  float g = texture2D(tDiffuse, p).g;',
          '  float b = texture2D(tDiffuse, vec2(p.x-off, p.y)).b;',
          '  vec3 c = vec3(r,g,b);',
          '  float lum = dot(c, vec3(0.299,0.587,0.114));',
          '  c = mix(c, vec3(lum), 0.3*uAmt);',                                       // drain color
          '  c = mix(c, vec3(1.0)-c, smoothstep(0.65,1.0,uAmt)*0.85);',               // local inversion at max
          '  gl_FragColor = vec4(clamp(c,0.0,1.0), 1.0);',
          '}'].join('\n')
      };
      const realityPass = new THREE.ShaderPass(realityShader);
      composer.addPass(realityPass);
      window.__realityPass = realityPass;
      window.__realityState = { amt:0, hold:0 };
      window.triggerRealityCheck = function(intensity, holdSecs){
        const s = window.__realityState;
        s.amt = Math.max(0, Math.min(1, intensity===undefined?1:intensity));
        s.hold = (holdSecs===undefined?0.8:holdSecs);
        try{ console.log('[REALITY CHECK] intensity', s.amt); }catch(_){}
      };
      setInterval(()=>{ try{ const s=window.__realityState, u=realityPass.uniforms;
        if(s.hold>0) s.hold -= 0.1; else if(s.amt>0) s.amt = Math.max(0, s.amt-0.08);  // decay to clean
        u.uAmt.value = s.amt; u.uTime.value = (performance.now()%100000)/1000;
      }catch(_){} }, 100);
      if(THREE.GammaCorrectionShader){
        composer.addPass(new THREE.ShaderPass(THREE.GammaCorrectionShader));
      }
      window.__composer=composer; window.__bloom=bloom;
      return true;
    }catch(e){ console.warn('[BANNON] bloom setup failed — direct render', e); window.__composer=null; return false; }
  }
  const bloomOK=setupBloom();

  // route every renderer.render(scene,camera) through the composer (re-entry guarded)
  if(window.__composer){
    const _origRender=renderer.render.bind(renderer);
    let _busy=false;
    renderer.render=function(s,c){
      if(window.__composer && window.__bloomEnabled && !_busy && s===scene && c===camera){
        _busy=true; try{ window.__composer.render(); } finally { _busy=false; }
      } else { _origRender(s,c); }
    };
    window.addEventListener('resize', function(){
      try{
        if(window.__composer) window.__composer.setSize(window.innerWidth, window.innerHeight);
        if(window.__bloom && window.__bloom.setSize) window.__bloom.setSize(window.innerWidth, window.innerHeight);
      }catch(e){}
    });
  }

  // ---- 4. IMPACT PUNCH — every hit shoves the camera (FOV snap + shake) ----
  if(typeof triggerHitStop==='function'){
    const _ths=triggerHitStop;
    triggerHitStop=function(d, isPower){
      _ths(d, isPower);
      const dd=(typeof d==='number')?d:0.05;
      window.__camPunch=Math.max(window.__camPunch||0, Math.min(1, dd*7));
      try{ camShake=Math.max(camShake, 0.18 + dd*2.4 + (isPower?0.3:0)); }catch(e){}
    };
  }

  // ---- 5. LIVE TUNERS (golden rule: everything tweakable) ----
  window.BVISUAL={
    setExposure:(v)=>{ try{ renderer.toneMappingExposure=v; }catch(e){} },
    setBloom:(strength,radius,threshold)=>{ try{ const b=window.__bloom; if(b){ if(strength!=null)b.strength=strength; if(radius!=null)b.radius=radius; if(threshold!=null)b.threshold=threshold; } }catch(e){} },
    setBloomEnabled:(on)=>{ window.__bloomEnabled=!!on; },
    refreshEnv:refreshEnv,
    status:()=>({ bloom:!!window.__composer && window.__bloomEnabled, exposure:renderer.toneMappingExposure, baseFov:window.__baseFov })
  };

  console.log('%c🎬 BANNON CINEMATIC v5 2K — sRGB+ACES·2K·IBL·'+(bloomOK?'BLOOM on':'bloom off')+' · PBR · impact punch',
    'color:#ffcc33;font-weight:bold;background:#1a0d00;padding:4px 8px');
})();

// ============================================================================
// 2K PBR MATERIAL UPGRADE — UFC / 2K-grade skin, metal, canvas materials
// Runs once after the scene is built; upgrades all existing procedural meshes
// to MeshStandardMaterial (PBR) with proper roughness, metalness, and envMap.
// Skin looks like skin. Metal looks like metal. Canvas has grit.
// ============================================================================
(function setup2KPBR(){
  if (typeof THREE==='undefined' || typeof scene==='undefined') return;
  function upgradeMesh(mesh){
    if (!mesh.isMesh || !mesh.material) return;
    const old = mesh.material;
    if (old.isMeshStandardMaterial || old.isMeshPhysicalMaterial) return; // already PBR
    const col = old.color ? old.color.clone() : new THREE.Color(0x888888);
    const emi = old.emissive ? old.emissive.clone() : new THREE.Color(0x000000);
    const nm  = (mesh.name||'').toLowerCase();
    // Classify by mesh name / colour to assign correct PBR params
    let roughness=0.82, metalness=0.0, envIntensity=0.6;
    const isSkin = nm.includes('head') || nm.includes('torso') || nm.includes('chest') ||
                   nm.includes('arm')  || nm.includes('leg')   || nm.includes('hip') ||
                   nm.includes('knee') || nm.includes('foot')  || nm.includes('thigh');
    const isTrunk   = nm.includes('trunk') || nm.includes('trunks') || nm.includes('short');
    const isGlove   = nm.includes('glove') || nm.includes('hand') || nm.includes('wrap');
    const isBoot    = nm.includes('boot') || nm.includes('shoe') || nm.includes('foot');
    const isEye     = nm.includes('eye') || nm.includes('iris');
    const isMetal   = nm.includes('belt') || nm.includes('buckle') || nm.includes('chain');
    if (isSkin)  { roughness=0.72; metalness=0.0;  envIntensity=0.75; }
    if (isTrunk) { roughness=0.60; metalness=0.0;  envIntensity=0.5;  }
    if (isGlove) { roughness=0.55; metalness=0.05; envIntensity=0.7;  }
    if (isBoot)  { roughness=0.50; metalness=0.08; envIntensity=0.65; }
    if (isEye)   { roughness=0.10; metalness=0.0;  envIntensity=1.0;  }
    if (isMetal) { roughness=0.22; metalness=0.85; envIntensity=1.2;  }
    const mat = new THREE.MeshStandardMaterial({
      color: col,
      emissive: emi,
      emissiveIntensity: old.emissiveIntensity || (emi.r+emi.g+emi.b > 0 ? 1.0 : 0),
      roughness, metalness, envMapIntensity: envIntensity,
      transparent: old.transparent || false,
      opacity: old.opacity != null ? old.opacity : 1,
      side: old.side || THREE.FrontSide,
      depthWrite: old.depthWrite != null ? old.depthWrite : true,
      blending: old.blending || THREE.NormalBlending,
    });
    try { if (old.map) mat.map = old.map; } catch(e) {}
    mesh.material = mat;
    mesh.castShadow = true;
    mesh.receiveShadow = true;
    try { if (old.dispose) old.dispose(); } catch(e) {}
  }
  function patchFighter(f){ if (!f) return; scene.traverse(o=>{ if (o.isMesh && f.root && isUnderRoot(o, f.root)) upgradeMesh(o); }); }
  function isUnderRoot(obj, root){ let c=obj; for(let i=0;i<20;i++){ if(c===root) return true; c=c.parent; if(!c)break; } return false; }
  // Patch all scene meshes now, and again whenever a model is loaded
  function fullPatch(){ try{ scene.traverse(o=>{ if(o.isMesh) upgradeMesh(o); }); }catch(e){} }
  // Delay to let the fighters init first
  setTimeout(fullPatch, 800);
  setTimeout(fullPatch, 2400); // catch async GLB loads
  // Hook into fighter model load completions
  const _origBind = window._bindFighterGltf || null;
  window.__pbrPatch = fullPatch;
  window.addEventListener('bannonModelLoaded', fullPatch);
  // Also upgrade the ring/arena geometry
  function upgradeStage(){ try{ scene.traverse(o=>{
    if(!o.isMesh||!o.material) return;
    const nm=(o.name||o.material.name||'').toLowerCase();
    if(/canvas|mat|floor|apron|ring/.test(nm)){ upgradeMesh(o); if(o.material.isMeshStandardMaterial){ o.material.roughness=0.95; o.material.metalness=0; } }
    else if(/rope|cable|cord/.test(nm)){ upgradeMesh(o); if(o.material.isMeshStandardMaterial){ o.material.roughness=0.45; o.material.metalness=0.1; } }
    else if(/post|pole|steel|metal/.test(nm)){ upgradeMesh(o); if(o.material.isMeshStandardMaterial){ o.material.roughness=0.25; o.material.metalness=0.8; } }
  }); }catch(e){} }
  setTimeout(upgradeStage, 1200);

  // ---- UFC SWEAT PARTICLE SYSTEM ----
  // Tiny droplets burst off fighters on hard impacts (head/body shots)
  const SWEAT_COUNT = 60;
  const sweatPool = [];
  try{
    const sweatGeo = new THREE.SphereGeometry(0.018, 4, 3);
    for(let i=0;i<SWEAT_COUNT;i++){
      const m = new THREE.Mesh(sweatGeo, new THREE.MeshStandardMaterial({
        color:0xaaddff, roughness:0.1, metalness:0.05,
        transparent:true, opacity:0, depthWrite:false,
        blending: THREE.NormalBlending
      }));
      m.visible=false; if(typeof scene!=='undefined') scene.add(m);
      sweatPool.push({ mesh:m, life:0, vel:new THREE.Vector3(), maxLife:0 });
    }
    window.__sweatPool = sweatPool;
  }catch(e){}
  function spawnSweat(x, y, z, count, intensity){
    const n = Math.min(count, SWEAT_COUNT); let spawned=0;
    for(const s of sweatPool){
      if(s.life>0) continue;
      s.mesh.visible=true;
      s.mesh.position.set(x + (Math.random()-0.5)*0.15, y, z + (Math.random()-0.5)*0.15);
      const spd = 1.5 + Math.random()*2.5*intensity;
      const ang = Math.random()*Math.PI*2;
      s.vel.set(Math.cos(ang)*spd*(0.6+Math.random()*0.4), 2.5+Math.random()*3.5, Math.sin(ang)*spd*(0.6+Math.random()*0.4));
      s.life = 0.22 + Math.random()*0.28;
      s.maxLife = s.life;
      s.mesh.material.opacity = 0.6 + Math.random()*0.35;
      if(++spawned>=n) break;
    }
  }
  function updateSweat(dt){
    const g = (typeof GRAVITY!=='undefined' ? GRAVITY : -30);
    for(const s of sweatPool){
      if(s.life<=0) continue;
      s.life -= dt; if(s.life<=0){ s.mesh.visible=false; continue; }
      s.vel.y += g*0.28*dt;
      s.mesh.position.x += s.vel.x*dt; s.mesh.position.y += s.vel.y*dt; s.mesh.position.z += s.vel.z*dt;
      const frac=s.life/s.maxLife;
      s.mesh.material.opacity = frac*0.7;
      s.mesh.scale.setScalar(0.4+frac*0.6);
    }
  }
  window.__spawnSweat = spawnSweat;
  window.__updateSweat = updateSweat;

  // Hook sweat into hit reactions
  const _origKickWobble = Fighter && Fighter.prototype && Fighter.prototype.kickWobble;
  if(_origKickWobble && typeof Fighter!=='undefined'){
    Fighter.prototype.kickWobble = function(region, ix, iy, iz, mag){
      _origKickWobble.call(this, region, ix, iy, iz, mag);
      if(mag > 1.2 && typeof spawnSweat==='function'){
        try{
          const hj = (region==='head') ? this.J.head : (region==='body') ? this.J.chest : this.J.chest;
          const wp = hj && hj.pos;
          if(wp){ const wx=this.root.position.x+wp.x, wy=this.root.position.y+wp.y, wz=this.root.position.z+wp.z;
            spawnSweat(wx, wy, wz, Math.floor(4+mag*2), clamp(mag/3,0.4,1)); }
        }catch(e){}
      }
    };
  }
  // Patch updateFX loop to also tick sweat
  const _origUpdateFX = (typeof updateFX==='function') ? updateFX : null;
  if(_origUpdateFX){ window.updateFX = function(dt){ _origUpdateFX(dt); try{ updateSweat(dt); }catch(e){}; }; }
  // Also patch via loop if updateFX is called inside the game loop closure
  window.__sweatDt = function(dt){ try{ updateSweat(dt); }catch(e){}; };
  console.log('%c⚡ BANNON 2K PBR + UFC Sweat Active', 'color:#00aaff;font-weight:bold;background:#000a14;padding:3px 8px');
})();
/* ============================================================================
   BANNON STUDIO  —  per-joint pose / keyframe animation editor + tuning presets
   Integrates with the spring-rig: a pose is a set of LOCAL joint targets
   (same space poseGuard uses). Elbows & knees are solved by IK, so the editor
   exposes the 11 joints that actually drive the pose (core + shoulders + hips +
   end-effectors). A saved clip can be attached to a move; poseAttack plays it
   synced to attackPhase while all hit/damage logic stays untouched.
   ============================================================================ */
(function(){
  const J11    = ['pelvis','chest','head','shL','haL','shR','haR','hipL','ftL','hipR','ftR'];
  const LABELS = {pelvis:'PELVIS',chest:'CHEST',head:'HEAD',shL:'SHLDR L',haL:'HAND L',
                  shR:'SHLDR R',haR:'HAND R',hipL:'HIP L',ftL:'FOOT L',hipR:'HIP R',ftR:'FOOT R'};
  const MIRROR = {shL:'shR',haL:'haR',shR:'shL',haR:'haL',hipL:'hipR',ftL:'ftR',hipR:'hipL',ftR:'ftL'};
  // extractClipFromGLTF only writes a mocap joint into a frame when NEUTRAL has an entry for it
  // (`if(j && NEUTRAL[j])`). This table was the ORIGINAL 11 IK joints, so even a correctly mapped
  // elbow or knee was silently discarded at bake time — which is why fixing MOCAP_BONE_MAP alone
  // changed nothing and the limbs stayed rigid. The added rest positions come from REST, the live
  // source of truth for the skeleton, so a baked frame starts from the body's real pose.
  const NEUTRAL = {
    pelvis:[0,0.90,0], chest:[0.06,1.28,0], head:[0.05,1.64,0],
    shL:[0.02,1.34,0.21], haL:[0.30,1.34,0.12],
    shR:[0.02,1.34,-0.21], haR:[0.26,1.42,-0.10],
    hipL:[0,0.82,0.13], ftL:[0.05,0.05,0.15],
    hipR:[0,0.82,-0.13], ftR:[0.05,0.05,-0.15],
    // ELBOWS AND KNEES — the two joints that carry a strike, absent until now (REST values)
    elL:[0.14,1.024,0.232],  elR:[0.14,0.968,-0.232],
    knL:[0.04,0.46,0.16],    knR:[0.04,0.46,-0.16],
    // shoulder girdle + spine column, so a capture's torso rotation reaches the body instead of
    // collapsing onto one 'chest' joint
    clavL:[0.02,1.33,0.13],  clavR:[0.02,1.33,-0.13],
    spineLow:[0,1.04,0],     spineMid:[0.03,1.20,0]
  };
  const clone     = (p)=>{const o={}; for(const j in p) o[j]=p[j].slice(); return o;};
  const cloneKeys = (ks)=>ks.map(k=>({t:k.t, pose:clone(k.pose)}));
  const STORE_KEY = 'bannonStudioV1';

  const STUDIO = window.STUDIO = {
    clips:{}, tunes:{},
    work: clone(NEUTRAL), keys: [], dur: 1.0,
    sel: 'haR', mirror: true, scrub: 0,
    playing: false, playT: 0, _from:'menu'
  };

  /* ---------- pure keyframe sampler (also used by combat) ---------- */
  function samplePose(clip, t){
    const ks = clip && clip.keys; if(!ks || !ks.length) return null;
    if(ks.length===1 || t<=ks[0].t) return ks[0].pose;
    const last = ks[ks.length-1]; if(t>=last.t) return last.pose;
    let i=0; while(i<ks.length-1 && ks[i+1].t < t) i++;
    const a=ks[i], b=ks[i+1]; const span=(b.t-a.t)||1e-6;
    let f=(t-a.t)/span; f=f*f*(3-2*f);              // smoothstep ease
    const out={};
    for(const j in a.pose){ const pa=a.pose[j], pb=b.pose[j]||pa;
      out[j]=[pa[0]+(pb[0]-pa[0])*f, pa[1]+(pb[1]-pa[1])*f, pa[2]+(pb[2]-pa[2])*f]; }
    return out;
  }
  window.samplePose = samplePose;
  function sampleBones(clip, t){ const ks=clip&&clip.keys; if(!ks||!ks.length) return null;
    if(ks.length===1||t<=ks[0].t) return ks[0].bones||null;
    const last=ks[ks.length-1]; if(t>=last.t) return last.bones||null;
    let i=0; while(i<ks.length-1 && ks[i+1].t<t) i++;
    const a=ks[i], b=ks[i+1], ba=a.bones||{}, bb=b.bones||{}; const span=(b.t-a.t)||1e-6; let f=(t-a.t)/span; f=f*f*(3-2*f);
    const kk={}; for(const k in ba)kk[k]=1; for(const k in bb)kk[k]=1; const out={}; let any=false; const L=(x,y)=>x+(y-x)*f;
    for(const k in kk){ any=true; const pa=ba[k]||{}, pb=bb[k]||{}; out[k]={ rx:L(pa.rx||0,pb.rx||0), ry:L(pa.ry||0,pb.ry||0), rz:L(pa.rz||0,pb.rz||0), sc:L(pa.sc==null?1:pa.sc, pb.sc==null?1:pb.sc), tx:L(pa.tx||0,pb.tx||0), ty:L(pa.ty||0,pb.ty||0), tz:L(pa.tz||0,pb.tz||0), sx:L(pa.sx==null?1:pa.sx,pb.sx==null?1:pb.sx), sy:L(pa.sy==null?1:pa.sy,pb.sy==null?1:pb.sy), sz:L(pa.sz==null?1:pa.sz,pb.sz==null?1:pb.sz) }; }
    return any?out:null; }
  window.sampleBones = sampleBones;
  function sampleMorphs(clip, t){ const ks=clip&&clip.keys; if(!ks||!ks.length) return null;
    if(ks.length===1||t<=ks[0].t) return ks[0].morphs||null;
    const last=ks[ks.length-1]; if(t>=last.t) return last.morphs||null;
    let i=0; while(i<ks.length-1 && ks[i+1].t<t) i++;
    const a=ks[i], b=ks[i+1], ma=a.morphs||{}, mb=b.morphs||{}; const span=(b.t-a.t)||1e-6; let f=(t-a.t)/span; f=f*f*(3-2*f);
    const kk={}; for(const k in ma)kk[k]=1; for(const k in mb)kk[k]=1; const out={}; let any=false;
    for(const k in kk){ any=true; const va=ma[k]||0, vb=mb[k]||0; out[k]=va+(vb-va)*f; } return any?out:null; }
  window.sampleMorphs = sampleMorphs;
  function _studioMorphSnap(){ try{ var _fm=(typeof fighters!=='undefined'&&fighters[0]&&fighters[0].model); if(_fm&&_fm.userData.morphStore){ var o={}; for(var k in _fm.userData.morphStore){ o[k]=_fm.userData.morphStore[k]; } return o; } }catch(e){} return null; }
  function _studioBoneSnap(){ try{ var _fm=(typeof fighters!=='undefined'&&fighters[0]&&fighters[0].model); if(_fm&&_fm.userData.boneOverrides){ var o={}; for(var k in _fm.userData.boneOverrides){ var b=_fm.userData.boneOverrides[k]; o[k]={rx:b.rx||0,ry:b.ry||0,rz:b.rz||0,sc:b.sc==null?1:b.sc,tx:b.tx||0,ty:b.ty||0,tz:b.tz||0,sx:b.sx==null?1:b.sx,sy:b.sy==null?1:b.sy,sz:b.sz==null?1:b.sz}; } return o; } }catch(e){} return null; }
  // ===== STUDIO MODEL-BONE CONTROL — pose the loaded model's own skeleton in the animator; keyframes capture it =====
  var _stBones=[];
  function stBoneModel(){ return (typeof fighters!=='undefined'&&fighters[0]&&fighters[0].model)||null; }
  function stCurBoneOv(){ var m=stBoneModel(); if(!m)return null; if(!m.userData.boneOverrides)m.userData.boneOverrides={}; return m.userData.boneOverrides; }
  function stRefreshBones(){ var m=stBoneModel(); var sel=$('stBoneSel'); if(!sel)return; _stBones=[]; if(m){ try{ m.traverse(function(o){ if(o.isBone)_stBones.push({name:o.name||'(bone)', key:(o.userData&&o.userData.boneKey)||(o.name||'').toLowerCase()}); }); }catch(e){} } stFillBoneSel(); stLoadBoneSliders(); }
  function stFillBoneSel(){ var sel=$('stBoneSel'); if(!sel)return; var q=($('stBoneFilter')?$('stBoneFilter').value:'').toLowerCase().trim(); sel.innerHTML=''; _stBones.forEach(function(b){ if(q&&b.name.toLowerCase().indexOf(q)<0&&b.key.indexOf(q)<0)return; var o=document.createElement('option'); o.value=b.key; o.textContent=b.name; sel.appendChild(o); }); if(!sel.options.length){ var o=document.createElement('option'); o.value=''; o.textContent=(stBoneModel()? (_stBones.length?'(no match)':'(model has no bones)') :'load a GLB model first'); sel.appendChild(o); } }
  function stBoneLbls(){ var g=function(id){return $(id)?+$(id).value:0;}; set('stBrxV',Math.round(g('stBrx'))+'\u00b0'); set('stBryV',Math.round(g('stBry'))+'\u00b0'); set('stBrzV',Math.round(g('stBrz'))+'\u00b0'); set('stBscV',g('stBsc').toFixed(2)+'\u00d7'); set('stBtxV',g('stBtx').toFixed(3)); set('stBtyV',g('stBty').toFixed(3)); set('stBtzV',g('stBtz').toFixed(3)); set('stBsxV',g('stBsx').toFixed(2)+'\u00d7'); set('stBsyV',g('stBsy').toFixed(2)+'\u00d7'); set('stBszV',g('stBsz').toFixed(2)+'\u00d7'); }
  function stLoadBoneSliders(){ var sel=$('stBoneSel'); if(!sel)return; var ov=stCurBoneOv(); var o=(ov&&ov[sel.value])||{}; var deg=function(r){return (r||0)*180/Math.PI;}; var val=function(id,v){ if($(id))$(id).value=v; }; val('stBrx',deg(o.rx)); val('stBry',deg(o.ry)); val('stBrz',deg(o.rz)); val('stBsc',o.sc==null?1:o.sc); val('stBtx',o.tx||0); val('stBty',o.ty||0); val('stBtz',o.tz||0); val('stBsx',o.sx==null?1:o.sx); val('stBsy',o.sy==null?1:o.sy); val('stBsz',o.sz==null?1:o.sz); stBoneLbls(); }
  function stWriteBone(){ var sel=$('stBoneSel'); var ov=stCurBoneOv(); if(!sel||!ov||!sel.value)return; var rad=function(d){return (+d)*Math.PI/180;}; ov[sel.value]={rx:rad($('stBrx').value),ry:rad($('stBry').value),rz:rad($('stBrz').value),sc:+$('stBsc').value,tx:+$('stBtx').value,ty:+$('stBty').value,tz:+$('stBtz').value,sx:+$('stBsx').value,sy:+$('stBsy').value,sz:+$('stBsz').value}; stBoneLbls(); }
  function stResetBonePose(){ var m=stBoneModel(); if(m)m.userData.boneOverrides={}; stLoadBoneSliders(); }
  /* ================================================================
     GLB / MOCAP -> STUDIO CLIP TRANSLATOR
     Converts a loaded THREE.AnimationClip (from GLTFLoader, e.g. a
     Mixamo export) into the native STUDIO clip format:
       { keys:[{ t, pose:{j:[x,y,z],...}, bones:{name:{rx,ry,rz,...}},
                 morphs:{name:weight} }], dur }
     - pose{} only covers the 11 IK-driven joints (J11) so the
       procedural ragdoll/IK can blend with imported motion.
     - bones{} carries the FULL raw skeleton rotation (every track),
       consumed by sampleBones() for direct skinned-mesh playback.
     - morphs{} carries morphTargetInfluences for FACS-driven faces.
     ================================================================ */

  // Mixamo/standard-bipedal -> Bannon J11 joint name map.
  // Mixamo prefixes bones with "mixamorig" — we strip that before matching.
  // THE ELBOWS AND KNEES WERE NOT MAPPED. Mixamo's naming is anatomically offset by one link and the
  // original table read it literally: "LeftForeArm" is the FOREARM, i.e. the bone driven by the ELBOW
  // — it was mapped to the hand. "LeftLeg" is the SHIN, driven by the KNEE — it was mapped to the hip.
  // So elL/elR/knL/knR received nothing from any capture. Measured: applying a real 52-bone Mixamo
  // clip moved the hand 0.096, the foot 0.112 and the head 0.164, and the elbow and knee EXACTLY 0.
  // Every punch played with a rigid arm and every kick with a rigid leg, which is the whole of the
  // "looks like action figures" read — the captures were fine, two lines of this table were not.
  //
  // Mixamo chain, correctly: Arm = upper arm (shoulder) -> ForeArm = elbow -> Hand = wrist.
  //                          UpLeg = thigh (hip)        -> Leg     = knee  -> Foot = ankle.
  const MOCAP_BONE_MAP = {
    hips:'pelvis', spine:'spineLow', spine1:'spineMid', spine2:'chest', neck:'head', head:'head',
    leftshoulder:'clavL', leftarm:'shL', leftforearm:'elL', lefthand:'haL',
    rightshoulder:'clavR', rightarm:'shR', rightforearm:'elR', righthand:'haR',
    leftupleg:'hipL', leftleg:'knL', leftfoot:'ftL', lefttoebase:'ftL',
    rightupleg:'hipR', rightleg:'knR', rightfoot:'ftR', righttoebase:'ftR'
  };
  function _mocapKey(rawName){
    // Track names differ by loader and BOTH have to resolve to the same joint:
    //   FBX / glTF : "mixamorigLeftForeArm"
    //   BVH        : ".bones[LeftForeArm]"   <- THREE.BVHLoader's format
    // Without unwrapping the .bones[...] form, every BVH bone missed the map, the pose fell back to
    // NEUTRAL, and a loaded clip LOOKED like it animated (joints snapped to the neutral values)
    // while carrying none of the capture's motion. That is a very convincing false positive.
    var n = String(rawName||'');
    var m = n.match(/\.?bones\[([^\]]+)\]/);
    if(m) n = m[1];
    return n.replace(/^mixamorig/i,'').replace(/[:_\s]/g,'').toLowerCase();
  }
  function mapExternalBone(rawName){
    return MOCAP_BONE_MAP[_mocapKey(rawName)] || null;
  }

  // Interpolate a THREE.KeyframeTrack value at time t (handles vec3/quat strides).
  function _interpTrack(track, t){
    const times=track.times, values=track.values, stride=track.getValueSize();
    const n=times.length;
    if(t<=times[0]) return values.slice(0,stride);
    if(t>=times[n-1]) return values.slice((n-1)*stride, n*stride);
    let i=0; while(i<n-1 && times[i+1]<t) i++;
    const t0=times[i], t1=times[i+1], f=(t-t0)/((t1-t0)||1e-6);
    const a=values.slice(i*stride,(i+1)*stride), b=values.slice((i+1)*stride,(i+2)*stride);
    if(stride===4){ // quaternion slerp
      const qa=new THREE.Quaternion(a[0],a[1],a[2],a[3]);
      const qb=new THREE.Quaternion(b[0],b[1],b[2],b[3]);
      qa.slerp(qb,f); return [qa.x,qa.y,qa.z,qa.w];
    }
    const out=new Array(stride);
    for(let k=0;k<stride;k++) out[k]=a[k]+(b[k]-a[k])*f;
    return out;
  }

  // Convert a THREE.AnimationClip into the native STUDIO clip format.
  // sampleCount: how many evenly-spaced keyframes to bake (default 24).
  window.extractClipFromGLTF = function(gltfAnim, opts){
    opts = opts||{};
    const dur = gltfAnim.duration || 1;
    const sampleCount = Math.max(2, opts.sampleCount||24);
    const _q=new THREE.Quaternion(), _e=new THREE.Euler(0,0,0,'XYZ');

    // group tracks by bone name (strip ".quaternion" / ".position" / ".morphTargetInfluences")
    const tracksByBone = {};
    gltfAnim.tracks.forEach(track=>{
      const dot=track.name.lastIndexOf('.');
      const boneName = dot>=0 ? track.name.slice(0,dot) : track.name;
      const prop = dot>=0 ? track.name.slice(dot+1) : '';
      (tracksByBone[boneName]=tracksByBone[boneName]||[]).push({prop,track});
    });

    const clip = { keys: [], dur };

    for(let s=0;s<sampleCount;s++){
      const t = (s/(sampleCount-1)) * dur;
      const frame = { t, pose: clone(NEUTRAL), bones:{}, morphs:{} };

      for(const boneName in tracksByBone){
        tracksByBone[boneName].forEach(({prop,track})=>{
          const val=_interpTrack(track,t);

          if(prop==='quaternion'){
            _q.set(val[0],val[1],val[2],val[3]); _e.setFromQuaternion(_q,'XYZ');
            frame.bones[boneName] = frame.bones[boneName]||{};
            Object.assign(frame.bones[boneName], {rx:_e.x, ry:_e.y, rz:_e.z, sc:1, sx:1, sy:1, sz:1, tx:0, ty:0, tz:0});

            // also drive the 11-joint IK pose so procedural blending works
            const j = mapExternalBone(boneName);
            if(j && NEUTRAL[j]){
              // approximate joint world offset from rotation magnitude (small-angle proxy)
              const base = NEUTRAL[j];
              frame.pose[j] = [
                base[0] + _e.z*0.18,
                base[1] + (-_e.x*0.10),
                base[2] + _e.y*0.18
              ];
            }
          } else if(prop==='position'){
            frame.bones[boneName] = frame.bones[boneName]||{};
            Object.assign(frame.bones[boneName], {tx:val[0], ty:val[1], tz:val[2]});
          } else if(prop==='morphTargetInfluences'){
            for(let i=0;i<val.length;i++) frame.morphs['m'+i] = val[i];
          }
        });
      }
      clip.keys.push(frame);
    }
    return clip;
  };

  // Load a GLB ArrayBuffer, extract its first animation as a STUDIO clip,
  // and register it under `clipName`. Calls cb(success, clipNameOrError).
  window.importMocapGLB = function(arrayBuffer, clipName, cb){
    try{
      const loader=new THREE.GLTFLoader();
      loader.parse(arrayBuffer,'',(gltf)=>{
        if(!gltf.animations || !gltf.animations.length){
          if(cb) cb(false,'No animation track in GLB'); return;
        }
        const clip = extractClipFromGLTF(gltf.animations[0]);
        STUDIO.clips = STUDIO.clips||{};
        STUDIO.clips[clipName] = clip;
        try{ saveDB(); }catch(e){}
        if(cb) cb(true, clipName);
      },(err)=>{ if(cb) cb(false,'GLB parse failed: '+(err&&err.message||err)); });
    }catch(err){ if(cb) cb(false,'Loader init failed: '+err.message); }
  };

  // CLIP FADE. A move used to appear and vanish on a single frame: full clip authority at phase 0,
  // nothing at phase 1, with the procedural guard pose snapping back underneath it. That hard cut at
  // both ends is what reads as "the animations aren't firing fully the whole time" — the strike has
  // no wind-up into it and no follow-through out of it. Ease in over the first ~12% and out over the
  // last ~18% (out is longer on purpose: recovery is slower than commitment in every real strike).
  // window.CLIP_FADE=false restores the hard cut.
  function clipFadeWeight(phase){
    if(window.CLIP_FADE === false) return 1;
    var p = phase < 0 ? 0 : (phase > 1 ? 1 : phase);
    var IN = (window.CLIP_FADE_IN != null ? window.CLIP_FADE_IN : 0.12);
    var OUT = (window.CLIP_FADE_OUT != null ? window.CLIP_FADE_OUT : 0.18);
    var w = 1;
    if(IN > 0 && p < IN) w = p / IN;
    if(OUT > 0 && p > 1 - OUT) w = Math.min(w, (1 - p) / OUT);
    return w * w * (3 - 2 * w);            // smoothstep — no linear ramp edges
  }
  window.__clipFadeWeight = clipFadeWeight;

  // ── PHASE FROM THE CLIP'S OWN LENGTH, for the GRAPPLE sites ──────────────────────────────
  // The strike path was fixed by advancing attackPhase at the capture's rate. The grapple path has
  // the same defect in four more places, each with its own hardcoded window that knows nothing
  // about the animation it is playing:
  //     stage entry / lift   clamp(stateTime / 0.55, 0, 1)      the WHOLE capture in 0.55s
  //     carry loop           (stateTime % 1.2) / 1.2            the WHOLE capture in 1.2s
  //     victim carry/deliver (grabTimer % 1.2)/1.2, /0.6        0.6s
  // A 2.15s capture through a 0.55s window plays at 3.9x; an 11s FBX bake at 20x. Same blur as the
  // strikes, in the half of the game that is supposed to look heaviest.
  // clipPhase() derives the window from the clip and clamps it to something that still reads as
  // wrestling. LOOPING clips (the carry) wrap; one-shots clamp at 1.
  window.__clipPhase = function(clip, elapsed, fallbackWindow, loop, lo, hi){
    var dur = (clip && clip.dur) || 0;
    var win = (window.CLIP_RATE === false || dur <= 0.05)
      ? (fallbackWindow || 1)
      : Math.max(lo != null ? lo : 0.45, Math.min(hi != null ? hi : 2.2, dur));
    var p = (elapsed || 0) / win;
    if (loop) return p - Math.floor(p);
    return p < 0 ? 0 : (p > 1 ? 1 : p);
  };

  // ── TWO CLIP CONVENTIONS LIVE IN ONE LIBRARY, AND THE ENGINE ASSUMED ONE ─────────────────────
  // The clip block composes `restQuat * clip`, i.e. it reads a capture's bone rotation as an OFFSET
  // FROM REST. Some of our captures are authored that way. Others store the bone's ABSOLUTE local
  // rotation, and for those the rest rotation gets applied a second time.
  // MEASURED, same clip, same phase, same rest pose, thigh direction (dirY -1 = straight down):
  //     GEN_WALK_FWD    rest*clip -0.975  DOWN     as absolute +0.999  up
  //     ZONE_PULLUP_A   rest*clip -0.977  DOWN     as absolute +1.000  up
  //     BOX_IDLE        rest*clip +0.890  UP       as absolute -0.939  DOWN
  //     COMBO_PUNCH     rest*clip +0.754  UP       as absolute -0.787  DOWN
  //     BODY_JAB_CROSS  rest*clip +0.553  UP       as absolute -0.595  DOWN
  // A Mixamo thigh sits ~169 degrees from its parent at rest, so applying that twice folds the leg
  // up over the body — which is the "crushed / legs above the hips" fighter, the GROUND defect class,
  // and the reason the grounding snap then drags the whole model under the mat chasing a foot bone
  // at head height.
  //
  // THE CONVENTION IS DERIVED FROM THE CLIP, NEVER FROM A NAME OR A LIST (owner law). A thigh in an
  // OFFSET capture passes CLOSE TO IDENTITY somewhere in its cycle — that is what "no rotation
  // relative to rest" means. A thigh in an ABSOLUTE capture carries the rest rotation baked in and
  // can never approach identity. Measured minimum over the whole clip:
  //     OFFSET family    GEN_RUN_FWD 2.3   GEN_WALK_FWD 3.3   ZONE_PULLUP_A 6.8   degrees
  //     ABSOLUTE family  DROP_KICK_1 127.8  BOXING 144.5  BODY_JAB_CROSS 148.1  COMBO_PUNCH 161.8
  //                      BOX_IDLE 165.0
  // Nothing lands between 6.8 and 127.8, so the threshold sits in a gap 120 degrees wide rather than
  // being tuned. A clip with no thigh track cannot be classified and keeps the existing behaviour.
  // `window.CLIP_ABS_DETECT = false` reverts the whole thing at runtime.
  // THE CONVENTION IS READ FROM A BANKED, MEASURED TABLE — NOT DECIDED AT RUNTIME.
  // Owner: "Convert at import/preprocess time, not by random special cases during gameplay."
  // `tools/harness/clip_truth.cjs` decides each capture STRUCTURALLY on a real rig: it assembles the
  // pose BOTH ways from the same rest pose over four phases and measures which reading leaves the
  // thighs and shins pointing DOWN. That is the property we actually care about, not a proxy for it.
  // Result over the whole library: **539 ABSOLUTE, 104 OFFSET, 330 undecided** — so the MAJORITY of
  // our captures were being composed with the rig's rest rotation applied a second time.
  //
  // TWO OFFLINE HEURISTICS WERE TRIED FIRST AND BOTH WERE WRONG. Recorded because each was plausible:
  //   1. minimum angle-to-identity of the thigh track. Separated the verified clips by 120 degrees
  //      and is CONFOUNDED — in a capoeira au the thigh genuinely reaches the orientation identity
  //      represents, so an absolute track dips near identity once and votes offset.
  //   2. median angle to identity vs to the bone's BIND rotation, per bone, bind-relative. Correct
  //      on paper and useless in practice: it assumes the animation visits rest (a boxing stance
  //      never does), and LIMB DIRECTION IS A CHAIN PROPERTY — under the absolute reading the HIPS
  //      rotation changes too, so one bone's local quaternion cannot say what the leg does.
  // An UNLISTED clip keeps the existing rest*clip behaviour, so the table can only ever improve
  // things. `window.CLIP_ABS_DETECT = false` reverts the whole thing at runtime.
  var _CONV_MIN_MARGIN = 1.0;         // decided-but-shaky rows (0.35-1.0) are banked, not applied
  window.__CLIP_CONV = { absolute:0, offset:0, unlisted:0, table:0 };
  (function loadConvTable(){
    try{
      fetch('assets/moves/clip_conventions.json').then(function(r){ return r.json(); }).then(function(j){
        window.__CLIP_CONV_TABLE = (j && j.clips) || {};
        window.__CLIP_CONV.table = Object.keys(window.__CLIP_CONV_TABLE).length;
      }).catch(function(){ window.__CLIP_CONV_TABLE = {}; });
    }catch(e){ window.__CLIP_CONV_TABLE = {}; }
  })();
  // A baked clip is a bare {keys,dur} with no name, and the SAME object is registered under several
  // keys, so identity is recovered by OBJECT IDENTITY from the registry and cached on the clip.
  // A label passed in is exactly what would be wrong.
  window.__clipConvention = function(clip){
    if (!clip) return false;
    if (clip.__conv !== undefined) return clip.__conv;
    var conv = false, T = window.__CLIP_CONV_TABLE;
    try{
      if (T){
        var keys = [], C = (window.STUDIO && window.STUDIO.clips) || null;
        if (C) for (var k in C) if (C[k] === clip) keys.push(k);
        for (var i = 0; i < keys.length; i++){
          var e = T[keys[i]] || T[String(keys[i]).toUpperCase().replace(/[^A-Z0-9]/g,'_')];
          if (e){ clip.__convName = keys[i]; clip.__convMargin = e.margin;
                  if (e.margin >= _CONV_MIN_MARGIN) conv = !!e.absolute;
                  break; }
        }
      }
    }catch(e){}
    clip.__conv = conv;
    window.__CLIP_CONV[clip.__convName ? (conv ? 'absolute' : 'offset') : 'unlisted']++;
    return conv;
  };

  window.studioApplyClipPose = function(f, clip, phase, weight){
    const tt = phase*(clip.dur||1);
    const pose = samplePose(clip, tt);
    // A caller may state its own weight (the studio scrubber wants 1 and no fade); otherwise the
    // phase decides. The joint targets AND the bone rotations share one weight so the stick figure
    // and the skeleton never disagree about how much of this move is playing.
    const w = (weight == null) ? clipFadeWeight(phase) : Math.max(0, Math.min(1, weight));
    if(pose) for(const j in pose){ const J=f.J[j]; if(!J) continue;
      if(w >= 0.999) J.set(pose[j][0],pose[j][1],pose[j][2]);
      else J.set(J.tgt.x+(pose[j][0]-J.tgt.x)*w, J.tgt.y+(pose[j][1]-J.tgt.y)*w, J.tgt.z+(pose[j][2]-J.tgt.z)*w);
    }
    f._clipDriveAt = (typeof performance!=='undefined' ? performance.now() : Date.now());
    // DORMANT TRIAGE HOOK — one property lookup per call when nothing listens (same shape as
    // window.__PL_AIM). A RENDERED DEFECT HAS TO BE TRACEABLE TO THE CLIP THAT AUTHORED THE POSE:
    // an inverted body tells you nothing on its own, but "this frame was written by THIS capture at
    // THIS time through THIS call site" is a data question with a data answer. `clip` here is a bare
    // {keys,dur} with no name — the identity is recovered from the registry by OBJECT IDENTITY on
    // the harness side, never from a label passed in, because a label is what would be wrong.
    // Everything expensive (registry scan, stack line, role) lives in the instrument, not here.
    if (window.__CLIP_TRACE){ try{ window.__CLIP_TRACE(f, clip, phase, tt, w); }catch(_e){} }
    if(f.model){ const _b=sampleBones(clip, tt); if(_b) f.model.userData.clipBones=_b; f.model.userData.clipW=w;
      // Ride the convention along with the tracks — the clip block receives a bones dictionary and
      // has no way to reach the clip object it came from.
      f.model.userData.clipAbs = (window.CLIP_ABS_DETECT === false) ? false : window.__clipConvention(clip);
      const _mph=sampleMorphs(clip, tt); if(_mph) f.model.userData.clipMorphs=_mph; }
  };

  /* ---------- live preview on fighters[0] ---------- */
  Fighter.prototype.poseStudio = function(dt){
    let pose;
    if(STUDIO.playing && STUDIO.keys.length){
      STUDIO.playT += dt;
      if(STUDIO.playT > STUDIO.dur){ STUDIO.playT = 0; }   // loop
      pose = samplePose({keys:STUDIO.keys, dur:STUDIO.dur}, STUDIO.playT) || STUDIO.work;
      STUDIO.scrub = STUDIO.playT;
      const tl=document.getElementById('stTimeline'); if(tl) tl.value=STUDIO.scrub.toFixed(2);
      lblTime();
    } else { pose = STUDIO.work; }
    if(this.model && STUDIO.playing && STUDIO.keys.length){ const _b=sampleBones({keys:STUDIO.keys,dur:STUDIO.dur}, STUDIO.playT); if(_b) this.model.userData.clipBones=_b; this.model.userData.clipW=1; const _mph=sampleMorphs({keys:STUDIO.keys,dur:STUDIO.dur}, STUDIO.playT); if(_mph) this.model.userData.clipMorphs=_mph; }
    for(const j in pose){ if(this.J[j]) this.J[j].set(pose[j][0],pose[j][1],pose[j][2]); }
  };

  /* ---------- persistence (localStorage best-effort; export/import is the durable path) ---------- */
  function saveDB(){ try{ localStorage.setItem(STORE_KEY, JSON.stringify({clips:STUDIO.clips, tunes:STUDIO.tunes})); }catch(e){} }
  function loadDB(){ try{ const r=localStorage.getItem(STORE_KEY); if(r){ const d=JSON.parse(r); if(d.clips)STUDIO.clips=d.clips; if(d.tunes)STUDIO.tunes=d.tunes; } }catch(e){} }

  /* ---------- DOM helpers ---------- */
  const $ = (id)=>document.getElementById(id);
  function lblXYZ(){ const p=STUDIO.work[STUDIO.sel]||[0,0,0];
    if($('stXv'))$('stXv').textContent=p[0].toFixed(2);
    if($('stYv'))$('stYv').textContent=p[1].toFixed(2);
    if($('stZv'))$('stZv').textContent=p[2].toFixed(2); }
  function lblTime(){ if($('stTv'))$('stTv').textContent=STUDIO.scrub.toFixed(2)+'s';
    if($('stDurv'))$('stDurv').textContent=STUDIO.dur.toFixed(2)+'s'; }
  function syncSliders(){ const p=STUDIO.work[STUDIO.sel]||[0,0,0];
    if($('stX'))$('stX').value=p[0]; if($('stY'))$('stY').value=p[1]; if($('stZ'))$('stZ').value=p[2]; lblXYZ(); }

  function renderJointChips(){
    const row=$('stJointRow'); if(!row) return; row.innerHTML='';
    J11.forEach(j=>{ const b=document.createElement('button');
      b.className='opt-chip'+(j===STUDIO.sel?' selected':''); b.textContent=LABELS[j];
      b.onclick=()=>{ STUDIO.sel=j; renderJointChips(); syncSliders(); }; row.appendChild(b); });
  }
  function renderKeyList(){
    const el=$('stKeyList'); if(!el) return;
    if(!STUDIO.keys.length){ el.innerHTML='<span style="color:#7a5a40;">No keyframes yet — pose the fighter, then SET KEYFRAME.</span>'; return; }
    el.innerHTML = 'KEYS: ' + STUDIO.keys.map(k=>'<span style="color:var(--gold);">'+k.t.toFixed(2)+'s</span>').join('  ·  ');
  }
  function renderClipList(){
    const el=$('stClipList'); if(!el) return; const names=Object.keys(STUDIO.clips);
    if(!names.length){ el.innerHTML='<div class="empty">No saved animations yet.</div>'; return; }
    el.innerHTML='';
    names.forEach(n=>{ const c=STUDIO.clips[n]; const row=document.createElement('div'); row.className='st-row';
      row.innerHTML='<span class="st-name">'+n+'</span><span class="st-meta">'+(c.keys?c.keys.length:0)+' keys · '+(c.dur||1).toFixed(1)+'s</span>';
      const load=document.createElement('button'); load.className='st-load'; load.textContent='LOAD';
      load.onclick=()=>loadClip(n);
      const del=document.createElement('button'); del.className='st-del'; del.textContent='DEL';
      del.onclick=()=>{ delete STUDIO.clips[n]; saveDB(); renderClipList(); renderClipChips(); };
      row.appendChild(load); row.appendChild(del); el.appendChild(row); });
  }
  function renderPresetList(){
    const el=$('stPresetList'); if(!el) return; const names=Object.keys(STUDIO.tunes);
    if(!names.length){ el.innerHTML='<div class="empty">No tuning presets yet.</div>'; return; }
    el.innerHTML='';
    names.forEach(n=>{ const row=document.createElement('div'); row.className='st-row';
      row.innerHTML='<span class="st-name">'+n+'</span>';
      const apply=document.createElement('button'); apply.className='st-load'; apply.textContent='APPLY';
      apply.onclick=()=>{ applyPreset(STUDIO.tunes[n]); if($('stIOMsg'))$('stIOMsg').textContent='Applied "'+n+'".'; };
      const del=document.createElement('button'); del.className='st-del'; del.textContent='DEL';
      del.onclick=()=>{ delete STUDIO.tunes[n]; saveDB(); renderPresetList(); };
      row.appendChild(apply); row.appendChild(del); el.appendChild(row); });
  }
  function renderStudio(){ renderJointChips(); syncSliders(); lblTime(); renderKeyList(); renderClipList(); renderPresetList();
    if($('stTimeline')){ $('stTimeline').max=STUDIO.dur; $('stTimeline').value=STUDIO.scrub; }
    if($('stDur'))$('stDur').value=STUDIO.dur; }

  /* ---------- pose / keyframe editing ---------- */
  function setAxis(axis, v){
    const p=STUDIO.work[STUDIO.sel]; if(!p) return; p[axis]=v;
    if(STUDIO.mirror && MIRROR[STUDIO.sel]){ const m=STUDIO.work[MIRROR[STUDIO.sel]];
      if(m){ if(axis===2) m[2]=-v; else m[axis]=v; } }
    lblXYZ();
  }
  function setKeyAtScrub(){
    const t=clamp(STUDIO.scrub,0,STUDIO.dur);
    const hit=STUDIO.keys.findIndex(k=>Math.abs(k.t-t)<0.03);
    const _bsnap=_studioBoneSnap(); const _msnap=_studioMorphSnap();
    if(hit>=0){ STUDIO.keys[hit].pose=clone(STUDIO.work); STUDIO.keys[hit].bones=_bsnap; STUDIO.keys[hit].morphs=_msnap; }
    else { STUDIO.keys.push({t, pose:clone(STUDIO.work), bones:_bsnap, morphs:_msnap}); STUDIO.keys.sort((a,b)=>a.t-b.t); }
    renderKeyList(); if($('stMsg'))$('stMsg').textContent='Keyframe set at '+t.toFixed(2)+'s ('+STUDIO.keys.length+' total).';
  }
  function delNearestKey(){
    if(!STUDIO.keys.length) return; const t=STUDIO.scrub; let bi=0,bd=1e9;
    STUDIO.keys.forEach((k,i)=>{ const d=Math.abs(k.t-t); if(d<bd){bd=d;bi=i;} });
    STUDIO.keys.splice(bi,1); renderKeyList();
  }
  function loadClip(n){ const c=STUDIO.clips[n]; if(!c) return;
    STUDIO.keys=cloneKeys(c.keys||[]); STUDIO.dur=c.dur||1; STUDIO.scrub=0; STUDIO.playing=false;
    STUDIO.work = STUDIO.keys.length ? clone(STUDIO.keys[0].pose) : clone(NEUTRAL);
    if($('stClipName'))$('stClipName').value=n; switchTab('anim'); renderStudio();
    if($('stMsg'))$('stMsg').textContent='Loaded "'+n+'" — edit and SAVE CLIP (same name overwrites).';
  }
  function _studioMoveList(){ return (typeof getMoves==='function' && typeof creatorTarget!=='undefined') ? getMoves(creatorTarget) : []; }
  function renderStudioMoveSel(){
    const sel=$('stMoveSel'); if(!sel) return; const set=_studioMoveList(); const prev=sel.value;
    sel.innerHTML=''; const o0=document.createElement('option'); o0.value=''; o0.textContent='\u2014 pick a move to edit \u2014'; sel.appendChild(o0);
    set.forEach((m,i)=>{ const o=document.createElement('option'); o.value=i; o.textContent=m.name+((m.clip&&STUDIO.clips[m.clip])?'  \u25B6':'  \u2699'); sel.appendChild(o); });
    if(prev!==''&&parseInt(prev,10)<set.length) sel.value=prev;
    if(!sel._wired){ sel._wired=true; sel.addEventListener('change', function(){ studioLoadMove(this.value); }); }
  }
  function studioLoadMove(idx){
    if(idx===''){ STUDIO._editMove=null; return; }
    const set=_studioMoveList(), m=set[parseInt(idx,10)]; if(!m) return; STUDIO._editMove=m;
    if(m.clip && STUDIO.clips[m.clip]){
      loadClip(m.clip);
      if($('stMsg'))$('stMsg').textContent='Editing "'+m.name+'" \u2014 alter the keyframes (MODEL BONES + joint sliders), then SAVE CLIP to update the move.';
    } else {
      // Procedural move = no keyframes to import. Start a FRESH animation and DO NOT attach a clip yet,
      // so the move stays intact (no broken-model snap) until you actually SAVE one.
      STUDIO.keys=[]; STUDIO.dur=1.0; STUDIO.scrub=0; STUDIO.playing=false;
      STUDIO.work = clone(NEUTRAL);
      if($('stClipName')) $('stClipName').value = m.name.toUpperCase().slice(0,24);
      if(typeof syncSliders==='function') syncSliders();
      if(typeof renderKeyList==='function') renderKeyList();
      if($('stMsg'))$('stMsg').textContent='"'+m.name+'" is procedural \u2014 pose the fighter (joint + MODEL BONES sliders), SET KEYFRAME, then SAVE CLIP to give it an animation. Until you save, the move is untouched.';
    }
    if($('stClipName') && m.clip) $('stClipName').value=m.clip;
  }
  function saveClip(){
    let n=($('stClipName')?$('stClipName').value:'').trim().toUpperCase().slice(0,24)||'MY MOVE';
    if(!STUDIO.keys.length){ if($('stMsg'))$('stMsg').textContent='Add at least one keyframe first.'; return; }
    STUDIO.clips[n]={keys:cloneKeys(STUDIO.keys), dur:STUDIO.dur}; saveDB();
    if(STUDIO._editMove){ STUDIO._editMove.clip=n; }
    renderClipList(); renderClipChips(); if(typeof renderStudioMoveSel==='function')renderStudioMoveSel();
    if($('stMsg'))$('stMsg').textContent = STUDIO._editMove ? ('Saved "'+n+'" onto '+STUDIO._editMove.name+'. It now plays in the fight.') : ('Saved "'+n+'". Attach it to a move in MOVE FORGE.');
  }

  /* ---------- tuning presets (reuse the Creative Control sliders' own plumbing) ---------- */
  const TUNE_IDS=['tune_time','tune_grav','tune_modely','tune_ringy','tune_push','tune_wob','tune_p1x','tune_p2x','grap_swing','grap_reach','grap_carryy','grap_tilt','grap_bridge','grap_gripz','knock_fall','strike_speed','strike_reach','strike_windup','strike_recover','strike_hitstop','dive_arc','dive_dur','dive_spin','dive_spring'];
  function capturePreset(){ const o={}; TUNE_IDS.forEach(id=>{ const el=$(id); if(el) o[id]=el.value; }); return o; }
  function applyPreset(o){ if(!o) return; TUNE_IDS.forEach(id=>{ const el=$(id); if(el && o[id]!=null){ el.value=o[id]; el.dispatchEvent(new Event('input',{bubbles:true})); } }); }
  function savePreset(){
    let n=($('stPresetName')?$('stPresetName').value:'').trim().toUpperCase().slice(0,24)||'MY PRESET';
    STUDIO.tunes[n]=capturePreset(); saveDB(); renderPresetList();
    if($('stIOMsg'))$('stIOMsg').textContent='Saved tuning "'+n+'".';
  }

  /* ---------- tabs ---------- */
  function switchTab(tab){
    ['anim','clips','presets'].forEach(t=>{ const p=$('st-'+t); if(p) p.style.display=(t===tab)?'block':'none'; });
    document.querySelectorAll('#studioTabs .opt-chip').forEach(c=>c.classList.toggle('selected', c.dataset.tab===tab));
    if(tab==='anim' && typeof renderStudioMoveSel==='function'){ try{ renderStudioMoveSel(); }catch(e){} }
  }

  /* ---------- Move Forge: custom-animation select update (global, called from openCreator) ---------- */
  window.animBrowserFilter = '';
  window.animBrowserPage = 0;

  window.setAnimFilter = function(cat) {
     window.animBrowserFilter = cat;
     window.animBrowserPage = 0;
     const row = document.getElementById('animCatFilters');
     if(row) {
         Array.from(row.children).forEach(btn => btn.classList.remove('selected'));
         const activeBtn = Array.from(row.children).find(btn => btn.dataset.filter === cat);
         if(activeBtn) activeBtn.classList.add('selected');
     }
     window.renderAnimBrowserList();
  };

  window.openAnimBrowser = function() {
     document.getElementById('animSearch').value = '';
     window.animBrowserPage = 0;
     window.renderAnimBrowserList();
     show('animBrowser');
  };

  window.renderAnimBrowserList = function(){
    const listEl = document.getElementById('animBrowserList');
    if(!listEl) return;
    
    const searchStr = (document.getElementById('animSearch').value || '').toLowerCase();
    
    // Combine STUDIO clips and ANIM_LIB clips
    let allClips = [];
    Object.keys(STUDIO.clips).forEach(n => {
       allClips.push({name: n, category: 'STUDIO', isStudio: true});
    });
    if (window.ANIM_LIB && window.ANIM_LIB.length) {
       window.ANIM_LIB.forEach(e => {
          allClips.push({name: e.name, category: e.category, isStudio: false});
       });
    }

    // Filter
    const filtered = allClips.filter(c => {
       if(searchStr && c.name.toLowerCase().indexOf(searchStr) === -1 && c.category.toLowerCase().indexOf(searchStr) === -1) return false;
       if(window.animBrowserFilter) {
          if (!c.category || c.category.toUpperCase() !== window.animBrowserFilter) return false;
       }
       return true;
    });

    // Pagination
    const PAGE_SIZE = 12;
    const maxPage = Math.max(0, Math.ceil(filtered.length / PAGE_SIZE) - 1);
    if (window.animBrowserPage > maxPage) window.animBrowserPage = maxPage;
    
    const startIdx = window.animBrowserPage * PAGE_SIZE;
    const paged = filtered.slice(startIdx, startIdx + PAGE_SIZE);

    // Render
    if (filtered.length === 0) {
       listEl.innerHTML = '<div style="color:#475569; font-family:\'Bebas Neue\'; font-size:32px; text-align:center; padding:60px 20px; text-shadow:1px 1px 0 #000;">NO MATCHING MOVES FOUND</div>';
    } else {
       listEl.innerHTML = paged.map(c => {
         const themeC = c.isStudio ? '#10b981' : '#3b82f6';
         const bgBase = c.isStudio ? '#064e3b11' : '#1e3a8a11';
         const bgHover = c.isStudio ? '#064e3b33' : '#1e3a8a33';
         
         return `
         <div style="display:flex; justify-content:space-between; align-items:center; background:${bgBase}; border:1px solid #1e293b; margin-bottom:12px; padding:15px; border-left:6px solid ${themeC}; border-radius:2px; transition:all 0.15s ease-out; cursor:pointer;" onmouseover="this.style.background='${bgHover}'; this.style.borderColor='${themeC}';" onmouseout="this.style.background='${bgBase}'; this.style.borderColor='#1e293b';">
            <div style="display:flex; flex-direction:column; justify-content:center;">
               <span style="color:#ffffff; font-family:'Bebas Neue'; font-size:26px; letter-spacing:1.5px; line-height:1.1; text-transform:uppercase;">${c.name}</span>
               <div style="display:flex; gap:8px; margin-top:8px;">
                   <span style="background:#0f172a; border:1px solid #334155; color:#94a3b8; font-size:10px; padding:3px 6px; font-weight:bold; letter-spacing:1px; border-radius:2px;">${c.category || 'UNCATEGORIZED'}</span>
                   <span style="background:#0f172a; border:1px solid #334155; color:${themeC}; font-size:10px; padding:3px 6px; font-weight:bold; letter-spacing:1px; border-radius:2px;">${c.isStudio ? 'STUDIO' : 'FBX LIBRARY'}</span>
               </div>
            </div>
            <button class="opt-chip" style="margin:0; background:linear-gradient(135deg, ${themeC}, #1d4ed8); color:#fff; font-size:16px; padding:10px 24px; border:none; box-shadow:0 2px 10px rgba(0,0,0,0.5); font-weight:bold;" onclick="window.selectAnim('${c.name}')">EQUIP</button>
         </div>
         `;
       }).join('');
    }

    // Update pagination info
    const info = document.getElementById('animPageInfo');
    if(info) info.textContent = `PAGE ${window.animBrowserPage + 1} OF ${maxPage + 1} (${filtered.length} TOTAL)`;
  };

  window.selectAnim = function(name) {
    window.studioMoveClip = name;
    window.renderClipChips();
    show('creator');
  };

  window.renderClipChips = function(){
    const label = document.getElementById('selectedClipName');
    if(!label) return;
    
    if (!window.studioMoveClip) {
       label.textContent = 'NONE (PROCEDURAL)';
       label.style.color = '#888';
    } else {
       label.textContent = window.studioMoveClip;
       label.style.color = 'var(--gold)';
    }

    if ($('btnLoadFbxLib')) {
       if (window.ANIM_LIB && window.ANIM_LIB.length > 0) {
           $('btnLoadFbxLib').style.display = 'none';
       } else {
           $('btnLoadFbxLib').style.display = 'block';
       }
    }
  };

  /* ---------- open / close ---------- */
  function openStudio(){
    STUDIO._from = (gameState==='pause'||gameState==='fight') ? 'pause' : 'menu';
    if(fighters[0]){ STUDIO._x0=fighters[0].x; STUDIO._f0=fighters[0].facing; }
    if(fighters[1]){ STUDIO._x1=fighters[1].x; STUDIO._v1=fighters[1].root.visible; }
    if(fighters[0]){ fighters[0].x=0; fighters[0].facing=-Math.PI/2+0.45; fighters[0].state='studio'; fighters[0].stateTime=0; }
    if(fighters[1]){ fighters[1].x=0; fighters[1].root.visible=false; if(fighters[1].shadow) fighters[1].shadow.visible=false; if(fighters[1].model) fighters[1].model.visible=false; }
    show('studio'); gameState = STUDIO._from==='pause' ? 'pause_studio' : 'menu_studio';
    switchTab('anim'); renderStudio();
  }
  function closeStudio(){
    STUDIO.playing=false;
    if(fighters[0]){ fighters[0].x=(STUDIO._x0!=null?STUDIO._x0:fighters[0].x); fighters[0].facing=(STUDIO._f0||0); fighters[0].state='idle'; }
    if(fighters[1]){ fighters[1].x=(STUDIO._x1!=null?STUDIO._x1:fighters[1].x); fighters[1].root.visible=(STUDIO._v1!==false); if(fighters[1].shadow) fighters[1].shadow.visible=true; if(fighters[1].model) fighters[1].model.visible=true; }
    if(STUDIO._from==='pause'){ gameState='pause'; show('pauseMenu'); } else { gameState='menu'; show('mainMenu'); }
  }
  window.openStudio = openStudio;

  /* ---------- wiring ---------- */
  function studioSetup(){
    loadDB();
    if($('stX')) $('stX').addEventListener('input',e=>{ if(STUDIO.playing)return; setAxis(0,+e.target.value); });
    ['stBrx','stBry','stBrz','stBsc','stBtx','stBty','stBtz','stBsx','stBsy','stBsz'].forEach(function(id){ var el=$(id); if(el)el.addEventListener('input',stWriteBone); });
    if($('stBoneSel'))$('stBoneSel').addEventListener('change',stLoadBoneSliders);
    if($('stBoneFilter'))$('stBoneFilter').addEventListener('input',function(){ stFillBoneSel(); stLoadBoneSliders(); });
    if($('stBoneRefresh'))$('stBoneRefresh').addEventListener('click',stRefreshBones);
    if($('stBoneReset'))$('stBoneReset').addEventListener('click',stResetBonePose);
    if($('stFreePose'))$('stFreePose').addEventListener('click',function(){ FREEPOSE=!FREEPOSE; if(typeof window!=='undefined')window.FREEPOSE=FREEPOSE; this.textContent='FREE POSE: '+(FREEPOSE?'ON':'OFF'); this.style.color=FREEPOSE?'#7CFC8A':''; });
    ['btnMainStudio','btnPauseStudio'].forEach(function(id){ var el=$(id); if(el)el.addEventListener('click',function(){ setTimeout(stRefreshBones,80); }); });
    if($('stY')) $('stY').addEventListener('input',e=>{ if(STUDIO.playing)return; setAxis(1,+e.target.value); });
    if($('stZ')) $('stZ').addEventListener('input',e=>{ if(STUDIO.playing)return; setAxis(2,+e.target.value); });
    if($('stMirror')) $('stMirror').addEventListener('click',()=>{ STUDIO.mirror=!STUDIO.mirror;
      $('stMirror').classList.toggle('selected',STUDIO.mirror); $('stMirror').textContent='MIRROR L/R: '+(STUDIO.mirror?'ON':'OFF'); });
    if($('stResetPose')) $('stResetPose').addEventListener('click',()=>{ STUDIO.work=clone(NEUTRAL); syncSliders(); });

    if($('stTimeline')) $('stTimeline').addEventListener('input',e=>{ STUDIO.playing=false;
      STUDIO.scrub=clamp(+e.target.value,0,STUDIO.dur); lblTime();
      if(STUDIO.keys.length){ const ps=samplePose({keys:STUDIO.keys,dur:STUDIO.dur}, STUDIO.scrub); if(ps){ STUDIO.work=clone(ps); syncSliders(); } } });
    if($('stDur')) $('stDur').addEventListener('input',e=>{ STUDIO.dur=+e.target.value;
      if($('stTimeline')) $('stTimeline').max=STUDIO.dur; if(STUDIO.scrub>STUDIO.dur)STUDIO.scrub=STUDIO.dur; lblTime(); });
    if($('stKeyAdd')) $('stKeyAdd').addEventListener('click',setKeyAtScrub);
    if($('stKeyDel')) $('stKeyDel').addEventListener('click',delNearestKey);
    if($('stClearKeys')) $('stClearKeys').addEventListener('click',()=>{ STUDIO.keys=[]; renderKeyList(); });
    if($('stPlay')) $('stPlay').addEventListener('click',()=>{ STUDIO.playing=!STUDIO.playing; STUDIO.playT=STUDIO.scrub||0;
      $('stPlay').textContent=STUDIO.playing?'\u25A0 STOP':'\u25B6 PLAY'; });
    if($('stSaveClip')) $('stSaveClip').addEventListener('click',saveClip);
    if($('stMocapFile')) $('stMocapFile').addEventListener('change', function(e){
      const file = e.target.files && e.target.files[0]; if(!file) return;
      const nameEl=$('stMocapName'); const statusEl=$('stMocapStatus');
      let clipName=(nameEl&&nameEl.value||'').trim().toUpperCase().slice(0,24);
      if(!clipName) clipName = file.name.replace(/\.(glb|gltf)$/i,'').toUpperCase().slice(0,24);
      if(statusEl) statusEl.textContent='Loading '+file.name+'...';
      const rd=new FileReader();
      rd.onload=()=>{
        importMocapGLB(rd.result, clipName, function(ok, msg){
          if(ok){
            if(statusEl) statusEl.textContent='Imported "'+msg+'" \u2014 '+(STUDIO.clips[msg].keys.length)+' keyframes.';
            if(nameEl) nameEl.value='';
            renderClipList(); renderClipChips();
          } else {
            if(statusEl) statusEl.textContent='Import failed: '+msg;
          }
        });
      };
      rd.onerror=()=>{ if(statusEl) statusEl.textContent='File read error.'; };
      rd.readAsArrayBuffer(file);
    });

    if($('stSavePreset')) $('stSavePreset').addEventListener('click',savePreset);
    if($('stExport')) $('stExport').addEventListener('click',()=>{ $('stIO').value=JSON.stringify({clips:STUDIO.clips,tunes:STUDIO.tunes}); saveDB();
      if($('stIOMsg'))$('stIOMsg').textContent='Exported. Copy the text above to back it up.'; });
    if($('stImport')) $('stImport').addEventListener('click',()=>{ try{ const d=JSON.parse($('stIO').value);
        if(d.clips) for(const k in d.clips) STUDIO.clips[k]=d.clips[k];
        if(d.tunes) for(const k in d.tunes) STUDIO.tunes[k]=d.tunes[k];
        saveDB(); renderClipList(); renderPresetList(); renderClipChips();
        if($('stIOMsg'))$('stIOMsg').textContent='Imported successfully.'; }
      catch(e){ if($('stIOMsg'))$('stIOMsg').textContent='Could not parse that text.'; } });

    document.querySelectorAll('#studioTabs .opt-chip').forEach(c=>c.addEventListener('click',()=>switchTab(c.dataset.tab)));
    if($('stDone')) $('stDone').addEventListener('click',closeStudio);
    if($('studioClose')) $('studioClose').addEventListener('click',closeStudio);

    const pauseBtn=$('btnPauseStudio'); if(pauseBtn) pauseBtn.addEventListener('click',openStudio);
    const mainBtn=$('btnMainStudio');   if(mainBtn)  mainBtn.addEventListener('click',openStudio);
  }

  if(document.readyState==='loading') document.addEventListener('DOMContentLoaded',studioSetup);
  else studioSetup();
})();
/* ============================================================================
   BANNON DIRECTOR — in-canvas creative control
   • THROW / POUR substance tester (particle-based; viscosity drives stick/drip/
     splash/pile). Particles stick to and FOLLOW the fighter's body as it moves.
   • IMPACT JIGGLE — reuses the rig's wobble layer; hits produce secondary motion.
   • TRANSFORM — live orientation + scale for loaded GLB models.
   Physics is pure scalar math (no THREE) so it is unit-testable; THREE is only
   touched by ensureInit()/render, lazily, so the module loads even without it.
   ============================================================================ */
(function(){
  const SUBS = {
    BLOOD:   {color:[0.55,0.02,0.03], opacity:0.92, visc:0.82, size:0.045, stick:0.85, grav:1.0,  count:18, spread:0.5},
    WATER:   {color:[0.25,0.6,0.95],  opacity:0.45, visc:0.05, size:0.04,  stick:0.08, grav:1.0,  count:26, spread:0.7},
    SLIME:   {color:[0.3,0.85,0.2],   opacity:0.85, visc:0.92, size:0.07,  stick:0.92, grav:0.85, count:16, spread:0.5},
    MUCUS:   {color:[0.75,0.82,0.35], opacity:0.7,  visc:0.86, size:0.06,  stick:0.8,  grav:0.9,  count:14, spread:0.5},
    OIL:     {color:[0.07,0.06,0.05], opacity:0.85, visc:0.6,  size:0.045, stick:0.7,  grav:1.0,  count:18, spread:0.5},
    MUD:     {color:[0.32,0.2,0.1],   opacity:1.0,  visc:0.7,  size:0.05,  stick:0.78, grav:1.05, count:18, spread:0.55},
    SAND:    {color:[0.78,0.66,0.4],  opacity:1.0,  visc:0.12, size:0.03,  stick:0.18, grav:1.1,  count:40, spread:0.8},
    SNOW:    {color:[0.95,0.96,1.0],  opacity:0.95, visc:0.2,  size:0.035, stick:0.35, grav:0.45, count:36, spread:0.9},
    SNOWBALL:{color:[0.96,0.97,1.0],  opacity:1.0,  visc:0.3,  size:0.12,  stick:0.4,  grav:1.0,  count:4,  spread:0.25}
  };
  const GROUND = 0.05;
  const STORE = 'bannonDirectorV1';

  const D = window.DIRECTOR = {
    jiggle: 1.0, soft: 1.0, boneStore:{}, partStore:{}, morphStore:{}, faceExpr:{}, faceExprBones:{}, metrics:{}, combat:{bounce:0.6,guard:0.4,sway:0.5,speed:1,windup:1,weight:1,hip:1},
    tf: { p1:{yaw:0,pitch:0,roll:0,scale:1,y:0}, p2:{yaw:0,pitch:0,roll:0,scale:1,y:0} },
    cur: Object.assign({hue:0, hueVar:0.05, hueCycle:0}, JSON.parse(JSON.stringify(SUBS.BLOOD))),
    curName:'BLOOD', mode:'throw', target:'p1', pouring:false,
    _inited:false, MAX:700, slots:null, im:null, dummy:null, _hue:0, _cur:0
  };

  /* ---------- color ---------- */
  function hsl2rgb(h,s,l){ h=((h%1)+1)%1; const a=s*Math.min(l,1-l);
    const f=n=>{const k=(n+h*12)%12; return l-a*Math.max(-1,Math.min(k-3,Math.min(9-k,1)));};
    return [f(0),f(8),f(4)]; }

  /* ---------- persistence ---------- */
  function save(){ try{ localStorage.setItem(STORE, JSON.stringify({jiggle:D.jiggle,soft:D.soft,tf:D.tf,cur:D.cur,curName:D.curName,boneStore:D.boneStore,partStore:D.partStore,morphStore:D.morphStore,faceExpr:D.faceExpr,faceExprBones:D.faceExprBones,metrics:D.metrics,combat:D.combat})); }catch(e){} }
  function load(){ try{ const r=localStorage.getItem(STORE); if(r){ const d=JSON.parse(r);
    if(d.jiggle!=null)D.jiggle=d.jiggle; if(d.soft!=null)D.soft=d.soft; if(d.tf)D.tf=d.tf;
    if(d.cur)D.cur=d.cur; if(d.curName)D.curName=d.curName; if(d.boneStore)D.boneStore=d.boneStore; if(d.partStore)D.partStore=d.partStore; if(d.morphStore)D.morphStore=d.morphStore; if(d.faceExpr)D.faceExpr=d.faceExpr; if(d.faceExprBones)D.faceExprBones=d.faceExprBones; if(d.metrics)D.metrics=d.metrics; if(d.combat)Object.assign(D.combat,d.combat); } }catch(e){} }

  /* ---------- PURE physics (no THREE) — unit-testable ---------- */
  // particle: {px,py,pz, vx,vy,vz, size, life, stuck, fi, j, ox,oy,oz, settled}
  // spheres:  [{x,y,z,r, fi,j}]   GROUND: float
  function stepParticle(p, dt, spheres, opt){
    opt = opt || {}; const grav = (opt.grav!=null?opt.grav:1)* -22;
    const visc = opt.visc!=null?opt.visc:0.5;
    p.life -= dt; p._hit=null;
    if(p.stuck){
      // drip down the body; low viscosity drips fast, high viscosity barely moves
      const drip = (1-visc)*0.55*dt;
      p.oy -= drip; p.ox *= (1-0.6*dt); p.oz *= (1-0.6*dt);
      if(p.oy < -0.45){ p.stuck=false; p.vx=0; p.vy=-0.2; p.vz=0; }  // slides off, falls
      return;
    }
    if(p.settled) return;                                   // resting on floor
    // integrate
    p.vy += grav*dt;
    const drag = Math.pow(0.985, dt*60);
    p.vx*=drag; p.vy*=drag; p.vz*=drag;
    p.px += p.vx*dt; p.py += p.vy*dt; p.pz += p.vz*dt;
    // body collision
    for(let i=0;i<spheres.length;i++){ const s=spheres[i];
      const dx=p.px-s.x, dy=p.py-s.y, dz=p.pz-s.z; const rr=s.r+p.size;
      const d2=dx*dx+dy*dy+dz*dz;
      if(d2 < rr*rr){ const d=Math.sqrt(d2)||1e-4, nx=dx/d,ny=dy/d,nz=dz/d;
        p.px=s.x+nx*rr; p.py=s.y+ny*rr; p.pz=s.z+nz*rr;
        p._hit={fi:s.fi,dx:-nx,dy:-ny,dz:-nz};
        if(Math.random() < (opt.stick!=null?opt.stick:0.5)){          // stick to body
          p.stuck=true; p.fi=s.fi; p.j=s.j; p.ox=p.px-s.x; p.oy=p.py-s.y; p.oz=p.pz-s.z;
        } else {                                                       // bounce off
          const vd=p.vx*nx+p.vy*ny+p.vz*nz, rest=0.25*(1-visc);
          p.vx-=(1+rest)*vd*nx; p.vy-=(1+rest)*vd*ny; p.vz-=(1+rest)*vd*nz;
          p.life=Math.min(p.life, 0.6+visc);
        }
        return;
      }
    }
    // floor
    if(p.py <= GROUND+p.size){ p.py=GROUND+p.size;
      if((opt.stick!=null?opt.stick:0.3) > 0.5 || visc>0.55){ p.settled=true; p.vx=p.vy=p.vz=0; } // pools/piles
      else { p.vy*=-0.2*(1-visc); p.vx*=0.6; p.vz*=0.6; p.life=Math.min(p.life,0.5); }            // splash & fade
    }
  }
  D._stepParticle = stepParticle;   // exposed for tests

  /* ---------- THREE-dependent init / render ---------- */
  D.ensureInit = function(){
    if(this._inited) return true;
    if(typeof THREE==='undefined' || typeof scene==='undefined' || !scene) return false;
    const geo=new THREE.SphereGeometry(1,8,6);
    const mat=new THREE.MeshPhongMaterial({transparent:true, opacity:0.9, shininess:40, depthWrite:false});
    this.im=new THREE.InstancedMesh(geo, mat, this.MAX);
    this.im.instanceMatrix.setUsage(THREE.DynamicDrawUsage);
    this.im.frustumCulled=false; scene.add(this.im);
    // v154 PERF — MEASURED: this buffer was 56,000 triangles, 41% OF THE WHOLE FRAME, in a match
    // with ZERO blood and ZERO sweat on screen. An InstancedMesh rasterises `count` instances no
    // matter what their matrices say; scaling a particle to 0 hides it and still pays for its 80
    // triangles. `count` is the only thing the GPU reads. It starts at 0 and D.update raises it to
    // the live high-water mark each frame.
    this.im.count=0; this.im.visible=false;
    this.dummy=new THREE.Object3D(); this.slots=new Array(this.MAX).fill(null);
    // hide all
    this.dummy.scale.setScalar(0); this.dummy.updateMatrix();
    for(let i=0;i<this.MAX;i++) this.im.setMatrixAt(i,this.dummy.matrix);
    this._UP=new THREE.Vector3(0,1,0); this._norm=new THREE.Vector3(); this._sq=new THREE.Quaternion();
    this.im.instanceMatrix.needsUpdate=true; this._inited=true; return true;
  };

  function bodySpheres(){
    const out=[]; const R={head:0.16,chest:0.22,pelvis:0.20,shL:0.12,shR:0.12,elL:0.09,elR:0.09,
      haL:0.10,haR:0.10,hipL:0.13,hipR:0.13,knL:0.10,knR:0.10,ftL:0.09,ftR:0.09};
    if(typeof fighters==='undefined') return out;
    for(let fi=0; fi<fighters.length; fi++){ const f=fighters[fi]; if(!f||!f.J) continue;
      if(D.target==='p1'&&fi!==0) continue; if(D.target==='p2'&&fi!==1) continue;
      for(const j in R){ try{ const w=f.worldJoint(j); out.push({x:w.x,y:w.y,z:w.z,r:R[j],fi:fi,j:j}); }catch(e){} } }
    return out;
  }

  function spawn(n){
    if(!D.ensureInit()) return;
    const c=D.cur; const tgtIdx = D.target==='p2'?[1]:D.target==='both'?[0,1]:[0];
    for(let k=0;k<n;k++){
      const fi=tgtIdx[k%tgtIdx.length]; const f=(typeof fighters!=='undefined')&&fighters[fi]; if(!f) continue;
      let cx=0,cy=1.2,cz=0; try{ const c2=f.worldJoint('chest'); cx=c2.x; cy=c2.y; cz=c2.z; }catch(e){}
      let px,py,pz,vx,vy,vz;
      if(D.mode==='pour'){
        px=cx+(Math.random()-0.5)*0.25; py=cy+1.0+Math.random()*0.3; pz=cz+(Math.random()-0.5)*0.25;
        vx=(Math.random()-0.5)*0.3; vy=-0.4-Math.random()*0.4; vz=(Math.random()-0.5)*0.3;
      } else { // throw from the viewer's side, aimed at the torso with spread
        let dirx=0,dirz=1; if(typeof camera!=='undefined'&&camera){ dirx=camera.position.x-cx; dirz=camera.position.z-cz; const dl=Math.hypot(dirx,dirz)||1; dirx/=dl; dirz/=dl; }
        px=cx+dirx*2.2+(Math.random()-0.5)*0.4; py=cy+0.7+(Math.random()-0.5)*0.5; pz=cz+dirz*2.2+(Math.random()-0.5)*0.4;
        const sp=6.5+Math.random()*1.5, jx=(Math.random()-0.5)*c.spread, jy=(Math.random()-0.5)*c.spread, jz=(Math.random()-0.5)*c.spread;
        vx=(cx-px)/2.2*sp+jx; vy=(cy-py)/2.2*sp+jy+1.0; vz=(cz-pz)/2.2*sp+jz;
      }
      // color: full hue rainbow only while cycling (color-frequency); otherwise jitter around the substance color
      const clampc=x=>x<0?0:x>1?1:x;
      let col;
      if(c.hueCycle>0){ col=hsl2rgb((c.hue + D._hue + (Math.random()-0.5)*c.hueVar*2)%1, 0.85, 0.5); }
      else { const jv=(Math.random()-0.5)*c.hueVar; col=[clampc(c.color[0]+jv), clampc(c.color[1]+jv*0.6), clampc(c.color[2]+jv*0.4)]; }
      // place in slot
      const s=D._cur; D._cur=(D._cur+1)%D.MAX;
      const sz=c.size*(0.7+Math.random()*0.6);
      D.slots[s]={px,py,pz,vx,vy,vz,size:sz,life:7+Math.random()*4,stuck:false,settled:false,fi,j:null,ox:0,oy:0,oz:0};
      const cc=new THREE.Color(col[0],col[1],col[2]); D.im.setColorAt(s,cc);
    }
    if(D.im.instanceColor) D.im.instanceColor.needsUpdate=true;
    D.im.material.opacity=D.cur.opacity;
    D.im.material.shininess=(D.curName==='SAND'||D.curName==='SNOW'||D.curName==='MUD'||D.curName==='SNOWBALL')?6:55;
  }
  D.throwBurst=function(){ spawn(Math.round(D.cur.count)); };
  D.clearAll=function(){ if(!D._inited) return; for(let i=0;i<D.MAX;i++){ D.slots[i]=null; D.dummy.scale.setScalar(0); D.dummy.updateMatrix(); D.im.setMatrixAt(i,D.dummy.matrix);} D.im.instanceMatrix.needsUpdate=true; D.im.count=0; D.im.visible=false; };

  let _pourAcc=0;
  D.update=function(dt){
    if(!this._inited){ if(!this.ensureInit()) return; }
    if(this.cur.hueCycle>0){ this._hue=(this._hue+dt*this.cur.hueCycle)%1; }
    if(this.pouring){ _pourAcc+=dt; while(_pourAcc>0.03){ _pourAcc-=0.03; spawn(2); } }
    const spheres=bodySpheres(); const opt={grav:this.cur.grav, visc:this.cur.visc, stick:this.cur.stick}; const imp={};
    const dm=this.dummy; let anyMat=false; let hi=0;   // hi = highest LIVE slot + 1 -> im.count
    for(let i=0;i<this.MAX;i++){ const p=this.slots[i]; if(!p) continue;
      if(p.stuck && typeof fighters!=='undefined' && fighters[p.fi]){ try{ const w=fighters[p.fi].worldJoint(p.j); p.px=w.x+p.ox; p.py=w.y+p.oy; p.pz=w.z+p.oz; }catch(e){} }
      stepParticle(p, dt, spheres, opt);
      if(p._hit){ const _h=p._hit; const _a=imp[_h.fi]||(imp[_h.fi]={x:0,y:0,z:0,m:0}); _a.x+=_h.dx;_a.y+=_h.dy;_a.z+=_h.dz;_a.m+=p.size; }
      if(p.life<=0){ this.slots[i]=null; dm.scale.setScalar(0); dm.updateMatrix(); this.im.setMatrixAt(i,dm.matrix); anyMat=true; continue; }
      const fade=p.life<1?Math.max(0.05,p.life):1; const _z=p.size*fade;
      dm.position.set(p.px,p.py,p.pz);
      if(p.settled){ dm.quaternion.set(0,0,0,1); dm.scale.set(_z*1.7,_z*0.35,_z*1.7); }
      else if(p.stuck){ this._norm.set(p.ox,p.oy,p.oz); if(this._norm.lengthSq()<1e-6)this._norm.set(0,1,0); this._norm.normalize(); this._sq.setFromUnitVectors(this._UP,this._norm); dm.quaternion.copy(this._sq); dm.scale.set(_z*1.5,_z*0.5,_z*1.5); }
      else { dm.quaternion.set(0,0,0,1); dm.scale.setScalar(_z); }
      dm.updateMatrix(); this.im.setMatrixAt(i,dm.matrix); anyMat=true; hi=i+1;
    }
    // draw exactly as many instances as there are live particles — 0 when nothing is bleeding
    if(this.im.count!==hi){ this.im.count=hi; this.im.visible=(hi>0); }
    for(const _fi in imp){ const _a=imp[_fi]; const _ff=(typeof fighters!=='undefined')&&fighters[_fi]; if(_ff&&_ff.kickWobble){ const _L=Math.hypot(_a.x,_a.y,_a.z)||1; _ff.kickWobble('body',_a.x/_L,_a.y/_L,_a.z/_L, Math.min(0.5,_a.m*1.4)); } }
    if(anyMat) this.im.instanceMatrix.needsUpdate=true;
  };

  /* ---------- DOM helpers ---------- */
  const $=id=>document.getElementById(id);
  function sw(){ const c=D.cur.color; if($('dSwatch')) $('dSwatch').style.background='rgb('+(c[0]*255|0)+','+(c[1]*255|0)+','+(c[2]*255|0)+')'; }
  function lbls(){ const c=D.cur;
    set('dHueV',(c.hue*360|0)+'°'); set('dVarV',c.hueVar.toFixed(2)); set('dOpV',c.opacity.toFixed(2));
    set('dViscV',c.visc.toFixed(2)); set('dSizeV',c.size.toFixed(3)); set('dStickV',c.stick.toFixed(2));
    set('dGravV',c.grav.toFixed(2)); set('dCountV',Math.round(c.count)); set('dCycV',c.hueCycle.toFixed(2));
    set('dJigV',D.jiggle.toFixed(2)); set('dSoftV',D.soft.toFixed(2)); sw(); }
  function set(id,v){ if($(id))$(id).textContent=v; }
  function syncSubSliders(){ const c=D.cur;
    val('dHue',c.hue);val('dVar',c.hueVar);val('dOp',c.opacity);val('dVisc',c.visc);val('dSize',c.size);
    val('dStick',c.stick);val('dGrav',c.grav);val('dCount',c.count);val('dCyc',c.hueCycle); lbls(); }
  function val(id,v){ if($(id))$(id).value=v; }

  function applySub(name){ const s=SUBS[name]; if(!s) return; D.curName=name;
    D.cur=Object.assign({hue:rgb2hue(s.color), hueVar:0.05, hueCycle:0}, JSON.parse(JSON.stringify(s)));
    D._baseHue=D.cur.hue; syncSubSliders(); save();
    document.querySelectorAll('#dSubRow .opt-chip').forEach(b=>b.classList.toggle('selected', b.dataset.sub===name)); }
  function rgb2hue(c){ const r=c[0],g=c[1],b=c[2],mx=Math.max(r,g,b),mn=Math.min(r,g,b),d=mx-mn; if(d<1e-4)return 0;
    let h; if(mx===r)h=((g-b)/d)%6; else if(mx===g)h=(b-r)/d+2; else h=(r-g)/d+4; h/=6; return (h+1)%1; }

  /* ---------- TRANSFORM tab ---------- */
  function tfSide(){ return D.target==='p2'?'p2':'p1'; }
  function syncTf(){ const t=D.tf[tfSide()];
    val('dYaw',t.yaw);val('dPitch',t.pitch);val('dRoll',t.roll);val('dScale',t.scale);val('dYoff',t.y);
    set('dYawV',t.yaw+'°');set('dPitchV',t.pitch+'°');set('dRollV',t.roll+'°');set('dScaleV',t.scale.toFixed(2)+'×');set('dYoffV',t.y.toFixed(2)); }

  /* ---------- tabs ---------- */
  function tab(t){ ['throw','jiggle','tf','bones','combat','parts','face','body'].forEach(x=>{ const p=$('d-'+x); if(p)p.style.display=(x===t)?'block':'none'; }); if(t==='bones')refreshBones(); if(t==='parts')refreshParts(); if(t==='face')refreshFace(); if(t==='body')refreshBodyMetrics();
    document.querySelectorAll('#dirTabs .opt-chip').forEach(c=>c.classList.toggle('selected',c.dataset.dtab===t)); if(t==='tf')syncTf(); }

  /* ---------- BONES (per-bone control of a loaded GLB) ---------- */
  function dBoneFighter(){ if(typeof fighters==='undefined')return null; return D.target==='p2'?fighters[1]:fighters[0]; }
  /* ---------- BODY METRICS LAB ---------- */
  function _metKey(){ return D.target==='p2'?'p2':'p1'; }
  function applyBodyOverride(f){ if(!f)return; const o=D.metrics&&D.metrics[_metKey()]; f._metricScale=(o&&o.scale!=null)?o.scale:1.0; f._gripScale=(o&&o.grip!=null)?o.grip:1.0; if(f.measureBody)f.measureBody(); }
  function refreshBodyMetrics(){ const f=dBoneFighter(); const rd=$('dBodyRead'); if(!rd)return;
    if(!f){ rd.textContent='No fighter loaded.'; return; }
    applyBodyOverride(f); const m=f.metrics||(f.measureBody&&f.measureBody()); if(!m){ rd.textContent='No metrics.'; return; }
    rd.innerHTML='HEIGHT <b style="color:var(--gold)">'+m.m.height.toFixed(2)+'m</b> &nbsp; ARM <b style="color:var(--gold)">'+m.m.arm.toFixed(2)+'m</b> &nbsp; REACH <b style="color:var(--gold)">'+(m.m.reach*m.scale).toFixed(2)+'m</b><br>TORSO '+m.m.torso.toFixed(2)+'m &nbsp; LEG '+m.m.leg.toFixed(2)+'m &nbsp; HEAD '+m.m.head.toFixed(2)+'m &nbsp; GRIP ×'+m.gripScale.toFixed(2);
    if($('dReach')){ $('dReach').value=m.scale; if($('dReachV'))$('dReachV').textContent=(+m.scale).toFixed(2); }
    if($('dGrip')){ $('dGrip').value=m.gripScale; if($('dGripV'))$('dGripV').textContent=(+m.gripScale).toFixed(2); } }
  function setBodyOverride(scale,grip){ const f=dBoneFighter(); if(!f)return; if(!D.metrics)D.metrics={}; const k=_metKey(); const o=D.metrics[k]||(D.metrics[k]={scale:1,grip:1}); if(scale!=null)o.scale=scale; if(grip!=null)o.grip=grip; applyBodyOverride(f); refreshBodyMetrics(); save(); }
  function resetBody(){ if(!D.metrics)D.metrics={}; D.metrics[_metKey()]={scale:1,grip:1}; setBodyOverride(1,1); }
  function curBoneOv(){ const f=dBoneFighter(); if(!f||!f.model)return null; if(!f.model.userData.boneOverrides)f.model.userData.boneOverrides={}; return f.model.userData.boneOverrides; }
  let _allBones=[];
  function refreshBones(){ const f=dBoneFighter(); const info=$('dBoneInfo'); if(!$('dBoneSel'))return; _allBones=[];
    if(!f||!f.model){ if(info)info.textContent='No GLB model on this fighter. Load one in FIGHTER MODELS, then REFRESH.'; fillBoneSel(); return; }
    try{ f.model.traverse(o=>{ if(o.isBone)_allBones.push({name:o.name||'(bone)', key:(o.userData&&o.userData.boneKey)||(o.name||'').toLowerCase()}); }); }catch(e){}
    if(!_allBones.length){ if(info)info.textContent='This model has no bones (static mesh).'; fillBoneSel(); return; }
    if(info)info.textContent=_allBones.length+' bones \u2014 type to filter (finger, jaw, eye), pick one, then rotate.';
    fillBoneSel(); loadBoneToSliders(); }
  function fillBoneSel(){ const sel=$('dBoneSel'); if(!sel)return; const q=($('dBoneFilter')?$('dBoneFilter').value:'').toLowerCase().trim(); sel.innerHTML=''; let n=0;
    _allBones.forEach(b=>{ if(q && b.name.toLowerCase().indexOf(q)<0 && b.key.indexOf(q)<0) return; const o=document.createElement('option'); o.value=b.key; o.textContent=b.name+(b.key.indexOf('~')>=0?' #'+b.key.split('~')[1]:''); sel.appendChild(o); n++; });
    if(q){ const inf=$('dBoneInfo'); if(inf) inf.textContent=n+' / '+_allBones.length+' bones match "'+q+'".'; } }
  function boneLbls(){ const g=id=>($(id)?$(id).value:0); set('dBrxV',Math.round(g('dBrx'))+'\u00b0'); set('dBryV',Math.round(g('dBry'))+'\u00b0'); set('dBrzV',Math.round(g('dBrz'))+'\u00b0'); set('dBscV',(+g('dBsc')).toFixed(2)+'\u00d7'); set('dBtxV',(+g('dBtx')).toFixed(3)); set('dBtyV',(+g('dBty')).toFixed(3)); set('dBtzV',(+g('dBtz')).toFixed(3)); set('dBsxV',(+g('dBsx')).toFixed(2)+'\u00d7'); set('dBsyV',(+g('dBsy')).toFixed(2)+'\u00d7'); set('dBszV',(+g('dBsz')).toFixed(2)+'\u00d7'); }
  function loadBoneToSliders(){ const sel=$('dBoneSel'); if(!sel)return; const ov=curBoneOv(); const o=(ov&&ov[sel.value])||{}; const deg=r=>((r||0)*180/Math.PI);
    val('dBrx',deg(o.rx)); val('dBry',deg(o.ry)); val('dBrz',deg(o.rz)); val('dBsc',o.sc==null?1:o.sc); val('dBtx',o.tx||0); val('dBty',o.ty||0); val('dBtz',o.tz||0); val('dBsx',o.sx==null?1:o.sx); val('dBsy',o.sy==null?1:o.sy); val('dBsz',o.sz==null?1:o.sz); boneLbls(); }
  function writeBone(){ const sel=$('dBoneSel'); const f=dBoneFighter(); if(!sel||!f||!f.model)return; const ov=curBoneOv(); const rad=d=>(+d)*Math.PI/180;
    ov[sel.value]={rx:rad($('dBrx').value),ry:rad($('dBry').value),rz:rad($('dBrz').value),sc:+$('dBsc').value,tx:+$('dBtx').value,ty:+$('dBty').value,tz:+$('dBtz').value,sx:+$('dBsx').value,sy:+$('dBsy').value,sz:+$('dBsz').value};
    const url=f.model.userData.url; if(url)D.boneStore[url]=ov; save(); boneLbls(); }
  function resetBone(){ const sel=$('dBoneSel'); const ov=curBoneOv(); if(sel&&ov)delete ov[sel.value]; loadBoneToSliders(); save(); }
  function resetAllBones(){ const f=dBoneFighter(); if(f&&f.model){ f.model.userData.boneOverrides={}; const url=f.model.userData.url; if(url)D.boneStore[url]={}; } loadBoneToSliders(); save(); }
  /* ---------- FACE MIX (blend-shape expressions) ---------- */
  function morphStoreFor(f){ if(!f||!f.model)return {}; const url=f.model.userData.url; if(url){ if(!D.morphStore[url])D.morphStore[url]=f.model.userData.morphStore||{}; f.model.userData.morphStore=D.morphStore[url]; return D.morphStore[url]; } if(!f.model.userData.morphStore)f.model.userData.morphStore={}; return f.model.userData.morphStore; }
  function renderExprSel(){ const sel=$('dExprSel'); if(!sel)return; sel.innerHTML=''; const o0=document.createElement('option'); o0.value=''; o0.textContent='\u2014 saved expressions \u2014'; sel.appendChild(o0); Object.keys(D.faceExpr||{}).forEach(n=>{ const o=document.createElement('option'); o.value=n; o.textContent=n; sel.appendChild(o); }); }
  function refreshFace(){ const f=dBoneFighter(); const wrap=$('dFaceList'); const info=$('dFaceInfo'); if(!wrap)return; wrap.innerHTML='';
    if(!f||!f.model){ if(info)info.textContent='No GLB on this fighter. Load one in FIGHTER MODELS, then REFRESH.'; renderExprSel(); return; }
    const names=(f.model.userData.morphNames)||[];
    if(!names.length){ if(info)info.textContent='This model has no blend shapes. Face mixing needs a model rigged with morph targets \u2014 for bone-based faces use the BONES / FACE tab.'; renderExprSel(); return; }
    const store=morphStoreFor(f); if(info)info.textContent=names.length+' blend shapes \u2014 mix them into an expression (auto-saved per model).';
    names.forEach(function(nm){ const row=document.createElement('div'); row.style.margin='8px 0';
      const lab=document.createElement('div'); lab.className='field-label'; lab.innerHTML=nm+' <span style="float:right;color:var(--fire)">'+Math.round((store[nm]||0)*100)+'%</span>';
      const sl=document.createElement('input'); sl.type='range'; sl.min=0; sl.max=1; sl.step=0.01; sl.value=store[nm]||0; sl.style.width='100%';
      sl.addEventListener('input',function(){ store[nm]=+sl.value; const url=f.model.userData.url; if(url)D.morphStore[url]=store; const sp=lab.querySelector('span'); if(sp)sp.textContent=Math.round(sl.value*100)+'%'; save(); });
      row.appendChild(lab); row.appendChild(sl); wrap.appendChild(row); });
    renderExprSel(); }
  var _FACE_RX=/jaw|lip|mouth|teeth|tongue|brow|cheek|eye|lid|nose|nostril|nasolabial|orbit|chin|forehead|temple|smile|frown|sneer|squint|blink|dimple|nasal|cranium|skull|face|head/;
  function captureFaceBones(f){ var out={}; try{ var ov=f&&f.model&&f.model.userData.boneOverrides; if(!ov)return out; for(var k in ov){ if(_FACE_RX.test(k)) out[k]=JSON.parse(JSON.stringify(ov[k])); } }catch(e){} return out; }
  function applyFaceBones(f, eb){ try{ if(!f||!f.model)return; if(!f.model.userData.boneOverrides)f.model.userData.boneOverrides={}; var ov=f.model.userData.boneOverrides; for(var k in ov){ if(_FACE_RX.test(k)) delete ov[k]; } for(var k2 in (eb||{})){ ov[k2]=JSON.parse(JSON.stringify(eb[k2])); } }catch(e){} }
  function saveExpr(){ const f=dBoneFighter(); if(!f||!f.model)return; let n=($('dExprName')?$('dExprName').value:'').trim().toUpperCase().slice(0,24); if(!n){ if($('dFaceInfo'))$('dFaceInfo').textContent='Name the expression first.'; return; } D.faceExpr[n]=JSON.parse(JSON.stringify(morphStoreFor(f))); D.faceExprBones=D.faceExprBones||{}; D.faceExprBones[n]=captureFaceBones(f); save(); renderExprSel(); if($('dFaceInfo'))$('dFaceInfo').textContent='Saved expression "'+n+'".'; }
  function loadExpr(n){ const f=dBoneFighter(); if(!f||!f.model||!D.faceExpr||!D.faceExpr[n])return; const e=D.faceExpr[n]; const store=morphStoreFor(f); for(const k in store)delete store[k]; for(const k in e)store[k]=e[k]; const url=f.model.userData.url; if(url)D.morphStore[url]=store; applyFaceBones(f, (D.faceExprBones&&D.faceExprBones[n])||{}); save(); refreshFace(); }
  function resetFace(){ const f=dBoneFighter(); if(!f||!f.model)return; const store=morphStoreFor(f); for(const k in store)delete store[k]; const url=f.model.userData.url; if(url)D.morphStore[url]={}; save(); refreshFace(); }
  /* ---------- COMBAT dials + PARTS toggle ---------- */
  function syncCombat(){ const c=D.combat; const set2=(id,v,suf)=>{ if($(id))$(id).value=v; if($(id+"V"))$(id+"V").textContent=(suf==='x'?(+v).toFixed(2)+'\u00d7':v); };
    set2("dcBounce",c.bounce); set2("dcGuard",c.guard); set2("dcSway",c.sway);
    set2("dcSpeed",c.speed,"x"); set2("dcWindup",c.windup,"x"); set2("dcWeight",c.weight,"x"); set2("dcHip",c.hip,"x"); }
  function partStoreFor(f){ const url=f.model&&f.model.userData.url; if(!url)return {}; if(!D.partStore[url])D.partStore[url]={}; return D.partStore[url]; }
  function refreshParts(){ const f=dBoneFighter(); const list=$("dPartList"); const info=$("dPartInfo"); if(!list)return; list.innerHTML="";
    if(!f||!f.model){ if(info)info.textContent="No GLB model on this fighter. Load one in FIGHTER MODELS, then REFRESH."; return; }
    const meshes=[]; try{ f.model.traverse(o=>{ if(o.isMesh&&o.name)meshes.push(o); }); }catch(e){}
    if(!meshes.length){ if(info)info.textContent="No named mesh parts found on this model."; return; }
    if(info)info.textContent=meshes.length+" parts \u2014 tap to show/hide.";
    const store=partStoreFor(f);
    meshes.forEach(o=>{ const row=document.createElement("div"); row.className="st-row";
      row.innerHTML='<span class="st-name" style="font-size:13px;">'+o.name+'</span>';
      const btn=document.createElement("button"); btn.className=o.visible?"st-load":"st-del"; btn.textContent=o.visible?"SHOWN":"HIDDEN";
      btn.onclick=()=>{ o.visible=!o.visible; if(o.visible)delete store[o.name]; else store[o.name]=true; const url=f.model.userData.url; if(url)D.partStore[url]=store; save(); btn.className=o.visible?"st-load":"st-del"; btn.textContent=o.visible?"SHOWN":"HIDDEN"; };
      row.appendChild(btn); list.appendChild(row); }); }
  /* ---------- open / close ---------- */
  function open(){ D._from=(gameState==='pause'||gameState==='fight')?'pause':'menu';
    show('director'); gameState=D._from==='pause'?'pause_dir':'menu_dir';
    applyChips(); syncSubSliders(); syncTf(); syncCombat(); tab('throw'); }
  function close(){ D.pouring=false; if($('dPour'))$('dPour').textContent='POUR (hold stream)';
    if(D._from==='pause'){ gameState='pause'; show('pauseMenu'); } else { gameState='menu'; show('mainMenu'); } }
  window.openDirector=open;

  function applyChips(){
    document.querySelectorAll('#dTargetRow .opt-chip').forEach(b=>b.classList.toggle('selected',b.dataset.tg===D.target));
    document.querySelectorAll('#dModeRow .opt-chip').forEach(b=>b.classList.toggle('selected',b.dataset.md===D.mode));
    document.querySelectorAll('#dSubRow .opt-chip').forEach(b=>b.classList.toggle('selected',b.dataset.sub===D.curName));
  }

  /* ---------- wiring ---------- */
  function setup(){
    load(); D._baseHue=D.cur.hue;
    // substance + mode + target chips
    document.querySelectorAll('#dSubRow .opt-chip').forEach(b=>b.addEventListener('click',()=>applySub(b.dataset.sub)));
    document.querySelectorAll('#dModeRow .opt-chip').forEach(b=>b.addEventListener('click',()=>{ D.mode=b.dataset.md; applyChips(); }));
    document.querySelectorAll('#dTargetRow .opt-chip').forEach(b=>b.addEventListener('click',()=>{ D.target=b.dataset.tg; applyChips(); syncTf(); refreshBones(); }));
    // substance sliders
    bind('dHue','hue',v=>{D.cur.hue=v; D.cur.color=hsl2rgb(v,0.85,0.5); D._baseHue=v;});
    bind('dVar','hueVar'); bind('dOp','opacity',v=>{D.cur.opacity=v; if(D.im)D.im.material.opacity=v;});
    bind('dVisc','visc'); bind('dSize','size'); bind('dStick','stick'); bind('dGrav','grav');
    bind('dCount','count'); bind('dCyc','hueCycle');
    // actions
    if($('dThrow')) $('dThrow').addEventListener('click',()=>D.throwBurst());
    if($('dPour'))  $('dPour').addEventListener('click',()=>{ D.pouring=!D.pouring; $('dPour').textContent=D.pouring?'■ STOP POURING':'POUR (hold stream)'; });
    if($('dClear')) $('dClear').addEventListener('click',()=>D.clearAll());
    // jiggle
    if($('dJig'))  $('dJig').addEventListener('input',e=>{D.jiggle=+e.target.value; set('dJigV',D.jiggle.toFixed(2)); save();});
    if($('dSoft')) $('dSoft').addEventListener('input',e=>{D.soft=+e.target.value; set('dSoftV',D.soft.toFixed(2)); save();});
    // transform
    tfb('dYaw','yaw'); tfb('dPitch','pitch'); tfb('dRoll','roll'); tfb('dScale','scale'); tfb('dYoff','y');
    // tabs / close
    document.querySelectorAll('#dirTabs .opt-chip').forEach(c=>c.addEventListener('click',()=>tab(c.dataset.dtab)));
    (function(){
      var fl=document.getElementById('dFloor'), hx=document.getElementById('dHalfX'), hz=document.getElementById('dHalfZ'), rr=document.getElementById('dRingReset');
      function setV(id,v){ var e=document.getElementById(id); if(e) e.textContent=v; }
      if(fl){ fl.value=RING.floorY; setV('dFloorV',(+RING.floorY).toFixed(2)); fl.addEventListener('input',function(){ RING.floorY=+fl.value; setV('dFloorV',RING.floorY.toFixed(2)); saveRing(); }); }
      if(hx){ hx.value=ARENA_HALF; setV('dHalfXV',(+ARENA_HALF).toFixed(1)); hx.addEventListener('input',function(){ ARENA_HALF=+hx.value; setV('dHalfXV',ARENA_HALF.toFixed(1)); saveRing(); }); }
      if(hz){ hz.value=ARENA_HALF_Z; setV('dHalfZV',(+ARENA_HALF_Z).toFixed(1)); hz.addEventListener('input',function(){ ARENA_HALF_Z=+hz.value; setV('dHalfZV',ARENA_HALF_Z.toFixed(1)); saveRing(); }); }
      if(rr) rr.addEventListener('click',function(){ RING.floorY=0; ARENA_HALF=3.2; ARENA_HALF_Z=2.2; if(fl){fl.value=0;setV('dFloorV','0.00');} if(hx){hx.value=3.2;setV('dHalfXV','3.2');} if(hz){hz.value=2.2;setV('dHalfZV','2.2');} saveRing(); });
    })();
    if($('dirDone')) $('dirDone').addEventListener('click',close);
    if($('dirClose'))$('dirClose').addEventListener('click',close);
    // export / import
    if($('dExport')) $('dExport').addEventListener('click',()=>{ if($('dIO'))$('dIO').value=JSON.stringify({jiggle:D.jiggle,soft:D.soft,tf:D.tf,cur:D.cur,curName:D.curName,boneStore:D.boneStore,partStore:D.partStore,combat:D.combat}); save(); if($('dIOMsg'))$('dIOMsg').textContent='Exported — copy to back up.'; });
    if($('dImport')) $('dImport').addEventListener('click',()=>{ try{ const d=JSON.parse($('dIO').value); if(d.jiggle!=null)D.jiggle=d.jiggle; if(d.soft!=null)D.soft=d.soft; if(d.tf)D.tf=d.tf; if(d.cur)D.cur=d.cur; if(d.curName)D.curName=d.curName; if(d.boneStore)D.boneStore=d.boneStore; if(d.partStore)D.partStore=d.partStore; if(d.combat)Object.assign(D.combat,d.combat); save(); applyChips(); syncSubSliders(); syncTf(); if($('dIOMsg'))$('dIOMsg').textContent='Imported.'; }catch(e){ if($('dIOMsg'))$('dIOMsg').textContent='Could not parse.'; } });
    // bones
    if($('dBoneSel')) $('dBoneSel').addEventListener('change',loadBoneToSliders);
    if($('dBoneFilter')) $('dBoneFilter').addEventListener('input',()=>{ fillBoneSel(); loadBoneToSliders(); });
    ['dBrx','dBry','dBrz','dBsc','dBtx','dBty','dBtz','dBsx','dBsy','dBsz'].forEach(id=>{ const el=$(id); if(el)el.addEventListener('input',writeBone); });
    if($('dBoneRefresh')) $('dBoneRefresh').addEventListener('click',refreshBones);
    if($('dBoneReset')) $('dBoneReset').addEventListener('click',resetBone);
    if($('dBoneResetAll')) $('dBoneResetAll').addEventListener('click',resetAllBones);
    // combat dials
    [["dcBounce","bounce"],["dcGuard","guard"],["dcSway","sway"],["dcSpeed","speed"],["dcWindup","windup"],["dcWeight","weight"],["dcHip","hip"]].forEach(([id,k])=>{ const el=$(id); if(el)el.addEventListener("input",e=>{ D.combat[k]=+e.target.value; const lab=$(id+"V"); if(lab)lab.textContent=(["speed","windup","weight","hip"].indexOf(k)>=0?(+e.target.value).toFixed(2)+"\u00d7":e.target.value); save(); }); });
    if($("dPartRefresh")) $("dPartRefresh").addEventListener("click",refreshParts);
    if($("dFaceRefresh")) $("dFaceRefresh").addEventListener("click",refreshFace);
    if($("dBodyRefresh")) $("dBodyRefresh").addEventListener("click",refreshBodyMetrics);
    if($("dBodyReset")) $("dBodyReset").addEventListener("click",resetBody);
    if($("dReach")) $("dReach").addEventListener("input",function(e){ if($("dReachV"))$("dReachV").textContent=(+e.target.value).toFixed(2); setBodyOverride(+e.target.value,null); });
    if($("dGrip")) $("dGrip").addEventListener("input",function(e){ if($("dGripV"))$("dGripV").textContent=(+e.target.value).toFixed(2); setBodyOverride(null,+e.target.value); });
    if($("dFaceReset")) $("dFaceReset").addEventListener("click",resetFace);
    if($("dExprSave")) $("dExprSave").addEventListener("click",saveExpr);
    if($("dAutoFacs")) $("dAutoFacs").addEventListener("click",function(){ var on=!(typeof window!=='undefined'&&window.AUTO_FACS!==false); if(typeof window!=='undefined')window.AUTO_FACS=on; this.textContent='AUTO-FACS: '+(on?'ON':'OFF'); this.style.color=on?'#7CFC00':''; });
    if($("dExprSel")) $("dExprSel").addEventListener("change",function(e){ if(e.target.value)loadExpr(e.target.value); });
    // menu buttons
    if($('btnPauseDir')) $('btnPauseDir').addEventListener('click',open);
    if($('btnMainDir'))  $('btnMainDir').addEventListener('click',open);
  }
  function bind(id,key,extra){ const el=$(id); if(!el) return; el.addEventListener('input',e=>{ const v=+e.target.value; if(extra) extra(v); else D.cur[key]=v; lbls(); save(); }); }
  function tfb(id,key){ const el=$(id); if(!el) return; el.addEventListener('input',e=>{ D.tf[tfSide()][key]=+e.target.value; syncTf(); save(); }); }

  if(document.readyState==='loading') document.addEventListener('DOMContentLoaded',setup); else setup();
})();
/* BANNON LIBRARY — persistent device-imported models via IndexedDB.
   Import once from your phone; it survives reloads and shows up in the gallery. */
(function(){
  const DBNAME='bannonModelsV1', STORE='models';
  let _db=null;
  const BLIB=window.BLIB={ available:(typeof indexedDB!=='undefined') };
  function open(){ return new Promise((res,rej)=>{ if(_db){res(_db);return;} if(typeof indexedDB==='undefined'){rej('no-idb');return;}
    let rq; try{ rq=indexedDB.open(DBNAME,1); }catch(e){ rej(e); return; }
    rq.onupgradeneeded=()=>{ const db=rq.result; if(!db.objectStoreNames.contains(STORE)) db.createObjectStore(STORE,{keyPath:'name'}); };
    rq.onsuccess=()=>{ _db=rq.result; res(_db); };
    rq.onerror=()=>rej(rq.error||'open-failed'); }); }
  function store(mode){ return _db.transaction(STORE,mode).objectStore(STORE); }
  BLIB.put =(name,buf)=>open().then(()=>new Promise((res,rej)=>{ const r=store('readwrite').put({name,buf,added:Date.now()}); r.onsuccess=()=>res(true); r.onerror=()=>rej(r.error); }));
  BLIB.get =(name)=>open().then(()=>new Promise((res,rej)=>{ const r=store('readonly').get(name); r.onsuccess=()=>res(r.result?r.result.buf:null); r.onerror=()=>rej(r.error); }));
  BLIB.list=()=>open().then(()=>new Promise((res,rej)=>{ const r=store('readonly').getAllKeys(); r.onsuccess=()=>res(r.result||[]); r.onerror=()=>rej(r.error); }));
  BLIB.del =(name)=>open().then(()=>new Promise((res,rej)=>{ const r=store('readwrite').delete(name); r.onsuccess=()=>res(true); r.onerror=()=>rej(r.error); }));
  function inLib(url){ return (typeof MODEL_LIBRARY!=='undefined') && MODEL_LIBRARY.some(x=>x.url===url); }
  function reg(name){ const url='idb:'+name; if(typeof MODEL_LIBRARY!=='undefined' && !inLib(url)) MODEL_LIBRARY.push({name:name,url:url,idb:true}); }
  function redraw(){ try{ if(typeof renderModelGallery==='function')renderModelGallery(); if(typeof refreshModelUI==='function')refreshModelUI(); }catch(e){} }
  BLIB.saveImported=function(name,buf){ reg(name); redraw();
    return BLIB.put(name,buf).then(()=>true).catch(()=>{ try{ if(typeof setModelStatus==='function')setModelStatus((typeof modelSel!=='undefined'?modelSel:'p1'),'Loaded \u2014 but this browser blocked the persistent save (works this session).'); }catch(_){} return false; }); };
  BLIB.remove=function(name){ const url='idb:'+name; if(typeof MODEL_LIBRARY!=='undefined'){ const i=MODEL_LIBRARY.findIndex(x=>x.url===url); if(i>=0)MODEL_LIBRARY.splice(i,1); } redraw(); return BLIB.del(name).catch(()=>{}); };
  if(BLIB.available){ open().then(()=>BLIB.list()).then(names=>{ (names||[]).forEach(reg); redraw(); }).catch(()=>{}); }
})();
/* ============================ MOCAP STUDIO v4 2K ANATOMY ============================
   UFC-level capture pipeline:
   - MoveNet SINGLEPOSE_THUNDER (17kp, higher accuracy vs Lightning)
   - 1-Euro Filter per joint (eliminates jitter without lag — industry standard)
   - Z-depth estimation from shoulder/hip width differential (cheap pseudo-3D)
   - Confidence-gated keypoints (per-joint score thresholds)
   - 30fps capture at 33ms tick (was 66ms = 15fps)
   Persistent (localStorage). Needs internet for TF.js CDN.            */
(function(){
  const MK='BANNON_MOCAP_MOVES';
  function persistAll(clip,name,mv){ try{
    const sk='bannonStudioV1', d=JSON.parse(localStorage.getItem(sk)||'{}');
    d.clips=d.clips||{}; d.clips[name]=clip; localStorage.setItem(sk,JSON.stringify(d));
    const ms=JSON.parse(localStorage.getItem(MK)||'[]'); ms.push(mv); localStorage.setItem(MK,JSON.stringify(ms));
  }catch(e){} }
  try{ const ms=JSON.parse(localStorage.getItem(MK)||'[]');
    for(const mv of ms){ if(typeof customMoves!=='undefined' && !customMoves.some(m=>m.name===mv.name)) customMoves.push(mv); } }catch(e){}

  /* ---- 1-EURO FILTER ---- */
  function OneEuro(mincutoff,beta,dcutoff){this.mincutoff=mincutoff||1.0;this.beta=beta||0.007;this.dcutoff=dcutoff||1.0;this.x=null;this.dx=0;this.t=null;}
  OneEuro.prototype.alpha=function(cutoff,dt){const tau=1/(2*Math.PI*cutoff);return 1/(1+tau/dt);};
  OneEuro.prototype.filter=function(x,t){const dt=(this.t!==null)?Math.max(0.001,t-this.t):0.016;this.t=t;const a_d=this.alpha(this.dcutoff,dt);const dx=(this.x!==null)?(x-this.x)/dt:0;this.dx=this.dx+a_d*(dx-this.dx);const cutoff=this.mincutoff+this.beta*Math.abs(this.dx);const a=this.alpha(cutoff,dt);this.x=(this.x!==null)?this.x+a*(x-this.x):x;return this.x;};
  const euroFilters={};
  function getEuro(joint,axis){const k=joint+'_'+axis;if(!euroFilters[k])euroFilters[k]=new OneEuro(0.8,0.005,1.0);return euroFilters[k];}
  function resetEuro(){for(const k in euroFilters){euroFilters[k].x=null;euroFilters[k].t=null;}}

  let det=null,rec=false,keys=[],t0=0,loaded=false;
  function status(s){const d=document.getElementById('mcStat');if(d)d.textContent=s;}
  function loadTF(cb){if(loaded)return cb();
    status('loading UFC pose AI\u2026');
    const urls=['https://cdn.jsdelivr.net/npm/@tensorflow/tfjs@4.17.0/dist/tf.min.js',
                'https://cdn.jsdelivr.net/npm/@tensorflow-models/pose-detection@2.1.3/dist/pose-detection.min.js'];
    (function next(i){if(i>=urls.length){loaded=true;return cb();}
      const s=document.createElement('script');s.src=urls[i];
      s.onload=()=>next(i+1);s.onerror=()=>status('CDN blocked \u2014 run from your local server with internet');
      document.head.appendChild(s);})(0);}

  const MAP={left_shoulder:'shL',right_shoulder:'shR',left_elbow:'elL',right_elbow:'elR',left_wrist:'haL',right_wrist:'haR',
             left_hip:'hipL',right_hip:'hipR',left_knee:'knL',right_knee:'knR',left_ankle:'ftL',right_ankle:'ftR'};
  const CONF={default:0.25,wrist:0.38,ankle:0.35,elbow:0.30,knee:0.30,shoulder:0.22,hip:0.22,nose:0.20};
  function confFor(nm){if(nm.includes('wrist'))return CONF.wrist;if(nm.includes('ankle'))return CONF.ankle;if(nm.includes('elbow'))return CONF.elbow;if(nm.includes('knee'))return CONF.knee;if(nm.includes('shoulder'))return CONF.shoulder;if(nm.includes('hip'))return CONF.hip;if(nm.includes('nose'))return CONF.nose;return CONF.default;}

  function estimateZ(k,scale){
    const shW=k.left_shoulder&&k.right_shoulder?Math.abs(k.left_shoulder.x-k.right_shoulder.x)*scale:null;
    const hipW=k.left_hip&&k.right_hip?Math.abs(k.left_hip.x-k.right_hip.x)*scale:null;
    let zFront=0,n=0;
    if(shW!=null&&shW>0.01){zFront+=Math.min(1.2,Math.max(0.1,shW/0.35));n++;}
    if(hipW!=null&&hipW>0.01){zFront+=Math.min(1.2,Math.max(0.1,hipW/0.28));n++;}
    return n>0?Math.min(0.25,Math.max(0,(zFront/n-0.2)*0.2)):0;}

  function kpPose(kps,nowT){
    const k={};for(const p of kps){if(p.score>=confFor(p.name))k[p.name]=p;}
    if(!k.left_hip||!k.right_hip||!k.left_shoulder||!k.right_shoulder)return null;
    const px=(k.left_hip.x+k.right_hip.x)/2,py=(k.left_hip.y+k.right_hip.y)/2;
    const cx=(k.left_shoulder.x+k.right_shoulder.x)/2,cy=(k.left_shoulder.y+k.right_shoulder.y)/2;
    const torso=Math.hypot(cx-px,cy-py)||1,s=0.38/torso;
    const zDepth=estimateZ(k,s);
    const pose={pelvis:[0,0.90,0],chest:[(cx-px)*s,0.90+(py-cy)*s,0]};
    if(k.nose)pose.head=[(k.nose.x-px)*s,0.90+(py-k.nose.y)*s,0];
    for(const nm in MAP){const p=k[nm];if(!p)continue;const j=MAP[nm];
      const side=nm.startsWith('left')?1:-1;const zl=side*zDepth+(j.endsWith('L')?0.10:-0.10);
      const rawX=(p.x-px)*s,rawY=Math.max(0.02,0.90+(py-p.y)*s);
      const fx=getEuro(j,'x').filter(rawX,nowT);const fy=getEuro(j,'y').filter(rawY,nowT);
      pose[j]=[fx,fy,zl];}
    return pose;}

  async function tick(){if(!rec)return;const v=document.getElementById('mcVid');
    const nowT=v.currentTime;
    try{const ps=await det.estimatePoses(v);if(ps&&ps.length>0){
      let best=ps[0];if(ps.length>1){let bestS=0;for(const p of ps){const avg=p.keypoints.reduce((a,k)=>a+k.score,0)/p.keypoints.length;if(avg>bestS){bestS=avg;best=p;}}}
      const pose=kpPose(best.keypoints,nowT);
      if(pose)keys.push({t:Math.max(0,nowT-t0),pose});
      status('REC \u25cf frames: '+keys.length+' | kps: '+best.keypoints.filter(k=>k.score>0.3).length+'/17');
    }}catch(e){}
    if(rec)setTimeout(tick,33);}  // 30fps

  function buildUI(){if(document.getElementById('mcPanel'))return;
    const b=document.createElement('button');b.textContent='\ud83c\udfa5';b.title='MOCAP STUDIO v4 2K ANATOMY';b.id='mcStudioBtn';
    b.style.cssText='position:fixed;left:8px;top:300px;z-index:9000;background:#1a1228;color:#e9d5ff;border:1px solid #a855f7;border-radius:8px;padding:10px 8px;font-size:16px;';
    b.onclick=()=>{p.style.display=(p.style.display==='none'?'block':'none');if(p.style.display==='block')loadTF(async()=>{try{
      status('starting UFC pose engine\u2026');
      if(typeof tf==='undefined'){status('tf.js missing \u2014 check internet');return;}
      await tf.ready();status('tf backend: '+tf.getBackend()+' \u2014 loading THUNDER\u2026');
      if(typeof poseDetection==='undefined'){status('pose-detection lib missing \u2014 check internet');return;}
      det=det||await poseDetection.createDetector(poseDetection.SupportedModels.MoveNet,{modelType:poseDetection.movenet.modelType.SINGLEPOSE_THUNDER});
      resetEuro();
      status('UFC THUNDER ready \u2014 17kp \u00b7 1-Euro filter \u00b7 Z-depth \u2014 load mp4, play, hit REC');
    }catch(e){status('pose AI failed: '+(e&&e.message||e));}});};
    document.body.appendChild(b);
    const p=document.createElement('div');p.id='mcPanel';p.style.cssText='position:fixed;left:40px;top:140px;z-index:9001;background:#140d20ee;border:1px solid #a855f7;border-radius:10px;padding:10px;width:300px;display:none;font:11px var(--f-ui);color:#e9d5ff;';
    p.innerHTML='<b>MOCAP STUDIO v4</b> \u2014 <span style="color:#a0f0ff">UFC THUNDER \u00b7 1-EURO \u00b7 Z-DEPTH</span><br>'+
      '<input type="file" id="mcFile" accept="video/*" style="width:100%;margin:6px 0;">'+
      '<video id="mcVid" controls playsinline muted style="width:100%;background:#000;border-radius:6px;"></video>'+
      '<input id="mcName" placeholder="MOVE NAME" style="width:100%;margin:6px 0;background:#1f1430;color:#fff;border:1px solid #a855f7;border-radius:5px;padding:5px;">'+
      '<button id="mcRec" style="width:49%;background:#3b0d2e;color:#ff9bd2;border:1px solid #ec4899;border-radius:5px;padding:6px;">\u25cf REC</button> '+
      '<button id="mcSave" style="width:49%;background:#0d2e1b;color:#9bffc9;border:1px solid #22c55e;border-radius:5px;padding:6px;">SAVE MOVE</button>'+
      '<div style="margin-top:4px;font-size:10px;color:#7878aa;">THUNDER 17kp \u00b7 1-Euro filter \u00b7 Z-depth \u00b7 30fps</div>'+
      '<div id="mcStat" style="margin-top:6px;color:#c4b5fd;">load an mp4 of the move (side view reads best)</div>';
    document.body.appendChild(p);
    document.getElementById('mcFile').onchange=function(){const f=this.files[0];if(f){document.getElementById('mcVid').src=URL.createObjectURL(f);resetEuro();}};
    document.getElementById('mcRec').onclick=function(){const v=document.getElementById('mcVid');
      if(!rec){if(!det){status('pose AI not ready yet');return;}keys=[];t0=v.currentTime;rec=true;resetEuro();this.textContent='\u25a0 STOP';v.play();tick();}
      else{rec=false;this.textContent='\u25cf REC';v.pause();status('captured '+keys.length+' frames \u2014 name it and SAVE');}};
    document.getElementById('mcSave').onclick=function(){if(rec||keys.length<4){status('record at least a few frames first');return;}
      const nm=(document.getElementById('mcName').value||'MOCAP MOVE').toUpperCase().slice(0,24);
      const dur=Math.max(0.3,keys[keys.length-1].t);const clip={keys:keys.slice(),dur};
      try{if(typeof STUDIO!=='undefined'){STUDIO.clips=STUDIO.clips||{};STUDIO.clips[nm]=clip;}}catch(e){}
      const mv={name:nm,cat:'STRIKE',limb:'RIGHT CROSS',traj:'STRAIGHT',height:'MID',power:72,speed:60,style:'MOCAP',follow:'RESET STANCE',clip:nm};
      try{if(typeof customMoves!=='undefined'&&!customMoves.some(m=>m.name===nm))customMoves.push(mv);}catch(e){}
      persistAll(clip,nm,mv);status('\u2713 \u201c'+nm+'\u201d saved \u2014 in the move library + Strike Lab now');};
    let marks=[];
    const mkRow=document.createElement('div');mkRow.style.cssText='margin-top:6px;';
    mkRow.innerHTML='<button id="mcMark" style="width:32%;background:#2e1d0d;color:#ffd29b;border:1px solid #f59e0b;border-radius:5px;padding:6px;">\u23f1 MARK</button> '+
      '<button id="mcGrap" style="width:64%;background:#1d0d2e;color:#d29bff;border:1px solid #a855f7;border-radius:5px;padding:6px;">SAVE GRAPPLE (4 stages)</button>'+
      '<div id="mcMarks" style="margin-top:4px;color:#fcd34d;">marks: none \u2014 tap at snatch\u2192lift\u2192carry\u2192release</div>';
    p.appendChild(mkRow);
    const _rb=document.createElement('button'); _rb.textContent='ROLE: ATTACKER'; _rb.style.cssText='display:block;width:100%;margin-top:4px;background:#0d1d2e;color:#9bd2ff;border:1px solid #3b82f6;border-radius:5px;padding:6px;font:bold 10px var(--f-ui);cursor:pointer;';
    _rb.onclick=()=>{ window.__mcRole=(window.__mcRole==='VICTIM'?'ATTACKER':'VICTIM'); _rb.textContent='ROLE: '+window.__mcRole; };
    p.appendChild(_rb);
    document.getElementById('mcMark').onclick=function(){const v=document.getElementById('mcVid');marks.push(v.currentTime);
      document.getElementById('mcMarks').textContent='marks: '+marks.map(t=>t.toFixed(2)).join('s, ')+'s';};
    function slice(ks,a,b){const seg=ks.filter(k=>k.t>=a&&k.t<=b).map(k=>({t:k.t-a,pose:k.pose}));
      return seg.length>=2?{keys:seg,dur:Math.max(0.2,seg[seg.length-1].t)}:null;}
    document.getElementById('mcGrap').onclick=function(){
      if(keys.length<8||marks.length<3){status('record a grapple, then drop 3 MARKs (lift / carry / release)');return;}
      const nm=(document.getElementById('mcName').value||'MOCAP GRAPPLE').toUpperCase().slice(0,20);
      const t0k=keys[0].t,tEnd=keys[keys.length-1].t,m=marks.slice(0,3).sort((a,b)=>a-b).map(t=>t-t0);
      const cuts=[t0k,...m.map(x=>Math.max(t0k,Math.min(tEnd,x))),tEnd];
      const _role=(window.__mcRole==='VICTIM')?'VICTIM':'ATTACKER';
      const NAMES=['SNATCH','LIFT','CARRY','DELIVER'],_st={};
      for(let i=0;i<4;i++){const c=slice(keys,cuts[i],cuts[i+1]);if(!c){status('stage '+NAMES[i]+' too short \u2014 re-mark');return;}
        const cn=nm+(_role==='VICTIM'?'_V_':'_')+NAMES[i];try{if(typeof STUDIO!=='undefined'){STUDIO.clips=STUDIO.clips||{};STUDIO.clips[cn]=c;}}catch(e){}
        _st[NAMES[i]]=cn;
        try{const sk='bannonStudioV1',d=JSON.parse(localStorage.getItem(sk)||'{}');d.clips=d.clips||{};d.clips[cn]=c;localStorage.setItem(sk,JSON.stringify(d));}catch(e){}}
      try{const gk='BANNON_MOCAP_GRAPPLES',gs=JSON.parse(localStorage.getItem(gk)||'[]');
        let def=gs.find(g=>g.name===nm); if(!def){ def={name:nm,stages:{}}; gs.push(def); }
        if(_role==='VICTIM') def.v=_st; else def.stages=_st;
        localStorage.setItem(gk,JSON.stringify(gs));}catch(e){}
      marks=[];document.getElementById('mcMarks').textContent='marks: none';
      status('\u2713 grapple \u201c'+nm+'\u201d sliced into 4 stage clips \u2014 in the Studio now');};
  }
  if(document.readyState==='loading')document.addEventListener('DOMContentLoaded',buildUI);else buildUI();
})();
