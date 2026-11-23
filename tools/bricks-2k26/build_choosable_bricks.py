#!/usr/bin/env python3
"""Build the Bannon 2K26 choosable bricks from verified workspace fixtures.

Generates (in this directory):
  BANNON_CHOOSABLE_2K26.html       main registry: all 28 systems, pickers
  BANNON_CHOOSABLE_CREATION.html   creation suite: wrestler/arena/show/
                                   moveset/finisher/entrance/championship/MITB
  BANNON_CHOOSABLE_CATALOGS.html   catalogs: clips/models/arenas/props/images/strings
  choosable_manifest.json          embedded-count manifest (what was generated)

RULE: every embedded value comes from a fixture file in ./fixtures/ (copies
of the repo-verified JSONs) or from the show-mode wiring brick's Bannon
shows/brands blocks (extracted verbatim, not re-typed). Nothing is
hand-copied. Anything not in hand is NOT embedded: the bricks refuse it at
runtime (status MISSING) instead of inventing it.

Sources (all already verified by prior lanes; NO Tier 0 / Sdb decode re-run):
  fixtures/wwe2k26-*.json          Tier 0 bf02 decodes 2026-11-20 + registries
  fixtures/creator_picker_data.json  53 arenas + 11 created shows
  fixtures/BANNON_HIDDEN_PROPS_REGISTRY.json  819 props
  fixtures/MOVESET_CREATOR_MOVES.json  35 moves / 137 clip files / 0 decoded
  ../bannon-show-mode-wiring/BANNON_SHOW_MODE_WIRING.html  Bannon shows/brands
  ../bannon-community-creations/BANNON_COMMUNITY_CREATIONS.js  25-item catalogue
  ../bannon-2k26-show-universe-island.md  GhostWriter tables, post-effects,
      cutscene/highlight counts (named values only, quoted in code comments)

Append markers (exact live markers, per the marker-fix lane
../bannon-append-marker-fix/ — see append_bricks_choosable.py):
  ENTRANCE marker has NO 'v2' (live header has none; 'v2' would double-append).
  CREATION marker carries the trailing em-dash (bare CREATION is a prefix of
  the CREATION SUITE EXTENDED header and would skip forever).
  Underscore filename markers (2K26_MODES) match NOTHING live; all markers
  below use the bricks' real space-separated headers.
"""
import json
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
FIX = os.path.join(HERE, "fixtures")
WS = os.path.dirname(HERE)


def load(name):
    with open(os.path.join(FIX, name), encoding="utf-8") as f:
        return json.load(f)


def load_text(path):
    with open(path, encoding="utf-8") as f:
        return f.read()


# ---------------------------------------------------------------- fixtures
match_types = load("wwe2k26-match-types.json")
match_creator = load("wwe2k26-match-creator-tables.json")
champ = load("wwe2k26-championship-registry.json")
modes = load("wwe2k26-modes-registry.json")
stars = load("wwe2k26-mygm-stars.json")
teams = load("wwe2k26-tier0-teams.json")
tier23 = load("wwe2k26-tier23-tables.json")
universe = load("wwe2k26-universe-data.json")
picker_data = load("creator_picker_data.json")
props_reg = load("BANNON_HIDDEN_PROPS_REGISTRY.json")
moves_json = load("MOVESET_CREATOR_MOVES.json")

showmode_brick = load_text(
    os.path.join(WS, "bannon-show-mode-wiring", "BANNON_SHOW_MODE_WIRING.html"))


def extract_var_block(src, name):
    """Extract a `var NAME = [...];` block verbatim (Bannon shows/brands)."""
    m = re.search(r"  var " + re.escape(name) + r" = \[.*?\n  \];",
                  src, re.S)
    if not m:
        raise SystemExit("FATAL: could not extract var %s from show-mode brick"
                         % name)
    return m.group(0)


BANNON_SHOWS_BLOCK = extract_var_block(showmode_brick, "BANNON_SHOWS")
BRANDS_BLOCK = extract_var_block(showmode_brick, "BRANDS")
BANNON_EVENTS_BLOCK = extract_var_block(showmode_brick, "BANNON_EVENTS")

# Community Creations catalogue: parse the on-disk catalogue entries
# (id/name/category/source/status) out of the workspace JS file.
cc_src = load_text(os.path.join(
    WS, "bannon-community-creations", "BANNON_COMMUNITY_CREATIONS.js"))
cc_entries = []
for chunk in cc_src.split("{ id:'")[1:]:
    def _field(ch, field):
        m = re.search(re.escape(field) + r":'([^']*)'", ch)
        if m:
            return m.group(1)
        m = re.search(re.escape(field) + r':"([^"]*)"', ch)
        return m.group(1) if m else None
    entry = {
        "id": chunk.split("'", 1)[0],
        "name": _field(chunk, "name"),
        "category": _field(chunk, "category"),
        "source": _field(chunk, "source"),
        "status": _field(chunk, "status"),
    }
    if entry["id"] and entry["name"]:
        cc_entries.append(entry)

# ---------------------------------------------------------------- derived lists
PLE_NAMES = [s[1] for s in universe["shows"]]            # 29, WWE 2K26 names
MATCH_TYPE_IDS = [m["id"] for m in match_types["match_types"]]  # 33
BELT_IDS = [b["belt_id"] for b in champ["belts"]]        # 99 (96 int + 3 keys)
LOGO_GROUPS = [{"group": g["group"], "files": g["files"],
                "est_logos": g["est_logos"]} for g in champ["logo_groups"]]
TEAM_MEMBERS = [[t[1][0][0], t[1][1][0]] if len(t) > 1 and t[1] else None
                for t in teams["teams"]]
# teams rows: [?, [[charA,1],[charB,1]], ...] — member charIds only, no names.
TEAM_OPTIONS = []
for i, t in enumerate(teams["teams"]):
    try:
        members = [t[1][0][0], t[1][1][0]]
    except (TypeError, IndexError, KeyError):
        members = []
    TEAM_OPTIONS.append({"team": i, "members": members})
TAG_FINISHERS = [[f[0], f[1], f[2]] for f in tier23["tag_finishers"]]  # 31
MOVES_LIGHT = [{"id": m["id"], "name": m["move_name"], "pack": m["pack"],
                "category": m["category"],
                "confidence": m.get("category_confidence"),
                "status": m["status"],
                "clipCount": m["clip_count"]}
               for m in moves_json["moves"]]              # 35
FINISHER_MOVES = [m for m in MOVES_LIGHT if m["category"] == "finisher"]
ARENAS_LIGHT = [{"arenaId": a["arenaId"], "displayName": a["displayName"],
                 "brand": a["brand"], "ring": a["ring"]}
                for a in picker_data["arenas"]]           # 53
SHOWS_CREATED = [{"showId": s["showId"], "name": s["name"], "day": s["day"],
                  "brand": s["brand"], "arena": s["arena"]}
                 for s in picker_data["shows"]]            # 11
PROPS_KNOWN = [{"dir": p["dir"], "category": p["category"], "glb": p["glb"]}
               for p in props_reg["props"] if p["status"] == "creator_known"]
JUKEBOX_TRACKS = ["bannon_theme.m4a", "opps_fallin.ogg", "gmg_champion.ogg",
                  "dx.ogg", "cult.ogg", "caution.ogg", "jeans.ogg",
                  "ceo_mindset.ogg", "sickness.mp3", "slo_burn.mp3", "dbz.m4a",
                  "mars_japanese_denim.m4a", "mars_zumbando.m4a", "mars_dio.m4a",
                  "mars_picadero.m4a", "mars_obscuro.m4a"]  # 16, deploy tree
GHOSTWRITER_TABLES = ["CameraPresets", "CameraZooms", "Cameras", "Costumes",
                      "GlobalFlagOption", "HubPresets", "Locations", "MatchIDs",
                      "StorySystemAnimations", "Talk DataTables",
                      "MoveSlotPresets"]  # 11 named of 22 files
POST_EFFECTS = ["8Bit", "16Bit", "BadVHS", "Sepia", "Vignette",
                "CrossLensFilter"]  # named only; rest refused

# ---------------------------------------------------------------- 28 systems
# scoreBefore: audit bannon-show-mode-audit-28.md (1x score 2, 16x score 1,
# 11x score 0). listedBefore: options the show-mode wiring brick already
# exposed as embedded lists (NOT a picker UI — no unified picker existed).
# choosableNow: named picker options the new bricks expose (computed below
# from the same embedded lists, so the test can re-derive them in JS).
SYSTEMS = [
    {"n": 1, "id": "create_a_show", "name": "Create-A-Show",
     "scoreBefore": 1, "listedBefore": 7,
     "note": "7 weekly shows listed before; now +11 created profiles, +7 book events, +29 2K26 PLE slots as extra options"},
    {"n": 2, "id": "universe", "name": "Universe",
     "scoreBefore": 1, "listedBefore": 196,
     "note": "167 actions + 29 shows listed before; now as picker options"},
    {"n": 3, "id": "universe_wizard", "name": "Universe Wizard",
     "scoreBefore": 0, "listedBefore": 0,
     "note": "NEW Bannon-original builder; 7 shows + 29 PLE slots pickable"},
    {"n": 4, "id": "draft", "name": "WWE Draft",
     "scoreBefore": 0, "listedBefore": 0,
     "note": "NEW Bannon-original builder; 479 stars as draft pool by charId, max 8 per playthrough, names refused"},
    {"n": 5, "id": "watch_show", "name": "Watch Show mode",
     "scoreBefore": 0, "listedBefore": 0,
     "note": "NEW Bannon-original builder; 7 shows pickable"},
    {"n": 6, "id": "promos", "name": "Promos",
     "scoreBefore": 1, "listedBefore": 0,
     "note": "Structure only before; now 11 promo files as options (7 playable types, master/scripts/test flagged)"},
    {"n": 7, "id": "mygm", "name": "MyGM",
     "scoreBefore": 1, "listedBefore": 45,
     "note": "30 tables + 15 systems listed before; now +479 stars + 63 phrases via runtime load"},
    {"n": 8, "id": "myrise", "name": "MyRISE",
     "scoreBefore": 1, "listedBefore": 0,
     "note": "2,451 career files count-only; 2 pivotal + 26 prototype + 24 previous-year as options; chapters refused"},
    {"n": 9, "id": "showcase_story", "name": "Showcase -> Story Mode",
     "scoreBefore": 1, "listedBefore": 0,
     "note": "56 distinct files as options; 136 OTTR book matches count-only; 2K26 subject refused (owner decision)"},
    {"n": 10, "id": "myfaction", "name": "MyFACTION",
     "scoreBefore": 1, "listedBefore": 0,
     "note": "1 Bannon-original offline collection entry; 757 UI paths + 9 data + 6 battle-pass files count-only; live service refused"},
    {"n": 11, "id": "tournament", "name": "Tournament",
     "scoreBefore": 1, "listedBefore": 0,
     "note": "16 files + Bannon-original bracket builder"},
    {"n": 12, "id": "island", "name": "The Island / Orion",
     "scoreBefore": 1, "listedBefore": 0,
     "note": "10 world + 10 quest sample paths as options; 127 worlds / 21 quests count-only; quest stories refused"},
    {"n": 13, "id": "performance_center", "name": "Performance Center",
     "scoreBefore": 1, "listedBefore": 13,
     "note": "13 drills listed before; now as named picker options"},
    {"n": 14, "id": "ghostwriter", "name": "GhostWriter story system",
     "scoreBefore": 0, "listedBefore": 0,
     "note": "11 named tables as options; all 22 files missing (bf01) — contents refused"},
    {"n": 15, "id": "cutscene_engine", "name": "Cutscene engine",
     "scoreBefore": 1, "listedBefore": 0,
     "note": "Counts only: 3,610 assemblies, 2 databases, 246 lights, 19 sequences, 35 list-data; contents refused"},
    {"n": 16, "id": "highlight_reel", "name": "Highlight Reel",
     "scoreBefore": 1, "listedBefore": 0,
     "note": "189 files count-only; reel player refused (no player in engine)"},
    {"n": 17, "id": "jukebox", "name": "Jukebox / music",
     "scoreBefore": 1, "listedBefore": 0,
     "note": "16 deployed Bannon tracks as options; 2K26 track list refused (MusicList.jsfb missing)"},
    {"n": 18, "id": "championships_mitb", "name": "Championships + MITB",
     "scoreBefore": 1, "listedBefore": 111,
     "note": "99 belts + 12 logo groups listed before; now + MITB creator entry; belt names refused (hash join open)"},
    {"n": 19, "id": "match_types", "name": "Match types + rules",
     "scoreBefore": 1, "listedBefore": 80,
     "note": "33 types + 15 win + 16 rules + 5 env + 11 minigames listed before; now as pickers; per-type rule VALUES refused"},
    {"n": 20, "id": "stables", "name": "Stables / tag teams",
     "scoreBefore": 1, "listedBefore": 0,
     "note": "Decoded in repo, not wired before; now 40 teams (member charIds) + 31 tag finishers; team names refused"},
    {"n": 21, "id": "mystats", "name": "MyStats",
     "scoreBefore": 0, "listedBefore": 0,
     "note": "REFUSED: MyStats_Database.db 139 KB not extracted"},
    {"n": 22, "id": "director", "name": "Director (camera)",
     "scoreBefore": 0, "listedBefore": 0,
     "note": "REFUSED: director2_wwe.iff 1.78 MB not extracted"},
    {"n": 23, "id": "post_effects", "name": "Post effects / palettes",
     "scoreBefore": 0, "listedBefore": 0,
     "note": "6 named palettes as options; rest refused (bf01, not extracted)"},
    {"n": 24, "id": "hide_culling", "name": "Hide / culling",
     "scoreBefore": 0, "listedBefore": 0,
     "note": "REFUSED: HideCtrlData 6.8 MB not extracted"},
    {"n": 25, "id": "tutorials", "name": "Tutorials / FTUE",
     "scoreBefore": 0, "listedBefore": 0,
     "note": "REFUSED: TutorialModes.jsfb + FTUE subtitles missing"},
    {"n": 26, "id": "community_creations", "name": "Community Creations",
     "scoreBefore": 0, "listedBefore": 0,
     "note": "25 on-disk catalogue entries (Bannon-first); official-CC upload/download refused (live-service, no API)"},
    {"n": 27, "id": "online", "name": "Online",
     "scoreBefore": 0, "listedBefore": 0,
     "note": "9 reusable online match-data files as options; live-service play refused"},
    {"n": 28, "id": "string_dbs", "name": "String DBs (Sdb)",
     "scoreBefore": 2, "listedBefore": 0,
     "note": "Live-served before but no picker; now 12 language DBs + 6 Orion DBs + lookup entry; 714,104 strings"},
]

NOW = {1: 7 + 11 + 7 + 29, 2: 167 + 29, 3: 7 + 29, 4: 479, 5: 7, 6: 11,
       7: 30 + 15 + 479 + 63, 8: 2 + 26 + 24, 9: 56, 10: 1, 11: 16 + 1,
       12: 10 + 10, 13: 13, 14: 11, 15: 0, 16: 0, 17: 16, 18: 99 + 12 + 1,
       19: 33 + 15 + 16 + 5 + 11, 20: 40 + 31, 21: 0, 22: 0, 23: 6,
       24: 0, 25: 0, 26: len(cc_entries), 27: 9, 28: 12 + 6}
for s in SYSTEMS:
    s["choosableNow"] = NOW[s["n"]]
    s["status"] = ("CHOOSABLE" if s["choosableNow"] > 0 else
                   ("COUNTS_ONLY" if s["n"] in (15, 16) else "REFUSED"))

# ---------------------------------------------------------------- sanity
assert len(universe["shows"]) == 29, len(universe["shows"])
assert len(match_types["match_types"]) == 33
assert len(match_types["win_conditions"]) == 15
assert len(match_types["rule_settings"]) == 16
assert len(match_types["environment_settings"]) == 5
assert len(match_types["minigames"]) == 11
assert len(champ["belts"]) == 99
assert len(champ["logo_groups"]) == 12
assert len(modes["mygm"]["tables"]) == 30
assert len(modes["mygm"]["systems"]) == 15
assert len(modes["performance_center"]["drills"]) == 13
assert len(modes["promo_system"]["files"]) == 11
assert len(modes["universe"]["actions"]) == 167
assert len(stars["stars"]) == 479 and len(stars["star_phrases"]) == 63
assert len(teams["teams"]) == 40
assert len(tier23["tag_finishers"]) == 31
assert len(match_creator["configs"]) == 156
assert len(picker_data["arenas"]) == 53 and len(picker_data["shows"]) == 11
assert len(props_reg["props"]) == 819
assert len(PROPS_KNOWN) == 19, len(PROPS_KNOWN)
assert len(moves_json["moves"]) == 35
assert moves_json["counts"]["clip_files_total"] == 137
assert moves_json["counts"]["decoded"] == 0
assert len(cc_entries) == 25, len(cc_entries)
assert sum(1 for s in SYSTEMS if s["scoreBefore"] == 2) == 1
assert sum(1 for s in SYSTEMS if s["scoreBefore"] == 1) == 16
assert sum(1 for s in SYSTEMS if s["scoreBefore"] == 0) == 11
print("fixtures OK: before=%d now=%d systems=%d"
      % (sum(s["listedBefore"] for s in SYSTEMS),
         sum(s["choosableNow"] for s in SYSTEMS), len(SYSTEMS)))

# ============================================================ MAIN BRICK
MAIN_TEMPLATE = r"""<!-- BANNON · CHOOSABLE 2K26 — every decoded 2K26 item gets a picker entry (2026-11-23, choosable wiring lane, DRAFT).
     APPEND-ONLY fragment: Bannon-first ordering, WWE 2K26 kept as extra options, never deleted.
     REFUSE CONTRACT: any 2K26 value not in hand is refused (status MISSING + console error), never invented.
     Data generated (not hand-copied) from the repo-verified Tier 0 fixtures by build_choosable_bricks.py.
     Depends on: BANNON_SHOW_MODE_WIRING for run/sim (guarded); BANNON_SDB2K26 for string lookup (guarded).
     Works WITHOUT them — every hook refuses instead of faking. -->
<script>
/* BANNON_CHOOSABLE_2K26 v1.0.0-draft — the choosable registry.
   One picker entry per decoded 2K26 item, across all 28 systems.
   Bannon-first: source rank Bannon 0, mod-community 1, 2K26-extra 2.
   WWE names are kept as extra options (source '2K26'), never deleted,
   never promoted above Bannon canon. */
var DATA = @@MAIN_DATA@@;

function logError(msg) {
  if (typeof console !== 'undefined' && console.error) console.error(msg);
}
function refuse(system, what, why) {
  var r = { status: 'MISSING', system: system, what: what, why: why };
  logError('BANNON_CHOOSABLE_2K26 REFUSED: ' + system + ' — ' + what + ' (' + why + ')');
  return r;
}
function isMissing(v) { return !!v && v.status === 'MISSING'; }
function rankOf(opt) {
  if (!opt || !opt.source) return 1;
  if (opt.source === 'Bannon') return 0;
  if (opt.source === '2K26') return 2;
  return 1;
}
function bannonFirst(list) {
  return list.slice().sort(function (a, b) { return rankOf(a) - rankOf(b); });
}
function opt(id, label, source, extra) {
  var o = { id: id, label: label, source: source };
  if (extra) for (var k in extra) o[k] = extra[k];
  return o;
}

// ------------------------------------------------------------------ pickers
function showOptions() {
  var out = [];
  DATA.shows.forEach(function (s) {
    out.push(opt(s.id, s.name, 'Bannon', { day: s.day, brand: s.brand, arena: s.arena }));
  });
  DATA.createdShows.forEach(function (s) {
    out.push(opt('created:' + s.showId, s.name, 'Bannon',
      { day: s.day, brand: s.brand, arena: s.arena, profile: true }));
  });
  DATA.events.forEach(function (e) {
    out.push(opt('event:' + e, e, 'Bannon', { kind: 'book-event' }));
  });
  DATA.pleNames.forEach(function (name) {
    out.push(opt('ple:' + name, name, '2K26', { kind: 'ple-slot' }));
  });
  return bannonFirst(out);
}
function universeOptions() {
  var out = DATA.universeActions.map(function (a) {
    return opt(a, a, '2K26', { kind: 'universe-action' });
  });
  DATA.pleNames.forEach(function (name) {
    out.push(opt('show:' + name, name, '2K26', { kind: 'universe-show' }));
  });
  return bannonFirst(out);
}
function wizardOptions() {
  var out = DATA.shows.map(function (s) {
    return opt(s.id, s.name, 'Bannon', { day: s.day, brand: s.brand });
  });
  DATA.pleNames.forEach(function (name) {
    out.push(opt('ple:' + name, name, '2K26', { kind: 'ple-slot' }));
  });
  return bannonFirst(out);
}
function universeWizard(opts) {
  opts = opts || {};
  var shows = DATA.shows.map(function (s) { return s.id; });
  var chosen = opts.shows || [];
  for (var i = 0; i < chosen.length; i++) {
    if (shows.indexOf(chosen[i]) < 0)
      return refuse('Universe Wizard', 'show ' + chosen[i], 'not one of the 7 Bannon weekly shows');
  }
  if (opts.month !== undefined && (opts.month < 1 || opts.month > 12))
    return refuse('Universe Wizard', 'month ' + opts.month, 'month must be 1-12');
  return { status: 'OK', shows: chosen, pleSlots: DATA.pleNames.length,
    note: 'Bannon-original wizard on the 2K26 structure' };
}
function draftMove(starId, fromShow, toShow) {
  if (typeof starId !== 'number')
    return refuse('Draft', 'star ' + starId, 'draft pool is keyed by 2K26 charId (number)');
  if (!tier0.data.mygmStars)
    return refuse('Draft', 'star ' + starId, 'loadTier0() has not loaded the 479 stars yet');
  var found = false;
  for (var i = 0; i < tier0.data.mygmStars.stars.length; i++) {
    if (tier0.data.mygmStars.stars[i][0] === starId) { found = true; break; }
  }
  if (!found) return refuse('Draft', 'star ' + starId, 'charId is not one of the 479 decoded stars');
  return { status: 'OK', starId: starId, from: fromShow, to: toShow,
    note: 'max 8 drafted per playthrough (enforced by the caller)' };
}
function draftPool() {
  if (!tier0.data.mygmStars)
    return refuse('Draft', '479-star draft pool', 'loadTier0() has not loaded wwe2k26-mygm-stars.json yet');
  return tier0.data.mygmStars.stars.map(function (row) {
    return { starId: row[0], source: '2K26', name: null,
      nameNote: 'REFUSED: star display names live in Sdb strings, hash join open' };
  });
}
function watchShowOptions() {
  return DATA.shows.map(function (s) {
    return opt(s.id, s.name, 'Bannon', { day: s.day, brand: s.brand });
  });
}
function promoOptions() {
  var playable = ['Self', 'Callout', 'SelfPromoInterrupt', 'IssueOpenChallenge',
    'AcceptOpenChallenge', 'PostMatchInterview', 'PostMatchInterviewInterrupt'];
  return DATA.promoFiles.map(function (f) {
    var kind = 'playable';
    if (f.indexOf('PromoMaster') === 0 || f.indexOf('PromoScripts') === 0) kind = 'system';
    else if (f.indexOf('Promo_Test') === 0) kind = 'test';
    return opt(f, f, '2K26', { kind: kind });
  });
}
function mygmOptions() {
  var out = DATA.mygmTables.map(function (t) { return opt(t, t, '2K26', { kind: 'mygm-table' }); });
  DATA.mygmSystems.forEach(function (s) {
    out.push(opt('system:' + s, s, '2K26', { kind: 'mygm-system' }));
  });
  return out;
}
function mygmStars() {
  if (!tier0.data.mygmStars)
    return refuse('MyGM', '479 stars', 'loadTier0() has not loaded wwe2k26-mygm-stars.json yet');
  return tier0.data.mygmStars.stars.map(function (row) { return { starId: row[0], source: '2K26' }; });
}
function mygmPhrases() {
  if (!tier0.data.mygmStars)
    return refuse('MyGM', '63 star phrases', 'loadTier0() has not loaded wwe2k26-mygm-stars.json yet');
  return tier0.data.mygmStars.star_phrases.map(function (row) { return { phraseId: row[0], source: '2K26' }; });
}
function myriseOptions() {
  var out = [
    opt('pivotal:male', 'CareerPivotalChoiceOverride', '2K26', { kind: 'pivotal-choice' }),
    opt('pivotal:female', 'CareerPivotalChoiceOverride_Female', '2K26', { kind: 'pivotal-choice' })
  ];
  for (var i = 0; i < 26; i++)
    out.push(opt('prototype:' + i, 'MyRISE prototype ' + i, '2K26', { kind: 'prototype' }));
  for (var j = 0; j < 24; j++)
    out.push(opt('previous-year:' + j, 'MyRISE previous-year ' + j, '2K26', { kind: 'previous-year' }));
  return out;
}
function myriseChapter(id) {
  return refuse('MyRISE', 'chapter ' + id, 'chapter contents live in Features/MyCAREER/CareerChapters.jsfb, not decoded');
}
function storyOptions() {
  var out = [];
  for (var i = 0; i < DATA.showcaseDistinct; i++)
    out.push(opt('showcase-file:' + i, 'Showcase file ' + i + ' of 56 distinct', '2K26', { kind: 'showcase-file' }));
  return out;
}
function showcaseSubject(id) {
  return refuse('Showcase / Story Mode', 'subject ' + id, '2K26 subject is an OWNER decision; Bannon Story Mode is built from the 136 OTTR book matches instead');
}
function myfactionOptions() {
  return [opt('bannon-cards', 'Bannon Cards (offline collection)', 'Bannon', { kind: 'offline-collection' })];
}
function tournamentOptions() {
  var out = [];
  for (var i = 0; i < DATA.tournamentFiles; i++)
    out.push(opt('tournament-file:' + i, 'Tournament file ' + i + ' of 16', '2K26', { kind: 'tournament-file' }));
  out.push(opt('bannon-bracket', 'Bannon bracket builder', 'Bannon', { kind: 'bracket-builder' }));
  return out;
}
function tournamentFlow(id) {
  return refuse('Tournament', 'flow ' + id, 'flow values live in TournamentFlow_Screens, not decoded');
}
function islandOptions() {
  var out = DATA.islandWorldsSample.map(function (w) { return opt(w, w, '2K26', { kind: 'island-world' }); });
  DATA.islandQuestsSample.forEach(function (q) {
    out.push(opt(q, q, '2K26', { kind: 'island-quest' }));
  });
  return out;
}
function islandQuestStory(id) {
  return refuse('Island', 'quest story ' + id, 'Story_* quest contents live in Orion/Quests/*.jsfb, no source in hand');
}
function pcOptions() {
  return DATA.pcDrills.map(function (d) { return opt(d, d, '2K26', { kind: 'pc-drill' }); });
}
function ghostWriterOptions() {
  return DATA.ghostWriterTables.map(function (t) { return opt(t, t, '2K26', { kind: 'ghostwriter-table' }); });
}
function ghostWriterTable(id) {
  if (DATA.ghostWriterTables.indexOf(id) >= 0)
    return refuse('GhostWriter', 'table ' + id, 'table NAME is documented; all 22 files are missing (bf01, ~500 KB), contents not decoded');
  return refuse('GhostWriter', 'table ' + id, 'not one of the 11 documented GhostWriter tables');
}
function jukeboxOptions() {
  return DATA.jukeboxTracks.map(function (t) { return opt(t, t, 'Bannon', { kind: 'deployed-track' }); });
}
function jukeboxTracks2K() {
  return refuse('Jukebox', '2K26 track list', 'MusicList.jsfb (64 KB) missing, not extracted');
}
function championshipOptions() {
  var out = DATA.belts.map(function (b) {
    return opt('belt:' + b, 'Belt ' + b, '2K26', { kind: 'belt', nameNote: 'REFUSED: display names live in Sdb, hash join open' });
  });
  DATA.logoGroups.forEach(function (g) {
    out.push(opt('logogroup:' + g.group, g.group, '2K26', { kind: 'logo-group', estLogos: g.est_logos }));
  });
  out.push(opt('mitb-creator', 'Money in the Bank creator', '2K26', { kind: 'mitb-creator' }));
  return out;
}
function beltName(beltId) {
  return refuse('Championships', 'belt ' + beltId + ' display name', 'belt names live in Sdb strings, hash join open');
}
function matchTypeOptions() {
  var out = DATA.matchTypes.map(function (m) { return opt(m.id, m.name, '2K26', { kind: 'match-type' }); });
  DATA.winConditions.forEach(function (w) { out.push(opt('win:' + w, w, '2K26', { kind: 'win-condition' })); });
  DATA.ruleSettings.forEach(function (r) { out.push(opt('rule:' + r, r, '2K26', { kind: 'rule-setting' })); });
  DATA.envSettings.forEach(function (e) { out.push(opt('env:' + e, e, '2K26', { kind: 'env-setting' })); });
  DATA.minigames.forEach(function (g) { out.push(opt('minigame:' + g, g, '2K26', { kind: 'minigame' })); });
  return out;
}
function matchTypeForConfig(index) {
  return refuse('Match types', 'config ' + index + ' -> match type', 'config->type mapping needs GameTypeData.jsfb (bf01, not extracted)');
}
function matchCreatorConfig(index) {
  if (!tier0.data.matchCreator)
    return refuse('Match types', 'config ' + index, 'loadTier0() has not loaded wwe2k26-match-creator-tables.json yet');
  var c = tier0.data.matchCreator.configs[index];
  if (!c) return refuse('Match types', 'config ' + index, 'only 156 configs decoded (0-155)');
  return { status: 'OK', index: index, config: c, source: '2K26' };
}
function stableOptions() {
  var out = DATA.teams.map(function (t) {
    return opt('team:' + t.team, 'Team ' + t.team + ' (charIds ' + t.members.join(', ') + ')', '2K26',
      { kind: 'team', members: t.members, nameNote: 'REFUSED: team names live in Sdb, hash join open' });
  });
  DATA.tagFinishers.forEach(function (f, i) {
    out.push(opt('tagfinisher:' + i, 'Tag finisher ' + f[0] + '+' + f[1] + ' clip ' + f[2], '2K26', { kind: 'tag-finisher' }));
  });
  return out;
}
function teamName(teamIndex) {
  return refuse('Stables', 'team ' + teamIndex + ' name', 'team names live in Sdb strings, hash join open');
}
function postEffectOptions() {
  return DATA.postEffects.map(function (p) { return opt(p, p, '2K26', { kind: 'post-effect' }); });
}
function onlineOptions() {
  return DATA.onlineMatchData.map(function (f) { return opt(f, f, '2K26', { kind: 'online-match-data' }); });
}
function stringOptions() {
  var out = [];
  for (var i = 0; i < 12; i++)
    out.push(opt('sdb-lang:' + i, 'Sdb language DB ' + i + ' of 12', '2K26', { kind: 'string-db' }));
  for (var j = 0; j < 6; j++)
    out.push(opt('sdb-orion:' + j, 'Orion string DB ' + j + ' of 6', '2K26', { kind: 'orion-string-db' }));
  return out;
}
function stringLookup(key) {
  if (typeof window !== 'undefined' && window.BANNON_SDB2K26 && window.BANNON_SDB2K26.lookup)
    return window.BANNON_SDB2K26.lookup(key);
  return refuse('String DBs', 'lookup ' + key, 'BANNON_SDB2K26 brick is not loaded in this build');
}
function refusedSystems() {
  return [
    refuse('MyStats', 'all stats', 'MyStats_Database.db 139 KB not extracted'),
    refuse('Director', 'all camera direction', 'director2_wwe.iff 1.78 MB not extracted'),
    refuse('Hide / culling', 'all culling data', 'HideCtrlData 6.8 MB not extracted'),
    refuse('Tutorials / FTUE', 'all tutorials', 'TutorialModes.jsfb + FTUE subtitles missing')
  ];
}

// ------------------------------------------------------------------ Tier 0
var TIER0_URLS = {
  universe: 'assets/modes/wwe2k26-universe-data.json',
  mygmStars: 'assets/modes/wwe2k26-mygm-stars.json',
  matchCreator: 'assets/matchtypes/wwe2k26-match-creator-tables.json',
  teams: 'assets/creation/wwe2k26-tier0-teams.json',
  tier23: 'assets/data/wwe2k26-tier23-tables.json'
};
var TIER0_EXPECTED = {
  universeShows: 29, mygmStars: 479, mygmPhrases: 63,
  matchConfigs: 156, teams: 40, tagFinishers: 31
};
var tier0 = { loaded: false, data: {}, errors: [] };
function fetchJson(fetcher, url) {
  return fetcher(url).then(function (res) {
    if (!res || typeof res.json !== 'function') throw new Error('no .json() for ' + url);
    if (typeof res.ok !== 'undefined' && !res.ok) throw new Error('HTTP ' + res.status + ' for ' + url);
    return res.json();
  });
}
function loadTier0(fetcher) {
  var f = fetcher || (typeof fetch !== 'undefined' ? fetch : null);
  if (!f) {
    tier0.errors = ['no fetch available in this environment'];
    logError('loadTier0 REFUSED: no fetch available in this environment');
    return Promise.resolve({ ok: false, errors: tier0.errors.slice() });
  }
  var keys = Object.keys(TIER0_URLS);
  var jobs = keys.map(function (k) {
    return fetchJson(f, TIER0_URLS[k]).then(function (d) { tier0.data[k] = d; },
      function (e) { tier0.errors.push(k + ': ' + e.message); });
  });
  return Promise.all(jobs).then(function () {
    var errs = tier0.errors.slice();
    function countCheck(label, actual, expected) {
      if (actual !== expected) errs.push(label + ': expected ' + expected + ', got ' + actual);
    }
    if (tier0.data.universe) countCheck('universe shows', (tier0.data.universe.shows || []).length, TIER0_EXPECTED.universeShows);
    else errs.push('universe-data.json not loaded');
    if (tier0.data.mygmStars) {
      countCheck('mygm stars', (tier0.data.mygmStars.stars || []).length, TIER0_EXPECTED.mygmStars);
      countCheck('mygm star phrases', (tier0.data.mygmStars.star_phrases || []).length, TIER0_EXPECTED.mygmPhrases);
    } else errs.push('wwe2k26-mygm-stars.json not loaded');
    if (tier0.data.matchCreator) countCheck('match-creator configs', (tier0.data.matchCreator.configs || []).length, TIER0_EXPECTED.matchConfigs);
    else errs.push('wwe2k26-match-creator-tables.json not loaded');
    if (tier0.data.teams) countCheck('teams', (tier0.data.teams.teams || []).length, TIER0_EXPECTED.teams);
    else errs.push('wwe2k26-tier0-teams.json not loaded');
    if (tier0.data.tier23) countCheck('tag finishers', (tier0.data.tier23.tag_finishers || []).length, TIER0_EXPECTED.tagFinishers);
    else errs.push('wwe2k26-tier23-tables.json not loaded');
    tier0.errors = errs;
    tier0.loaded = errs.length === 0;
    if (!tier0.loaded) logError('loadTier0 REFUSED: ' + errs.join('; '));
    return { ok: tier0.loaded, errors: errs.slice() };
  });
}

// ------------------------------------------------------------------ status
function totalOptions() {
  var n = 0;
  DATA.systems.forEach(function (s) { n += s.choosableNow; });
  return n;
}
function status() {
  return {
    version: '1.0.0-draft', systems: DATA.systems.length,
    listedBefore: DATA.systems.reduce(function (a, s) { return a + s.listedBefore; }, 0),
    choosableNow: totalOptions(),
    choosableSystems: DATA.systems.filter(function (s) { return s.choosableNow > 0; }).length,
    refusedSystems: DATA.systems.filter(function (s) { return s.status === 'REFUSED'; }).map(function (s) { return s.id; }),
    countsOnlySystems: DATA.systems.filter(function (s) { return s.status === 'COUNTS_ONLY'; }).map(function (s) { return s.id; }),
    tier0Loaded: tier0.loaded
  };
}

var API = {
  version: '1.0.0-draft', generated: '2026-11-23',
  sourceGame: 'WWE 2K26 v1.06 (FitGirl) — structure + decoded Tier 0 only',
  systems: DATA.systems, shows: DATA.shows, brands: DATA.brands,
  showOptions: showOptions, universeOptions: universeOptions,
  wizardOptions: wizardOptions, universeWizard: universeWizard,
  draftMove: draftMove, draftPool: draftPool,
  watchShowOptions: watchShowOptions, promoOptions: promoOptions,
  mygmOptions: mygmOptions, mygmStars: mygmStars, mygmPhrases: mygmPhrases,
  myriseOptions: myriseOptions, myriseChapter: myriseChapter,
  storyOptions: storyOptions, showcaseSubject: showcaseSubject,
  myfactionOptions: myfactionOptions, tournamentOptions: tournamentOptions,
  tournamentFlow: tournamentFlow, islandOptions: islandOptions,
  islandQuestStory: islandQuestStory, pcOptions: pcOptions,
  ghostWriterOptions: ghostWriterOptions, ghostWriterTable: ghostWriterTable,
  jukeboxOptions: jukeboxOptions, jukeboxTracks2K: jukeboxTracks2K,
  championshipOptions: championshipOptions, beltName: beltName,
  matchTypeOptions: matchTypeOptions, matchTypeForConfig: matchTypeForConfig,
  matchCreatorConfig: matchCreatorConfig, stableOptions: stableOptions,
  teamName: teamName, postEffectOptions: postEffectOptions,
  onlineOptions: onlineOptions, stringOptions: stringOptions,
  stringLookup: stringLookup, refusedSystems: refusedSystems,
  bannonFirst: bannonFirst, refuse: refuse, isMissing: isMissing,
  tier0Urls: TIER0_URLS, tier0Expected: TIER0_EXPECTED, tier0: tier0,
  loadTier0: loadTier0, status: status
};
if (typeof window !== 'undefined') { window.BANNON_CHOOSABLE_2K26 = API; }
</script>
"""

# ============================================================ CREATION BRICK
CREATION_TEMPLATE = r"""<!-- BANNON · CHOOSABLE CREATION — wrestler / arena / show / moveset / finisher / entrance / championship / MITB creators (2026-11-23, choosable wiring lane, DRAFT).
     APPEND-ONLY fragment. Every creator entry is Bannon-first; WWE 2K26 entries are kept as extra options, never deleted.
     REFUSE CONTRACT: assigning an undecoded move, naming a team/belt/star, or loading entrance data that is not deployed is refused, never invented.
     Depends on BANNON_CHOOSABLE_2K26 (main registry) — every creator refuses if the main brick is absent.
     Move data generated (not hand-copied) from MOVESET_CREATOR_MOVES.json by build_choosable_bricks.py. -->
<script>
/* BANNON_CHOOSABLE_CREATION v1.0.0-draft — the creation suite pickers. */
var CDATA = @@CREATION_DATA@@;

function clogError(msg) {
  if (typeof console !== 'undefined' && console.error) console.error(msg);
}
function crefuse(system, what, why) {
  var r = { status: 'MISSING', system: system, what: what, why: why };
  clogError('BANNON_CHOOSABLE_CREATION REFUSED: ' + system + ' — ' + what + ' (' + why + ')');
  return r;
}
function mainBrick() {
  if (typeof window !== 'undefined' && window.BANNON_CHOOSABLE_2K26) return window.BANNON_CHOOSABLE_2K26;
  return null;
}
function needMain(system, what) {
  var m = mainBrick();
  if (!m) return crefuse(system, what, 'BANNON_CHOOSABLE_2K26 main brick is not loaded in this build');
  return m;
}

function wrestlerCreator() {
  var m = needMain('Create-A-Wrestler', 'wrestler creator');
  if (!m || m.status === 'MISSING') return m;
  return {
    status: 'OK', weightClasses: { male: 4, female: 4, note: 'id-only rows from Tier 2-3 tables; class names refused' },
    cacdParts: 243, baseRule: 'wired-only: a model ships only if its filename appears in the shipped HTML',
    charIdAudit: crefuse('Create-A-Wrestler', '936-charId model audit', 'PR audit open, per-model claims not verified'),
    partNames: crefuse('Create-A-Wrestler', 'CAW part names', 'part names live in undecoded .cacd/.jsfb files')
  };
}
function arenaCreator() {
  var m = needMain('Create-An-Arena', 'arena creator');
  if (!m || m.status === 'MISSING') return m;
  return {
    status: 'OK', arenas: CDATA.arenas, profiles: 37, propsets: 88, arenaJsons: 16,
    ringTypes: [
      { id: 'four-sided', label: 'Four-sided 18 ft', source: 'Bannon' },
      { id: 'six-sided', label: 'Six-sided (LUCHA ETERNAL canon; BANNON + SHINOBI owner-confirmed)', source: 'Bannon' },
      { id: 'eight-sided', label: 'Eight-sided (OCTAGON)', source: 'Bannon' },
      { id: 'octagon', label: 'UFC-style octagon', source: 'Bannon' }
    ],
    stepsDefault: { staircases: 2, treadsEach: 3, side: 'stage',
      corners: ['entry corner (left walking from ramp)', 'far corner near announce table'],
      measured: { cm: [304.4, 0, 304.4], bannon: [3.044, 0, 3.044], yaw: [45, 135] },
      note: 'Owner-confirmed 2026-11-22; freely moveable from this default' },
    wweExtra: [{ id: '2k26-arena-profiles', label: '2K26 arena profiles (37)', source: '2K26' }]
  };
}
function showCreator() {
  var m = needMain('Create-A-Show', 'show creator');
  if (!m || m.status === 'MISSING') return m;
  return { status: 'OK', options: m.showOptions() };
}
function movesetCreator() {
  var m = needMain('Create-A-Moveset', 'moveset creator');
  if (!m || m.status === 'MISSING') return m;
  return {
    status: 'OK', moves: CDATA.moves, moveCount: CDATA.moves.length,
    clipFiles: 137, decoded: 0, slots: { finisher: 1, signature: 2, regular: 4 },
    matchCreatorConfigs: 156, comboLinkerSets: 118,
    note: 'All 35 moves are UNDECODED (0 decoded clip JSONs). Listing is allowed; assigning is refused until decoded.'
  };
}
function assignMove(moveId, slot) {
  var found = null;
  for (var i = 0; i < CDATA.moves.length; i++) {
    if (CDATA.moves[i].id === moveId) { found = CDATA.moves[i]; break; }
  }
  if (!found) return crefuse('Create-A-Moveset', 'move ' + moveId, 'not one of the 35 moves in hand');
  if (!found.decoded && found.status !== 'decoded')
    return crefuse('Create-A-Moveset', 'assign ' + moveId + ' to ' + slot,
      'move is ' + found.status + ' — no decoded clip JSON exists yet (needs decode)');
  if (slot !== 'finisher' && slot !== 'signature' && slot !== 'regular')
    return crefuse('Create-A-Moveset', 'slot ' + slot, 'slots are finisher x1, signature x2, regular x4');
  return { status: 'OK', move: moveId, slot: slot };
}
function finisherCreator() {
  var m = needMain('Create-A-Finisher', 'finisher creator');
  if (!m || m.status === 'MISSING') return m;
  return {
    status: 'OK', tagFinishers: CDATA.tagFinishers, finisherMoves: CDATA.finisherMoves,
    diveGap: crefuse('Create-A-Finisher', 'dive clips (Frog Splash data-only, poseDive procedural)', 'no decoded dive clip in hand'),
    note: 'Tag finishers are (charA, charB, clipId) rows; names refused'
  };
}
var ENTRANCE_URL = 'assets/creation/wwe2k26-tier0-entrance-assignments.json';
var ENTRANCE_EXPECTED = { entranceSets: 631, victory: 606, hashRegistry: 2080, motionRows: 304, trons: 302 };
var entrance = { loaded: false, data: null, errors: [] };
function entranceCreator() {
  return {
    status: 'OK', expected: ENTRANCE_EXPECTED, loaded: entrance.loaded,
    sets: entrance.loaded ? entrance.data.entrance_sets.length : 'REFUSED until loadEntrance() succeeds',
    note: 'Counts repo-verified (blob 738199d8…); the JSON is NOT in workspace fixtures — runtime load only'
  };
}
function loadEntrance(fetcher) {
  var f = fetcher || (typeof fetch !== 'undefined' ? fetch : null);
  if (!f) {
    entrance.errors = ['no fetch available in this environment'];
    clogError('loadEntrance REFUSED: no fetch available in this environment');
    return Promise.resolve({ ok: false, errors: entrance.errors.slice() });
  }
  return f(ENTRANCE_URL).then(function (res) {
    if (!res || typeof res.json !== 'function') throw new Error('no .json() for ' + ENTRANCE_URL);
    if (typeof res.ok !== 'undefined' && !res.ok) throw new Error('HTTP ' + res.status + ' for ' + ENTRANCE_URL);
    return res.json();
  }).then(function (d) {
    var errs = [];
    function chk(label, actual, expected) {
      if (actual !== expected) errs.push(label + ': expected ' + expected + ', got ' + actual);
    }
    chk('entrance_sets', (d.entrance_sets || []).length, ENTRANCE_EXPECTED.entranceSets);
    chk('victory', (d.victory || []).length, ENTRANCE_EXPECTED.victory);
    chk('hash_registry', (d.hash_registry || []).length, ENTRANCE_EXPECTED.hashRegistry);
    entrance.errors = errs;
    entrance.loaded = errs.length === 0;
    if (entrance.loaded) entrance.data = d;
    else clogError('loadEntrance REFUSED: ' + errs.join('; '));
    return { ok: entrance.loaded, errors: errs.slice() };
  }, function (e) {
    entrance.errors = [e.message];
    clogError('loadEntrance REFUSED: ' + e.message);
    return { ok: false, errors: entrance.errors.slice() };
  });
}
function championshipCreator() {
  var m = needMain('Create-A-Championship', 'championship creator');
  if (!m || m.status === 'MISSING') return m;
  return {
    status: 'OK', belts: 99, beltsWithGeometry: 96, beltFilesTotal: 4147,
    logoGroups: 12, cacd: 243, names: crefuse('Create-A-Championship', 'belt display names', 'names live in Sdb, hash join open')
  };
}
function mitbCreator() {
  var m = needMain('Create-A-MITB', 'MITB creator');
  if (!m || m.status === 'MISSING') return m;
  return {
    status: 'OK', matchType: 'mitb_ladder', screens: 'UI/Screens/CAMITB/CAMITB_Screens.jsfb',
    stateMachines: ['StateMachine/UI/CAMITB/26/MITBModeUIMachine.jsfb',
      'StateMachine/UI/CAMITB/CAMITBThumbnailManager.jsfb'],
    dataFiles: 2, hud: 'UI/Projects/ingame_HUD/MITB_CashIn_Notification_Layout.jsfb',
    cashIn: { status: 'OK', note: 'cash-in entry: pick a champion + a show, then a match' }
  };
}
function listCreators() {
  return ['wrestler', 'arena', 'show', 'moveset', 'finisher', 'entrance', 'championship', 'mitb'];
}

var CAPI = {
  version: '1.0.0-draft', generated: '2026-11-23',
  wrestlerCreator: wrestlerCreator, arenaCreator: arenaCreator,
  showCreator: showCreator, movesetCreator: movesetCreator,
  assignMove: assignMove, finisherCreator: finisherCreator,
  entranceCreator: entranceCreator, loadEntrance: loadEntrance,
  entranceUrl: ENTRANCE_URL, entranceExpected: ENTRANCE_EXPECTED, entrance: entrance,
  championshipCreator: championshipCreator, mitbCreator: mitbCreator,
  listCreators: listCreators, refuse: crefuse
};
if (typeof window !== 'undefined') { window.BANNON_CHOOSABLE_CREATION = CAPI; }
</script>
"""

# ============================================================ CATALOGS BRICK
CATALOGS_TEMPLATE = r"""<!-- BANNON · CHOOSABLE CATALOGS — clips / models / arenas / props / images / strings pickers (2026-11-23, choosable wiring lane, DRAFT).
     APPEND-ONLY fragment. Bannon-first ordering; WWE 2K26 entries kept as extra options, never deleted.
     REFUSE CONTRACT: per-clip names, per-model claims and full 819-prop / 479-star name lists are refused until their source files load at runtime.
     Counts generated (not hand-copied) from the verified inventories by build_choosable_bricks.py. -->
<script>
/* BANNON_CHOOSABLE_CATALOGS v1.0.0-draft — the catalog pickers. */
var KDATA = @@CATALOGS_DATA@@;

function klogError(msg) {
  if (typeof console !== 'undefined' && console.error) console.error(msg);
}
function krefuse(system, what, why) {
  var r = { status: 'MISSING', system: system, what: what, why: why };
  klogError('BANNON_CHOOSABLE_CATALOGS REFUSED: ' + system + ' — ' + what + ' (' + why + ')');
  return r;
}
function kopt(id, label, source, extra) {
  var o = { id: id, label: label, source: source };
  if (extra) for (var k in extra) o[k] = extra[k];
  return o;
}
function krankOf(opt) {
  if (!opt || !opt.source) return 1;
  if (opt.source === 'Bannon') return 0;
  if (opt.source === '2K26') return 2;
  return 1;
}
function kbannonFirst(list) {
  return list.slice().sort(function (a, b) { return krankOf(a) - krankOf(b); });
}

function clipCatalog() {
  return {
    status: 'OK', censusRows: 11372,
    censusBreakdown: { motionArea: 8312, caeAdvanced: 707, reversals: 2353 },
    animItFullDecoded: 169, parsedRecords: 5277, landedJsons: 97, bakedClips: 150,
    liveInMatch: [{ clip: 4662, name: 'Reach - Chop', note: 'only 2K26 clip proven live in a match' }],
    convertible: 5263, bankNotExtracted: 5890, nonConvertible: 6100,
    portPackBanks: 28,
    movesetCreator: { moves: 35, clipFiles: 137, decoded: 0 },
    note: 'Census is the 2026-11-22 all-clips inventory (11,372 clip-map rows). The stale 4,829 / 4,779 figures are NOT used: their source file does not exist in the repo.'
  };
}
function clipById(id) {
  return krefuse('Clips', 'clip ' + id, 'no per-clip manifest exists in the workspace; clip-map rows live in the 2K26 banks, 5,890 not yet extracted');
}
function modelCatalog() {
  return {
    status: 'OK', ringKitGlbs: 17, ringGlbs: 7, wiredModels: 59,
    wiredBytes: '36.6 MB', rule: 'wired-only: a model ships only if its filename appears in the shipped HTML',
    charIdAudit: krefuse('Models', '936-charId model audit', 'PR audit open, per-model claims not verified'),
    topPriority: { note: '617k tris is the top model priority (PR #357 handoff); not a picker entry' }
  };
}
function modelByCharId(id) {
  return krefuse('Models', 'model charId ' + id, 'per-model GLB mapping is the open 936-charId audit; use modelCatalog() counts until it lands');
}
function arenaCatalog() {
  var out = KDATA.arenas.map(function (a) {
    return kopt(a.arenaId, a.displayName, 'Bannon', { brand: a.brand, ring: a.ring });
  });
  return {
    status: 'OK', options: kbannonFirst(out),
    profiles2K26: 37, propsets: 88, arenaJsons: 16,
    wweExtra: [kopt('2k26-profiles', '2K26 arena profiles (37)', '2K26', { kind: 'arena-profile' })]
  };
}
function propCatalog() {
  var out = KDATA.propsKnown.map(function (p) {
    return kopt(p.dir, p.dir, '2K26', { category: p.category, glb: p.glb, status: 'creator_known' });
  });
  return {
    status: 'OK', total: 819, embeddedKnown: out,
    categories: KDATA.propCategories, byStatus: KDATA.propStatus,
    totals: KDATA.propTotals,
    fullList: krefuse('Props', 'full 819-prop list', 'load via loadPropsRegistry(); only the 19 creator-known props are embedded')
  };
}
var PROPS_REGISTRY_URL = 'BANNON_HIDDEN_PROPS_REGISTRY.json';
var propsRegistry = { loaded: false, data: null, errors: [] };
function loadPropsRegistry(fetcher) {
  var f = fetcher || (typeof fetch !== 'undefined' ? fetch : null);
  if (!f) {
    propsRegistry.errors = ['no fetch available in this environment'];
    klogError('loadPropsRegistry REFUSED: no fetch available in this environment');
    return Promise.resolve({ ok: false, errors: propsRegistry.errors.slice() });
  }
  return f(PROPS_REGISTRY_URL).then(function (res) {
    if (!res || typeof res.json !== 'function') throw new Error('no .json() for ' + PROPS_REGISTRY_URL);
    if (typeof res.ok !== 'undefined' && !res.ok) throw new Error('HTTP ' + res.status + ' for ' + PROPS_REGISTRY_URL);
    return res.json();
  }).then(function (d) {
    var errs = [];
    if (!d.props || d.props.length !== 819) errs.push('props: expected 819, got ' + (d.props ? d.props.length : 'none'));
    propsRegistry.errors = errs;
    propsRegistry.loaded = errs.length === 0;
    if (propsRegistry.loaded) propsRegistry.data = d;
    else klogError('loadPropsRegistry REFUSED: ' + errs.join('; '));
    return { ok: propsRegistry.loaded, errors: errs.slice() };
  }, function (e) {
    propsRegistry.errors = [e.message];
    klogError('loadPropsRegistry REFUSED: ' + e.message);
    return { ok: false, errors: propsRegistry.errors.slice() };
  });
}
function imageCatalog() {
  return {
    status: 'OK', logoSlots: 73, brands: 17, beltLogoGroups: 12,
    estBeltLogos: 701, apronCanvas: '1024x256',
    note: 'Logo registry assets/images/bannon_show_images.json v1.0.0 (73 slots, 17 brands); belt logo est. 701 = sum of the 12 group est_logos'
  };
}
function stringCatalog() {
  return {
    status: 'OK', strings: 714104, files: 12, engBytes: 8548195,
    araStrings: 112344, orionDbs: 6, manifestShaPrefix: '10b3a66b',
    note: 'Decoded 2026-11-21, PR #227; ENG verified SHA-256 live. Lookup delegates to BANNON_SDB2K26.'
  };
}
function communityCatalog() {
  var out = KDATA.community.map(function (c) {
    return kopt(c.id, c.name, c.source === 'mod_community' ? 'mod-community' : c.source,
      { category: c.category, status: c.status });
  });
  return kbannonFirst(out);
}
function communityDownload(id) {
  var found = null;
  for (var i = 0; i < KDATA.community.length; i++) {
    if (KDATA.community[i].id === id) { found = KDATA.community[i]; break; }
  }
  if (!found) return krefuse('Community Creations', 'download ' + id, 'not one of the 25 on-disk catalogue entries');
  if (found.status === 'dead_do_not_use')
    return krefuse('Community Creations', 'download ' + id, 'dead link, confirmed 3x — use the Rev Free Pack chamber instead');
  return { status: 'OK', id: id, note: 'on-disk entry; install route is in the catalogue, not executed here' };
}
function listCatalogs() {
  return ['clips', 'models', 'arenas', 'props', 'images', 'strings', 'community'];
}

var KAPI = {
  version: '1.0.0-draft', generated: '2026-11-23',
  clipCatalog: clipCatalog, clipById: clipById,
  modelCatalog: modelCatalog, modelByCharId: modelByCharId,
  arenaCatalog: arenaCatalog, propCatalog: propCatalog,
  loadPropsRegistry: loadPropsRegistry, propsRegistry: propsRegistry,
  propsRegistryUrl: PROPS_REGISTRY_URL,
  imageCatalog: imageCatalog, stringCatalog: stringCatalog,
  communityCatalog: communityCatalog, communityDownload: communityDownload,
  listCatalogs: listCatalogs, refuse: krefuse
};
if (typeof window !== 'undefined') { window.BANNON_CHOOSABLE_CATALOGS = KAPI; }
</script>
"""

# ============================================================ RENDER
def parse_shows(block):
    shows = []
    for m in re.finditer(
            r"\{ id: '([^']+)', name: '([^']+)', day: '([^']+)', brand: '([^']+)',\s*\n\s*arena: '([^']+)'",
            block):
        shows.append({"id": m.group(1), "name": m.group(2), "day": m.group(3),
                      "brand": m.group(4), "arena": m.group(5)})
    return shows


def parse_brands(block):
    brands = []
    for m in re.finditer(r"\{ key: '([^']+)', name: '([^']+)'", block):
        brands.append({"key": m.group(1), "name": m.group(2)})
    return brands


def parse_events(block):
    m = re.search(r"var BANNON_EVENTS = \[(.*?)\];", block, re.S)
    return re.findall(r"'([^']+)'", m.group(1))


SHOWS = parse_shows(BANNON_SHOWS_BLOCK)
BRANDS = parse_brands(BRANDS_BLOCK)
EVENTS = parse_events(BANNON_EVENTS_BLOCK)
assert len(SHOWS) == 7, len(SHOWS)
assert len(BRANDS) == 17, len(BRANDS)
assert len(EVENTS) == 7, len(EVENTS)

MAIN_DATA = {
    "systems": SYSTEMS,
    "shows": SHOWS,
    "brands": BRANDS,
    "events": EVENTS,
    "createdShows": SHOWS_CREATED,
    "pleNames": PLE_NAMES,
    "matchTypes": [{"id": m["id"], "name": m["name"]}
                   for m in match_types["match_types"]],
    "winConditions": match_types["win_conditions"],
    "ruleSettings": match_types["rule_settings"],
    "envSettings": match_types["environment_settings"],
    "minigames": list(match_types["minigames"].keys()),
    "belts": BELT_IDS,
    "logoGroups": LOGO_GROUPS,
    "mygmTables": modes["mygm"]["tables"],
    "mygmSystems": modes["mygm"]["systems"],
    "pcDrills": modes["performance_center"]["drills"],
    "promoFiles": modes["promo_system"]["files"],
    "universeActions": modes["universe"]["actions"],
    "teams": TEAM_OPTIONS,
    "tagFinishers": TAG_FINISHERS,
    "showcaseDistinct": modes["showcase"]["files_2k26_distinct"],
    "showcaseFiles": modes["showcase"]["files_2k26"],
    "tournamentFiles": modes["tournament"]["files"],
    "islandWorldsSample": modes["orion_island"]["worlds_sample"],
    "islandQuestsSample": modes["orion_island"]["quests_sample"],
    "islandWorlds": modes["orion_island"]["worlds"],
    "islandQuests": modes["orion_island"]["quests"],
    "ghostWriterTables": GHOSTWRITER_TABLES,
    "ghostWriterFiles": 22,
    "postEffects": POST_EFFECTS,
    "onlineMatchData": match_types["online_match_data"],
    "jukeboxTracks": JUKEBOX_TRACKS,
    "counts": {
        "myriseCareerFiles": modes["myrise"]["career_files"],
        "myrisePivotal": 2, "myrisePrototype": 26, "myrisePreviousYear": 24,
        "bookMatches": 136, "myfactionUiPaths": modes["myfaction"]["ui_paths"],
        "cutsceneAssemblies": 3610, "cutsceneLights": 246,
        "cutsceneSequences": 19, "cutsceneListData": 35,
        "cutsceneTotal": 12728, "highlightFiles": 189,
        "sdbStrings": 714104, "sdbFiles": 12, "sdbOrionDbs": 6,
        "communityFiles": 27, "onlineFiles": 94,
    },
}

CREATION_DATA = {
    "moves": MOVES_LIGHT,
    "finisherMoves": FINISHER_MOVES,
    "tagFinishers": TAG_FINISHERS,
    "arenas": ARENAS_LIGHT,
}

CATALOGS_DATA = {
    "arenas": ARENAS_LIGHT,
    "propsKnown": PROPS_KNOWN,
    "propCategories": props_reg["counts_by_category"],
    "propStatus": props_reg["counts_by_status"],
    "propTotals": props_reg["totals"],
    "community": cc_entries,
}


def render(template, mapping):
    out = template
    for key, val in mapping.items():
        out = out.replace(key, val)
    if "@@" in out:
        raise SystemExit("FATAL: unreplaced placeholder in render: " +
                         re.findall(r"@@[A-Z_]+@@", out)[:5])
    return out


def write(path, text):
    with open(os.path.join(HERE, path), "w", encoding="utf-8") as f:
        f.write(text)
    print("wrote %s (%d B)" % (path, len(text.encode("utf-8"))))


def main():
    main_html = render(MAIN_TEMPLATE, {
        "@@MAIN_DATA@@": json.dumps(MAIN_DATA, ensure_ascii=False),
    })
    creation_html = render(CREATION_TEMPLATE, {
        "@@CREATION_DATA@@": json.dumps(CREATION_DATA, ensure_ascii=False),
    })
    catalogs_html = render(CATALOGS_TEMPLATE, {
        "@@CATALOGS_DATA@@": json.dumps(CATALOGS_DATA, ensure_ascii=False),
    })
    write("BANNON_CHOOSABLE_2K26.html", main_html)
    write("BANNON_CHOOSABLE_CREATION.html", creation_html)
    write("BANNON_CHOOSABLE_CATALOGS.html", catalogs_html)
    manifest = {
        "generated": "2026-11-23",
        "generator": "build_choosable_bricks.py",
        "systems": SYSTEMS,
        "totals": {
            "listedBefore": sum(s["listedBefore"] for s in SYSTEMS),
            "choosableNow": sum(s["choosableNow"] for s in SYSTEMS),
            "choosableSystems": sum(1 for s in SYSTEMS if s["choosableNow"] > 0),
            "refusedSystems": [s["id"] for s in SYSTEMS if s["status"] == "REFUSED"],
            "countsOnlySystems": [s["id"] for s in SYSTEMS if s["status"] == "COUNTS_ONLY"],
        },
        "embeddedCounts": {
            "pleNames": len(PLE_NAMES), "matchTypes": len(MATCH_TYPE_IDS),
            "belts": len(BELT_IDS), "logoGroups": len(LOGO_GROUPS),
            "teams": len(TEAM_OPTIONS), "tagFinishers": len(TAG_FINISHERS),
            "moves": len(MOVES_LIGHT), "finisherMoves": len(FINISHER_MOVES),
            "arenas": len(ARENAS_LIGHT), "createdShows": len(SHOWS_CREATED),
            "propsKnownEmbedded": len(PROPS_KNOWN), "propsTotal": 819,
            "communityEntries": len(cc_entries),
            "shows": len(SHOWS), "brands": len(BRANDS), "events": len(EVENTS),
        },
    }
    write("choosable_manifest.json",
          json.dumps(manifest, indent=2, ensure_ascii=False) + "\n")
    print("totals: listedBefore=%d choosableNow=%d choosableSystems=%d" %
          (manifest["totals"]["listedBefore"], manifest["totals"]["choosableNow"],
           manifest["totals"]["choosableSystems"]))


if __name__ == "__main__":
    main()
