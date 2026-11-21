using Cpp2IlInjected;

namespace Coatsink.UnityServices.Matchmaking;

[Cpp2IlInjected.Token(Token = "0x200044A")]
public enum MatchmakingState
{
	[Cpp2IlInjected.Token(Token = "0x400171B")]
	None,
	[Cpp2IlInjected.Token(Token = "0x400171C")]
	RequestError,
	[Cpp2IlInjected.Token(Token = "0x400171D")]
	Started,
	[Cpp2IlInjected.Token(Token = "0x400171E")]
	QosFailed,
	[Cpp2IlInjected.Token(Token = "0x400171F")]
	NoPlayersInTicket,
	[Cpp2IlInjected.Token(Token = "0x4001720")]
	AlreadyRunning,
	[Cpp2IlInjected.Token(Token = "0x4001721")]
	TicketCreationError,
	[Cpp2IlInjected.Token(Token = "0x4001722")]
	TicketCancellationError,
	[Cpp2IlInjected.Token(Token = "0x4001723")]
	TicketRetrievalError,
	[Cpp2IlInjected.Token(Token = "0x4001724")]
	MatchAssignmentError,
	[Cpp2IlInjected.Token(Token = "0x4001725")]
	Success
}
