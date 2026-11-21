using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using GB.Networking.Objects;

namespace Costumes;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20004DD")]
public class CostumeSaveEntry
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20004DE")]
	public struct CostumeSaveItem
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001965")]
		public ushort ItemId;

		[Cpp2IlInjected.FieldOffset(Offset = "0x2")]
		[Cpp2IlInjected.Token(Token = "0x4001966")]
		public ushort ColorId;

		[Cpp2IlInjected.Token(Token = "0x6001B78")]
		[Cpp2IlInjected.Address(RVA = "0x4FFB80", Offset = "0x4FEB80", VA = "0x1804FFB80")]
		public CostumeSaveItem(ushort itemID)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001B79")]
		[Cpp2IlInjected.Address(RVA = "0x4FFB90", Offset = "0x4FEB90", VA = "0x1804FFB90")]
		public CostumeSaveItem(ushort itemID, ushort colorId)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001B7A")]
		[Cpp2IlInjected.Address(RVA = "0x4FFBA0", Offset = "0x4FEBA0", VA = "0x1804FFBA0")]
		public CostumeSaveItem(CostumeObject costumeObj)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x400195F")]
	private const int COSTUME_VERSION = 1;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001960")]
	public int Version;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001961")]
	public string Name;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001962")]
	public string Voice;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001963")]
	public CostumeCloudSaveLoad.CostumeCloudData CloudData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001964")]
	public List<CostumeSaveItem> CostumeSaveItemList;

	[Cpp2IlInjected.Token(Token = "0x6001B6F")]
	[Cpp2IlInjected.Address(RVA = "0x4FED20", Offset = "0x4FDD20", VA = "0x1804FED20")]
	public CostumeSaveEntry()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B70")]
	[Cpp2IlInjected.Address(RVA = "0x4FEDB0", Offset = "0x4FDDB0", VA = "0x1804FEDB0")]
	public CostumeSaveEntry(CostumeSaveEntryStruct entryStruct)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B71")]
	[Cpp2IlInjected.Address(RVA = "0x4FEF70", Offset = "0x4FDF70", VA = "0x1804FEF70")]
	public CostumeSaveEntry(CostumeSaveEntry entry)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B72")]
	[Cpp2IlInjected.Address(RVA = "0x4FF0D0", Offset = "0x4FE0D0", VA = "0x1804FF0D0")]
	public CostumeSaveEntry(ushort[] itemIDs, bool colours = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B73")]
	[Cpp2IlInjected.Address(RVA = "0x4FF190", Offset = "0x4FE190", VA = "0x1804FF190")]
	public CostumeSaveEntry(NetCostumeArticle[] articles)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B74")]
	[Cpp2IlInjected.Address(RVA = "0x4FF3B0", Offset = "0x4FE3B0", VA = "0x1804FF3B0")]
	private void InitFromShortArray(ushort[] ids, bool colours = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B75")]
	[Cpp2IlInjected.Address(RVA = "0x4FF640", Offset = "0x4FE640", VA = "0x1804FF640")]
	public ushort[] ExtractCostumeItemIDs(bool colours = false)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B76")]
	[Cpp2IlInjected.Address(RVA = "0x4FF7E0", Offset = "0x4FE7E0", VA = "0x1804FF7E0")]
	public static bool Match(CostumeSaveEntryStruct A, CostumeSaveEntry B)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001B77")]
	[Cpp2IlInjected.Address(RVA = "0x4FF990", Offset = "0x4FE990", VA = "0x1804FF990")]
	public static bool Match(CostumeSaveEntry A, CostumeSaveEntry B, bool voiceCheck = false)
	{
		return default(bool);
	}
}
