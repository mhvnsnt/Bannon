#!/bin/bash
# Download all Claude handoff docs from Bannon + western-heart main to disk.
cd ~/workspace/claude-handoff-pickup || exit 1
mkdir -p docs-handoff docs-root docs-western-heart
G="python3 ghread.py file"

# --- Bannon docs/handoff/ ---
for f in HANDOFF_OWNER_CURRENT.md web-upgrade-2k26-ui.md web-upgrade-converterv3.md web-upgrade-coverage-locate.json web-upgrade-coverage.md web-upgrade-easymoves.md web-upgrade-exertion-a.md web-upgrade-exertion-b.md web-upgrade-exertion-c.md web-upgrade-exertion-d-BRIEF.md web-upgrade-exertion-e.md web-upgrade-feelvideo.md web-upgrade-frontend.md web-upgrade-hosting.md web-upgrade-loadorder.md web-upgrade-mocapkit.md web-upgrade-models.md web-upgrade-physics-study.md web-upgrade-physics.md web-upgrade-physicspull.md web-upgrade-redeploy.md web-upgrade-regression.md web-upgrade-retargetfix.md web-upgrade-ropefix.md web-upgrade-ropes-fix.md web-upgrade-ropes.md web-upgrade-theory-model.md web-upgrade-variants.md; do
  [ -s "docs-handoff/$f" ] || $G mhvnsnt Bannon "docs/handoff/$f" main "docs-handoff/$f" || echo "FAIL docs/handoff/$f"
done

# --- Bannon root + docs/ handoffs ---
for f in HANDOFF.md HANDOFF_MUSE_ARCADE_PROGRESS.md HANDOFF_MUSE_OWNER_SOURCE_INTEGRATION_PROGRESS.md HANDOFF_OWNER_REQUESTED_SOURCE_INTEGRATION.md HEY_CLAUDE_READ_ME_FIRST.md MUSE_AGENT_HANDOFF.md MUSE_MISSION_BRIEF.md MUSE_WORK_LOG.md CLAUDE.md; do
  [ -s "docs-root/$f" ] || $G mhvnsnt Bannon "$f" main "docs-root/$f" || echo "FAIL $f"
done
for f in HANDOFF_CURRENT_WORK.md HANDOFF_TO_CLAUDE_MERGE.md MUSE_HANDOFF_COMMERCIAL_GRADE.md; do
  [ -s "docs-root/$f" ] || $G mhvnsnt Bannon "docs/$f" main "docs-root/$f" || echo "FAIL docs/$f"
done
for f in STICKUP_V2_DECISIONS.md STICKUP_V2_STATUS.md; do
  [ -s "docs-root/$f" ] || $G mhvnsnt Bannon "docs/handoffs/$f" main "docs-root/$f" || echo "FAIL docs/handoffs/$f"
done
[ -s "docs-root/PRODUCERBOT_WORKFLOW.md" ] || $G mhvnsnt Bannon "docs/agent-handoff/PRODUCERBOT_WORKFLOW.md" main "docs-root/PRODUCERBOT_WORKFLOW.md" || echo "FAIL PRODUCERBOT"
[ -s "docs-root/bannon_dev_agent.md" ] || $G mhvnsnt Bannon ".claude/agents/bannon_dev_agent.md" main "docs-root/bannon_dev_agent.md" || echo "FAIL bannon_dev_agent"

# --- western-heart ---
for f in HANDOFF.md CLAUDE.md; do
  [ -s "docs-western-heart/$f" ] || $G mhvnsnt western-heart "$f" main "docs-western-heart/$f" || echo "FAIL wh/$f"
done
for f in HANDOFF-CAPE-JONES-X-WESTERN-HEART.md HOW-TO-CONTINUE.md PR-STATUS.md CRITICAL-PATH-STATUS.md WH-100-GAP-INVENTORY-2026-10-30.md WORKLOG.md BUILD-LOG.md; do
  [ -s "docs-western-heart/$f" ] || $G mhvnsnt western-heart "docs/$f" main "docs-western-heart/$f" || echo "FAIL wh/docs/$f"
done
echo DOWNLOAD-DONE
ls -la docs-handoff docs-root docs-western-heart | head -60
du -sh docs-handoff docs-root docs-western-heart
