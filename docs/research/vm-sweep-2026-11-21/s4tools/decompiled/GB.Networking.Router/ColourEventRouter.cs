using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Networking.Router;

[Cpp2IlInjected.Token(Token = "0x2000895")]
public class ColourEventRouter : NetworkBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002A69")]
	private EventLogic<Color> _logic;

	[Cpp2IlInjected.Token(Token = "0x4002A6A")]
	private static int kRpcRpc_Trigger;

	[Cpp2IlInjected.Token(Token = "0x1700053A")]
	public EventLogic<Color> Logic
	{
		[Cpp2IlInjected.Token(Token = "0x6003469")]
		[Cpp2IlInjected.Address(RVA = "0x5777F0", Offset = "0x5767F0", VA = "0x1805777F0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600346A")]
	[Cpp2IlInjected.Address(RVA = "0x719910", Offset = "0x718910", VA = "0x180719910")]
	[Server]
	public void Trigger(int key, Color value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600346B")]
	[Cpp2IlInjected.Address(RVA = "0x719B00", Offset = "0x718B00", VA = "0x180719B00")]
	[ClientRpc]
	private void Rpc_Trigger(int key, Color value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600346C")]
	[Cpp2IlInjected.Address(RVA = "0x719C00", Offset = "0x718C00", VA = "0x180719C00")]
	public ColourEventRouter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600346D")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600346E")]
	[Cpp2IlInjected.Address(RVA = "0x719D70", Offset = "0x718D70", VA = "0x180719D70")]
	protected static void InvokeRpcRpc_Trigger(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600346F")]
	[Cpp2IlInjected.Address(RVA = "0x71A000", Offset = "0x719000", VA = "0x18071A000")]
	public void CallRpc_Trigger(int key, Color value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003470")]
	[Cpp2IlInjected.Address(RVA = "0x71A2A0", Offset = "0x7192A0", VA = "0x18071A2A0")]
	static ColourEventRouter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003471")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6003472")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003473")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
