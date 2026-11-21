using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000269")]
public class VentsMechanics : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200026A")]
	public enum State
	{
		[Cpp2IlInjected.Token(Token = "0x4000C87")]
		Stop,
		[Cpp2IlInjected.Token(Token = "0x4000C88")]
		Clockwise,
		[Cpp2IlInjected.Token(Token = "0x4000C89")]
		Anticlockwise
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000C71")]
	public HingeJoint[] blades;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000C72")]
	public AudioClip[] bladeTurnSounds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000C73")]
	public AudioClip startSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000C74")]
	public AudioClip stopSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000C75")]
	public AudioClip[] runningLoopSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000C76")]
	public ParticleSystem windEffect;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000C77")]
	private ParticleSystem.VelocityOverLifetimeModule windEffectVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000C78")]
	private ParticleSystem.EmissionModule windEffectEmission;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000C79")]
	public Rigidbody fanAxle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000C7A")]
	public State state;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x4000C7B")]
	public State lastState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000C7C")]
	public float speed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x4000C7D")]
	private float delayTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000C7E")]
	private float spinDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4000C7F")]
	private float bladeTurnAudioDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000C80")]
	private float maxSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C")]
	[Cpp2IlInjected.Token(Token = "0x4000C81")]
	public float spinUpSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000C82")]
	public float spinDownSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4000C83")]
	private AudioSource runningLoopSource;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4000C84")]
	private AudioSource startStopSoundSource;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4000C85")]
	private AudioSource bladeSoundSource;

	[Cpp2IlInjected.Token(Token = "0x6000C93")]
	[Cpp2IlInjected.Address(RVA = "0x7A7740", Offset = "0x7A6740", VA = "0x1807A7740")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C94")]
	[Cpp2IlInjected.Address(RVA = "0x7A79E0", Offset = "0x7A69E0", VA = "0x1807A79E0")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C95")]
	[Cpp2IlInjected.Address(RVA = "0x7A7E30", Offset = "0x7A6E30", VA = "0x1807A7E30")]
	private void ToggleBladeDirrection()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C96")]
	[Cpp2IlInjected.Address(RVA = "0x7A7FF0", Offset = "0x7A6FF0", VA = "0x1807A7FF0")]
	private void Spin(State state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C97")]
	[Cpp2IlInjected.Address(RVA = "0x7A83A0", Offset = "0x7A73A0", VA = "0x1807A83A0")]
	public VentsMechanics()
	{
	}
}
