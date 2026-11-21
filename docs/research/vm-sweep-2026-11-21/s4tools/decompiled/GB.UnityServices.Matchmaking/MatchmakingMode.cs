using Cpp2IlInjected;

namespace GB.UnityServices.Matchmaking;

[Cpp2IlInjected.Token(Token = "0x20005BB")]
public enum MatchmakingMode
{
	[Cpp2IlInjected.Token(Token = "0x4001DCA")]
	None,
	[Cpp2IlInjected.Token(Token = "0x4001DCB")]
	Melee,
	[Cpp2IlInjected.Token(Token = "0x4001DCC")]
	Waves,
	[Cpp2IlInjected.Token(Token = "0x4001DCD")]
	GangMelee,
	[Cpp2IlInjected.Token(Token = "0x4001DCE")]
	Football
}
