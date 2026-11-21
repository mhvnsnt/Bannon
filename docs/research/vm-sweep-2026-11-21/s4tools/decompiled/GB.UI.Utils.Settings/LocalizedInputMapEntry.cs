using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Localization;

namespace GB.UI.Utils.Settings;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x200074C")]
public class LocalizedInputMapEntry
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400254B")]
	[SerializeField]
	public string InputName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400254C")]
	[SerializeField]
	public List<LocalizedString> _localeStrings;

	[Cpp2IlInjected.Token(Token = "0x6002C77")]
	[Cpp2IlInjected.Address(RVA = "0x6695E0", Offset = "0x6685E0", VA = "0x1806695E0")]
	public LocalizedInputMapEntry()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C78")]
	[Cpp2IlInjected.Address(RVA = "0x669630", Offset = "0x668630", VA = "0x180669630")]
	public LocalizedInputMapEntry(string name)
	{
	}
}
