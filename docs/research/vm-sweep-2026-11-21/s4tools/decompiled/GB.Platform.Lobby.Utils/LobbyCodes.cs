using Cpp2IlInjected;

namespace GB.Platform.Lobby.Utils;

[Cpp2IlInjected.Token(Token = "0x200057F")]
public static class LobbyCodes
{
	[Cpp2IlInjected.Token(Token = "0x4001CAB")]
	public const string JOIN_REQUEST = "JOIN";

	[Cpp2IlInjected.Token(Token = "0x4001CAC")]
	public const string LEAVE_REQUEST = "LEAVE";

	[Cpp2IlInjected.Token(Token = "0x4001CAD")]
	public const string NO_SPACE = "NO_ROOM";

	[Cpp2IlInjected.Token(Token = "0x4001CAE")]
	public const string CONNECTION_FAIL = "FAILED_HOST_CONNECT";

	[Cpp2IlInjected.Token(Token = "0x4001CAF")]
	public const string BEAST_KICKED = "BEAST_KICKED";

	[Cpp2IlInjected.Token(Token = "0x4001CB0")]
	public const string SYSTEM_CONNECTION_LOST = "SYSTEM_CONNECTION_LOST";

	[Cpp2IlInjected.Token(Token = "0x4001CB1")]
	public const string VERSION_MISSMATCH = "VERSION_MISSMATCH";

	[Cpp2IlInjected.Token(Token = "0x600209B")]
	[Cpp2IlInjected.Address(RVA = "0x599A40", Offset = "0x598A40", VA = "0x180599A40")]
	public static bool NeedsInforming(string code)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600209C")]
	[Cpp2IlInjected.Address(RVA = "0x599BD0", Offset = "0x598BD0", VA = "0x180599BD0")]
	public static string CodeToKey(string error)
	{
		return null;
	}
}
