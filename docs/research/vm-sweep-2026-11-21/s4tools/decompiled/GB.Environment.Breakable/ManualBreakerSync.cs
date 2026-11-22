using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Environment.Breakable;

[Cpp2IlInjected.Token(Token = "0x2000820")]
public class ManualBreakerSync : NetworkBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400292F")]
	[SerializeField]
	private ManualBreaker _breaker;

	[Cpp2IlInjected.Token(Token = "0x4002930")]
	private static int kRpcRpcBreakClient;

	[Cpp2IlInjected.Token(Token = "0x60031D4")]
	[Cpp2IlInjected.Address(RVA = "0x6EE9D0", Offset = "0x6ED9D0", VA = "0x1806EE9D0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031D5")]
	[Cpp2IlInjected.Address(RVA = "0x6EEC70", Offset = "0x6EDC70", VA = "0x1806EEC70")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031D6")]
	[Cpp2IlInjected.Address(RVA = "0x6EEE40", Offset = "0x6EDE40", VA = "0x1806EEE40")]
	private void OnBroken(IBreakable brokenObject, object info)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031D7")]
	[Cpp2IlInjected.Address(RVA = "0x6EEEF0", Offset = "0x6EDEF0", VA = "0x1806EEEF0")]
	[ClientRpc]
	private void RpcBreakClient(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031D8")]
	[Cpp2IlInjected.Address(RVA = "0x6EF010", Offset = "0x6EE010", VA = "0x1806EF010")]
	public ManualBreakerSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031D9")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031DA")]
	[Cpp2IlInjected.Address(RVA = "0x6EF080", Offset = "0x6EE080", VA = "0x1806EF080")]
	protected static void InvokeRpcRpcBreakClient(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031DB")]
	[Cpp2IlInjected.Address(RVA = "0x6EF2D0", Offset = "0x6EE2D0", VA = "0x1806EF2D0")]
	public void CallRpcBreakClient(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031DC")]
	[Cpp2IlInjected.Address(RVA = "0x6EF500", Offset = "0x6EE500", VA = "0x1806EF500")]
	static ManualBreakerSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031DD")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60031DE")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031DF")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
