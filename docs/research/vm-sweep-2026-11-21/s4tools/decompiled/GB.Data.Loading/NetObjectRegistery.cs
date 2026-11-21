using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Data.Loading;

[Cpp2IlInjected.Token(Token = "0x20006B7")]
internal static class NetObjectRegistery
{
	[Cpp2IlInjected.Token(Token = "0x400223F")]
	private static List<GameObject> _objects;

	[Cpp2IlInjected.Token(Token = "0x4002240")]
	private static List<int> _counter;

	[Cpp2IlInjected.Token(Token = "0x6002850")]
	[Cpp2IlInjected.Address(RVA = "0x617D50", Offset = "0x616D50", VA = "0x180617D50")]
	static NetObjectRegistery()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002851")]
	[Cpp2IlInjected.Address(RVA = "0x617EA0", Offset = "0x616EA0", VA = "0x180617EA0")]
	public static void Reregister()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002852")]
	[Cpp2IlInjected.Address(RVA = "0x617FF0", Offset = "0x616FF0", VA = "0x180617FF0")]
	public static void Register(GameObject register)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002853")]
	[Cpp2IlInjected.Address(RVA = "0x618280", Offset = "0x617280", VA = "0x180618280")]
	public static void Unregister(GameObject register)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002854")]
	[Cpp2IlInjected.Address(RVA = "0x618530", Offset = "0x617530", VA = "0x180618530")]
	public static string DebugInfo()
	{
		return null;
	}
}
