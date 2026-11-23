# BK2 videos + generative book videos + voiceovers — replacing ALL 2K parts in Showcase, Universe, Island

Date: 2026-11-22. Owner direction: the BK2 videos — how can you make BK2s, or how
can we make, using generative stuff, pretty much our book stuff that goes to each
match in between, you know how WWE 2K does their Showcase and stuff, and pretty
much make the videos to go in between that'll show all the stuff, the story, and
then get like voiceovers and all that, pretty much all the stuff just how 2K does
it, and replace all the 2K parts with actual stuff that feels like a real
commercial industry-standard video game to replace all the stuff that would be in
those 2K modes. Same thing for anything in Universe mode, the Island mode, all of
that stuff — literally pull in all their files and code and all their animations
and just how everything goes in their shit, and then just set it up how my book
and how my game would do it.

Sources: `bannon-story-mode-cutscene-videos.md` (MP4 plan), `bannon-story-mode-showcase-base.md`
(85 Showcase matches, 88 slots), `bannon-story-mode.md`, `bannon-2k26-show-universe-island.md`
(28 systems, 12 at score 1, 0 at score 2), `bannon-hidden-assets-unhidden.md` (219 .bk2,
5.45 GB). Web research 2026-11-22: RAD Game Tools Bink FAQ / Bink page, Wikipedia Bink
Video, ME3Tweaks Legendary Explorer Bink guide, VideoHelp RAD Video Tools 2026.11,
The AI Future / TechPilot / andrew.ooo / Bland.ai open-TTS comparisons (Nov 2026),
WorthPlaying / Operation Sports / ComicBook / Xbox / VGC on 2K26 Universe + Island.

## 0. Plain-words answer first

- **Yes, you can make BK2s.** The tool that makes them is free to download
  (RAD Video Tools). The catch is the licence, not the tool: RAD/Epic say you
  cannot use their Bink encoder for any commercial use without a licence.
  Bannon is a web/phone game, and a web browser cannot play a `.bk2` at all —
  so Bannon should **generate MP4s and ship MP4s**, and only make `.bk2` files
  if a native/PC/Unreal build ever needs them, or to drop a replacement video
  into a modded 2K install. That is the whole decision in one paragraph.
- **The videos between matches** are generated MP4s, 8 seconds each, 3 per
  Story Mode chapter (intro, in-between, post-match), from the books — using
  the free generators already picked (Google Flow / Veo 3.1 Lite for quality,
  Seedance 2.0 for volume, Wan 2.2 local for unlimited). Never generate the
  wrestling itself — that part is real-time render (RTR), in-engine, from how
  the match goes in the book.
- **Voiceovers** are free too, and unlimited if done locally: Kokoro-82M
  (Apache 2.0, runs on a CPU, 54 voices) for the bulk narration, Qwen3-TTS
  (Apache 2.0, clones a voice from a 3-second sample) for per-character
  voices — using original Bannon voices the owner approves, never a real
  wrestler's voice without consent. ElevenLabs free (10,000 credits/month,
  ~10 minutes) and Gemini TTS free tier are the quality check / hero lines
  only, because ElevenLabs free has no commercial licence.
- **All three modes get the same treatment:** pull 2K's files/code/animations
  exactly as the base, then replace every piece of content — people, arenas,
  story, videos, voices, menu images — with the books / Bannon, keeping
  2K's setup (menus, chapter flow, objectives, sim, quests) exactly. §5 is
  the full replacement matrix for Showcase, Universe and Island.

---

## 1. How to make BK2s

### 1a. What a BK2 is

Bink Video 2, files ending `.bk2` (also `.bik2`). Proprietary format by RAD
Game Tools, now Epic Games Tools (Epic bought RAD on 2021-01-07). Hybrid
block-transform + wavelet codec, 16 encoding techniques, resolutions 320×240
up to 4K, 500 kbit/s–200 Mbit/s, optional alpha channel, built-in VBR
psycho-acoustic audio codec (up to 15:1). Licensed in 16,000+ games.
Magic bytes `KB2`. WWE 2K20/2K22/2K24 list "Cutscenes: Bink Video"
(PCGamingWiki); MobyGames lists Bink Video for 2K24/2K25; 2K26 follows the
same series middleware. In hand for Bannon: **219 `.bk2` videos, 5.45 GB**,
still unextracted from bf01/02/03 — WWE's pre-rendered videos (intros,
Showcase footage, menu loops, titantron content). FFmpeg / libavcodec can
decode Bink 1; **Bink 2 is NOT supported by FFmpeg** (Wikipedia, 2026).
There is no free open-source BK2 encoder or decoder.

### 1b. The three ways to make a BK2 (all verified 2026-11-22)

| Route | What it is | Cost / licence | How it works |
|---|---|---|---|
| **A. RAD Video Tools (the official tool)** | Free download from radgametools.com, current version **2026.11** (2026-11-01, 1.4 MB, Windows; Mac version too). Listed as Freeware on VideoHelp. Reads MP4/MOV/WMV/AVI via Windows Media Foundation + Apple ProRes (incl. HDR + alpha). | **Tool is free to download. Encoder licence is NOT free for commercial use.** RAD FAQ, verbatim in substance: "in no case can you use our Bink encoder for any commercial use without a license (whether or not you use our Bink decoder player or SDKs)." Non-commercial distribution: free **if** you ship it with a RAD player that shows the RAD Game Tools credit and you do not hide the notice. Commercial (SDK / per-product or per-site licence): price is not published — email/call RAD/Epic (425.893.4300) for a quote. | Import MP4 → click **"Bink It"** → adjust compression (quality / data rate, two-pass in 2026.11) → output `.bk2`. Batch Editor built in for a whole folder. Also exports MP4 / PNG / TGA / BMP / JPEG / OpenEXR image sequences + WAV audio, and can compile a video to an EXE with a built-in player. Adobe Premiere / Media Encoder exporter plugin included. |
| **B. Unreal Engine — Bink2ForUnreal.exe (the free-to-use Bink 2 compressor)** | Epic folded Bink into Unreal Engine after buying RAD. The Bink 2 compressor ships inside Unreal Engine. | Free to use via the Unreal Engine development kit (per the ME3Tweaks / Legendary Explorer guide, verified by the community: "a free-to-use Bink 2 compressor is now accessible via the Unreal Engine development kit"). Same commercial-licence rule as Route A applies if the output is shipped commercially — the compressor being free to access is not the same as a commercial distribution licence. | Download Unreal 4.27 (the version the guide pins, 2022.05 tooling) via Epic Games Launcher → `UE_4.27\Engine\Binaries\ThirdParty\Bink\Bink2ForUnreal.exe` — copy that one file elsewhere. Newer UE5 builds also ship Bink tooling, but pin the version and record it; do not assume a newer build's output plays in an older slot. |
| **C. Adobe Premiere / Media Encoder plugin** | Bink exporter plugin, included with RAD Video Tools. | Same licence as Route A. | Export directly from Premiere / Media Encoder to `.bk2`, same settings as Route A. Best route if the cutscene is already being edited in Premiere/CapCut-style timeline work. |

**Do NOT use:** "free BK2 converter" websites or repacked RADTools downloads
from forums — the official download is radgametools.com (RADTools.exe,
archive password "RAD" on the ME3Tweaks mirror). A Bink DLL copied from
another game will crash the target game (RAD FAQ: "Bink DLLs are NOT
replaceable") — the encoder and the player are different things.

### 1c. The exact MP4 → BK2 workflow (when a BK2 is actually needed)

1. Master the video as MP4 first (see §2): 1280×720 (phone) or 1920×1080
   (desktop), 24 or 30 fps, H.264, ~8 Mbit/s, audio 48 kHz stereo WAV/ AAC.
   Bink's own guidance: 1,200 kbit/s is enough for 1280×720p.
2. On a Windows VM (RAD Video Tools is Windows/Mac; the VM route the owner
   approved): install RAD Video Tools 2026.11, import the MP4, click
   "Bink It", set data rate / quality, enable two-pass (2026.11 default),
   set audio to Bink's built-in VBR audio codec.
3. Output `NAME.bk2`, same filename as the WWE slot it replaces (e.g. the
   Showcase intro slot for that chapter). Play it back in the Bink Player
   that ships with RAD Tools — check by eye: no blockiness, audio in sync,
   alpha only if the slot needs it (most Showcase movies do not).
4. Record in the registry (`CUTSCENES.json`, §2e): source MP4, BK2 settings,
   data rate, duration, licence note.
5. **Do not ship the BK2 in the web/PWA build.** See §1d.

### 1d. The decision: Bannon ships MP4, not BK2 — and why

| | MP4 (H.264) / WebM (VP9) | BK2 |
|---|---|---|
| Plays in a browser / on a phone (PWA) | **Yes, natively** — HTML5 `<video>`, no plugin, no licence | **No** — no browser decodes BK2; no WebAssembly Bink 2 player ships with Bannon |
| Licence to ship | None — H.264/WebM are web standards | Commercial licence required (RAD/Epic, per-product/site, price on application) |
| File size (8 s, 720p) | ~8 MB at 8 Mbit/s | Similar at ~1,200 kbit/s for 720p (smaller), but irrelevant if it cannot play |
| What WWE does | N/A — WWE is a native console/PC game, Bink is its native codec | WWE ships BK2 because it is a native game |
| What Bannon does | **Ship this.** Generated cutscenes are MP4s; the Story Mode player is HTML5 `<video>` | Make BK2s **only** for (a) studying a WWE BK2 slot, (b) a future native/UE build, or (c) dropping a replacement into a modded PC install of 2K26 |

So: **make the videos as MP4s, keep the MP4 as the master, convert to BK2
only on demand with Route A or B.** Never convert the other way round as a
workflow — WWE's 219 BK2s are for study only; to study one, decode it with
the Bink tools on the VM first, transcode to MP4, never ship the BK2 and
never present WWE footage as Bannon's.

---

## 2. Generative book videos — the videos between matches

### 2a. What gets generated, per mode

Rule from the owner, kept everywhere: **generate the movies, not the
wrestling.** AI video mangles hands, faces, holds and ring physics. Match
action, spots, finishes and mid-match cutscenes are RTR — in-engine,
Bannon models, real clips, figured from how the match goes in the book
(§4). What is generated as MP4 is everything that is a *movie*: establishing
shots, arena exteriors, city/backstage, promos, narration over footage,
post-match celebrations, story beats between matches.

| Mode | Video slots | Count (floor) | What each video shows |
|---|---|---|---|
| **Story Mode (Showcase)** | 3 per chapter: intro / in-between / post-match, 8 s each | ≥34 chapters × 3 = **102 clips, ~816 s / 13.6 min, ~800 MB** at 720p (see cutscene-videos.md §3; retakes ~135 clips, ~1.1 GB). True total rises after the TXT grep — Book 1 alone is 23 chapters with 3 named matches. | Intro: arena/city/backstage + promo. In-between: backstage/promo/story beat from the book chapter. Post-match: winner's moment + fallout, book outcome (winner path) or WHAT-IF (loser path). |
| **Universe** | Promo videos, per promo type, not per match | Template set first, then per-show: Self-Promo, Call-Out/Interrupt, Open Challenge, Post-Match promo, Draft announcement, Watch Show bumper. **~12 template clips (8 s each) + 1 per weekly show (7 shows) = ~19 clips, ~150 s.** Then 1 clip per rivalry beat as rivalries are booked (registry grows with the save). | A wrestler backstage / in the ring with a mic, saying the promo line from the cleaned dialogue; the show's arena + brand palette behind them. Same generator, same style block, character reference stills. |
| **Island (God Within fold-in)** | Quest videos: intro + completion per quest | 21 quests in hand (2K26 Island inventory) × 2 = **42 clips, ~336 s.** Bannon's quests are re-skinned to God Within beats, not WWE quests. | Quest-giver (a Bannon character, not a WWE Superstar) in the hub/district, giving the quest; completion moment in the district/ring. Order/faction videos: 3 faction intros (Bannon factions, not 2K26's Tradition/Shadows/Anarchy). |
| **Total floor** | | **~163 clips, ~1,300 s / ~22 min, ~1.3 GB** at 720p | |

### 2b. The generators — the three picks, unchanged

From `bannon-story-mode-cutscene-videos.md` §2 (verified 2026-11-22;
verify again on the vendor's own pricing page on the day generation starts
— free tiers change monthly):

1. **Google Flow — Veo 3.1 Lite (quality pick).** 50 free credits/day =
   5 × 8 s clips/day at 720p, native audio, no on-frame watermark
   (invisible SynthID only). Best free quality in blind tests. Use for hero
   shots: chapter intros, post-match cutscenes, backstage promos. Caveats:
   peak-hour blocks ~2–5 PM UTC; Veo 3.1 Fast/Quality retire 2026-12-05;
   Quality costs 100 credits (more than a whole free day) — never use it
   free. Needs a Google account, 18+, supported country.
2. **Seedance 2.0 (volume pick — verify first).** ~100 credits/day,
   1080p, up to 10 s, no watermark per seedance.tv's own guide. Reports
   conflict (a reseller says free = 5 credits once) — verify on
   seedance.tv itself before committing. If it holds, it is the workhorse
   for the bulk of the chapters.
3. **Wan 2.2 local (unlimited pick).** Apache 2.0, unlimited, $0/clip,
   no watermark, full commercial rights, 720p/24fps, ~6 clips/hour on one
   consumer GPU (~24 GB VRAM for 14B; 1.3B model on a smaller GPU).
   The only truly "generate a whole bunch" route with no daily cap — run
   it on the VM / a rented GPU if the local machine has none. Wan 2.6 is
   NOT reliably open-weights (one 2026 source: weights never published,
   hosted-only) — use 2.2 for local.

Rejected: Kling/PixVerse/Hailuo (watermarked, non-commercial free tier),
Runway (125 credits once), Dreamina (non-commercial), Higgsfield 24 h
trial (card on file, auto-renews $59/mo — avoid; owner rule: do not pay,
do not put a card down without a go-ahead).

**Schedule for the floor (~163 clips):** Flow alone (5/day) = ~33 days.
Seedance if verified (~10–20/day) = ~8–16 days. Wan local (~6/hour) =
~27 hours unattended. Realistic plan: **Flow for hero intros + Seedance/
Wan for the rest, in parallel.** CapCut desktop (free, no watermark,
up to 4K export) for assembly/editing — trim, audio, fades — not generation.

### 2c. How a video is made — prompts, style, consistency

- **Character consistency:** image-to-video, not text-only. Start every
  clip from a reference still: Bannon branding portraits, arena renders,
  `bannon-branding/` images. Flow "Ingredients to Video" / Veo reference
  images and Seedance image-to-video keep the same face/attire/arena
  across clips. One character sheet per wrestler before generating their
  chapters. Same prompt template, same seed where the tool allows it.
- **Style block (paste into every prompt):** "Cinematic sports-documentary
  style, 35mm, shallow depth of field, arena tungsten + neon, film grain,
  no text on screen, no logos, no watermark, 16:9, 24 fps, photorealistic,
  consistent with the reference image." Per-brand palette from the books
  (SHINOBI #39ff14 neon green on #0a0a0a, etc.) — never WWE red/black,
  never a WWE logo, never a real wrestler's face or attire.
- **Prompt templates (from the book chapter, file + line after the TXT grep,
  in the cleaned writer's voice):**
  - Intro: "Wide establishing shot, [ARENA] at night, [BRAND] neon signage,
    crowd filing in, [WRESTLER] walking the ramp in [ATTIRE], camera pushes
    in slow, [MOOD from the book chapter]."
  - In-between / promo: "Medium close-up, [WRESTLER] backstage, [SETTING
    from the book], speaking to camera, [ONE LINE from the cleaned
    dialogue], handheld camera, crowd noise in the distance."
  - Post-match: "[WINNER] standing in the ring, [ARENA], [RESULT from the
    book], confetti / lights, crowd reacting, slow push-in, [LOSER] [BOOK
    OUTCOME]."
  - Universe promo: same promo template, with the promo type (Self-Promo /
    Call-Out / Open Challenge) and the show's brand palette.
  - Island quest: "Wide shot, [DISTRICT/HUB], [QUEST-GIVER] at [LANDMARK],
    [QUEST BEAT from the book/God Within beat], dusk, neon, crowd/street
    ambience."
- **Review by eye before counting a clip done:** no watermark, no mangled
  hands/faces, right arena/attire, right brand palette, no WWE content.
  Retake once, then move on. One chapter / one proof / one PR.

### 2d. Naming + registry (all three modes, one registry)

- Story: `assets/story/cutscenes/STY_B<book>_<nnn>_<slot>.mp4`
  (e.g. `STY_B1_001_intro.mp4`, `STY_B1_001_mid.mp4`, `STY_B1_001_post.mp4`).
- Universe: `assets/universe/promos/UNI_<show>_<promo-type>_<nnn>.mp4`.
- Island: `assets/island/quests/ISL_Q<nnn>_<intro|complete>.mp4`.
- Registry: `assets/story/cutscenes/CUTSCENES.json` (extend it to cover
  Universe + Island, or one registry per mode with the same fields):
  chapter/quest/promo, slot, prompt, generator, model, seed, reference
  image, duration, resolution, voiceover file (§3), status (generated /
  approved / retake), book file + line it came from, BK2 settings if a
  BK2 was also made (§1c).
- Player: HTML5 `<video>` in the chapter/promo/quest flow (intro → match →
  RTR mid-match cutscene → post-match MP4 → unlock splash), exactly like
  WWE's chapter flow, with Bannon's menu images. Add every video dir to
  **BOTH** deploy lists (`build_deploy_tree.py` WHOLE_DIRS and
  `bundle_apk_assets.cjs`) in the same PR, or it 404s on phone/APK.

---

## 3. Voiceovers — free, top-quality, per character

### 3a. What needs a voice

WWE 2K26's version of this, for comparison: Showcase is narrated by the
star himself (Punk narrates Punked; Cena narrated 2K23; Heyman hosts 2K25);
The Island in 2K26 added Superstar voiceovers, cutscenes and dialogue
screens. Bannon's version, same slots, Bannon voices:

| Slot | What the voice does | Source text |
|---|---|---|
| Story Mode narration | Book narration between matches, chapter intros, "previously" recaps | Cleaned book text (rewritten better than the books, like a real writer — see `bannon-story-mode.md` §4; do not change the story, fix what sounds too AI-made) |
| Promo / dialogue | Wrestlers speaking in promos, backstage, in-between movies, post-match | Cleaned dialogue, one voice per character, consistent across all their chapters |
| Universe promos | Self-Promo / Call-Out / Open Challenge lines, draft announcements | Generated from the rivalry + the cleaned dialogue; the line is written first, voiced second |
| Island quest-givers | Quest intro + completion lines, faction intros, shop/hub barks | God Within quest text (re-skinned Island beats) |
| Menu / announcer | Chapter-select narration, unlock splash, Watch Show commentary-style lines | Short, re-usable lines (not per-chapter) |

### 3b. The free voice tools — compared, 2026-11-22

Researched from vendor pricing pages + independent Nov 2026 round-ups
(The AI Future, TechPilot, andrew.ooo, Bland.ai). Verify on the vendor's
own page on the day generation starts.

| Tool / model | Free allowance | Quality | Watermark | Commercial use | Verdict |
|---|---|---|---|---|---|
| **Kokoro-82M (open model, local)** | **Unlimited on your own hardware** — 82M params, runs on CPU, ~200× real-time on a GPU, ~5× on a 32-core CPU, ~36× on a free Colab T4 | Good, natural; 54 named voices, 8 languages; weak on very short utterances (<10–20 tokens) — batch short lines together | None | **Yes — Apache 2.0** | **PICK #1 — the bulk narrator + the "whole bunch" route.** `pip install kokoro` (0.9.4). Default voice `af_heart`; pick one fixed voice per character and never change it. |
| **Qwen3-TTS (Alibaba, local)** | **Unlimited on your own hardware** — 0.6B / 1.7B, Apache 2.0, 10 languages | High; streaming 97 ms; **clones a voice from a 3-second reference clip** (Base model) | None | **Yes — Apache 2.0** | **PICK #2 — per-character voices.** Clone from a short reference the owner approves (an actor, the owner, a voice actor — never a real wrestler without consent, §3d). |
| **Chatterbox Multilingual V3 / Turbo (Resemble AI, local)** | Unlimited on your own hardware — 500M (V3) / 350M (Turbo), MIT; Turbo ~6 GB VRAM, ~2× real-time | High; zero-shot cloning from 7–10 s; CFG + "exaggeration" controls for expressive delivery | None on the model; follow Resemble's watermarking guidance | **Yes — MIT** | **PICK #3 — expressive character voices.** Caveat: Resemble said Aug 2026 Chatterbox is "retired research, no longer maintained" — V3/Turbo still work, but Qwen3-TTS is the maintained pick. `pip install chatterbox-tts` (0.1.7). |
| **Google Gemini 3.8 Flash TTS (AI Studio / API)** | **Free of charge on the free tier** (input + output, per Google's pricing page), rate-limited not credit-limited; 30+ voices, single + multi-speaker | Very high; native multi-speaker dialogue | None | Check Google's terms; free-tier data is used to improve products — do not paste anything private | **PICK #4 — hero lines + multi-speaker scenes.** Best free hosted quality. Use for chapter intros and two-person promo scenes. |
| **ElevenLabs (hosted)** | **10,000 credits/month free ≈ 10 minutes**, top of the Artificial Analysis TTS leaderboard, Eleven v4 | Best hosted quality, most natural + emotional | None on audio | **No — free plan is personal only; commercial use starts at Starter $6/mo** | Quality benchmark / demo only. Do NOT build the shipping voiceover on the free tier — no commercial licence. If the owner ever pays $6/mo, this becomes the hero-voice pick. |
| **TTSMaker (web)** | **20,000 characters/week**, some voices unlimited, 100+ languages, 300+ voices, MP3 download, no sign-up | Decent, less natural than ElevenLabs/Kokoro | None | **Yes, per TTSMaker — free for commercial use** (YouTube, podcasts, audiobooks) | Quick commercial pick for short lines / menu barks. Per-conversion limits 200–20,000 chars by voice. |
| **Microsoft Clipchamp (browser editor)** | Free for every personal Microsoft account; 400 voices, 80 languages, watermark-free 1080p exports | Good, built for video voiceover | None | Per Microsoft terms | Best when the voiceover goes straight into an edited video (voice + cut in one place). |
| Fish Audio | 8,000 credits/month, 500 chars/generation, ~7 min | Good, huge community voice library | — | Commercial on Plus ($15/mo; $5.50/mo first year) | Not a free-shipping pick. |
| Murf / VEED | ~10 min free / watermarked free exports | Studio quality | Watermark on free | Watermarked / paid | Not for shipping. |

**Recommendation — use three, in this order:**
1. **Kokoro-82M local — the workhorse.** Unlimited, Apache 2.0, CPU-capable.
   All narration + most dialogue. One fixed Kokoro voice per character,
   recorded in a voice cast sheet (§3c) and never changed mid-book.
2. **Qwen3-TTS local — the character voices.** Where a character needs a
   distinct voice Kokoro cannot give them, clone from a 3-second approved
   reference. Apache 2.0, maintained, no commercial strings.
3. **Gemini TTS (AI Studio) — the hero lines.** Chapter intros, two-person
   promo scenes (multi-speaker), and any line where the free local models
   sound flat. Free tier, no card. Do not paste anything private.
4. ElevenLabs free = the quality benchmark only (listen, compare, do not ship
   on its free licence). TTSMaker = the quick commercial fallback for short
   lines. Clipchamp = voice-inside-video when assembling in the editor.

### 3c. Voice cast + volume math

- **Voice cast sheet** (`assets/story/voices/VOICE_CAST.json`): one row per
  character — character, Kokoro voice (or Qwen3-TTS reference file),
  pitch/speed, emotion notes, first chapter used. Narrator = one voice for
  the whole Story Mode (the "book voice"). Bannon, Grixf, Stick-Up, Zenith,
  Cold Frost, Zero Point, Finxsse, Saito, Jager, Ford, Hall Nighter, etc.
  each get their own row. A character's voice never changes between books.
- **Volume:** narration + dialogue ≈ 150 words/minute spoken. Per chapter:
  intro ~120 words + in-between ~150 words + post-match ~80 words ≈
  **350 words ≈ 2.3 minutes per chapter.** Floor: 34 chapters ≈ **80 minutes
  of voiceover.** Universe promos: ~60 words each, ~19 templates ≈ 8 min.
  Island quests: ~100 words each, 42 clips ≈ 30 min. **Total floor ≈
  2 hours of voiceover, ~120 MB as MP3 128 kbit/s** (WAV masters kept
  separately; ship MP3/OGG in the web build).
- **Speed:** Kokoro at ~5× real-time on CPU = 2 hours of audio in ~25 min
  of compute; ~200× on a GPU = under a minute. Qwen3-TTS/Gemini are
  per-line, slower, used only for character/hero lines. This is why the
  local route is the only "whole bunch" route — the hosted free tiers
  (ElevenLabs 10 min/month, TTSMaker 20k chars/week) would take months.
- **Naming:** `assets/story/voices/VO_STY_B1_001_intro.mp3` (matching the
  video it goes with), `VO_UNI_<show>_<type>_<nnn>.mp3`,
  `VO_ISL_Q<nnn>_<intro|complete>.mp3`. Subtitles: one `.vtt` per clip,
  same basename — subtitles are a commercial-standard requirement (§5e),
  and they are also the fallback if a voice line is ever re-recorded.
- **Mixing (commercial standard):** narration/dialogue at −16 LUFS,
  crowd/ambience bed underneath at −24 LUFS, music (Jukebox) ducks under
  dialogue, never over it. Every clip ships with its subtitle file and its
  script line (book file + line) in the registry.

### 3d. Voice rules (do not break these)

- **Never clone a real person without consent** — no real WWE wrestler's
  voice, no real celebrity, no real person's voice from a clip. Character
  voices are Kokoro's fixed voices, or Qwen3-TTS clones from a reference
  the owner or a voice actor provides with consent. This is a legal rule,
  not a preference.
- **Never ship a voice that sounds like a WWE Superstar doing a WWE promo.**
  The lines are the books' lines, in the cleaned writer's voice.
- **Subtitles always.** Every voiced line has a `.vtt` + a script entry.
- **One voice per character, forever.** If a voice model is retired
  (Chatterbox), re-cast that character once, record it in the cast sheet,
  and re-record their lines — do not mix two voices for one character.

---

## 4. The RTR side — figured from how the matches go in the books

Per the owner's direction, RTR is **not** generated video and **not** a BK2.
It is figured out from the books, chapter by chapter, in-engine:

- For each book match, the RTR cutscene is the book's spots in book order
  (shine → heat → comeback → finish), played in-engine with Bannon models,
  the real arena, the real clips — the same slots, camera cuts and timing
  as WWE's RTR cutscenes, with Bannon's people and the book's spot as the
  motion. Start with WWE's RTR slots/motions, then swap in Bannon models/
  arenas/attires and the book's spot (see `bannon-story-mode-showcase-base.md`
  §3b).
- Winner path ("Relive"): RTR plays the book finish, canon. Loser path
  ("Change History"): same match, different objectives, RTR plays the
  What-If finish, labelled WHAT-IF on screen, then the story rejoins canon
  at the next chapter (2K23/2K25 Change History rule; a full alternate-
  timeline branch is an owner call, not assumed).
- Mid-match RTR triggers when a gated objective is done (the book spot
  plays out, then control returns) — exactly like WWE's Slingshot, except
  Bannon's second half is RTR + book narration/dialogue in the cleaned
  voice, not live-action footage (Bannon has no live-action footage of its
  own story).
- **Slingshot, Bannon's version:** WWE cuts gameplay ↔ real footage at the
  exact spot. Bannon cuts **RTR gameplay ↔ generated MP4 / book-text /
  comic-panel**, hard-cut at the exact spot. The MP4s in §2 are the
  "footage" half; the RTR in this section is the "gameplay" half.
- RTR needs, per chapter: the chapter's fighters (models + attires), the
  arena, and the clips for its spots. Those come from the animation/clip
  pipeline (932 verified moves, 4,779 clips still undecoded — the decode
  queue feeds this). **RTR is gated on clips; MP4s + voiceovers are not.**
  Generate the MP4s and record the voiceovers now; build RTR as the clips
  land, one chapter at a time.
- Cutscene engine in hand: CutsceneAssembly 3,610 files + CdefDatabase +
  CsaDatabase + Lights 246 + Sequences 19 (Cutscene/ total 12,728 files) —
  refs wired, contents missing. GhostWriter story system (22 files:
  CameraPresets, CameraZooms, Cameras, Costumes, GlobalFlagOption,
  HubPresets, Locations, MatchIDs, StorySystemAnimations, Talk DataTables,
  MoveSlotPresets) — missing entirely, highest-value missing system for
  this work. Director (`director2_wwe.iff`, 1.78 MB) — missing. These are
  the files to pull/decode for the RTR engine (§5).

---

## 5. Replace ALL 2K parts — Showcase, Universe, Island

The rule for all three modes, in the owner's words: literally pull in all
their files and code and all their animations and just how everything goes
in their shit, and then just set it up how my book and how my game would
do it. The table below is that rule, mode by mode. **"Pulled" means the
2K file/structure is in hand; "replaced" means the content is Bannon's;
"score" is the 2K26 show/universe/island scoring from
`bannon-2k26-show-universe-island.md` §1.2 (0 = missing, 1 = structure +
registry, 2 = values decoded + wired + playable). Today: 12 systems at 1,
0 at 2, 16 at 0. Merged into the playable game: 0%.**

### 5a. Showcase → Story Mode (the full replacement)

| 2K piece (pulled exactly as the base) | In hand? | Bannon replacement (content only) | Score today |
|---|---|---|---|
| Chapter files, one per match (`PNK000`, step 10, 21 chapters) | **Yes — 89 files, 56 distinct** | One file per book match: `STY_B1_000`, step 10, 10 spare slots per book. ≥34 chapters floor, 88 base slots from all five Showcase modes (2K22 12 + 2K23 17 + 2K24 21 + 2K25 17 + 2K26 21). Replacement map per match in `bannon-story-mode-showcase-base.md` §4. | 1 |
| `ShowcaseMaster` (chapter list, order, unlock chain) | Structure only — values MISSING | `StoryMaster` — chapters in book order, unlock chain, book/chapter source (file + line from the TXT grep). | 1 |
| `ShowcaseModeConfig` (difficulty, objectives on/off, subtitles, unlock rules) | Structure only — values MISSING | `StoryModeConfig` — same fields, same values, renamed. | 1 |
| Gated objectives (3–5 required + 1–2 optional per Bannon chapter; WWE 2K22 used 10–15 — the books rarely describe 10 spots, do not invent spots) | Schema in `bannon-story-mode-objectives-count.md` | Per-character paths: winner = "Relive" (book spots in order), loser = "Change History" (survive the spot, turn it, win by the other route, WHAT-IF cutscene, rejoin canon). Every participant playable. | 1 |
| RTR cutscenes + motions (intro, mid-match on objective, post-match, backstage/promo) | Slots + timing from 2K26 files; motions from clip bank | §4 above. Bannon models/arenas/attires, book spot as the motion. | 0 (clips gated) |
| In-between movies (non-RTR) | 219 `.bk2`, 5.45 GB, unextracted — WWE's movies, study only | **Generated MP4s (§2) + voiceovers (§3).** Never ship WWE's BK2s. | 1 (plan) / 0 (files) |
| Menus (hub tile, chapter-select timeline, chapter cards, Relive/Change/Create tabs, objective list, unlock splash) | Structure from guides (2K22–2K26) | Same layout, same lock/tick/highlight, renamed Story Mode; all menu images replaced (Bannon portraits, arenas, belts, chapter art, same sizes/slots). | 1 |
| Unlocks (arena, superstar, attire, title, video per chapter) | Structure only | Same unlock types: the arena, the attire, the wrestler (on debut), the belt, the readable book chapter. | 1 |
| Subtitles (`Subtitle_Showcase.jsfb`, 17 KB, bf01) | **Missing** | Bannon subtitles: one `.vtt` per voiced clip + script entries in the registry. Sdb is encrypted — do not wait for it; write Bannon strings. | 0 |
| Showcase Gauntlet (20 in a row, lose = reset) | Structure from 2K26 | Bannon copies it for the Labyrinth (7 gatekeepers in a row) and the Tower/Babel gauntlets. | 1 |

### 5b. Universe mode → Bannon Universe (the full replacement)

2K26 Universe, verified Feb 2026 (2K Ringside Report, narrated by Bayley;
Steam page; TheGamer guide): the sandbox where the player controls weekly
shows and PLEs, rivalries and outcomes. New in 2K26: **WWE Draft** (trade
Superstars between show rosters over a week; create/edit/remove drafts),
**Universe Wizard** (choose weekly shows + PLEs, assign Superstars +
champions, choose start month), **Watch Show mode** (watch a whole show as
a pure sim), improved MITB cash-ins, new promo types (Self-Promo: turn
hero/heel, change division, set challenges, depart a show; Call-Out/
Interrupt: challenger picks match type or challenges for a title, champion
picks the show; Open Challenge: spontaneous title defences). Each show:
up to 8 titles (men's + women's + tag + intergender) + 2 MITB briefcases.

| 2K piece (pulled exactly as the base) | In hand? | Bannon replacement (content only) | Score today |
|---|---|---|---|
| Create-A-Show, 9 sections inside Universe (Details, GM, Participants, Number of Matches, Match Table, Championships + MITB, Divisions, Power Rankings, Day) | Editor mirrors all 9, one-for-one; **no real 2K26 show data file in hand**; `.showprofile` is Bannon-defined (19 fields), no 2K format exists | Same 9 sections. One `.showprofile` per Bannon show: the 7 Book 5 weeklies first (MONDAY NIGHT NWC, WEDNESDAY NIGHT SLAUGHTERHOUSE, FRIDAY NIGHT JPCW, SATURDAY NIGHT LEVEL 99, SUNDAY NIGHT CORE UNLOCKED, MONDAY NIGHT IRON, WEDNESDAY NIGHT VOGUE), then the other 10 brands' weeklies from the books (TXT grep — do not ask the owner, they are in the books). PLEs/supercards from the books are shows too, flagged as events. | 1 |
| Universe data: 558 files, 167 distinct `UNI_Action` story actions (Disrespect, Ambush, Attack, Brawl, Reversal…) | Inventoried + registry + brick drives `BANNON_UNIVERSE.rivalry`; `UniverseData.jsfb` (238 KB, bf02, Tier 0) MISSING; subtitles MISSING | Same 167 actions, re-skinned to OTTR beats. Rivalries are book rivalries (Bannon vs Stick-Up, Bannon vs Zero Point…). Values from Tier 0 decode, then wired into `BANNON_UNIVERSE` (applyResult title changes, simMatch, records/momentum/titles). | 1 |
| Universe Wizard | **None in Bannon** | Build as a Bannon-original system on the 2K26 structure: pick weekly shows + PLEs, assign superstars + champions, choose start month — with Bannon shows/brands. | 0 |
| WWE Draft | **None in Bannon** | Build on the 2K26 structure: trade between Bannon shows over a week, max 8 drafted per playthrough, rules/timeslot customisable or removable. Draft announcements voiced (§3). | 0 |
| Watch Show mode | **None in Bannon** | Build on the 2K26 structure: watch a whole Bannon show as a pure sim, with generated promo videos (§2a) + voiced lines (§3) between matches. | 0 |
| MITB cash-ins (improved in 2K26) | Structure only | Same cash-in flow, Bannon briefcases (up to 2 per show), Bannon champions. | 1 |
| Promo types (Self-Promo, Call-Out/Interrupt, Open Challenge, Post-Match) | Structure only | Same promo types, Bannon lines in the cleaned voice, generated promo videos (§2a) + voiceovers (§3a). | 1 |
| MyGM (44 files, 30 distinct tables — Brands, Booking, Dramas 358 KB, PowerCards, Perks, ShakeUps, Scouting, Trades, HallOfFame, Logistics, Managers, CommissionerGoalData, DCGs, stars.jsfb, AI, BeltsData, Params, RootTable) | Inventoried; Dramas table also at `GhostWriter/MyGM/Dramas/MyGMDramasTable.jsfb` (358 KB); Stars/DCGs bf02 Tier 0 | Bannon's GM mode ("MyGM-lite", after A1+A3, in the A7 batch per prior owner direction): same tables, Bannon brands/GMs/power cards, book dramas. Offline equivalent, not live-service. | 1 |
| Subtitles (`Subtitle_Universe.jsfb`, 118 KB, bf01) | **Missing** | Bannon `.vtt` subtitles for every voiced Universe line (§3c). | 0 |
| Community Creations (27 files + MovesCategoryData + image flow; 200 save slots in 2K26) | Category data reusable; upload/download is live-service | Bannon offline equivalent: local creations, same categories, no upload/download. | 1 |

### 5c. The Island → God Within fold-in (the full replacement)

2K26 Island, verified 2026: an open-world hub, bigger and more social,
first time on PC. Three rival Orders clash in a single-player story, co-op
multiplayer, revamped progression, quests, cutscenes, fresh arenas
(Scrapyard Brawl), Tower Mode, shops, secrets. Story: 3 Chapters (Ch. 1 at
launch, Ch. 2–3 through the year; Ch. 2 + Order of Malice in Season 3 /
patch 1.12); each Chapter: new cutscenes, Superstar voiceover, original
characters, Order-specific questlines; replay each Chapter up to 3 times,
different Order each run; quest-givers are WWE Superstars; Ch. 1 final
quest: Island Wrestler's Court (1,500 reputation in all Orders, impress
Stephanie McMahon). **Owner rule (2026-11-20): the Island is NOT a
separate mode.** No Island menu entry, no Island mode select. The Island's
open hub and all of its stuff fold into **God Within** — walk out of the
locker room, through the arena and the parking lot, onto the street, and
the Island is there, as part of the same world (`docs/ISLAND_FOLDIN_MAP.md`,
v1 wired 2026-11-20).

| 2K piece (pulled exactly as the base) | In hand? | Bannon replacement (content only) | Score today |
|---|---|---|---|
| Island files: 808 files — Worlds 127, Quests 21, Challenges 4, Events 3, Ranks 3, TowerMode 3, Matches 2, Rewards 2, SuperstarRegistry 2, CASPartsRegistry 4, Props 19, GameObjects 7, StateMachine 8, UI 178, Features/Orion 396; 12 Orion screens; `*_Orion.sdb` per language | Structure inventoried (127 worlds, 21 quests, 396 Features/Orion, 178 UI); fold-in v1 wired into God Within (30 zones, 16 quests); **quest `Story_*.jsfb` (16) NO SOURCE**; subtitles/Sdb BLOCKED (encrypted); ranks/towers/events/badges NO SOURCE | Same hub structure, Bannon world: God Within zones (locker room → arena → parking lot → street → Main Hub → 4 districts → 4 rings → 4 shops → arcade → Barber/Face Paint/Ink/CAS booth → shops). Bannon quests (re-skinned Island beats, not WWE quests), Bannon quest-givers, Bannon factions (OTTR factions, not 2K26's Tradition/Shadows/Anarchy — DCS speaker profiles corrected the v1 faction assignment: 101A Tradition, 102A Shadows, 110A–112A Tradition, 130A–132A Anarchy, 103A Anarchy, 120A–122A Shadows). | 1 |
| Island quests: 21 quests, quest-givers, cutscenes, voiceover, dialogue screens | 24 quest rows + 34 QuestMessages rows decoded (speakers verified 34/34 in the 922-profile charId set); Story files missing | Quest videos (§2a: 42 clips) + quest voiceovers (§3a) per Bannon quest. Dialogue screens in the cleaned writer voice, with `.vtt` subtitles. | 1 |
| Island Orders / factions (3 Orders, reputation, Wrestler's Court) | Structure only | Bannon factions (OTTR: Stick-Up Cult, NWC, Iron Directorate, Trap Shinobi / Neon Olympus / The Island, El Jefe's lucha temple, Samurai Temple dojo — factions map to shows/presets, not separate ring brands). Reputation → Bannon progression; Wrestler's Court → the book's equivalent beat (TXT grep). | 1 |
| Tower Mode, shops, gear, secrets, Scrapyard Brawl arena | Structure only | Same slots: Bannon towers, Bannon shops (Driporium/Mask/Nike/Truthwear, Fanatics/Jordan/Hurricane/Limited Edition/My Booth), Bannon gear, Bannon secrets, Bannon brawl spots. | 1 |
| Island props / markers: quest markers 9374–9378, medallions 9442–9445, tarot cards 9446/9479–9485 | Catalogued in hidden-assets inventory | Wire to Island/God Within, not the arena picker. | 1 |
| Island audio: `MusicList.jsfb` 64 KB missing; 75 audio entries in repo; Wwise in WWE | Missing / partial | Bannon Jukebox (`BANNON_JUKEBOX`) + generated voiceovers (§3) + crowd/ambience beds. Wwise is not shipped; WebAudio is the web equivalent. | 1 |
| GhostWriter story system (22 files) — the story engine behind Island/MyGM cutscenes | **Missing entirely** | Highest-value missing system. Pull/decode its 22 files (CameraPresets, CameraZooms, Cameras, Costumes, GlobalFlagOption, HubPresets, Locations, MatchIDs, StorySystemAnimations, Talk DataTables, MoveSlotPresets) and rebuild it as Bannon's story engine for God Within + Story Mode RTR. | 0 |
| Cutscene engine (CutsceneAssembly 3,610 files + CdefDatabase + CsaDatabase + Lights 246 + Sequences 19; Cutscene/ total 12,728 files), Highlight Reel (189 files), Director (`director2_wwe.iff`, 1.78 MB), post effects (8Bit, 16Bit, BadVHS, Sepia, Vignette, CrossLensFilter…), Hide/culling (6.8 MB) | Refs wired, contents missing | Pull/decode per file set; post effects + Director + Hide/culling become Bannon's RTR camera/post pipeline (§4). | 0 |

### 5d. The shared base under all three modes — files, code, animations

Everything below is the same base for Showcase, Universe and Island. Pull
it once, replace the content once, use it everywhere.

| 2K piece | In hand? | Bannon replacement |
|---|---|---|
| Animations / clips: 4,829 clip records, 932 verified moves, 99 AnimIT clip JSONs landed (71.1 MB), **only 1 live: the chop, clip 4662 (PR #353)**; 4,779 clips not yet decoded; 150 baked STUDIO clips, 0 live; paired moves via `J_Opponent` (no runtime code reads it yet); dive gap (poseDive procedural, Frog Splash data-only); submission gap (no poseHold/poseSub) | Partial | Decode queue (VM-only AnimIT decode; wire one move / one proof / one PR — idle/walk/run first, then strike/slam library, then paired moves, then clip-driven impact timing). RTR (§4) and match engines consume the same clip bank. Owner direction: ALL animations from ALL games working, on ALL rigs, universally. |
| Match types: 33 2K26 types, 4 live as 1v1 (Singles, Submission, Falls Count Anywhere, Extreme Rules), 29 simulated; 65 types total incl. 30 outside-33, 12 Bannon book-grounded; rule values in `MatchCreatorTables.jsfb` (73,280 B, Tier 0, Batch A1 — the single decode that unlocks most) | Partial | Same types, Bannon rules from the books where the books define them (Life in Limbo + Tag Match of Isolation rules are owner questions — do not invent them). |
| Weapons / cages: 13 weapon `.mcd` → GLB (20.5 MB, 470,729 tris — re-verified; prior INVENTORY.md total was wrong by 3,564,508 B), 64/64 `.dds` → WebP; cages as `.cak`, ALL unextracted (HIAC 75.6 MB, Chamber Rev 532.8 MB, TLC 149.0 MB); MITB in 2K26 files (tiny files undecoded; briefcase in unextracted bf01/02/03) | Partial | Weapons → `BANNON_WEAPONS_2K26.html`; cages → `BANNON_CAGES.html`; MITB → briefcase + ladder + cash-in flow. Cage matches do NOT belong to a brand's arena (owner correction) — any brand, any arena, random or PPVs; exception: UFC-type show always in the octagon, Pride-style fights like Pride. |
| Ring kit: 17 GLBs, ~30 MB, 56 textures / 42 blobs; placed total 121,076 tris (re-base targets on this, not 120,080) | **Yes, live on main** | The one piece already put together like 2K26. Turnbuckles fixed (3 pads + 3 covers per post, ropes terminate in pads). Six/eight-sided + Face Club unwired (PR #389 open, GLBs never pushed); Face Club → Shinobi Island reskin (owner-approved). |
| Arenas: 37 `.arenaprofile` presets + 5 hidden profiles (HIAC 905, TLC 888, WM20, Colosseum, WM30) + 88 PropsSets (1,066,622 B) + 819 hidden props (422.96 MB) + 8 arena `.cak`s unextracted (~3.36 GB) | Partial | Clone profile + PropsSet → `FBannonArenaSpec` (128 props) → dress from GLBs → hidden props → `.cak` geometry → branding art + reskin → `.showprofile` → RUN SHOW + SIM SHOW proven. Colosseum is the most buildable hidden arena. |
| Characters: 936 charIds audited; 80 stock GLBs to texture; 587 fighters on the roster (PR #388) but 894/936 models Tier-4 gated, model-less fighters on one shared archetype body, real 2K26 moves indexed but NOT pinned into `roster_movesets` | Partial | Texture + decimate to 18k; pin real movesets; skinning 16-influence re-conversion (only Cody/Punk/AJ/Flair done); twist-helper driver. |
| UI / menus: 8,073 paths, 83 screens, 96 projects, 29 state machines, 48 main-menu tiles — 1/83 parsed (`CAS_Screens.jsfb`); 31/48 tiles mapped | Partial | Parse + wire per screen, Bannon menu images, same layout. HUD: 2K26 two-meter layout on a 1-momentum engine — reconcile, do not ship a HUD that lies about the engine. |
| Audio: Wwise (WWE), 219 `.bk2` videos (5.45 GB), `MusicList.jsfb` 64 KB missing, 75 audio entries in repo | Partial | WebAudio + `BANNON_JUKEBOX`; generated voiceovers (§3); crowd/ambience beds; music list rebuilt from the books' shows. |
| Systems (28): 16 at score 0, 12 at score 1, 0 at score 2 — Wizard, Draft, Watch Show, GhostWriter (22 files, highest-value missing), Stables, MyStats, Director, post effects, Hide/culling, Tutorials, Community Creations, Online, Sdb, Store/DLC, locker codes | Partial | Append batches A0–A3 first (merged ≠ live is the biggest blocker); Tier 0 bf02 decodes (~1.1 MB, cheapest unlock, +5 systems at score 2); Sdb — check the sibling SDB lane first, do not start a fresh crack. Live-service-only systems (Store/DLC, Online, locker codes) get a Bannon offline equivalent, per the owner's closed-source direction. |
| Deploy: `WHOLE_DIRS` still just `["assets/moves/clips", "assets/mocap"]`; neither list covers `assets/moves/2k26/clips-animit` or any `assets/reference/wwe2k26\|wwe2k19/*` | Gap | Every new dir (story videos, voices, hidden assets, rings, weapons) goes in **BOTH** deploy lists in the same PR, or it 404s on phone/APK. Fresh `phone_play` census + `report.json` after every batch. |

### 5e. What "feels like a real commercial industry-standard video game" means, as a checklist

This is the bar every replaced piece is judged against. A mode is not done
when its files exist; it is done when it passes this list on the phone build.

- **Menus:** same layout as 2K's, Bannon images, no placeholder text, no
  grey/untextured render shown as finished, locked chapters greyed,
  completed ticked, next highlighted, rewards split (match vs objective).
- **Videos:** MP4s play in-flow (intro → match → post-match), no black
  flash, audio in sync, subtitles on every voiced line, skip button works.
- **Voiceovers:** one voice per character, consistent across books; dialogue
  at −16 LUFS, music ducks under it; no robotic flat read on hero lines
  (re-record with Gemini/ElevenLabs if a local line sounds flat).
- **RTR:** in-engine, same slots/cuts/timing as WWE's, Bannon models,
  nothing floating (turnbuckle rule: the GLB already knows its corner —
  set only `position.y` + `rotation.y`), ropes terminate in pads.
- **Matches:** objectives gated in order, winning without them = match
  rewards only, losing = retry the chapter; pick-a-character changes the
  objectives; loser path is a labelled WHAT-IF and rejoins canon.
- **Universe:** a full week (all 7 shows + 1 PLE) sims and plays; draft
  moves a superstar between shows and rosters update everywhere; titles,
  records, momentum and MITB land in the sim.
- **Island / God Within:** walkable from the locker room to the street
  without a mode select; quests give, progress and complete; shops, towers
  and secrets open; no WWE quest-giver, faction or line ships.
- **Performance (phone/PWA):** 617,185 tris now vs ~150k target — the
  tris census is the gate; textures WebP max 1024 on phone (KTX2 not
  wired), 2048 desktop; <60 shader programs; skinned = wrestlers + ref only.
- **Saves:** Story Mode progress, Universe saves, Island progression and
  unlocks persist (localStorage + save slots, like 2K's 200 Community
  Creations slots — Bannon's equivalent, offline).
- **Proof:** one chapter / one proof / one PR; `phone_play` proof on the
  hosted build for every batch; never claim a save as measured that was
  only computed on paper.

---

## 6. Build order (branch → PR, CHECKPOINT first)

1. **BK2 decision + tooling (§1):** confirm the MP4-ships / BK2-on-demand
   decision in the handoff; install RAD Video Tools 2026.11 on the VM;
   make one test BK2 from a generated MP4 to prove Route A works.
2. **Voice cast first (§3c):** write `VOICE_CAST.json` (Kokoro voice per
   character + Qwen3-TTS references). Record the narrator's lines for
   Book 1 before generating Book 1's videos — the voice leads the video,
   not the other way round.
3. **Book 1 videos + voices (§2–§3):** 3 MP4s + voiceovers + subtitles
   per Book 1 chapter, Flow for intros, Seedance/Wan for the rest, in
   parallel. One chapter / one proof / one PR.
4. **TXT grep** (exact step in `bannon-story-mode-showcase-base.md` §1):
   get the TXTs (git-authed checkout or Drive copy), run the grep, fill
   every chapter with file + line. This turns "≥34" into the true total
   and fills every GAP in the replacement maps. Nothing marked TXT-GREP
   gets built before this step.
5. **Tier 0 bf02 decodes (Batch A1, ~1.1 MB, VM):** `UniverseData.jsfb`,
   `MatchCreatorTables.jsfb`, `TeamsTable.jsfb` — the cheapest unlock,
   +5 systems at score 2. Then the append (A0–A3) — the first work that
   moves live % off 0%.
6. **GhostWriter + Cutscene engine:** pull/decode the 22 GhostWriter
   files and the CutsceneAssembly refs — this is the RTR engine for
   Story Mode + Island.
7. **Universe pieces:** Wizard, Draft, Watch Show, promo videos +
   voices (§2a, §3a). Prove a full Universe week sims + plays.
8. **Island fold-in:** quest videos + voices (§2a, §3a), factions,
   towers, shops. Prove the walk from locker room to street.
9. **Books 2–6 in order; Book 7 only if it exists.** Gauntlets
   (Labyrinth, Babel) after Book 1 proves. War Games chapters sim-first
   until live multi-man lands.
10. **Deploy rule, every PR:** new data paths in BOTH deploy lists;
    fresh `phone_play` census + `report.json`.

## 7. Owner questions that block building (already flagged — do not assume)

Life in Limbo + Tag Match of Isolation rules; Zero Point's death
(real/worked/kayfabe — he reappears in Books 3 and 5, so the crane match
cannot be built as a playable win yet); 4-vs-7 Labyrinth gatekeepers;
Tower vs Tower of Babel identity; War Games team split/entry/win + 50
live-vs-sim (prove 30 live before promising 50; live play today is 1v1
only); Book 7 existence; preface files/order; loser-path canon handling
(rejoin canon vs full alternate-timeline branch — recommend rejoin canon);
any line sounding too AI as each book is built — flag as we go.
**New question from this lane:** BK2 commercial licence — if a native/UE
build ever needs shipped BK2s, the owner (or the project) must get a
licence quote from RAD/Epic; the web build does not need one. No card,
no purchase, no licence application without a go-ahead.

## 8. Sources

- Bink: RAD Game Tools Bink FAQ + Bink page (radgametools.com), Wikipedia
  "Bink Video" (2025.05, FFmpeg decodes Bink 1, not Bink 2), ME3Tweaks /
  Legendary Explorer "Creating Bink Movies" (Bink 2 compressor free via
  Unreal Engine, Bink2ForUnreal.exe, UE 4.27 / 2022.05), VideoHelp RAD
  Video Tools 2026.11 (Freeware, 1.4 MB), 4Easysoft MP4-to-BK2 guide.
- Video generators: `bannon-story-mode-cutscene-videos.md` §2 (Flow /
  Veo 3.1 Lite, Seedance 2.0, Wan 2.2 local).
- Voiceovers: The AI Future "9 best free AI voices in 2026" (Oct 2026),
  TechPilot "Best Free AI Voice Generator" (Oct 26 2026), andrew.ooo
  "Best Open-Source TTS Models 2026" (Nov 18 2026: Kokoro Apache-2.0,
  Chatterbox MIT, Qwen3-TTS Apache-2.0), Bland.ai open-source TTS
  compared (Nov 2026: Chatterbox retired Aug 2026), TextToSpeechH /
  TTSMaker / Clipchamp / Fish Audio / Murf / VEED round-ups.
- Modes: WorthPlaying (2K26 Universe, Feb 17 2026), Operation Sports
  "All WWE 2K26 Game Modes Explained", ComicBook (2K26 features),
  Xbox.com (2K26 Attitude Era Edition), VGC (2K26 release/features);
  `bannon-2k26-show-universe-island.md` (28 systems, 808 Island files,
  167 UNI actions, 558 Universe files, 42 CreateShow files);
  `bannon-story-mode-showcase-base.md` (85 Showcase matches, 88 slots);
  `bannon-hidden-assets-unhidden.md` (219 .bk2, 5.45 GB; 819 props).
