using System;
using Cpp2IlInjected;
using SuperGenius.Lib.Burst.Easing;
using SuperGenius.Lib.Burst.Geometry;
using Unity.Collections;
using Unity.Jobs;
using Unity.Mathematics;

namespace SuperGenius.Lib.Burst.Random;

[Cpp2IlInjected.Token(Token = "0x20002FB")]
public class RandomPointsMinMaxRadiusJob : IDisposable
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400108B")]
	public NativeList<float3> RandomPoints;

	[Cpp2IlInjected.Token(Token = "0x6000F48")]
	[Cpp2IlInjected.Address(RVA = "0x408800", Offset = "0x407800", VA = "0x180408800")]
	public RandomPointsMinMaxRadiusJob(int randomPointsCount = 75)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F49")]
	[Cpp2IlInjected.Address(RVA = "0x4088D0", Offset = "0x4078D0", VA = "0x1804088D0")]
	public JobHandle CreateJob(uint randomSeed, Bounds bounds, float minRadius, float maxRadius, int maxPoints = 75, EaseFuctions.EaseType easeType = EaseFuctions.EaseType.None, bool skipSafetyCheck = false)
	{
		return default(JobHandle);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F4A")]
	[Cpp2IlInjected.Address(RVA = "0x4089F0", Offset = "0x4079F0", VA = "0x1804089F0")]
	public JobHandle CreateJob(uint randomSeed, Bounds bounds, float3 scale, float minRadius, float maxRadius, int maxPoints = 75, EaseFuctions.EaseType easeType = EaseFuctions.EaseType.None, bool skipSafetyCheck = false)
	{
		return default(JobHandle);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F4B")]
	[Cpp2IlInjected.Address(RVA = "0x408BD0", Offset = "0x407BD0", VA = "0x180408BD0")]
	public JobHandle CreateJob(JobHandle dependencies, uint randomSeed, Bounds bounds, float minRadius, float maxRadius, int maxPoints = 75, EaseFuctions.EaseType easeType = EaseFuctions.EaseType.None, bool skipSafetyCheck = false)
	{
		return default(JobHandle);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F4C")]
	[Cpp2IlInjected.Address(RVA = "0x408CF0", Offset = "0x407CF0", VA = "0x180408CF0", Slot = "4")]
	public void Dispose()
	{
	}
}
