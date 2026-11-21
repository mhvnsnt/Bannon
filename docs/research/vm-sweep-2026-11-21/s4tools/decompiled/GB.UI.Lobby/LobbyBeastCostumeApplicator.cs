using CS.CorePlatform;
using Coatsink.Platform.Systems.User;
using Cpp2IlInjected;
using GB.Platform.Lobby;
using GB.UI.Beasts;
using UnityEngine;

namespace GB.UI.Lobby;

[Cpp2IlInjected.Token(Token = "0x20006F7")]
public class LobbyBeastCostumeApplicator : BeastCostumeApplicatorBase
{
	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4002363")]
	[SerializeField]
	protected InputMap _joinButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x4002364")]
	[SerializeField]
	protected InputMap _leaveButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x4002365")]
	private bool[] _wantsIn;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
	[Cpp2IlInjected.Token(Token = "0x4002366")]
	private LocalPlayerInfomationCache _CachedLastPlayer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x4002367")]
	private bool _PromptActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x100")]
	[Cpp2IlInjected.Token(Token = "0x4002368")]
	[SerializeField]
	private MenuHandlerGamemodes _matchMaker;

	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x4002369")]
	[SerializeField]
	private LobbyState.Game _gameState;

	[Cpp2IlInjected.Token(Token = "0x6002A2C")]
	[Cpp2IlInjected.Address(RVA = "0x639F30", Offset = "0x638F30", VA = "0x180639F30")]
	private new void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A2D")]
	[Cpp2IlInjected.Address(RVA = "0x63A2C0", Offset = "0x6392C0", VA = "0x18063A2C0")]
	private void LobbyPlayerManager_OnAllawanceChange(BaseUserInfo arg1, int arg2, bool arg3, OnlineID id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A2E")]
	[Cpp2IlInjected.Address(RVA = "0x63A380", Offset = "0x639380", VA = "0x18063A380")]
	protected new void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A2F")]
	[Cpp2IlInjected.Address(RVA = "0x63A4F0", Offset = "0x6394F0", VA = "0x18063A4F0", Slot = "6")]
	protected override bool OnInactive(LocalPlayerInfomationCache player)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A30")]
	[Cpp2IlInjected.Address(RVA = "0x63A760", Offset = "0x639760", VA = "0x18063A760")]
	private void InactiveJoin(LocalPlayerInfomationCache player)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A31")]
	[Cpp2IlInjected.Address(RVA = "0x63A8D0", Offset = "0x6398D0", VA = "0x18063A8D0")]
	private void InactiveLeave(LocalPlayerInfomationCache player)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A32")]
	[Cpp2IlInjected.Address(RVA = "0x63AB10", Offset = "0x639B10", VA = "0x18063AB10", Slot = "4")]
	protected override void applySubmit()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A33")]
	[Cpp2IlInjected.Address(RVA = "0x63ABB0", Offset = "0x639BB0", VA = "0x18063ABB0", Slot = "5")]
	protected override void applyCancel()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A34")]
	[Cpp2IlInjected.Address(RVA = "0x63AC30", Offset = "0x639C30", VA = "0x18063AC30", Slot = "7")]
	protected override bool OnDesigning(LocalPlayerInfomationCache player)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A35")]
	[Cpp2IlInjected.Address(RVA = "0x63AEA0", Offset = "0x639EA0", VA = "0x18063AEA0")]
	private void DesigningJoin(LocalPlayerInfomationCache player)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A36")]
	[Cpp2IlInjected.Address(RVA = "0x63AF00", Offset = "0x639F00", VA = "0x18063AF00")]
	private void DesigningLeave(LocalPlayerInfomationCache player)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A37")]
	[Cpp2IlInjected.Address(RVA = "0x63B080", Offset = "0x63A080", VA = "0x18063B080", Slot = "8")]
	protected override bool OnReady(LocalPlayerInfomationCache player)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A38")]
	[Cpp2IlInjected.Address(RVA = "0x63B230", Offset = "0x63A230", VA = "0x18063B230")]
	private void ReadyLeave(LocalPlayerInfomationCache player)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A39")]
	[Cpp2IlInjected.Address(RVA = "0x63B560", Offset = "0x63A560", VA = "0x18063B560", Slot = "10")]
	protected override void onLobbyStateChange(LocalPlayerInfomationCache player, LobbyState.State newState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A3A")]
	[Cpp2IlInjected.Address(RVA = "0x63B700", Offset = "0x63A700", VA = "0x18063B700", Slot = "13")]
	protected override bool ForceExit()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A3B")]
	[Cpp2IlInjected.Address(RVA = "0x63B720", Offset = "0x63A720", VA = "0x18063B720")]
	private bool MainInGame()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A3C")]
	[Cpp2IlInjected.Address(RVA = "0x63B990", Offset = "0x63A990", VA = "0x18063B990", Slot = "11")]
	protected override void OnExit()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A3D")]
	[Cpp2IlInjected.Address(RVA = "0x63BC20", Offset = "0x63AC20", VA = "0x18063BC20")]
	private void PlatformEvents_OnLobbyLeft()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A3E")]
	[Cpp2IlInjected.Address(RVA = "0x63BC90", Offset = "0x63AC90", VA = "0x18063BC90", Slot = "9")]
	protected override bool IsCostumeChangeAllowed()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A3F")]
	[Cpp2IlInjected.Address(RVA = "0x63BCF0", Offset = "0x63ACF0", VA = "0x18063BCF0", Slot = "14")]
	public override void ColourChange(LocalPlayerInfomationCache player, int change, bool freeOld = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A40")]
	[Cpp2IlInjected.Address(RVA = "0x63BE50", Offset = "0x63AE50", VA = "0x18063BE50")]
	private void PlatformEvents_OnLocalUserChanged(int slot, int localuserID, bool joined)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A41")]
	[Cpp2IlInjected.Address(RVA = "0x63BF10", Offset = "0x63AF10", VA = "0x18063BF10")]
	private void PlatformEvents_OnOnlineCheckCompleteEvent(int arg1, TryOnlineResult arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A42")]
	[Cpp2IlInjected.Address(RVA = "0x63C0C0", Offset = "0x63B0C0", VA = "0x18063C0C0")]
	private bool LastActivePlayer()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A43")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0")]
	private bool DebugKeyPressed(int id)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A44")]
	[Cpp2IlInjected.Address(RVA = "0x63C2C0", Offset = "0x63B2C0", VA = "0x18063C2C0")]
	public LobbyBeastCostumeApplicator()
	{
	}
}
