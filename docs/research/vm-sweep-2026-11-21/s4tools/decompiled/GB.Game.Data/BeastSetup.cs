using System;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Data;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x2000685")]
public class BeastSetup
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4002187")]
	[SerializeField]
	public int colour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
	[Cpp2IlInjected.Token(Token = "0x4002188")]
	[SerializeField]
	public int gangID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002189")]
	[SerializeField]
	public bool costumeFallback;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400218A")]
	[SerializeField]
	public string costume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400218B")]
	[SerializeField]
	public int type;

	[Cpp2IlInjected.Token(Token = "0x6002744")]
	[Cpp2IlInjected.Address(RVA = "0x6089C0", Offset = "0x6079C0", VA = "0x1806089C0")]
	public BeastSetup(int gangID)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002745")]
	[Cpp2IlInjected.Address(RVA = "0x608A60", Offset = "0x607A60", VA = "0x180608A60")]
	public BeastSetup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002746")]
	[Cpp2IlInjected.Address(RVA = "0x608AF0", Offset = "0x607AF0", VA = "0x180608AF0")]
	public void Clear()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002747")]
	[Cpp2IlInjected.Address(RVA = "0x608B40", Offset = "0x607B40", VA = "0x180608B40")]
	public BeastSetup(BeastSetup thisThing)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002748")]
	[Cpp2IlInjected.Address(RVA = "0x608BD0", Offset = "0x607BD0", VA = "0x180608BD0")]
	public void Copy(BeastSetup thisThing)
	{
	}
}
