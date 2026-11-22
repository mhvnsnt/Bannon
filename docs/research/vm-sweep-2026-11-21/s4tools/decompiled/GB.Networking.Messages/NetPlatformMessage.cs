using Cpp2IlInjected;
using GB.Networking.Objects;
using UnityEngine.Networking;

namespace GB.Networking.Messages;

[Cpp2IlInjected.Token(Token = "0x2000859")]
public class NetPlatformMessage : MessageBase
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40029CE")]
	public NetPlatform Platform;

	[Cpp2IlInjected.Token(Token = "0x60032F5")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetPlatformMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032F6")]
	[Cpp2IlInjected.Address(RVA = "0x385220", Offset = "0x384220", VA = "0x180385220")]
	public NetPlatformMessage(NetPlatform plat)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032F7")]
	[Cpp2IlInjected.Address(RVA = "0x6FF7C0", Offset = "0x6FE7C0", VA = "0x1806FF7C0", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032F8")]
	[Cpp2IlInjected.Address(RVA = "0x6FF7F0", Offset = "0x6FE7F0", VA = "0x1806FF7F0", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
