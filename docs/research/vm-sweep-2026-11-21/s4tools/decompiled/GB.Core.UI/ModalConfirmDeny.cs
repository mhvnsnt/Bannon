using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

namespace GB.Core.UI;

[Cpp2IlInjected.Token(Token = "0x2000791")]
public class ModalConfirmDeny : ModalHandler
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40026A4")]
	[SerializeField]
	private Button SelfDenyReference;

	[Cpp2IlInjected.Token(Token = "0x6002E6B")]
	[Cpp2IlInjected.Address(RVA = "0x68FEA0", Offset = "0x68EEA0", VA = "0x18068FEA0", Slot = "5")]
	public override void PreInitialise(List<object> parameters)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E6C")]
	[Cpp2IlInjected.Address(RVA = "0x6903E0", Offset = "0x68F3E0", VA = "0x1806903E0")]
	public ModalConfirmDeny()
	{
	}
}
