using System;
using Cpp2IlInjected;
using TMPro;
using UnityEngine.UI;

namespace GB.UI;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20006CA")]
public class RebindTuple
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4002287")]
	public TextMeshProUGUI ActionName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002288")]
	public Button ActionButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002289")]
	public TextMeshProUGUI BindingNameController;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400228A")]
	public TextMeshProUGUI BindingNameKeyboard;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400228B")]
	public TextMeshProUGUI BindingNameMouse;

	[Cpp2IlInjected.Token(Token = "0x60028D2")]
	[Cpp2IlInjected.Address(RVA = "0x61E6A0", Offset = "0x61D6A0", VA = "0x18061E6A0")]
	public void Set(string action, string controllerBinding, string keyboardBinding, string mouseBinding, RebindScreen.InputBindAction response)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028D3")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public RebindTuple()
	{
	}
}
