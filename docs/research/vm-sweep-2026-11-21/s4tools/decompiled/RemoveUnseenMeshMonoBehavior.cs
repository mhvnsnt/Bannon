using System.Collections.Generic;
using Costumes;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000054")]
public class RemoveUnseenMeshMonoBehavior : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000128")]
	public bool run;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000129")]
	public GameObject RootMesh;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400012A")]
	public RemoveUnseenMesh RemoveUnseenMesh;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400012B")]
	public List<RemoveUnseenMesh.MeshiesToReduce> MeshiesToReduces;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400012C")]
	private List<RemoveUnseenMesh.MeshiesToReduce> CleanedMeshiesToReduces;

	[Cpp2IlInjected.Token(Token = "0x60001AA")]
	[Cpp2IlInjected.Address(RVA = "0x3D5240", Offset = "0x3D4240", VA = "0x1803D5240")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60001AB")]
	[Cpp2IlInjected.Address(RVA = "0x3D5280", Offset = "0x3D4280", VA = "0x1803D5280")]
	public RemoveUnseenMeshMonoBehavior()
	{
	}
}
