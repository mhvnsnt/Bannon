# VM sweep round 2 — arcade verify-harness evidence (Lane C)

Landed 2026-11-22 from the Oracle VM (`bannon-oracle-vm`) by Disk Cleanup
Lane C (re-run). Verification harnesses for the arcade-side creator work.
The VM copies were deleted only after this PR's blobs were verified on
origin (clear-after-verified).

## What's here

- `preview-clips-harness/` — the harness that verified the 4,831-clip
  preview bank deploy on the VM (`check-clips-vm.js`, `harness-vm.log`,
  `chrome.log`, `shots/`). The `.chrome-profile/` browser cache (~110 MB)
  was deleted, not landed.
- `v91-verify/` — the harness that verified creator v9.1 live
  (`verify91-vm.js`, `verify91-vm.log`, `chrome.log`, `shots/`). The
  `chrome-profile/` browser cache (~48 MB) was deleted, not landed.
