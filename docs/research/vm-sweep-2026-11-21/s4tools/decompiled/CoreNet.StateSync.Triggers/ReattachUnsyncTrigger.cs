using System.Collections.Generic;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace CoreNet.StateSync.Triggers;

[Cpp2IlInjected.Token(Token = "0x2000414")]
public class ReattachUnsyncTrigger : BaseSyncTrigger
{
	[Cpp2IlInjected.Token(Token = "0x4001608")]
	private const float HAT_RETACH_DELAY = 1f;

	[Cpp2IlInjected.Token(Token = "0x4001609")]
	private const float TRIGGER_RECHECK_TIME = 0.1f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400160A")]
	[SerializeField]
	private Collider reattachTrigger;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400160B")]
	[SerializeField]
	private BodyEnum listenBodyPart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x400160C")]
	[SerializeField]
	private float anglePitchTolerance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400160D")]
	[SerializeField]
	private float angleYawTolerance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x400160E")]
	[SerializeField]
	private float angleRollTolerance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400160F")]
	[SerializeField]
	[Tooltip("If a hat is not correctly oriented by default, set it's local forward here")]
	private Vector3 hatLocalForward;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4001610")]
	[Tooltip("if a hat is not correcly oriented by default, set it's local up here")]
	[SerializeField]
	private Vector3 hatLocalUp;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001611")]
	[SerializeField]
	[Tooltip("How far this hat should snap down after being re-attached. Usually the distance between the bottom of the trigger area, and the top of the wearable hat area")]
	private float reparentDownshift;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x4001612")]
	private float detachTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001613")]
	private float lastUpdateTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001614")]
	private Rigidbody selfRB;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001615")]
	private JointCache[] cachedJoints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001616")]
	private List<Actor> beastsInArea;

	[Cpp2IlInjected.Token(Token = "0x6001611")]
	[Cpp2IlInjected.Address(RVA = "0x4A44C0", Offset = "0x4A34C0", VA = "0x1804A44C0")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001612")]
	[Cpp2IlInjected.Address(RVA = "0x4A4C60", Offset = "0x4A3C60", VA = "0x1804A4C60")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001613")]
	[Cpp2IlInjected.Address(RVA = "0x4A4DC0", Offset = "0x4A3DC0", VA = "0x1804A4DC0", Slot = "4")]
	public override void OverrideSync(bool state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001614")]
	[Cpp2IlInjected.Address(RVA = "0x4A4E20", Offset = "0x4A3E20", VA = "0x1804A4E20")]
	private void OnBeastEnter(Actor beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001615")]
	[Cpp2IlInjected.Address(RVA = "0x4A4F20", Offset = "0x4A3F20", VA = "0x1804A4F20")]
	private void OnBeastExit(Actor beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001616")]
	[Cpp2IlInjected.Address(RVA = "0x4A4FC0", Offset = "0x4A3FC0", VA = "0x1804A4FC0")]
	private void OnJointBreak(float breakForce)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001617")]
	[Cpp2IlInjected.Address(RVA = "0x4A5020", Offset = "0x4A4020", VA = "0x1804A5020")]
	private void CheckBeastRotation(Actor beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001618")]
	[Cpp2IlInjected.Address(RVA = "0x4A5E90", Offset = "0x4A4E90", VA = "0x1804A5E90")]
	public ReattachUnsyncTrigger()
	{
	}
}
