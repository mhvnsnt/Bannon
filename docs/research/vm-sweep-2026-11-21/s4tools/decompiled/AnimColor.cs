using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200007A")]
public class AnimColor : AnimValue<Color>
{
	[Cpp2IlInjected.Token(Token = "0x600025C")]
	[Cpp2IlInjected.Address(RVA = "0x3DEAA0", Offset = "0x3DDAA0", VA = "0x1803DEAA0", Slot = "4")]
	public override Color Update(float step)
	{
		return default(Color);
	}

	[Cpp2IlInjected.Token(Token = "0x600025D")]
	[Cpp2IlInjected.Address(RVA = "0x3DEBB0", Offset = "0x3DDBB0", VA = "0x1803DEBB0")]
	public AnimColor()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600025E")]
	[Cpp2IlInjected.Address(RVA = "0x3DEC10", Offset = "0x3DDC10", VA = "0x1803DEC10")]
	public AnimColor(Color color)
	{
	}
}
