using Cpp2IlInjected;

namespace CoreNet.Messaging;

[Cpp2IlInjected.Token(Token = "0x20003D8")]
public static class MessageCodes
{
	[Cpp2IlInjected.Token(Token = "0x400156A")]
	public const short NO_SYNC = -1;

	[Cpp2IlInjected.Token(Token = "0x400156B")]
	public const short MODEL_ITEM_NET_INT = 200;

	[Cpp2IlInjected.Token(Token = "0x400156C")]
	public const short MODEL_COLLECTION_NET_INT = 201;

	[Cpp2IlInjected.Token(Token = "0x400156D")]
	public const short MODEL_ITEM_NET_FLOAT = 202;

	[Cpp2IlInjected.Token(Token = "0x400156E")]
	public const short MODEL_COLLECTION_NET_FLOAT = 203;

	[Cpp2IlInjected.Token(Token = "0x400156F")]
	public const short MODEL_ITEM_NET_STRING = 204;

	[Cpp2IlInjected.Token(Token = "0x4001570")]
	public const short MODEL_COLLECTION_NET_STRING = 205;

	[Cpp2IlInjected.Token(Token = "0x4001571")]
	public const short MODEL_COLLECTION_NET_MEMBER = 210;

	[Cpp2IlInjected.Token(Token = "0x4001572")]
	public const short MODEL_COLLECTION_NET_PLAYER = 211;

	[Cpp2IlInjected.Token(Token = "0x4001573")]
	public const short MODEL_COLLECTION_NET_PLATFORM = 212;

	[Cpp2IlInjected.Token(Token = "0x4001574")]
	public const short NET_EXIT_REASON = 300;

	[Cpp2IlInjected.Token(Token = "0x4001575")]
	public const short NET_MEMBER_AUTH_REQUEST = 301;

	[Cpp2IlInjected.Token(Token = "0x4001576")]
	public const short NET_MEMBER_AUTH_REPLY = 302;

	[Cpp2IlInjected.Token(Token = "0x4001577")]
	public const short NET_MEMBER_REQUEST_PLAYERS = 303;

	[Cpp2IlInjected.Token(Token = "0x4001578")]
	public const short NET_MEMBER_PLAYERS = 304;

	[Cpp2IlInjected.Token(Token = "0x4001579")]
	public const short NET_MEMBER_SETUP_STATE = 305;

	[Cpp2IlInjected.Token(Token = "0x400157A")]
	public const short NET_SCENE_CLIENT_LOADED = 306;

	[Cpp2IlInjected.Token(Token = "0x400157B")]
	public const short NET_SERVER_LOW_TIME = 309;

	[Cpp2IlInjected.Token(Token = "0x400157C")]
	public const short NET_CATCH_UP_REQUEST = 600;

	[Cpp2IlInjected.Token(Token = "0x400157D")]
	public const short NET_CATCH_UP_COMPLETE = 601;

	[Cpp2IlInjected.Token(Token = "0x400157E")]
	public const short NET_ROUND_EVENT_ALL_CLIENTS_LOADED = 700;

	[Cpp2IlInjected.Token(Token = "0x400157F")]
	public const short NET_ROUND_EVENT_GAME_SETUP = 702;

	[Cpp2IlInjected.Token(Token = "0x4001580")]
	public const short NET_ROUND_EVENT_GAME_START = 703;

	[Cpp2IlInjected.Token(Token = "0x4001581")]
	public const short NET_ROUND_EVENT_GAME_END = 704;

	[Cpp2IlInjected.Token(Token = "0x4001582")]
	public const short NET_ROUND_EVENT_POST_GAME_END = 705;

	[Cpp2IlInjected.Token(Token = "0x4001583")]
	public const short NET_ROUND_EVENT_PRE_LEVEL_LOAD = 707;

	[Cpp2IlInjected.Token(Token = "0x4001584")]
	public const short NET_ROUND_EVENT_CLIENT_JOINED = 708;

	[Cpp2IlInjected.Token(Token = "0x4001585")]
	public const short MODEL_ITEM_DEBUG_INFO = 901;

	[Cpp2IlInjected.Token(Token = "0x4001586")]
	public const short DEBUG_LOG_MESSAGE = 902;
}
