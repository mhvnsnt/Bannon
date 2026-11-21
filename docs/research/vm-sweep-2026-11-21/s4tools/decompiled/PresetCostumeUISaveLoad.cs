using System;
using System.Collections.Generic;
using Costumes;
using Cpp2IlInjected;

[Cpp2IlInjected.Token(Token = "0x200002C")]
public class PresetCostumeUISaveLoad : CostumeUISaveLoad
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40000AA")]
	public CostumePresetDatabase CostumePresetDatabase;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40000AB")]
	public int MaxSaves;

	[Cpp2IlInjected.Token(Token = "0x60000F1")]
	[Cpp2IlInjected.Address(RVA = "0x3CBD50", Offset = "0x3CAD50", VA = "0x1803CBD50", Slot = "4")]
	public override int GetMaxSaves()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x60000F2")]
	[Cpp2IlInjected.Address(RVA = "0x3CBD60", Offset = "0x3CAD60", VA = "0x1803CBD60", Slot = "5")]
	public override List<CostumeSaveEntry> GetCostumeSaveList()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60000F3")]
	[Cpp2IlInjected.Address(RVA = "0x3CBFB0", Offset = "0x3CAFB0", VA = "0x1803CBFB0", Slot = "6")]
	public override CostumeSaveEntry GetCostumeSaveAtIndex(int index)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60000F4")]
	[Cpp2IlInjected.Address(RVA = "0x3CC030", Offset = "0x3CB030", VA = "0x1803CC030", Slot = "7")]
	public override int? SetCostumeSaveAtIndex(int? index, CostumeSaveEntry costumeSaveEntry)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60000F5")]
	[Cpp2IlInjected.Address(RVA = "0x3CC240", Offset = "0x3CB240", VA = "0x1803CC240", Slot = "8")]
	public override void DeleteCostumeSaveAtIndex(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60000F6")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public override void CloudLoadCostume(string costumeCode, Action<bool, CostumeSaveEntry> cloudLoadCallback)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60000F7")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void CloudSaveCostumeAtIndex(int? index, CostumeSaveEntry costumeSaveEntry, Action<bool> cloudSaveCallback)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60000F8")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "11")]
	public override void DeleteCloudSaveAtIndex(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60000F9")]
	[Cpp2IlInjected.Address(RVA = "0x3CC2B0", Offset = "0x3CB2B0", VA = "0x1803CC2B0")]
	public PresetCostumeUISaveLoad()
	{
	}
}
