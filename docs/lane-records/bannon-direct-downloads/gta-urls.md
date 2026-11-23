# GTA re-download targets — direct-download attempts

The GTA re-download browser task (7834f778, 1h29m) failed with 0 downloads —
the browser kept breaking (connection_lost, broker timeouts). But it confirmed
the pages and direct links below. Try curl on each: gta5-mods download URLs
(the /download/<id> pattern) redirect to a CDN file link — follow redirects
and verify the byte count on disk before counting anything.

Download into ~/workspace/gta-mods/ with clean names.

## Confirmed pages + direct links

1. Ryu Hayabusa (From Nioh) 1.0 by diego4fun2k24 — 698 downloads, 22.2 MB,
   5.0/5 stars, add-on ped, uploaded Jan 31, 2025. Another Trap Shinobi ninja
   option.
   Page: https://www.gta5-mods.com/player/ryu-hayabusa-from-nioh
   Direct: https://www.gta5-mods.com/player/ryu-hayabusa-from-nioh/download/180227
   Expected size: 22.2 MB.
2. Will Smith Men in Black [Add-On Ped] by Barak101 — 4.82 stars, 6,426
   downloads, 125 likes.
   Page: https://www.gta5-mods.com/player/will-smith-men-in-black
   Find the /download/<id> link from the page, then download. Size unknown —
   verify by a complete download (check the archive opens).
3. Travis Scott [Add-On Ped / FiveM] 3.0.0 by Ze-Krush — RE-DOWNLOAD (the
   earlier download was a 130-byte stub, NOT counted).
   Page: https://www.gta5-mods.com/player/travis-scott-replace
   Find the /download/<id> link from the page. Must be a real archive, not
   130 bytes.

## Not yet located (page URLs unknown — search gta5-mods for them)

4. Will Smith Mike Lowrey [Add-On Ped / FiveM] 2.0 by raviabhishek1 — 2,179
   downloads, 23 likes. Page URL could not be obtained (browser inspection
   broke). Search https://www.gta5-mods.com/search/Will%20Smith for it.
5. Will Smith [Add-On Ped] 01 by PhxSoul — 5.0 stars, 671 downloads, 11
   likes. Page URL not obtained. Same search page as #4.
6. Donald Trump Pack [Add-On Ped] by Darth Elgor — 23,690 downloads, 4.82
   stars (from the earlier hunt). Search gta5-mods for "Donald Trump Darth
   Elgor".
7. Elon Musk [Add-On Ped] by Darth Elgor — 4,513 downloads, 4.7 stars (from
   the earlier hunt). Search gta5-mods for "Elon Musk Darth Elgor".

## Also seen (not requested — only grab if trivial)

- Soy Leyenda: Will Smith [HD] by Kisko — 4.63 stars, 1,047 downloads.
- Will Smith Franklin Skin by Akura | HD — 4.06 stars, 861 downloads.

## Not attempted by the browser task (needs a healthy browser or a direct search)

New searches for Kodak Black, Pusha T, Young Thug, Lil Keed, ASAP Rocky,
BeatKing, Terrence Howard, Basquiat, Vincent van Gogh, Frida Kahlo, Rihanna,
Melissa Santos, Steve Urkel / Jaleel White on gta5-mods.com, forum.cfx.re
(FiveM forums) and GTAinside. If your curl approach works on gta5-mods search
pages, try the searches for these names too — but the 7 downloads above come
first.
