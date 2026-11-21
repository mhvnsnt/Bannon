using Cpp2IlInjected;
using UnityEngine;

namespace Femur;

[Cpp2IlInjected.Token(Token = "0x200033E")]
public class BodyPart
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400121C")]
	public Transform PartTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400121D")]
	public Rigidbody PartRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400121E")]
	public Collider PartCollider;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400121F")]
	public InteractableObjectData PartInteractable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001220")]
	public CollisionHandeler PartCollisionHandeler;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001221")]
	public Renderer PartRenderer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001222")]
	public SimpleBuoyancy PartBuoyancy;

	[Cpp2IlInjected.Token(Token = "0x60010F1")]
	[Cpp2IlInjected.Address(RVA = "0x433EE0", Offset = "0x432EE0", VA = "0x180433EE0")]
	public BodyPart(string transformName, Transform parent)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010F2")]
	[Cpp2IlInjected.Address(RVA = "0x434120", Offset = "0x433120", VA = "0x180434120")]
	public BodyPart(Transform transform, Transform parent)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010F3")]
	[Cpp2IlInjected.Address(RVA = "0x434130", Offset = "0x433130", VA = "0x180434130")]
	public void UnregisterCallbacks()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010F4")]
	[Cpp2IlInjected.Address(RVA = "0x434290", Offset = "0x433290", VA = "0x180434290")]
	public void ToggleRenderer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010F5")]
	[Cpp2IlInjected.Address(RVA = "0x434420", Offset = "0x433420", VA = "0x180434420")]
	private void Setup(Transform transform, Transform parent)
	{
	}
}
