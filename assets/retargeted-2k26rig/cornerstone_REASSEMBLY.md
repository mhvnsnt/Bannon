# cornerstone — retargeted 2K26-rig GLB (reassembly)

The retargeted GLB is split into 52 chunks of ≤2 MiB
(the Git Data API transport 413s above ~3.5 MB escaped, so the file
cannot land whole). Reassemble losslessly:

    cat cornerstone_2k26rig.glb.part* > cornerstone_2k26rig.glb
    sha256sum cornerstone_2k26rig.glb

Expected SHA-256: `f5f2eba0c414ddee7acbfec8f4214ba6a163847063ac4703eb0efca70c235f83`
Expected size: 108638156 bytes (103.6 MiB)
Chunks: 52 (`cornerstone_2k26rig.glb.part00` … `cornerstone_2k26rig.glb.part51`)

The GLB is the Bannon model retargeted onto the 2K26 universal rig
(175 joints, verified — see `cornerstone_report.json` in this directory and
`docs/rig-mechanics/PROOFSET.md`). Rest pose is the clean A-pose
bind; the game poses the fighter from it using the move clips.
