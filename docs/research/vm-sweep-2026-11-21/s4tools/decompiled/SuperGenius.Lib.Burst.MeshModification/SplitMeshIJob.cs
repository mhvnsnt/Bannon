using Cpp2IlInjected;
using SuperGenius.Lib.Burst.Geometry;
using Unity.Burst;
using Unity.Collections;
using Unity.Jobs;

namespace SuperGenius.Lib.Burst.MeshModification;

[Cpp2IlInjected.Token(Token = "0x2000305")]
[BurstCompile]
public struct SplitMeshIJob : IJob
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40010BE")]
	[Unity.Collections.ReadOnly]
	public NativeArray<Plane> Planes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40010BF")]
	[Unity.Collections.ReadOnly]
	public MeshData MeshToCut;

	[Cpp2IlInjected.FieldOffset(Offset = "0x118")]
	[Cpp2IlInjected.Token(Token = "0x40010C0")]
	[Unity.Collections.ReadOnly]
	public int InternalMatIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x120")]
	[Cpp2IlInjected.Token(Token = "0x40010C1")]
	public MeshData CutMesh;

	[Cpp2IlInjected.Token(Token = "0x6000F6A")]
	[Cpp2IlInjected.Address(RVA = "0x40EE70", Offset = "0x40DE70", VA = "0x18040EE70", Slot = "4")]
	public void Execute()
	{
	}
}
