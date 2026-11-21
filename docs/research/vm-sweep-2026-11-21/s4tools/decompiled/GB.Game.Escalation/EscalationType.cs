using Cpp2IlInjected;

namespace GB.Game.Escalation;

[Cpp2IlInjected.Token(Token = "0x200065B")]
public enum EscalationType
{
	[Cpp2IlInjected.Token(Token = "0x400210D")]
	Minor,
	[Cpp2IlInjected.Token(Token = "0x400210E")]
	Major,
	[Cpp2IlInjected.Token(Token = "0x400210F")]
	Final
}
