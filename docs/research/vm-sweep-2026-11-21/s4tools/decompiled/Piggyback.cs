using Cpp2IlInjected;
using Femur;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200022B")]
public class Piggyback : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000A9D")]
	public bool hasUser;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000A9E")]
	public Rigidbody back;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000A9F")]
	public Transform[] actorProxyParts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000AA0")]
	public float resetDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000AA1")]
	private Actor actor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000AA2")]
	private ConfigurableJoint hipJoint;

	[Cpp2IlInjected.Token(Token = "0x6000B36")]
	[Cpp2IlInjected.Address(RVA = "0x7801B0", Offset = "0x77F1B0", VA = "0x1807801B0")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B37")]
	[Cpp2IlInjected.Address(RVA = "0x7802F0", Offset = "0x77F2F0", VA = "0x1807802F0")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B38")]
	[Cpp2IlInjected.Address(RVA = "0x77A080", Offset = "0x779080", VA = "0x18077A080")]
	public void MoveActorPart(Transform actorPart, Transform actorProxyPart)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B39")]
	[Cpp2IlInjected.Address(RVA = "0x780410", Offset = "0x77F410", VA = "0x180780410")]
	public void AttachToSeat(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B3A")]
	[Cpp2IlInjected.Address(RVA = "0x7809A0", Offset = "0x77F9A0", VA = "0x1807809A0")]
	public void RemoveFromSeat()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B3B")]
	[Cpp2IlInjected.Address(RVA = "0x60DD70", Offset = "0x60CD70", VA = "0x18060DD70")]
	private void ResetSeat()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B3C")]
	[Cpp2IlInjected.Address(RVA = "0x780A50", Offset = "0x77FA50", VA = "0x180780A50")]
	private void MakeWeak()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B3D")]
	[Cpp2IlInjected.Address(RVA = "0x780BA0", Offset = "0x77FBA0", VA = "0x180780BA0")]
	private void OnJointBreak()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B3E")]
	[Cpp2IlInjected.Address(RVA = "0x780BB0", Offset = "0x77FBB0", VA = "0x180780BB0")]
	private void OnTriggerEnter(Collider otherCollider)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B3F")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public Piggyback()
	{
	}
}
