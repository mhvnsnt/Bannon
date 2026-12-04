using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000109")]
public class RopeAnchor : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200010A")]
	public enum SearchMethod
	{
		[Cpp2IlInjected.Token(Token = "0x4000405")]
		THIS,
		[Cpp2IlInjected.Token(Token = "0x4000406")]
		UP,
		[Cpp2IlInjected.Token(Token = "0x4000407")]
		DOWN
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000403")]
	public SearchMethod RigidbodySearchMethod;

	[Cpp2IlInjected.Token(Token = "0x600055B")]
	[Cpp2IlInjected.Address(RVA = "0x54D7C0", Offset = "0x54C7C0", VA = "0x18054D7C0")]
	public Rigidbody GetRigidbody()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600055C")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public RopeAnchor()
	{
	}
}
