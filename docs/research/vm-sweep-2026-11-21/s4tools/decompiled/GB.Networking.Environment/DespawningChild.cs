using System;
using CoreNet.StateSync.Routers;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.Environment;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x200085F")]
public class DespawningChild
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40029F5")]
	public GameObject ChildObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40029F6")]
	public float DespawnChance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40029F7")]
	public BaseSyncRouter ChildRouter;

	[Cpp2IlInjected.Token(Token = "0x600330A")]
	[Cpp2IlInjected.Address(RVA = "0x700000", Offset = "0x6FF000", VA = "0x180700000")]
	public DespawningChild(GameObject obj, float chance)
	{
	}
}
