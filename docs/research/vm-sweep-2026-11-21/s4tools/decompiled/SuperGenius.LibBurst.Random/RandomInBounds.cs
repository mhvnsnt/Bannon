using Cpp2IlInjected;
using SuperGenius.Lib.Burst.Geometry;
using Unity.Collections;
using Unity.Jobs;
using Unity.Mathematics;

namespace SuperGenius.LibBurst.Random;

[Cpp2IlInjected.Token(Token = "0x20002F5")]
public struct RandomInBounds : IJob
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x400107E")]
	public uint RandomSeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
	[Cpp2IlInjected.Token(Token = "0x400107F")]
	public Bounds Bounds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001080")]
	public NativeArray<float3> RandomPositions;

	[Cpp2IlInjected.Token(Token = "0x6000F3E")]
	[Cpp2IlInjected.Address(RVA = "0x407290", Offset = "0x406290", VA = "0x180407290", Slot = "4")]
	public void Execute()
	{
	}
}
