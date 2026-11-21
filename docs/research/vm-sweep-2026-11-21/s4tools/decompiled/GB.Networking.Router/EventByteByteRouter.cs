using Cpp2IlInjected;
using UnityEngine.Networking;

namespace GB.Networking.Router;

[Cpp2IlInjected.Token(Token = "0x2000896")]
public class EventByteByteRouter : NetworkBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002A6B")]
	private EventLogic<byte, byte> _logic;

	[Cpp2IlInjected.Token(Token = "0x4002A6C")]
	private static int kRpcRpc_Trigger;

	[Cpp2IlInjected.Token(Token = "0x1700053B")]
	public EventLogic<byte, byte> Logic
	{
		[Cpp2IlInjected.Token(Token = "0x6003474")]
		[Cpp2IlInjected.Address(RVA = "0x5777F0", Offset = "0x5767F0", VA = "0x1805777F0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6003475")]
	[Cpp2IlInjected.Address(RVA = "0x71A3E0", Offset = "0x7193E0", VA = "0x18071A3E0")]
	[Server]
	public void Trigger(int key, byte value1, byte value2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003476")]
	[Cpp2IlInjected.Address(RVA = "0x71A5C0", Offset = "0x7195C0", VA = "0x18071A5C0")]
	[ClientRpc]
	private void Rpc_Trigger(int key, byte value1, byte value2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003477")]
	[Cpp2IlInjected.Address(RVA = "0x71A6D0", Offset = "0x7196D0", VA = "0x18071A6D0")]
	public EventByteByteRouter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003478")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003479")]
	[Cpp2IlInjected.Address(RVA = "0x71A840", Offset = "0x719840", VA = "0x18071A840")]
	protected static void InvokeRpcRpc_Trigger(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600347A")]
	[Cpp2IlInjected.Address(RVA = "0x71AA90", Offset = "0x719A90", VA = "0x18071AA90")]
	public void CallRpc_Trigger(int key, byte value1, byte value2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600347B")]
	[Cpp2IlInjected.Address(RVA = "0x71ACF0", Offset = "0x719CF0", VA = "0x18071ACF0")]
	static EventByteByteRouter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600347C")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600347D")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600347E")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
