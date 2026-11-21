using System;
using System.Collections.Generic;
using Cpp2IlInjected;

namespace GB.Gamemodes;

[Cpp2IlInjected.Token(Token = "0x20005C7")]
public static class GameModeHelpers
{
	[Cpp2IlInjected.Token(Token = "0x4001E06")]
	private static List<GameModeEnum> gameModeOrder;

	[Cpp2IlInjected.Token(Token = "0x6002256")]
	[Cpp2IlInjected.Address(RVA = "0x5AF410", Offset = "0x5AE410", VA = "0x1805AF410")]
	public static GameModeEnum Next(this GameModeEnum current)
	{
		return default(GameModeEnum);
	}

	[Cpp2IlInjected.Token(Token = "0x6002257")]
	[Cpp2IlInjected.Address(RVA = "0x5AF540", Offset = "0x5AE540", VA = "0x1805AF540")]
	public static GameModeEnum Previous(this GameModeEnum current)
	{
		return default(GameModeEnum);
	}

	[Cpp2IlInjected.Token(Token = "0x6002258")]
	[Cpp2IlInjected.Address(RVA = "0x5AF680", Offset = "0x5AE680", VA = "0x1805AF680")]
	public static int GetPublicMatchWinCountForGamemode(this GameModeEnum current)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002259")]
	[Cpp2IlInjected.Address(RVA = "0x5AF6C0", Offset = "0x5AE6C0", VA = "0x1805AF6C0")]
	public static int GetPublicMatchStageTimeForGamemode(this GameModeEnum current)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600225A")]
	[Cpp2IlInjected.Address(RVA = "0x5AF6E0", Offset = "0x5AE6E0", VA = "0x1805AF6E0")]
	public static bool[] DeflagModeEnum(GameModeEnum num)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600225B")]
	[Cpp2IlInjected.Address(RVA = "0x5AF8D0", Offset = "0x5AE8D0", VA = "0x1805AF8D0")]
	public static GameModeEnum ReflagModeEnum(bool[] values)
	{
		return default(GameModeEnum);
	}

	[Cpp2IlInjected.Token(Token = "0x600225C")]
	[Cpp2IlInjected.Address(RVA = "0x5AF980", Offset = "0x5AE980", VA = "0x1805AF980")]
	public static string GetDescription(this Enum value)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600225D")]
	[Cpp2IlInjected.Address(RVA = "0x5AFB70", Offset = "0x5AEB70", VA = "0x1805AFB70")]
	public static string GetGameModeID(this GameModeEnum value)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600225E")]
	[Cpp2IlInjected.Address(RVA = "0x5AFC90", Offset = "0x5AEC90", VA = "0x1805AFC90")]
	public static GameModeEnum GamemodeIDToEnum(string ID)
	{
		return default(GameModeEnum);
	}
}
