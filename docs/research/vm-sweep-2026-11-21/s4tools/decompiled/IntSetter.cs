using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000137")]
public class IntSetter : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40004DA")]
	private GameModeOption IntOption;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40004DB")]
	private IntUI IntUI;

	[Cpp2IlInjected.Token(Token = "0x6000653")]
	[Cpp2IlInjected.Address(RVA = "0x6ACFE0", Offset = "0x6ABFE0", VA = "0x1806ACFE0")]
	public void Activate(GameModeOption intOption, IntUI intUI)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000654")]
	[Cpp2IlInjected.Address(RVA = "0x6ACFF0", Offset = "0x6ABFF0", VA = "0x1806ACFF0")]
	public void Setup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000655")]
	[Cpp2IlInjected.Address(RVA = "0x6AD220", Offset = "0x6AC220", VA = "0x1806AD220")]
	public void IntChanged(int intValue)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000656")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public IntSetter()
	{
	}
}
