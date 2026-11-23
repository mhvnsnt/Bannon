# Hunt B best picks — direct-download attempts

The Hunt B browser run (f469f3a7, 3h17m) failed with 0 downloads — the browser's
file service is broken tonight — but its research is complete. All nine targets
have identified FREE mods on Pro Wrestling Mods (prowrestlingmods.io — NOTE:
.com now redirects to BetheBooker, an unrelated site; .io is the real one).

Method: curl each PWM file page to extract the Drive/MediaFire download link,
then download directly (same method as items 5–6 in the original brief). PWM
file pages don't show file sizes, so verify by a complete download (no
truncation — check the archive opens). If a page needs the Steam session to
reveal the download link, report that item as browser-only and move on.
Download into ~/workspace/joemashups-pull/sources/pwm-free/ with clean names.

## Best picks (priority order)

1. Jeff Hardy — "JEFF HARDY - RAW '02" by Smokey, 2K26, 436 downloads
   https://www.prowrestlingmods.io/file/20260815085704981
2. Shane McMahon (young) — "SHANE MCMAHON (KOTR '99)" by Jeb, 2K26, 245 downloads
   https://www.prowrestlingmods.io/file/20260813110306741
3. Matt Hardy — "MATT HARDY TNA '26" by Breezus, 2K26, 205 downloads
   Find the file page via:
   https://www.prowrestlingmods.io/mods?game=wwe+2k26&category=character&search=Matt+Hardy&sort=downloads
4. Chyna — "CHYNA SUMMERSLAM 2000" by DivaDash2026, 2K26, 74 downloads
   Find via:
   https://www.prowrestlingmods.io/mods?game=wwe+2k26&category=character&search=Chyna&sort=downloads
5. Lita — "LITA JUNE 2, 2001" by legitboss11221, 2K25, 580 downloads (0 in 2K26)
   Find via:
   https://www.prowrestlingmods.io/mods?game=wwe+2k25&category=character&search=Lita&sort=downloads
6. Stephanie McMahon (2 models) — "STEPHANIE MCMAHON 3/25/2002" by legitboss11221,
   2K25, 553 downloads + "TRIPLE H AND STEPH WM16" pack by AlcLegacy, 2K24, 991
   downloads (0 in 2K26). Find via the PWM Stephanie search.
7. Shane McMahon (older) — "SHANE MCMAHON ATTITUDE ERA COLLECTION" by Jeb +
   brudeboy, 2K26, 196 downloads. Find via the PWM Shane search.
8. Road Dogg — "ROAD DOGG DX '99" by pudabrown, 2K23, 371 downloads (no
   2K26/2K25/2K24 mod exists). Find via the PWM Road Dogg search.
9. Billy Gunn — "BILLY GUNN" by Member 4122, 2K22, 475 downloads (no
   2K26/2K25/2K24 mod exists). Find via the PWM Billy Gunn search. Stock
   fallback exists: Billy Gunn is in 2K26's stock roster, slot 317 — the
   community mod is still preferred.
10. X-Pac — "X-PAC 6-PACK" by Tricky McGee, 2K19, 983 downloads (no 2K26/2K25
    mod exists). Find via the PWM X-Pac search. Note: PWM's X-Pac search is
    glitchy; a newer one under "Sean Waltman" or "1-2-3 Kid" was not fully
    ruled out — try those search terms too.

## Also known from Hunt B

- No JOEMASHUPS mod for any of these wrestlers appeared in the PWM character
  searches (no separate JOEMASHUPS profile search was done — not proof he has
  none).
- SmackTalks is blocked by Cloudflare (4 Turnstile rounds, all reset; fresh
  route refused). Do not chase SmackTalks.
- GameBanana has NO WWE 2K games (search returned only unrelated items).
  Do not chase GameBanana for 2K mods.
