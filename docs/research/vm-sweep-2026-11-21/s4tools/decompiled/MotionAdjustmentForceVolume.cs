using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000249")]
public class MotionAdjustmentForceVolume : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000B65")]
	public float modifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000B66")]
	private Rigidbody thisRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000B67")]
	private Vector3 currentVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000B68")]
	private Vector3 lastPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000B69")]
	private List<Rigidbody> rbsInTrigger;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000B6A")]
	private GameObject lastPosTracker;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000B6B")]
	private bool run;

	[Cpp2IlInjected.Token(Token = "0x6000BE5")]
	[Cpp2IlInjected.Address(RVA = "0x7913D0", Offset = "0x7903D0", VA = "0x1807913D0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BE6")]
	[Cpp2IlInjected.Address(RVA = "0x791500", Offset = "0x790500", VA = "0x180791500")]
	private void RunThis()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BE7")]
	[Cpp2IlInjected.Address(RVA = "0x7915A0", Offset = "0x7905A0", VA = "0x1807915A0")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BE8")]
	[Cpp2IlInjected.Address(RVA = "0x791D90", Offset = "0x790D90", VA = "0x180791D90")]
	private void OnTriggerEnter(Collider collider)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BE9")]
	[Cpp2IlInjected.Address(RVA = "0x792000", Offset = "0x791000", VA = "0x180792000")]
	private void OnTriggerExit(Collider collider)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BEA")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public MotionAdjustmentForceVolume()
	{
	}
}
