using System;
using System.ComponentModel;
using Cpp2IlInjected;

namespace GB.Gamemodes;

[Cpp2IlInjected.Token(Token = "0x20005C5")]
[Flags]
public enum GameModeEnum
{
	[Cpp2IlInjected.Token(Token = "0x4001DFD")]
	[Description("GAMEMODE_NAME_MELEE")]
	Melee = 1,
	[Cpp2IlInjected.Token(Token = "0x4001DFE")]
	[Description("GAMEMODE_NAME_KOTH")]
	KingOfTheHill = 2,
	[Cpp2IlInjected.Token(Token = "0x4001DFF")]
	[Description("GAMEMODE_NAME_WAVES")]
	Waves = 4,
	[Cpp2IlInjected.Token(Token = "0x4001E00")]
	[Description("GAMEMODE_NAME_CTF")]
	CaptureTheFlag = 8,
	[Cpp2IlInjected.Token(Token = "0x4001E01")]
	[Description("GAMEMODE_NAME_FOOTBALL")]
	Football = 0x10,
	[Cpp2IlInjected.Token(Token = "0x4001E02")]
	[Description("GAMEMODE_NAME_LOBBY")]
	Lobby = 0x20,
	[Cpp2IlInjected.Token(Token = "0x4001E03")]
	[Description("GAMEMODE_NAME_GANG_MELEE")]
	GangMelee = 0x40,
	[Cpp2IlInjected.Token(Token = "0x4001E04")]
	[Description("GAMEMODE_NAME_RUMBLE")]
	Rumble = 0x80,
	[Cpp2IlInjected.Token(Token = "0x4001E05")]
	[Description("GAMEMODE_NAME_BIGFIGHT")]
	BigFight = 0x100
}
