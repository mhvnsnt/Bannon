#!/usr/bin/env python3
"""Merge the 2K26-first source switcher into the LIVE app.js
(v9.1 + renders wiring + KoC2 Part B patch). Every edit is anchored
on an exact string that must match exactly once, or the merge aborts
without writing. Run: python3 merge_switcher.py"""
import sys

SRC = "live/app.js"
OUT = "app/app.js"
SECTION = "switcher_section.js"

src = open(SRC, encoding="utf-8").read()
section = open(SECTION, encoding="utf-8").read()

edits = []

# 1. PRIORITY global, next to the other data globals.
edits.append((
    'var NAME_TO_MOVE = {};',
    'var NAME_TO_MOVE = {};\nvar PRIORITY = null;  // {source_labels, characters} from data/moveset_priority_209.json (PR #278)',
))

# 2. State: source selection + computed preview.
edits.append((
    '  comboDir: null,      // selected combo direction (towards|neutral|away)\n};',
    '  comboDir: null,      // selected combo direction (towards|neutral|away)\n  sourceSel: null,     // source key picked in the source view (switcher)\n  sourcePreview: null, // computed re-fill for sourceSel (refillPreview result)\n};',
))

# 3. The switcher section, after copyMovesetFrom, before the combos section.
edits.append((
    '/* ------------------------------------------------ combos data ------------',
    section + '\n/* ------------------------------------------------ combos data ------------',
))

# 4. Detail strip: MOVESET row after the MODEL row.
edits.append((
    """      '<div class="drow"><span class="dl">MODEL</span><span class="dv">' + (KOC2_MODELS[sel.id] ? "KOC2 3D MODEL" : "NO 3D MODEL YET") + "</span></div>" +
      "</div>" +""",
    """      '<div class="drow"><span class="dl">MODEL</span><span class="dv">' + (KOC2_MODELS[sel.id] ? "KOC2 3D MODEL" : "NO 3D MODEL YET") + "</span></div>" +
      (PRIORITY ? '<div class="drow"><span class="dl">MOVESET</span><span class="dv">' + esc(sourceOrderText(sel.id)) + "</span></div>" : "") +
      "</div>" +""",
))

# 5. Moves view: MOVESET SOURCE row after COPY FROM SUPERSTAR.
edits.append((
    """  h += '<button class="k2-row wrap-name" data-action="copyfrom">' +
    '<span class="row-main"><span class="row-name">COPY FROM SUPERSTAR</span></span>' +
    '<span class="row-meta">CLONE</span></button>';
  h += "</div>";""",
    """  h += '<button class="k2-row wrap-name" data-action="copyfrom">' +
    '<span class="row-main"><span class="row-name">COPY FROM SUPERSTAR</span></span>' +
    '<span class="row-meta">CLONE</span></button>';
  /* v9.2: MOVESET SOURCE — the 2K26-first switcher (PR #278). The row
     shows the active source; unclassified characters get no row and
     no switcher (never invent an order for them). */
  var pr5 = prioFor(state.wrestler);
  if (pr5 && pr5.class !== "unclassified") {
    h += '<button class="k2-row wrap-name" data-action="source">' +
      '<span class="row-main"><span class="row-name">MOVESET SOURCE</span></span>' +
      '<span class="row-meta">' + esc(sourceShort(activeSource(state.wrestler))) + "</span></button>";
  }
  h += "</div>";""",
))

# 6. Header subtitle for the source view.
edits.append((
    '  else if (state.view === "copyfrom") sub = "COPY FROM SUPERSTAR";',
    '  else if (state.view === "copyfrom") sub = "COPY FROM SUPERSTAR";\n  else if (state.view === "source") sub = "MOVESET SOURCE";',
))

# 7. Footer for the source view (SELECT confirms, like copyfrom).
edits.append((
    """  } else if (state.view === "copyfrom") {
    h += '<button class="fprompt" data-action="copy-confirm">' + glyph("a", "A") + "SELECT</button>";
    h += '<button class="fprompt" data-action="foot-back">' + glyph("b", "B") + "BACK</button>";""",
    """  } else if (state.view === "copyfrom") {
    h += '<button class="fprompt" data-action="copy-confirm">' + glyph("a", "A") + "SELECT</button>";
    h += '<button class="fprompt" data-action="foot-back">' + glyph("b", "B") + "BACK</button>";
  } else if (state.view === "source") {
    h += '<button class="fprompt" data-action="source-confirm">' + glyph("a", "A") + "SELECT</button>";
    h += '<button class="fprompt" data-action="foot-back">' + glyph("b", "B") + "BACK</button>";""",
))

# 8. render() dispatches the source view.
edits.append((
    '  else if (state.view === "copyfrom") h += renderCopyFrom();',
    '  else if (state.view === "copyfrom") h += renderCopyFrom();\n  else if (state.view === "source") h += renderSource();',
))

# 9. parseHash allows the source view.
edits.append((
    '  if (v && ["roster", "moves", "slots", "finishers", "signatures", "combos", "ai", "copyfrom", "practice-opts", "practice"].indexOf(v) >= 0) state.view = v;',
    '  if (v && ["roster", "moves", "slots", "finishers", "signatures", "combos", "ai", "copyfrom", "source", "practice-opts", "practice"].indexOf(v) >= 0) state.view = v;',
))

# 10. BACK from the source view returns to the moves view.
edits.append((
    '    else if (state.view === "copyfrom" || state.view === "combos" || state.view === "practice-opts") go("moves", { cat: null, sub: null });',
    '    else if (state.view === "copyfrom" || state.view === "source" || state.view === "combos" || state.view === "practice-opts") go("moves", { cat: null, sub: null });',
))

# 11. Click handler: source actions, after copy-confirm.
edits.append((
    """  } else if (a === "copy-confirm") {
    copyMovesetFrom(state.copySel);""",
    """  } else if (a === "copy-confirm") {
    copyMovesetFrom(state.copySel);
  } else if (a === "source") {
    /* Enter the switcher: default-select the first offered
       alternative and compute its preview (LIB-gated — the view
       shows the loading note until the library is here). */
    var off = offeredSources(state.wrestler);
    state.sourceSel = off.length ? off[0] : null;
    state.sourcePreview = state.sourceSel && LIB_READY
      ? refillPreview(state.wrestler, state.sourceSel) : null;
    go("source");
  } else if (a === "source-pick") {
    state.sourceSel = t.dataset.src;
    state.sourcePreview = LIB_READY
      ? refillPreview(state.wrestler, state.sourceSel) : null;
    render();
  } else if (a === "source-confirm") {
    if (!state.sourceSel) { toast("Pick a source to switch to first."); return; }
    if (!LIB_READY) { toast("Moves still loading — one moment."); return; }
    applySourceSwitch(state.sourceSel);""",
))

# 12. Copy-from clears the recorded source switch (a copied moveset
# is not a source switch — the indicator falls back to the primary).
edits.append((
    """    var e = ensureEdits(target);
    e.slots = Object.assign({}, src.slots);
    e.unslotted = (src.unslotted || []).slice();
    e.fin = src.fin;""",
    """    var e = ensureEdits(target);
    e.slots = Object.assign({}, src.slots);
    e.unslotted = (src.unslotted || []).slice();
    delete e.source; /* a copied moveset is not a source switch */
    e.fin = src.fin;""",
))

# 13. Boot: load the priority file (non-fatal, like combos — the
# switcher simply stays hidden if it fails to load).
edits.append((
    """/* v9: combo presets load from data/combos.json (117 2K26 presets from
   MoveSetComboLinkersTable.jsfb). Non-fatal: if the file is missing,
   the combos view shows the loading note and assignment waits. */""",
    """/* v9.2: per-wrestler moveset source priority (PR #278, derived
   209-subset). Non-fatal: if the file is missing, the switcher stays
   hidden and the creator works exactly as before. */
fetch("data/moveset_priority_209.json")
  .then(function (r) { if (!r.ok) throw new Error("HTTP " + r.status); return r.json(); })
  .then(function (d) {
    if (d && d.characters) {
      PRIORITY = d;
      render();
    }
  })
  .catch(function () { /* switcher stays hidden without the priority file */ });

/* v9: combo presets load from data/combos.json (117 2K26 presets from
   MoveSetComboLinkersTable.jsfb). Non-fatal: if the file is missing,
   the combos view shows the loading note and assignment waits. */""",
))

out = src
for i, (old, new) in enumerate(edits, 1):
    n = out.count(old)
    if n != 1:
        print(f"EDIT {i}: anchor matched {n} times (expected 1) — ABORTING")
        print("anchor:", old[:120].replace("\n", "\\n"))
        sys.exit(1)
    out = out.replace(old, new)
    print(f"EDIT {i}: ok")

import os
os.makedirs("app", exist_ok=True)
open(OUT, "w", encoding="utf-8").write(out)
print(f"wrote {OUT}: {len(out)} bytes (was {len(src)})")
