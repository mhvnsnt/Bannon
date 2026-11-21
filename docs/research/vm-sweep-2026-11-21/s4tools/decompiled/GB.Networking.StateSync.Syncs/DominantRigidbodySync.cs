using System.Collections.Generic;
using CoreNet.StateSync.BDSM;
using CoreNet.StateSync.Syncs;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.StateSync.Syncs;

[Cpp2IlInjected.Token(Token = "0x2000890")]
[RequireComponent(typeof(Rigidbody))]
public class DominantRigidbodySync : RigidbodySync, IDominant
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4002A5B")]
	private Dictionary<SubmissiveRigidbody, Vector3> _SubmissiveOffsets;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4002A5C")]
	private ActorCostume _Costume;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4002A5D")]
	private bool _SubmissivesLoaded;

	[Cpp2IlInjected.Token(Token = "0x6003446")]
	[Cpp2IlInjected.Address(RVA = "0x717260", Offset = "0x716260", VA = "0x180717260", Slot = "4")]
	public override void SetSyncing(bool syncing, bool isServer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003447")]
	[Cpp2IlInjected.Address(RVA = "0x7174B0", Offset = "0x7164B0", VA = "0x1807174B0", Slot = "16")]
	public Demand Supplicate(SubmissiveRigidbody sub)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003448")]
	[Cpp2IlInjected.Address(RVA = "0x717540", Offset = "0x716540", VA = "0x180717540")]
	public void OnDrawGizmosSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003449")]
	[Cpp2IlInjected.Address(RVA = "0x717810", Offset = "0x716810", VA = "0x180717810")]
	public DominantRigidbodySync()
	{
	}
}
