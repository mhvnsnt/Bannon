#!/usr/bin/env node
/* AUTOMATED move -> mocap-clip mapper (NON-MANUAL). Scores every FBX mocap clip (assets/moves/
 * fbx_move_map.json, 182 clips loaded via BANNON_LOAD_FBX_LIBRARY -> STUDIO.clips) against every move
 * in the library (bannon_move_library + mdickie_moves + mdickie_buckle_moves) by token overlap +
 * category + position, and assigns each move its best-matching clip so the engine's studioApplyClipPose
 * ANIMATES it (legibility) instead of physics-only. Output: assets/moves/move_clip_map.json, consumed
 * at runtime. Re-run any time new clips or moves are added — zero manual authoring.
 *   node tools/mocap/auto_map_moves.cjs
 * TWO-PERFORMER BONUS (2026-11-19): a grapple clip with a __RECV partner file in
 * assets/moves/clips/ (attacker + victim, wired in the engine's PAIRS table) scores +1 for
 * grapple moves only. A two-body clip is strictly the better animation for a grapple than a
 * single-performer clip of the same move, so on a tie the paired clip wins. The bonus is
 * deliberately small: it breaks ties, it never overrides a real token/engine-key gap.
 */
const fs=require('fs'), path=require('path');
const M=path.join(__dirname,'..','..','assets','moves');
// Clips with a __RECV partner file (two-performer): the attacker half of a PAIRS pair.
const PAIRED=new Set();
try{ for(const f of fs.readdirSync(path.join(M,'clips')))
  if(f.endsWith('__RECV.json')) PAIRED.add(f.slice(0,-'__RECV.json'.length)); }catch(e){}
const rd=f=>{ try{ return JSON.parse(fs.readFileSync(path.join(M,f),'utf8')); }catch(e){ return null; } };
const fbx=rd('fbx_move_map.json')||{clips:[]};
// AKI/MADE clips (source-flagged, appended 2026-11-19 by workstream 3) are
// NOT scored: they are wired by the AKI_OVERRIDES table below, not by token
// matching. Scoring them would let a regen re-map unrelated moves onto AKI
// clips on a token overlap. The overrides are the only way AKI clips enter
// this map.
const clips=(fbx.clips||[]).filter(c=>!c.source);
const libs=['bannon_move_library.json','mdickie_moves.json','mdickie_buckle_moves.json','mdickie_ground_moves.json'];
const CATMAP={ grapple:['grapple','throw','slam','suplex','powerbomb','ddt','driver'], strike:['strike','punch','kick','chop','clothesline','forearm'],
  dive:['dive','aerial','splash','moonsault','senton','crossbody'], submission:['submission','hold','lock','choke'] };
const toks=s=>String(s||'').toLowerCase().split(/[^a-z0-9]+/).filter(x=>x.length>2);
function score(move, clip){
  const mt=new Set(toks(move.name).concat(toks(move.mdickie),toks(move.pos),toks(move.from)));
  const ct=toks(clip.clip).concat(toks(clip.engine),toks(clip.cat),toks(clip.pos));
  let s=0; for(const t of ct) if(mt.has(t)) s+=3;
  // category affinity
  const mcat=(move.dive?'dive':move.sub?'submission':move.kind==='strike'?'strike':'grapple');
  if((clip.cat||'').includes(mcat)||(CATMAP[mcat]||[]).some(k=>(clip.clip||'').toLowerCase().includes(k))) s+=2;
  // engine-key exact (resolveGrapPos target)
  if(move.pos && clip.engine && move.pos.toUpperCase()===clip.engine.toUpperCase()) s+=6;
  // two-performer bonus: grapples only, +1 when the clip has a __RECV victim partner
  if(mcat==='grapple' && PAIRED.has(clip.clip)) s+=1;
  return s;
}
const out={}; let n=0, hit=0;
for(const lf of libs){ const L=rd(lf); if(!L) continue; const arr=Array.isArray(L)?L:(L.moves||L.grapples||[]).concat(L.dives||[],L.strikes||[],L.submissions||[]);
  for(const mv of arr){ if(!mv||!mv.name) continue; n++;
    let best=null,bs=0; for(const c of clips){ const sc=score(mv,c); if(sc>bs){bs=sc;best=c;} }
    if(best && bs>=3){ out[mv.name]={clip:best.clip, engine:best.engine, score:bs}; hit++; }
  } }
// AKI OVERRIDES (2026-11-19, workstream 3 — the AKI retarget). Exact,
// hand-verified mappings from the No Mercy decode; applied AFTER scoring, so
// they always win and a regen can never re-introduce the bad auto-maps they
// replaced (Core Stunner was WRESTLING_SUPLEX score 9, Gore/Spear were
// "Drop Kick" score 5, Ankle Lock was CrucifixPin score 5, Frog Splash was
// "Climbing A Rope" score 12). The two `substitute` entries are the documented
// nearest matches — No Mercy has no Rolling Thunder or Van Daminator
// (MOVE-ANIM-MAP.md). Keep in sync with tools/aki/build_aki_wiring.py.
const AKI_OVERRIDES={
  'Core Stunner':{clip:'AKI_STUNNER_P1',engine:'STUNNER',score:99,exact:true},
  'Gore':{clip:'AKI_SPEAR_P1',engine:'STRIKE_RUN',score:99,exact:true},
  'Spear':{clip:'AKI_SPEAR_P1',engine:'STRIKE_RUN',score:99,exact:true},
  'Piledriver':{clip:'AKI_PILEDRIVER_P1',engine:'PILEDRIVER',score:99,exact:true},
  'German Suplex Pin':{clip:'AKI_GERMAN_SUPLEX_PIN_P1',engine:'GERMAN_PIN',score:99,exact:true},
  'Multiple German Suplex':{clip:'AKI_ROLLING_GERMANS_REPEAT',engine:'ROLLING_GERMANS',score:99,exact:true},
  'Ankle Lock':{clip:'AKI_ANKLE_LOCK_P1',engine:'SUBMISSION',score:99,exact:true},
  'Frog Splash':{clip:'AKI_FROG_SPLASH_P1',engine:'SWANTON',score:99,exact:true},
  'Lou Thesz Press':{clip:'AKI_LOU_THESZ_PRESS_P1',engine:'STRIKE_RUN',score:99,exact:true},
  'Angle Slam':{clip:'AKI_ANGLE_SLAM_P1',engine:'ANGLE_SLAM',score:99,exact:true},
  'Van Daminator':{clip:'AKI_SPINNING_HEEL_KICK',engine:'STRIKE_KICK',score:99,exact:true,substitute:true,note:'No Mercy has no Van Daminator — Back Spinning Heel Kick (0x835) is the documented substitute (MOVE-ANIM-MAP.md).'},
  'Rolling Thunder':{clip:'AKI_SENTON_SPLASH_P1',engine:'STRIKE_RUN',score:99,exact:true,substitute:true,note:'No Mercy has no Rolling Thunder — Senton Splash 01 (0xD8C) is the documented substitute (MOVE-ANIM-MAP.md).'},
  'Senton Splash':{clip:'AKI_SENTON_SPLASH_P1',engine:'STRIKE_RUN',score:99,exact:true},
  'Deadlift Spinebuster':{clip:'AKI_SPINEBUSTER_P1',engine:'SPINEBUSTER',score:99,exact:true},
  'Spinebuster':{clip:'AKI_SPINEBUSTER_P1',engine:'SPINEBUSTER',score:99,exact:true},
  'Rebound Spinebuster':{clip:'AKI_SPINEBUSTER_P1',engine:'SPINEBUSTER',score:99,exact:true},
  "Fireman's Spinebuster":{clip:'AKI_SPINEBUSTER_P1',engine:'SPINEBUSTER',score:99,exact:true},
  'Package Spinebuster':{clip:'AKI_SPINEBUSTER_P1',engine:'SPINEBUSTER',score:99,exact:true},
};
for(const k in AKI_OVERRIDES){ if(!out[k]) hit++; out[k]=AKI_OVERRIDES[k]; }
// VARIANT OVERRIDES (variants lane 2026-11-19): variant moves are wired to
// their own derived clips by tools/moves/build_move_variants.py, which
// writes tools/mocap/variant_overrides.json from variant_families.json.
// Loaded here so a regen keeps the variant bindings instead of re-scoring
// "Chokeslam 2" onto the base clip. Same role as AKI_OVERRIDES, driven
// from the spec instead of hand-edited. Absent file = no variants yet.
try{ const vo=JSON.parse(fs.readFileSync(path.join(__dirname,'variant_overrides.json'),'utf8'));
  for(const k in (vo.move_clip_map||{})){ if(!out[k]) hit++; out[k]=vo.move_clip_map[k]; } }catch(e){}
// EASY-MOVE LANE (2026-11-20): the shipping overrides only (frame verdicts
// 655606d2: 5 PASS + 2 BORDERLINE-ship). The 9 FAIL moves keep their
// auto-maps — their AKI clips failed the frame check and are not wired
// (the clip JSONs stay in the bank as data for the v3 converter lane).
// Keep in sync with tools/aki/build_easymoves_wiring.py.
const EASY_OVERRIDES={
  'Rebound Powerbomb':{clip:'PowerbombWhip',engine:'POWERBOMB',score:17},
  'Diving Elbow Drop':{clip:'AKI_DIVING_ELBOW_P1',engine:'DIVING_ELBOW',score:99,exact:true},
  'Collar-and-Elbow':{clip:'AKI_TIE_UP_P1',engine:'STANDARD',score:99,exact:true,note:'No Mercy has no collar-and-elbow clip as such — the Tie Up Knee Strikes entry (0x295, 6f) IS the tie-up grab; the knees are the Repeat phase, not converted.'},
  'Collar-and-Elbow Lockup':{clip:'AKI_TIE_UP_P1',engine:'STANDARD',score:99,exact:true,note:"Same tie-up entry clip as Collar-and-Elbow (the library's lockup entry; the auto-mapper never maps the positions section, so this entry is hand-wired)."},
  'Comet Fallaway':{clip:'AKI_FALLAWAY_SLAM_P1',engine:'FALLAWAY_SLAM',score:99,exact:true},
  'Fallaway Slam':{clip:'AKI_FALLAWAY_SLAM_P1',engine:'FALLAWAY_SLAM',score:99,exact:true},
  'Hook Punch 01':{clip:'AKI_HOOK_PUNCH',engine:'STRIKE_PUNCH',score:99,exact:true},
  'Jab':{clip:'AKI_JAB',engine:'STRIKE_PUNCH',score:99,exact:true},
  'Uppercut 01':{clip:'AKI_UPPERCUT',engine:'STRIKE_PUNCH',score:99,exact:true},
};
for(const k in EASY_OVERRIDES){ if(!out[k]) hit++; out[k]=EASY_OVERRIDES[k]; }
fs.writeFileSync(path.join(M,'move_clip_map.json'), JSON.stringify({_note:'AUTO-GENERATED by tools/mocap/auto_map_moves.cjs — move name -> best mocap clip. Consumed at runtime by BANNON_MOVE_LIBRARY.', generated:new Date().toISOString().slice(0,10), count:Object.keys(out).length, map:out}, null, 1));
console.log('mapped',Object.keys(out).length,'unique moves /',n,'moves to mocap clips ->',clips.length,'clips available. wrote assets/moves/move_clip_map.json');
