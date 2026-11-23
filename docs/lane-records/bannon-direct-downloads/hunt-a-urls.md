# Hunt A best picks + remaining survey — direct-download attempts

The Hunt A re-staff browser task (3357ba87, 2h03m) failed with 0 downloads
verified — the browser degraded badly. But it surveyed 4 of the 8 wrestlers
on PWM (prowrestlingmods.io, signed in as "M"). The other 4 were never
reached — survey them yourself by curling the PWM search pages (same method
as the Hunt B/D lists).

Method: curl each PWM file/search page to extract the Drive/MediaFire
download link, then download directly. PWM file pages don't show file sizes,
so verify by a complete download (no truncation — check the archive opens).
If a page needs the Steam session to reveal the download link, report that
item as browser-only and move on. Download into
~/workspace/joemashups-pull/sources/pwm-free/ with clean names.

IMPORTANT: PWM download counts increment on CLICK, not on file receipt — a
count increase is NOT proof a file landed. Only a verified file on disk counts.

## Surveyed — best picks (download these)

- Kevin Nash — Jebuscrisps' WWE 2K25 "KEVIN NASH 2003" (Oct 2, 2025, 282
  downloads). No WWE 2K26 Kevin Nash character mod exists on PWM.
  Second 2K25 option: slimhimbo's "KEVIN NASH MAIN EVENT MAFIA" (Jul 7,
  2025, 198 downloads). PWM search returned 23 mods.
- The Rock — CryiNinja's WWE 2K25 "THE ROCK 2002 (ACCURATE HAIR)" (Sep 13,
  2026, 104 downloads). No WWE 2K26 character Rock mod on PWM. Other 2K25
  options: "THE ROCK SMACKDOWN AUG 26 1999" (378 downloads) and "THE ROCK
  ROYAL RUMBLE 1999" (137 downloads). PWM search returned 82 mods.
- Chris Jericho — SES_HEAD's WWE 2K25 "CHRIS JERICHO '12" (Oct 6, 2025,
  592 downloads). NOTE: it was NOT verified whether this is JOEMASHUPS's
  '12 mod — on PWM it is credited to SES_HEAD. Download it regardless (it
  is the '12 mod on PWM); record the creator question in your report.
  Other strong 2K25 option: Jebuscrisps' "CHRIS JERICHO WM XIX" (Dec 23,
  2025, 1,075 downloads). PWM search returned 73 mods.

## NOT in this lane's scope

- Scott Hall — Jeb's WWE 2K26 "SCOTT HALL '98 PACK" (5 attires, new head
  sculpt, Nov 6, 2026, 134 downloads), file/20261106170906237908. The
  download link is MEGA (mega.nz/file/fwRWlLBQ#X7-bY66TBatkzcUa2z6xUxXV6uZyhvGC-Ip--GRpGHk).
  A separate VM lane handles it via megadl (the browser can't reach
  mega.nz; the Mega route just worked for Boogeyman + Ricochet). Do NOT
  attempt Mega from here. NOTE: the browser's file tool said "no download
  started, no file was saved" but the PWM count rose 134→135 — that is NOT
  a download. No JOEMASHUPS Scott Hall mod exists on PWM (search returned
  0 mods).

## Still to survey (the browser never reached these)

Curl the PWM search pages, identify the best FREE character match per the
version order (2K26 → 2K25 → 2K24 → older, community mods preferred,
JOEMASHUPS first where he has one), then download it the same way.

- Scott Steiner — not surveyed. (Book character: Aaron Reiner.)
- Cactus Jack — not surveyed. (Book character: Jack Slade. NOTE: the
  re-sweep found Mangle IS Jack Slade in a mask — a Terry Funk model wires
  as a Mangle ATTIRE for Slade, not a separate character. Cactus Jack the
  character still needs his own model.)
- Titus O'Neil — not surveyed. (Book character: "Big Dawg" Titus.)
- Sting — PWM's "Sting" search was fuzzy/unreliable (163 mods, mostly
  unrelated). No Sting character mod was identified. ALSO check "Steven
  Borden" (Joe's name for his Sting mod) — that check was not completed.
  A 2K26 "STING - GFX" graphics mod by MirrorballGFX exists but is graphics
  only, NOT a character mod. (Book character: Toxin.)

## Also known from Hunt A

- SmackTalks was not reached (Cloudflare-blocked in every other hunt —
  do not chase it). GameBanana was not reached and has no WWE 2K games.
- JOEMASHUPS checks: no JOEMASHUPS Scott Hall on PWM. Whether SES_HEAD's
  Jericho '12 is JOEMASHUPS's is unverified — record what you find.
