using Cpp2IlInjected;
using UnityEngine;

namespace Femur;

[Cpp2IlInjected.Token(Token = "0x2000342")]
public class GroundCollisionHandler : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001244")]
	private CollisionHandeler collisionHandler;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001245")]
	private LayerMask actorLayer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001246")]
	private Transform thisTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001247")]
	private Transform localTransform;

	[Cpp2IlInjected.Token(Token = "0x6001107")]
	[Cpp2IlInjected.Address(RVA = "0x456DB0", Offset = "0x455DB0", VA = "0x180456DB0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001108")]
	[Cpp2IlInjected.Address(RVA = "0x457050", Offset = "0x456050", VA = "0x180457050")]
	private void OnCollisionStay(Collision other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001109")]
	[Cpp2IlInjected.Address(RVA = "0x457390", Offset = "0x456390", VA = "0x180457390")]
	private void OnCollisionExit(Collision other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600110A")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GroundCollisionHandler()
	{
	}
}
