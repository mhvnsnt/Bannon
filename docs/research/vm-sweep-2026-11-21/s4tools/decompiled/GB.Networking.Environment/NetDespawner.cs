using System.Collections.Generic;
using CoreNet.StateSync.Routers;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Networking.Environment;

[Cpp2IlInjected.Token(Token = "0x2000860")]
[RequireComponent(typeof(NetworkIdentity))]
public class NetDespawner : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40029F8")]
	[SerializeField]
	private List<DespawningChild> ChildrenToDespawn;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40029F9")]
	[SerializeField]
	private bool DespawnAll;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x40029FA")]
	[Range(0f, 1f)]
	[SerializeField]
	private float DespawnAllChance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40029FB")]
	private bool _Initialised;

	[Cpp2IlInjected.Token(Token = "0x600330B")]
	[Cpp2IlInjected.Address(RVA = "0x700010", Offset = "0x6FF010", VA = "0x180700010")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600330C")]
	[Cpp2IlInjected.Address(RVA = "0x700300", Offset = "0x6FF300", VA = "0x180700300")]
	public void AddDespawningChild(BaseSyncRouter child, float chance = 0.5f)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600330D")]
	[Cpp2IlInjected.Address(RVA = "0x7005E0", Offset = "0x6FF5E0", VA = "0x1807005E0")]
	public void ClearAllChildren()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600330E")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public NetDespawner()
	{
	}
}
