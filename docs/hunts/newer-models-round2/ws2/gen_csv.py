#!/usr/bin/env python3
"""Generate deeper-search.csv for WS2 (round-2 deeper free search).
Reads the round-1 209-row CSV, filters the 112 'nothing newer' rows,
attaches WS2 per-name notes, and prepends the 3 priority targets
(Misawa, Saturn, Black Tiger). Run: python3 gen_csv.py
"""
import csv

SRC = '/home/hatch/workspace/koc2-newer-models/newer_models.csv'
OUT = '/home/hatch/workspace/newer-models-round2/ws2/deeper-search.csv'

GENERIC = ("PWM API re-checked 2026-11-22 (0 items); grouped web search "
           "(GameBanana, Nexus Mods, SmackTalks, Reddit r/WWEGames, YouTube, "
           "ModDB) — no 2K mod found; only Fire Pro (2D, excluded), TEW data, "
           "or KoC-era sources.")

NOTES = {
    'Akira Taue': ("PWM 0. Mr.AG 2K19 CAW thread (SmackTalks, 2018) — CAW only, "
                   "not a mod file. Wrestle Kingdom 1 game files (PS2/X360, Yuke's) "
                   "— extraction lead. N64 REVENJI hack + WWF vs. the World v2.5 "
                   "No Mercy mod (N64 quality, not newer)."),
    'Akitoshi Saito': GENERIC,
    'Arashi': "PWM 0. Wrestle Kingdom 1 game files (extraction lead).",
    'Black Cat': ("PWM 0. Fire Pro / TEW / KoC Red only (grouped search 2026-11-22)."),
    'Blue Wolf': ("PWM 0. Fire Pro / TEW / KoC Red only (grouped search 2026-11-22)."),
    'Daisuke Ikeda': ("PWM 0. Fire Pro / TEW only; also in King of Colosseum Green "
                      "(2003, same Yuke's PS2 generation as KoC2 — not newer)."),
    'El Samurai': ("PWM 0. Toukon Retsuden 4 (Dreamcast/arcade, Yuke's, 1999) — "
                   "1999 quality, below KoC2. Fire Pro otherwise."),
    'Fugo 2 Yumeji': GENERIC,
    'Fuyuki Takahashi': GENERIC,
    'Gary Albright': ("PWM 0. TEW data / Fire Pro (2D) / wiki bios only "
                      "(grouped search 2026-11-22). In Fire Pro Returns renamed "
                      "roster (2D). Legends of Wrestling II: Wikipedia carries no "
                      "roster table; roster is US WWF/WCW legends — no evidence "
                      "of inclusion."),
    'Genichiro Tenryu': ("PWM 0. SmackTalks CAW thread; HWA Facebook 2K entrance "
                         "video 2026-06-29 (CAW). Wrestle Kingdom 1 + 2 game files "
                         "(extraction lead)."),
    'George Hines': GENERIC,
    'Giant Kimala': ("PWM 0. Fire Pro / TEW / KoC Red only (grouped search 2026-11-22)."),
    'Gigantes': ("PWM 0. Fire Pro / TEW only (grouped search 2026-11-22); "
                 "El Gigante WCW run produced no 2K mod."),
    'Haruka Eigen': GENERIC,
    'Harumichi Fubuki': GENERIC,
    'Hashif Khan': GENERIC,
    'Hideki Hosaka': ("PWM 0. In King of Colosseum Green (2003, same generation "
                      "as KoC2 — not newer). Fire Pro otherwise."),
    'Hiro Saito': GENERIC,
    'Hiroshi Hase': ("PWM 0. Wrestle Kingdom 2 hidden/unlockable (extraction lead); "
                     "SUMMIT hack; WWF vs. the World v2.5 N64 mod (N64 quality)."),
    'Hiroshi Nagao': GENERIC,
    'Hirotaka Yokoi': GENERIC,
    'Johnny Ace': ("PWM 0. TEW data / Fire Pro / wiki bios only (grouped search "
                   "2026-11-22). Note: his brother John Laurinaitis also has only "
                   "1 non-character PWM item (round 1)."),
    'Johnny Smith': "PWM 0. Fire Pro / KoC Red / TEW only.",
    'Joko Wada': GENERIC,
    'Josh Barnett': ("PWM 1 non-character item. 3D model exists in EA Sports MMA "
                     "(PS3/X360, 2010), EA Sports UFC 2 (2016), and EA UFC 6 PRIDE "
                     "expansion (per Sherdog forum 2026-11-15) — console-game "
                     "extraction needed; no downloadable file."),
    'Jun Akiyama': ("PWM 0. Ryukuuma Patreon 'Jun Akiyama (HCTP)' — gated. CAWs "
                    "only (ThaCleana / HHC). Wrestle Kingdom 1 game files "
                    "(extraction lead)."),
    'Jun Izumida': GENERIC,
    'Jun Kasai': "PWM 0. Fire Pro / KoC2 / TEW / TNM only.",
    'Kaiser': ("PWM hits are all WWE Ludwig Kaiser / Marcel Barthel false "
               "positives (ids 13429, 12548, 9595) + a Rey Mysterio pack "
               "(8026) — not this wrestler."),
    'Kantaro Hoshino': GENERIC,
    'Katsushi Takemura': GENERIC,
    'Kazuhiko Ogasa': GENERIC,
    'Kazunari Murakami': "PWM 0. Wrestle Kingdom 1 game files (extraction lead).",
    'Kazunari Sasakiba': GENERIC,
    'Kazuo Yamazaki': GENERIC,
    'Kazushi Miyamoto': ("PWM 0. Fire Pro / TEW only; also in King of Colosseum "
                         "Green (2003, same generation — not newer)."),
    'Kendo Kashin': ("PWM 0. TEW data / Fire Pro / wiki bios only (grouped search "
                     "2026-11-22)."),
    'Kengo Kimura': ("PWM 0. Toukon Retsuden 4 (1999) — below KoC2 quality. "
                     "Fire Pro otherwise."),
    'Kentaro Shiga': GENERIC,
    'Kiyoshi Tamura': "PWM 0. Fire Pro / KoC2 / TEW / TNM only.",
    'Kohei Sato': "PWM 0. Fire Pro / KoC2 / TEW / TNM only.",
    'Kokushi Muso': GENERIC,
    'Kotaro Suzuki': GENERIC,
    'Kotetsu Yamamoto': GENERIC,
    'Kuniaki Kobayashi': GENERIC,
    'Kuroge Wagyuta': GENERIC,
    'Makai #1': GENERIC,
    'Makai #2': GENERIC,
    'Makoto Hashi': GENERIC,
    'Manabu Nakanishi': "PWM 0. Wrestle Kingdom 1 game files (extraction lead).",
    'Masa Saito': ("PWM 0. Toukon Retsuden 4 hidden (1999) — below KoC2 quality. "
                   "Fire Pro otherwise."),
    'Masahito Kakihara': "PWM 0. Fire Pro / TEW only.",
    'Masanobu Fuchi': "PWM 0. Wrestle Kingdom 2 game files (extraction lead).",
    'Masao Inoue': GENERIC,
    'Masashi Aoyagi': GENERIC,
    'Masayuki Kono': GENERIC,
    'Masayuki Naruse': ("PWM 0. Fire Pro / TEW only; also in King of Colosseum "
                        "Green (2003, same generation — not newer)."),
    'Michiyoshi Ohara': GENERIC,
    'Mighty Inoue': GENERIC,
    'Mike Barton': ("PWM 0. TEW data / Fire Pro / wiki bios only (grouped search "
                    "2026-11-22)."),
    'Mike Cairns': GENERIC,
    'Minoru Tanaka': "PWM 0. Wrestle Kingdom 1 game files (extraction lead).",
    'Mitsu Hirai Jr.': GENERIC,
    'Mitsuo Momota': GENERIC,
    'Mitsuya Nagai': ("PWM 0. Fire Pro / TEW only; also in King of Colosseum "
                      "Green (2003, same generation — not newer)."),
    'Naofumi Yamamoto': "PWM 0. Wrestle Kingdom 2 game files (extraction lead).",
    'Naohiro Hoshikawa': GENERIC,
    'Nobuhiro Takama': GENERIC,
    'Nobutaka Araya': GENERIC,
    'Norio Honaga': GENERIC,
    'Osamu Kido': GENERIC,
    'Osamu Nishimura': "PWM 0. Wrestle Kingdom 1 game files (extraction lead).",
    'Richard Slinger': GENERIC,
    'Rusher Kimura': GENERIC,
    'Ryoji Sai': ("PWM 0. TEW data / Fire Pro / wiki bios only (grouped search "
                  "2026-11-22)."),
    'Ryuji Hijikata': GENERIC,
    'Ryushi Yanagi': GENERIC,
    'SHOGUN': GENERIC,
    'Satoru Asako': GENERIC,
    'Scorpio': ("PWM hits are author-name false positives (ScorPioNIXX's Gargano / "
                "Dragunov / Nakamura / Ricochet 2K23 ports, ids 10585/10584/10582/"
                "10292). Round 1 checked '2 Cold Scorpio': 0 items."),
    'Seiji Sakaguchi': GENERIC,
    'Shigeo Okumura': ("PWM 0. In King of Colosseum Green (2003, same generation "
                       "as KoC2 — not newer). Fire Pro otherwise."),
    'Shinjiro Otani': "PWM 0. Fire Pro / KoC2 / TEW only.",
    'Shinya Makabe': GENERIC,
    'Shiro Koshinaka': ("PWM 0. Toukon Retsuden 4 (1999) — below KoC2 quality. "
                        "Fire Pro otherwise."),
    'Stan Hansen': ("PWM 2 info-list items only. Wearmob Games 2K26 gameplay "
                    "(Instagram reel 2026-08-05) shows a Hansen CAW (Community "
                    "Creation, streamer console-based). BamBam's Universe 2K19 "
                    "video 2021-08-26 — no 'MOD PREMIERE' tag, likely CAW, no "
                    "download link found. Cut from 2K17. Wrestle Kingdom 2 game "
                    "files (extraction lead). Cults3D LJN-style STL is a toy "
                    "print, not a game model."),
    'Steve Corino': ("PWM 1 non-character item. MrHumphrey 2K26 Corino mod is "
                     "Patreon (Instagram 2026-09-11). No free version."),
    'Super Strong Machine': "PWM 0. Wrestle Kingdom 2 hidden/unlockable (extraction lead).",
    'Tadao Yasuda': "PWM 0. Fire Pro / KoC2 / TEW only.",
    'Taichi Ishikari': "PWM 0 for 'Taichi' alias too (alias re-check 2026-11-22).",
    'Taiyo Kea': "PWM 0. Wrestle Kingdom 1 game files (extraction lead).",
    'Takashi Iizuka': "PWM 0. Fire Pro / KoC2 / TEW only.",
    'Takashi Uwano': GENERIC,
    'Takuma Sano': ("PWM 0. In King of Colosseum Green (2003, same generation "
                    "as KoC2 — not newer). Fire Pro otherwise."),
    'Tamon Honda': GENERIC,
    'Tatsuhito Takaiwa': "PWM 0. Fire Pro / KoC2 / TEW only.",
    'Tatsutoshi Goto': GENERIC,
    'Terushige Kawabata': GENERIC,
    'Tom Howard': "PWM 0. Fire Pro / KoC Red / TEW only.",
    'Tomoaki Honma': ("PWM 0. Fire Pro / KoC2 / TEW only; also in King of "
                      "Colosseum Green (2003, same generation)."),
    'Tomohiro Ishii': ("PWM 4 non-character items. 2K19 CAW slot 01 in Scribd "
                       "'WWE 2K19 CAW Slot Roster List' (one user's personal "
                       "install — CAW, not a mod file). N64 No Mercy NJPW mod; "
                       "ThaCleana CAW."),
    'Tomoki Spike': GENERIC,
    'Tsuyoshi Kikuchi': GENERIC,
    'Wataru Inoue': "PWM 0. Wrestle Kingdom 1 game files (extraction lead).",
    'Wataru Sakata': "PWM 0. Fire Pro / KoC2 / TEW / TNM only.",
    'Yamakasa Z Shinsuke': GENERIC,
    'Yoshihito Sasaki': GENERIC,
    'Yoshiki Takahashi': GENERIC,
    'Yoshiyuki Tsujihara': GENERIC,
    'Yushi Ishizuka': GENERIC,
    'Yutaka Yoshie': "PWM 0. Fire Pro / KoC2 / TEW only.",
}

TARGETS = [
    {
        'name': 'Mitsuharu Misawa',
        'target': 'patreon-gated-misawa',
        'found-free': 'N',
        'source': ('Patreon: Discovery 2K25 (patreon.com/dotdiscovery, Discord '
                   'download), BANTAM 2K23 (patreon.com/banbantam2k), Ryukuuma '
                   '(old WWE games). CAWs: MassiveFiendUlt/Yuichiro 2K26 '
                   'Community Creation (Facebook 2026-06-13), HHC Xbox CAWs '
                   '(SmackTalks), ThaCleana PS4 CAWs (2017). PWM: 2 GFX items '
                   'only (ids 12476, 10189).'),
        'file downloaded': '',
        'notes': ("No free 2K model found anywhere. Steam Workshop hits are Fire "
                  "Pro 2D (excluded). Cults3D 'Mitsuhara Misawa (without "
                  "Facedetails)' is a 3D-print template, not a game model. "
                  "Non-2K lead: Wrestle Kingdom 1 (PS2/X360, Yuke's, 2005-06) "
                  "has a 3D Misawa in its game files — extraction needed, no "
                  "downloadable file. Also in Scribd 2K19 CAW slot list "
                  "(slot 477, personal CAW)."),
    },
    {
        'name': 'Perry Saturn',
        'target': 'patreon-gated-saturn-2k26',
        'found-free': 'Y',
        'source': ('PWM: tkn57 2K23 id 9709 (FREE, already in hand from round 1); '
                   'tkn57 2K22 id 7710 (free); High-A-Licious 2K19 id 5034 '
                   '(free). 2K26: MrHumphrey Patreon only (Instagram 2026-10-07); '
                   'Sehara Gaming showcased a 2K26 Saturn 2026-11-19 (likely '
                   "MrHumphrey's mod or a CAW)."),
        'file downloaded': '',
        'notes': ("Free Saturn EXISTS (2K23, already in hand from round 1) — no "
                  "new download by WS2. Free 2K22 + 2K19 versions exist on PWM "
                  "but are OLDER than the 2K23 in hand; deliberately not "
                  "downloaded (workspace at disk quota). Free 2K26 Saturn does "
                  "NOT exist — MrHumphrey's is Patreon-gated."),
    },
    {
        'name': 'Black Tiger',
        'target': 'black-tiger-full-model',
        'found-free': 'N',
        'source': ('PWM: Dimma mask-only 2K19 id 8965 (already in hand). '
                   "GameVolt Patreon 'Black Tiger II' (~2020, masks + tights + "
                   "jacket + cape, gated). PWM search also returns a Pokemon "
                   "false positive (id 13664)."),
        'file downloaded': '',
        'notes': ("No free full character model found anywhere (any version, any "
                  "2K title). Eddie Guerrero played Black Tiger II in 1993-94 "
                  "— relevant to the build route (red-scorpion build on the "
                  "2K26 stock model stands)."),
    },
]

def main():
    rows = list(csv.DictReader(open(SRC)))
    names112 = [r['name'] for r in rows
                if r['status'] == "doesn't exist anywhere (PWM + web spot-check)"]
    assert len(names112) == 112, f'expected 112, got {len(names112)}'
    missing = [n for n in names112 if n not in NOTES]
    assert not missing, f'no notes for: {missing}'

    out = list(TARGETS)
    for n in names112:
        out.append({
            'name': n,
            'target': '112-nothing-newer',
            'found-free': 'N',
            'source': ('PWM API re-check 2026-11-22 + grouped web search '
                       '(GameBanana, Nexus Mods, SmackTalks, Reddit r/WWEGames, '
                       'YouTube, ModDB, Sketchfab/CGTrader/Cults3D)'),
            'file downloaded': '',
            'notes': NOTES[n],
        })

    with open(OUT, 'w', newline='') as f:
        w = csv.DictWriter(f, fieldnames=['name', 'target', 'found-free',
                                          'source', 'file downloaded', 'notes'])
        w.writeheader()
        w.writerows(out)
    print(f'wrote {OUT}: {len(out)} rows '
          f'({len(TARGETS)} targets + {len(names112)} from the 112)')

if __name__ == '__main__':
    main()
