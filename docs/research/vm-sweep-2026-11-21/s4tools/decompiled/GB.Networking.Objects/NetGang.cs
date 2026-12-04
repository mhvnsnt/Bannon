using CoreNet.Objects;
using Cpp2IlInjected;
using GB.Data;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Networking.Objects;

[Cpp2IlInjected.Token(Token = "0x2000852")]
public class NetGang : NetObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40029B6")]
	public int GangID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
	[Cpp2IlInjected.Token(Token = "0x40029B7")]
	public Color GangColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x40029B8")]
	public Color CostumeColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x40029B9")]
	public int GangMapScore;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40029BA")]
	public int GangPlaylistScore;

	[Cpp2IlInjected.Token(Token = "0x60032CF")]
	[Cpp2IlInjected.Address(RVA = "0x6FCA80", Offset = "0x6FBA80", VA = "0x1806FCA80")]
	public NetGang()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032D0")]
	[Cpp2IlInjected.Address(RVA = "0x6FCAA0", Offset = "0x6FBAA0", VA = "0x1806FCAA0")]
	public NetGang(int gangId, Color gangColor, Color costumeColor, int startingScore)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032D1")]
	[Cpp2IlInjected.Address(RVA = "0x6FCAD0", Offset = "0x6FBAD0", VA = "0x1806FCAD0")]
	public NetGang(int gangId, ColorCache color, int startingScore)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032D2")]
	[Cpp2IlInjected.Address(RVA = "0x6FCB20", Offset = "0x6FBB20", VA = "0x1806FCB20", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032D3")]
	[Cpp2IlInjected.Address(RVA = "0x6FCCA0", Offset = "0x6FBCA0", VA = "0x1806FCCA0", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032D4")]
	[Cpp2IlInjected.Address(RVA = "0x6FCE00", Offset = "0x6FBE00", VA = "0x1806FCE00", Slot = "6")]
	public override string ToString()
	{
		return null;
	}
}
