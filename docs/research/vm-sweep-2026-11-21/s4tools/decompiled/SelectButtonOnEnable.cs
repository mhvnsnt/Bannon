using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x200019D")]
public class SelectButtonOnEnable : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000699")]
	private Button ourButton;

	[Cpp2IlInjected.Token(Token = "0x6000888")]
	[Cpp2IlInjected.Address(RVA = "0x735D20", Offset = "0x734D20", VA = "0x180735D20")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000889")]
	[Cpp2IlInjected.Address(RVA = "0x735D60", Offset = "0x734D60", VA = "0x180735D60")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600088A")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public SelectButtonOnEnable()
	{
	}
}
