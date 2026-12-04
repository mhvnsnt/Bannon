using Cpp2IlInjected;

namespace CoreNet.Utils;

[Cpp2IlInjected.Token(Token = "0x20003AB")]
public static class FileIO
{
	[Cpp2IlInjected.Token(Token = "0x60013C8")]
	[Cpp2IlInjected.Address(RVA = "0x48D3B0", Offset = "0x48C3B0", VA = "0x18048D3B0")]
	public static string LoadConfigStringFromFileWithKey(string key)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60013C9")]
	[Cpp2IlInjected.Address(RVA = "0x48D560", Offset = "0x48C560", VA = "0x18048D560")]
	public static string LoadStringFromNonConfigFileWithKey(string key)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60013CA")]
	[Cpp2IlInjected.Address(RVA = "0x48D6F0", Offset = "0x48C6F0", VA = "0x18048D6F0")]
	public static string LoadStringFromFileAtPath(string path)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60013CB")]
	[Cpp2IlInjected.Address(RVA = "0x48D7F0", Offset = "0x48C7F0", VA = "0x18048D7F0")]
	public static void SaveStringToFile(string data, string key)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013CC")]
	[Cpp2IlInjected.Address(RVA = "0x48D800", Offset = "0x48C800", VA = "0x18048D800")]
	private static bool LoadStringFromPersistentDataPath(string key, string result)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60013CD")]
	[Cpp2IlInjected.Address(RVA = "0x48DBC0", Offset = "0x48CBC0", VA = "0x18048DBC0")]
	private static void SaveStringToDataPath(string data, string key)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013CE")]
	[Cpp2IlInjected.Address(RVA = "0x48DEE0", Offset = "0x48CEE0", VA = "0x18048DEE0")]
	private static bool LoadStringFromResources(string key, string result)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60013CF")]
	[Cpp2IlInjected.Address(RVA = "0x48E200", Offset = "0x48D200", VA = "0x18048E200")]
	private static bool LoadTextFileFromPath(string path, string result)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60013D0")]
	[Cpp2IlInjected.Address(RVA = "0x48E460", Offset = "0x48D460", VA = "0x18048E460")]
	private static string GetPersistentPathFromKey(string key)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60013D1")]
	[Cpp2IlInjected.Address(RVA = "0x48E4E0", Offset = "0x48D4E0", VA = "0x18048E4E0")]
	private static string GetResourcePathFromKey(string key)
	{
		return null;
	}
}
