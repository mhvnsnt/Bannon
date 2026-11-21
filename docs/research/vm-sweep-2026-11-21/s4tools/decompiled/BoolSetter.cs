using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000134")]
public class BoolSetter : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40004CF")]
	private GameModeOption BoolOption;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40004D0")]
	private BoolUI BoolUI;

	[Cpp2IlInjected.Token(Token = "0x600063B")]
	[Cpp2IlInjected.Address(RVA = "0x6AC7A0", Offset = "0x6AB7A0", VA = "0x1806AC7A0")]
	public void Activate(GameModeOption boolOption, BoolUI boolUI)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600063C")]
	[Cpp2IlInjected.Address(RVA = "0x6AC7B0", Offset = "0x6AB7B0", VA = "0x1806AC7B0")]
	public void Setup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600063D")]
	[Cpp2IlInjected.Address(RVA = "0x6AC9B0", Offset = "0x6AB9B0", VA = "0x1806AC9B0")]
	public void BoolChanged(bool value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600063E")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public BoolSetter()
	{
	}
}
