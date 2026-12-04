using System.Collections.Generic;
using Cpp2IlInjected;

[Cpp2IlInjected.Token(Token = "0x200009C")]
public static class SVN
{
	[Cpp2IlInjected.Token(Token = "0x200009D")]
	public struct Info
	{
		[Cpp2IlInjected.Token(Token = "0x4000204")]
		private static readonly char[] lineSplit;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4000205")]
		public readonly string path;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4000206")]
		public readonly string workingCopyRootPath;

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000207")]
		public readonly string url;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4000208")]
		public readonly string relativeUrl;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4000209")]
		public readonly string repositoryRoot;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400020A")]
		public readonly string repositoryRootUUID;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x400020B")]
		public readonly int revision;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x400020C")]
		public readonly string nodeKind;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x400020D")]
		public readonly string schedule;

		[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
		[Cpp2IlInjected.Token(Token = "0x400020E")]
		public readonly string lastChangedAuthor;

		[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
		[Cpp2IlInjected.Token(Token = "0x400020F")]
		public readonly int lastChangedRevision;

		[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
		[Cpp2IlInjected.Token(Token = "0x4000210")]
		public readonly string lastChangedDate;

		[Cpp2IlInjected.Token(Token = "0x60002E0")]
		[Cpp2IlInjected.Address(RVA = "0x3E3630", Offset = "0x3E2630", VA = "0x1803E3630")]
		public Info(string svnInfoOutput)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x4000203")]
	public static readonly bool supported;

	[Cpp2IlInjected.Token(Token = "0x60002D8")]
	[Cpp2IlInjected.Address(RVA = "0x3E2710", Offset = "0x3E1710", VA = "0x1803E2710")]
	static SVN()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60002D9")]
	[Cpp2IlInjected.Address(RVA = "0x3E2770", Offset = "0x3E1770", VA = "0x1803E2770")]
	public static string RunSVNCommand(string command, string args, int timeoutMS = int.MaxValue)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60002DA")]
	[Cpp2IlInjected.Address(RVA = "0x3E2940", Offset = "0x3E1940", VA = "0x1803E2940")]
	public static Info GetInfo(string path)
	{
		return default(Info);
	}

	[Cpp2IlInjected.Token(Token = "0x60002DB")]
	[Cpp2IlInjected.Address(RVA = "0x3E2A00", Offset = "0x3E1A00", VA = "0x1803E2A00")]
	public static bool NeedsLock(string path)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60002DC")]
	[Cpp2IlInjected.Address(RVA = "0x3E2AA0", Offset = "0x3E1AA0", VA = "0x1803E2AA0")]
	public static string Lock(params string[] paths)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60002DD")]
	[Cpp2IlInjected.Address(RVA = "0x3E2D60", Offset = "0x3E1D60", VA = "0x1803E2D60")]
	public static string Unlock(params string[] paths)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60002DE")]
	[Cpp2IlInjected.Address(RVA = "0x3E3020", Offset = "0x3E2020", VA = "0x1803E3020")]
	public static string Delete(params string[] paths)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60002DF")]
	[Cpp2IlInjected.Address(RVA = "0x3E32E0", Offset = "0x3E22E0", VA = "0x1803E32E0")]
	public static Dictionary<string, string> SVNInfo()
	{
		return null;
	}
}
