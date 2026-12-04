using System.Collections.Generic;
using System.Runtime.InteropServices;
using System.Text;
using Cpp2IlInjected;
using UnityEngine.Localization;

namespace GB.Data;

[Cpp2IlInjected.Token(Token = "0x20006AA")]
public static class StringLoader
{
	[Cpp2IlInjected.Token(Token = "0x4002217")]
	private const int _maxArgs = 10;

	[Cpp2IlInjected.Token(Token = "0x4002218")]
	private static List<object> _args;

	[Cpp2IlInjected.Token(Token = "0x4002219")]
	private static StringBuilder ms_PlatformStringBuilder;

	[Cpp2IlInjected.Token(Token = "0x400221A")]
	private const string SwitchConventionalPostfix = "_SWITCH";

	[Cpp2IlInjected.Token(Token = "0x600280F")]
	[Cpp2IlInjected.Address(RVA = "0x6148A0", Offset = "0x6138A0", VA = "0x1806148A0")]
	public static string LoadString(string key)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002810")]
	[Cpp2IlInjected.Address(RVA = "0x614F60", Offset = "0x613F60", VA = "0x180614F60")]
	public static string LoadRawString(string key, [Optional] string[] arguments, int startIndex = 0, int count = 0)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002811")]
	[Cpp2IlInjected.Address(RVA = "0x6153C0", Offset = "0x6143C0", VA = "0x1806153C0")]
	private static bool TryLoadStringByPlatform(string pulledString, string key, [Optional] IList<object> args, [Optional] Locale locale)
	{
		return default(bool);
	}
}
