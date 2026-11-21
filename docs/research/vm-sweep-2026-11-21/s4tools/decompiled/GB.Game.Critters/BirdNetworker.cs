using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Game.Critters;

[Cpp2IlInjected.Token(Token = "0x2000634")]
public class BirdNetworker : NetworkBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400207F")]
	[SerializeField]
	private BirdActor targetBird;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002080")]
	[SyncVar(hook = "UpdateState")]
	private int birdActorState;

	[Cpp2IlInjected.Token(Token = "0x170003C0")]
	public int BirdActorState
	{
		[Cpp2IlInjected.Token(Token = "0x60025EE")]
		[Cpp2IlInjected.Address(RVA = "0x3CF580", Offset = "0x3CE580", VA = "0x1803CF580")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x60025EF")]
		[Cpp2IlInjected.Address(RVA = "0x5F7960", Offset = "0x5F6960", VA = "0x1805F7960")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170003C1")]
	public int NetworkbirdActorState
	{
		[Cpp2IlInjected.Token(Token = "0x60025F4")]
		[Cpp2IlInjected.Address(RVA = "0x3CF580", Offset = "0x3CE580", VA = "0x1803CF580")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x60025F5")]
		[Cpp2IlInjected.Address(RVA = "0x5F7960", Offset = "0x5F6960", VA = "0x1805F7960")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60025F0")]
	[Cpp2IlInjected.Address(RVA = "0x5F7A50", Offset = "0x5F6A50", VA = "0x1805F7A50")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025F1")]
	[Cpp2IlInjected.Address(RVA = "0x5F7B60", Offset = "0x5F6B60", VA = "0x1805F7B60")]
	public void UpdateState(int newState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025F2")]
	[Cpp2IlInjected.Address(RVA = "0x5F7C40", Offset = "0x5F6C40", VA = "0x1805F7C40")]
	public BirdNetworker()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025F3")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025F6")]
	[Cpp2IlInjected.Address(RVA = "0x5F7CB0", Offset = "0x5F6CB0", VA = "0x1805F7CB0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60025F7")]
	[Cpp2IlInjected.Address(RVA = "0x5F7D40", Offset = "0x5F6D40", VA = "0x1805F7D40", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025F8")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
