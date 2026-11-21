using Bootstrap;
using Cpp2IlInjected;

namespace GB.Core.Bootstrappers;

[Cpp2IlInjected.Token(Token = "0x20007CC")]
public class HostBootstrapper : Bootstrapper
{
	[Cpp2IlInjected.Token(Token = "0x6002FEB")]
	[Cpp2IlInjected.Address(RVA = "0x6CEE70", Offset = "0x6CDE70", VA = "0x1806CEE70", Slot = "4")]
	protected override void Bootstrap()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FEC")]
	[Cpp2IlInjected.Address(RVA = "0x6CEEF0", Offset = "0x6CDEF0", VA = "0x1806CEEF0")]
	public void OnHostStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FED")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public HostBootstrapper()
	{
	}
}
