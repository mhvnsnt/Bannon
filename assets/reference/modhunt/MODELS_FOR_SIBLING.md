# Models for Sibling Lane (model-upgrade-sourcing)

**From:** mod-content-hunt lane · **Date:** 2026-11-19
**Rule:** this lane owns everything EXCEPT wrestler models. What follows is
what I spotted while hunting other content — handed over, not chased.

## Pro Wrestling Mods — character category (165 items)

Full list with URLs, authors, download counts, and status in
`MODELS_FOR_SIBLING.json` (same lane dir). Searched via the PWM API; the
character category is the biggest on the site. Highlights from the searches:

- "TNA" search (183 results) is mostly wrestler models — TNA roster members
  across 2K19–2K26.
- PWMods / Joe Mashups (Patreon) — character mods (paid, needs Mars's word).
- rgn_3321 — The Rock 1999 pack (Patreon, paid).
- MirrorballGFX — Hardy Boyz custom GFX (Patreon, paid).

The sibling lane should re-run the PWM API with `category=character` for the
full live list — the JSON here is the snapshot from 2026-11-19.

## rigmodels.com (login-gated, free account)

WWE search returned 66 results including wrestler models. The site needs a
login to download ("Please login to continue... for Free!") — needs a browser
agent. Non-model items from rigmodels (arenas, rings) are in the main report
(`MOD_CONTENT_HUNT.md` §3.6).

## Notes

- The sibling lane owns the model chase end-to-end (find, download, convert,
  wire in). This file is a handoff, not a claim.
- Model quality hierarchy (Mars, 2026-11-19): newest-first pull (2K26 →
  backwards); every model version stays as a different attire; the best
  version is the default.
