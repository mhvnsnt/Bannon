using CoreNet.Messaging.Messages;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Components.Client;

[Cpp2IlInjected.Token(Token = "0x2000405")]
public class NetClientRoundOrganiser : NetRoundOrganiser
{
	[Cpp2IlInjected.Token(Token = "0x60015B5")]
	[Cpp2IlInjected.Address(RVA = "0x4A07B0", Offset = "0x49F7B0", VA = "0x1804A07B0")]
	protected void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015B6")]
	[Cpp2IlInjected.Address(RVA = "0x497650", Offset = "0x496650", VA = "0x180497650")]
	private void TriggerLevelLoadedEvent(NetNullMessage message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015B7")]
	[Cpp2IlInjected.Address(RVA = "0x4976A0", Offset = "0x4966A0", VA = "0x1804976A0")]
	private void TriggerPreGameStartEvent(NetNullMessage message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015B8")]
	[Cpp2IlInjected.Address(RVA = "0x4976F0", Offset = "0x4966F0", VA = "0x1804976F0")]
	private void TriggerGameStartEvent(NetNullMessage message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015B9")]
	[Cpp2IlInjected.Address(RVA = "0x497740", Offset = "0x496740", VA = "0x180497740")]
	private void TriggerGameEndEvent(NetNullMessage message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015BA")]
	[Cpp2IlInjected.Address(RVA = "0x497790", Offset = "0x496790", VA = "0x180497790")]
	private void TriggerPostGameEndEvent(NetNullMessage message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015BB")]
	[Cpp2IlInjected.Address(RVA = "0x4977E0", Offset = "0x4967E0", VA = "0x1804977E0")]
	private void TriggerPreLevelLoadEvent(NetNullMessage message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015BC")]
	[Cpp2IlInjected.Address(RVA = "0x497830", Offset = "0x496830", VA = "0x180497830")]
	private void TriggerJoinInProgress(NetNullMessage message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015BD")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public NetClientRoundOrganiser()
	{
	}
}
