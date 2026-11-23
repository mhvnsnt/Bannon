#!/usr/bin/env python3
"""Generate the nine wave 3b character files (docs/characters/wave3b/*.md).

Numbers come from computed_numbers_wave3b.json (validated D3 method, 100/100
against the bios-numbers triples). Moves come from key_moves.json (real
moveset data only). Canon evidence, bios, caveats are the verified record
from this lane. Run: python3 write_characters.py
"""
import json, os

W = "/home/hatch/workspace/bannon-wave3b-characters"
nums = json.load(open(f"{W}/computed_numbers_wave3b.json"))
km = json.load(open(f"{W}/key_moves.json"))
OUT = f"{W}/characters"
os.makedirs(OUT, exist_ok=True)

ASTRO = {
    "chyna":    ("Capricorn", "Earth Rooster", "Born December 27, 1969 — Capricorn; 1969 is the Year of the Earth Rooster."),
    "penta":    ("Aquarius", "Wood Rat", "Born February 5, 1985 — Aquarius. Chinese New Year 1985 fell on February 20, so he was born in the previous lunar year: the Year of the Wood Rat (1984), not the Ox."),
    "muta":     ("Capricorn", "Water Tiger", "Born December 23, 1962 — Capricorn; 1962 is the Year of the Water Tiger."),
    "abyss":    ("Libra", "Water Ox", "Born October 4, 1973 — Libra; 1973 is the Year of the Water Ox."),
    "khali":    ("Virgo", "Water Rat", "Born August 27, 1972 — Virgo; 1972 is the Year of the Water Rat."),
    "animal":   ("Virgo", "Metal Rat", "Born September 12, 1960 — Virgo; 1960 is the Year of the Metal Rat."),
    "hardy":    ("Libra", "Wood Tiger", "Born September 23, 1974 — Libra (September 23 is the Virgo/Libra cusp day; he is listed as Libra everywhere). 1974 is the Year of the Wood Tiger."),
    "shane":    ("Capricorn", "Earth Rooster", "Born January 15, 1970 — Capricorn. Chinese New Year 1970 fell on February 6, so he was born in the previous lunar year: the Year of the Earth Rooster (1969), not the Dog."),
    "priest":   ("Libra", "Water Dog", "Born September 26, 1982 — Libra; 1982 is the Year of the Water Dog."),
    "ospreay":  ("Taurus", "Water Rooster", "Born May 7, 1993 — Taurus; 1993 is the Year of the Water Rooster."),
    "ricochet": ("Libra", "Earth Dragon", "Born October 11, 1988 — Libra; 1988 is the Year of the Earth Dragon."),
}

METHOD_NOTE = (
    "Method: the D3 numerology method from the 416-bio program — Life Path "
    "reduces month, day, and year separately to single digits, adds them, and "
    "reduces the total (master numbers 11/22/33 kept only on the final total). "
    "Expression uses the Pythagorean 1–9 chart, each name part summed and "
    "reduced separately, then added and reduced. Soul Urge sums the vowels "
    "only. Birth time is not public for any of these wrestlers, so there is "
    "no Moon or Rising sign — sun sign and Chinese zodiac only. The "
    "implementation was validated against all 100 known triples in the "
    "bios-numbers lane (100/100 match) before these were computed."
)

def numbers_block(key, name_for_working=None):
    n = nums[key]
    if n.get("real_name") is None:
        return (
            f"- **Life Path:** {n['lp']} — `{n['lp_working']}`\n"
            f"- **Expression:** — (cannot be computed: the real name is not public)\n"
            f"- **Soul Urge:** — (cannot be computed: the real name is not public)\n"
        )
    exp = n["exp"]
    exp_s = f"{exp} (master number)" if exp in (11, 22, 33) else str(exp)
    su = n["su_disp"]
    su_s = f"{su} (passes through master 11)" if "/" in su else str(su)
    return (
        f"- **Life Path:** {n['lp']} — `{n['lp_working']}`\n"
        f"- **Expression:** {exp_s} — `{n['exp_working']}`\n"
        f"- **Soul Urge:** {su_s} — `{n['su_working']}`\n"
    )

def astro_block(key):
    sun, chin, note = ASTRO[key]
    return f"- **Sun sign:** {sun}\n- **Chinese zodiac:** {chin}\n- {note}\n"

def moves_list(wkey, gkey, kind):
    return [m["move"] for m in km[wkey][gkey]["moves"] if m["kind"] == kind]

def moves_count(wkey, gkey):
    return len(km[wkey][gkey]["moves"])

def key_sample(wkey, gkey, n=8):
    ks = [m["move"] for m in km[wkey][gkey]["moves"] if m["kind"] == "key"]
    return ks[:n], len(ks)

HDR = "> Wave 3b character treatment — generated 2026-11-21. Canon first, numbers second, moves third. Everything here is public record or real game data; anything draft is marked draft. Method note: numerology follows the D3 method (see Numbers); moves come from real moveset data only, never invented.\n"

# ---------------------------------------------------------------- Chyna
chyna = f"""# Chyna

{HDR}
## Canon character

- **Canon name:** *none yet — Mars's call.* Chyna is her own separate character. She gets her own canon character and name, which is Mars's decision alone. Do not invent one. Her real name is the working label until he rules.
- **Status:** FLAGGED FOR MARS.
- **The Melissa question — RESOLVED (Mars, 2026-11-21):** Melissa Kennedy is the Stephanie McMahon + Chyna blend — a mix of the two together, solved by body-morphing Stephanie toward Chyna using the 2K files' body morphs on the in-game model (a separate lane is hunting the body-morph unlock mod). Melissa is NOT a third character, and Chyna is NOT a Melissa attire. Chyna stands alone.

## Real counterpart

- **Real name:** Joan Marie Laurer
- **Born:** December 27, 1969, Rochester, New York, USA
- **Died:** April 17, 2016
- **Source:** https://en.wikipedia.org/wiki/Chyna
- **Caveats:** encyclopedia.com lists her birth year as 1970; ProFightDB lists 1972. Wikipedia's December 27, 1969 is the consensus used here.

## Numbers (numerology)

{numbers_block("chyna")}
{METHOD_NOTE}

## Astrology

{astro_block("chyna")}

## Bio

Chyna — "The Ninth Wonder of the World" — was the most physically dominant woman in wrestling history, a bodybuilder who walked into the WWF in 1997 as Triple H's silent enforcer and became a founding member of D-Generation X. She broke barriers no woman had touched: the first woman to enter the Royal Rumble (1999), the first woman to win the Intercontinental Championship (1999, twice), and the Women's Champion in 2001. She wrestled men on equal terms and beat them, and the business never looked the same after her.

In Bannon she stands alone, as Mars ruled — her own character, her own name still to come. The Chyna half of Melissa Kennedy lives in the body-morph blend; the woman herself is a separate force. Her numbers read like her career: Life Path 1, the Leader — the pioneer who goes first and alone, the one who breaks the ground nobody else will walk. Expression 8, the Powerhouse — authority, physical command, the executive presence that made her the most feared enforcer in the company. Soul Urge 4 — underneath the spectacle, a drive for order, structure, and something solid that lasts.

## Moveset

- **Source game:** WWE 2K26 (the base). Two charIds: **839** (Chyna, 260 of 358 slots assigned) and **1399** (Chyna '97, 261 slots). Both are in the registry as `2k26` and `2k26_97`.
- **Finishers (2K26 slots 40–47):** Pedigree 4, Avalanche Pedigree 1.
- **Signature (slot 38):** Powerbomb 3.
- **Registry:** {moves_count("chyna", "2k26")} moves in `2k26`, {moves_count("chyna", "2k26_97")} in `2k26_97` (finishers + signatures + dives + submission holds). Full 358-slot sets stay in the 2K26 moveset library.
- **Also available, not extracted:** a No Mercy moveset exists (`nomercy/chyna.json`) — a second source-game variant if Mars wants it.

## Model

- **PR #259:** Chyna SS2000 mod (2 GLBs). The PR mapped her to Melissa Kennedy; that mapping is SUPERSEDED by Mars's ruling — Chyna is her own character.
- **Placeholder:** her true default (97–98 DX) is still to hunt.

## Caveats / flags

- Canon character + name: MARS'S CALL. Nothing here invents one.
- Birth year disputed (1969 vs 1970 vs 1972) — see above.
"""

# ---------------------------------------------------------------- Matador
mf, ms = moves_list("the_matador", "2k26", "finisher"), moves_list("the_matador", "2k26", "signature")
mks, mkn = key_sample("the_matador", "2k26")
matador = f"""# The Matador — Pentagon Jr.

{HDR}
## Canon character

- **Canon name:** The Matador — APPROVED.
- **Book evidence:** Book 6, Part 2, line 800: "The Matador (Penta Type)"; line 801, the "Cero... Miedo." dialogue; line 813, the Lucha Brothers match. Temple faction. HUNT_LIST #30.
- **Working label:** Pentagon Jr. / Penta El Zero Miedo.

## Real counterpart

- **Real name:** NOT PUBLIC. Pentagón Jr. is a masked luchador; his real name is protected and has never been released.
- **Born:** February 5, 1985, Ecatepec de Morelos, State of Mexico, Mexico.
- **Source:** https://en.wikipedia.org/wiki/Penta_El_Zero_Miedo
- **Caveats:** ProFightDB and older Wikipedia text list February 26; his own Instagram birthday post was February 5, 2025. February 5 is used here. (February 26 would give Life Path 6 instead of 3.)

## Numbers (numerology)

{numbers_block("penta")}
{METHOD_NOTE}

Because his real name is not public, Expression and Soul Urge cannot be computed. They are left blank, not guessed. Life Path 3 stands on the birth date alone.

## Astrology

{astro_block("penta")}

## Bio

Pentagón Jr. — Penta El Zero Miedo, "Zero Fear" — is Mexican lucha libre's darkest star: a masked rudo who broke arms and broke crowds in Lucha Underground as Pentagón Dark, then carried the Lucha Brothers with his brother Rey Fénix through AEW as one of the great tag teams of the decade, and debuted in WWE in January 2025. The mask never comes off, the name never comes out, and the "Cero Miedo" chant follows him everywhere.

In Bannon he is The Matador of the Temple — the book's Penta-type killer, the man who walks into the bullring and does not flinch. His numbers fit the mask: Life Path 3, the Performer — expression, showmanship, the man who turns a match into theatre. The missing Expression and Soul Urge are not a gap in the record; they are the character. A masked man keeps his true name, and Bannon respects that.

## Moveset

- **Source game:** WWE 2K26 (the base). CharId **1351** (Penta), 276 of 358 slots assigned.
- **Finishers (2K26 slots 40–47):** {", ".join(mf)}.
- **Signatures (slots 38–39):** {", ".join(ms)}.
- **Registry:** {moves_count("the_matador", "2k26")} moves (finishers + signatures + {mkn} dives and submission holds, including {", ".join(mks[:6])}).
- **Note:** in real life the Penta Driver is his finisher; the game puts it in a signature slot and the Mexican Destroyer in the finisher slot. The registry records the game's data as-is.

## Model

- **PR #259:** Pentagon Jr. mod → The Matador (2 GLBs).

## Caveats / flags

- Real name not public — Expression and Soul Urge blank by design.
- Birth day disputed (Feb 5 vs Feb 26) — see above.
"""

# ---------------------------------------------------------------- Kiko
kf, ks = moves_list("kiko_tanaka", "2k26", "finisher"), moves_list("kiko_tanaka", "2k26", "signature")
kks, kkn = key_sample("kiko_tanaka", "2k26")
kiko = f"""# Kiko Tanaka — Great Muta

{HDR}
## Canon character

- **Canon name:** Kiko Tanaka — APPROVED.
- **Book evidence:** `canon/00_cast_and_world.md`, line 73: Kiko "The Ghost" Tanaka — Shining Wizard, dragon screw, Black Fog mist attack. BOOK_MATCHES.md line 355: "Already covered by Kiko → Great Muta."
- **Working label:** Great Muta (Keiji Muto).

## Real counterpart

- **Real name:** Keiji Muto
- **Born:** December 23, 1962, Fujiyoshida, Yamanashi, Japan
- **Source:** https://en.wikipedia.org/wiki/Keiji_Mutoh (also verified in the bios-numbers lane, entries #54/#57)
- **Caveats:** the "Mutoh" spelling (used by Wikipedia's article title) would change the Expression number to 4. "Muto" is the spelling used by the bios-numbers lane and by the man himself in most English material; it is used here.

## Numbers (numerology)

{numbers_block("muta")}
{METHOD_NOTE}

These numbers match the bios-numbers lane's verified record exactly (Life Path 8, Expression 5, Soul Urge 5, Capricorn).

## Astrology

{astro_block("muta")}

## Bio

The Great Muta is Japanese wrestling's ghost — Keiji Muto's painted alter ego, the man who invented the Shining Wizard, spat green and red and black mist, and bled so much in one 1992 match that wrestling invented the "Muta Scale" to measure it. He is the only wrestler to hold the IWGP Heavyweight, Triple Crown, and GHC Heavyweight championships, and he wrestled across five decades before retiring in 2023.

In Bannon he is Kiko "The Ghost" Tanaka — the book's Muta, Shining Wizard and Black Fog intact. His numbers read like his career: Life Path 8, the Powerhouse — the man who mastered every company he touched and bent the business around himself. Expression 5, the Free Spirit — the shape-shifter, Muto one night and Muta the next, never pinned to one form. Soul Urge 5 — underneath it all, the same hunger for freedom and change.

## Moveset

- **Source game:** WWE 2K26 (the base). CharId **1117** (Great Muta), 257 of 358 slots assigned.
- **Finishers (2K26 slots 40–47):** {", ".join(kf)}.
- **Signatures (slots 38–39):** {", ".join(ks)}.
- **Registry:** {moves_count("kiko_tanaka", "2k26")} moves (finishers + signatures + {kkn} dives and submission holds, including {", ".join(kks[:6])}).
- **Also available, not extracted:** VPW64 holds `muta.json` and `mutoh.json` — additional source-game variants if Mars wants them.

## Model

- **PR #259:** Great Muta '05 mod → Kiko Tanaka.

## Caveats / flags

- Name spelling: "Muto" vs "Mutoh" changes Expression 5 → 4. "Muto" is used here (bios-numbers convention).
"""

# ---------------------------------------------------------------- Titan
taf, tas = moves_list("the_titan", "2k26", "finisher"), moves_list("the_titan", "2k26", "signature")
tkf, tks = moves_list("the_titan", "2k26_khali", "finisher"), moves_list("the_titan", "2k26_khali", "signature")
taks, takn = key_sample("the_titan", "2k26")
tkks, tkkn = key_sample("the_titan", "2k26_khali")
titan = f"""# The Titan — Abyss (default) / Great Khali (attire)

{HDR}
## Canon character

- **Canon name:** The Titan — APPROVED. One character, two real counterparts: Abyss is the default, Great Khali is the other attire.
- **Book evidence:** Book 6, Part 2, line 2251 (the Titan rebranded as Crevice), lines 2288–2289: "(He is the Abyss / Great Khali Archetype. A monster from the deep)." The Titan IS Crevice — same character. HUNT_LIST_PHASE2 #3.
- **Working labels:** Abyss / Great Khali.

## Real counterpart — Abyss (the default)

- **Real name:** Christopher Joseph Park
- **Born:** October 4, 1973, Washington, D.C., USA
- **Source:** https://simple.wikipedia.org/wiki/Abyss_(wrestler)
- **Caveats:** ProFightDB lists his surname as "Parks" (with an S). "Park" gives Expression 6; "Parks" gives Expression 7. "Park" is used here (Wikipedia convention).

### Numbers — Abyss

{numbers_block("abyss")}
### Astrology — Abyss

{astro_block("abyss")}

## Real counterpart — Great Khali (the attire)

- **Real name:** Dalip Singh Rana
- **Born:** August 27, 1972, Dhiraina, Himachal Pradesh, India
- **Source:** https://en.wikipedia.org/wiki/The_Great_Khali

### Numbers — Khali

{numbers_block("khali")}
### Astrology — Khali

{astro_block("khali")}
{METHOD_NOTE}

## Bio

The Titan is the monster from the deep — the book's Abyss/Khali archetype, a force of nature that walks into the ring and makes everyone else look small. Abyss was TNA's monster for two decades: "The Monster", the hardcore king, NWA World Heavyweight Champion, TNA Hall of Famer, the man behind the Black Hole Slam and the Shock Treatment — and, in one of wrestling's strangest storylines, his own "brother" Joseph Park, a lawyer. He now works behind the scenes as a WWE producer.

The Khali half is the giant: Dalip Singh Rana, 7 foot 1, who debuted in WWE in 2006 and took the World Heavyweight Championship in 2007, the first Indian-born world champion in WWE history, his Vise Grip ending matches and his sheer size ending arguments. WWE Hall of Fame, 2021.

Their numbers are two kinds of monster. Abyss: Life Path 7, the Seeker — the thinking monster, the one who plays chess while everyone else plays checkers; Expression 6, the Guardian; Soul Urge 5, the hunger for freedom underneath the chains. Khali: Life Path 9, the Humanitarian — the giant with the widest reach, the man whose presence spans continents; Expression 7, the Thinker; Soul Urge 3, the performer underneath the mountain.

## Moveset

- **Source game:** WWE 2K26 (the base). Two movesets, one per counterpart:
  - **Abyss (default):** charId **1347**, 257 of 358 slots assigned. Finishers: {", ".join(taf)}. Signatures: {", ".join(tas)}. Registry: {moves_count("the_titan", "2k26")} moves (including {", ".join(taks[:5])}).
  - **Khali (attire variant):** charId **419**, 252 slots assigned. Finishers: {", ".join(tkf)}. Signature: {", ".join(tks)}. Registry: {moves_count("the_titan", "2k26_khali")} moves (including {", ".join(tkks[:5])}).
- **Note on "JKCB":** both movesets carry a finisher-slot move the game names "JKCB" (move_id 50673). That is the game's own name for the move — the library confirms it as a named move — and what the letters stand for is not known. It is recorded verbatim, not guessed at.
- **Note on the Vise Grip names:** the game's names carry small quirks ("Vise Grip 2 2", trailing spaces). They are recorded verbatim in the registry.

## Model

- **PR #259:** Abyss mod → The Titan (NEW DEFAULT); Great Khali mod → The Titan (other attire).
- **Converter note (PR #259):** Abyss was re-converted with 12/12 skinned meshes. Khali KEEPS his old-converter GLB — the new converter regresses his 2K24 model to 0 joints.

## Caveats / flags

- Abyss surname: "Park" vs "Parks" changes Expression 6 → 7.
- "JKCB" — the game's abbreviation, expansion unknown.
"""

# ---------------------------------------------------------------- Animal
animal = f"""# The Animal — Road Warrior Animal

{HDR}
## Canon character

- **Canon name:** The Animal — APPROVED.
- **Book evidence:** Book 6, Part 2, line 343: "'The Animal' (Road Warrior Animal Archetype)"; line 345 dialogue. Bartender at the Doomsday Saloon. HUNT_LIST #34.
- **Working label:** Road Warrior Animal (Joseph Laurinaitis).

## Real counterpart

- **Real name:** Joseph Michael Laurinaitis
- **Born:** September 12, 1960, Philadelphia, Pennsylvania, USA
- **Died:** September 22, 2020
- **Source:** https://en.wikipedia.org/wiki/Road_Warrior_Animal
- **Caveats:** TMDB lists January 26, 1960 (outlier — no other source agrees); ProFightDB lists his birthplace as Minneapolis. Wikipedia's September 12, 1960, Philadelphia is used here.

## Numbers (numerology)

{numbers_block("animal")}
{METHOD_NOTE}

Note: the name part MICHAEL sums to 33, a master number, which reduces to 6. The master-part alternative (keeping 33) gives the same final Expression of 5.

## Astrology

{astro_block("animal")}

## Bio

Road Warrior Animal was half of the most feared tag team in wrestling history. With Hawk, he was the Road Warriors — the Legion of Doom: face paint, spiked shoulder pads, "Oh, what a rush!", and the Doomsday Device, the most protected finishing move of its era. They held tag titles in the AWA, the NWA, WCW, and the WWF, and went into the WWE Hall of Fame in 2011. Animal died in 2020; the rush has not faded.

In Bannon he is The Animal, tending bar at the Doomsday Saloon — the book's Road Warrior archetype, the man who served the drinks and could still clear the room. His numbers read like his career: Life Path 1, the Leader — the man who goes first, the point of the spear. Expression 5, the Free Spirit — the road warrior in the truest sense, never tied down, always moving to the next town. Soul Urge 4 — underneath the war paint, the builder who wanted something solid that would last.

## Moveset

- **Source game:** NONE — OWED. Road Warrior Animal has no moveset in any game held.
  - **Not in WWE 2K26** (confirmed by the stock audit — no Animal charId exists).
  - **Not in the AKI N64 games** (No Mercy, WrestleMania 2000, Revenge, World Tour, VPW64 — all five checked, no Animal or Hawk singles moveset).
  - **What does exist:** VPW64 holds a combined LOD tag-team moveset (`vpw64/lod.json`, 335 distinct moves / 466 slots, mostly unnamed) which contains the Doomsday Device (VPW64 Doomsday Device 2, a double-team move). That is the tag team's set, not Animal's singles moveset — it is NOT recorded as his moveset.
- **Registry:** no entry. A moveset entry with no source data would be invented, and this lane does not invent moves.
- **What would fill it:** a WWE 2K17/2K18/2K19 legend moveset pull (Animal appears as a legend in those games) — data not yet held. Flagged as owed.

## Model

- **PR #259:** Road Warrior Animal mod → The Animal.

## Caveats / flags

- Moveset OWED — see above. This is the one gap in the ten that has no source-game answer at all yet.
- Birth date/place disputes — see above.
"""

# ---------------------------------------------------------------- Mokk
mnm = km["mokk_gnarly"]["no_mercy"]["moves"]
mwm = km["mokk_gnarly"]["wm2k"]["moves"]
mokk = f"""# Mokk Gnarly — Matt Hardy

{HDR}
## Canon character

- **Canon name:** Mokk Gnarly — APPROVED.
- **Book evidence:** the manifest lists Mokk Gnarly as the "Matt Hardy Archetype"; Book 5, Part 2, Chapter 55; the Coven of Gnarly; "The Broken Tactician." HUNT_LIST #12.
- **Working label:** Matt Hardy.

## Real counterpart

- **Real name:** Matthew Moore Hardy
- **Born:** September 23, 1974, Cameron, North Carolina, USA
- **Source:** https://simple.wikipedia.org/wiki/Matt_Hardy

## Numbers (numerology)

{numbers_block("hardy")}
{METHOD_NOTE}

Note: the name part HARDY sums to 29, which passes through master 11 on the way to 2. The master-part alternative (keeping 11) gives the same final Expression of 5.

## Astrology

{astro_block("hardy")}

## Bio

Matt Hardy is the Broken Tactician — one half of the Hardy Boyz, the team that turned ladder matches into legend alongside Edge & Christian and the Dudley Boyz, and the man who reinvented himself in 2016 as "Broken" Matt Hardy, a gleefully unhinged aristocrat with a drone named Vanguard 1 and a brother named Nero, in one of the most talked-about angles of the decade. Tag titles in WWE, TNA, and ROH, plus the ECW Championship as a singles title in 2008; a career that has run from 1992 to the present across every major company.

In Bannon he is Mokk Gnarly of the Coven of Gnarly — the book's Matt Hardy archetype, the tactician who breaks the game instead of playing it. His numbers read like his career: Life Path 8, the Powerhouse — the man who keeps rebuilding himself into a bigger force. Expression 5, the Free Spirit — the shape-shifter, from daredevil tag star to Broken prophet, never the same man twice. Soul Urge 6 — underneath the reinventions, the drive to protect and provide for his own.

## Moveset

- **Source game:** WWF No Mercy (N64, 2000) + WWF WrestleMania 2000 (N64, 1999). Matt Hardy is NOT in WWE 2K26.
  - **No Mercy:** ROM moveset file 0x234 ("Matt"), 109 distinct moves / 129 slots. Registry: {len(mnm)} moves (strong grapples, flying and diving attacks, strong strikes — including {", ".join([m["move"] for m in mnm[:6]])}).
  - **WrestleMania 2000:** ROM moveset file 0x404 ("Matt Hardy"), 102 distinct / 125 slots. Registry: {len(mwm)} moves (including {", ".join([m["move"] for m in mwm[:5]])}).
- **Finishers NOT identified:** the AKI Tier 0 batch does not map finishers or signatures (its gaps file says so outright), and its "Special" slots are misaligned — Austin's "Front Special" reads as "STO 02", Kane's as "TKO", HBK's as "Super Snap Powerbomb 02". So no AKI move is claimed as a finisher or signature here; every AKI move is recorded as a key move. The Twist of Fate is NOT in either AKI moveset by name.
- **CharId 1097 — DISPROVEN:** the stock audit listed charId 1097 ("Matt") as a possible Matt Hardy. It is not him. Its finishers are Dominator 1/2, The Last Ride 1, and Spinning Powerbomb 2 — a big-man template moveset, an exact duplicate of charId 1084, with no Twist of Fate, no Side Effect, no Swanton anywhere in its 264 slots.
- **What would fill the finisher gap:** a WWE 2K20-era moveset pull (Matt Hardy appears in 2K20) — data not yet held. Flagged as owed.

## Model

- **PR #259:** Matt Hardy TNA '26 mod (Breezus) → Mokk Gnarly.
- **Placeholder:** his true default (99–01 Team Xtreme) is still to hunt.

## Caveats / flags

- Finishers owed — the Twist of Fate needs a later 2K pull.
- CharId 1097 is NOT Matt Hardy (see above).
"""

# ---------------------------------------------------------------- Sam
snm = km["sam_kennedy"]["no_mercy"]["moves"]
swm = km["sam_kennedy"]["wm2k"]["moves"]
sam = f"""# Sam Kennedy — Shane McMahon

{HDR}
## Canon character

- **Canon name:** Sam Kennedy — APPROVED. Mars resolved it 2026-11-20: "Sam Kennedy IS Shane McMahon."
- **Book evidence:** "The Stuntman", The Administration. HUNT_LIST #17.
- **Working label:** Shane McMahon.

## Real counterpart

- **Real name:** Shane Brandon McMahon
- **Born:** January 15, 1970, Gaithersburg, Maryland, USA
- **Source:** https://en.wikipedia.org/wiki/Shane_McMahon

## Numbers (numerology)

{numbers_block("shane")}
{METHOD_NOTE}

Note: his Expression is the master number 11 — the parts sum to 11 exactly, and the D3 method keeps master numbers on the final total.

## Astrology

{astro_block("shane")}

## Bio

Shane McMahon — "Shane-O-Mac" — is the boss's son who jumped off everything: the TitanTron, the top of Hell in a Cell at WrestleMania 32, the coast-to-coast dropkick across the ring. European Champion, Hardcore Champion, the executive who wrestled like a daredevil and took bumps nobody in his position had any business taking. He left WWE in 2009, came back in 2016, and never stopped jumping.

In Bannon he is Sam Kennedy, the Stuntman of the Administration — the book's Shane, the man who will fall from any height for the family business. His numbers read like his career: Life Path 6, the Guardian — duty, family, responsibility, the son carrying the family name. Expression 11, the Illuminator — the master number of inspiration, the man whose leaps made crowds believe. Soul Urge 2 — underneath the daredevil, the need for partnership and belonging.

## Moveset

- **Source game:** WWF No Mercy (N64, 2000) + WWF WrestleMania 2000 (N64, 1999). Shane McMahon is NOT in WWE 2K26 (confirmed by the stock audit).
  - **No Mercy:** ROM moveset file 0x270 ("Shane"), 101 distinct moves / 121 slots. Registry: {len(snm)} moves (strong grapples, flying and diving attacks — including {", ".join([m["move"] for m in snm[:6]])}).
  - **WrestleMania 2000:** ROM moveset file 0x41e ("Shane McMahon"), 77 distinct / 119 slots. Registry: {len(swm)} moves (including {", ".join([m["move"] for m in swm[:5]])}).
- **Finishers NOT identified:** same as Matt Hardy — the AKI batch does not map finishers, and its Special slots are misaligned (see Mokk Gnarly's file for the proof). No AKI move is claimed as a finisher or signature. The Leap of Faith and Coast to Coast are NOT in either AKI moveset by name.
- **What would fill the finisher gap:** a WWE 2K20/2K22-era moveset pull (Shane appears in those games) — data not yet held. Flagged as owed.

## Model

- **PR #259:** Shane McMahon Attitude Era mod → Sam Kennedy (5 GLBs).

## Caveats / flags

- Finishers owed — the Leap of Faith / Coast to Coast need a later 2K pull.
- Expression is master 11 — see Numbers.
"""

# ---------------------------------------------------------------- Sombra
sf, ss = moves_list("sombra_negra", "2k26", "finisher"), moves_list("sombra_negra", "2k26", "signature")
sks, skn = key_sample("sombra_negra", "2k26")
sombra = f"""# Sombra Negra — Damian Priest

{HDR}
## Canon character

- **Canon name:** Sombra Negra — APPROVED. Mars ruling, 2026-11-19.
- **Book evidence:** HUNT_LIST lines 39–40; BOOK_MATCHES.md line 76.
- **Working label:** Damian Priest (Luis Martínez).

## Real counterpart

- **Real name:** Luis Martínez (numerology uses "Luis Martinez" — accents stripped, per the bios-numbers convention)
- **Born:** September 26, 1982, Bronx, New York City, USA
- **Source:** https://en.wikipedia.org/wiki/Damian_Priest
- **Caveats:** ProFightDB lists February 4, 1982 (outlier — no other source agrees). Wikipedia's September 26, 1982 is used here.

## Numbers (numerology)

{numbers_block("priest")}
{METHOD_NOTE}

## Astrology

{astro_block("priest")}

## Bio

Damian Priest is the archer from the Bronx who became the punishment — "Punishment Martinez" in Ring of Honor, "El Camaleón" in NXT, then the main roster's most dangerous opportunist: United States Champion, Money in the Bank winner in 2023, and the man who cashed in at WrestleMania XL in April 2024 to take the World Heavyweight Championship from Drew McIntyre. A Judgment Day enforcer with a finisher named South of Heaven.

In Bannon he is Sombra Negra — the black shadow, the book's Priest. His numbers read like his career: Life Path 1, the Leader — the man who steps forward alone and takes the title when the moment comes. Expression 5, the Free Spirit — the chameleon, Punishment one night and Priest the next, never one thing. Soul Urge 9 — underneath the menace, the widest heart, the drive to give the performance everything.

## Moveset

- **Source game:** WWE 2K26 (the base). CharId **922** (Damian Priest), 251 of 358 slots assigned.
- **Finishers (2K26 slots 40–47):** {", ".join(sf)}.
- **Signature (slot 38):** {", ".join(ss)}.
- **Registry:** {moves_count("sombra_negra", "2k26")} moves (finishers + signature + {skn} dives and submission holds, including {", ".join(sks[:6])}).

## Model

- **PR #259:** Damian Priest '25 mod → Sombra Negra. (This was the ONE unwired roster character from PR #232 — now wired.)

## Caveats / flags

- Birth date: ProFightDB's February 4, 1982 is an outlier — see above.
"""

# ---------------------------------------------------------------- Aerialist
af, aas = moves_list("the_aerialist", "2k26", "finisher"), moves_list("the_aerialist", "2k26", "signature")
aks, akn = key_sample("the_aerialist", "2k26")
aerialist = f"""# The Aerialist — Will Ospreay / Ricochet

{HDR}
## Canon character

- **Canon name:** The Aerialist — APPROVED. A dual archetype: the Ospreay half and the Ricochet half, one character.
- **Book evidence:** Book 6, Part 2, line 1492: "'The Aerialist' (Will Ospreay / Ricochet Archetype)"; lines 1500, 1504. HUNT_LIST #32.
- **Working labels:** Will Ospreay / Ricochet.

## Real counterpart — Will Ospreay (the Ospreay half)

- **Real name:** William Peter Charles Ospreay
- **Born:** May 7, 1993, London (Havering), England
- **Source:** https://en.wikipedia.org/wiki/Will_Ospreay
- **Caveats:** ProFightDB lists "William Charles" (drops "Peter"). Without "Peter" the numbers change: Expression 1, Soul Urge 1. The full Wikipedia name is used here.

### Numbers — Ospreay

{numbers_block("ospreay")}
### Astrology — Ospreay

{astro_block("ospreay")}

## Real counterpart — Ricochet (the Ricochet half)

- **Real name:** Trevor Dean Mann
- **Born:** October 11, 1988, Alton, Illinois, USA
- **Source:** https://en.wikipedia.org/wiki/Ricochet_(wrestler)
- **Caveats:** several secondary sources list Paducah, Kentucky as his birthplace — but Paducah is his billed-from, per Wikipedia's own infobox; Alton, Illinois is the birthplace. The middle name "Dean" comes from Simple Wikipedia and other sources; Wikipedia proper gives "Trevor Mann". Without "Dean" the numbers change: Expression 5, Soul Urge 3. "Trevor Dean Mann" is used here.

### Numbers — Ricochet

{numbers_block("ricochet")}
### Astrology — Ricochet

{astro_block("ricochet")}
{METHOD_NOTE}

Note: Ricochet's Life Path is the master number 11 — the parts sum to 11 exactly. Ospreay's Soul Urge passes through master 11 on the way to 2 (shown as 11/2).

## Bio

The Aerialist is flight itself — the book's dual archetype, two of the greatest high-flyers alive in one character. Will Ospreay, "The Aerial Assassin", is the British phenomenon who conquered New Japan — IWGP World Heavyweight Champion, the man behind the Hidden Blade and the Storm Breaker — and carried his generation's claim as the best in-ring wrestler alive into AEW in 2024. Ricochet, "The One and Only", was Prince Puma in Lucha Underground, its first champion; then WWE's NXT North American, United States, Intercontinental, and Speed Champion, the man who made the 630 Senton famous; now in AEW, its inaugural National Champion.

Their numbers are two kinds of flight. Ospreay: Life Path 7, the Seeker — the thinker in the air, the man who studies the craft and then redefines it; Expression 2, the Diplomat; Soul Urge 11/2, the master drive to inspire through partnership. Ricochet: Life Path 11, the Illuminator — the master number, the man whose flight inspires everyone watching; Expression 2, the Diplomat; Soul Urge 9, the widest heart.

## Moveset

- **Source game:** WWE 2K26 — THE RICOCHET HALF ONLY. CharId **822** (Ricochet), 221 of 358 slots assigned.
- **How 822 was proven to be Ricochet:** the moveset fingerprint. 630 Senton + Vertigo as finishers; "Puma Comeback" (Prince Puma was his Lucha Underground name); "Puma 1" taunts; "One & Only Feint" (his WWE moniker is "The One and Only"); "Gun Stun" (his Spirit Gun). No other wrestler combines all of those. The game's string data corroborates it ("RICOCHET", "RICOCHET 1", "RICOCHET 2" in ENG.strings.json). Note: charId 1504 also carries a 630 Senton — that is Vikingo, not Ricochet.
- **Finishers (2K26 slots 40–47):** {", ".join(af)}.
- **Signatures (slots 38–39):** {", ".join(aas)}.
- **Registry:** {moves_count("the_aerialist", "2k26")} moves (finishers + signatures + {akn} dives and submission holds, including {", ".join(aks[:6])}).
- **The Ospreay half — OWED.** Will Ospreay has NO moveset in any held game. He is AEW, not WWE — he is not in 2K26 (confirmed by the stock audit), and he is in none of the AKI N64 games (too young for them). His moveset needs an AEW-game pull or a later 2K pull if he ever appears in one — data not yet held. Flagged as owed. The registry entry is the Ricochet half only, and it says so.

## Model

- **PR #259:** Will Ospreay FKR mod → The Aerialist (4 GLBs — completes the dual; the Ricochet half landed in PR #215).
- **Quirk (source-faithful, Mars's call):** the Ospreay jacket torso wrap prints his face across it in entrance renders — a mod-authoring quirk, hidden under the closed coat in-game; match attires unaffected.

## Caveats / flags

- Ospreay half moveset OWED — see above.
- Ospreay name variant ("William Charles") changes Expression 2 → 1, Soul Urge 11/2 → 1.
- Ricochet birthplace: Alton, Illinois (birthplace) vs Paducah, Kentucky (billed-from). Middle name "Dean" changes Expression 2 → 5, Soul Urge 9 → 3 if dropped.
- Merge-order note (PR #259): RICOCHET default = first-merged stands.
"""

FILES = {
    "chyna.md": chyna,
    "the-matador.md": matador,
    "kiko-tanaka.md": kiko,
    "the-titan.md": titan,
    "the-animal.md": animal,
    "mokk-gnarly.md": mokk,
    "sam-kennedy.md": sam,
    "sombra-negra.md": sombra,
    "the-aerialist.md": aerialist,
}

for fname, text in FILES.items():
    with open(f"{OUT}/{fname}", "w") as f:
        f.write(text)
    print(f"wrote characters/{fname} ({len(text)} chars)")

print(f"\n{len(FILES)} character files, covering all 10 wrestlers "
      "(the Titan file covers Abyss + Khali; the Aerialist file covers Ospreay + Ricochet).")
