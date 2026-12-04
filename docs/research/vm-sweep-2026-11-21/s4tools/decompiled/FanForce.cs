using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Serialization;

[Cpp2IlInjected.Token(Token = "0x200010E")]
public class FanForce : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200010F")]
	public enum FanState
	{
		[Cpp2IlInjected.Token(Token = "0x4000439")]
		Stoped,
		[Cpp2IlInjected.Token(Token = "0x400043A")]
		Accelerating,
		[Cpp2IlInjected.Token(Token = "0x400043B")]
		Decelerating
	}

	[Cpp2IlInjected.Token(Token = "0x2000110")]
	public enum ForceType
	{
		[Cpp2IlInjected.Token(Token = "0x400043D")]
		Push,
		[Cpp2IlInjected.Token(Token = "0x400043E")]
		Pull
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000418")]
	public List<Rigidbody> targetsInSphere;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000419")]
	public Collider thisCollider;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400041A")]
	public Rigidbody fanRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400041B")]
	public HingeJoint fanJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400041C")]
	public HingeJoint[] bladeJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400041D")]
	public Rigidbody[] bladeRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400041E")]
	[FormerlySerializedAs("light")]
	public Light fanLight;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400041F")]
	public FanState fanState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4000420")]
	private FanState lastFanState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000421")]
	public ForceType forceType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x4000422")]
	private ForceType lastForceType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000423")]
	public float restartDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x4000424")]
	private float restartTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000425")]
	public float activeTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x4000426")]
	private float activeTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000427")]
	public float fanSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4000428")]
	public float applyedTorque;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000429")]
	public double power;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x400042A")]
	public float powerReduction;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x400042B")]
	public AudioSource[] audioSource;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x400042C")]
	public WindZone windZone;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x400042D")]
	public AudioSource turnA;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x400042E")]
	public AudioSource turnB;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x400042F")]
	public AudioSource fanOn;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x4000430")]
	public AudioSource fanOff;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4000431")]
	public AudioSource fanLoop;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4000432")]
	public float fanLoopVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC4")]
	[Cpp2IlInjected.Token(Token = "0x4000433")]
	public float fanLoopVolumeStartStep;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4000434")]
	public float fanLoopVolumeEndStep;

	[Cpp2IlInjected.FieldOffset(Offset = "0xCC")]
	[Cpp2IlInjected.Token(Token = "0x4000435")]
	public float fanLoopPitchMod;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4000436")]
	private float fanLoopCurrentVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD4")]
	[Cpp2IlInjected.Token(Token = "0x4000437")]
	public float maxVolume;

	[Cpp2IlInjected.Token(Token = "0x6000572")]
	[Cpp2IlInjected.Address(RVA = "0x69F130", Offset = "0x69E130", VA = "0x18069F130")]
	private float ExponentialVolicty(float origVolicty)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000573")]
	[Cpp2IlInjected.Address(RVA = "0x69F180", Offset = "0x69E180", VA = "0x18069F180")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000574")]
	[Cpp2IlInjected.Address(RVA = "0x69F370", Offset = "0x69E370", VA = "0x18069F370")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000575")]
	[Cpp2IlInjected.Address(RVA = "0x69F9B0", Offset = "0x69E9B0", VA = "0x18069F9B0")]
	private void ChangeDirection()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000576")]
	[Cpp2IlInjected.Address(RVA = "0x69FA70", Offset = "0x69EA70", VA = "0x18069FA70")]
	private void TurnA()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000577")]
	[Cpp2IlInjected.Address(RVA = "0x69FAD0", Offset = "0x69EAD0", VA = "0x18069FAD0")]
	private void TurnB()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000578")]
	[Cpp2IlInjected.Address(RVA = "0x69FB30", Offset = "0x69EB30", VA = "0x18069FB30")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000579")]
	[Cpp2IlInjected.Address(RVA = "0x69FC00", Offset = "0x69EC00", VA = "0x18069FC00")]
	private void ApplyForces()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600057A")]
	[Cpp2IlInjected.Address(RVA = "0x6A0850", Offset = "0x69F850", VA = "0x1806A0850")]
	private void PulseLight()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600057B")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void DisableLight()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600057C")]
	[Cpp2IlInjected.Address(RVA = "0x6A0950", Offset = "0x69F950", VA = "0x1806A0950")]
	private void OnTriggerEnter(Collider collider)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600057D")]
	[Cpp2IlInjected.Address(RVA = "0x6A0A70", Offset = "0x69FA70", VA = "0x1806A0A70")]
	private void OnTriggerExit(Collider collider)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600057E")]
	[Cpp2IlInjected.Address(RVA = "0x6A0B10", Offset = "0x69FB10", VA = "0x1806A0B10")]
	public FanForce()
	{
	}
}
