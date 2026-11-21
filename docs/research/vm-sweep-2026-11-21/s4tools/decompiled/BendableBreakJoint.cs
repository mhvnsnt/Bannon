using CoreNet.StateSync.Triggers;
using Cpp2IlInjected;
using GB.Networking.StateSync.Syncs;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000267")]
public class BendableBreakJoint : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000C65")]
	public Rigidbody targetRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000C66")]
	public float minBreakForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000C67")]
	public float maxBreakForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000C68")]
	public float recreateDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000C69")]
	private GameObject thisGameObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000C6A")]
	private float breakForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000C6B")]
	private BreakableJointSync _cachedSync;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000C6C")]
	private BendableJointSyncTrigger _cachedTrigger;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000C6D")]
	private FixedJoint _cachedjoint;

	[Cpp2IlInjected.Token(Token = "0x6000C8C")]
	[Cpp2IlInjected.Address(RVA = "0x7A6C10", Offset = "0x7A5C10", VA = "0x1807A6C10")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C8D")]
	[Cpp2IlInjected.Address(RVA = "0x7A6E40", Offset = "0x7A5E40", VA = "0x1807A6E40")]
	private void OnJointBreak()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C8E")]
	[Cpp2IlInjected.Address(RVA = "0x7A6EF0", Offset = "0x7A5EF0", VA = "0x1807A6EF0")]
	private void RecreateJoint()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C8F")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public BendableBreakJoint()
	{
	}
}
