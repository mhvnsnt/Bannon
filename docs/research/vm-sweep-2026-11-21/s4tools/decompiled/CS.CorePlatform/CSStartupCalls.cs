using System;
using System.Collections.Generic;
using System.IO;
using System.Runtime.InteropServices;
using Coatsink.Platform;
using Coatsink.Platform.Systems;
using Coatsink.Platform.Utils;
using Cpp2IlInjected;

namespace CS.CorePlatform;

[Cpp2IlInjected.Token(Token = "0x20004E6")]
public static class CSStartupCalls
{
	[Cpp2IlInjected.Token(Token = "0x400197F")]
	private static IPlatformCore _core;

	[Cpp2IlInjected.Token(Token = "0x4001980")]
	public static Debug.Level DebugLevel;

	[Cpp2IlInjected.Token(Token = "0x4001981")]
	public static string[] ConnectionChannels;

	[Cpp2IlInjected.Token(Token = "0x4001982")]
	private static Dictionary<string, int> connectionPorts;

	[Cpp2IlInjected.Token(Token = "0x4001983")]
	private static Dictionary<string, bool> connectionTypes;

	[Cpp2IlInjected.Token(Token = "0x4001984")]
	private static StreamWriter _debugstringFile;

	[Cpp2IlInjected.Token(Token = "0x6001BA9")]
	[Cpp2IlInjected.Address(RVA = "0x504540", Offset = "0x503540", VA = "0x180504540")]
	public static TaskResult<bool> Initialize()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001BAA")]
	[Cpp2IlInjected.Address(RVA = "0x504910", Offset = "0x503910", VA = "0x180504910")]
	private static IPlatformCore SetupSteam([Out] TaskResult<bool> task)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001BAB")]
	[Cpp2IlInjected.Address(RVA = "0x504B10", Offset = "0x503B10", VA = "0x180504B10")]
	private static void CheckError(Debug.Level arg1, string arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BAC")]
	[Cpp2IlInjected.Address(RVA = "0x504F90", Offset = "0x503F90", VA = "0x180504F90")]
	private static void LogLine(string line, Action<string> log)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BAD")]
	[Cpp2IlInjected.Address(RVA = "0x505250", Offset = "0x504250", VA = "0x180505250")]
	public static void Destroy()
	{
	}
}
