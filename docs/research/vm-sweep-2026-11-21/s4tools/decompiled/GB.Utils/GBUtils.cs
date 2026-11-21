using System.Collections.Generic;
using Cpp2IlInjected;
using GB.Networking.Objects;

namespace GB.Utils;

[Cpp2IlInjected.Token(Token = "0x20007E1")]
public static class GBUtils
{
	[Cpp2IlInjected.Token(Token = "0x40027FF")]
	private const char RAWTEXT_CODE_START = '\u0002';

	[Cpp2IlInjected.Token(Token = "0x4002800")]
	private const char RAWTEXT_CODE_END = '\u0003';

	[Cpp2IlInjected.Token(Token = "0x4002801")]
	public const int PARACARRIER_MAX = 10;

	[Cpp2IlInjected.Token(Token = "0x4002802")]
	public static string[] PARACARRIER_DATA;

	[Cpp2IlInjected.Token(Token = "0x4002803")]
	private static int _paraCarrier_Point;

	[Cpp2IlInjected.Token(Token = "0x4002804")]
	public static readonly List<string> NoUserSafeScenes;

	[Cpp2IlInjected.Token(Token = "0x4002805")]
	public static readonly List<string> NoneGamePlayScenes;

	[Cpp2IlInjected.Token(Token = "0x6003056")]
	[Cpp2IlInjected.Address(RVA = "0x6D7630", Offset = "0x6D6630", VA = "0x1806D7630")]
	public static bool IsHeadlessMode()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6003057")]
	[Cpp2IlInjected.Address(RVA = "0x6D7680", Offset = "0x6D6680", VA = "0x1806D7680")]
	public static string StringConvert(string convert)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003058")]
	[Cpp2IlInjected.Address(RVA = "0x6D7720", Offset = "0x6D6720", VA = "0x1806D7720")]
	private static string ReadPart(string target, int point, bool para)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003059")]
	[Cpp2IlInjected.Address(RVA = "0x6D78D0", Offset = "0x6D68D0", VA = "0x1806D78D0")]
	private static string ReadRawPart(string target, int point)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600305A")]
	[Cpp2IlInjected.Address(RVA = "0x6D7DC0", Offset = "0x6D6DC0", VA = "0x1806D7DC0")]
	private static string ReadLocPart(string target, int point)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600305B")]
	[Cpp2IlInjected.Address(RVA = "0x6D8170", Offset = "0x6D7170", VA = "0x1806D8170")]
	public static string RawTextWrap(string text)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600305C")]
	[Cpp2IlInjected.Address(RVA = "0x6D81C0", Offset = "0x6D71C0", VA = "0x1806D81C0")]
	public static string GetName(NetBeast beast, NetPlatform platform)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600305D")]
	[Cpp2IlInjected.Address(RVA = "0x6D8580", Offset = "0x6D7580", VA = "0x1806D8580")]
	public static string ColourFromBeast(NetBeast beast)
	{
		return null;
	}
}
