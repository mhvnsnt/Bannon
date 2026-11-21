using System;
using System.Collections.Generic;
using Cpp2IlInjected;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x2000464")]
public static class CLArguments
{
	[Cpp2IlInjected.Token(Token = "0x4001794")]
	public static Dictionary<string, List<string>> _commandLineArgs;

	[Cpp2IlInjected.Token(Token = "0x17000212")]
	public static Dictionary<string, List<string>> commandLineArgs
	{
		[Cpp2IlInjected.Token(Token = "0x6001886")]
		[Cpp2IlInjected.Address(RVA = "0x4C5140", Offset = "0x4C4140", VA = "0x1804C5140")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001887")]
	[Cpp2IlInjected.Address(RVA = "0x4C5450", Offset = "0x4C4450", VA = "0x1804C5450")]
	public static string GetArgument(string keyname, string defaultValue)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001888")]
	[Cpp2IlInjected.Address(RVA = "0x4C5540", Offset = "0x4C4540", VA = "0x1804C5540")]
	public static string[] GetArgumentsOrNull(string keyname)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001889")]
	[Cpp2IlInjected.Address(RVA = "0x4C5600", Offset = "0x4C4600", VA = "0x1804C5600")]
	public static bool GetArgumentExists(string keyname)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600188A")]
	[Cpp2IlInjected.Address(RVA = "0x4C5670", Offset = "0x4C4670", VA = "0x1804C5670")]
	public static int GetIntArgument(string keyname, int defaultValue)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600188B")]
	[Cpp2IlInjected.Address(RVA = "0xB360A0", Offset = "0xB350A0", VA = "0x180B360A0")]
	public static T FirstOrDefault<T>(this IEnumerable<T> source, Func<T, bool> predicate, T defaultVal)
	{
		return (T)null;
	}

	[Cpp2IlInjected.Token(Token = "0x600188C")]
	[Cpp2IlInjected.Address(RVA = "0x4C5750", Offset = "0x4C4750", VA = "0x1804C5750")]
	public static string Truncate(this string str, int maxLen)
	{
		return null;
	}
}
