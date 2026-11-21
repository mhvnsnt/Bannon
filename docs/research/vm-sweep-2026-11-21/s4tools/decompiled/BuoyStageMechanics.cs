using System.Runtime.CompilerServices;
using CoreNet.StateSync.Syncs;
using Cpp2IlInjected;
using GB.Environment.Breakable;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000216")]
public class BuoyStageMechanics : MonoBehaviour, IBreakable
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40009C0")]
	[SerializeField]
	private BuoyStageMechanics physicsIce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40009C1")]
	[SerializeField]
	private float centripicalForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40009C2")]
	[SerializeField]
	private Transform centerTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40009C3")]
	[SerializeField]
	private Transform shark;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40009C4")]
	[SerializeField]
	private bool canBreak;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40009C5")]
	[SerializeField]
	private GeneralAudioData breakAudioData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40009C6")]
	private Transform thisTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40009C7")]
	private Rigidbody thisRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40009C8")]
	private RigidbodySync sync;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40009C9")]
	private bool _hasBroken;

	[Cpp2IlInjected.FieldOffset(Offset = "0x61")]
	[Cpp2IlInjected.Token(Token = "0x40009CA")]
	[HideInInspector]
	public bool sink;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40009CB")]
	public ParticleSystem bubbles;

	[Cpp2IlInjected.Token(Token = "0x170000F2")]
	public bool IsBroken
	{
		[Cpp2IlInjected.Token(Token = "0x6000ACC")]
		[Cpp2IlInjected.Address(RVA = "0x4EF7D0", Offset = "0x4EE7D0", VA = "0x1804EF7D0", Slot = "4")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000014")]
	public event IBreakable.BreakableEvent OnBroken
	{
		[Cpp2IlInjected.Token(Token = "0x6000ACA")]
		[Cpp2IlInjected.Address(RVA = "0x76F590", Offset = "0x76E590", VA = "0x18076F590", Slot = "6")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6000ACB")]
		[Cpp2IlInjected.Address(RVA = "0x76F620", Offset = "0x76E620", VA = "0x18076F620", Slot = "7")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000ACD")]
	[Cpp2IlInjected.Address(RVA = "0x76F6B0", Offset = "0x76E6B0", VA = "0x18076F6B0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ACE")]
	[Cpp2IlInjected.Address(RVA = "0x76F6C0", Offset = "0x76E6C0", VA = "0x18076F6C0")]
	public void Init()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ACF")]
	[Cpp2IlInjected.Address(RVA = "0x76F800", Offset = "0x76E800", VA = "0x18076F800")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AD0")]
	[Cpp2IlInjected.Address(RVA = "0x770A90", Offset = "0x76FA90", VA = "0x180770A90", Slot = "5")]
	[ContextMenu("Force break")]
	public void Break()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AD1")]
	[Cpp2IlInjected.Address(RVA = "0x770CC0", Offset = "0x76FCC0", VA = "0x180770CC0")]
	public void PlayBreakIceAudio()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AD2")]
	[Cpp2IlInjected.Address(RVA = "0x551330", Offset = "0x550330", VA = "0x180551330")]
	public bool CanBreak()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000AD3")]
	[Cpp2IlInjected.Address(RVA = "0x770F00", Offset = "0x76FF00", VA = "0x180770F00")]
	public void SetSink(bool isSinking)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AD4")]
	[Cpp2IlInjected.Address(RVA = "0x770F10", Offset = "0x76FF10", VA = "0x180770F10")]
	private void ResetTag()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AD5")]
	[Cpp2IlInjected.Address(RVA = "0x770F10", Offset = "0x76FF10", VA = "0x180770F10")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AD6")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public BuoyStageMechanics()
	{
	}
}
