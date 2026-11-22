using System;
using Cpp2IlInjected;
using SuperGenius.Lib.Burst.MeshModification;
using Unity.Burst;
using Unity.Collections;
using Unity.Mathematics;
using UnityEngine;

namespace SuperGenius.Lib.Burst.Geometry;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x200030B")]
[BurstCompile]
public struct Bounds
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40010C6")]
	[SerializeField]
	private float3 _center;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC")]
	[Cpp2IlInjected.Token(Token = "0x40010C7")]
	[SerializeField]
	private float3 _extents;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40010C8")]
	private bool _isValid;

	[Cpp2IlInjected.Token(Token = "0x6000F91")]
	[Cpp2IlInjected.Address(RVA = "0x413AD0", Offset = "0x412AD0", VA = "0x180413AD0")]
	public Bounds(UnityEngine.Bounds bounds)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F92")]
	[Cpp2IlInjected.Address(RVA = "0x413B40", Offset = "0x412B40", VA = "0x180413B40")]
	public Bounds(UnityEngine.Bounds bounds, float3 scale)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F93")]
	[Cpp2IlInjected.Address(RVA = "0x413BE0", Offset = "0x412BE0", VA = "0x180413BE0")]
	public Bounds(Bounds bounds, float3 scale)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F94")]
	[Cpp2IlInjected.Address(RVA = "0x413C60", Offset = "0x412C60", VA = "0x180413C60")]
	public Bounds(float3 center, float3 extents)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F95")]
	[Cpp2IlInjected.Address(RVA = "0x413C90", Offset = "0x412C90", VA = "0x180413C90")]
	public Bounds(MeshData meshData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F96")]
	[Cpp2IlInjected.Address(RVA = "0x413F10", Offset = "0x412F10", VA = "0x180413F10")]
	public void UpdateBounds(MeshData meshData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F97")]
	[Cpp2IlInjected.Address(RVA = "0x414190", Offset = "0x413190", VA = "0x180414190")]
	public bool SetMinMax(float3 min, float3 max)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F98")]
	[Cpp2IlInjected.Address(RVA = "0x414290", Offset = "0x413290", VA = "0x180414290")]
	public void Scale(float3 scale)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F99")]
	[Cpp2IlInjected.Address(RVA = "0x4142F0", Offset = "0x4132F0", VA = "0x1804142F0")]
	public float3 Center()
	{
		return default(float3);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F9A")]
	[Cpp2IlInjected.Address(RVA = "0x414310", Offset = "0x413310", VA = "0x180414310")]
	public float3 Extents()
	{
		return default(float3);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F9B")]
	[Cpp2IlInjected.Address(RVA = "0x414330", Offset = "0x413330", VA = "0x180414330")]
	public float3 Max()
	{
		return default(float3);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F9C")]
	[Cpp2IlInjected.Address(RVA = "0x414390", Offset = "0x413390", VA = "0x180414390")]
	public float3 Min()
	{
		return default(float3);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F9D")]
	[Cpp2IlInjected.Address(RVA = "0x4143F0", Offset = "0x4133F0", VA = "0x1804143F0")]
	public float3 Size()
	{
		return default(float3);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F9E")]
	[Cpp2IlInjected.Address(RVA = "0x414440", Offset = "0x413440", VA = "0x180414440")]
	public bool IsValid()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F9F")]
	[Cpp2IlInjected.Address(RVA = "0x414450", Offset = "0x413450", VA = "0x180414450")]
	public bool UpdateValid()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FA0")]
	[Cpp2IlInjected.Address(RVA = "0x414500", Offset = "0x413500", VA = "0x180414500")]
	public static bool IsValid([Unity.Collections.ReadOnly] float3 min, [Unity.Collections.ReadOnly] float3 max)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FA1")]
	[Cpp2IlInjected.Address(RVA = "0x414530", Offset = "0x413530", VA = "0x180414530")]
	public bool Contains(float3 point)
	{
		return default(bool);
	}
}
