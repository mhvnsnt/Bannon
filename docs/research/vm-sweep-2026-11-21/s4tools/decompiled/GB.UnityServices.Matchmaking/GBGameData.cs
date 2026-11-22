using System;
using Cpp2IlInjected;

namespace GB.UnityServices.Matchmaking;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20005BE")]
public class GBGameData
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001DD7")]
	public MatchmakingPlatformBucket MatchmakingPlatformBucket;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001DD8")]
	public double Version;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001DD9")]
	public bool PrivateGame;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001DDA")]
	public string MapName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001DDB")]
	public string Gamemode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001DDC")]
	public int NumberOfWins;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4001DDD")]
	public int StageTimeLimit;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001DDE")]
	public uint TotalPlayerCountInclLocal;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4001DDF")]
	public uint TotalPlayerCountExclLocal;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001DE0")]
	public string SessionPassword;

	[Cpp2IlInjected.Token(Token = "0x600223D")]
	[Cpp2IlInjected.Address(RVA = "0x5AE8A0", Offset = "0x5AD8A0", VA = "0x1805AE8A0")]
	public GBGameData()
	{
	}
}
