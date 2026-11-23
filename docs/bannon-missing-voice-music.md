# Bannon missing-list lane 5 — voiceover/TTS + music picks (closes the §2J GAP)

Date: 2026-11-22. Owner: Marquis Whitacre. Repo: mhvnsnt/Bannon.

**Purpose:** verify and consolidate the free top-quality voiceover and music
picks, and attach each pick to its exact job/slot. This closes the §2J GAP
from the replacement map §4 item 8, which said voiceover/music picks were
NOT yet landed.

**Do not re-invent:** the sibling BK2/voiceover lane already saved
`~/workspace/bannon-bk2-videos-voiceovers-all-modes.md` (2026-11-22) with
the full voiceover plan (§3), the video plan (§2), and the replacement
matrix (§5). This lane **adopts that doc wholesale** and adds three things
it did not have: (1) fresh verification of every TTS pick's free terms,
limits, watermark and commercial licence, checked 2026-11-22; (2) the
music-generation picks, which the sibling doc never covered — with a
correction that matters (§2, MusicGen); (3) the slot-by-slot assignment
table (§3) and the music registry (§4).

**The short answer:** voiceovers ship on **Kokoro-82M local** (bulk,
Apache 2.0, unlimited) + **Qwen3-TTS local** (per-character voices,
Apache 2.0, unlimited) + **Gemini 3.8 Flash TTS free tier** (hero lines
only — its free tier got much tighter on 2026-11-03, see §1). Music ships
on **ACE-Step 1.5 local** (entrance themes + jukebox songs, MIT, fully
commercial) + **Stable Audio 3.0 Small/Medium local** (instrumental beds,
loops, SFX, Community Licence, commercial under $1M revenue). ElevenLabs
free, Suno free, Udio and MusicGen are **not** shipping picks — the
reasons are in §1–§2, and they are licence reasons, not quality reasons.

---

## 1. Voiceover / TTS — verified picks

Verified 2026-11-22 against vendor pages, model cards and independent
round-ups checked Nov 2026 (AssemblyAI open-source TTS guide, checked
Nov 12 2026; Cartesia open-source TTS comparison; Bland.ai open-source
TTS compared; Google AI Studio pricing + rate-limit pages; ElevenLabs
pricing/help centre via Nov 2026 reviews; TTSMaker pricing page via
Nov 7 2026 reviews). Re-verify on the vendor's own page on the day
generation starts — free tiers change monthly.

### 1a. The picks table

| Tool / model | Free allowance | Quality | Watermark | Commercial use | Verdict |
|---|---|---|---|---|---|
| **Kokoro-82M (hexgrad, local)** | **Unlimited on your own hardware** — 82M params, ~330 MB weights, runs on CPU (~5× real-time on a 32-core CPU, ~36× on a free Colab T4, ~200× on GPU), 24 kHz | Good, natural; 54 named voices, 8 languages (en, ja, zh, es, fr, hi, it, pt); weak on very short utterances (<10–20 tokens) — batch short lines together | None | **Yes — Apache 2.0, code AND weights** (HF model card `license: apache-2.0`; trained only on permissive/public-domain audio) | **PICK #1 — the workhorse.** All narration + most dialogue. `pip install kokoro` (0.9.4). Default voice `af_heart`. One fixed Kokoro voice per character, never changed. Repo quiet since Aug 2025 (last commit Aug 6, 2025) — stable, not dead; the weights are what matters and they do not change. |
| **Qwen3-TTS (Alibaba, local)** | **Unlimited on your own hardware** — 0.6B / 1.7B, ~4–6 GB VRAM, streaming, 97 ms first-packet latency; runs on a free Colab T4 | High; **clones a voice from a 3-second reference clip** (Base model); **VoiceDesign creates a brand-new voice from a text description** (no reference person at all); 9 preset CustomVoices; 10 languages | None | **Yes — Apache 2.0, code AND weights** (repo `QwenLM/Qwen3-TTS`, HF collection; tech report arXiv:2601.15621) | **PICK #2 — per-character voices.** Clone only from a reference the owner or a voice actor provides with consent (§6). VoiceDesign is the safest way to make a new character voice — no real person involved at all. Maintained (last commit Mar 17, 2026). |
| **Chatterbox Multilingual V3 / Turbo (Resemble AI, local)** | Unlimited on your own hardware — 500M (V3) / 350M (Turbo), Turbo ~6 GB VRAM, ~2× real-time; 23 languages; zero-shot cloning from 7–10 s | High; expressive (CFG + "exaggeration" controls) | **Yes — every output carries Resemble AI's PerTh watermark** (confirmed Nov 2026) | **Yes — MIT, code and weights** | **DEMOTED to fallback only.** Retired Aug 2026: the README opens "as of August 2026, Chatterbox is retired research and is no longer maintained" — no support, no updates, no paid tier. The PerTh watermark is a second reason not to ship on it. Use only if a line already recorded in Chatterbox needs a re-take and re-casting is not yet done; prefer re-casting to Qwen3-TTS. `pip install chatterbox-tts` (0.1.7). |
| **Google Gemini 3.8 Flash TTS (AI Studio / API)** | **Free of charge on the free tier** (input + output, per Google's pricing page), rate-limited not credit-limited; 30+ voices; single + multi-speaker (max **2 speakers per request**); 8,192 input tokens / 16,384 output tokens per request; 24 kHz mono WAV | Very high; native multi-speaker dialogue; Voice Remixing (Nov 4, 2026) lets you design/remix voices — but remixing via the API **requires a paid-tier project** | None | Check Google's terms; **free-tier inputs/outputs are used to improve Google's products and may be read by human reviewers** — do not paste anything private. Paid tier excludes this. | **PICK #3 — hero lines + multi-speaker scenes only.** **UPDATE vs the sibling doc:** the free tier was tightened on **2026-11-03** — it is now **3 RPM / 10,000 TPM / 10 requests per day** (Google AI Developers Forum, Nov 2026). That is 10 calls a day, so **batch a whole script into one request** (up to ~4,000–6,000 chars per call) instead of generating line by line, and leave ≥21 s between calls. At 10 RPD it cannot carry the bulk — that is what Kokoro is for. |
| **ElevenLabs (hosted)** | **10,000 credits/month free ≈ 10 minutes** on Eleven v4/v3 (~18–21 min on Flash v2.5/v4 Turbo at half cost); monthly reset, no rollover; 3 Studio projects; API key works on Free | Best hosted quality, most natural + emotional; top of the Artificial Analysis TTS leaderboard (Eleven v4) | None on audio | **NO — free plan is personal only.** ToS §1(c): free access is non-commercial only. Published audio must credit "elevenlabs.io" / "11.ai" in the title. **Audio made on Free stays non-commercial even after you upgrade — regenerate it on a paid plan.** No Instant Voice Cloning on Free. Commercial licence starts at **Starter $6/mo** (30,000 credits/mo + IVC). | **Quality benchmark / demo only. Do NOT ship on the free tier.** Listen, compare, do not build the shipping voiceover on it. If the owner ever pays $6/mo, this becomes the hero-voice pick. |
| **TTSMaker (web)** | **20,000 characters/week**, some voices unlimited (do not count against quota), 100+ languages, 300–600+ voices, MP3/WAV download, no sign-up, no card | Decent, mid-tier — good enough for narration, below ElevenLabs/Kokoro on expressiveness; quality varies by voice, sample first | None | **Yes — free for commercial use**, no attribution required (TTSMaker terms: generated audio usable for YouTube, podcasts, audiobooks, ads, games; non-exclusive worldwide perpetual licence) | **PICK #4 — quick commercial fallback for short lines.** Per-conversion cap 500–3,000 chars by voice; captcha on every free conversion + ads; files auto-delete from their server after ~30 min (download immediately). Best for menu barks and one-off short lines, not bulk. |

**Recommendation — use four, in this order:**
1. **Kokoro-82M local — the workhorse.** Unlimited, Apache 2.0, CPU-capable.
   All narration + most dialogue. One fixed Kokoro voice per character,
   recorded in `VOICE_CAST.json` (§4) and never changed mid-book.
2. **Qwen3-TTS local — the character voices.** Where a character needs a
   distinct voice Kokoro cannot give them, use VoiceDesign (new voice from
   a text description, no real person) or clone from a 3-second approved
   reference. Apache 2.0, maintained, no commercial strings.
3. **Gemini 3.8 Flash TTS — the hero lines.** Chapter intros, two-person
   promo scenes (multi-speaker, max 2/request). Free tier, no card, but
   **10 requests/day since 2026-11-03 — batch whole scripts per call.**
   Do not paste anything private (free-tier data trains Google's products).
4. **TTSMaker — the quick commercial fallback.** Short lines / menu barks
   when a local run is not worth spinning up. Commercial on free, captcha
   per conversion, download within 30 minutes.
5. ElevenLabs free = the quality benchmark only (listen, compare, do not
   ship on its free licence). Chatterbox = fallback only (retired +
   PerTh watermark). Clipchamp (browser editor, 400 voices, watermark-free
   1080p exports, free for every personal Microsoft account) = voice-inside-
   video when assembling in the editor.

### 1b. What changed since the sibling doc (2026-11-22, same day)

- **Gemini free tier tightened 2026-11-03:** 3 RPM / 10K TPM / 10 RPD.
  The sibling doc said "rate-limited not credit-limited" without numbers;
  the number is now 10 requests/day, which changes the workflow (batch
  whole scripts per call). Hero-lines-only stands, and is now load-bearing.
- **Chatterbox watermark confirmed:** every Chatterbox output carries
  Resemble AI's PerTh watermark. The sibling doc said "follow Resemble's
  watermarking guidance"; the fact is the watermark is baked in. Demoted.
- **Kokoro repo quiet since Aug 2025** (last commit Aug 6, 2025) — noted,
  not a blocker: the weights are fixed and Apache 2.0; nothing about the
  shipped audio depends on new commits.
- **Qwen3-TTS release date corrected:** released Jan 22, 2026 (not
  "late November 2025" as one guide says); last commit Mar 17, 2026.
  Maintained, and the maintained cloning pick.

---

## 2. Music generation — the picks (new in this lane)

The sibling doc covered voiceover but never picked music tools; the
Island audio row (§5c) only said "Bannon Jukebox + generated voiceovers +
crowd/ambience beds" with `MusicList.jsfb` missing. These are the picks,
verified 2026-11-22. **The trap in this category is the licence, not the
quality:** the most-recommended free music model (MusicGen) is the one
you legally cannot ship. Check code licence and weights licence
separately — they are often different.

### 2a. The picks table

| Tool / model | Free allowance | Quality / capability | Watermark | Commercial use | Verdict |
|---|---|---|---|---|---|
| **ACE-Step 1.5 (ACE Studio + StepFun, local)** | **Unlimited on your own hardware** — runs locally in <4 GB VRAM (XL 4B wants ≥20 GB); full song in <2 s on A100, <10 s on RTX 3090; also free hosted at acemusic.ai (ACE-Step generations use no credits) and a free HF Space demo | **Top open quality — rated between Suno v4.5 and v5.** Full songs **with vocals**, 50+ languages, verse/chorus structure, covers, editing, LoRA training; up to ~10 min nominal (clean single-pass ~90–120 s, longer via batching); ComfyUI native | None | **Yes — MIT, code AND weights** (HF `ACE-Step/Ace-Step1.5`, tagged `mit`; trained on licensed + royalty-free/public-domain + synthetic data). Model card: "You can strictly use the generated music for commercial purposes." | **PICK #1 — the music workhorse.** Entrance themes, jukebox songs, promo music. `git clone https://github.com/ACE-Step/ACE-Step-1.5.git`, `uv sync`, `uv run acestep` (web UI at localhost:7860) / `uv run acestep-api` (REST at localhost:8001). **Caveat, do not skip:** the README warns generated songs can unintentionally resemble existing styles — check originality of anything released commercially and disclose it was AI-generated. |
| **Stable Audio 3.0 Small / Medium (Stability AI, local)** | **Free to download and run locally** — Small 0.6B (up to 2 min, ~6 s for 2 min on a laptop CPU, <2.5 GB VRAM), Medium 1.4B/2B (up to 6 min 20 s, 5–6.5 GB VRAM, needs CUDA + Flash Attention 2); Small SFX 0.6B for sound effects; 44.1 kHz stereo; HF repos gated (accept licence to download) | Strong instrumental music + sound effects; trained on fully licensed data (AudioSparx ~806k recordings + ~470k CC Freesound recordings, copyright-screened); **instrumental only — no vocals, no sung lyrics** | None | **Yes, with conditions — Stability AI Community License.** Commercial use is free **below $1M aggregate affiliate annual revenue**, with **registration** and a **"Powered by Stability AI" credit**. Above $1M needs an Enterprise licence. You own your outputs. Barred: using the models/outputs to build another foundation model. | **PICK #2 — instrumental beds, loops, SFX.** Menu music, arena ambience beds, Island hub loops, crowd/ambience beds under dialogue, sound effects (Small SFX). The no-vocals limit is why it is #2, not #1 — pair it with ACE-Step for anything that needs a voice. |
| **Stable Audio Open 1.0 (Stability AI, local)** | Free to download and run locally under the same Community License (<$1M revenue) | Instrumental, up to 47 s (Open 1.0) / 11 s (Open Small) — short | None | **Yes, same Community License terms as 3.0** | Superseded by Stable Audio 3.0 Small/Medium for Bannon's needs (longer tracks). Listed so an old reference to "Stable Audio Open" is not mistaken for a different licence. |
| **MusicGen (Meta, AudioCraft, local)** | Free, unlimited locally (300M / 1.5B / 3.3B; 16 GB+ VRAM for Large); free HF Spaces demo | Good instrumental music from text/melody prompts; **instrumental only, no realistic vocals**; not updated since 2024, quality now below Suno/Udio/ACE-Step | None | **NO — weights are CC-BY-NC 4.0 (non-commercial).** The GitHub badge says MIT — that covers the **code only**. Meta's README, verbatim: "The code in this repository is released under the MIT license... The models weights in this repository are released under the CC-BY-NC 4.0 license." You cannot monetise MusicGen output, distribute it, use it in client work or ads, or put it in a commercial game. | **REJECTED for shipping. Prototyping/reference only.** This is the correction this lane exists to record: any earlier assumption that MusicGen is the commercial-safe free music pick is wrong. Do not build the Jukebox on it. |
| **Suno (hosted)** | **Free: 50 credits/day** (resets daily, no rollover; Suno counts that as ~10 songs), free models (v6-mini), shared queue, 4 concurrent generations | Best-known song generator; full songs with vocals, verse/chorus, stems on paid plans | **Yes — every free-plan track is watermarked** | **NO on Free.** Pricing page, in plain text: "No commercial use." Free plan also has **no song downloads** (since Sep 3, 2026 — only a small number of trial downloads). Commercial rights start at **Pro $8/mo billed annually ($10/mo monthly)**, 2,500 credits/mo, 20 song downloads/mo. | **Reference/demo only. Do NOT ship on Free.** Use to audition what a theme *could* sound like, then rebuild the keeper in ACE-Step. If the owner ever pays $8/mo, Suno Pro becomes the hero-theme pick (and the 20-download cap still limits it). |
| **Udio (hosted)** | Free: 10 credits/day within a 100-credit monthly limit, up to 3 full-length (2:10) songs/day | Full songs with vocals (v1 / v1.5 / v1.5 Allegro); lively, nuanced | N/A — you cannot get the file out | **NO on every plan, including paid.** Terms (last revised Nov 12, 2025): Udio and/or its licensors **own all output**; output is for **personal, non-commercial use only**; **you may not download any copy** of your output, and may not post it to YouTube, Facebook, Instagram, TikTok, Spotify or SoundCloud. Downloads disabled for everyone since Oct 29–30, 2025 (UMG deal). Paying buys credits and features, not rights or downloads. | **REJECTED entirely — not even for reference.** A track that cannot leave Udio cannot be auditioned against a Bannon cut, and no sum of money buys the rights. Do not spend time on it. |
| Mubert / Soundraw / Beatoven / AIVA (hosted) | Free tiers exist (Mubert: limited free generations; Soundraw/Beatoven: free to try) | Decent royalty-free-style beds | Varies | Varies by plan; Mubert free is personal/non-commercial, commercial needs a paid licence; AIVA keeps copyright on free and requires credit | **Not picked.** Nothing they offer free beats ACE-Step (songs) or Stable Audio 3.0 (beds) on licence, and their free tiers are all non-commercial. Listed so a future lane does not re-open them without checking. |

**Recommendation — use two, in this order:**
1. **ACE-Step 1.5 local — the music workhorse.** Unlimited, MIT, full
   songs with vocals. Entrance themes, jukebox songs, promo music.
2. **Stable Audio 3.0 Small/Medium local — the beds and SFX.** Menu
   loops, arena ambience, Island hub loops, crowd beds under dialogue,
   sound effects. Community License: register with Stability AI, keep the
   "Powered by Stability AI" credit, stay under $1M revenue or get an
   Enterprise licence later.

### 2b. What the music is for (jobs, not vibes)

- **Entrance themes:** one per wrestler, ~2 min, full song (ACE-Step).
  A theme is a wrestler's identity the way a voice is — same theme every
  time they come out, same as one voice per character forever (§6).
- **Jukebox tracks:** the `BANNON_JUKEBOX` library — menu music, show
  themes (one per weekly show), PLE/event themes, Island district themes
  (ACE-Step songs + Stable Audio beds).
- **Beds and loops:** crowd/ambience beds under narration and dialogue,
  arena hum, hub loops (Stable Audio 3.0 — instrumental, loops cleanly,
  ducks under dialogue at −24 LUFS).
- **Sound effects:** ring bell, crowd pops, UI stingers (Stable Audio 3.0
  Small SFX; ElevenLabs SFX is also good but burns the same 10k free
  credits as its TTS — do not spend voice credits on SFX).

---

## 3. Slot assignment — which pick does which job

| Slot / job | What it is | Pick | Source text / notes |
|---|---|---|---|
| **Story Mode narration** | Book narration between matches, chapter intros, "previously" recaps | **Kokoro-82M** (one fixed narrator voice for the whole Story Mode — the "book voice") | Cleaned book text (rewritten better than the books, like a real writer; do not change the story, fix what sounds too AI-made). ~120 words intro + ~150 words in-between + ~80 words post-match ≈ 350 words ≈ 2.3 min per chapter. |
| **Promo / dialogue** | Wrestlers speaking in promos, backstage, in-between movies, post-match | **Qwen3-TTS** (VoiceDesign or approved-reference clone, one voice per character) + **Kokoro-82M** for characters whose Kokoro voice already fits | Cleaned dialogue, one voice per character, consistent across all their chapters. Hero two-person promo scenes: **Gemini 3.8 Flash TTS** (multi-speaker, max 2/request, batch the whole scene into one call). |
| **Universe promos** | Self-Promo / Call-Out / Open Challenge lines, draft announcements, Watch Show commentary-style lines | **Kokoro-82M** (bulk) + **Gemini** for draft announcements / hero lines | Generated from the rivalry + cleaned dialogue; the line is written first, voiced second. ~60 words each, ~19 templates ≈ 8 min. |
| **Island quest-givers** | Quest intro + completion lines, faction intros, shop/hub barks | **Qwen3-TTS** (distinct voice per quest-giver — these are the characters the player talks to most) | God Within quest text (re-skinned Island beats). ~100 words each, 42 clips ≈ 30 min. |
| **Menu / announcer lines** | Chapter-select narration, unlock splash, short re-usable barks | **Kokoro-82M** (batch short lines together — Kokoro is weak on very short utterances) or **TTSMaker** (commercial on free, quick one-offs) | Short, re-usable lines, not per-chapter. TTSMaker: download within 30 min, captcha per conversion. |
| **Entrance themes** | One theme per wrestler, ~2 min, plays on every entrance | **ACE-Step 1.5** (full song with vocals, MIT, commercial) | Theme brief per wrestler from the books (brand palette, character, heel/face energy). Same theme forever — a theme change is a re-cast, recorded in the registry like a voice re-cast. |
| **Jukebox tracks** | Menu music, weekly-show themes, PLE/event themes, Island district themes | **ACE-Step 1.5** (songs) + **Stable Audio 3.0** (instrumental beds/loops) | `BANNON_JUKEBOX` registry (§4). One show theme per weekly show first (7 Book 5 weeklies), then the other brands. |
| **Crowd / ambience beds** | Beds under narration/dialogue, arena hum, hub loops | **Stable Audio 3.0 Small/Medium** (instrumental, loops cleanly) | Mix at −24 LUFS under dialogue at −16 LUFS; music ducks under dialogue, never over it. |

---

## 4. Registry paths + naming (where it all lands)

### 4a. Voiceover

- **Audio files:** `assets/audio/bannon/vo/`
  - Story: `VO_STY_B<book>_<nnn>_<slot>.mp3` (e.g. `VO_STY_B1_001_intro.mp3`,
    matching the video it goes with, `STY_B1_001_intro.mp4`).
  - Universe: `VO_UNI_<show>_<promo-type>_<nnn>.mp3`.
  - Island: `VO_ISL_Q<nnn>_<intro|complete>.mp3`.
  - Ship MP3/OGG in the web build (WAV masters kept separately, not shipped).
- **Voice cast sheet:** `assets/story/voices/VOICE_CAST.json` — one row per
  character: character, tool (Kokoro voice name / Qwen3-TTS reference file
  or VoiceDesign prompt), pitch/speed, emotion notes, first chapter used.
  Narrator = one voice for the whole Story Mode. Characters include Bannon,
  Grixf, Stick-Up, Zenith, Cold Frost, Zero Point, Finxsse, Saito, Jager,
  Ford, Hall Nighter, etc. — each gets their own row. **A character's voice
  never changes between books** (§6).
- **Cutscene registry:** `assets/story/cutscenes/CUTSCENES.json` (extend
  to cover Universe + Island, or one registry per mode with the same
  fields): chapter/quest/promo, slot, prompt, generator, model, seed,
  reference image, duration, resolution, **voiceover file**, **voice cast
  row**, status (generated / approved / retake), book file + line it came
  from, BK2 settings if a BK2 was also made.
- **Subtitles:** one `.vtt` per voiced clip, same basename as the audio
  file. Subtitles are a commercial-standard requirement, and the fallback
  if a voice line is ever re-recorded.
- **Qwen3-TTS reference files:** keep approved reference clips under
  `assets/story/voices/refs/<character>/` with a consent note (who
  provided it, when, for which character). No reference clip without a
  consent note ships or gets used.

### 4b. Music

- **Audio files:** `assets/audio/bannon/music/`
  - Entrance themes: `THEME_<fighter-slug>.mp3` (e.g. `THEME_bannon.mp3`).
  - Jukebox songs: `JBX_<show|mode>_<nnn>_<title-slug>.mp3`.
  - Beds/loops: `BED_<arena|district|menu>_<nnn>.mp3` (loopable, note the
    loop point in the registry).
  - SFX: `SFX_<name>.mp3` under `assets/audio/bannon/music/sfx/`.
- **Music registry:** `BANNON_JUKEBOX` — one entry per track: track id,
  title, job (entrance theme for X / show theme / menu / bed / SFX),
  generator + model, prompt/lyrics, duration, loop point (beds), licence
  note (ACE-Step MIT / Stable Audio Community License + registration),
  status (generated / approved / retake), and the fighter/show/mode it
  belongs to. This replaces the missing 2K26 `MusicList.jsfb` (64 KB,
  missing) — Bannon's music list is rebuilt from the books' shows, not
  decoded from 2K.
- **Deploy rule (same as video/voice):** add `assets/audio/bannon/` (vo
  + music) to **BOTH** deploy lists (`build_deploy_tree.py` WHOLE_DIRS
  and `bundle_apk_assets.cjs`) in the same PR, or it 404s on phone/APK.
  Fresh `phone_play` census + `report.json` after every batch.

### 4c. Mix spec (commercial standard, from the sibling doc §3c/§5e)

- Narration/dialogue at **−16 LUFS**; crowd/ambience bed underneath at
  **−24 LUFS**; music (Jukebox) **ducks under dialogue, never over it**.
- No robotic flat read on hero lines — re-record with Gemini/ElevenLabs
  (paid) if a local line sounds flat.
- Every clip ships with its subtitle file and its script line (book file
  + line) in the registry.

---

## 5. Volume estimate

### 5a. Voiceover — ~2 hours floor (unchanged from the sibling doc §3c)

- Spoken pace ≈ 150 words/minute.
- Story Mode: ~350 words/chapter ≈ 2.3 min × 34 chapters (floor) ≈
  **80 minutes**.
- Universe promos: ~60 words each × ~19 templates ≈ **8 minutes**.
- Island quests: ~100 words each × 42 clips ≈ **30 minutes**.
- **Total floor ≈ 118 minutes ≈ 2 hours of voiceover, ~120 MB as MP3
  128 kbit/s** (WAV masters kept separately).
- True total rises after the TXT grep (Book 1 alone is 23 chapters with
  3 named matches) — the "≥34 chapters" floor is a floor, not the total.
- **Speed:** Kokoro at ~5× real-time on CPU = 2 hours of audio in ~25 min
  of compute; ~200× on a GPU = under a minute. Qwen3-TTS/Gemini are
  per-line, slower, used only for character/hero lines. This is why the
  local route is the only "whole bunch" route — the hosted free tiers
  (ElevenLabs 10 min/month, TTSMaker 20k chars/week, Gemini 10 requests/
  day) would take months to carry the bulk.
- **Hosted-free sanity check on the floor:** ElevenLabs free (10 min/mo)
  would take ~12 months for 2 hours. TTSMaker (20k chars/week ≈ 25–30
  min/week) would take ~4–5 weeks for 2 hours. Gemini free (10 requests/
  day, ~5,000 chars/call) would take ~3–4 weeks of daily calls. Kokoro
  local does it in under half an hour of compute. That is the whole
  argument for local-first in one paragraph.

### 5b. Music — floor is the cast + the shows, not the whole roster

- **Do not scope entrance themes to the full roster on day one.** The
  roster is 587 fighters (PR #388); 587 themes × ~2 min ≈ 20 hours of
  music. That is a later phase, not the floor.
- **Floor:** Story Mode cast themes (the wrestlers in the ≥34 chapters —
  roughly 25–40 themes) + 7 weekly-show themes (the Book 5 weeklies:
  MONDAY NIGHT NWC, WEDNESDAY NIGHT SLAUGHTERHOUSE, FRIDAY NIGHT JPCW,
  SATURDAY NIGHT LEVEL 99, SUNDAY NIGHT CORE UNLOCKED, MONDAY NIGHT IRON,
  WEDNESDAY NIGHT VOGUE) + menu + Island hub loops + beds ≈ **45–60
  tracks ≈ 2 hours of music, ~120 MB as MP3 128 kbit/s**.
- **Speed:** ACE-Step 1.5 does a full song in <10 s on an RTX 3090
  (<2 s on A100); 60 tracks is under an hour of generation even with
  retakes. Stable Audio 3.0 Small does 2 min of audio in ~6 s on a laptop
  CPU. Music is not the bottleneck — the bottleneck is writing good theme
  briefs and listening to each track by ear before it counts as done.
- **Combined audio floor:** ~2 hours VO + ~2 hours music ≈ **4 hours of
  audio, ~240 MB as MP3 128 kbit/s**, plus WAV masters kept off the ship
  path.

---

## 6. Rules (do not break these)

Carried over from the sibling doc §3d, plus the music rules this lane adds.

- **Never clone a real person without consent** — no real WWE wrestler's
  voice, no real celebrity, no real person's voice from a clip. Character
  voices are Kokoro's fixed voices, Qwen3-TTS VoiceDesign voices (made
  from a text description — no real person at all), or Qwen3-TTS clones
  from a reference the owner or a voice actor provides with consent. This
  is a legal rule, not a preference. Qwen3-TTS has no built-in safeguards
  against unauthorised cloning — the safeguard is this rule and the
  consent note in §4a.
- **Never ship a voice that sounds like a WWE Superstar doing a WWE promo.**
  The lines are the books' lines, in the cleaned writer's voice.
- **Never ship a theme that sounds like a WWE entrance theme, a real
  wrestler's theme, or a real song.** ACE-Step's own README warns
  generated songs can unintentionally resemble existing styles — listen
  to every theme by ear, check originality before it ships, and disclose
  it was AI-generated. If a theme sounds like a real song, regenerate it.
- **Subtitles always.** Every voiced line has a `.vtt` + a script entry.
- **One voice per character, forever. One theme per wrestler, forever.**
  If a voice model is retired (Chatterbox already is), re-cast that
  character once, record it in the cast sheet, and re-record their lines
  — do not mix two voices for one character. Same for a theme: a theme
  change is a re-cast, recorded in `BANNON_JUKEBOX`, and the old theme
  is retired, not mixed in.
- **Licence hygiene:** Stable Audio 3.0 commercial use needs registration
  with Stability AI + the "Powered by Stability AI" credit, and ends at
  $1M aggregate affiliate annual revenue (Enterprise licence after that).
  ACE-Step is MIT with no revenue cap and no attribution requirement.
  Nothing from MusicGen, Suno free, Udio (any plan) or ElevenLabs free
  ships in the game — their licences forbid it. If a track or line was
  made on a free non-commercial tier, it is a demo, not a ship file, and
  it never goes in `assets/audio/bannon/`.
- **No card, no purchase, no licence application without a go-ahead.**
  The paid upgrades named here (ElevenLabs Starter $6/mo, Suno Pro
  $8/mo annual, Stable Audio Enterprise above $1M) are owner decisions,
  not this lane's to make.

---

## 7. Verification log (what was checked, when, where)

All checks 2026-11-22, by web search + vendor/model-card pages.

| Pick | Checked | Result |
|---|---|---|
| Kokoro-82M | HF model card `hexgrad/Kokoro-82M` (license: apache-2.0); AssemblyAI open-source TTS guide (checked Nov 12, 2026); Cartesia comparison | Apache 2.0 code + weights, commercial yes, 54 voices / 8 langs, last commit Aug 6, 2025. Confirmed. |
| Qwen3-TTS | HF collection + repo `QwenLM/Qwen3-TTS`; arXiv:2601.15621; AssemblyAI guide | Apache 2.0 code + weights, commercial yes, 3-s clone, VoiceDesign, 10 langs, last commit Mar 17, 2026. Confirmed. Released Jan 22, 2026. |
| Chatterbox | GitHub README `resemble-ai/chatterbox` (retirement notice); AssemblyAI + Bland.ai comparisons | MIT, commercial yes, **retired Aug 2026, no support/updates**, **PerTh watermark on every output**. Demoted to fallback. |
| Gemini 3.8 Flash TTS | Google AI Studio pricing page; Google AI Developers Forum thread (Nov 2026) | Free of charge on free tier; **free tier now 3 RPM / 10K TPM / 10 RPD since Nov 3, 2026**; 2 speakers/request max; free-tier data used to improve products. Confirmed + tightened. |
| ElevenLabs free | ElevenLabs pricing/help centre via reviews checked Oct 27 / Nov 11 / Nov 15–17, 2026 | 10,000 credits/mo ≈ 10 min (v4), no rollover, **no commercial use**, attribution required, no IVC; commercial from Starter $6/mo. Confirmed. |
| TTSMaker | ttsmaker.com pricing via reviews checked Nov 7, 2026 | 20,000 chars/week, some voices unlimited, **commercial yes, no attribution**, captcha per conversion, 500–3,000 chars/conversion, files deleted after ~30 min. Confirmed. |
| ACE-Step 1.5 | HF model card `ACE-Step/Ace-Step1.5` (license: MIT); repo `ACE-Step/ACE-Step-1.5`; acemusic.ai pricing (checked Nov 7, 2026) | MIT code + weights, commercial yes, full songs with vocals, <4 GB VRAM, rated between Suno v4.5 and v5. Confirmed. |
| Stable Audio 3.0 | Stability AI announcement page; therundown.ai (checked Aug 31, 2026); ai-opensource.com model page | Community License; commercial free **under $1M revenue, with registration + "Powered by Stability AI" credit**; instrumental only, no vocals; Small up to 2 min, Medium up to 6:20. Confirmed. |
| MusicGen | AudioCraft README (Meta, verbatim licence split); Patchbay licensing matrix (verified Sep 12, 2026); multiple 2026 reviews | Code MIT, **weights CC-BY-NC 4.0 — non-commercial**. Rejected for shipping. |
| Suno free | Suno pricing page via reviews read Nov 3 / Nov 16–17, 2026 | 50 credits/day, **watermarked, no downloads, no commercial use**; commercial from Pro $8/mo annual. Rejected for shipping on Free. |
| Udio | udio.com/pricing + ToS (last revised Nov 12, 2025) via reviews read Oct 10 / Nov 4 / Nov 9, 2026 | **No downloads on any plan since Oct 2025; Udio owns all output; personal non-commercial only on every plan.** Rejected entirely. |

**Not re-verified in this lane (out of scope, trust the sibling doc):**
video generators (Flow/Veo 3.1 Lite, Seedance 2.0, Wan 2.2), BK2 tooling
and licence (RAD Video Tools 2026.11), Clipchamp terms. Re-verify each on
its vendor page on the day generation starts.

---

## 8. Build order (voice + music only)

1. **Voice cast first:** write `VOICE_CAST.json` (Kokoro voice per
   character + Qwen3-TTS VoiceDesign prompts / approved references).
   Record the narrator's lines for Book 1 before generating Book 1's
   videos — the voice leads the video, not the other way round.
2. **Book 1 voices:** narration + dialogue for Book 1's chapters on
   Kokoro/Qwen3-TTS, hero lines on Gemini (batched, ≤10 calls/day).
   One chapter / one proof / one PR. Subtitles with every clip.
3. **Theme briefs + first themes:** write a one-paragraph theme brief
   per Story Mode cast wrestler from the books, then generate their
   entrance themes on ACE-Step 1.5. Listen to each by ear; regenerate
   anything that sounds like a real song or a WWE theme.
4. **Show themes + beds:** 7 weekly-show themes (ACE-Step) + menu /
   hub loops and beds (Stable Audio 3.0). Register with Stability AI
   and record the "Powered by Stability AI" credit before shipping any
   Stable Audio track.
5. **Universe + Island voices and themes** after Book 1 proves, in the
   same order (voices first, then themes).
6. **Deploy rule, every PR:** new audio paths in BOTH deploy lists;
   fresh `phone_play` census + `report.json`.

## 9. Owner questions that block building (already flagged — do not assume)

From the sibling doc §7, unchanged: Life in Limbo + Tag Match of
Isolation rules; Zero Point's death (real/worked/kayfabe); 4-vs-7
Labyrinth gatekeepers; Tower vs Tower of Babel identity; War Games team
split/entry/win; Book 7 existence; preface files/order; loser-path canon
handling; any line sounding too AI as each book is built — flag as we go.
**New question from this lane:** none that blocks building — the paid
upgrades (ElevenLabs Starter $6/mo, Suno Pro $8/mo annual) are optional
future owner calls, not blockers, because the free local picks already
cover every slot. The Stable Audio registration + credit is admin, not
an owner question, but record it in the PR when it is done.

## 10. Sources

- Sibling lane: `~/workspace/bannon-bk2-videos-voiceovers-all-modes.md`
  (§3 voiceover plan, §2 video plan, §5 replacement matrix).
- TTS: AssemblyAI "Best free TTS APIs and open-source text-to-speech
  models (2026)" (checked Nov 12, 2026); Cartesia "Best open-source TTS
  models, compared by license"; Bland.ai open-source TTS compared (Nov
  2026); HF model cards `hexgrad/Kokoro-82M`, `ACE-Step/Ace-Step1.5`;
  Qwen3-TTS tech report arXiv:2601.15621; GitHub READMEs
  `QwenLM/Qwen3-TTS`, `resemble-ai/chatterbox` (retirement notice);
  Google AI Studio pricing + Google AI Developers Forum (Gemini TTS
  free-tier cut, Nov 3, 2026); ElevenLabs pricing/help centre via
  ranthis.com, dev.to, voicestars.co (Nov 2026); TTSMaker pricing via
  techpilot.ai, testedintelligence.com, revtons.com (Nov 2026).
- Music: HF model card `ACE-Step/Ace-Step1.5`; acemusic.ai pricing
  (checked Nov 7, 2026); Stability AI "Meet Stable Audio 3.0" page;
  Patchbay "AI Music Model Licensing Matrix" (verified Sep 12, 2026);
  topuseai.com "Free AI Music Generators: Which Can You Legally Sell?";
  AudioCraft README (MusicGen licence split, verbatim); Suno pricing
  via layer3labs.io, toolhunter.ai, stork.ai (Nov 2026); Udio pricing +
  ToS via academy.techpresso.co, litmustools.com, blog.paulbreit.com
  (Oct–Nov 2026).
