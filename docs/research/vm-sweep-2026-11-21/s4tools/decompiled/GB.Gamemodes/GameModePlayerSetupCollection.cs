using System;
using System.Collections.Generic;
using Cpp2IlInjected;

namespace GB.Gamemodes;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20005CE")]
public class GameModePlayerSetupCollection
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001E1D")]
	public List<GameModePlayerSetup> PlayerSetup;

	[Cpp2IlInjected.Token(Token = "0x600226B")]
	[Cpp2IlInjected.Address(RVA = "0x5B0A90", Offset = "0x5AFA90", VA = "0x1805B0A90")]
	public GameModeNeeds GetNeeds(GameModeEnum mode, bool privateGame, bool isWirelessMode = false)
	{
		return default(GameModeNeeds);
	}

	[Cpp2IlInjected.Token(Token = "0x600226C")]
	[Cpp2IlInjected.Address(RVA = "0x5B0C80", Offset = "0x5AFC80", VA = "0x1805B0C80")]
	public GameModePlayerSetupCollection()
	{
	}
}
