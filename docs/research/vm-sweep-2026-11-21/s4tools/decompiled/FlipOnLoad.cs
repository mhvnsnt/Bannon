using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000285")]
public class FlipOnLoad : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000D2E")]
	public Vector3[] orientation;

	[Cpp2IlInjected.Token(Token = "0x6000D28")]
	[Cpp2IlInjected.Address(RVA = "0x7B1BF0", Offset = "0x7B0BF0", VA = "0x1807B1BF0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D29")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public FlipOnLoad()
	{
	}
}
