#!/usr/bin/env python3
"""Build Bannon VPW2 moveset data from the cracked VPW2 movesets (Lane M1).

Inputs (western-heart, branch muse/jp-sourcing -- W2 crack, 2026-11-19):
  teardown/virtual-pro-wrestling-2/moveset/decoded_movesets.json
      98 wrestlers, 14,118 moves (ROM-verified bitstream decode)
  teardown/virtual-pro-wrestling-2/moveset/move_anim_labels.json
      W2 labels for the 734 anims move_anim_map.json leaves unlabeled
      (208 named, 526 categorized, 0 unresolved)
  teardown/virtual-pro-wrestling-2/moveset/move_anim_map.json
      full anim index (6,291 clips; P1/P2 pairing for recv clips)
  teardown/virtual-pro-wrestling-2/animations/manifest.json
      clip index (6,291 NPY clips: 4,813 move + 1,478 system; nframes)
  teardown/virtual-pro-wrestling-2/roster/roster.json
      height/weight per wrestler

Outputs (under OUT_DIR, mirroring Bannon assets/moves/vpw2/):
  <slug>.json                  one full-fidelity moveset file per wrestler (98)
  moveset_sources_vpw2.json    engine registry, sibling moveset_sources.json schema
  vpw2_slot_map.json           menu_item -> category -> Bannon slot mapping
  vpw2_roster.json             the 98 wrestlers (id4, JP + romanized names, slug)
  README.md                    layout, counts, provenance, slot-map notes

Rules (Mars's lane brief):
  - Moves are the choreography; Bannon physics goes ON TOP (not here).
  - A move with no identifiable clip is recorded unlinked, never guessed.
  - NPY clips are REFERENCED by western-heart path, never copied.
  - Names: KoC2 FAQ/override spellings where they exist, else pykakasi
    Hepburn (flagged machine). The Japanese name + id4 are always kept,
    so a wrong romanization is recoverable.
  - Recv (P2) clips only where move_anim_map.json verifies the pairing
    (P1 at N, P2 at N+1, same move name). Otherwise no recv, no guess.

Usage:
  VPW2_DIR=<dir with the 5 western-heart files above> \
  KOC2_ROMANIZED=<koc2-roster-romanized.json> \
  python3 build_vpw2_movesets.py [OUT_DIR]
  Defaults: VPW2_DIR=/tmp/m1 (remote downloads), OUT_DIR=./build
  Needs: pip install pykakasi
"""
import json
import os
import re
import sys
import unicodedata
from collections import Counter
from pathlib import Path

HERE = Path(__file__).resolve().parent
VPW2_DIR = Path(os.environ.get("VPW2_DIR", "/tmp/m1"))
KOC2_ROMANIZED = Path(os.environ.get(
    "KOC2_ROMANIZED",
    os.path.expanduser("~/workspace/bannon-verify-and-complete/lanes/"
                       "w2-jp-re/work/koc2-roster-romanized.json")))

WH_BRANCH = "muse/jp-sourcing"
WH_CLIP_DIR = "teardown/virtual-pro-wrestling-2/animations/clips"
SOURCE_REF = (
    "western-heart teardown/virtual-pro-wrestling-2/moveset/"
    "decoded_movesets.json (branch muse/jp-sourcing, W2 ROM-verified crack) "
    "+ animations/manifest.json (6,291 clips)"
)
SOURCE_GAME = "Virtual Pro Wrestling 2: Oudou Keishou (N64, 2000)"

# Katakana loanwords -> English spelling. Copied from W2's romanize_koc2.py
# (KoC2 lane, same method) plus VPW2 additions marked [VPW2]. pykakasi gives
# phonetic readings (gureeto, buruu); the map gives the English spelling.
# Applied longest-first as substring matches; 'ザ' and 'ド' are whole-token
# only (they occur inside other words).
LOANWORDS = {'アイアン': 'Iron',
 'アシッド': 'Acid',
 'アステカ': 'Azteca',
 'アックス': 'Axe',
 'アニマル': 'Animal',
 'アブダラ': 'Abdullah',
 'アブドル': 'Abdul',
 'アミーゴ': 'Amigo',
 'アンダーソン': 'Anderson',
 'アンディ': 'Andy',
 'イーグル': 'Eagle',
 'ウイニング': 'Winning',
 'ウォリアー': 'Warrior',
 'ウォルフ': 'Wolf',
 'ウルフ': 'Wolf',
 'エイソン': 'Eison',
 'エッジ': 'Edge',
 'エドワード': 'Edward',
 'エル': 'El',
 'エルウィン': 'Elwin',
 'エルリック': 'Elric',
 'エンジェル': 'Angel',
 'エンペラー': 'Emperor',
 'エース': 'Ace',
 'オブライト': 'Albright',
 'オールマン': 'Allman',
 'カイザー': 'Kaiser',
 'カサンドラ': 'Cassandra',
 'カリー': 'Curry',
 'カルロス': 'Carlos',
 'カール': 'Carl',
 'ガリレイ': 'Galilei',
 'キッド': 'Kid',
 'キマラ': 'Kimala',
 'キル': 'Kill',
 'キング': 'King',
 'キース': 'Keith',
 'ギガント': 'Gigant',
 'クライ': 'Cry',
 'クランク': 'Crank',
 'クリントン': 'Clinton',
 'クレイジー': 'Crazy',
 'グラジエーター': 'Gladiator',
 'グラン': 'Gran',
 'グリーン': 'Green',
 'グルジャン': 'Gurjan',
 'グレート': 'Great',
 'ケアンズ': 'Cairns',
 'ケリー': 'Kelly',
 'ケンタウロ': 'Centaur',
 'ゲルハルト': 'Gerhardt',
 'ゲーリー': 'Gary',
 'コテ': 'Kote',
 'コング': 'Kong',
 'コンドル': 'Condor',
 'ゴースト': 'Ghost',
 'ゴードン': 'Gordon',
 'ゴールデン': 'Golden',
 'ゴールド': 'Gold',
 'サクソン': 'Saxon',
 'サバンナ': 'Savannah',
 'サファリ': 'Safari',
 'サム': 'Sam',
 'サムライ': 'Samurai',
 'サンダー': 'Thunder',
 'ザ': 'The',
 'シニア': 'Sr.',
 'シュトゥルム': 'Sturm',
 'シュミット': 'Schmidt',
 'シューズ': 'Shoes',
 'シルバー': 'Silver',
 'シーザー': 'Caesar',
 'ジェイムス': 'James',
 'ジェット': 'Jet',
 'ジェネラル': 'General',
 'ジミー': 'Jimmy',
 'ジム': 'Jim',
 'ジャイアント': 'Giant',
 'ジャクソン': 'Jackson',
 'ジャッカル': 'Jackal',
 'ジュニア': 'Jr.',
 'ジョニー': 'Johnny',
 'ジョン': 'John',
 'ジョンソン': 'Johnson',
 'ジョー': 'Joe',
 'ジョーカー': 'Joker',
 'ジョージ': 'George',
 'スコッチ': 'Scotch',
 'スコーピオ': 'Scorpio',
 'スタミナ': 'Stamina',
 'スタン': 'Stan',
 'スター': 'Star',
 'スティル': 'Still',
 'スティーブ': 'Steve',
 'スティール': 'Steel',
 'ステイシー': 'Stacy',
 'ストロング': 'Strong',
 'スパイキー': 'Spiky',
 'スペース': 'Space',
 'スミス': 'Smith',
 'スモール': 'Small',
 'スレンダー': 'Slender',
 'スーパー': 'Super',
 'セイバー': 'Saber',
 'セイラ': 'Seira',
 'タイガー': 'Tiger',
 'タムウェル': 'Tamwell',
 'ダイナマイト': 'Dynamite',
 'ダイナミック': 'Dynamic',
 'ダイモス': 'Deimos',
 'ダディ': 'Daddy',
 'チーター': 'Cheetah',
 'テキサン': 'Texan',
 'テディ': 'Teddy',
 'ディック': 'Dick',
 'ディー': 'D',
 'デス': 'Death',
 'デビル': 'Devil',
 'デルタ': 'Delta',
 'デンジャー': 'Danger',
 'トミー': 'Tommy',
 'ド': 'Do',
 'ドゥガン': 'Dugan',
 'ドクター': 'Dr.',
 'ドラグーン': 'Dragoon',
 'ドラゴン': 'Dragon',
 'ドルフィン': 'Dolphin',
 'ナイト': 'Night',
 'ニクソン': 'Nixon',
 'ネイマン': 'Neiman',
 'ノルディック': 'Nordic',
 'ハイチ': 'Haiti',
 'ハリー': 'Harry',
 'ハンク': 'Hank',
 'ハンセン': 'Hansen',
 'ハンター': 'Hunter',
 'ハンマー': 'Hammer',
 'バイソン': 'Bison',
 'バット': 'Bat',
 'バッド': 'Bad',
 'バッファロー': 'Buffalo',
 'バトル': 'Battle',
 'バリー': 'Barry',
 'バートン': 'Barton',
 'バード': 'Bird',
 'バーボン': 'Bourbon',
 'パイソン': 'Python',
 'パワー': 'Power',
 'パンサー': 'Panther',
 'ヒューストン': 'Houston',
 'ビクトリー': 'Victory',
 'ビッグ': 'Big',
 'ピョートル': 'Pyotr',
 'ピース': 'Peace',
 'ファング': 'Fang',
 'ファントム': 'Phantom',
 'フォレスト': 'Forest',
 'フォン': 'Von',
 'フレディ': 'Freddie',
 'フレージア': 'Freesia',
 'ブラウン': 'Brown',
 'ブラスター': 'Blaster',
 'ブラック': 'Black',
 'ブランチ': 'Branch',
 'ブリッツ': 'Blitz',
 'ブル': 'Bull',
 'ブルー': 'Blue',
 'ブレイシー': 'Bracey',
 'ブレンダン': 'Brendan',
 'ブレード': 'Blade',
 'プロフェッサー': 'Professor',
 'プロポリス': 'Propolis',
 'ヘッド': 'Head',
 'ヘラクレス': 'Hercules',
 'ベア': 'Bear',
 'ベアー': 'Bear',
 'ベイダー': 'Vader',
 'ベイビー': 'Baby',
 'ホワイト': 'White',
 'ホーク': 'Hawk',
 'ホーネット': 'Hornet',
 'ボギー': 'Bogey',
 'ボス': 'Boss',
 'ボッチャー': 'Butcher',
 'ボルドー': 'Bordeaux',
 'ボンバー': 'Bomber',
 'ポップ': 'Pop',
 'ポール': 'Paul',
 'マイク': 'Mike',
 'マイティ': 'Mighty',
 'マウナケア': 'Maunakea',
 'マシン': 'Machine',
 'マスカラ': 'Mascara',
 'マスカレード': 'Masquerade',
 'マスク': 'Mask',
 'マスター': 'Master',
 'マッスル': 'Muscle',
 'マッド': 'Mad',
 'マン': 'Man',
 'ミキサー': 'Mixer',
 'ミクロ': 'Micro',
 'ミスタ': 'Mister',
 'ミスター': 'Mister',
 'ミステリアス': 'Mysterious',
 'ミステリー': 'Mystery',
 'ミドル': 'Middle',
 'ミニ': 'Mini',
 'ミラン': 'Milan',
 'メン': 'Men',
 'メンドー': 'Mendo',
 'モスマン': 'Mossman',
 'モンスター': 'Monster',
 'ライアン': 'Ryan',
 'ライオン': 'Lion',
 'ライガー': 'Liger',
 'ライダー': 'Rider',
 'ラガー': 'Rugger',
 'ラジエター': 'Radiator',
 'ラッシャー': 'Rusher',
 'ラッセン': 'Lassen',
 'リック': 'Rick',
 'リトル': 'Little',
 'ルイス': 'Lewis',
 'レッド': 'Red',
 'ロウ': 'Lo',
 'ロシアン': 'Russian',
 'ロナウド': 'Ronaldo',
 'ローガン': 'Logan',
 'ワイリー': 'Wiley',
 'ワイルド': 'Wild',
 'ヴォイス': 'Voice'}

# Explicit overrides for names the rules get wrong. Keys are the Japanese
# name with spaces stripped (full-width spaces are invisible in source).
VPW2_OVERRIDES = {
    "田上明": ("Akira Taue", "override",
               "pykakasi reads Tagami Mei; Taue confirmed by VPW2 roster sources"),
    "大河原忍": ("Shinobu Ogawara", "override",
                 "忍 as a given name is Shinobu, not Nin"),
    "我狼": ("Garou", "override",
             "gimmick name read Garou; pykakasi gives Wareokami"),
    "無乱難波": ("Muran Nanba", "override",
                 "難波 treated as the surname (name_short); split is ambiguous"),
    "マウナケア・モスマン": ("Maunakea Mossman", "override",
                             "confirmed by VPW2 roster sources"),

    "\u3079イダー": ("Vader", "override",
             "ROM name uses hiragana べ; Vader confirmed by VPW2 roster sources"),
    "忍者タスケ": ("Ninja Tasuke", "override",
             "gimmick name: a ninja named Tasuke, not surname-first"),
    "竹中充": ("Mitsuru Takenaka", "override",
             "充 read Mitsuru, the standard given-name reading; pykakasi gives Ju"),
    "エイソン猪下": ("Eison Inoshita", "override",
             "pykakasi reads 猪 as inoshishi (wild boar); the surname reading is Inoshita"),
}

# Notes on machine romanizations whose reading or spelling is uncertain.
# Keyed by the Japanese name with spaces stripped.
MACHINE_NOTES = {
    "ニクソン・ブレイシー": "Bracey spelling uncertain (could be Bracy)",
    "ボウ・ラッセン": "Lassen spelling uncertain",
    "グルジャン・タムウェル": "readings uncertain (gimmick name)",
    "スペース・エルウィン": "Elwin spelling uncertain (could be Erwin)",
    "ラガー綿内": "綿内 reading uncertain (Mennai vs Watanai)",
    "薪谷一世": "薪谷 reading uncertain (Shintani vs Makitani)",
    "下狼": "reading uncertain (Shita + Okami); gimmick name",
    "ゴードン・クライ": "Cry is the loanword-map reading of クライ",
}

# Menu items whose category is unknown (no set move anywhere carries a
# category, and the W2 labeler left them unnamed). They get slot_ref
# vpw2_menu_NN instead of a Bannon slot -- never a guessed slot.
UNMAPPED_MENU_ITEMS = {29, 46, 55, 60, 68, 70, 92, 93, 94, 95, 130}

# VPW2 move category -> (Bannon slot, kind). Slot names reuse the sibling
# moveset_sources.json vocabulary where it fits (stand_light_neutral,
# stand_heavy_neutral, grapple_front_heavy, grapple_back_heavy, run_strike,
# corner_strike, dive_top_grounded) and extend it in the same
# position_strength_type convention elsewhere. kind "special" marks VPW2's
# own Special/Maximum categories -- it is VPW2's term, not a finisher claim.
SLOT_MAP = {
    "Weak Arm Striking": ("stand_light_neutral", None),
    "Weak Leg Striking": ("stand_light_neutral", None),
    "Strong Striking": ("stand_heavy_neutral", None),
    "Combo Strike": ("combo_strike", None),
    "Counter Punch": ("counter_punch", None),
    "Counter Punch Special": ("counter_punch_special", None),
    "Counter Kick": ("counter_kick", None),
    "Counter Kick Special": ("counter_kick_special", None),
    "Cut Strike": ("cut_strike", None),
    "Running Cut Strike": ("run_cut_strike", None),
    "Ducking Strike": ("duck_strike", None),
    "Test of Strength": ("test_of_strength", None),
    "Front Weak Grapple A": ("grapple_front_weak", None),
    "Front Weak Grapple B": ("grapple_front_weak", None),
    "Front Strong Grapple": ("grapple_front_heavy", None),
    "Front Special Grapple": ("grapple_front_special", "special"),
    "Front Maximum Grapple": ("grapple_front_maximum", "special"),
    "Back Weak Grapple": ("grapple_back_weak", None),
    "Back Strong Grapple": ("grapple_back_heavy", None),
    "Back Special Grapple": ("grapple_back_special", "special"),
    "Front Running Grapple": ("run_grapple_front", None),
    "Back Running Grapple": ("run_grapple_back", None),
    "Back Grapple Reversal": ("grapple_back_reversal", None),
    "Irish Whip Grapple": ("whip_grapple", None),
    "Special Irish Whip Grapple": ("whip_grapple_special", "special"),
    "Irish Whip Counter": ("whip_counter", None),
    "Turnbuckle Grab Reversal (Front)": ("corner_grab_reversal_front", None),
    "Turnbuckle Grab Reversal (Back)": ("corner_grab_reversal_back", None),
    "Weak Corner Grapple": ("corner_grapple_weak", None),
    "Strong Corner Grapple": ("corner_grapple_strong", None),
    "Special Corner Grapple": ("corner_grapple_special", "special"),
    "Back Corner Grapple": ("corner_grapple_back", None),
    "Corner Striking": ("corner_strike", None),
    "Corner Splash Attack": ("corner_splash", None),
    "Corner Stop Reversal": ("corner_reversal_stop", None),
    "Tree of Woe Striking": ("tree_of_woe_strike", None),
    "Weak Running Strike": ("run_strike", None),
    "Strong Running Strike": ("run_strike", None),
    "Running Downed Strike": ("run_ground_strike", None),
    "Running Dive": ("run_dive", None),
    "Running Apron Dive": ("apron_run_dive", None),
    "Running Tope Feint": ("run_tope_feint", None),
    "Run Evasion": ("run_evasion", None),
    "Rope Rebound Attack": ("rope_rebound_strike", None),
    "Rope Splash Attack": ("rope_splash", None),
    "Downed Strike": ("ground_strike", None),
    "Sitting Strike": ("ground_sitting_strike", None),
    "Downed Head Submission Face Up": ("ground_sub_head_up", None),
    "Downed Head Submission Face Down": ("ground_sub_head_down", None),
    "Downed Legs Submission Face Up": ("ground_sub_legs_up", None),
    "Downed Legs Submission Face Down": ("ground_sub_legs_down", None),
    "Sitting Head Submission Face Up": ("ground_sitting_sub_head_up", None),
    "Sitting Head Submission Face Down": ("ground_sitting_sub_head_down", None),
    "Diving Attack to Standing": ("dive_top_standing", None),
    "Diving Attack to Ground": ("dive_top_grounded", None),
    "Plancha": ("plancha", None),
    "Springboard Standing": ("springboard_standing", None),
    "Springboard Grounded": ("springboard_grounded", None),
    "Apron Dive": ("apron_dive", None),
    "Apron Grapple Reversal": ("apron_reversal", None),
    "Apron Strike to Outside": ("apron_strike_out", None),
    "Apron Strike to Ring": ("apron_strike_in", None),
    "Apron Taunt": ("apron_taunt", None),
    "Grapple from Apron": ("apron_grapple_from", None),
    "Grapple to Apron": ("apron_grapple_to", None),
    "Special Grapple from Apron": ("apron_grapple_special", "special"),
    "Double Team Front Grapple": ("tag_grapple_front", None),
    "Double Team Back Grapple": ("tag_grapple_back", None),
    "Double Team Post Attack": ("tag_post_attack", None),
    "Double Team Reversal": ("tag_reversal", None),
    "Double Team Sandwich Grapple": ("tag_sandwich", None),
    "Double Team Springboard Attack": ("tag_springboard", None),
    "Standing Taunt": ("taunt_standing", None),
    "In Corner Taunt": ("taunt_corner", None),
    "Ducking Taunt": ("taunt_ducking", None),
    "Introduction Taunt": ("taunt_intro", None),
    "On Post Taunt": ("taunt_post", None),
    "Waiting Stance": ("stance_waiting", None),
    "Combo Stance": ("stance_combo", None),
}

DAMAGE_FIELDS = ["damage_index", "damage", "spirit_gain", "spirit_drain",
                 "attack_param", "defense_param", "head_damage",
                 "body_damage", "arm_damage", "leg_damage", "speed_damage"]


def strip_spaces(s):
    return s.replace("\u3000", "").replace(" ", "")


def slugify(name):
    s = unicodedata.normalize("NFKD", name)
    s = "".join(c for c in s if not unicodedata.combining(c))
    s = s.lower()
    s = re.sub(r"[^a-z0-9]+", "_", s)
    return s.strip("_")


def clip_id(file_id):
    return f"VPW2_ANIM_{file_id}"


def clip_file(file_id):
    return f"{WH_CLIP_DIR}/anim_{file_id}.npy"


# ---------------------------------------------------------------------------
# Romanization (method adapted from W2 romanize_koc2.py: pykakasi Hepburn +
# loanword map + overrides; long vowels collapsed, no macrons).
# ---------------------------------------------------------------------------

def make_romanizer():
    from pykakasi import kakasi
    kks = kakasi()

    def roma_raw(text):
        text = unicodedata.normalize("NFKC", text)
        text = re.sub(r"([ァ-ヴー])([一-鿿ぁ-ん])", r"\1 \2", text)
        text = re.sub(r"([一-鿿ぁ-ん])([ァ-ヴー])", r"\1 \2", text)
        text = re.sub(r"([A-Za-z0-9.])([一-鿿ぁ-んァ-ヴー])", r"\1 \2", text)
        text = re.sub(r"([一-鿿ぁ-んァ-ヴー])([A-Za-z])", r"\1 \2", text)
        for kata in sorted(LOANWORDS, key=len, reverse=True):
            if len(kata) < 2:
                continue
            text = text.replace(kata, " " + LOANWORDS[kata] + " ")
        toks = re.split(r"([ 　・])", text)
        toks = [(" " + LOANWORDS[t] + " ") if t in ("ザ", "ド") else t
                for t in toks]
        text = "".join(toks)
        parts = []
        for r in kks.convert(text):
            o, h = r["orig"], r["hepburn"]
            if o in ("・", "　", " ", "･"):
                parts.append(" ")
            else:
                parts.append(h)
        s = "".join(parts)
        s = s.replace("・", " ").replace("　", " ")
        s = unicodedata.normalize("NFKC", s)
        return re.sub(r"\s+", " ", s).strip()

    def roma_title(text):
        s = roma_raw(text)
        words = []
        for w in s.split(" "):
            if re.fullmatch(r"[a-z']+", w):
                w = w.replace("'", "")
                w = re.sub(r"ou", "o", w)
                w = re.sub(r"oo", "o", w)
                w = re.sub(r"uu", "u", w)
                w = re.sub(r"aa", "a", w)
                w = re.sub(r"ee", "e", w)
            words.append(w)
        s = " ".join(words)
        out = []
        for w in s.split(" "):
            w = w.rstrip("．")
            if w.isupper() and len(w) > 1:
                out.append(w)
            elif re.fullmatch(r"[ivxIVX]+", w):
                out.append(w.upper())
            else:
                out.append(w[:1].upper() + w[1:] if w else w)
        return " ".join(out)

    return roma_title


def romanize_wrestler(name_ja, name_short, koc2_map, roma_title):
    """Return (romanized, source, note)."""
    key = strip_spaces(name_ja)
    if key in VPW2_OVERRIDES:
        name, source, note = VPW2_OVERRIDES[key]
        return name, source, note
    if key in koc2_map:
        name, source = koc2_map[key]
        return name, "koc2-" + source, "spelling from the KoC2 FAQ/override set"
    short = strip_spaces(name_short)
    stripped = key
    is_kanji_start = bool(re.match(r"[一-鿿]", stripped))
    surname_ja = given_ja = None
    # Single-token names (name_short == the whole name) are not split.
    if is_kanji_start and short != stripped:
        if short and stripped.startswith(short):
            surname_ja, given_ja = short, stripped[len(short):]
        else:
            m = re.match(r"([一-鿿]+)(.+)", stripped)
            if m and m.group(2):
                surname_ja, given_ja = m.group(1), m.group(2)
    if surname_ja and given_ja:
        name = f"{roma_title(given_ja)} {roma_title(surname_ja)}"
    else:
        name = roma_title(name_ja)
    return name, "machine-pykakasi", MACHINE_NOTES.get(key, "")


# ---------------------------------------------------------------------------
# Build
# ---------------------------------------------------------------------------

def load_json(path):
    with open(path, encoding="utf-8") as f:
        return json.load(f)


def main():
    out_dir = Path(sys.argv[1]) if len(sys.argv) > 1 else HERE / "build"
    vpw2 = out_dir / "assets" / "moves" / "vpw2"
    vpw2.mkdir(parents=True, exist_ok=True)

    dec = load_json(VPW2_DIR / "decoded_movesets_remote.json")
    labels = load_json(VPW2_DIR / "move_anim_labels_remote.json")
    mam = load_json(VPW2_DIR / "move_anim_map.json")
    manifest = load_json(VPW2_DIR / "anim_manifest.json")
    roster = load_json(VPW2_DIR / "roster.json")
    koc2 = load_json(KOC2_ROMANIZED)

    by_anim = {a["anim_id"]: a for a in mam["animations"]
               if a.get("anim_id") is not None}
    by_label = {l["anim_id"]: l for l in labels["labels"]}
    by_fileid = {}
    for c in manifest["clips"]:
        by_fileid[c["file_id"][2:].upper()] = c
    by_id4 = {w["id4"]: w for w in roster["wrestlers"]}
    koc2_map = {}
    for x in koc2["wrestlers"]:
        if x["name_ja"].replace("\u3000", "") == "田上明":
            continue  # KoC2 machine misread it (Tagami Mei); override wins
        koc2_map[strip_spaces(x["name_ja"])] = (x["name_romaji"], x["source"])

    # Menu item -> category is 1:1 (W2); derive it from the set moves.
    menu_cat = {}
    for w in dec["wrestlers"]:
        for m in w["moves"]:
            if m.get("category"):
                prev = menu_cat.setdefault(m["menu_item"], m["category"])
                assert prev == m["category"], (
                    f"menu {m['menu_item']} maps to two categories")
    missing_cats = set(menu_cat.values()) - set(SLOT_MAP)
    assert not missing_cats, f"categories with no slot mapping: {missing_cats}"
    menu_slot = {}
    for mi, cat in menu_cat.items():
        menu_slot[mi] = SLOT_MAP[cat]
    for mi in UNMAPPED_MENU_ITEMS:
        assert mi not in menu_cat, f"menu {mi} unexpectedly categorized"

    # Verified P1 -> P2 recv pairing: P1 at N, P2 at N+1, same move name.
    recv_of = {}
    for aid, a in by_anim.items():
        if a.get("note") == "P1" and a.get("move_name"):
            nxt = by_anim.get(aid + 1)
            if (nxt and nxt.get("note") == "P2"
                    and nxt.get("move_name") == a["move_name"]):
                recv_of[aid] = aid + 1

    roma_title = make_romanizer()

    counts = Counter()
    clips_used = set()
    registry_wrestlers = {}
    roster_out = []
    slot_map_out = {"source": SOURCE_REF,
                    "note": ("menu_item -> category is 1:1 in the decoded "
                             "movesets (W2). Bannon slots reuse the sibling "
                             "moveset_sources.json vocabulary where it fits "
                             "and extend it in the same convention. "
                             "Unmapped menu items have no Bannon slot and "
                             "use slot_ref vpw2_menu_NN."),
                    "menus": {}}
    for mi in sorted(set(menu_cat) | UNMAPPED_MENU_ITEMS):
        if mi in menu_cat:
            slot, kind = SLOT_MAP[menu_cat[mi]]
            slot_map_out["menus"][str(mi)] = {
                "category": menu_cat[mi], "bannon_slot": slot,
                "kind": kind, "mapped": True}
        else:
            slot_map_out["menus"][str(mi)] = {
                "category": None, "bannon_slot": None, "kind": None,
                "mapped": False,
                "slot_ref": f"vpw2_menu_{mi}",
                "note": "no identified category or Bannon slot"}

    slugs_seen = set()
    for w in dec["wrestlers"]:
        name_ja = w["name"]
        name, name_source, name_note = romanize_wrestler(
            name_ja, w["name_short"], koc2_map, roma_title)
        slug = slugify(name)
        assert slug and slug not in slugs_seen, f"slug collision: {slug}"
        slugs_seen.add(slug)
        prof = by_id4.get(w["wrestler_id4"], {})

        w_moves_full = []
        w_moves_reg = []
        w_counts = Counter()
        for m in w["moves"]:
            counts["moves_total"] += 1
            w_counts["moves_total"] += 1
            mi = m["menu_item"]
            cat = menu_cat.get(mi)
            linked = bool(m.get("mod_value")) and m.get("anim_id") is not None
            if linked:
                counts["moves_linked"] += 1
                w_counts["moves_linked"] += 1
                clips_used.add(m["npy"])
            else:
                counts["moves_unlinked"] += 1
                w_counts["moves_unlinked"] += 1
            if cat:
                bslot, kind = SLOT_MAP[cat]
                slot_ref = None
            else:
                bslot, kind, slot_ref = None, None, f"vpw2_menu_{mi}"

            full = {
                "move_id": m["move_id"],
                "menu_item": mi,
                "slot": m["slot"],
                "bannon_slot": bslot,
                "slot_ref": slot_ref,
                "category": cat,
                "mod_value": m["mod_value"],
                "flags": m["flags"],
                "linked": linked,
            }
            reg = {"vpw2_move_id": m["move_id"],
                   "vpw2_menu_item": mi,
                   "vpw2_slot": m["slot"],
                   "vpw2_category": cat,
                   "vpw2_mod_value": m["mod_value"],
                   "vpw2_flags": m["flags"]}
            if bslot:
                reg["slot"] = bslot
            else:
                reg["slot_ref"] = slot_ref
                reg["slot_status"] = (
                    f"VPW2 menu item {mi} has no identified Bannon slot "
                    f"(unnamed move family); original menu item preserved "
                    f"in vpw2_menu_item")
            if kind:
                reg["kind"] = kind

            if linked:
                aid = m["anim_id"]
                fid = m["file_id"]
                nframes = by_fileid.get(fid, {}).get("nframes")
                lab = by_label.get(aid)
                full.update({
                    "anim_id": aid,
                    "file_id": fid,
                    "npy": m["npy"],
                    "clip": clip_id(fid),
                    "clip_file": clip_file(fid),
                    "clip_frames": nframes,
                    "move_name": m.get("move_name") or None,
                    "clip_label": lab,
                    "toki1": m.get("toki1"),
                })
                for f in DAMAGE_FIELDS:
                    full[f] = m.get(f)
                reg.update({
                    "move": m.get("move_name") or None,
                    "clip": clip_id(fid),
                    "vpw2_anim_id": aid,
                    "vpw2_file_id": fid,
                    "vpw2_clip_file": clip_file(fid),
                    "damage": m.get("damage"),
                    "frames": nframes,
                })
                t1 = m.get("toki1") or {}
                reg["active_frames"] = [t1.get("damage_frame_start"),
                                        t1.get("damage_frame_end")]
                if not m.get("move_name"):
                    counts["moves_unnamed_linked"] += 1
                    w_counts["moves_unnamed_linked"] += 1
                    note_txt = (lab or {}).get("note_text") or (
                        "P1 of an unnamed move "
                        f"(menu item {mi})")
                    full["name_status"] = (
                        "unnamed in the VPW2 anim map and W2 labels -- "
                        "clip linked, name unknown")
                    reg["note"] = (
                        f"clip linked (anim {aid}, file {fid}.npy) but "
                        f"unnamed in the VPW2 anim map and W2 labels: "
                        f"{note_txt}")
                else:
                    full["name_status"] = "named"
                if aid in recv_of:
                    ra = recv_of[aid]
                    rfid = by_anim[ra]["file_id"]
                    full["recv"] = clip_id(rfid)
                    full["recv_anim_id"] = ra
                    full["recv_file_id"] = rfid
                    reg["recv"] = clip_id(rfid)
                    counts["moves_with_recv"] += 1
                    w_counts["moves_with_recv"] += 1
            else:
                full.update({
                    "anim_id": None, "file_id": None, "npy": None,
                    "clip": None, "clip_file": None, "clip_frames": None,
                    "move_name": None, "clip_label": None, "toki1": None,
                    "name_status": "unset",
                    "clip_status": ("unset in VPW2 moveset (mod_value 0) "
                                    "-- no move assigned to this slot"),
                })
                for f in DAMAGE_FIELDS:
                    full[f] = None
                reg.update({
                    "move": None, "clip": None,
                    "clip_status": ("unset in VPW2 moveset (mod_value 0) "
                                    "-- empty moveset slot"),
                    "damage": None, "frames": None, "active_frames": None,
                })
            w_moves_full.append(full)
            w_moves_reg.append(reg)

        w_counts["clips_used"] = len({m["npy"] for m in w["moves"]
                                      if m.get("npy")})
        full_doc = {
            "wrestler_id4": w["wrestler_id4"],
            "name_ja": name_ja,
            "name_short_ja": w["name_short"],
            "name": name,
            "name_source": name_source,
            "name_note": name_note or None,
            "slug": slug,
            "slot": w["slot"],
            "style": w["style"],
            "height_cm": prof.get("height_cm"),
            "weight_kg": prof.get("weight_kg"),
            "moveset_file_id": w["moveset_file_id"],
            "source": SOURCE_REF,
            "counts": dict(sorted(w_counts.items())),
            "moves": w_moves_full,
        }
        (vpw2 / f"{slug}.json").write_text(
            json.dumps(full_doc, ensure_ascii=False, indent=1) + "\n",
            encoding="utf-8")
        registry_wrestlers[slug] = {
            "name": name,
            "name_ja": name_ja,
            "wrestler_id4": w["wrestler_id4"],
            "style": w["style"],
            "movesets": {
                "vpw2": {
                    "source_game": SOURCE_GAME,
                    "source_ref": SOURCE_REF,
                    "coverage": {
                        "moves_total": w_counts["moves_total"],
                        "moves_linked": w_counts["moves_linked"],
                        "moves_unlinked": w_counts["moves_unlinked"],
                        "moves_unnamed_linked":
                            w_counts["moves_unnamed_linked"],
                        "clips_used": w_counts["clips_used"],
                        "file": f"assets/moves/vpw2/{slug}.json",
                        "note": ("Full-fidelity moveset (toki1 windows, "
                                 "damage records, flags, mod values) lives "
                                 "in the per-wrestler file; this registry "
                                 "is the engine-facing projection."),
                    },
                    "moves": w_moves_reg,
                }
            },
        }
        roster_out.append({
            "wrestler_id4": w["wrestler_id4"],
            "name_ja": name_ja,
            "name_short_ja": w["name_short"],
            "name": name,
            "name_source": name_source,
            "name_note": name_note or None,
            "slug": slug,
            "slot": w["slot"],
            "style": w["style"],
            "height_cm": prof.get("height_cm"),
            "weight_kg": prof.get("weight_kg"),
            "moveset_file_id": w["moveset_file_id"],
            "file": f"assets/moves/vpw2/{slug}.json",
            "counts": dict(sorted(w_counts.items())),
        })

    total_clips = len(manifest["clips"])
    counts["clips_total"] = total_clips
    counts["clips_used"] = len(clips_used)
    counts["clips_unused"] = total_clips - len(clips_used)
    move_clips = sum(1 for c in manifest["clips"] if c["kind"] == "move")
    counts["clips_move_total"] = move_clips
    counts["clips_system_total"] = total_clips - move_clips
    counts["clips_move_unused"] = move_clips - len(clips_used)
    # Named W2 labels actually used by the 98 movesets (expect 0: the 208
    # named labels cover edit-mode/unused anims; the 14 labeled anims the
    # movesets do use are all unnamed).
    used_aids = {m["anim_id"] for w in dec["wrestlers"] for m in w["moves"]
                 if m.get("anim_id") is not None}
    labeled_used = used_aids & set(by_label)
    counts["labeled_anims_used"] = len(labeled_used)
    counts["named_labels_used"] = sum(
        1 for a in labeled_used if by_label[a].get("move_name"))
    counts["wrestlers"] = len(dec["wrestlers"])

    registry = {
        "_note": (
            "Per-wrestler VPW2 movesets (Mars's rule: multiple movesets per "
            "wrestler, one per source game; mix-and-match with any model). "
            "Same schema as assets/moves/moveset_sources.json (sibling "
            "web-game lane): wrestlers -> movesets -> vpw2 -> moves with "
            "slot/move/clip/clip_status. Moves with clip: null are recorded "
            "with the reason in clip_status -- never silently dropped. "
            "Clips are NPY files in western-heart "
            "teardown/virtual-pro-wrestling-2/animations/clips/ "
            "(referenced by path, not copied); clip ids are "
            "VPW2_ANIM_<file_id>. Recv (P2) clips only where "
            "move_anim_map.json verifies the P1/P2 pairing. Generated by "
            "tools/moves/build_vpw2_movesets.py -- re-run to regenerate."),
        "version": 1,
        "generated": "2026-11-19",
        "generator": "tools/moves/build_vpw2_movesets.py",
        "source_game": SOURCE_GAME,
        "source_ref": SOURCE_REF,
        "counts": dict(sorted(counts.items())),
        "wrestlers": registry_wrestlers,
    }
    (vpw2 / "moveset_sources_vpw2.json").write_text(
        json.dumps(registry, ensure_ascii=False, indent=1) + "\n",
        encoding="utf-8")
    (vpw2 / "vpw2_slot_map.json").write_text(
        json.dumps(slot_map_out, ensure_ascii=False, indent=1) + "\n",
        encoding="utf-8")
    (vpw2 / "vpw2_roster.json").write_text(
        json.dumps({"source": SOURCE_REF,
                    "source_game": SOURCE_GAME,
                    "counts": dict(sorted(counts.items())),
                    "wrestlers": roster_out},
                   ensure_ascii=False, indent=1) + "\n",
        encoding="utf-8")

    print(json.dumps(dict(sorted(counts.items())), indent=1))
    print(f"wrote {len(dec['wrestlers'])} wrestler files + registry to {vpw2}")
    # Name-source breakdown for the report.
    print("name sources:",
          dict(Counter(r["name_source"] for r in roster_out)))
    print("romanization review (id4 | ja | romanized | source):")
    for r in roster_out:
        flag = " <== CHECK" if r["name_note"] else ""
        print(f"  {r['wrestler_id4']} | {r['name_ja']} | {r['name']} | "
              f"{r['name_source']}{flag}")


if __name__ == "__main__":
    main()
