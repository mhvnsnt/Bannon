using Coatsink.Platform;
using Coatsink.Platform.Systems.User;
using Cpp2IlInjected;

namespace CS.CorePlatform.CSPlatform;

[Cpp2IlInjected.Token(Token = "0x20004E8")]
public class CSDynamicUserEvents : CSUserEvents
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001986")]
	private int _joiningController;

	[Cpp2IlInjected.Token(Token = "0x6001BB1")]
	[Cpp2IlInjected.Address(RVA = "0x505BD0", Offset = "0x504BD0", VA = "0x180505BD0", Slot = "5")]
	public override void ClearMain()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BB2")]
	[Cpp2IlInjected.Address(RVA = "0x505DF0", Offset = "0x504DF0", VA = "0x180505DF0", Slot = "7")]
	public override void UserLeave(int controller)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BB3")]
	[Cpp2IlInjected.Address(RVA = "0x506030", Offset = "0x505030", VA = "0x180506030", Slot = "6")]
	public override bool UserJoined(int controller)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001BB4")]
	[Cpp2IlInjected.Address(RVA = "0x5062B0", Offset = "0x5052B0", VA = "0x1805062B0")]
	private void OnUserJoined(TaskResult<LocalID, int> obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BB5")]
	[Cpp2IlInjected.Address(RVA = "0x506B50", Offset = "0x505B50", VA = "0x180506B50")]
	public TaskResult<LocalID, bool> StartCheckingUser(LocalID local, bool showmessage = false)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001BB6")]
	[Cpp2IlInjected.Address(RVA = "0x506FB0", Offset = "0x505FB0", VA = "0x180506FB0", Slot = "8")]
	public override void UpdateOnlinePermistion(int controller = -1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BB7")]
	[Cpp2IlInjected.Address(RVA = "0x5074D0", Offset = "0x5064D0", VA = "0x1805074D0", Slot = "12")]
	public override void OnAllowedComplete(TaskResult<LocalID, bool> obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BB8")]
	[Cpp2IlInjected.Address(RVA = "0x507970", Offset = "0x506970", VA = "0x180507970", Slot = "9")]
	public override TryOnlineResult TryToGoOnline(bool showMessage)
	{
		return default(TryOnlineResult);
	}

	[Cpp2IlInjected.Token(Token = "0x6001BB9")]
	[Cpp2IlInjected.Address(RVA = "0x507AB0", Offset = "0x506AB0", VA = "0x180507AB0", Slot = "10")]
	public override TryOnlineResult TryToGoOnline(int controller, bool showMessage)
	{
		return default(TryOnlineResult);
	}

	[Cpp2IlInjected.Token(Token = "0x6001BBA")]
	[Cpp2IlInjected.Address(RVA = "0x507EC0", Offset = "0x506EC0", VA = "0x180507EC0", Slot = "11")]
	public override bool ShowOnlineFailReason(int controller)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001BBB")]
	[Cpp2IlInjected.Address(RVA = "0x508100", Offset = "0x507100", VA = "0x180508100", Slot = "14")]
	public override string DebugDataInfo()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001BBC")]
	[Cpp2IlInjected.Address(RVA = "0x508A40", Offset = "0x507A40", VA = "0x180508A40")]
	public CSDynamicUserEvents()
	{
	}
}
