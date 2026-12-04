using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Menu;

[Cpp2IlInjected.Token(Token = "0x20005A9")]
public class MenuInputConfig : ScriptableObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001D61")]
	[SerializeField]
	public List<InputActionMap> ps4ActionMap;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001D62")]
	[SerializeField]
	public List<InputActionMap> xboxActionMap;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001D63")]
	[SerializeField]
	public List<InputActionMap> switchActionMap;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001D64")]
	[SerializeField]
	public List<InputActionMap> switchHorizontalActionMap;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001D65")]
	[SerializeField]
	public List<InputActionMap> keyboardMouseActionMap;

	[Cpp2IlInjected.Token(Token = "0x60021D3")]
	[Cpp2IlInjected.Address(RVA = "0x5A7E80", Offset = "0x5A6E80", VA = "0x1805A7E80")]
	public MenuInputConfig()
	{
	}
}
