using Cpp2IlInjected;

namespace GB.UI.CoinScreen;

[Cpp2IlInjected.Token(Token = "0x200070E")]
public enum BalloonState
{
	[Cpp2IlInjected.Token(Token = "0x40023D8")]
	Empty,
	[Cpp2IlInjected.Token(Token = "0x40023D9")]
	Static,
	[Cpp2IlInjected.Token(Token = "0x40023DA")]
	Inflating,
	[Cpp2IlInjected.Token(Token = "0x40023DB")]
	Popping,
	[Cpp2IlInjected.Token(Token = "0x40023DC")]
	Beast
}
