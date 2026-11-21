using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Messages;

[Cpp2IlInjected.Token(Token = "0x2000399")]
public class SmallerGameInfoMessage : MessageBase
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40014B3")]
	public string IPAddress;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40014B4")]
	public int Port;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40014B5")]
	public string GameName;

	[Cpp2IlInjected.Token(Token = "0x6001345")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public SmallerGameInfoMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001346")]
	[Cpp2IlInjected.Address(RVA = "0x486FA0", Offset = "0x485FA0", VA = "0x180486FA0", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001347")]
	[Cpp2IlInjected.Address(RVA = "0x487000", Offset = "0x486000", VA = "0x180487000", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
