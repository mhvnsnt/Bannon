/* Bannon Moveset Creator v2 — WWE 2K Create-A-Moveset layout.
   Data: data/roster.json (meta + categories + 209-wrestler list, loads first)
   and data/library.json (13,499 moves, loads in the background), plus one
   data/wrestlers/<id>.json per wrestler (249-276 of 358 slots, fetched on
   demand when a wrestler is picked). Built by ../build_data_v2.py from the
   moveset-fill program output, run #4: phase 1 slot-correctness fix +
   phase 2 system slots (55,410 slotted, 68,113 moves in movesets, 34,929
   clip-linked). The 50 system slots show as their own SYSTEM row in the
   MOVES list, after 2K's 14 categories.
   Reference: ../refs/REFERENCE.md (real 2K25/2K26 screens).
   No build step, no framework. Phone-first. */
"use strict";

var ROSTER = null;   // meta + categories + wrestler list (meta only)
var MOVES = null;    // move id -> move object (library.json)
var LIB_READY = false;
var WRESTLERS = {};  // wrestler id -> {slots, unslotted} (per-wrestler file)
var WRESTLER_LOADING = {};
var NAME_TO_MOVE = {};
var SLOT_TO_CAT = {};  // 2K slot -> v1 category id (for the picker's pool)
var CAT_BY_ID = {};

var LS_KEY = "bannon-moveset-v1";   // same key as v1: edits carry over
var FAV_KEY = "bannon-moveset-favs";
var edits = {};
var favs = {};
try { edits = JSON.parse(localStorage.getItem(LS_KEY) || "{}") || {}; } catch (e) { edits = {}; }
try { favs = JSON.parse(localStorage.getItem(FAV_KEY) || "{}") || {}; } catch (e) { favs = {}; }

/* 2K's MOVES categories, in 2K's order (REFERENCE.md §10). Slot lists are
   derived from the v1 categories at load — never hardcoded. */
var CATS_2K = [
  { id: "standing", label: "STANDING", subs: [
    { id: "front", label: "FRONT", from: ["strike_stand", "strike_run", "grapple_front"] },
    { id: "rear", label: "REAR", from: ["grapple_back"] },
    { id: "carry", label: "CARRY", from: ["carry"] },
    { id: "footcatch", label: "FOOT CATCH", from: [] },
    { id: "leverage", label: "LEVERAGE PIN", from: [] } ] },
  { id: "ground", label: "GROUND", from: ["ground"] },
  { id: "corner", label: "CORNER", from: ["corner"] },
  { id: "rope", label: "ROPE", from: ["rope"] },
  { id: "whip", label: "IRISH WHIP", from: ["whip"] },
  { id: "apron", label: "APRON", from: ["apron"] },
  { id: "signatures", label: "SIGNATURES", kind: "sig" },
  { id: "finisher", label: "FINISHER", kind: "fin" },
  { id: "diving", label: "DIVING", from: ["dive"] },
  { id: "springboard", label: "SPRINGBOARD", from: ["springboard"] },
  { id: "holds", label: "HOLDS", kind: "holds" },
  { id: "matchtype", label: "MATCH TYPE", from: [] },
  { id: "other", label: "OTHER ATTACKS", from: ["tag"] },
  { id: "prematch", label: "PRE-MATCH", from: ["taunt"] },
  /* Bannon extra, AFTER 2K's 14 so their order is untouched: the 50 2K26
     system slots (reversals, evasion, ring in/out, rope climbs, tag/dual,
     comebacks, get-ups, environment, system taunts, idle, entrance).
     2K doesn't let you edit these in its moveset editor — they're
     system-assigned — but they're real moves in the wrestlers' data now,
     so they get their own row instead of being misfiled elsewhere. */
  { id: "system", label: "SYSTEM", from: ["system"] },
];
/* Full-body renders for the roster detail panel (2K shows the wrestler's
   model beside the info). All 209 have one now: VPW2 textured renders
   for the 98 VPW2 wrestlers, KoC2 renders (flat gray — KoC2 textures
   not extracted yet) for the 111 KoC2-only wrestlers. Headshots are
   dedicated close-up renders in headshots/, not crops — the v6 lane
   found full-body crops don't make clean headshots. */
var PORTRAITS = {
  "2-trainee": 1, "3-trainee": 1, "4-trainee": 1, "abdullah-the-butcher": 1,
  "akira": 1, "akira-taue": 1, "akitoshi-saito": 1, "amigo-inamura": 1,
  "andy-the-gigant": 1, "arashi": 1, "asuka-matsunaga": 1, "azteca-dragoon": 1,
  "big-john-tenta": 1, "black-cat": 1, "black-tiger": 1, "blue-wolf": 1,
  "bo-lassen": 1, "bomber-tsukamoto": 1, "buchanan": 1, "c-w-anderson": 1,
  "caesar-masakado": 1, "cassandra-galilei": 1, "cassandra-onizuka": 1, "d-lo-brown": 1,
  "daddy-fang-jr": 1, "daisuke-ikeda": 1, "dr-jr": 1, "eison-inoshita": 1,
  "el-masquerade": 1, "el-samurai": 1, "fugo-2-yumeji": 1, "fuyuki-takahashi": 1,
  "gary-albright": 1, "gedo": 1, "genichiro-tenryu": 1, "george-hines": 1,
  "giant-baba": 1, "giant-kimala": 1, "gigantes": 1, "gordon-cry": 1,
  "great-muta": 1, "gurjan-tamwell": 1, "haruka-eigen": 1, "harumichi-fubuki": 1,
  "hashif-khan": 1, "hayate": 1, "hideki-hosaka": 1, "hiro-saito": 1,
  "hirooki-goto": 1, "hiroshi-hase": 1, "hiroshi-nagao": 1, "hiroshi-tanahashi": 1,
  "hirotaka-yokoi": 1, "hiroyoshi-tenzan": 1, "issei-shintani": 1, "jado": 1,
  "jamal": 1, "johnny-ace": 1, "johnny-smith": 1, "joko-wada": 1,
  "josh-barnett": 1, "jun-akiyama": 1, "jun-izumida": 1, "jun-kasai": 1,
  "jushin-thunder-liger": 1, "kaiser": 1, "kantaro-hoshino": 1, "katsuhiko-nakajima": 1,
  "katsushi-takemura": 1, "katsuyori-shibata": 1, "kaz-hayashi": 1, "kazuhiko-ogasa": 1,
  "kazunari-murakami": 1, "kazunari-sasakiba": 1, "kazuo-yamazaki": 1, "kazushi-miyamoto": 1,
  "keiji-mutoh": 1, "kendo-kashin": 1, "kengo-kimura": 1, "kensuke-sasaki": 1,
  "kenta": 1, "kenta-kobashi": 1, "kentaro-shiga": 1, "king-adamo": 1,
  "king-joe": 1, "king-kong-freddie": 1, "kiyoshi-tamura": 1, "kohei-sato": 1,
  "koji-kanemoto": 1, "kokushi-muso": 1, "kotaro-suzuki": 1, "kotetsu-yamamoto": 1,
  "kuniaki-kobayashi": 1, "kuroge-wagyuta": 1, "low-ki": 1, "makai-1": 1,
  "makai-2": 1, "makoto-hashi": 1, "manabu-nakanishi": 1, "masa-saito": 1,
  "masahiro-chono": 1, "masahito-kakihara": 1, "masakatsu-funaki": 1, "masanobu-fuchi": 1,
  "masao-inoue": 1, "masashi-aoyagi": 1, "masato-tanaka": 1, "masayuki-kono": 1,
  "masayuki-naruse": 1, "michi-takamoku": 1, "michiyoshi-ohara": 1, "mighty-inoue": 1,
  "mike-barton": 1, "mike-cairns": 1, "mini-dragoon": 1, "minoru-suzuki": 1,
  "minoru-tanaka": 1, "mitsu-hirai-jr": 1, "mitsuharu-misawa": 1, "mitsuo-momota": 1,
  "mitsuya-nagai": 1, "mixer-kajiro": 1, "mohammed-yone": 1, "muran-nanba": 1,
  "nakamichi-oyama": 1, "naofumi-yamamoto": 1, "naohiro-hoshikawa": 1, "naomichi-marufuji": 1,
  "narumi-saito": 1, "ninja-tasuke": 1, "nixon-bracey": 1, "nobuhiro-takama": 1,
  "nobutaka-araya": 1, "norio-honaga": 1, "osamu-kido": 1, "osamu-nishimura": 1,
  "power-warrior": 1, "professor-kill": 1, "python-tokio": 1, "richard-slinger": 1,
  "riki-choshu": 1, "rugger-mennai": 1, "rusher-kimura": 1, "ryoji-sai": 1,
  "ryuji-hijikata": 1, "ryushi-yanagi": 1, "ryusuke-taguchi": 1, "satoru-asako": 1,
  "satoshi-kojima": 1, "scorpio": 1, "scott-norton": 1, "seiji-sakaguchi": 1,
  "seira-schmidt": 1, "shigeo-okumura": 1, "shinjiro-otani": 1, "shinsuke-nakamura": 1,
  "shinya-hashimoto": 1, "shinya-makabe": 1, "shiro-koshinaka": 1, "shogun": 1,
  "space-elwin": 1, "stan-hansen": 1, "steve-corino": 1, "super-strong-machine": 1,
  "tadao-yasuda": 1, "taichi-ishikari": 1, "taiyo-kea": 1, "takao-omori": 1,
  "takashi-iizuka": 1, "takashi-sugiura": 1, "takashi-uwano": 1, "takeshi-morishima": 1,
  "takeshi-rikio": 1, "takuma-sano": 1, "tamon-honda": 1, "tatsuhito-takaiwa": 1,
  "tatsumi-fujinami": 1, "tatsutoshi-goto": 1, "teddy-barry": 1, "teddy-fang": 1,
  "terushige-kawabata": 1, "the-gladiator": 1, "the-jackal": 1, "the-predator": 1,
  "tom-howard": 1, "tomoaki-honma": 1, "tomohiro-ishii": 1, "tomoki-spike": 1,
  "toru-yano": 1, "toshiaki-kawada": 1, "trainee": 1, "tsunehiko-takanaka": 1,
  "tsuyoshi-kikuchi": 1, "tsuyoshi-niota": 1, "vader": 1, "vansack-acid": 1,
  "wataru-inoue": 1, "wataru-sakata": 1, "wolf-man": 1, "yamakasa-z-shinsuke": 1,
  "yoshihiro-takayama": 1, "yoshihito-sasaki": 1, "yoshiki-takahashi": 1, "yoshinari-ogawa": 1,
  "yoshinobu-kanemaru": 1, "yoshiyuki-tsujihara": 1, "yuji-nagata": 1, "yushi-ishizuka": 1,
  "yutaka-yoshie": 1,
};
var HEADSHOTS = {
  "2-trainee": 1, "3-trainee": 1, "4-trainee": 1, "abdullah-the-butcher": 1,
  "akira": 1, "akira-taue": 1, "akitoshi-saito": 1, "amigo-inamura": 1,
  "andy-the-gigant": 1, "arashi": 1, "asuka-matsunaga": 1, "azteca-dragoon": 1,
  "big-john-tenta": 1, "black-cat": 1, "black-tiger": 1, "blue-wolf": 1,
  "bo-lassen": 1, "bomber-tsukamoto": 1, "buchanan": 1, "c-w-anderson": 1,
  "caesar-masakado": 1, "cassandra-galilei": 1, "cassandra-onizuka": 1, "d-lo-brown": 1,
  "daddy-fang-jr": 1, "daisuke-ikeda": 1, "dr-jr": 1, "eison-inoshita": 1,
  "el-masquerade": 1, "el-samurai": 1, "fugo-2-yumeji": 1, "fuyuki-takahashi": 1,
  "gary-albright": 1, "gedo": 1, "genichiro-tenryu": 1, "george-hines": 1,
  "giant-baba": 1, "giant-kimala": 1, "gigantes": 1, "gordon-cry": 1,
  "great-muta": 1, "gurjan-tamwell": 1, "haruka-eigen": 1, "harumichi-fubuki": 1,
  "hashif-khan": 1, "hayate": 1, "hideki-hosaka": 1, "hiro-saito": 1,
  "hirooki-goto": 1, "hiroshi-hase": 1, "hiroshi-nagao": 1, "hiroshi-tanahashi": 1,
  "hirotaka-yokoi": 1, "hiroyoshi-tenzan": 1, "issei-shintani": 1, "jado": 1,
  "jamal": 1, "johnny-ace": 1, "johnny-smith": 1, "joko-wada": 1,
  "josh-barnett": 1, "jun-akiyama": 1, "jun-izumida": 1, "jun-kasai": 1,
  "jushin-thunder-liger": 1, "kaiser": 1, "kantaro-hoshino": 1, "katsuhiko-nakajima": 1,
  "katsushi-takemura": 1, "katsuyori-shibata": 1, "kaz-hayashi": 1, "kazuhiko-ogasa": 1,
  "kazunari-murakami": 1, "kazunari-sasakiba": 1, "kazuo-yamazaki": 1, "kazushi-miyamoto": 1,
  "keiji-mutoh": 1, "kendo-kashin": 1, "kengo-kimura": 1, "kensuke-sasaki": 1,
  "kenta": 1, "kenta-kobashi": 1, "kentaro-shiga": 1, "king-adamo": 1,
  "king-joe": 1, "king-kong-freddie": 1, "kiyoshi-tamura": 1, "kohei-sato": 1,
  "koji-kanemoto": 1, "kokushi-muso": 1, "kotaro-suzuki": 1, "kotetsu-yamamoto": 1,
  "kuniaki-kobayashi": 1, "kuroge-wagyuta": 1, "low-ki": 1, "makai-1": 1,
  "makai-2": 1, "makoto-hashi": 1, "manabu-nakanishi": 1, "masa-saito": 1,
  "masahiro-chono": 1, "masahito-kakihara": 1, "masakatsu-funaki": 1, "masanobu-fuchi": 1,
  "masao-inoue": 1, "masashi-aoyagi": 1, "masato-tanaka": 1, "masayuki-kono": 1,
  "masayuki-naruse": 1, "michi-takamoku": 1, "michiyoshi-ohara": 1, "mighty-inoue": 1,
  "mike-barton": 1, "mike-cairns": 1, "mini-dragoon": 1, "minoru-suzuki": 1,
  "minoru-tanaka": 1, "mitsu-hirai-jr": 1, "mitsuharu-misawa": 1, "mitsuo-momota": 1,
  "mitsuya-nagai": 1, "mixer-kajiro": 1, "mohammed-yone": 1, "muran-nanba": 1,
  "nakamichi-oyama": 1, "naofumi-yamamoto": 1, "naohiro-hoshikawa": 1, "naomichi-marufuji": 1,
  "narumi-saito": 1, "ninja-tasuke": 1, "nixon-bracey": 1, "nobuhiro-takama": 1,
  "nobutaka-araya": 1, "norio-honaga": 1, "osamu-kido": 1, "osamu-nishimura": 1,
  "power-warrior": 1, "professor-kill": 1, "python-tokio": 1, "richard-slinger": 1,
  "riki-choshu": 1, "rugger-mennai": 1, "rusher-kimura": 1, "ryoji-sai": 1,
  "ryuji-hijikata": 1, "ryushi-yanagi": 1, "ryusuke-taguchi": 1, "satoru-asako": 1,
  "satoshi-kojima": 1, "scorpio": 1, "scott-norton": 1, "seiji-sakaguchi": 1,
  "seira-schmidt": 1, "shigeo-okumura": 1, "shinjiro-otani": 1, "shinsuke-nakamura": 1,
  "shinya-hashimoto": 1, "shinya-makabe": 1, "shiro-koshinaka": 1, "shogun": 1,
  "space-elwin": 1, "stan-hansen": 1, "steve-corino": 1, "super-strong-machine": 1,
  "tadao-yasuda": 1, "taichi-ishikari": 1, "taiyo-kea": 1, "takao-omori": 1,
  "takashi-iizuka": 1, "takashi-sugiura": 1, "takashi-uwano": 1, "takeshi-morishima": 1,
  "takeshi-rikio": 1, "takuma-sano": 1, "tamon-honda": 1, "tatsuhito-takaiwa": 1,
  "tatsumi-fujinami": 1, "tatsutoshi-goto": 1, "teddy-barry": 1, "teddy-fang": 1,
  "terushige-kawabata": 1, "the-gladiator": 1, "the-jackal": 1, "the-predator": 1,
  "tom-howard": 1, "tomoaki-honma": 1, "tomohiro-ishii": 1, "tomoki-spike": 1,
  "toru-yano": 1, "toshiaki-kawada": 1, "trainee": 1, "tsunehiko-takanaka": 1,
  "tsuyoshi-kikuchi": 1, "tsuyoshi-niota": 1, "vader": 1, "vansack-acid": 1,
  "wataru-inoue": 1, "wataru-sakata": 1, "wolf-man": 1, "yamakasa-z-shinsuke": 1,
  "yoshihiro-takayama": 1, "yoshihito-sasaki": 1, "yoshiki-takahashi": 1, "yoshinari-ogawa": 1,
  "yoshinobu-kanemaru": 1, "yoshiyuki-tsujihara": 1, "yuji-nagata": 1, "yushi-ishizuka": 1,
  "yutaka-yoshie": 1,
};
var FIN_SLOTS = [
  { id: "inring1", label: "IN RING FINISHER 1", btn: "Y" },
  { id: "inring2", label: "IN RING FINISHER 2", btn: "Y" },
  { id: "ringside1", label: "RING SIDE FINISHER 1", btn: "Y" },
  { id: "ringside2", label: "RING SIDE FINISHER 2", btn: "LS + Y" },
  { id: "vs2", label: "1 vs 2 FINISHER", btn: "RT + A" },
  { id: "catching", label: "CATCHING FINISHER", btn: "RT + A" },
  { id: "ledge", label: "LEDGE FINISHER", btn: "RT + A" },
  { id: "hiac", label: "HELL IN A CELL FINISHER", btn: "RT + A" },
  { id: "table", label: "ANNOUNCE TABLE FINISHER", btn: "RT + A" },
];

var state = {
  view: "roster",      // roster | moves | slots | finishers | signatures
  wrestler: null,      // wrestler id once picked
  cat: null,           // 2K category id
  sub: null,           // subcategory id (standing only)
  rosterSel: null,     // selected row in the roster list
  rosterSearch: "",
  rosterLetter: "",
  holdsSel: null,
  openSlot: null,      // one-shot deep link: open the browser for this slot
};
var browser = null; // {kind:'slot'|'fin'|'sig', slot, cat, sigIdx, finId, sel, search, letter, shown, favOnly}
/* v7: the wrestler stands in the ring BY DEFAULT (Mars: the preview
   must show the wrestler in the ring, not an empty ring behind a
   button). Bannon is the one model in hand, so he is the default
   preview model until per-wrestler models land. */
var ringMode = "bannon"; // 'bannon' | 'empty' — Bannon in the ring by default

/* ------------------------------------------------ helpers */
function esc(s) {
  return String(s).replace(/[&<>"']/g, function (c) {
    return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c];
  });
}
function $(id) { return document.getElementById(id); }
function badge(game) {
  var cls = { "VPW2": "vpw2", "KoC2": "koc2", "KoC Red": "kocred", "WK2": "wk2",
    "2K26": "k26", "No Mercy": "nm" }[game] || "";
  return '<span class="badge ' + cls + '">' + esc(game) + "</span>";
}
function clipDot(m) { return m && m.clip ? '<span class="clip-dot" title="Clip-linked">&#9679;</span>' : ""; }
function dispFin(name) { return String(name || "").replace(/ > (Pin|Cover)( \d+)?$/, ""); }
function saveEdits() { try { localStorage.setItem(LS_KEY, JSON.stringify(edits)); } catch (e) {} }
function saveFavs() { try { localStorage.setItem(FAV_KEY, JSON.stringify(favs)); } catch (e) {} }
function toast(msg) {
  var t = $("toast");
  t.textContent = msg;
  t.classList.remove("hidden");
  clearTimeout(toast._h);
  toast._h = setTimeout(function () { t.classList.add("hidden"); }, 3200);
}
function initials(name) {
  var p = String(name || "").split(/\s+/).filter(Boolean);
  return ((p[0] || "?")[0] + (p.length > 1 ? p[p.length - 1][0] : "")).toUpperCase();
}
/* Sort key for roster names: strip leading non-letters so "#2 Trainee"
   files under T with the other trainees instead of sorting first and
   becoming the default selection (it used to — its "KoC2 STO 3" finisher
   showed in the detail panel while the user was looking at someone else). */
function sortName(name) {
  return String(name || "").replace(/^[^A-Za-z]+/, "").toUpperCase();
}

function baseWrestler(id) {
  if (!ROSTER) return null;
  for (var i = 0; i < ROSTER.wrestlers.length; i++)
    if (ROSTER.wrestlers[i].id === id) return ROSTER.wrestlers[i];
  /* No silent fallback: a bad id used to return wrestlers[0] (#2 Trainee)
     and the header showed the wrong wrestler. Callers are all null-safe. */
  return null;
}
/* Roster meta + the user's edits overlaid — no per-wrestler file needed,
   so the roster list and detail panel never wait on a fetch. */
function metaWrestler(id) {
  var b = baseWrestler(id);
  if (!b) return null;
  var e = edits[id];
  return {
    id: b.id, name: b.name, promo: b.promo, style: b.style,
    height_cm: b.height_cm, weight_kg: b.weight_kg,
    fin: e && e.fin !== undefined ? e.fin : b.fin,
    sig: e && e.sig ? e.sig : (b.sig || []),
    spec: b.spec || [],
    slots_n: e ? Object.keys(e.slots).length : b.slots_n,
  };
}
/* Full merged wrestler (meta + per-wrestler file + edits). Returns null
   until the wrestler's file has loaded — render() gates on that. */
function getWrestler(id) {
  var b = baseWrestler(id);
  var f = WRESTLERS[id];
  if (!b || !f) return null;
  var e = edits[id];
  var fins = (e && e.fins) || { inring1: (e && e.fin !== undefined ? e.fin : b.fin) || null };
  if (!e) return {
    id: b.id, name: b.name, promo: b.promo, style: b.style,
    slots: Object.assign({}, f.slots), unslotted: (f.unslotted || []).slice(),
    fin: b.fin, sig: (b.sig || []).slice(), spec: b.spec || [], fins: fins,
  };
  return {
    id: b.id, name: b.name, promo: b.promo, style: b.style,
    slots: Object.assign({}, e.slots), unslotted: (e.unslotted || []).slice(),
    fin: e.fin, sig: (e.sig || []).slice(), spec: b.spec || [], fins: fins,
  };
}
function ensureEdits(id) {
  if (edits[id]) {
    if (!edits[id].fins) edits[id].fins = { inring1: edits[id].fin || null };
    return edits[id];
  }
  var b = baseWrestler(id);
  var f = WRESTLERS[id];
  edits[id] = {
    slots: Object.assign({}, f.slots),
    unslotted: (f.unslotted || []).slice(),
    fin: b.fin, sig: (b.sig || []).slice(),
    fins: { inring1: b.fin || null },
  };
  return edits[id];
}
function moveOf(id) { return MOVES ? MOVES[id] : null; }
/* Exact without a fetch: edits carry the full edited slot dict; otherwise
   the roster meta's slots_n (or the loaded file's count). */
function slotCount(id) {
  if (edits[id]) return Object.keys(edits[id].slots).length;
  if (WRESTLERS[id]) return Object.keys(WRESTLERS[id].slots).length;
  var b = baseWrestler(id);
  return b ? b.slots_n : 0;
}
/* Fetch one wrestler's slots file (cached). Fire-and-forget from the
   roster (prefetch on select); render() awaits it before editor views. */
function ensureWrestler(id) {
  if (!id || WRESTLERS[id] || WRESTLER_LOADING[id]) return;
  WRESTLER_LOADING[id] = true;
  fetch("data/wrestlers/" + id + ".json")
    .then(function (r) { if (!r.ok) throw new Error("HTTP " + r.status); return r.json(); })
    .then(function (d) {
      WRESTLERS[id] = d;
      delete WRESTLER_LOADING[id];
      if (state.wrestler === id) render();
    })
    .catch(function (err) {
      delete WRESTLER_LOADING[id];
      $("content").innerHTML = '<div class="err">That wrestler&rsquo;s moveset didn&rsquo;t load (' +
        esc(err.message) + "). Go back and try again.</div>";
    });
}

/* slots for a 2K category / subcategory, derived from the v1 categories */
function catSlots(c2k, subId) {
  var from = null;
  if (subId) {
    for (var i = 0; i < (c2k.subs || []).length; i++)
      if (c2k.subs[i].id === subId) from = c2k.subs[i].from;
  } else from = c2k.from;
  if (!from) return [];
  var out = [];
  from.forEach(function (cid) {
    var c = CAT_BY_ID[cid];
    if (c && c.slots) out = out.concat(c.slots);
  });
  out.sort(function (a, b) { return a - b; });
  return out;
}
function cat2kById(id) {
  for (var i = 0; i < CATS_2K.length; i++) if (CATS_2K[i].id === id) return CATS_2K[i];
  return null;
}
/* filled/total for a 2K category (standing = all subs) */
function catFill(w, c2k) {
  var slots = [];
  if (c2k.subs) c2k.subs.forEach(function (s) { slots = slots.concat(catSlots(c2k, s.id)); });
  else if (c2k.kind === "sig") return { filled: (w.sig || []).filter(Boolean).length, total: 4 };
  else if (c2k.kind === "fin") {
    var n = 0; FIN_SLOTS.forEach(function (f) { if (w.fins[f.id]) n++; });
    return { filled: n, total: FIN_SLOTS.length };
  }
  else if (c2k.kind === "holds") {
    return { filled: holdsMoves(w).length, total: holdsMoves(w).length };
  }
  else slots = catSlots(c2k);
  var filled = slots.filter(function (s) { return !!w.slots[String(s)]; }).length;
  return { filled: filled, total: slots.length };
}
/* HOLDS: the wrestler's submission moves (gr=sub) across their slots */
function holdsMoves(w) {
  if (!LIB_READY) return [];
  var out = [];
  Object.keys(w.slots).forEach(function (s) {
    var m = moveOf(w.slots[s]);
    if (m && m.gr === "sub") out.push({ slot: parseInt(s, 10), id: w.slots[s] });
  });
  out.sort(function (a, b) { return a.slot - b.slot; });
  return out;
}
/* 2K-style slot-type line for a move in a slot. VPW2 moves carry a real type
   (gr); KoC2/2K26 moves only carry their game, so the slot's own category
   supplies the type line instead — never invented. */
function slotType(m, slot) {
  var catId = SLOT_TO_CAT[slot];
  var catLabel = { strike_stand: "Standing Strike", strike_run: "Running Attack",
    grapple_front: "Front Grapple", grapple_back: "Back Grapple",
    corner: "Corner Attack", ground: "Ground Attack", apron: "Apron Attack",
    dive: "Diving Attack", springboard: "Springboard Attack",
    whip: "Irish Whip", tag: "Tag Team", taunt: "Taunt",
    rope: "Rope Attack", carry: "Carry Grapple", system: "System Move" }[catId] || "Move";
  if (!m) return catLabel;
  var gr = { light: "Light Attack", strong: "Heavy Attack", heavy: "Heavy Attack",
    strike: "Light Attack", grapple: "Heavy Grapple", sub: "Submission",
    dive: "Diving Attack", whip: "Irish Whip", spring: "Springboard Attack",
    tag: "Tag Team", fin: "Finisher", taunt: "Taunt", stance: "Taunt",
    reversal: "Reversal", splash: "Diving Attack", feint: "Feint" }[m.gr];
  return gr || catLabel;
}
/* Body-diagram target zone, ONLY from explicit signals in the move's source
   category label (e.g. "Downed Legs Submission"). No signal = no highlight. */
function bodyZone(m) {
  if (!m || !m.c) return null;
  var c = " " + m.c.toLowerCase() + " ";
  if (/\blegs?\b/.test(c) || /\bknee\b/.test(c) || /\bfoot\b/.test(c) || /\btoe\b/.test(c)) return "legs";
  if (/\bhead\b/.test(c) || /\bneck\b/.test(c) || /\bface\b/.test(c)) return "head";
  if (/\barms?\b/.test(c) || /\bshoulder\b/.test(c) || /\bwrist\b/.test(c) || /\bhand\b/.test(c)) return "arms";
  if (/\bback\b/.test(c) || /\bspine\b/.test(c)) return "back";
  if (/\bchest\b/.test(c) || /\bstomach\b/.test(c) || /\bbody\b/.test(c) || /\btorso\b/.test(c)) return "torso";
  return null;
}
function bodySVG(zone, color) {
  color = color || "#e10600";
  var z = { head: "", torso: "", arms: "", back: "", legs: "" };
  if (zone && z.hasOwnProperty(zone)) z[zone] = ' fill="' + color + '"';
  return '<ellipse cx="30" cy="10" rx="9" ry="10" fill="#1c1c22" stroke="#55555e"' + z.head + '/>' +
    '<rect x="21" y="22" width="18" height="34" rx="6" fill="#1c1c22" stroke="#55555e"' + z.torso + z.back + '/>' +
    '<rect x="10" y="24" width="8" height="30" rx="4" fill="#1c1c22" stroke="#55555e"' + z.arms + '/>' +
    '<rect x="42" y="24" width="8" height="30" rx="4" fill="#1c1c22" stroke="#55555e"' + z.arms + '/>' +
    '<rect x="22" y="58" width="7" height="34" rx="3" fill="#1c1c22" stroke="#55555e"' + z.legs + '/>' +
    '<rect x="31" y="58" width="7" height="34" rx="3" fill="#1c1c22" stroke="#55555e"' + z.legs + '/>';
}

/* ------------------------------------------------ hash routing */
function parseHash() {
  var p = new URLSearchParams(location.hash.replace(/^#/, ""));
  if (p.get("w")) { state.wrestler = p.get("w"); state.rosterSel = p.get("w"); }
  var v = p.get("v");
  if (v === "moveset") v = "moves";
  if (v && ["roster", "moves", "slots", "finishers", "signatures"].indexOf(v) >= 0) state.view = v;
  if (p.get("cat")) state.cat = p.get("cat");
  if (p.get("sub")) state.sub = p.get("sub");
  if (p.get("open")) state.openSlot = parseInt(p.get("open"), 10);
  if (state.view !== "roster" && !state.wrestler) state.view = "roster";
}
function updateHash() {
  var p = new URLSearchParams();
  if (state.wrestler) p.set("w", state.wrestler);
  p.set("v", state.view);
  if (state.cat) p.set("cat", state.cat);
  if (state.sub) p.set("sub", state.sub);
  try { history.replaceState(null, "", "#" + p.toString()); } catch (e) {}
}

/* ------------------------------------------------ header + footer */
function renderHeader() {
  var sub = "";
  if (state.view === "moves") sub = "MOVES";
  else if (state.view === "slots") {
    var c = cat2kById(state.cat);
    sub = "MOVES / " + (c ? c.label : "");
    if (state.sub) {
      for (var i = 0; i < (c.subs || []).length; i++)
        if (c.subs[i].id === state.sub) sub += " / " + c.subs[i].label;
    }
  }
  else if (state.view === "finishers") sub = "SPECIAL MOVES / FINISHERS";
  else if (state.view === "signatures") sub = "SPECIAL MOVES / SIGNATURES";
  else if (state.view === "roster") sub = "SELECT SUPERSTAR";
  $("crumb-sub").textContent = sub;
  var np = $("nameplate");
  if (state.wrestler && state.view !== "roster") {
    var w = baseWrestler(state.wrestler);
    $("np-name").textContent = w ? w.name.toUpperCase() : "";
    if (w && HEADSHOTS[w.id]) {
      $("np-init").innerHTML = '<img src="headshots/' + w.id + '.jpg" alt="" style="width:100%;height:100%;object-fit:cover;display:block" onerror="this.parentElement.textContent=\'' + initials(w.name) + '\'">';
    } else {
      $("np-init").textContent = w ? initials(w.name) : "";
    }
    np.classList.remove("hidden");
  } else np.classList.add("hidden");
}
function glyph(cls, ch) { return '<span class="glyph ' + cls + '">' + ch + "</span>"; }
/* 2K's footer, per screen (REFERENCE.md §4/§5/§7): the full prompt set,
   not just the two working buttons. Prompts for actions that exist are
   buttons; the rest (PRACTICE PLAY, PREVIEW, SWAP MOVE, CAMERA MOVE)
   render as legend text — 2K's footer is a control legend, and showing
   the prompts without faking the actions is the honest match. */
function legend(cls, ch, label) { return '<span class="fprompt legend">' + glyph(cls, ch) + label + "</span>"; }
function renderFooter() {
  var f = $("ftr");
  var h = "";
  if (state.view === "roster") {
    h += '<button class="fprompt" data-action="foot-select">' + glyph("a", "A") + "SELECT</button>";
    h += '<button class="fprompt" data-action="foot-random">' + glyph("y", "Y") + "RANDOM</button>";
  } else if (state.view === "moves") {
    h += '<button class="fprompt" data-action="foot-select">' + glyph("a", "A") + "SELECT</button>";
    h += '<button class="fprompt" data-action="foot-back">' + glyph("b", "B") + "BACK</button>";
    h += '<button class="fprompt" data-action="foot-reset">' + glyph("x", "X") + "RESET TO DEFAULT</button>";
    h += legend("ls", "LS", "PRACTICE PLAY");
  } else if (state.view === "slots") {
    h += legend("a", "A", "SELECT");
    h += '<button class="fprompt" data-action="foot-back">' + glyph("b", "B") + "BACK</button>";
    h += '<button class="fprompt" data-action="foot-reset">' + glyph("x", "X") + "RESET TO DEFAULT</button>";
    h += legend("ls", "LS", "PRACTICE PLAY");
  } else {
    /* finishers / signatures */
    h += legend("a", "A", "SELECT");
    h += '<button class="fprompt" data-action="foot-back">' + glyph("b", "B") + "BACK</button>";
    h += legend("x", "X", "PREVIEW");
    h += legend("y", "Y", "SWAP MOVE");
    h += legend("ls", "LS", "PRACTICE PLAY");
    h += legend("rs", "RS", "CAMERA MOVE");
    h += '<button class="fprompt" data-action="cam-reset">' + glyph("rs", "RS") + "CAMERA RESET</button>";
  }
  f.innerHTML = h;
}

function render() {
  renderHeader();
  renderFooter();
  /* 2K opens the editor on STANDING with its subcategory panel visible.
     The default lives here (not just in go()) because the initial load
     renders straight from the hash without going through go(). */
  if (state.view === "moves" && !state.cat) { state.cat = "standing"; state.sub = state.sub || "front"; }
  var c = $("content");
  var h = "";
  if (state.view !== "roster") {
    // editor views need the wrestler's slots file — fetch, then re-render
    if (!WRESTLERS[state.wrestler]) {
      c.innerHTML = '<div class="loading">LOADING MOVESET&hellip;</div>';
      updateHash();
      updateArena();
      ensureWrestler(state.wrestler);
      return;
    }
  }
  if (state.view === "roster") h += renderRoster();
  else if (state.view === "moves") h += renderMoves();
  else if (state.view === "slots") h += renderSlots();
  else if (state.view === "finishers") h += renderFinishers();
  else if (state.view === "signatures") h += renderSignatures();
  c.innerHTML = h;
  updateHash();
  updateArena();
  // one-shot deep link: open the browser for a slot once its data is here
  if (LIB_READY && state.view === "slots" && state.openSlot) {
    var s = state.openSlot;
    state.openSlot = null;
    openBrowser({ kind: "slot", slot: s, cat: SLOT_TO_CAT[s] });
  }
}
function go(view, opts) {
  opts = opts || {};
  state.view = view;
  if ("cat" in opts) state.cat = opts.cat;
  if ("sub" in opts) state.sub = opts.sub;
  if (view === "roster") { state.cat = null; state.sub = null; }
  /* 2K opens the editor on STANDING with its subcategory panel visible —
     never on a blank list. Every entry into the moves view lands there. */
  if (view === "moves" && !state.cat) { state.cat = "standing"; state.sub = state.sub || "front"; }
  render();
  window.scrollTo(0, 0);
}
/* Open a 2K category the way 2K does — shared by the row tap and the
   footer's SELECT prompt, so both do the same thing. Categories with
   subcategories (STANDING) select + show the sub-panel; the rest drill
   straight into their slot list. No collapse: 2K has no collapse. */
function openCategory(catId) {
  var c = cat2kById(catId);
  if (!c) return;
  if (c.kind === "fin") go("finishers", { cat: "finisher", sub: null });
  else if (c.kind === "sig") go("signatures", { cat: "signatures", sub: null });
  else if (c.kind === "holds") go("slots", { cat: "holds", sub: null });
  else if (c.subs) {
    state.cat = c.id;
    state.sub = state.sub || "front";
    render();
  } else {
    go("slots", { cat: c.id, sub: null });
  }
}

/* ------------------------------------------------ roster view (wrestler FIRST) */
function rosterList() {
  var list = ROSTER.wrestlers.slice().sort(function (a, b) {
    var x = sortName(a.name), y = sortName(b.name);
    return x < y ? -1 : x > y ? 1 : 0;
  });
  var q = state.rosterSearch.trim().toLowerCase();
  if (q) list = list.filter(function (w) {
    return w.name.toLowerCase().indexOf(q) >= 0 ||
      (w.promo || "").toLowerCase().indexOf(q) >= 0;
  });
  if (state.rosterLetter) list = list.filter(function (w) {
    return sortName(w.name).indexOf(state.rosterLetter) === 0;
  });
  return list;
}
/* Roster backdrop: the selected wrestler's full-body render, full-bleed
   on the right (2K's roster screen is mostly image — the list is the
   small thing). No render = a big typographic panel with their initials
   and name (fallback only — all 209 have renders now). */
function renderRosterBg() {
  var bg = $("roster-bg");
  if (!bg || state.view !== "roster") return;
  var sel = state.rosterSel ? baseWrestler(state.rosterSel) : null;
  if (!sel) { bg.innerHTML = ""; return; }
  if (PORTRAITS[sel.id]) {
    bg.innerHTML = '<img class="rb-render" src="portraits/' + sel.id + '.jpg" alt="" onerror="this.style.display=\'none\'">';
  } else {
    bg.innerHTML = '<div class="rb-mono"><div class="rb-init">' + esc(initials(sel.name)) +
      '</div><div class="rb-name">' + esc(sel.name) + "</div></div>";
  }
}
function renderRoster() {
  var list = rosterList();
  if (!state.rosterSel && list.length) state.rosterSel = list[0].id;
  var sel = state.rosterSel ? metaWrestler(state.rosterSel) : null;
  renderRosterBg();
  /* Floating list panel, left — small, like 2K's (x 2–31% on 16:9).
     Search + alphabet strip ride inside the panel, compact. */
  var h = '<div class="fp fp-roster"><div class="sec-title">Select Superstar</div>' +
    '<div class="sec-sub">' + ROSTER.wrestlers.length + ' WRESTLERS &middot; ' +
    ROSTER.meta.counts.slots_filled.toLocaleString() + " FILLED</div>" +
    '<input id="roster-search" class="search" type="search" placeholder="Search wrestlers&hellip;" value="' +
    esc(state.rosterSearch) + '" autocomplete="off">';
  var letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".split("");
  h += '<div class="alpha">';
  h += '<button data-action="roster-letter" data-letter=""' + (state.rosterLetter === "" ? ' class="sel"' : "") + ">ALL</button>";
  letters.forEach(function (L) {
    var has = ROSTER.wrestlers.some(function (w) { return sortName(w.name).indexOf(L) === 0; });
    h += '<button data-action="roster-letter" data-letter="' + L + '"' +
      (state.rosterLetter === L ? ' class="sel"' : "") + (has ? "" : " disabled") + ">" + L + "</button>";
  });
  h += "</div>";
  h += '<div class="k2-list">';
  list.forEach(function (b) {
    var n = slotCount(b.id);
    var fin = (edits[b.id] && edits[b.id].fin !== undefined ? edits[b.id].fin : b.fin) || null;
    h += '<button class="k2-row' + (b.id === state.rosterSel ? " sel" : "") +
      '" data-action="roster-pick" data-id="' + b.id + '">' +
      '<span class="row-main"><span class="row-name">' + esc(b.name) + "</span>" +
      '<span class="row-sub">' + esc(b.promo || b.style || "") + "</span></span>" +
      '<span class="row-meta"><b>' + n + '</b>/358<br><span class="dim">SLOTS</span></span></button>';
  });
  if (!list.length) h += '<div class="note">No wrestler matches that search.</div>';
  h += "</div></div>";
  /* Detail strip, bottom — 2K's detail panel, condensed: name, rating,
     key stats, EDIT button. The full-body render lives in the backdrop. */
  if (sel) {
    var n = sel.slots_n;
    h += '<div class="fp fp-detail"><div class="detail">' +
      '<div class="detail-rating">' + n + '<small>/ 358 SLOTS</small></div>' +
      '<div class="detail-name">' + esc(sel.name) + "</div>" +
      '<div class="detail-rows">' +
      '<div class="drow"><span class="dl">PROMOTION</span><span class="dv">' + esc(sel.promo || "—") + "</span></div>" +
      '<div class="drow"><span class="dl">STYLE</span><span class="dv">' + esc(sel.style || "—") + "</span></div>" +
      '<div class="drow"><span class="dl">FINISHER</span><span class="dv">' + esc(sel.fin ? dispFin(sel.fin) : "NO FINISHER FLAGGED YET") + "</span></div>" +
      '<div class="drow"><span class="dl">MODEL</span><span class="dv">COMING — NO 3D MODEL PULLED YET</span></div>' +
      "</div>" +
      '<button class="cta" data-action="roster-enter">EDIT MOVE-SET</button></div></div>';
  }
  return h;
}

/* ------------------------------------------------ MOVES view (editor home) */
function renderMoves() {
  var w = getWrestler(state.wrestler);
  /* Main category panel, floating left. 2K: x 5–31%, y 13–83%. v8: the
     sub-line carries only the slot count — the wrestler's name is
     already in the nameplate, and the full line wraps at 34% width. */
  var h = '<div class="fp fp-moves"><div class="sec-title">Moves</div>' +
    '<div class="sec-sub">' +
    Object.keys(w.slots).length + "/358 SLOTS FILLED</div>";
  h += '<div class="k2-list">';
  CATS_2K.forEach(function (c) {
    var f = catFill(w, c);
    var meta = "";
    if (c.kind === "holds") meta = f.filled + " HOLDS";
    else if (f.total) meta = "<b>" + f.filled + "</b>/" + f.total;
    else meta = '<span class="dim">EMPTY</span>';
    h += '<button class="k2-row' + (state.cat === c.id ? " sel" : "") +
      '" data-action="cat" data-cat="' + c.id + '">' +
      '<span class="row-main"><span class="row-name">' + esc(c.label) + "</span></span>" +
      '<span class="row-meta">' + meta + "</span></button>";
  });
  h += "</div>";
  h += '<button class="save-bar" data-action="save"><span class="hamb">&#9776;</span>SAVE</button></div>';
  /* STANDING sub-panel: 2K's second panel, floating right of the main
     one (2K: x 32–57%, y 18–43%) — a separate window, not rows nested
     under the category. */
  if (state.cat === "standing") {
    var c = cat2kById("standing");
    h += '<div class="fp fp-sub"><div class="sec-title">Standing</div><div class="k2-list">';
    c.subs.forEach(function (s) {
      var slots = catSlots(c, s.id);
      var filled = slots.filter(function (x) { return !!w.slots[String(x)]; }).length;
      h += '<button class="k2-row sub' + (state.sub === s.id ? " sel" : "") +
        '" data-action="sub" data-sub="' + s.id + '">' +
        '<span class="row-main"><span class="row-name">' + esc(s.label) + "</span></span>" +
        '<span class="row-meta">' + (slots.length ? "<b>" + filled + "</b>/" + slots.length : "") + "</span></button>";
    });
    h += "</div></div>";
  }
  return h;
}

/* ------------------------------------------------ slots view */
function renderSlots() {
  var w = getWrestler(state.wrestler);
  var c = cat2kById(state.cat);
  var slots = [];
  var title = c ? c.label : "";
  var isHolds = c && c.kind === "holds";
  if (isHolds) {
    slots = holdsMoves(w).map(function (x) { return x.slot; });
    title = "HOLDS";
  } else {
    slots = catSlots(c, state.sub);
    if (state.sub) {
      for (var i = 0; i < (c.subs || []).length; i++)
        if (c.subs[i].id === state.sub) title = c.label + " / " + c.subs[i].label;
    }
  }
  var h = "";
  /* Subcategory column, floating left (2K's left column, x 5–27%) —
     only for categories that have subcategories. */
  if (!isHolds && c && c.subs) {
    h += '<div class="fp fp-slots-sub"><div class="sec-title" style="font-size:12px">' + esc(c.label) + '</div><div class="k2-list">';
    c.subs.forEach(function (s) {
      /* Names only — no counts: at 24% width the counts truncate
         every label (FRO… / CAR… / LEVERAGE…). The counts live on the
         MOVES sub-panel and the slots panel header anyway. */
      h += '<button class="k2-row sub' + (state.sub === s.id ? " sel" : "") +
        '" data-action="sub" data-sub="' + s.id + '">' +
        '<span class="row-main"><span class="row-name">' + esc(s.label) + "</span></span></button>";
    });
    h += "</div></div>";
  }
  /* Slot cards, second floating column (2K: x 32–58%). The ring stays
     visible to the right of it. */
  var wide = !(c && c.subs) || isHolds;
  h += '<div class="fp ' + (wide ? "fp-slots-wide" : "fp-slots") + '">' +
    '<div class="sec-title" style="font-size:12.5px">' + esc(title) + "</div>";
  if (!LIB_READY) {
    h += '<div class="loading">LOADING MOVES&hellip;</div></div>';
    return h;
  }
  if (!slots.length) {
    h += '<div class="note">No moves in this category yet — nothing has been pulled ' +
      "for it. It fills in as more moves land.</div></div>";
    return h;
  }
  h += '<div class="slot-list">';
  slots.forEach(function (s) {
    var mid = w.slots[String(s)];
    var m = mid ? moveOf(mid) : null;
    if (m) {
      h += '<button class="slot-card" data-action="slot" data-slot="' + s + '">' +
        '<div class="sc-num">SLOT ' + s + "</div>" +
        '<div class="sc-name">' + esc(m.n) + "</div>" +
        '<div class="sc-type">' + esc(slotType(m, s)) + "</div>" +
        '<div class="sc-badges">' + clipDot(m) + badge(m.g) + "</div></button>";
    } else {
      h += '<button class="slot-card" data-action="slot" data-slot="' + s + '">' +
        '<div class="sc-num">SLOT ' + s + "</div>" +
        '<div class="sc-name empty">EMPTY — TAP TO FILL</div>' +
        '<div class="sc-type">' + esc(slotType(null, s)) + "</div></button>";
    }
  });
  h += "</div>";
  // the wrestler's own unassigned moves for this category (Bannon extra, kept
  // subordinate: 2K has no such list, but it is how slots get filled here)
  var catIds = isHolds ? null : (state.sub ? null : c.from);
  var avail = [];
  if (!isHolds) {
    (w.unslotted || []).forEach(function (id) {
      var m = moveOf(id);
      if (!m) return;
      if (state.sub) {
        // standing sub: match by the slot's category
        var sc = catSlots(c, state.sub);
        if (sc.length && SLOT_TO_CAT[sc[0]] === m.cat) avail.push(id);
        else if (!sc.length) return;
      } else if (catIds && catIds.indexOf(m.cat) >= 0) avail.push(id);
    });
    // for standing/front the pool spans 3 v1 categories; match any of them
    if (state.sub === "front") {
      avail = (w.unslotted || []).filter(function (id) {
        var m = moveOf(id);
        return m && ["strike_stand", "strike_run", "grapple_front"].indexOf(m.cat) >= 0;
      });
    }
    if (state.sub === "rear") {
      avail = (w.unslotted || []).filter(function (id) {
        var m = moveOf(id);
        return m && m.cat === "grapple_back";
      });
    }
  }
  if (avail.length) {
    h += '<div class="sec-title" style="font-size:12px;padding-top:6px">' + esc(w.name.split(" ")[0].toUpperCase()) + "&rsquo;S UNASSIGNED</div>";
    h += '<div class="slot-list">';
    avail.forEach(function (id) {
      var m = moveOf(id);
      h += '<button class="slot-card" data-action="unslotted" data-id="' + id + '">' +
        '<div class="sc-num">+ ASSIGN</div>' +
        '<div class="sc-name">' + esc(m.n) + "</div>" +
        '<div class="sc-type">' + esc(m.c || "") + "</div>" +
        '<div class="sc-badges">' + clipDot(m) + badge(m.g) + "</div></button>";
    });
    h += "</div>";
  }
  h += "</div>";
  return h;
}

/* ------------------------------------------------ finishers + signatures */
function finName(w, fid) {
  if (fid === "inring1") return w.fins.inring1 || w.fin || null;
  return w.fins[fid] || null;
}
function renderFinishers() {
  var w = getWrestler(state.wrestler);
  var h = '<div class="fp fp-fin"><div class="sec-title" style="font-size:12.5px">Finishers</div>';
  h += '<div class="slot-list">';
  FIN_SLOTS.forEach(function (f) {
    var name = finName(w, f.id);
    h += '<button class="slot-card fin-card' + (name ? " sel" : "") +
      '" data-action="fin-slot" data-fin="' + f.id + '">' +
      '<div class="sc-name' + (name ? "" : " empty") + '">' +
      esc(name ? dispFin(name) : "EMPTY — TAP TO FILL") + "</div>" +
      '<div class="sc-role">' + esc(f.label) + "</div>" +
      '<div class="sc-btn">' + esc(f.btn) + "</div></button>";
  });
  h += "</div></div>";
  return h;
}
function renderSignatures() {
  var w = getWrestler(state.wrestler);
  var h = '<div class="fp fp-fin"><div class="sec-title" style="font-size:12.5px">Signatures</div>';
  h += '<div class="slot-list">';
  for (var i = 0; i < 4; i++) {
    var s = (w.sig || [])[i];
    h += '<button class="slot-card fin-card' + (s ? " sel" : "") +
      '" data-action="sig-slot" data-idx="' + i + '">' +
      '<div class="sc-name' + (s ? "" : " empty") + '">' +
      esc(s ? dispFin(s) : "EMPTY — TAP TO FILL") + "</div>" +
      '<div class="sc-role">SIGNATURE ' + (i + 1) + "</div></button>";
  }
  h += "</div></div>";
  return h;
}

/* ------------------------------------------------ move browser (2K swap screen) */
function browserPool() {
  var ids;
  if (browser.kind === "slot") {
    var catId = SLOT_TO_CAT[browser.slot];
    ids = Object.keys(MOVES).filter(function (id) { return MOVES[id].cat === catId; });
  } else {
    ids = Object.keys(MOVES);
  }
  ids.sort(function (a, b) { return MOVES[a].n.localeCompare(MOVES[b].n); });
  return ids;
}
function browserFiltered() {
  var ids = browserPool();
  var q = (browser.search || "").trim().toLowerCase();
  if (q) ids = ids.filter(function (id) { return MOVES[id].n.toLowerCase().indexOf(q) >= 0; });
  if (browser.letter) ids = ids.filter(function (id) { return MOVES[id].n.toUpperCase().indexOf(browser.letter) === 0; });
  if (browser.favOnly) ids = ids.filter(function (id) { return favs[id]; });
  return ids;
}
function openBrowser(b) {
  browser = Object.assign({ search: "", letter: "", shown: 60, favOnly: false, sel: null }, b);
  // pre-select the move currently in the slot (2K opens on the current move)
  if (browser.kind === "slot") {
    var w = getWrestler(state.wrestler);
    browser.sel = w.slots[String(browser.slot)] || null;
  } else if (browser.kind === "fin") {
    var w2 = getWrestler(state.wrestler);
    var nm = finName(w2, browser.finId);
    browser.sel = nm ? (NAME_TO_MOVE[nm.toLowerCase()] || null) : null;
  } else if (browser.kind === "sig") {
    var w3 = getWrestler(state.wrestler);
    var sn = (w3.sig || [])[browser.sigIdx];
    browser.sel = sn ? (NAME_TO_MOVE[sn.toLowerCase()] || null) : null;
  }
  $("browser").classList.remove("hidden");
  /* The browser is a transparent overlay in v7 (the preview shows
     through around the panels) — hide the footer or its prompts bleed
     through under the CONFIRM bar. */
  $("ftr").classList.add("hidden");
  $("br-search").value = "";
  renderBrowser();
}
function closeBrowser() {
  browser = null;
  $("browser").classList.add("hidden");
  $("ftr").classList.remove("hidden");
  render();
}
function moveAttrLines(m, slot) {
  var lines = [];
  var catId = m ? m.cat : null;
  var pos = { strike_stand: "STANDING", strike_run: "RUNNING", grapple_front: "STANDING FRONT",
    grapple_back: "STANDING REAR", corner: "CORNER", ground: "GROUND", apron: "APRON",
    dive: "DIVING", springboard: "SPRINGBOARD", whip: "IRISH WHIP", tag: "TAG TEAM",
    taunt: "TAUNT", finisher: "FINISHER", system: "SYSTEM" }[catId];
  if (pos) lines.push(pos);
  if (m && m.c) lines.push(m.c.toUpperCase());
  return lines.join("<br>");
}
function renderCompare() {
  var w = getWrestler(state.wrestler);
  var curId = null, curName = "— EMPTY SLOT —";
  if (browser.kind === "slot") {
    curId = w.slots[String(browser.slot)] || null;
    if (curId && moveOf(curId)) curName = moveOf(curId).n;
  } else if (browser.kind === "fin") {
    var fn = finName(w, browser.finId);
    curName = fn ? dispFin(fn) : "— EMPTY SLOT —";
    curId = fn ? (NAME_TO_MOVE[fn.toLowerCase()] || null) : null;
  } else {
    var sn = (w.sig || [])[browser.sigIdx];
    curName = sn ? dispFin(sn) : "— EMPTY SLOT —";
    curId = sn ? (NAME_TO_MOVE[sn.toLowerCase()] || null) : null;
  }
  var add = browser.sel ? moveOf(browser.sel) : null;
  $("br-add-name").textContent = add ? add.n : "Pick a move";
  $("br-add-attr").innerHTML = add ? moveAttrLines(add, browser.slot) : "";
  $("br-add-body").innerHTML = bodySVG(add ? bodyZone(add) : null, "#e10600");
  $("br-rep-name").textContent = curName;
  var curM = curId ? moveOf(curId) : null;
  $("br-rep-attr").innerHTML = curM ? moveAttrLines(curM, browser.slot) : "";
  $("br-rep-body").innerHTML = bodySVG(curM ? bodyZone(curM) : null, "#e8b923");
  $("br-confirm").disabled = !browser.sel || browser.sel === curId;
  $("br-clear").classList.toggle("hidden", browser.kind !== "slot" || !curId);
}
function renderBrowser() {
  if (!browser) return;
  var w = getWrestler(state.wrestler);
  var yours = [];
  if (browser.kind === "slot") {
    yours = (w.unslotted || []).filter(function (id) {
      var m = moveOf(id);
      return m && m.cat === SLOT_TO_CAT[browser.slot];
    });
    yours.sort(function (a, b) { return moveOf(a).n.localeCompare(moveOf(b).n); });
  }
  var ids = browserFiltered();
  var total = browserPool().length;
  $("br-count").textContent = ids.length === total ? total.toLocaleString()
    : ids.length.toLocaleString() + " / " + total.toLocaleString();
  $("br-fav-filter").classList.toggle("on", !!browser.favOnly);
  // alphabet strip
  var letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".split("");
  var ah = '<button data-action="br-letter" data-letter=""' + (browser.letter === "" ? ' class="sel"' : "") + ">#</button>";
  letters.forEach(function (L) {
    ah += '<button data-action="br-letter" data-letter="' + L + '"' +
      (browser.letter === L ? ' class="sel"' : "") + ">" + L + "</button>";
  });
  $("br-alpha").innerHTML = ah;
  var h = "";
  var q = (browser.search || "").trim();
  if (yours.length && !q && !browser.letter && !browser.favOnly) {
    h += '<div class="br-sec">' + esc(w.name.split(" ")[0].toUpperCase()) + "&rsquo;S MOVES</div>";
    yours.forEach(function (id) { h += browserRow(id); });
  }
  h += '<div class="br-sec">FULL LIBRARY</div>';
  var shown = ids.slice(0, browser.shown);
  var yourSet = {};
  yours.forEach(function (id) { yourSet[id] = 1; });
  shown.forEach(function (id) {
    if (yourSet[id] && !q && !browser.letter && !browser.favOnly) return;
    h += browserRow(id);
  });
  if (ids.length > browser.shown) {
    h += '<button class="br-more" data-action="br-more">SHOW MORE — ' +
      (ids.length - browser.shown).toLocaleString() + " REMAINING</button>";
  }
  if (!ids.length && !yours.length) h += '<div class="note">No moves match.</div>';
  $("br-list").innerHTML = h;
  renderCompare();
}
function browserRow(id) {
  var m = MOVES[id];
  return '<div class="br-row' + (browser.sel === id ? " sel" : "") + '" data-action="br-pick" data-id="' + id + '">' +
    '<span class="br-name">' + esc(m.n) + "</span>" + clipDot(m) + badge(m.g) +
    '<button class="br-fav' + (favs[id] ? " on" : "") + '" data-action="br-fav" data-id="' + id + '" aria-label="Favorite">&#9733;</button></div>';
}

/* ------------------------------------------------ assignment (same rules as v1) */
function assignSlot(slot, moveId) {
  var e = ensureEdits(state.wrestler);
  var s = String(slot);
  var old = e.slots[s];
  if (old === moveId) return;
  var elsewhere = null;
  Object.keys(e.slots).forEach(function (k) { if (e.slots[k] === moveId) elsewhere = k; });
  if (elsewhere !== null && elsewhere !== s) {
    if (old) e.slots[elsewhere] = old; else delete e.slots[elsewhere];
  }
  e.unslotted = (e.unslotted || []).filter(function (m) { return m !== moveId; });
  if (old && old !== moveId && e.unslotted.indexOf(old) < 0) e.unslotted.push(old);
  e.slots[s] = moveId;
  saveEdits();
}
function clearSlot(slot) {
  var e = ensureEdits(state.wrestler);
  var s = String(slot);
  var old = e.slots[s];
  if (!old) return;
  delete e.slots[s];
  if (e.unslotted.indexOf(old) < 0) e.unslotted.push(old);
  saveEdits();
}
function assignToFirstEmpty(moveId) {
  var e = ensureEdits(state.wrestler);
  var m = moveOf(moveId);
  if (!m) return null;
  var cat = CAT_BY_ID[m.cat];
  if (!cat || !cat.slots) return null;
  for (var i = 0; i < cat.slots.length; i++) {
    var s = String(cat.slots[i]);
    if (!e.slots[s]) { assignSlot(cat.slots[i], moveId); return cat.slots[i]; }
  }
  return null;
}
function confirmBrowser() {
  if (!browser || !browser.sel) return;
  var id = browser.sel;
  var m = moveOf(id);
  if (browser.kind === "slot") assignSlot(browser.slot, id);
  else if (browser.kind === "fin") {
    var e = ensureEdits(state.wrestler);
    e.fins[browser.finId] = m.n;
    if (browser.finId === "inring1") e.fin = m.n;
    saveEdits();
  } else {
    var e2 = ensureEdits(state.wrestler);
    e2.sig[browser.sigIdx] = m.n;
    saveEdits();
  }
  toast("Saved — " + m.n);
  closeBrowser();
}

/* ------------------------------------------------ Three.js arena (lazy) */
var threeLoading = false, threeReady = false;
var renderer = null, scene = null, camera = null;
var ringGroup = null, modelGroup = null, bannonModel = null, bannonFailed = false, bannonLoading = false;
var procArena = null;   // the procedural arena group — hidden once the real 2K arena attaches
var arena2k = null;     // the real 2K arena group (2K26 FleetCenter, or 2K19 fallback)
/* v7 framing: FULL-SCREEN portrait preview. The camera sits low and
   level outside the ring, near-front, FIXED (never auto-rotating).
   lookX shifts the composition so the ring centre + Bannon sit in the
   CLEAR zone right of the floating panels (panels cover the left ~56%).
   FOV is wide on portrait (the 16:9 band's 28° would show a sliver).
   Elevation lifts the sight line over the near ropes so Bannon reads
   full-body instead of hiding behind the post/ropes. */
var CAM_HOME = { az: 0.12, el: 0.30, r: 12.0, lookX: -1.1, lookY: 2.3 };
/* Same framing while Bannon is in the ring — he IS the default now, so
   there is only one framing. (Kept as two objects so a close-up can
   return later without touching the animate loop.) */
var CAM_MODEL = { az: 0.12, el: 0.30, r: 12.0, lookX: -1.1, lookY: 2.3 };
var azimuth = CAM_HOME.az, elevation = CAM_HOME.el, lastInteract = 0;
/* Mat height depends on the ring: the real 2K26 ring's mat top is
   1.07 m (measured from ring_mat); the legacy procedural ring was
   tuned at 0.9. matY() is the single source — setRingModel and the
   ring switch both use it so Bannon re-seats on a switch. */
var RING2K_MAT_Y = 1.07, LEGACY_MAT_Y = 0.9;
function matY() { return ringStyle === "legacy" ? LEGACY_MAT_Y : RING2K_MAT_Y; }

function camHome() { return ringMode === "bannon" ? CAM_MODEL : CAM_HOME; }
function resetCamera() {
  var h = camHome();
  azimuth = h.az; elevation = h.el;
}
/* Portrait needs a wide vertical FOV or the ring is a sliver; landscape
   keeps 2K's tighter 28°. */
function fovForAspect(aspect) { return aspect < 1 ? 58 : 28; }

function loadScript(src) {
  return new Promise(function (res, rej) {
    var s = document.createElement("script");
    s.src = src;
    s.onload = res; s.onerror = rej;
    document.head.appendChild(s);
  });
}
function ensureThree() {
  if (threeReady || threeLoading) return;
  threeLoading = true;
  loadScript("vendor/three.min.js")
    .then(function () { return loadScript("vendor/GLTFLoader.js"); })
    .then(function () { initThree(); })
    .catch(function () {
      threeLoading = false;
      var l = $("arena-loading");
      if (l) l.textContent = "ARENA UNAVAILABLE — 3D DIDN'T LOAD";
    });
}
function updateArena() {
  var arena = $("arena");
  var bg = $("roster-bg");
  if (state.view === "roster") {
    arena.classList.add("hidden");
    bg.classList.remove("hidden");
    renderRosterBg();
    return;
  }
  bg.classList.add("hidden");
  arena.classList.remove("hidden");
  ensureThree();
  setRingModel("bannon");
}
function initThree() {
  var el = $("ring");
  if (!el || typeof THREE === "undefined") return;
  try {
    renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true });
  } catch (e) { return; }
  renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 1.5));
  renderer.setSize(el.clientWidth, el.clientHeight);
  if (THREE.sRGBEncoding) renderer.outputEncoding = THREE.sRGBEncoding;
  el.appendChild(renderer.domElement);
  scene = new THREE.Scene();
  camera = new THREE.PerspectiveCamera(fovForAspect(el.clientWidth / el.clientHeight), el.clientWidth / el.clientHeight, 0.1, 400);
  /* 2K's editor lighting: the ring is bright, the arena is dim. The old
     setup flooded everything at 0.95 ambient — the ring and the void
     were the same brightness. Now the arena sits in the dark and a
     spotlight holds the ring bright. v7: ambient 0.7 (up from 0.5) so
     the real 2K19 bowl reads instead of rendering pure black. */
  scene.add(new THREE.AmbientLight(0xffffff, 0.7));
  var key = new THREE.DirectionalLight(0xffffff, 1.0);
  key.position.set(4, 8, 6); scene.add(key);
  var rim = new THREE.DirectionalLight(0xe8b923, 0.4);
  rim.position.set(-6, 4, -4); scene.add(rim);
  var under = new THREE.DirectionalLight(0x8899ff, 0.3);
  under.position.set(0, -4, 4); scene.add(under);
  var spot = new THREE.SpotLight(0xffffff, 1.1, 40, 0.45, 0.6, 1);
  spot.position.set(2, 14, 6);
  spot.target.position.set(0, 1, 0);
  scene.add(spot); scene.add(spot.target);
  /* The procedural arena is the FALLBACK, not the forefront: collect
     everything buildArena adds into procArena so it can be hidden the
     moment the real 2K arena GLBs attach (load2KArena). If the GLBs
     fail, the procedural arena stays — the legacy back option. */
  var _n0 = scene.children.length;
  buildArena();
  procArena = new THREE.Group();
  scene.add(procArena);
  scene.children.slice(_n0, scene.children.length - 1).forEach(function (o) { procArena.add(o); });
  ringGroup = new THREE.Group(); scene.add(ringGroup);
  modelGroup = new THREE.Group(); scene.add(modelGroup);
  loadRing();  // real 2K26 ring by default; legacy procedural on request
  setRingModel(ringMode);
  loadArena2k26();  // real 2K26 arena (FleetCenter); 2K19 fallback, procedural last
  var dragging = false, lx = 0, ly = 0;
  renderer.domElement.addEventListener("pointerdown", function (e) {
    dragging = true; lx = e.clientX; ly = e.clientY; lastInteract = Date.now();
  });
  window.addEventListener("pointermove", function (e) {
    if (!dragging) return;
    azimuth -= (e.clientX - lx) * 0.008;
    elevation += (e.clientY - ly) * 0.005;
    elevation = Math.max(-0.05, Math.min(0.9, elevation));
    lx = e.clientX; ly = e.clientY; lastInteract = Date.now();
  });
  window.addEventListener("pointerup", function () { dragging = false; lastInteract = Date.now(); });
  window.addEventListener("resize", function () {
    if (!renderer) return;
    renderer.setSize(el.clientWidth, el.clientHeight);
    camera.aspect = el.clientWidth / el.clientHeight;
    camera.fov = fovForAspect(camera.aspect);
    camera.updateProjectionMatrix();
  });
  document.addEventListener("visibilitychange", function () {
    if (!document.hidden && renderer) renderer.render(scene, camera);
  });
  threeReady = true;
  (function animate() {
    requestAnimationFrame(animate);
    if (document.hidden) return;
    /* Fixed 2K framing — no auto-rotate, ever. The camera only moves when
       the user drags it (2K's CAMERA MOVE). lookX offsets the composition
       so the ring + wrestler sit in the clear zone right of the panels. */
    var h = camHome();
    var r = h.r;
    camera.position.set(Math.sin(azimuth) * r, 1.05 + Math.sin(elevation) * 3.2, Math.cos(azimuth) * r);
    camera.lookAt(h.lookX || 0, h.lookY, 0);
    renderer.render(scene, camera);
  })();
}
function fitObject(obj, targetSize) {
  var box = new THREE.Box3().setFromObject(obj);
  var size = new THREE.Vector3(); box.getSize(size);
  var maxDim = Math.max(size.x, size.y, size.z) || 1;
  obj.scale.setScalar(targetSize / maxDim);
  var box2 = new THREE.Box3().setFromObject(obj);
  var c = new THREE.Vector3(); box2.getCenter(c);
  obj.position.x -= c.x; obj.position.z -= c.z;
  obj.position.y = -box2.min.y;
}
/* 2K's ring dressing, applied to the Bannon ring GLB at load. The GLB's
   materials are named (accent_rope, accent_pad, mat_canvas, apron_dark,
   chrome), so the re-dress is a recolor, not a rebuild: white ropes,
   white turnbuckle pads, light-blue mat (#8aa8c8, 2K's mat colour),
   light posts, and a black apron carrying the BANNON wordmark like 2K's
   apron carries the WWE logo. The wordmark is a separate plane, NOT a
   texture on the apron mesh: the GLB box's UVs map the apron face to a
   thin rotated sliver of any texture (measured with stripe tests), so
   no readable wordmark can live on the mesh itself. */
function apronTexture() {
  var cv = document.createElement("canvas");
  cv.width = 2048; cv.height = 256;
  var ctx = cv.getContext("2d");
  ctx.fillStyle = "#050506"; ctx.fillRect(0, 0, 2048, 256);
  ctx.fillStyle = "#ffffff";
  ctx.font = "700 170px Oswald, 'Arial Narrow', sans-serif";
  ctx.textAlign = "center"; ctx.textBaseline = "middle";
  ctx.fillText("BANNON", 1024, 134);
  var tex = new THREE.CanvasTexture(cv);
  if (THREE.sRGBEncoding) tex.encoding = THREE.sRGBEncoding;
  tex.anisotropy = 4;
  return tex;
}
/* Branded apron panels, front and back. They sit just proud of the
   skirt face (local z 2.55) and span the platform face below the deck
   edge (local y -0.975..-0.26), in the ring's LOCAL coordinates — the
   caller adds them to the fitted GLB scene so they inherit its scale.
   MeshBasicMaterial: a printed apron logo reads the same in any light. */
function apronLogo(root) {
  var tex = apronTexture();
  var mat = new THREE.MeshBasicMaterial({ map: tex });
  var geo = new THREE.PlaneGeometry(5.6, 0.70);
  var front = new THREE.Mesh(geo, mat);
  front.position.set(0, -0.61, 2.57);
  root.add(front);
  var back = new THREE.Mesh(geo, mat);
  back.position.set(0, -0.61, -2.57);
  back.rotation.y = Math.PI;
  root.add(back);
}
function dressRing(root) {
  var done = {};
  root.traverse(function (o) {
    if (!o.isMesh || !o.material) return;
    var m = o.material;
    if (done[m.name]) return;
    done[m.name] = true;
    if (m.name === "accent_rope") { m.color.set(0xf5f5f5); m.roughness = 0.55; }
    else if (m.name === "accent_pad") { m.color.set(0xf5f5f5); m.roughness = 0.7; }
    else if (m.name === "mat_canvas") { m.color.set(0x8aa8c8); m.roughness = 0.9; }
    else if (m.name === "chrome") { m.color.set(0xe2e2e6); m.roughness = 0.35; m.metalness = 0.6; }
    else if (m.name === "deck_steel") { m.color.set(0x17171a); m.roughness = 0.85; }
    else if (m.name === "apron_dark") { m.color.set(0x0a0a0c); m.roughness = 0.9; }
    m.needsUpdate = true;
  });
}
/* ------------------------------------------------ real 2K26 ring ----------
   Mars's 2K ENVIRONMENT RULE (2026-11-21): the ring comes straight from
   the WWE 2K games. The default ring is REAL 2K26 geometry — mat,
   posts, ropes, turnbuckles, apron — assembled from the converted
   2K26 arena GLBs (assemble_ring2k26.py; sources in
   bannon-2k26-models/converted/arena/, mcd2glb from WWE 2K26
   bakedfile01.cak), plus the real 2K26 LED barricade + floor
   mattress. The procedural Blender ring is the LEGACY option: it
   only appears if the user picks it, never by default, never first.
   ringStyle: '2k26' (cloth apron, default) | '2k26led' (LED apron) |
   'legacy' (procedural). Persisted in localStorage. */
var RING_STYLE_KEY = "bannon_creator_ring";
var ringStyle = "2k26";
try {
  var _rs = localStorage.getItem(RING_STYLE_KEY);
  if (_rs === "legacy" || _rs === "2k26" || _rs === "2k26led") ringStyle = _rs;
} catch (e) {}
var bannonBaseY = null;  // Bannon's feet height before the mat offset
function ringFilesFor(style) {
  /* The barricade is ringside furniture, not part of the ring — it
     stays in every style (the 2K26 barricade rectangle fits around
     the legacy ring too). The legacy toggle swaps the RING only. */
  if (style === "legacy") return { ring: "models/bannon_ring.glb", barricade: "arena/glb/barricade2k26.glb" };
  if (style === "2k26led") return { ring: "arena/glb/ring2k26_led.glb", barricade: "arena/glb/barricade2k26.glb" };
  return { ring: "arena/glb/ring2k26_cloth.glb", barricade: "arena/glb/barricade2k26.glb" };
}
function updateRingButton() {
  var b = $("ring-style");
  if (!b) return;
  /* Labels say REAL / LEGACY, not the source game's name: Mars's
     no-fake-2K-branding rule (2026-11-21) keeps 2K text off the UI.
     The ring itself IS real 2K26 geometry (see loadRing) — the label
     just doesn't advertise it. */
  b.textContent = "RING: " + (ringStyle === "legacy" ? "LEGACY" : ringStyle === "2k26led" ? "REAL LED" : "REAL");
}
function loadRing() {
  if (!ringGroup) return;
  while (ringGroup.children.length) ringGroup.remove(ringGroup.children[0]);
  var files = ringFilesFor(ringStyle);
  var l = $("arena-loading");
  if (l) { l.classList.remove("hidden"); l.textContent = "LOADING ARENA…"; }
  var loader = new THREE.GLTFLoader();
  var pending = files.barricade ? 2 : 1, failed = 0;
  var doneOne = function () {
    if (--pending > 0) return;
    /* If the 2K26 ring itself failed, fall back to the legacy ring
       this session (never a black gap) — but don't persist it: the
       failure may be transient, and the default stays 2K26. A failed
       barricade alone is not fatal: the ring still shows. */
    if (failed > 0 && ringStyle !== "legacy" && ringFailed) {
      ringStyle = "legacy";
      loadRing();
      return;
    }
    if (l) {
      if (failed > 0 && ringStyle === "legacy") l.textContent = "ARENA UNAVAILABLE — RING DIDN'T LOAD";
      else l.classList.add("hidden");
    }
  };
  var ringFailed = false;
  loader.load(files.ring, function (gltf) {
    if (ringStyle === "legacy") {
      fitObject(gltf.scene, 7);
      dressRing(gltf.scene);
      apronLogo(gltf.scene);
    } else {
      /* Real 2K26 scale — no fitObject: the parts are already in
         metres with the ring at the origin. Fitting would distort
         the post/rope/apron placement. */
      dressRing2k26(gltf.scene);
      apronLogo2k26(gltf.scene);
    }
    ringGroup.add(gltf.scene);
    doneOne();
  }, undefined, function () { ringFailed = true; failed++; doneOne(); });
  if (files.barricade) {
    loader.load(files.barricade, function (gltf) {
      dressBarricade2k26(gltf.scene);
      ringGroup.add(gltf.scene);
      doneOne();
    }, undefined, function () { failed++; doneOne(); });
  }
  /* Re-seat Bannon on the new mat height (no-op before he loads). */
  if (bannonModel && typeof bannonBaseY === "number") bannonModel.position.y = bannonBaseY + matY();
  updateRingButton();
}
/* Materials for the real 2K26 ring, by mesh-name prefix. The source
   GLBs carry one shared white default material (2K26 .mcd files hold
   no textures — textures are a separate pass), so every mesh gets a
   FRESH material here; mutating the shared one would recolor the
   whole ring. Colours match the real 2K26 RAW ring, checked against
   2K26 gameplay screenshots: white ropes, light mat, chrome posts,
   RAW-red turnbuckle pads, black apron. */
var MAT2K26 = {};
function mat2k26(key, opts) {
  if (MAT2K26[key]) return MAT2K26[key];
  var m = new THREE.MeshStandardMaterial(opts);
  MAT2K26[key] = m;
  return m;
}
/* Wide BANNON texture for the LED apron screens (5.5:1 planes).
   1024x256 canvas, BANNON in large letters spanning the width, thin
   red bars top and bottom, no radial glow — it has to read from the
   home camera, not just up close. BANNON only, no 2K text. */
var ledApronTex = null;
function ledApronTexture() {
  if (ledApronTex) return ledApronTex;
  var c = document.createElement("canvas"); c.width = 1024; c.height = 256;
  var g = c.getContext("2d");
  g.fillStyle = "#04050a"; g.fillRect(0, 0, 1024, 256);
  g.fillStyle = "#d21f2c"; g.fillRect(0, 0, 1024, 10); g.fillRect(0, 246, 1024, 10);
  g.font = "bold 150px Arial Black, sans-serif"; g.textAlign = "center"; g.textBaseline = "middle";
  g.fillStyle = "#ffffff"; g.shadowColor = "#d21f2c"; g.shadowBlur = 24;
  g.fillText("BANNON", 512, 132); g.shadowBlur = 0;
  var t = new THREE.CanvasTexture(c);
  if (THREE.sRGBEncoding !== undefined) t.encoding = THREE.sRGBEncoding;
  t.anisotropy = 4;
  ledApronTex = t;
  return t;
}
function dressRing2k26(root) {
  root.traverse(function (o) {
    if (!o.isMesh) return;
    var n = o.name || "";
    if (n.indexOf("ring_mat") === 0) o.material = mat2k26("mat", { color: 0x6f93c0, roughness: 0.9 });
    else if (n.indexOf("rope") === 0) o.material = mat2k26("rope", { color: 0xf5f5f5, roughness: 0.55 });
    else if (n.indexOf("corner_post") === 0) o.material = mat2k26("chrome", { color: 0xe2e2e6, roughness: 0.35, metalness: 0.6 });
    else if (n.indexOf("turnbuckle_cover") === 0) o.material = mat2k26("pad", { color: 0x400a0e, roughness: 0.7 }); /* Very dark red with ~zero green/blue: the ~3.5x summed lights wash any normal red pink (0xd21f2c and 0xa01020 both rendered pink). */
    else if (n.indexOf("turnbuckle") === 0) o.material = mat2k26("steel", { color: 0x88888c, roughness: 0.4, metalness: 0.7 });
    else if (n.indexOf("led_screen") === 0) {
      /* The LED apron screens are 5.5 x 1 m (5.5:1) — the shared 2:1
         screen texture stretched the BANNON text into an unreadable
         red smear. The apron gets its own wide texture (4:1). */
      var st = ledApronTexture();
      o.material = new THREE.MeshStandardMaterial({ map: st, emissive: 0xffffff, emissiveMap: st,
        emissiveIntensity: 1.0, roughness: 0.6, metalness: 0, side: THREE.DoubleSide });
    }
    else if (n.indexOf("led_apron") === 0) o.material = mat2k26("ledframe", { color: 0x0a0a0c, roughness: 0.7 });
    else if (n.indexOf("apron") === 0) o.material = mat2k26("apron", { color: 0x0a0a0c, roughness: 0.9 });
  });
}
function dressBarricade2k26(root) {
  root.traverse(function (o) {
    if (!o.isMesh) return;
    var n = o.name || "";
    if (n.indexOf("barricade_Straight") === 0) o.material = mat2k26("bsteel", { color: 0x17181c, roughness: 0.5, metalness: 0.7 });
    else if (n.indexOf("barricade_") === 0) {
      /* LED barricade panels: plain dark panel, NO emissive. The first
         pass used a faint red emissive, but the creator's lights sum
         to ~3.5x white, which washed the dark panel + red glow into a
         bright pink floor (verified by hide-tests: mattress hidden,
         pink stayed; barricade hidden, pink gone). A dark panel reads
         as the real 2K26 black LED barricade; the show branding on it
         needs real 2K26 textures (separate pass). */
      o.material = mat2k26("bled", { color: 0x0a0a0c, roughness: 0.6, metalness: 0.2,
        side: THREE.DoubleSide });
    }
    else if (n.indexOf("mattress_") === 0) o.material = mat2k26("mattress", { color: 0x17171a, roughness: 0.95 });
  });
}
/* BANNON wordmark on all four sides of the real 2K26 cloth apron.
   The apron panels sit at ±3.03 with the outer face at ±3.035, so
   the planes ride 2.5 cm proud at ±3.06, 5.2 m wide (panel is 5.77)
   and 0.70 tall, centred at the panel mid-height 0.56. LED variant
   carries screens instead — no wordmark planes there. */
function apronLogo2k26(root) {
  if (ringStyle !== "2k26") return;
  var tex = apronTexture();
  var mat = new THREE.MeshBasicMaterial({ map: tex });
  var geo = new THREE.PlaneGeometry(5.2, 0.70);
  var sides = [
    { p: [0, 0.56, 3.06], r: 0 },
    { p: [0, 0.56, -3.06], r: Math.PI },
    { p: [3.06, 0.56, 0], r: Math.PI / 2 },
    { p: [-3.06, 0.56, 0], r: -Math.PI / 2 }
  ];
  sides.forEach(function (s) {
    var m = new THREE.Mesh(geo, mat);
    m.position.set(s.p[0], s.p[1], s.p[2]);
    m.rotation.y = s.r;
    root.add(m);
  });
}
/* The arena behind the ring — 2K's editor arena, not a black void.
   No usable crowd/arena asset exists in the workspace (the Bannon side's
   2K crowd work is still in flight; the wireup arena dir holds code and
   docs, no textures), so the arena is built here in Three.js — and it is
   faithful to what 2K's editor actually shows: tiered EMPTY dark seats
   rising behind the ring, a barricade at the bottom of frame, and a dim
   back wall with a faint red wordmark in the haze. One InstancedMesh
   holds every seat (one draw call); the ring stays the bright anchor. */
function buildArena() {
  scene.background = new THREE.Color(0x070708);
  scene.fog = new THREE.Fog(0x070708, 22, 60);
  var dark = new THREE.MeshStandardMaterial({ color: 0x101012, roughness: 0.95 });
  var darker = new THREE.MeshStandardMaterial({ color: 0x0b0b0e, roughness: 0.95 });
  // arena floor
  var floor = new THREE.Mesh(new THREE.PlaneGeometry(140, 140), dark);
  floor.rotation.x = -Math.PI / 2; floor.position.y = -0.01;
  scene.add(floor);
  // back wall, far behind the ring
  var wall = new THREE.Mesh(new THREE.PlaneGeometry(70, 22), darker);
  wall.position.set(0, 9, -33);
  scene.add(wall);
  // dim light strips on the back wall, for depth (unfogged, or the fog
  // swallows them entirely at this distance)
  var stripMat = new THREE.MeshBasicMaterial({ color: 0x2e2e35, fog: false });
  [-18, -6, 6, 18].forEach(function (x) {
    var s = new THREE.Mesh(new THREE.PlaneGeometry(7, 0.5), stripMat);
    s.position.set(x, 15.5, -32.9);
    scene.add(s);
  });
  // faint red BANNON wordmark in the haze — 2K's arena carries the same
  // faint red 2K25 watermark in its upper bowl.
  (function () {
    var cv = document.createElement("canvas");
    cv.width = 1024; cv.height = 128;
    var ctx = cv.getContext("2d");
    ctx.clearRect(0, 0, 1024, 128);
    ctx.fillStyle = "#e10600";
    ctx.font = "700 92px Oswald, 'Arial Narrow', sans-serif";
    ctx.textAlign = "center"; ctx.textBaseline = "middle";
    ctx.fillText("BANNON", 512, 66);
    var tex = new THREE.CanvasTexture(cv);
    if (THREE.sRGBEncoding) tex.encoding = THREE.sRGBEncoding;
    var sign = new THREE.Mesh(
      new THREE.PlaneGeometry(20, 2.5),
      new THREE.MeshBasicMaterial({ map: tex, transparent: true, opacity: 0.5, depthWrite: false, fog: false }));
    sign.position.set(0, 12.5, -32.8);
    scene.add(sign);
  })();
  // tiered seating: solid risers + instanced seat boxes
  var seats = [];  // [x, y, z]
  function riser(w, d, x, y, z) {
    var r = new THREE.Mesh(new THREE.BoxGeometry(w, 1.0, d), dark);
    r.position.set(x, y - 0.5, z);
    scene.add(r);
  }
  var t, x, z;
  // back tiers: 9 rows rising behind the ring
  for (t = 0; t < 9; t++) {
    z = -7.5 - t * 1.7;
    riser(34, 1.7, 0, t * 1.0, z);
    for (x = -16; x <= 16; x += 0.62) seats.push([x, t * 1.0 + 0.3, z]);
  }
  // upper back bank: 5 more rows, further back and higher
  for (t = 0; t < 5; t++) {
    z = -24 - t * 1.7;
    riser(38, 1.7, 0, 9.5 + t * 1.0, z);
    for (x = -18; x <= 18; x += 0.62) seats.push([x, 9.5 + t * 1.0 + 0.3, z]);
  }
  // side tiers: 7 rows each side
  for (t = 0; t < 7; t++) {
    var sx = 8.5 + t * 1.7;
    riser(1.7, 20, sx, t * 1.0, -5);
    riser(1.7, 20, -sx, t * 1.0, -5);
    for (z = -14; z <= 4; z += 0.62) {
      seats.push([sx, t * 1.0 + 0.3, z]);
      seats.push([-sx, t * 1.0 + 0.3, z]);
    }
  }
  // (No foreground seat-backs: at ringside distance they fall below the
  // frame — the barricade alone carries the bottom of the shot.)
  var seatGeo = new THREE.BoxGeometry(0.5, 0.55, 0.45);
  var seatMat = new THREE.MeshStandardMaterial({ color: 0xffffff, roughness: 0.9 });
  var inst = new THREE.InstancedMesh(seatGeo, seatMat, seats.length);
  var m4 = new THREE.Matrix4(), col = new THREE.Color();
  seats.forEach(function (p, i) {
    m4.makeTranslation(p[0], p[1], p[2]);
    inst.setMatrixAt(i, m4);
    var v = 0.09 + Math.random() * 0.08;
    col.setRGB(v, v, v * 1.2);
    inst.setColorAt(i, col);
  });
  if (inst.instanceColor) inst.instanceColor.needsUpdate = true;
  scene.add(inst);
  // (No barricade: at this ringside camera the sight line to the apron
  // passes exactly where a barricade rail would sit, so any in-frame
  // rail occludes the apron logo — verified by measurement. The ring
  // and the seats carry the shot without it.)
}
/* ------------------------------------------------ real 2K19 arena ----------
   Ported from the arena lane's BANNON_ARENA_2K brick (same GLBs, same
   texmap, same material rules). RAW preset: arstadium00029 + arfloor00062
   (216 + 75 meshes, ~241k tris) + 42 textures. The group drops 0.85 m so
   the 2K floor meets the ring base. On success the procedural arena
   hides; on ANY failure it stays — the legacy back option, never a
   black gap. 2K19, not 2K26: no converted 2K26 arena geometry exists
   yet (2K26 arenas are .cak, disk-blocked). */
var TEX2K_DIR = "arena/textures/";
var TEX2K_MAP = "arena/texmap2k.json";
var GLB2K_DIR = "arena/glb/";
var texmap2k = null, texmap2kLoading = false, texmap2kQueue = [];
var tex2kCache = {};
var screen2kCache = {};
var arena2kStarted = false;

function ensureTexmap2k(cb) {
  if (texmap2k) { cb(); return; }
  texmap2kQueue.push(cb);
  if (texmap2kLoading) return;
  texmap2kLoading = true;
  fetch(TEX2K_MAP).then(function (r) { return r.json(); }).then(function (j) {
    texmap2k = j || { map: {} }; texmap2kLoading = false;
    var q = texmap2kQueue; texmap2kQueue = [];
    q.forEach(function (f) { try { f(); } catch (e) {} });
  }).catch(function () {
    texmap2k = { map: {} }; texmap2kLoading = false;
    var q = texmap2kQueue; texmap2kQueue = [];
    q.forEach(function (f) { try { f(); } catch (e) {} });
  });
}
function loadTex2k(name, srgb) {
  if (tex2kCache[name]) return tex2kCache[name];
  var t = new THREE.TextureLoader().load(TEX2K_DIR + name);
  if (srgb && THREE.sRGBEncoding !== undefined) t.encoding = THREE.sRGBEncoding;
  t.anisotropy = 4;
  tex2kCache[name] = t;
  return t;
}
function screenTexture2k(accent) {
  var key = "s" + (accent >>> 0).toString(16);
  if (screen2kCache[key]) return screen2kCache[key];
  var c = document.createElement("canvas"); c.width = 512; c.height = 256;
  var g = c.getContext("2d");
  var ac = "#" + ("000000" + (accent >>> 0).toString(16)).slice(-6);
  g.fillStyle = "#04050a"; g.fillRect(0, 0, 512, 256);
  var grd = g.createRadialGradient(256, 128, 20, 256, 128, 320);
  grd.addColorStop(0, ac); grd.addColorStop(1, "#04050a");
  g.globalAlpha = 0.4; g.fillStyle = grd; g.fillRect(0, 0, 512, 256); g.globalAlpha = 1;
  g.strokeStyle = ac; g.lineWidth = 6; g.globalAlpha = 0.8; g.strokeRect(6, 6, 500, 244); g.globalAlpha = 1;
  g.font = "bold 84px Arial Black, sans-serif"; g.textAlign = "center"; g.textBaseline = "middle";
  g.fillStyle = ac; g.shadowColor = ac; g.shadowBlur = 30;
  /* BANNON only — no "2K ARENA" subline. Mars 2026-11-21: never put
     fake 2K text on screens/aprons/titantrons; Bannon arenas carry
     BANNON branding. (The old subline was removed here, 2026-11-21.) */
  g.fillText("BANNON", 256, 128); g.shadowBlur = 0;
  var t = new THREE.CanvasTexture(c);
  if (THREE.sRGBEncoding !== undefined) t.encoding = THREE.sRGBEncoding;
  t.anisotropy = 4;
  screen2kCache[key] = t;
  return t;
}
function fallbackMaterial2k(meshName, shader, accent) {
  var n = (meshName || "").toLowerCase();
  var m = new THREE.MeshStandardMaterial({ side: THREE.DoubleSide, roughness: 0.85, metalness: 0.1 });
  if (/screen|monita|movie|led|tron|score|display/.test(n)) {
    var st = screenTexture2k(accent);
    m.map = st; m.emissive = new THREE.Color(0xffffff); m.emissiveMap = st; m.emissiveIntensity = 0.9;
    m.roughness = 0.6; m.metalness = 0.0;
  } else if (shader === "yIllumination") {
    m.color.setHex(0x0a0a0c); m.emissive.setHex(0xfff2cc); m.emissiveIntensity = 0.8;
  } else if (/truss|speaker|pipe|tube|frame|rig/.test(n)) {
    m.color.setHex(0x17181c); m.metalness = 0.7; m.roughness = 0.5;
  } else if (/seat|chair/.test(n)) {
    m.color.setHex(0x4a1218); m.roughness = 0.95;
  } else if (/curtain/.test(n)) {
    m.color.setHex(0x141018); m.roughness = 1.0;
  } else if (/sky/.test(n)) {
    m.color.setHex(0x05070e); m.roughness = 1.0; m.metalness = 0.0;
  } else {
    m.color.setHex(0x232028);
  }
  return m;
}
function applyMaterials2k(group, pac, accent) {
  var pm = (texmap2k && texmap2k.map && texmap2k.map[pac]) || {};
  group.traverse(function (o) {
    if (!o.isMesh) return;
    o.castShadow = false; o.receiveShadow = true;
    var e = pm[o.name];
    var shader = (o.name || "").split("_").pop() || "";
    if (e && e.procedural === "screen") {
      var st = screenTexture2k(accent);
      o.material = new THREE.MeshStandardMaterial({ map: st, emissive: 0xffffff, emissiveMap: st,
        emissiveIntensity: 1.0, roughness: 0.6, metalness: 0.0, side: THREE.DoubleSide });
      return;
    }
    if (e && (e.map || e.emissiveMap)) {
      var mat = new THREE.MeshStandardMaterial({ side: THREE.DoubleSide, roughness: 0.85, metalness: 0.05 });
      if (e.map) mat.map = loadTex2k(e.map, true);
      if (e.normalMap) mat.normalMap = loadTex2k(e.normalMap, false);
      if (e.emissiveMap) {
        mat.emissiveMap = loadTex2k(e.emissiveMap, true);
        mat.emissive = new THREE.Color(0xffffff); mat.emissiveIntensity = 1.1;
      }
      o.material = mat;
      return;
    }
    o.material = fallbackMaterial2k(o.name, shader, accent);
  });
}
/* ------------------------------------------------ real 2K26 arena --------
   The creator's arena is the REAL 2K26 FleetCenter — the modular
   arena-creator parts (stadium shell, floor, titantron, header,
   curtain, stage walls) assembled from the converted 2K26 GLBs
   (assemble_arena2k26.py; sources verified by the 2K26 extraction
   lane 2026-11-21). All parts are in 2K26 world coords with the ring
   at the origin and the floor at y~0, so the group sits at y=0 with
   no offset (unlike the 2K19 arena, which needed a -0.85 drop).
   Chain: 2K26 -> 2K19 (load2KArena) -> procedural. A failed 2K26
   file never leaves a black gap: the 2K19 arena loads instead, and
   if that fails too the procedural arena stays. */
var arena2k26 = null;  // the real 2K26 arena group (null until loaded)
var arena2k26Started = false;
function loadArena2k26() {
  if (arena2k26Started || !scene) return;
  arena2k26Started = true;
  new THREE.GLTFLoader().load(GLB2K_DIR + "arena2k26.glb", function (gltf) {
    var group = new THREE.Group();
    group.name = "BANNON_2K26_ARENA";
    dressArena2k26(gltf.scene);
    group.add(gltf.scene);
    arena2k26 = group;
    finish2KArena(group, 0);  // same finish: fog + far plane + hide procedural
  }, undefined, function () {
    try { console.warn("[creator] 2K26 arena GLB failed — falling back to the 2K19 arena"); } catch (e) {}
    load2KArena();
  });
}
/* Materials for the real 2K26 arena, by mesh-name prefix. Same story
   as the ring: the source GLBs carry one shared white default
   material (2K26 .mcd files hold no textures), so every mesh gets a
   FRESH material here. Shell/bowl materials are DoubleSide: the
   stadium shell may be wound for exterior viewing, and the creator
   camera sits INSIDE the bowl — single-sided faces would vanish.
   Screens (titantron, header strips, curtain, stage walls) get the
   BANNON screen texture — BANNON only, no 2K text anywhere (Mars's
   no-fake-2K-branding rule, 2026-11-21). */
function dressArena2k26(root) {
  var screen = null;
  function screenMat() {
    if (!screen) {
      var st = screenTexture2k(0xd21f2c);
      screen = new THREE.MeshStandardMaterial({ map: st, emissive: 0xffffff,
        emissiveMap: st, emissiveIntensity: 1.0, roughness: 0.6, metalness: 0,
        side: THREE.DoubleSide });
    }
    return screen;
  }
  root.traverse(function (o) {
    if (!o.isMesh) return;
    var n = o.name || "";
    /* The curtain's movie plane is a FABRIC backdrop, not a screen:
       the shared screen texture's red radial glow turned the whole
       33 m curtain into a red wall. Dark fabric reads as a real
       arena backdrop; the BANNON branding lives on the titantron,
       the header strips, and the apron. */
    if (n.indexOf("curt__movie_") === 0) {
      o.material = mat2k26("curtain", { color: 0x0a0a0d, roughness: 1.0, side: THREE.DoubleSide });
      return;
    }
    /* Header strips are 18.7 x 0.26 m (72:1) — no text could ever read
       on them. Plain dark red: they read as LED strips. */
    if (n.indexOf("hdr__movie_") === 0) {
      o.material = mat2k26("hdrstrip", { color: 0x3a0a0e, roughness: 0.7, side: THREE.DoubleSide });
      return;
    }
    if (n.indexOf("_movie_") >= 0) { o.material = screenMat(); return; }
    if (n.indexOf("shell__Sta_Seat") === 0 || n.indexOf("shell__Vip_BoxSeat") === 0)
      o.material = mat2k26("seat", { color: 0x26262c, roughness: 0.95, side: THREE.DoubleSide });
    else if (n.indexOf("shell_Rafters") === 0)
      o.material = mat2k26("rafter", { color: 0x080809, roughness: 0.8, metalness: 0.4, side: THREE.DoubleSide });
    else if (n.indexOf("shell_glass") === 0)
      /* Suite glass: OPAQUE dark, never transparent. The first pass
         used opacity 0.3, and the two giant (55 m) transparent walls
         sorted against the rafters into a shattered-glass mess. Dark
         tinted glass reads right and sorts cleanly. */
      o.material = mat2k26("glass", { color: 0x0a0e14, roughness: 0.15, metalness: 0.8,
        side: THREE.DoubleSide });
    else if (n.indexOf("shell_Exit_Sign") === 0)
      o.material = mat2k26("exit", { color: 0x2a2f2a, roughness: 0.9, side: THREE.DoubleSide });
    else if (n.indexOf("shell_Railing") === 0 || n.indexOf("shell_Sitting_Area_Barricade") === 0 ||
             n.indexOf("shell__fence") === 0)
      o.material = mat2k26("srail", { color: 0x3a3b40, roughness: 0.5, metalness: 0.6, side: THREE.DoubleSide });
    else if (n.indexOf("shell__trash_can") === 0)
      o.material = mat2k26("trash", { color: 0x222226, roughness: 0.9, side: THREE.DoubleSide });
    else if (n.indexOf("shell_pCube") === 0)
      o.material = mat2k26("pcube", { color: 0x2a2b30, roughness: 0.9, side: THREE.DoubleSide });
    else if (n.indexOf("shell_") === 0)
      o.material = mat2k26("bowl", { color: 0x141518, roughness: 0.95, side: THREE.DoubleSide });
    else if (n.indexOf("floor__Carpet02") === 0)
      o.material = mat2k26("carpet", { color: 0x4a0f16, roughness: 1.0, side: THREE.DoubleSide });
    else if (n.indexOf("floor_Stage") === 0)
      o.material = mat2k26("stage", { color: 0x232326, roughness: 0.9, side: THREE.DoubleSide });
    else if (n.indexOf("floor_Ramp_metal1") === 0)
      o.material = mat2k26("ramp", { color: 0x55565c, roughness: 0.4, metalness: 0.6, side: THREE.DoubleSide });
    else if (n.indexOf("floor_") === 0)
      o.material = mat2k26("afloor", { color: 0x2e2f33, roughness: 0.95, side: THREE.DoubleSide });
    else if (n.indexOf("tron_Titantron_Mesh") === 0)
      o.material = mat2k26("tronframe", { color: 0x0a0a0c, roughness: 0.7, side: THREE.DoubleSide });
    else if (n.indexOf("hdr_Truss_MetalFrame") === 0 || n.indexOf("curt__curtain_truss") === 0 ||
             n.indexOf("truss_") >= 0)
      o.material = mat2k26("truss", { color: 0x4a4b50, roughness: 0.4, metalness: 0.7, side: THREE.DoubleSide });
    else if (n.indexOf("Ceiling_Rope") >= 0 || n.indexOf("curtain_rope") >= 0)
      o.material = mat2k26("arope", { color: 0x1a1a1c, roughness: 0.9 });
  });
}
function load2KArena() {
  if (arena2kStarted || !scene) return;
  arena2kStarted = true;
  var stems = ["arstadium00029", "arfloor00062"];
  var accent = 0xd21f2c; // RAW red
  ensureTexmap2k(function () {
    var group = new THREE.Group();
    group.name = "BANNON_2K19_ARENA";
    group.position.y = -0.85; // 2K floor meets the ring base
    var pending = stems.length, failed = 0;
    stems.forEach(function (stem) {
      new THREE.GLTFLoader().load(GLB2K_DIR + stem + ".glb", function (gltf) {
        applyMaterials2k(gltf.scene, stem, accent);
        group.add(gltf.scene);
        if (--pending === 0) finish2KArena(group, failed);
      }, undefined, function () {
        failed++;
        if (--pending === 0) finish2KArena(group, failed);
      });
    });
  });
}
function finish2KArena(group, failed) {
  if (failed > 0) {
    /* Keep the procedural arena — a failed GLB must never leave a
       black gap or a half-arena. */
    try { console.warn("[creator] 2K arena GLB failed (" + failed + ") — keeping procedural arena"); } catch (e) {}
    return;
  }
  arena2k = group;
  scene.add(group);
  /* The bowl is 170 m across: open the fog + far plane up, or the fog
     swallows it. */
  scene.fog = new THREE.Fog(0x070708, 30, 220);
  if (camera) { camera.far = 400; camera.updateProjectionMatrix(); }
  if (procArena) procArena.visible = false;
}
function setRingModel(which) {
  ringMode = which;
  var chip = $("model-loading");
  if (!modelGroup) return;
  while (modelGroup.children.length) modelGroup.remove(modelGroup.children[0]);
  if (which !== "bannon") { if (chip) chip.classList.add("hidden"); return; }
  if (bannonModel) {
    modelGroup.add(bannonModel);
    if (chip) chip.classList.add("hidden");
    return;
  }
  if (bannonFailed) { if (chip) chip.classList.add("hidden"); return; }
  bannonLoading = true;
  if (chip) chip.classList.remove("hidden");
  new THREE.GLTFLoader().load("models/BANNON_repaired.glb", function (gltf) {
    fitObject(gltf.scene, 2.3);
    /* fitObject already set position.y = -box.min.y (feet at y 0);
       ADD the mat height — do NOT overwrite it (the old `= MAT_Y`
       sank him 1.15 m into the floor: his crouch pose puts his feet
       1.15 m below the model origin). The pre-mat height is kept so
       a ring switch can re-seat him on the new mat. */
    bannonBaseY = gltf.scene.position.y;
    gltf.scene.position.y = bannonBaseY + matY();
    /* Stand him toward the camera side of the ring (z +1.0): closer to
       the viewer, larger in frame, clear of the far ropes — the preview
       is about the wrestler, not the empty ring behind him. And x +0.5
       (front-right quadrant): on the two-panel slots views the panels
       cover the left 72%, so dead-centre hides him behind them. */
    gltf.scene.position.z = 1.0;
    gltf.scene.position.x = 0.5;
    bannonModel = gltf.scene;
    bannonLoading = false;
    if (chip) chip.classList.add("hidden");
    if (ringMode === "bannon") modelGroup.add(bannonModel);
    render();
  }, undefined, function () { bannonFailed = true; bannonLoading = false; if (chip) chip.classList.add("hidden"); render(); });
}

/* ------------------------------------------------ events + init */
document.addEventListener("click", function (e) {
  var t = e.target.closest("[data-action]");
  if (!t) return;
  var a = t.dataset.action;
  if (a === "roster-pick") {
    state.rosterSel = t.dataset.id;
    ensureWrestler(t.dataset.id);  // prefetch so EDIT MOVE-SET is instant
    render();
  } else if (a === "roster-letter") {
    state.rosterLetter = t.dataset.letter;
    render();
  } else if (a === "roster-enter" || a === "foot-select") {
    if (state.view === "moves") {
      /* Footer SELECT on the moves view opens the highlighted category,
         like 2K's A button. On the roster it enters the selected wrestler. */
      if (state.cat) openCategory(state.cat);
      return;
    }
    if (!state.rosterSel) return;
    state.wrestler = state.rosterSel;
    go("moves", { cat: null, sub: null });
  } else if (a === "foot-random") {
    var list = rosterList();
    if (!list.length) return;
    state.rosterSel = list[Math.floor(Math.random() * list.length)].id;
    render();
  } else if (a === "foot-back") {
    if (state.view === "moves") go("roster");
    else if (state.view === "slots" || state.view === "finishers" || state.view === "signatures") go("moves", { cat: null, sub: null });
  } else if (a === "foot-reset") {
    if (!state.wrestler) return;
    delete edits[state.wrestler];
    saveEdits();
    toast("Moveset reset to the real one");
    render();
  } else if (a === "cat") {
    openCategory(t.dataset.cat);
  } else if (a === "sub") {
    state.sub = t.dataset.sub;
    go("slots", { cat: "standing", sub: t.dataset.sub });
  } else if (a === "cam-reset") {
    resetCamera();
  } else if (a === "ring-style") {
    /* Cycle the ring: 2K26 (cloth apron) -> 2K26 LED -> LEGACY
       (procedural) -> 2K26. The default is always 2K26; legacy is
       the back option, reached only by tapping here. */
    ringStyle = ringStyle === "2k26" ? "2k26led" : ringStyle === "2k26led" ? "legacy" : "2k26";
    try { localStorage.setItem(RING_STYLE_KEY, ringStyle); } catch (e) {}
    loadRing();
  } else if (a === "save") {
    toast("Saved on this device — your edits are stored here.");
  } else if (a === "slot") {
    if (!LIB_READY) { toast("Moves still loading — one moment."); return; }
    openBrowser({ kind: "slot", slot: parseInt(t.dataset.slot, 10), cat: SLOT_TO_CAT[parseInt(t.dataset.slot, 10)] });
  } else if (a === "unslotted") {
    var got = assignToFirstEmpty(t.dataset.id);
    if (got === null) toast("No empty slot in that category — tap a filled slot to swap.");
    else { toast("Assigned to slot " + got); render(); }
  } else if (a === "fin-slot") {
    if (!LIB_READY) { toast("Moves still loading — one moment."); return; }
    openBrowser({ kind: "fin", finId: t.dataset.fin });
  } else if (a === "sig-slot") {
    if (!LIB_READY) { toast("Moves still loading — one moment."); return; }
    openBrowser({ kind: "sig", sigIdx: parseInt(t.dataset.idx, 10) });
  } else if (a === "br-pick") {
    browser.sel = t.dataset.id;
    renderBrowser();
  } else if (a === "br-fav") {
    e.stopPropagation();
    var fid = t.dataset.id;
    if (favs[fid]) delete favs[fid]; else favs[fid] = true;
    saveFavs();
    renderBrowser();
  } else if (a === "br-letter") {
    browser.letter = t.dataset.letter;
    browser.shown = 60;
    renderBrowser();
  } else if (a === "br-more") {
    browser.shown += 100;
    renderBrowser();
  }
});
$("nameplate").addEventListener("click", function () { go("roster"); });
$("br-close").addEventListener("click", closeBrowser);
$("br-confirm").addEventListener("click", confirmBrowser);
$("br-clear").addEventListener("click", function () {
  if (browser && browser.kind === "slot") {
    clearSlot(browser.slot);
    toast("Slot cleared — the move went back to unassigned.");
    closeBrowser();
  }
});
$("br-fav-filter").addEventListener("click", function () {
  browser.favOnly = !browser.favOnly;
  browser.shown = 60;
  renderBrowser();
});
document.addEventListener("input", function (e) {
  if (e.target.id === "roster-search") {
    state.rosterSearch = e.target.value;
    render();
    var s = $("roster-search");
    if (s) { s.focus(); s.setSelectionRange(s.value.length, s.value.length); }
  } else if (e.target.id === "br-search") {
    browser.search = e.target.value;
    browser.shown = 60;
    renderBrowser();
  }
});
window.addEventListener("hashchange", function () {
  parseHash();
  if (ROSTER) {
    /* Same id validation as init: a stale/foreign hash id drops back to
       the roster instead of loading the wrong wrestler. */
    if (state.wrestler && !ROSTER.wrestlers.some(function (w) { return w.id === state.wrestler; })) {
      state.wrestler = null; state.view = "roster";
    }
    if (state.rosterSel && !ROSTER.wrestlers.some(function (w) { return w.id === state.rosterSel; })) {
      state.rosterSel = null;
    }
    render();
  }
});

/* Fast first paint: roster.json (64KB) renders the picker immediately;
   library.json loads in the background; each wrestler's slots file loads
   on demand when they're picked (prefetched on select). */
fetch("data/roster.json")
  .then(function (r) { if (!r.ok) throw new Error("HTTP " + r.status); return r.json(); })
  .then(function (d) {
    ROSTER = d;
    ROSTER.categories.forEach(function (c) {
      CAT_BY_ID[c.id] = c;
      (c.slots || []).forEach(function (s) { SLOT_TO_CAT[s] = c.id; });
    });
    parseHash();
    if (state.wrestler && !ROSTER.wrestlers.some(function (w) { return w.id === state.wrestler; })) {
      state.wrestler = null; state.view = "roster";
    }
    /* A bad hash id also poisons rosterSel (parseHash copies w into it) —
       clear it so the default selection applies instead of no selection. */
    if (state.rosterSel && !ROSTER.wrestlers.some(function (w) { return w.id === state.rosterSel; })) {
      state.rosterSel = null;
    }
    if (!state.rosterSel && ROSTER.wrestlers.length) {
      /* Default selection = first wrestler in roster order (letter-sorted
         via sortName, so never a "#" trainee). */
      state.rosterSel = state.wrestler || rosterList()[0].id;
    }
    render();
    return fetch("data/library.json");
  })
  .then(function (r) { if (!r.ok) throw new Error("HTTP " + r.status); return r.json(); })
  .then(function (d) {
    MOVES = d.moves;
    LIB_READY = true;
    Object.keys(MOVES).forEach(function (id) {
      NAME_TO_MOVE[MOVES[id].n.toLowerCase()] = id;
    });
    if (state.view !== "roster") render();
  })
  .catch(function (err) {
    $("content").innerHTML = '<div class="err">The move library didn&rsquo;t load (' +
      esc(err.message) + ").<br>Check that data/roster.json and data/library.json are deployed next to this page, then reload.</div>";
  });
