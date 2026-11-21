using Cpp2IlInjected;
using UnityEngine;

namespace Femur;

[Cpp2IlInjected.Token(Token = "0x2000341")]
public class GrabCollisionHandler : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001242")]
	private Transform thisTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001243")]
	private Actor actor;

	[Cpp2IlInjected.Token(Token = "0x6001104")]
	[Cpp2IlInjected.Address(RVA = "0x456900", Offset = "0x455900", VA = "0x180456900")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001105")]
	[Cpp2IlInjected.Address(RVA = "0x4569E0", Offset = "0x4559E0", VA = "0x1804569E0")]
	private void OnCollisionStay(Collision other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001106")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GrabCollisionHandler()
	{
	}
}
