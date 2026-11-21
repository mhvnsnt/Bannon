using System;
using Cpp2IlInjected;

namespace Costumes;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20004E0")]
public struct CostumeSaveEntryStruct
{
	[Cpp2IlInjected.Token(Token = "0x20004E1")]
	public struct CostumeCloudDataStruct
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400196E")]
		public string id;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x400196F")]
		public string code;

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001970")]
		public string data;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001971")]
		public string timestamp;

		[Cpp2IlInjected.Token(Token = "0x6001B86")]
		[Cpp2IlInjected.Address(RVA = "0x500440", Offset = "0x4FF440", VA = "0x180500440")]
		public CostumeCloudDataStruct(CostumeCloudSaveLoad.CostumeCloudData cloudData)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001B87")]
		[Cpp2IlInjected.Address(RVA = "0x5004C0", Offset = "0x4FF4C0", VA = "0x1805004C0")]
		public bool IsEmpty()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001B88")]
		[Cpp2IlInjected.Address(RVA = "0x500510", Offset = "0x4FF510", VA = "0x180500510")]
		public bool Equals(CostumeCloudDataStruct other)
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001B89")]
		[Cpp2IlInjected.Address(RVA = "0x500660", Offset = "0x4FF660", VA = "0x180500660", Slot = "0")]
		public override bool Equals(object other)
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001B8A")]
		[Cpp2IlInjected.Address(RVA = "0x500700", Offset = "0x4FF700", VA = "0x180500700")]
		public static bool Equal(CostumeCloudDataStruct data1, CostumeCloudDataStruct data2)
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001B8B")]
		[Cpp2IlInjected.Address(RVA = "0x500730", Offset = "0x4FF730", VA = "0x180500730", Slot = "2")]
		public override int GetHashCode()
		{
			return default(int);
		}

		[Cpp2IlInjected.Token(Token = "0x6001B8C")]
		[Cpp2IlInjected.Address(RVA = "0x500860", Offset = "0x4FF860", VA = "0x180500860")]
		public static bool operator ==(CostumeCloudDataStruct data1, CostumeCloudDataStruct data2)
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001B8D")]
		[Cpp2IlInjected.Address(RVA = "0x5008A0", Offset = "0x4FF8A0", VA = "0x1805008A0")]
		public static bool operator !=(CostumeCloudDataStruct data1, CostumeCloudDataStruct data2)
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001969")]
	public int Version;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
	[Cpp2IlInjected.Token(Token = "0x400196A")]
	public string Name;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400196B")]
	public string Voice;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400196C")]
	public CostumeCloudDataStruct CloudData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400196D")]
	public CostumeSaveEntry.CostumeSaveItem[] CostumeSaveItems;

	[Cpp2IlInjected.Token(Token = "0x6001B7E")]
	[Cpp2IlInjected.Address(RVA = "0x4FFC40", Offset = "0x4FEC40", VA = "0x1804FFC40")]
	public CostumeSaveEntryStruct(CostumeSaveEntry entry)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B7F")]
	[Cpp2IlInjected.Address(RVA = "0x4FFDE0", Offset = "0x4FEDE0", VA = "0x1804FFDE0")]
	public bool IsEmpty()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001B80")]
	[Cpp2IlInjected.Address(RVA = "0x4FFE60", Offset = "0x4FEE60", VA = "0x1804FFE60")]
	public bool Equals(CostumeSaveEntryStruct other)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001B81")]
	[Cpp2IlInjected.Address(RVA = "0x500000", Offset = "0x4FF000", VA = "0x180500000", Slot = "0")]
	public override bool Equals(object other)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001B82")]
	[Cpp2IlInjected.Address(RVA = "0x5000B0", Offset = "0x4FF0B0", VA = "0x1805000B0")]
	public static bool Equal(CostumeSaveEntryStruct entry1, CostumeSaveEntryStruct entry2)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001B83")]
	[Cpp2IlInjected.Address(RVA = "0x5000F0", Offset = "0x4FF0F0", VA = "0x1805000F0", Slot = "2")]
	public override int GetHashCode()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001B84")]
	[Cpp2IlInjected.Address(RVA = "0x500360", Offset = "0x4FF360", VA = "0x180500360")]
	public static bool operator ==(CostumeSaveEntryStruct entry1, CostumeSaveEntryStruct entry2)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001B85")]
	[Cpp2IlInjected.Address(RVA = "0x5003D0", Offset = "0x4FF3D0", VA = "0x1805003D0")]
	public static bool operator !=(CostumeSaveEntryStruct entry1, CostumeSaveEntryStruct entry2)
	{
		return default(bool);
	}
}
