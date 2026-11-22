using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Messaging.Messages;

[Cpp2IlInjected.Token(Token = "0x20003E3")]
public class NetAuthRequestMessage : MessageBase
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400159A")]
	public bool IsMatchmakingJoin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400159B")]
	public ulong[] PlayerIds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400159C")]
	public bool RequestPassword;

	[Cpp2IlInjected.Token(Token = "0x60014E3")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetAuthRequestMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014E4")]
	[Cpp2IlInjected.Address(RVA = "0x496990", Offset = "0x495990", VA = "0x180496990")]
	public NetAuthRequestMessage(bool isMatchmakingJoin, ulong[] playerIds, bool requestPassword)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014E5")]
	[Cpp2IlInjected.Address(RVA = "0x4969A0", Offset = "0x4959A0", VA = "0x1804969A0", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014E6")]
	[Cpp2IlInjected.Address(RVA = "0x496A70", Offset = "0x495A70", VA = "0x180496A70", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
