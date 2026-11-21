using System.Runtime.InteropServices;
using Cpp2IlInjected;

namespace SynchronizerData;

[StructLayout(0, Size = 1)]
[Cpp2IlInjected.Token(Token = "0x2000312")]
public struct BeatDecimalValues
{
	[Cpp2IlInjected.Token(Token = "0x40010EE")]
	private static float dottedBeatModifier;

	[Cpp2IlInjected.Token(Token = "0x40010EF")]
	public static float[] values;
}
