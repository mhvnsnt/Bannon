using System.Collections.Generic;
using CS.CorePlatform;
using Cpp2IlInjected;
using GB.Gamemodes;

namespace GB.UnityServices.Matchmaking;

[Cpp2IlInjected.Token(Token = "0x20005C0")]
public static class MatchmakingUtils
{
	[Cpp2IlInjected.Token(Token = "0x20005C1")]
	public enum MatchmakingPool
	{
		[Cpp2IlInjected.Token(Token = "0x4001DF0")]
		None = 0,
		[Cpp2IlInjected.Token(Token = "0x4001DF1")]
		LocalisationB = 1,
		[Cpp2IlInjected.Token(Token = "0x4001DF2")]
		ProductionA = 2,
		[Cpp2IlInjected.Token(Token = "0x4001DF3")]
		ProductionB = 3,
		[Cpp2IlInjected.Token(Token = "0x4001DF4")]
		ProductionC = 6,
		[Cpp2IlInjected.Token(Token = "0x4001DF5")]
		DevelopmentA = 4,
		[Cpp2IlInjected.Token(Token = "0x4001DF6")]
		DevelopmentB = 5
	}

	[Cpp2IlInjected.Token(Token = "0x4001DE3")]
	private const string logPrefix = "[MatchmakingUtils]";

	[Cpp2IlInjected.Token(Token = "0x4001DE4")]
	public const string PlatformKey = "platform";

	[Cpp2IlInjected.Token(Token = "0x4001DE5")]
	public const string VersionKey = "version";

	[Cpp2IlInjected.Token(Token = "0x4001DE6")]
	public const string PrivateKey = "private";

	[Cpp2IlInjected.Token(Token = "0x4001DE7")]
	public const string GamemodeKey = "gamemode";

	[Cpp2IlInjected.Token(Token = "0x4001DE8")]
	public const string MatchmakingModeKey = "matchmakingmode";

	[Cpp2IlInjected.Token(Token = "0x4001DE9")]
	public const string MapKey = "map";

	[Cpp2IlInjected.Token(Token = "0x4001DEA")]
	public const string LobbyBeastCount = "lobbybeastcount";

	[Cpp2IlInjected.Token(Token = "0x4001DEB")]
	public const string HostBeastCount = "hostbeastcount";

	[Cpp2IlInjected.Token(Token = "0x4001DEC")]
	public const string EncryptionKey = "encryptionkey";

	[Cpp2IlInjected.Token(Token = "0x4001DED")]
	public const string DataKey = "data";

	[Cpp2IlInjected.Token(Token = "0x4001DEE")]
	public const string PlayersKey = "players";

	[Cpp2IlInjected.Token(Token = "0x6002243")]
	[Cpp2IlInjected.Address(RVA = "0x5AE970", Offset = "0x5AD970", VA = "0x1805AE970")]
	public static MatchmakingPlatformBucket GetMatchmakingPlatformBucket(PlatformKeys platformKey)
	{
		return default(MatchmakingPlatformBucket);
	}

	[Cpp2IlInjected.Token(Token = "0x6002244")]
	[Cpp2IlInjected.Address(RVA = "0x5AEA70", Offset = "0x5ADA70", VA = "0x1805AEA70")]
	public static MatchmakingMode GetMatchmakingMode(GameModeEnum gameMode)
	{
		return default(MatchmakingMode);
	}

	[Cpp2IlInjected.Token(Token = "0x6002245")]
	[Cpp2IlInjected.Address(RVA = "0x5AEBB0", Offset = "0x5ADBB0", VA = "0x1805AEBB0")]
	public static HashSet<string> CombineUniqueMatchmakerPlayerIds(MatchmakingTicketModel ticket)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002246")]
	[Cpp2IlInjected.Address(RVA = "0x5AEDE0", Offset = "0x5ADDE0", VA = "0x1805AEDE0")]
	public static uint GetTotalPlayerCountExclLocal(MatchmakingTicketModel ticket)
	{
		return default(uint);
	}

	[Cpp2IlInjected.Token(Token = "0x6002247")]
	[Cpp2IlInjected.Address(RVA = "0x5AEEF0", Offset = "0x5ADEF0", VA = "0x1805AEEF0")]
	public static uint GetTotalPlayerCountInclLocal(MatchmakingTicketModel ticket)
	{
		return default(uint);
	}
}
