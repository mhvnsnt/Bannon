using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200004C")]
public class DoNotDisable : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x600018A")]
	[Cpp2IlInjected.Address(RVA = "0x3D30A0", Offset = "0x3D20A0", VA = "0x1803D30A0")]
	public void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600018B")]
	[Cpp2IlInjected.Address(RVA = "0x3D30F0", Offset = "0x3D20F0", VA = "0x1803D30F0")]
	private void ReActivate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600018C")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public DoNotDisable()
	{
	}
}
