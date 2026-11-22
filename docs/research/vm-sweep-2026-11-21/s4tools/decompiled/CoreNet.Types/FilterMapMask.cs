using System;
using Cpp2IlInjected;

namespace CoreNet.Types;

[Cpp2IlInjected.Token(Token = "0x200038B")]
[Flags]
public enum FilterMapMask
{
	[Cpp2IlInjected.Token(Token = "0x400146D")]
	NONE = 0,
	[Cpp2IlInjected.Token(Token = "0x400146E")]
	Billboard = 1,
	[Cpp2IlInjected.Token(Token = "0x400146F")]
	Blimp = 2,
	[Cpp2IlInjected.Token(Token = "0x4001470")]
	Buoy = 4,
	[Cpp2IlInjected.Token(Token = "0x4001471")]
	Chute = 8,
	[Cpp2IlInjected.Token(Token = "0x4001472")]
	Containers = 0x10,
	[Cpp2IlInjected.Token(Token = "0x4001473")]
	Elevators = 0x20,
	[Cpp2IlInjected.Token(Token = "0x4001474")]
	Fans = 0x40,
	[Cpp2IlInjected.Token(Token = "0x4001475")]
	Girder = 0x80,
	[Cpp2IlInjected.Token(Token = "0x4001476")]
	Gondola = 0x100,
	[Cpp2IlInjected.Token(Token = "0x4001477")]
	Grind = 0x200,
	[Cpp2IlInjected.Token(Token = "0x4001478")]
	Incinerator = 0x400,
	[Cpp2IlInjected.Token(Token = "0x4001479")]
	Ring = 0x800,
	[Cpp2IlInjected.Token(Token = "0x400147A")]
	Subway = 0x1000,
	[Cpp2IlInjected.Token(Token = "0x400147B")]
	Towers = 0x2000,
	[Cpp2IlInjected.Token(Token = "0x400147C")]
	Trucks = 0x4000,
	[Cpp2IlInjected.Token(Token = "0x400147D")]
	Wheel = 0x8000,
	[Cpp2IlInjected.Token(Token = "0x400147E")]
	ALL = 0xFFFF
}
