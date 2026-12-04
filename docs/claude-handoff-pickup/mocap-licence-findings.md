# Mocap-kit browser queue — licence resolutions (2026-11-22)

Follow-up to `docs/handoff/web-upgrade-mocapkit.md` (Bannon repo, main), which
left a 6-item browser queue open. Resolved 5 of 6 from primary sources and
third-party audits via search + direct LICENSE reads. KinemIQ still needs a
live browser (click-through export flow) — flagged for the parent.

**Standing context:** Mars's order is that licensing never blocks a pull
(2026-11-21). These verdicts are recorded as FACTS for the repo (which tools
are study-only vs commercial-safe), not as rules blocking use. The mocap kit
already treats the GPU capture tools as study-only motion (reference/dev
only) — these findings confirm that stance, they don't change it.

## 1. WHAM model weights — RESOLVED: non-commercial (research only)

- **Code:** MIT — verified directly from
  `https://raw.githubusercontent.com/yohanshin/WHAM/main/LICENSE`
  (Copyright (c) 2023 Soyong Shin). Commercial OK for the code alone.
- **Weights:** NOT covered by the repo LICENSE. The project page
  (wham.is.tue.mpg.de) and `/license.html` return JavaScript shells to
  headless fetchers; the page says "Code will be available for research
  purposes" verbatim. MPI's house style for every other TUE project (AMASS,
  SMPL, 3DPW, BEDLAM) is the same non-commercial research licence template.
- **Decisive:** WHAM checkpoints are trained on AMASS, which carries an MPI
  custom non-commercial licence with an explicit no-training-for-commercial
  clause (verified directly by the BioLiminal audit below). The weights are
  non-commercial regardless of the project-page wording.
- **Source:** BioLiminal ML license audit v2 (2026-04-18),
  `github.com/bioliminal/ml_randd_server/blob/HEAD/docs/research/license-audit-2026-04-11-v2.md`;
  plus direct LICENSE read 2026-11-22.
- **Caveat:** do not confuse with Microsoft's Muse/WHAM world model (a
  different WHAM, also research-only under the Microsoft Research License).
  The mocap WHAM is yohanshin/WHAM (CVPR 2024).
- **Verdict for the kit:** study-only, as already documented. No change.

## 2. OpenCap Monocular licence conflict — RESOLVED: PolyForm NC 1.0.0

- The "Apache-2.0 vs PolyForm NC conflict" is two different repos, not a
  contradiction:
  - **OpenCap Core** (`opencap-org/opencap-core`): Apache 2.0 — commercial OK.
  - **OpenCap Monocular** (`utahmobl/opencap-monocular`): **PolyForm
    Noncommercial 1.0.0** — verified directly from
    `https://raw.githubusercontent.com/utahmobl/opencap-monocular/main/LICENSE`
    (Required Notice: Copyright 2025 — OpenCap Monocular team, Selim Gilon &
    Scott Uhlrich). "Any noncommercial purpose is a permitted purpose."
    Commercial use requires a separate agreement.
- **Verdict for the kit:** the monocular pipeline is non-commercial only.
  Study-only use (reference/dev motion) is permitted; it cannot ship in a
  commercial product without a separate agreement. No change to the kit's
  study-only stance.

## 3. Truebones CC0 packs — CORRECTED: NOT confirmed CC0

- The mocapkit doc's "CC0 packs" claim is **unverified**. No CC0 statement
  appears on the Truebones Gumroad pages.
- Third-party survey (life-framework.org ecosystem map, surveyed 2026-11-08)
  records Truebones free mocap as **"Royalty free, any purpose"** with the
  note "Save the license text with the download" and redistribution "Probably".
- **Availability (confirmed live 2026-11-22):** the Gumroad store
  (truebones.gumroad.com) has many FREE packs, each a separate checkout with
  code `truebonesfree`: 500 TRUEBONES Pak, Unreal Engine Complete Mocap
  Library (FBX/BVH), MonsterBones 2,500 Pak (BVH/FBX), CMU Mocap Database
  fixed + converted to FBX/BVH, 500 Mocap Pak for i-Clone, and more. The
  store is phasing out .com in favour of Gumroad; prices on bundled paks are
  rising but free products remain free with the code.
- **Bulk download:** none — per-pack Gumroad checkout (free with code).
  No single bulk zip.
- **Verdict for the kit:** treat as royalty-free/any-purpose pending the
  licence text in an actual download; do NOT record as CC0. Any pull must
  save the licence text with the download.

## 4. KinemIQ bulk pull (285 clips) — STILL OPEN, needs a live browser

- Bulk pull needs clicking through the export flow. Cannot be done from
  search/fetch. Flagged for the parent to arrange a browser task.

## 5. ACCAD bulk download — RESOLVED: no whole-collection zip; per-set zips, CC BY 3.0

- The ACCAD page (accad.ohio-state.edu/research/motion-lab/mocap-system-and-data)
  lists ~25 per-subject/per-set downloads, each a zip: Female 1 (81 files),
  Male 1 (69 files), Male 2 (149 files), plus martial-arts sets — Male 2
  Martial Arts Kicks (21 files), Punches (15), Stances (15), Walks/Turns
  (22), Extended. Formats: bvh, c3d, amc, tvd, txt; "All files are stored
  zipped."
- **Licence (confirmed on the page):** "Open Motion Project by ACCAD/The
  Ohio State University is licensed under a Creative Commons Attribution 3.0
  Unported License." CC BY 3.0 — commercial OK with attribution.
- **Verdict for the kit:** no single bulk download exists; a pull scripts
  the ~25 per-set zips. The martial-arts sets are the most relevant for
  wrestling motion. Licence is commercial-safe with attribution.

## 6. Plask commercial terms — RESOLVED: free tier non-commercial only

- **Free tier (Freemium):** 15 seconds of capture/day, 1 GB storage,
  FBX/GLB/BVH export. Terms of Service: "You may only utilize the Service
  for personal non-commercial use" outside the paid Commercial plan.
- **Commercial use:** the ToS grants a commercial licence only to paid users
  on the "Commercial subscription plan" — but the pricing page lists
  Freemium / Standard ($18/mo) / Pro ($50/mo) and does NOT say which (if
  any) is the Commercial plan. Ask Plask before shipping anything.
- **Also in the ToS:** Plask gets a licence to process uploads through
  machine learning; user content is not confidential.
- **Sources (all checked Oct–Nov 2026 against Plask's own pages):**
  respawnstack.com/tools/plask, plainly.guide/tools/plask, mimem.ai
  (Plask alternative comparison, observed 2026-07-31), 10xaiexpo.com,
  toollist.ai (checked 2026-11-02).
- **Verdict for the kit:** free tier is fine for study-only capture;
  commercial use needs the paid Commercial plan (identity unclear — ask
  Plask). No change to the kit's study-only stance.

## Summary table

| Item | Verdict | Commercial-safe? | Change to kit stance |
|---|---|---|---|
| WHAM weights | Non-commercial (AMASS-trained) | No | None (already study-only) |
| OpenCap Monocular | PolyForm NC 1.0.0 | No | None (already study-only) |
| Truebones packs | "Royalty free, any purpose" (survey); CC0 NOT confirmed | Probably — save licence text | Downgrade CC0 claim |
| KinemIQ (285 clips) | Still open — needs live browser | Unknown | — |
| ACCAD | CC BY 3.0; per-set zips, no bulk zip | Yes (with attribution) | None |
| Plask free tier | Personal non-commercial only | No (free tier) | None (already study-only) |
