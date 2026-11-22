using Cpp2IlInjected;

namespace Coatsink.UnityServices.Authentication;

[Cpp2IlInjected.Token(Token = "0x200044F")]
public enum AuthState
{
	[Cpp2IlInjected.Token(Token = "0x400173C")]
	NotAuthenticated,
	[Cpp2IlInjected.Token(Token = "0x400173D")]
	Authenticating,
	[Cpp2IlInjected.Token(Token = "0x400173E")]
	Authenticated,
	[Cpp2IlInjected.Token(Token = "0x400173F")]
	Error,
	[Cpp2IlInjected.Token(Token = "0x4001740")]
	TimedOut
}
