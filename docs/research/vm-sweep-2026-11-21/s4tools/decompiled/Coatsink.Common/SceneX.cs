using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x2000468")]
public static class SceneX
{
	[Cpp2IlInjected.Token(Token = "0x600189B")]
	[Cpp2IlInjected.Address(RVA = "0x4C7150", Offset = "0x4C6150", VA = "0x1804C7150")]
	public static bool IsAncestorOf(this Component a, Component c)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600189C")]
	[Cpp2IlInjected.Address(RVA = "0xBC4D70", Offset = "0xBC3D70", VA = "0x180BC4D70")]
	public static Component GetClosestInAncestry<TA, TB>(this Component c, [Out] TA aa, [Out] TB ab, bool includeSelf) where TA : Component where TB : Component
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600189D")]
	[Cpp2IlInjected.Address(RVA = "0x4C7230", Offset = "0x4C6230", VA = "0x1804C7230")]
	public static void SetLocalPosY(this Transform xform, float y)
	{
	}
}
