#!/usr/bin/env node
/* build_showarena.cjs — generate the 7 book shows as creator output in
   the creator lane's `bannon.show-arena.v1` format
   (data/show-arena/<show-id>.showarena.json), from:
     - data/bannon_book_shows.json (this lane's package per show), and
     - the BANNON_SHOWS brick in BANNON_v150.src.html (the full
       Create-A-Show model: GM, participants, card, titles — verbatim
       from PR #214), and
     - the ARENAS table in BANNON_v150.src.html (preset fields).
   Run from the repo root (or pass --root). The files are GENERATED —
   edit the sources, regenerate, never hand-edit the outputs.
   The harness (book_shows_truth.cjs §11) checks the generated files
   agree with the JSON + the shows brick on every shared field.
*/
'use strict';
const fs = require('fs');
const path = require('path');

const args = process.argv.slice(2);
function argVal(name, def){
  const i = args.indexOf(name);
  return (i >= 0 && args[i + 1]) ? args[i + 1] : def;
}
const ROOT = argVal('--root', path.resolve(__dirname, '..', '..'));
const ENGINE = argVal('--engine', path.join(ROOT, 'BANNON_v150.src.html'));
const OUTDIR = path.join(ROOT, 'data', 'show-arena');

function extractLiteral(src, marker){
  const i = src.indexOf(marker);
  if (i < 0) throw new Error('marker not found: ' + marker);
  let j = src.indexOf('=', i) + 1;
  while (src[j] === ' ' || src[j] === '\n') j++;
  const open = src[j];
  const close = open === '[' ? ']' : '}';
  let depth = 0, k = j, inStr = null, esc = false;
  for (; k < src.length; k++){
    const c = src[k];
    if (inStr){
      if (esc) esc = false;
      else if (c === '\\') esc = true;
      else if (c === inStr) inStr = null;
      continue;
    }
    if (c === '"' || c === "'") inStr = c;
    else if (c === open) depth++;
    else if (c === close){ depth--; if (depth === 0){ k++; break; } }
  }
  return (new Function('return (' + src.slice(j, k) + ')'))();
}
function hexOf(n){ return '#' + (n >>> 0).toString(16).padStart(6, '0'); }

const DATA = JSON.parse(fs.readFileSync(path.join(ROOT, 'data', 'bannon_book_shows.json'), 'utf8'));
const src = fs.readFileSync(ENGINE, 'utf8');
const showsSection = src.slice(src.indexOf('BANNON_SHOWS — Bannon\'s OWN weekly shows'));
const SHOWS = extractLiteral(showsSection, 'var SHOWS = [');
const arenasSection = src.slice(src.indexOf('BANNON · ARENAS 2K26'));
const ARENAS = extractLiteral(arenasSection, 'var ARENAS = {');

/* Per-show pyro + crowd heat — lane choices, documented in
   docs/BANNON_BOOK_SHOWS.md. Pyro: STAGE is the weekly-show default;
   NONE for the two shows whose mood forbids flash (the cathedral cult
   and the shoot-style dojo); FULL for VOGUE, the glamour show.
   Heat: 0.9 rabid (cult, neon party), 0.8 hot (flagships), 0.7
   performative (VOGUE), 0.6 restrained (strong-style, shoot-style). */
const PYRO = {
  bannon_nwc: 'STAGE', bannon_slaughterhouse: 'NONE', bannon_jpcw: 'STAGE',
  bannon_level99: 'STAGE', bannon_core: 'STAGE', bannon_iron: 'NONE',
  bannon_vogue: 'FULL'
};
const HEAT = {
  bannon_nwc: 0.8, bannon_slaughterhouse: 0.9, bannon_jpcw: 0.6,
  bannon_level99: 0.9, bannon_core: 0.8, bannon_iron: 0.6, bannon_vogue: 0.7
};
const TRON_JPG = { stickup: 1, shinobi: 1, buc: 1 }; /* PR #208 flagships */
const BASE_DEF = { WM: 'WRESTLEMANIA', SD: 'SMACKDOWN', RAW: 'RAW', NXT: 'RAW' };

fs.mkdirSync(OUTDIR, { recursive: true });

DATA.shows.forEach(s => {
  const live = SHOWS.find(x => x.id === s.id);
  if (!live) throw new Error('show missing from the shows brick: ' + s.id);
  const A = ARENAS[s.arena.arenaKey];
  if (!A) throw new Error('arena preset missing: ' + s.arena.arenaKey);
  /* branding is the SHOW's images (PR #208 registry, keyed by the show's
     brand) — not the arena preset's (the arenas brick reskins BANNON_2K
     from bannon/, but CORE UNLOCKED is brand BUC, so its branding is
     buc/). The two layers coexist, like the ring assembly's
     show-vs-preset resolution. */
  const dir = s.brand.toLowerCase();
  const tronExt = TRON_JPG[dir] ? 'jpg' : 'png';
  const hasFloorWall = (s.logos.floor != null && s.logos.wall != null);
  const def = {
    format: 'bannon.show-arena.v1',
    id: s.id,
    show: {
      id: live.id, name: live.name, brand: live.brand, day: live.day,
      arenaKey: live.arenaKey, themeSong: live.themeSong, slogan: live.slogan,
      color1: live.color1, color2: live.color2, graphics: live.graphics,
      gm: live.gm, participants: live.participants.slice(),
      matchCount: live.matchCount, card: live.card,
      matchTable: live.matchTable, titles: live.titles, mitb: live.mitb,
      divisions: live.divisions, powerRankings: live.powerRankings.slice()
    },
    arena: {
      key: s.arena.arenaKey, name: A.name, base: s.arena.arenaKey,
      template: A.k26.template, venueSize: A.k26.venue, venue: A.venue,
      ringShape: 'rect',
      parts: {
        apron: s.ring.apron, posts: s.ring.posts,
        barricade: 'full_a', /* structure + Full_A strip overlay (PR #312) */
        stairs: true, titantron: '2k26'
      },
      colors: {
        accent: hexOf(A.accent), tron: hexOf(A.tron),
        barricade: hexOf(A.barricade), ramp: hexOf(A.ramp),
        rope: null, turnbuckle: null, mat: null,
        /* postGlow is EXPLICIT, never null: the assembly default for the
           glow is the preset tron, not the show color1 — for NWC (purple
           show, green glow), JPCW (navy, cyan) and CORE (gold, orange)
           null would paint the wrong colour. */
        postGlow: s.ring.tron
      },
      stage: {
        set: s.arena.set2k19, rampColor: hexOf(A.ramp),
        tronArt: 'show', pyro: PYRO[s.id], lightshow: null
      },
      lighting: { rig: '2k26', mood: A.mood },
      crowd: {
        /* the per-show def (NWC, STICKUP, ...) IS this base def +
           bowlScale — same bowl, same scale (see docs). The creator
           format carries the base def; the book-shows brick's
           registered per-show defs are the same layout under the
           show's name. */
        def: BASE_DEF[s.arena.set2k19], mode: '2k', quality: s.crowd.quality,
        heat: HEAT[s.id], bowlScale: s.crowd.bowlScale
      },
      announce: { tables: 'front' },
      branding: {
        logo: 'assets/images/shows/' + dir + '/logo.png',
        apron: 'assets/images/shows/' + dir + '/apron.png',
        titantron: 'assets/images/shows/' + dir + '/titantron.' + tronExt,
        floor: hasFloorWall ? 'assets/images/shows/' + dir + '/floor.png' : null,
        wall: hasFloorWall ? 'assets/images/shows/' + dir + '/wall.png' : null
      }
    }
  };
  const out = path.join(OUTDIR, s.id + '.showarena.json');
  fs.writeFileSync(out, JSON.stringify(def, null, 2) + '\n');
  console.log('wrote ' + out);
});
console.log('done: 7 show-arena defs');
