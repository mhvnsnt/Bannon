using System;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Menu;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20005AB")]
public class InputActionMap
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001D76")]
	[SerializeField]
	public InputMapActions key;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001D77")]
	[SerializeField]
	public Sprite sprite;

	[Cpp2IlInjected.Token(Token = "0x60021D4")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public InputActionMap()
	{
	}
}
