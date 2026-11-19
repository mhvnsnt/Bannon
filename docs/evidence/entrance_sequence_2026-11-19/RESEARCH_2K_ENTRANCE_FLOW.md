# How a WWE 2K entrance flows (2K22–2K26), from public sources only

Scope: public guides, the Create-an-Entrance documentation, previews and player reports. **No WWE 2K
source code or extracted game files were opened** for this (the extracted trees on the box were not touched).
Every claim below cites where it came from. Evidence labels follow AGENTS.md: these are
**SEARCH-VERIFIED** (page text seen this run, nothing pulled into the repo).

## 1. The five beats, in order
2K's Create-an-Entrance timeline is split into five independently editable phases:
**Intro → Stage → Ramp → Ring-In → Ring.**
- Intro: what the wrestler does when he first appears on the stage.
- Stage: his actions standing on the stage.
- Ramp: how he walks down the ramp.
- Ring-In: how he gets into the ring.
- Ring: what he does inside the ring.

Each phase gets its own motion preset, up to five light-show patterns across the entrance, up to two pyro
cues per phase, a screen effect, show/hide movie, and a nameplate timing. The titantron movie, banner
movie, stage/ramp movie, apron/ringpost movie, barricade movie and entrance music are set for the whole entrance.
- https://gamerant.com/wwe-2k24-how-to-create-entrance/
- https://www.sportskeeda.com/esports/how-create-entrance-wwe-2k24
- https://www.magicgameworld.com/how-to-create-an-entrance-in-wwe-2k24/

Bannon already models exactly this (`BANNON_WALKOUT` SEGMENTS = INTRO, STAGE, RAMP, RING_IN, RING), so
the fix keeps that structure. The entrance is a **saved per-wrestler asset**: the same five segments
play every time, in the editor preview and in the match. That is why this PR caches one composition
per wrestler instead of re-rolling it on every walk.

## 2. Ring-In types (what the RING_IN segment chooses between)
From the long-running Create-an-Entrance motion list (SvR 2006 era; the same Ring-In/Ring split carries
on in 2K24):
- Up the steps and through the ropes, left or right of the turnbuckle ("Cowboy", "Fan Favorite").
- Up the steps, along the apron, between the top and middle ropes ("Normal 02", "Rule Breaker").
- Slide under the bottom rope ("Superstar 03 / Dvon Dudley", "Super Hero" runs and slides).
- Flip or vault in ("Aerobics", "Superstar 01" flips over the top rope).
- Stall at the steps and then climb in ("Coward", "Superstar 04").

Ring-phase motions include turnbuckle climbs and poses, centre-ring poses and walking the ring.
- https://caws.ws/svr2006/caentrance_guide.php
- https://gamefaqs.gamespot.com/ps2/929017-wwe-smackdown-vs-raw-2006/faqs/40241
- https://appliedanalog.com/wwe-2k24-preset-entrances-what-you-actually-need-to-know-to-fix-your-custom-superstars-w3c (powerhouse presets step over the top rope; technical ones slide or vault)

## 3. Who comes out first, and where he waits
- Entrances are **one wrestler at a time**. The man who has already come out **waits in the ring**
  while the next one makes his entrance. 2K's own Universe "Attack During Entrance" cutscene is
  described as "after Cast A has already made their entrance to the ring, they leave to start attacking
  Cast B during their entrance". That only makes sense if A is standing in the ring. "Entrance Distraction"
  works the same way: B has made their entrance, then A's music plays.
  - https://www.thesmackdownhotel.com/wwe2k24/guides/
  - https://www.thesmackdownhotel.com/news/wwe2k23/wwe-2k23-universe-mode-rivalry-guide-all-cutscenes-and-what-they-do
- Entrance run-ins and breakouts are an option ("Entrance Run-In (Play Mode)"), which matches Bannon's
  existing 14% ramp ambush in `BANNON_BROADCAST`.
  - https://gamerant.com/wwe-2k25-best-sliders-for-realism/
- WWE 2K26 makes the entrance interactive. The D-pad breaks out of the entrance motion into face or heel
  taunts and fires stage pyro or turnbuckle fireworks, and once you are in the ring the D-pad picks the first
  action of the match (rush, pose, handshake, punch-off, chain wrestling).
  - https://www.gamesradar.com/games/wwe-2k/wwe-2k26-preview/

## 4. Skipping
- Skipping in 2K is **per entrance**. Start/Menu then "Skip This Scene" skips the remainder of **that
  wrestler's** entrance; if more wrestlers still have to come out, you skip each one in turn. Entrances
  can also be switched off entirely in the match options ("Entrance On/Off").
  - https://www.gamepur.com/guides/how-to-skip-pre-match-cutscenes-in-wwe-2k22
  - https://www.gamespew.com/2022/03/how-to-skip-cutscenes-in-wwe-2k22/
  - https://www.thesmackdownhotel.com/wwe2k25/match-types/
- Bannon's existing behaviour already matches: a tap skips the man walking, and "SKIP ENTRANCES" skips all of them.

## 5. Camera
- The entrance is shot with directed cameras. 2K25 added a player-controlled third-person camera that
  works during entrances, and 2K26 added user-defined entrance camera angles. Gameplay camera options
  are Standard, Ramp-Facing and Third-Person.
  - https://wwe.2k.com/2k25/ringside-report/gameplay/
  - https://www.gamesradar.com/games/wwe-2k/wwe-2k26-preview/
  - https://gamerant.com/wwe-2k25-best-sliders-for-realism/
- Bannon's `BANNON_BROADCAST.shotFor` already has a per-phase shot list (STAGE wide from the ring, RAMP
  tracking, APRON from inside the ring, RING low hero). This PR does not change it (see "left open" in README).

## 6. What this PR takes from the research
| 2K behaviour (cited above) | Bannon before (measured) | After this PR |
|---|---|---|
| One saved entrance per wrestler, the same in preview and match | INTRO/STAGE/RING clips re-rolled at random on every walk | one composition per wrestler, reused |
| One at a time; the first man waits in the ring | the first man was pulled back out, hidden and parked at the near ropes while the second walked | the first man stays in the ring on his side, visible |
| The man still to come is not on screen | parked in zone RING, so the ring clamp and ropes dragged him to the near ropes (z −10.7 → −2.09) | behind the curtain (2.5 m behind the stage), zone FLOOR, exempt from the ring boundary |
| The bell rings after the last entrance | "RING THE BELL" was announced after the first man, and in character select | one bell, after the last man; none in the preview |
| Skip skips the current entrance | the 12 s / 15 s safety timers of the first man cut the second man's entrance off | timers only act on their own man |
| The entrance is part of the match start, not the menu | a preview walk still running at FIGHT blocked the director: the first entrant never walked | the preview is pre-empted quietly at FIGHT |
