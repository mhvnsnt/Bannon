using CoreNet.Components;
using Cpp2IlInjected;
using GB.Networking.Objects;

namespace GB.Networking.Components.Server;

[Cpp2IlInjected.Token(Token = "0x2000882")]
public class GBServerColourMaster : NetComponent
{
	[Cpp2IlInjected.Token(Token = "0x60033EB")]
	[Cpp2IlInjected.Address(RVA = "0x70F130", Offset = "0x70E130", VA = "0x18070F130")]
	private new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033EC")]
	[Cpp2IlInjected.Address(RVA = "0x70F2B0", Offset = "0x70E2B0", VA = "0x18070F2B0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033ED")]
	[Cpp2IlInjected.Address(RVA = "0x70F420", Offset = "0x70E420", VA = "0x18070F420")]
	private void OnBeastAdded(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033EE")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnBeastUpdated(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033EF")]
	[Cpp2IlInjected.Address(RVA = "0x70F5D0", Offset = "0x70E5D0", VA = "0x18070F5D0")]
	private void OnBeastRemoved(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033F0")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GBServerColourMaster()
	{
	}
}
