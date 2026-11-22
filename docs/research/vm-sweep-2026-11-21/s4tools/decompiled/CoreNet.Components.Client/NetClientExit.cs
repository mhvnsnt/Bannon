using System;
using System.Runtime.CompilerServices;
using CoreNet.Messaging.Messages;
using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace CoreNet.Components.Client;

[Cpp2IlInjected.Token(Token = "0x2000401")]
public class NetClientExit : NetComponent
{
	[Cpp2IlInjected.Token(Token = "0x2000402")]
	public delegate void DisconnectHandler(string reason);

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40015E7")]
	private NetworkConnection _ServerConnection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40015E8")]
	private bool handlingForcedDisconnect;

	[Cpp2IlInjected.Token(Token = "0x40015EA")]
	public static Action OnDisconnectOverride;

	[Cpp2IlInjected.Token(Token = "0x1400003B")]
	public static event DisconnectHandler OnClientDisconnected
	{
		[Cpp2IlInjected.Token(Token = "0x6001594")]
		[Cpp2IlInjected.Address(RVA = "0x49F680", Offset = "0x49E680", VA = "0x18049F680")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001595")]
		[Cpp2IlInjected.Address(RVA = "0x49F730", Offset = "0x49E730", VA = "0x18049F730")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001593")]
	[Cpp2IlInjected.Address(RVA = "0x49F630", Offset = "0x49E630", VA = "0x18049F630")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001596")]
	[Cpp2IlInjected.Address(RVA = "0x49F7E0", Offset = "0x49E7E0", VA = "0x18049F7E0")]
	public static void ForceClientDisconnectedEvent(string reason)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001597")]
	[Cpp2IlInjected.Address(RVA = "0x49F860", Offset = "0x49E860", VA = "0x18049F860")]
	private new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001598")]
	[Cpp2IlInjected.Address(RVA = "0x49F9D0", Offset = "0x49E9D0", VA = "0x18049F9D0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001599")]
	[Cpp2IlInjected.Address(RVA = "0x49FA90", Offset = "0x49EA90", VA = "0x18049FA90")]
	private void OnServerConnectionSet(NetConnection connection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600159A")]
	[Cpp2IlInjected.Address(RVA = "0x49FAB0", Offset = "0x49EAB0", VA = "0x18049FAB0")]
	public void OnExit(NetExitMessage message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600159B")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public NetClientExit()
	{
	}
}
