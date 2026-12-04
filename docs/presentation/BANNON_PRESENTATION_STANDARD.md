# Bannon presentation standard: what goes on screen during a match

**Status: binding for every agent working in this repo.** It is linked from `AGENTS.md`.
**Owner order (2026-11-19, verbatim):** "Real wrestling games don't pop up the name of the move across the full screen in an obstructing way... you gotta research why all that stuff is bad, and the things that real wrestling games don't do. Like, the big popping that big text across the screen... we need to take that out in all the places and all the things like that we need to take out and stop doing and never do again while working on this game."

This standard covers presentation only: what text and graphics appear over the match. It says nothing about assets or source material.

---

## 1. What real wrestling games put on screen

| Game | What is on screen during a match | Move names? | Source (label) |
|---|---|---|---|
| **WWE 2K24** (official manual, "GAME SCREEN" page) | Exactly six numbered HUD items: (1) the Signature/Finisher *button prompt* when one is available, (2) the Finisher meter (3 stocks), (3) limb-damage figure (yellow→orange→red), (4) Vitality bar, (5) Special meter, (6) Payback icon. All six are corner/edge furniture. | **None.** No move-name text is part of the game screen. | 2K official PS4 manual PDF, p.12, `https://cdn.2k.com/wwe/wwe-2k24/manuals/ps4/WWE+2K24+Online+Manual+(English)_PS4+(For+SG.HK.TW).pdf`. **FETCH-VERIFIED**: 6,995,704 bytes, sha256 `4447679bb30d76d27f28b1d8839f7d02e5613f6e7a76d41d3e09bdce8e18d71f`. |
| WWE 2K24 (layout) | Finisher stocks are "yellow bars at the bottom of the screen under the Superstar's name, current energy, and damage to limbs". The HUD sits at the **bottom edge**. | No | `https://www.thesmackdownhotel.com/news/wwe2k24/wwe-2k24-controls-scheme-full-guide-for-ps5-ps4-xbox`. **FETCH-VERIFIED**: 105,967 bytes, sha256 `1041f8e22613354c…`. `https://dotesports.com/wwe/news/how-to-perform-a-super-finisher-in-wwe-2k24`. **SEARCH-VERIFIED** (curl got a 403). |
| **WWE 2K25 / 2K26** (options) | Presentation options: *Superstar HUD* (the lower-edge name and status bars) on/off; *Controls, Help & Match Rating HUD* on/off. When that is off, even the signature/finisher prompt goes. *Reversal prompts* on/off. *Display Referee Counts* on/off. Players who chase realism turn the HUD off entirely. | No. The only finisher text is an availability prompt, and it can be switched off. | YouTube "WWE 2K26 slider settings you need to know", `https://www.youtube.com/watch?v=L-1hbSJrR5A` (transcript, **SEARCH-VERIFIED**). `https://screenrant.com/wwe-2k25-best-settings-realistic-gameplay/` (**SEARCH-VERIFIED**; curl timed out). 2K26 tips "Circle/B removes interface elements that would otherwise cover the scene", `https://www.spottis.com/games/wwe-2k26-tips/`. **FETCH-VERIFIED**: 92,616 bytes, sha256 `127b4d973b594aa7…`. |
| **AEW: Fight Forever** | Reviewed as "nice and clean... not taking up too much space or having button prompts appear over a wrestler's head for every single action". The *Guide HUD* (finisher availability) and *Gameplay Assist Effects* (a flash on counters) can both be turned off "for immersion". The finisher hit effect is a quarter-second ring, not text. A fan put it this way: "at least it's not a giant SmackDown logo covering the whole screen... It does its job and it leaves. Perfect UI." | No | `https://www.gamegrin.com/reviews/aew-fight-forever-review`. **FETCH-VERIFIED**: 58,467 bytes, sha256 `df24b3c8734c74f5…`. `https://gamerant.com/aew-fight-forever-settings-you-should-change-before-starting-a-match-best/` (**SEARCH-VERIFIED**). `https://www.reddit.com/r/AEWFightForever/comments/144fi3a/` (**SEARCH-VERIFIED**; curl got a 403). |
| **Fire Pro Wrestling World** | "There is no HUD to speak of. No health bars, no stamina gauges, no signature or finisher queues, nothing." Stamina and damage show "by the wrestler's behavior, breathing heavily... favoring their arm". | No | `https://operationrainfall.com/2018/12/10/review-fire-pro-wrestling-world-2/`. **FETCH-VERIFIED**: 186,607 bytes, sha256 `4f1e7e173ad70fe0…`. |
| **Wrestling Empire** (MDickie) | One health bar per wrestler plus a thin yellow adrenaline meter. | No | `https://manuals.plus/mdickie/wrestling-empire-v1-2-6-manual` (**SEARCH-VERIFIED**; curl got a 403). |
| Neckbreaker / Ultra Violence Pro Wrestling | Physics-first games. The read comes from the bodies. We found no public HUD documentation. | n/a | **UNVERIFIED** (no source fetched). Do not cite these as evidence either way. |

### Why they do it

1. **The camera is the product.** A wrestling match is read from two bodies in a 6 m ring. Text in the middle third of the screen sits exactly where those bodies are. 2K26 even has a dedicated button to hide the UI "that would otherwise cover the scene".
2. **Broadcast-TV authenticity.** The look is a TV broadcast. Television puts names on a **lower-third** bar, briefly, and the **commentators** call the moves. Nobody on TV flashes 96-pixel move names over the ring.
3. **Immersion.** In his GDC 2013 Dead Space talk, Dino Ignacio said: "if we put up all this information on screen, then you're never really immersed... there's a safe wall between you and the game." The team moved information into the world and kept it off the screen. Sources: `https://www.gamedeveloper.com/design/video-designing-i-dead-space-i-s-immersive-user-interface` (**FETCH-VERIFIED**: 456,445 bytes, sha256 `d53ed083def8b015…`) and `https://www.polygon.com/2013/3/31/4166250/dead-space-user-interface-gdc-2013/` (**SEARCH-VERIFIED**).
4. **Bodies are the feedback.** Fire Pro shows stamina and damage only through behaviour. Bannon's physics (struggle lifts, botches, fatigue) is built for exactly that, and a "BOTCH!" banner throws it away by telling instead of showing.
5. **Information type matters.** Health is read faster from a HUD bar. Situational state is read better in the world. Source: Peacocke et al., *Entertainment Computing* 2018, `https://www.sciencedirect.com/science/article/abs/pii/S1875952117300435` (**SEARCH-VERIFIED**; curl got a 403). So meters stay at the edge and events stay in the bodies.

---

## 2. What Bannon must never do during play (binding)

1. **No full-screen or centre-screen text.** Nothing over the middle 60% of the screen while a match runs: no move names, no "FIGHT", no "REF BUMP", no "BOTCH!", no "REVERSAL!", no "COMBO x3", no "STRONGER".
2. **No duplicate titles.** A move name shows **at most once**. It never appears in a banner and a hold label and a subtitle all at the same time.
3. **No giant banners for events.** Botches, reversals, ref bumps, counts, weapon breaks, crowd spots, eliminations: the bodies, the camera (shake, hit-stop) and the commentary tell these. They never get a banner.
4. **No stacked popups.** Only one transient text element at a time, and only in its fixed slot.
5. **No text over the wrestlers.** Prompts over a body are a button glyph only (for example the ◇ reversal glyph), never words.
6. **No announcements during entrances.** While the walk-out runs (combat not live), nothing pops. This covers the known bug of REF BUMP firing during the entrance.
7. **No regular-move names on screen.** Jabs, suplexes and grapple positions get commentary only.
8. **No oversized HUD furniture.** The match clock is small, like a broadcast clock, not a 56-pixel glyph above the ring.

## 3. What Bannon does instead

| Need | Replacement |
|---|---|
| Finisher or signature name | **One small broadcast lower-third**, bottom centre, 17 px name over a 9.5 px "WHO · FINISHER" line, with a short fade (~2.2 s). It is deduped: the same name within 4 s is ignored. Turn it off with `BANNON_PRESENT.set('lowerThird', false)`. |
| Match result (round or match winner) | The same lower-third, held for ~3.2 s. |
| Every other in-match call (regular moves, positions, botch, reversal, ref bump, counts, weapons, combo, STRONGER) | **No on-screen text.** Each one is still recorded in `window.__announceLog` and dispatched as a `bannon:announce` DOM event, so commentary, logs and older hooks keep receiving it. |
| Commentary subtitles | **Off by default.** The voice carries the call. Turn them on with `BANNON_PRESENT.set('subtitles', true)`. Even when on, they never repeat a name the lower-third is showing. |
| Hold / grapple-position hint | A small, dim control hint at the bottom edge, 12 px. It hides while the lower-third is up. |
| Menu, hub or career confirmations (outside a match) | A small corner status line, top right, 11 px. Never centre screen. |

**Code entry point:** `BANNON_PRESENT` sits just above `function announce()` in both `BANNON_v150.html` and `BANNON_v150.src.html`. Every one of the game's ~116 `announce()` calls goes through it. New code that wants to tell the player something during a match calls `announce(text, who, {kind:'finisher'|'signature'})` for a finisher, or just `announce(text, who)` for everything else, which logs it and draws nothing. **Do not create new fixed-position text elements over the play area.** A PR that adds one breaks this standard.

---

## 4. Audit of every on-screen text system (2026-11-19)

Line numbers are for the patched files, given as `BANNON_v150.html` / `BANNON_v150.src.html`.

| # | System | Where (html / src) | What it did before | Change |
|---|---|---|---|---|
| 1 | `announce()` → `#announcer` centre banner | fn 15203 / 15089; old CSS 771-774 / 714-717; override 778 / 721 | Every call drew an **86-96 px gold glowing banner at 42% height, centre**: move names, positions ("GO BEHIND", "FACE TO FACE"), "RING THE BELL", "FIGHT", ref counts, botches, results, commentary. About 116 call sites. | **Removed.** `#announcer{display:none}`. `announce()` now routes through `BANNON_PRESENT` (15199 / 15085). The DOM node stays so nothing that looks it up breaks. |
| 2 | Player finisher name | 14057, 14069 / 13965, 13977 | Centre banner | Lower-third, `{kind:'finisher'}` |
| 3 | Signature name + `[FINISHER BANKED]` tag | 14025, 14036 / 13933, 13944 | Centre banner, "NAME  [FINISHER BANKED]" | Lower-third, `{kind:'signature'}`, tag text dropped |
| 4 | CPU / other-path finishers | any `announce(name)` whose name is in `FINISHER_MOVES` / `CHAR_FINISHERS` | Centre banner | Matched by name, so they get the lower-third |
| 5 | Grapple-position label `#grappleHUD` / `#grapplePosName` | CSS ~1030-1050, override 792 / 735; updater 17645 / 17459 | **26 px cyan glowing name at 50%-80px, over the bodies.** This was the second "FALLAWAY SLAM" the owner saw under the yellow banner. | A 12 px dim hint at the bottom edge that hides while the lower-third shows |
| 6 | Lift / struggle / botch calls ("BOTCH! HE DROPS HIM", "BOTCH! THE LEGS GIVE OUT", "BOTCH! THEY BOTH GO DOWN", "HE CAN'T GET HIM UP!", "LOST THE LIFT", "LIFTED OFF THE MAT") | 46982, 46947, 46775, 9377 / 46639, 46604, 46432, 9318 | Centre banner | No text. Bodies, camShake and hit-stop carry it, and `addEvent` plus the announce log/event keep it for commentary. |
| 7 | Spot-calling "BOTCHED — …" / "NAILED IT" | 47277 / 46934 | Centre banner | No text (logged) |
| 8 | REVERSAL! | 39863 / 39589 | Centre banner | No text (logged) |
| 9 | REF BUMP | 40554 / 40280 | Centre banner. It fired **during entrances** and on bell-time teleports (a placement "speed" above MAX_BODY_VEL). | No text. The bump is gated on `__combatLive!==false` and `sp<6` m/s. |
| 10 | Ref counts ("referee: ONE!…", "1 … 2 … 3", "REF COUNT n", "ROPE BREAK", "KICKED FREE", "POWERED OUT", "TAP OUT") | 18181 and neighbours / 17995 | Centre banner | No text (logged). *Leftover:* an optional small count display, like 2K's "Display Referee Counts". |
| 11 | Entrance calls ("NAME — STYLE / ENTRANCE", "MAKE YOUR ENTRANCE", "RING THE BELL", "AMBUSH ON THE RAMP", "RUN-IN!", "THE REFEREE WARNS THEM") | 41544, 53473, 57768 / 41270, 53044, 57339 | Centre banner over the walk-out | Silent during entrances |
| 12 | Live commentary `callLive()` → `announce()` | 41775 / 41501 | Commentary text in the centre banner | No text (logged). The voice still speaks it. |
| 13 | Dual-commentary subtitle `#dual-announcer-sub` (`speakDual`) | 21886, 22064 / 21612, 21790 | A 13.5 px caption under the health bars with a cyan "[ANALYST (Vince)]" tag on every line | **Off by default**, opt-in, deduped against the lower-third |
| 14 | STRONGER escalation `#strongerCallout` | 21247 / 20973 | 26-40 px italic Impact text at top 16%, centre | No text (logged) |
| 15 | Combo chip `__comboChip` ("COMBO  x3") | 48867 / 48524 | 26 px gold text at top 16%, centre | No text (logged) |
| 16 | Combo / flow cadence labels (`fam.label` "combo xN", `cad.label`, "FLOW BROKEN") | 48774, 47156 / 48431, 46813 | Centre banner | No text (logged) |
| 17 | `#combo-display` "HIT COMBO" | CSS 765 / 708 | 84 px counter | Already `display:none !important`, left as is |
| 18 | Damage numbers `spawnDamageNumber` | 11691 / 11622 | Floating numbers | Already disabled by design, left as is |
| 19 | Reversal prompt over the defender `◇ REVERSE!` | 39832 / 39558 | 15 px words over the wrestler's head | Glyph `◇` only (the 2K reversal-prompt idiom). The gauge ring is kept. |
| 20 | Match clock `#timer` | CSS 762, override 788 / 705, 731 | 34-56 px Cinzel glyph ("∞") top centre | 15 px |
| 21 | Pin / submission meter `#subMeter` ("LATERAL PRESS", "TAP ZONE BUTTON IN GREEN ZONE TO KICK OUT!") | CSS 983, override 797 / 740; `startPin` 18088 / 17902 | Meter centred at 50%+60px, over the bodies | Moved to the bottom edge (64 px up). The meter itself is gameplay and is unchanged. |
| 22 | Hit flash `#hitstop-flash` (`flashScreen`) | 11666 / 11597 | Full-screen radial flash, no text | Kept: a camera effect, not text. *Leftover:* tune its strength against the references. |
| 23 | `showToast` (top-right toast) | 11713 / 11644 | Small corner toast (menus) | Kept |
| 24 | Spot chip `#bannonSpotChip` ("CALLED: …") | 47288 / 46945 | 11 px chip at top 96px (spot-call mode only) | Kept (small HUD chip) |
| 25 | `#lifeHud`, `#perfHud`, mini bars for entrants 3+ | 50077, 52585, 39592 / 49734, 52161, 39318 | Small corner/edge panels | Kept |
| 26 | Entrance controls `#showBanner` (buttons), `#bannonEntranceSkip` "TAP TO SKIP" | 53433, 57775 / 53004, 57346 | Small bottom controls during the walk-out | Kept (interactive, small) |
| 27 | OTA toast `#bannonOtaToast`, BODY CHECK debug overlay `#bodyCheckOv` | 45314, 20580 / 44971, 20306 | Menu / debug | Kept (not in-match presentation) |
| 28 | Titantron / apron canvas text (`fillText` "BANNON", "NOW ENTERING") | ~12524-12887, ~41814 | Text on in-world screens | Kept. It is **diegetic**: it is in the arena, like a real tron. |

## 5. Verification

The evidence is in `docs/evidence/presentation_cleanup_2026-11-19/`: before/after contact strips, a clip, and the per-shot text scan JSON. The capture uses headless system Chrome (`/usr/bin/google-chrome`, SwiftShader) with **real keyboard input** (Playwright `page.keyboard`, i.e. trusted CDP key events into the game's own handler). The scenario is J / K / L strikes, then G followed by W+J for a lift, then a gassed-lifter botch, then MOD+J for the signature and MOD+SPACE for the finisher. It uses the same fixture pattern as `tools/harness/lift_truth.cjs`. Every shot records each visible text element that is ≥22 px or inside the central 60% of the screen.

**Result:** shots with big (≥22 px) or centre-screen text went from **28/28 before** to **0/29 after**. Before, the lift showed "FALLAWAY SLAM" twice (an 86 px yellow banner and a 26 px cyan label over the bodies), the botch showed "BOTCH! THE LEGS GIVE OUT" at 86 px, and the finisher showed two different names at once. After, there is one lower-third, for the signature and the finisher only. See `docs/evidence/presentation_cleanup_2026-11-19/README.md`.

## 6. Leftovers (not done in this pass)
- An optional small referee-count display, like 2K's "Display Referee Counts". Counts are currently commentary and log only.
- The STICK_UP signature has no authored name, so the lower-third reads "SIGNATURE". Authoring `CHAR_FINISHERS.<NAME>.sig` for every roster member fixes that.
- `flashScreen` full-screen hit flash: tune its strength against the references.
- The pin kick-out meter is still a "tap in the green zone" timing meter. It has moved off the bodies, but it remains a gameplay question for the owner, since the no-timing-minigame veto covers grapples and submissions.
- The Unreal build must follow this same standard (UMG lower-third, no centre text).

## 7. Real models first (binding, owner rule — written down 2026-11-19)

> "All the little procedural three JS models, I've been saying for months for everyone working on Bannon, that those should never show first, they all should all be legacy stuff for every character, and that what should be showing first is their actual GLB models, or a model from one of the commercial games, or a actual model like that's not procedural three JS pieces."

Why real games never do it: 2K, Fire Pro and Wrestling Empire never put a placeholder body on screen. A character either appears as himself or the game waits (a loading state) — a stand-in body that swaps to the real one teaches the player the roster is fake and is read as a bug. Bannon's procedural tube body was a pre-model prototype; it is now legacy.

**Rules**
1. **A real GLB shows first for every character, on every screen** — select preview and card portraits included. Resolution: `glbBodyFor(key)` → named/canon GLB → archetype GLB → (genuine failure only) legacy procedural.
2. **Loading is hidden, not procedural.** Until the GLB binds the body is invisible and a ground loading ring marks the spot. No timer may reveal the procedural body; only the hard ceiling (`PROC_CEILING_MS`, 60 s) or a real error counts as failure.
3. **A failed GLB tries another real GLB** (the archetype body) before the procedural body is allowed (`glbFirstFail`).
4. **The legacy body is loud.** When it shows, `console.warn('[GLB-FIRST] …')` fires and the event is recorded in `window.BANNON_GLB_FIRST.fallbacks` (portrait busts in `.busts`).
5. **Render-time guarantee.** The main scene's `onBeforeRender` hides any procedural mesh on a fighter that is not a chosen built-in body or a genuine failure, so late-added pieces (knee pads, gear) cannot leak.
6. **Real height.** Every GLB is fitted to `CHAR_HEIGHT_M` (named canon heights, then a build band), not one 1.78 m for everybody.
7. **Keep the code.** The procedural builder stays for the explicit retro/built-in choice and as the last-resort fallback. `window.GLB_FIRST=false` restores the old behaviour for bisecting.

**Verification:** `node tools/harness/glb_first.cjs` clicks every roster card, waits for the body, and samples every main-scene render for procedural meshes. Evidence: `docs/evidence/glb_first_2026-11-19/`.

