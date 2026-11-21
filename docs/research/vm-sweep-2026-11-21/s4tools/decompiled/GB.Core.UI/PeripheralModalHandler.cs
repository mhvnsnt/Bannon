using System.Collections.Generic;
using Cpp2IlInjected;
using GB.Utils;

namespace GB.Core.UI;

[Cpp2IlInjected.Token(Token = "0x20007A1")]
public class PeripheralModalHandler : ModalHandler
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40026DA")]
	private PeripheralFailure _cachedFailure;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40026DB")]
	private PeripheralMonitoring perMon;

	[Cpp2IlInjected.Token(Token = "0x6002EAB")]
	[Cpp2IlInjected.Address(RVA = "0x694080", Offset = "0x693080", VA = "0x180694080", Slot = "5")]
	public override void PreInitialise(List<object> parameters)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EAC")]
	[Cpp2IlInjected.Address(RVA = "0x694300", Offset = "0x693300", VA = "0x180694300")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EAD")]
	[Cpp2IlInjected.Address(RVA = "0x6903E0", Offset = "0x68F3E0", VA = "0x1806903E0")]
	public PeripheralModalHandler()
	{
	}
}
