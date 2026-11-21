using System.Collections.Generic;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002B1")]
public class RatActor : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20002B2")]
	public enum State
	{
		[Cpp2IlInjected.Token(Token = "0x4000E7E")]
		Idle,
		[Cpp2IlInjected.Token(Token = "0x4000E7F")]
		LookingForTarget,
		[Cpp2IlInjected.Token(Token = "0x4000E80")]
		Attacking,
		[Cpp2IlInjected.Token(Token = "0x4000E81")]
		Carrying,
		[Cpp2IlInjected.Token(Token = "0x4000E82")]
		Unconscious
	}

	[Cpp2IlInjected.Token(Token = "0x20002B3")]
	public enum CollisionType
	{
		[Cpp2IlInjected.Token(Token = "0x4000E84")]
		Enter,
		[Cpp2IlInjected.Token(Token = "0x4000E85")]
		Stay,
		[Cpp2IlInjected.Token(Token = "0x4000E86")]
		Exit
	}

	[Cpp2IlInjected.Token(Token = "0x20002B4")]
	public enum SqueakType
	{
		[Cpp2IlInjected.Token(Token = "0x4000E88")]
		Idle,
		[Cpp2IlInjected.Token(Token = "0x4000E89")]
		Angry
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000E54")]
	[Header("Status")]
	public float health;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000E55")]
	public float maxHealth;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000E56")]
	public float maxUnconsciousTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000E57")]
	public State state;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000E58")]
	[Header("Physics")]
	public float attackForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4000E59")]
	public float leapUpForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000E5A")]
	public float leapForwardForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000E5B")]
	public float carryForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000E5C")]
	public Vector3 dropPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4000E5D")]
	public float maxVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000E5E")]
	public float upForce;

	[Cpp2IlInjected.Token(Token = "0x4000E5F")]
	[Header("Targeting")]
	public static List<Actor> actorsInSphere;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4000E60")]
	public float searchDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000E61")]
	[Header("Audio")]
	public GeneralAudioData idleSqueakAudioData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000E62")]
	public GeneralAudioData angrySqueakAudioData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000E63")]
	public GeneralAudioData knockoutAudioData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000E64")]
	public GeneralAudioData ratScurryingAudioData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000E65")]
	public float minTimeBetweenIdleTweets;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4000E66")]
	public float maxTimeBetweenIdleTweets;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000E67")]
	public float minTimeBetweenAngryTweets;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C")]
	[Cpp2IlInjected.Token(Token = "0x4000E68")]
	public float maxTimeBetweenAngryTweets;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000E69")]
	private ConfigurableJoint joint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4000E6A")]
	private Rigidbody head;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4000E6B")]
	private Rigidbody body;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4000E6C")]
	private Rigidbody tailStart;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4000E6D")]
	private Rigidbody tailEnd;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4000E6E")]
	private float idleTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xAC")]
	[Cpp2IlInjected.Token(Token = "0x4000E6F")]
	private float unconsciousTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x4000E70")]
	private float runTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB4")]
	[Cpp2IlInjected.Token(Token = "0x4000E71")]
	private bool step;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4000E72")]
	public Rigidbody target;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4000E73")]
	private bool setup;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4000E74")]
	private SkinnedMeshRenderer skinnedMeshRenderer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4000E75")]
	private float blinkTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD4")]
	[Cpp2IlInjected.Token(Token = "0x4000E76")]
	private float mouthTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x4000E77")]
	private int tweets;

	[Cpp2IlInjected.FieldOffset(Offset = "0xDC")]
	[Cpp2IlInjected.Token(Token = "0x4000E78")]
	private float timeBetweenTweets;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x4000E79")]
	private float triggerDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE4")]
	[Cpp2IlInjected.Token(Token = "0x4000E7A")]
	private float flapDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x4000E7B")]
	private bool onGround;

	[Cpp2IlInjected.FieldOffset(Offset = "0xEC")]
	[Cpp2IlInjected.Token(Token = "0x4000E7C")]
	private float leapTime;

	[Cpp2IlInjected.Token(Token = "0x6000DFF")]
	[Cpp2IlInjected.Address(RVA = "0x7C0A60", Offset = "0x7BFA60", VA = "0x1807C0A60")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E00")]
	[Cpp2IlInjected.Address(RVA = "0x7C10E0", Offset = "0x7C00E0", VA = "0x1807C10E0")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E01")]
	[Cpp2IlInjected.Address(RVA = "0x7C1310", Offset = "0x7C0310", VA = "0x1807C1310")]
	private void BlinkCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E02")]
	[Cpp2IlInjected.Address(RVA = "0x7C13C0", Offset = "0x7C03C0", VA = "0x1807C13C0")]
	private void BlinkClose()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E03")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void BlinkOpen()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E04")]
	[Cpp2IlInjected.Address(RVA = "0x7C1410", Offset = "0x7C0410", VA = "0x1807C1410")]
	private void Idle()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E05")]
	[Cpp2IlInjected.Address(RVA = "0x7C1860", Offset = "0x7C0860", VA = "0x1807C1860")]
	private void LookForTarget()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E06")]
	[Cpp2IlInjected.Address(RVA = "0x7C1990", Offset = "0x7C0990", VA = "0x1807C1990")]
	private void Attack()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E07")]
	[Cpp2IlInjected.Address(RVA = "0x7C28D0", Offset = "0x7C18D0", VA = "0x1807C28D0")]
	private void Carry()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E08")]
	[Cpp2IlInjected.Address(RVA = "0x7C32E0", Offset = "0x7C22E0", VA = "0x1807C32E0")]
	private void Unconscious()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E09")]
	[Cpp2IlInjected.Address(RVA = "0x7C36B0", Offset = "0x7C26B0", VA = "0x1807C36B0")]
	private void Squeak(SqueakType squeakType)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E0A")]
	[Cpp2IlInjected.Address(RVA = "0x618BB0", Offset = "0x617BB0", VA = "0x180618BB0")]
	private void OnJointBreak()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E0B")]
	[Cpp2IlInjected.Address(RVA = "0x7C3CC0", Offset = "0x7C2CC0", VA = "0x1807C3CC0")]
	private void BreakJoint()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E0C")]
	[Cpp2IlInjected.Address(RVA = "0x7C3E60", Offset = "0x7C2E60", VA = "0x1807C3E60")]
	private void CheckHealth()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E0D")]
	[Cpp2IlInjected.Address(RVA = "0x7C4170", Offset = "0x7C3170", VA = "0x1807C4170")]
	public void OnCollisionEnter(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E0E")]
	[Cpp2IlInjected.Address(RVA = "0x7C4180", Offset = "0x7C3180", VA = "0x1807C4180")]
	public void CollisionCheck(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E0F")]
	[Cpp2IlInjected.Address(RVA = "0x7C47F0", Offset = "0x7C37F0", VA = "0x1807C47F0")]
	private void Run()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E10")]
	[Cpp2IlInjected.Address(RVA = "0x7C5490", Offset = "0x7C4490", VA = "0x1807C5490")]
	private void FindTarget()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E11")]
	[Cpp2IlInjected.Address(RVA = "0x7C5F30", Offset = "0x7C4F30", VA = "0x1807C5F30")]
	private void CheckDamage(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E12")]
	[Cpp2IlInjected.Address(RVA = "0x5F7210", Offset = "0x5F6210", VA = "0x1805F7210")]
	public void AlignToVector(Rigidbody part, Vector3 alignmentVector, Vector3 targetVector, float stability, float speed)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E13")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public RatActor()
	{
	}
}
