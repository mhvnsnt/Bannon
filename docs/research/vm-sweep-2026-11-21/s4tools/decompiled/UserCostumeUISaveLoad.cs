using System;
using System.Collections.Generic;
using Costumes;
using Cpp2IlInjected;

[Cpp2IlInjected.Token(Token = "0x200003E")]
public class UserCostumeUISaveLoad : CostumeUISaveLoad
{
	[Cpp2IlInjected.Token(Token = "0x600013F")]
	[Cpp2IlInjected.Address(RVA = "0x3CFF30", Offset = "0x3CEF30", VA = "0x1803CFF30", Slot = "4")]
	public override int GetMaxSaves()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6000140")]
	[Cpp2IlInjected.Address(RVA = "0x3CFF80", Offset = "0x3CEF80", VA = "0x1803CFF80", Slot = "5")]
	public override List<CostumeSaveEntry> GetCostumeSaveList()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000141")]
	[Cpp2IlInjected.Address(RVA = "0x3CFFC0", Offset = "0x3CEFC0", VA = "0x1803CFFC0", Slot = "6")]
	public override CostumeSaveEntry GetCostumeSaveAtIndex(int index)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000142")]
	[Cpp2IlInjected.Address(RVA = "0x3D0000", Offset = "0x3CF000", VA = "0x1803D0000", Slot = "7")]
	public override int? SetCostumeSaveAtIndex(int? index, CostumeSaveEntry costumeSaveEntry)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000143")]
	[Cpp2IlInjected.Address(RVA = "0x3D0130", Offset = "0x3CF130", VA = "0x1803D0130", Slot = "8")]
	public override void DeleteCostumeSaveAtIndex(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000144")]
	[Cpp2IlInjected.Address(RVA = "0x3D0290", Offset = "0x3CF290", VA = "0x1803D0290", Slot = "9")]
	public override void CloudLoadCostume(string costumeCode, Action<bool, CostumeSaveEntry> cloudLoadCallback)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000145")]
	[Cpp2IlInjected.Address(RVA = "0x3D03C0", Offset = "0x3CF3C0", VA = "0x1803D03C0", Slot = "10")]
	public override void CloudSaveCostumeAtIndex(int? index, CostumeSaveEntry costumeSaveEntry, Action<bool> cloudSaveCallback)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000146")]
	[Cpp2IlInjected.Address(RVA = "0x3D0430", Offset = "0x3CF430", VA = "0x1803D0430", Slot = "11")]
	public override void DeleteCloudSaveAtIndex(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000147")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public UserCostumeUISaveLoad()
	{
	}
}
