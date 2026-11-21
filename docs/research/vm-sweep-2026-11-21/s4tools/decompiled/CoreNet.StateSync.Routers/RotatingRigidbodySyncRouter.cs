using CoreNet.StateSync.Syncs;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.StateSync.Routers;

[Cpp2IlInjected.Token(Token = "0x2000428")]
[NetworkSettings(channel = 1, sendInterval = 0f)]
public class RotatingRigidbodySyncRouter : RotatingTransformSyncRouter
{
	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x4001672")]
	protected RotatingRigidbodySync _rigidSync;

	[Cpp2IlInjected.Token(Token = "0x6001703")]
	[Cpp2IlInjected.Address(RVA = "0x4B2BC0", Offset = "0x4B1BC0", VA = "0x1804B2BC0", Slot = "28")]
	protected override BaseSync GetSync()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001704")]
	[Cpp2IlInjected.Address(RVA = "0x4B2CC0", Offset = "0x4B1CC0", VA = "0x1804B2CC0")]
	public RotatingRigidbodySyncRouter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001705")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001706")]
	[Cpp2IlInjected.Address(RVA = "0x4AF8A0", Offset = "0x4AE8A0", VA = "0x1804AF8A0", Slot = "20")]
	public override int GetNetworkChannel()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001707")]
	[Cpp2IlInjected.Address(RVA = "0x425CC0", Offset = "0x424CC0", VA = "0x180425CC0", Slot = "21")]
	public override float GetNetworkSendInterval()
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6001708")]
	[Cpp2IlInjected.Address(RVA = "0x4B2DD0", Offset = "0x4B1DD0", VA = "0x1804B2DD0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001709")]
	[Cpp2IlInjected.Address(RVA = "0x4B2DF0", Offset = "0x4B1DF0", VA = "0x1804B2DF0", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600170A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
