using System;
using Cpp2IlInjected;

namespace SynchronizerData;

[Cpp2IlInjected.Token(Token = "0x2000311")]
[Flags]
public enum BeatType
{
	[Cpp2IlInjected.Token(Token = "0x40010E9")]
	None = 0,
	[Cpp2IlInjected.Token(Token = "0x40010EA")]
	OffBeat = 1,
	[Cpp2IlInjected.Token(Token = "0x40010EB")]
	OnBeat = 2,
	[Cpp2IlInjected.Token(Token = "0x40010EC")]
	UpBeat = 4,
	[Cpp2IlInjected.Token(Token = "0x40010ED")]
	DownBeat = 8
}
