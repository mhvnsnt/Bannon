# 2K26 bf03 remainder .jsfb files

The 2,796 `.jsfb` files pulled from `bakedfile03.cak` in the bf03 remainder pull (FitGirl v1.06 re-extract, lane (k5), 2026-11-22). Together with the 2,670 already staged, bf03 now holds 5,466 .jsfb on the VM (2 catalog entries are external refs, unpullable).

- `raw/` — the 2,796 original .jsfb files (0.84 GB).
- `decoded/` — FlatBuffers dumps via `tools/jsfb_dump.py` (lane (f)'s decoder, PR #325): 1659 files (2.25 GB).

file_id breakdown (decoded set): Scre 1327, Pede 77, Pres 50, UIAn 38, Chun 35, Effe 29, Part 17, Text 15, Paus 11, Devi 10, _Tex 9, Sequ 8.

**Over-cap decoded files (131):** their full dumps exceed the 25 MB blob cap (the largest project to ~1.7 GB decoded) — no dump file is kept on the VM; a structural survey for each is in the full decode manifest (`manifest.json` in `bakedfile03-jsfb-decoded/` on the VM; the landed `decode-manifest.json` flags `has_survey` per file). Raw files land in `raw/` as usual:

- `Audio/AudioMoveData.jsfb`
- `CAA/CAAParameters.jsfb`
- `Cutscene/CsaDatabase.jsfb`
- `UI/Projects/2K20_UNIVERSE/universe_calendar_update.jsfb`
- `UI/Projects/2K20_UNIVERSE/universe_draft_edit.jsfb`
- `UI/Projects/2K20_UNIVERSE/universe_edit_match_table.jsfb`
- `UI/Projects/2K20_UNIVERSE/universe_news_main.jsfb`
- `UI/Projects/2K20_UNIVERSE/universe_options.jsfb`
- `UI/Projects/2K20_UNIVERSE/universe_past_rivalries.jsfb`
- `UI/Projects/2K20_UNIVERSE/universe_rivalries_main.jsfb`
- `UI/Projects/2K20_UNIVERSE/universe_show_edit.jsfb`
- `UI/Projects/2K20_UNIVERSE/universe_show_edit_ppv.jsfb`
- `UI/Projects/2K20_UNIVERSE/universe_superstars_main.jsfb`
- `UI/Projects/2K20_UNIVERSE/universe_weekly_matches.jsfb`
- `UI/Projects/2K21_CHARACTER_SELECT/Participants20Man.jsfb`
- `UI/Projects/2K21_CREATE/create_moveset/moveset_swap_moves_replace.jsfb`
- `UI/Projects/2K21_CREATE/create_superstar/create_superstar_side_plates.jsfb`
- `UI/Projects/2K21_common/common_Scrolling_list.jsfb`
- `UI/Projects/2K21_common/common_icon_grid_layout.jsfb`
- `UI/Projects/2K21_community_creations/community_creations_uploads_landing.jsfb`
- `UI/Projects/2K21_myRoster/myRoster_edit_superstar.jsfb`
- `UI/Projects/2K21_myRoster/myRoster_edit_superstar_attributes.jsfb`
- `UI/Projects/2K21_myRoster/myRoster_edit_teams.jsfb`
- `UI/Projects/2K21_myRoster/myRoster_edit_teams_on_entering.jsfb`
- `UI/Projects/2K21_options/2k21_music_jukebox.jsfb`
- `UI/Projects/2K22_Deletion_Utility/Delete_Utility.jsfb`
- `UI/Projects/2K22_MyFaction/myfaction_lineup_layout.jsfb`
- `UI/Projects/2K22_MyFaction/myfaction_matchup_screen.jsfb`
- `UI/Projects/2K22_MyFaction/myfaction_my_collection_layout.jsfb`
- `UI/Projects/2K22_MyFaction/myfaction_store_get_vc_layout.jsfb`
- `UI/Projects/2K22_UNIVERSE/universe_edit_superstar_select_attribute.jsfb`
- `UI/Projects/2K22_loading_screen/2K22_royalrumble_10.jsfb`
- `UI/Projects/2K22_loading_screen/2K22_royalrumble_20.jsfb`
- `UI/Projects/2K22_loading_screen/2K22_royalrumble_30.jsfb`
- `UI/Projects/2K22_myCareer/social_media/direct_message_feed.jsfb`
- `UI/Projects/2K22_online/2K22_community_creations_downloads.jsfb`
- `UI/Projects/2K23_CharacterSelect/CharacterSelectLargeCards.jsfb`
- `UI/Projects/2K23_CharacterSelect/MatchSelectBelt.jsfb`
- `UI/Projects/2K23_MainMenu/2K23_MainMenu_Tutorial.jsfb`
- `UI/Projects/2K23_MyFaction/2K23_MyF_PostMatchWinner.jsfb`
- `UI/Projects/2K23_MyFaction/2K23_MyFaction_LiveEvents_LineUp_Confirmation.jsfb`
- `UI/Projects/2K23_MyFaction/MyF_FW_ArmorApply.jsfb`
- `UI/Projects/2K23_MyFaction/MyF_FW_Reward_OL.jsfb`
- `UI/Projects/2K23_MyFaction/MyF_FW_RunSummary.jsfb`
- `UI/Projects/2K23_MyFaction/MyF_FW_Stage.jsfb`
- `UI/Projects/2K23_MyFaction/MyF_GenPop.jsfb`
- `UI/Projects/2K23_MyFaction/MyF_MP.jsfb`
- `UI/Projects/2K23_MyFaction/MyF_WorldTour_Map.jsfb`
- `UI/Projects/2K23_Universe/Universe_RivalryStory_Overlay.jsfb`
- `UI/Projects/2K23_Universe/Universe_RivalryStory_PostMatch.jsfb`

**Decode errors (1006):** raw files land; their dumps failed in `jsfb_dump.py` (schema-less FlatBuffers walk — these files don't conform to its assumptions: behavior-tree binaries, CaeAdvanced cutscenes, and some UI screen files whose root vector overruns the buffer). No data is lost — the raw files are all in `raw/` for a future decoder pass. Per-file errors are in `decode-manifest.json` (this dir); full structural surveys are in `manifest.json` on the VM. Breakdown by top folder: Cutscene 808, Orion 131, StateMachine 20, UI 14, AI 5, Camera 5, Curves 5, Subtitles 5, CAS 3, GMMode 3, CommonUI 1, CreateShow 1.

- `AI/AIGOSGameObject.jsfb`
- `AI/BehaviorTree/CharAI/CharAI_TopNode.jsfb`
- `AI/BehaviorTree/CrowdAI/CrowdAI.jsfb`
- `AI/BehaviorTree/PedestrianAI/PedestrianAI.jsfb`
- `AI/BehaviorTree/RingsideSpectatorAI/RingsideSpectatorAI.jsfb`
- `CAS/NGSS_Setting_FTC.jsfb`
- `CAS/jtables/BODY_TYPE.jsfb`
- `CAS/jtables/HEAD_TYPE.jsfb`
- `Camera/BrawlArchiveCameraData.jsfb`
- `Camera/BrawlScrapyardCameraData.jsfb`
- `Camera/CameraAssets.jsfb`
- `Camera/SpectatorActionCameraAssets.jsfb`
- `Camera/ThirdPersonCameraData.jsfb`
- `CommonUI/FancySpriteLibrary/FancySpriteModelData.jsfb`
- `CreateShow/MatchUpScreenAsset.jsfb`
- `Curves/Bell.jsfb`
- `Curves/CastleGateClose.jsfb`
- `Curves/Creepy_DollX.jsfb`
- `Curves/Creepy_DollY.jsfb`
- `Curves/Linear_360.jsfb`

