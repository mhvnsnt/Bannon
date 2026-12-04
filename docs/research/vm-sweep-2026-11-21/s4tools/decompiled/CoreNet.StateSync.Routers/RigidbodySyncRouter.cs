using CoreNet.StateSync.Syncs;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.StateSync.Routers;

[Cpp2IlInjected.Token(Token = "0x2000427")]
[NetworkSettings(channel = 1, sendInterval = 0f)]
public class RigidbodySyncRouter : TransformSyncRouter
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x4001671")]
	protected RigidbodySync _rigidSync;

	[Cpp2IlInjected.Token(Token = "0x60016FB")]
	[Cpp2IlInjected.Address(RVA = "0x4B2A70", Offset = "0x4B1A70", VA = "0x1804B2A70", Slot = "28")]
	protected override BaseSync GetSync()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60016FC")]
	[Cpp2IlInjected.Address(RVA = "0x4B2B70", Offset = "0x4B1B70", VA = "0x1804B2B70")]
	public RigidbodySyncRouter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016FD")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016FE")]
	[Cpp2IlInjected.Address(RVA = "0x4AF8A0", Offset = "0x4AE8A0", VA = "0x1804AF8A0", Slot = "20")]
	public override int GetNetworkChannel()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x60016FF")]
	[Cpp2IlInjected.Address(RVA = "0x425CC0", Offset = "0x424CC0", VA = "0x180425CC0", Slot = "21")]
	public override float GetNetworkSendInterval()
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6001700")]
	[Cpp2IlInjected.Address(RVA = "0x4B2750", Offset = "0x4B1750", VA = "0x1804B2750", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001701")]
	[Cpp2IlInjected.Address(RVA = "0x4B2A60", Offset = "0x4B1A60", VA = "0x1804B2A60", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001702")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
