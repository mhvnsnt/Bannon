// VERBATIM EXTRACT from BANNON_v150.live.html (live host snapshot, see live_build_census.json)
// script block 132 of 274, 20916 chars, sha256 39ec910cde358958…
// DO NOT EDIT the body below; the harness loads it as-is.

window.BANNON_JUKEBOX = (function(){
  const LS='bannon_jukebox_v1', DB='bannonAudioDB', STORE='tracks';
  // banked default soundtrack (owner's own music). cat: menu|match|entrance|victory|any. Reassignable.
  // Tracks are referenced by their RELATIVE path; they STREAM from the repo CDN (same as the fighter
  // models) so the APK stays lean — no audio bundled. In the packaged app (file://) we go straight to
  // the CDN; on the web we use the local copy; an error-fallback covers either case.
  const A='assets/audio/';
  const CDN=(window.MODEL_CDN_BASE||'https://raw.githubusercontent.com/mhvnsnt/Bannon/main/');
  function resolveAudioUrl(rel){ if(!rel || /^(https?:|blob:|data:|idb:)/.test(rel)) return rel;
    return (location.protocol==='file:' || window.BANNON_AUDIO_CDN) ? CDN+rel : rel; }
  const DEFAULT_TRACKS=[
    {id:'bannon_theme', name:"BANNON Theme (a cappella + rain)", url:A+'bannon_theme.m4a', cat:['entrance','menu'], artist:'M'},
    {id:'opps_fallin',  name:"Opps Fallin (ft Jackboy/Finxsse)", url:A+'opps_fallin.ogg', cat:['entrance','match'], artist:'M'},
    {id:'gmg_champion', name:"GMG Champion",         url:A+'gmg_champion.ogg', cat:['victory','entrance'], artist:'M'},
    {id:'dx',           name:"DX",                   url:A+'dx.ogg',   cat:['entrance','match'], artist:'M'},
    {id:'cult',         name:"Cult",                 url:A+'cult.ogg', cat:['entrance','match'], artist:'M'},
    {id:'caution',      name:"Caution",              url:A+'caution.ogg', cat:['match','entrance'], artist:'M'},
    {id:'jeans',        name:"Jeans",                url:A+'jeans.ogg', cat:['menu','match'], artist:'M'},
    {id:'ceo_mindset',  name:"CEO Mindset (GMG ft M)",url:A+'ceo_mindset.ogg', cat:['menu','entrance'], artist:'M'},
    {id:'sickness',     name:"Sickness",             url:A+'sickness.mp3', cat:['match','entrance'], artist:'M'},
    {id:'slo_burn',     name:"Slo Burn",             url:A+'slo_burn.mp3', cat:['menu'], artist:'M'},
    {id:'dbz',          name:"DBZ",                  url:A+'dbz.m4a', cat:['match','entrance'], artist:'M'},
    {id:'mars_japanese_denim',name:"Japanese Denim (Mars FMMG)", url:A+'mars_japanese_denim.m4a', cat:['menu','entrance'], artist:'Mars FMMG'},
    {id:'mars_zumbando',name:"Zumbando (Mars FMMG)", url:A+'mars_zumbando.m4a', cat:['entrance','match'], artist:'Mars FMMG'},
    {id:'mars_dio',     name:"Dio (Mars FMMG)",      url:A+'mars_dio.m4a', cat:['entrance','match'], artist:'Mars FMMG'},
    {id:'mars_picadero',name:"Picadero (Mars FMMG)", url:A+'mars_picadero.m4a', cat:['entrance','match'], artist:'Mars FMMG'},
    {id:'mars_obscuro', name:"Obscuro Cuerno de Chivo (Mars FMMG)", url:A+'mars_obscuro.m4a', cat:['entrance','match'], artist:'Mars FMMG'},
  ];
  // default role assignments (canon): BANNON -> his theme; Finxsse/Stick-Up -> the collab.
  const DEFAULT_CFG={ menu:'ceo_mindset', match:null /* shuffle match pool */, victory:'gmg_champion',
    entrance:{ BANNON:'bannon_theme', MAIME:'sickness', FINXSSE:'opps_fallin', STICK_UP:'opps_fallin' } };

  let cfg=(function(){ try{ const s=localStorage.getItem(LS); if(s) return Object.assign({},DEFAULT_CFG,JSON.parse(s)); }catch(e){} return JSON.parse(JSON.stringify(DEFAULT_CFG)); })();
  let userTracks=[];   // IDB-added tracks {id,name,cat,idb:true}; blobs resolved to object URLs on demand
  const urlCache={};   // id -> objectURL for idb blobs
  function saveCfg(){ try{ localStorage.setItem(LS, JSON.stringify(cfg)); }catch(e){} }
  // TRACK MANAGER metadata layer: rename/artist/hide overrides for BUILT-IN tracks persist in
  // localStorage; IDB-added tracks edit their own records. Hidden tracks drop out of every pool.
  const METAKEY='bannon_jukebox_meta';
  let meta=(function(){ try{ return JSON.parse(localStorage.getItem(METAKEY)||'{}'); }catch(e){ return {}; } })();
  function saveMeta(){ try{ localStorage.setItem(METAKEY, JSON.stringify(meta)); }catch(e){} }
  function allTracks(){ return DEFAULT_TRACKS.concat(userTracks)
    .map(t=>{ const m=meta[t.id]; return m?Object.assign({},t,{name:(m.name!=null?m.name:t.name),artist:(m.artist!=null?m.artist:t.artist),_hidden:!!m.hidden}):t; })
    .filter(t=>!t._hidden); }
  function trackById(id){ return allTracks().find(t=>t.id===id)||null; }
  function pool(cat){ return allTracks().filter(t=>(t.cat||[]).indexOf(cat)>=0); }

  // ---- IndexedDB (owner adds unlimited tracks in-game; stored locally, no repo bloat) ----
  function idb(){ return new Promise((res,rej)=>{ const r=indexedDB.open(DB,1); r.onupgradeneeded=e=>{ e.target.result.createObjectStore(STORE,{keyPath:'id'}); }; r.onsuccess=e=>res(e.target.result); r.onerror=e=>rej(e); }); }
  async function idbPut(rec){ const db=await idb(); return new Promise((res,rej)=>{ const tx=db.transaction(STORE,'readwrite'); tx.objectStore(STORE).put(rec); tx.oncomplete=()=>res(); tx.onerror=rej; }); }
  async function idbAll(){ try{ const db=await idb(); return await new Promise((res)=>{ const out=[]; const tx=db.transaction(STORE,'readonly'); tx.objectStore(STORE).openCursor().onsuccess=e=>{ const c=e.target.result; if(c){ out.push(c.value); c.continue(); } else res(out); }; }); }catch(e){ return []; } }
  async function loadUserTracks(){ const recs=await idbAll(); userTracks=recs.map(r=>({id:r.id,name:r.name,cat:r.cat||['menu','match'],idb:true,artist:r.artist||'you'})); return userTracks; }
  // add a File/Blob as a track. cat = array of roles. Returns the new id.
  async function addTrack(file, cat, name){ const id='u_'+Date.now()+'_'+Math.random().toString(36).slice(2,7);
    await idbPut({id, name:name||file.name||id, cat:cat||['menu','match'], artist:'you', blob:file});
    await loadUserTracks(); return id; }
  // pop a file picker and add whatever the owner selects (multi-select ok).
  function addTrackPrompt(cat){ const inp=document.createElement('input'); inp.type='file'; inp.accept='audio/*'; inp.multiple=true;
    inp.onchange=async()=>{ for(const f of inp.files){ await addTrack(f, cat||['menu','match'], f.name.replace(/\.[^.]+$/,'')); } try{ (window.toast||function(){})('Added '+inp.files.length+' track(s) to the jukebox.'); }catch(e){} };
    inp.click(); }
  async function idbBlobUrl(id){ if(urlCache[id]) return urlCache[id]; const db=await idb(); const rec=await new Promise((res)=>{ const tx=db.transaction(STORE,'readonly'); tx.objectStore(STORE).get(id).onsuccess=e=>res(e.target.result); }); if(!rec||!rec.blob) return null; return urlCache[id]=URL.createObjectURL(rec.blob); }
  // ---- TRACK MANAGER ops: delete (idb = real delete; built-in = hide), rename, artist ----
  async function idbDel(id){ try{ const db=await idb(); await new Promise((res,rej)=>{ const tx=db.transaction(STORE,'readwrite'); tx.objectStore(STORE).delete(id); tx.oncomplete=res; tx.onerror=rej; });
    if(urlCache[id]){ try{ URL.revokeObjectURL(urlCache[id]); }catch(e){} delete urlCache[id]; } await loadUserTracks(); return true; }catch(e){ return false; } }
  async function idbUpdate(id,patch){ try{ const db=await idb(); const rec=await new Promise(res=>{ const tx=db.transaction(STORE,'readonly'); tx.objectStore(STORE).get(id).onsuccess=e=>res(e.target.result); });
    if(!rec) return false; Object.assign(rec,patch); await idbPut(rec); await loadUserTracks(); return true; }catch(e){ return false; } }
  async function removeTrack(id){ if(DEFAULT_TRACKS.find(x=>x.id===id)){ meta[id]=Object.assign({},meta[id],{hidden:true}); saveMeta(); return 'hidden'; }
    return (await idbDel(id))?'deleted':false; }
  function renameTrack(id,name,artist){ const u=userTracks.find(x=>x.id===id);
    if(u) return idbUpdate(id, Object.assign({}, name!=null?{name:name}:{}, artist!=null?{artist:artist}:{}));
    meta[id]=Object.assign({},meta[id], name!=null?{name:name}:{}, artist!=null?{artist:artist}:{}); saveMeta(); return Promise.resolve(true); }
  function restoreHidden(){ for(const k in meta){ if(meta[k]) delete meta[k].hidden; } saveMeta(); }
  // ---- TRACK MANAGER panel: see every track (incl. hidden), preview to IDENTIFY it, rename /
  // set artist / delete-or-hide / re-add. The "mystery accidental song" flow: hit ▶ on each row. ----
  let mgr=null; const pv=(typeof Audio!=='undefined')?new Audio():null;
  async function openManager(){ await loadUserTracks();
    if(!mgr){ mgr=document.createElement('div');
      mgr.style.cssText='position:fixed;inset:7% 9%;z-index:100002;background:#0a0c12f7;border:1px solid #ff7a1a;border-radius:12px;padding:14px;color:#ffd9a8;font:12px var(--f-ui);overflow:auto;box-shadow:0 12px 44px #000d;';
      document.body.appendChild(mgr); }
    mgr.style.display='block';
    const rows=DEFAULT_TRACKS.map(t=>{ const m=meta[t.id]||{}; return Object.assign({},t,{name:(m.name!=null?m.name:t.name),artist:(m.artist!=null?m.artist:t.artist),_hidden:!!m.hidden,_src:'BUILT-IN'}); })
      .concat(userTracks.map(t=>Object.assign({},t,{_src:'ADDED'})));
    let h='<div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:10px">'+
      '<b style="color:#ff7a1a;font-size:15px;letter-spacing:2px">🎶 TRACK MANAGER <span style="font-size:10px;color:#9a8">'+rows.length+' tracks · ▶ to identify · idb deletes are permanent</span></b>'+
      '<span><button data-jm="add" style="background:#1a2a12;border:1px solid #7CFC00;color:#7CFC00;padding:6px 10px;border-radius:6px;cursor:pointer;font:bold 11px ui-var(--f-mono)">＋ ADD TRACKS</button> '+
      '<button data-jm="unhide" style="background:#14100c;border:1px solid #543;color:#c9b98a;padding:6px 10px;border-radius:6px;cursor:pointer;font:11px ui-var(--f-mono)">↺ RESTORE HIDDEN</button> '+
      '<button data-jm="close" style="background:none;border:none;color:#ffd9a8;font-size:19px;cursor:pointer">✕</button></span></div>';
    rows.forEach(t=>{ h+='<div style="display:flex;align-items:center;gap:8px;padding:6px 4px;border-bottom:1px solid #221a28'+(t._hidden?';opacity:.45':'')+'">'+
      '<button data-jp="'+t.id+'" style="background:#14202c;border:1px solid #4af;color:#9cf;width:30px;padding:4px 0;border-radius:5px;cursor:pointer">▶</button>'+
      '<span style="flex:1"><b style="color:#ffe0b0">'+String(t.name).replace(/[<>&]/g,'')+'</b>'+(t._hidden?' <i style="color:#a55">(hidden)</i>':'')+
      '<br><span style="font-size:10px;color:#9a8">'+String(t.artist||'?').replace(/[<>&]/g,'')+' · '+(t.cat||[]).join('/')+' · '+t._src+'</span></span>'+
      '<button data-jr="'+t.id+'" style="background:#14100c;border:1px solid #543;color:#ffd9a8;padding:4px 8px;border-radius:5px;cursor:pointer">✏ NAME</button>'+
      '<button data-ja="'+t.id+'" style="background:#14100c;border:1px solid #543;color:#ffd9a8;padding:4px 8px;border-radius:5px;cursor:pointer">🎤 ARTIST</button>'+
      '<button data-jd="'+t.id+'" style="background:#2a1212;border:1px solid #a55;color:#faa;padding:4px 8px;border-radius:5px;cursor:pointer">'+(t._src==='ADDED'?'✕ DELETE':(t._hidden?'UNHIDE':'✕ HIDE'))+'</button></div>'; });
    mgr.innerHTML=h;
    mgr.querySelector('[data-jm="close"]').onclick=()=>{ mgr.style.display='none'; try{ pv&&pv.pause(); }catch(e){} };
    mgr.querySelector('[data-jm="add"]').onclick=()=>{ addTrackPrompt(); setTimeout(openManager,1500); };
    mgr.querySelector('[data-jm="unhide"]').onclick=()=>{ restoreHidden(); openManager(); };
    mgr.querySelectorAll('[data-jp]').forEach(b=>b.onclick=async()=>{ try{ const t=DEFAULT_TRACKS.find(x=>x.id===b.dataset.jp)||userTracks.find(x=>x.id===b.dataset.jp);
      const s=await srcFor(t); if(!s||!pv) return; if(!pv.paused && pv.__id===t.id){ pv.pause(); b.textContent='▶'; return; }
      pv.src=s; pv.__id=t.id; pv.volume=0.9; pv.play(); mgr.querySelectorAll('[data-jp]').forEach(x=>x.textContent='▶'); b.textContent='■'; }catch(e){} });
    mgr.querySelectorAll('[data-jr]').forEach(b=>b.onclick=async()=>{ const nm=prompt('New track name:'); if(nm!=null&&nm.trim()){ await renameTrack(b.dataset.jr, nm.trim(), null); openManager(); } });
    mgr.querySelectorAll('[data-ja]').forEach(b=>b.onclick=async()=>{ const ar=prompt('Artist:'); if(ar!=null&&ar.trim()){ await renameTrack(b.dataset.ja, null, ar.trim()); openManager(); } });
    mgr.querySelectorAll('[data-jd]').forEach(b=>b.onclick=async()=>{ const id=b.dataset.jd;
      if(DEFAULT_TRACKS.find(x=>x.id===id)&&meta[id]&&meta[id].hidden){ delete meta[id].hidden; saveMeta(); openManager(); return; }
      if(userTracks.find(x=>x.id===id)&&!confirm('Permanently DELETE this added track?')) return;
      await removeTrack(id); openManager(); });
  }
  async function srcFor(t){ if(!t) return null; if(t.idb) return await idbBlobUrl(t.id); return resolveAudioUrl(t.url); }

  // ---- playback ----
  // bgAudio does NOT loop: when a track ENDS we auto-advance to the next in the current context
  // (menu/match) like a playlist — fixes "doesn't change song after it finishes". UI events that
  // re-call menu()/match() are made idempotent below so they DON'T restart the song (fixes "changes
  // song every time you change menu/attire/character").
  const bgAudio=new Audio(); bgAudio.loop=false; bgAudio.preload='auto';
  const oneShot=new Audio(); oneShot.preload='auto';
  // CDN error-fallback: if a local/relative track fails to load (e.g. web host without the file, or a
  // stale cache), retry once against the repo CDN before giving up — mirrors the fighter-model fallback.
  function _cdnFallback(aud){ aud.addEventListener('error', ()=>{ try{
    const rel=aud.dataset.rel; if(rel && aud.dataset.cdnTried!=='1' && !/^https?:/.test(rel)){
      aud.dataset.cdnTried='1'; aud.src=CDN+rel; aud.load(); if(aud.dataset.wantPlay==='1') aud.play().catch(()=>{}); } }catch(e){} }); }
  _cdnFallback(bgAudio); _cdnFallback(oneShot);
  let vol=(function(){ try{ return +localStorage.getItem('bannon_music_vol')||0.55; }catch(e){ return 0.55; } })();
  bgAudio.volume=vol; oneShot.volume=Math.min(1,vol+0.1);
  function setVolume(v){ vol=Math.max(0,Math.min(1,v)); bgAudio.volume=vol; oneShot.volume=Math.min(1,vol+0.1); try{ localStorage.setItem('bannon_music_vol',String(vol)); }catch(e){} }
  let curBg=null, unlocked=false, curMode='menu';
  // set an audio element's src + remember the RELATIVE path (for the CDN error-fallback) + play intent
  function _apply(aud, t, s, play){ aud.dataset.cdnTried='';
    if(t && !t.idb && t.url && !/^(https?:|blob:|data:)/.test(t.url)) aud.dataset.rel=t.url; else aud.removeAttribute('data-rel');
    aud.dataset.wantPlay=play?'1':''; aud.src=s; if(play) aud.play().catch(()=>{}); }
  async function playBg(t){ if(!t){ bgAudio.pause(); curBg=null; return; } const s=await srcFor(t); if(!s) return; curBg=t.id; _apply(bgAudio, t, s, unlocked); }
  function shuffle(a){ return a.slice().sort(()=>Math.random()-0.5); }
  // is the bed currently playing (not paused/ended)? used to keep menu()/match() from restarting a song.
  function bgPlaying(){ return !!(curBg && bgAudio.src && !bgAudio.paused && !bgAudio.ended); }
  // AUTO-ADVANCE: when a bed track finishes, roll to the NEXT track in the SAME context (menu/match),
  // skipping the one that just played — a real playlist instead of a single looping song.
  bgAudio.addEventListener('ended', ()=>{ try{
    const p=pool(curMode); const others=p.filter(t=>t.id!==curBg); const from=others.length?others:(p.length?p:allTracks());
    const t=from[Math.floor(Math.random()*from.length)]; if(t) playBg(t);
  }catch(e){} });
  // menu: assigned menu track (or shuffle the menu pool). IDEMPOTENT — if the menu bed is already
  // playing, DON'T restart it (so opening submenus / changing attire or character keeps the song).
  async function menu(force){ curMode='menu'; if(!force && bgPlaying()) return;
    const t=cfg.menu?trackById(cfg.menu):shuffle(pool('menu'))[0]; await playBg(t); }
  // match: assigned match track (or shuffle the match pool). Idempotent within a match, switches from menu.
  // MATCH MUSIC IS OFF BY DEFAULT (owner): during a match we want the crowd + commentary, not a bed.
  // matchMusicOn is persisted; the settings toggle / music bar flips it. When off, match() stops the bed.
  let matchMusicOn = (function(){ try{ return localStorage.getItem('bannon_match_music')==='1'; }catch(e){ return false; } })();
  function getMatchMusic(){ return matchMusicOn; }
  function setMatchMusic(on){ matchMusicOn=!!on; try{ localStorage.setItem('bannon_match_music', matchMusicOn?'1':'0'); }catch(e){}
    // apply immediately if a match is live
    try{ const gs=(typeof gameState!=='undefined')?gameState:window.gameState; if(gs==='fight'){ matchMusicOn?match(true):stop(); } }catch(e){} return matchMusicOn; }
  async function match(force){ if(!matchMusicOn){ await stop(); return; }   // off by default -> silence the bed for crowd/commentary
    const wasMenu=(curMode!=='match'); curMode='match'; if(!force && !wasMenu && bgPlaying()) return;
    const t=cfg.match?trackById(cfg.match):shuffle(pool('match'))[0]; await playBg(t); }
  async function stop(){ bgAudio.pause(); curBg=null; }
  // NEXT (the menu bar's ⏭): advance to a DIFFERENT track. Browses the WHOLE library and skips the
  // current one, so the assigned menu track can't pin playback to a single song (the "only Business
  // That Pays ever plays" bug). Loops the picked track like the menu bed.
  async function next(){ const all=allTracks(); if(!all.length) return null;
    const others=all.filter(t=>t.id!==curBg); const from=others.length?others:all;
    const t=from[Math.floor(Math.random()*from.length)]; await playBg(t); return t.id; }   // manual skip; auto-advance on 'ended'
  // entrance/victory: one-shots (don't loop), by character where assigned else pool
  async function entrance(charKey){ const id=(cfg.entrance&&cfg.entrance[charKey])|| (shuffle(pool('entrance'))[0]||{}).id; const t=trackById(id); const s=await srcFor(t); if(s){ _apply(oneShot, t, s, unlocked); } return id; }
  async function victory(charKey){ const id=(cfg.entrance&&cfg.entrance[charKey]&&trackById(cfg.entrance[charKey])&&(pool('victory').some(x=>x.id===cfg.entrance[charKey]))?cfg.entrance[charKey]:cfg.victory)||(shuffle(pool('victory'))[0]||{}).id; const t=trackById(id); const s=await srcFor(t); if(s){ bgAudio.pause(); _apply(oneShot, t, s, unlocked); } return id; }

  // assignment API (persisted)
  function assignMenu(id){ cfg.menu=id; saveCfg(); }
  function assignMatch(id){ cfg.match=id; saveCfg(); }
  function assignVictory(id){ cfg.victory=id; saveCfg(); }
  function assignEntrance(charKey,id){ cfg.entrance=cfg.entrance||{}; cfg.entrance[charKey]=id; saveCfg(); }
  function list(){ return allTracks().map(t=>({id:t.id,name:t.name,cat:t.cat,artist:t.artist,idb:!!t.idb})); }

  // gesture-unlock (browsers block autoplay until a user interaction) — start menu music on first tap/key.
  function unlock(){ if(unlocked) return; unlocked=true; try{ if(curBg||bgAudio.src){ bgAudio.play().catch(()=>{}); } else { menu(); } }catch(e){} }
  ['pointerdown','touchstart','keydown'].forEach(ev=>window.addEventListener(ev, unlock, {once:false, passive:true}));

  // defensive hooks into the existing game events (only if present) — start match music on a fight, menu on menu.
  function hookGame(){
    try{ const sf=window.startFight; if(typeof sf==='function' && !sf.__jukeHooked){ window.startFight=function(){ try{ match(); }catch(e){} return sf.apply(this,arguments); }; window.startFight.__jukeHooked=1; } }catch(e){}
    // VICTORY music on a win — play the winner's assigned victory/entrance theme (else the default).
    try{ const dw=window.declareWinner; if(typeof dw==='function' && !dw.__jukeHooked){ window.declareWinner=function(w){ try{ let ck=null; if(w){ ck=(typeof charModelKey==='function')?charModelKey(w):String((w.opts&&w.opts.name)||w.name||'').toUpperCase().replace(/[^A-Z0-9]/g,'_'); } victory(ck); }catch(e){} return dw.apply(this,arguments); }; window.declareWinner.__jukeHooked=1; } }catch(e){}
    // watch for return-to-menu: light poll on gameState
    let last=null; setInterval(()=>{ try{ const gs=(typeof gameState!=='undefined')?gameState:window.gameState; if(gs===last) return;
      // on (re)entering a menu with nothing playing (e.g. after a match/victory one-shot), start the
      // menu bed. menu() is idempotent so this never restarts a song that's already going.
      if((gs==='menu'||String(gs).indexOf('menu')===0) && !bgPlaying() && unlocked){ menu(); } last=gs; }catch(e){} }, 1200);
  }

  // init: load any owner-added tracks, then hook up. (Menu music starts on first interaction.)
  loadUserTracks().then(()=>{ hookGame(); });

  return { DEFAULT_TRACKS, list, pool, trackById, addTrack, addTrackPrompt, loadUserTracks,
           menu, match, next, stop, entrance, victory, setVolume, getVolume:()=>vol,
           getMatchMusic, setMatchMusic, openManager, removeTrack, renameTrack, restoreHidden,
           assignMenu, assignMatch, assignVictory, assignEntrance, cfg:()=>cfg, unlock };
})();
