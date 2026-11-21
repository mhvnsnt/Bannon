using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.Components.Server;

[Cpp2IlInjected.Token(Token = "0x20003F5")]
[RequireComponent(typeof(NetServerSceneManager))]
public abstract class NetServerGameManager : NetComponent
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40015BB")]
	protected NetServerSceneManager _SceneManager;

	[Cpp2IlInjected.Token(Token = "0x600152F")]
	[Cpp2IlInjected.Address(RVA = "0x497CF0", Offset = "0x496CF0", VA = "0x180497CF0")]
	public new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001530")]
	[Cpp2IlInjected.Address(RVA = "0x497F20", Offset = "0x496F20", VA = "0x180497F20")]
	public void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001531")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	protected virtual void OnNetMemberAdded(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001532")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
	protected virtual void OnNetMemberUpdated(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001533")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "6")]
	protected virtual void OnNetMemberRemoved(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001534")]
	[Cpp2IlInjected.Address(Slot = "7")]
	public abstract void Cycle();

	[Cpp2IlInjected.Token(Token = "0x6001535")]
	[Cpp2IlInjected.Address(Slot = "8")]
	protected abstract void OnAllClientsLoaded();

	[Cpp2IlInjected.Token(Token = "0x6001536")]
	[Cpp2IlInjected.Address(RVA = "0x4981E0", Offset = "0x4971E0", VA = "0x1804981E0")]
	protected void ChangeScene(string sceneName)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001537")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	protected NetServerGameManager()
	{
	}
}
