using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Objects;

[Cpp2IlInjected.Token(Token = "0x20003C0")]
public class NetInt : NetObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400152F")]
	public int Value;

	[Cpp2IlInjected.Token(Token = "0x6001428")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetInt()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001429")]
	[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
	public NetInt(int value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600142A")]
	[Cpp2IlInjected.Address(RVA = "0x491B70", Offset = "0x490B70", VA = "0x180491B70", Slot = "6")]
	public override string ToString()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600142B")]
	[Cpp2IlInjected.Address(RVA = "0x491BD0", Offset = "0x490BD0", VA = "0x180491BD0", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600142C")]
	[Cpp2IlInjected.Address(RVA = "0x491C00", Offset = "0x490C00", VA = "0x180491C00", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
