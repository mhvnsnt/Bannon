// VERBATIM EXTRACT from BANNON_v150.live.html (live host snapshot, see live_build_census.json)
// script block 148 of 274, 5509 chars, sha256 c0bd5c5d6aa46a8f…
// DO NOT EDIT the body below; the harness loads it as-is.

window.BANNON_PROMOTIONS = (function(){
  // key -> { name, short, style, region, color, prestige(0-100), desc, source }
  const P = {
    BUC:      { name:'BANNON Underground Championship', short:'BUC', style:'underground-hardcore', region:'Underground', color:'#ffcf33', prestige:96, desc:"Bannon's own underground fight club — the flagship, gold on black, where the god within is forged.", source:'BANNON canon (home promotion)' },
    AWE:      { name:'Apex Wrestling Entertainment', short:'AWE', style:'sports-entertainment', region:'USA',    color:'#c0392b', prestige:94, desc:"Kennedy's flagship — the WWE-scale spectacle of our world.", source:'All American Wrestling / canon' },
    JPCW:     { name:'Global Combat Wrestling',       short:'JPCW',style:'strong-style',         region:'Global', color:'#2c3e78', prestige:88, desc:"Combs's worldwide network — stiff, sim, international.", source:'Federation Online + puroresu / canon' },
    NWC:      { name:'New World Combat',              short:'NWC', style:'hardcore',             region:'USA',    color:'#7a3ad0', prestige:80, desc:'Book 6 upstart — anything-goes, revolution energy.', source:'canon Book 6' },
    LUCHA:    { name:'Lucha Eternal',                 short:'LE',  style:'lucha-libre',          region:'Mexico', color:'#e67e22', prestige:86, desc:'High-flying masked lucha — honor, masks, mystique.', source:'Super Lucha Libre' },
    RISING:   { name:'Rising Sun Circuit',            short:'RSC', style:'puroresu',             region:'Japan',  color:'#c0392b', prestige:83, desc:'Pure puroresu — respect, king’s road, hard hits.', source:'Rising Sun Puroresu' },
    MAPLE:    { name:'Maple Chain Grappling',         short:'MCG', style:'technical',            region:'Canada', color:'#16a085', prestige:84, desc:'Chain-wrestling technicians — mat purists.', source:'Maple Leaf Grappling' },
    IRONDOJO: { name:'Iron Dojo',                     short:'IDJ', style:'strong-style',         region:'Japan',  color:'#34495e', prestige:84, desc:'Strong-style dojo — stiff exchanges, fighting spirit.', source:'Strong Style Wrestling' },
    SANDLOT:  { name:'Sandlot Syndicate',             short:'SLS', style:'backyard-hardcore',    region:'USA',    color:'#8e6a2f', prestige:70, desc:'Backyard/garage hardcore — weekend warriors, weapons, chaos.', source:'Weekend Warriors / backyard' },
    OCTAGON:  { name:'Octagon League',                short:'OCT', style:'mma-shoot',            region:'USA',    color:'#111318', prestige:90, desc:'Shoot-fighting cage league — our UFC analog.', source:'UFC / shoot' },
    LEGACY:   { name:'Legacy Territories',            short:'LGT', style:'old-school',           region:'USA',    color:'#b8912f', prestige:78, desc:'Old-school territory rasslin’ — our WCW/NWA analog.', source:'WCW / old school' },
    NETFED:   { name:'NetFed',                        short:'NF',  style:'indie-online',         region:'Online', color:'#2980b9', prestige:75, desc:'Streaming indie federation — viral, scrappy, online-first.', source:'Federation Online' },
    PROVING:  { name:'The Proving Ground',            short:'TPG', style:'developmental',        region:'USA',    color:'#7f8c8d', prestige:60, desc:'Wrestling school / developmental — where careers begin.', source:'Wrestling School' },
    // ---- BOOK promotions ----
    STICKUP:  { name:'The Stick-Up Cult',            short:'SUC', style:'cult-hardcore',        region:'Underground', color:'#1e1e1e', prestige:72, desc:'Jackboy’s cult collective — fear, loyalty, robbery-as-gimmick (books).', source:'books: Stick-Up' },
    HOLLYWOOD:{ name:'Hollywood Booking Co.',         short:'HBC', style:'entertainment',        region:'Hollywood', color:'#d4af37', prestige:82, desc:'Showbiz booking — scripts, celebrities, worked drama (books).', source:'books: Hollywood' },
    SHINOBI:  { name:'Shinobi 99',                    short:'S99', style:'trap-shinobi',         region:'Neo-Tokyo', color:'#39ff14', prestige:85, desc:'Trap Shinobi Super Level 99 — cyber-ninja super promotion (books).', source:'books: Trap Shinobi' }
  };
  const KEYS = Object.keys(P);
  function get(k){ return P[String(k||'').toUpperCase()]||null; }
  function list(){ return KEYS.map(k=>Object.assign({key:k}, P[k])); }
  function keys(){ return KEYS.slice(); }
  // assign a fighter to a promotion from faction/style/bio (proprietary spread, deterministic hash fallback)
  function assign(f){ const fac=((f&&f.faction)||'').toLowerCase(), bio=((f&&f.bio)||'').toLowerCase(), st=((f&&(f.style||f.archetype))||'').toLowerCase();
    if(/stick.?up|jackboy|cult/.test(bio+fac)) return 'STICKUP';
    if(/shinobi|trap|ninja/.test(bio+fac)) return 'SHINOBI';
    if(/hollywood/.test(bio+fac)) return 'HOLLYWOOD';
    if(/lucha|toro|fuego|mexic/.test(bio+st)) return 'LUCHA';
    if(/puro|japan|iida|arashi|saito|tanaka|tatsu/.test(bio)) return 'RISING';
    if(/nwc|new world/.test(bio+fac)) return 'NWC';
    if(/jpcw|combs|global|strong/.test(bio+fac)) return 'JPCW';
    if(/mma|shoot|octagon/.test(bio+st)) return 'OCTAGON';
    if(/alliance|corporate|kennedy|awe/.test(bio+fac)) return 'AWE';
    // hash-split the rest across the mid-card promotions so the world feels populated
    const pool=['AWE','JPCW','NWC','LUCHA','RISING','MAPLE','IRONDOJO','SANDLOT','LEGACY','NETFED','PROVING'];
    let h=0; const nm=((f&&(f.name))||'X'); for(let i=0;i<nm.length;i++) h=(h*31+nm.charCodeAt(i))>>>0;
    return pool[h%pool.length]; }
  return { P, get, list, keys, assign };
})();
