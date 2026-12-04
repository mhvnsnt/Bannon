using System.Collections.Generic;
using CoreNet.StateSync;
using CoreNet.StateSync.Routers;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.Sync;

[Cpp2IlInjected.Token(Token = "0x2000842")]
[RequireComponent(typeof(ActorCostume))]
[RequireComponent(typeof(LazySyncModel))]
public class CostumeSyncHack : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002986")]
	private List<RigidbodySyncRouter> _Routers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002987")]
	private ActorCostume _costume;

	[Cpp2IlInjected.Token(Token = "0x6003272")]
	[Cpp2IlInjected.Address(RVA = "0x6F7B60", Offset = "0x6F6B60", VA = "0x1806F7B60")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003273")]
	[Cpp2IlInjected.Address(RVA = "0x6F7C70", Offset = "0x6F6C70", VA = "0x1806F7C70")]
	public void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003274")]
	[Cpp2IlInjected.Address(RVA = "0x6F7D00", Offset = "0x6F6D00", VA = "0x1806F7D00")]
	private void OnCostumeSet()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003275")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public CostumeSyncHack()
	{
	}
}
