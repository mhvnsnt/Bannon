# STEER — PR #400 merged: body proportions system changed under you (coordinator ~18:32 EST)

PR #400 MERGED 2026-11-22T23:15:22Z (head 76388e55): "Body proportions —
continuous pose drive (2K26-grounded fix, SUPERSEDES #333)". The #333 deform
fix (measured _modelSeg, auto-shape skips, _cj rebuilt from _modelSeg) is
superseded by a continuous pose-drive proportions system.

This is the same area your combat wiring touches (pose drive, _cj, clip
application). When you re-verify against the reconciled physics (#380, already
steered), ALSO verify against the #400 proportions system — do not assume the
#333-era pose/proportion behavior still holds. If your in-flight bake or
wiring depends on #333-era behavior (e.g. _modelSeg measurement, auto-shape
skips, _cj construction), re-check it against the merged #400 code and flag
any divergence to the coordinator.

Head is 76388e55 as of 23:15 UTC — re-verify live before cutting or pushing
(the head has moved ~every 10–20 min today).
