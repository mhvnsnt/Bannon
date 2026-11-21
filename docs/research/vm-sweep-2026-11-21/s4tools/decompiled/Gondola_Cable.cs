using Audio;
using Cpp2IlInjected;
using Femur;
using GB.Misc;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000237")]
public class Gondola_Cable : BaseCable
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000B05")]
	public float health;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000B06")]
	public AudioClip[] breakSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000B07")]
	public AudioMixerController.MixerGroup mixerGroup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000B08")]
	private Joint thisJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000B09")]
	[HideInInspector]
	public Rigidbody thisRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000B0A")]
	[SerializeField]
	private Actor lastBeastHitRef;

	[Cpp2IlInjected.Token(Token = "0x6000B87")]
	[Cpp2IlInjected.Address(RVA = "0x789380", Offset = "0x788380", VA = "0x180789380")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B88")]
	[Cpp2IlInjected.Address(RVA = "0x7893E0", Offset = "0x7883E0", VA = "0x1807893E0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B89")]
	[Cpp2IlInjected.Address(RVA = "0x7898F0", Offset = "0x7888F0", VA = "0x1807898F0")]
	private void PlayBreakSound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B8A")]
	[Cpp2IlInjected.Address(RVA = "0x789B50", Offset = "0x788B50", VA = "0x180789B50")]
	private void OnCollisionEnter(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B8B")]
	[Cpp2IlInjected.Address(RVA = "0x789F10", Offset = "0x788F10", VA = "0x180789F10")]
	private void OnJointBreak()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B8C")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public Gondola_Cable()
	{
	}
}
