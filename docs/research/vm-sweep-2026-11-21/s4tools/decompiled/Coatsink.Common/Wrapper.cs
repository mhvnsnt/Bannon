using System;
using Cpp2IlInjected;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x2000462")]
public static class Wrapper
{
	[Cpp2IlInjected.Token(Token = "0x6001881")]
	[Cpp2IlInjected.Address(RVA = "0xBE1830", Offset = "0xBE0830", VA = "0x180BE1830")]
	public static Wrapper<T> AroundA<T>() where T : class
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001882")]
	[Cpp2IlInjected.Address(RVA = "0xB5F3D0", Offset = "0xB5E3D0", VA = "0x180B5F3D0")]
	public static Wrapper<T> Around<T>(T valIn)
	{
		return null;
	}
}
[Serializable]
[Cpp2IlInjected.Token(Token = "0x2000463")]
public class Wrapper<T>
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001793")]
	public T val;

	[Cpp2IlInjected.Token(Token = "0x6001883")]
	[Cpp2IlInjected.Address(RVA = "0x385220", Offset = "0x384220", VA = "0x180385220")]
	public Wrapper(T valIn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001884")]
	[Cpp2IlInjected.Address(RVA = "0x41CF10", Offset = "0x41BF10", VA = "0x18041CF10")]
	public static explicit operator T(Wrapper<T> wrapper)
	{
		return (T)null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001885")]
	[Cpp2IlInjected.Address(RVA = "0xE4CB60", Offset = "0xE4BB60", VA = "0x180E4CB60", Slot = "3")]
	public override string ToString()
	{
		return null;
	}
}
