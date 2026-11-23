// VERBATIM EXTRACT from BANNON_v150.live.html (live host snapshot, see live_build_census.json)
// script block 133 of 274, 22279 chars, sha256 2e61c010172ae2c1…
// DO NOT EDIT the body below; the harness loads it as-is.

// ============================================================================================
// BANNON STATS — the unified WWE-2K + MDickie attribute/OVR system (owner spec). 8 primary
// attributes (0-100) + a composite OVERALL, DERIVED from the existing per-character data
// (MOVESET_DB power/speed/chin/stamina + archetype + faction) so it's grounded, not invented.
// Feeds the Universe rating, career training, and can scale combat. window.BANNON_STATS.
//   strength  power moves, lift/carry, strike damage        (WWE Strength + MDickie Strength)
//   skill     reversals, submissions, technical, fewer botch (MDickie Skill + WWE Grappling)
//   agility   speed, aerials, dodging, movement              (MDickie Agility + WWE Speed)
//   toughness damage absorption, knockdown/injury resistance (MDickie Toughness + WWE Durability)
//   stamina   endurance, regen, vulnerability scaling
//   popularity crowd reaction, draw, momentum gain           (MDickie core + WWE Charisma)
//   attitude  AI aggression, teammate reliability, booking
//   charisma  taunts, entrance, finisher hype                (WWE)
// ============================================================================================
window.BANNON_STATS = (function(){
  const KEY='bannon_stats_v1';
  const clamp=(v,a,b)=>Math.max(a,Math.min(b,v));
  const round=v=>Math.round(clamp(v,20,99));
  // per-archetype attribute LEANS (added to the data-derived base). From WWE/MDickie archetype norms.
  const ARCH={
    powerhouse:{strength:+18,skill:-2,agility:-14,toughness:+14,popularity:+4,charisma:+2},
    brawler:   {strength:+10,skill:0, agility:-4, toughness:+10,popularity:+4,attitude:+6},
    striker:   {strength:+2, skill:+6,agility:+8, toughness:-2, charisma:+4},
    technician:{strength:-2, skill:+20,agility:+4,toughness:0,  charisma:+2},
    highFlyer: {strength:-12,skill:+6,agility:+22,toughness:-12,popularity:+8,charisma:+6},
    freeAgent: {}
  };
  function moveset(k){ return (typeof MOVESET_DB!=='undefined' && MOVESET_DB[k]) || null; }
  function meta(k){ return (window.CHAR_META&&window.CHAR_META[k])||null; }
  // derive the 8 attributes for a character from existing data + archetype.
  function derive(k){ k=String(k).toUpperCase(); const m=moveset(k), me=meta(k)||{};
    const pw=m?m.powerMultiplier:1.05, sp=m?m.speedMultiplier:1.0, chin=m?m.chin:100, stam=m?m.stamina:200, hp=m?m.maxHp:100;
    // map the engine multipliers onto a 0-100 feel (1.0 -> ~62, 1.3 -> ~85, 0.85 -> ~48)
    let a={
      strength:  50+(pw-1.0)*110,
      agility:   50+(sp-1.0)*120,
      toughness: 44+(chin-100)*0.45+(hp-100)*0.14,
      stamina:   30+(stam-160)*0.26,
      skill:     58,
      popularity:(me.canon?66:52),
      attitude:  (me.faction==='Agents of Chaos'?72:(me.faction==='Corporate Structure'?60:55)),
      charisma:  (me.canon?64:52)
    };
    const lean=ARCH[me.archetype]||ARCH.freeAgent;
    for(const kk in lean) a[kk]=(a[kk]||55)+lean[kk];
    // canon marquee names get a star bump to popularity/charisma
    if(/BANNON|MAIME|FINXSSE|ATLAS_VANCE|CAIN_ELIAS|STAN_COMBS|EDWIN_KENNEDY|HALL_NIGHTER/.test(k)){ a.popularity+=10; a.charisma+=8; }
    for(const kk in a) a[kk]=round(a[kk]);
    a.ovr=overall(a); return a; }
  // OVR: weighted composite (in-ring weight > presentation, like 2K), then STRETCHED to the WWE-2K
  // feel (jobbers ~60s, mid-card ~75, main-event ~85, marquee elite ~92-97). The raw composite of the
  // derived attributes clusters mid-band, so we remap ~48..72 -> ~60..97.
  function overall(a){ const raw =
    a.strength*0.16 + a.skill*0.20 + a.agility*0.16 + a.toughness*0.14 + a.stamina*0.10 +
    a.popularity*0.10 + a.charisma*0.08 + a.attitude*0.06;
    return Math.round(clamp((raw-48)*(97-60)/(72-48)+60, 40, 99)); }
  let SAVED=(function(){ try{ const s=localStorage.getItem(KEY); if(s) return JSON.parse(s); }catch(e){} return {}; })();
  function save(){ try{ localStorage.setItem(KEY, JSON.stringify(SAVED)); }catch(e){} }
  // of(key): trained/saved overrides win, else derived.
  function of(k){ k=String(k).toUpperCase(); if(SAVED[k]) return SAVED[k]; return derive(k); }
  function ovr(k){ return of(k).ovr; }
  // train an attribute (MDickie gym: risk/reward handled by the career layer; here just apply).
  function train(k,attr,amt){ k=String(k).toUpperCase(); const cur=SAVED[k]||derive(k); if(cur[attr]==null) return cur;
    cur[attr]=round(cur[attr]+(amt||1)); cur.ovr=overall(cur); SAVED[k]=cur; save(); return cur; }
  function set(k,attrs){ k=String(k).toUpperCase(); const cur=Object.assign({}, derive(k), SAVED[k]||{}, attrs); cur.ovr=overall(cur); SAVED[k]=cur; save(); return cur; }
  // roster ranked by OVR (for rankings/booking).
  function ranked(){ try{ return (window.ROSTER_ALL?window.ROSTER_ALL():[]).map(c=>({key:c.key||c.name, ovr:ovr(c.key||c.name)})).sort((a,b)=>b.ovr-a.ovr); }catch(e){ return []; } }
  return { derive, of, ovr, overall, train, set, ranked, ARCH, get saved(){ return SAVED; } };
})();
window.BANNON_UNIVERSE = (function(){
  const KEY = 'bannon_universe_v1';
  // full proprietary promotion spread (BANNON_PROMOTIONS) — MDickie-equivalents + book promotions.
  const PROMOS = (function(){ try{ if(window.BANNON_PROMOTIONS && window.BANNON_PROMOTIONS.keys) return window.BANNON_PROMOTIONS.keys(); }catch(e){} return ['AWE','JPCW','NWC']; })();
  function roster(){ try{ return (window.ROSTER_ALL ? window.ROSTER_ALL() : []); }catch(e){ return []; } }
  function load(){ try{ const s=localStorage.getItem(KEY); if(s) return JSON.parse(s); }catch(e){} return null; }
  function save(u){ try{ localStorage.setItem(KEY, JSON.stringify(u)); }catch(e){} return u; }
  // a fighter's booking rating (drives the sim + who contends) — weighted stats + current momentum.
  function rating(f){ const s=(f&&f.stats)||{}; return (s.power||100)*0.9 + (s.speed||100)*0.7 + (s.chin||90)*0.5 + (s.hp||9000)/120 + ((f&&f.momentum)||0)*2; }
  // which promotion a fighter belongs to (faction/bio-derived, canon lore): NWC faction -> NWC; a JPCW
  // strong-style mention -> JPCW; Corporate/Alliance -> AWE (Kennedy's promotion + its faces); else hash-split.
  function promoOf(f){ try{ if(window.BANNON_PROMOTIONS && window.BANNON_PROMOTIONS.assign) return window.BANNON_PROMOTIONS.assign(f); }catch(e){}
    const fac=(f&&f.faction)||'', bio=(f&&f.bio)||'';
    if(/NWC/i.test(fac)) return 'NWC';
    if(/JPCW/i.test(bio)) return 'JPCW';
    if(/Corporate|Alliance/i.test(fac)) return 'AWE';
    let h=0, n=(f&&f.name)||''; for(let i=0;i<n.length;i++) h=(h+n.charCodeAt(i))|0; return PROMOS[h%PROMOS.length]; }
  // face/heel/tweener from faction (Promos.bb allegiance): Alliance = faces, Corporate/Agents = heels, else tweener.
  function allegianceOf(fac){ fac=fac||''; if(/Alliance/i.test(fac)) return 'face'; if(/Corporate|Agents/i.test(fac)) return 'heel'; return 'tweener'; }

  function newUniverse(){
    const R=roster(); const fighters={};
    R.forEach(c=>{ fighters[c.name]={ name:c.name, faction:c.faction, bio:c.bio||'', archetype:c.archetype, stats:c.stats||{},
      promo:null, allegiance:allegianceOf(c.faction), wins:0, losses:0, momentum:0, injuredWeeks:0, title:null,
      team:null, contractWeeks:26+Math.floor(Math.random()*52) }; });
    Object.values(fighters).forEach(f=> f.promo=promoOf(f));
    const titles={}; PROMOS.forEach(p=> titles[p+' World']=null); titles['Inter-Promotional']=null;
    const u={ v:1, week:1, startDate:_nextSat(), promos:PROMOS, fighters, titles, card:[], news:[], history:[], teams:{}, tournament:null };
    // seed champions = top-rated available per promotion
    PROMOS.forEach(p=>{ const pool=Object.values(fighters).filter(x=>x.promo===p).sort((a,b)=>rating(b)-rating(a)); if(pool[0]){ titles[p+' World']=pool[0].name; pool[0].title=p+' World'; } });
    seedTeams(u);
    u.card=bookWeek(u);
    return save(u);
  }
  function get(){ return load()||newUniverse(); }
  function reset(){ try{ localStorage.removeItem(KEY); }catch(e){} return newUniverse(); }

  // REAL CALENDAR (MDickie Wrestling Empire flavor): every week is a dated Saturday-night show.
  // startDate = week 1's show; older saves backfill so "today" lands on the current week.
  function _nextSat(){ const d=new Date(); d.setHours(20,0,0,0); d.setDate(d.getDate()+((6-d.getDay())+7)%7); return d.getTime(); }
  function showDate(u,w){ u=u||get(); if(!u.startDate){ u.startDate=_nextSat()-((u.week||1)-1)*604800000; save(u); }
    return new Date(u.startDate+(((w!=null?w:u.week)||1)-1)*604800000); }

  // AUTO-BOOK a week's card: title main-events (champ vs top available contender, same promo) + undercard.
  function bookWeek(u){
    const avail=Object.values(u.fighters).filter(f=>f.injuredWeeks<=0).sort((a,b)=>rating(b)-rating(a));
    const used={}; const card=[];
    for(const t of Object.keys(u.titles)){ const champ=u.titles[t]; const c=champ&&u.fighters[champ]; if(!c||c.injuredWeeks>0) continue;
      const cont=avail.find(f=>f.name!==champ && !used[f.name] && (t.indexOf('Inter')>=0 || f.promo===c.promo));
      if(!cont) continue; used[champ]=used[cont.name]=1; card.push({a:champ,b:cont.name,title:t,main:true}); }
    const rest=avail.filter(f=>!used[f.name]);
    for(let i=0;i+1<rest.length && card.length<8;i+=2) card.push({a:rest[i].name,b:rest[i+1].name,title:null,main:false});
    return card;
  }

  // resolve one match: winner by rating + variance; updates records/momentum/titles/injuries/news/history.
  function applyResult(u,m,winner,loser){
    const W=u.fighters[winner], L=u.fighters[loser]; if(!W||!L) return null;
    W.wins++; L.losses++; W.momentum=Math.min(20,(W.momentum||0)+2); L.momentum=Math.max(-10,(L.momentum||0)-1);
    if(m.title && u.titles[m.title]===loser){ u.titles[m.title]=winner; L.title=null; W.title=m.title; u.news.push(`W${u.week}: ${winner} DETHRONED ${loser} for the ${m.title} title!`); }
    else if(m.title) u.news.push(`W${u.week}: ${winner} retained the ${m.title} title vs ${loser}.`);
    if(Math.random()<0.06){ L.injuredWeeks=1+Math.floor(Math.random()*3); u.news.push(`W${u.week}: ${loser} injured — out ${L.injuredWeeks}wk.`); }
    u.history.push({week:u.week,a:m.a,b:m.b,winner,title:m.title||null});
    return {winner,loser,title:m.title||null};
  }
  function simMatch(u,m){ const A=u.fighters[m.a], B=u.fighters[m.b]; if(!A||!B) return null;
    const rA=rating(A)*(0.8+Math.random()*0.5), rB=rating(B)*(0.8+Math.random()*0.5);
    return applyResult(u, m, rA>=rB?m.a:m.b, rA>=rB?m.b:m.a); }

  // play the player's booked match live through the real fight engine; call recordPlayer() with the winner after.
  function playMatch(m){ try{ window.__universeMatch=m; window.MATCH_SETUP={p1Name:m.a,p2Name:m.b,p1Control:'YOU',p2Control:'CPU'}; (window.startFight||function(){})(); }catch(e){} return m; }
  function recordPlayer(u,m,winnerName){ if(m) m._done=1; return applyResult(u, m, winnerName, winnerName===m.a?m.b:m.a); }

  // ADVANCE the week: sim every unplayed card match, decay injuries, roll news window, re-book, +1 week.
  function advanceWeek(u){ u=u||get();
    (u.card||[]).forEach(m=>{ if(!m._done){ simMatch(u,m); m._done=1; } });
    Object.values(u.fighters).forEach(f=>{ if(f.injuredWeeks>0) f.injuredWeeks--; if(f.contractWeeks>0) f.contractWeeks--; });
    u.week++; u.news=u.news.slice(-40); u.card=bookWeek(u); return save(u);
  }
  function standings(u){ u=u||get(); return Object.values(u.fighters)
    .sort((a,b)=>((b.wins-b.losses)-(a.wins-a.losses))||(rating(b)-rating(a)))
    .slice(0,24).map(f=>({name:f.name,promo:f.promo,w:f.wins,l:f.losses,mom:f.momentum,title:f.title,align:f.allegiance})); }

  // ===== MDickie SURROUNDING LAYERS (docs/SURROUNDING_GAME.md) — all data-engine, verified headless =====
  // ---- Promos / Relationships / Turns (Promos.bb) ----
  function turnHeel(u,name){ const f=u.fighters[name]; if(!f) return u; f.allegiance='heel'; f.momentum=Math.max(f.momentum,4); u.news.push(`W${u.week}: ${name} TURNED HEEL.`); return save(u); }
  function turnFace(u,name){ const f=u.fighters[name]; if(!f) return u; f.allegiance='face'; f.momentum=Math.max(f.momentum,4); u.news.push(`W${u.week}: ${name} TURNED FACE.`); return save(u); }
  function rivalsOf(u,name){ const f=u.fighters[name]; if(!f) return []; // cross-allegiance same-promo top fighters = natural rivals
    return Object.values(u.fighters).filter(x=>x.promo===f.promo&&x.name!==name&&x.allegiance!==f.allegiance).sort((a,b)=>rating(b)-rating(a)).slice(0,3).map(x=>x.name); }
  // ---- Tag Teams (Teams.bb) ----
  function seedTeams(u){ const byPromo={}; Object.values(u.fighters).forEach(f=>{ (byPromo[f.promo]=byPromo[f.promo]||[]).push(f); });
    let tid=1; Object.values(byPromo).forEach(list=>{ const al=list.filter(f=>!f.team); for(let i=0;i+1<al.length && i<6;i+=2){ if(al[i].allegiance===al[i+1].allegiance){ const nm='Tag Team '+(tid++); u.teams[nm]={name:nm,members:[al[i].name,al[i+1].name],promo:al[i].promo}; al[i].team=al[i+1].team=nm; } } }); }
  function formTeam(u,a,b,teamName){ const A=u.fighters[a],B=u.fighters[b]; if(!A||!B) return u; const nm=teamName||(a+' & '+b); u.teams[nm]={name:nm,members:[a,b],promo:A.promo}; A.team=B.team=nm; u.news.push(`W${u.week}: ${a} & ${b} formed ${nm}.`); return save(u); }
  // ---- Contracts / Free Agency (Negotiations.bb) ----
  function worth(f){ return Math.round(rating(f) + (f.wins-f.losses)*8 + (f.title?200:0)); }
  function freeAgents(u){ u=u||get(); return Object.values(u.fighters).filter(f=>f.contractWeeks<=0).map(f=>({name:f.name,worth:worth(f),promo:f.promo})); }
  function sign(u,name,promo){ const f=u.fighters[name]; if(!f) return u; f.promo=promo; f.contractWeeks=26+Math.floor(Math.random()*52); f.title=null; f.team=null; u.news.push(`W${u.week}: ${promo} SIGNED ${name} (worth ${worth(f)}).`); return save(u); }
  // ---- Rankings / Contendership ----
  function rankings(u,promo){ u=u||get(); return Object.values(u.fighters).filter(f=>f.promo===promo&&f.injuredWeeks<=0)
    .sort((a,b)=>rating(b)-rating(a)).slice(0,10).map((f,i)=>({rank:i+1,name:f.name,rating:Math.round(rating(f)),title:f.title,align:f.allegiance})); }
  // ---- Tournaments (Tournaments.bb) ----
  function generateTournament(u,promo,size){ u=u||get(); size=size||8; const pool=Object.values(u.fighters).filter(f=>f.promo===promo&&f.injuredWeeks<=0).sort((a,b)=>rating(b)-rating(a)).slice(0,size).map(f=>f.name);
    u.tournament={promo,round:1,alive:pool.slice(),bracketLog:[]}; u.news.push(`W${u.week}: ${promo} announced a ${pool.length}-man tournament.`); return save(u); }
  function simTournament(u){ u=u||get(); if(!u.tournament) return null; const t=u.tournament;
    while(t.alive.length>1){ const next=[]; for(let i=0;i+1<t.alive.length;i+=2){ const A=u.fighters[t.alive[i]],B=u.fighters[t.alive[i+1]]; const w=(rating(A)*(0.8+Math.random()*0.5)>=rating(B)*(0.8+Math.random()*0.5))?t.alive[i]:t.alive[i+1]; t.bracketLog.push({round:t.round,a:t.alive[i],b:t.alive[i+1],winner:w}); next.push(w); } if(t.alive.length%2) next.push(t.alive[t.alive.length-1]); t.alive=next; t.round++; }
    const champ=t.alive[0]; if(u.fighters[champ]) u.fighters[champ].momentum+=5; u.news.push(`W${u.week}: ${champ} WON the ${t.promo} tournament!`); const res={winner:champ,rounds:t.round-1,log:t.bracketLog}; u.tournament=null; save(u); return res; }

  // ===== EXPANDED CONTRACT NEGOTIATION (LLM/MDickie clauses) — mirrors native BannonLLMContractExpansion =====
  // ego scales with worth/titles/momentum; loyalty is a stable per-fighter trait. Both drive demands.
  function ego(f){ return Math.min(100, Math.round((worth(f)/9) + (f.title?25:0) + Math.max(0,f.momentum))); }
  function loyalty(f){ let h=0,n=f.name||''; for(let i=0;i<n.length;i++) h=(h+n.charCodeAt(i)*7)|0; return 25+(Math.abs(h)%60); } // 25..85 stable
  // rival-promotion interest: how badly another promo wants this fighter (leverage in talks).
  function rivalInterest(u,f){ return Math.round(worth(f) * (0.5 + (ego(f)/200))); }
  // what the fighter DEMANDS this negotiation: multi-clause, ego/worth-scaled (Negotiations.bb + LLM clauses).
  function demands(u,name){ const f=u.fighters[name]; if(!f) return null; const w=worth(f), e=ego(f);
    // THRESHOLDS RE-SCALED TO OUR ACTUAL EGO RANGE. These came across from a port written against a
    // different worth scale and were unreachable here: measured across the whole 120-man roster on a
    // fresh universe, ego tops out at 73 with a median of 24, so `creativeControl: e>=85` was NEVER
    // true for anybody. That made this clause dead, and it made bookingBreach() — which only fires
    // on a man WITH creative control booked to lose — permanently dead behind it. Re-pegged to the
    // real distribution: the top of the card (60+) gets creative control, which is roughly the top
    // handful of wrestlers, as it should be.
    return { salary:Math.round(w*10 + e*40), merchCut: e>55?50: e>38?30:15, creativeControl: e>=60,
      guaranteedWins: e>=68?3: e>=52?1:0, length: e>58?26:52, downside:Math.round(w*4), signBonus:Math.round(w*2*(e/100)) }; }
  // evaluate an OFFER {salary,merchCut,creativeControl,guaranteedWins,length,signBonus} -> accept/counter/walk.
  function negotiate(u,name,promo,offer){ u=u||get(); const f=u.fighters[name]; if(!f) return {walk:true,reason:'no such fighter'};
    offer=offer||{}; const d=demands(u,name), loy=loyalty(f), samePromo=(f.promo===promo);
    // satisfaction: how well the offer meets salary + key clauses (creative control + merch weigh heavy for big egos)
    const salOK=(offer.salary||0)>=d.salary*0.9;
    const ccOK=(!d.creativeControl)||!!offer.creativeControl;
    const merchOK=(offer.merchCut||0)>=d.merchCut*0.8;
    // THE CREATIVE-CONTROL CREDIT USED TO BE FREE MONEY. `ccOK ? 25 : 0` awards the full 25 whenever
    // the fighter did not ask for creative control — which, before the ego re-scale above, was
    // everybody. Measured: an offer at FORTY PERCENT of a man's asking salary still scored 51 out of
    // a bar of 60, so a deliberate insult read as a near-miss and walk() was unreachable. When the
    // clause is not on the table its credit now scales with how serious the money is, so a lowball
    // cannot buy 25 points for offering nothing.
    const salFrac=Math.min(1,(offer.salary||0)/Math.max(1,d.salary));
    const ccScore=d.creativeControl ? (offer.creativeControl?25:0) : Math.round(25*salFrac);
    let score=(salOK?50:Math.round(50*salFrac)) + ccScore + (merchOK?15:0) + (samePromo?loy*0.1:0);
    // rival interest raises the bar (they can walk to another promo)
    const bar=60 + (rivalInterest(u,f)>d.salary?10:0);
    if(score>=bar){ f.promo=promo; f.contractWeeks=offer.length||d.length; f.creativeControl=!!offer.creativeControl; f.title=samePromo?f.title:null; f.team=samePromo?f.team:null;
      u.news.push(`W${u.week}: ${name} SIGNED with ${promo}${offer.creativeControl?' (creative control)':''}.`); save(u); return {accept:true,score,promo}; }
    // low-ball insult -> walk; otherwise counter with the demands
    if(score< bar*0.55){ u.news.push(`W${u.week}: ${name} WALKED OUT of ${promo} talks — insulted by the offer.`); save(u); return {walk:true,score,reason:'insulting offer',demand:d}; }
    return {counter:true,score,demand:d,reason:'wants more (salary/creative control/merch)'}; }
  // MDickie classic: a fighter with creative control booked to lose refuses the job.
  function bookingBreach(u,name,bookedToLose){ const f=u.fighters[name]; if(!f) return {refuses:false};
    if(f.creativeControl && bookedToLose){ u.news.push(`W${u.week}: ${name} (creative control) REFUSES to lose tonight.`); return {refuses:true, complain:`Generate an angry refusal: ${name} has creative control and was told to lose.`}; }
    return {refuses:false}; }

  // ===== EXPANDED PROMO BATTLE (LLM promo mechanics) — mirrors native BannonPromoBattleEngine/LLMPromoMechanics =====
  // keyword -> heat effect (Promos.bb + LLM). Each promo LINE is an array of these keywords.
  const PROMO_KW={ betrayal:14, callout:10, insult:8, catchphrase:12, cheapheat:6, threat:9, respect:5, boring:-12, awkward:-10 };
  function scoreLine(f, keywords){ const cha=(f.stats&&f.stats.speed?60:60) + Math.max(0,f.momentum); let s=cha*0.15;
    (keywords||[]).forEach(k=>{ s += (PROMO_KW[String(k).toLowerCase()]||0); }); return Math.round(s); }
  // run a promo battle: aLines/bLines are arrays of keyword-arrays (exchanges). Winner gets momentum+heat.
  function promoBattle(u,aName,bName,aLines,bLines){ u=u||get(); const A=u.fighters[aName],B=u.fighters[bName]; if(!A||!B) return null;
    let sa=0,sb=0; const rounds=Math.max((aLines||[]).length,(bLines||[]).length);
    for(let i=0;i<rounds;i++){ sa+=scoreLine(A,(aLines||[])[i]); sb+=scoreLine(B,(bLines||[])[i]); }
    const winner=sa>=sb?aName:bName, loser=sa>=sb?bName:aName;
    u.fighters[winner].momentum=Math.min(20,u.fighters[winner].momentum+3);
    u.fighters[loser].momentum=Math.max(-10,u.fighters[loser].momentum-1);
    feud(u,aName,bName,3);   // a promo battle builds the feud
    u.news.push(`W${u.week}: ${winner} won a promo battle over ${loser} (${sa}-${sb}).`);
    // mic interrupt -> brawl if the loser is hot and it dragged
    const brawl = (Math.abs(sa-sb)<8) && rounds>=3;
    save(u); return {winner,loser,sa,sb,brawl}; }
  // ---- Rivalry graph (Backstage Politics Matrix) ----
  function rivKey(a,b){ return [a,b].sort().join('::'); }
  function rivalry(u,a,b){ u=u||get(); u.rivalries=u.rivalries||{}; return u.rivalries[rivKey(a,b)]||0; }
  function feud(u,a,b,amt){ u=u||get(); u.rivalries=u.rivalries||{}; const k=rivKey(a,b); u.rivalries[k]=(u.rivalries[k]||0)+(amt||5); return save(u); }
  function topFeuds(u,n){ u=u||get(); const r=u.rivalries||{}; return Object.keys(r).sort((x,y)=>r[y]-r[x]).slice(0,n||8).map(k=>({pair:k.split('::'),heat:r[k]})); }

  return { KEY, PROMOS, newUniverse, reset, get, save, showDate, bookWeek, simMatch, applyResult, playMatch, recordPlayer, advanceWeek, standings, rating, promoOf, allegianceOf,
           turnHeel, turnFace, rivalsOf, seedTeams, formTeam, worth, freeAgents, sign, rankings, generateTournament, simTournament,
           ego, loyalty, rivalInterest, demands, negotiate, bookingBreach, promoBattle, scoreLine, rivalry, feud, topFeuds };
})();
