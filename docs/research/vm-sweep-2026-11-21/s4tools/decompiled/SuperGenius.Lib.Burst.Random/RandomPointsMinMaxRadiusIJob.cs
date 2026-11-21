using Cpp2IlInjected;
using SuperGenius.Lib.Burst.Easing;
using SuperGenius.Lib.Burst.Geometry;
using Unity.Burst;
using Unity.Collections;
using Unity.Jobs;
using Unity.Mathematics;

namespace SuperGenius.Lib.Burst.Random;

[Cpp2IlInjected.Token(Token = "0x20002FD")]
[BurstCompile]
public struct RandomPointsMinMaxRadiusIJob : IJob
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001095")]
	[Unity.Collections.ReadOnly]
	public uint RandomSeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
	[Cpp2IlInjected.Token(Token = "0x4001096")]
	[Unity.Collections.ReadOnly]
	public Bounds Bounds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001097")]
	[Unity.Collections.ReadOnly]
	public float MinRadius;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4001098")]
	[Unity.Collections.ReadOnly]
	public float MaxRadius;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001099")]
	[Unity.Collections.ReadOnly]
	public int MaxPoints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x400109A")]
	[Unity.Collections.ReadOnly]
	public EaseFuctions.EaseType EaseType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400109B")]
	[Unity.Collections.ReadOnly]
	public bool SkipSafetyCheck;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400109C")]
	[WriteOnly]
	public NativeList<float3> RandomPositions;

	[Cpp2IlInjected.Token(Token = "0x6000F4E")]
	[Cpp2IlInjected.Address(RVA = "0x408F30", Offset = "0x407F30", VA = "0x180408F30", Slot = "4")]
	public void Execute()
	{
	}
}
