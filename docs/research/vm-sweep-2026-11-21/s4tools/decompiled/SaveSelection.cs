using System;
using System.Collections.Generic;
using Costumes;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200003B")]
public class SaveSelection : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40000DA")]
	public CostumeCustomization CostumeCustomization;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40000DB")]
	public CostumeUISaveLoad CostumeUISaveLoad;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40000DC")]
	public CostumeSaveUI CostumeSaveUi;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40000DD")]
	public Action<int> SaveIndexChanged;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40000DE")]
	private int _saveIndex;

	[Cpp2IlInjected.Token(Token = "0x17000012")]
	public int SaveIndex
	{
		[Cpp2IlInjected.Token(Token = "0x600012A")]
		[Cpp2IlInjected.Address(RVA = "0x3CF580", Offset = "0x3CE580", VA = "0x1803CF580")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600012B")]
	[Cpp2IlInjected.Address(RVA = "0x3CF590", Offset = "0x3CE590", VA = "0x1803CF590")]
	public void SetSaveIndex(int saveIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600012C")]
	[Cpp2IlInjected.Address(RVA = "0x3CF680", Offset = "0x3CE680", VA = "0x1803CF680")]
	public int GetSaveCount()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600012D")]
	[Cpp2IlInjected.Address(RVA = "0x3CF6E0", Offset = "0x3CE6E0", VA = "0x1803CF6E0")]
	public List<CostumeSaveEntry> GetCostumeSaveEntrieList()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600012E")]
	[Cpp2IlInjected.Address(RVA = "0x3CF710", Offset = "0x3CE710", VA = "0x1803CF710")]
	private void LoadAction(int saveIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600012F")]
	[Cpp2IlInjected.Address(RVA = "0x3CF770", Offset = "0x3CE770", VA = "0x1803CF770")]
	public SaveSelection()
	{
	}
}
