using Cpp2IlInjected;

namespace GB.UI.Beasts;

[Cpp2IlInjected.Token(Token = "0x20006FE")]
public class BeastUtils
{
	[Cpp2IlInjected.Token(Token = "0x20006FF")]
	public enum PlayerState
	{
		[Cpp2IlInjected.Token(Token = "0x400238B")]
		InActive,
		[Cpp2IlInjected.Token(Token = "0x400238C")]
		Designing,
		[Cpp2IlInjected.Token(Token = "0x400238D")]
		Ready
	}

	[Cpp2IlInjected.Token(Token = "0x4002386")]
	public const int PlayerID_None = -1;

	[Cpp2IlInjected.Token(Token = "0x4002387")]
	public const int PlayerID_Local = 0;

	[Cpp2IlInjected.Token(Token = "0x4002388")]
	public const int PlayerID_Lobby = 16;

	[Cpp2IlInjected.Token(Token = "0x4002389")]
	public const int PlayerID_AI = 256;

	[Cpp2IlInjected.Token(Token = "0x6002A67")]
	[Cpp2IlInjected.Address(RVA = "0x63EC10", Offset = "0x63DC10", VA = "0x18063EC10")]
	public static bool PlayerIDNone(int playerID)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A68")]
	[Cpp2IlInjected.Address(RVA = "0x63EC20", Offset = "0x63DC20", VA = "0x18063EC20")]
	public static bool PlayerIDLocal(int playerID)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A69")]
	[Cpp2IlInjected.Address(RVA = "0x63EC30", Offset = "0x63DC30", VA = "0x18063EC30")]
	public static bool PlayerIDLobby(int playerID)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A6A")]
	[Cpp2IlInjected.Address(RVA = "0x63EC50", Offset = "0x63DC50", VA = "0x18063EC50")]
	public static bool PlayerIDAI(int playerID)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A6B")]
	[Cpp2IlInjected.Address(RVA = "0x63EC60", Offset = "0x63DC60", VA = "0x18063EC60")]
	public static int PlayerToController(int playerID)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A6C")]
	[Cpp2IlInjected.Address(RVA = "0x63ECA0", Offset = "0x63DCA0", VA = "0x18063ECA0")]
	public static int TeamLoop(int team, int max)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A6D")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public BeastUtils()
	{
	}
}
