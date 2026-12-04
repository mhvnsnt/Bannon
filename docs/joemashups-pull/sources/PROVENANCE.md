# Provenance — JOEMASHUPS pull (2026-11-20)

Every file in `sources/` with its source, date, terms, and hash. 2K mod files are community character mods (CAK-format content), pulled as pre-made parts for the Bannon side to wire in.

## Pulled

### perry_saturn_2k23_tkn57.rar — Perry Saturn, WWE 2K23 (Tekken57)
- **Path:** `sources/perry-saturn-2k23-smacktalks/perry_saturn_2k23_tkn57.rar`
- **Size:** 78,449,271 bytes
- **SHA-256:** `a410fbcb9ca3b5bbd042b207d4fa0919bb7bec066823b5a9bcd962ad2671ddbf`
- **Source page:** SmackTalks forum topic "Tekken57's 2k23 Mods" — https://smacktalks.org/forums/topic/79457-tekken57s-2k23-mods/
- **Download link (as posted):** https://mega.nz/file/BwkQRRpa#9MaA8aD1gBouK69z-YEYrhYux1xhFD94BJ3OPmGHe1I
- **Downloaded:** 2026-11-20, via mega.py (anonymous MEGA login), from the public link above. Free, no account, no payment.
- **Author credit (per the topic):** Tekken57 — "Perry Saturn (based of a 2k19 caw by @peja)". Credit both Tekken57 and peja.
- **Terms:** none stated on the topic page. Community mod, freely posted.
- **Format:** WWE 2K23 character mod (.rar). 2K23 CAK format — NOT 2K26; the Bannon side converts/ports as needed.
- **Contents NOT inspected:** the archive was hashed only. It was NOT extracted or opened (the download failed an execution-risk check, so extraction is left to the Bannon side — verify contents on extraction before wiring in).

## NOT pulled (reported, not bought)

### Perry Saturn, WWE 2K26 (JOEMASHUPS) — early-access gated
- **Showcase:** Sehara Gaming Facebook + Instagram post, Nov 19, 2026 — "Perry Saturn's Character Mod Project Looks AMAZING in WWE 2K26!" — credit JOEMASHUPS. Instagram: https://www.instagram.com/p/Df6hOPYE0zs/
- **Status:** no public file found anywhere (searched Pro Wrestling Mods, X, YouTube, SmackTalks, web). The mod is brand new (showcased Nov 19) and JOEMASHUPS releases through Pro Wrestling Mods with early access on the PWM Patreon/Discord.
- **Price to get it now:** PWM Patreon **All-Elite tier, $10/month** — "Early Access to Select Mods From Favorite Creators (JoeMashups, SixZzRipZz, MattFick, and many more)". Membership page: https://www.patreon.com/PWMods/membership
- **NOT purchased** — no paid spending without Mars's word. When/if Mars approves the $10, the mod comes from the PWM Patreon/Discord. It will likely reach the free public PWM site later (JOEMASHUPS's older mods are public there).

### JOEMASHUPS public PWM files (free, browser-gated)
- JOEMASHUPS has 640 mods on Pro Wrestling Mods (member "Joe", https://prowrestlingmods.io/members/76561198102093683 — verified creator, 1.4M downloads). Public files on PWM are free to download.
- **Not pulled by this lane:** PWM is a JS app (Nuxt) with Steam-linked accounts; the file pages render no download link to a text fetch, and the public API routes could not be resolved from the shipped JS bundles (probed `/mods`, `/api/mods`, `/api/files`, `/api/search`, `/api/v1/mods` — all "route could not be found"). Downloads need a live browser session (and likely a Steam-linked PWM account). Flagged for a browser-task agent or Mars.
- Known public file IDs (for the browser task): PAC '26 — https://prowrestlingmods.io/file/20261002081346640

## Method notes
- PWM's public API base is `https://api.prowrestlingmods.io` with a client token published in every page load. The token was used only to probe public read endpoints the site's own frontend uses; it is not reproduced here.
- MEGA downloads used mega.py 1.0.8 (anonymous login) with tenacity upgraded to 9.2.1 (the pinned tenacity 5.x breaks on Python 3.12 — `asyncio.coroutine` removed).
