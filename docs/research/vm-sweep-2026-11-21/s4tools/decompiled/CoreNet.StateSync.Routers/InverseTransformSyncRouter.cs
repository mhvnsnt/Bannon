using CoreNet.StateSync.Syncs;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace CoreNet.StateSync.Routers;

[Cpp2IlInjected.Token(Token = "0x2000426")]
public class InverseTransformSyncRouter : TransformSyncRouter
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x400166F")]
	private string RelativeTransformName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x110")]
	[Cpp2IlInjected.Token(Token = "0x4001670")]
	public Transform _RelativeTransform;

	[Cpp2IlInjected.Token(Token = "0x60016F3")]
	[Cpp2IlInjected.Address(RVA = "0x4B1D00", Offset = "0x4B0D00", VA = "0x1804B1D00", Slot = "28")]
	protected override BaseSync GetSync()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60016F4")]
	[Cpp2IlInjected.Address(RVA = "0x4B2140", Offset = "0x4B1140", VA = "0x1804B2140", Slot = "33")]
	protected override void CalculatePositionMappings(Vector3 position)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016F5")]
	[Cpp2IlInjected.Address(RVA = "0x4B23E0", Offset = "0x4B13E0", VA = "0x1804B23E0", Slot = "35")]
	protected override Vector3 GetRecontructedPosition()
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x60016F6")]
	[Cpp2IlInjected.Address(RVA = "0x4B26E0", Offset = "0x4B16E0", VA = "0x1804B26E0")]
	public InverseTransformSyncRouter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016F7")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016F8")]
	[Cpp2IlInjected.Address(RVA = "0x4B2750", Offset = "0x4B1750", VA = "0x1804B2750", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60016F9")]
	[Cpp2IlInjected.Address(RVA = "0x4B2A60", Offset = "0x4B1A60", VA = "0x1804B2A60", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016FA")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
