using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI.CoinScreen;

[Cpp2IlInjected.Token(Token = "0x2000710")]
public class ScoreSimplifier
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40023F0")]
	public Color[] balloonColours;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40023F1")]
	public int score;

	[Cpp2IlInjected.Token(Token = "0x6002B06")]
	[Cpp2IlInjected.Address(RVA = "0x64A090", Offset = "0x649090", VA = "0x18064A090")]
	public ScoreSimplifier(Color[] colors, int score)
	{
	}
}
