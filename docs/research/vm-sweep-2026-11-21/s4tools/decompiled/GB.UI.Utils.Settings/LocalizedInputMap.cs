using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI.Utils.Settings;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x200074D")]
public class LocalizedInputMap
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400254D")]
	[SerializeField]
	public string MapName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400254E")]
	[SerializeField]
	public int index;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400254F")]
	[SerializeField]
	public Sprite ImageOverride;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002550")]
	[SerializeField]
	public List<LocalizedInputMapEntry> _inputs;

	[Cpp2IlInjected.Token(Token = "0x6002C79")]
	[Cpp2IlInjected.Address(RVA = "0x669680", Offset = "0x668680", VA = "0x180669680")]
	public LocalizedInputMap()
	{
	}
}
