using System;
using System.Collections.Generic;
using Costumes;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000025")]
public abstract class CostumeUISaveLoad : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x60000CB")]
	[Cpp2IlInjected.Address(Slot = "4")]
	public abstract int GetMaxSaves();

	[Cpp2IlInjected.Token(Token = "0x60000CC")]
	[Cpp2IlInjected.Address(Slot = "5")]
	public abstract List<CostumeSaveEntry> GetCostumeSaveList();

	[Cpp2IlInjected.Token(Token = "0x60000CD")]
	[Cpp2IlInjected.Address(Slot = "6")]
	public abstract CostumeSaveEntry GetCostumeSaveAtIndex(int index);

	[Cpp2IlInjected.Token(Token = "0x60000CE")]
	[Cpp2IlInjected.Address(Slot = "7")]
	public abstract int? SetCostumeSaveAtIndex(int? index, CostumeSaveEntry costumeSaveEntry);

	[Cpp2IlInjected.Token(Token = "0x60000CF")]
	[Cpp2IlInjected.Address(Slot = "8")]
	public abstract void DeleteCostumeSaveAtIndex(int index);

	[Cpp2IlInjected.Token(Token = "0x60000D0")]
	[Cpp2IlInjected.Address(Slot = "9")]
	public abstract void CloudLoadCostume(string costumeCode, Action<bool, CostumeSaveEntry> cloudLoadCallback);

	[Cpp2IlInjected.Token(Token = "0x60000D1")]
	[Cpp2IlInjected.Address(Slot = "10")]
	public abstract void CloudSaveCostumeAtIndex(int? index, CostumeSaveEntry costumeSaveEntry, Action<bool> cloudSaveCallback);

	[Cpp2IlInjected.Token(Token = "0x60000D2")]
	[Cpp2IlInjected.Address(Slot = "11")]
	public abstract void DeleteCloudSaveAtIndex(int index);

	[Cpp2IlInjected.Token(Token = "0x60000D3")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	protected CostumeUISaveLoad()
	{
	}
}
