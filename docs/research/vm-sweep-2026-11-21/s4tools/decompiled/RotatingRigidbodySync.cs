using CoreNet.StateSync.Syncs;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20000B2")]
public class RotatingRigidbodySync : TransformSync
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000243")]
	protected bool _sync;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000244")]
	private Rigidbody _rigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4000245")]
	[SerializeField]
	private bool _ignoreKinematicChanges;

	[Cpp2IlInjected.FieldOffset(Offset = "0x89")]
	[Cpp2IlInjected.Token(Token = "0x4000246")]
	private bool testedForRB;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4000247")]
	private HingeJoint _hingeJoint;

	[Cpp2IlInjected.Token(Token = "0x1700003E")]
	public bool Syncing
	{
		[Cpp2IlInjected.Token(Token = "0x600032F")]
		[Cpp2IlInjected.Address(RVA = "0x3E8830", Offset = "0x3E7830", VA = "0x1803E8830")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700003F")]
	public override Vector3 CurrentPosition
	{
		[Cpp2IlInjected.Token(Token = "0x6000330")]
		[Cpp2IlInjected.Address(RVA = "0x3E8840", Offset = "0x3E7840", VA = "0x1803E8840", Slot = "9")]
		get
		{
			return default(Vector3);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000040")]
	public override Quaternion CurrentRotation
	{
		[Cpp2IlInjected.Token(Token = "0x6000331")]
		[Cpp2IlInjected.Address(RVA = "0x3E8AF0", Offset = "0x3E7AF0", VA = "0x1803E8AF0", Slot = "10")]
		get
		{
			return default(Quaternion);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000041")]
	public Rigidbody RigidbodyTest
	{
		[Cpp2IlInjected.Token(Token = "0x6000332")]
		[Cpp2IlInjected.Address(RVA = "0x3E8E40", Offset = "0x3E7E40", VA = "0x1803E8E40")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000042")]
	public HingeJoint HingeJoint
	{
		[Cpp2IlInjected.Token(Token = "0x6000335")]
		[Cpp2IlInjected.Address(RVA = "0x3E9490", Offset = "0x3E8490", VA = "0x1803E9490")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000333")]
	[Cpp2IlInjected.Address(RVA = "0x3E8FB0", Offset = "0x3E7FB0", VA = "0x1803E8FB0", Slot = "12")]
	protected override void SetPosition(Vector3 position, bool teleport = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000334")]
	[Cpp2IlInjected.Address(RVA = "0x3E9220", Offset = "0x3E8220", VA = "0x1803E9220", Slot = "13")]
	protected override void SetRotation(Quaternion rotation, bool teleport = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000336")]
	[Cpp2IlInjected.Address(RVA = "0x3E95B0", Offset = "0x3E85B0", VA = "0x1803E95B0", Slot = "4")]
	public override void SetSyncing(bool syncing, bool isServer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000337")]
	[Cpp2IlInjected.Address(RVA = "0x3E96C0", Offset = "0x3E86C0", VA = "0x1803E96C0")]
	private void ConfigureRotatingRigidbody(bool isKinematic)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000338")]
	[Cpp2IlInjected.Address(RVA = "0x3E98E0", Offset = "0x3E88E0", VA = "0x1803E98E0")]
	public RotatingRigidbodySync()
	{
	}
}
