using Cpp2IlInjected;
using Unity.Services.Matchmaker.Models;

namespace GB.UnityServices.Matchmaking;

[Cpp2IlInjected.Token(Token = "0x20005B9")]
public static class MatchmakingServerUtils
{
	[Cpp2IlInjected.Token(Token = "0x4001DC1")]
	private const string logPrefix = "[MatchmakingServerUtils]";

	[Cpp2IlInjected.Token(Token = "0x6002229")]
	[Cpp2IlInjected.Address(RVA = "0x5AD9A0", Offset = "0x5AC9A0", VA = "0x1805AD9A0")]
	public static MatchmakingTicketModel GetMatchmakingTicketsForResult(MatchmakingResults result)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600222A")]
	[Cpp2IlInjected.Address(RVA = "0x5ADF70", Offset = "0x5ACF70", VA = "0x1805ADF70")]
	public static void PrintMMTicket(MatchmakingTicketModel ticket)
	{
	}
}
