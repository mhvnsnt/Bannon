using CS.CorePlatform;
using Coatsink.Platform.Systems.User;
using Cpp2IlInjected;
using GB.UI.Beasts;

namespace GB.Platform.Lobby;

[Cpp2IlInjected.Token(Token = "0x2000575")]
public class LocalAccountManager : LobbyPart
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001C5B")]
	private int[] _lockedBeasts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001C5C")]
	private bool _drawInspector;

	[Cpp2IlInjected.Token(Token = "0x6001FF7")]
	[Cpp2IlInjected.Address(RVA = "0x5882B0", Offset = "0x5872B0", VA = "0x1805882B0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FF8")]
	[Cpp2IlInjected.Address(RVA = "0x588690", Offset = "0x587690", VA = "0x180588690")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FF9")]
	[Cpp2IlInjected.Address(RVA = "0x588840", Offset = "0x587840", VA = "0x180588840")]
	private void PlatformPermissionChanged(int slot, int localuserID, bool allowed)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FFA")]
	[Cpp2IlInjected.Address(RVA = "0x588990", Offset = "0x587990", VA = "0x180588990")]
	private void LobbyPermissionChanged(BaseUserInfo user, int controllerId, bool arg3, OnlineID id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FFB")]
	[Cpp2IlInjected.Address(RVA = "0x588B30", Offset = "0x587B30", VA = "0x180588B30")]
	private void ControllerOwnerChanged(int slot, int localuserID, bool joined)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FFC")]
	[Cpp2IlInjected.Address(RVA = "0x588B70", Offset = "0x587B70", VA = "0x180588B70")]
	public void KickLocalPlayer(int slot)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FFD")]
	[Cpp2IlInjected.Address(RVA = "0x588FC0", Offset = "0x587FC0", VA = "0x180588FC0")]
	private void LocalBeastTaken(LocalPlayerInfomationCache arg1, BeastUtils.PlayerState arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FFE")]
	[Cpp2IlInjected.Address(RVA = "0x5890C0", Offset = "0x5880C0", VA = "0x1805890C0", Slot = "4")]
	public override void ClearData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FFF")]
	[Cpp2IlInjected.Address(RVA = "0x589120", Offset = "0x588120", VA = "0x180589120")]
	public void ForceAllTo(int id = -1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002000")]
	[Cpp2IlInjected.Address(RVA = "0x589180", Offset = "0x588180", VA = "0x180589180", Slot = "5")]
	public override void DrawInspector()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002001")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public LocalAccountManager()
	{
	}
}
