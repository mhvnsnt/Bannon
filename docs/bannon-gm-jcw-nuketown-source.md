# GM Construct / JCW / NetFed / Nuketown / Sandlot — where did they come from?

Owner question, 2026-11-22: "GM Construct, JCW, NetFed, Nuketown, Sandlot — where are they from, did they come from WWE or from WWE files or from my book, where did those files come from, you said they come from files parallel mappings, where did they come from?"

## Short answer, in plain words

None of the five names came from your books. Three of them came from the **WWE 2K26 modding community** — they are names of community-made arena packs / arena profiles for WWE 2K26, not names from the WWE game itself and not names from your books. The other two — NetFed and Sandlot — are **Bannon's own brand names** (from Bannon's 17-brand list, which comes from the books' promotions). The "→" arrows — JCW → NetFed, GM Construct → Proving, Nuketown → Sandlot — were **Bannon's own parallel-mapping table**, made by an earlier agent: it took a community arena and said "this community arena looks most like this Bannon brand, so rebrand it to that brand." That table is in `bannon-branded-rings-rebrand.md` §4.2, not in any WWE file and not in any book.

So: the left-hand side of each arrow is community mod stuff; the right-hand side is Bannon canon; the arrow itself is Bannon's own proposal, not a WWE fact and not a book fact. The owner was right to ask — and right that the GM Construct / JCW → NetFed / Nuketown → Sandlot items have no meaning to him. Drop them as assignments; they were file-reading, not his books.

## 1. GM Construct — community 2K26 arena profile, NOT WWE, NOT the books

- **What it is:** one of the 37 real `.arenaprofile` files in Bannon at `assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json`. Its profile name is `GM CONSTRUCT`, show field `MAIN EVENT` / none, and field [42] says it is a "Variant of slot 670" — i.e. a construct/template arena, not a branded show arena.
- **Exact source in the repo (live GitHub search, `mhvnsnt/Bannon` @ `eb352e4`):**
  - `docs/2K26_ARENAS.md` — "Recovered from 5 mod packs (ERAS 2K26, Arenas Free Pack #1 byRev, WrestleMania 42 by MF, JCW Lunacy by T-MAX, **GM Construct**)."
  - `docs/2K26_ARENAS.md` — "| [42] | **Variant-of slot — confirmed:** … **GM CONSTRUCT → 670**; 0 = standalone | confirmed |"
  - `docs/2K26-COVERAGE.md` §6 — "The 37 `.arenaprofile` files are **community mod-pack profiles** (byRev, ERAS 26 V4, T-MAX_X-H, WrestleMania 42 MF, **GM Construct**) — **not data extracted from the game's CAKs**."
  - `docs/2K26_SHOWS.md` — show `MAIN EVENT` / none "(JCW Lunacy, GM Construct)".
- **Workspace copies:**
  - `~/workspace/bannon-branded-rings-rebrand.md:40` — "| GM Construct | GM CONSTRUCT | Variant of slot 670 |"
  - `~/workspace/bannon-2k26-mods-pull-in.md:95` — "37 real 2K26 arena profiles … recovered from ERAS 2K26, Arenas Free Pack #1, WrestleMania 42, JCW Lunacy, **GM Construct**."
  - `~/workspace/bannon-2k26-mods-pull-in.md:181,198` — "Mega downloads (**gm_construct**, CleanSuds Stardom, JCW Arena, …)" — the pack itself is still on Mega, not yet pulled.
  - `~/workspace/bannon-2k26-data-live-wiring.md:216` — "the 37 profiles are community mod-pack files (byRev FREE PACK, ERAS 26 V4, T-MAX JCW Lunacy, WM42 MF, **GM Construct**). Real, decoded, useful — but do not present them as extracted CAK geometry."
- **Verdict:** (b) mod pack name — a community-made `.arenaprofile` pack for WWE 2K26. Not WWE's own game files (not from a CAK), not the books.
- **The "GM Construct → PROVING GROUND" arrow:** Bannon's own proposal in `bannon-branded-rings-rebrand.md:223` — "GM/construct = developmental construct" so it would rebrand to PROVING GROUND. That reasoning is the agent's, not a file's, not a book's.

## 2. JCW Lunacy — community 2K26 arena mod pack, NOT WWE, NOT the books

- **What it is:** a community mod pack by **T-MAX** (T-MAX_X-H) for WWE 2K26 — an arena called `JCW LUNACY`, show `MAIN EVENT`, announcer DISABLED. JCW here is Juggalo Championship Wrestling — a real-world indie promotion, not a Bannon book promotion.
- **Exact source in the repo:**
  - `docs/2K26_ARENAS.md` (same line as above) — recovered from 5 mod packs, one of them "JCW Lunacy by T-MAX".
  - `docs/2K26_SHOWS.md` — show `MAIN EVENT` / none "(JCW Lunacy, GM Construct)".
  - `docs/2K26-COVERAGE.md` §6 — 37 profiles are community mod-pack profiles, one source listed as "T-MAX_X-H".
- **Workspace copies:**
  - `~/workspace/bannon-branded-rings-rebrand.md:39` — "| JCW Lunacy (T-MAX) | JCW LUNACY | Announcer DISABLED, show MAIN EVENT |"
  - `~/workspace/bannon-2k26-show-universe-island.md:95` — "The JCW Lunacy mod pack's 'ShowAssets' are an arena profile + propmaps + a `.cak` + an intro `.wem` — no show file."
  - `~/workspace/bannon-2k26-mods-pull-in.md:92` — "T-MAX_X-H's JCW Arena (and Weapons) | 125 [downloads] | Mega `kgthxKSD` | BLOCKED — Mega".
  - `~/workspace/bannon-2k26-mods-pull-in.md:95` — same 37-profile recovery line as GM Construct.
- **Verdict:** (b) mod pack name — a community-made arena pack for WWE 2K26 by T-MAX. Not WWE's own game files, not the books.
- **The "JCW Lunacy → NETFED" arrow:** Bannon's own proposal in `bannon-branded-rings-rebrand.md:222` — "Catalog: NETFED parallel is 'GCW/internet indies — chaotic spot-fests'. JCW Lunacy is the closest fit; announcer DISABLED fits an indie show. Proposal — owner call". The "parallel" is Bannon's own catalog entry (`docs/arenas/ARENA_CATALOG.md` / `docs/ARENA_MAP_WWE.md`), not a WWE file and not a book line.

## 3. NetFed — Bannon's own brand, from the books' promotions

- **What it is:** one of Bannon's 17 canon brands — NetFed, "GONE VIRAL", `#2980f0`, FourSided 18 ft, arena preset `netfed.json` (Warehouse).
- **Exact source:**
  - `~/workspace/bannon-ottr-promotions-arenas.md:129` — "| 16 | **NetFed** (internet indies) | — | — (no direct book venue) | `netfed.json` | FourSided 18 ft | `#2980f0` |"
  - `~/workspace/bannon-ottr-promotions-arenas.md:332` — "NetFed | `netfed.json` — Warehouse, `#2980f0`, GONE VIRAL | FourSided 18 ft | No book venue/event: **gap**"
  - `~/workspace/bannon-branded-rings-rebrand.md:113` — NETFED brand row in the 17-brand table.
  - Repo: `docs/arenas/ARENA_CATALOG.md` (17 presets) and `assets/images/bannon_show_images.json` (17 brands).
- **Verdict:** (d) Bannon's own brand — one of the 17 OTTR promotions. It did NOT come from WWE files. Its book grounding is thin (no direct book venue — recorded as a gap in the OTTR map), but it is a Bannon brand, not a WWE/mod name.

## 4. Nuketown — community 2K26 mod arena by Prince, NOT WWE, NOT the books

- **What it is:** a Call of Duty Nuketown map rebuilt as a WWE 2K26 arena by modder **Prince** (PrinceUnmatched) — "Call of Duty Nuketown map in 2K26, full collision, climbable truck/sign/balcony/fence, mannequin weapons + L96A1 sniper, ring in the middle of the street. Replaces Wrestling Convention / NXT Parking Lot."
- **Exact source:**
  - `~/workspace/bannon-paid-mods-watchlist.md:29` — "| **Nuketown Brawl / Arena** | Call of Duty Nuketown map in 2K26 … | **$10/month tier for arenas** (per GameRant) | https://gamerant.com/wwe-2k26-mod-nuketown-call-of-duty/ ; https://www.patreon.com/PrinceUnmatched/posts/nuketown-brawl-166764710 |"
  - `~/workspace/bannon-branded-rings-rebrand.md:87` — "| Nuketown (Call of Duty map, Prince) | Call of Duty Nuketown, standard WWE ring in the street | Paid — Prince's Patreon, $10/month tier for arenas. Watchlist, not pulled |"
  - `~/workspace/bannon-2k26-mods-pull-in.md:173` — "Prince ($10/mo — 2K26 arenas incl. **Nuketown**, Rust MW2, 2002 Raw/SmackDown climbable arenas, …)"
  - A GitHub code search for "Nuketown" in `mhvnsnt/Bannon` returned no usable hit in this lane (empty result) — consistent with Nuketown being a paid Patreon mod, not a file in the repo.
- **Verdict:** (b) mod pack name — a paid community mod arena for WWE 2K26 (Prince, $10/mo Patreon, watchlist, NOT pulled). Not WWE's own game files, not the books. Its branding is Call of Duty, not WWE and not Bannon canon.
- **The "Nuketown → SANDLOT" arrow:** Bannon's own proposal in `bannon-branded-rings-rebrand.md:224` — "Sandlot is the outdoor/backyard brand. Proposal — owner call; also paid ($10/mo Patreon) so it sits on the watchlist either way". Again, the agent's proposal, not a file or a book.

## 5. Sandlot — Bannon's own brand, from the books' promotions

- **What it is:** one of Bannon's 17 canon brands — Sandlot, "BACKYARD WARFARE", `#b8862f`, the outdoor/backyard brand.
- **Exact source:**
  - `~/workspace/bannon-ottr-promotions-arenas.md:269` — listed among the 17 presets: "IRONDOJO, **SANDLOT**, OCTAGON, LEGACY, NETFED, PROVING, STICKUP, HOLLYWOOD, …"
  - `~/workspace/bannon-branded-rings-rebrand.md` §2 — SANDLOT brand row (BACKYARD WARFARE).
  - Repo: `docs/arenas/ARENA_CATALOG.md` (17 presets), `assets/images/bannon_show_images.json`.
- **Verdict:** (d) Bannon's own brand — one of the 17 OTTR promotions. Not from WWE files.

## Where "parallel mappings" came from

The phrase the owner heard — "files parallel mappings" — is Bannon's own rebrand table, **`bannon-branded-rings-rebrand.md` §4.2** (workspace) / the repo's `docs/ARENA_MAP_WWE.md` + `src/data/arena_reskin.ts` "real-world parallel" column. It is a table an agent built that says, for each outside arena, "which Bannon brand does this look most like?" It is **not** a WWE file, **not** a 2K26 file, and **not** a book file. The three arrows in question are all in that table:

- `bannon-branded-rings-rebrand.md:222` — JCW Lunacy → NETFED (proposal, owner call)
- `bannon-branded-rings-rebrand.md:223` — GM Construct → PROVING GROUND (proposal, owner call)
- `bannon-branded-rings-rebrand.md:224` — Nuketown → SANDLOT (proposal, owner call)
- `bannon-branded-rings-rebrand.md:283` — item 5 in the gaps list: "JCW Lunacy → NETFED? GM Construct → PROVING GROUND? Nuketown → SANDLOT? (Proposals in §4.2. Awaiting owner.)"

## Bottom line for the owner

- **GM Construct:** community 2K26 mod-pack arena profile. Not WWE, not your books.
- **JCW Lunacy:** community 2K26 mod-pack arena by T-MAX. Not WWE, not your books.
- **Nuketown:** paid community 2K26 mod arena by Prince ($10/mo, Call of Duty map). Not WWE, not your books, not pulled.
- **NetFed / Sandlot:** Bannon's own brands (17-brand list). Not WWE.
- **The arrows:** Bannon's own proposal table, not a file from WWE and not from your books. Drop them — the owner already said they have no meaning to him.
