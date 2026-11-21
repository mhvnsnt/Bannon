using CoreNet.MasterServer;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Messages;

[Cpp2IlInjected.Token(Token = "0x2000398")]
public class GameInfoMessage : MessageBase
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40014AB")]
	public string IPAddress;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40014AC")]
	public int Port;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40014AD")]
	public string GameName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40014AE")]
	public string ModeName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40014AF")]
	public string MapName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40014B0")]
	public int CurrentPlayers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x40014B1")]
	public int MaxPlayers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40014B2")]
	public bool IsPassworded;

	[Cpp2IlInjected.Token(Token = "0x6001341")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public GameInfoMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001342")]
	[Cpp2IlInjected.Address(RVA = "0x486E00", Offset = "0x485E00", VA = "0x180486E00")]
	public GameInfoMessage(HostedGameInfo info)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001343")]
	[Cpp2IlInjected.Address(RVA = "0x486E50", Offset = "0x485E50", VA = "0x180486E50", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001344")]
	[Cpp2IlInjected.Address(RVA = "0x486EF0", Offset = "0x485EF0", VA = "0x180486EF0", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
