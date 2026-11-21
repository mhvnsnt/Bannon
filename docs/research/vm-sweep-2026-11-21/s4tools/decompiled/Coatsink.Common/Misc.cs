using System.IO;
using Cpp2IlInjected;
using UnityEngine;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x2000461")]
public static class Misc
{
	[Cpp2IlInjected.Token(Token = "0x6001878")]
	[Cpp2IlInjected.Address(RVA = "0xB906A0", Offset = "0xB8F6A0", VA = "0x180B906A0")]
	public static T OrIfNull<T>(this T objA, T objB) where T : Object
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001879")]
	[Cpp2IlInjected.Address(RVA = "0xB90650", Offset = "0xB8F650", VA = "0x180B90650")]
	public static bool IsOneOf<T>(this T tThis, params T[] tParams) where T : class
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600187A")]
	[Cpp2IlInjected.Address(RVA = "0xB23DB0", Offset = "0xB22DB0", VA = "0x180B23DB0")]
	public static void Swap<T>(T a, T b)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600187B")]
	[Cpp2IlInjected.Address(RVA = "0x4C4140", Offset = "0x4C3140", VA = "0x1804C4140")]
	public static void CopyTo(this Stream input, Stream output, byte[] buffer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600187C")]
	[Cpp2IlInjected.Address(RVA = "0x4C41D0", Offset = "0x4C31D0", VA = "0x1804C41D0")]
	public static void MeshDeepCopy(Mesh destMesh, Mesh srcMesh)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600187D")]
	[Cpp2IlInjected.Address(RVA = "0x4C4850", Offset = "0x4C3850", VA = "0x1804C4850")]
	public static void TryMakeFTPFolder(string url)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600187E")]
	[Cpp2IlInjected.Address(RVA = "0x4C4CB0", Offset = "0x4C3CB0", VA = "0x1804C4CB0")]
	public static void TryCopyLocalFileToFTP(string path, string url)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600187F")]
	[Cpp2IlInjected.Address(RVA = "0xB90700", Offset = "0xB8F700", VA = "0x180B90700")]
	public static T PushTo<T>(this T lt, T rt)
	{
		return (T)null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001880")]
	[Cpp2IlInjected.Address(RVA = "0x4C50C0", Offset = "0x4C40C0", VA = "0x1804C50C0")]
	public static string ExtractStreamingAssetsToDataPath(string filepathInStreamingAssets)
	{
		return null;
	}
}
