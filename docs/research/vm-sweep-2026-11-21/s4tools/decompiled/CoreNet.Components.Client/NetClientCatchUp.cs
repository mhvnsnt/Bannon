using System;
using System.Runtime.CompilerServices;
using CoreNet.Messaging.Messages;
using CoreNet.Model;
using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace CoreNet.Components.Client;

[Cpp2IlInjected.Token(Token = "0x2000400")]
public class NetClientCatchUp : NetComponent
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40015E6")]
	private bool _catchingUp;

	[Cpp2IlInjected.Token(Token = "0x170001AD")]
	public bool CatchingUp
	{
		[Cpp2IlInjected.Token(Token = "0x6001589")]
		[Cpp2IlInjected.Address(RVA = "0x497900", Offset = "0x496900", VA = "0x180497900")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400003A")]
	public static event Action OnModelCatchupComplete
	{
		[Cpp2IlInjected.Token(Token = "0x6001587")]
		[Cpp2IlInjected.Address(RVA = "0x49ED60", Offset = "0x49DD60", VA = "0x18049ED60")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001588")]
		[Cpp2IlInjected.Address(RVA = "0x49EE10", Offset = "0x49DE10", VA = "0x18049EE10")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001586")]
	[Cpp2IlInjected.Address(RVA = "0x49ED20", Offset = "0x49DD20", VA = "0x18049ED20")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600158A")]
	[Cpp2IlInjected.Address(RVA = "0x49EEC0", Offset = "0x49DEC0", VA = "0x18049EEC0")]
	private new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600158B")]
	[Cpp2IlInjected.Address(RVA = "0x49F170", Offset = "0x49E170", VA = "0x18049F170")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600158C")]
	[Cpp2IlInjected.Address(RVA = "0x49F380", Offset = "0x49E380", VA = "0x18049F380")]
	private void OnServerConnectionSet(NetConnection connection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600158D")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnClientConnectionUpdated(NetConnection connection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600158E")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnClientConnectionRemoved(NetConnection connection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600158F")]
	[Cpp2IlInjected.Address(RVA = "0x49F4A0", Offset = "0x49E4A0", VA = "0x18049F4A0")]
	private void CatchUpToServerModel()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001590")]
	[Cpp2IlInjected.Address(RVA = "0x49F5A0", Offset = "0x49E5A0", VA = "0x18049F5A0")]
	private void OnMessageLockQueueCheck(NetModel.QueueCheck obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001591")]
	[Cpp2IlInjected.Address(RVA = "0x49F5C0", Offset = "0x49E5C0", VA = "0x18049F5C0")]
	private void OnCatchUpComplete(NetNullMessage message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001592")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public NetClientCatchUp()
	{
	}
}
