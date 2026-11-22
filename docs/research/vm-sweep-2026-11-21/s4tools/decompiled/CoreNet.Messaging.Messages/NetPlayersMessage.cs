using System.Collections.Generic;
using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Messaging.Messages;

[Cpp2IlInjected.Token(Token = "0x20003EB")]
public class NetPlayersMessage<T> : MessageBase where T : NetPlayer, new()
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40015A7")]
	public T[] Players;

	[Cpp2IlInjected.Token(Token = "0x60014FD")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetPlayersMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014FE")]
	[Cpp2IlInjected.Address(RVA = "0x1317EF0", Offset = "0x1316EF0", VA = "0x181317EF0")]
	public NetPlayersMessage(List<T> players)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014FF")]
	[Cpp2IlInjected.Address(RVA = "0x385220", Offset = "0x384220", VA = "0x180385220")]
	public NetPlayersMessage(T[] players)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001500")]
	[Cpp2IlInjected.Address(RVA = "0x1317F50", Offset = "0x1316F50", VA = "0x181317F50", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001501")]
	[Cpp2IlInjected.Address(RVA = "0x1318030", Offset = "0x1317030", VA = "0x181318030", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
