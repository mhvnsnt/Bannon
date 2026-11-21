using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Messaging.Messages;

[Cpp2IlInjected.Token(Token = "0x20003EC")]
public class NetPlayerMessage<T> : MessageBase where T : NetPlayer, new()
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40015A8")]
	public T Player;

	[Cpp2IlInjected.Token(Token = "0x6001502")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetPlayerMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001503")]
	[Cpp2IlInjected.Address(RVA = "0x385220", Offset = "0x384220", VA = "0x180385220")]
	public NetPlayerMessage(T player)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001504")]
	[Cpp2IlInjected.Address(RVA = "0x6FF7C0", Offset = "0x6FE7C0", VA = "0x1806FF7C0", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001505")]
	[Cpp2IlInjected.Address(RVA = "0x1317EC0", Offset = "0x1316EC0", VA = "0x181317EC0", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
