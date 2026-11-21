using CoreNet.Model.Registration;
using Cpp2IlInjected;

namespace GB.Networking.Model.Registration;

[Cpp2IlInjected.Token(Token = "0x2000855")]
public class GBRegistrar : NetModelRegistrar
{
	[Cpp2IlInjected.Token(Token = "0x60032E4")]
	[Cpp2IlInjected.Address(RVA = "0x6FEC50", Offset = "0x6FDC50", VA = "0x1806FEC50", Slot = "4")]
	protected override void Registration()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032E5")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GBRegistrar()
	{
	}
}
