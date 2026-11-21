# STEAM RUNBOOK ADDENDUM — Neckbreaker (no build anywhere) + Ultra Violence (no files)

Date: 2026-11-19. Lane C. Updated 2026-11-19 (W5): the ownership gate below is
superseded by Mars's generalized sourcing rule — see "The rule, in one line".
Paste-ready extension for `docs/STEAM-DOWNLOAD-RUNBOOK.md` (which lives on branch
`wwe2k-wireup`, not on main — this addendum is a separate file so the coordinator
can fold it in without an add/add conflict).

## The rule, in one line

**Sourcing rule (Mars, 2026-11-19 — supersedes the old ownership gate): get every
game's files from wherever they can be gotten — Steam, archive.org, modding
communities, repacks, file-sharing, anywhere. Don't ask, don't wait, never
purchase-gated as the fallback. The old "download ONLY if it has released AND Mars
owns it / Do NOT buy it" gate no longer applies to anything.**

**Current fact (unchanged): there is NOTHING to get for either game by ANY route
right now, so this addendum is WATCH ONLY — do not chase either game.** Neckbreaker
has no released build anywhere (Steam app 3083730, TBA, no build ever uploaded —
page fetched 2026-11-19, see `VERIFICATION_2026-11-19.md`). Ultra Violence has no
build at all (indefinite hold, no store page, no demo). When/if a Neckbreaker build
surfaces anywhere — Steam release, dev demo, modding-community copy, archive.org,
repack, file-sharing — pull it from wherever it can be gotten, per the rule above.
Same for Ultra Violence if Gackdaw ever revives it (watch @UVWPRO). Until then,
re-check the store page when the runbook is re-run and move on.

## Insertion 1 — §0 verdict table (add a row + a note)

```markdown
| Neckbreaker: Visceral Pro Wrestling | 3083730 | TBA (unreleased) | — |
```

Under the table, add:

```markdown
**Neckbreaker is CONDITIONAL, not queued.** It is unreleased (TBA on Steam as of
2026-11-19) and no build exists anywhere by any route. Do not attempt it in the
first batch. When the downloads start, re-check the store page: if a build has
surfaced anywhere — Steam release, demo, modding-community copy, archive.org,
repack, file-sharing — pull it from wherever it can be gotten (Mars's generalized
sourcing rule: never purchase-gated as the fallback). If no build exists anywhere,
skip it and move on.
```

## Insertion 2 — §2.3 app ID table (add a row)

```markdown
| Neckbreaker: Visceral Pro Wrestling | 3083730 | **Unreleased (TBA)** | — | Unknown (indie, expect small) |
```

## Insertion 3 — §3.2 commands (add a block after the Fire Pro command)

```bash
# --- Neckbreaker: Visceral Pro Wrestling (CONDITIONAL — see §0) ---
# Only if a build EXISTS somewhere. Steam is one route (the command below); per
# Mars's generalized sourcing rule, any other route (archive.org, modding
# communities, repacks, file-sharing) is equally good. Re-check before running
# this; as of 2026-11-19 it is TBA with no build anywhere.
./DepotDownloader -app 3083730 -os windows -osarch 64 -username "$U" \
  -dir /data/steam/neckbreaker
```

And in §3.4's path layout, add:

```markdown
├── neckbreaker/        # -app 3083730 (CONDITIONAL — only if a build exists anywhere)
```

## Insertion 4 — §2 library check (extend the filter)

The §2.1 Python filter matches `'wwe'`, `'wrestling'`, `'fire pro'`. Neckbreaker's
store name contains none of those words — it is "Neckbreaker: Visceral Pro Wrestling",
so `'wrestling'` DOES match it. No filter change needed, but the person running §2
should look for app **3083730** explicitly in the output and record whether a build
exists for it yet (the question is existence, not ownership — per the sourcing rule,
ownership is no longer the gate).

## Ultra Violence Pro Wrestling — no runbook entry

Gackdaw's Ultra Violence has no Steam page, no demo, and is on indefinite hold (see
`VERIFICATION_2026-11-19.md`). There is no app ID, no depot, and nothing to download.
Do NOT add it to the runbook as a target, and do NOT confuse it with "Ultra Pro
Wrestling" (Hyperfocus Games, Steam app 2294210) — a different game entirely, not in
scope. Watch for a revival via @UVWPRO (Gackdaw's X); if a build ever surfaces
anywhere, pull it from any source per the generalized sourcing rule.

## What we want from Neckbreaker when/if it lands

The design DNA is already built into Bannon (see `NORTHSTAR_SYSTEM_MAP.md` — Shot
Caller, Flow, turnbuckle API, ragdoll blend, crowd coupling). The download's value is
*reference*: the active-ragdoll feel, the overexertion lift tuning, the crowd-momentum
curves, the booker-mode structure — studied and compared against what we built, the
same way the other teardowns work. It is not load-bearing for the build.
