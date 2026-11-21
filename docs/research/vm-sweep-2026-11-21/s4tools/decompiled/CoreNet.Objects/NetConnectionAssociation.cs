using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Objects;

[Cpp2IlInjected.Token(Token = "0x20003BE")]
public abstract class NetConnectionAssociation : NetObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400152D")]
	public int ConnectionId;

	[Cpp2IlInjected.Token(Token = "0x600141F")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetConnectionAssociation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001420")]
	[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
	public NetConnectionAssociation(int connectionId)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001421")]
	[Cpp2IlInjected.Address(RVA = "0x4919F0", Offset = "0x4909F0", VA = "0x1804919F0", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001422")]
	[Cpp2IlInjected.Address(RVA = "0x491A50", Offset = "0x490A50", VA = "0x180491A50", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
