using Cpp2IlInjected;

namespace GB.Networking.Messaging;

[Cpp2IlInjected.Token(Token = "0x200085B")]
public static class MessageCodes
{
	[Cpp2IlInjected.Token(Token = "0x40029D2")]
	public const short NET_PLATFORM_BASE_USER_RECEIVE = 1100;

	[Cpp2IlInjected.Token(Token = "0x40029D3")]
	public const short NET_PLATFORM_STEAM_TICKET_REQUEST = 1101;

	[Cpp2IlInjected.Token(Token = "0x40029D4")]
	public const short NET_PLATFORM_STEAM_TICKET = 1102;

	[Cpp2IlInjected.Token(Token = "0x40029D5")]
	public const short NET_PLATFORM_STEAM_EXIT = 1103;

	[Cpp2IlInjected.Token(Token = "0x40029D6")]
	public const short NET_GAME_PRE_ROUND_START = 1104;

	[Cpp2IlInjected.Token(Token = "0x40029D7")]
	public const short NET_GAME_ROUND_START = 1105;

	[Cpp2IlInjected.Token(Token = "0x40029D8")]
	public const short NET_GAME_PRE_ROUND_END = 1106;

	[Cpp2IlInjected.Token(Token = "0x40029D9")]
	public const short NET_GAME_ROUND_END = 1107;

	[Cpp2IlInjected.Token(Token = "0x40029DA")]
	public const short NET_GAME_PRE_END = 1108;

	[Cpp2IlInjected.Token(Token = "0x40029DB")]
	public const short NET_GAME_END = 1109;

	[Cpp2IlInjected.Token(Token = "0x40029DC")]
	public const short NET_SERVER_TEXT_MESSAGE = 1110;

	[Cpp2IlInjected.Token(Token = "0x40029DD")]
	public const short NET_SERVER_JOIN_IN_PROGRESS = 1111;

	[Cpp2IlInjected.Token(Token = "0x40029DE")]
	public const short NET_CLIENT_ALTERED_VOIP_STATE = 1112;

	[Cpp2IlInjected.Token(Token = "0x40029DF")]
	public const short NET_CLIENT_REQUEST_IMMEDIATE_CLEANUP = 1113;

	[Cpp2IlInjected.Token(Token = "0x40029E0")]
	public const short NET_GANG_BASE_USER_RECEIVE = 1114;

	[Cpp2IlInjected.Token(Token = "0x40029E1")]
	public const short NET_POSTROUND_BEGIN = 1115;

	[Cpp2IlInjected.Token(Token = "0x40029E2")]
	public const short NET_NEW_LEVEL_SELECTED = 1116;

	[Cpp2IlInjected.Token(Token = "0x40029E3")]
	public const short NET_TRIGGER_BEAST_DEATH_SOUND = 1117;

	[Cpp2IlInjected.Token(Token = "0x40029E4")]
	public const short NET_NEW_MODE_SELECTED = 1119;

	[Cpp2IlInjected.Token(Token = "0x40029E5")]
	public const short NET_PLATFORM_SERVER_UPDATE = 1125;

	[Cpp2IlInjected.Token(Token = "0x40029E6")]
	public const short NET_PLATFORM_CHAT_UPDATE = 1126;

	[Cpp2IlInjected.Token(Token = "0x40029E7")]
	public const short NET_SPAWN_OBJECT = 1120;

	[Cpp2IlInjected.Token(Token = "0x40029E8")]
	public const short NET_SPAWN_ACTOR = 1121;

	[Cpp2IlInjected.Token(Token = "0x40029E9")]
	public const short NET_CLIENT_PAUSE_STATE_CHANGED = 1122;

	[Cpp2IlInjected.Token(Token = "0x40029EA")]
	public const short NET_ACHIEVEMENT_UNLOCK = 1123;

	[Cpp2IlInjected.Token(Token = "0x40029EB")]
	public const short NET_SERVER_AUDIO = 1124;

	[Cpp2IlInjected.Token(Token = "0x40029EC")]
	public const short NET_REQUEST_SINGLE_DISCONNECT = 1130;

	[Cpp2IlInjected.Token(Token = "0x40029ED")]
	public const short NET_GAMEMODE_UTIL_MESSAGE_START = 1500;

	[Cpp2IlInjected.Token(Token = "0x40029EE")]
	public const short NET_GAMEMODE_UTIL_MESSAGE_END = 1600;
}
