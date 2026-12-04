using Cpp2IlInjected;
using UnityEngine.Networking;

namespace GB.Networking.Messages;

[Cpp2IlInjected.Token(Token = "0x2000857")]
public class NetChatMessage : MessageBase
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40029CB")]
	public short Controller;

	[Cpp2IlInjected.FieldOffset(Offset = "0x12")]
	[Cpp2IlInjected.Token(Token = "0x40029CC")]
	public bool Value;

	[Cpp2IlInjected.Token(Token = "0x60032ED")]
	[Cpp2IlInjected.Address(RVA = "0x6FF6C0", Offset = "0x6FE6C0", VA = "0x1806FF6C0")]
	public NetChatMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032EE")]
	[Cpp2IlInjected.Address(RVA = "0x6FF6D0", Offset = "0x6FE6D0", VA = "0x1806FF6D0")]
	public NetChatMessage(short controller, bool value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032EF")]
	[Cpp2IlInjected.Address(RVA = "0x6FF6E0", Offset = "0x6FE6E0", VA = "0x1806FF6E0", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032F0")]
	[Cpp2IlInjected.Address(RVA = "0x6FF740", Offset = "0x6FE740", VA = "0x1806FF740", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
