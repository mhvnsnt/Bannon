using Cpp2IlInjected;

namespace GB.Networking.Utils;

[Cpp2IlInjected.Token(Token = "0x2000826")]
internal static class GBJSONKeys
{
	[Cpp2IlInjected.Token(Token = "0x400293B")]
	public const string Disconnect_Game_Complete = "DISCONNECT_GAME_COMPLETE";

	[Cpp2IlInjected.Token(Token = "0x400293C")]
	public const string Disconnect_MM_ID_Not_Allowed = "MATCHMAKING_DISCONNECT_ID_NOT_ALLOWED";

	[Cpp2IlInjected.Token(Token = "0x400293D")]
	public const string Disconnect_MM_Invalid_Player_Count = "MATCHMAKING_DISCONNECT_INVALID_PLAYER_COUNT";

	[Cpp2IlInjected.Token(Token = "0x400293E")]
	public const string Disconnect_MM_Players_Left = "MATCHMAKING_ERROR_PLAYERS_LEFT";

	[Cpp2IlInjected.Token(Token = "0x400293F")]
	public const string Disconnect_MM_Players_Failed_To_Connect = "MATCHMAKING_ERROR_PLAYERS_FAILED_TO_CONNECT";
}
