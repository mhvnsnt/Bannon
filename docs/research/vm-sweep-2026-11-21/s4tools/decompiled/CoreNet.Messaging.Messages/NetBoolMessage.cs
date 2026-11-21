using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Messaging.Messages;

[Cpp2IlInjected.Token(Token = "0x20003E4")]
public class NetBoolMessage : MessageBase
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400159D")]
	public bool Value;

	[Cpp2IlInjected.Token(Token = "0x60014E7")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetBoolMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014E8")]
	[Cpp2IlInjected.Address(RVA = "0x493B50", Offset = "0x492B50", VA = "0x180493B50")]
	public NetBoolMessage(bool value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014E9")]
	[Cpp2IlInjected.Address(RVA = "0x496BA0", Offset = "0x495BA0", VA = "0x180496BA0", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014EA")]
	[Cpp2IlInjected.Address(RVA = "0x496BD0", Offset = "0x495BD0", VA = "0x180496BD0", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
