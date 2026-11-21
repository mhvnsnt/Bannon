using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Data;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x200068B")]
public class Wave
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40021A0")]
	[SerializeField]
	public string beginCode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40021A1")]
	[SerializeField]
	public Color beginColour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40021A2")]
	[SerializeField]
	public string endCode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40021A3")]
	[SerializeField]
	public Color endColour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40021A4")]
	[SerializeField]
	public List<BeastSetup> beasts;

	[Cpp2IlInjected.Token(Token = "0x6002764")]
	[Cpp2IlInjected.Address(RVA = "0x60A6D0", Offset = "0x6096D0", VA = "0x18060A6D0")]
	public Wave()
	{
	}
}
