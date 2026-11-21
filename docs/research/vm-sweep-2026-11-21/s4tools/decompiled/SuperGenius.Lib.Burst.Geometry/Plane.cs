using System;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using Unity.Collections;
using Unity.Mathematics;

namespace SuperGenius.Lib.Burst.Geometry;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x200030C")]
public struct Plane
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40010C9")]
	public float3 Center;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC")]
	[Cpp2IlInjected.Token(Token = "0x40010CA")]
	public float3 Normal;

	[Cpp2IlInjected.Token(Token = "0x6000FA2")]
	[Cpp2IlInjected.Address(RVA = "0x38C3D0", Offset = "0x38B3D0", VA = "0x18038C3D0")]
	public Plane(float3 center, float3 normal)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000FA3")]
	[Cpp2IlInjected.Address(RVA = "0x4145F0", Offset = "0x4135F0", VA = "0x1804145F0")]
	public void CalculateNormal(float3 position)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000FA4")]
	[Cpp2IlInjected.Address(RVA = "0x4146C0", Offset = "0x4136C0", VA = "0x1804146C0")]
	public static bool IsBehind([Unity.Collections.ReadOnly] Plane plane, [Unity.Collections.ReadOnly] float3 point)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FA5")]
	[Cpp2IlInjected.Address(RVA = "0x4147C0", Offset = "0x4137C0", VA = "0x1804147C0")]
	public static bool PlanePlaneIntersection([Unity.Collections.ReadOnly] Plane plane1, [Unity.Collections.ReadOnly] Plane plane2, float3 intersectionPoint, float3 intersectionDirection)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FA6")]
	[Cpp2IlInjected.Address(RVA = "0x4149F0", Offset = "0x4139F0", VA = "0x1804149F0")]
	public static bool LineCast([Unity.Collections.ReadOnly] Plane plane, [Unity.Collections.ReadOnly] float3 linePoint, [Unity.Collections.ReadOnly] float3 lineDirection, float3 intersectionPoint)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FA7")]
	[Cpp2IlInjected.Address(RVA = "0x414BA0", Offset = "0x413BA0", VA = "0x180414BA0")]
	public static bool RayCast([Unity.Collections.ReadOnly] Plane plane, [Unity.Collections.ReadOnly] float3 linePoint, [Unity.Collections.ReadOnly] float3 lineDirection, [Out] float hitDistance, [Unity.Collections.ReadOnly] float distance = 0f)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FA8")]
	[Cpp2IlInjected.Address(RVA = "0x414DA0", Offset = "0x413DA0", VA = "0x180414DA0")]
	public static bool IsOn(Plane plane, float3 vert0)
	{
		return default(bool);
	}
}
