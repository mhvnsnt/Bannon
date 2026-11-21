using System.Collections.Generic;
using Cpp2IlInjected;
using SuperGenius.Lib.Burst.Geometry;
using Unity.Collections;
using Unity.Jobs;
using UnityEngine;

namespace SuperGenius.Lib.Burst.MeshModification;

[Cpp2IlInjected.Token(Token = "0x2000304")]
public class SplitMeshJob
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40010B8")]
	public MeshData _meshData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x118")]
	[Cpp2IlInjected.Token(Token = "0x40010B9")]
	public List<MeshData> _newMesh;

	[Cpp2IlInjected.FieldOffset(Offset = "0x120")]
	[Cpp2IlInjected.Token(Token = "0x40010BA")]
	private List<NativeArray<SuperGenius.Lib.Burst.Geometry.Plane>> _planLists;

	[Cpp2IlInjected.FieldOffset(Offset = "0x128")]
	[Cpp2IlInjected.Token(Token = "0x40010BB")]
	private Material[] _mats;

	[Cpp2IlInjected.FieldOffset(Offset = "0x130")]
	[Cpp2IlInjected.Token(Token = "0x40010BC")]
	private Material _innerMat;

	[Cpp2IlInjected.FieldOffset(Offset = "0x138")]
	[Cpp2IlInjected.Token(Token = "0x40010BD")]
	private List<SplitMeshContainer> _splitMeshContainers;

	[Cpp2IlInjected.Token(Token = "0x6000F61")]
	[Cpp2IlInjected.Address(RVA = "0x40D130", Offset = "0x40C130", VA = "0x18040D130")]
	public JobHandle CreateJob(Mesh mesh, Material[] mats, List<SplitMeshContainer> edges, bool centerPivot = false, int innerMaterialIndex = 0)
	{
		return default(JobHandle);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F62")]
	[Cpp2IlInjected.Address(RVA = "0x40D250", Offset = "0x40C250", VA = "0x18040D250")]
	public JobHandle CreateJob(MeshData mesh, Material[] mats, List<SplitMeshContainer> edges, bool centerPivot = false, int innerMaterialIndex = 0)
	{
		return default(JobHandle);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F63")]
	[Cpp2IlInjected.Address(RVA = "0x40DB30", Offset = "0x40CB30", VA = "0x18040DB30")]
	public void SpawnMeshes(Transform parent)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F64")]
	[Cpp2IlInjected.Address(RVA = "0x40DD50", Offset = "0x40CD50", VA = "0x18040DD50")]
	public void SpawnMeshes(GameObject prefab, Transform parent)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F65")]
	[Cpp2IlInjected.Address(RVA = "0x40E210", Offset = "0x40D210", VA = "0x18040E210")]
	public void SpawnMeshes()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F66")]
	[Cpp2IlInjected.Address(RVA = "0x40E410", Offset = "0x40D410", VA = "0x18040E410")]
	public void BuildMeshes()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F67")]
	[Cpp2IlInjected.Address(RVA = "0x40E6B0", Offset = "0x40D6B0", VA = "0x18040E6B0")]
	private void SpawnMesh(GameObject go, int meshIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F68")]
	[Cpp2IlInjected.Address(RVA = "0x40EB50", Offset = "0x40DB50", VA = "0x18040EB50")]
	public void Dispose()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F69")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public SplitMeshJob()
	{
	}
}
