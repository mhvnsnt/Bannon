using System;
using System.IO;
using Cpp2IlInjected;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x2000466")]
public static class Extensions
{
	[Cpp2IlInjected.Token(Token = "0x6001892")]
	[Cpp2IlInjected.Address(RVA = "0x4C6670", Offset = "0x4C5670", VA = "0x1804C6670")]
	public static bool TryWrite(this BinaryWriter writer, TypeCode code, primitive pr)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001893")]
	[Cpp2IlInjected.Address(RVA = "0x4C6890", Offset = "0x4C5890", VA = "0x1804C6890")]
	public static bool TryRead(this BinaryReader reader, TypeCode code, primitive pr)
	{
		return default(bool);
	}
}
