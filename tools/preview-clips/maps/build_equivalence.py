#!/usr/bin/env python3
"""build_equivalence.py — 2K26 -> VPW2/KoC2 move-equivalence map (and No Mercy -> VPW2).

Mars's rule: moves come from EVERY game, freely mixable — so a 2K26 move
with no same-game 3D clip yet previews with the SAME move performed in
VPW2 or KoC2 (real 3D performance, not faking). A wrong clip is worse
than no clip: anything unverifiable is an honest gap.

Sources (all in this dir unless noted):
  library.json  moveset-creator-features/app/data/library.json (13,499 moves)
  vpw2-map.json / koc2-map.json            clip sources (move -> anims)
  vpw2-name-index.json / koc2-name-index.json
  vpw2-map-report.json                     which VPW2 moves have bank clips
  first-batch.json                         naive name match on the 111 pins (kept)
  pinned-193.json                          the 111 pins (hand-reviewed individually)

Outputs:
  k26-equivalence.json   every 2k26_* move -> clip or gap
  nm-equivalence.json    every nm_* move -> VPW2 clip or gap
  kocred-wk2-check.json  name-match check for the 13 kocred + 4 wk2 moves
  equivalence-counts.json  numbers for the report
"""
import json
import os
import re

HERE = os.path.dirname(os.path.abspath(__file__))
LIB = "/home/hatch/workspace/moveset-creator-features/app/data/library.json"

# ---------------------------------------------------------------- normalization

def norm(s):
    s = s.lower()
    s = re.sub(r"[^a-z0-9 ]+", " ", s)
    return re.sub(r"\s+", " ", s).strip()

def base_name(s):
    return re.sub(r"\s+\d+$", "", norm(s))

def strip_game_prefix(name):
    n = re.sub(r"^2k26\s+", "", name, flags=re.I)
    n = re.sub(r"^no mercy\s+", "", n, flags=re.I)
    n = re.sub(r"^koc red\s+", "", n, flags=re.I)
    n = re.sub(r"^wk2\s+", "", n, flags=re.I)
    return n

def strip_the(s):
    return re.sub(r"^the\s+", "", s)

def strip_hand(s):
    """Strip a trailing L/R hand designation ('clothesline r' -> 'clothesline')."""
    return re.sub(r"\s+[rl]$", "", s)

# compound words that appear joined in one game and split in another
COMPOUNDS = {
    "bodyslam": "body slam", "dropkick": "drop kick",
    "neckbreaker": "neck breaker", "piledriver": "pile driver",
    "powerslam": "power slam", "armdrag": "arm drag",
    "headbutt": "head butt", "backbreaker": "back breaker",
    "facebreaker": "face breaker", "jawbreaker": "jaw breaker",
    "hurricanrana": "hurricane rana", "theszpress": "thesz press",
    "snapmare": "snap mare", "anklelock": "ankle lock",
    "armbar": "arm bar", "leglock": "leg lock", "necklock": "neck lock",
    "sideslam": "side slam", "chokeslam": "choke slam",
    "legdrop": "leg drop", "kneedrop": "knee drop",
    "elbowdrop": "elbow drop",
}

def key_alternates(key):
    """Yield a key plus its spaced/compact/compound variants."""
    seen = set()
    out = []
    def add(k):
        if k and k not in seen:
            seen.add(k)
            out.append(k)
    add(key)
    add(key.replace(" ", ""))
    words = key.split()
    for i, w in enumerate(words):
        if w in COMPOUNDS:
            w2 = list(words)
            w2[i:i + 1] = COMPOUNDS[w].split()
            add(" ".join(w2))
    rev = {v: k for k, v in COMPOUNDS.items()}
    for joined, split in rev.items():
        if split in key:
            add(key.replace(split, joined))
    return out

# ---------------------------------------------------------------- categories

DIVE_CATS = {"dive", "springboard"}
# moves whose NAME fixes the orientation regardless of the (noisy) category
BACK_CORE = ("german", "tiger suplex", "dragon suplex", "half nelson",
             "back suplex")
FRONT_CORE = ("northern lights",)

def core_orientation(core):
    for t in BACK_CORE:
        if t in core:
            return "back"
    for t in FRONT_CORE:
        if t in core:
            return "front"
    return None

def cat_distance(cat2k, catclip):
    """0 = same cat, 1 = same group, 2 = cross-group, 3 = dive clip for a
    non-dive move (last resort; only corner moves may reach it)."""
    if catclip == cat2k:
        return 0
    groups = [{"grapple_front", "grapple_back", "corner", "carry", "whip"},
              {"strike_stand", "strike_run"},
              {"dive", "springboard"},
              {"rope", "apron"}]
    for g in groups:
        if cat2k in g and catclip in g:
            return 1
    if catclip in DIVE_CATS:
        return 3
    return 2

def compatible(cat2k, catclip, tier, core, allow_tag=False,
               allow_dive=False):
    """Hard compatibility gate. tier: 'name' (exact/base/synonym — the name
    is the ground truth, orientation skipped) or 'family' (orientation
    enforced). allow_dive: the synonym itself is a verified dive move
    whose library category is wrong (Lo Down is labelled grapple_front)."""
    if cat2k == "tag":
        return catclip == "tag"  # double-team moves need a double-team clip
    if catclip == "tag":
        return False
    if cat2k == "taunt" or catclip == "taunt":
        return cat2k == "taunt" and catclip == "taunt"
    if catclip in DIVE_CATS and cat2k not in ("dive", "springboard", "corner"):
        return allow_dive
    if tier == "family":
        orient = core_orientation(core)
        if cat2k == "grapple_front" and catclip == "grapple_back":
            return orient == "back"
        if cat2k == "grapple_back" and catclip == "grapple_front":
            return orient == "front"
    return True

# ---------------------------------------------------------------- synonyms
# normalized base name -> ([index keys to try, in order], confidence, note)
# Hand-verified (see equivalence-report.md for the evidence per entry).
# conf "GAP" = a verdict: no equivalent exists, do not fall through.
SYNONYMS = {
    "rock bottom": (["uranage"], "same-move",
                    "Rock Bottom is a side slam; uranage is the Japanese name for a side slam"),
    "book end": (["uranage"], "same-move",
                 "Book End is Booker T's side slam = uranage"),
    "side slam": (["uranage"], "same-move",
                  "side slam = uranage"),
    "sidewalk slam": (["uranage"], "same-family",
                      "sidewalk slam is a one-armed side slam; uranage is the closest side-slam clip"),
    "boss man slam": (["uranage"], "same-family",
                      "Boss Man Slam is a spinning side slam; uranage is the side slam"),
    "diving moonsault": (["moonsault press"], "same-move",
                         "a diving moonsault IS a moonsault press"),
    "moonsault": (["moonsault press"], "same-move",
                  "moonsault = moonsault press"),
    "diving senton bomb": (["diving senton"], "same-move",
                           "diving senton bomb = diving senton"),
    "senton bomb": (["diving senton"], "same-move",
                    "senton bomb = diving senton"),
    "senton splash": (["senton"], "same-family",
                      "senton splash = senton"),
    "headbutt to the gut": (["stomach headbutt"], "same-move",
                            "headbutt to the gut = stomach headbutt"),
    "kick to leg": (["low kick"], "same-move",
                    "a kick to the leg IS a low kick"),
    "chop block": (["low kick"], "same-family",
                   "chop block is a kick/block to the leg; low kick is the closest leg kick"),
    "short kick": (["low kick"], "same-family",
                   "short kick is a short low kick"),
    "head kick": (["high kick"], "same-family",
                  "a head kick IS a high kick"),
    "heel kick": (["high kick"], "same-family",
                  "heel kick is a high kick variant; no dedicated heel-kick clip"),
    "spinning heel kick": (["high kick"], "same-family",
                           "spinning heel kick is a high kick variant"),
    "back body drop": (["backdrop"], "same-move",
                       "back body drop = backdrop"),
    "clothesline": (["lariat"], "same-move",
                    "clothesline = lariat"),
    "stunner": (["sc stunner"], "same-move",
                "SC Stunner is the Stone Cold Stunner"),
    "stone cold stunner": (["sc stunner"], "same-move",
                           "SC Stunner is the Stone Cold Stunner"),
    "rko": (["diamond cutter"], "same-family",
            "RKO is a jumping cutter; Diamond Cutter is THE cutter"),
    "cutter": (["diamond cutter"], "same-family",
               "cutter = Diamond Cutter"),
    "jumping cutter": (["diamond cutter"], "same-family",
                       "jumping cutter = Diamond Cutter"),
    "twist of fate": (["diamond cutter"], "same-family",
                      "Twist of Fate is a front-facelock cutter; Diamond Cutter is the closest cutter"),
    "kinshasa": (["busaiku knee"], "same-family",
                 "VERIFIED: Nakamura's KoC2 moveset (2004, pre-Boma Ye) has no Boma Ye/Kinshasa; "
                 "Busaiku Knee is KENTA's running knee strike to the face — the same technique"),
    "trouble in paradise": (["high roundhouse"], "same-family",
                            "Trouble in Paradise is a jumping roundhouse kick; High Roundhouse is the closest roundhouse kick"),
    "roundhouse kick": (["high roundhouse", "high kick"], "same-family",
                        "roundhouse kick; High Roundhouse is the roundhouse kick clip"),
    "roundhouse": (["high roundhouse", "high kick"], "same-family",
                   "roundhouse kick; High Roundhouse is the roundhouse kick clip"),
    "vader bomb": (["pearl harbor splash"], "same-family",
                   "Vader Bomb is a top-rope splash; Pearl Harbor Splash is KoC2's top-rope diving splash"),
    "samoan splash": (["pearl harbor splash"], "same-family",
                      "Samoan Splash is a top-rope splash; Pearl Harbor Splash is KoC2's top-rope diving splash"),
    "diving body splash": (["pearl harbor splash"], "same-family",
                           "diving body splash = top-rope splash; Pearl Harbor Splash is KoC2's top-rope diving splash"),
    "450 splash": (["phoenix splash"], "same-family",
                   "450 splash = forward 450-degree top-rope splash; Phoenix Splash is the closest 450-style splash"),
    "lo down": (["diving legdrop"], "same-move",
                "VERIFIED: Lo Down is D'Lo Brown's top-rope legdrop finisher (occupies a finisher slot in 2K26 movesets)"),
    "low down": (["diving legdrop"], "same-move",
                 "Low Down is No Mercy's spelling of D'Lo Brown's Lo Down = diving legdrop"),
    "lo down leg drop": (["diving legdrop"], "same-move",
                         "Lo Down leg drop = diving legdrop"),
    "sky high": (["liger bomb"], "same-family",
                 "VERIFIED: Sky High is D'Lo Brown's Rydeen Bomb — a high-lifting sitout powerbomb/spinebuster; "
                 "Liger Bomb is a sitout powerbomb"),
    "samoan driver": (["death valley driver"], "same-family",
                      "VERIFIED: Samoan Driver is a fireman's-carry driver (pull over the shoulder, sitout, "
                      "opponent lands upper back/neck); Death Valley Driver is the nearest fireman's-carry driver "
                      "(tosses forward off the shoulders) — family, not the same move"),
    "landslide": (["death valley driver"], "same-family",
                  "VERIFIED: Landslide IS a Samoan driver (Nakamura's former finisher); Death Valley Driver is "
                  "the nearest fireman's-carry driver — family, not the same move"),
    "attitude adjustment": (["death valley driver"], "same-family",
                            "VERIFIED: the Attitude Adjustment is a fireman's-carry takeover (toss off the shoulders "
                            "onto the back); Death Valley Driver is the same fireman's-carry driver family"),
    "f u": (["death valley driver"], "same-family",
            "the F-U was Cena's name for the Attitude Adjustment = fireman's-carry takeover"),
    "fireman s carry takeover": (["death valley driver"], "same-family",
                                 "fireman's-carry takeover = Death Valley Driver family"),
    "samoan drop": (["top rope samoan drop"], "same-family",
                    "only Samoan Drop clip in either game is VPW2's top-rope variant; the standing drop previews with it"),
    "military press drop": (["gorilla slam"], "same-family",
                            "gorilla slam = press overhead + slam; military press drop = press + drop"),
    "military press slam": (["gorilla slam"], "same-family",
                            "gorilla slam = press overhead + slam"),
    "gorilla press": (["gorilla slam"], "same-family",
                      "gorilla press lift + drop = gorilla slam"),
    "poison rana": (["hurricanrana", "huracanrana"], "same-family",
                    "poison rana is a hurricanrana variant"),
    "rana": (["hurricanrana", "huracanrana"], "same-family",
             "'rana = hurricanrana"),
    "hurricanrana": (["huracanrana"], "same-move",
                     "spelling variant; the standing hurricanrana (the 'hurricanrana' key is the top-rope dive version)"),
    "head scissors": (["hurricanrana", "huracanrana"], "same-family",
                      "head scissors takedown = hurricanrana"),
    "headscissors": (["hurricanrana", "huracanrana"], "same-family",
                     "headscissors takedown = hurricanrana"),
    "whiplash neckbreaker": (["neckbreaker"], "same-family",
                             "whiplash neckbreaker is a neckbreaker variant"),
    "wrecking ball dropkick": (["dropkick"], "same-family",
                               "wrecking ball dropkick is a dropkick variant"),
    "half half suplex": (["half nelson suplex"], "same-family",
                         "half & half suplex = half nelson suplex"),
    "corner choke": (["foot choke"], "same-family",
                     "corner choke = choke applied in the corner; VPW2 foot choke is the corner choke clip"),
    "tidal wave": (["body splash"], "same-family",
                   "Tidal Wave is Typhoon's corner body avalanche; KoC2 corner body splash is the same corner-splash action"),
    "body avalanche": (["body splash"], "same-family",
                       "body avalanche = corner body splash"),
    "big splash": (["body splash"], "same-family",
                   "big splash = body splash"),
    "strong punch": (["jaw punch"], "same-family",
                     "strong punch = hard punch; jaw punch is the standing strong punch clip"),
    "punch": (["jaw punch"], "same-family",
              "generic punch; jaw punch is the standing punch clip"),
    "hook punch": (["jaw punch"], "same-family",
                   "hook punch; jaw punch is the standing punch clip"),
    "overhand punch": (["jaw punch"], "same-family",
                       "overhand punch; jaw punch is the standing punch clip"),
    "undertaker punch": (["jaw punch"], "same-family",
                         "Undertaker's big punch; jaw punch is the standing punch clip"),
    "backbreaker": (["schmidt backbreaker", "pendulum backbreaker",
                     "canadian backbreaker", "argentine backbreaker"],
                    "same-family",
                    "no bare 'backbreaker' clip exists in either game; nearest named backbreaker variant in a compatible category"),
    "facebreaker": (["jawbreaker"], "same-family",
                    "facebreaker drives the face into the attacker's body; jawbreaker is the closest face/jaw impact clip"),
    "bionic elbow": (["elbow smash"], "same-family",
                     "bionic elbow is a running/jumping elbow smash"),
    "elbow strike": (["elbow smash"], "same-family",
                     "elbow strike = elbow smash"),
    "back elbow strike": (["back elbow"], "same-move",
                          "back elbow strike = back elbow"),
    "axe handle": (["double axe handle"], "same-family",
                   "axe handle is the single-hand overhead chop; double axe handle is the closest axe-handle clip"),
    "sledge": (["double axe handle"], "same-family",
               "sledge = double axe handle strike"),
    "back sledge": (["double axe handle"], "same-family",
                    "back sledge = double axe handle strike to the back"),
    "jumping knee drop": (["jumping double kneedrop"], "same-family",
                          "jumping knee drop; closest clip is the jumping double kneedrop"),
    "jumping knee": (["jumping knee attack"], "same-family",
                     "jumping knee = jumping knee attack"),
    "jumping knee strike": (["jumping knee attack"], "same-family",
                            "VPW2's jumping knee strike has no bank clip; jumping knee attack is the usable jumping-knee clip"),
    "knee strikes": (["body grab knee strikes"], "same-family",
                     "knee strikes from a tie-up/grab"),
    "psych out rebound lariat": (["lariat"], "same-family",
                                 "rebound lariat = running lariat"),
    "diving lariat": (["flying lariat"], "same-family",
                      "diving lariat = flying lariat"),
    "kane diving lariat": (["flying lariat"], "same-family",
                           "diving lariat = flying lariat"),
    "frying pan chop": (["brain chop"], "same-family",
                        "frying pan chop is a flat-hand chop to the head; brain chop is the closest chop"),
    "forehead bite": (["bite"], "same-family",
                      "forehead bite = bite"),
    "clubbing chest strike": (["club to chest"], "same-family",
                              "same named action; the VPW2 clip is the apron version"),
    "reverse mat slam": (["reverse facebuster"], "same-family",
                         "reverse mat slam = reverse facebuster (face into the mat from behind)"),
    "belly stomp": (["stomping"], "same-family",
                    "belly stomp = stomp on a downed opponent"),
    "leg stomp": (["stomping"], "same-family",
                  "leg stomp = stomp on a downed opponent"),
    "knee lift": (["knee lift", "body knee lift"], "same-family",
                  "knee lift"),
    "knee lifts": (["knee lift", "body knee lift"], "same-family",
                   "knee lifts"),
    "choke toss": (["chokeslam"], "same-family",
                   "choke toss = choke + throw; chokeslam is the closest choke throw"),
    "two handed chokeslam": (["chokeslam"], "same-move",
                             "a two-handed chokeslam IS a chokeslam"),
    "exploder suplex": (["exploder"], "same-move",
                        "the Exploder IS a suplex; Japanese games call it just 'Exploder'"),
    "achilles lock": (["achilles hold"], "same-move",
                      "Achilles lock = Achilles hold (ankle lock)"),
    "walls of jericho": (["boston crab"], "same-move",
                         "the Walls of Jericho IS a Boston crab (elevated)"),
    "liontamer": (["boston crab"], "same-family",
                  "the Liontamer is Jericho's Boston crab variant"),
    "crippler crossface": (["crossface of jado"], "same-family",
                           "Crippler Crossface is a crossface; Crossface of JADO is the crossface clip"),
    "crossface": (["crossface of jado"], "same-family",
                  "crossface; Crossface of JADO is the crossface clip"),
    "back choke": (["rear naked choke"], "same-move",
                   "a back choke IS a rear naked choke"),
    "back sleeper": (["sleeperhold"], "same-family",
                     "sleeper applied from behind"),
    "cross arm lock": (["cross armbar"], "same-move",
                       "cross arm lock = cross armbar"),
    "front neck lock": (["front choke"], "same-family",
                        "front neck hold; front choke is the closest front neck hold"),
    "right hook": (["hook"], "same-move",
                   "a right hook IS a hook"),
    "left hook": (["hook"], "same-move",
                  "a left hook IS a hook"),
    "rear ankle lock": (["ankle lock"], "same-family",
                        "ankle lock from behind"),
    "reverse anklelock": (["ankle lock"], "same-family",
                          "reverse ankle lock; ankle lock is the closest ankle-lock clip"),
    "reverse ankle lock": (["ankle lock"], "same-family",
                           "reverse ankle lock; ankle lock is the closest ankle-lock clip"),
    "side ankle lock": (["ankle lock"], "same-family",
                        "ankle lock from the side"),
    "side anklelock": (["ankle lock"], "same-family",
                       "ankle lock from the side"),
    "minoru special": (["minoru special ii", "minoru special i"], "same-move",
                       "Minoru Special 2 = Minoru Special II (KoC2 uses roman numerals)"),
    "russian sweep": (["russian leg sweep"], "same-move",
                      "Russian sweep = Russian legsweep"),
    "shoulder block": (["shoulder tackle"], "same-family",
                       "shoulder block = shoulder tackle"),
    "shoulder thrust": (["shoulder tackle"], "same-family",
                        "shoulder thrust = shoulder tackle"),
    "side headlock": (["headlock"], "same-family",
                      "side headlock = headlock"),
    "austin elbow drop": (["elbow drop"], "same-move",
                          "Austin's elbow drop = elbow drop"),
    "spinning wheel kick": (["spin kick"], "same-family",
                            "spinning wheel kick = spin kick"),
    "back spinning wheel kick": (["spin kick"], "same-family",
                                 "back spinning wheel kick = spin kick"),
    "atomic drop": (["manhattan drop"], "same-family",
                    "atomic drop = Manhattan drop (opponent dropped tailbone-first onto the knee)"),
    "crossbody": (["flying body attack"], "same-family",
                  "crossbody is a flying body attack (jump onto the opponent, body-first, arms crossed)"),
    "cross body": (["flying body attack"], "same-family",
                   "crossbody is a flying body attack (jump onto the opponent, body-first, arms crossed)"),
    "back suplex": (["backdrop"], "same-move",
                    "back suplex = backdrop (the Japanese name for a back suplex)"),
    "head scissor": (["hurricanrana", "huracanrana"], "same-family",
                     "head scissors takedown = hurricanrana"),
    "headscissor": (["hurricanrana", "huracanrana"], "same-family",
                    "head scissors takedown = hurricanrana"),
    "back kick": (["spin kick"], "same-family",
                  "back kick is a spinning back/heel kick; spin kick is the closest clip"),
    "knee drop": (["jumping double kneedrop"], "same-family",
                  "knee drop onto a downed opponent; closest clip is the jumping double kneedrop"),
    # verdicts: no equivalent exists
    "stun gun": ([], "GAP",
                 "no stun gun clip; KoC2 'Stun Gun Peace Crusher' is a different move (Barton's finisher, apron category)"),
    "muta lock": ([], "GAP",
                  "VERIFIED: the Muta Lock is an inverted-STF bridge hold (legs crossed, bridge back, facelock) — "
                  "not figure-four; no equivalent in VPW2/KoC2 (STF is a different hold)"),
    "decapitator": ([], "GAP",
                    "rope-leaning neck attack (2K support lists it under Ropes/Leaning); no rope-leaning neckbreaker clip"),
    "back stabber": ([], "GAP",
                     "no backstabber in VPW2/KoC2"),
    "alley oop": ([], "GAP",
                  "no alley oop in VPW2/KoC2"),
    "stump puller": ([], "GAP",
                     "no stump puller in VPW2/KoC2; nearest leg locks are different holds"),
    "arm crusher": ([], "GAP",
                    "no ground arm-strike equivalent; KoC2 Leg Hook Arm Crusher is a submission hold, not a strike"),
    "argentine knee strike": ([], "GAP",
                              "no argentine knee strike; argentine moves in both games are rack throws"),
    "leg toss": ([], "GAP",
                 "no leg toss in VPW2/KoC2; mechanics unclear from the name alone"),
    "elbow drop knee crusher": ([], "GAP",
                                "two-part combo (elbow drop + knee crusher); no combo equivalent"),
    "leg drop guillotine": ([], "GAP",
                            "guillotine leg drop on a rope-hung opponent; no rope-hung leg drop clip"),
    "rope choke": ([], "GAP",
                   "no rope-hung choke clip; nearest chokes are ground/corner, not rope-hung"),
    "top rope choke": ([], "GAP",
                       "no top-rope/rope-hung choke clip"),
    "inverted powerslam": ([], "GAP",
                           "VPW2 powerslam is a front grapple; no inverted/back powerslam clip"),
    "inverted suplex": ([], "GAP",
                        "no inverted suplex; VPW2 suplex is a standing front grapple"),
    "back superplex": ([], "GAP",
                       "no back superplex clip; the standard superplex is front-facing (orientation mismatch)"),
    "avalanche shove": ([], "GAP",
                        "no shove in either game"),
    "shove": ([], "GAP",
              "no shove in either game"),
    "great muta": ([], "GAP",
                   "VPW2 Great Muta taunt has no bank clip; no KoC2 equivalent"),
    "bronco buster": ([], "GAP",
                      "no bronco buster in VPW2/KoC2"),
    "thesz press": ([], "GAP",
                    "no Thesz press in VPW2/KoC2"),
    "619": ([], "GAP",
            "Rey Mysterio's rope signature; no equivalent"),
    "1 d": ([], "GAP",
            "Dudleys' 1-D (flapjack/cutter combo); no equivalent"),
    "1916": ([], "GAP",
             "named move with no VPW2/KoC2 equivalent"),
    "arm drag": ([], "GAP",
                 "no arm drag in either game's mapped library (VPW2/KoC2 pool has no arm-drag clip; "
                 "it may exist in the unreferenced VPW2 bank clips — follow-up, not mapped here)"),
    "russian neck drop": ([], "GAP",
                          "Russian neck drop lands the opponent neck-first; the legsweep clip would show a different landing"),
    "drop toe hold": ([], "GAP",
                      "no drop toe hold in VPW2/KoC2"),
    "reverse armbar": ([], "GAP",
                       "no reverse armbar; a plain armbar is a different hold"),
    "flatliner": ([], "GAP",
                  "no flatliner in VPW2/KoC2"),
    "snapmare driver": ([], "GAP",
                        "snapmare + driver combo; a snapmare clip would show only half the move"),
    "gory special": ([], "GAP",
                     "no Gory special in VPW2/KoC2"),
}

# leading position/setup modifiers stripped for family matching (repeatable).
# NOTE: 'back', 'inverted', 'reverse', 'double', 'assisted' are deliberately
# NOT here — they change the move, its orientation, or its performer count.
STRIP_PREFIX = [
    "top rope", "middle rope", "second rope", "2nd rope",
    "rope assisted", "rope hung", "apron hung",
    "diving", "avalanche", "springboard", "slingshot",
    "running", "jumping", "jump", "super", "flying",
    "corner", "standing", "kneeling", "delayed", "snap",
    "suicide", "rebound", "basement", "front", "short arm",
    "pull back", "butterfly", "capture", "swinging", "freefall",
    "glorious", "right", "left", "wrist clutch", "lift", "lifting",
    "spinning", "rolling", "tornado", "corkscrew", "roundhouse",
    "tie up", "sumo", "overhead", "apron", "release", "hammerlock",
    "deadlift", "twisting", "sliding", "low angle", "low altitude",
    "catapult", "seated", "high dive", "cornered", "road dogg",
    "round", "low", "spin out", "spin", "extended", "headlock",
    "crucifix", "sit out", "sitout", "elevated", "falling", "handstand",
]
# NOTE on prefix order: "low altitude"/"low angle" must precede "low", and
# "spin out" must precede "spin", or the short prefix strips first and
# leaves a nonsense core ("altitude roundhouse", "out powerbomb").
# trailing phrases stripped for family matching ("dropkick to knee" -> "dropkick")
STRIP_TRAILING = [
    "to the outside", "to outside", "with slide",
    "to the gut", "to the head", "to the back", "to the leg",
    "to the arm", "to the chest", "to the knee",
    "to arm", "to leg", "to head", "to back", "to chest",
    "to gut", "to knee", "from ring", "onto announce table",
]
STRIP_SUFFIX = ["hold", "pin", "cover", "slam", "drop", "takedown"]

# ---------------------------------------------------------------- pin overrides
# move_id -> (clip_id, source, confidence, note) or ("GAP", reason)
# Every one of the 111 pins was hand-reviewed; see equivalence-report.md.
PIN_OVERRIDES = {
    "2k26_2k26_apron_powerbomb": ("vpw2_vpw2_apron_powerbomb", "vpw2", "exact-name", "exact name match (first batch)"),
    "2k26_2k26_big_boot_4": ("koc2_koc2_big_boot", "koc2", "same-move", "first batch picked Big Boot 4, but that KoC2 entry is a Counter Moves version; base Big Boot is the clean standing strike clip"),
    "2k26_2k26_ddt_5": ("vpw2_vpw2_ddt", "vpw2", "same-move", "base name match (first batch); kneeling vs standing DDT, same core"),
    "2k26_2k26_double_axe_handle_10": ("vpw2_vpw2_double_axe_handle", "vpw2", "same-move", "base name match (first batch)"),
    "2k26_2k26_elbow_smash_7": ("koc2_koc2_elbow_smash", "koc2", "same-move", "base name match (first batch)"),
    "2k26_2k26_eye_rake_6": ("vpw2_vpw2_eye_rake", "vpw2", "same-move", "base name match (first batch)"),
    "2k26_2k26_german_suplex_7": ("vpw2_vpw2_german_suplex", "vpw2", "same-move", "base name match (first batch)"),
    "2k26_2k26_great_muta_4": ("GAP", "VPW2 Great Muta taunt has no bank clip; no KoC2 equivalent taunt"),
    "2k26_2k26_headbutt_8": ("koc2_koc2_headbutt", "koc2", "same-move", "base name match (first batch)"),
    "2k26_2k26_kitchen_sink_2": ("koc2_koc2_kitchen_sink_2", "koc2", "exact-name", "exact name match (first batch)"),
    "2k26_2k26_powerbomb_7": ("vpw2_vpw2_powerbomb", "vpw2", "same-move", "base name match (first batch)"),
    "2k26_2k26_scoop_slam_3": ("koc2_koc2_scoop_slam_3", "koc2", "exact-name", "exact name match (first batch)"),
    "2k26_2k26_shining_wizard_2": ("koc2_koc2_shining_wizard_2", "koc2", "exact-name", "exact name match (first batch)"),
    "2k26_2k26_snake_eyes_2": ("vpw2_vpw2_snake_eyes", "vpw2", "same-move", "base name match (first batch)"),
    "2k26_2k26_spinebuster_14": ("koc2_koc2_spinebuster", "koc2", "same-move", "base name match (first batch); note: the only spinebuster clip in either game is KoC2's Ground Clutch Reversal version — the reversal is the setup, the spinebuster is the move"),
    "2k26_2k26_superplex_3": ("vpw2_vpw2_superplex", "vpw2", "same-move", "base name match (first batch)"),
    "2k26_2k26_suplex_11": ("vpw2_vpw2_suplex", "vpw2", "same-move", "base name match (first batch)"),
    "2k26_2k26_suplex_12": ("vpw2_vpw2_suplex", "vpw2", "same-move", "base name match (first batch)"),
    "2k26_2k26_suplex_9": ("vpw2_vpw2_suplex", "vpw2", "same-move", "base name match (first batch)"),
    "2k26_2k26_tope_con_hilo_1": ("vpw2_vpw2_tope_con_hilo", "vpw2", "same-move", "base name match (first batch)"),
    "2k26_2k26_diving_moonsault_2": ("vpw2_vpw2_moonsault_press", "vpw2", "same-move", "diving moonsault = moonsault press"),
    "2k26_2k26_diving_moonsault_6": ("vpw2_vpw2_moonsault_press", "vpw2", "same-move", "diving moonsault = moonsault press"),
    "2k26_2k26_rock_bottom_3": ("vpw2_vpw2_uranage", "vpw2", "same-move", "Rock Bottom is a side slam; uranage is the Japanese name for a side slam"),
    "2k26_2k26_samoan_drop_1": ("vpw2_top_rope_samoan_drop", "vpw2", "same-family", "only Samoan Drop clip in either game is VPW2's top-rope variant; corner position matches"),
    "2k26_2k26_samoan_drop_9": ("vpw2_top_rope_samoan_drop", "vpw2", "same-family", "only Samoan Drop clip in either game is VPW2's top-rope variant; standing drop previews with it"),
    "2k26_2k26_sky_high_1": ("vpw2_vpw2_liger_bomb", "vpw2", "same-family", "VERIFIED: Sky High is D'Lo Brown's Rydeen Bomb — a high-lifting sitout powerbomb/spinebuster; Liger Bomb is a sitout powerbomb"),
    "2k26_2k26_sky_high_2": ("vpw2_vpw2_liger_bomb", "vpw2", "same-family", "VERIFIED: Sky High is D'Lo Brown's Rydeen Bomb — a high-lifting sitout powerbomb/spinebuster; Liger Bomb is a sitout powerbomb (corner variant)"),
    "2k26_alley_oop_2": ("GAP", "no alley oop in VPW2/KoC2"),
    "2k26_apron_hung_jumping_knee_drop": ("vpw2_jumping_double_kneedrop", "vpw2", "same-family", "jumping knee drop core; apron-hung position stripped; clip is the double-knee version"),
    "2k26_argentine_knee_strike_1": ("GAP", "no argentine knee strike; argentine moves in both games are rack throws"),
    "2k26_arm_crusher": ("GAP", "no ground arm-strike equivalent; KoC2 Leg Hook Arm Crusher is a submission hold, not a strike"),
    "2k26_avalanche_back_body_drop": ("koc2_koc2_backdrop_3", "koc2", "same-family", "back body drop = backdrop; avalanche/top-rope position stripped; KoC2 Backdrop 3 is the front-grapple backdrop"),
    "2k26_avalanche_german_suplex_1": ("vpw2_vpw2_german_suplex", "vpw2", "same-family", "avalanche variant previews with the base german suplex"),
    "2k26_avalanche_half_half_suplex": ("vpw2_vpw2_half_nelson_suplex", "vpw2", "same-family", "half & half suplex = half nelson suplex; avalanche position stripped"),
    "2k26_avalanche_hurricanrana_1": ("koc2_koc2_hurricanrana", "koc2", "same-family", "avalanche variant previews with the top-rope hurricanrana"),
    "2k26_avalanche_samoan_drop_1": ("vpw2_top_rope_samoan_drop", "vpw2", "same-family", "avalanche = top rope; only Samoan Drop clip available"),
    "2k26_avalanche_samoan_drop_2": ("vpw2_top_rope_samoan_drop", "vpw2", "same-family", "avalanche = top rope; only Samoan Drop clip available"),
    "2k26_avalanche_shove": ("GAP", "no shove in either game"),
    "2k26_back_stabber_5": ("GAP", "no backstabber in VPW2/KoC2"),
    "2k26_back_superplex_2": ("GAP", "no back superplex clip; the standard superplex is front-facing (orientation mismatch)"),
    "2k26_backbreaker_3": ("vpw2_vpw2_schmidt_backbreaker", "vpw2", "same-family", "no bare 'backbreaker' clip exists; Schmidt is a front-grapple backbreaker variant"),
    "2k26_backbreaker_6": ("vpw2_vpw2_pendulum_backbreaker", "vpw2", "same-family", "no bare 'backbreaker' clip exists; Pendulum is the back-grapple backbreaker variant (orientation matches)"),
    "2k26_backdrop_suplex_6": ("koc2_koc2_backdrop_2", "koc2", "same-family", "ground backdrop from a pick-up; backdrop = backdrop suplex family"),
    "2k26_baseball_slide_rana": ("koc2_huracanrana", "koc2", "same-family", "standing hurricanrana; baseball-slide entry stripped (the top-rope hurricanrana clip is a dive, this move is a front grapple)"),
    "2k26_belly_stomp_2": ("vpw2_vpw2_stomping_2", "vpw2", "same-family", "belly stomp = stomp on a downed opponent"),
    "2k26_clubbing_chest_strike": ("vpw2_vpw2_club_to_chest", "vpw2", "same-family", "same named action; the VPW2 clip is the apron version"),
    "2k26_corner_choke_1": ("vpw2_vpw2_foot_choke", "vpw2", "same-family", "corner choke = choke applied in the corner; VPW2 foot choke is the corner choke clip"),
    "2k26_d_lo_brown_4": ("GAP", "wrestler-specific taunt; no equivalent"),
    "2k26_decapitator_2": ("GAP", "rope-leaning neck attack (2K support lists it under Ropes/Leaning); no rope-leaning neckbreaker clip"),
    "2k26_decapitator_3": ("GAP", "rope-leaning neck attack (2K support lists it under Ropes/Leaning); no rope-leaning neckbreaker clip"),
    "2k26_diving_body_splash_4": ("koc2_pearl_harbor_splash", "koc2", "same-family", "diving body splash = top-rope splash; Pearl Harbor Splash is KoC2's top-rope diving splash"),
    "2k26_diving_senton_bomb_3": ("vpw2_vpw2_diving_senton", "vpw2", "same-move", "diving senton bomb = diving senton"),
    "2k26_drifter_stomps": ("koc2_corner_stomping", "koc2", "same-family", "corner stomps (Elias's Drifter stomps are corner stomps)"),
    "2k26_elbow_drop_knee_crusher": ("GAP", "two-part combo (elbow drop + knee crusher); no combo equivalent"),
    "2k26_forehead_bite_1": ("koc2_bite", "koc2", "same-family", "bite core; rope-hung position stripped"),
    "2k26_frying_pan_chop_2": ("vpw2_vpw2_brain_chop_2", "vpw2", "same-family", "frying pan chop is a flat-hand chop to the head; brain chop is the closest chop"),
    "2k26_headbutt_to_the_gut": ("koc2_stomach_headbutt_2", "koc2", "same-move", "headbutt to the gut = stomach headbutt"),
    "2k26_ilja_dragunov_3": ("GAP", "wrestler-specific taunt; no equivalent"),
    "2k26_inverted_powerslam_2": ("GAP", "VPW2 powerslam is a front grapple; no inverted/back powerslam clip"),
    "2k26_inverted_suplex_1": ("GAP", "no inverted suplex; VPW2 suplex is a standing front grapple, this move is a kneeling ground move"),
    "2k26_kinshasa_1": ("koc2_busaiku_knee", "koc2", "same-family", "VERIFIED: Nakamura's KoC2 moveset (2004, pre-Boma Ye) has no Boma Ye/Kinshasa; Busaiku Knee is KENTA's running knee strike to the face — the same technique"),
    "2k26_kinshasa_2": ("koc2_busaiku_knee", "koc2", "same-family", "VERIFIED: Nakamura's KoC2 moveset (2004, pre-Boma Ye) has no Boma Ye/Kinshasa; Busaiku Knee is KENTA's running knee strike to the face — the same technique"),
    "2k26_kinshasa_3": ("koc2_busaiku_knee", "koc2", "same-family", "VERIFIED: Nakamura's KoC2 moveset (2004, pre-Boma Ye) has no Boma Ye/Kinshasa; Busaiku Knee is KENTA's running knee strike to the face — the same technique (corner variant)"),
    "2k26_kinshasa_72": ("koc2_busaiku_knee", "koc2", "same-family", "VERIFIED: Nakamura's KoC2 moveset (2004, pre-Boma Ye) has no Boma Ye/Kinshasa; Busaiku Knee is KENTA's running knee strike to the face — the same technique"),
    "2k26_kneeling_back_sledge_1": ("vpw2_vpw2_double_axe_handle", "vpw2", "same-family", "sledge = double axe handle strike"),
    "2k26_landslide": ("vpw2_vpw2_death_valley_driver", "vpw2", "same-family", "VERIFIED: Landslide IS a Samoan driver (Nakamura's former finisher); Death Valley Driver is the nearest fireman's-carry driver — family, not the same move (DVD tosses forward off the shoulders; Samoan Driver pulls over the shoulder into a sitout)"),
    "2k26_leg_drop_guillotine": ("GAP", "guillotine leg drop on a rope-hung opponent; no rope-hung leg drop clip"),
    "2k26_leg_stomp": ("vpw2_vpw2_stomping_2", "vpw2", "same-family", "leg stomp = stomp on a downed opponent"),
    "2k26_leg_toss": ("GAP", "no leg toss in VPW2/KoC2; mechanics unclear from the name alone"),
    "2k26_lo_down_1": ("vpw2_diving_legdrop", "vpw2", "same-move", "VERIFIED: Lo Down is D'Lo Brown's top-rope legdrop finisher (occupies a finisher slot in 2K26 movesets)"),
    "2k26_lo_down_2": ("vpw2_diving_legdrop", "vpw2", "same-move", "VERIFIED: Lo Down is D'Lo Brown's top-rope legdrop finisher (occupies a finisher slot in 2K26 movesets)"),
    "2k26_middle_rope_kinshasa": ("koc2_busaiku_knee", "koc2", "same-family", "VERIFIED: Nakamura's KoC2 moveset has no Boma Ye/Kinshasa; Busaiku Knee is the running knee strike to the face — the same technique (middle-rope variant)"),
    "2k26_middle_rope_senton_1": ("vpw2_vpw2_diving_senton", "vpw2", "same-family", "middle-rope variant of the diving senton"),
    "2k26_military_press_drop_3": ("koc2_koc2_gorilla_slam", "koc2", "same-family", "gorilla slam = press overhead + slam; military press drop = press + drop"),
    "2k26_muta_lock_1": ("GAP", "VERIFIED: the Muta Lock is an inverted-STF bridge hold (legs crossed, bridge back, facelock) — not figure-four; no equivalent in VPW2/KoC2 (STF is a different hold)"),
    "2k26_nakamura_2": ("GAP", "wrestler-specific taunt; no equivalent"),
    "2k26_psych_out_rebound_lariat": ("vpw2_vpw2_lariat_2", "vpw2", "same-family", "rebound lariat = running lariat; VPW2 base 'lariat' is a counter-move version, lariat 2 is the clean running lariat"),
    "2k26_rapid_knee_lifts": ("koc2_body_knee_lift", "koc2", "same-family", "knee lift core; rope position stripped"),
    "2k26_reverse_mat_slam_2": ("vpw2_reverse_facebuster", "vpw2", "same-family", "reverse mat slam = reverse facebuster (face into the mat from behind); kneeling vs standing"),
    "2k26_right_forearm_club": ("GAP", "no forearm club in either game"),
    "2k26_right_kick_to_leg": ("vpw2_vpw2_low_kick", "vpw2", "same-move", "a kick to the leg IS a low kick"),
    "2k26_ripcord_forearm_smash": ("GAP", "no forearm smash in either game"),
    "2k26_rope_assisted_senton": ("vpw2_vpw2_senton", "vpw2", "same-family", "rope assist stripped; ground senton"),
    "2k26_rope_assisted_stomp": ("vpw2_vpw2_stomping_2", "vpw2", "same-family", "rope assist stripped; ground stomp"),
    "2k26_rope_choke_3": ("GAP", "no rope-hung choke clip; nearest chokes are ground/corner, not rope-hung"),
    "2k26_rope_clothesline": ("vpw2_vpw2_lariat_2", "vpw2", "same-family", "clothesline = lariat; rope rebound = running lariat"),
    "2k26_rope_hung_knee_lift_1": ("koc2_body_knee_lift", "koc2", "same-family", "knee lift core; rope-hung position stripped"),
    "2k26_running_powerslam_1": ("vpw2_vpw2_powerslam", "vpw2", "same-family", "running variant previews with the base powerslam"),
    "2k26_sami_zayn_1": ("GAP", "wrestler-specific taunt; no equivalent"),
    "2k26_samoan_driver_1": ("vpw2_vpw2_death_valley_driver", "vpw2", "same-family", "VERIFIED: Samoan Driver is a fireman's-carry driver (pull over the shoulder, sitout, opponent lands upper back/neck); Death Valley Driver is the nearest fireman's-carry driver — family, not the same move"),
    "2k26_samoan_splash": ("koc2_pearl_harbor_splash", "koc2", "same-family", "Samoan Splash is a top-rope splash; Pearl Harbor Splash is KoC2's top-rope diving splash"),
    "2k26_sheamus_2": ("GAP", "wrestler-specific taunt; no equivalent"),
    "2k26_springboard_poison_rana": ("koc2_koc2_hurricanrana", "koc2", "same-family", "springboard poison rana is a hurricanrana variant; top-rope hurricanrana clip"),
    "2k26_stone_cold_3": ("GAP", "wrestler-specific taunt; no equivalent"),
    "2k26_strong_punch": ("vpw2_jaw_punch", "vpw2", "same-family", "strong punch = hard punch; jaw punch is the standing strong punch clip"),
    "2k26_strong_style_stomp": ("koc2_corner_stomping", "koc2", "same-family", "corner stomp"),
    "2k26_stump_puller_leg_snap": ("GAP", "no stump puller in VPW2/KoC2; nearest leg locks are different holds"),
    "2k26_stun_gun_3": ("GAP", "no stun gun clip; KoC2 'Stun Gun Peace Crusher' is a different move (Barton's finisher, apron category)"),
    "2k26_the_last_ride_1": ("koc2_koc2_last_ride", "koc2", "same-move", "exact base name after stripping 'The'"),
    "2k26_tidal_wave_1": ("koc2_koc2_body_splash", "koc2", "same-family", "Tidal Wave is Typhoon's corner body avalanche; KoC2 corner body splash is the same corner-splash action"),
    "2k26_top_rope_choke_3": ("GAP", "no top-rope/rope-hung choke clip"),
    "2k26_top_rope_snapmare": ("koc2_koc2_snapmare", "koc2", "same-family", "top-rope variant previews with the base snapmare"),
    "2k26_trouble_in_paradise": ("koc2_high_roundhouse", "koc2", "same-family", "Trouble in Paradise is a jumping roundhouse kick; High Roundhouse is the closest roundhouse kick"),
    "2k26_vader_bomb": ("koc2_pearl_harbor_splash", "koc2", "same-family", "Vader Bomb is a top-rope splash; Pearl Harbor Splash is KoC2's top-rope diving splash"),
    "2k26_wake_up_19": ("GAP", "wrestler-specific taunt; no equivalent"),
    "2k26_wake_up_20": ("GAP", "wrestler-specific taunt; no equivalent"),
    "2k26_wake_up_36": ("GAP", "wrestler-specific taunt; no equivalent"),
    "2k26_wake_up_37": ("GAP", "wrestler-specific taunt; no equivalent"),
    "2k26_wake_up_38": ("GAP", "wrestler-specific taunt; no equivalent"),
    "2k26_whiplash_neckbreaker_1": ("vpw2_vpw2_neckbreaker", "vpw2", "same-family", "neckbreaker core; whiplash variant, corner position stripped"),
    "2k26_wrecking_ball_dropkick_2": ("koc2_koc2_dropkick", "koc2", "same-family", "wrecking ball dropkick is a dropkick variant; VPW2 dropkick is a dive-cat apron move, KoC2 dropkick is the standing strike"),
}

# ---------------------------------------------------------------- main

def load_json(path):
    with open(path) as f:
        return json.load(f)

class Matcher:
    def __init__(self):
        self.lib = load_json(LIB)["moves"]
        self.v_idx = load_json(os.path.join(HERE, "vpw2-name-index.json"))
        self.k_idx = load_json(os.path.join(HERE, "koc2-name-index.json"))
        self.v_map = load_json(os.path.join(HERE, "vpw2-map.json"))
        self.k_map = load_json(os.path.join(HERE, "koc2-map.json"))
        rep = load_json(os.path.join(HERE, "vpw2-map-report.json"))
        self.v_unmapped = set(u["library_id"] for u in rep["unmapped"])
        # fully-generic KoC2 placeholders: previews would show only a generic grapple
        self.k_fully_generic = {
            mid for mid, e in self.k_map.items()
            if e.get("placeholder") and e.get("generic_phases")
            and len(e["generic_phases"]) == len(e.get("phases") or [])
        }
        self.k_placeholder = {mid for mid, e in self.k_map.items()
                              if e.get("placeholder")}
        self.stats = {"name_exact": 0, "name_base": 0, "synonym": 0,
                      "family": 0, "pin": 0}

    # -- clip usability -------------------------------------------------
    def clip_usable(self, mid):
        if mid.startswith("vpw2_"):
            if mid not in self.v_map or mid in self.v_unmapped:
                return False
        elif mid.startswith("koc2_"):
            e = self.k_map.get(mid)
            if not e or e.get("motion_count", 0) == 0:
                return False
            if mid in self.k_fully_generic:
                return False
        else:
            return False
        e = self.lib.get(mid)
        if not e:
            return False
        if "attempt" in e["n"].lower():
            return False  # setup anims only, no throw
        return True

    def clip_flags(self, mid):
        e = self.lib[mid]
        flags = []
        if e.get("cat") == "system":
            flags.append("clip is a system/counter/reversal version (%s)" % e.get("c"))
        if mid in self.k_placeholder:
            flags.append("clip is placeholder-flagged (phase 1 is the generic grapple)")
        return flags

    # -- candidate picking ----------------------------------------------
    def key_hits(self, key, sources):
        """All (move_id, source) indexed under a key (with alternates)."""
        out = []
        for alt in key_alternates(key):
            for src, idx in (("vpw2", self.v_idx), ("koc2", self.k_idx)):
                if src not in sources:
                    continue
                for mid in idx.get(alt, []):
                    out.append((mid, src))
        return out

    def pick(self, key, cat2k, tier, core, sources=("vpw2", "koc2"),
             allow_tag=False, allow_dive=False):
        """Pick the best usable clip id for an index key."""
        best = None
        best_sort = None
        for mid, src in self.key_hits(key, sources):
            if not self.clip_usable(mid):
                continue
            e = self.lib[mid]
            if not compatible(cat2k, e.get("cat"), tier, core,
                              allow_tag=allow_tag, allow_dive=allow_dive):
                continue
            dist = cat_distance(cat2k, e.get("cat"))
            sort = (dist,
                    1 if e.get("cat") == "system" else 0,
                    1 if mid in self.k_placeholder else 0,
                    0 if src == "vpw2" else 1,
                    mid)
            if best_sort is None or sort < best_sort:
                best_sort = sort
                best = (mid, src)
        return best

    def diagnose(self, key, cat2k, tier, core, sources):
        """Why did a key that EXISTS fail to yield a clip? None if no key."""
        hits = self.key_hits(key, sources)
        if not hits:
            return None
        usable = [mid for mid, _ in hits if self.clip_usable(mid)]
        if not usable:
            return ("name matches '%s' but the clip(s) have no bank clip / "
                    "no motions / are setup anims" % key)
        cats = sorted({self.lib[m].get("cat") for m in usable})
        return ("name matches '%s' but the clip categories (%s) are "
                "incompatible with %s" % (key, "/".join(cats), cat2k))

    def result(self, mid, src, conf, note, method):
        """Build a result dict. Does NOT count stats — the caller counts
        when the result is actually returned (fallbacks must not count
        unless used)."""
        e = self.lib[mid]
        flags = self.clip_flags(mid)
        full_note = note
        if flags:
            full_note = note + " [" + "; ".join(flags) + "]"
        return {"clip_move_id": mid, "clip_name": e["n"], "source": src,
                "confidence": conf, "note": full_note,
                "clip_cat": e.get("cat")}

    def is_system_clip(self, mid):
        return self.lib[mid].get("cat") == "system"

    # -- gap rules --------------------------------------------------------
    def gap_reason(self, mid, entry, name_n):
        cat = entry.get("cat")
        if cat == "system":
            return "system entry (idle/entrance/get-up/comeback/reversal) — no preview clip"
        if name_n.startswith("reversal") or " - reversal" in name_n \
                or name_n.endswith(" reversal"):
            return "reversal entry — no standalone move to preview"
        if name_n.startswith("casket"):
            return "casket-match move — no equivalent in VPW2/KoC2"
        if name_n.startswith("weapon"):
            return "weapon move — no weapon moves in VPW2/KoC2"
        if name_n.startswith("stereo"):
            return "stereo double-team move (two attackers at once) — no stereo clip"
        if name_n.startswith("chain wrestling"):
            return "chain-wrestling sequence — not a standalone move"
        if "inferno" in name_n:
            return "inferno-match move — no equivalent in VPW2/KoC2"
        if "ambulance" in name_n:
            return "ambulance-match move — no equivalent in VPW2/KoC2"
        if " vs " in name_n:
            return "situational vs-environment move — no standalone clip"
        if "sync" in name_n:
            return "situational sync move — no standalone clip"
        if "combo" in name_n:
            return "combo move (two moves chained) — no combo equivalent"
        if "combination" in name_n:
            return "combination (multiple strikes chained) — no combo equivalent"
        if name_n.endswith(" miss") or " - miss" in name_n:
            return "miss variant (whiffed move) — no clip"
        if name_n.startswith("wake up"):
            return "wrestler-specific taunt — no equivalent"
        if re.match(r"^(champion|challenger|pacing)(\s+\d+)?$", name_n) \
                or name_n.startswith("front row finger point"):
            return "entrance/victory pose or idle stance — not a move"
        if name_n.startswith("reposition"):
            return "positioning entry — not a move"
        return None

    # -- synonym attempt --------------------------------------------------
    def try_synonym(self, key, cat, sources, allow_tag, env_note, prefix_note=""):
        """Returns (result | None, gap_verdict | None, failed_note | None).
        The lookup tries compound alternates too, so 'sideslam' finds the
        'side slam' synonym and 'armdrag' finds the 'arm drag' verdict."""
        syn = None
        for alt in key_alternates(key):
            syn = SYNONYMS.get(alt)
            if syn:
                break
        if not syn:
            return None, None, None
        keys, conf, note = syn
        if conf == "GAP":
            return None, note, None
        # Lo Down is a verified top-rope legdrop mislabelled grapple_front
        allow_dive = key in ("lo down", "low down")
        for k in keys:
            got = self.pick(k, cat, "name", k, sources, allow_tag,
                            allow_dive=allow_dive)
            if got:
                return self.result(got[0], got[1], conf,
                                   env_note + prefix_note + note,
                                   "synonym"), None, None
        return None, None, ("synonym target '%s' has no usable clip in a "
                            "compatible category" % "/".join(keys))

    # -- the match --------------------------------------------------------
    def match(self, mid, entry, sources=("vpw2", "koc2"), allow_tag=False,
              pin_override=True):
        """Return (mapped_dict | None, gap_reason | None)."""
        if pin_override and mid in PIN_OVERRIDES:
            ov = PIN_OVERRIDES[mid]
            if ov[0] == "GAP":
                return None, ov[1]
            clip_id, src, conf, note = ov
            self.stats["pin"] += 1
            e = self.lib[clip_id]
            return {"clip_move_id": clip_id, "clip_name": e["n"],
                    "source": src, "confidence": conf, "note": note,
                    "clip_cat": e.get("cat")}, None
        name = strip_game_prefix(entry["n"])
        cat = entry.get("cat")
        full = strip_the(norm(name))
        base = strip_the(base_name(name))
        # environment prefixes (backstage areas / ringside): strip, match the core
        env_note = ""
        for env in ("reach", "trench", "barricade", "beam grapple"):
            if full.startswith(env + " "):
                full = full[len(env) + 1:]
                base = base_name(full)
                env_note = "%s variant; clip shows the in-ring version. " % env.title()
                break
        gr = self.gap_reason(mid, entry, full)
        if gr:
            return None, gr
        # taunts: exact-name taunt clips only
        if cat == "taunt":
            got = self.pick(full, cat, "name", full, sources, allow_tag)
            if got:
                self.stats["name_exact"] += 1
                return self.result(got[0], got[1], "exact-name",
                                   "exact-name taunt match", "name_exact"), None
            return None, "taunt — no matching taunt clip in " + "/".join(sources)
        # System clips (counter/reversal/hidden versions) are a LAST RESORT:
        # variant numbers are unrelated across games, so "Diamond Cutter 2"
        # in 2K26 must not preview with KoC2's "Diamond Cutter 2" (a German
        # Clutch Reversal) when the clean VPW2 diamond cutter exists. A
        # system clip is banked as a fallback and only returned if no later
        # stage finds a clean clip (e.g. spinebuster, which has no clean
        # clip anywhere).
        fallback = None  # (result_dict, method)
        # 1. exact full name (plus hand-designation variant)
        for key in (full, strip_hand(full)):
            got = self.pick(key, cat, "name", key, sources, allow_tag)
            if got:
                if self.is_system_clip(got[0]):
                    if fallback is None:
                        fallback = (self.result(
                            got[0], got[1], "exact-name",
                            env_note + "exact name match", "name_exact"),
                            "name_exact")
                    continue
                self.stats["name_exact"] += 1
                return self.result(got[0], got[1], "exact-name",
                                   env_note + "exact name match",
                                   "name_exact"), None
        # 2. base name (variant number stripped; plus hand variant)
        for key in (base, strip_hand(base)):
            if key == full:
                continue
            got = self.pick(key, cat, "name", key, sources, allow_tag)
            if got:
                if self.is_system_clip(got[0]):
                    if fallback is None:
                        fallback = (self.result(
                            got[0], got[1], "same-move",
                            env_note + "same move, 2K26 variant number stripped",
                            "name_base"), "name_base")
                    continue
                self.stats["name_base"] += 1
                return self.result(got[0], got[1], "same-move",
                                   env_note + "same move, 2K26 variant number stripped",
                                   "name_base"), None
        # 3. synonym table (hand-verified). A GAP verdict is final; a
        # failed target falls through to family matching.
        syn_fail = None
        for key in dict.fromkeys((base, strip_hand(base), full)):
            res, verdict, fail = self.try_synonym(key, cat, sources,
                                                  allow_tag, env_note)
            if verdict:
                return None, verdict
            if res:
                if res["clip_cat"] == "system":
                    if fallback is None:
                        fallback = (res, "synonym")
                    continue
                self.stats["synonym"] += 1
                return res, None
            if fail:
                syn_fail = fail
        # 4. family: build the strip ladder (base, then after each strip),
        # and try synonym + direct pick at EVERY level, longest first.
        # This matters: "Pull-Back Samoan Drop" must hit the "samoan drop"
        # synonym BEFORE the "drop" suffix strip turns it into "samoan".
        # The ladder starts from the hand-stripped base so the R/L strip
        # composes with the prefix strips ("running clothesline r" ->
        # "clothesline"). The unstripped base was already tried at the
        # name and synonym stages, so nothing is lost.
        fam_base = strip_hand(base)
        candidates = [(fam_base, ["hand R/L"] if fam_base != base else [])]
        core = fam_base
        stripped = list(candidates[0][1])
        changed = True
        while changed:
            changed = False
            for p in STRIP_PREFIX:
                if core.startswith(p + " "):
                    core = core[len(p) + 1:]
                    stripped.append(p)
                    candidates.append((core, list(stripped)))
                    changed = True
                    break
        for t in STRIP_TRAILING:
            if core.endswith(" " + t):
                core = core[:-(len(t) + 1)]
                stripped.append("'%s'" % t)
                candidates.append((core, list(stripped)))
                break
        for s in STRIP_SUFFIX:
            if core.endswith(" " + s):
                core = core[:-(len(s) + 1)]
                stripped.append("'%s'" % s)
                candidates.append((core, list(stripped)))
                break
        pl = core
        if re.search(r"(ches|shes|sses|xes|zes)$", pl):
            pl = pl[:-2]
        elif pl.endswith("s") and not pl.endswith("ss"):
            pl = pl[:-1]
        if pl != core and pl:
            stripped.append("plural")
            candidates.append((pl, list(stripped)))
        fam_fail = None
        for cand, strip_list in candidates:
            if not cand:
                continue
            note = ("modifiers stripped (%s); " % ", ".join(strip_list)
                    if strip_list else "")
            # Direct pick first: if the core literally exists as a key, it
            # beats any synonym (e.g. "facebuster" -> KoC2 facebuster, not
            # the jawbreaker synonym). No GAP-verdict core has a usable
            # direct clip, so the verdict below still fires for those.
            if strip_list:
                got = self.pick(cand, cat, "family", cand, sources, allow_tag)
                if got:
                    if self.is_system_clip(got[0]):
                        if fallback is None:
                            fallback = (self.result(
                                got[0], got[1], "same-family",
                                env_note + "variant previews with its base "
                                "move (stripped: %s)"
                                % ", ".join(strip_list), "family"), "family")
                    else:
                        self.stats["family"] += 1
                        return self.result(
                            got[0], got[1], "same-family",
                            env_note + "variant previews with its base move "
                            "(stripped: %s)" % ", ".join(strip_list),
                            "family"), None
                # dive moves: also try the diving form of the core
                if cat in ("dive", "springboard"):
                    got = self.pick("diving " + cand, cat, "family", cand,
                                    sources, allow_tag)
                    if got:
                        if self.is_system_clip(got[0]):
                            if fallback is None:
                                fallback = (self.result(
                                    got[0], got[1], "same-family",
                                    env_note + "dive variant previews with "
                                    "the diving form of its base move "
                                    "(stripped: %s)"
                                    % ", ".join(strip_list),
                                    "family"), "family")
                        else:
                            self.stats["family"] += 1
                            return self.result(
                                got[0], got[1], "same-family",
                                env_note + "dive variant previews with the "
                                "diving form of its base move (stripped: %s)"
                                % ", ".join(strip_list), "family"), None
            res, verdict, fail = self.try_synonym(
                cand, cat, sources, allow_tag, env_note, prefix_note=note)
            if verdict:
                return None, verdict
            if res:
                if res["clip_cat"] == "system":
                    if fallback is None:
                        fallback = (res, "synonym")
                else:
                    self.stats["synonym"] += 1
                    return res, None
            if fail and not fam_fail:
                fam_fail = fail
        # Last resort: the banked system clip (e.g. spinebuster — no clean
        # clip exists anywhere). It carries the system flag in its note.
        if fallback is not None:
            self.stats[fallback[1]] += 1
            return fallback[0], None
        for cand, _ in candidates:
            diag = self.diagnose(cand, cat, "family", cand, sources)
            if diag:
                return None, diag
        if fam_fail:
            return None, fam_fail
        if syn_fail:
            return None, syn_fail
        if len(candidates) > 1:
            return None, ("no VPW2/KoC2 equivalent — core '%s' (from '%s') "
                          "has no match" % (candidates[-1][0], base))
        return None, ("no VPW2/KoC2 equivalent — no name, synonym or "
                      "family match for '%s'" % base)

    # -- passes -------------------------------------------------------------
    def run_pass(self, prefix, sources=("vpw2", "koc2"), allow_tag=False,
                 pin_override=False):
        mapped, gaps = {}, []
        ids = sorted(k for k in self.lib if k.startswith(prefix))
        for mid in ids:
            entry = self.lib[mid]
            m, g = self.match(mid, entry, sources, allow_tag, pin_override)
            if m:
                mapped[mid] = {"name": entry["n"], "cat": entry.get("cat"),
                               **m}
            else:
                gaps.append({"move_id": mid, "name": entry["n"],
                             "cat": entry.get("cat"), "reason": g})
        return mapped, gaps


def counts(mapped, gaps):
    from collections import Counter
    c = Counter()
    for v in mapped.values():
        c["mapped"] += 1
        c["src_" + v["source"]] += 1
        c["conf_" + v["confidence"]] += 1
    c["gaps"] = len(gaps)
    c["total"] = len(mapped) + len(gaps)
    return dict(c)


def main():
    m = Matcher()
    print("clip usability: vpw2 usable = %d / %d, koc2 usable = %d / %d"
          % (sum(1 for k in m.v_map if m.clip_usable(k)), len(m.v_map),
             sum(1 for k in m.k_map if m.clip_usable(k)), len(m.k_map)))
    print("fully-generic KoC2 placeholders excluded:", len(m.k_fully_generic))

    # 1. 2K26 -> VPW2/KoC2 (pins hand-overridden)
    k26_mapped, k26_gaps = m.run_pass("2k26_", ("vpw2", "koc2"),
                                      pin_override=True)
    pins = load_json(os.path.join(HERE, "pinned-193.json"))
    pin_mapped = sum(1 for p in pins if p in k26_mapped)
    print("2k26: mapped %d gaps %d (pins: %d/%d mapped)"
          % (len(k26_mapped), len(k26_gaps), pin_mapped, len(pins)))
    print("  by method:", m.stats)
    json.dump({"mapped": k26_mapped, "gaps": k26_gaps},
              open(os.path.join(HERE, "k26-equivalence.json"), "w"), indent=1)

    # 2. No Mercy -> VPW2 by name
    m2 = Matcher()
    nm_mapped, nm_gaps = m2.run_pass("nm_", ("vpw2",), allow_tag=True)
    print("nm: mapped %d gaps %d" % (len(nm_mapped), len(nm_gaps)))
    print("  by method:", m2.stats)
    json.dump({"mapped": nm_mapped, "gaps": nm_gaps},
              open(os.path.join(HERE, "nm-equivalence.json"), "w"), indent=1)

    # 3. kocred + wk2 name-match check (both sources)
    m3 = Matcher()
    check = {}
    for prefix in ("kocred_", "wk2_"):
        for mid in sorted(k for k in m3.lib if k.startswith(prefix)):
            entry = m3.lib[mid]
            mm, g = m3.match(mid, entry, ("vpw2", "koc2"))
            check[mid] = {"name": entry["n"], "cat": entry.get("cat"),
                          "match": mm, "gap_reason": g}
    json.dump(check, open(os.path.join(HERE, "kocred-wk2-check.json"), "w"),
              indent=1)
    n_hit = sum(1 for v in check.values() if v["match"])
    print("kocred+wk2: %d/%d matched" % (n_hit, len(check)))

    summary = {
        "k26": counts(k26_mapped, k26_gaps),
        "k26_pins": {"total": len(pins), "mapped": pin_mapped,
                     "gaps": len(pins) - pin_mapped},
        "nm": counts(nm_mapped, nm_gaps),
        "kocred_wk2": {"total": len(check), "matched": n_hit},
        "methods_k26": dict(m.stats),
        "methods_nm": dict(m2.stats),
    }
    json.dump(summary, open(os.path.join(HERE, "equivalence-counts.json"),
                            "w"), indent=2)
    print(json.dumps(summary, indent=2))


if __name__ == "__main__":
    main()
