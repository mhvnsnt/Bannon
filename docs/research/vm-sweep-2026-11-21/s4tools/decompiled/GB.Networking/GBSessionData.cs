using System.Collections.Generic;
using Cpp2IlInjected;
using GB.UnityServices.Matchmaking;

namespace GB.Networking;

[Cpp2IlInjected.Token(Token = "0x2000822")]
public class GBSessionData
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4002933")]
	public HashSet<string> MatchmakerPlayerIds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002934")]
	public MatchmakingTicketModel MatchmakerTicket;

	[Cpp2IlInjected.Token(Token = "0x60031E6")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public GBSessionData()
	{
	}
}
