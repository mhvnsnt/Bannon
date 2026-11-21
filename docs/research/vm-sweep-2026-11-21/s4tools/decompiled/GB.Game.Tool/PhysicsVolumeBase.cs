using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Tool;

[Cpp2IlInjected.Token(Token = "0x200064A")]
public class PhysicsVolumeBase : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40020DE")]
	[Header("General")]
	public PhysicsVolumeOverlap overlapType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x40020DF")]
	public LayerMask TestMask;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40020E0")]
	[Header("Sphere")]
	public float SphereRadius;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x40020E1")]
	[Header("Box")]
	public Vector3 Extents;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40020E2")]
	[Header("Capsule")]
	public Vector3 point1;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x40020E3")]
	public Vector3 point2;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40020E4")]
	public float CapsuleRadius;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40020E5")]
	protected Rigidbody[] rigidbodies;

	[Cpp2IlInjected.Token(Token = "0x6002651")]
	[Cpp2IlInjected.Address(RVA = "0x5FD5E0", Offset = "0x5FC5E0", VA = "0x1805FD5E0", Slot = "4")]
	public virtual int CastArea()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002652")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
	public virtual void TriggerEffect()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002653")]
	[Cpp2IlInjected.Address(RVA = "0x5FDC50", Offset = "0x5FCC50", VA = "0x1805FDC50")]
	private void OnDrawGizmosSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002654")]
	[Cpp2IlInjected.Address(RVA = "0x5FA450", Offset = "0x5F9450", VA = "0x1805FA450")]
	public PhysicsVolumeBase()
	{
	}
}
