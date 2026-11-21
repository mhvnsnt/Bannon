using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x20001EE")]
public class MultiGraphic : Graphic
{
	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x400085C")]
	[SerializeField]
	public Graphic[] targets;

	[Cpp2IlInjected.Token(Token = "0x6000A01")]
	[Cpp2IlInjected.Address(RVA = "0x7583E0", Offset = "0x7573E0", VA = "0x1807583E0", Slot = "47")]
	public override void CrossFadeColor(Color targetColor, float duration, bool ignoreTimeScale, bool useAlpha)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A02")]
	[Cpp2IlInjected.Address(RVA = "0x7584C0", Offset = "0x7574C0", VA = "0x1807584C0")]
	public MultiGraphic()
	{
	}
}
