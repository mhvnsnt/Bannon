using Cpp2IlInjected;
using SuperGenius.Lib.Burst.Easing;
using SuperGenius.Lib.Burst.Geometry;
using Unity.Burst;
using Unity.Collections;
using Unity.Jobs;
using Unity.Mathematics;

namespace SuperGenius.Lib.Burst.Random;

[Cpp2IlInjected.Token(Token = "0x20002FC")]
[BurstCompile]
public struct RandomPointsMinMaxRadiusWithScaleIJob : IJob
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x400108C")]
	[Unity.Collections.ReadOnly]
	public uint RandomSeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
	[Cpp2IlInjected.Token(Token = "0x400108D")]
	[Unity.Collections.ReadOnly]
	public Bounds Bounds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400108E")]
	[Unity.Collections.ReadOnly]
	public float3 Scale;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x400108F")]
	[Unity.Collections.ReadOnly]
	public float MinRadius;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001090")]
	[Unity.Collections.ReadOnly]
	public float MaxRadius;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4001091")]
	[Unity.Collections.ReadOnly]
	public int MaxPoints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001092")]
	[Unity.Collections.ReadOnly]
	public EaseFuctions.EaseType EaseType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4001093")]
	[Unity.Collections.ReadOnly]
	public bool SkipSafetyCheck;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001094")]
	public NativeList<float3> RandomPositions;

	[Cpp2IlInjected.Token(Token = "0x6000F4D")]
	[Cpp2IlInjected.Address(RVA = "0x408D30", Offset = "0x407D30", VA = "0x180408D30", Slot = "4")]
	public void Execute()
	{
	}
}
