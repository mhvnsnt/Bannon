using Audio;
using Cpp2IlInjected;
using Femur;
using GB.Misc;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200022E")]
public class Elevators_Cable : BaseCable
{
	[Cpp2IlInjected.Token(Token = "0x200022F")]
	public enum Side
	{
		[Cpp2IlInjected.Token(Token = "0x4000AB1")]
		Left,
		[Cpp2IlInjected.Token(Token = "0x4000AB2")]
		Right
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000AA6")]
	[SerializeField]
	private float _health;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000AA7")]
	public Elevators_Car car;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000AA8")]
	public Side side;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000AA9")]
	public AudioClip[] breakSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000AAA")]
	public AudioMixerController.MixerGroup output;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4000AAB")]
	public VolumeLevels.SoundType breakSound_soundType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000AAC")]
	private SceneAudioClip audioSource;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000AAD")]
	private Joint thisJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000AAE")]
	[HideInInspector]
	public Rigidbody thisRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000AAF")]
	private Actor lastBeastHitRef;

	[Cpp2IlInjected.Token(Token = "0x170000F9")]
	public float Health
	{
		[Cpp2IlInjected.Token(Token = "0x6000B46")]
		[Cpp2IlInjected.Address(RVA = "0x5566D0", Offset = "0x5556D0", VA = "0x1805566D0")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x6000B47")]
		[Cpp2IlInjected.Address(RVA = "0x781720", Offset = "0x780720", VA = "0x180781720")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000B48")]
	[Cpp2IlInjected.Address(RVA = "0x781A60", Offset = "0x780A60", VA = "0x180781A60")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B49")]
	[Cpp2IlInjected.Address(RVA = "0x781CC0", Offset = "0x780CC0", VA = "0x180781CC0")]
	private void PlayBreakSound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B4A")]
	[Cpp2IlInjected.Address(RVA = "0x781E90", Offset = "0x780E90", VA = "0x180781E90")]
	public void PlaySound(int sound, float pitch)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B4B")]
	[Cpp2IlInjected.Address(RVA = "0x781EF0", Offset = "0x780EF0", VA = "0x180781EF0")]
	private void OnCollisionEnter(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B4C")]
	[Cpp2IlInjected.Address(RVA = "0x782300", Offset = "0x781300", VA = "0x180782300")]
	private void OnJointBreak()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B4D")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void ResetTag()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B4E")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B4F")]
	[Cpp2IlInjected.Address(RVA = "0x782310", Offset = "0x781310", VA = "0x180782310")]
	public Elevators_Cable()
	{
	}
}
