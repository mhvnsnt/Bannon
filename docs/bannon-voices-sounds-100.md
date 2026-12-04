# Bannon — Voices + Sounds, 100% (record, 2026-11-23)

Owner order 2026-11-22: voices for every character, from the freest free voice generators, plus wrestling sounds (grunts, hit reactions, pain, exertion) and talking lines from 2K26 / other 2K games, generated for everything, 100%.

Workspace-only. Nothing pushed, merged, or live in the game yet.

## 1. Free voice tools (verified 2026-11-22, web search + vendor docs)

Full table: `~/workspace/bannon-voices/free-tts-tools.md`

| Tool | Free limit | Quality | Licence | Runs here? |
|---|---|---|---|---|
| **Kokoro-82M** | Unlimited (local) | Very good — UTMOS 4.302, #1 TTS Arena at launch | Apache 2.0, commercial OK | YES — best fit. `pip install kokoro soundfile` + `espeak-ng`; 326 MB weights (86 MB ONNX q8); CPU ~14x realtime |
| **Piper** | Unlimited (local) | Good, clean, slightly flat vs Kokoro | GPL-3.0 engine; each voice has its own licence — some research-only (e.g. Lessac) | YES — lightest. 21–137 MB/voice; CPU ~10x realtime |
| **Qwen3-TTS** | Unlimited local; hosted 110k chars free for 90 days | Excellent — 3-s cloning, voice design from prompt, emotion, 10 langs | Apache 2.0, commercial OK | GPU-GATED — CUDA-only officially; 0.6B 2.5 GB / 1.7B 4.5 GB; CPU RTF 3–5x (too slow for bulk). No GPU in this sandbox |
| **Edge-TTS / Microsoft** | No published hard cap, $0, no key/signup — unofficial endpoint, undocumented rate limits | Very good — same Azure neural voices, 400+ voices | Code GPL-3.0; service ToS-grey, no SLA, no explicit commercial grant | YES — trivial, no model download. Prototype/one-off only, keep out of shipped pipeline |
| **TTSMaker** | 20,000 chars/week (~21–25 min); 500 chars/conversion; captcha per conversion | Good neural web voices, 600+ voices | Proprietary; free audio includes commercial rights | Browser only, no API on free — not scriptable |
| **Google Cloud TTS** | Standard/WaveNet 4M chars/mo free (~74 hrs); Neural2/Chirp/Studio 1M/mo | Standard robotic; WaveNet good; Chirp 3 HD most natural | Proprietary. Billing must be enabled even for free use — auto-charges past cap | NOT set up — needs GCP project + billing + credentials |
| **Gemini Flash TTS** | Cloud: no free usage. Gemini API free tier "free of charge", no published allowance, rate-limited. 3.8 Flash: free Standard through 31 Dec 2026, then $1/$18 per 1M tokens | Excellent — 2,000+ voices, voice design, native 2-speaker dialogue (3.8) | Proprietary Google; free-tier content used to improve products | NOT set up — needs API key |
| **ElevenLabs** (benchmark only) | 10,000 credits/mo (~10 min v4, ~18–21 min Turbo/Flash); no rollover | Best-in-class — most expressive, best cloning | Proprietary. Free: no commercial use, attribution required | NOT set up — needs account + key |
| **Coqui XTTS v2** | Unlimited local | Very good cloning (MOS ~4.0), 6-s clip, 17 langs | CPML — non-commercial, no licence to buy (Coqui shut down); toolkit MPL 2.0 | GPU recommended; ~2.1 GB; CPU slow. Do NOT use for anything shippable |

Sandbox (actually run): 4 CPUs, 7.7 GB RAM, 118 GB free disk, Python 3.12.3, no GPU. Kokoro + Piper are the only bulk tools that run well here.

Recommendation (freest-first): bulk/shipped voices now = Kokoro-82M + Piper. Character-voice cloning = Qwen3-TTS on a GPU box when available; do not use XTTS for anything shippable. Edge-TTS = zero-setup quality bridge only. Google Cloud TTS (4M/mo free) and Gemini Flash (hero lines) need an owner decision (billing / API key). Do not ship on ElevenLabs free, TTSMaker, or XTTS.

## 2. Voice cast — 124 entries, 121 distinct voices

Full cast: `~/workspace/bannon-voices/voice-cast.md` (1,107 lines) + `voice-cast.json`

- §A: all **86** book-named people, each with voice ID, pitch/style notes, closest-match note, 1 promo + 1 in-match line.
- §B: **34** extra named match participants beyond the 86 (Jester, Chainlink, Cruz, Silas The System, Hitman, Club God, Papa Bones, Onyx the Book 7 boss, Moppy the mop — no voice, squeak SFX only — etc.).
- §C: narrator (`af_heart`, fixed), ring announcer (Qwen3 `Aiden`), referee (`af_river`), custom-character voice picker (7 unused English Kokoro voices + Qwen3 VoiceDesign; male default is a player-described VoiceDesign since all 9 US male Kokoro voices are taken).
- Kokoro-82M — all 54 voices confirmed via hexgrad/Kokoro-82M VOICES.md: 20 American English, 8 British, 3 Spanish, 1 French, 4 Hindi, 2 Italian, 5 Japanese, 3 Portuguese, 8 Chinese. Grades noted where they matter (`af_heart` A, `af_bella` A-, `am_adam` F+, most male Kokoro voices D).
- Qwen3-TTS — 9 presets confirmed (Ryan, Aiden, Vivian, Serena, Uncle_Fu, Dylan, Eric, Ono_Anna, Sohee) + VoiceDesign (1.7B, description-only, no real person). Only 2 presets used as voices (Ryan → Ford, Aiden → announcer); everything else Qwen3 is a unique VoiceDesign per character.
- Kokoro used: 25 of 54 (21 English character/narration voices + 4 native-language voices: `jm_kumo` for Kenji/Iida Japanese lines, `em_alex`/`em_santa` for Spanish lines, `jf_alpha` for Kiko). Qwen3 VoiceDesign: 99 characters.
- Verified counts in file: 86 §A headings, 34 §B headings, 4 §C headings, 120 promo + 120 in-match lines in §A/§B, 8 sample lines in §C.
- **No-clone rule honored:** no real person's voice is cloned or impersonated. Where books echo a real-world archetype, entries are labeled closest-match to the archetype, not the person (Ford = generic superhero android, explicitly NOT John Cena; Cain = generic dark executioner, NOT New Jack/Undertaker; Slump = generic blustering businessman-president, NOT any real president; Agent Smith, Speedy Gonzales likewise flagged). All other entries read "Original — no real-person match."
- Flags preserved, not guessed: Kiko Tanaka cast female (fights for the Women's title, B3-M12) with owner-confirm flag; Gorgon / Aerialist / Onyx gender unconfirmed (VoiceDesign placeholders, audition TBD); Guardian/Solari one-or-two, Captain Silas vs Silas The System, Sam Kennedy relation — all flagged; Zero Point's lines marked HELD pending the Book 2 crane-death ruling; `am_adam` (Triple X, grade F+) flagged audition-first with a Qwen3-VD fallback.

## 3. Generated audio — verified on disk 2026-11-23 ~04:30

Location: `~/workspace/bannon-voices/audio/` (43 MB) + `~/workspace/bannon-voices/sfx/` (412 KB)
Index: `~/workspace/bannon-voices/audio/index.json` — 153 story entries: **133 generated, 19 pending-qwen3-tts, 1 pending-unassigned**
Generation report: `~/workspace/bannon-voices/generation-report.md`
Generator: `~/workspace/bannon-voices/generate-kokoro-onnx.py` (Kokoro-82M via ONNX — torch pip install failed on download size/time, ONNX path proven instead)

### Story Mode: ALL 133 Kokoro-tier lines GENERATED — 856.2 s (14.3 min) of audio
By book: B1 13/13, B2 12/12, B3 30/30, B4 24/24, B5 37/37, B6 17/17.
- **147 WAV + 147 VTT on disk, 0 defects** — every WAV is 24 kHz mono, every WAV has a matching `.vtt` subtitle. (147 = 133 story + 14 gameplay; see below.)
- Index re-checked on disk: 133 generated, 0 missing files.
- Pending story: 19 Qwen3-TTS lines + 1 unassigned (debate speaker).

### Gameplay: 14 of 31 Kokoro-tier lines done (all 10 Bannon + 4 Finxsse)
- **Cut off by SIGTERM:** the generation job was terminated after ~2 h when the worker session ended, during the gameplay run (no `ALL-DONE` in the log). The kill landed after the story work finished.
- **Only 17 lines were cut off:** Finxsse PROMO-01; Atlas ENT/WIN/LOSE/TAUNT/PROMO-01; Cain Elias ENT/WIN/LOSE/TAUNT/PROMO-01; Narrator MENU-01/02/03, ANNOUNCE-ENT-01, ANNOUNCE-WIN-01/02.
- Resume command (one line, in generation-report §4): `cd ~/workspace/bannon-voices && .venv/bin/python generate-kokoro-onnx.py --gameplay` — or the 17 `--line` calls listed there to avoid re-generating the 14 done ones.

### Wrestling SFX: 15 synth clips
In `~/workspace/bannon-voices/sfx/`: `sfx_grunt_low.wav`, `sfx_grunt_mid.wav`, `sfx_grunt_high.wav`, `sfx_hit_light.wav`, `sfx_hit_medium.wav`, `sfx_hit_heavy.wav`, `sfx_pain_short.wav`, `sfx_pain_long.wav`, `sfx_exertion_breath.wav`, `sfx_exertion_lift.wav`, `sfx_bodyslam.wav`, `sfx_slap.wav`, `sfx_rope_bounce.wav`, `sfx_bell.wav`, `sfx_crowd_swell.wav` (+ `index.json`).
Synthesised (not sampled from 2K26) — **no 2K26 sound IDs were invented**; no decoded 2K26 sound table was in hand. Real 2K26 sound lists (Sdb strings, subtitle files) remain a pull item.

### Audio bricks
- `~/workspace/bannon-voices/voice-router.js` — `node --check` clean. Voice router: Kokoro first, Qwen3 second, Gemini hero only. Headless tests pass.
- Line scripts: `lines.json`, `lines.csv`, `gameplay-lines.json`, `extract-lines.py`.
- Per-character audio directories under `audio/`: atlas, bannon, cain-elias, club-god, cody, elias, finn-mac, finxsse, ford, hitman, judas-messiah, narrator, pablo, toxin, triple-x.

### Flags / corrections
- **Elias vs Cain Elias** slug to two audio directories (`audio/elias/` and `audio/cain-elias/`) for the same character. Index paths are correct for both; a later pass should merge the directories and re-point the index.
- 24-line script-tag vs cast-brief tier conflict (owner call).
- Qwen3-TTS (19 story + 9 gameplay) and Gemini hero scenes still pending — need a GPU box (Qwen3) / API key (Gemini).

## 4. What plays headless
- Voice router: passes headless tests (Kokoro → Qwen3 → Gemini fallback order, subtitle per line).
- 133 story lines + 14 gameplay lines + 15 SFX are real audio files on disk, verified format + subtitle match.
- Cast table is complete (124 entries) and scripted (240 sample lines + cutscene lines).

## 5. Still blocked, in plain words
1. 17 gameplay lines cut off by SIGTERM — resume command above, ~minutes of work.
2. Qwen3-TTS lines (19 story + 9 gameplay): need a GPU box — Qwen3 is CUDA-only officially, CPU is 3–5x realtime (too slow for bulk).
3. Gemini hero scenes: need an API key; free Standard ends 31 Dec 2026, then paid.
4. Google Cloud TTS volume (4M chars/mo free): needs billing enabled — owner decision (spend risk past cap).
5. No decoded 2K26 sound table in hand — real 2K26 SFX IDs/names still need a repo pull (Sdb grep).
6. Cast lock + held/flagged items are owner gates (Kiko gender confirm, Zero Point crane-death ruling, `am_adam` audition, Gorgon/Aerialist/Onyx gender, tier conflict).
7. Nothing here is in the repo or the playable build yet — landing is a separate step (branch → PR → merge, binaries via git-authed machine/VM, connector is text-only).
