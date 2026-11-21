using Cpp2IlInjected;
using Unity.Collections;
using Unity.Mathematics;
using UnityEngine;

namespace SuperGenius.Lib.Burst.Utilities;

[Cpp2IlInjected.Token(Token = "0x20002FA")]
public static class NativeArrayUtilities
{
	[Cpp2IlInjected.Token(Token = "0x6000F45")]
	[Cpp2IlInjected.Address(RVA = "0x408670", Offset = "0x407670", VA = "0x180408670")]
	public static void GetNativeArray(NativeArray<float3> nativeArray, Vector3[] vector3Array)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F46")]
	[Cpp2IlInjected.Address(RVA = "0x408700", Offset = "0x407700", VA = "0x180408700")]
	public static void GetNativeArray(NativeArray<float2> nativeArray, Vector2[] array)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F47")]
	[Cpp2IlInjected.Address(RVA = "0x408780", Offset = "0x407780", VA = "0x180408780")]
	public static void GetNativeArray(NativeArray<int> nativeArray, int[] array)
	{
	}
}
