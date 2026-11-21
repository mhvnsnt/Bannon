using System;
using System.Collections.Generic;
using System.IO;
using System.Runtime.InteropServices;
using System.Text;
using Cpp2IlInjected;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x200046A")]
public static class StringX
{
	[Cpp2IlInjected.Token(Token = "0x60018A3")]
	[Cpp2IlInjected.Address(RVA = "0x4C7AF0", Offset = "0x4C6AF0", VA = "0x1804C7AF0")]
	public static string StringSplitIntoLines(string text, int maxCharsInLine)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60018A4")]
	[Cpp2IlInjected.Address(RVA = "0x4C7CB0", Offset = "0x4C6CB0", VA = "0x1804C7CB0")]
	public static string RemoveUpToChar(this string str, char chr, bool includeChar = false)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60018A5")]
	[Cpp2IlInjected.Address(RVA = "0x4C7D20", Offset = "0x4C6D20", VA = "0x1804C7D20")]
	public static bool IsNullOrWhiteSpace(string str)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60018A6")]
	[Cpp2IlInjected.Address(RVA = "0x4C7DD0", Offset = "0x4C6DD0", VA = "0x1804C7DD0")]
	public static void AddFormat(this IList<string> stringList, string format, params object[] args)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60018A7")]
	[Cpp2IlInjected.Address(RVA = "0x4C7E50", Offset = "0x4C6E50", VA = "0x1804C7E50")]
	public static string PrettyName(this Type type)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60018A8")]
	[Cpp2IlInjected.Address(RVA = "0x4C7F10", Offset = "0x4C6F10", VA = "0x1804C7F10")]
	public static void AppendPrettyName(this StringBuilder builder, Type type)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60018A9")]
	[Cpp2IlInjected.Address(RVA = "0x4C81E0", Offset = "0x4C71E0", VA = "0x1804C81E0")]
	public static int WriteCropped(this TextWriter writer, int size, string str)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x60018AA")]
	[Cpp2IlInjected.Address(RVA = "0x4C8280", Offset = "0x4C7280", VA = "0x1804C8280")]
	public static void WriteFixed(this TextWriter writer, int size, string str)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60018AB")]
	[Cpp2IlInjected.Address(RVA = "0x4C8370", Offset = "0x4C7370", VA = "0x1804C8370")]
	public static void WriteFixed(this TextWriter writer, int size, string format, object arg0, [Optional] object arg1, [Optional] object arg2, [Optional] object arg3)
	{
	}
}
