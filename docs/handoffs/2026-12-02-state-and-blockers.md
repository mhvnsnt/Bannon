# State and blockers — 2026-12-02 (Worker D)

## The rules, in one paragraph

Everything merges cleanly into main, always — main is the real game and a side branch is only a workbench, so merge little and often and never ask the owner whether something should go to main; the owner never clicks merge, merges happen through the agent; get the real 2K26 stuff working first the way 2K26 does it and only then layer the owner's own mechanics on top, never replace the base animation with a stand-in and never show a placeholder as finished; fix what is actually broken and keep what is already right, prove small first, never send a broken cut; verify a thing on the disk before claiming it is missing, because a lane report saying "not in hand" is a lead, not proof; and done means the owner can open the live game link and SEE it and play it — show the work with the playable link, a render, or a video, never describe files he cannot see.

## LIVE — what the owner can open right now

Verified 2026-12-02 12:34 GMT by `curl -I` plus a full download and hash
(`browser.open` is blocked by policy for this raw-IP host, so the curl check is
the verification — headers and bytes, not a guess):

- URL: http://132.145.194.139/bannon/BANNON_v150.html
- HTTP 200, `Content-Length: 5614597`, `Last-Modified: Sun, 22 Nov 2026 16:49:46 GMT`
- sha256: `cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c`
- **UNCHANGED since 2026-11-22.** Same size, same Last-Modified, same sha256
  as the last known state. Nothing new has reached the live build in 10 days.

In-match playable footholds in the live build: exactly **2**.

1. Ring kit — PR #351.
2. Chop clip 4662 — PR #353.

That is the whole playable list. Everything else below is staged, not live.

## STAGED-ONLY — built somewhere, not in the game the owner can open

None of these are live. Do not describe any of them to the owner as if they are
in the game.

- Universe v3 screen — staged.
- Level 99 variants — staged.
- Backstage brawl v1 — staged.
- Arena upgrade pass — staged.
- Games survey + CAW plan — staged.
- Skin-weight V4 surgery — staged.

## Blockers — each with its exact next step

### 1. PR #424 merge — blocked on TWO things, in this order

- **VM disk guard.** The merge job cannot run until the VM disk is grown.
  No disk deletes to make room — the owner has ruled that out; the disk gets
  grown, not cleared.
- **Oracle sign-in.** The Oracle sign-in waits on the owner submitting the
  fresh Secure Vault card: full email as username + new password. That step
  is his, not any agent's — do not attempt it, do not ask for the password
  in chat. Once the card is submitted and the disk is grown, the merge can
  run immediately; everything else is prepared for that moment.
- Do NOT claim #424 is merged. It is not.

### 2. Seven GLBs still missing — blocked on a signed-in browser download

Worker A hunted these on 2026-11-29 and confirmed all 7 exist in the repo at
commit `435ef503…`, but no bytes could be pulled: the 5 large files return
only a download URL whose token is redacted, and the 2 small files are
inlined as base64 but truncated by the tool output limit. No local copy
exists anywhere on disk (full sweep done). The fix is a signed-in browser
download of each file. Blob SHAs (from
`~/workspace/bannon-universe-poses/renders/WORKER-A-GLB-HUNT.md`):

| Person | Repo path | Size (B) | Blob SHA |
|---|---|---|---|
| Bannon (skinned) | `assets/models/BANNON_muscular_skinned.glb` | ~570,000 | not returned (inlined) |
| Hall Nighter | `assets/models/HALL_NIGHTER.glb` | ~645,000 | not returned (inlined) |
| Pablo | `assets/characters/pablo/pablo_attire01.glb` | 14,455,264 | `b04bbcb1a4f6b7290edbb96f18694064f959bf95` |
| Kiko | `assets/characters/kiko_tanaka/kiko_tanaka_attire01.glb` | 23,670,744 | `ece763a5e19f46d23a931bbf72d6a1b78277e9a8` |
| Jager | `assets/characters/jager/jager_attire01.glb` | 8,443,852 | `4263e843c1c0fce85e15745ed00f14cec225d49d` |
| Kennedy | `assets/characters/edwin_kennedy/edwin_kennedy_attire01.glb` | 14,011,900 | `689443dbe920cdf55cc7ff9b4e3d9908f886c0ce` |
| Vain Abel | `assets/characters/vain_abel/vain_abel_attire01.glb` | 30,311,780 | `818da35790b9ec43f297669dbf9781ad3df70410` |

### 3. Maime GLB corrupt — re-export owed

The local `MAIME_tattered.glb` (479,524 B) is corrupt. A re-export is owed
before the Maime render can be made. Do not substitute the `MAIME.glb`
statue (0 joints) — that is a different thing.

### 4. Extraction run — blocked on the owner uploading two files

The owner uploads `bf01` + `oo2core_9_win64.dll` to TerraBox, or the Steam
fallback is used instead. Until one of those happens, the extraction run
cannot start.

### 5. Slaughterhouse + Iron Dojo venue renders — owed

No renders exist yet. They are owed as renders, not as descriptions.

### 6. Championships reskin / belt art — extraction-gated

The belt art cannot be reskinned until the extraction run (blocker 4)
produces the source art. It waits on extraction, not on a design decision.

## Corrections from this check (2026-12-02)

- **Table count corrected.** The handoff brief said "real 0005_table.mcd x29
  copies". Checked on disk: **7** `0005_table*.mcd` files in
  `~/workspace/bannon-list3-work/mcd-stage` (8 across the whole workspace,
  36 `.mcd` files total in mcd-stage). The x29 number is wrong — do not
  repeat it.
- **Ceiling-light viewer path NOT confirmed.** The brief placed the real
  2K26 ceiling light in `bannon/brands/ring-kit/gap5/faction-environments`
  viewers. That path does not exist on this machine, and the GitHub tree
  lookup for it returned a 500, so it is unverified, not confirmed. The
  light itself is real and verified — see
  `where-the-real-assets-live.md` for the paths that were actually checked.
- **`.cak` packs NOT confirmed from here.** `/data/2k/downloads/2k26/` and
  `/data/2k/extracted/2k26/` do not exist on this workspace VM (`/data`
  does not exist at all). Those paths live on the game VM — verify them
  there before citing them as in-hand.

## What "ready" looks like

The merge runs the moment the disk is grown and the Oracle sign-in is done.
When it lands, re-check the live build the same way (headers + full download
+ sha256) and update this file: a new Last-Modified and a new sha256 are the
proof, not a merge confirmation message.
