using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace GB.Networking.Router;

[Cpp2IlInjected.Token(Token = "0x2000897")]
public class EventRouter : NetworkBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002A6D")]
	private Dictionary<int, Action> OnTriggerServer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002A6E")]
	private Dictionary<int, Action> OnTriggerClient;

	[Cpp2IlInjected.Token(Token = "0x4002A6F")]
	private static int kRpcRpc_Trigger;

	[Cpp2IlInjected.Token(Token = "0x600347F")]
	[Cpp2IlInjected.Address(RVA = "0x71AE30", Offset = "0x719E30", VA = "0x18071AE30")]
	public void AddServerTrigger(int key, Action action)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003480")]
	[Cpp2IlInjected.Address(RVA = "0x71AF80", Offset = "0x719F80", VA = "0x18071AF80")]
	public void AddClientTrigger(int key, Action action)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003481")]
	[Cpp2IlInjected.Address(RVA = "0x71B0D0", Offset = "0x71A0D0", VA = "0x18071B0D0")]
	public void RemoveServerTrigger(int key, Action action)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003482")]
	[Cpp2IlInjected.Address(RVA = "0x71B1F0", Offset = "0x71A1F0", VA = "0x18071B1F0")]
	public void RemoveClientTrigger(int key, Action action)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003483")]
	[Cpp2IlInjected.Address(RVA = "0x71B310", Offset = "0x71A310", VA = "0x18071B310")]
	[Server]
	public void Trigger(int key)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003484")]
	[Cpp2IlInjected.Address(RVA = "0x71B490", Offset = "0x71A490", VA = "0x18071B490")]
	[ClientRpc]
	private void Rpc_Trigger(int key)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003485")]
	[Cpp2IlInjected.Address(RVA = "0x71B550", Offset = "0x71A550", VA = "0x18071B550")]
	public EventRouter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003486")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003487")]
	[Cpp2IlInjected.Address(RVA = "0x71B670", Offset = "0x71A670", VA = "0x18071B670")]
	protected static void InvokeRpcRpc_Trigger(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003488")]
	[Cpp2IlInjected.Address(RVA = "0x71B860", Offset = "0x71A860", VA = "0x18071B860")]
	public void CallRpc_Trigger(int key)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003489")]
	[Cpp2IlInjected.Address(RVA = "0x71BA90", Offset = "0x71AA90", VA = "0x18071BA90")]
	static EventRouter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600348A")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600348B")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600348C")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
