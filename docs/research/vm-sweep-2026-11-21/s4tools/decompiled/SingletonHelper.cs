using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20000BE")]
public class SingletonHelper
{
	[Cpp2IlInjected.Token(Token = "0x60003D5")]
	[Cpp2IlInjected.Address(RVA = "0xBC73E0", Offset = "0xBC63E0", VA = "0x180BC73E0")]
	public static T GetSingleton<T>(bool logError) where T : Object
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60003D6")]
	[Cpp2IlInjected.Address(RVA = "0xBC73D0", Offset = "0xBC63D0", VA = "0x180BC73D0")]
	public static T GetSingleton<T>() where T : Object
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60003D7")]
	[Cpp2IlInjected.Address(RVA = "0xBC7290", Offset = "0xBC6290", VA = "0x180BC7290")]
	public static T[] FindObjectsOfType<T>() where T : Object
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60003D8")]
	[Cpp2IlInjected.Address(RVA = "0xBC7340", Offset = "0xBC6340", VA = "0x180BC7340")]
	public static T[] FindObjectsOfTypeAll<T>() where T : Object
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60003D9")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public SingletonHelper()
	{
	}
}
