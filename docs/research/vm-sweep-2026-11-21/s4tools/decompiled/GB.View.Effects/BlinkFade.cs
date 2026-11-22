using Cpp2IlInjected;

namespace GB.View.Effects;

[Cpp2IlInjected.Token(Token = "0x200076A")]
public class BlinkFade : Fade
{
	[Cpp2IlInjected.Token(Token = "0x6002D4A")]
	[Cpp2IlInjected.Address(RVA = "0x67B390", Offset = "0x67A390", VA = "0x18067B390", Slot = "5")]
	protected override string GetEffectKey()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002D4B")]
	[Cpp2IlInjected.Address(RVA = "0x67B3C0", Offset = "0x67A3C0", VA = "0x18067B3C0")]
	public BlinkFade()
	{
	}
}
