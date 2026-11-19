# VERIFICATION LOG — Neckbreaker + Ultra Violence files, 2026-11-19

Lane C. Question: were any Neckbreaker: Visceral Pro Wrestling or Ultra Violence Pro
Wrestling files obtained, anywhere we can reach? **Answer: no. Nothing was obtained for
either game, and nothing is obtainable right now.** This log records exactly what was
checked, with the repo's evidence labels.

Evidence labels (repo law): **FETCH-VERIFIED** = bytes fetched in this run.
**SEARCH-VERIFIED** = page text seen, no artifact bytes pulled. **UNVERIFIED** = fetch
failed (exact error recorded).

## 1. TeraBox manifest — no entries for either game

Checked: `western-heart/TERABOX-MANIFEST.md` (clone at
`~/workspace/bannon-glb-copy/western-heart`), full text, 2026-11-19.

Found: the manifest lists exactly five TeraBox folders — No Mercy binaries, Pantera
tail-rig frames, Street Fighter V (PLANNED), Def Jam (PLANNED), Tekken 7 (CANDIDATE).
**Zero mentions of Neckbreaker, Ultra Violence, Gackdaw, or Steve Masson.**
A case-insensitive grep of the whole western-heart clone for
`neckbreaker|ultra violence|ultraviolence|gackdaw` returned **zero hits**, and the
`teardown/` directory contains no Neckbreaker or Ultra Violence folders (Tekken, WWE
2K19, Yakuza, Sleeping Dogs, Warriors, Fight Club, etc. only).

Label: FETCH-VERIFIED (local files read in this run).

## 2. Bannon repo — docs only, no game files

Checked: case-insensitive grep of `docs/`, `unreal/`, `native/` in mhvnsnt/Bannon
(main, 8075e7d), 2026-11-19.

Found: mentions only in research docs (`docs/northstars/NECKBREAKER_DEEP_DIVE.md`,
`ULTRAVIOLENCE_DEEP_DIVE.md`, `BANNON_GAP_PLAN.md`, `docs/NORTH_STARS.md`,
`docs/STRUGGLE_LIFT_RESEARCH.md`, `docs/controls_and_mechanics_spec.md`), the legacy
web-build snapshot (`unreal/Legacy/web_build_snapshot/merged_BANNON_v150.html`), and
one comment in `unreal/Source/BannonCore/Private/BannonMDickieMoves.cpp`. **No game
files, no binaries, no assets from either game anywhere in the repo.**

Label: FETCH-VERIFIED (local files read in this run).

## 3. Neckbreaker: Visceral Pro Wrestling — unreleased, TBA on Steam

Checked: Steam store page, app 3083730,
`https://store.steampowered.com/app/3083730/?l=english`, fetched 2026-11-19 14:28 UTC
(58 lines: full feature list, no buy section, no release date on the fetched page);
Steam search index (crawled 23 days before this check); GameFAQs release data.

Found: Steam's own page text says **"Release Date: To be announced. This game is not
yet available on Steam."** GameFAQs agrees: US / Steve Masson / 3083730 / Steam / TBA.
Solo dev/publisher Steve Masson. The game cannot be bought, downloaded, or owned yet —
there are no files to pull in. (A forum thread once listed 2026-12-27; the deep dive
already marks that UNVERIFIED/placeholder, and Steam itself still says TBA.)

Label: page FETCH-VERIFIED (fetched in this run); release status SEARCH-VERIFIED
(Steam's page text via the search index + GameFAQs).

Steam-gated: when Neckbreaker releases, check Mars's library first; download ONLY if
he owns it, via the runbook addendum (`STEAM-NECKBREAKER-ADDENDUM.md` in this folder).
Do NOT buy it without his say-so.

## 4. Ultra Violence Pro Wrestling (Gackdaw) — on indefinite hold, no files anywhere

Checked: web search for release/demo/download status, 2026-11-19; Fightful interview
(2020-09-20); YouTube wrestling-game news roundup (crawled ~170 days before this check).

Found: the YouTube roundup reports the creator "plans to place it on an indefinite
hold", with a chapter titled "Ultra Violence Pro Wrestling Cancelled". Fightful (2020):
release date unknown, no publisher, dev does not want crowdfunding. The deep dive
records it as unreleased, suspended indefinitely. **No Steam page, no demo, no itch.io
release, no downloadable build found anywhere.** There is nothing to obtain, and no
store to watch — only the dev's X account (@UVWPRO) would announce a revival.

**Do not confuse with "Ultra Pro Wrestling"** (Sam Vallely / Hyperfocus Games, Steam
app 2294210, the WWF No Mercy successor) — a different game, different dev, different
project. Most search results for "ultra wrestling" are about that game. It is NOT in
scope for this lane.

Label: SEARCH-VERIFIED (page text seen; no artifact bytes exist to pull).

## 5. Conclusion

| Game | Files obtained? | Obtainable now? | What to do |
|---|---|---|---|
| Neckbreaker (Steam 3083730) | No | No — unreleased, TBA | Watch the Steam page; runbook addendum covers the download IF it releases AND Mars owns it |
| Ultra Violence (Gackdaw) | No | No — indefinite hold, no store page, no demo | Nothing to watch except @UVWPRO; no files will appear without a revival announcement |

The Grok Bot handoff item ("pull in files from Neckbreaker and Ultra Violence if
obtained") is therefore answered: **the "if obtained" condition is false for both
games.** The lane built their design DNA from the deep-dive research instead — see
`NORTHSTAR_SYSTEM_MAP.md`.
