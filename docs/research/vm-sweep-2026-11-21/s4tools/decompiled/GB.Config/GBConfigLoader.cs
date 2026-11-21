using Cpp2IlInjected;
using GB.Gamemodes;

namespace GB.Config;

[Cpp2IlInjected.Token(Token = "0x20007D5")]
public class GBConfigLoader
{
	[Cpp2IlInjected.Token(Token = "0x600302F")]
	[Cpp2IlInjected.Address(RVA = "0x6D4D70", Offset = "0x6D3D70", VA = "0x1806D4D70")]
	public static RotationConfig LoadRotationConfig(string name, bool canUseCLAOverride = true)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003030")]
	[Cpp2IlInjected.Address(RVA = "0x6D5300", Offset = "0x6D4300", VA = "0x1806D5300")]
	public static RotationConfig CreateRotationConfig(string[] levels, GameModeEnum mode, int wins, bool random, int time, int score = 0)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003031")]
	[Cpp2IlInjected.Address(RVA = "0x6D5510", Offset = "0x6D4510", VA = "0x1806D5510")]
	public static RotationConfig CreateRotationConfig(string levelName, string modeName, int wins, int timeLimit = 300)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003032")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public GBConfigLoader()
	{
	}
}
