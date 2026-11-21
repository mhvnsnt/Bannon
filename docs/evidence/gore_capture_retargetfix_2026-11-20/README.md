# Gore capture + mocap retarget fix — evidence (2026-11-20)

Frames, gate reports, harness scripts and logs from the VM capture runs behind
PR #236 (branch muse/capture-mocap-gore-retargetfix): AKI clip JSON updates +
mocap clip-authority retarget fix in BANNON_v150.html.

- frames/ — per-run PNG frames + playtest_report.json (gore, gore2, gore-gate,
  gore-retargetfix, gore-retargetfix2, probe-gore, before/after fight + select)
- harness/ — capture_gore.cjs, capture_gore_retargetfix.cjs, probe_gore.cjs,
  capture_before_after.cjs, run_captures.sh, package.json
- logs/ — capture.log, gore*.log, probe-gore.log

Source: /home/ubuntu/bannon-capture (VM sweep lane C1, 2026-11-21). The VM copy
was deleted after this commit was verified on origin.
