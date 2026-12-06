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
var PRIORITY = null;  // {source_labels, characters} from data/moveset_priority_209.json (PR #278)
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
/* Rigged KoC2 GLBs for the 3D preview (155 of 209 wrestlers — the
   VPW2-only 54 have no KoC2 model). models/koc2/<id>.glb, 55-bone
   armatures, Y-up meters, rest pose, feet at y~0. The KoC2 rig
   (j1_pelvis, j2_spine, ...) does NOT match the Mixamo bone names
   the preview clips drive, so a KoC2 model is the DISPLAY body
   only: when a clip plays, the Bannon body swaps in (see
   startPreview/stopPreview). Generated from glb/ filenames —
   keep in sync with models/koc2/ on the server. */
var KOC2_MODELS = {
  "2-trainee": 1, "3-trainee": 1, "4-trainee": 1, "akira": 1,
  "akira-taue": 1, "akitoshi-saito": 1, "arashi": 1, "big-john-tenta": 1,
  "black-cat": 1, "black-tiger": 1, "blue-wolf": 1, "buchanan": 1,
  "c-w-anderson": 1, "d-lo-brown": 1, "daisuke-ikeda": 1, "el-samurai": 1,
  "fugo-2-yumeji": 1, "fuyuki-takahashi": 1, "gedo": 1, "genichiro-tenryu": 1,
  "george-hines": 1, "gigantes": 1, "great-muta": 1, "haruka-eigen": 1,
  "hashif-khan": 1, "hideki-hosaka": 1, "hiro-saito": 1, "hirooki-goto": 1,
  "hiroshi-hase": 1, "hiroshi-nagao": 1, "hiroshi-tanahashi": 1, "hirotaka-yokoi": 1,
  "hiroyoshi-tenzan": 1, "jado": 1, "jamal": 1, "joko-wada": 1,
  "josh-barnett": 1, "jun-akiyama": 1, "jun-izumida": 1, "jun-kasai": 1,
  "jushin-thunder-liger": 1, "kaiser": 1, "kantaro-hoshino": 1, "katsuhiko-nakajima": 1,
  "katsushi-takemura": 1, "katsuyori-shibata": 1, "kaz-hayashi": 1, "kazuhiko-ogasa": 1,
  "kazunari-murakami": 1, "kazuo-yamazaki": 1, "kazushi-miyamoto": 1, "keiji-mutoh": 1,
  "kendo-kashin": 1, "kengo-kimura": 1, "kensuke-sasaki": 1, "kenta": 1,
  "kenta-kobashi": 1, "kentaro-shiga": 1, "king-adamo": 1, "king-joe": 1,
  "kiyoshi-tamura": 1, "kohei-sato": 1, "koji-kanemoto": 1, "kokushi-muso": 1,
  "kotaro-suzuki": 1, "kotetsu-yamamoto": 1, "kuniaki-kobayashi": 1, "kuroge-wagyuta": 1,
  "low-ki": 1, "makai-1": 1, "makai-2": 1, "makoto-hashi": 1,
  "manabu-nakanishi": 1, "masa-saito": 1, "masahiro-chono": 1, "masahito-kakihara": 1,
  "masanobu-fuchi": 1, "masao-inoue": 1, "masashi-aoyagi": 1, "masato-tanaka": 1,
  "masayuki-kono": 1, "masayuki-naruse": 1, "michiyoshi-ohara": 1, "mighty-inoue": 1,
  "mike-barton": 1, "minoru-tanaka": 1, "mitsu-hirai-jr": 1, "mitsuharu-misawa": 1,
  "mitsuo-momota": 1, "mitsuya-nagai": 1, "mohammed-yone": 1, "naofumi-yamamoto": 1,
  "naohiro-hoshikawa": 1, "naomichi-marufuji": 1, "nobutaka-araya": 1, "norio-honaga": 1,
  "osamu-kido": 1, "osamu-nishimura": 1, "power-warrior": 1, "richard-slinger": 1,
  "riki-choshu": 1, "rusher-kimura": 1, "ryoji-sai": 1, "ryuji-hijikata": 1,
  "ryushi-yanagi": 1, "ryusuke-taguchi": 1, "satoru-asako": 1, "satoshi-kojima": 1,
  "scorpio": 1, "scott-norton": 1, "seiji-sakaguchi": 1, "shigeo-okumura": 1,
  "shinjiro-otani": 1, "shinsuke-nakamura": 1, "shinya-hashimoto": 1, "shinya-makabe": 1,
  "shiro-koshinaka": 1, "shogun": 1, "steve-corino": 1, "super-strong-machine": 1,
  "tadao-yasuda": 1, "taichi-ishikari": 1, "taiyo-kea": 1, "takao-omori": 1,
  "takashi-iizuka": 1, "takashi-sugiura": 1, "takashi-uwano": 1, "takeshi-morishima": 1,
  "takeshi-rikio": 1, "takuma-sano": 1, "tamon-honda": 1, "tatsuhito-takaiwa": 1,
  "tatsumi-fujinami": 1, "tatsutoshi-goto": 1, "terushige-kawabata": 1, "the-gladiator": 1,
  "the-predator": 1, "tom-howard": 1, "tomoaki-honma": 1, "tomohiro-ishii": 1,
  "tomoki-spike": 1, "toru-yano": 1, "toshiaki-kawada": 1, "trainee": 1,
  "tsuyoshi-kikuchi": 1, "vansack-acid": 1, "wataru-inoue": 1, "wataru-sakata": 1,
  "yamakasa-z-shinsuke": 1, "yoshihiro-takayama": 1, "yoshihito-sasaki": 1, "yoshinari-ogawa": 1,
  "yoshinobu-kanemaru": 1, "yuji-nagata": 1, "yutaka-yoshie": 1,
};
/* v9.1: every finisher shows RT + A — Mars's ruling (2026-11-21): the
   editor displays the GAMEPLAY input, not the 2K editor display (which
   shows Y / LS + Y on the first four slots). Gameplay is RT + A on all
   nine finisher slots. */
var FIN_SLOTS = [
  { id: "inring1", label: "IN RING FINISHER 1", btn: "RT + A" },
  { id: "inring2", label: "IN RING FINISHER 2", btn: "RT + A" },
  { id: "ringside1", label: "RING SIDE FINISHER 1", btn: "RT + A" },
  { id: "ringside2", label: "RING SIDE FINISHER 2", btn: "RT + A" },
  { id: "vs2", label: "1 vs 2 FINISHER", btn: "RT + A" },
  { id: "catching", label: "CATCHING FINISHER", btn: "RT + A" },
  { id: "ledge", label: "LEDGE FINISHER", btn: "RT + A" },
  { id: "hiac", label: "HELL IN A CELL FINISHER", btn: "RT + A" },
  { id: "table", label: "ANNOUNCE TABLE FINISHER", btn: "RT + A" },
];

/* ------------------------------------------------ button inputs ----------
   2K shows the button input under the move name on every slot card
   (REFERENCE.md §5: "B THEN X", "LT THEN B/X", "LS + A"). Xbox glyph
   convention — the app's footer and the FIN_SLOTS btn values already
   speak Xbox. The mapping loads from data/button-inputs.json at boot;
   the inline map below is the INTERIM fallback holding ONLY the inputs
   directly documented in REFERENCE.md. Categories with no entry show
   NO input line — never a guessed input. The full mapping
   (button-inputs lane) replaces the JSON file when it lands. */
var BUTTON_INPUTS = {
  strike_run: { "*": ["LT", "THEN", "B/X"] },
  strike_stand: { light: ["X"] },
};
/* Resolve a move to its button-input group key in BUTTON_INPUTS.
   The JSON's groups are 2K's input groups (light/heavy/light_grapple/
   heavy_grapple/submission/... — BUTTON_INPUTS_SPEC.md); the app's moves
   carry gr + c (source category label) signals. Rules, measured against
   the library 2026-11-21:
   - Grapple categories: the SLOT is a grapple, so light/strong/heavy gr
     map to the light/heavy grapple chains (B THEN X / B THEN A).
   - Ground/rope/apron: c containing a grapple word (grapple/clutch/
     choke/hold) => grapple variant; c containing a strike word
     (strike/attack) => strike variant; BOTH or NEITHER => null (no
     guess — pins and position-only labels like "Face-up" carry no kind
     signal, and "apron grapple/strike" is ambiguous by construction).
   - Direction-dependent groups (strike_stand heavy towards/away,
     corner heavy grapple) => null: the app has no per-slot direction
     data (2K shows the direction ON the slot card; the library's move
     names carry zero direction words, measured 0/1720).
   - Dive/springboard/carry: no light/heavy/grapple signal in the data
     (gr is dive/strong, c is generic) => null.
   - Whip/tag/taunt/system: unconfirmed per the spec => null.
   A null return means NO input line on the card — never a guessed one. */
/* Name-word kind fallback: KoC2/VPW2 moves carry position-only `c` labels
   ("Kneeling Moves", "All-Fours Moves") with no strike/grapple signal, so
   the move NAME is the only kind signal left. Conservative whole-word
   lists only; a name matching both lists, neither, or the exclusion list
   (pins/covers/reversals — different actions, not strikes or grapples)
   stays null. "Drop" is deliberately NOT a strike word ("Back Drop" is a
   suplex). Submissions never reach here (gr=sub returns first). */
function nameKind(m) {
  var n = " " + (m.n || "").toLowerCase() + " ";
  if (/\b(pin|cover|cradle|reversal|escape)\b/.test(n)) return null;
  var strike = /\b(kick|punch|chop|slap|elbow|knee|stomp|blow|smash|strike|headbutt|forearm|backhand|uppercut|dropkick|enzuigiri|heel|toe)\w*\b/.test(n) ||
    /(kick)\b/.test(n); // suffix kicks: Superkick, Bicycle Kick variants
  var grapple = /\b(suplex|slam|driver|bomb|lock|hold|throw|toss|piledriver|ddt)\w*\b/.test(n) ||
    /(breaker|buster|bomb|plex|lock)\b/.test(n);
  if (strike && !grapple) return "strike";
  if (grapple && !strike) return "grapple";
  return null;
}
/* Strike-or-grapple for a move: the `c` field first (2K26 moves carry
   "kneeling strike" / "kneeling grapple"), the name fallback when `c` is
   a position label with no kind signal. Both-signals or no-signal = null. */
function kindOf(m) {
  var c = " " + (m.c || "").toLowerCase() + " ";
  var grappleC = /\bgrapple\b/.test(c) || /\bclutch\b/.test(c) || /\bchoke\b/.test(c) || /\bhold\b/.test(c);
  var strikeC = /\bstrike\b/.test(c) || /\battack\b/.test(c);
  if (grappleC && !strikeC) return "grapple";
  if (strikeC && !grappleC) return "strike";
  if (grappleC && strikeC) return null;
  return nameKind(m);
}
function inputGroupFor(m, catId) {
  if (!m) return null;
  var gr = m.gr;
  switch (catId) {
    case "strike_stand":
      if (gr === "light") return "light";
      return null; // heavy needs the slot's direction — not in the data
    case "strike_run":
      return "*";
    case "grapple_front":
    case "grapple_back":
      if (gr === "light") return "light";
      if (gr === "strong" || gr === "heavy" || gr === "grapple") return "heavy";
      return null;
    case "corner":
      if (gr === "light") return "light";
      if (gr === "strong" || gr === "heavy") {
        var kc = kindOf(m);
        if (kc === "grapple") return null; // heavy grapple needs direction
        if (kc === "strike") return "heavy";
        return null;
      }
      return null;
    case "ground":
      if (gr === "sub") return "submission";
      if (gr === "light") { var k1 = kindOf(m); return k1 === "grapple" ? "light_grapple" : k1 === "strike" ? "light" : null; }
      if (gr === "strong" || gr === "heavy") { var k2 = kindOf(m); return k2 === "grapple" ? "heavy_grapple" : k2 === "strike" ? "heavy" : null; }
      return null;
    case "rope":
    case "apron":
      if (gr === "light") { var k3 = kindOf(m); return k3 === "grapple" ? "light_grapple" : k3 === "strike" ? "light" : null; }
      if (gr === "strong" || gr === "heavy") { var k4 = kindOf(m); return k4 === "grapple" ? "heavy_grapple" : k4 === "strike" ? "heavy" : null; }
      return null;
    default:
      return null;
  }
}
function inputFor(move, slot) {
  if (!move) return null;
  var catId = SLOT_TO_CAT[slot];
  if (!catId) catId = move.cat;
  var byCat = BUTTON_INPUTS[catId];
  if (!byCat) return null;
  var key = inputGroupFor(move, catId);
  if (key && byCat[key]) return byCat[key];
  if (byCat["*"]) return byCat["*"];
  return null;
}
/* Render an input token list as 2K does: coloured button glyphs, THEN
   between chained inputs, + for simultaneous presses. Tokens: A/B/X/Y,
   LS/RS/LT/RT/LB/RB, THEN, +, and "B/X" (either button). */
function glyphChain(tokens) {
  if (!tokens || !tokens.length) return "";
  var btn = { A: "a", B: "b", X: "x", Y: "y" };
  var mod = { LS: "ls", RS: "rs", LT: "lt", RT: "rt", LB: "lb", RB: "rb" };
  var out = "";
  tokens.forEach(function (t, i) {
    if (i) out += " ";
    if (t === "THEN") { out += '<span class="inp-then">THEN</span>'; return; }
    if (t === "+") { out += '<span class="inp-plus">+</span>'; return; }
    if (t.indexOf("/") >= 0) {
      var parts = t.split("/");
      parts.forEach(function (p, j) {
        if (j) out += '<span class="inp-plus">/</span>';
        out += glyph(btn[p] || "", p);
      });
      return;
    }
    if (btn[t]) out += glyph(btn[t], t);
    else if (mod[t]) out += glyph(mod[t], t);
    else out += '<span class="inp-then">' + esc(t) + "</span>";
  });
  return out;
}

/* ------------------------------------------------ AI settings ----------
   Per-MOVE AI behaviour (REFERENCE.md §8, grounded in the real 2K25 AI
   settings screenshots): Priority / Repetition / Timing, cycled with
   ◀ ▶. Combos have no AI settings — only individual moves do.
   Persisted per wrestler per slot: edits[id].ai[slot]. */
var AI_PRIORITY = ["Favorite", "Preferred", "Normal", "Low", "Very Low"];
var AI_REPETITION = ["Allow Repeats", "Only Once"];
/* Timing values confirmed in the screenshots: Any + Early Match Only.
   A late-match value is implied by the Ringside Report's Early/Late
   wording but NOT confirmed — not included (FEATURES_SPEC_2K.md §2.4). */
var AI_TIMING = ["Any", "Early Match Only"];
var AI_DEFAULTS = { priority: "Normal", repetition: "Allow Repeats", timing: "Any" };
/* Value descriptions: "Favorite" is verbatim from the 2K25 screenshot;
   Preferred/Low/Very Low follow the Ringside Report's official
   paraphrases ("higher chance of performing the attack" /
   "de-prioritize this move"); the rest are plain-English paraphrases
   in the same style — 2K's exact wording for them was not captured
   (FEATURES_SPEC_2K.md §2.2–2.4). */
var AI_DESC = {
  Favorite: "AI is very likely to perform this move when given the opportunity, and will sometimes go out of their way to create the opportunity.",
  Preferred: "AI will have a higher chance of performing the attack.",
  Normal: "AI will perform this move at the usual rate when the opportunity comes up.",
  Low: "AI will de-prioritize this move.",
  "Very Low": "AI will de-prioritize this move even more strongly.",
  "Allow Repeats": "AI may perform this move more than once in a match.",
  "Only Once": "AI will perform this move at most once per match.",
  Any: "AI may perform this move at any point in the match.",
  "Early Match Only": "AI will only perform this move early in the match.",
};
function aiFor(id, slot) {
  var a = edits[id] && edits[id].ai && edits[id].ai[String(slot)];
  return a ? { priority: a.priority || AI_DEFAULTS.priority,
    repetition: a.repetition || AI_DEFAULTS.repetition,
    timing: a.timing || AI_DEFAULTS.timing } : { priority: AI_DEFAULTS.priority,
    repetition: AI_DEFAULTS.repetition, timing: AI_DEFAULTS.timing };
}
function aiIsDefault(ai) {
  return ai.priority === AI_DEFAULTS.priority &&
    ai.repetition === AI_DEFAULTS.repetition && ai.timing === AI_DEFAULTS.timing;
}
/* Short summary for the slot card — only the parts that differ from the
   default, mirroring 2K's AI summary card (Priority/Repetition/Timing). */
function aiSummary(ai) {
  var parts = [];
  if (ai.priority !== AI_DEFAULTS.priority) parts.push(ai.priority.toUpperCase());
  if (ai.repetition !== AI_DEFAULTS.repetition) parts.push(ai.repetition === "Only Once" ? "ONCE" : ai.repetition.toUpperCase());
  if (ai.timing !== AI_DEFAULTS.timing) parts.push(ai.timing.toUpperCase());
  return parts.length ? "AI: " + parts.join(" · ") : "";
}
function cycleAi(ai, row, dir) {
  var lists = [AI_PRIORITY, AI_REPETITION, AI_TIMING];
  var keys = ["priority", "repetition", "timing"];
  var list = lists[row], key = keys[row];
  var i = list.indexOf(ai[key]);
  if (i < 0) i = 0;
  i = (i + dir + list.length) % list.length;
  ai[key] = list[i];
  return ai;
}

var state = {
  view: "roster",      // roster | moves | slots | finishers | signatures | combos | ai | copyfrom | practice-opts | practice
  wrestler: null,      // wrestler id once picked
  cat: null,           // 2K category id
  sub: null,           // subcategory id (standing only)
  rosterSel: null,     // selected row in the roster list
  rosterSearch: "",
  rosterLetter: "",
  holdsSel: null,
  openSlot: null,      // one-shot deep link: open the browser for this slot
  finSel: null,        // selected finisher slot id (select-then-act, 2K-style)
  sigSel: null,        // selected signature index
  slotSel: null,       // selected slot number on the slots view (select-then-act)
  aiSlot: null,        // slot whose AI settings are open (ai view)
  aiRow: 0,            // highlighted row in the AI panel (0 priority, 1 repetition, 2 timing)
  copySel: null,       // source wrestler id picked in copy-from
  copySearch: "",
  practiceOpp: null,   // opponent id for the practice session
  practiceMove: null,  // move id being tried in the practice session
  practiceMeter: "normal", // special meter: normal | full | finishers (2K Match Option)
  comboDir: null,      // selected combo direction (towards|neutral|away)
  sourceSel: null,     // source key picked in the source view (switcher)
  sourcePreview: null, // computed re-fill for sourceSel (refillPreview result)
};
var browser = null; // {kind:'slot'|'fin'|'sig'|'combo', slot, cat, sigIdx, finId, dir, sel, search, letter, shown, favOnly}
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
  toast._h = setTimeout(function () { t.classList.add("hidden"); }, 5000);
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
    ai: {}, combos: null,
  };
  return {
    id: b.id, name: b.name, promo: b.promo, style: b.style,
    slots: Object.assign({}, e.slots), unslotted: (e.unslotted || []).slice(),
    fin: e.fin, sig: (e.sig || []).slice(), spec: b.spec || [], fins: fins,
    ai: e.ai ? JSON.parse(JSON.stringify(e.ai)) : {},
    combos: e.combos ? JSON.parse(JSON.stringify(e.combos)) : null,
  };
}
function ensureEdits(id) {
  if (edits[id]) {
    if (!edits[id].fins) edits[id].fins = { inring1: edits[id].fin || null };
    if (!edits[id].ai) edits[id].ai = {};
    return edits[id];
  }
  var b = baseWrestler(id);
  var f = WRESTLERS[id];
  edits[id] = {
    slots: Object.assign({}, f.slots),
    unslotted: (f.unslotted || []).slice(),
    fin: b.fin, sig: (b.sig || []).slice(),
    fins: { inring1: b.fin || null },
    ai: {},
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
  if (v && ["roster", "moves", "slots", "finishers", "signatures", "combos", "ai", "copyfrom", "source", "practice-opts", "practice"].indexOf(v) >= 0) state.view = v;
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
  else if (state.view === "combos") sub = "MOVES / COMBOS";
  else if (state.view === "ai") sub = "AI SETTINGS";
  else if (state.view === "copyfrom") sub = "COPY FROM SUPERSTAR";
  else if (state.view === "source") sub = "MOVESET SOURCE";
  else if (state.view === "practice-opts") sub = "PRACTICE PLAY";
  else if (state.view === "practice") sub = "PRACTICE PLAY";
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
/* 2K's footer, per screen (REFERENCE.md §4/§5/§7/§8): the full prompt
   set, and every prompt is a working button except the two that describe
   gestures — SELECT on the slots view (tap a card) and CAMERA MOVE (drag
   the preview). v9 made PRACTICE PLAY, PREVIEW and SWAP MOVE real. */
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
    h += '<button class="fprompt" data-action="practice">' + glyph("ls", "LS") + "PRACTICE PLAY</button>";
  } else if (state.view === "slots") {
    /* 2K's slot footer: SELECT opens the browser for the highlighted
       slot, X PREVIEW plays its move (FEATURES_SPEC_2K.md §5.1). RESET
       TO DEFAULT lives on the MOVES view (X is PREVIEW here). */
    h += '<button class="fprompt" data-action="foot-select">' + glyph("a", "A") + "SELECT</button>";
    h += '<button class="fprompt" data-action="foot-back">' + glyph("b", "B") + "BACK</button>";
    h += '<button class="fprompt" data-action="foot-preview">' + glyph("x", "X") + "PREVIEW</button>";
    h += '<button class="fprompt" data-action="practice">' + glyph("ls", "LS") + "PRACTICE PLAY</button>";
  } else if (state.view === "finishers" || state.view === "signatures") {
    h += '<button class="fprompt" data-action="foot-select">' + glyph("a", "A") + "SELECT</button>";
    h += '<button class="fprompt" data-action="foot-back">' + glyph("b", "B") + "BACK</button>";
    h += '<button class="fprompt" data-action="foot-preview">' + glyph("x", "X") + "PREVIEW</button>";
    h += '<button class="fprompt" data-action="foot-swap">' + glyph("y", "Y") + "SWAP MOVE</button>";
    h += '<button class="fprompt" data-action="practice">' + glyph("ls", "LS") + "PRACTICE PLAY</button>";
    h += legend("rs", "RS", "CAMERA MOVE");
    h += '<button class="fprompt" data-action="cam-reset">' + glyph("rs", "RS") + "CAMERA RESET</button>";
  } else if (state.view === "ai") {
    /* 2K's AI footer: BACK + DEFAULT only (REFERENCE.md §8). */
    h += '<button class="fprompt" data-action="foot-back">' + glyph("b", "B") + "BACK</button>";
    h += '<button class="fprompt" data-action="ai-default">' + glyph("x", "X") + "DEFAULT</button>";
  } else if (state.view === "copyfrom") {
    h += '<button class="fprompt" data-action="copy-confirm">' + glyph("a", "A") + "SELECT</button>";
    h += '<button class="fprompt" data-action="foot-back">' + glyph("b", "B") + "BACK</button>";
  } else if (state.view === "source") {
    h += '<button class="fprompt" data-action="source-confirm">' + glyph("a", "A") + "SELECT</button>";
    h += '<button class="fprompt" data-action="foot-back">' + glyph("b", "B") + "BACK</button>";
  } else if (state.view === "combos") {
    h += '<button class="fprompt" data-action="foot-select">' + glyph("a", "A") + "SELECT</button>";
    h += '<button class="fprompt" data-action="foot-back">' + glyph("b", "B") + "BACK</button>";
    h += '<button class="fprompt" data-action="practice">' + glyph("ls", "LS") + "PRACTICE PLAY</button>";
  } else if (state.view === "practice-opts") {
    h += '<button class="fprompt" data-action="practice-start">' + glyph("a", "A") + "START</button>";
    h += '<button class="fprompt" data-action="foot-back">' + glyph("b", "B") + "BACK</button>";
  } else if (state.view === "practice") {
    h += '<button class="fprompt" data-action="practice-exit">' + glyph("b", "B") + "EXIT PRACTICE</button>";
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
  else if (state.view === "combos") h += renderCombos();
  else if (state.view === "ai") h += renderAI();
  else if (state.view === "copyfrom") h += renderCopyFrom();
  else if (state.view === "source") h += renderSource();
  else if (state.view === "practice-opts") h += renderPracticeOpts();
  else if (state.view === "practice") h += renderPractice();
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
  stopPreview();  // navigating away ends the preview (2K does the same)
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
      '<div class="drow"><span class="dl">MODEL</span><span class="dv">' + (KOC2_MODELS[sel.id] ? "KOC2 3D MODEL" : "NO 3D MODEL YET") + "</span></div>" +
      (PRIORITY ? '<div class="drow"><span class="dl">MOVESET</span><span class="dv">' + esc(sourceOrderText(sel.id)) + "</span></div>" : "") +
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
  /* v9: COMBOS + COPY FROM SUPERSTAR ride below 2K's 14 categories (and
     the SYSTEM extra) — Bannon-extra rows in the menu, never reordering
     2K's list. Combos assign 2K26 presets to the three direction slots
     (FEATURES_SPEC_2K.md §1); copy clones another wrestler's whole
     moveset onto this one (REFERENCE.md §1). */
  h += '<button class="k2-row" data-action="combos">' +
    '<span class="row-main"><span class="row-name">COMBOS</span></span>' +
    '<span class="row-meta">' + comboSetCount(state.wrestler) + "/3 SET</span></button>";
  h += '<button class="k2-row wrap-name" data-action="copyfrom">' +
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
  /* 2K's select-then-act: one slot card is always highlighted; footer
     SELECT opens the browser for it, X PREVIEW plays its move. Default
     = first filled card, else the first card. */
  if (state.slotSel === null || state.slotSel === undefined || slots.indexOf(state.slotSel) < 0) {
    var firstFilled = null;
    for (var fi = 0; fi < slots.length; fi++) { if (w.slots[String(slots[fi])]) { firstFilled = slots[fi]; break; } }
    state.slotSel = firstFilled !== null ? firstFilled : slots[0];
  }
  h += '<div class="slot-list">';
  slots.forEach(function (s) {
    var mid = w.slots[String(s)];
    var m = mid ? moveOf(mid) : null;
    var focusCls = state.slotSel === s ? " focus" : "";
    if (m) {
      var inp = inputFor(m, s);
      var aiSum = aiSummary(aiFor(state.wrestler, s));
      h += '<div class="slot-wrap"><button class="slot-card' + focusCls + '" data-action="slot" data-slot="' + s + '">' +
        '<div class="sc-num">SLOT ' + s + "</div>" +
        '<div class="sc-name">' + esc(m.n) + "</div>" +
        '<div class="sc-type">' + esc(slotType(m, s)) + "</div>" +
        (inp ? '<div class="sc-input">' + glyphChain(inp) + "</div>" : "") +
        (aiSum ? '<div class="sc-ai-sum">' + esc(aiSum) + "</div>" : "") +
        '<div class="sc-badges">' + clipDot(m) + badge(m.g) + "</div></button>" +
        '<button class="sc-ai" data-action="ai-open" data-slot="' + s + '" aria-label="AI settings">AI</button></div>';
    } else {
      h += '<div class="slot-wrap"><button class="slot-card' + focusCls + '" data-action="slot" data-slot="' + s + '">' +
        '<div class="sc-num">SLOT ' + s + "</div>" +
        '<div class="sc-name empty">EMPTY — TAP TO FILL</div>' +
        '<div class="sc-type">' + esc(slotType(null, s)) + "</div></button></div>";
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
  /* 2K's select-then-act: one card is always highlighted; SELECT / SWAP
     MOVE / PREVIEW in the footer act on it. Default = first filled card. */
  if (!state.finSel || !FIN_SLOTS.some(function (f) { return f.id === state.finSel; })) {
    var first = FIN_SLOTS.filter(function (f) { return !!finName(w, f.id); })[0];
    state.finSel = first ? first.id : FIN_SLOTS[0].id;
  }
  var h = '<div class="fp fp-fin"><div class="sec-title" style="font-size:12.5px">Finishers</div>';
  h += '<div class="slot-list">';
  FIN_SLOTS.forEach(function (f) {
    var name = finName(w, f.id);
    h += '<button class="slot-card fin-card' + (name ? " sel" : "") + (state.finSel === f.id ? " focus" : "") +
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
  if (state.sigSel === null || state.sigSel === undefined || state.sigSel < 0 || state.sigSel > 3) {
    var firstSig = -1;
    for (var j = 0; j < 4; j++) { if ((w.sig || [])[j]) { firstSig = j; break; } }
    state.sigSel = firstSig >= 0 ? firstSig : 0;
  }
  var h = '<div class="fp fp-fin"><div class="sec-title" style="font-size:12.5px">Signatures</div>';
  h += '<div class="slot-list">';
  for (var i = 0; i < 4; i++) {
    var s = (w.sig || [])[i];
    h += '<button class="slot-card fin-card' + (s ? " sel" : "") + (state.sigSel === i ? " focus" : "") +
      '" data-action="sig-slot" data-idx="' + i + '">' +
      '<div class="sc-name' + (s ? "" : " empty") + '">' +
      esc(s ? dispFin(s) : "EMPTY — TAP TO FILL") + "</div>" +
      '<div class="sc-role">SIGNATURE ' + (i + 1) + "</div>" +
      /* Signatures are RT + X on a full Momentum Meter — NOT the same
         button as finishers (RT + A), and Y is the reversal button
         (BUTTON_INPUTS_SPEC.md §2, confirmed by the official manual
         and every 2K26 guide). No 2K editor screenshot shows the
         signature glyph, so the card shows the execution input. */
      '<div class="sc-btn">RT+X</div></button>';
  }
  h += "</div></div>";
  return h;
}

/* ------------------------------------------------ AI settings view ----------
   2K's centred AI panel (REFERENCE.md §8): three rows, ◀ ▶ cycling, the
   selected value's explanation below (right on 2K's landscape), SAVE
   bar, footer BACK / DEFAULT. One panel per move — opened from the AI
   chip on a slot card. Edits live in a draft until SAVE commits them. */
var aiDraft = null;  // working copy while the AI panel is open
function renderAI() {
  var w = getWrestler(state.wrestler);
  var slot = state.aiSlot;
  var mid = slot !== null && slot !== undefined ? w.slots[String(slot)] : null;
  var m = mid ? moveOf(mid) : null;
  if (!m) { state.view = "slots"; return renderSlots(); }
  var ai = aiDraft || aiFor(state.wrestler, slot);
  var rows = [
    { label: "Priority", key: "priority", list: AI_PRIORITY },
    { label: "Repetition", key: "repetition", list: AI_REPETITION },
    { label: "Timing", key: "timing", list: AI_TIMING },
  ];
  var h = '<div class="fp fp-ai"><div class="sec-title">AI Settings</div>' +
    '<div class="ai-move">' + esc(m.n) + " — SLOT " + slot + "</div>";
  rows.forEach(function (r, i) {
    h += '<div class="ai-row' + (state.aiRow === i ? " sel" : "") + '">' +
      '<button class="ai-label" data-action="ai-row" data-row="' + i + '">' + esc(r.label) + "</button>" +
      '<span class="ai-val"><button class="ai-arrow" data-action="ai-prev" data-row="' + i + '" aria-label="Previous">&#9664;</button>' +
      '<span class="ai-val-text">' + esc(ai[r.key]) + "</span>" +
      '<button class="ai-arrow" data-action="ai-next" data-row="' + i + '" aria-label="Next">&#9654;</button></span></div>';
  });
  var selRow = rows[state.aiRow] || rows[0];
  var selVal = ai[selRow.key];
  h += '<div class="ai-explain"><div class="ai-explain-name">' + esc(selVal) + "</div>" +
    '<div class="ai-explain-text">' + esc(AI_DESC[selVal] || "") + "</div></div>";
  h += '<button class="save-bar" data-action="ai-save"><span class="hamb">&#9776;</span>SAVE</button></div>';
  return h;
}

/* ------------------------------------------------ copy-from-superstar -----
   2K's "Copy from a WWE Superstar" (REFERENCE.md §1): clone another
   wrestler's WHOLE moveset onto the one being edited, then tweak.
   Roster picker (current wrestler excluded) + a confirm strip showing
   what the copy brings over. Confirming REPLACES the current moveset
   (slots, finishers, signatures, combos, AI) — the strip says so. */
function renderCopyFrom() {
  var w = getWrestler(state.wrestler);
  var list = ROSTER.wrestlers.slice().sort(function (a, b) {
    var x = sortName(a.name), y = sortName(b.name);
    return x < y ? -1 : x > y ? 1 : 0;
  }).filter(function (b) { return b.id !== state.wrestler; });
  var q = state.copySearch.trim().toLowerCase();
  if (q) list = list.filter(function (b) { return b.name.toLowerCase().indexOf(q) >= 0; });
  if (!state.copySel && list.length) state.copySel = list[0].id;
  var sel = state.copySel ? metaWrestler(state.copySel) : null;
  var h = '<div class="fp fp-copy"><div class="sec-title">Copy From Superstar</div>' +
    '<div class="sec-sub">CLONE A WHOLE MOVESET ONTO ' + esc(w.name.toUpperCase()) + "</div>" +
    '<input id="copy-search" class="search" type="search" placeholder="Search wrestlers&hellip;" value="' +
    esc(state.copySearch) + '" autocomplete="off">';
  h += '<div class="k2-list">';
  list.forEach(function (b) {
    var n = slotCount(b.id);
    h += '<button class="k2-row' + (b.id === state.copySel ? " sel" : "") +
      '" data-action="copy-pick" data-id="' + b.id + '">' +
      '<span class="row-main"><span class="row-name">' + esc(b.name) + "</span>" +
      '<span class="row-sub">' + esc(b.promo || b.style || "") + "</span></span>" +
      '<span class="row-meta"><b>' + n + '</b>/358<br><span class="dim">SLOTS</span></span></button>';
  });
  if (!list.length) h += '<div class="note">No wrestler matches that search.</div>';
  h += "</div></div>";
  if (sel) {
    h += '<div class="fp fp-copy-detail"><div class="detail">' +
      '<div class="detail-name">' + esc(sel.name) + "</div>" +
      '<div class="detail-rows">' +
      '<div class="drow"><span class="dl">SLOTS</span><span class="dv">' + sel.slots_n + " / 358</span></div>" +
      '<div class="drow"><span class="dl">FINISHER</span><span class="dv">' + esc(sel.fin ? dispFin(sel.fin) : "—") + "</span></div>" +
      '<div class="drow"><span class="dl">COPIES</span><span class="dv">SLOTS + FINISHERS + SIGNATURES + AI</span></div>' +
      "</div>" +
      '<button class="cta" data-action="copy-confirm">COPY THIS MOVESET</button>' +
      '<div class="note" style="margin-top:6px">Replaces ' + esc(w.name) + "&rsquo;s current moveset. " +
      "RESET TO DEFAULT in the editor restores the real one.</div></div></div>";
  }
  return h;
}
/* Clone a whole moveset (slots, unslotted, fin, sig, fins, ai, combos)
   from another wrestler onto the current one. Loads the source's file
   first if it isn't cached yet. */
function copyMovesetFrom(sourceId) {
  var target = state.wrestler;
  if (!target || target === sourceId) return;
  function doCopy() {
    var src = getWrestler(sourceId);
    if (!src) { toast("That moveset didn't load — try again."); return; }
    var e = ensureEdits(target);
    e.slots = Object.assign({}, src.slots);
    e.unslotted = (src.unslotted || []).slice();
    delete e.source; /* a copied moveset is not a source switch */
    e.fin = src.fin;
    e.sig = (src.sig || []).slice();
    e.fins = Object.assign({}, src.fins);
    if (src.ai) e.ai = JSON.parse(JSON.stringify(src.ai));
    if (src.combos) e.combos = JSON.parse(JSON.stringify(src.combos));
    saveEdits();
    toast("Copied " + src.name + "'s moveset");
    go("moves", { cat: null, sub: null });
  }
  if (WRESTLERS[sourceId]) doCopy();
  else {
    ensureWrestler(sourceId);
    var t0 = Date.now();
    (function wait() {
      if (WRESTLERS[sourceId]) doCopy();
      else if (Date.now() - t0 < 15000) setTimeout(wait, 300);
      else toast("That moveset didn't load — try again.");
    })();
  }
}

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

/* ------------------------------------------------ combos data ------------
   2K26 combo presets (FEATURES_SPEC_2K.md §1): 117 named presets from
   MoveSetComboLinkersTable.jsfb. Editing is preset-level only — pick a
   named preset and assign it to one of the three direction slots
   (TOWARDS / NEUTRAL / AWAY). Each preset is a fixed package of chains
   (6 for 3x, 10 for 4x); each chain is a button sequence + one ender
   move. Per-preset chain→ender data exists only for Eddie Guerrero 1
   (the chain-data table location is UNCONFIRMED — spec §8 item 3), so
   other presets show their class's sequences with unknown enders, and
   presets with unknown class show the honest gap. */
var COMBOS = null;  // {presets, chains3x, chains4x, enders} from data/combos.json
var COMBO_DIRS = ["towards", "neutral", "away"];
function comboPreset(name) {
  if (!COMBOS || !name) return null;
  for (var i = 0; i < COMBOS.presets.length; i++) {
    if (COMBOS.presets[i].name === name) return COMBOS.presets[i];
  }
  return null;
}
function comboChains(preset) {
  if (!COMBOS || !preset || !preset.cls) return null;
  return preset.cls === "3x" ? COMBOS.chains3x : COMBOS.chains4x;
}
function comboEnders(name) {
  return (COMBOS && COMBOS.enders && COMBOS.enders[name]) || null;
}
/* The wrestler's combos: {towards, neutral, away} preset names (or null).
   Stored in edits[id].combos; no wrestler ships with combos yet (the
   app has no per-wrestler combo data — CharMoveSetDataTable's combo
   field is UNCONFIRMED), so all three slots start empty. */
function wrestlerCombos(id) {
  var w = getWrestler(id);
  var c = (w && w.combos) || {};
  return { towards: c.towards || null, neutral: c.neutral || null, away: c.away || null };
}
function comboSetCount(id) {
  var c = wrestlerCombos(id);
  var n = 0;
  COMBO_DIRS.forEach(function (d) { if (c[d]) n++; });
  return n;
}

/* ------------------------------------------------ combos view -------------
   2K's assigned-combo list (FEATURES_SPEC_2K.md §1.4, Screen A): three
   direction slot cards (preset name + direction + 3x/4x badge), the
   chain breakdown for the selected preset below, ACCEPT bar, footer
   SELECT / BACK / PRACTICE PLAY. Portrait adaptation: cards top,
   breakdown bottom (same pattern as copy/practice). */
function renderCombos() {
  var w = getWrestler(state.wrestler);
  var combos = wrestlerCombos(state.wrestler);
  /* Default selection: first assigned direction, else TOWARDS. */
  if (!state.comboDir || COMBO_DIRS.indexOf(state.comboDir) < 0) {
    state.comboDir = combos.towards ? "towards" : combos.neutral ? "neutral" : combos.away ? "away" : "towards";
  }
  var h = '<div class="fp fp-combos"><div class="sec-title">Combos</div>' +
    '<div class="sec-sub">' + esc(w.name.toUpperCase()) + " — " + comboSetCount(state.wrestler) + "/3 SET</div>";
  h += '<div class="slot-list">';
  COMBO_DIRS.forEach(function (d) {
    var name = combos[d];
    var p = name ? comboPreset(name) : null;
    h += '<button class="slot-card fin-card' + (name ? " sel" : "") + (state.comboDir === d ? " focus" : "") +
      '" data-action="combo-dir" data-dir="' + d + '">' +
      '<div class="sc-name' + (name ? "" : " empty") + '">' + esc(name || "EMPTY — TAP TO FILL") + "</div>" +
      '<div class="sc-role">' + d.toUpperCase() + "</div>" +
      (p && p.cls ? '<div class="sc-badge-cls ' + (p.cls === "3x" ? "cls3" : "cls4") + '">' + p.cls + "</div>" : "") +
      "</button>";
  });
  h += "</div>";
  h += '<button class="save-bar" data-action="combos-accept"><span class="hamb">&#9776;</span>ACCEPT</button></div>';
  /* Chain breakdown for the selected direction's preset. */
  var selName = combos[state.comboDir];
  var selPreset = selName ? comboPreset(selName) : null;
  h += '<div class="fp fp-combo-detail"><div class="detail">';
  if (!selName) {
    h += '<div class="detail-name">' + state.comboDir.toUpperCase() + " — EMPTY</div>" +
      '<div class="note">Tap the slot to pick a combo preset for this direction.</div>';
  } else {
    var chains = comboChains(selPreset);
    var enders = comboEnders(selName);
    h += '<div class="detail-name">' + esc(selName) + "</div>" +
      '<div class="detail-rows"><div class="drow"><span class="dl">DIRECTION</span><span class="dv">' + state.comboDir.toUpperCase() + "</span></div>" +
      '<div class="drow"><span class="dl">CHAINS</span><span class="dv">' + (chains ? chains.length : "?") + "</span></div></div>";
    if (!COMBOS) {
      h += '<div class="loading">LOADING COMBO DATA&hellip;</div>';
    } else if (!chains) {
      h += '<div class="note">This preset&rsquo;s chain data isn&rsquo;t decoded yet — the length class (3x/4x) isn&rsquo;t in the 2K26 linker table, and the chain-data table hasn&rsquo;t been located. The preset still assigns; its chains show here when the data lands.</div>';
    } else {
      h += '<div class="combo-chains">';
      chains.forEach(function (seq, i) {
        h += '<div class="combo-chain"><span class="combo-seq">' + glyphChain(seq) + "</span>" +
          '<span class="combo-arrow">&rarr;</span>' +
          '<span class="combo-ender">' + esc(enders ? enders[i] : "—") + "</span></div>";
      });
      h += "</div>";
      if (!enders) h += '<div class="note">Chain sequences confirmed for the ' + selPreset.cls + ' class; the ender moves for this preset aren&rsquo;t decoded yet.</div>';
      h += '<div class="combo-legend"><span class="lg">' + glyphChain(["X"]) + ' LIGHT</span> ' +
        '<span class="lg">' + glyphChain(["A"]) + ' HEAVY</span> ' +
        '<span class="lg">' + glyphChain(["B"]) + ' GRAB</span></div>';
    }
  }
  h += "</div></div>";
  return h;
}

/* ------------------------------------------------ practice options --------
   2K's practice match options (moveset_practice_match_options): pick
   the opponent, then START. The session itself is the practice view. */
function renderPracticeOpts() {
  var w = getWrestler(state.wrestler);
  var list = ROSTER.wrestlers.slice().sort(function (a, b) {
    var x = sortName(a.name), y = sortName(b.name);
    return x < y ? -1 : x > y ? 1 : 0;
  }).filter(function (b) { return b.id !== state.wrestler; });
  if (!state.practiceOpp && list.length) state.practiceOpp = list[0].id;
  var opp = state.practiceOpp ? baseWrestler(state.practiceOpp) : null;
  var h = '<div class="fp fp-practice"><div class="sec-title">Practice Play</div>' +
    '<div class="sec-sub">PICK AN OPPONENT</div>';
  h += '<div class="k2-list">';
  list.forEach(function (b) {
    h += '<button class="k2-row' + (b.id === state.practiceOpp ? " sel" : "") +
      '" data-action="practice-opp" data-id="' + b.id + '">' +
      '<span class="row-main"><span class="row-name">' + esc(b.name) + "</span>" +
      '<span class="row-sub">' + esc(b.promo || b.style || "") + "</span></span></button>";
  });
  h += "</div></div>";
  if (opp) {
    h += '<div class="fp fp-pv-detail"><div class="detail">' +
      '<div class="pv-vs">' + esc(w.name) + " <span>VS</span> " + esc(opp.name) + "</div>" +
      '<div class="detail-rows">' +
      '<div class="drow"><span class="dl">MODE</span><span class="dv">MOVE TRIAL</span></div>' +
      '<div class="drow"><span class="dl">RULES</span><span class="dv">FREE PRACTICE — NO PIN, NO COUNT</span></div>' +
      "</div>" +
      /* 2K's Special Meter match option (FEATURES_SPEC_2K.md §4.2):
         FULL fills the meter (test signature timing), FINISHERS stocks
         finishers (test finisher timing). The setting is stored and
         shown in the session; its gameplay effect (meter-gated moves)
         comes with a real match — the trial list doesn't gate moves. */
      '<div class="meter-pick"><span class="meter-label">SPECIAL METER</span>' +
      ["normal", "full", "finishers"].map(function (mt) {
        return '<button class="meter-btn' + (state.practiceMeter === mt ? " sel" : "") +
          '" data-action="practice-meter" data-meter="' + mt + '">' + mt.toUpperCase() + "</button>";
      }).join("") + "</div>" +
      '<button class="cta" data-action="practice-start">START PRACTICE</button></div></div>';
  }
  return h;
}

/* ------------------------------------------------ practice session --------
   The practice ring: both bodies staged facing each other, and the
   wrestler's moveset as a trial list. Tap a move to try it — the clip
   plays when one exists for the move; otherwise the move card shows
   with the pending state (no fake animation, ever). */
function renderPractice() {
  var w = getWrestler(state.wrestler);
  var opp = state.practiceOpp ? baseWrestler(state.practiceOpp) : null;
  var h = '<div class="fp fp-practice fp-practice-session"><div class="sec-title">Practice</div>' +
    '<div class="sec-sub">' + esc(w.name.toUpperCase()) + (opp ? " VS " + esc(opp.name.toUpperCase()) : "") +
    (state.practiceMeter !== "normal" ? " · METER " + state.practiceMeter.toUpperCase() : "") + "</div>";
  if (!LIB_READY) {
    h += '<div class="loading">LOADING MOVES&hellip;</div></div>';
    return h;
  }
  var cats = [];
  CATS_2K.forEach(function (c) {
    if (c.kind) return;
    var slots = [];
    if (c.subs) c.subs.forEach(function (s) { slots = slots.concat(catSlots(c, s.id)); });
    else slots = catSlots(c);
    var filled = slots.filter(function (s) { return !!w.slots[String(s)]; });
    if (filled.length) cats.push({ label: c.label, slots: filled });
  });
  h += '<div class="k2-list">';
  cats.forEach(function (c) {
    h += '<div class="br-sec">' + esc(c.label) + "</div>";
    c.slots.forEach(function (s) {
      var m = moveOf(w.slots[String(s)]);
      if (!m) return;
      h += '<button class="k2-row' + (state.practiceMove === w.slots[String(s)] ? " sel" : "") +
        '" data-action="practice-try" data-id="' + w.slots[String(s)] + '" data-slot="' + s + '">' +
        '<span class="row-main"><span class="row-name">' + esc(m.n) + "</span>" +
        '<span class="row-sub">' + esc(slotType(m, s)) + "</span></span>" +
        '<span class="row-meta">SLOT ' + s + "</span></button>";
    });
  });
  h += "</div></div>";
  /* Selected-move card: input, type, and the try button. */
  var pm = state.practiceMove ? moveOf(state.practiceMove) : null;
  if (pm) {
    var pslot = null;
    Object.keys(w.slots).forEach(function (k) { if (w.slots[k] === state.practiceMove) pslot = parseInt(k, 10); });
    var pinp = pslot !== null ? inputFor(pm, pslot) : null;
    h += '<div class="fp fp-pv-detail"><div class="detail">' +
      '<div class="detail-name">' + esc(pm.n) + "</div>" +
      '<div class="detail-rows">' +
      '<div class="drow"><span class="dl">INPUT</span><span class="dv">' + (pinp ? glyphChain(pinp) : "—") + "</span></div>" +
      '<div class="drow"><span class="dl">TYPE</span><span class="dv">' + esc(pslot !== null ? slotType(pm, pslot) : (pm.c || "")) + "</span></div>" +
      "</div>" +
      '<button class="cta" data-action="practice-try-go" data-id="' + state.practiceMove + '">TRY THIS MOVE</button></div></div>';
  }
  return h;
}

/* ------------------------------------------------ move browser (2K swap screen) */
function browserPool() {
  var ids;
  if (browser.kind === "combo") {
    /* Combo browser lists preset NAMES (they are the ids here). */
    if (!COMBOS) return [];
    return COMBOS.presets.map(function (p) { return p.name; }).sort(function (a, b) { return a.localeCompare(b); });
  }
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
  if (browser.kind === "combo") {
    if (q) ids = ids.filter(function (nm) { return nm.toLowerCase().indexOf(q) >= 0; });
    if (browser.letter) ids = ids.filter(function (nm) { return nm.toUpperCase().indexOf(browser.letter) === 0; });
    return ids;
  }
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
  } else if (browser.kind === "combo") {
    browser.sel = wrestlerCombos(state.wrestler)[browser.dir] || null;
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
  stopPreview();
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
  if (browser.kind === "combo") {
    /* Combo cards: name + 3x/4x badge only — no body diagram or
       attribute lines on combo cards in 2K. */
    var curP = wrestlerCombos(state.wrestler)[browser.dir] || null;
    var selP = browser.sel === "__none__" ? null : browser.sel;
    var selPreset = selP ? comboPreset(selP) : null;
    var curPreset = curP ? comboPreset(curP) : null;
    $("br-add-name").textContent = selP || (browser.sel === "__none__" ? "— NO COMBO —" : "Pick a preset");
    $("br-add-attr").innerHTML = selPreset && selPreset.cls ?
      '<span class="br-cls ' + (selPreset.cls === "3x" ? "cls3" : "cls4") + '">' + selPreset.cls + "</span>" : "";
    $("br-add-body").innerHTML = "";
    $("br-rep-name").textContent = curP || "— EMPTY SLOT —";
    $("br-rep-attr").innerHTML = curPreset && curPreset.cls ?
      '<span class="br-cls ' + (curPreset.cls === "3x" ? "cls3" : "cls4") + '">' + curPreset.cls + "</span>" : "";
    $("br-rep-body").innerHTML = "";
    $("br-confirm").disabled = !browser.sel || browser.sel === curP || (browser.sel === "__none__" && !curP);
    $("br-clear").classList.add("hidden");
    return;
  }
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
  $("br-fav-filter").classList.toggle("hidden", browser.kind === "combo");
  $("br-search").placeholder = browser.kind === "combo" ? "Search presets…" : "Search moves…";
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
  h += '<div class="br-sec">' + (browser.kind === "combo" ? "COMBO PRESETS" : "FULL LIBRARY") + "</div>";
  if (browser.kind === "combo" && !q && !browser.letter) {
    /* 2K's linker table has a blank row 0 (the "no combo" entry) — the
       browser shows it as a clear row at the top of the list. */
    h += '<div class="br-row' + (browser.sel === "__none__" ? " sel" : "") + '" data-action="br-pick" data-id="__none__">' +
      '<span class="br-name dim">— NO COMBO —</span></div>';
  }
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
  if (!ids.length && !yours.length) h += '<div class="note">' + (browser.kind === "combo" ? "No presets match." : "No moves match.") + "</div>";
  $("br-list").innerHTML = h;
  renderCompare();
}
function browserRow(id) {
  if (browser.kind === "combo") {
    /* Preset row: name + 3x (green) / 4x (blue) badge, as in 2K's combo
       browser. No badge when the class is unknown — never guessed. */
    var p = comboPreset(id);
    return '<div class="br-row' + (browser.sel === id ? " sel" : "") + '" data-action="br-pick" data-id="' + esc(id) + '">' +
      '<span class="br-name">' + esc(id) + "</span>" +
      (p && p.cls ? '<span class="br-cls ' + (p.cls === "3x" ? "cls3" : "cls4") + '">' + p.cls + "</span>" : "") + "</div>";
  }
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
  if (browser.kind === "combo") {
    var e = ensureEdits(state.wrestler);
    if (!e.combos) e.combos = { towards: null, neutral: null, away: null };
    e.combos[browser.dir] = browser.sel === "__none__" ? null : browser.sel;
    saveEdits();
    toast(browser.sel === "__none__" ? "Combo cleared" : "Saved — " + browser.sel);
    closeBrowser();
    return;
  }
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
/* KoC2 per-wrestler display models (see KOC2_MODELS): cached by id so
   switching wrestlers never re-downloads; previewSwap tracks the
   preview-playback body swap (startPreview/stopPreview). */
var koc2Cache = {}, koc2Loading = {}, koc2Failed = {}, koc2BaseY = {};
var previewSwap = false;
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

/* ------------------------------------------------ Stage 3: _staging.ring --
   The preview player used to stage every move on one fixed hardcode
   (attacker (0.5, 1.0), receiver (-0.5, -1.0), mat height matY()).
   It now reads staging in this order per preview:
     (1) the pair file's _staging, when the clip is a pair — the pair
         file's ring origin + yaw-rotated receiver offset (same rule
         as the game file's PR #595 staging: yaw rotates the pair
         layout, not the facing);
     (2) the slot's surface from data/staging.json (the PR #595
         registry, trimmed: 12 surfaces, 358 slots) — the pair is
         centred on the surface's origin with the standard layout;
     (3) STAGING_FALLBACK below — the old hardcode, kept as the
         documented fallback (taunts and unmapped slots have no
         surface; finisher/signature and practice-trial previews
         resolve no numbered slot).
   Ground height is clip-space ground_y on top of matY(): mat top 0,
   arena floor (ringside, barricade, tables, ramp) -1.067.
   Facing is unchanged: faceTarget + the -90° correction still aim
   the bodies at each other; yaw rotates POSITIONS, not facing.
   Practice staging (±1.0, 0) is NOT staged here — practice is a
   fixed face-off, not a move preview (see setPracticeStaging). */
var STAGING = null;        // {surfaces:[{id, ground_y_clip, origin, slots}]} from data/staging.json
var previewStaging = null; // resolved staging for the preview now playing (or null)
/* The pre-Stage-3 hardcode, kept as the documented fallback — the
   display home the bodies return to when a preview stops. */
var STAGING_FALLBACK = { ax: 0.5, az: 1.0, rx: -0.5, rz: -1.0, groundY: 0, yawDeg: 0, surface: "mat_center", source: "fallback" };
/* Rotate a point (x, z) by deg about the origin, standard math
   rotation (x' = x cos − z sin, z' = x sin + z cos). Verified against
   the registry's solved pair animit_55256__080: origin [2.6, 0, 1.849],
   yaw 290°, receiver.position [-0.8294, 0.0006, -0.022] → receiver_t0
   [2.296, 2.621]. */
function rot2D(x, z, deg) {
  var r = deg * Math.PI / 180, c = Math.cos(r), s = Math.sin(r);
  return [x * c - z * s, x * s + z * c];
}
function stagingSurfaceForSlot(slot) {
  if (!STAGING || !STAGING.surfaces || slot === null || slot === undefined) return null;
  for (var i = 0; i < STAGING.surfaces.length; i++) {
    if (STAGING.surfaces[i].slots.indexOf(slot) >= 0) return STAGING.surfaces[i];
  }
  return null;
}
/* Which numbered slot of the current wrestler holds this move (or null
   — finishers/signatures are names, not numbered slots). */
function slotForMove(moveId) {
  var w = state.wrestler ? getWrestler(state.wrestler) : null;
  if (!w || !w.slots) return null;
  var keys = Object.keys(w.slots);
  for (var i = 0; i < keys.length; i++) {
    if (w.slots[keys[i]] === moveId) return parseInt(keys[i], 10);
  }
  return null;
}
/* The preview bodies are fitObject-scaled (the Bannon GLB is fitted to
   a 2.3 m box, scale ~1.23x) while the ring is real 2K26 scale (metres).
   A pair file's receiver offset is in move-space metres (2K26 rig
   scale), so the offset must be scaled by the body scale to place the
   receiver's (scaled) armature at the right world spot — the v14 rule
   (PREVIEW_CLIPS.md: "offset scaled by the body's fitObject scale").
   The ring/surface origins themselves are ring metres and stay
   unscaled; only the receiver offset scales. Without this the receiver
   sits ~22% too close (0.41 m on the Snap German's -1.82 m offset) and
   the pair plays off-contact. */
function previewBodyScale() {
  if (typeof bannonModel !== "undefined" && bannonModel && bannonModel.scale && bannonModel.scale.x) return bannonModel.scale.x;
  return 1;
}
function resolvePreviewStaging(moveId, clip) {
  var st = clip && clip._staging;
  var surf = stagingSurfaceForSlot(slotForMove(moveId));
  if (st && st.ring && st.ring.origin) {
    /* (1) Pair file: attacker at the pair origin, receiver at the
       origin + the yaw-rotated receiver offset. The ring origin is
       [x, ground_y, z] with yaw_deg / ground_y as sibling fields
       (fixed_pairs form); the 4-element [x, ground_y, z, yaw_deg]
       array form from the registry frame note is accepted too. */
    var o = st.ring.origin, yaw = st.ring.yaw_deg || 0;
    var gy = (typeof st.ring.ground_y === "number") ? st.ring.ground_y : 0;
    if (o.length >= 4) { gy = o[1]; yaw = o[3]; }
    var rp = (st.receiver && st.receiver.position) || [-1, 0, -2];
    var rr = rot2D(rp[0], rp[2], yaw);
    var _bs = previewBodyScale();
    rr = [rr[0] * _bs, rr[1] * _bs];
    return { ax: o[0], az: o[2], rx: o[0] + rr[0], rz: o[2] + rr[1],
      groundY: gy, yawDeg: yaw, surface: st.ring.zone || "pair", source: "pair" };
  }
  /* The slot surface's origin + ground, for the cases below. The pair
     is centred on the origin with the standard layout when the clip
     carries no receiver offset of its own. */
  var org = (surf && surf.origin) || [0, 0, 0];
  var sgy = surf ? (surf.ground_y_clip || 0) : 0;
  var sid = surf ? surf.id : "mat_center";
  if (st && st.receiver && st.receiver.position) {
    /* (1b) Pair file with a receiver offset but no measured ring origin
       (owner captures): the attacker keeps the standard layout spot on
       the slot surface, and the receiver offset is applied relative to
       him — the pair file's offset is the measured half of the pair. */
    var rp2 = st.receiver.position, yaw2 = st.receiver.yaw_deg || 0;
    var rr2 = rot2D(rp2[0], rp2[2], yaw2);
    var _bs2 = previewBodyScale();
    rr2 = [rr2[0] * _bs2, rr2[1] * _bs2];
    var ax2 = org[0] + STAGING_FALLBACK.ax, az2 = org[2] + STAGING_FALLBACK.az;
    return { ax: ax2, az: az2, rx: ax2 + rr2[0], rz: az2 + rr2[1],
      groundY: sgy, yawDeg: yaw2, surface: sid, source: "pair-receiver" };
  }
  if (surf) {
    /* (2) Slot surface: the standard pair layout centred on the
       surface's origin (or on the ring centre when the registry
       measures no origin for that surface — ground_y still applies). */
    return { ax: org[0] + STAGING_FALLBACK.ax, az: org[2] + STAGING_FALLBACK.az,
      rx: org[0] + STAGING_FALLBACK.rx, rz: org[2] + STAGING_FALLBACK.rz,
      groundY: sgy, yawDeg: 0, surface: sid, source: "surface" };
  }
  /* (3) Fallback: the old hardcode. */
  return Object.assign({}, STAGING_FALLBACK);
}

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
  setPracticeStaging(state.view === "practice");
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
    samplePreview();  // v9: drive the playing preview clip into the skeletons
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
  if (style === "legacy") return { ring: "models/bannon_ring.glb", barricade: null };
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
  /* Same for any loaded KoC2 display model. */
  Object.keys(koc2Cache).forEach(function (id) {
    if (typeof koc2BaseY[id] === "number") koc2Cache[id].position.y = koc2BaseY[id] + matY();
  });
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
    else if (n.indexOf("turnbuckle_cover") === 0) o.material = mat2k26("pad", { color: 0xd21f2c, roughness: 0.7 });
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
      o.material = mat2k26("curtain", { color: 0x1a1a20, roughness: 1.0, side: THREE.DoubleSide });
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
      o.material = mat2k26("rafter", { color: 0x101114, roughness: 0.8, metalness: 0.4, side: THREE.DoubleSide });
    else if (n.indexOf("shell_glass") === 0)
      /* Suite glass: OPAQUE dark, never transparent. The first pass
         used opacity 0.3, and the two giant (55 m) transparent walls
         sorted against the rafters into a shattered-glass mess. Dark
         tinted glass reads right and sorts cleanly. */
      o.material = mat2k26("glass", { color: 0x1a222c, roughness: 0.15, metalness: 0.8,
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
      o.material = mat2k26("bowl", { color: 0x232428, roughness: 0.95, side: THREE.DoubleSide });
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
/* Which KoC2 model (if any) should be on display right now: the
   selected wrestler's, unless a preview clip owns the ring body
   (previewSwap — clips drive Mixamo bone names, which the KoC2 rig
   doesn't have) or practice is staging both Bannon bodies. */
function displayKoc2Id() {
  if (previewSwap) return null;
  if (state.view === "practice") return null;
  var id = state.wrestler;
  return (id && KOC2_MODELS[id] && !koc2Failed[id]) ? id : null;
}
/* Load the Bannon body (no scene add): the preview player needs it even
   while a KoC2 model is on display, and the display path needs it as
   the fallback. Idempotent — the load callback seats it only if Bannon
   is the current display body. */
function ensureBannonModel() {
  if (bannonModel || bannonFailed || bannonLoading) return;
  bannonLoading = true;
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
    gltf.scene.position.z = STAGING_FALLBACK.az;
    gltf.scene.position.x = STAGING_FALLBACK.ax;
    bannonModel = gltf.scene;
    bannonLoading = false;
    var chip = $("model-loading");
    if (chip) chip.classList.add("hidden");
    if (ringMode === "bannon" && !displayKoc2Id()) modelGroup.add(bannonModel);
    render();
  }, undefined, function () { bannonFailed = true; bannonLoading = false; var chip = $("model-loading"); if (chip) chip.classList.add("hidden"); render(); });
}
function setRingModel(which) {
  ringMode = which;
  var chip = $("model-loading");
  if (!modelGroup) return;
  while (modelGroup.children.length) modelGroup.remove(modelGroup.children[0]);
  if (which !== "bannon") { if (chip) chip.classList.add("hidden"); return; }
  var kid = displayKoc2Id();
  if (kid) {
    /* The selected wrestler's own KoC2 model is the display body.
       Bannon still loads in the background — previews swap him in. */
    ensureBannonModel();
    if (koc2Cache[kid]) {
      modelGroup.add(koc2Cache[kid]);
      if (chip) chip.classList.add("hidden");
      return;
    }
    if (koc2Loading[kid]) { if (chip) chip.classList.remove("hidden"); return; }
    koc2Loading[kid] = true;
    if (chip) chip.classList.remove("hidden");
    new THREE.GLTFLoader().load("models/koc2/" + kid + ".glb", function (gltf) {
      fitObject(gltf.scene, 2.3);
      /* KoC2 GLBs are Y-up meters, rest pose, feet at y~0 — fitObject
         seats them the same way as Bannon. They face +Z (measured
         from the mesh: nose/toe box on +Z), i.e. straight at the
         camera — no rotation needed, unlike Bannon (+X). */
      koc2BaseY[kid] = gltf.scene.position.y;
      gltf.scene.position.y = koc2BaseY[kid] + matY();
      gltf.scene.position.z = STAGING_FALLBACK.az;
      gltf.scene.position.x = STAGING_FALLBACK.ax;
      koc2Cache[kid] = gltf.scene;
      koc2Loading[kid] = false;
      if (chip) chip.classList.add("hidden");
      /* Seat it only if it's still the wanted display model — the
         user may have switched wrestlers or started a preview
         while it loaded. */
      if (ringMode === "bannon" && displayKoc2Id() === kid) modelGroup.add(koc2Cache[kid]);
      render();
    }, undefined, function () {
      koc2Failed[kid] = true; koc2Loading[kid] = false;
      if (chip) chip.classList.add("hidden");
      render();  // re-evaluates: displayKoc2Id() is null now → Bannon
    });
    return;
  }
  if (bannonModel) {
    modelGroup.add(bannonModel);
    if (chip) chip.classList.add("hidden");
    return;
  }
  if (bannonFailed) { if (chip) chip.classList.add("hidden"); return; }
  if (chip) chip.classList.remove("hidden");
  ensureBannonModel();
}

/* ------------------------------------------------ move preview player -----
   PREVIEW CLIPS — see app/PREVIEW_CLIPS.md for the format contract.
   The player fetches data/previews/<moveId>.json when PREVIEW is
   pressed and plays the keyframe tracks on the Bannon model's Mixamo
   skeleton in the animate loop. No clip file (404) = the pending
   state — the player NEVER fakes a move. Clips come from the
   animation-diagnosis lane (German Suplex proof first). */
var preview = null;   // { moveId, clip, start, bones: {attacker, receiver}, base: {...} }
var previewCache = {}; // moveId -> clip object (or false = no clip yet)
var oppModel = null, oppLoading = false, oppFailed = false, oppGroup = null, oppBaseY = null;
var practiceStaged = false;

/* three.js GLTFLoader sanitizes node names on load (whitespace -> _,
   strip [] . : /) — the loaded Bannon bones are `mixamorigHips`, not the
   GLB's `mixamorig:Hips`. Clips in either form play: sanitize track names
   the same way before lookup. Mirrors assemble_preview.py's
   sanitize_bone_name; idempotent, so the 4,831 live no-colon clips are
   unaffected. v11: lets lane-B retargeted clips (exported per the
   PREVIEW_CLIPS.md contract, colon form) play without re-export. */
function sanitizeTrackName(name) {
  return String(name).replace(/\s/g, "_").replace(/[\[\].:\/]/g, "");
}
function previewBonesFor(model) {
  var map = {};
  model.traverse(function (o) { if (o.isBone) map[o.name] = o; });
  return map;
}
function storeBase(bones) {
  var base = {};
  Object.keys(bones).forEach(function (n) {
    base[n] = { q: bones[n].quaternion.clone(), p: bones[n].position.clone() };
  });
  return base;
}
function restoreBase(bones, base) {
  Object.keys(base).forEach(function (n) {
    if (bones[n]) { bones[n].quaternion.copy(base[n].q); bones[n].position.copy(base[n].p); }
  });
}
/* Second load of the Bannon GLB for the receiver body (and the practice
   opponent). A fresh load = an independent skeleton; plain .clone()
   would share the skeleton and pose the original. Lives in its own
   group so setRingModel's modelGroup clear can't drop it. */
function ensureOpponentModel(cb) {
  if (oppModel) { if (cb) cb(oppModel); return; }
  if (oppFailed) { if (cb) cb(null); return; }
  if (oppLoading) { if (cb) setTimeout(function () { ensureOpponentModel(cb); }, 300); return; }
  oppLoading = true;
  new THREE.GLTFLoader().load("models/BANNON_repaired.glb", function (gltf) {
    fitObject(gltf.scene, 2.3);
    /* Stage 3: the receiver spawns on the staging for the preview in
       flight (or the fallback spot when none is — practice, or a
       preview whose clip has no staging). The startPreview callback
       re-asserts the exact spot for its own clip once loaded. */
    oppBaseY = gltf.scene.position.y;
    var _st = previewStaging || STAGING_FALLBACK;
    gltf.scene.position.x = _st.rx;
    gltf.scene.position.z = _st.rz;
    gltf.scene.position.y = oppBaseY + matY() + _st.groundY;
    oppModel = gltf.scene;
    oppLoading = false;
    if (!oppGroup) { oppGroup = new THREE.Group(); scene.add(oppGroup); }
    oppGroup.add(oppModel);
    oppModel.visible = false;
    if (cb) cb(oppModel);
  }, undefined, function () { oppFailed = true; oppLoading = false; if (cb) cb(null); });
}
function previewChip(text, playing) {
  var chip = $("pv-chip");
  if (!chip) return;
  if (!text) { chip.classList.add("hidden"); chip.textContent = ""; return; }
  chip.textContent = text;
  chip.classList.remove("hidden");
  chip.classList.toggle("playing", !!playing);
  var btn = $("br-preview");
  if (btn) btn.classList.toggle("playing", !!playing);
}
/* Auto-play on select (Mars's 2026-11-21 move-previews order): tapping a
   move anywhere — browser row, slot card, finisher/signature card,
   practice trial row — plays it on the preview body, the way 2K plays
   the highlighted move in the ring. Quiet: no toast when no clip exists
   yet (the chip says it); never toggles off an already-playing move.
   2K's own documented flow is press-X-to-preview (GameRant 2K25 guide);
   Mars asked for play-on-select, so select plays AND X stays as the
   explicit replay/toggle control. */
function autoPlay(moveId) {
  if (!moveId) return;
  startPreview(moveId, { quiet: true, toggle: false });
}
/* Finisher/signature names are strings, not library ids — resolve through
   the name map for preview lookup. No match = no clip yet (null). */
function finMoveId(wid, finId) {
  var pname = finName(getWrestler(wid), finId);
  return pname ? (NAME_TO_MOVE[pname.toLowerCase()] || null) : null;
}
function sigMoveId(wid, idx) {
  var pname = (getWrestler(wid).sig || [])[idx];
  return pname ? (NAME_TO_MOVE[pname.toLowerCase()] || null) : null;
}
var _pendingChipTimer = null;
/* Yaw (about Y) of a model node, as cos/sin — captured once at play
   time so the Hips-p world offset can be rotated into the node's local
   frame (see samplePreview). The node is yaw-only (lookAt + rotateY),
   so the YXZ yaw is the whole rotation. */
function nodeYawCS(model) {
  if (!model || !model.quaternion) return { c: 1, s: 0 };
  var e = new THREE.Euler().setFromQuaternion(model.quaternion, "YXZ");
  return { c: Math.cos(e.y), s: Math.sin(e.y) };
}
function startPreview(moveId, opts) {
  opts = opts || {};
  if (!moveId) return;
  var m = moveOf(moveId);
  var name = m ? m.n : moveId;
  /* A manual (non-combo) preview supersedes any combo chain in flight —
     cleared before the already-playing check so tapping the playing
     combo step itself also kills the chain. */
  if (!opts.comboStep) comboQueue = null;
  if (preview && preview.moveId === moveId && !opts.comboStep) {
    if (opts.toggle === false) return;  // auto-play: already playing, let it play
    stopPreview(); return;  // explicit press toggles off
  }
  stopPreview();
  if (!bannonModel) { if (!opts.quiet) toast("The 3D body is still loading — try again in a moment."); return; }
  function play(clip) {
    if (!clip) {
      /* The honest pending state stays: no clip file, no faked move.
         A combo step with no clip yet skips to the next step instead
         of stalling the chain (and stays quiet while doing it). */
      if (!opts.comboStep) {
        previewChip("NO PREVIEW CLIP YET — ANIMATION FIX IN PROGRESS", false);
        if (!opts.quiet) toast("No preview clip yet for " + name + " — the animation fix lands it.");
        if (_pendingChipTimer) clearTimeout(_pendingChipTimer);
        _pendingChipTimer = setTimeout(function () { if (!preview) previewChip(null); }, 5000);
      }
      if (opts.onEnd) opts.onEnd();
      return;
    }
    /* Stage 3: staging resolves per preview — pair file first, then
       the slot's surface, then the old hardcode. A combo step plays
       its clip once, so the clip is cloned with loop:false here and
       the cached clip keeps its own loop flag. */
    if (opts.once) clip = Object.assign({}, clip, { loop: false });
    /* W5 Fix C: normalise the root track onto each performer — `_root`
       on newer clips, `J_anim_origin` on the older pairs — so c3HipsQ
       can sample Q_root(t). The shipped code read perf._root but never
       set it, so the root term was identity on every clip. The root
       track is also sampled as a "bone" by samplePreview and skipped
       there (no such bone), so this costs nothing. */
    (clip.performers || []).forEach(function (perf) {
      if (!perf._root && perf.tracks) perf._root = perf.tracks["_root"] || perf.tracks["J_anim_origin"] || null;
    });
    var staging = resolvePreviewStaging(moveId, clip);
    previewStaging = staging;
    var bones = { attacker: previewBonesFor(bannonModel) };
    var base = { attacker: storeBase(bones.attacker) };
    var needsReceiver = clip.performers && clip.performers.some(function (p) { return p.role === "receiver"; });
    function begin() {
      /* W5: capture each body's node yaw (cos/sin) now — the receiver is
         faceTarget-yawed to face the attacker, and the Hips-p world
         offset must be rotated by -yaw into the node's local frame at
         sample time (see samplePreview). Captured after seating/facing,
         before the clip samples. */
      preview = { moveId: moveId, clip: clip, start: performance.now(), bones: bones, base: base, hipsConvert: hipsConvertFor(clip), onEnd: opts.onEnd || null,
        hipsYaw: { attacker: nodeYawCS(bannonModel), receiver: (typeof oppModel !== "undefined" && oppModel) ? nodeYawCS(oppModel) : { c: 1, s: 0 } } };
      previewChip("PREVIEWING: " + name.toUpperCase(), true);
      /* Stage 3: seat the attacker on the resolved staging (position +
         ground height) before the clip samples — the clip's own tracks
         are relative to this spot. */
      if (typeof bannonBaseY === "number") bannonModel.position.set(staging.ax, bannonBaseY + matY() + staging.groundY, staging.az);
      /* Clips drive Mixamo bone names — only the Bannon body can play
         them. Swap the display body to Bannon for playback; the KoC2
         model comes back when the preview stops. */
      previewSwap = true;
      setRingModel(ringMode);
    }
    if (needsReceiver) {
      ensureOpponentModel(function (opp) {
        if (opp) {
          /* Stage 3: the receiver stands on the resolved staging, not
             the old fixed spot — the pair file's receiver offset (or
             the slot surface's pair layout) is what puts the bodies
             in contact. */
          var _oy = (typeof oppBaseY === "number") ? oppBaseY + matY() + staging.groundY : opp.position.y;
          opp.position.set(staging.rx, _oy, staging.rz);
          opp.visible = true;
          faceTarget(opp, bannonModel.position.x, bannonModel.position.z);
          bones.receiver = previewBonesFor(opp);
          base.receiver = storeBase(bones.receiver);
        }
        begin();
      });
    } else begin();
  }
  if (moveId in previewCache) play(previewCache[moveId] || null);
  else fetch("data/previews/" + moveId + ".json")
    .then(function (r) { if (!r.ok) throw new Error("no clip"); return r.json(); })
    .then(function (clip) { previewCache[moveId] = clip; play(clip); })
    .catch(function () { previewCache[moveId] = false; play(null); });
}
function stopPreview() {
  if (!preview) {
    previewChip(null);
    /* Defensive: if the swap flag outlived the preview, restore the display. */
    if (previewSwap) { previewSwap = false; setRingModel(ringMode); }
    return;
  }
  restoreBase(preview.bones.attacker, preview.base.attacker);
  if (preview.bones.receiver && preview.base.receiver) restoreBase(preview.bones.receiver, preview.base.receiver);
  /* v13: a practice preview staged both bodies at clip home — put them
     back on their practice spots (constants: attacker (1,0), opponent
     (-1,0), facing each other). Constants, not a snapshot: a snapshot
     taken while the opponent GLB was still loading would restore the
     load spot, not the practice spot. Only while still in practice;
     leaving practice resets the bodies itself, right after this call. */
  if (practiceStaged) {
    bannonModel.position.set(1.0, bannonBaseY + matY(), 0);
    faceTarget(bannonModel, -1.0, 0);
    if (oppModel) {
      oppModel.position.set(-1.0, oppModel.position.y, 0);
      oppModel.visible = true;
      faceTarget(oppModel, bannonModel.position.x, bannonModel.position.z);
      faceTarget(bannonModel, oppModel.position.x, oppModel.position.z);
    }
  }
  if (oppModel && !practiceStaged) oppModel.visible = false;
  preview = null;
  previewChip(null);
  /* Stage 3: a preview may have seated the attacker off the mat
     (ringside, apron, corner) — put him back on the display home so
     the next idle frame is the usual front-right spot, and clear the
     staging so a later receiver spawn (practice) doesn't reuse it. */
  if (!practiceStaged && bannonModel && typeof bannonBaseY === "number") bannonModel.position.set(STAGING_FALLBACK.ax, bannonBaseY + matY(), STAGING_FALLBACK.az);
  previewStaging = null;
  /* Playback done — restore the KoC2 display model, if there is one. */
  if (previewSwap) { previewSwap = false; setRingModel(ringMode); }
}
/* ------------------------------------------------ Stage 3: combo previews --
   2K plays a combo's moves one after another. playCombo(ids) plays each
   clip once (loop:false) in order, chaining on clip end via the onEnd
   hook samplePreview fires when a once-only clip runs out. A step with
   no clip yet is skipped, never stalls the chain (see startPreview).
   Any manual preview (tap, hover, PREVIEW button) supersedes the chain
   — startPreview clears comboQueue when the step isn't a combo step. */
var comboQueue = null; // {ids:[], i:0} while a combo is playing
function playCombo(ids) {
  if (!ids || !ids.length) { toast("No moves in this combo yet."); return; }
  comboQueue = { ids: ids.slice(), i: 0 };
  playComboNext();
}
function playComboNext() {
  if (!comboQueue) return;
  if (comboQueue.i >= comboQueue.ids.length) { comboQueue = null; return; }
  var id = comboQueue.ids[comboQueue.i++];
  startPreview(id, { quiet: true, toggle: false, once: true, comboStep: true, onEnd: playComboNext });
}
/* Sample the playing clip into the skeletons. Called from the animate
   loop every frame. Quaternions are RELATIVE to bind pose (base * clip);
   positions are RELATIVE to bind position (base + clip) — see
   PREVIEW_CLIPS.md. */
/* W5 Fix C — Hips q is the ABSOLUTE root orientation times the clip q.
   The clip's Hips q is root-relative in the universal rig's frame, so the
   Mixamo Hips local q is Q_root(t) @ q_u(t), with Q_root(t) sampled from
   the clip's root track at the same t. The root track is named `_root` on
   newer clips and `J_anim_origin` on the older pairs; normalised onto
   perf._root in play() below (the shipped code read perf._root but never
   set it, so qrel was identity on every clip and the C3 sandwich
   RotX180 @ RotZ90 @ q_u @ RotZ90 rolled the pelvis ~180 deg about the
   spine axis — the receiver read upside-down mid-move and the flip
   count followed. The universal Hips bind is ~identity (7 deg, measured
   on the universal rig GLB), so no extra frame rotation is needed; the
   other joints keep base.q @ q_u — their universal binds match the
   Mixamo binds to within a few degrees (thigh 171 vs 169 deg), and the
   source data itself puts feet under the floor on these clips, so no
   per-joint rework is warranted. */
var _pq3 = null, _pq4 = null, _pq5 = null;
/* Does this clip need its Hips q converted from the universal rest frame to
   the Mixamo frame? Declared variant only — the shipped set declares it
   cleanly on every file (890 pairs: quat_bind 'universal 175-joint rig bind
   pose'; 136 solos: variant 'mixamo-rest ...' / quat_bind 'Mixamo rest ...';
   newer pair builds: retarget_variant 'universal'). A file that declares
   neither is left alone (current behaviour preserved). */
function hipsConvertFor(clip) {
  var rt = (clip && clip._retarget) || {};
  var isMixamo = rt.retarget_variant === "mixamo"
    || (typeof rt.variant === "string" && rt.variant.indexOf("mixamo") === 0)
    || (typeof rt.quat_bind === "string" && rt.quat_bind.indexOf("Mixamo") >= 0);
  var isUniversal = rt.retarget_variant === "universal"
    || rt.quat_bind === "universal 175-joint rig bind pose";
  return isUniversal && !isMixamo;
}
/* Convert one sampled universal Hips q to the Mixamo frame at clip time t.
   q_u is the sampled clip q (a THREE.Quaternion, not modified). Returns a
   shared temp quaternion — copy it before the next call. */
function c3HipsQ(perf, t, q_u) {
  if (!_pq3) { _pq3 = new THREE.Quaternion(); _pq4 = new THREE.Quaternion(); _pq5 = new THREE.Quaternion(); }
  /* q_mixamo = Q_root(t) @ q_u; _root sampled at the same t. No root track
     (a clip with no root motion) = the clip q unchanged. */
  var rk = perf._root;
  if (rk && rk.length) {
    var i = 0;
    while (i < rk.length - 1 && rk[i + 1].t <= t) i++;
    var r0 = rk[i], r1 = rk[Math.min(i + 1, rk.length - 1)];
    var span = (r1.t - r0.t) || 1;
    var f = Math.max(0, Math.min(1, (t - r0.t) / span));
    _pq3.set(r0.q[0], r0.q[1], r0.q[2], r0.q[3]);
    _pq4.set(r1.q[0], r1.q[1], r1.q[2], r1.q[3]);
    _pq3.slerp(_pq4, f);
    _pq5.copy(_pq3).multiply(q_u);
    return _pq5;
  }
  _pq5.copy(q_u);
  return _pq5;
}
var _pq1 = null, _pq2 = null;  // allocated lazily (THREE may not be loaded yet)
function samplePreview() {
  if (!preview || !preview.clip) return;
  if (!_pq1) { _pq1 = new THREE.Quaternion(); _pq2 = new THREE.Quaternion(); }
  var clip = preview.clip;
  var dur = clip.duration || 1;
  var t = (performance.now() - preview.start) / 1000;
  if (t >= dur) {
    if (clip.loop !== false) { preview.start = performance.now(); t = 0; }
    /* Stage 3: a once-only clip (combo step) ends its chain link — the
       onEnd hook fires AFTER stopPreview so the next step starts clean. */
    else { var _cb = preview.onEnd; stopPreview(); if (_cb) _cb(); return; }
  }
  (clip.performers || []).forEach(function (perf) {
    var bones = preview.bones[perf.role];
    var base = preview.base[perf.role];
    if (!bones || !base) return;
    Object.keys(perf.tracks || {}).forEach(function (boneName) {
      /* v11: accept colon-form track names too (PREVIEW_CLIPS.md's
         `mixamorig:Hips`) — the loaded bones carry GLTFLoader's
         sanitized names (`mixamorigHips`). Exact match first, so the
         live no-colon clips pay no sanitize cost.
         v12: the base-pose lookups below MUST use the resolved name
         too — v11 used the raw track name there, so a colon clip threw
         `base[boneName] is undefined` on the first track, every frame,
         and no bone moved. */
      var bname = bones[boneName] ? boneName : sanitizeTrackName(boneName);
      var bone = bones[bname];
      if (!bone || !base[bname]) return;
      var keys = perf.tracks[boneName];
      if (!keys.length) return;
      var i = 0;
      while (i < keys.length - 1 && keys[i + 1].t <= t) i++;
      var k0 = keys[i], k1 = keys[Math.min(i + 1, keys.length - 1)];
      var span = (k1.t - k0.t) || 1;
      var f = Math.max(0, Math.min(1, (t - k0.t) / span));
      if (k0.q && k1.q) {
        _pq1.set(k0.q[0], k0.q[1], k0.q[2], k0.q[3]);
        _pq2.set(k1.q[0], k1.q[1], k1.q[2], k1.q[3]);
        _pq1.slerp(_pq2, f);
        /* W5 Fix C: universal-variant clips (the 890 pair files) carry the
           Hips q root-relative in the universal frame; the creator body
           is Mixamo-rigged (Hips rest ~identity). The Mixamo Hips q is
           Q_root(t) @ q_u — the root track sampled at the same t (see
           c3HipsQ). The shipped C3 sandwich (RotX180 @ RotZ90 @ q_u @
           RotZ90, root ignored) rolled the pelvis ~180 deg about the
           spine axis. Only when the clip declares universal
           (preview.hipsConvert); mixamo clips (the 136 solos) already
           carry the correct q and pass through untouched. */
        if (preview.hipsConvert && bname === "mixamorigHips") _pq1.copy(c3HipsQ(perf, t, _pq1));
        bone.quaternion.copy(base[bname].q).multiply(_pq1);
      }
      if (k0.p && k1.p) {
        var _px = k0.p[0] + (k1.p[0] - k0.p[0]) * f;
        var _py = k0.p[1] + (k1.p[1] - k0.p[1]) * f;
        var _pz = k0.p[2] + (k1.p[2] - k0.p[2]) * f;
        /* W5: Hips p is a WORLD offset (move space), but it is added to
           the bone's LOCAL position — correct only while the model's
           node yaw is 0. The receiver's node is faceTarget-yawed to
           face the attacker (~-90 deg), so its Hips offset must be
           rotated by -yaw into the local frame, or the receiver
           travels the wrong way in world space (PREVIEW_CLIPS.md
           follow-up: "needs its Hips-p rotated by -yaw"). Only the
           Hips track carries a world offset; other bones' p (if any)
           are already local. The yaw was captured per role at begin(). */
        if (bname === "mixamorigHips") {
          var _yw = preview.hipsYaw && preview.hipsYaw[perf.role];
          if (_yw && (_yw.s !== 0 || _yw.c !== 1)) {
            var _lx = _px * _yw.c - _pz * _yw.s;
            var _lz = _px * _yw.s + _pz * _yw.c;
            _px = _lx; _pz = _lz;
          }
        }
        bone.position.set(
          base[bname].p.x + _px,
          base[bname].p.y + _py,
          base[bname].p.z + _pz);
      }
    });
  });
}

/* Face a body at a ring position. The Bannon GLB faces local +X
   (measured 2026-11-21: the toe bones point +X in glTF space), but
   lookAt points local +Z at the target — so a bare lookAt leaves the
   body facing 90° off (v9 practice: one body faced the camera, the
   other faced away). lookAt, then rotate -90° about local Y so the
   face (+X) points at the target. */
function faceTarget(model, x, z) {
  model.lookAt(x, model.position.y, z);
  model.rotateY(-Math.PI / 2);
}

/* ------------------------------------------------ practice staging --------
   Practice puts both bodies in the ring facing each other (profile view,
   both visible — the 2K preview look). Leaving practice restores the
   single-body home pose. Idempotent: render() calls updateArena() on
   every render, so this only applies on change.
   Stage 3: practice staging (±1.0, 0) stays as-is — practice is a fixed
   face-off, not a move preview, so it does NOT go through
   resolvePreviewStaging; only the return-to-home seat uses the
   shared fallback constant. */
function setPracticeStaging(on) {
  if (on === practiceStaged) return;
  if (!bannonModel) return;  // model still loading — the load callback re-renders
  /* v11: set the flag BEFORE ensureOpponentModel — its callback runs
     SYNCHRONOUSLY when the opponent is already loaded, and checks this
     flag to decide whether to stage or hide. Setting it after (v10) hid
     the opponent whenever practice was entered after any two-performer
     preview had already loaded it (face-off showed one body). */
  practiceStaged = on;
  if (on) {
    /* v11: a preview playing outside practice owns the bodies' staging
       (clip home); stop it before the face-off re-stage, or the clip's
       baked offsets fight the practice spots mid-play. */
    if (preview) stopPreview();
    bannonModel.position.set(1.0, bannonBaseY + matY(), 0);
    /* Face the opponent's spot even before the second body loads (it
       spawns at x -1.0, so -x is the right way to face). */
    faceTarget(bannonModel, -1.0, 0);
    ensureOpponentModel(function (opp) {
      if (!opp) return;
      if (!practiceStaged) { opp.visible = false; return; }  // user left already
      /* v13: a playing preview OWNS both bodies' staging (clip home).
         This callback fires when the opponent GLB loads — if that lands
         mid-preview, the old code yanked the receiver to the practice
         spot AND re-faced the attacker, mirroring the clip's root travel
         for the rest of the play (proven by the AnimIT wire test: same
         clip, opposite travel, when the GLB arrived ~1 s into the
         preview). Never re-face the attacker mid-preview; move the
         opponent only when the playing preview has no receiver to
         disturb. stopPreview() restores the practice spots when the
         preview ends. */
      var previewHasReceiver = preview && preview.clip &&
        (preview.clip.performers || []).some(function (p) { return p.role === "receiver"; });
      if (!preview || !previewHasReceiver) {
        opp.position.set(-1.0, opp.position.y, 0);
        opp.visible = true;
        faceTarget(opp, bannonModel.position.x, bannonModel.position.z);
      } else {
        opp.visible = true;
      }
      if (!preview) faceTarget(bannonModel, opp.position.x, opp.position.z);
    });
  } else {
    stopPreview();
    bannonModel.position.set(STAGING_FALLBACK.ax, bannonBaseY + matY(), STAGING_FALLBACK.az);
    bannonModel.rotation.set(0, 0, 0);
    if (oppModel) oppModel.visible = false;
  }
}

/* ------------------------------------------------ tap / double-tap ------
   v9.1 (Mars's 2026-11-21 order): a single tap on a move PLAYS its
   preview clip; a double-tap SELECTS it (assigns it into the slot, or
   opens the browser for the card). The first tap plays immediately —
   no waiting for the double-tap window — so a double-tap is
   play-then-assign, never play-play-assign. Window is the standard
   300 ms; the key includes the element identity so tapping move A then
   move B fast is two plays, not a double-tap on B. */
var DOUBLE_TAP_MS = 300;
var _lastTap = { key: null, t: 0 };
function isDoubleTap(key) {
  var now = Date.now();
  var dbl = (_lastTap.key === key && now - _lastTap.t < DOUBLE_TAP_MS);
  _lastTap = { key: key, t: now };
  return dbl;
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
    /* v9: footer SELECT on the finishers/signatures views opens the
       browser for the highlighted card (2K's select-then-act). */
    if (a === "foot-select" && state.view === "finishers") {
      if (!LIB_READY) { toast("Moves still loading — one moment."); return; }
      openBrowser({ kind: "fin", finId: state.finSel || FIN_SLOTS[0].id });
      return;
    }
    if (a === "foot-select" && state.view === "signatures") {
      if (!LIB_READY) { toast("Moves still loading — one moment."); return; }
      openBrowser({ kind: "sig", sigIdx: state.sigSel === null || state.sigSel === undefined ? 0 : state.sigSel });
      return;
    }
    if (a === "foot-select" && state.view === "combos") {
      if (!COMBOS) { toast("Combo data still loading — one moment."); return; }
      openBrowser({ kind: "combo", dir: state.comboDir || "towards" });
      return;
    }
    if (a === "foot-select" && state.view === "slots") {
      if (!LIB_READY) { toast("Moves still loading — one moment."); return; }
      if (state.slotSel === null || state.slotSel === undefined) return;
      openBrowser({ kind: "slot", slot: state.slotSel, cat: SLOT_TO_CAT[state.slotSel] });
      return;
    }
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
    else if (state.view === "ai") { aiDraft = null; go("slots"); }
    else if (state.view === "copyfrom" || state.view === "source" || state.view === "combos" || state.view === "practice-opts") go("moves", { cat: null, sub: null });
    else if (state.view === "practice") go("practice-opts");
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
    /* v9.1 tap = play, double-tap = select (open the browser for the
       card — the footer SELECT button does the same for the
       highlighted card). */
    var sl = parseInt(t.dataset.slot, 10);
    if (isDoubleTap("slot:" + sl)) {
      if (!LIB_READY) { toast("Moves still loading — one moment."); return; }
      state.slotSel = sl;
      openBrowser({ kind: "slot", slot: sl, cat: SLOT_TO_CAT[sl] });
    } else {
      state.slotSel = sl; render();
      var sw2 = getWrestler(state.wrestler);
      var smid2 = sw2.slots[String(sl)];
      if (smid2) autoPlay(smid2);
    }
  } else if (a === "unslotted") {
    var got = assignToFirstEmpty(t.dataset.id);
    if (got === null) toast("No empty slot in that category — tap a filled slot to swap.");
    else { toast("Assigned to slot " + got); render(); }
  } else if (a === "fin-slot") {
    /* v9.1 tap = play, double-tap = select (open the browser for the
       card — the footer SELECT / SWAP MOVE buttons open it for the
       highlighted card directly). */
    if (isDoubleTap("fin:" + t.dataset.fin)) {
      if (!LIB_READY) { toast("Moves still loading — one moment."); return; }
      state.finSel = t.dataset.fin;
      openBrowser({ kind: "fin", finId: t.dataset.fin });
    } else {
      state.finSel = t.dataset.fin; render();
      autoPlay(finMoveId(state.wrestler, t.dataset.fin));
    }
  } else if (a === "sig-slot") {
    var sidx = parseInt(t.dataset.idx, 10);
    /* v9.1 tap = play, double-tap = select (open the browser). */
    if (isDoubleTap("sig:" + sidx)) {
      if (!LIB_READY) { toast("Moves still loading — one moment."); return; }
      state.sigSel = sidx;
      openBrowser({ kind: "sig", sigIdx: sidx });
    } else {
      state.sigSel = sidx; render();
      autoPlay(sigMoveId(state.wrestler, sidx));
    }
  } else if (a === "br-pick") {
    browser.sel = t.dataset.id;
    /* v9.1: double-tap assigns the highlighted move into the slot
       (same as CONFIRM); single tap selects + plays. */
    if (isDoubleTap("br:" + t.dataset.id)) { confirmBrowser(); return; }
    renderBrowser();
    /* Auto-play on select — the newly highlighted move plays (move kinds
       only; combo presets preview as a whole combo once the clips land,
       and __none__ is not a move). startPreview stops the old clip. */
    if (browser.kind !== "combo" && browser.sel !== "__none__") autoPlay(browser.sel);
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
  } else if (a === "practice") {
    go("practice-opts");
  } else if (a === "combos") {
    go("combos");
  } else if (a === "combo-dir") {
    /* Select-then-act, like finishers: first tap highlights the
       direction card, second tap opens the preset browser for it. */
    if (state.comboDir === t.dataset.dir) {
      if (!COMBOS) { toast("Combo data still loading — one moment."); return; }
      openBrowser({ kind: "combo", dir: t.dataset.dir });
    } else { state.comboDir = t.dataset.dir; render(); }
  } else if (a === "combos-accept") {
    go("moves", { cat: null, sub: null });
  } else if (a === "copyfrom") {
    state.copySel = null;
    go("copyfrom");
  } else if (a === "ai-open") {
    state.aiSlot = parseInt(t.dataset.slot, 10);
    state.aiRow = 0;
    aiDraft = aiFor(state.wrestler, state.aiSlot);
    go("ai");
  } else if (a === "ai-row") {
    state.aiRow = parseInt(t.dataset.row, 10);
    render();
  } else if (a === "ai-prev" || a === "ai-next") {
    if (!aiDraft) aiDraft = aiFor(state.wrestler, state.aiSlot);
    cycleAi(aiDraft, parseInt(t.dataset.row, 10), a === "ai-next" ? 1 : -1);
    state.aiRow = parseInt(t.dataset.row, 10);
    render();
  } else if (a === "ai-save") {
    if (aiDraft && state.aiSlot !== null && state.aiSlot !== undefined) {
      var ea = ensureEdits(state.wrestler);
      ea.ai[String(state.aiSlot)] = JSON.parse(JSON.stringify(aiDraft));
      saveEdits();
      toast("AI settings saved");
    }
    aiDraft = null;
    go("slots");
  } else if (a === "ai-default") {
    aiDraft = Object.assign({}, AI_DEFAULTS);
    render();
  } else if (a === "copy-pick") {
    state.copySel = t.dataset.id;
    render();
  } else if (a === "copy-confirm") {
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
    applySourceSwitch(state.sourceSel);
  } else if (a === "practice-opp") {
    state.practiceOpp = t.dataset.id;
    render();
  } else if (a === "practice-meter") {
    state.practiceMeter = t.dataset.meter;
    render();
  } else if (a === "practice-start") {
    go("practice");
  } else if (a === "practice-exit") {
    go("moves", { cat: null, sub: null });
  } else if (a === "practice-try") {
    state.practiceMove = t.dataset.id;
    render();
    /* v9.1: double-tap TRIES the move outright (the explicit preview,
       same as TRY THIS MOVE); single tap selects + plays quietly.
       toggle:false so a double-tap never stops the clip the first
       tap just started. */
    if (isDoubleTap("practice:" + t.dataset.id)) startPreview(t.dataset.id, { toggle: false });
    else autoPlay(t.dataset.id);
  } else if (a === "practice-try-go") {
    startPreview(t.dataset.id);
  } else if (a === "foot-preview") {
    if (state.view === "slots") {
      var sw = getWrestler(state.wrestler);
      var smid = state.slotSel !== null && state.slotSel !== undefined ? sw.slots[String(state.slotSel)] : null;
      if (smid) startPreview(smid);
      else toast("That slot is empty — pick a move first.");
      return;
    }
    /* Finishers/signatures: preview the highlighted card's move. The
       fin/sig names are strings, so the clip lookup goes through the
       library name map — no match means no clip yet (pending state). */
    var pw = getWrestler(state.wrestler);
    var pname = null;
    if (state.view === "finishers") pname = finName(pw, state.finSel);
    else if (state.view === "signatures") pname = (pw.sig || [])[state.sigSel];
    var pid = pname ? NAME_TO_MOVE[pname.toLowerCase()] : null;
    if (pid) startPreview(pid);
    else toast("No preview clip yet for " + (pname || "that move") + ".");
  } else if (a === "foot-swap") {
    /* SWAP MOVE opens the browser for the highlighted finisher /
       signature — same destination as SELECT on these views. */
    if (state.view === "finishers") {
      if (!LIB_READY) { toast("Moves still loading — one moment."); return; }
      openBrowser({ kind: "fin", finId: state.finSel || FIN_SLOTS[0].id });
    } else if (state.view === "signatures") {
      if (!LIB_READY) { toast("Moves still loading — one moment."); return; }
      openBrowser({ kind: "sig", sigIdx: state.sigSel === null || state.sigSel === undefined ? 0 : state.sigSel });
    }
  }
});
/* ------------------------------------------------ Stage 3: hover preview --
   2K26's creator previews on hover/select; the select half was built,
   the hover half was missing. This delegated mouseover mirrors the
   click handler's move resolution (slot card, browser row,
   finisher/signature card, practice trial row) → autoPlay(moveId).
   Hover plays, never selects: it never opens a browser, confirms, or
   assigns. Guards: autoPlay already no-ops when the same move is
   playing (startPreview with toggle:false), and the previewCache makes
   repeat hovers free (fetch once). Touch devices fire no mouseover,
   so hover is a no-op there by nature. */
document.addEventListener("mouseover", function (e) {
  var t = e.target.closest("[data-action]");
  if (!t) return;
  var a = t.dataset.action, id = null;
  if (a === "slot") {
    var w = getWrestler(state.wrestler);
    if (w) id = w.slots[String(parseInt(t.dataset.slot, 10))];
  } else if (a === "fin-slot") {
    id = finMoveId(state.wrestler, t.dataset.fin);
  } else if (a === "sig-slot") {
    id = sigMoveId(state.wrestler, parseInt(t.dataset.idx, 10));
  } else if (a === "br-pick") {
    /* Move rows only — combo presets preview as a whole combo via the
       browser PREVIEW button, and __none__ is not a move. */
    if (browser && browser.kind !== "combo" && t.dataset.id !== "__none__") id = t.dataset.id;
  } else if (a === "practice-try") {
    id = t.dataset.id;
  } else return;
  if (id) autoPlay(id);
});
$("nameplate").addEventListener("click", function () { go("roster"); });
$("br-close").addEventListener("click", closeBrowser);
/* v9: the browser's PREVIEW button plays the highlighted move's clip on
   the 3D body (toggle: press again to stop). No clip yet = pending state. */
$("br-preview").addEventListener("click", function () {
  if (browser && browser.kind === "combo") {
    /* Stage 3: a combo preset previews as its ender moves, played once
       each in order (playCombo). combos.json records enders only for
       the presets that have them — the rest stay honest. */
    var _enders = comboEnders(browser.sel);
    var _ids = (_enders || []).map(function (nm) { return NAME_TO_MOVE[(nm || "").toLowerCase()]; }).filter(Boolean);
    if (!_ids.length) { toast("No ender moves recorded for " + (browser.sel || "this combo") + " yet."); return; }
    playCombo(_ids);
    return;
  }
  if (preview) { stopPreview(); return; }
  if (!browser || !browser.sel) { toast("Pick a move first."); return; }
  startPreview(browser.sel);
});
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
  } else if (e.target.id === "copy-search") {
    state.copySearch = e.target.value;
    state.copySel = null;
    render();
    var s = $("copy-search");
    if (s) { s.focus(); s.setSelectionRange(s.value.length, s.value.length); }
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

/* v9: button inputs load from data/button-inputs.json (the research
   lane's mapping) and overwrite the interim inline map. Non-fatal: if
   the file is missing, the interim map stands and slots without a
   mapping show no input line. */
fetch("data/button-inputs.json")
  .then(function (r) { if (!r.ok) throw new Error("HTTP " + r.status); return r.json(); })
  .then(function (d) {
    if (d && typeof d === "object") {
      BUTTON_INPUTS = d;
      if (state.view !== "roster") render();
    }
  })
  .catch(function () { /* interim map stands */ });

/* v9.2: per-wrestler moveset source priority (PR #278, derived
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
   the combos view shows the loading note and assignment waits. */
fetch("data/combos.json")
  .then(function (r) { if (!r.ok) throw new Error("HTTP " + r.status); return r.json(); })
  .then(function (d) {
    if (d && d.presets) {
      COMBOS = d;
      if (state.view === "combos") render();
    }
  })
  .catch(function () { /* combos view shows the loading note */ });

/* Stage 3: the staging registry (data/staging.json — trimmed from the
   PR #595 2k26-staging.json: 12 surfaces, 358 slots). Non-fatal: if
   the file is missing, resolvePreviewStaging falls back to the old
   hardcode and previews play exactly as before. */
fetch("data/staging.json")
  .then(function (r) { if (!r.ok) throw new Error("HTTP " + r.status); return r.json(); })
  .then(function (d) { if (d && d.surfaces) STAGING = d; })
  .catch(function () { /* fallback staging stands */ });
