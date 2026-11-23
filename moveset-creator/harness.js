#!/usr/bin/env node
/* Unit harness for the 2K26-first moveset switcher.
   Extracts the SWITCHER-CORE block from the PATCHED app.js (the code
   that ships — not a copy) and runs it against the real data files:
   roster.json, library.json, all 209 wrestler files, the shipped
   moveset_priority_209.json. Usage: node harness.js */
"use strict";
const fs = require("fs");
const path = require("path");
const DIR = path.join(__dirname, "app");
const DATA = path.join(DIR, "data");

let pass = 0, fail = 0;
const results = [];
function check(name, ok, detail) {
  if (ok) { pass++; results.push("PASS  " + name); }
  else { fail++; results.push("FAIL  " + name + (detail ? " — " + detail : "")); }
}

// ---- load real data -------------------------------------------------
const appJs = fs.readFileSync(path.join(DIR, "app.js"), "utf-8");
const roster = JSON.parse(fs.readFileSync(path.join(DATA, "roster.json"), "utf-8"));
const MOVES = JSON.parse(fs.readFileSync(path.join(DATA, "library.json"), "utf-8")).moves;
const PRIORITY = JSON.parse(fs.readFileSync(path.join(DATA, "moveset_priority_209.json"), "utf-8"));
const SLOT_TO_CAT = {};
roster.categories.forEach((c) => (c.slots || []).forEach((s) => { SLOT_TO_CAT[s] = c.id; }));
const WRESTLERS = {};
const wdir = path.join(DATA, "wrestlers");
fs.readdirSync(wdir).filter((f) => f.endsWith(".json")).forEach((f) => {
  const d = JSON.parse(fs.readFileSync(path.join(wdir, f), "utf-8"));
  WRESTLERS[d.id] = d;
});
const LIB_READY = true;
const edits = {};
function moveOf(id) { return MOVES ? MOVES[id] : null; }

// ---- extract + eval the shipped core --------------------------------
const start = appJs.indexOf("/* SWITCHER-CORE-START */");
const end = appJs.indexOf("/* SWITCHER-CORE-END */");
if (start < 0 || end < 0 || end <= start) {
  console.log("FAIL  core markers not found in app.js");
  process.exit(1);
}
const core = appJs.slice(start, end);
// Run the shipped core in a Function whose parameters are the stubs
// (strict-mode eval would not leak the declarations).
const factory = new Function("PRIORITY", "MOVES", "SLOT_TO_CAT", "WRESTLERS",
  "LIB_READY", "edits", "moveOf",
  core + "\nreturn { prioFor, sourceLabel, sourceShort, sourceOfMove, " +
  "sourceRankIn, switchableAlts, offeredSources, activeSource, legacyCount, refillPreview };");
const S = factory(PRIORITY, MOVES, SLOT_TO_CAT, WRESTLERS, LIB_READY, edits, moveOf);
const { prioFor, sourceLabel, sourceShort, sourceOfMove, sourceRankIn,
  switchableAlts, offeredSources, activeSource, legacyCount, refillPreview } = S;

// ---- 1. priority data shape -----------------------------------------
const chars = PRIORITY.characters;
check("priority has all 209 wrestlers", Object.keys(chars).length === 209,
  "got " + Object.keys(chars).length);
check("every roster wrestler has a priority entry",
  roster.wrestlers.every((w) => !!chars[w.id]));
const classes = {};
Object.values(chars).forEach((c) => { classes[c.class] = (classes[c.class] || 0) + 1; });
check("classes are 202 other_game + 7 wwe_2k",
  classes.other_game === 202 && classes.wwe_2k === 7, JSON.stringify(classes));
check("no unclassified / wwe_2k_legacy among the 209",
  !classes.unclassified && !classes.wwe_2k_legacy);
check("every order has procedural last and primary == order[0]",
  Object.values(chars).every((c) => c.order[c.order.length - 1] === "procedural" && c.primary === c.order[0]));
check("no titan / abyss / khali entry in the shipped 209 file",
  !chars.titan && !chars.abyss && !chars.great_khali && !chars.khali);
check("no austin_theory / logan_paul entry merged into the 209 roster",
  !chars.austin_theory && !chars.logan_paul && !chars.theory);

// ---- 2. the 7 wwe_2k characters --------------------------------------
const seven = ["shinsuke-nakamura", "vader", "great-muta", "keiji-mutoh", "akira", "d-lo-brown", "jamal"];
seven.forEach((id) => {
  const p = chars[id];
  check(id + " is wwe_2k, 2K26 first, verified charId, k26 NOT landed",
    p && p.class === "wwe_2k" && p.primary === "2k26" && p.order[0] === "2k26" &&
    Array.isArray(p.char_ids_2k26) && p.char_ids_2k26.length > 0 && p.k26_landed === false,
    JSON.stringify(p));
  check(id + " has exactly 1 switchable alternative",
    switchableAlts(p).length === 1, JSON.stringify(switchableAlts(p)));
  check(id + " offers its own-game alternative (never procedural)",
    offeredSources(id).length === 1 && offeredSources(id)[0] !== "procedural",
    JSON.stringify(offeredSources(id)));
});
check("the other 202 offer NO switchable alternative",
  Object.keys(chars).filter((id) => seven.indexOf(id) < 0)
    .every((id) => switchableAlts(chars[id]).length === 0 && offeredSources(id).length === 0));
check("procedural is never offered as a switch for anyone",
  Object.keys(chars).every((id) => offeredSources(id).indexOf("procedural") < 0));
check("the 44 verified-not-in-2K26 have no 2K26 in their order",
  Object.keys(chars).filter((id) => chars[id].status_2k26 === "not_in_2k26")
    .every((id) => chars[id].order.indexOf("2k26") < 0));
check("the 158 unchecked keep their own-game moveset first (no 2K26 forced)",
  Object.keys(chars).filter((id) => chars[id].status_2k26 === "unchecked")
    .every((id) => chars[id].order[0] !== "2k26" && chars[id].order.indexOf("2k26") < 0));

// ---- 3. re-fill correctness ------------------------------------------
function poolOf(id) {
  const f = WRESTLERS[id];
  return new Set(Object.values(f.slots).concat(f.unslotted || []));
}
function checkRefill(id, target, expectSource) {
  const f = WRESTLERS[id];
  const before = Object.assign({}, f.slots);
  const pv = refillPreview(id, target);
  check(id + " -> " + target + ": preview computed", !!pv && !pv.restoreBase);
  if (!pv || pv.restoreBase) return;
  check(id + " -> " + target + ": slot count preserved (" + Object.keys(pv.slots).length + ")",
    Object.keys(pv.slots).length === Object.keys(before).length);
  const newMoves = Object.values(pv.slots);
  check(id + " -> " + target + ": no duplicate moves in slots",
    new Set(newMoves).size === newMoves.length);
  const pool = poolOf(id);
  check(id + " -> " + target + ": every new move is from this wrestler's own pool",
    newMoves.every((m) => pool.has(m)));
  check(id + " -> " + target + ": changed slots got " + expectSource + " moves, category-matched",
    pv.changes.every((ch) => {
      const src = sourceOfMove(ch.to);
      const okSrc = expectSource === "vpw2_koc2" ? (src === "vpw2" || src === "koc2") : src === expectSource;
      const m = MOVES[ch.to];
      return okSrc && m && SLOT_TO_CAT[ch.slot] === m.cat;
    }), pv.changes.slice(0, 2).map((c) => JSON.stringify(c)).join(" "));
  check(id + " -> " + target + ": changed > 0 (the switch is real)",
    pv.changed > 0, "changed=" + pv.changed);
  check(id + " -> " + target + ": displaced moves return to unslotted (nothing lost)",
    pv.changes.every((ch) => pv.unslotted.indexOf(ch.from) >= 0));
  check(id + " -> " + target + ": slots already on the target source are untouched",
    pv.changes.every((ch) => {
      const s = sourceOfMove(ch.from);
      return expectSource === "vpw2_koc2" ? (s !== "vpw2" && s !== "koc2") : s !== expectSource;
    }));
  const pv2 = refillPreview(id, target);
  check(id + " -> " + target + ": deterministic (same result twice)",
    JSON.stringify(pv.slots) === JSON.stringify(pv2.slots));
  return pv;
}
const nak = checkRefill("shinsuke-nakamura", "koc2", "koc2");
const vad = checkRefill("vader", "vpw2", "vpw2");
const mut = checkRefill("great-muta", "vpw2_koc2", "vpw2_koc2");
const akr = checkRefill("akira", "koc2", "koc2");

// ---- 4. 2K26 honesty --------------------------------------------------
seven.forEach((id) => {
  const pv = refillPreview(id, "2k26");
  check(id + " -> 2k26: restoreBase (no fake 2K26 re-fill)",
    !!pv && pv.restoreBase === true);
  check(id + " -> 2k26: restored slots are byte-identical to the file",
    !!pv && JSON.stringify(pv.slots) === JSON.stringify(WRESTLERS[id].slots));
});

// ---- 5. edge cases ----------------------------------------------------
check("refillPreview refuses an unclassified character (synthetic)",
  (() => {
    PRIORITY.characters.__test_unc = { class: "unclassified", order: ["fill", "procedural"], primary: "fill" };
    WRESTLERS.__test_unc = WRESTLERS["2-trainee"];
    const r = refillPreview("__test_unc", "koc2") === null && offeredSources("__test_unc").length === 0;
    delete PRIORITY.characters.__test_unc; delete WRESTLERS.__test_unc;
    return r;
  })());
check("refillPreview refuses a target not in the character's order",
  refillPreview("shinsuke-nakamura", "no_mercy") === null);
check("refillPreview refuses an unknown wrestler",
  refillPreview("no-such-wrestler", "koc2") === null);
check("legacyCount is 0 everywhere (no procedural moves exist yet)",
  Object.keys(chars).every((id) => legacyCount(id) === 0));
check("sourceOfMove maps every library prefix",
  sourceOfMove("koc2_x") === "koc2" && sourceOfMove("vpw2_x") === "vpw2" &&
  sourceOfMove("2k26_x") === "2k26" && sourceOfMove("nm_x") === "no_mercy" &&
  sourceOfMove("kocred_x") === "kocred" && sourceOfMove("wk2_x") === "wk2" &&
  sourceOfMove("zzz_x") === null);
check("activeSource defaults to primary, follows a recorded switch",
  activeSource("shinsuke-nakamura") === "2k26" &&
  (() => { edits["shinsuke-nakamura"] = { source: "koc2" };
    const r = activeSource("shinsuke-nakamura") === "koc2";
    delete edits["shinsuke-nakamura"]; return r; })());
check("offeredSources after a switch offers the way back (2k26)",
  (() => { edits["shinsuke-nakamura"] = { source: "koc2" };
    const r = JSON.stringify(offeredSources("shinsuke-nakamura")) === JSON.stringify(["2k26"]);
    delete edits["shinsuke-nakamura"]; return r; })());

// ---- report -----------------------------------------------------------
console.log(results.join("\n"));
console.log("\n" + pass + " passed, " + fail + " failed");
if (nak) console.log("Nakamura -> KoC2: " + nak.changed + " re-filled, " + nak.kept + " kept");
if (vad) console.log("Vader -> VPW2: " + vad.changed + " re-filled, " + vad.kept + " kept");
if (mut) console.log("Muta -> VPW2+KoC2: " + mut.changed + " re-filled, " + mut.kept + " kept");
if (akr) console.log("AKIRA -> KoC2: " + akr.changed + " re-filled, " + akr.kept + " kept");
process.exit(fail ? 1 : 0);
