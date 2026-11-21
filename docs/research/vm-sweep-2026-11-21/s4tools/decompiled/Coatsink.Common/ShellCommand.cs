using Cpp2IlInjected;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x2000469")]
public static class ShellCommand
{
	[Cpp2IlInjected.Token(Token = "0x600189E")]
	[Cpp2IlInjected.Address(RVA = "0x4C7320", Offset = "0x4C6320", VA = "0x1804C7320")]
	public static bool Exists(string command, bool defaultTo = false)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600189F")]
	[Cpp2IlInjected.Address(RVA = "0x4C7620", Offset = "0x4C6620", VA = "0x1804C7620")]
	public static string ExecuteSync(string command, string args)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60018A0")]
	[Cpp2IlInjected.Address(RVA = "0x4C77B0", Offset = "0x4C67B0", VA = "0x1804C77B0")]
	public static bool ExecuteASync(string command, string args)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60018A1")]
	[Cpp2IlInjected.Address(RVA = "0x4C7900", Offset = "0x4C6900", VA = "0x1804C7900")]
	public static string ExecuteSyncNoException(string command, string args)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60018A2")]
	[Cpp2IlInjected.Address(RVA = "0x4C7A20", Offset = "0x4C6A20", VA = "0x1804C7A20")]
	public static bool ExecuteASyncNoException(string command, string args)
	{
		return default(bool);
	}
}
