using System;
using Cpp2IlInjected;

namespace GB.Gamemodes;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20005CB")]
public struct GameModeNeeds
{
	[Cpp2IlInjected.Token(Token = "0x20005CC")]
	public enum Result
	{
		[Cpp2IlInjected.Token(Token = "0x4001E12")]
		Pass,
		[Cpp2IlInjected.Token(Token = "0x4001E13")]
		Online_Not_Needed,
		[Cpp2IlInjected.Token(Token = "0x4001E14")]
		Over_Player_Count,
		[Cpp2IlInjected.Token(Token = "0x4001E15")]
		Under_Player_Count,
		[Cpp2IlInjected.Token(Token = "0x4001E16")]
		Under_Team_Min_Count
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001E0D")]
	public int minPlayers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
	[Cpp2IlInjected.Token(Token = "0x4001E0E")]
	public int maxPlayers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
	[Cpp2IlInjected.Token(Token = "0x4001E0F")]
	public int minTeams;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC")]
	[Cpp2IlInjected.Token(Token = "0x4001E10")]
	public int maxTeams;

	[Cpp2IlInjected.Token(Token = "0x6002267")]
	[Cpp2IlInjected.Address(RVA = "0x5B05F0", Offset = "0x5AF5F0", VA = "0x1805B05F0")]
	public static string ResultLocMessage(Result result)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002268")]
	[Cpp2IlInjected.Address(RVA = "0x5B0690", Offset = "0x5AF690", VA = "0x1805B0690")]
	public Result CheckValid(int totalBeasts, int totalTeams = 0)
	{
		return default(Result);
	}
}
