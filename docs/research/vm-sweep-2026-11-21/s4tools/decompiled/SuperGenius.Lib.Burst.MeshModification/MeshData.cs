using Cpp2IlInjected;
using Unity.Burst;
using Unity.Collections;
using Unity.Mathematics;
using UnityEngine;

namespace SuperGenius.Lib.Burst.MeshModification;

[Cpp2IlInjected.Token(Token = "0x2000302")]
[BurstCompile]
public struct MeshData
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40010A2")]
	public NativeList<float3> Verts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40010A3")]
	public NativeList<float3> Norms;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40010A4")]
	public NativeList<float2> UVs;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40010A5")]
	public NativeList<float3> BoundryEdges;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40010A6")]
	public int SubIndexCount;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40010A7")]
	public NativeList<int> SubIndex0;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40010A8")]
	public NativeList<int> SubIndex1;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40010A9")]
	public NativeList<int> SubIndex2;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x40010AA")]
	public NativeList<int> SubIndex3;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x40010AB")]
	public NativeList<int> SubIndex4;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x40010AC")]
	public NativeList<int> SubIndex5;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x40010AD")]
	public NativeList<int> SubIndex6;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x40010AE")]
	public NativeList<int> SubIndex7;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x40010AF")]
	public NativeList<int> SubIndex8;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x40010B0")]
	public NativeList<int> SubIndex9;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x40010B1")]
	public NativeList<int> SubIndex10;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x40010B2")]
	public NativeArray<float3> Offset;

	[Cpp2IlInjected.Token(Token = "0x6000F56")]
	[Cpp2IlInjected.Address(RVA = "0x409D60", Offset = "0x408D60", VA = "0x180409D60")]
	public MeshData(int vertCount, Allocator allocator, int subIndexCount = 1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F57")]
	[Cpp2IlInjected.Address(RVA = "0x40A5D0", Offset = "0x4095D0", VA = "0x18040A5D0")]
	public MeshData(Mesh mesh, Allocator allocator)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F58")]
	[Cpp2IlInjected.Address(RVA = "0x40C130", Offset = "0x40B130", VA = "0x18040C130")]
	public void SetSubIndexCount(int count)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F59")]
	[Cpp2IlInjected.Address(RVA = "0x40C150", Offset = "0x40B150", VA = "0x18040C150")]
	public void AddSubMeshIndex(int submesh, int value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F5A")]
	[Cpp2IlInjected.Address(RVA = "0x40C250", Offset = "0x40B250", VA = "0x18040C250")]
	public int GetSubMeshIndexLength(int submesh)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F5B")]
	[Cpp2IlInjected.Address(RVA = "0x40C330", Offset = "0x40B330", VA = "0x18040C330")]
	public int GetSubMeshIndexValue(int submesh, int index)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F5C")]
	[Cpp2IlInjected.Address(RVA = "0x40C4B0", Offset = "0x40B4B0", VA = "0x18040C4B0")]
	public bool isValid()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F5D")]
	[Cpp2IlInjected.Address(RVA = "0x40C500", Offset = "0x40B500", VA = "0x18040C500")]
	public Mesh GetMesh()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000F5E")]
	[Cpp2IlInjected.Address(RVA = "0x40CB40", Offset = "0x40BB40", VA = "0x18040CB40")]
	public void Clear()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F5F")]
	[Cpp2IlInjected.Address(RVA = "0x40CF00", Offset = "0x40BF00", VA = "0x18040CF00")]
	public void Dispose()
	{
	}
}
