using System;
using Cpp2IlInjected;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20000AB")]
public enum BezierControlPointMode
{
	[Cpp2IlInjected.Token(Token = "0x4000232")]
	Free,
	[Cpp2IlInjected.Token(Token = "0x4000233")]
	Aligned,
	[Cpp2IlInjected.Token(Token = "0x4000234")]
	Mirrored
}
