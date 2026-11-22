using Cpp2IlInjected;
using UnityEngine.Networking;

namespace GB.Networking.Messages;

[Cpp2IlInjected.Token(Token = "0x2000858")]
public class NetTimerMessage : MessageBase
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40029CD")]
	public int time;

	[Cpp2IlInjected.Token(Token = "0x60032F1")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetTimerMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032F2")]
	[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
	public NetTimerMessage(int time)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032F3")]
	[Cpp2IlInjected.Address(RVA = "0x491BD0", Offset = "0x490BD0", VA = "0x180491BD0", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032F4")]
	[Cpp2IlInjected.Address(RVA = "0x491C00", Offset = "0x490C00", VA = "0x180491C00", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
