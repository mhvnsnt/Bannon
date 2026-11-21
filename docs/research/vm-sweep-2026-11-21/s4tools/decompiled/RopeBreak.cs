using Audio;
using Cpp2IlInjected;
using Femur;
using GB.Misc;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20001C2")]
public class RopeBreak : BaseCable
{
	[Cpp2IlInjected.Token(Token = "0x20001C3")]
	private struct JointValueCache
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400078B")]
		public float cachedForce;

		[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
		[Cpp2IlInjected.Token(Token = "0x400078C")]
		public float cachedTorque;
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000781")]
	public float health;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000782")]
	public AudioClip[] impactSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000783")]
	public AudioClip[] breakSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000784")]
	public AudioMixerController.MixerGroup mixerGroup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000785")]
	private Rigidbody thisRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000786")]
	private Rigidbody otherRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000787")]
	[SerializeField]
	private Joint[] joints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000788")]
	private bool _invulnerable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000789")]
	private JointValueCache[] cachedJointValues;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x400078A")]
	private Actor lastBeastHitRef;

	[Cpp2IlInjected.Token(Token = "0x170000DA")]
	private bool Invulnerable
	{
		[Cpp2IlInjected.Token(Token = "0x600091A")]
		[Cpp2IlInjected.Address(RVA = "0x4EF7D0", Offset = "0x4EE7D0", VA = "0x1804EF7D0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600091B")]
	[Cpp2IlInjected.Address(RVA = "0x745890", Offset = "0x744890", VA = "0x180745890")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600091C")]
	[Cpp2IlInjected.Address(RVA = "0x745D10", Offset = "0x744D10", VA = "0x180745D10")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600091D")]
	[Cpp2IlInjected.Address(RVA = "0x745EE0", Offset = "0x744EE0", VA = "0x180745EE0")]
	private void GameStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600091E")]
	[Cpp2IlInjected.Address(RVA = "0x746130", Offset = "0x745130", VA = "0x180746130")]
	private void OnCollisionEnter(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600091F")]
	[Cpp2IlInjected.Address(RVA = "0x746940", Offset = "0x745940", VA = "0x180746940")]
	private void OnJointBreak()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000920")]
	[Cpp2IlInjected.Address(RVA = "0x746BE0", Offset = "0x745BE0", VA = "0x180746BE0")]
	private void ResetTag()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000921")]
	[Cpp2IlInjected.Address(RVA = "0x746BE0", Offset = "0x745BE0", VA = "0x180746BE0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000922")]
	[Cpp2IlInjected.Address(RVA = "0x746C70", Offset = "0x745C70", VA = "0x180746C70")]
	public RopeBreak()
	{
	}
}
