# STEER — Claude handoff pickup: phone speed + engine items (2026-11-22 ~15:35)

The Claude handoff pickup lane (arcade side, ~/workspace/claude-handoff-pickup/)
read all 54 handoff docs. Claude is ACTIVE today (7 PRs merged on main).
These items are yours (full detail in web-upgrade-summary.md +
bannon-root-summary.md):

1. PHONE SPEED IS THE NEW TOP PRIORITY (Claude #357): the game runs
   617k tris vs a ~150k budget — a 4x overrun. Crowd still too close.
   Mars's phone is the truth; this is now the top gate before the v3 link
   goes out. Own the tri budget: find where the 617k sits (note: the 2K26
   ring kit alone costs 323k tris, and #177 merged a 2K crowd at 679,662
   tris despite a "must not merge as-is" note) and bring it down the 2K26
   way (LODs, instancing, culling — not by deleting content).
2. UNIVERSAL RIG CONFIRMED from Claude's docs: every model on the 2K26
   skeleton — same as Mars's ~11:31 order. Your program already owns this.
3. 16-INFLUENCE RE-CONVERSION WAVE: only Cody/Punk/AJ/Flair done;
   cactus_jack_default + torrie_wilson_default need re-converting (BIN
   overrun). Own or delegate to the toolchain owner.
4. EUPHORIA-STYLE ACTIVE RAGDOLL on top of the 2K26 base layer; paired
   moves aligned by J_Opponent; engine attack timing from the clip.
5. REMOVABLE ATTIRE MID-MATCH (Toxin's jacket); spring-bone
   tassels/fringe/hair + twist-helper driver for H_*_tw* joints.
6. REAL 2K26 CROWD DEFAULT + procedural as editable legacy preset
   (crowd/arena coordinator also steered — ringside crowd figures are
   oversized; coordinate, don't duplicate).
7. DEPLOY RULE from Claude #355: any runtime-built asset path → add its
   folder to BOTH tools/hosting/build_deploy_tree.py WHOLE_DIRS and
   scripts/bundle_apk_assets.cjs. Apply whenever new runtime-built paths
   land.

NOT YOURS TO DECIDE (flagged, Mars's call only): Exertion Lane D Phases
5+6 (entirely unimplemented, blocked on Mars's go-ahead); the UE5-vs-web
strategic tension (HANDOFF_OWNER_CURRENT says target engine is UE5 +
Lyra with web build legacy; every other doc works on the web engine — no
doc reconciles); PR #78 STICK-UP HQ model stays-or-reverted; canon name
candidates (18, proposals only) + 53 move renames pending.
