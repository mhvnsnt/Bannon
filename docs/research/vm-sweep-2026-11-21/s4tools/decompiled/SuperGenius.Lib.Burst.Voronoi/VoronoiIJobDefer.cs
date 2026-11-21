using Cpp2IlInjected;
using SuperGenius.Lib.Burst.Geometry;
using Unity.Burst;
using Unity.Collections;
using Unity.Jobs;
using Unity.Mathematics;

namespace SuperGenius.Lib.Burst.Voronoi;

[Cpp2IlInjected.Token(Token = "0x20002F7")]
[BurstCompile]
public struct VoronoiIJobDefer : IJobParallelForDefer
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001082")]
	[Unity.Collections.ReadOnly]
	public NativeList<float3> Locations;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001083")]
	[Unity.Collections.ReadOnly]
	public Bounds Bounds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001084")]
	[NativeDisableParallelForRestriction]
	public NativeList<VoronoiPlane> VoronoiPlanes;

	[Cpp2IlInjected.Token(Token = "0x6000F43")]
	[Cpp2IlInjected.Address(RVA = "0x407A00", Offset = "0x406A00", VA = "0x180407A00", Slot = "4")]
	public void Execute(int index)
	{
	}
}
