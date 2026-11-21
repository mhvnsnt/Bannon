using System;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Utils;

[Cpp2IlInjected.Token(Token = "0x20007DE")]
public static class EnumUtils
{
	[Cpp2IlInjected.Token(Token = "0x20007DF")]
	public class EnumFlagsAttribute : PropertyAttribute
	{
		[Cpp2IlInjected.Token(Token = "0x6003054")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public EnumFlagsAttribute()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6003052")]
	[Cpp2IlInjected.Address(RVA = "0x6D7470", Offset = "0x6D6470", VA = "0x1806D7470")]
	public static bool HasFlag(this Enum self, Enum checkValue)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6003053")]
	[Cpp2IlInjected.Address(RVA = "0xB49BF0", Offset = "0xB48BF0", VA = "0x180B49BF0")]
	public static T ParseEnum<T>(string value)
	{
		return (T)null;
	}
}
