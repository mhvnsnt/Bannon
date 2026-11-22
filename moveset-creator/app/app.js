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
   model beside the info). Only 12 of the 209 have one — VPW2 hidden-25
   renders, resized to 300px in portraits/. Everyone else gets no image.
   These are full-body shots, NOT headshots: they don't crop into clean
   nameplate portraits, so the nameplate keeps the initials tile. */
var PORTRAITS = {
  "akira-taue": 1, "genichiro-tenryu": 1, "hiroyoshi-tenzan": 1,
  "jun-akiyama": 1, "jun-izumida": 1, "kazuo-yamazaki": 1,
  "kenta-kobashi": 1, "masahiro-chono": 1, "mitsuharu-misawa": 1,
  "shinya-hashimoto": 1, "toshiaki-kawada": 1, "vader": 1,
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
var ringMode = "empty"; // 'empty' | 'bannon' — 2K's editor ring is empty by default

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
    $("np-init").textContent = w ? initials(w.name) : "";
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

/* ------------------------------------------------ render dispatch */
/* ring bar: sits in the content flow under the section title — the ring is
   empty by default (2K-faithful), the chip says whose model is coming, and
   SHOW BANNON drops the one real model we have into the ring. */
function ringBar() {
  var w = state.wrestler ? baseWrestler(state.wrestler) : null;
  if (ringMode === "bannon") {
    return '<div class="ring-bar"><span class="rb-chip in-ring">BANNON IN THE RING &mdash; DRAG TO MOVE CAMERA</span>' +
      '<button class="rb-btn" data-action="clear-ring">CLEAR RING</button></div>';
  }
  return '<div class="ring-bar"><span class="rb-chip">' +
    esc(w ? w.name.toUpperCase() : "") + " &mdash; MODEL COMING</span>" +
    '<button class="rb-btn" data-action="show-bannon">SHOW BANNON</button></div>';
}
function render() {
  renderHeader();
  renderFooter();
  syncArenaTop();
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
    h += ringBar();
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
function renderRoster() {
  var list = rosterList();
  if (!state.rosterSel && list.length) state.rosterSel = list[0].id;
  var sel = state.rosterSel ? metaWrestler(state.rosterSel) : null;
  var h = '<div class="sec-title">Select Superstar</div>' +
    '<div class="sec-sub">' + ROSTER.wrestlers.length + ' WRESTLERS &middot; ' +
    ROSTER.meta.counts.slots_filled.toLocaleString() + " SLOTS FILLED</div>" +
    '<div class="sec-sub">' +
    ROSTER.meta.counts.moves_in_movesets.toLocaleString() + " MOVES &middot; " +
    ROSTER.meta.counts.clip_linked_slots.toLocaleString() + " CLIP-LINKED &middot; " +
    ROSTER.meta.counts.moves_total.toLocaleString() + " IN LIBRARY</div>";
  h += '<input id="roster-search" class="search" type="search" placeholder="Search wrestlers&hellip;" value="' +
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
      '<span class="row-sub">' + esc(b.promo || b.style || "") + " &middot; Finisher: " +
      esc(fin ? dispFin(fin) : "not flagged yet") + "</span></span>" +
      '<span class="row-meta"><b>' + n + '</b>/358<br><span class="dim">SLOTS</span></span></button>';
  });
  if (!list.length) h += '<div class="note">No wrestler matches that search.</div>';
  h += "</div>";
  if (sel) {
    var n = sel.slots_n;
    h += '<div class="detail">' +
      (PORTRAITS[sel.id] ? '<img class="detail-model" src="portraits/' + sel.id + '.jpg" alt="">' : "") +
      '<div class="detail-rating">' + n + '<small>/ 358 SLOTS</small></div>' +
      '<div class="detail-name">' + esc(sel.name) + "</div>" +
      '<div class="detail-rows">' +
      '<div class="drow"><span class="dl">PROMOTION</span><span class="dv">' + esc(sel.promo || "—") + "</span></div>" +
      '<div class="drow"><span class="dl">STYLE</span><span class="dv">' + esc(sel.style || "—") + "</span></div>" +
      (sel.height_cm ? '<div class="drow"><span class="dl">HEIGHT</span><span class="dv">' + sel.height_cm + " CM</span></div>" : "") +
      (sel.weight_kg ? '<div class="drow"><span class="dl">WEIGHT</span><span class="dv">' + sel.weight_kg + " KG</span></div>" : "") +
      '<div class="drow"><span class="dl">FINISHER</span><span class="dv">' + esc(sel.fin ? dispFin(sel.fin) : "NO FINISHER FLAGGED YET") + "</span></div>" +
      '<div class="drow"><span class="dl">SIGNATURES</span><span class="dv">' + esc((sel.sig || []).slice(0, 2).map(dispFin).join(" / ") || "—") + "</span></div>" +
      '<div class="drow"><span class="dl">MODEL</span><span class="dv">COMING — NO 3D MODEL PULLED YET</span></div>' +
      "</div>" +
      '<button class="cta" data-action="roster-enter">EDIT MOVE-SET</button></div>';
  }
  h += '<div class="note">Pick a wrestler first — that&rsquo;s how 2K does it. ' +
    "Every wrestler carries their full 2K26 shape — 249 to 276 of 358 slots, " +
    "including the 50 system slots (reversals, ring in and out, rope climbs, " +
    "tag moves, comebacks) — built from their real VPW2, KoC2, No Mercy and " +
    "2K26 moves. Tap their nameplate at the top-right any time to swap to " +
    "someone else.</div>";
  return h;
}

/* ------------------------------------------------ MOVES view (editor home) */
function renderMoves() {
  var w = getWrestler(state.wrestler);
  var h = '<div class="sec-title">Moves</div>' +
    '<div class="sec-sub">' + esc(w.name.toUpperCase()) + " &middot; " +
    Object.keys(w.slots).length + "/358 SLOTS FILLED</div>";
  h += '<div class="k2-list">';
  CATS_2K.forEach(function (c) {
    var f = catFill(w, c);
    var meta = "";
    if (c.kind === "holds") meta = f.filled + " HOLDS";
    else if (f.total) meta = "<b>" + f.filled + "</b>/" + f.total;
    else meta = '<span class="dim">NO MOVES YET</span>';
    h += '<button class="k2-row' + (state.cat === c.id ? " sel" : "") +
      '" data-action="cat" data-cat="' + c.id + '">' +
      '<span class="row-main"><span class="row-name">' + esc(c.label) + "</span></span>" +
      '<span class="row-meta">' + meta + "</span></button>";
    // STANDING sub-panel: 2K's second panel, shown while STANDING is
    // highlighted — wrapped as its own panel block under the row.
    if (c.id === "standing" && state.cat === "standing") {
      h += '<div class="subpanel">';
      c.subs.forEach(function (s) {
        var slots = catSlots(c, s.id);
        var filled = slots.filter(function (x) { return !!w.slots[String(x)]; }).length;
        h += '<button class="k2-row sub' + (state.sub === s.id ? " sel" : "") +
          '" data-action="sub" data-sub="' + s.id + '">' +
          '<span class="row-main"><span class="row-name">' + esc(s.label) + "</span></span>" +
          '<span class="row-meta">' + (slots.length ? "<b>" + filled + "</b>/" + slots.length : '<span class="dim">NO MOVES YET</span>') + "</span></button>";
      });
      h += "</div>";
    }
  });
  h += "</div>";
  h += '<button class="save-bar" data-action="save"><span class="hamb">&#9776;</span>SAVE</button>';
  h += '<div class="note">Edits save on this device as you make them — the SAVE bar ' +
    "confirms it. Empty categories have no moves in the pulled data yet.</div>";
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
  var h = '<div class="sec-title" style="font-size:21px">' + esc(title) + "</div>";
  if (!LIB_READY) {
    h += '<div class="loading">LOADING MOVES&hellip;</div>';
    return h;
  }
  if (!slots.length) {
    h += '<div class="note">No moves in this category yet — nothing has been pulled ' +
      "for it. It fills in as more moves land.</div>";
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
    h += '<div class="sec-title" style="font-size:16px;padding-top:14px">' + esc(w.name.split(" ")[0].toUpperCase()) + "&rsquo;S UNASSIGNED</div>";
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
  return h;
}

/* ------------------------------------------------ finishers + signatures */
function finName(w, fid) {
  if (fid === "inring1") return w.fins.inring1 || w.fin || null;
  return w.fins[fid] || null;
}
function renderFinishers() {
  var w = getWrestler(state.wrestler);
  var h = '<div class="sec-title" style="font-size:21px">Finishers</div>';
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
  h += "</div>";
  h += '<div class="note">Only In Ring Finisher 1 comes from the wrestler&rsquo;s real ' +
    "moveset — the other slots are yours to fill from any move in the library.</div>";
  return h;
}
function renderSignatures() {
  var w = getWrestler(state.wrestler);
  var h = '<div class="sec-title" style="font-size:21px">Signatures</div>';
  h += '<div class="slot-list">';
  for (var i = 0; i < 4; i++) {
    var s = (w.sig || [])[i];
    h += '<button class="slot-card fin-card' + (s ? " sel" : "") +
      '" data-action="sig-slot" data-idx="' + i + '">' +
      '<div class="sc-name' + (s ? "" : " empty") + '">' +
      esc(s ? dispFin(s) : "EMPTY — TAP TO FILL") + "</div>" +
      '<div class="sc-role">SIGNATURE ' + (i + 1) + "</div></button>";
  }
  h += "</div>";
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
  $("br-search").value = "";
  renderBrowser();
}
function closeBrowser() {
  browser = null;
  $("browser").classList.add("hidden");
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
  $("br-count").textContent = ids.length.toLocaleString() + " / " + total.toLocaleString();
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
var ringGroup = null, modelGroup = null, bannonModel = null, bannonFailed = false;
/* 2K's ringside framing (REFERENCE.md §4 + the category-list ref): the
   camera sits LOW and LEVEL outside the ring, near-front, FIXED — never a
   high three-quarter orbit, never auto-rotating. azimuth 0 = dead front;
   elevation 0 = mat level. Drag orbits (2K's CAMERA MOVE); RESET CAMERA
   (the chip on the band) returns here. */
var CAM_HOME = { az: 0.10, el: 0.03, r: 9.5, lookY: 1.95 };
/* 2K's browser framing (REFERENCE.md §6): when a wrestler is in the ring,
   the camera moves in close and low — the wrestler fills the frame, the
   near ropes crossing the shot like 2K's preview. Used while the Bannon
   model is shown. */
var CAM_MODEL = { az: 0.10, el: 0.12, r: 5.8, lookY: 1.90 };
var azimuth = CAM_HOME.az, elevation = CAM_HOME.el, lastInteract = 0;
var MAT_Y = 0.9;

function camHome() { return ringMode === "bannon" ? CAM_MODEL : CAM_HOME; }
function resetCamera() {
  var h = camHome();
  azimuth = h.az; elevation = h.el;
}
/* The preview band sticks under the header — pin its sticky top to the
   header's real height (the header's height varies with its content). */
function syncArenaTop() {
  var h = $("hdr"), a = $("arena");
  if (h && a) a.style.top = h.offsetHeight + "px";
}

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
  if (state.view === "roster") { arena.classList.add("hidden"); return; }
  arena.classList.remove("hidden");
  ensureThree();
  setRingModel(ringMode);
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
  camera = new THREE.PerspectiveCamera(28, el.clientWidth / el.clientHeight, 0.1, 100);
  /* 2K's editor lighting: the ring is bright, the arena is dim. The old
     setup flooded everything at 0.95 ambient — the ring and the void
     were the same brightness. Now the arena sits in the dark and a
     spotlight holds the ring bright. */
  scene.add(new THREE.AmbientLight(0xffffff, 0.5));
  var key = new THREE.DirectionalLight(0xffffff, 1.0);
  key.position.set(4, 8, 6); scene.add(key);
  var rim = new THREE.DirectionalLight(0xe8b923, 0.4);
  rim.position.set(-6, 4, -4); scene.add(rim);
  var under = new THREE.DirectionalLight(0x8899ff, 0.3);
  under.position.set(0, -4, 4); scene.add(under);
  var spot = new THREE.SpotLight(0xffffff, 1.4, 40, 0.45, 0.6, 1);
  spot.position.set(2, 14, 6);
  spot.target.position.set(0, 1, 0);
  scene.add(spot); scene.add(spot.target);
  buildArena();
  ringGroup = new THREE.Group(); scene.add(ringGroup);
  modelGroup = new THREE.Group(); scene.add(modelGroup);
  new THREE.GLTFLoader().load("models/bannon_ring.glb", function (gltf) {
    fitObject(gltf.scene, 7);
    dressRing(gltf.scene);
    ringGroup.add(gltf.scene);
    var l = $("arena-loading");
    if (l) l.classList.add("hidden");
  }, undefined, function () {
    var l = $("arena-loading");
    if (l) l.textContent = "ARENA UNAVAILABLE — RING DIDN'T LOAD";
  });
  setRingModel(ringMode);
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
    camera.updateProjectionMatrix();
    syncArenaTop();
  });
  document.addEventListener("visibilitychange", function () {
    if (!document.hidden && renderer) renderer.render(scene, camera);
  });
  threeReady = true;
  (function animate() {
    requestAnimationFrame(animate);
    if (document.hidden) return;
    /* Fixed 2K framing — no auto-rotate, ever. The camera only moves when
       the user drags it (2K's CAMERA MOVE). Close-up framing while the
       Bannon model is in the ring (2K's browser shot). */
    var h = camHome();
    var r = h.r;
    camera.position.set(Math.sin(azimuth) * r, 1.05 + Math.sin(elevation) * 3.2, Math.cos(azimuth) * r);
    camera.lookAt(0, h.lookY, 0);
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
   white turnbuckle pads, light-blue mat (#9db8d2, 2K's mat colour),
   light posts, and a black apron carrying the BANNON wordmark like 2K's
   apron carries the WWE logo. */
function apronTexture() {
  var cv = document.createElement("canvas");
  cv.width = 1024; cv.height = 256;
  var ctx = cv.getContext("2d");
  ctx.fillStyle = "#050506"; ctx.fillRect(0, 0, 1024, 256);
  ctx.fillStyle = "#ffffff";
  ctx.font = "700 148px Oswald, 'Arial Narrow', sans-serif";
  ctx.textAlign = "center"; ctx.textBaseline = "middle";
  ctx.fillText("BANNON", 512, 134);
  var tex = new THREE.CanvasTexture(cv);
  if (THREE.sRGBEncoding) tex.encoding = THREE.sRGBEncoding;
  tex.anisotropy = 4;
  return tex;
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
    else if (m.name === "mat_canvas") { m.color.set(0x9db8d2); m.roughness = 0.9; }
    else if (m.name === "chrome") { m.color.set(0xe2e2e6); m.roughness = 0.35; m.metalness = 0.6; }
    else if (m.name === "apron_dark") {
      m.color.set(0xffffff); m.map = apronTexture(); m.roughness = 0.85;
    }
    m.needsUpdate = true;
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
  var metal = new THREE.MeshStandardMaterial({ color: 0x2a2a30, roughness: 0.6, metalness: 0.5 });
  // arena floor
  var floor = new THREE.Mesh(new THREE.PlaneGeometry(140, 140), dark);
  floor.rotation.x = -Math.PI / 2; floor.position.y = -0.01;
  scene.add(floor);
  // back wall, far behind the ring
  var wall = new THREE.Mesh(new THREE.PlaneGeometry(70, 22), darker);
  wall.position.set(0, 9, -33);
  scene.add(wall);
  // dim light strips on the back wall, for depth
  var stripMat = new THREE.MeshBasicMaterial({ color: 0x232329 });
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
      new THREE.MeshBasicMaterial({ map: tex, transparent: true, opacity: 0.35, depthWrite: false }));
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
  // foreground seat-backs, just in front of the camera — 2K shows seat
  // backs along the bottom edge of the frame.
  for (x = -6; x <= 6; x += 0.62) seats.push([x, 0.45, 7.5]);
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
  // barricade across the front, low in frame like 2K's
  [0.55, 0.95].forEach(function (y) {
    var rail = new THREE.Mesh(new THREE.BoxGeometry(26, 0.08, 0.08), metal);
    rail.position.set(0, y, 7.2);
    scene.add(rail);
  });
  for (x = -13; x <= 13; x += 2.6) {
    var post = new THREE.Mesh(new THREE.BoxGeometry(0.08, 1.0, 0.08), metal);
    post.position.set(x, 0.5, 7.2);
    scene.add(post);
  }
}
function setRingModel(which) {
  ringMode = which;
  if (!modelGroup) return;
  while (modelGroup.children.length) modelGroup.remove(modelGroup.children[0]);
  if (which !== "bannon") return;
  if (bannonModel) { modelGroup.add(bannonModel); return; }
  if (bannonFailed) return;
  new THREE.GLTFLoader().load("models/BANNON_repaired.glb", function (gltf) {
    fitObject(gltf.scene, 2.3);
    gltf.scene.position.y = MAT_Y;
    bannonModel = gltf.scene;
    if (ringMode === "bannon") modelGroup.add(bannonModel);
  }, undefined, function () { bannonFailed = true; });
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
  } else if (a === "show-bannon") {
    setRingModel("bannon");
    resetCamera();
    render();
  } else if (a === "clear-ring") {
    setRingModel("empty");
    resetCamera();
    render();
  } else if (a === "cam-reset") {
    resetCamera();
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
