/* ------------------------------------------------ moveset source switching
   (Mars 2026-11-21 ~17:20, refined ~17:27; contract:
   docs/moves/MOVESET_SWITCHING.md, PR #278). 2K26 moves first for
   WWE/2K persons; characters from other games keep their own game's
   movesets fully; other games' moves are switchable alternatives;
   hand-tooled/procedural moves go LAST as Legacy. Switching is
   allowed at character select, pre-match, and in the editor — never
   mid-match by default (the creator IS the editor surface).
   The priority file (data/moveset_priority_209.json, derived from
   PR #278) decides which source wins per character; the creator's
   per-wrestler slots + pooled library stay the base.
   HONEST LIMIT: the real 2K26 movesets (the 66MB library) are NOT
   in the creator yet, so a 2K26-first view shows the current fill
   with a PENDING flag — the switcher never re-fills toward 2K26
   from the pooled-library filler, which would fake a real 2K26
   moveset. When the real movesets land (k26_landed flips true in
   the priority file), 2K26 re-fills become real. */
/* SWITCHER-CORE-START */
function prioFor(id) {
  return (PRIORITY && PRIORITY.characters && PRIORITY.characters[id]) || null;
}
function sourceLabel(key) {
  return (PRIORITY && PRIORITY.source_labels && PRIORITY.source_labels[key]) || key;
}
/* Short labels for the detail strip + row meta (the chain has to fit
   one line). Full labels live in the source view. */
var SOURCE_SHORT = {
  "2k26": "2K26", "no_mercy": "No Mercy", "wm2k": "WM2K",
  "koc2": "KoC2", "vpw2": "VPW2", "vpw2_koc2": "VPW2+KoC2",
  "tekken3": "Tekken 3", "tekken5_dw": "Tekken 5 DW", "tekken7": "Tekken 7",
  "tekken8": "Tekken 8", "western_heart": "Western Heart", "bannon": "Bannon",
  "mdickie": "Wrestling Empire", "fill": "Current Fill", "procedural": "LEGACY",
};
function sourceShort(key) { return SOURCE_SHORT[key] || key; }
/* Move ids are source-prefixed (koc2_ / vpw2_ / 2k26_ / nm_ / kocred_ /
   wk2_); the prefix IS the move's source. Returns null for an
   unprefixed id (never a real move — defensive only). */
function sourceOfMove(moveId) {
  var p = String(moveId || "").split("_")[0];
  return { "koc2": "koc2", "vpw2": "vpw2", "2k26": "2k26", "nm": "no_mercy",
    "kocred": "kocred", "wk2": "wk2" }[p] || null;
}
/* Rank of a source inside an order array (lower = wins the slot).
   vpw2_koc2 is one tier covering both VPW2 and KoC2 moves. "fill"
   matches nothing (it means "keep the current fill"). Sources not in
   the order at all (pooled-library filler from another game) rank
   below every ordered source but above procedural — real-game moves
   always beat hand-tooled ones. */
function sourceRankIn(src, order) {
  if (src === null || src === undefined) return 999;
  for (var i = 0; i < order.length; i++) {
    var k = order[i];
    if (k === src) return i;
    if (k === "vpw2_koc2" && (src === "vpw2" || src === "koc2")) return i;
  }
  if (src === "procedural") return 900;
  return 500;
}
/* Switchable alternatives: everything after order[0] except
   procedural (Legacy — never offered as a switch) and fill (not a
   real source — it means "the current fill"). */
function switchableAlts(pr) {
  if (!pr || !pr.order) return [];
  return pr.order.slice(1).filter(function (k) { return k !== "procedural" && k !== "fill"; });
}
/* What the player can switch TO right now: every source in the
   order except procedural, fill, and the currently active source
   (switching to the active source is a no-op — it is not offered). */
function offeredSources(id) {
  var pr = prioFor(id);
  if (!pr || pr.class === "unclassified") return [];
  var act = activeSource(id);
  return pr.order.filter(function (k) {
    return k !== "procedural" && k !== "fill" && k !== act;
  });
}
/* The source this wrestler's moveset currently runs on: the player's
   switch (stored in edits) if they switched, else the priority
   file's primary. Null when there is no priority entry. */
function activeSource(id) {
  var pr = prioFor(id);
  if (!pr) return null;
  if (edits[id] && edits[id].source) return edits[id].source;
  return pr.primary;
}
/* Legacy (procedural) moves in this wrestler's pool. Zero today —
   no procedural moves exist in the library yet — but the count is
   computed, never assumed, so it turns real if they ever land. */
function legacyCount(id) {
  var f = WRESTLERS[id];
  if (!f) return 0;
  var n = 0;
  Object.keys(f.slots).forEach(function (s) {
    if (sourceOfMove(f.slots[s]) === "procedural") n++;
  });
  (f.unslotted || []).forEach(function (m) {
    if (sourceOfMove(m) === "procedural") n++;
  });
  return n;
}
/* Re-fill a wrestler's 358 slots from the priority order with
   targetKey first (the contract's fill rule, run on the pool that
   actually exists: the wrestler's own slotted + unslotted moves).
   The PRISTINE file is always the base, so switches are repeatable
   and never compound. Pure computation — nothing is written here.
   Returns {slots, unslotted, changed, kept, changes[]} or null when
   the switch cannot run (no file, no library, unclassified, or the
   target is not in the character's order). Target 2K26 with the
   real moveset not landed returns {restoreBase:true} — the
   2K26-first view IS the base fill, and re-filling toward 2K26
   from pooled filler would fake a real 2K26 moveset. */
function refillPreview(id, targetKey) {
  var pr = prioFor(id);
  var f = WRESTLERS[id];
  if (!pr || !f || !LIB_READY) return null;
  if (pr.class === "unclassified") return null;
  if (pr.order.indexOf(targetKey) < 0) return null;
  if (targetKey === "2k26" && !pr.k26_landed) {
    return { restoreBase: true, slots: Object.assign({}, f.slots),
      unslotted: (f.unslotted || []).slice(),
      changed: 0, kept: Object.keys(f.slots).length, changes: [] };
  }
  var order = [targetKey].concat(pr.order.filter(function (k) { return k !== targetKey; }));
  var slots = Object.assign({}, f.slots);
  var unslotted = (f.unslotted || []).slice();
  var used = {};
  var displaced = [];
  var changes = [];
  var slotNums = Object.keys(slots).map(function (s) { return parseInt(s, 10); })
    .sort(function (a, b) { return a - b; });
  slotNums.forEach(function (s) {
    var cur = slots[String(s)];
    var curRank = sourceRankIn(sourceOfMove(cur), order);
    var cat = SLOT_TO_CAT[s];
    if (cat === undefined) return; /* uncategorized slot: no candidate can match */
    var best = null, bestRank = curRank;
    for (var i = 0; i < unslotted.length; i++) {
      var u = unslotted[i];
      if (used[u]) continue;
      var m = moveOf(u);
      if (!m || m.cat !== cat) continue;
      var r = sourceRankIn(sourceOfMove(u), order);
      if (r < bestRank) { best = u; bestRank = r; if (r === 0) break; }
    }
    if (best) {
      used[best] = true;
      displaced.push(cur);
      changes.push({ slot: s, from: cur, to: best });
      slots[String(s)] = best;
    }
  });
  var newUnslotted = unslotted.filter(function (u) { return !used[u]; }).concat(displaced);
  return { slots: slots, unslotted: newUnslotted, changed: changes.length,
    kept: slotNums.length - changes.length, changes: changes };
}
/* SWITCHER-CORE-END */
/* One-line source order for the roster detail strip, e.g.
   "2K26 ▸ KoC2 ▸ LEGACY". The 2K26-pending flag rides on the end
   for the seven wrestlers with a verified 2K26 moveset whose real
   moveset has not landed in the creator yet. */
function sourceOrderText(id) {
  var pr = prioFor(id);
  if (!pr) return "—";
  var t = pr.order.map(sourceShort).join(" ▸ ");
  if (pr.primary === "2k26" && !pr.k26_landed) t += " · 2K26 PENDING";
  return t;
}
/* ------------------------------------------------ source view (the switcher) */
function renderSource() {
  var w = getWrestler(state.wrestler);
  var pr = prioFor(state.wrestler);
  var act = activeSource(state.wrestler);
  var offered = offeredSources(state.wrestler);
  if (!LIB_READY) {
    return '<div class="fp fp-copy"><div class="sec-title">Moveset Source</div>' +
      '<div class="loading">LOADING MOVES&hellip;</div></div>';
  }
  var h = '<div class="fp fp-copy"><div class="sec-title">Moveset Source</div>' +
    '<div class="sec-sub">CURRENT: ' + esc(sourceLabel(act).toUpperCase()) +
    (act === "2k26" && pr && !pr.k26_landed ? " — REAL MOVESET PENDING" : "") + "</div>";
  h += '<div class="k2-list">';
  offered.forEach(function (k) {
    h += '<button class="k2-row' + (state.sourceSel === k ? " sel" : "") +
      '" data-action="source-pick" data-src="' + esc(k) + '">' +
      '<span class="row-main"><span class="row-name">' + esc(sourceLabel(k)) + "</span>" +
      '<span class="row-sub">SWITCH THE WHOLE MOVESET TO ' + esc(sourceLabel(k).toUpperCase()) + "</span></span>" +
      '<span class="row-meta">SWITCH</span></button>';
  });
  if (!offered.length) {
    h += '<div class="note">No other-game moveset to switch to — ' +
      esc(sourceLabel(act)) + " is this wrestler&rsquo;s only sourced moveset.</div>";
  }
  h += "</div>";
  /* Legacy section, clearly marked and never the default: procedural
     moves sit last in every order and are never offered as a switch. */
  h += '<div class="sec-title" style="margin-top:10px">Legacy</div>' +
    '<div class="note">Hand-tooled / procedural moves — always last, never the ' +
    "default, never mixed with real-game moves. " +
    legacyCount(state.wrestler) + " legacy move" +
    (legacyCount(state.wrestler) === 1 ? "" : "s") + " in this moveset.</div></div>";
  /* Detail panel: what the selected switch does, then CONFIRM.
     Same shape as copy-from's detail panel. */
  var sel = state.sourceSel;
  var pv = state.sourcePreview;
  if (sel && offered.indexOf(sel) >= 0) {
    h += '<div class="fp fp-copy-detail"><div class="detail">' +
      '<div class="detail-name">' + esc(sourceLabel(sel)) + "</div>" +
      '<div class="detail-rows">' +
      '<div class="drow"><span class="dl">SOURCE</span><span class="dv">' +
      esc(sourceLabel(act)) + " &rarr; " + esc(sourceLabel(sel)) + "</span></div>";
    if (pv && pv.restoreBase) {
      h += '<div class="drow"><span class="dl">MOVESET</span><span class="dv">RESTORES THE 2K26-FIRST VIEW</span></div>' +
        '<div class="drow"><span class="dl">NOTE</span><span class="dv">THE REAL 2K26 MOVESET IS STILL PENDING — THIS SHOWS THE CURRENT FILL</span></div>';
    } else if (pv) {
      h += '<div class="drow"><span class="dl">CHANGED</span><span class="dv">' + pv.changed + " SLOTS FROM " +
        esc(sourceLabel(sel).toUpperCase()) + "</span></div>" +
        '<div class="drow"><span class="dl">KEPT</span><span class="dv">' + pv.kept +
        " SLOTS (NO " + esc(sourceLabel(sel).toUpperCase()) + " MOVE FITS)</span></div>";
    } else {
      h += '<div class="drow"><span class="dl">MOVESET</span><span class="dv">LOADING&hellip;</span></div>';
    }
    h += "</div>" +
      '<button class="cta" data-action="source-confirm">' +
      (sel === "2k26" ? "BACK TO WWE 2K26" : "SWITCH TO " + esc(sourceLabel(sel).toUpperCase())) + "</button>" +
      '<div class="note" style="margin-top:6px">Replaces ' + esc(w.name) +
      "&rsquo;s current moveset with the " + esc(sourceLabel(sel)) +
      " moveset — per-slot edits are replaced too. RESET TO DEFAULT in the editor restores the real one.</div></div></div>";
  }
  return h;
}
/* Apply a source switch: the re-filled slots become the working
   moveset (stored in edits, like copy-from), the active source is
   recorded, finishers / signatures / AI are untouched — switching
   re-fills the 358 slots only. */
function applySourceSwitch(targetKey) {
  var id = state.wrestler;
  if (!id || !targetKey) return;
  var pv = refillPreview(id, targetKey);
  if (!pv) { toast("That switch isn't available for this wrestler."); return; }
  var e = ensureEdits(id);
  e.slots = Object.assign({}, pv.slots);
  e.unslotted = (pv.unslotted || []).slice();
  e.source = targetKey;
  saveEdits();
  state.sourceSel = null;
  state.sourcePreview = null;
  toast(pv.restoreBase
    ? "Back to the WWE 2K26 view (real moveset pending)"
    : "Moveset switched to " + sourceLabel(targetKey));
  go("moves", { cat: null, sub: null });
}
