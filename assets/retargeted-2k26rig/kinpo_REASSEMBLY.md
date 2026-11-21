# kinpo — retargeted 2K26-rig GLB (reassembly)

The retargeted GLB is split into 41 chunks of ≤2 MiB
(the Git Data API transport 413s above ~3.5 MB escaped, so the file
cannot land whole). Reassemble losslessly:

    cat kinpo_2k26rig.glb.part* > kinpo_2k26rig.glb
    sha256sum kinpo_2k26rig.glb

Expected SHA-256: `df711ea5bb01078d555f6f03c87fe6e23a6445e47e3cda73db0f83acf403870e`
Expected size: 85261812 bytes (81.3 MiB)
Chunks: 41 (`kinpo_2k26rig.glb.part00` … `kinpo_2k26rig.glb.part40`)

The GLB is the Bannon model retargeted onto the 2K26 universal rig
(175 joints, verified — see `kinpo_report.json` in this directory and
`docs/rig-mechanics/PROOFSET.md`). Rest pose is the clean A-pose
bind; the game poses the fighter from it using the move clips.
