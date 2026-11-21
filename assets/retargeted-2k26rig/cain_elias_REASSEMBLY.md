# cain_elias — retargeted 2K26-rig GLB (reassembly)

The retargeted GLB is split into 45 chunks of ≤2 MiB
(the Git Data API transport 413s above ~3.5 MB escaped, so the file
cannot land whole). Reassemble losslessly:

    cat cain_elias_2k26rig.glb.part* > cain_elias_2k26rig.glb
    sha256sum cain_elias_2k26rig.glb

Expected SHA-256: `d6b434b0295b73a84371e3644e6fe2aa4452080713947e0d5e2a9ac83e9d8618`
Expected size: 92437688 bytes (88.2 MiB)
Chunks: 45 (`cain_elias_2k26rig.glb.part00` … `cain_elias_2k26rig.glb.part44`)

The GLB is the Bannon model retargeted onto the 2K26 universal rig
(175 joints, verified — see `cain_elias_report.json` in this directory and
`docs/rig-mechanics/PROOFSET.md`). Rest pose is the clean A-pose
bind; the game poses the fighter from it using the move clips.
