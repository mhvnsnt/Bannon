using CS.CorePlatform;
using Coatsink.Platform.Systems.User;
using Cpp2IlInjected;
using GB.Platform.Lobby.Messages;
using GB.UI.Beasts;

namespace GB.Platform.Lobby;

[Cpp2IlInjected.Token(Token = "0x2000576")]
public class LocalBeastMessageSender : LobbyPart
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001C5D")]
	private BeastInfoMesssage[] _beastMessages;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001C5E")]
	private BasePlatformManager _platformCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001C5F")]
	private LobbyPlayerManager _players;

	[Cpp2IlInjected.Token(Token = "0x6002002")]
	[Cpp2IlInjected.Address(RVA = "0x589D70", Offset = "0x588D70", VA = "0x180589D70")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002003")]
	[Cpp2IlInjected.Address(RVA = "0x58A8D0", Offset = "0x5898D0", VA = "0x18058A8D0")]
	private void OnCostumePoolLoaded()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002004")]
	[Cpp2IlInjected.Address(RVA = "0x58B210", Offset = "0x58A210", VA = "0x18058B210")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002005")]
	[Cpp2IlInjected.Address(RVA = "0x58B5A0", Offset = "0x58A5A0", VA = "0x18058B5A0")]
	private void SendCostumes(BaseUserInfo user, LobbyMessage message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002006")]
	[Cpp2IlInjected.Address(RVA = "0x58B790", Offset = "0x58A790", VA = "0x18058B790")]
	public void SendCostumes()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002007")]
	[Cpp2IlInjected.Address(RVA = "0x58B890", Offset = "0x58A890", VA = "0x18058B890")]
	public void SendCostume(int playerID)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002008")]
	[Cpp2IlInjected.Address(RVA = "0x58B980", Offset = "0x58A980", VA = "0x18058B980")]
	private void OnAllawanceChange(BaseUserInfo arg1, int arg2, bool arg3, OnlineID id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002009")]
	[Cpp2IlInjected.Address(RVA = "0x58B9F0", Offset = "0x58A9F0", VA = "0x18058B9F0")]
	private void OnTeamChange(LocalPlayerInfomationCache arg1, int arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600200A")]
	[Cpp2IlInjected.Address(RVA = "0x58BA90", Offset = "0x58AA90", VA = "0x18058BA90")]
	private void StateChange(LocalPlayerInfomationCache arg1, BeastUtils.PlayerState arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600200B")]
	[Cpp2IlInjected.Address(RVA = "0x58BB30", Offset = "0x58AB30", VA = "0x18058BB30")]
	private void CostumeChange(LocalPlayerInfomationCache arg1, int arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600200C")]
	[Cpp2IlInjected.Address(RVA = "0x58BDA0", Offset = "0x58ADA0", VA = "0x18058BDA0")]
	private void ColourChange(LocalPlayerInfomationCache arg1, int arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600200D")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public LocalBeastMessageSender()
	{
	}
}
