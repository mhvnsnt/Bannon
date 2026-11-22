using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Core.UI;

[Cpp2IlInjected.Token(Token = "0x2000796")]
public class ModalImageText : ModalHandler
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40026B5")]
	[SerializeField]
	private LocalizeTextureWithAspectRatioEvent _imageHandler;

	[Cpp2IlInjected.Token(Token = "0x40026B6")]
	private const string IMAGE_MODAL_DEFAULT = "IMAGE_MODAL_DEFAULT";

	[Cpp2IlInjected.Token(Token = "0x6002E85")]
	[Cpp2IlInjected.Address(RVA = "0x691EC0", Offset = "0x690EC0", VA = "0x180691EC0", Slot = "5")]
	public override void PreInitialise(List<object> parameters)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E86")]
	[Cpp2IlInjected.Address(RVA = "0x6903E0", Offset = "0x68F3E0", VA = "0x1806903E0")]
	public ModalImageText()
	{
	}
}
