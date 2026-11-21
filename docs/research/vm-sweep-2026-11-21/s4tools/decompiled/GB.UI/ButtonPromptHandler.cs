using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006D7")]
public class ButtonPromptHandler : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40022BB")]
	public ButtonType type;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40022BC")]
	[SerializeField]
	private Text actionNameRef;

	[Cpp2IlInjected.Token(Token = "0x60028FE")]
	[Cpp2IlInjected.Address(RVA = "0x621340", Offset = "0x620340", VA = "0x180621340")]
	public void Setup(string actionName)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028FF")]
	[Cpp2IlInjected.Address(RVA = "0x621400", Offset = "0x620400", VA = "0x180621400")]
	public void Disable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002900")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ButtonPromptHandler()
	{
	}
}
