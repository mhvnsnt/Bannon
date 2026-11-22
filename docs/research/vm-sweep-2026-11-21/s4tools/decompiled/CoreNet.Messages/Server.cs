using CoreNet.MasterServer;
using Cpp2IlInjected;

namespace CoreNet.Messages;

[Cpp2IlInjected.Token(Token = "0x200039A")]
public struct Server
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40014B6")]
	public string IP;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
	[Cpp2IlInjected.Token(Token = "0x40014B7")]
	public int Port;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40014B8")]
	public string GameName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40014B9")]
	public string ModeName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40014BA")]
	public string MapName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40014BB")]
	public int CurrentPlayers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x40014BC")]
	public int MaxPlayers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40014BD")]
	public bool IsPassworded;

	[Cpp2IlInjected.Token(Token = "0x6001348")]
	[Cpp2IlInjected.Address(RVA = "0x487050", Offset = "0x486050", VA = "0x180487050")]
	public Server(HostedGameInfo info)
	{
	}
}
