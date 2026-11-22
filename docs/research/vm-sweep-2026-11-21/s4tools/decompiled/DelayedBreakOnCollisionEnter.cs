using CoreNet.StateSync.Triggers;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Audio;

[Cpp2IlInjected.Token(Token = "0x2000228")]
public class DelayedBreakOnCollisionEnter : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000A82")]
	public AnimationCurve delay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000A83")]
	public float minDelayTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000A84")]
	public float maxDelayTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000A85")]
	public DelayedBreakOnCollisionEnter[] otherDelayedBreaksToTrigger;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000A86")]
	public GeneralAudioData creakingSounds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000A87")]
	public AudioClip[] breakingAudioClips;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000A88")]
	public AudioMixerGroup mixerGroup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000A89")]
	private bool hasTriggered;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000A8A")]
	private Joint[] joints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000A8B")]
	private BaseSyncTrigger[] triggers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000A8C")]
	private bool ready;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000A8D")]
	private Rigidbody thisRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000A8E")]
	public Material changeCol;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000A8F")]
	public MeshRenderer debugTarget;

	[Cpp2IlInjected.Token(Token = "0x6000B2A")]
	[Cpp2IlInjected.Address(RVA = "0x77E540", Offset = "0x77D540", VA = "0x18077E540")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B2B")]
	[Cpp2IlInjected.Address(RVA = "0x77E640", Offset = "0x77D640", VA = "0x18077E640")]
	private void OnCollisionEnter(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B2C")]
	[Cpp2IlInjected.Address(RVA = "0x77EE20", Offset = "0x77DE20", VA = "0x18077EE20")]
	private void DelayGetJoints()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B2D")]
	[Cpp2IlInjected.Address(RVA = "0x77EEB0", Offset = "0x77DEB0", VA = "0x18077EEB0")]
	private void BreakJoints()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B2E")]
	[Cpp2IlInjected.Address(RVA = "0x77F550", Offset = "0x77E550", VA = "0x18077F550")]
	public DelayedBreakOnCollisionEnter()
	{
	}
}
