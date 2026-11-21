using System;
using Cpp2IlInjected;
using UnityEngine;

namespace Costumes;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20004C3")]
public class ColorObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40018DC")]
	[SerializeField]
	private ushort _uid;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40018DD")]
	public Color[] Colors;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40018DE")]
	public bool Unlocked;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40018DF")]
	public string LocCode;

	[Cpp2IlInjected.Token(Token = "0x1700022F")]
	public ushort Uid
	{
		[Cpp2IlInjected.Token(Token = "0x6001AC0")]
		[Cpp2IlInjected.Address(RVA = "0x4923C0", Offset = "0x4913C0", VA = "0x1804923C0")]
		get
		{
			return default(ushort);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001ABF")]
	[Cpp2IlInjected.Address(RVA = "0x4ECAF0", Offset = "0x4EBAF0", VA = "0x1804ECAF0")]
	public ColorObject(ushort uid)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001AC1")]
	[Cpp2IlInjected.Address(RVA = "0x4ECB40", Offset = "0x4EBB40", VA = "0x1804ECB40")]
	public Color GetColor(int index)
	{
		return default(Color);
	}

	[Cpp2IlInjected.Token(Token = "0x6001AC2")]
	[Cpp2IlInjected.Address(RVA = "0x4ECC60", Offset = "0x4EBC60", VA = "0x1804ECC60")]
	public bool HasColors()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001AC3")]
	[Cpp2IlInjected.Address(RVA = "0x4ECCF0", Offset = "0x4EBCF0", VA = "0x1804ECCF0")]
	public bool HasColors(int index)
	{
		return default(bool);
	}
}
