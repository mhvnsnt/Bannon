using System.Runtime.InteropServices;
using Cpp2IlInjected;
using SuperGenius.Lib.Burst.Geometry;
using Unity.Burst;
using Unity.Collections;
using Unity.Mathematics;

namespace SuperGenius.Lib.Burst.MeshModification;

[StructLayout(0, Size = 1)]
[Cpp2IlInjected.Token(Token = "0x2000306")]
[BurstCompile]
public struct MeshCut
{
	[Cpp2IlInjected.Token(Token = "0x6000F6B")]
	[Cpp2IlInjected.Address(RVA = "0x40F290", Offset = "0x40E290", VA = "0x18040F290")]
	public static void PlantCutAndFill([Unity.Collections.ReadOnly] MeshData uncutMesh, MeshData cutMesh, [Unity.Collections.ReadOnly] Plane cutPlane, int fillSubMesh = 0)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F6C")]
	[Cpp2IlInjected.Address(RVA = "0x40F2F0", Offset = "0x40E2F0", VA = "0x18040F2F0")]
	public static void PlaneCut([Unity.Collections.ReadOnly] MeshData uncutMesh, MeshData cutMesh, [Unity.Collections.ReadOnly] Plane cutPlane)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F6D")]
	[Cpp2IlInjected.Address(RVA = "0x410FF0", Offset = "0x40FFF0", VA = "0x180410FF0")]
	public static void FillHole(MeshData cutMesh, float3 normal, int subMesh = 0)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F6E")]
	[Cpp2IlInjected.Address(RVA = "0x4124C0", Offset = "0x4114C0", VA = "0x1804124C0")]
	private static void AddTriangle([Unity.Collections.ReadOnly] MeshData readLocation, [WriteOnly] MeshData writeLocation, int index0, int index1, int index2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F6F")]
	[Cpp2IlInjected.Address(RVA = "0x412910", Offset = "0x411910", VA = "0x180412910")]
	private static float3 VertToPlane([Unity.Collections.ReadOnly] Plane plane, int vert0Index, int vert1Index, [Unity.Collections.ReadOnly] MeshData readLocation, [WriteOnly] MeshData writeLocation)
	{
		return default(float3);
	}
}
