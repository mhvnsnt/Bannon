using System;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;

namespace SuperGenius.Scripts.Fracture.Utilities;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20002E8")]
public class ShardCollider
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400101B")]
	[SerializeField]
	private ShardColliderType _shardColliderType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400101C")]
	[SerializeField]
	private PhysicMaterial _physicMaterial;

	[Cpp2IlInjected.Token(Token = "0x6000F1F")]
	[Cpp2IlInjected.Address(RVA = "0x4045C0", Offset = "0x4035C0", VA = "0x1804045C0")]
	public void AddCollider(GameObject gameObject)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F20")]
	[Cpp2IlInjected.Address(RVA = "0x404810", Offset = "0x403810", VA = "0x180404810")]
	private void AddBoxCollider(GameObject gameObject, PhysicMaterial physicMaterial)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F21")]
	[Cpp2IlInjected.Address(RVA = "0x404C30", Offset = "0x403C30", VA = "0x180404C30")]
	private void AddSphereCollider(GameObject gameObject, [Optional] PhysicMaterial physicMaterial)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F22")]
	[Cpp2IlInjected.Address(RVA = "0x404CD0", Offset = "0x403CD0", VA = "0x180404CD0")]
	private void AddMeshCollider(GameObject gameObject, bool convex, [Optional] PhysicMaterial physicMaterial)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F23")]
	[Cpp2IlInjected.Address(RVA = "0x404FA0", Offset = "0x403FA0", VA = "0x180404FA0")]
	public ShardCollider()
	{
	}
}
