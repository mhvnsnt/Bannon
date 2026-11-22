using Cpp2IlInjected;

namespace GB.View.Effects;

[Cpp2IlInjected.Token(Token = "0x2000772")]
public class PeripheralFade : Fade
{
	[Cpp2IlInjected.Token(Token = "0x6002D6A")]
	[Cpp2IlInjected.Address(RVA = "0x67D110", Offset = "0x67C110", VA = "0x18067D110", Slot = "5")]
	protected override string GetEffectKey()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002D6B")]
	[Cpp2IlInjected.Address(RVA = "0x67B3C0", Offset = "0x67A3C0", VA = "0x18067B3C0")]
	public PeripheralFade()
	{
	}
}
