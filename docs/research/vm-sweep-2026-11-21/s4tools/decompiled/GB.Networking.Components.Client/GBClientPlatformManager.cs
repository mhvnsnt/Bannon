using CoreNet.Components;
using CoreNet.Objects;
using Cpp2IlInjected;
using GB.Networking.Messages;
using GB.Networking.Objects;
using UnityEngine.Networking;

namespace GB.Networking.Components.Client;

[Cpp2IlInjected.Token(Token = "0x2000873")]
public class GBClientPlatformManager : NetComponent
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002A25")]
	private bool _wantsToLeave;

	[Cpp2IlInjected.FieldOffset(Offset = "0x21")]
	[Cpp2IlInjected.Token(Token = "0x4002A26")]
	private bool _leaving;

	[Cpp2IlInjected.FieldOffset(Offset = "0x22")]
	[Cpp2IlInjected.Token(Token = "0x4002A27")]
	private bool _gameSetup;

	[Cpp2IlInjected.Token(Token = "0x600336E")]
	[Cpp2IlInjected.Address(RVA = "0x705C20", Offset = "0x704C20", VA = "0x180705C20")]
	private new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600336F")]
	[Cpp2IlInjected.Address(RVA = "0x7066A0", Offset = "0x7056A0", VA = "0x1807066A0")]
	private void PlatformEvents_OnSendServerInfoUpdate(byte[] arg1, int arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003370")]
	[Cpp2IlInjected.Address(RVA = "0x706740", Offset = "0x705740", VA = "0x180706740")]
	private void OnPlatformServerUpdate(NetData item)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003371")]
	[Cpp2IlInjected.Address(RVA = "0x7068A0", Offset = "0x7058A0", VA = "0x1807068A0")]
	private void OnAchievementUnlocked(NetAchievementMessage message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003372")]
	[Cpp2IlInjected.Address(RVA = "0x706A20", Offset = "0x705A20", VA = "0x180706A20")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003373")]
	[Cpp2IlInjected.Address(RVA = "0x7073A0", Offset = "0x7063A0", VA = "0x1807073A0")]
	private void OnServerConnectionSet(NetConnection connection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003374")]
	[Cpp2IlInjected.Address(RVA = "0x7078D0", Offset = "0x7068D0", VA = "0x1807078D0")]
	private void BeastUpdate(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003375")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void BeastNothing(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003376")]
	[Cpp2IlInjected.Address(RVA = "0x707B10", Offset = "0x706B10", VA = "0x180707B10")]
	private void GBClientGameRoundEventHandler_RoundStartEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003377")]
	[Cpp2IlInjected.Address(RVA = "0x707B30", Offset = "0x706B30", VA = "0x180707B30")]
	private void GBClientGameRoundEventHandler_GameEndEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003378")]
	[Cpp2IlInjected.Address(RVA = "0x707B50", Offset = "0x706B50", VA = "0x180707B50")]
	private void LobbyJoinedEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003379")]
	[Cpp2IlInjected.Address(RVA = "0x707D80", Offset = "0x706D80", VA = "0x180707D80")]
	private void Quit()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600337A")]
	[Cpp2IlInjected.Address(RVA = "0x707DE0", Offset = "0x706DE0", VA = "0x180707DE0")]
	private void LoadScreenHidden()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600337B")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GBClientPlatformManager()
	{
	}
}
