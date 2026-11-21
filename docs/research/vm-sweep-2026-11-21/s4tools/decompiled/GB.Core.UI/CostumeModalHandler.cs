using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Core.UI;

[Cpp2IlInjected.Token(Token = "0x200079A")]
public class CostumeModalHandler : ModalHandler
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40026BB")]
	[SerializeField]
	private CostumeSelectModal ModalRef;

	[Cpp2IlInjected.Token(Token = "0x6002E92")]
	[Cpp2IlInjected.Address(RVA = "0x692D70", Offset = "0x691D70", VA = "0x180692D70", Slot = "5")]
	public override void PreInitialise(List<object> parameters)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E93")]
	[Cpp2IlInjected.Address(RVA = "0x6903E0", Offset = "0x68F3E0", VA = "0x1806903E0")]
	public CostumeModalHandler()
	{
	}
}
