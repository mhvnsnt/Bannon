#!/usr/bin/env python3
"""Generate side-by-side.md from side-by-side.json."""
import json
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent

d = json.load(open(ROOT / 'side-by-side.json'))
W = d['wrestlers']
S = d['summary']

L = []


def w(s=''):
    L.append(s)


w('# VPW2 <-> KoC2: Move-by-Move Side-by-Side')
w('')
w('**47 wrestlers appear in both Virtual Pro Wrestling 2 (N64, 2000) and '
  'King of Colosseum II (PS2, 2004). This is the move-by-move comparison.**')
w('')
w('Built 2026-11-20 from pre-decoded sources (no from-scratch decoding):')
w('')
w('- **VPW2 side:** the W2 lane\'s ROM-verified bitstream decode of all 98 '
  'VPW2 movesets (`decoded_movesets.json`, 14,118 moves), re-labeled by slot '
  'from the ROM\'s own name file 0x006C — the decoded file\'s attached names '
  'are wrong for slots 11+ (fictional nobodies instead of the NJPW stars), '
  'but the movesets are keyed by slot, so the re-map is exact.')
w('- **KoC2 side:** kactusken\'s `rosterdb.py` (MIT, from '
  '`King-of-Colosseum-II-English`) run against our KoC2 extraction — full '
  '285-slot moveset per wrestler, resolved to English move names. '
  'Variant 0 (default version) is compared; variant differences are noted.')
w('')
w('## How matching works')
w('')
w('Two tiers. **Exact** = same name after normalizing case/punctuation '
  '(plus a tiny alias table: STF variants, KoC2\'s "German" = German Suplex). '
  '**Family** = same distinctive move core after stripping generic modifiers '
  '— e.g. VPW2 "German Suplex" vs KoC2 "German Suplex Hold", VPW2 "Powerbomb '
  'Pin" vs KoC2 "Powerbomb". Variant-level differences are NOT matched: '
  'Fujiwara Armbar vs Armbar, Tiger Suplex vs Suplex, Hijack Piledriver vs '
  'Piledriver stay separate, because they are different moves.')
w('')
w('Counts exclude system entries: VPW2 slot labels ("Front Special Grapple"), '
  'pure-number placeholders, pure taunts, and empty slots (3,353 of the '
  '14,118 decoded VPW2 moves have mod_value 0 and no animation — they are '
  'unassigned slots, not missing names). Another 193 VPW2 moves are real '
  'assigned moves with animations but no name in any label source (14 '
  'distinct anims, menu items 55/68 — strike/counter slots); they are '
  'counted as unnamed_real per wrestler and excluded from matching. KoC2 '
  'taunt/intro slots and system actions (Do Nothing, Cover, Get Up, Guard, '
  'Tie-Up, Stalemate, Break Clutch) are likewise excluded.')
w('')
w('## Headline findings')
w('')
w(f'- **44 of the 47** have full movesets in both games and are compared '
  f'below. **3 have no KoC2 moveset at all** (see below).')
w(f'- Across the 44: **{S["total_shared"]} shared moves** '
  f'({S["total_shared_exact"]} exact-name + {S["total_shared_family"]} '
  f'same-move-different-name), **{S["total_vpw2_only_move_instances"]} '
  f'VPW2-only** and **{S["total_koc2_only_move_instances"]} KoC2-only** '
  f'move instances. Average **{S["avg_shared_per_wrestler"]} shared moves '
  f'per wrestler**.')
w('- The two games genuinely assign different movesets: same wrestler, '
  'different era, different engine, different move library (VPW2 ~2,543 '
  'moves; KoC2 3,022). Finishers mostly carry over in spirit but are often '
  'named/assigned differently.')
w('- **KoC2 versions are not just cosmetic:** 24 of the 44 have alternate '
  'versions with DIFFERENT movesets from the default (e.g. Chono\'s '
  'Natsuotoko version, Sasaki\'s 4 versions). Only the default version is '
  'compared here; the per-wrestler sections note how many versions differ.')
w('- **VPW2 finishers are not in the moveset files.** Chono\'s STF, Misawa\'s '
  'Emerald Flowsion, and Mutoh\'s Shining Wizard do not appear as named '
  'moves in their VPW2 decoded movesets — 42 of 44 KoC2 finishers are '
  'absent from the VPW2 named sets. The designated finisher almost certainly '
  'lives in the per-wrestler params data (fields f37–f40 are 12-bit '
  'move-index-like values, ranges to 2819), which is decoded as raw fields '
  'but not yet mapped to move names. That mapping is the remaining RE item. '
  'VPW2 "special grapple" moves below are the closest available proxy.')
w('')
w('## The 3 without a KoC2 moveset')
w('')
w('**Masakatsu Funaki, Minoru Suzuki, and Yoshiki Takahashi** have VPW2 '
  'movesets but NO KoC2 moveset. They are Pancrase fighters, and the whole '
  'Pancrase roster was cut late in KoC2\'s development — their names survive '
  'only as staff entries (flagged non-wrestler in file 02010) and as Edit '
  'parts (heads, shirts) behind an unlock flag that the game never sets. '
  'Documented in kactusken\'s `docs/HIDDEN_CONTENT.md` ("No wrestler record '
  'belongs to Pancrase: its roster was removed and its parts left behind '
  'flag 2"). Their VPW2 moves are listed in `side-by-side.json`; there is '
  'nothing on the KoC2 side to compare.')
w('')
w('## Summary table')
w('')
w('| Wrestler | VPW2 moves | KoC2 moves | Shared | % of VPW2 | % of KoC2 | KoC2 finisher |')
w('|---|---|---|---|---|---|---|')
for x in W:
    if 'comparison' not in x:
        continue
    c = x['comparison']
    w(f"| {x['name']} | {x['vpw2']['moves_named_distinct']} | "
      f"{x['koc2']['moves_distinct']} | {c['shared_total_count']} "
      f"({c['shared_exact_count']} exact + {c['shared_family_count']} family) | "
      f"{c['shared_pct_of_vpw2']}% | {c['shared_pct_of_koc2']}% | "
      f"{x['koc2']['finisher'] or '—'} |")
w('')
w('---')
w('')
w('## Per-wrestler comparison')
w('')

for x in W:
    w(f"### {x['name']}")
    w('')
    v = x.get('vpw2')
    k = x.get('koc2')
    if v:
        w(f"- **VPW2** (slot {v['slot']}, {v['style']} style): "
          f"{v['moves_named_distinct']} distinct named moves "
          f"({v['moves_total']} slots, {v['moves_unnamed']} empty, "
          f"{v['moves_unnamed_real']} real-but-unnamed, "
          f"{v['moves_dropped_system']} system + "
          f"{v['moves_dropped_taunts']} taunts dropped).")
        if v['special_grapple_moves']:
            w(f"  - Special-grapple moves: {', '.join(v['special_grapple_moves'])}")
    if k:
        var_note = ''
        if k['variants_with_different_moveset']:
            var_note = (f" ({k['variants_with_different_moveset']} of "
                        f"{k['variant_count'] - 1} alternate versions have a "
                        f"different moveset)")
        w(f"- **KoC2** ({k['promotion']}, {k['variant_count']} versions"
          f"{var_note}): {k['moves_distinct']} distinct moves from "
          f"{k['moves_slots']} slots.")
        w(f"  - Finisher: **{k['finisher'] or '—'}**; signatures: "
          f"{', '.join(s for s in k['signatures'] if s) or '—'}")
    else:
        w(f"- **KoC2:** no moveset — {x.get('koc2_note', '')}")
    c = x.get('comparison')
    if c:
        w(f"- **Shared: {c['shared_total_count']}** "
          f"({c['shared_exact_count']} exact, {c['shared_family_count']} "
          f"family) — {c['shared_pct_of_vpw2']}% of his VPW2 moves, "
          f"{c['shared_pct_of_koc2']}% of his KoC2 moves.")
        if c['shared_exact']:
            w(f"  - Same name in both: {', '.join(c['shared_exact'])}")
        if c['shared_family']:
            pairs = '; '.join(f"{a} = {b}" for a, b in c['shared_family'])
            w(f"  - Same move, different name (VPW2 = KoC2): {pairs}")
        w(f"- **Only in VPW2 ({c['vpw2_only_count']}):** "
          f"{', '.join(c['vpw2_only'])}")
        w(f"- **Only in KoC2 ({c['koc2_only_count']}):** "
          f"{', '.join(c['koc2_only'])}")
    w('')

w('---')
w('')
w('## Sources & method notes')
w('')
w('- VPW2 movesets: `bannon-verify-and-complete/lanes/w2-jp-re/work/'
  'decoded_movesets.json` (W2 lane, ROM-verified bitstream decode; '
  'decoder `vpw2_moveset.py`, encoder 0x80005578 / decoder 0x8000632C). '
  'True roster by slot: the VPW2 ROM\'s file 0x006C (verified against the '
  'hidden25 slot mapping). Slot map saved at `work/vpw2-006c-slotmap.json`.')
w('- KoC2 movesets: `kactusken/King-of-Colosseum-II-English` (MIT), '
  '`tools/rosterdb.py --json`, run against the Lane-E KoC2 extraction '
  '(symlink tree at `work/kc2-extracted/`). Full model at '
  '`work/koc2-rosterdb.json` (155 wrestlers, 441 costumes, 285 slots each).')
w('- Build script: `work/build_side_by_side.py`; this doc generated by '
  '`work/build_md.py`. Machine-readable version: `side-by-side.json`.')
w('- KoC2 hunter findings (see `sources/koc2/SOURCES.md`): Jerrold\'s '
  'GameFAQs FAQ recovered via Wayback; maikeru\'s Move List v0.70 has '
  'per-move owner annotations; no public per-move damage table exists; '
  'MVS motion data has no public format doc anywhere.')
w('')
w('## Remaining gaps')
w('')
w('1. **VPW2 finishers** — the designated finisher per wrestler lives in '
  'the params data (`decoded_params.json`, fields f37–f40 look like '
  '12-bit move indices, ranges to 2819), not yet mapped to move names. '
  'Needs the master move list + field semantics (VPW64 Recompiled / a '
  'VPW2 editor doc may name these fields).')
w('2. **193 real-but-unnamed VPW2 moves** (14 distinct anims, menu items '
  '55/68 — strike/counter slots; 93 instances belong to the 47). Not in '
  'VPWStudio\'s anim labels (0/14 file IDs resolve) and not explained in '
  'the Monero format doc. Leads: the AKI key file 0280 in the VPW2 decomp, '
  'or a menu-item→FAQ-category map against snesmaster40\'s 2,122-move list.')
w('3. **KoC2 variant movesets** — only variant 0 is compared. 24 of the 44 '
  'have variants with different movesets; a version-by-version comparison '
  'is a follow-up.')
w('4. **Per-move damage** — no public KoC2 per-move damage table exists; '
  'damage appears driven by wrestler offense/defense parameters + '
  'finisher/signature status. VPW2 decoded moves DO carry damage values '
  '(in `decoded_movesets.json`); a damage comparison is possible on the '
  'VPW2 side only.')
w('5. **Motion data** — KoC2 MVS motion (16,660 files) has no public format '
  'doc; a move-by-move ANIMATION comparison (not just names) needs '
  'original RE.')
w('')

(ROOT / 'side-by-side.md').write_text('\n'.join(L))
print('wrote side-by-side.md,', len(L), 'lines,',
      (ROOT / 'side-by-side.md').stat().st_size, 'bytes')
