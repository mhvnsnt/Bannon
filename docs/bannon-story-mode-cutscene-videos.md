# Bannon Story Mode — Cutscene Videos (MP4, generative)

Owner direction, 2026-11-22: WWE's cutscenes / the actual videos — probably MP4s for the
in-between cutscenes that aren't real-time renders — will be replaced by generated MP4s
from a free, top-quality generative thing that can generate a whole bunch of videos.
The real-time render (RTR) stuff is figured out from how the matches go in the books.

## 1. What WWE actually uses — NOT MP4

**Plain answer: the owner was close, but WWE does not use MP4s. WWE uses Bink Video 2,
files ending `.bk2`.**

- Bink Video is a proprietary video format by RAD Game Tools, now Epic Games Tools.
  Extensions `.bik` (Bink 1) and `.bk2` / `.bik2` (Bink 2). Magic bytes `KB2` + revision
  letter. Hybrid block-transform + wavelet codec, up to 4K, 500 kbit/s–200 Mbit/s,
  optional alpha channel. Licensed in 15,000+ games on 14 platforms.
- PCGamingWiki lists the middleware for the WWE 2K series as:
  Physics = Havok, Audio = Wwise, **Cutscenes = Bink Video** — confirmed for WWE 2K20,
  2K22, 2K24; MobyGames lists Bink Video for 2K24 and 2K25 as well. 2K26 follows the
  same series middleware.
- In hand for Bannon: **219 `.bk2` videos, 5.45 GB** (hidden-assets inventory,
  `bannon-hidden-assets-unhidden.md`). Those are WWE's pre-rendered videos — intros,
  Showcase footage, menu loops, titantron content — still unextracted from bf01/02/03.
- FFmpeg / libavcodec can decode Bink 1. **Bink 2 (`.bk2`) is NOT supported by FFmpeg**
  (Wikipedia, 2026). Playing or converting `.bk2` needs RAD/Epic's Bink tools, which
  are licensed, not free.
- Consequence for Bannon: **do not ship `.bk2`.** Bannon is a web/PWA game — HTML5
  `<video>` plays MP4 (H.264) and WebM (VP9) natively on phones and browsers, with no
  licence and no plugin. So the replacement plan is exactly right in spirit, wrong in
  one letter: generate **MP4 (H.264, 1280×720, 24/30 fps)**, not `.bk2`, and wire the
  Story Mode player to MP4. If a WWE `.bk2` ever needs to be studied, decode it with
  the Bink tools on the VM first, then transcode to MP4 — never ship the `.bk2`.

Two kinds of WWE cutscene, keep them separate (this is the owner's split):

| Kind | WWE | Bannon |
|---|---|---|
| Pre-rendered video (non-RTR) | `.bk2` files — Showcase live-action footage, intro movies, in-between movies | **Generated MP4s** — this file's plan |
| Real-time render (RTR) | In-engine, game models, 30 fps, Slingshot cuts to live footage | **In-engine RTR** — Bannon models/arenas, driven by how the match goes in the books (see §5) |

## 2. Free generative video tools — compared, 2026-11-22

Researched 2026-11-22 from vendor pages + independent 2026 round-ups
(techpilot.ai, aivideobootcamp.com, parallax.kr, stacksheriff.com, genrates.com,
professionalstoolkit.com, inferencehub.org). Free tiers change fast — verify on the
vendor's own pricing page before building a workflow on any number below.

| Tool / model | Free allowance | Quality / length | Watermark | Commercial use | Verdict |
|---|---|---|---|---|---|
| **Google Flow — Veo 3.1 Lite** | **50 credits/day, no rollover** = 5 clips/day (10 credits per 8 s clip, 720p) | 720p, 4/6/8 s, native audio, best free quality in blind tests | **No on-frame watermark** (invisible SynthID only; visible mark can be switched off outside IN/KR/VN) | Yes, per Google terms | **PICK #1 — best free quality** |
| Google AI Studio — Veo 3.1 | Rate-limited, not credit-limited; similar to Flow | 720–1080p, 8 s, native audio, no watermark | No on-frame watermark | Yes | Same engine as Flow, alternate door |
| **Seedance 2.0 (ByteDance)** | **~100 credits/day, resetting daily** (per seedance.tv guide, checked 2026-05-30) | 1080p, up to 10 s, multi-model dashboard (Seedance 2.0, Veo 3, Kling) | **No watermark** (per that guide) | Claimed yes | **PICK #2 — best free volume, VERIFY FIRST** |
| **Wan 2.2 (Alibaba, local)** | **Unlimited — $0 per clip, Apache 2.0** | 720p, 24 fps, 5 s per clip (TI2V-5B); ~6 clips/hour on one consumer GPU | **None** | **Yes — Apache 2.0, Alibaba claims no rights over output** | **PICK #3 — best for "a whole bunch", if a GPU is available** |
| Wan 2.6 | Web app 20 renders/month free; DashScope pay-per-second | 1080p, up to 10 s, native audio sync | Varies | Varies | **Do NOT rely on "open source" claims — conflicting sources:** one 2026 source says weights were never published and 2.6 is hosted-only; other round-ups still call it open. Treat as hosted-only. Use 2.2 for local. |
| Kling AI | ~66 credits/day | 720p, best free motion / face consistency | Yes, watermarked | No (free tier) | Good for motion tests, not for shipping |
| Runway Gen-4.5 | 125 credits once (~10 s total) | High | Yes | No (free tier) | One-time trial only |
| PixVerse | 60 credits sign-up, then 30/day | Up to 540p | Yes | No | Too small / too low-res |
| Hailuo (MiniMax) | ~3 videos/day | 720p, 6 s | Yes | No | Too small |
| Dreamina (ByteDance) | 60–225 tokens/day, region-dependent | 720p, Seedance 2.0 engine | Yes | **No — non-commercial** | Volume tap only, not for shipping |
| Higgsfield | 24 h unlimited Seedance 2.0 + Kling 3.0, 1080p/8 s, no watermark | Top | No | — | **AVOID — card on file, auto-renews to $59/mo at hour 24** |
| CapCut desktop | Free editor, no watermark, up to 4K export | Editor, not a generator | No | Yes | Use for **assembly/editing**, not generation |

### Recommendation — use all three picks, in this order

1. **Google Flow (Veo 3.1 Lite) — the quality pick.** Highest free quality, native
   audio (crowd, promo voice, impacts), no on-frame watermark, 5 × 8 s clips a day.
   Use it for the hero shots: chapter intros, post-match cutscenes, backstage promos.
   Caveats: free users may be blocked at peak hours (~2–5 PM UTC); Veo 3.1 Fast and
   Quality retire from Flow on **2026-12-05** (after that, Lite + Omni Flash 1.2
   remain); Quality costs 100 credits, i.e. more than the whole free day — never use
   it on the free tier. Needs a Google account, 18+, supported country.
2. **Seedance — the volume pick, verify first.** ~100 credits/day at 1080p, no
   watermark, is the most generous free faucet found — but reports conflict:
   seedance.tv's own guide says daily credits + no watermark; SeedVideo AI (a
   reseller) says free = 5 credits once. **Before committing, verify on seedance.tv
   itself** that the daily 100-credit, no-watermark tier is real for this account.
   If it holds, it is the workhorse for the bulk of the chapters. If it doesn't,
   fall back to Flow + Wan.
3. **Wan 2.2 local — the unlimited pick.** Apache 2.0, no watermark, no credits, no
   queue, full commercial rights. Needs a GPU: ~24 GB VRAM at fp8 for the 14B model,
   or the 1.3B model on a consumer GPU. ~9 minutes per 5 s 720p clip on one consumer
   GPU (~6/hour). This is the only route that is truly "generate a whole bunch"
   with no daily cap — run it on the VM / a rented GPU if the local machine has none.
   Never download a "Wan 2.6 local" checkpoint — no official 2.6 weights exist.

## 3. How many videos are needed — the volume math

From `bannon-story-mode-showcase-base.md`: **≥34 book matches (floor), true total
unknown until the TXT grep** — Book 1 alone is 23 chapters with only 3 named matches,
so the real total will be much higher, very likely past WWE's 85 Showcase matches.

Per chapter, 3 generated MP4s:

| Slot | What | Length |
|---|---|---|
| Intro | Chapter intro movie — arena, city, backstage, promo | 8 s |
| In-between | Mid-chapter movie — backstage / promo / story beat | 8 s |
| Post-match | Post-match movie — winner's moment, fallout | 8 s |

- Floor: 34 chapters × 3 = **102 clips, 816 s ≈ 13.6 minutes** of video.
- With retakes (expect ~1 retake per 3 clips while prompts settle): ~135 clips.
- Flow only (5/day): **21 days for the floor, ~27 days with retakes** — too slow alone.
- Seedance if verified (~10–20 clips/day): **5–10 days** for the floor.
- Wan 2.2 local (~6/hour): **~17 hours of generation** for the floor, unattended.
- Realistic plan: **Flow for hero shots (34 intros) + Seedance/Wan for the other
  ~68–100 clips, running in parallel.** Re-count after the TXT grep; if the grep
  passes 88 chapters, the same per-chapter rate applies and the schedule scales.

File budget (720p H.264, ~8 Mbit/s): ~8 MB per 8 s clip → floor ≈ **800 MB**,
~1.1 GB with retakes. Keep masters in the repo under `assets/story/cutscenes/`
(or a release asset pack if the repo gets too big); ship 720p on phone, 1080p on
desktop where the generator produced it. Add the dir to BOTH deploy lists or it
404s on phone/APK — the standing rule.

## 4. Generation plan — what to generate, how

### What is generated (MP4) vs what is RTR (in-engine)

- **Generate as MP4:** establishing shots, arena exteriors, city/backstage,
  promos, narration over stills/footage, post-match celebrations, story beats
  between matches. Anything that is a *movie*, not gameplay.
- **Do NOT generate as MP4:** the wrestling itself. AI video mangles hands, faces,
  holds, and ring physics; a generated bodyslam looks wrong and breaks the
  "as good as 2K" bar. Match action, spots, finishes, and mid-match cutscenes are
  **RTR — in-engine, Bannon models, real clips** (see §5).
- **Character consistency:** use image-to-video, not text-only. Start every clip
  from a reference still: Bannon branding portraits, arena renders, the
  `bannon-branding/` images. Flow's "Ingredients to Video" / Veo reference images
  and Seedance image-to-video keep the same face/attire/arena across clips.
  Same prompt template, same seed where the tool allows it, same style block
  in every prompt (see below). One character sheet per wrestler before generating
  their chapters.

### Style block (paste into every prompt)

> Cinematic sports-documentary style, 35mm, shallow depth of field, arena
> tungsten + neon, film grain, no text on screen, no logos, no watermark,
> 16:9, 24 fps, photorealistic, consistent with the reference image.

Per-brand palette from the books (SHINOBI #39ff14 neon green on #0a0a0a, etc.) —
never WWE red/black, never a WWE logo, never a real wrestler's face or attire.

### Prompt templates

- **Intro:** `Wide establishing shot, [ARENA] at night, [BRAND] neon signage,
  crowd filing in, [WRESTLER] walking the ramp in [ATTIRE], camera pushes in
  slow, [MOOD from the book chapter].`
- **In-between / promo:** `Medium close-up, [WRESTLER] backstage, [SETTING from
  the book], speaking to camera, [ONE LINE from the cleaned dialogue], handheld
  camera, crowd noise in the distance.`
- **Post-match:** `[WINNER] standing in the ring, [ARENA], [RESULT from the book],
  confetti / lights, crowd reacting, slow push-in, [LOSER] [BOOK OUTCOME].`

Every prompt is written from the book chapter (file + line after the TXT grep),
in the cleaned writer's voice — never from a WWE Showcase chapter.

### Naming + registry

`assets/story/cutscenes/STY_B<book>_<nnn>_<slot>.mp4`
e.g. `STY_B1_001_intro.mp4`, `STY_B1_001_mid.mp4`, `STY_B1_001_post.mp4`.
Registry: `assets/story/cutscenes/CUTSCENES.json` — chapter, slot, prompt,
generator, model, seed, reference image, duration, resolution, status
(generated / approved / retake), and the book file+line it came from.
Player: HTML5 `<video>` in the Story Mode chapter flow (intro → match → RTR
mid-match cutscene → post-match MP4 → unlock splash), exactly like WWE's
chapter flow, with Bannon's menu images.

### Workflow (per chapter, one chapter / one proof / one PR)

1. TXT grep gives the chapter's matches + story beats (file + line).
2. Write the 3 prompts from the book, in the cleaned voice.
3. Generate: Flow for the intro (hero), Seedance/Wan for mid + post.
4. Review by eye: no watermark, no mangled hands/faces, right arena/attire,
   right brand palette, no WWE content. Retake once, then move on.
5. Edit/assemble in CapCut desktop (free, no watermark) — trim, audio, fade.
6. Land MP4 + registry entry, both deploy lists, branch → PR, CHECKPOINT first.
7. `phone_play` proof: chapter plays intro → match → post on the phone build.

## 5. The RTR side — figured from how the matches go in the books

Per the owner's direction, RTR is **not** generated video. It is figured out from
the books, chapter by chapter:

- For each book match, the RTR cutscene is the book's spots in book order
  (shine → heat → comeback → finish), played in-engine with Bannon models,
  the real arena, the real clips — the same slots, camera cuts, and timing as
  WWE's RTR cutscenes, with Bannon's people and the book's spot as the motion.
- Winner path ("Relive"): RTR plays the book finish, canon.
- Loser path ("Change History"): same match, different objectives, RTR plays the
  What-If finish, labelled WHAT-IF, then the story rejoins canon at the next
  chapter (see `bannon-story-mode-objectives-count.md`).
- Mid-match RTR triggers when a gated objective is done (the book spot plays out,
  then control returns) — exactly like WWE's Slingshot, except Bannon's second
  half is RTR + book narration/dialogue in the cleaned voice, not live-action
  footage (Bannon has no live-action footage of its own story).
- RTR needs, per chapter: the chapter's fighters (models + attires), the arena,
  and the clips for its spots. Those come from the animation/clip pipeline
  (932 verified moves, 4,779 clips still undecoded) — RTR is gated on clips,
  MP4s are not. Generate the MP4s now; build RTR as the clips land.

## 6. Risks / things to verify before committing

- Free tiers change monthly. Verify Flow (50/day, Lite 10 credits) and Seedance
  (100/day, no watermark) on the vendor pages on the day generation starts.
- Veo 3.1 Fast/Quality retire 2026-12-05 — do not build a workflow on them.
- AI video + wrestling: never generate match action; hands/faces drift across
  clips — mitigate with image-to-video + reference stills, and keep clips to 8 s.
- Commercial use: Flow/Veo and Wan 2.2 are fine; Dreamina is non-commercial;
  Kling/PixVerse/Hailuo free tiers are watermarked and not for shipping.
- No card on file for any trial (Higgsfield auto-renews $59/mo) — owner rule:
  do not pay, do not put a card down without a go-ahead.
- `.bk2` files in hand (219, 5.45 GB) are WWE's, for study only — never ship
  them, never present them as Bannon's.

## Sources

- Bink Video: Wikipedia / MultimediaWiki / PCGamingWiki (WWE 2K20, 2K22 —
  "Cutscenes: Bink Video"), MobyGames (2K24, 2K25 — Bink Video group).
- Free generators: techpilot.ai (2026-10-29 re-check), aivideobootcamp.com,
  parallax.kr, stacksheriff.com, professionalstoolkit.com, inferencehub.org,
  unicornapi.net (Wan 2.6 hosted-only warning).
- Story Mode counts/base: `bannon-story-mode-showcase-base.md`,
  `bannon-story-mode-objectives-count.md`, `bannon-hidden-assets-unhidden.md`.
