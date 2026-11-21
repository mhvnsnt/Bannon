using System;
using System.Reflection;
using Cpp2IlInjected;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x2000467")]
public static class ReflectionX
{
	[Cpp2IlInjected.Token(Token = "0x6001894")]
	[Cpp2IlInjected.Address(RVA = "0x4C6AD0", Offset = "0x4C5AD0", VA = "0x1804C6AD0")]
	public static FieldInfo[] GetPublicInstFields(this object obj)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001895")]
	[Cpp2IlInjected.Address(RVA = "0x4C6B10", Offset = "0x4C5B10", VA = "0x1804C6B10")]
	public static bool IsSubclassOfRawGeneric(this Type type, Type rawGenericType)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001896")]
	[Cpp2IlInjected.Address(RVA = "0xBAA2E0", Offset = "0xBA92E0", VA = "0x180BAA2E0")]
	public static bool HasAttr<T>(this MemberInfo element, bool inherit = false) where T : Attribute
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001897")]
	[Cpp2IlInjected.Address(RVA = "0xBAA210", Offset = "0xBA9210", VA = "0x180BAA210")]
	public static T GetAttr<T>(this MemberInfo element, bool inherit = false) where T : Attribute
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001898")]
	[Cpp2IlInjected.Address(RVA = "0x4C6C60", Offset = "0x4C5C60", VA = "0x1804C6C60")]
	public static bool IsBacking(this FieldInfo field)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001899")]
	[Cpp2IlInjected.Address(RVA = "0x4C6CA0", Offset = "0x4C5CA0", VA = "0x1804C6CA0")]
	public static PropertyInfo GetBackedProperty(this FieldInfo field)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600189A")]
	[Cpp2IlInjected.Address(RVA = "0x4C6DE0", Offset = "0x4C5DE0", VA = "0x1804C6DE0")]
	public static int PrimitiveSize(this Type type)
	{
		return default(int);
	}
}
