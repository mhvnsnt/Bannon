/* Bannon Moveset Creator — app logic.
   Data: data/moveset-data.json (built by ../build_data.py).
   No build step, no framework. Phone-first. */
"use strict";

var DATA = null;
var NAME_TO_MOVE = {};   // display name -> move id
var SLOT_TO_CAT = {};    // 2K slot -> category id
var CAT_BY_ID = {};

var LS_KEY = "bannon-moveset-v1";
var edits = {};
try { edits = JSON.parse(localStorage.getItem(LS_KEY) || "{}") || {}; } catch (e) { edits = {}; }

var state = {
  wrestler: "masahiro-chono",
  view: "moveset",
  libCat: null,
  libSearch: "",
  libShown: 100,
  wSearch: "",
  expanded: { grapple_front: true },
  detailMove: null,
};
var picker = null; // {kind:'slot'|'fin'|'sig', slot, cat, sigIdx, search, shown}
var pendingPicker = null; // from the hash: picker=slot:12 | picker=fin | picker=sig:0
var ringMode = "bannon"; // 'bannon' or a wrestler id

/* ------------------------------------------------ helpers */
function esc(s) {
  return String(s).replace(/[&<>"']/g, function (c) {
    return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c];
  });
}
function $(id) { return document.getElementById(id); }
function badge(game) {
  var cls = { "VPW2": "vpw2", "KoC2": "koc2", "KoC Red": "kocred", "WK2": "wk2", "2K26": "k26" }[game] || "";
  return '<span class="badge ' + cls + '">' + esc(game) + "</span>";
}
function clipDot(m) { return m.clip ? '<span class="clip-dot" title="Clip-linked">&#9679;</span>' : ""; }
// Display form of a finisher/signature name: KoC2's " > Pin" / " > Cover" is
// a finish notation, not part of the move's name. (Other " > X" suffixes are
// real variant names and stay.)
function dispFin(name) {
  return String(name || "").replace(/ > (Pin|Cover)$/, "");
}
function saveEdits() { try { localStorage.setItem(LS_KEY, JSON.stringify(edits)); } catch (e) {} }

function baseWrestler(id) {
  for (var i = 0; i < DATA.wrestlers.length; i++)
    if (DATA.wrestlers[i].id === id) return DATA.wrestlers[i];
  return DATA.wrestlers[0];
}
function getWrestler(id) {
  var b = baseWrestler(id);
  var e = edits[id];
  if (!e) return {
    id: b.id, name: b.name, promo: b.promo, style: b.style, pan: b.pan,
    slots: Object.assign({}, b.slots), unslotted: (b.unslotted || []).slice(),
    fin: b.fin, sig: (b.sig || []).slice(), spec: b.spec || [],
  };
  return {
    id: b.id, name: b.name, promo: b.promo, style: b.style, pan: b.pan,
    slots: Object.assign({}, e.slots), unslotted: (e.unslotted || []).slice(),
    fin: e.fin, sig: (e.sig || []).slice(), spec: b.spec || [],
  };
}
function ensureEdits(id) {
  if (edits[id]) return edits[id];
  var b = baseWrestler(id);
  edits[id] = {
    slots: Object.assign({}, b.slots),
    unslotted: (b.unslotted || []).slice(),
    fin: b.fin, sig: (b.sig || []).slice(),
  };
  return edits[id];
}
function moveOf(id) { return DATA.moves[id]; }
function wrestlerCount(id) { return Object.keys(getWrestler(id).slots).length; }

/* ------------------------------------------------ hash routing */
function parseHash() {
  var p = new URLSearchParams(location.hash.replace(/^#/, ""));
  if (p.get("w")) state.wrestler = p.get("w");
  if (p.get("v") && ["moveset", "library", "wrestlers"].indexOf(p.get("v")) >= 0)
    state.view = p.get("v");
  if (p.get("c")) state.libCat = p.get("c");
  if (p.get("sec")) state.expanded[p.get("sec")] = true;
  if (p.get("ring")) ringMode = p.get("ring");
  else if (p.get("w")) ringMode = p.get("w");
  var pk = p.get("picker");
  if (pk) {
    if (pk === "fin") pendingPicker = { kind: "fin" };
    else if (pk.indexOf("sig:") === 0) pendingPicker = { kind: "sig", sigIdx: parseInt(pk.slice(4), 10) || 0 };
    else if (pk.indexOf("slot:") === 0) {
      var sn = parseInt(pk.slice(5), 10);
      if (!isNaN(sn) && SLOT_TO_CAT[sn]) pendingPicker = { kind: "slot", slot: sn, cat: SLOT_TO_CAT[sn] };
    }
  }
}
function updateHash() {
  var p = new URLSearchParams();
  p.set("w", state.wrestler);
  p.set("v", state.view);
  if (state.libCat) p.set("c", state.libCat);
  if (ringMode !== state.wrestler) p.set("ring", ringMode);
  try { history.replaceState(null, "", "#" + p.toString()); } catch (e) {}
}

/* ------------------------------------------------ render: shell */
function render() {
  var w = getWrestler(state.wrestler);
  $("hdr-sub").textContent = w.name + "  ·  " + Object.keys(w.slots).length +
    "/358 slots  ·  " + DATA.meta.counts.moves_total.toLocaleString() + " moves in library";
  document.querySelectorAll("#tabs .tab").forEach(function (t) {
    t.classList.toggle("active", t.dataset.view === state.view);
  });
  var c = $("content");
  if (state.view === "moveset") c.innerHTML = renderMoveset(w);
  else if (state.view === "library") c.innerHTML = renderLibrary(w);
  else c.innerHTML = renderWrestlers(w);
  $("ftr").innerHTML =
    DATA.meta.counts.moves_total.toLocaleString() + " moves &middot; " +
    DATA.wrestlers.length + " wrestlers &middot; VPW2 / KoC2 / KoC Red / WK2 / 2K26<br>" +
    "141 slots mapped to categories &mdash; the rest open when 2K26&rsquo;s slot labels land.<br>" +
    "Edits save on this device only. <span style='color:#e8b923'>&#9679;</span> = clip-linked move.";
  updateHash();
  updateRingLabel();
}

function setView(v) {
  state.view = v;
  if (v !== "library") { state.libCat = null; state.detailMove = null; }
  render();
  window.scrollTo(0, 0);
}

/* ------------------------------------------------ wrestlers view */
function renderWrestlers(cur) {
  var q = state.wSearch.trim().toLowerCase();
  var list = DATA.wrestlers.slice().sort(function (a, b) { return a.name.localeCompare(b.name); });
  if (q) list = list.filter(function (w) {
    return w.name.toLowerCase().indexOf(q) >= 0 ||
      (w.promo || "").toLowerCase().indexOf(q) >= 0;
  });
  var h = '<input id="w-search" class="search" type="search" placeholder="Search wrestlers&hellip;" value="' +
    esc(state.wSearch) + '" autocomplete="off">';
  h += '<button class="w-row' + (ringMode === "bannon" ? " current" : "") +
    '" data-action="pick-bannon"><span><span class="w-name">BANNON</span>' +
    '<span class="w-sub" style="display:block">The protagonist &middot; real 3D model in the ring</span></span>' +
    '<span class="w-slots"><b>MODEL</b><br>in ring</span></button>';
  list.forEach(function (b) {
    var n = wrestlerCount(b.id);
    var fin = (edits[b.id] ? edits[b.id].fin : b.fin) || "—";
    h += '<button class="w-row' + (b.id === cur.id ? " current" : "") +
      '" data-action="pick-wrestler" data-id="' + b.id + '"><span><span class="w-name">' +
      esc(b.name) + "</span>" +
      '<span class="w-sub" style="display:block">' + esc(b.promo || b.style || "") +
      (b.pan ? " &middot; Pancrase" : "") + " &middot; Finisher: " + esc(dispFin(fin)) + "</span></span>" +
      '<span class="w-slots"><b>' + n + "</b>/358<br>slots</span></button>";
  });
  if (!list.length) h += '<div class="note">No wrestler matches that search.</div>';
  h += '<div class="note">Picking a wrestler loads THEIR real moveset &mdash; the moves ' +
    "they actually have in VPW2, KoC2 and 2K26, in the real 2K slots. " +
    "Models for the roster are coming; BANNON is the only real model so far.</div>";
  return h;
}

/* ------------------------------------------------ library view */
function movesInCategory(catId) {
  var out = [];
  Object.keys(DATA.moves).forEach(function (id) {
    if (DATA.moves[id].cat === catId) out.push(id);
  });
  out.sort(function (a, b) { return DATA.moves[a].n.localeCompare(DATA.moves[b].n); });
  return out;
}
function renderLibrary(cur) {
  var h = "";
  if (!state.libCat && !state.libSearch) {
    h += '<input id="lib-search" class="search" type="search" placeholder="Search all moves&hellip;" value="" autocomplete="off">';
    h += '<div class="cat-grid">';
    DATA.categories.forEach(function (c) {
      var n = DATA.meta.counts.moves_by_category[c.id] || 0;
      var slots = (c.slots && c.slots.length) ? " &middot; " + c.slots.length + " slots" : "";
      h += '<button class="cat-card" data-action="lib-cat" data-cat="' + c.id + '">' +
        '<div class="cc-name">' + esc(c.label) + "</div>" +
        '<div class="cc-count">' + n.toLocaleString() + " moves" + slots +
        "</div></button>";
    });
    h += "</div>";
    h += '<div class="note">Moves come from every pulled game &mdash; VPW2, KoC2, KoC Red, ' +
      "WK2 and 2K26. Same-named moves are tagged by game (KoC2 Elbow / VPW2 Elbow). " +
      "Gold dot = the move has a real animation clip linked.</div>";
    return h;
  }
  // move list (category, or global search)
  var ids;
  var title;
  if (state.libSearch) {
    var q = state.libSearch.trim().toLowerCase();
    ids = Object.keys(DATA.moves).filter(function (id) {
      return DATA.moves[id].n.toLowerCase().indexOf(q) >= 0;
    }).sort(function (a, b) { return DATA.moves[a].n.localeCompare(DATA.moves[b].n); });
    title = "Search: " + state.libSearch;
  } else {
    ids = movesInCategory(state.libCat);
    title = CAT_BY_ID[state.libCat].label;
  }
  h += '<button class="back-btn" data-action="lib-back">&larr; All categories</button>';
  h += '<div class="sec-head"><h2>' + esc(title) + '</h2><span class="count">' +
    ids.length.toLocaleString() + " moves</span></div>";
  h += '<input id="lib-search" class="search" type="search" placeholder="Search moves&hellip;" value="' +
    esc(state.libSearch) + '" autocomplete="off">';
  var shown = ids.slice(0, state.libShown);
  shown.forEach(function (id) {
    var m = DATA.moves[id];
    h += '<div class="move-row" data-action="move-detail" data-id="' + id + '">' +
      '<span class="move-name">' + esc(m.n) + "</span>" + clipDot(m) + badge(m.g) + "</div>";
    if (state.detailMove === id) h += renderMoveDetail(id, cur);
  });
  if (ids.length > state.libShown) {
    h += '<button class="cat-bar" data-action="lib-more" style="margin-top:10px"><span class="cat-name">Show more</span>' +
      '<span class="cat-meta">' + (ids.length - state.libShown).toLocaleString() + " remaining</span></button>";
  }
  if (!ids.length) h += '<div class="note">No moves match.</div>';
  return h;
}
function renderMoveDetail(id, cur) {
  var m = DATA.moves[id];
  var holders = [];
  DATA.wrestlers.forEach(function (b) {
    var w = getWrestler(b.id);
    var has = Object.keys(w.slots).some(function (s) { return w.slots[s] === id; }) ||
      w.unslotted.indexOf(id) >= 0;
    if (has) holders.push(b.name);
  });
  var cat = CAT_BY_ID[m.cat];
  var emptySlot = null;
  if (cat && cat.slots) {
    for (var i = 0; i < cat.slots.length; i++) {
      if (!cur.slots[String(cat.slots[i])]) { emptySlot = cat.slots[i]; break; }
    }
  }
  var h = '<div class="move-detail"><span class="md-label">SOURCE</span><br>' +
    esc(m.g) + " &middot; " + esc(m.c) + "<br>" +
    '<span class="md-label">CATEGORY</span><br>' + esc(cat ? cat.label : m.cat) + "<br>" +
    '<span class="md-label">ANIMATION</span><br>' +
    (m.clip ? "Clip-linked — a real VPW2 animation exists for this move." :
      "No clip linked yet — KoC2/2K26 clip linkage is the next step.") + "<br>" +
    '<span class="md-label">WRESTLERS WITH THIS MOVE</span><br>' +
    (holders.length ? esc(holders.slice(0, 5).join(", ")) + (holders.length > 5 ? " and " + (holders.length - 5) + " more" : "") : "Nobody yet — it&rsquo;s in the library, waiting to be assigned.") +
    "<br>";
  if (m.cat === "system" || m.cat === "finisher") {
    h += '<button class="assign-btn" disabled>Library-only move — no slot</button>';
  } else if (emptySlot === null) {
    h += '<button class="assign-btn" disabled>' + esc(cur.name) + " — " + esc(cat.label) + " is full</button>";
  } else {
    h += '<button class="assign-btn" data-action="assign-lib" data-id="' + id + '">Assign to ' +
      esc(cur.name) + " (slot " + emptySlot + ")</button>";
  }
  h += "</div>";
  return h;
}

/* ------------------------------------------------ moveset view */
function finSub(name) {
  if (!name) return "Tap to pick a finisher";
  var id = NAME_TO_MOVE[name.toLowerCase()];
  if (!id) return "From " + "their real moveset";
  var m = DATA.moves[id];
  return m.g + " &middot; " + m.c;
}
function renderMoveset(w) {
  var h = '<div class="sec-head"><h2>Finisher &amp; Signatures</h2>' +
    '<button class="reset-btn" data-action="reset-wrestler">Reset moveset</button></div>';
  // finisher
  h += '<div class="card fin-card tappable" data-action="fin"><div class="role">FINISHER</div>' +
    '<div class="fin-name' + (w.fin ? "" : " empty-move") + '">' + esc(w.fin ? dispFin(w.fin) : "No finisher set") + "</div>" +
    '<div class="fin-sub">' + finSub(w.fin) + "</div></div>";
  // signatures
  (w.sig || []).forEach(function (s, i) {
    h += '<div class="card sig-card tappable" data-action="sig" data-idx="' + i + '">' +
      '<div class="role">SIGNATURE ' + (i + 1) + '</div><div class="fin-name">' + esc(dispFin(s)) + "</div>" +
      '<div class="fin-sub">' + finSub(s) + "</div></div>";
  });
  if ((w.sig || []).length < 4) {
    h += '<div class="card sig-card tappable" data-action="sig" data-idx="' + (w.sig || []).length + '">' +
      '<div class="role">SIGNATURE ' + ((w.sig || []).length + 1) + '</div>' +
      '<div class="fin-name empty-move">Add a signature&hellip;</div></div>';
  }
  if (w.spec && w.spec.length) {
    h += '<div class="note" style="margin-top:4px">VPW2 special grapples: ' +
      esc(w.spec.join(" &middot; ")) + "</div>";
  }
  // category sections
  DATA.categories.forEach(function (c) {
    if (!c.slots || !c.slots.length) return;
    var filled = c.slots.filter(function (s) { return !!w.slots[String(s)]; }).length;
    var open = !!state.expanded[c.id];
    h += '<div class="cat-sec"><button class="cat-bar" data-action="toggle-sec" data-cat="' + c.id + '">' +
      '<span><span class="cat-name">' + esc(c.label) + '</span><br>' +
      '<span class="cat-meta">' + filled + "/" + c.slots.length + " slots filled</span></span>" +
      '<span class="chev">' + (open ? "&#9650;" : "&#9660;") + "</span></button>";
    if (open) {
      h += '<div class="cat-body">';
      c.slots.forEach(function (s) {
        var mid = w.slots[String(s)];
        if (mid && DATA.moves[mid]) {
          var m = DATA.moves[mid];
          h += '<div class="slot-row" data-action="slot" data-slot="' + s + '" data-cat="' + c.id + '">' +
            '<span class="slot-num">' + s + "</span>" +
            '<span class="slot-name">' + esc(m.n) + "</span>" + clipDot(m) + badge(m.g) + "</div>";
        } else {
          h += '<div class="slot-row" data-action="slot" data-slot="' + s + '" data-cat="' + c.id + '">' +
            '<span class="slot-num">' + s + '</span><span class="slot-name empty">Empty &mdash; tap to fill</span></div>';
        }
      });
      var avail = (w.unslotted || []).filter(function (id) {
        return DATA.moves[id] && DATA.moves[id].cat === c.id;
      });
      if (avail.length) {
        h += '<div class="avail-head">' + w.name.split(" ")[0] + "&rsquo;s unassigned " +
          esc(c.label.toLowerCase()) + " (" + avail.length + ")</div>";
        avail.forEach(function (id) {
          var m = DATA.moves[id];
          h += '<div class="slot-row" data-action="unslotted-assign" data-id="' + id + '" data-cat="' + c.id + '">' +
            '<span class="slot-num">+</span><span class="slot-name">' + esc(m.n) + "</span>" +
            clipDot(m) + badge(m.g) + "</div>";
        });
      }
      h += "</div>";
    }
    h += "</div>";
  });
  h += '<div class="note">Tap any slot to swap in a different move from that category &mdash; ' +
    "the old move goes back to the unassigned list, and a move already slotted elsewhere swaps places. " +
    "Empty slots stay empty until you fill them; nothing is invented.</div>";
  return h;
}

/* ------------------------------------------------ picker */
function openPicker(p) {
  picker = Object.assign({ search: "", shown: 100 }, p);
  $("picker").classList.remove("hidden");
  $("picker-search").value = "";
  renderPicker();
  $("picker-search").focus();
}
function closePicker() {
  picker = null;
  $("picker").classList.add("hidden");
  render();
}
function renderPicker() {
  if (!picker) return;
  var w = getWrestler(state.wrestler);
  var title, sub, ids, yours = [];
  if (picker.kind === "slot") {
    var cat = CAT_BY_ID[picker.cat];
    title = "Slot " + picker.slot + " — " + cat.label;
    sub = "Tap a move to assign it. The current move swaps back to unassigned.";
    ids = movesInCategory(picker.cat);
    yours = (w.unslotted || []).filter(function (id) {
      return DATA.moves[id] && DATA.moves[id].cat === picker.cat;
    });
  } else if (picker.kind === "fin") {
    title = "Finisher";
    sub = "Pick any move in the library as " + w.name + "'s finisher.";
    ids = Object.keys(DATA.moves).sort(function (a, b) { return DATA.moves[a].n.localeCompare(DATA.moves[b].n); });
  } else {
    title = "Signature " + (picker.sigIdx + 1);
    sub = "Pick any move in the library as a signature.";
    ids = Object.keys(DATA.moves).sort(function (a, b) { return DATA.moves[a].n.localeCompare(DATA.moves[b].n); });
  }
  if (picker.search) {
    var q = picker.search.trim().toLowerCase();
    ids = ids.filter(function (id) { return DATA.moves[id].n.toLowerCase().indexOf(q) >= 0; });
    yours = yours.filter(function (id) { return DATA.moves[id].n.toLowerCase().indexOf(q) >= 0; });
  }
  $("picker-title").textContent = title;
  $("picker-sub").textContent = sub;
  var h = "";
  if (picker.kind === "slot" && w.slots[String(picker.slot)]) {
    h += '<button class="pick-row" data-action="clear-slot"><span class="move-name" style="color:#e5484d">Clear this slot (move goes to unassigned)</span></button>';
  }
  if (yours.length) {
    h += '<div class="pick-sec">' + w.name.split(" ")[0] + "&rsquo;s moves</div>";
    yours.forEach(function (id) {
      var m = DATA.moves[id];
      h += '<button class="pick-row" data-action="pick-move" data-id="' + id + '">' +
        '<span class="move-name">' + esc(m.n) + "</span>" + clipDot(m) + badge(m.g) + "</button>";
    });
  }
  h += '<div class="pick-sec">' + (picker.kind === "slot" ? "Full library — " + CAT_BY_ID[picker.cat].label : "Full library") +
    " (" + ids.length.toLocaleString() + ")</div>";
  var shown = ids.slice(0, picker.shown);
  // skip moves already shown in "yours" to avoid duplicates
  var yourSet = {};
  yours.forEach(function (id) { yourSet[id] = 1; });
  shown.forEach(function (id) {
    if (yourSet[id]) return;
    var m = DATA.moves[id];
    h += '<button class="pick-row" data-action="pick-move" data-id="' + id + '">' +
      '<span class="move-name">' + esc(m.n) + "</span>" + clipDot(m) + badge(m.g) + "</button>";
  });
  if (ids.length > picker.shown) {
    h += '<button class="cat-bar" data-action="picker-more" style="margin-top:10px"><span class="cat-name">Show more</span>' +
      '<span class="cat-meta">' + (ids.length - picker.shown).toLocaleString() + " remaining</span></button>";
  }
  if (!ids.length && !yours.length) h += '<div class="note">No moves match.</div>';
  $("picker-list").innerHTML = h;
}

/* ------------------------------------------------ assignment */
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
function assignToFirstEmpty(catId, moveId) {
  var e = ensureEdits(state.wrestler);
  var cat = CAT_BY_ID[catId];
  for (var i = 0; i < cat.slots.length; i++) {
    var s = String(cat.slots[i]);
    if (!e.slots[s]) { assignSlot(cat.slots[i], moveId); return cat.slots[i]; }
  }
  return null;
}

/* ------------------------------------------------ Three.js ring */
var renderer = null, scene = null, camera = null;
var ringGroup = null, modelGroup = null, bannonModel = null, bannonFailed = false;
var azimuth = 0.5, elevation = 0.32, lastInteract = 0;
var NOROTATE = (location.hash || "").indexOf("norotate=1") >= 0;
var MAT_Y = 0.9; // ring mat height in scene units (tuned from screenshots)

function initThree() {
  var el = $("ring");
  if (!el || typeof THREE === "undefined") return;
  try {
    renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true });
  } catch (e) { return; }
  renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2));
  renderer.setSize(el.clientWidth, el.clientHeight);
  if (THREE.sRGBEncoding) renderer.outputEncoding = THREE.sRGBEncoding;
  el.appendChild(renderer.domElement);
  scene = new THREE.Scene();
  camera = new THREE.PerspectiveCamera(45, el.clientWidth / el.clientHeight, 0.1, 100);
  scene.add(new THREE.AmbientLight(0xffffff, 0.95));
  var key = new THREE.DirectionalLight(0xffffff, 1.15);
  key.position.set(4, 8, 6); scene.add(key);
  var rim = new THREE.DirectionalLight(0xe8b923, 0.55);
  rim.position.set(-6, 4, -4); scene.add(rim);
  var under = new THREE.DirectionalLight(0x8899ff, 0.3);
  under.position.set(0, -4, 4); scene.add(under);
  ringGroup = new THREE.Group(); scene.add(ringGroup);
  modelGroup = new THREE.Group(); scene.add(modelGroup);
  loadRing();
  setRingModel(ringMode);
  var dragging = false, lx = 0, ly = 0;
  renderer.domElement.addEventListener("pointerdown", function (e) {
    dragging = true; lx = e.clientX; ly = e.clientY; lastInteract = Date.now();
  });
  window.addEventListener("pointermove", function (e) {
    if (!dragging) return;
    azimuth -= (e.clientX - lx) * 0.008;
    elevation += (e.clientY - ly) * 0.005;
    elevation = Math.max(0.05, Math.min(1.2, elevation));
    lx = e.clientX; ly = e.clientY; lastInteract = Date.now();
  });
  window.addEventListener("pointerup", function () { dragging = false; lastInteract = Date.now(); });
  window.addEventListener("resize", function () {
    if (!renderer) return;
    renderer.setSize(el.clientWidth, el.clientHeight);
    camera.aspect = el.clientWidth / el.clientHeight;
    camera.updateProjectionMatrix();
  });
  (function animate() {
    requestAnimationFrame(animate);
    if (!NOROTATE && Date.now() - lastInteract > 4000) azimuth += 0.0022;
    var r = 7.0;
    camera.position.set(Math.sin(azimuth) * r, 2.2 + Math.sin(elevation) * 4.5, Math.cos(azimuth) * r);
    camera.lookAt(0, 1.1, 0);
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
  obj.position.y = -box2.min.y; // base at y = 0
}
function loadRing() {
  new THREE.GLTFLoader().load("models/bannon_ring.glb", function (gltf) {
    fitObject(gltf.scene, 7);
    ringGroup.add(gltf.scene);
  }, undefined, function () { buildProceduralRing(); });
}
function buildProceduralRing() {
  var mat = new THREE.MeshStandardMaterial({ color: 0x1a1a22, roughness: 0.9 });
  var trim = new THREE.MeshStandardMaterial({ color: 0xe8b923, roughness: 0.5, metalness: 0.4 });
  var post = new THREE.MeshStandardMaterial({ color: 0x888899, roughness: 0.4, metalness: 0.7 });
  var rope = new THREE.MeshStandardMaterial({ color: 0xcc2222, roughness: 0.6 });
  var apron = new THREE.Mesh(new THREE.BoxGeometry(6.6, 0.7, 6.6), mat);
  apron.position.y = 0.35; ringGroup.add(apron);
  var top = new THREE.Mesh(new THREE.BoxGeometry(6.2, 0.2, 6.2),
    new THREE.MeshStandardMaterial({ color: 0x22222e, roughness: 0.95 }));
  top.position.y = 0.8; ringGroup.add(top);
  var edge = new THREE.Mesh(new THREE.BoxGeometry(6.7, 0.08, 6.7), trim);
  edge.position.y = 0.72; ringGroup.add(edge);
  [[-3, -3], [3, -3], [-3, 3], [3, 3]].forEach(function (p) {
    var postMesh = new THREE.Mesh(new THREE.CylinderGeometry(0.09, 0.09, 1.9, 12), post);
    postMesh.position.set(p[0], 1.85, p[1]); ringGroup.add(postMesh);
  });
  [1.15, 1.6, 2.05].forEach(function (y) {
    [[0, -3, 6, 0], [0, 3, 6, 0], [-3, 0, 0, 6], [3, 0, 0, 6]].forEach(function (r) {
      var len = r[2] || r[3];
      var ropeMesh = new THREE.Mesh(new THREE.CylinderGeometry(0.035, 0.035, len, 8), rope);
      ropeMesh.position.set(r[0], y, r[1]);
      if (r[2]) ropeMesh.rotation.z = Math.PI / 2; else ropeMesh.rotation.x = Math.PI / 2;
      ringGroup.add(ropeMesh);
    });
  });
}
function setRingModel(which) {
  ringMode = which;
  updateRingLabel();
  if (!modelGroup) return;
  while (modelGroup.children.length) modelGroup.remove(modelGroup.children[0]);
  if (which !== "bannon") return; // roster wrestlers: no GLB yet, overlay shows
  if (bannonModel) { modelGroup.add(bannonModel); return; }
  if (bannonFailed) return;
  // BANNON_repaired.glb: no extensions required, so Three r128 loads it.
  // (BANNON_muscular_skinned.glb needs EXT_meshopt_compression + webp,
  // which r128's loader cannot decode.)
  new THREE.GLTFLoader().load("models/BANNON_repaired.glb", function (gltf) {
    fitObject(gltf.scene, 2.3); // heroic scale: reads on a phone screen
    gltf.scene.position.y = MAT_Y;
    // model faces +z in local space, which is toward the default camera
    bannonModel = gltf.scene;
    if (ringMode === "bannon") modelGroup.add(bannonModel);
  }, undefined, function () {
    bannonFailed = true;
    updateRingLabel();
  });
}
function updateRingLabel() {
  var label = $("ring-label"), overlay = $("ring-model-coming"), btn = $("ring-bannon-btn");
  if (!DATA) return;
  if (ringMode === "bannon") {
    label.innerHTML = 'BANNON <small>&middot; real model</small>';
    btn.classList.add("hidden");
    if (bannonFailed) {
      overlay.classList.remove("hidden");
      $("mc-sub").textContent = "BANNON";
      overlay.querySelector(".mc-note").innerHTML = "The model file didn&rsquo;t load.<br>Check the deploy and reload.";
    } else {
      overlay.classList.add("hidden");
    }
  } else {
    var w = baseWrestler(ringMode);
    label.innerHTML = esc(w.name.toUpperCase()) + ' <small>&middot; model coming</small>';
    btn.classList.remove("hidden");
    overlay.classList.remove("hidden");
    $("mc-sub").textContent = w.name;
    overlay.querySelector(".mc-note").innerHTML =
      "No 3D model pulled for this wrestler yet.<br>The ring is ready when it lands.";
  }
}

/* ------------------------------------------------ events + init */
document.addEventListener("click", function (e) {
  var tab = e.target.closest("#tabs .tab");
  if (tab) { setView(tab.dataset.view); return; }
  var t = e.target.closest("[data-action]");
  if (!t) return;
  var a = t.dataset.action;
  if (a === "pick-wrestler") {
    state.wrestler = t.dataset.id;
    setRingModel(t.dataset.id);
    setView("moveset");
  } else if (a === "pick-bannon") {
    setRingModel("bannon");
    render();
  } else if (a === "lib-cat") {
    state.libCat = t.dataset.cat; state.libSearch = ""; state.libShown = 100; state.detailMove = null;
    render();
  } else if (a === "lib-back") {
    state.libCat = null; state.libSearch = ""; state.detailMove = null; render();
  } else if (a === "lib-more") {
    state.libShown += 100; render();
  } else if (a === "picker-more") {
    picker.shown += 100; renderPicker();
  } else if (a === "move-detail") {
    state.detailMove = (state.detailMove === t.dataset.id) ? null : t.dataset.id;
    render();
  } else if (a === "assign-lib") {
    var mid = t.dataset.id;
    var catId = DATA.moves[mid].cat;
    assignToFirstEmpty(catId, mid);
    state.detailMove = null;
    setView("moveset");
  } else if (a === "slot") {
    openPicker({ kind: "slot", slot: parseInt(t.dataset.slot, 10), cat: t.dataset.cat });
  } else if (a === "unslotted-assign") {
    var got = assignToFirstEmpty(t.dataset.cat, t.dataset.id);
    if (got === null) { alert("No empty slot in this category — tap a filled slot to swap."); }
    else render();
  } else if (a === "fin") {
    openPicker({ kind: "fin" });
  } else if (a === "sig") {
    openPicker({ kind: "sig", sigIdx: parseInt(t.dataset.idx, 10) });
  } else if (a === "toggle-sec") {
    state.expanded[t.dataset.cat] = !state.expanded[t.dataset.cat];
    render();
  } else if (a === "reset-wrestler") {
    delete edits[state.wrestler];
    saveEdits();
    render();
  } else if (a === "pick-move") {
    var id = t.dataset.id;
    if (picker.kind === "slot") assignSlot(picker.slot, id);
    else if (picker.kind === "fin") { ensureEdits(state.wrestler).fin = DATA.moves[id].n; saveEdits(); }
    else {
      var ed = ensureEdits(state.wrestler);
      ed.sig[picker.sigIdx] = DATA.moves[id].n;
      saveEdits();
    }
    closePicker();
  } else if (a === "clear-slot") {
    clearSlot(picker.slot);
    closePicker();
  }
});
$("picker-close").addEventListener("click", closePicker);
$("ring-bannon-btn").addEventListener("click", function () { setRingModel("bannon"); });
document.addEventListener("input", function (e) {
  if (e.target.id === "lib-search") {
    state.libSearch = e.target.value;
    state.libShown = 100; state.detailMove = null;
    render();
    var s = $("lib-search"); if (s) { s.focus(); s.setSelectionRange(s.value.length, s.value.length); }
  } else if (e.target.id === "w-search") {
    state.wSearch = e.target.value;
    render();
    var w = $("w-search"); if (w) { w.focus(); w.setSelectionRange(w.value.length, w.value.length); }
  } else if (e.target.id === "picker-search") {
    picker.search = e.target.value;
    picker.shown = 100;
    renderPicker();
  }
});
window.addEventListener("hashchange", function () {
  parseHash();
  if (DATA) { setRingModel(ringMode); render(); }
});

fetch("data/moveset-data.json")
  .then(function (r) { if (!r.ok) throw new Error("HTTP " + r.status); return r.json(); })
  .then(function (d) {
    DATA = d;
    DATA.categories.forEach(function (c) {
      CAT_BY_ID[c.id] = c;
      (c.slots || []).forEach(function (s) { SLOT_TO_CAT[s] = c.id; });
    });
    Object.keys(DATA.moves).forEach(function (id) {
      NAME_TO_MOVE[DATA.moves[id].n.toLowerCase()] = id;
    });
    parseHash();
    if (!DATA.wrestlers.some(function (w) { return w.id === state.wrestler; }))
      state.wrestler = "masahiro-chono";
    if (state.libCat && !CAT_BY_ID[state.libCat]) state.libCat = null;
    render();
    initThree();
    if (pendingPicker) { openPicker(pendingPicker); pendingPicker = null; }
  })
  .catch(function (err) {
    $("hdr-sub").textContent = "Could not load the move library.";
    $("content").innerHTML = '<div class="err">The move library didn&rsquo;t load (' +
      esc(err.message) + ").<br>Check that data/moveset-data.json is deployed next to this page, then reload.</div>";
  });
