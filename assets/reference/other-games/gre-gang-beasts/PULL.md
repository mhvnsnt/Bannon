# Gang Beasts teardown, pass 1 (offline file extraction only)
Source: Steam app 285900, depot 285901 (Windows, owner license). Game is IL2CPP, so there is no managed Assembly-CSharp with bodies.
- Il2CppDumper v6.7.46 on GameAssembly.dll + global-metadata.dat -> dump.cs (every class/field/method with RVA offsets), il2cpp.h, script.json (Ghidra/IDA symbol script: load GameAssembly.dll in Ghidra, run Il2CppDumper's ghidra.py with script.json to name all functions), stringliteral.json.
- ilspycmd on the dummy Assembly-CSharp.dll -> decompiled-signatures/ (1429 files; signatures and offsets, no method bodies). Key systems: GB.Game.AI (CPU brawlers), Actor*/Grab* (ragdoll grab/punch physics), Costume* (create-a-character).
- DEPOT-FILES.tsv: full depot file list with sizes (Addressables bundles under StreamingAssets/aa).
Not done this pass: asset bundle export (models/animations) with AssetRipper/UnityPy, because box disk is at the 8 GB floor; and Ghidra decompile of AI/physics method bodies.
Verification: FILES-SHA256.txt, SOURCE-SHA256.txt.
