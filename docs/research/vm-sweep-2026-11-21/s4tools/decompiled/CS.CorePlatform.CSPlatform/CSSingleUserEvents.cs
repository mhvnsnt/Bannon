using Coatsink.Platform;
using Coatsink.Platform.Systems.User;
using Cpp2IlInjected;

namespace CS.CorePlatform.CSPlatform;

[Cpp2IlInjected.Token(Token = "0x20004FA")]
public class CSSingleUserEvents : CSUserEvents
{
	[Cpp2IlInjected.Token(Token = "0x6001C17")]
	[Cpp2IlInjected.Address(RVA = "0x5140F0", Offset = "0x5130F0", VA = "0x1805140F0", Slot = "5")]
	public override void ClearMain()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C18")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	protected override void OnUserLeft(LocalID obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C19")]
	[Cpp2IlInjected.Address(RVA = "0x514380", Offset = "0x513380", VA = "0x180514380", Slot = "7")]
	public override void UserLeave(int controller)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C1A")]
	[Cpp2IlInjected.Address(RVA = "0x514610", Offset = "0x513610", VA = "0x180514610", Slot = "6")]
	public override bool UserJoined(int controller)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C1B")]
	[Cpp2IlInjected.Address(RVA = "0x514960", Offset = "0x513960", VA = "0x180514960")]
	private void OnUserJoined(TaskResult<LocalID, int> obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C1C")]
	[Cpp2IlInjected.Address(RVA = "0x5151A0", Offset = "0x5141A0", VA = "0x1805151A0")]
	public TaskResult<LocalID, bool> StartCheckingUser(LocalID local, bool showmessage = false)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001C1D")]
	[Cpp2IlInjected.Address(RVA = "0x515770", Offset = "0x514770", VA = "0x180515770", Slot = "8")]
	public override void UpdateOnlinePermistion(int controller = -1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C1E")]
	[Cpp2IlInjected.Address(RVA = "0x515CC0", Offset = "0x514CC0", VA = "0x180515CC0", Slot = "12")]
	public override void OnAllowedComplete(TaskResult<LocalID, bool> obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C1F")]
	[Cpp2IlInjected.Address(RVA = "0x515DB0", Offset = "0x514DB0", VA = "0x180515DB0")]
	public void OnAllowedComplete(TaskResult<LocalID, bool> obj, LocalID local)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C20")]
	[Cpp2IlInjected.Address(RVA = "0x516690", Offset = "0x515690", VA = "0x180516690", Slot = "9")]
	public override TryOnlineResult TryToGoOnline(bool showMessage)
	{
		return default(TryOnlineResult);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C21")]
	[Cpp2IlInjected.Address(RVA = "0x5167D0", Offset = "0x5157D0", VA = "0x1805167D0", Slot = "10")]
	public override TryOnlineResult TryToGoOnline(int controller, bool showMessage)
	{
		return default(TryOnlineResult);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C22")]
	[Cpp2IlInjected.Address(RVA = "0x516C40", Offset = "0x515C40", VA = "0x180516C40", Slot = "11")]
	public override bool ShowOnlineFailReason(int controller)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C23")]
	[Cpp2IlInjected.Address(RVA = "0x516ED0", Offset = "0x515ED0", VA = "0x180516ED0", Slot = "13")]
	public override void SetPlayedWith(UserInfo userInfo)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C24")]
	[Cpp2IlInjected.Address(RVA = "0x517010", Offset = "0x516010", VA = "0x180517010", Slot = "14")]
	public override string DebugDataInfo()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001C25")]
	[Cpp2IlInjected.Address(RVA = "0x517A70", Offset = "0x516A70", VA = "0x180517A70")]
	public CSSingleUserEvents()
	{
	}
}
