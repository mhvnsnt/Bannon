using System.Collections.Generic;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002C1")]
public class FishActor : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20002C2")]
	public enum State
	{
		[Cpp2IlInjected.Token(Token = "0x4000F1F")]
		Idle,
		[Cpp2IlInjected.Token(Token = "0x4000F20")]
		LookingForTarget,
		[Cpp2IlInjected.Token(Token = "0x4000F21")]
		Attacking,
		[Cpp2IlInjected.Token(Token = "0x4000F22")]
		Unconscious
	}

	[Cpp2IlInjected.Token(Token = "0x20002C3")]
	public enum CollisionType
	{
		[Cpp2IlInjected.Token(Token = "0x4000F24")]
		Enter,
		[Cpp2IlInjected.Token(Token = "0x4000F25")]
		Stay,
		[Cpp2IlInjected.Token(Token = "0x4000F26")]
		Exit
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000F01")]
	[Header("Status")]
	public float health;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000F02")]
	public float maxHealth;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000F03")]
	public float maxUnconsciousTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000F04")]
	public State state;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000F05")]
	[Header("Physics")]
	public float waterLevel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4000F06")]
	public float force;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000F07")]
	public Vector3 exitPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4000F08")]
	public float maxVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000F09")]
	public float upForce;

	[Cpp2IlInjected.Token(Token = "0x4000F0A")]
	[Header("Targeting")]
	public static List<Actor> actorsInSphere;

	[Cpp2IlInjected.Token(Token = "0x4000F0B")]
	public static List<FishActor> fishsInSphere;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4000F0C")]
	public LayerMask targetingLayerMask;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000F0D")]
	public float searchDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000F0E")]
	private ConfigurableJoint joint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000F0F")]
	private Rigidbody body;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000F10")]
	private Rigidbody leftFin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000F11")]
	private Rigidbody rightFin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000F12")]
	private Rigidbody tailFin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000F13")]
	private Rigidbody upperFin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000F14")]
	private float idleTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x4000F15")]
	private float unconsciousTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4000F16")]
	private float flapTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8C")]
	[Cpp2IlInjected.Token(Token = "0x4000F17")]
	private bool flap;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4000F18")]
	private Collider[] _hitColliders;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4000F19")]
	private int _collidersFound;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4000F1A")]
	private Rigidbody target;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4000F1B")]
	private bool setup;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x4000F1C")]
	private SkinnedMeshRenderer skinnedMeshRenderer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4000F1D")]
	private float blink;

	[Cpp2IlInjected.Token(Token = "0x6000E46")]
	[Cpp2IlInjected.Address(RVA = "0x7D28A0", Offset = "0x7D18A0", VA = "0x1807D28A0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E47")]
	[Cpp2IlInjected.Address(RVA = "0x7D2F10", Offset = "0x7D1F10", VA = "0x1807D2F10")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E48")]
	[Cpp2IlInjected.Address(RVA = "0x618BB0", Offset = "0x617BB0", VA = "0x180618BB0")]
	private void OnJointBreak()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E49")]
	[Cpp2IlInjected.Address(RVA = "0x7D4230", Offset = "0x7D3230", VA = "0x1807D4230")]
	private void BreakJoint()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E4A")]
	[Cpp2IlInjected.Address(RVA = "0x7D43C0", Offset = "0x7D33C0", VA = "0x1807D43C0")]
	private void ChangePartGravity(bool useGravity)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E4B")]
	[Cpp2IlInjected.Address(RVA = "0x7D4590", Offset = "0x7D3590", VA = "0x1807D4590")]
	private void CheckHealth()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E4C")]
	[Cpp2IlInjected.Address(RVA = "0x7D46B0", Offset = "0x7D36B0", VA = "0x1807D46B0")]
	public void OnCollision(Collision collision, CollisionType type)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E4D")]
	[Cpp2IlInjected.Address(RVA = "0x7D49E0", Offset = "0x7D39E0", VA = "0x1807D49E0")]
	private void FlapWings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E4E")]
	[Cpp2IlInjected.Address(RVA = "0x7D4C00", Offset = "0x7D3C00", VA = "0x1807D4C00")]
	private void FindTarget()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E4F")]
	[Cpp2IlInjected.Address(RVA = "0x7D5800", Offset = "0x7D4800", VA = "0x1807D5800")]
	private void CheckDamage(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E50")]
	[Cpp2IlInjected.Address(RVA = "0x5F7210", Offset = "0x5F6210", VA = "0x1805F7210")]
	public void AlignToVector(Rigidbody part, Vector3 alignmentVector, Vector3 targetVector, float stability, float speed)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E51")]
	[Cpp2IlInjected.Address(RVA = "0x7D5BB0", Offset = "0x7D4BB0", VA = "0x1807D5BB0")]
	public FishActor()
	{
	}
}
