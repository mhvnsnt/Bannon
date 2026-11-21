using CoreNet.Components;
using CoreNet.Objects;
using Cpp2IlInjected;

namespace GB.Networking.Components.Server;

[Cpp2IlInjected.Token(Token = "0x2000884")]
public class GBServerLoadScreenInformer : NetComponent
{
	[Cpp2IlInjected.Token(Token = "0x60033F8")]
	[Cpp2IlInjected.Address(RVA = "0x710F20", Offset = "0x70FF20", VA = "0x180710F20")]
	private new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033F9")]
	[Cpp2IlInjected.Address(RVA = "0x711090", Offset = "0x710090", VA = "0x180711090")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033FA")]
	[Cpp2IlInjected.Address(RVA = "0x7111D0", Offset = "0x7101D0", VA = "0x1807111D0")]
	private void OnClientConnectionAdded(NetConnection connection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033FB")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnClientConnectionNothing(NetConnection connection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033FC")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GBServerLoadScreenInformer()
	{
	}
}
