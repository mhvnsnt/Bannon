using Cpp2IlInjected;

namespace GB.Data.Loading;

[Cpp2IlInjected.Token(Token = "0x20006B2")]
public static class DebugLogger
{
	[Cpp2IlInjected.Token(Token = "0x6002840")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public static void LogI(string message, params object[] data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002841")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public static void LogW(string message, params object[] data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002842")]
	[Cpp2IlInjected.Address(RVA = "0x617CF0", Offset = "0x616CF0", VA = "0x180617CF0")]
	public static void LogE(string message, params object[] data)
	{
	}
}
