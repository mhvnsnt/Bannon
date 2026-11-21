# titan — retargeted 2K26-rig GLB (reassembly)

The retargeted GLB is split into 5 chunks of ≤2 MiB
(the Git Data API transport 413s above ~3.5 MB escaped, so the file
cannot land whole). Reassemble losslessly:

    cat titan_2k26rig.glb.part* > titan_2k26rig.glb
    sha256sum titan_2k26rig.glb

Expected SHA-256: `3220247bd998baaf64b714f00c0e9a4581de51f848f8afa335b47b3f9a82b959`
Expected size: 8737872 bytes (8.3 MiB)
Chunks: 5 (`titan_2k26rig.glb.part00` … `titan_2k26rig.glb.part04`)

The GLB is the Bannon model retargeted onto the 2K26 universal rig
(175 joints, verified — see `titan_report.json` in this directory and
`docs/rig-mechanics/PROOFSET.md`). Rest pose is the clean A-pose
bind; the game poses the fighter from it using the move clips.
