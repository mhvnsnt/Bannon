using System;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using Unity.Burst;
using Unity.Mathematics;

[StructLayout(0, Size = 1)]
[Cpp2IlInjected.Token(Token = "0x200025A")]
[BurstCompile]
public struct GertsnerHelpers
{
	[Cpp2IlInjected.Token(Token = "0x200025B")]
	public delegate void VectorSin_00000BEA_0024PostfixBurstDelegate([In] float4 v, [Out] float4 vSin);

	[Cpp2IlInjected.Token(Token = "0x200025C")]
	internal static class VectorSin_00000BEA_0024BurstDirectCall
	{
		[Cpp2IlInjected.Token(Token = "0x4000C42")]
		private static IntPtr Pointer;

		[Cpp2IlInjected.Token(Token = "0x4000C43")]
		private static IntPtr DeferredCompilation;

		[Cpp2IlInjected.Token(Token = "0x6000C54")]
		[Cpp2IlInjected.Address(RVA = "0x7A2F30", Offset = "0x7A1F30", VA = "0x1807A2F30")]
		[BurstDiscard]
		private static void GetFunctionPointerDiscard(IntPtr P_0)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000C55")]
		[Cpp2IlInjected.Address(RVA = "0x7A3060", Offset = "0x7A2060", VA = "0x1807A3060")]
		private static IntPtr GetFunctionPointer()
		{
			return default(IntPtr);
		}

		[Cpp2IlInjected.Token(Token = "0x6000C56")]
		[Cpp2IlInjected.Address(RVA = "0x7A31C0", Offset = "0x7A21C0", VA = "0x1807A31C0")]
		public static void Constructor()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000C57")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public static void Initialize()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000C59")]
		[Cpp2IlInjected.Address(RVA = "0x7A3270", Offset = "0x7A2270", VA = "0x1807A3270")]
		public static void Invoke([In] float4 v, [Out] float4 vSin)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200025D")]
	public delegate void VectorCos_00000BEB_0024PostfixBurstDelegate([In] float4 v, [Out] float4 vCos);

	[Cpp2IlInjected.Token(Token = "0x200025E")]
	internal static class VectorCos_00000BEB_0024BurstDirectCall
	{
		[Cpp2IlInjected.Token(Token = "0x4000C44")]
		private static IntPtr Pointer;

		[Cpp2IlInjected.Token(Token = "0x4000C45")]
		private static IntPtr DeferredCompilation;

		[Cpp2IlInjected.Token(Token = "0x6000C5E")]
		[Cpp2IlInjected.Address(RVA = "0x7A3580", Offset = "0x7A2580", VA = "0x1807A3580")]
		[BurstDiscard]
		private static void GetFunctionPointerDiscard(IntPtr P_0)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000C5F")]
		[Cpp2IlInjected.Address(RVA = "0x7A36B0", Offset = "0x7A26B0", VA = "0x1807A36B0")]
		private static IntPtr GetFunctionPointer()
		{
			return default(IntPtr);
		}

		[Cpp2IlInjected.Token(Token = "0x6000C60")]
		[Cpp2IlInjected.Address(RVA = "0x7A3810", Offset = "0x7A2810", VA = "0x1807A3810")]
		public static void Constructor()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000C61")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public static void Initialize()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000C63")]
		[Cpp2IlInjected.Address(RVA = "0x7A38C0", Offset = "0x7A28C0", VA = "0x1807A38C0")]
		public static void Invoke([In] float4 v, [Out] float4 vCos)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200025F")]
	public delegate void GerstnerOffset4_00000BEC_0024PostfixBurstDelegate([In] float2 xzVtx, [In] float4 steepness, [In] float4 amp, [In] float4 freq, [In] float4 speed, [In] float4 dirAB, [In] float4 dirCD, [Out] float3 offsets);

	[Cpp2IlInjected.Token(Token = "0x2000260")]
	internal static class GerstnerOffset4_00000BEC_0024BurstDirectCall
	{
		[Cpp2IlInjected.Token(Token = "0x4000C46")]
		private static IntPtr Pointer;

		[Cpp2IlInjected.Token(Token = "0x4000C47")]
		private static IntPtr DeferredCompilation;

		[Cpp2IlInjected.Token(Token = "0x6000C68")]
		[Cpp2IlInjected.Address(RVA = "0x7A3D90", Offset = "0x7A2D90", VA = "0x1807A3D90")]
		[BurstDiscard]
		private static void GetFunctionPointerDiscard(IntPtr P_0)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000C69")]
		[Cpp2IlInjected.Address(RVA = "0x7A3EC0", Offset = "0x7A2EC0", VA = "0x1807A3EC0")]
		private static IntPtr GetFunctionPointer()
		{
			return default(IntPtr);
		}

		[Cpp2IlInjected.Token(Token = "0x6000C6A")]
		[Cpp2IlInjected.Address(RVA = "0x7A4020", Offset = "0x7A3020", VA = "0x1807A4020")]
		public static void Constructor()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000C6B")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public static void Initialize()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000C6D")]
		[Cpp2IlInjected.Address(RVA = "0x7A40D0", Offset = "0x7A30D0", VA = "0x1807A40D0")]
		public static void Invoke([In] float2 xzVtx, [In] float4 steepness, [In] float4 amp, [In] float4 freq, [In] float4 speed, [In] float4 dirAB, [In] float4 dirCD, [Out] float3 offsets)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000261")]
	public delegate void GetWavePosition_00000BED_0024PostfixBurstDelegate([In] float2 position, [In] float2 time, float fadeStart, float fadeEnd, float waveCount, float waveDistance, [In] float4 waveDirection, float waveSteepness, int maxWaveCount, [In] float3 cameraPos, [Out] float3 wavePosOut);

	[Cpp2IlInjected.Token(Token = "0x2000262")]
	internal static class GetWavePosition_00000BED_0024BurstDirectCall
	{
		[Cpp2IlInjected.Token(Token = "0x4000C48")]
		private static IntPtr Pointer;

		[Cpp2IlInjected.Token(Token = "0x4000C49")]
		private static IntPtr DeferredCompilation;

		[Cpp2IlInjected.Token(Token = "0x6000C72")]
		[Cpp2IlInjected.Address(RVA = "0x7A45B0", Offset = "0x7A35B0", VA = "0x1807A45B0")]
		[BurstDiscard]
		private static void GetFunctionPointerDiscard(IntPtr P_0)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000C73")]
		[Cpp2IlInjected.Address(RVA = "0x7A46E0", Offset = "0x7A36E0", VA = "0x1807A46E0")]
		private static IntPtr GetFunctionPointer()
		{
			return default(IntPtr);
		}

		[Cpp2IlInjected.Token(Token = "0x6000C74")]
		[Cpp2IlInjected.Address(RVA = "0x7A4840", Offset = "0x7A3840", VA = "0x1807A4840")]
		public static void Constructor()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000C75")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public static void Initialize()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000C77")]
		[Cpp2IlInjected.Address(RVA = "0x7A48F0", Offset = "0x7A38F0", VA = "0x1807A48F0")]
		public static void Invoke([In] float2 position, [In] float2 time, float fadeStart, float fadeEnd, float waveCount, float waveDistance, [In] float4 waveDirection, float waveSteepness, int maxWaveCount, [In] float3 cameraPos, [Out] float3 wavePosOut)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000C48")]
	[Cpp2IlInjected.Address(RVA = "0x7A2290", Offset = "0x7A1290", VA = "0x1807A2290")]
	[BurstCompile]
	private static void VectorSin([In] float4 v, [Out] float4 vSin)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C49")]
	[Cpp2IlInjected.Address(RVA = "0x7A22F0", Offset = "0x7A12F0", VA = "0x1807A22F0")]
	[BurstCompile]
	private static void VectorCos([In] float4 v, [Out] float4 vCos)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C4A")]
	[Cpp2IlInjected.Address(RVA = "0x7A2350", Offset = "0x7A1350", VA = "0x1807A2350")]
	[BurstCompile]
	private static void GerstnerOffset4([In] float2 xzVtx, [In] float4 steepness, [In] float4 amp, [In] float4 freq, [In] float4 speed, [In] float4 dirAB, [In] float4 dirCD, [Out] float3 offsets)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C4B")]
	[Cpp2IlInjected.Address(RVA = "0x7A23E0", Offset = "0x7A13E0", VA = "0x1807A23E0")]
	[BurstCompile]
	public static void GetWavePosition([In] float2 position, [In] float2 time, float fadeStart, float fadeEnd, float waveCount, float waveDistance, [In] float4 waveDirection, float waveSteepness, int maxWaveCount, [In] float3 cameraPos, [Out] float3 wavePosOut)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C4C")]
	[Cpp2IlInjected.Address(RVA = "0x7A2470", Offset = "0x7A1470", VA = "0x1807A2470")]
	[BurstCompile]
	public static void VectorSin_0024BurstManaged([In] float4 v, [Out] float4 vSin)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C4D")]
	[Cpp2IlInjected.Address(RVA = "0x7A2510", Offset = "0x7A1510", VA = "0x1807A2510")]
	[BurstCompile]
	public static void VectorCos_0024BurstManaged([In] float4 v, [Out] float4 vCos)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C4E")]
	[Cpp2IlInjected.Address(RVA = "0x7A25B0", Offset = "0x7A15B0", VA = "0x1807A25B0")]
	[BurstCompile]
	public static void GerstnerOffset4_0024BurstManaged([In] float2 xzVtx, [In] float4 steepness, [In] float4 amp, [In] float4 freq, [In] float4 speed, [In] float4 dirAB, [In] float4 dirCD, [Out] float3 offsets)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C4F")]
	[Cpp2IlInjected.Address(RVA = "0x7A29F0", Offset = "0x7A19F0", VA = "0x1807A29F0")]
	[BurstCompile]
	public static void GetWavePosition_0024BurstManaged([In] float2 position, [In] float2 time, float fadeStart, float fadeEnd, float waveCount, float waveDistance, [In] float4 waveDirection, float waveSteepness, int maxWaveCount, [In] float3 cameraPos, [Out] float3 wavePosOut)
	{
	}
}
