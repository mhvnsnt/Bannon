using Cpp2IlInjected;

namespace CoreNet.Utils;

[Cpp2IlInjected.Token(Token = "0x20003B7")]
public static class URIUtils
{
	[Cpp2IlInjected.Token(Token = "0x4001515")]
	public static readonly char QUERY_CHAR;

	[Cpp2IlInjected.Token(Token = "0x4001516")]
	public static readonly char APPEND_CHAR;

	[Cpp2IlInjected.Token(Token = "0x4001517")]
	public static readonly char[] TRIM_CHARS;

	[Cpp2IlInjected.Token(Token = "0x60013F9")]
	[Cpp2IlInjected.Address(RVA = "0x48F930", Offset = "0x48E930", VA = "0x18048F930")]
	public static string IPToURI(string ip)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60013FA")]
	[Cpp2IlInjected.Address(RVA = "0x48FA00", Offset = "0x48EA00", VA = "0x18048FA00")]
	public static void AppendPath(string uri, string path)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013FB")]
	[Cpp2IlInjected.Address(RVA = "0x48FAF0", Offset = "0x48EAF0", VA = "0x18048FAF0")]
	public static void AppendQuery(string uri, string key, string value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013FC")]
	[Cpp2IlInjected.Address(RVA = "0x48FC10", Offset = "0x48EC10", VA = "0x18048FC10")]
	private static void AppendQuery(string uri, char token, string key, string value)
	{
	}
}
