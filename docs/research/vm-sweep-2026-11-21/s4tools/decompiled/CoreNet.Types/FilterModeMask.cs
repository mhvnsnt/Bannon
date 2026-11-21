using System;
using Cpp2IlInjected;

namespace CoreNet.Types;

[Cpp2IlInjected.Token(Token = "0x200038C")]
[Flags]
public enum FilterModeMask
{
	[Cpp2IlInjected.Token(Token = "0x4001480")]
	NONE = 0,
	[Cpp2IlInjected.Token(Token = "0x4001481")]
	Survival = 1,
	[Cpp2IlInjected.Token(Token = "0x4001482")]
	CaptureTheFlag = 2,
	[Cpp2IlInjected.Token(Token = "0x4001483")]
	KingOfTheHill = 4,
	[Cpp2IlInjected.Token(Token = "0x4001484")]
	ALL = 7
}
