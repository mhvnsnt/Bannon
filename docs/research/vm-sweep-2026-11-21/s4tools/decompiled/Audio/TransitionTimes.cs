using System;
using Cpp2IlInjected;

namespace Audio;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x2000361")]
public class TransitionTimes
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40013B4")]
	public float musicFadeInTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
	[Cpp2IlInjected.Token(Token = "0x40013B5")]
	public float musicFadeOutTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40013B6")]
	public float pauseFadeTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x40013B7")]
	public float warpDelayTime;

	[Cpp2IlInjected.Token(Token = "0x60011F6")]
	[Cpp2IlInjected.Address(RVA = "0x472B60", Offset = "0x471B60", VA = "0x180472B60")]
	public TransitionTimes()
	{
	}
}
