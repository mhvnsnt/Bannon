using System;
using System.Collections.Generic;
using System.Reflection;
using Cpp2IlInjected;
using UnityEngine;

namespace Utils;

[Cpp2IlInjected.Token(Token = "0x2000313")]
public static class ComponentUtils
{
	[Cpp2IlInjected.Token(Token = "0x6000FBF")]
	[Cpp2IlInjected.Address(RVA = "0xB3BA10", Offset = "0xB3AA10", VA = "0x180B3BA10")]
	public static void RemoveAll<T>(this GameObject target) where T : MonoBehaviour
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000FC0")]
	[Cpp2IlInjected.Address(RVA = "0x416280", Offset = "0x415280", VA = "0x180416280")]
	public static void RemoveAllExcept(this GameObject target, List<Type> whitelist)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000FC1")]
	[Cpp2IlInjected.Address(RVA = "0x416510", Offset = "0x415510", VA = "0x180416510")]
	public static void CopyComponentsFrom(this GameObject to, GameObject from)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000FC2")]
	[Cpp2IlInjected.Address(RVA = "0x416960", Offset = "0x415960", VA = "0x180416960")]
	public static Component GetCopyOf(this Component comp, Component other)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000FC3")]
	[Cpp2IlInjected.Address(RVA = "0x416B60", Offset = "0x415B60", VA = "0x180416B60")]
	public static Component AddComponent(this GameObject go, Component toAdd)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000FC4")]
	[Cpp2IlInjected.Address(RVA = "0xB3B780", Offset = "0xB3A780", VA = "0x180B3B780")]
	public static T GetCopyOf<T>(this Component comp, T other) where T : Component
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000FC5")]
	[Cpp2IlInjected.Address(RVA = "0xB3B730", Offset = "0xB3A730", VA = "0x180B3B730")]
	public static T AddComponent<T>(this GameObject go, T toAdd) where T : Component
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000FC6")]
	[Cpp2IlInjected.Address(RVA = "0x416C00", Offset = "0x415C00", VA = "0x180416C00")]
	public static PropertyInfo[] GetPublicProperties(this Type type)
	{
		return null;
	}
}
