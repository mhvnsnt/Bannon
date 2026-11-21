using Cpp2IlInjected;

namespace GB.Platform.Lobby.Messages;

[Cpp2IlInjected.Token(Token = "0x200058B")]
internal static class LobbyMessageFlags
{
	[Cpp2IlInjected.Token(Token = "0x4001CCE")]
	public const byte PLAYER_AMOUNT_REQUEST = 1;

	[Cpp2IlInjected.Token(Token = "0x4001CCF")]
	public const byte PLAYER_AMOUNT_UPDATE = 2;

	[Cpp2IlInjected.Token(Token = "0x4001CD0")]
	public const byte PLAYER_VOIP_SEND = 3;

	[Cpp2IlInjected.Token(Token = "0x4001CD1")]
	public const byte PLAYER_VOIP_REQUEST = 4;

	[Cpp2IlInjected.Token(Token = "0x4001CD2")]
	public const byte PLAYER_COSTUMES_UPDATE = 5;

	[Cpp2IlInjected.Token(Token = "0x4001CD3")]
	public const byte PLAYER_COSTUME_SEND = 6;

	[Cpp2IlInjected.Token(Token = "0x4001CD4")]
	public const byte HOST_COUNTDOWN_STATE = 7;

	[Cpp2IlInjected.Token(Token = "0x4001CD5")]
	public const byte LOBBY_INFO = 8;

	[Cpp2IlInjected.Token(Token = "0x4001CD6")]
	public const byte LOBBY_INFO_REQUEST = 9;

	[Cpp2IlInjected.Token(Token = "0x4001CD7")]
	public const byte LOBBY_USER_IP = 10;

	[Cpp2IlInjected.Token(Token = "0x4001CD8")]
	public const byte LOBBY_USER_IP_REQUEST = 11;

	[Cpp2IlInjected.Token(Token = "0x4001CD9")]
	public const byte LOBBY_GAME_EVENT = 13;

	[Cpp2IlInjected.Token(Token = "0x4001CDA")]
	public const byte LOBBY_GAME_NOTIFICATION = 14;

	[Cpp2IlInjected.Token(Token = "0x4001CDB")]
	public const byte LOBBY_COLOUR_REQUEST = 15;

	[Cpp2IlInjected.Token(Token = "0x4001CDC")]
	public const byte LOBBY_COLOUR_UPDATE = 16;

	[Cpp2IlInjected.Token(Token = "0x4001CDD")]
	public const byte LOBBY_PERGE_TRIGGER = 17;

	[Cpp2IlInjected.Token(Token = "0x4001CDE")]
	public const byte LOBBY_GAME_AUDIO_TRIGGER = 18;

	[Cpp2IlInjected.Token(Token = "0x4001CDF")]
	public const byte LOBBY_CLIENT_READY_REQUEST = 19;

	[Cpp2IlInjected.Token(Token = "0x4001CE0")]
	public const byte LOBBY_CLIENT_READY = 20;

	[Cpp2IlInjected.Token(Token = "0x4001CE1")]
	public const byte LOBBY_COMPLETE_PLAYER_STATE = 21;
}
