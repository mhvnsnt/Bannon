using System;
using System.Collections.Generic;
using System.Runtime.InteropServices;
using Costumes;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200005D")]
public class CostumeSaveLoad
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4000154")]
	private SaveLoad _saveLoad;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000155")]
	private MonoBehaviour _monoBehaviour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000156")]
	private CostumeSaveDatabase _costumeSaveDatabase;

	[Cpp2IlInjected.Token(Token = "0x60001DF")]
	[Cpp2IlInjected.Address(RVA = "0x3D6E30", Offset = "0x3D5E30", VA = "0x1803D6E30")]
	public CostumeSaveLoad(SaveLoad saveLoad, CostumeSaveDatabase costumeSaveDatabase)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60001E0")]
	[Cpp2IlInjected.Address(RVA = "0x3D6E30", Offset = "0x3D5E30", VA = "0x1803D6E30")]
	public void Reload(SaveLoad saveLoad, CostumeSaveDatabase costumeSaveDatabase)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60001E1")]
	[Cpp2IlInjected.Address(RVA = "0x3D6E40", Offset = "0x3D5E40", VA = "0x1803D6E40")]
	public List<CostumeSaveEntry> GetCostumeSaveList()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60001E2")]
	[Cpp2IlInjected.Address(RVA = "0x3D6E60", Offset = "0x3D5E60", VA = "0x1803D6E60")]
	public CostumeSaveEntry GetCostumeSaveAtIndex(int index)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60001E3")]
	[Cpp2IlInjected.Address(RVA = "0x3D6F70", Offset = "0x3D5F70", VA = "0x1803D6F70")]
	public int? SetCostumeSaveAtIndex(int? index, CostumeSaveEntry costumeSaveEntry)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60001E4")]
	[Cpp2IlInjected.Address(RVA = "0x3D7210", Offset = "0x3D6210", VA = "0x1803D7210")]
	public void DeleteCostumeSaveAtIndex(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60001E5")]
	[Cpp2IlInjected.Address(RVA = "0x3D72E0", Offset = "0x3D62E0", VA = "0x1803D72E0")]
	public void CloudLoadCostume(string costumeCode, Action<bool, CostumeSaveEntry> cloudLoadCallback)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60001E6")]
	[Cpp2IlInjected.Address(RVA = "0x3D73F0", Offset = "0x3D63F0", VA = "0x1803D73F0")]
	public void CloudSaveCostumeAtIndex(int? index, CostumeSaveEntry costumeSaveEntry, Action<bool> cloudSaveCallback)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60001E7")]
	[Cpp2IlInjected.Address(RVA = "0x3D77C0", Offset = "0x3D67C0", VA = "0x1803D77C0")]
	private void NewCloudSaveCostume(CostumeSaveEntry costumeSaveEntry, Action<bool> cloudSaveCallback)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60001E8")]
	[Cpp2IlInjected.Address(RVA = "0x3D78F0", Offset = "0x3D68F0", VA = "0x1803D78F0")]
	private void UpdateCloudSaveCostume(CostumeSaveEntry costumeSaveEntry, Action<bool> cloudSaveCallback, [Optional] string recycledCloudID)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60001E9")]
	[Cpp2IlInjected.Address(RVA = "0x3D7AB0", Offset = "0x3D6AB0", VA = "0x1803D7AB0")]
	public void DeleteCloudSaveAtIndex(int index)
	{
	}
}
