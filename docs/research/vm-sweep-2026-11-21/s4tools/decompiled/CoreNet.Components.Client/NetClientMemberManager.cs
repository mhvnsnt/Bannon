using System.Runtime.CompilerServices;
using CoreNet.Messaging.Messages;
using CoreNet.Objects;
using Cpp2IlInjected;
using GB.Networking.Objects;
using UnityEngine;
using UnityEngine.Networking;

namespace CoreNet.Components.Client;

[Cpp2IlInjected.Token(Token = "0x2000403")]
public class NetClientMemberManager : NetComponent
{
	[Cpp2IlInjected.Token(Token = "0x2000404")]
	public delegate void Handler();

	[Cpp2IlInjected.Token(Token = "0x1400003C")]
	public static event Handler OnPasswordRequest
	{
		[Cpp2IlInjected.Token(Token = "0x60015A0")]
		[Cpp2IlInjected.Address(RVA = "0x49FCF0", Offset = "0x49ECF0", VA = "0x18049FCF0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60015A1")]
		[Cpp2IlInjected.Address(RVA = "0x49FDA0", Offset = "0x49EDA0", VA = "0x18049FDA0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60015A2")]
	[Cpp2IlInjected.Address(RVA = "0x49FE50", Offset = "0x49EE50", VA = "0x18049FE50")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015A3")]
	[Cpp2IlInjected.Address(RVA = "0x49FE90", Offset = "0x49EE90", VA = "0x18049FE90")]
	public static void FlushEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015A4")]
	[Cpp2IlInjected.Address(RVA = "0x49FED0", Offset = "0x49EED0", VA = "0x18049FED0")]
	protected new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015A5")]
	[Cpp2IlInjected.Address(RVA = "0x4A0110", Offset = "0x49F110", VA = "0x1804A0110")]
	protected void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015A6")]
	[Cpp2IlInjected.Address(RVA = "0x4A0240", Offset = "0x49F240", VA = "0x1804A0240")]
	private void OnRequestAuth(NetAuthRequestMessage message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015A7")]
	[Cpp2IlInjected.Address(RVA = "0x4A0390", Offset = "0x49F390", VA = "0x1804A0390")]
	private void RunPasswordAuth(NetAuthRequestMessage message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015A8")]
	[Cpp2IlInjected.Address(RVA = "0x4A0430", Offset = "0x49F430", VA = "0x1804A0430")]
	public void SendAuth(bool clientAuthPassed, string password = "")
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015A9")]
	[Cpp2IlInjected.Address(RVA = "0x4A0580", Offset = "0x49F580", VA = "0x1804A0580", Slot = "4")]
	protected virtual NetAuthMessage CreateAuthMessage(bool clientAuthPassed, string password)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60015AA")]
	[Cpp2IlInjected.Address(RVA = "0x4A0630", Offset = "0x49F630", VA = "0x1804A0630")]
	public void SendSetupComplete()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015AB")]
	[Cpp2IlInjected.Address(RVA = "0x4A06B0", Offset = "0x49F6B0", VA = "0x1804A06B0", Slot = "5")]
	protected virtual void OnRequestPlayers(NetNullMessage message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015AC")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "6")]
	protected virtual void OnMemberAdded(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015AD")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "7")]
	protected virtual void OnMemberUpdated(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015AE")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "8")]
	protected virtual void OnMemberRemoved(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015AF")]
	[Cpp2IlInjected.Address(RVA = "0x4A0720", Offset = "0x49F720", VA = "0x1804A0720", Slot = "9")]
	protected virtual NetPlayersMessage<NetBeast> GetPlayersMessage()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60015B0")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public NetClientMemberManager()
	{
	}
}
