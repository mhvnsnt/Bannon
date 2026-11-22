using Cpp2IlInjected;
using Femur;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000118")]
public class ActorConnectedObjectUnblocker : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000450")]
	private Actor _actorRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000451")]
	private Joint joinedBody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000452")]
	private Collider myCollider;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000453")]
	private LayerMask testMask;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000454")]
	private float checkTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000455")]
	private float testRadius;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4000456")]
	private bool checkingForForeignObject;

	[Cpp2IlInjected.Token(Token = "0x6000595")]
	[Cpp2IlInjected.Address(RVA = "0x6A1D10", Offset = "0x6A0D10", VA = "0x1806A1D10")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000596")]
	[Cpp2IlInjected.Address(RVA = "0x3C7170", Offset = "0x3C6170", VA = "0x1803C7170")]
	public void SetActorRef(Actor myActor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000597")]
	[Cpp2IlInjected.Address(RVA = "0x6A20C0", Offset = "0x6A10C0", VA = "0x1806A20C0")]
	private void TestForForeignSeperator()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000598")]
	[Cpp2IlInjected.Address(RVA = "0x6A23C0", Offset = "0x6A13C0", VA = "0x1806A23C0")]
	private void OnCollisionStay(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000599")]
	[Cpp2IlInjected.Address(RVA = "0x6A2440", Offset = "0x6A1440", VA = "0x1806A2440")]
	private void OnDrawGizmosSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600059A")]
	[Cpp2IlInjected.Address(RVA = "0x6A28F0", Offset = "0x6A18F0", VA = "0x1806A28F0")]
	public ActorConnectedObjectUnblocker()
	{
	}
}
