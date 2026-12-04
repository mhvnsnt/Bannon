#!/usr/bin/env python3
"""Apply Lane 1 (rosters-from-books.md, TXT grep, 2026-11-22) to BANNON_SHOWS_WIRING.json.

Lane 1 corrects Lane 2's first pass in four material ways:
  1. 9 weekly shows are named in the books, not 7: UNLOCKED (Bk4, The Core,
     GM Cody Callahan) and CIPHER (Bk4, JPCW, Fridays) join the 7 Book-5 shows.
  2. Only TWO people are ever called GM in all 17 TXTs (Cody Callahan, Hall
     Nighter). The five Book-5 Act I shows have Managers (Show Runners) +
     Executive Liaisons, NOT GMs. Owner/head != GM. Lane 2's 10 "GM candidates"
     were wrong and are removed; managers are recorded as a separate role.
  3. Partial, era-pinned rosters exist for 10 of 18 brands (0 fully named);
     7 brands have zero book presence (Sandlot/NetFed: zero hits of any kind).
  4. 12 championships are named in the books (AWE 2, JPCW 7, Unified, Pure,
     Bannon's Crown) + Level 99 title (unnamed) + Mayan Belt (not a title).
     Book 7 EXISTS (259 lines, The God Within Act 3.5) but names no
     shows/GMs/rosters/champions.
Re-run build_bricks.py after this, then node test_bricks.cjs.
"""
import json, os

HERE = os.path.dirname(os.path.abspath(__file__))
PATH = os.path.join(HERE, "BANNON_SHOWS_WIRING.json")
with open(PATH) as f:
    d = json.load(f)

# ---------------------------------------------------------------- 1. weekly shows
def show(**kw):
    base = {"championships": "No title named for this show in the books in hand",
            "divisions": "TBD — no divisions in the books (2K26 structure only)",
            "graphicsTheme": "TBD", "matchTable": "TBD", "numberOfMatches": "TBD",
            "participants": "TBD", "powerRankings": "TBD — no power rankings in the books (2K26 structure only)",
            "profileLogo": "NONE", "sourceProfile": None, "themeSong": "TBD"}
    base.update(kw)
    return base

W = {s["id"]: s for s in d["weeklyShows"]}

# --- the two Bk4 weeklies Lane 1 found (prepended: Bk4 era precedes Bk5) ---
unlocked = show(
    id="unlocked", kind="weekly", name="UNLOCKED",
    day="Wednesday (premiere; one later line says Friday — flagged, Bk4(1):759, unresolved)",
    brand="BANNON", arena="BANNON_2K", arenaFile="bannon.json",
    tagline="THE ARCHITECT", slogan="TBD — no slogan in the books in hand",
    colours=["#ff7a1a", "#111111"],
    logoSlots={},
    gm={"name": 'Cody "Corduroy Kid" Callahan', "gmConfirmed": True,
        "basis": "Named GM in the books: Bk4(1):3,9,206,251. The ONLY weekly show with a named GM (1 of 9)."},
    participants="TBD — roster NEVER enumerated (Bk4(1):304: 'a mix of former JPCW talent who defected' — unnamed)",
    championships="TBD — no Core title name in the books (Bannon is called Owner/Champion, no belt name given)",
    status="WIRED — GM confirmed (Cody Callahan). Roster TBD (never enumerated).",
    source="rosters-from-books.md §1.1 (Bk4(1):7,204,302,9,206)",
    supportStaff=["Tyneshia Hall (Anchor)", "Cain Elias (Director of Structural Integrity)"],
    owner="Marquis Bannon (Owner/Champion)",
    era="Book 4")
cipher = show(
    id="cipher", kind="weekly", name="CIPHER",
    day="Friday", brand="JPCW", arena="JPCW_2K", arenaFile="jpcw.json",
    tagline="STRONG STYLE", slogan="TBD — no slogan in the books in hand",
    colours=["#33ccff", "#0a0a0a"],
    logoSlots={},
    gm={"name": None, "gmConfirmed": False,
        "basis": "GAP — no GM named for CIPHER anywhere in the books."},
    participants="TBD — card members named match by match only (e.g. Bk3:128-130,177,243-244); no participant list",
    championships="7 named JPCW titles (Bk3 table) — see championships section; Pure Wrestling Cup is a trophy, unconfirmed as a title",
    status="WIRED — name/day/brand/owner from Bk4(1). GM/roster TBD.",
    source="rosters-from-books.md §1.1 (Bk4(1):12,212,36,13)",
    owner='Kenji Saito ("The Masterpiece")',
    era="Book 4")

# --- the 7 Book-5 shows: full book names, Manager/Exec (NOT GM), era rosters ---
nwc = W["monday-night-nwc"]
nwc.update(name="MONDAY NIGHT: THE NWC (New World Covenant)",
           shortName="MONDAY NIGHT NWC",
           nameNote="Book text: 'MONDAY NIGHT: THE NWC (New World Covenant)' (Bk5(1):1257). NWC = New World Covenant here; 'New World Cult' in Bk5-pt2:2264 — name drift, owner call.",
           gm={"name": None, "gmConfirmed": False,
               "basis": "No GM named. Show Runner (Manager): The Vandal. Executive liaison: Kray-Z (The Bank). Manager != GM — do not map them.",
               "manager": "The Vandal (Show Runner)", "executiveLiaison": "Kray-Z (The Bank)"},
           participants="PARTIAL (Act I, Bk5 Ch.10): Chainmail; Cult of Stick-Up (group); Finxsse; Cassian Thorne (Manager). Pt 2: Toxin, Vato, Big Cash, The Great Oni, Aaron Reiner, The Vandal.",
           era="Book 5 Act I (Ch.10) + Pt 2")
sl = W["wednesday-night-slaughterhouse"]
sl.update(name="WEDNESDAY NIGHT: THE SLAUGHTERHOUSE",
          shortName="WEDNESDAY NIGHT SLAUGHTERHOUSE",
          gm={"name": None, "gmConfirmed": False,
              "basis": "No GM named. Show Runner (Manager): Stick-Up (The Prophet). Executive liaison: Ronye (The Visionary). Manager != GM.",
              "manager": "Stick-Up (The Prophet)", "executiveLiaison": "Ronye (The Visionary)"},
          participants="PARTIAL (Act I, Bk5 Ch.10): The Hollow Points (group); The Fanatics (group); The Minotaur (Pablo). Plus Shackle III vs Shackle IV (Weekly Grind sacrifice match).",
          era="Book 5 Act I (Ch.10)")
jpcw = W["friday-night-jpcw"]
jpcw.update(name="FRIDAY NIGHT: JPCW SHOGUNATE",
            shortName="FRIDAY NIGHT JPCW",
            nameNote="Book text: 'FRIDAY NIGHT: JPCW SHOGUNATE' (Bk5(1):1308). 'FRIDAY NIGHT JPCW' is a short form, not a separate show.",
            gm={"name": None, "gmConfirmed": False,
                "basis": "No GM named. Show Runner (Manager): Masato Iida (The Shogun). Executive liaisons: Stan Combs & Kenji Saito (Puppet Owner). Manager != GM.",
                "manager": "Masato Iida (The Shogun)", "executiveLiaison": "Stan Combs & Kenji Saito (Puppet Owner)"},
            participants="GROUPS ONLY (Bk5 Ch.10): The Ninja Faction; The Technicians; The International Talent — zero individual names. (Bk3 cast audit gives 16 JPCW names as a company audit, not a show list.)",
            championships="7 named JPCW titles (Bk3 table): World (Cain Elias), IC (Great White North), Openweight (Iida, then Machine Tiger Ch.4), TV (Captain Unity), Cruiserweight (Arashi, then Finn Mac Ch.4), Tag (Shaolin Shadow & Ghost of Lahore), Women's (Astrid). Pure Championship: Iida defends vs The Silver Blade. Pure Wrestling Cup is a trophy, unconfirmed as a title.",
            era="Book 5 Act I (Ch.10)")
lvl = W["saturday-night-level-99"]
lvl.update(name="SATURDAY NIGHT: LEVEL 99 (THE PEAKS)",
           shortName="SATURDAY NIGHT LEVEL 99",
           gm={"name": None, "gmConfirmed": False,
               "basis": "No GM named. Manager/Champion: Shinobi. Executive liaison: Edwin John Kennedy (The Hype Man). Manager != GM.",
               "manager": "Shinobi (Manager/Champion)", "executiveLiaison": "Edwin John Kennedy (The Hype Man)"},
           participants="GROUPS ONLY (Bk5 Ch.10): The 'Buffed' Elite; The Superstars — zero individual names.",
           championships="Level 99 championship — holder Shinobi, title name NEVER given (Bk5(1):1326).",
           era="Book 5 Act I (Ch.10)")
core = W["sunday-night-core-unlocked"]
core.update(name="SUNDAY NIGHT: CORE UNLOCKED (PIRATE FEED)",
            shortName="SUNDAY NIGHT CORE UNLOCKED",
            nameNote="Book text: 'SUNDAY NIGHT: CORE UNLOCKED (PIRATE FEED)' (Bk5(1):1339).",
            brandDispute="UNRESOLVED (owner call, rosters-from-books.md §5.2): the books say this is The Core's pirate feed, run by Maime for Bannon. The repo doc maps it to brand BUC. The books never use the letters 'BUC' for the show. Kept as BUC here per the repo mapping; if the owner picks BANNON, the BUC-vs-BANNON mapping flips and BANNON gains a weekly.",
            gm={"name": None, "gmConfirmed": False,
                "basis": "No GM named for this show itself. Cody Callahan is GM of the underground sector (Bk5(1):292) — Lane 1 counts only UNLOCKED as having a named GM (1 of 9); owner call whether Cody is also this show's GM. Manager: Maime. Manager != GM.",
                "manager": "Maime", "executiveLiaison": "None (Cody)"},
            participants="PARTIAL (Bk5 Ch.10): Maime; Zero Point; Atlas Vance; 'the discarded refuse of the other shows' (unnamed). Ch.11 adds Cody + 'a handful of generic, low-level wrestlers'.",
            era="Book 5 Act I (Ch.10-11)")
iron = W["monday-night-iron"]
iron.update(name="MONDAY NIGHT IRON",
            gm={"name": None, "gmConfirmed": False,
                "basis": "No GM named. Host/runner: Edwin John Kennedy. (Post-Crash lineup, Bk5 Ch.45 — replaces NWC's Monday slot, same warehouse Sector 3 repainted.)",
                "manager": "Edwin John Kennedy (host/runner)"},
            participants="PARTIAL (Bk5 Ch.45): Chainmail (The Tank); The Bash Brothers (Spike & Hammer); Krusha P (The Unstoppable Force); Machine Tiger 2.0 (open-challenge opponent); The Noise (Jager + techies/rebels) intrudes.",
            era="Book 5 post-Crash (Ch.45, Bk5(1) only)")
vogue = W["wednesday-night-vogue"]
vogue.update(name="WEDNESDAY NIGHT VOGUE",
             gm={"name": None, "gmConfirmed": False,
                 "basis": "No GM named. Hosts/runners: Jean (The Velveteen Nightmare) + Pablo (The Golden Bull). (Post-Crash, Bk5 Ch.46 — The Gallery takes over the Slaughterhouse; 'The Slaughterhouse is closed. The Gallery is open.')",
                 "manager": "Jean + Pablo (hosts/runners)"},
             participants="PARTIAL (Bk5 Ch.46): Stick-Up (ousted leader, challenger); loyal Hollow Points; 'Glamour Ghouls' / cultists (groups).",
             era="Book 5 post-Crash (Ch.46, Bk5(1) only)")

d["weeklyShows"] = [unlocked, cipher, nwc, sl, jpcw, lvl, core, iron, vogue]
d["weeklyShowNote"] = ("9 weekly shows named in the books (Lane 1 TXT grep): UNLOCKED + CIPHER (Book 4 era) "
    "and the 7 Book-5 shows. The two Mondays + two Wednesdays are Act I vs post-Crash lineups: "
    "Iron replaces NWC's Monday slot, Vogue replaces Slaughterhouse's Wednesday slot. "
    "Full book names are used; the 7-show list's short forms ('FRIDAY NIGHT JPCW', 'SUNDAY NIGHT CORE UNLOCKED') "
    "are abbreviations kept in shortName, not separate shows.")

# ---------------------------------------------------------------- 2. TBD slots
for t in d["tbdWeeklySlots"]:
    if t["brand"] == "BANNON":
        t["status"] = ("TBD — but UNLOCKED (Bk4, The Core, GM Cody Callahan) may BE Bannon's weekly: the books support it. "
            "If the owner picks BANNON for UNLOCKED, the gap drops to 9 brands. See rosters-from-books.md §5.2.")
    if t["brand"] in ("RISING", "MAPLE", "SANDLOT", "OCTAGON", "LEGACY", "NETFED", "PROVING"):
        t["status"] = ("TBD — and ZERO book presence: no weekly, no GM, no roster in any book TXT. "
            "Sandlot and NetFed have zero hits of any kind. These are arena-preset brands from the repo, not book promotions. "
            "(RISING/MAPLE hits are finishers and chapter titles, not the promotion; OCTAGON's one hit is a cage, not the league; "
            "PROVING hits are Kennedy's 'Sovereign Proving Ground' concept, not the developmental brand.)")

# ---------------------------------------------------------------- 3. GMs — replace owner-candidates with the book truth
d["mygm"]["gms"] = {
  "confirmed": [
    {"basis": "Named GM in the books — the ONLY GM tied to a named weekly show",
     "brand": "BANNON", "gmConfirmed": True, "id": "gm-cody-callahan",
     "name": 'Cody "Corduroy Kid" Callahan',
     "note": "GM of UNLOCKED / The Core (Bk4); GM of the underground sector / Core Unlocked (Bk5); still GM in Bk6. Paranoid, loyal, cocaine-fueled; also 'Glitch Econ Manager' in Bk5 Ch.11.",
     "of": "UNLOCKED (Bk4) + underground sector / Core Unlocked (Bk5)",
     "showId": "unlocked",
     "source": "Bk4(1):3,9,206,251; Bk5(1):292,1223; Bk6:138"},
    {"basis": "Named GM in the books — but NOT attached to any named weekly show",
     "brand": None, "gmConfirmed": True, "id": "gm-hall-nighter",
     "name": "Hall Nighter",
     "note": "GM of the Island's booking ('the Book' / matchmaking). Becomes GM only if Team Nighter wins the stipulation match — they do (survivors: Hall Nighter, Cain Elias, Vain Abel). 'A terrible General Manager. He books matches while high, creates titles that make no sense, and forces Triple X to be the Water Boy.'",
     "of": "Island booking (Bk5-pt2)",
     "showId": None,
     "source": "Bk5-pt2:1804,1902,1908,1916"}
  ],
  "candidates": [],
  "candidatesCount": 0,
  "confirmedCount": 2,
  "managers": [
    {"role": "Show Runner (Manager)", "showId": "monday-night-nwc", "name": "The Vandal", "executiveLiaison": "Kray-Z (The Bank)"},
    {"role": "Show Runner (Manager)", "showId": "wednesday-night-slaughterhouse", "name": "Stick-Up (The Prophet)", "executiveLiaison": "Ronye (The Visionary)"},
    {"role": "Show Runner (Manager)", "showId": "friday-night-jpcw", "name": "Masato Iida (The Shogun)", "executiveLiaison": "Stan Combs & Kenji Saito (Puppet Owner)"},
    {"role": "Manager/Champion", "showId": "saturday-night-level-99", "name": "Shinobi", "executiveLiaison": "Edwin John Kennedy (The Hype Man)"},
    {"role": "Show Runner (Manager)", "showId": "sunday-night-core-unlocked", "name": "Maime", "executiveLiaison": "None (Cody)"},
    {"role": "Host/runner (post-Crash)", "showId": "monday-night-iron", "name": "Edwin John Kennedy", "executiveLiaison": None},
    {"role": "Hosts/runners (post-Crash)", "showId": "wednesday-night-vogue", "name": "Jean + Pablo", "executiveLiaison": None}
  ],
  "notGMs": [
    {"name": "Edwin John Kennedy", "note": "OFFERED to be GM ('I can be useful! I have experience! I can be a General Manager!') — refused on the spot, made water boy instead. NOT a GM.", "source": "Bk4-pt2:1692"},
    {"name": "Unnamed AWE GM (Book 1)", "note": "Marquis walks 'into the office of the promotion's general manager' — never named.", "source": "Bk1:1368"},
    {"name": "Every brand owner/head (Kennedy, Combs, Vandal, Thorne, El Jefe, Shinobi, Stick-Up, Slade, etc.)",
     "note": "Owners/heads are NOT GMs. The books never call any of them General Manager. Lane 2's first pass listed them as 'GM candidates' — that was wrong and is removed. Only Cody and Hall Nighter are ever called GM in all 17 TXTs."}
  ],
  "rule": ("GM per show ONLY where the books name one — and the books name TWO GMs total. "
    "Show Runner / Manager / Executive Liaison are DIFFERENT jobs in the books' own words; do not map Manager = GM. "
    "Shows with a named GM: 1 of 9 (UNLOCKED — Cody). GMs still needed: 8 of 9 weeklies."),
  "showsWithNamedGM": "1 of 9",
  "tbdBrands": ["RISING", "IRONDOJO", "OCTAGON", "MAPLE", "SANDLOT", "LEGACY", "NETFED", "PROVING"],
  "tbdBrandsCount": 8,
  "vague": []
}

# ---------------------------------------------------------------- 4. rosters — era-pinned partials
R = {r["brand"]: r for r in d["rosters"]["brands"]}
def set_roster(brand, members, status, era=None, support=None):
    R[brand]["members"] = members
    R[brand]["status"] = status
    if era: R[brand]["era"] = era
    if support: R[brand]["supportStaff"] = support

set_roster("AWE",
    ["Edwin J. Kennedy (Owner/CEO)", "Marquis Whitacre / Bannon", "Atlas Vance", "Cassian Thorne",
     "Cain Elias", "Cody Callahan", "Zenith", "Cold Frost", "Grixf", "Machine Tiger", "Chainmail",
     "Tightrope", "Finxsse"],
    "PARTIAL — Bk3 company-status audit (Cast:58-70), NOT a weekly-show participant list. AWE has a weekly broadcast but the books never give it a name (Bk2:283).",
    era="Book 3 audit")
set_roster("JPCW",
    ["Stan \"Honey\" Combs (owner)", "Stick-Up", "Mr. Zero Point", "Masato Iida", "Hikaru Arashi",
     "Kenji Saito", "Kiko Tanaka", "Ryuji Tatsu", "The Finance Demon", "The Shaolin Shadow",
     "Finn \"The Priest\" Mac", "The Ghost of Lahore", "Astrid \"The Ice Maiden\"",
     "Heath (The London Broker)", "Captain Unity", "The Great White North"],
    "PARTIAL — Bk3 cast audit (Cast:75-90), the closest to complete in the books; still a company audit, not a weekly-show participant list. Shogunate roster is groups only.",
    era="Book 3 audit")
set_roster("NWC",
    ["Chainmail (Act I)", "Cult of Stick-Up (group, Act I)", "Finxsse (Act I)", "Cassian Thorne — Manager (Act I)",
     "Toxin (Pt 2)", "Vato (Pt 2)", "Big Cash (Pt 2)", "The Great Oni (Pt 2)", "Aaron Reiner (Pt 2)",
     "The Vandal (Pt 2; Show Runner Act I)"],
    "PARTIAL — era-pinned: Act I (Bk5 Ch.10) vs Pt 2 (Grand Prix Block B / Sephiroth). Full NWC roster never enumerated.",
    era="Book 5 Act I + Pt 2")
set_roster("STICKUP",
    ["The Hollow Points (group)", "The Fanatics (group)", "The Minotaur (Pablo)", "Shackle III", "Shackle IV"],
    "PARTIAL — Act I groups + 2 named (Shackle III/IV, Weekly Grind sacrifice match). No championship named.",
    era="Book 5 Act I")
set_roster("BANNON", [],
    "TBD — UNLOCKED roster NEVER enumerated (Bk4(1):304). GM Cody; Owner/Champion Bannon.",
    era="Book 4",
    support=["Tyneshia Hall (Anchor)", "Cain Elias (Director of Structural Integrity)"])
set_roster("BUC",
    ["Maime", "Mr. Zero Point", "Atlas Vance", "discarded refuse of the other shows (unnamed group)"],
    "PARTIAL — Bk5 Ch.10 Core Unlocked roster. Brand mapping UNRESOLVED (books: The Core; repo: BUC — owner call §5.2).",
    era="Book 5 Act I")
set_roster("LUCHA",
    ["Rey Fuego", "El Toro de Oro", "Sombra Negra", "El Jefe", "The Vandal (Mayan Title Belt holder)",
     "Vato", "Razor"],
    "PARTIAL — named luchadores across books; no roster list, no weekly, no GM. Mayan Title Belt is a Key, not a defended title (Bk6:961).",
    era="Books 1-6")
set_roster("SHINOBI", [],
    "GROUPS ONLY — Bk5 Ch.10: The 'Buffed' Elite; The Superstars. Zero individual names. No GM; championship unnamed (Champion: Shinobi).",
    era="Book 5 Act I")
set_roster("IRONDOJO",
    ["Edwin John Kennedy (leader/host)", "Chainmail (The Tank)", "Spike (Bash Brother)",
     "Hammer (Bash Brother)", "Krusha P (The Unstoppable Force)",
     "Machine Tiger 2.0 (open-challenge opponent)", "The Noise — Jager + techies/rebels (intrudes)"],
    "PARTIAL — post-Crash (Bk5 Ch.45, Bk5(1) only). No GM; no championship named.",
    era="Book 5 post-Crash")
set_roster("HOLLYWOOD",
    ["Jean (host)", "Pablo (host)", "Stick-Up (ousted challenger)", "loyal Hollow Points (group)",
     "Glamour Ghouls / cultists (group)"],
    "PARTIAL — post-Crash Vogue (Bk5 Ch.46, Bk5(1) only). Bk6 Hollywood: no weekly, no roster list, no GM.",
    era="Book 5 post-Crash + Book 6")
set_roster("PIT",
    ["Jack Slade (owner/Warden)", "Triple X", "Finxsse"],
    "PARTIAL — King of the Pit finals (Triple X vs Finxsse, Bk5 Pt2 Ch.58) + owner. Arena canon-only, not in web build.",
    era="Book 5")
for b in ("RISING", "MAPLE", "SANDLOT", "OCTAGON", "LEGACY", "NETFED", "PROVING"):
    set_roster(b, [], "TBD — ZERO book presence: no weekly, no GM, no roster in any book TXT. Arena-preset brand from the repo, not a book promotion.")

d["rosters"]["status"] = ("PARTIAL, era-pinned — Lane 1 TXT grep (rosters-from-books.md). Rosters FULLY named: 0 of 18 brands. "
    "Partial (≥1 named member): 10 brands (AWE, JPCW, NWC, STICKUP, BUC, LUCHA, IRONDOJO, HOLLYWOOD, PIT + BANNON support staff only). "
    "Groups-only: SHINOBI. Zero presence: 7 brands. A Universe roster must pick an era snapshot "
    "(Bk3 / Bk4 / Bk5-Act-I / Bk5-post-Crash / Bk5-pt2) — the books move people between shows.")
d["rosters"]["eraSnapshots"] = ["Bk3 (cast audit)", "Bk4 (UNLOCKED/CIPHER)", "Bk5 Act I (Weekly Grind Ch.10)",
    "Bk5 post-Crash (Ch.45-46, Bk5(1) only)", "Bk5 Pt 2 (Sanctuary/NWC war, Grand Prix)"]
d["rosters"]["eraNote"] = ("Same person on two/three rosters is a timeline move, not an error — e.g. Finxsse (AWE → NWC → Core/Resistance), "
    "Chainmail (AWE → NWC → Iron Directorate), Machine Tiger (AWE → JPCW Openweight → Level 99 '2.0' → Noise). "
    "See rosters-from-books.md §5.8. Do not merge eras into one roster without an owner call on the snapshot.")

# ---------------------------------------------------------------- 5. people — 30 new names from Lane 1
NEW_PEOPLE = [
    ("Tightrope", ["Agents of Chaos"], "AWE", "AWE Asset (Cast:69)"),
    ("Tyneshia Hall (Karma, Queen)", ["The Core", "The Resistance"], None, "UNLOCKED Anchor (Bk4(1):206); Resistance 'Queen' (Bk5(1):5498)"),
    ("Hikaru Arashi (The Storm)", ["JPCW"], None, "JPCW Cruiserweight Champion, Bk3 table (later replaced by Finn Mac, Ch.4)"),
    ("Kiko Tanaka", ["JPCW"], None, "JPCW Veteran (Cast:81); Police Faction, War Games (Bk4-pt2:1557)"),
    ("Ryuji Tatsu", ["JPCW"], None, "JPCW Veteran (Cast:82)"),
    ("The Silver Blade", ["JPCW"], None, "Challenges Iida for the Pure Championship (Bk5(1):1318)"),
    ("Shackle III", ["Stick-Up Cult"], None, "Weekly Grind sacrifice match vs Shackle IV (Bk5(1):1299-1306)"),
    ("Shackle IV (Tank)", ["Stick-Up Cult"], None, "Weekly Grind sacrifice match; War Games 'Unseen 10' as Tank (Bk4-pt2:1557)"),
    ("Toxin", ["NWC"], None, "NWC, Grand Prix Block B (Bk5-pt2:2744)"),
    ("Big Cash", ["NWC"], None, "NWC, Grand Prix Block B (Bk5-pt2:2744)"),
    ("The Great Oni", ["NWC"], None, "NWC, Grand Prix Block B (Bk5-pt2:2744)"),
    ("Aaron Reiner", ["NWC"], None, "NWC, Grand Prix Block B (Bk5-pt2:2744)"),
    ("Spike (Bash Brother)", ["Iron Directorate"], None, "Bash Brothers, Iron Directorate (Bk5(1):6794)"),
    ("Hammer (Bash Brother)", ["Iron Directorate"], None, "Bash Brothers, Iron Directorate (Bk5(1):6794)"),
    ("Jean (The Velveteen Nightmare)", ["The Gallery"], None, "Gallery co-host, Wednesday Night Vogue (Bk5(1):7365)"),
    ("Pablo (The Minotaur / The Golden Bull)", ["Stick-Up Cult", "The Masterpiece", "The Gallery", "Revolution"],
     None, "Slaughterhouse beast; Masterpiece gatekeeper; Gallery co-host; Revolution member"),
    ("Gorgon", ["Sanctuary", "The Coven"], None, "Grand Prix Block A (Bk5-pt2:2735); Coven Rumble #15"),
    ("Drake Vane", ["Revolution", "The Administration"], None, "Revolution (Bk5-pt2:1565); Administration"),
    ("Slump Jr.", ["Revolution", "The Administration"], None, "Revolution (Bk5-pt2:1565)"),
    ("Iron Tusk", ["The Resistance"], None, "Resistance, THE CRASH (Bk5(1):5498)"),
    ("Captain Silas", ["Police Faction"], None, "War Games final cull (Bk4-pt2:1557)"),
    ("Big Dawg Titus", ["Police Faction"], None, "War Games final cull (Bk4-pt2:1557)"),
    ("Magdalena (Kali)", ["The Masterpiece"], None, "Masterpiece Remnants, War Games (Bk4-pt2:1557)"),
    ('"Hardcore" Harry', ["War Games"], None, "War Games 'Unseen 10' (Bk4-pt2:1557)"),
    ("The Saint", ["Straight Shooters"], None, "Straight Shooters leader; other members never named (Bk5-pt2:5265)"),
    ("The Surrealist", ["The Masterpiece"], None, "Labyrinth gatekeeper (Bk4-pt2:38-44)"),
    ("The Radiant Child", ["The Masterpiece"], None, "Labyrinth gatekeeper (Bk4-pt2:38-44)"),
    ("The Starry Knight", ["The Masterpiece"], None, "Labyrinth gatekeeper (Bk4-pt2:38-44)"),
    ("The Tycoon", ["The Mainland"], None, "Slump's Cabinet (Bk6)"),
    ("The Guardian / Solari", ["AWE"], "AWE", "FLAG: Bk1:411 'Solari forms the Tag Team with The Guardian' — one person or two? Owner call (rosters-from-books.md §5.7). AWE Tag Champions with Marquis."),
]
have = {p["name"] for p in d["rosters"]["people"]}
for name, factions, home, note in NEW_PEOPLE:
    if name in have:
        continue
    p = {"factions": factions, "home": home, "name": name, "rosterAssignment": "TBD"}
    if note:
        p["note"] = note
    d["rosters"]["people"].append(p)
d["rosters"]["peopleCount"] = len(d["rosters"]["people"])
d["rosters"]["peopleNote"] = (f"{len(d['rosters']['people'])} distinct book-named people in hand after the Lane 1 TXT grep "
    "(56 from the summaries + 30 new). Every one has rosterAssignment TBD as a single-show assignment — "
    "multi-roster people are era moves, not errors; pick an era snapshot (see eraNote). "
    "Groups (Hollow Points, Fanatics, Cult of Stick-Up, Ninja Faction, etc.) are roster entries, not people.")

# ---------------------------------------------------------------- 6. championships
d["championships"] = {
  "mitbNote": "No MITB briefcase in the books (2K26 structure only — up to 2 per show stays a structure rule, not a book fact).",
  "namedTitles": [
    {"brand": "AWE", "citation": "Bk2:1848-1861; Bk1:2446-2473; Bk2:1928",
     "holdersInOrder": ["Bannon (original/undefeated, stripped by Kennedy & Combs)", "Zenith (Bk1)",
        "Cain Elias / The Executioner (installed Bk2)", "Bannon (regains in TLC Scaffold Match atop the Tower of Babel, Bk2)"],
     "title": "AWE World Heavyweight Championship"},
    {"brand": "AWE", "citation": "Bk1:133,411,1327",
     "flag": "Solari vs Guardian — one person or two? (rosters-from-books.md §5.7)",
     "holdersInOrder": ["Marquis + The Guardian (also called Solari)"],
     "title": "AWE Tag Team Championship (name never given beyond 'Tag Team Championship')"},
    {"brand": "JPCW", "citation": "Bk3:52,67", "holdersInOrder": ["Kenji Saito (beaten Ch.1)", "Cain Elias (Bk3)"],
     "title": "JPCW World Championship"},
    {"brand": "JPCW", "citation": "Bk3:68,128", "holdersInOrder": ["The Great White North (won vacant title vs Cold Frost vs Sombra Negra)"],
     "title": "JPCW Intercontinental Championship"},
    {"brand": "JPCW", "citation": "Bk3:69,130,205,223,243",
     "flag": "In-book revision (rosters-from-books.md §5.1): table says Iida, Ch.4 installs Machine Tiger. Universe needs BOTH states.",
     "holdersInOrder": ["Masato Iida (Bk3 table)", "Machine Tiger (installed Ch.4 — later wins)"],
     "title": "JPCW Openweight Championship"},
    {"brand": "JPCW", "citation": "Bk3:70", "holdersInOrder": ["Captain Unity"], "title": "JPCW TV Championship"},
    {"brand": "JPCW", "citation": "Bk3:71,206,225,244,321",
     "flag": "In-book revision (§5.1): table says Arashi, Ch.4 installs Finn Mac. Universe needs BOTH states.",
     "holdersInOrder": ["Hikaru Arashi (Bk3 table)", "Finn Mac (installed Ch.4 — later wins)"],
     "title": "JPCW Cruiserweight Championship"},
    {"brand": "JPCW", "citation": "Bk3:72,191",
     "holdersInOrder": ["The Shaolin Shadow & The Ghost of Lahore (retained vs Arashi & Saito)"],
     "title": "JPCW Tag Team Championships"},
    {"brand": "JPCW", "citation": "Bk3:73,129", "holdersInOrder": ["Astrid (beat Lady Rhiannon)"],
     "title": "JPCW Women's Championship"},
    {"brand": "JPCW", "citation": "Bk5(1):6669,6807",
     "holdersInOrder": ["Emperor Saito (Kenji Saito, Bk5)"],
     "note": "JPCW World Title renamed under the Dynasty.",
     "title": "Unified Title"},
    {"brand": "JPCW", "citation": "Bk5(1):1318",
     "holdersInOrder": ["Masato Iida (defends vs The Silver Blade)"],
     "title": "Pure Championship"},
    {"brand": "BANNON", "citation": "Bk5-pt2:2733-2734",
     "holdersInOrder": ["Bannon"],
     "note": "Sephiroth Grand Prix determines the #1 contender (finals winner faces Bannon on Christmas Day).",
     "title": "Bannon's Crown (Championship)"}
  ],
  "noTitlesNamedFor": ["NWC", "Slaughterhouse / Stick-Up", "The Core (UNLOCKED)", "Iron Directorate",
    "The Gallery / Vogue", "Hollywood", "Lucha (as a defended title)", "RISING", "MAPLE", "SANDLOT",
    "OCTAGON", "LEGACY", "NETFED", "PROVING"],
  "notTitles": [
    {"brand": "SHINOBI", "citation": "Bk5(1):1326", "note": "Level 99 championship — holder Shinobi, title name NEVER given.",
     "title": "Level 99 championship (unnamed)"},
    {"brand": "LUCHA", "citation": "Bk6:330,721,961",
     "note": "'The Belt is not a title. It is a Key.' — magical key, not a defended championship.",
     "title": "Mayan Title Belt"},
    {"brand": "JPCW", "citation": "Bk4(1):47",
     "note": "Presented by Saito on CIPHER — a cup/trophy, NOT confirmed as a defended title.",
     "title": "Pure Wrestling Cup"}
  ],
  "titlesNamedCount": 12
}

# ---------------------------------------------------------------- 7. counts
d["counts"].update({
  "weeklyShowsWiredDetails": 9, "weeklyShowsTbd": 10, "showsTotal": 40,
  "gmsConfirmed": 2, "gmCandidates": 0, "gmVague": 0, "gmTbdBrands": 8,
  "showsWithNamedGM": 1,
  "rostersWired": 0, "rostersPartial": 10, "rostersGroupsOnly": 1, "rostersTbd": 7,
  "peopleNamed": len(d["rosters"]["people"]), "peopleAssigned": 0,
  "championshipsNamed": 12,
})

# ---------------------------------------------------------------- 8. gaps — revise with Lane 1 findings
d["gaps"] = [
  "Weekly show names for 10 brands under the repo mapping (9 if BANNON takes UNLOCKED — owner call §5.2): AWE, LUCHA, RISING, MAPLE, SANDLOT, OCTAGON, LEGACY, NETFED, PROVING (+ BANNON, mapping-dependent). AWE has a weekly broadcast with NO name (Bk2:283).",
  "GMs for 8 of 9 named weeklies (only UNLOCKED has one — Cody). A second GM exists (Hall Nighter, Island booking) with no weekly show. Managers/Show Runners are NOT GMs.",
  "Complete rosters for all 18 brands (0 fully named today). Best: JPCW Bk3 audit (16 named, company audit not show list); NWC/Slaughterhouse/Core Unlocked partial and era-pinned. Era snapshot must be picked (Bk3 / Bk4 / Bk5-Act-I / Bk5-post-Crash / Bk5-pt2).",
  "Championships for 11+ brands/shows with no named title (NWC, Slaughterhouse, Core, Iron, Vogue/Gallery, Hollywood, Lucha as a defended title, all 7 zero-presence brands).",
  "Canon calls (rosters-from-books.md §5): BUC-vs-BANNON Sunday mapping (§5.2); UNLOCKED's day — Wednesday premiere vs one Friday line (§5.4); NWC Covenant-vs-Cult (§5.6); Solari-vs-Guardian (§5.7); era-pinning for every multi-roster person (§5.8).",
  "Book 7 EXISTS (Off_The_Top_Rope_Book_7__The_God_Within__Act_3_5___New_Game_Plus_.txt, 259 lines) but names NO shows, GMs, rosters, or champions — GAP: everything for Book 7.",
  "162 of 167 UNI_Action names — not in hand; read assets/modes/wwe2k26-modes-registry.json, do not invent.",
  "25 of 29 decoded 2K26 Universe show names — not in hand; read assets/modes/wwe2k26-universe-data.json, do not invent.",
  "10 of 30 MyGM table names — not in hand.",
  "MyGM budget/currency values — none in hand; brick refuses to invent.",
  "MyGM star names (479 stars counted, 0 names in hand), Power Card values (0 wired), Dramas table values (358 KB file inventoried, values not decoded in hand).",
  "40 team names — decoded in Tier 0 JSON, 0 names in hand in this lane.",
  "Life in Limbo Match rules + Tag Match of Isolation rules (owner question #1); Zero Point's death (owner question #2); 4-vs-7 gatekeepers (owner question #3); Tower identity (owner question #4); War Games team split/win condition (owner question #5).",
  "19-field .showprofile schema order UNVERIFIED against the repo parser BANNON_CREATE_SHOW_2K26.",
  "Tier 0 wiring gap (repo-wide): BANNON_2K26_TIER0 is in NONE of the three append scripts and Tier 0 JSON dirs are in neither deploy list — running the append as written still would not append TIER0. See bannon-missing-tier0-sdb.md §4/§6.",
  "Merge gap (repo-wide): nothing from the 2K26 pull is merged into muse/web-upgrade; PRs #169/#170/#174/#178/#188/#196/#186 open at last check. These bricks are workspace drafts, not PRs.",
  "Live play is 1v1 only — multi-man chapters (Triple Threat, War Games, gauntlets) are sim-first until the live multi-man engine lands.",
  "React ShowCreator.tsx (6 sections) vs in-engine BANNON_CREATE_SHOW_2K26 (9 sections) still unmerged — two show creators.",
  "The 6 canon companies' names/palettes are still pending (docs/ARENA_MAP_WWE.md) — no show can be branded for them.",
  "No MITB briefcase, no divisions, no power rankings in the books (2K26 structures, not book facts — nothing to cite).",
]

d["sources"].append(
  "~/workspace/bannon-universe-gm-rosters-shows/rosters-from-books.md (Lane 1, TXT grep over 17 TXTs / 41,404 lines, 2026-11-22 — "
  "9 weeklies, 2 named GMs, era-pinned partial rosters, 12 named championships, Book 7 exists with nothing named). "
  "Lane 1 landed DURING Lane 2 (00:15); this registry was patched to it by apply_lane1.py — Lane 2's first-pass "
  "'10 GM candidates' (owners as GMs) was WRONG and is removed.")

with open(PATH, "w") as f:
    json.dump(d, f, indent=2, ensure_ascii=False)
    f.write("\n")
print("patched:", PATH)
print("weeklies:", len(d["weeklyShows"]), "| people:", len(d["rosters"]["people"]),
      "| shows total:", d["counts"]["showsTotal"], "| GMs confirmed:", d["counts"]["gmsConfirmed"])
