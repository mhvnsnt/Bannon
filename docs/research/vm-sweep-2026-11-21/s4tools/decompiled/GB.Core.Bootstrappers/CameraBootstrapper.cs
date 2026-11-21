using Bootstrap;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Core.Bootstrappers;

[Cpp2IlInjected.Token(Token = "0x20007CA")]
public class CameraBootstrapper : Bootstrapper
{
	[Cpp2IlInjected.Token(Token = "0x6002FE2")]
	[Cpp2IlInjected.Address(RVA = "0x6CE5B0", Offset = "0x6CD5B0", VA = "0x1806CE5B0", Slot = "4")]
	protected override void Bootstrap()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FE3")]
	[Cpp2IlInjected.Address(RVA = "0x6CE720", Offset = "0x6CD720", VA = "0x1806CE720")]
	private void BootstrapCommon(GameObject go)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FE4")]
	[Cpp2IlInjected.Address(RVA = "0x6CE770", Offset = "0x6CD770", VA = "0x1806CE770")]
	private void BootstrapNonVR(GameObject go)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FE5")]
	[Cpp2IlInjected.Address(RVA = "0x6CE7D0", Offset = "0x6CD7D0", VA = "0x1806CE7D0")]
	private void Strip(GameObject go)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FE6")]
	[Cpp2IlInjected.Address(RVA = "0x6CEA50", Offset = "0x6CDA50", VA = "0x1806CEA50")]
	private void BootstrapVR(GameObject go)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FE7")]
	[Cpp2IlInjected.Address(RVA = "0x6CEBB0", Offset = "0x6CDBB0", VA = "0x1806CEBB0")]
	private void StripVR(GameObject go)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FE8")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public CameraBootstrapper()
	{
	}
}
