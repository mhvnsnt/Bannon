using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Objects;

[Cpp2IlInjected.Token(Token = "0x20003C1")]
public class NetMember : NetConnectionAssociation
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001530")]
	public bool Loaded;

	[Cpp2IlInjected.FieldOffset(Offset = "0x19")]
	[Cpp2IlInjected.Token(Token = "0x4001531")]
	public bool Spectating;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001532")]
	public string CurrentScene;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001533")]
	public bool Paused;

	[Cpp2IlInjected.FieldOffset(Offset = "0x29")]
	[Cpp2IlInjected.Token(Token = "0x4001534")]
	public bool Setup;

	[Cpp2IlInjected.Token(Token = "0x600142D")]
	[Cpp2IlInjected.Address(RVA = "0x491C30", Offset = "0x490C30", VA = "0x180491C30")]
	public NetMember()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600142E")]
	[Cpp2IlInjected.Address(RVA = "0x491C80", Offset = "0x490C80", VA = "0x180491C80")]
	public NetMember(NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600142F")]
	[Cpp2IlInjected.Address(RVA = "0x491CE0", Offset = "0x490CE0", VA = "0x180491CE0", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001430")]
	[Cpp2IlInjected.Address(RVA = "0x491DA0", Offset = "0x490DA0", VA = "0x180491DA0", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001431")]
	[Cpp2IlInjected.Address(RVA = "0x491E50", Offset = "0x490E50", VA = "0x180491E50", Slot = "0")]
	public override bool Equals(object obj)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001432")]
	[Cpp2IlInjected.Address(RVA = "0x491ED0", Offset = "0x490ED0", VA = "0x180491ED0")]
	public bool Equals(NetMember member)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001433")]
	[Cpp2IlInjected.Address(RVA = "0x3DE4C0", Offset = "0x3DD4C0", VA = "0x1803DE4C0", Slot = "2")]
	public override int GetHashCode()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001434")]
	[Cpp2IlInjected.Address(RVA = "0x491EF0", Offset = "0x490EF0", VA = "0x180491EF0", Slot = "6")]
	public override string ToString()
	{
		return null;
	}
}
