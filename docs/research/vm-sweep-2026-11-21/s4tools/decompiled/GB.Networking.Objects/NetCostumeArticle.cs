using Cpp2IlInjected;
using UnityEngine.Networking;

namespace GB.Networking.Objects;

[Cpp2IlInjected.Token(Token = "0x200084B")]
public class NetCostumeArticle : MessageBase
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40029A5")]
	public ushort ItemId;

	[Cpp2IlInjected.FieldOffset(Offset = "0x12")]
	[Cpp2IlInjected.Token(Token = "0x40029A6")]
	public ushort ColorId;

	[Cpp2IlInjected.Token(Token = "0x60032AA")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetCostumeArticle()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032AB")]
	[Cpp2IlInjected.Address(RVA = "0x6FAEA0", Offset = "0x6F9EA0", VA = "0x1806FAEA0")]
	public NetCostumeArticle(ushort itemID, ushort colorId = 0)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032AC")]
	[Cpp2IlInjected.Address(RVA = "0x6FAEB0", Offset = "0x6F9EB0", VA = "0x1806FAEB0", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032AD")]
	[Cpp2IlInjected.Address(RVA = "0x6FAF00", Offset = "0x6F9F00", VA = "0x1806FAF00", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
