using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Objects;

[Cpp2IlInjected.Token(Token = "0x20003C2")]
public abstract class NetObject : MessageBase
{
	[Cpp2IlInjected.Token(Token = "0x6001435")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001436")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001437")]
	[Cpp2IlInjected.Address(Slot = "6")]
	public new abstract string ToString();

	[Cpp2IlInjected.Token(Token = "0x6001438")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	protected NetObject()
	{
	}
}
