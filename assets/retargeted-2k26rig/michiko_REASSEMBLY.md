# michiko — retargeted 2K26-rig GLB (reassembly)

The retargeted GLB is split into 51 chunks of ≤2 MiB
(the Git Data API transport 413s above ~3.5 MB escaped, so the file
cannot land whole). Reassemble losslessly:

    cat michiko_2k26rig.glb.part* > michiko_2k26rig.glb
    sha256sum michiko_2k26rig.glb

Expected SHA-256: `4ccd61515147af608aba154191d6967dbab621022f2dc1cf436e3befffd4bccf`
Expected size: 106005444 bytes (101.1 MiB)
Chunks: 51 (`michiko_2k26rig.glb.part00` … `michiko_2k26rig.glb.part50`)

The GLB is the Bannon model retargeted onto the 2K26 universal rig
(175 joints, verified — see `michiko_report.json` in this directory and
`docs/rig-mechanics/PROOFSET.md`). Rest pose is the clean A-pose
bind; the game poses the fighter from it using the move clips.
