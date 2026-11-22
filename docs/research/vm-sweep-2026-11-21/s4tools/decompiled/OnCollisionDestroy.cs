using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200019E")]
public class OnCollisionDestroy : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400069A")]
	public bool destroyRoot;

	[Cpp2IlInjected.Token(Token = "0x600088B")]
	[Cpp2IlInjected.Address(RVA = "0x735F40", Offset = "0x734F40", VA = "0x180735F40")]
	private void OnCollisionEnter(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600088C")]
	[Cpp2IlInjected.Address(RVA = "0x3D2F10", Offset = "0x3D1F10", VA = "0x1803D2F10")]
	public OnCollisionDestroy()
	{
	}
}
