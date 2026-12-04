using System.Collections.Generic;
using System.Runtime.InteropServices;
using Coatsink.UnityServices.Matchmaking;
using Cpp2IlInjected;
using GB.UnityServices.Matchmaking;
using Unity.Services.Matchmaker;

namespace GB.Matchmaker.Client.Utils;

[Cpp2IlInjected.Token(Token = "0x20005B5")]
public static class MatchmakingClientUtils
{
	[Cpp2IlInjected.Token(Token = "0x4001DAF")]
	private const string logPrefix = "[MatchmakingClientUtils]";

	[Cpp2IlInjected.Token(Token = "0x6002215")]
	[Cpp2IlInjected.Address(RVA = "0x5AB6D0", Offset = "0x5AA6D0", VA = "0x1805AB6D0")]
	public static bool SetTicketRequestProperties(List<MMPlayer> players, CreateTicketOptions ticketOptions, MatchmakingTicketModel ticketModel, [Out] string error)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002216")]
	[Cpp2IlInjected.Address(RVA = "0x5ABC20", Offset = "0x5AAC20", VA = "0x1805ABC20")]
	private static bool SetTicketData(Dictionary<string, object> attributes, string key, object value, bool ConvertObjToJson = false)
	{
		return default(bool);
	}
}
