using Cpp2IlInjected;

namespace GB.Core.UI;

[Cpp2IlInjected.Token(Token = "0x200079F")]
public class ModalVRStartupOrientation : ModalHandler
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40026D2")]
	public bool checkUnityKeyDown;

	[Cpp2IlInjected.FieldOffset(Offset = "0x61")]
	[Cpp2IlInjected.Token(Token = "0x40026D3")]
	private bool _triggered;

	[Cpp2IlInjected.Token(Token = "0x6002EA8")]
	[Cpp2IlInjected.Address(RVA = "0x693DE0", Offset = "0x692DE0", VA = "0x180693DE0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EA9")]
	[Cpp2IlInjected.Address(RVA = "0x694020", Offset = "0x693020", VA = "0x180694020")]
	public ModalVRStartupOrientation()
	{
	}
}
