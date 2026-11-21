using Bootstrap;
using Cpp2IlInjected;

namespace GB.Core.Bootstrappers;

[Cpp2IlInjected.Token(Token = "0x20007CB")]
public class DeviceBootstrapper : Bootstrapper
{
	[Cpp2IlInjected.Token(Token = "0x6002FE9")]
	[Cpp2IlInjected.Address(RVA = "0x6CECE0", Offset = "0x6CDCE0", VA = "0x1806CECE0", Slot = "4")]
	protected override void Bootstrap()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FEA")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public DeviceBootstrapper()
	{
	}
}
