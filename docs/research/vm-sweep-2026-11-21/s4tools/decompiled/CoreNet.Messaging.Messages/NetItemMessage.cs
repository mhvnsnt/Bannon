using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Messaging.Messages;

[Cpp2IlInjected.Token(Token = "0x20003E7")]
public class NetItemMessage<T> : NetModelMessage where T : NetObject, new()
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40015A3")]
	public bool Force;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40015A4")]
	public T Payload;

	[Cpp2IlInjected.Token(Token = "0x60014F3")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetItemMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014F4")]
	[Cpp2IlInjected.Address(RVA = "0x1316FF0", Offset = "0x1315FF0", VA = "0x181316FF0")]
	public NetItemMessage(string key, T payload, bool force = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014F5")]
	[Cpp2IlInjected.Address(RVA = "0x1317000", Offset = "0x1316000", VA = "0x181317000", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014F6")]
	[Cpp2IlInjected.Address(RVA = "0x1317070", Offset = "0x1316070", VA = "0x181317070", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
