# STEAM RUNBOOK ADDENDUM — Neckbreaker (Steam-gated) + Ultra Violence (no files)

Date: 2026-11-19. Lane C. Paste-ready extension for `docs/STEAM-DOWNLOAD-RUNBOOK.md`
(which lives on branch `wwe2k-wireup`, not on main — this addendum is a separate file so
the coordinator can fold it in without an add/add conflict).

## The rule, in one line

**Neckbreaker: download ONLY if it has released AND Mars owns it when the downloads
start. Check his library first (§2 of the runbook). Do NOT buy anything. Ultra
Violence: no obtainable files — nothing to download, ever, unless the dev revives it.**

Neckbreaker is unreleased (Steam app 3083730, release TBA — page fetched 2026-11-19,
see `VERIFICATION_2026-11-19.md`). It cannot be in the first download batch. It is a
*conditional* target: re-check the store page when the Oracle VM downloads start, and
again whenever the runbook is re-run.

## Insertion 1 — §0 verdict table (add a row + a note)

```markdown
| Neckbreaker: Visceral Pro Wrestling | 3083730 | TBA (unreleased) | — |
```

Under the table, add:

```markdown
**Neckbreaker is CONDITIONAL, not queued.** It is unreleased (TBA on Steam as of
2026-11-19). Do not attempt it in the first batch. When the downloads start, re-check
the store page: if it has released AND the §2 library list shows Mars owns it,
download it with the §3.2 command below (small indie game — expect a few GB at most).
If it has not released, or he does not own it, skip it and move on. Never buy it
without Mars saying so.
```

## Insertion 2 — §2.3 app ID table (add a row)

```markdown
| Neckbreaker: Visceral Pro Wrestling | 3083730 | **Unreleased (TBA)** | — | Unknown (indie, expect small) |
```

## Insertion 3 — §3.2 commands (add a block after the Fire Pro command)

```bash
# --- Neckbreaker: Visceral Pro Wrestling (CONDITIONAL — see §0) ---
# Only if it has RELEASED and the §2 library list shows Mars owns it.
# Re-check the store page before running this; as of 2026-11-19 it is TBA.
./DepotDownloader -app 3083730 -os windows -osarch 64 -username "$U" \
  -dir /data/steam/neckbreaker
```

And in §3.4's path layout, add:

```markdown
├── neckbreaker/        # -app 3083730 (CONDITIONAL — only if released + owned)
```

## Insertion 4 — §2 library check (extend the filter)

The §2.1 Python filter matches `'wwe'`, `'wrestling'`, `'fire pro'`. Neckbreaker's
store name contains none of those words — it is "Neckbreaker: Visceral Pro Wrestling",
so `'wrestling'` DOES match it. No filter change needed, but the person running §2
should look for app **3083730** explicitly in the output and record whether it is there.

## Ultra Violence Pro Wrestling — no runbook entry

Gackdaw's Ultra Violence has no Steam page, no demo, and is on indefinite hold (see
`VERIFICATION_2026-11-19.md`). There is no app ID, no depot, and nothing to download.
Do NOT add it to the runbook as a target, and do NOT confuse it with "Ultra Pro
Wrestling" (Hyperfocus Games, Steam app 2294210) — a different game entirely, not in
scope.

## What we want from Neckbreaker when/if it lands

The design DNA is already built into Bannon (see `NORTHSTAR_SYSTEM_MAP.md` — Shot
Caller, Flow, turnbuckle API, ragdoll blend, crowd coupling). The download's value is
*reference*: the active-ragdoll feel, the overexertion lift tuning, the crowd-momentum
curves, the booker-mode structure — studied and compared against what we built, the
same way the other teardowns work. It is not load-bearing for the build.
