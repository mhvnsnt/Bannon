using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace CoreNet.Environment.Fracturing;

[Cpp2IlInjected.Token(Token = "0x200039C")]
public class NetFractureRouter : NetworkBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40014C9")]
	[SerializeField]
	private NetFractureSync[] FractureSyncs;

	[Cpp2IlInjected.Token(Token = "0x40014CA")]
	private static int kRpcRpc_TriggerClientsideFracture;

	[Cpp2IlInjected.Token(Token = "0x600134D")]
	[Cpp2IlInjected.Address(RVA = "0x487170", Offset = "0x486170", VA = "0x180487170")]
	public void AlertFracture(NetFractureSync sync, Vector3 centre, float force)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600134E")]
	[Cpp2IlInjected.Address(RVA = "0x487430", Offset = "0x486430", VA = "0x180487430")]
	[ClientRpc]
	public void Rpc_TriggerClientsideFracture(int fractureIndex, Vector3 centre, float force)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600134F")]
	[Cpp2IlInjected.Address(RVA = "0x487490", Offset = "0x486490", VA = "0x180487490")]
	public NetFractureRouter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001350")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001351")]
	[Cpp2IlInjected.Address(RVA = "0x487500", Offset = "0x486500", VA = "0x180487500")]
	protected static void InvokeRpcRpc_TriggerClientsideFracture(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001352")]
	[Cpp2IlInjected.Address(RVA = "0x487700", Offset = "0x486700", VA = "0x180487700")]
	public void CallRpc_TriggerClientsideFracture(int fractureIndex, Vector3 centre, float force)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001353")]
	[Cpp2IlInjected.Address(RVA = "0x4879A0", Offset = "0x4869A0", VA = "0x1804879A0")]
	static NetFractureRouter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001354")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001355")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001356")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
