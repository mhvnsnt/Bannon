using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Messaging.Messages;

[Cpp2IlInjected.Token(Token = "0x20003E2")]
public class NetAuthMessage : MessageBase
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001594")]
	public bool ClientAuthPassed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
	[Cpp2IlInjected.Token(Token = "0x4001595")]
	public int Players;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001596")]
	public string PlatformID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001597")]
	public string Password;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001598")]
	public double Version;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001599")]
	public bool Debug;

	[Cpp2IlInjected.Token(Token = "0x60014DF")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetAuthMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014E0")]
	[Cpp2IlInjected.Address(RVA = "0x496840", Offset = "0x495840", VA = "0x180496840")]
	public NetAuthMessage(bool clientAuthPassed, int players, string platformID, string password, double version, bool debug)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014E1")]
	[Cpp2IlInjected.Address(RVA = "0x496870", Offset = "0x495870", VA = "0x180496870", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014E2")]
	[Cpp2IlInjected.Address(RVA = "0x4968F0", Offset = "0x4958F0", VA = "0x1804968F0", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
