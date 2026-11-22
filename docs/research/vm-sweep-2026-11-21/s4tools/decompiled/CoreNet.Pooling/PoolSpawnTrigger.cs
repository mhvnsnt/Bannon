using System.Collections.Generic;
using Cpp2IlInjected;
using TypeReferences;
using UnityEngine;

namespace CoreNet.Pooling;

[Cpp2IlInjected.Token(Token = "0x2000396")]
[RequireComponent(typeof(Collider))]
public class PoolSpawnTrigger : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40014A6")]
	[SerializeField]
	private PoolSpawner TargetSpawner;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40014A7")]
	[ClassExtends(typeof(MonoBehaviour))]
	[SerializeField]
	private ClassTypeReference DesiredComponent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40014A8")]
	[SerializeField]
	private float RepeatTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40014A9")]
	private List<Component> OverlappingComponent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40014AA")]
	private float repeatTimer;

	[Cpp2IlInjected.Token(Token = "0x600133C")]
	[Cpp2IlInjected.Address(RVA = "0x4865B0", Offset = "0x4855B0", VA = "0x1804865B0")]
	private void OnTriggerEnter(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600133D")]
	[Cpp2IlInjected.Address(RVA = "0x4868B0", Offset = "0x4858B0", VA = "0x1804868B0")]
	private void OnTriggerExit(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600133E")]
	[Cpp2IlInjected.Address(RVA = "0x486B40", Offset = "0x485B40", VA = "0x180486B40")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600133F")]
	[Cpp2IlInjected.Address(RVA = "0x486C80", Offset = "0x485C80", VA = "0x180486C80")]
	public PoolSpawnTrigger()
	{
	}
}
