using System.Runtime.InteropServices;
using Cpp2IlInjected;
using GB.Networking.Objects;
using UnityEngine.Networking;

namespace Unity;

[StructLayout(3, CharSet = CharSet.Auto)]
[Cpp2IlInjected.Token(Token = "0x20008A9")]
public class GeneratedNetworkCode
{
	[Cpp2IlInjected.Token(Token = "0x60034B9")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public GeneratedNetworkCode()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60034BA")]
	[Cpp2IlInjected.Address(RVA = "0x71D190", Offset = "0x71C190", VA = "0x18071D190")]
	public static void _WriteArrayUInt64_None(NetworkWriter writer, ulong[] value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60034BB")]
	[Cpp2IlInjected.Address(RVA = "0x71D240", Offset = "0x71C240", VA = "0x18071D240")]
	public static ulong[] _ReadArrayUInt64_None(NetworkReader reader)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60034BC")]
	[Cpp2IlInjected.Address(RVA = "0x71D320", Offset = "0x71C320", VA = "0x18071D320")]
	public static void _WriteNetCostumeCloudData_None(NetworkWriter writer, NetCostumeCloudData value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60034BD")]
	[Cpp2IlInjected.Address(RVA = "0x71D390", Offset = "0x71C390", VA = "0x18071D390")]
	public static void _WriteNetCostumeArticle_None(NetworkWriter writer, NetCostumeArticle value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60034BE")]
	[Cpp2IlInjected.Address(RVA = "0x71D3E0", Offset = "0x71C3E0", VA = "0x18071D3E0")]
	public static void _WriteArrayNetCostumeArticle_None(NetworkWriter writer, NetCostumeArticle[] value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60034BF")]
	[Cpp2IlInjected.Address(RVA = "0x71D4B0", Offset = "0x71C4B0", VA = "0x18071D4B0")]
	public static NetCostumeCloudData _ReadNetCostumeCloudData_None(NetworkReader reader)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60034C0")]
	[Cpp2IlInjected.Address(RVA = "0x71D540", Offset = "0x71C540", VA = "0x18071D540")]
	public static NetCostumeArticle _ReadNetCostumeArticle_None(NetworkReader reader)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60034C1")]
	[Cpp2IlInjected.Address(RVA = "0x71D5C0", Offset = "0x71C5C0", VA = "0x18071D5C0")]
	public static NetCostumeArticle[] _ReadArrayNetCostumeArticle_None(NetworkReader reader)
	{
		return null;
	}
}
