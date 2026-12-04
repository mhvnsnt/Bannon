# WORKLOG — JOEMASHUPS + top WWE 2K modders pull

Ordered by Mars 2026-11-20 ~10:21. Workdir `~/workspace/joemashups-pull/`.

## 2026-11-20 ~10:24 — JOEMASHUPS found
- Search "JOEMASHUPS WWE 2K26 Perry Saturn mod": X/Twitter @JoeMashups (+ @JoeMashupsV2), Pro Wrestling Mods (PWM), Patreon patreon.com/PWMods, YouTube channel. Associated with Pro Wrestling Mods as a featured creator.
- Credits across YouTube Universe Mode videos name his mods: Test, 3MB (Drew McIntyre/Jinder Mahal/Heath Slater), Rhea Ripley, Cora Jade, Bron Breakker, Big E, Dolph Ziggler, El Grande Americano, Undertaker Big Evil, Brock Lesnar, PAC, CM Punk, Zack Ryder '11, Jeff Jarrett '04, Chris Jericho '12, Hooliganz (London/Kendrick), Torrie Wilson, Kelly Kelly, Rated RKO, Kai Cenat & Duke Dennis, Steven Borden, Kenny Omega, Protostar, MJF & Rush, Eddie Guerrero 2005, MFT (Solo Sikoa, Tama Tonga, Tonga Loa, Talla Tonga, JC Mateo), SummerSlam 2026 pack, MITB 2026 pack, Animation Pack (PWM, Nov 1 2026).
- PWM member page fetched live: "Joe", verified creator, 2 staff picks, joined 7 years ago, **640 mods, 1.4M downloads, 4M views**. Recent 2K26 uploads: PAC '26 (featured), Zero Dollar Packs, WM42 Pack, Enjoy The Show Pack.

## 2026-11-20 ~10:24 — Perry Saturn birth data verified
- Wikipedia + TMDB + TheFreeDictionary + Simple Wikipedia + Military Wiki: **Perry Arthur Satullo, born October 25, 1966, Cleveland, Ohio, USA**. Debut Oct 27, 1990. Army Ranger (Desert Storm), bachelor's degree, Killer Kowalski trained. ECW/WCW/WWF/TNA. Titles: ECW World Tag Team x3 (Kronus), WCW World Tag Team, WCW TV, WWF European, WWF Hardcore.
- **Middle-name split:** IMDb + ProFightDB say "Perry ALFRED Satullo"; Wikipedia + TMDB say "Perry ARTHUR Satullo". ProFightDB also lists birthplace Lakewood, Ohio (Cleveland suburb). Flagged in gary-venus.md per the RVD precedent; program method uses Wikipedia → Arthur.
- Numerology computed by hand + verified by script (Bannon's method from numbered_roster.md): Arthur → LP 3, Exp 7, SU 1. Alfred → LP 3, Exp 3, SU 3. Canon name "Gary Venus" own numbers: Exp 6, SU 9.

## 2026-11-20 ~10:25 — Canon-list check (Perry Saturn)
- Bannon repo code search for "Perry": **0 hits**. Perry Saturn is NOT in the repo.
- Local canon files grep (CANON_NAMES_SUGGESTIONS.md, lanes/canon-a/b/c/deep, BOOK_MATCHES.md): no Perry Saturn entry. BOOK_MATCHES.md:306 notes a manifest-only "Saturn" (uncertain identity, not used) — a book-manifest name, NOT Perry Saturn; no conflict with "Gary Venus".
- Canon format source: Bannon repo `canon/godwithin/numbered_roster.md` (fetched live) — method + entry format for the four Numbered guys. gary-venus.md follows it exactly.

## 2026-11-20 ~10:26 — Perry Saturn 2K26 mod: not publicly available
- Searches for a public file (PWM, X, YouTube, SmackTalks, web): no JOEMASHUPS Perry Saturn 2K26 download found. Only showcase posts (Sehara Gaming, Nov 19, 2026).
- PWM Patreon tiers verified (patreonstats + Patreon membership page): Advocate $5, **All-Elite $10 (early access to JoeMashups mods)**, Champion $20, Icon $30. ~$8,500/mo earnings (patreonstats, crawl 139 days old — dated).
- Conclusion: the Saturn mod is early-access gated at $10/mo. NOT purchased (no paid spending without Mars's word). Reported with price + link.

## 2026-11-20 ~10:27 — PWM download mechanics: browser-gated
- PWM file pages are a Nuxt JS shell (2.9 KB HTML, no download link in markup). Text fetch shows "No details available".
- Found the public API base (`https://api.prowrestlingmods.io`) + client token in page source; header is `X-API-Token`. Probed routes `/mods`, `/api/mods`, `/api/files`, `/api/search`, `/api/v1/mods`, `/api/mods-list`, `/api/members/{id}` — all "route could not be found". Real endpoints live in lazy page chunks not fetched. Stopped probing — downloads need a live browser session (+ likely Steam-linked PWM account). Recorded in PROVENANCE.md.

## 2026-11-20 ~10:28 — SmackTalks Perry Saturn (2K23) FOUND + DOWNLOADED
- Search found SmackTalks topic "Tekken57's 2k23 Mods" (https://smacktalks.org/forums/topic/79457-tekken57s-2k23-mods/): "Perry Saturn (based of a 2k19 caw by @peja)" + free MEGA link.
- mega.py install: pip --user blocked by PEP 668; venv worked but mega.py 1.0.8's pinned tenacity 5.x breaks on Python 3.12 (`asyncio.coroutine` removed) — upgraded tenacity to 9.2.1, mega.py imports fine.
- Downloaded 2026-11-20 via mega.py anonymous login: `perry_saturn_2k23_tkn57.rar`, 78,449,271 bytes, SHA-256 `a410fbcb9ca3b5bbd042b207d4fa0919bb7bec066823b5a9bcd962ad2671ddbf`.
- The download exec failed an execution-risk check: archive was hashed only, NOT extracted or opened. Bannon side verifies contents on extraction.

## 2026-11-20 ~10:29 — Other top modders inventoried
- From credits across ~15 YouTube videos + searches: GORILLA/MrCreeperHD (tools + conversions + Def Jam ports), Grix (Discovery, PAID), Vel/Veliction, BIA/urfavorit3trash, DivaDash, JebusCrisps, thirteen, les2theuniverse, Dabas Gaming Station, SES_Head, Breezus, Rev/Revniko, Titavius, Prince (arenas, $10/mo), MrHumphrey, Jakey, Cepheus9112, rgn_3321, Bantam, Nattycatzz, Stassie, Zbo317, Just Seani, WWE 2K GFX, ITIZJACK, Shiiwo, iTwistedSpartan, Mattfeek/MattFick, GTS, ACAK, TRIBUTE (tool), SMashZ, SOYSPARKLES, CANJADEMAE/L2KGAMES, ASYLUM, legitboss11221, TheNattyBee, CrystalKisses, SLynx, OLLIE, CKY_SHVFTY, RealAcky142, CM Grimy, Believe That Arena. See INVENTORY.md §3.
- Also noted: HIHipnosisV1 "Perry Saturn POFO & MOVESET" on PWM (Jan 22, 2023 — moveset only, not a character mod; not pulled).

## Still open (for the parent / follow-ups)
- JOEMASHUPS Perry Saturn 2K26: needs Mars's call on the $10/mo PWM All-Elite tier, or wait for the free public release.
- PWM public-file downloads (PAC '26 + the rest of Joe's 640): need a browser-task agent with a Steam-linked PWM account.
- Mars is sending ONE MORE modder himself (per MEMORY) — not yet received; inventory more modders when it lands.
