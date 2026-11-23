# Hunt D best picks — direct-download attempts

The Hunt D browser task (ccf42d19, 3h52m) failed with 0 downloads verified —
the browser degraded badly and two files are Mega-only (the browser can't
reach mega.nz at all). But the research is complete: the best free PWM match
for every character is identified below. All on prowrestlingmods.io (NOTE:
.com now redirects to BetheBooker; .io is the real site).

Method: curl each PWM file/search page to extract the Drive/MediaFire download
link, then download directly. PWM file pages don't show file sizes, so verify
by a complete download (no truncation — check the archive opens). If a page
needs the Steam session to reveal the download link, report that item as
browser-only and move on. Download into
~/workspace/joemashups-pull/sources/pwm-free/ with clean names.

IMPORTANT: PWM download counts increment on CLICK, not on file receipt — a
count increase is NOT proof a file landed. Only a verified file on disk counts.

## Priority: Penta (download started in the browser, NOT verified)

- Penta — 2K26 'PENTAGON JR.' by thirteen, Oct 7, 2026, 254 downloads.
  https://prowrestlingmods.io/file/20261007172356402
  Drive file 'PENTAGON JR by thirteen.zip', 256 MB ('too big for Google to
  check'). The browser showed 'Starting download' but the file tool never
  confirmed it — CHECK the disk first: if a 256 MB Pentagon file is already
  in ~/workspace/browser_downloads/sess-*/, verify its size and move it; if
  not, curl the PWM page for the Drive link and download directly.
  Alternative on PWM: 'PENTA '26' by thirteen, Sep 5, 2026, 350 downloads.

## Other primaries (best PWM match, not downloaded)

- Rey Fénix — only real PWM character is 2K19 'FENIX' by No One, Apr 14,
  2019, 3,062 downloads. No 2K26/25/24 Fénix on PWM.
  Search: https://prowrestlingmods.io/mods?search=Fenix&category=character
- Will Ospreay — only 2K19 mods on PWM. Newest: 'WILL OSPREAY G1 SUPERCARD'
  by No One, Jun 24, 2021, 533 downloads. Also 'WILL OSPREAY - FKR' by FKR
  (1,304 dl) and 'WILL OSPREAY 2019 ATTIRES' by a7med3nter6 (1,241 dl).
  No free 2K26/25/24 Ospreay on PWM. (MrHumphrey's paid version was not
  found on PWM — free first, do not buy.)
- Road Warrior Animal — no 2K26/25/24 on PWM. Best: 2K22 'ROAD WARRIOR
  ANIMAL' by tkn57, Nov 2, 2022, 393 downloads. Also 2K19 'THE ROAD
  WARRIORS: ANIMAL NWA' by shad, Jun 11, 2023, 219 downloads.
  Search: https://prowrestlingmods.io/mods?search=Animal&category=character

## Secondaries (best PWM match, not downloaded)

- Great Muta — 2K25 'THE GREAT MUTA '05' by ThaGreatMuta, Apr 26, 2025,
  385 downloads.
  Search: https://prowrestlingmods.io/mods?search=Great+Muta
- Damian Priest — 2K25 'DAMIAN PRIEST '25' by Jebuscrisps, May 18, 2025,
  881 downloads.
  Search: https://prowrestlingmods.io/mods?search=Damian+Priest&category=character
- Batista — 2K25 'BATISTA PACK '08 AND 09 SD' by nixonhbk27, Mar 17, 2026,
  559 downloads (25 Batista mods on PWM).
  Search: https://prowrestlingmods.io/mods?search=Batista&category=character
- Great Khali — 2K24 'THE GREAT KHALI FE' by felipevaldebbnn, Feb 9, 2025,
  755 downloads. Also 'THE GREAT KHALI' by bladez, May 27, 2024, 1,072
  downloads. (Khali wins on version over Abyss for The Titan.)
  Search: https://prowrestlingmods.io/mods?search=Great+Khali
- Abyss — 2K23 'ABYSS' by JJ2001, Jan 24, 2024, 470 downloads (3 Abyss mods).
  Search: https://prowrestlingmods.io/mods?search=Abyss&category=character

## NOT in this lane's scope

- Boogeyman + Ricochet — Mega-only links (see below). A separate VM lane
  handles them via megadl on the Oracle VM. Do NOT attempt Mega from here
  (the sandbox proxy blocks mega.nz).
- Matanza Cueto — 0 mods on PWM (searches 'Matanza Cueto' and 'Matanza'
  both 'NO MODS FOUND'). Dario Cueto — 0 mods on PWM (search 'Cueto' 'NO
  MODS FOUND'). No PWM route exists for either; they need another source.
- Ricochet alternative (stock port, not attempted): 2K25 'RICOCHET PORT
  FROM 2K24' by Anhcoholic, Apr 4, 2025, 1,224 downloads. Only chase if the
  Mega route fails AND the PWG-era one can't be had another way.

## Also known from Hunt D

- JOEMASHUPS was not found as a PWM member (Members search: no members
  found). No JOEMASHUPS mod for any of these characters on PWM.
- SmackTalks is Cloudflare-blocked (two bot-challenge attempts failed).
  Do not chase SmackTalks.
- GameBanana could not be reached and has no WWE 2K games anyway.
