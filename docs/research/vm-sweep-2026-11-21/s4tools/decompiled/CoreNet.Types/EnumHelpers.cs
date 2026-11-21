using Cpp2IlInjected;

namespace CoreNet.Types;

[Cpp2IlInjected.Token(Token = "0x200038D")]
public static class EnumHelpers
{
	[Cpp2IlInjected.Token(Token = "0x60012F4")]
	[Cpp2IlInjected.Address(RVA = "0x483440", Offset = "0x482440", VA = "0x180483440")]
	public static string GetMapNameFromMapID(int mapID)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60012F5")]
	[Cpp2IlInjected.Address(RVA = "0x483490", Offset = "0x482490", VA = "0x180483490")]
	public static string GetModeNameFromModeID(short modeID)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60012F6")]
	[Cpp2IlInjected.Address(RVA = "0x4834E0", Offset = "0x4824E0", VA = "0x1804834E0")]
	public static FilterMapMask GetMapIDFromName(string name)
	{
		return default(FilterMapMask);
	}

	[Cpp2IlInjected.Token(Token = "0x60012F7")]
	[Cpp2IlInjected.Address(RVA = "0x483B00", Offset = "0x482B00", VA = "0x180483B00")]
	public static FilterModeMask GetModeIDFromName(string name)
	{
		return default(FilterModeMask);
	}
}
