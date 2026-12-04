# Fire Pro Wrestling World teardown (app 564230, depot 564231, manifest 815089626251854840)
Pulled 2026-10-23 with DepotDownloader from the owner's Steam login. Decompiled with ilspycmd 8.2.
- decompiled/Assembly-CSharp: 1792 C# files.
  - CPU AI: PlayerController_AI.cs, AIParam.cs, AIPriorityAct*.cs, AIOpt_*.cs (situation tables), Cpu_Fight.cs.
  - Match logic: MatchMain.cs, Referee.cs, Ring.cs.
  - Edit mode: PartsList.cs, StatusList.cs, Cos_* (costume edit), SkillIdxTbl.cs, ReversalSkillData.cs, WazaCraft_* (move craft).
- The canon-name rule applies before anything reaches western-heart.
