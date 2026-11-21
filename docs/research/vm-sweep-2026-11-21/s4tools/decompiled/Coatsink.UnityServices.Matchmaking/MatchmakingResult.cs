using Cpp2IlInjected;
using GB.UnityServices.Matchmaking;

namespace Coatsink.UnityServices.Matchmaking;

[Cpp2IlInjected.Token(Token = "0x200044B")]
public struct MatchmakingResult
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001726")]
	public MatchmakingState State;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
	[Cpp2IlInjected.Token(Token = "0x4001727")]
	public string Message;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001728")]
	public string IpAddress;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001729")]
	public int Port;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400172A")]
	public MatchmakingTicketModel originalTicket;

	[Cpp2IlInjected.Token(Token = "0x60017E8")]
	[Cpp2IlInjected.Address(RVA = "0x4C0910", Offset = "0x4BF910", VA = "0x1804C0910")]
	public MatchmakingResult(MatchmakingState state, string message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017E9")]
	[Cpp2IlInjected.Address(RVA = "0x4C0930", Offset = "0x4BF930", VA = "0x1804C0930")]
	public bool IsSuccess()
	{
		return default(bool);
	}
}
