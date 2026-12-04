using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20001F5")]
public class CommandLineParser
{
	[Cpp2IlInjected.Token(Token = "0x400086C")]
	private static Dictionary<string, string> _CommandLineOptions;

	[Cpp2IlInjected.Token(Token = "0x400086D")]
	private static CommandLineParser _Instance;

	[Cpp2IlInjected.Token(Token = "0x170000EE")]
	public static CommandLineParser Instance
	{
		[Cpp2IlInjected.Token(Token = "0x6000A22")]
		[Cpp2IlInjected.Address(RVA = "0x759F30", Offset = "0x758F30", VA = "0x180759F30")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000A21")]
	[Cpp2IlInjected.Address(RVA = "0x759EF0", Offset = "0x758EF0", VA = "0x180759EF0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A23")]
	[Cpp2IlInjected.Address(RVA = "0x759FC0", Offset = "0x758FC0", VA = "0x180759FC0")]
	private CommandLineParser()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A24")]
	[Cpp2IlInjected.Address(RVA = "0x75A540", Offset = "0x759540", VA = "0x18075A540")]
	public Dictionary<string, string> GetCommandLineOptions()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000A25")]
	[Cpp2IlInjected.Address(RVA = "0x75A580", Offset = "0x759580", VA = "0x18075A580")]
	public bool KeyExists(string arg)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000A26")]
	[Cpp2IlInjected.Address(RVA = "0x75A600", Offset = "0x759600", VA = "0x18075A600")]
	public string GetValueForKey(string arg, bool logging = true)
	{
		return null;
	}
}
