using System.Runtime.InteropServices;
using Cpp2IlInjected;
using SuperGenius.Lib.Burst.Easing;
using SuperGenius.Lib.Burst.Geometry;
using Unity.Burst;
using Unity.Collections;
using Unity.Mathematics;

namespace SuperGenius.Lib.Burst.Random;

[StructLayout(0, Size = 1)]
[Cpp2IlInjected.Token(Token = "0x20002FE")]
[BurstCompile]
public struct RandomPointsMinMaxRadius
{
	[Cpp2IlInjected.Token(Token = "0x20002FF")]
	[BurstCompile]
	private struct CellLocation
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400109D")]
		public int Index;

		[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
		[Cpp2IlInjected.Token(Token = "0x400109E")]
		public int X;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x400109F")]
		public int Y;

		[Cpp2IlInjected.FieldOffset(Offset = "0xC")]
		[Cpp2IlInjected.Token(Token = "0x40010A0")]
		public int Z;

		[Cpp2IlInjected.Token(Token = "0x6000F52")]
		[Cpp2IlInjected.Address(RVA = "0x409AC0", Offset = "0x408AC0", VA = "0x180409AC0")]
		public CellLocation(int index, int x, int y, int z)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000F4F")]
	[Cpp2IlInjected.Address(RVA = "0x408F80", Offset = "0x407F80", VA = "0x180408F80")]
	public static void BuildRandomList([Unity.Collections.ReadOnly] uint RandomSeed, [Unity.Collections.ReadOnly] float MinRadius, [Unity.Collections.ReadOnly] float MaxRadius, [Unity.Collections.ReadOnly] int MaxPoints, [Unity.Collections.ReadOnly] EaseFuctions.EaseType easeType, [Unity.Collections.ReadOnly] bool SkipSafetyCheck, [Unity.Collections.ReadOnly] Bounds Bounds, [WriteOnly] NativeList<float3> RandomPositions)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F50")]
	[Cpp2IlInjected.Address(RVA = "0x4099A0", Offset = "0x4089A0", VA = "0x1804099A0")]
	public static void GridSafetyCheck(float MinRadius, float MaxRadius, float3 size)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F51")]
	[Cpp2IlInjected.Address(RVA = "0x409AB0", Offset = "0x408AB0", VA = "0x180409AB0")]
	private static int GetCellAt(int x, int y, int z, int yLength, int zLength)
	{
		return default(int);
	}
}
