using Cpp2IlInjected;
using GB.Platform.Lobby;

namespace GB.Platform;

[Cpp2IlInjected.Token(Token = "0x200054A")]
public class PlatformManager
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001B84")]
	private LobbyManager _LobbyManager;

	[Cpp2IlInjected.Token(Token = "0x17000298")]
	public LobbyManager LobbyManager
	{
		[Cpp2IlInjected.Token(Token = "0x6001E78")]
		[Cpp2IlInjected.Address(RVA = "0x566720", Offset = "0x565720", VA = "0x180566720")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001E79")]
	[Cpp2IlInjected.Address(RVA = "0x566840", Offset = "0x565840", VA = "0x180566840")]
	public PlatformManager()
	{
	}
}
