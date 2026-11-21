using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using SuperGenius.Lib.Burst.Voronoi;
using UnityEngine;

namespace SuperGenius.Lib.Burst.MeshModification;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x2000303")]
public class SplitMeshContainer
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40010B3")]
	public bool IsValid;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40010B4")]
	public GameObject SpawnedMesh;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40010B5")]
	public MeshFilter MeshFilter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40010B6")]
	public Mesh mesh;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40010B7")]
	public List<VoronoiPlane> Planes;

	[Cpp2IlInjected.Token(Token = "0x6000F60")]
	[Cpp2IlInjected.Address(RVA = "0x40D060", Offset = "0x40C060", VA = "0x18040D060")]
	public SplitMeshContainer()
	{
	}
}
