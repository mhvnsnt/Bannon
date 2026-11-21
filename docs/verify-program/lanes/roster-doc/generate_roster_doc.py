#!/usr/bin/env python3
"""Generate canon/pulled_in_roster.md for the Bannon repo from the two
verified source docs. Parses both sources, cross-checks, writes the doc,
then re-parses the generated doc to verify counts and exact v2 names.

Sources:
  ~/workspace/bannon-verify-and-complete/CANON_NAMES_SUGGESTIONS.md
  ~/workspace/bannon-verify-and-complete/BOOK_MATCHES.md
"""
import re
import sys

WS = "/home/hatch/workspace/bannon-verify-and-complete"
CANON = f"{WS}/CANON_NAMES_SUGGESTIONS.md"
MATCHES = f"{WS}/BOOK_MATCHES.md"
OUT = f"{WS}/lanes/roster-doc/pulled_in_roster.md"

# --- Parse CANON_NAMES_SUGGESTIONS.md -------------------------------------
canon = {}  # n -> (identity, v2_name, note)
with open(CANON, encoding="utf-8") as f:
    text = f.read()

entry_re = re.compile(r"^### (\d+)\. (.+)$", re.M)
headings = list(entry_re.finditer(text))
assert len(headings) == 481, f"expected 481 canon entries, found {len(headings)}"
for i, m in enumerate(headings):
    n = int(m.group(1))
    identity = m.group(2).strip()
    start = m.end()
    end = headings[i + 1].start() if i + 1 < len(headings) else len(text)
    block = text[start:end]
    canon_line = re.search(r"^- \*\*Canon name \([^)]*\):\*\* (.+)$",
                           block, re.M)
    sugg_line = re.search(r"^- \*\*Suggested canon name:\*\* (.+)$",
                          block, re.M)
    if canon_line:
        name = canon_line.group(1).strip()
    elif sugg_line:
        name = sugg_line.group(1).strip()
    else:
        raise SystemExit(f"no canon-name line for entry {n}")
    canon[n] = (identity, name)

assert sorted(canon) == list(range(1, 482)), "canon entry numbers not 1-481"
names = [v[1] for v in canon.values()]
assert len(set(names)) == 481, "v2 names are not all unique"

# --- Parse BOOK_MATCHES.md --------------------------------------------------
matches = {}  # n -> (book_character, starred)
with open(MATCHES, encoding="utf-8") as f:
    mtext = f.read()

mheadings = list(entry_re.finditer(mtext))
assert len(mheadings) == 55, f"expected 55 match entries, found {len(mheadings)}"
for i, m in enumerate(mheadings):
    n = int(m.group(1))
    start = m.end()
    end = mheadings[i + 1].start() if i + 1 < len(mheadings) else len(mtext)
    block = mtext[start:end]
    line = re.search(r"^- \*\*Proposed book character:\*\* (.+)$", block, re.M)
    if not line:
        raise SystemExit(f"no proposed-character line for match entry {n}")
    char = line.group(1).strip()
    if char.startswith("NONE"):
        continue  # rejected match (#9, #15) — stays fallback
    starred = char.endswith("★")
    if starred:
        char = char[:-1].rstrip()
    matches[n] = (char, starred)

assert len(matches) == 53, f"expected 53 approved matches, found {len(matches)}"
assert set(matches) <= set(canon), "a matched number is outside 1-481"
starred_count = sum(1 for _, s in matches.values() if s)
print(f"parsed: 481 canon entries, 53 approved matches, "
      f"{starred_count} starred, {481 - len(matches)} fallback")

# --- Inline notes (facts from the sources only) ----------------------------
notes = {
    7: "v2 name APPROVED by Mars 2026-11-19",
    9: "book match REJECTED by Mars 2026-11-19 — \"Big Dawg\" Titus is Titus "
       "O'Neil (real-person-based, never matchable); re-match audit found no "
       "genuine fit, so he keeps Emmett Redwood",
    11: "v2 name APPROVED by Mars 2026-11-19",
    12: "Mars's morning pick, pending his ruling",
    13: "Mars's morning pick, pending his ruling",
    15: "book match REJECTED by Mars 2026-11-19 — Sombra Negra is Damian "
         "Priest (real-person-based, never matchable); re-match audit found no "
         "genuine fit, so he keeps Ronin Sato. Duplicate of #170 (same person)",
    170: "duplicate of #15 Kendo Ka Shin (same person — katakana vs English "
         "name); merge/rename pending Mars",
    214: "v2 name LIKED by Mars 2026-11-19 — \"about the best one\"",
}

# --- Build the doc ----------------------------------------------------------
lines = []
lines.append("# Pulled-In Roster — all 481 wrestlers")
lines.append("")
lines.append("**The pulled-in cohort, in canon-list order (1–481).** These are the "
             "wrestlers pulled into Bannon from the other games (No Mercy / VPW2 / "
             "KoC2). Each one either becomes an Off the Top Rope book character "
             "or keeps a suggested canon name as a fallback.")
lines.append("")
lines.append("## The split — 53 book-matched, 428 fallback")
lines.append("")
lines.append("- **53 BOOK-MATCHED.** Approved by Mars 2026-11-19 and wired in "
             "PR #122 (`canon/book_identity_assignments.md` — that file is the "
             "authority on the matches; this doc lists them for the full-roster "
             "picture). Each matched entry below also records its v2 suggested "
             "name as the fallback it would have carried if not matched.")
lines.append("- **428 FALLBACK.** These wrestlers keep their v2 suggested canon "
             "names as fallbacks, per Mars's ruling 2026-11-19 (~16:51) — he "
             "decides later whether each one keeps its name. That 428 is the "
             "426 never matched plus #9 Akira Taue and #15 Kendo Ka Shin, whose "
             "matches were rejected (see below).")
lines.append("- **★ = developed book character.** A ★ match assigns a wrestler to "
             "a book character who already has a real story role (title programs, "
             "recurring appearances, a real name). Unflagged matches are to thin "
             "filler characters (one-line gimmick, walk-on at most, or name-only "
             "Archive Class).")
lines.append("")
lines.append("## The two rejected matches")
lines.append("")
lines.append("- **#9 Akira Taue → Emmett Redwood.** The proposed match to "
             "\"Big Dawg\" Titus was rejected by Mars 2026-11-19: Titus is Titus "
             "O'Neil, based on a real person, not a filler character. A re-match "
             "audit checked Taue against the three verified fillers still "
             "unmatched (Agent Canuck, Astrid \"The Ice Maiden\", Lady Rhiannon) "
             "and found no genuine fit for a 192 cm / 122 kg power enforcer. "
             "Taue keeps Emmett Redwood unless Mars assigns him a book "
             "character another way.")
lines.append("- **#15 Kendo Ka Shin → Ronin Sato.** The proposed match to Sombra "
             "Negra was rejected by Mars 2026-11-19: Sombra Negra is Damian "
             "Priest, based on a real person, not a filler character. The "
             "re-match audit found no genuine fit in the verified-filler pool — "
             "closest was Agent Canuck on submission style only, but Canuck is a "
             "witty stand-up-comedian rebel with no mask, the opposite of Ka "
             "Shin's dark, heelish, deceptive masked style, so it was not "
             "proposed. Ka Shin keeps Ronin Sato unless Mars assigns him a book "
             "character another way.")
lines.append("")
lines.append("Both Titus and Sombra Negra are confirmed real-person-based and "
             "never matchable.")
lines.append("")
lines.append("## The #170 / #15 duplicate")
lines.append("")
lines.append("**#170 ケンドー・カシン is the same person as #15 Kendo Ka Shin** "
             "(katakana vs English name — the canon list's dedup missed it). "
             "No book match was proposed for #170. Whether the two entries get "
             "merged or one gets renamed is pending Mars.")
lines.append("")
lines.append("## Fillers still unmatched")
lines.append("")
lines.append("Three verified filler book characters have no match and are "
             "available for future pulls (2K, Fire Pro, etc.): **Agent Canuck**, "
             "**Astrid \"The Ice Maiden\"** (female), **Lady Rhiannon** (female).")
lines.append("")
lines.append("Three more are **uncertain, pending Mars's ruling** on whether they "
             "are based on real people — do not match anyone to them until he "
             "rules: **Finn \"The Priest\" Mac** (\"Finn\" + Irish echoes Finn "
             "Bálor; \"The Priest\" echoes Damian Priest), **The Celtic Fury** "
             "(\"Celtic Fury\" echoes Sheamus's \"Celtic Warrior\"; \"Braveheart "
             "Bomb\" finisher references William Wallace), **Zenith** (finisher is "
             "a Modified Emerald Flowsion — Misawa's signature move). If Mars "
             "clears any of them as original, they rejoin the filler pool for "
             "future pulls.")
lines.append("")
lines.append("## Standing canon commitment — bios, numerology, astrology")
lines.append("")
lines.append("Each of the 428 game-only characters (the Numbered / On-Engine "
             "group) gets a **bio + numerology + astrology built from its real "
             "counterpart's birth data**. Those fields are NOT filled in here — "
             "no bios, birth data, numerology, or astrology were invented for "
             "this doc. A follow-up program fills them in from the real "
             "counterparts' birth data. This doc records the commitment only.")
lines.append("")
lines.append("## Roster")
lines.append("")
lines.append("Format: entry # · original pulled-in identity · status. "
             "BOOK-MATCHED entries give the book character (★ where developed) "
             "and the v2 suggested name as fallback. FALLBACK entries give the "
             "v2 suggested canon name.")
lines.append("")

sections = [(1, 25, "Section 1 — The Hidden 25 (entries 1–25)"),
            (26, 132, "Section 2 — VPW2 remainder (entries 26–132)"),
            (133, 481, "Section 3 — KoC2 new faces (entries 133–481)")]
for lo, hi, title in sections:
    lines.append(f"### {title}")
    lines.append("")
    for n in range(lo, hi + 1):
        identity, v2 = canon[n]
        if n in matches:
            char, starred = matches[n]
            star = " ★" if starred else ""
            entry = (f"**{n}. {identity}** — BOOK-MATCHED → {char}{star} "
                     f"(fallback: {v2})")
        else:
            entry = f"**{n}. {identity}** — FALLBACK → {v2}"
        if n in notes:
            entry += f" — *{notes[n]}*"
        lines.append(f"- {entry}")
    lines.append("")

doc = "\n".join(lines)
with open(OUT, "w", encoding="utf-8") as f:
    f.write(doc)
print(f"wrote {OUT} ({len(doc)} bytes, {len(lines)} lines)")

# --- Verify the generated doc by re-parsing it ------------------------------
with open(OUT, encoding="utf-8") as f:
    gen = f.read()

gen_entries = re.findall(r"^- \*\*(\d+)\. (.+?)\*\* — (BOOK-MATCHED|FALLBACK) → (.+)$",
                         gen, re.M)
assert len(gen_entries) == 481, f"generated doc has {len(gen_entries)} entries, not 481"
seen = set()
bm = fb = 0
for n_s, ident, status, rest in gen_entries:
    n = int(n_s)
    assert n not in seen, f"duplicate entry {n} in generated doc"
    seen.add(n)
    src_ident, src_v2 = canon[n]
    assert ident == src_ident, f"#{n} identity mismatch: {ident!r} vs {src_ident!r}"
    if status == "BOOK-MATCHED":
        bm += 1
        m = re.match(r"^(.*?)( ★)? \(fallback: (.+)\)$", rest)
        assert m, f"#{n} bad book-matched format: {rest!r}"
        char, star, fb_name = m.group(1), m.group(2), m.group(3)
        exp_char, exp_star = matches[n]
        assert char == exp_char, f"#{n} book character mismatch: {char!r} vs {exp_char!r}"
        assert bool(star) == exp_star, f"#{n} star flag mismatch"
        assert fb_name == src_v2, f"#{n} fallback name mismatch: {fb_name!r} vs {src_v2!r}"
    else:
        fb += 1
        # rest may carry a trailing " — *note*"; strip it before comparing
        name = re.sub(r" — \*.*\*$", "", rest)
        assert name == src_v2, f"#{n} fallback name mismatch: {name!r} vs {src_v2!r}"
assert seen == set(range(1, 482)), "generated doc entries are not 1-481"
assert bm == 53 and fb == 428, f"counts wrong: {bm} matched, {fb} fallback"
print(f"VERIFIED: 481 entries, {bm} book-matched, {fb} fallback, "
      f"all identities and v2 names exact")
