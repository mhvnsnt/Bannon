using System;
using Cpp2IlInjected;

namespace GB.Gamemodes;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20005CD")]
public class GameModePlayerSetup
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001E17")]
	public GameModeEnum mode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
	[Cpp2IlInjected.Token(Token = "0x4001E18")]
	public GameModeNeeds publicNeeds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4001E19")]
	public bool hasPrivate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x25")]
	[Cpp2IlInjected.Token(Token = "0x4001E1A")]
	public bool hasWirelessNeeds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001E1B")]
	public GameModeNeeds privateNeeds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001E1C")]
	public GameModeNeeds wirelessNeeds;

	[Cpp2IlInjected.Token(Token = "0x6002269")]
	[Cpp2IlInjected.Address(RVA = "0x5B0990", Offset = "0x5AF990", VA = "0x1805B0990")]
	public GameModeNeeds GetNeeds(bool privateGame, bool isWirelessMode = false)
	{
		return default(GameModeNeeds);
	}

	[Cpp2IlInjected.Token(Token = "0x600226A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public GameModePlayerSetup()
	{
	}
}
