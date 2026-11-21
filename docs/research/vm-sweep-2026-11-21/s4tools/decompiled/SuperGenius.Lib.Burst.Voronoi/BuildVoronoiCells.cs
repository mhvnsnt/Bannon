using Cpp2IlInjected;
using Unity.Burst;
using Unity.Collections;
using Unity.Jobs;
using Unity.Mathematics;

namespace SuperGenius.Lib.Burst.Voronoi;

[Cpp2IlInjected.Token(Token = "0x20002F8")]
[BurstCompile]
public struct BuildVoronoiCells : IJob
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001085")]
	[Unity.Collections.ReadOnly]
	public NativeList<float3> Locations;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001086")]
	[WriteOnly]
	public NativeList<VoronoiPlane> Planes;

	[Cpp2IlInjected.Token(Token = "0x6000F44")]
	[Cpp2IlInjected.Address(RVA = "0x4085A0", Offset = "0x4075A0", VA = "0x1804085A0", Slot = "4")]
	public void Execute()
	{
	}
}
