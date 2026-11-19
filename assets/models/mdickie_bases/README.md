# MDickie base bodies

The 10 MDickie base-body meshes (MONSTER, POWERHOUSE, TECHNICIAN, BRAWLER,
CRUISER, LUCHADOR, SUIT, FEMALE, FEMALE_ATHLETIC, REFEREE) live here as GLBs
when the Wrestling Empire Steam files land. **They are not here yet** — the
meshes are Steam-gated (app 1620340, Oracle VM + Mars's Steam login; see
`docs/MDICKIE_STEAM_EXTRACTION.md`).

What is here now:

- `MDICKIE_BASES.json` — the catalog: key, display name, archetype, expected
  GLB, expected UE path (`/Game/MDICKIE/Bases/SKM_<Base>`), fallback GLB,
  canon character, mesh status (`gated` until the Steam meshes land).
- This README.

What lands here later (per base, from the Steam extraction):

- `<BASE>.glb` — the skinned base-body mesh, exported from the Wrestling
  Empire install via AssetRipper.
- The costume texture atlas (alongside the GLBs).

Until the meshes land, the UE attire-base layer
(`UBannonMDickieBaseLibrary`) resolves each base to its fallback GLB or the
procedural body — MONSTER has no fallback file and is procedural-only until
its Steam mesh arrives. Update `MDICKIE_BASES.json` (`meshStatus`) as each
mesh lands, and run the verification gates in
`docs/MDICKIE_STEAM_EXTRACTION.md` §5 before calling a base "in".

**Binary rule:** GLBs do not go through the text-only `push-files` flow —
flag them to the coordinator instead of pushing them yourself.
