using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Objects;

[Cpp2IlInjected.Token(Token = "0x20003C5")]
public class NetString : NetObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400153E")]
	public string Value;

	[Cpp2IlInjected.Token(Token = "0x600143D")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetString()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600143E")]
	[Cpp2IlInjected.Address(RVA = "0x385220", Offset = "0x384220", VA = "0x180385220")]
	public NetString(string value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600143F")]
	[Cpp2IlInjected.Address(RVA = "0x492320", Offset = "0x491320", VA = "0x180492320", Slot = "6")]
	public override string ToString()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001440")]
	[Cpp2IlInjected.Address(RVA = "0x492360", Offset = "0x491360", VA = "0x180492360", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001441")]
	[Cpp2IlInjected.Address(RVA = "0x492390", Offset = "0x491390", VA = "0x180492390", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
