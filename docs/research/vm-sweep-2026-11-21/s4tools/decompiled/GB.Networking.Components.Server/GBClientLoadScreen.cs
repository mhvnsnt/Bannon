using CoreNet.Components;
using CoreNet.Objects;
using Cpp2IlInjected;

namespace GB.Networking.Components.Server;

[Cpp2IlInjected.Token(Token = "0x2000881")]
public class GBClientLoadScreen : NetComponent
{
	[Cpp2IlInjected.Token(Token = "0x60033E7")]
	[Cpp2IlInjected.Address(RVA = "0x70EED0", Offset = "0x70DED0", VA = "0x18070EED0")]
	protected new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033E8")]
	[Cpp2IlInjected.Address(RVA = "0x70EFB0", Offset = "0x70DFB0", VA = "0x18070EFB0")]
	protected void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033E9")]
	[Cpp2IlInjected.Address(RVA = "0x70F070", Offset = "0x70E070", VA = "0x18070F070")]
	private void OnLoadingChanged(NetInt item)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033EA")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GBClientLoadScreen()
	{
	}
}
