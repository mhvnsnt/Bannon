using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.StateSync.Syncs;

[Cpp2IlInjected.Token(Token = "0x2000417")]
public class RigidbodySync : TransformSync
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001621")]
	protected bool _sync;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001622")]
	private Rigidbody _rigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001623")]
	[SerializeField]
	private bool _ignoreKinematicChanges;

	[Cpp2IlInjected.FieldOffset(Offset = "0x89")]
	[Cpp2IlInjected.Token(Token = "0x4001624")]
	[SerializeField]
	private bool _forceKinematicOnClient;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8A")]
	[Cpp2IlInjected.Token(Token = "0x4001625")]
	private bool testedForRB;

	[Cpp2IlInjected.Token(Token = "0x170001B5")]
	public bool Syncing
	{
		[Cpp2IlInjected.Token(Token = "0x6001635")]
		[Cpp2IlInjected.Address(RVA = "0x3E8830", Offset = "0x3E7830", VA = "0x1803E8830")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001B6")]
	public override Vector3 CurrentPosition
	{
		[Cpp2IlInjected.Token(Token = "0x6001636")]
		[Cpp2IlInjected.Address(RVA = "0x4A74A0", Offset = "0x4A64A0", VA = "0x1804A74A0", Slot = "9")]
		get
		{
			return default(Vector3);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001B7")]
	public override Quaternion CurrentRotation
	{
		[Cpp2IlInjected.Token(Token = "0x6001637")]
		[Cpp2IlInjected.Address(RVA = "0x4A7750", Offset = "0x4A6750", VA = "0x1804A7750", Slot = "10")]
		get
		{
			return default(Quaternion);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001B8")]
	public Rigidbody RigidbodyTest
	{
		[Cpp2IlInjected.Token(Token = "0x6001638")]
		[Cpp2IlInjected.Address(RVA = "0x4A7AA0", Offset = "0x4A6AA0", VA = "0x1804A7AA0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001639")]
	[Cpp2IlInjected.Address(RVA = "0x4A7C10", Offset = "0x4A6C10", VA = "0x1804A7C10", Slot = "7")]
	public override void Init()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600163A")]
	[Cpp2IlInjected.Address(RVA = "0x4A7DF0", Offset = "0x4A6DF0", VA = "0x1804A7DF0", Slot = "4")]
	public override void SetSyncing(bool syncing, bool isServer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600163B")]
	[Cpp2IlInjected.Address(RVA = "0x4A8060", Offset = "0x4A7060", VA = "0x1804A8060")]
	private void ConfigureRigidbody(bool isKinematic)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600163C")]
	[Cpp2IlInjected.Address(RVA = "0x4A81F0", Offset = "0x4A71F0", VA = "0x1804A81F0", Slot = "12")]
	protected override void SetPosition(Vector3 position, bool teleport = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600163D")]
	[Cpp2IlInjected.Address(RVA = "0x4A8460", Offset = "0x4A7460", VA = "0x1804A8460", Slot = "13")]
	protected override void SetRotation(Quaternion rotation, bool teleport = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600163E")]
	[Cpp2IlInjected.Address(RVA = "0x3E98E0", Offset = "0x3E88E0", VA = "0x1803E98E0")]
	public RigidbodySync()
	{
	}
}
