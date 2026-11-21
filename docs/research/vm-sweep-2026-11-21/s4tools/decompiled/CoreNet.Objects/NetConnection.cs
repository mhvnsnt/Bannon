using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Objects;

[Cpp2IlInjected.Token(Token = "0x20003BD")]
public class NetConnection : NetObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400152A")]
	public NetworkConnection Value;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400152B")]
	public bool Authenticated;

	[Cpp2IlInjected.FieldOffset(Offset = "0x19")]
	[Cpp2IlInjected.Token(Token = "0x400152C")]
	public bool Debug;

	[Cpp2IlInjected.Token(Token = "0x6001416")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetConnection()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001417")]
	[Cpp2IlInjected.Address(RVA = "0x385220", Offset = "0x384220", VA = "0x180385220")]
	public NetConnection(NetworkConnection value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001418")]
	[Cpp2IlInjected.Address(RVA = "0x491870", Offset = "0x490870", VA = "0x180491870")]
	public bool IsNull()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001419")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600141A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600141B")]
	[Cpp2IlInjected.Address(RVA = "0x491880", Offset = "0x490880", VA = "0x180491880", Slot = "0")]
	public override bool Equals(object obj)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600141C")]
	[Cpp2IlInjected.Address(RVA = "0x491920", Offset = "0x490920", VA = "0x180491920")]
	public bool Equals(NetConnection conn)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600141D")]
	[Cpp2IlInjected.Address(RVA = "0x491960", Offset = "0x490960", VA = "0x180491960", Slot = "2")]
	public override int GetHashCode()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600141E")]
	[Cpp2IlInjected.Address(RVA = "0x491980", Offset = "0x490980", VA = "0x180491980", Slot = "6")]
	public override string ToString()
	{
		return null;
	}
}
