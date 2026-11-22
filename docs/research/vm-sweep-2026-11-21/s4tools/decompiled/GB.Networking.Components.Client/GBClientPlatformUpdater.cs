using CoreNet.Components;
using CoreNet.Objects;
using Cpp2IlInjected;
using Femur;
using GB.Networking.Objects;
using UnityEngine.Networking;

namespace GB.Networking.Components.Client;

[Cpp2IlInjected.Token(Token = "0x2000874")]
public class GBClientPlatformUpdater : NetComponent
{
	[Cpp2IlInjected.Token(Token = "0x600337C")]
	[Cpp2IlInjected.Address(RVA = "0x707DF0", Offset = "0x706DF0", VA = "0x180707DF0")]
	private new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600337D")]
	[Cpp2IlInjected.Address(RVA = "0x7082D0", Offset = "0x7072D0", VA = "0x1807082D0")]
	private void GameStateChanged(NetInt item)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600337E")]
	[Cpp2IlInjected.Address(RVA = "0x7082E0", Offset = "0x7072E0", VA = "0x1807082E0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600337F")]
	[Cpp2IlInjected.Address(RVA = "0x7087A0", Offset = "0x7077A0", VA = "0x1807087A0")]
	private void OnNewPlatform(NetPlatform item)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003380")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void NullEvent(MessageBase item)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003381")]
	[Cpp2IlInjected.Address(RVA = "0x7089F0", Offset = "0x7079F0", VA = "0x1807089F0")]
	private void ActorCreated(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003382")]
	[Cpp2IlInjected.Address(RVA = "0x7089F0", Offset = "0x7079F0", VA = "0x1807089F0")]
	private void NetBeastCheck(NetBeast item)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003383")]
	[Cpp2IlInjected.Address(RVA = "0x708A20", Offset = "0x707A20", VA = "0x180708A20")]
	public void CheckForOnlineUsers()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003384")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GBClientPlatformUpdater()
	{
	}
}
