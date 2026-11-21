using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Messaging.Messages;

[Cpp2IlInjected.Token(Token = "0x20003E5")]
public class NetCollectionMessage<T> : NetModelMessage where T : NetObject, new()
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x400159E")]
	public bool Force;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x400159F")]
	public int Index;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40015A0")]
	public int Operation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40015A1")]
	public T Payload;

	[Cpp2IlInjected.Token(Token = "0x60014EB")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetCollectionMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014EC")]
	[Cpp2IlInjected.Address(RVA = "0x1316160", Offset = "0x1315160", VA = "0x181316160")]
	public NetCollectionMessage(string key, int index, int operation, T payload, bool force = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014ED")]
	[Cpp2IlInjected.Address(RVA = "0x1316180", Offset = "0x1315180", VA = "0x181316180", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014EE")]
	[Cpp2IlInjected.Address(RVA = "0x1316270", Offset = "0x1315270", VA = "0x181316270", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
