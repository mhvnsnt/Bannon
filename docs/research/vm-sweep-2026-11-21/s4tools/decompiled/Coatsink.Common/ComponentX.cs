using System;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x2000454")]
public static class ComponentX
{
	[Cpp2IlInjected.Token(Token = "0x6001801")]
	[Cpp2IlInjected.Address(RVA = "0x4C35F0", Offset = "0x4C25F0", VA = "0x1804C35F0")]
	public static int GetFirstComponentTypePresent(this GameObject thisGo, [Out] Component component, params Type[] types)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001802")]
	[Cpp2IlInjected.Address(RVA = "0x4C37B0", Offset = "0x4C27B0", VA = "0x1804C37B0")]
	public static int GetFirstComponentTypePresent(this Component thisComp, [Out] Component component, params Type[] types)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001803")]
	[Cpp2IlInjected.Address(RVA = "0x4C3930", Offset = "0x4C2930", VA = "0x1804C3930")]
	public static int GetFirstBehaviourTypePresent(this GameObject thisGo, [Out] Behaviour behaviour, bool includeDisabled = true, params Type[] types)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001804")]
	[Cpp2IlInjected.Address(RVA = "0x4C3B50", Offset = "0x4C2B50", VA = "0x1804C3B50")]
	public static int GetFirstBehaviourTypePresent(this Component thisComp, [Out] Behaviour behaviour, bool includeDisabled = true, params Type[] types)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001805")]
	[Cpp2IlInjected.Address(RVA = "0xB3BD60", Offset = "0xB3AD60", VA = "0x180B3BD60")]
	public static T GetComponentInAscendant<T>(this GameObject go, bool includeSelf = true, int depth = -1) where T : class
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001806")]
	[Cpp2IlInjected.Address(RVA = "0xB3BB40", Offset = "0xB3AB40", VA = "0x180B3BB40")]
	public static T GetComponentInAscendant<T>(this Component comp, bool includeSelf = true, int depth = -1) where T : class
	{
		return null;
	}
}
