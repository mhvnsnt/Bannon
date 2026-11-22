using System;
using Cpp2IlInjected;
using SuperGenius.Lib.Burst.Geometry;
using Unity.Collections;
using Unity.Jobs;
using Unity.Mathematics;

namespace SuperGenius.Lib.Burst.Voronoi;

[Cpp2IlInjected.Token(Token = "0x20002F6")]
public class BruteVoronoiJob : IDisposable
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001081")]
	public NativeList<VoronoiPlane> VoronoiPlanes;

	[Cpp2IlInjected.Token(Token = "0x6000F3F")]
	[Cpp2IlInjected.Address(RVA = "0x407500", Offset = "0x406500", VA = "0x180407500")]
	public BruteVoronoiJob(int plansCount = 400)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F40")]
	[Cpp2IlInjected.Address(RVA = "0x4075D0", Offset = "0x4065D0", VA = "0x1804075D0")]
	public JobHandle CreateJob(Bounds bounds, NativeList<float3> points)
	{
		return default(JobHandle);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F41")]
	[Cpp2IlInjected.Address(RVA = "0x4077C0", Offset = "0x4067C0", VA = "0x1804077C0")]
	public JobHandle CreateJob(JobHandle dependency, Bounds bounds, NativeList<float3> points)
	{
		return default(JobHandle);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F42")]
	[Cpp2IlInjected.Address(RVA = "0x4079C0", Offset = "0x4069C0", VA = "0x1804079C0", Slot = "4")]
	public void Dispose()
	{
	}
}
