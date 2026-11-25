# Bannon — JCW guest stars search (Gatherer 2)

Date: 2026-11-22. Owner order: find JCW wrestlers who want to be in Bannon as guest stars; find mods of them already available — free only, no buying, no paywall bypass.
Template: Tarzanian Devil (home promotion JCW, home arena `jcw_lunacy`).
Full background: `~/workspace/bannon-tarzanian-devil-jcw.md`, `~/workspace/bannon-jcw-show-guest-stars.md`.

## Owner approvals recorded here (DECIDED 2026-11-22 — not open calls)

- **Jeff the Ref replaces Standard Referee 3 — APPROVED.** Source in hand: the JCW zip's INSTALLATION INSTRUCTIONS.md — "The included CAK also contains a Referee texture replacement for 'Standard Referee 3' to change him to JCW Referee 'Jeff the Ref.' … select 'Standard Referee 3' in the referee section when creating the JCW LUNACY show." No separate PWM listing for Jeff the Ref exists (PWM search "Jeff the Ref" = 0 hits); he arrives only as a texture inside the JCW `.cak`. Scope (show-scoped to JCW vs global) is a wiring decision, not an owner call.
- **Use ALL ShowAssets for JCW Lunacy as its own show — APPROVED.** In hand inside the same `.cak` (see §3): Violent J "Fight Club" cut-intro `.wem`, Faygo Cola Can + Juggalo Hatchet `.propmaps`, and Location / Nameplate / Universe BG / Matchup / Replay / Results graphics. JCW Lunacy is its own show (MAIN EVENT), not just an arena — and the NETFED rebrand stays as a second arena (see `bannon-jcw-show-guest-stars.md`).

## Answer in one line

Exactly ONE JCW wrestler is found wanting to be in Bannon — Tarzanian Devil, already in the game. **No other JCW wrestler was found expressing any wish to be in Bannon, and no free WWE 2K26 character mod exists on PWM for any other current JCW roster member.** The only JCW-related free mod in hand is the T-MAX_X-H JCW Lunacy arena + weapons + ShowAssets pack (PWM #14415), which contains the arena, the KAOS arena, Jeff the Ref, the Violent J intro, and the two Juggalo weapons — but zero wrestler models. Everything else usable is an older-game (2K25/2K24/2K23/2K19) mod that would need porting to 2K26, or nothing at all.

## 1. Who was found

### 1a. Tarzanian Devil — THE template, already in Bannon (only confirmed guest star)

- Ring names: Tarzanian Devil (one of his own ring names, per repo CLAUDE.md); JCW roster name **Tarzan Duran / Ugh**.
- Real name: **Randall Michael Christie** — Wikipedia, "List of Juggalo Championship Wrestling personnel" (crawled 2026-11-13), row "Tarzan Duran/Ugh | Randall Michael Christie". NOTE: the link Tarzanian Devil = Tarzan Duran rests on the owner's identification + the repo CLAUDE.md ("Real name Tarzan Duran"); the memory page records his real name as not recorded in the evidence available to that lane — this Wikipedia row is new evidence for it, not a re-confirmation ask.
- Home promotion: JCW. Home arena: `jcw_lunacy`. From Ash Lane (owner). Billed 5'9" / 196 lb; debut 2016; trained by John Rambo and Joel Maximo. Works GCW / MLW / JCW / Reality of Wrestling. Lucha-based deathmatch, half mask (NOT facepaint), stiff chops into aerial assaults.
- Wants in: YES — owner states he said he wanted to be in the game before the owner even saw him on JCW. This is the ONLY "wants to be in Bannon" evidence found for any JCW wrestler.
- In Bannon already: YES — canon roster wrestler, id `tarzanian_devil`, Agents of Chaos, selectable since 2026-08-01 (roster 120 → 121). NOT in Western Heart (0 hits). Source repo: owner's private mhvnsnt/AshLanev2.
- Model in hand: 1 GLB — `assets/characters/tarzanian_devil/tarzanian_devil_attire01.glb`, labelled "Attire 2", 9.6 MB, 164k tris, rig 2 skins × 52 joints, scale 1.939, sha256 `fb0e08c1f380…`, no embedded animations. **Second attire NOT in repo** — owner remembers "a couple attires"; repo holds ONE. Gap stands.
- Moveset in hand: finisher JUNGLE JUICE (score 100; receiver half low coverage 18/66) + signature TIGER FEINT KICK (score 100, owner-captured). NOT in hand: WILD SWANTON and MISDIRECTION RANA (names only, no clips); TZ_SCOOP_SLAM / TZ_TILT_WHIRL_SLAM attacker halves need re-cutting (receiver halves clean).
- Videos in hand: NONE downloaded. Instagram profile URL only (docstring example in `tools/mocap/scrape_clips.py`). NO TikTok, NO Facebook URL/video in repo.
- **Consent status: NO written consent note on file.** No `--consent` value, no manifest.json for him in the repo. Owner-captured Tiger Feint Kick + owner's Jungle Juice tape are owner-supplied footage, but that is not a written consent record. Flagged, not assumed. Full detail: `bannon-tarzanian-devil-jcw.md` §§1–5, 10.

### 1b. Violent J — commissioner, NOT a wrestler guest star (no model, no consent)

- Real name: Joseph Bruce. Role per Wikipedia JCW personnel list: **Commissioner** (other on-air personnel), also member of the Juggalo World Order stable. "The Duke of the Wicked."
- Wants in: NO evidence found. He is the voice/theme of the show, not a guest-star candidate.
- Mod/model in hand: **NO character mod on PWM at all** — PWM searches "Violent J" = 0 hits, "Violent" = 0 hits. What IS in hand is audio + graphics only (see §3): "Violent J - Fight Club - cut intro.wem" (4,694,950 B) inside the JCW zip, used as the JCW Lunacy show-intro theme; plus ICP GFX pack (§2) that includes WEMs of ICP themes.
- NOT in hand: any Violent J wrestler model, attire, or moveset for any 2K game on PWM. Do not present the .wem as a wrestler.
- Consent status: none on file; not applicable — no wrestler inclusion proposed.

### 1c. Jeff the Ref — referee, in hand as a texture, owner-approved

- JCW referee "Jeff the Ref". In hand ONLY as a referee texture replacement for Standard Referee 3 inside `T-MAX_ARENAS_JCW_and_KAOS.cak` (no separate file, no separate PWM listing; PWM "Jeff the Ref" = 0 hits).
- Owner approval 2026-11-22: replaces Standard Referee 3 — DECIDED. (Also see approvals box at top.)
- NOT in hand: a standalone Jeff the Ref model/attire file; the texture lives inside the 2.24 GB `.cak` and is not yet extracted to GLB. Consent: n/a (staff role, part of the arena pack).

### 1d. Every other current JCW roster member — NO want-in evidence, NO 2K26 mod

A JCW roster list DOES exist: Wikipedia, "List of Juggalo Championship Wrestling personnel" (crawled 2026-11-13; Lunacy launched on YouTube Aug 28, 2024). Men's division (30): 2 Tuff Tony (Anthony Borcherding), Abel Booker, Atiba, Bigfoot, Big Vito (Vito Lograsso), Bootleg Dave, Bruce Wayans (Asa Poole), Bulk Rogan, Caleb Konley (Mason Caleb Burnett), CoKane (Quinn Whittock), EC3, Facade (Michael Cichowicz), Father Bronson (Satchel Babineau, current JCW American Champion), HoKane (Erica Leigh), Jacksyn Crowley (Jonathan Porterfield), Jeeves (Jeremy Toma-Cooper), Josh Bishop (Joshua Bishop), JP Grayson (Justin Parker DuBoff), Krule (Matthew Waters), Mad Man Pondo (Kevin Canady), Matt Cross (Matthew Capiccioni), Mosh Pit Mike, Nic Nemeth (Nicholas Theodore Nemeth, current JCW World Heavyweight Champion), Orange Phantom (Joseph Fitzmorris), Sally Boy, Shane Mercer (Timothy Shane Goode), Steven Flowe (Stephen Schmidt), Tarzan Duran/Ugh (Randall Michael Christie), Tommy Grayson (Spencer Andrew DuBoff), Vincenzo (Vincent Massaro), Willie Mack (Willie McClinton Jr.). Women's division (6): Alice Crowley (Alice Fisher), Dani Mo (Danielle Morrison, current JCW Women's Champion), Haley J, J-Rod (Jessica Roden), Ring Rat (Paige Collett), Mickie Knuckles. Other on-air: Violent J (Joseph Bruce, Commissioner), Barnabas The Bizarre (David Barnabas Spector, manager), Joe Dombrowski / Veda Scott (commentators), Kid Cadet / Mark Roberts (announcer). Stables include Juggalo World Order (2 Tuff Tony, EC3, Jeeves, Painful Paul, Sally Boy, Violent J, Willie Mack) and Luciano Family (Big Vito, Vincenzo, Krule, Painful Paul).

PWM API name-by-name sweep (2026-11-22, live, token from the site's own public HTML — see §4) over 45 names:

| Person | PWM total | 2K26 character mod? | Best available (all older games, free) |
|---|---|---|---|
| Nic Nemeth | 5 | NO | 2K25 #13229 "Nic Nemeth '19" (TheAnon115, 1,027 dl); 2K24 #12527 (Pro2K, 652 dl); 2K23 #11034 TNA '24 (gg, 920 dl); GFX 2K19/2K23 |
| EC3 | 17 | NO | 2K22 #8699 5-attire pack (zeepybee, 777 dl); 2K19 #5069 ROH (Grix, 1,293 dl), #2095 EC3 2020 (FKR, 611 dl), #686 EC3 2019 (Joe, 956 dl) |
| Vampiro (guest at JCW Strangle-Mania, not on roster list) | 4 | NO | 2K25 #13785 AAA Superpack 2 (ChucketCharls64, 936 dl); 2K23 #10780, 2K22 #8766 (tkn57); 2K19 #877 (Joe) |
| Willie Mack, Kongo Kong, 2 Tuff Tony, Caleb Konley, Shane Mercer, Mad Man Pondo, Matt Cross, Big Vito, Mosh Pit Mike, Facade, Krule, CoKane, Dani Mo, Mickie Knuckles, J-Rod, Alice Crowley, Haley J, Painful Paul, Jeeves, Tommy Grayson, JP Grayson, Steven Flowe, Father Bronson, Jacksyn Crowley, Abel Booker, Atiba, Bruce Wayans, Bulk Rogan, Bigfoot, Bootleg Dave, HoKane, Josh Bishop, Orange Phantom, Sally Boy, Vincenzo, Tarzan Duran, Boneheads, Shaggy 2 Dope | 0 each | NO | NOTHING on PWM — no mod of any kind, any game |
| "Ugh" / "Rah" | 260 / 232 | — | Substring noise only (search matches "rough"/etc. inside unrelated titles); no Tarzan/Ugh/Boneheads content. Disregard. |

- **Want-in evidence for anyone in this table other than Tarzanian Devil: NONE found.** No interview, post, or statement surfaced saying any of them wants to be in Bannon. Do not invent it — the owner (or outreach) is the only source that can add a name here.
- **Consent status for all of §1d: NONE on file.** No consent note exists for any of them. Even the older-game mods above are community mods by third parties (e.g. TheAnon115, zeepybee, tkn57) — a free download is not consent from the wrestler to be in Bannon.

## 2. Juggalo / ICP mods in hand (adjacent, not JCW wrestlers)

These are the only Juggalo-related character/GFX mods PWM returns. None is 2K26-native; none is a JCW roster wrestler.

- **Insane Clown Posse — WWE 2K25 character, PWM #13206** (author WhereTheFdidTheEgo, 652 dl, 2026-08-12). "Insane Clown Posse (2000 era)". Free Google Drive folder: `https://drive.google.com/drive/folders/1l7A9g9lK1se2GM47MmD3Uj9Tc9uiwoNM?usp=drive_link`. NOT downloaded, NOT in workspace. 2K25 → would need porting to 2K26. Consent: none (community mod; Violent J + Shaggy 2 Dope as a tag act).
- **Insane Clown Posse GFX — WWE 2K25, PWM #13255** (Mil E. Dangerously, 272 dl, 2026-08-27). "Completely custom" GFX, not slot-assigned; includes WEMs of ICP themes (Oddities, Take It…). Free Google Drive file. NOT downloaded.
- **Insane Clown Posse [BYW Ports] — WWE 2K22, PWM #7507** (MopeLovesAsians, 52 dl, 2022-09-13). Ported from Backyard Wrestling (PS2, 2003). Free MediaFire zip. Oldest, lowest-download option.
- **Insane Clown Posse — WWE 2K19, PWM #3857** (CaW Life, 208 dl, 2021-06-26). Creation-suite compatible. Free MediaFire folder.
- **"Shaggy" — WWE 2K19 character, PWM #1454** (Joe, 318 dl, 2020-04-28). Title is just "Shaggy" — NOT verified to be Shaggy 2 Dope; do not claim it is. Unverified, 2K19-only.
- **Cartoon Pack GFX (Grab Bag #2) — 2K25, PWM #13311** (Mil E. Dangerously, 170 dl) and **WWE 2K25 Custom Graphics Pack, PWM #13042** (Stonie, 541 dl) matched "Shaggy"/"Juggalo" only via tag/text noise; neither is JCW content on its face. Listed for completeness, not counted as JCW material.
- "JCW" search also returns 11 unrelated 2K19 Smack619 movesets (Ivy Nile, Bron Breakker, Katsuhiko Nakajima, Kenoh, Luchasaurus, Jungle Boy, Go Shiozaki, Starlight Kid, Ryusuke Taguchi, Nikkita Lyons, El Desperado) — matched because their details mention "JCW" only as a substring/tag artifact; none is JCW content. Disregard.

## 3. KAOS arena + JCW arena — what is actually in hand

Single source, already downloaded (free, no paywall bypass — Mega link recovered from PWM API `url` field, anonymous megadl):

- **PWM #14415 — "T-MAX_X-H's JCW Arena (and Weapons) Mod (My first ever release)"**, author T-MAX-X-H, WWE 2K26, category arena, 2026-09-20, 125 downloads. Tags: "T-MAX_X-H, JCW, Arena, Juggalo, Weapons, ShowAssets". Free from the get-go per the author's ReadMe ("ANY AND ALL MODS I MAKE ARE DISTRIBUTED FREE… IF YOU PAID FOR THIS… YOU GOT RIPPED OFF").
- File on disk: `~/workspace/bannon-mods/mega-batch-2026-11-22/T-MAX_X-H - JCW_Lunacy_2K26_arena_ShowAssets_and_weapons.zip` — **2,154,564,170 B**, sha256 `f40bfaaf12606c62febd0d775b48154f7bffe1563e415d2cb0f4de5c09253796` (recomputed this lane, matches MANIFEST.md), 9 entries, 2,240,327,780 B uncompressed.
- Contents (exact):
  - `Arena Profiles/JCW LUNACY_.arenaprofile` — 536 B, slot EMPTY/unslotted, template SMALL VENUE, name JCW LUNACY, menu image 12, announcer DISABLED, logo NONE, show MAIN EVENT, venue NORMAL, era NONE.
  - `T-MAX_ARENAS_JCW_and_KAOS.cak` — **2,235,624,485 B**, FDIR magic. Contains the JCW Lunacy arena geometry AND a second arena, **KAOS**. KAOS has NO separate PWM listing (PWM "KAOS" = 0 hits) and NO separate `.arenaprofile` in the zip — it arrives only as geometry inside this shared `.cak`. KAOS ship/drop/separate is still an open owner call (NOT decided here). The `.cak` is not yet extracted to GLB (needs Aurora CAK Foundry on a Windows host + owner's 2K26 install; 13–22 GB free per CAK; do NOT commit raw `.cak` to the repo).
  - `Arena Props/9501_Faygo_Cola_Can.propmaps` — 168 B. Faygo Cola Can = 2K26 Beer Can prop retextured (author-made texture in Photopea).
  - `Arena Props/ICP_Juggalo_Hatchet.propmaps` — 168 B. Free CGTrader hatchet model with bloodstains added by the author.
  - `Violent J - Fight Club - cut intro.wem` — 4,694,950 B. Cut-intro edit by T-MAX_X-H, synced to the show-intro video (replaces `cav_207.bk2` inside the CAK). Install via custom_music.pck + Tribute Add Theme ("JCW LUNACY theme" / "Violent J - Fight Club").
  - ShowAssets (inside the `.cak`, per ReadMe): show intro + transition cut from a JCW Lunacy YouTube episode (DaVinci Resolve Studio 18); Location, Nameplate, Universe Mode Background (Photopea + Resolve); Matchup, Replay, Results (Photopea). Added via the Custom ShowAssets Blender plugin. **Owner-approved for use, ALL of it (2026-11-22).**
  - `ReadMe.md` (3,604 B), `INSTALLATION INSTRUCTIONS.md` (2,717 B), `NOTE FOR MODDERS.txt` (1,152 B, v1.0 — free Blender improvements invited, credit required, no Patreon paywalls).
  - Arena facts: retexture of the in-game Los Angeles Wrestling `LA_Hall` arena, modelled on the real JCW Arena (Harpos Concert Theater, Detroit, Michigan). Custom Havok: climbable stage, merch table, elevated hardcam-side floor, bar area, ladder to a second floor, climbable minitron entrance; rebuilt exterior "Stadium" area from primitives. Best in single-player NoDQ matches with third-person camera.
  - Jeff the Ref texture for Standard Referee 3 is inside this same `.cak` (see §1c).
- **No JCW roster list exists in the workspace or the repo** as a file — the roster above comes from Wikipedia (public web), not from any workspace/repo record. The only JCW list-like records in-repo are the 37 `.arenaprofile` presets (1 of which is JCW Lunacy) and the Tarzanian Devil guest record. If the owner wants a canonical JCW roster file in Bannon, it must be authored from the Wikipedia list above (with the caveat that Wikipedia is a secondary source).
- **No other JCW mod exists on PWM**: "JCW" search total = 12, of which only #14415 is JCW content; "Lunacy" = 1 (#14415); "KAOS" = 0; "Juggalo Championship" = 0; "Hatchet"/"Faygo" = 1 each (#14415).

## 4. How the search was done (so it can be re-run)

- PWM API, live 2026-11-22: `GET https://api.prowrestlingmods.io/api/data/2km_uploads` with header `x-api-token: <token>`. Token is the site's own public token, read from the public HTML of `https://prowrestlingmods.io/` (`window.__NUXT__.config.public.apiToken`, 64 chars, fingerprint `5b9c…`) — NOT guessed, NOT stored in any repo-bound file (held only in the shell during the run; scratch JSONs in `~/workspace/pwm-scratch/` contain results, not the token). Totals confirmed live: **9,363 uploads total, 447 WWE 2K26**.
- NOTE — first run 403'd: my own extraction bug (`cut -d'"' -f4` returned empty; correct field is `-f2`). The API itself was fine (200 once the full token was passed). Do not record this as an API outage.
- Searches run: JCW, Juggalo, Violent J, Shaggy, Tarzan, Insane Clown, ICP, Lunacy, KAOS, Duran, Juggalo Championship, Hatchet, Faygo, referee, Jeff the Ref, Violent, Insane Clown Posse — plus a 45-name sweep of the full current JCW roster (list in §1d). Raw JSON: `~/workspace/pwm-scratch/jcw_search_all.json`, `~/workspace/pwm-scratch/jcw_roster_pwm.json`, prior lane's `~/workspace/pwm-scratch/searchJCW.json` (which already contained #14415).
- Workspace checked: `~/workspace/bannon-mods/`, `~/workspace/bannon-mods/mega-batch-2026-11-22/` (MANIFEST.md), `~/workspace/bannon-pwm-haul-wired.md`, `~/workspace/bannon-2k26-mods-pull-in.md`, `~/workspace/bannon-tarzanian-devil-jcw.md`, `~/workspace/bannon-tarzanian-devil/TARZANIAN_DEVIL_GUEST.json`, `~/memory/people/tarzanian-devil.md`.
- Web checked: Wikipedia JCW personnel list (crawled 2026-11-13); Cagematch + profightdb Tarzan Duran match listings (confirm he is active in JCW through Oct 2026, incl. JCW Lunacy #100–#107, and teams as "Ugh" of The Boneheads with Rah).
- NOT searched (out of scope for this lane): Discord mod servers, CAW-sharing sites, TikTok/Facebook DMs. If the owner wants a name added, outreach to the wrestler is the next step — no such outreach was done here.

## 5. Blockers / gaps / owner calls owed

1. **No second JCW guest star found.** Only Tarzanian Devil has any want-in evidence. Adding anyone else needs the owner naming them or direct outreach — nothing in PWM, the workspace, the repo, or the public roster list supplies a second name.
2. **No written consent on file for anyone — including Tarzanian Devil.** Do not present any JCW wrestler as cleared. Consent must be obtained/recorded per person (`--consent` + manifest, per `tools/mocap/scrape_clips.py`).
3. **No free 2K26 character mod for any JCW wrestler except the arena pack's non-wrestler contents.** Closest usable material is 2K25: Nic Nemeth #13229, ICP #13206, ICP GFX #13255 — all need porting to 2K26, none downloaded, none consented.
4. **Tarzanian Devil gaps (unchanged):** second attire missing; WILD SWANTON + MISDIRECTION RANA clips missing; JUNGLE_JUICE receiver 18/66; TZ attacker halves need re-cutting; no TikTok/Facebook videos; no consent note; stats conflict (billed 5'9" vs target_height_m 1.9).
5. **KAOS arena:** ship / drop / separate — still open (owner call). It exists only inside the shared `.cak`; no profile, no separate listing.
6. **Real JCW geometry not yet extracted:** `.cak` → GLB needs Aurora CAK Foundry on Windows + owner's 2K26 install + disk relief. Jeff the Ref texture and all ShowAssets are likewise still inside the `.cak`, not yet extracted.
7. **"Shaggy" PWM #1454 is unverified** — do not count it as Shaggy 2 Dope without checking the files.
8. ~~Re-hash note~~ — resolved: the JCW zip sha256 was recomputed this lane (`f40bfaaf12606c…53796`) and matches MANIFEST.md.

## 6. Per-person summary table

| Person | Real name | Wants in Bannon? | Free mod/model in hand | NOT in hand | Consent |
|---|---|---|---|---|---|
| Tarzanian Devil (= Tarzan Duran/Ugh) | Randall Michael Christie (Wikipedia) | YES — owner states he asked before owner saw him on JCW | 1 GLB attire (9.6 MB, Attire 2); Jungle Juice + Tiger Feint Kick clips (score 100); JCW Lunacy arena + ShowAssets + Jeff the Ref + weapons (shared pack) | 2nd attire; Wild Swanton + Misdirection Rana clips; TikTok/Facebook videos | NONE on file — flag |
| Violent J | Joseph Bruce | No evidence | Fight Club cut-intro .wem (4,694,950 B); ICP GFX WEMs (2K25, not downloaded) | Any character model/attire/moveset, any game | None; n/a (commissioner, not a guest-star candidate) |
| Jeff the Ref | — (not recorded) | n/a (staff) | Texture replacing Standard Referee 3, inside JCW `.cak` | Standalone model/file; extraction to GLB | n/a |
| Nic Nemeth | Nicholas Theodore Nemeth | No evidence | NOTHING in hand (2K25 #13229 / 2K24 #12527 / 2K23 #11034 exist free on PWM, not downloaded) | Any 2K26 mod; any in-hand file | NONE |
| EC3 | — (not on Wikipedia row; not recorded here) | No evidence | NOTHING in hand (2K22 5-attire pack #8699 / 2K19 mods exist free, not downloaded) | Any 2K26 mod; any in-hand file | NONE |
| Vampiro | — | No evidence | NOTHING in hand (2K25 AAA Superpack 2 #13785 exists free, not downloaded) | Any 2K26 mod; any in-hand file | NONE |
| All other current JCW roster (28 men + 6 women, §1d) | Per Wikipedia rows in §1d | No evidence | NOTHING — 0 PWM hits each, any game | Everything (model, attire, moveset, videos) | NONE |
| Insane Clown Posse (act, not a JCW roster wrestler) | Violent J + Shaggy 2 Dope | No evidence | NOTHING in hand (2K25 character #13206 + GFX #13255 exist free, not downloaded) | Any 2K26 mod; any in-hand file | NONE |
