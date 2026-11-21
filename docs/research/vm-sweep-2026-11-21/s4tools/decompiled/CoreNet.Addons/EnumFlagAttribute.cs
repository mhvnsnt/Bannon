using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.Addons;

[Cpp2IlInjected.Token(Token = "0x20003A0")]
public class EnumFlagAttribute : PropertyAttribute
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40014DB")]
	public string enumName;

	[Cpp2IlInjected.Token(Token = "0x6001365")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public EnumFlagAttribute()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001366")]
	[Cpp2IlInjected.Address(RVA = "0x385220", Offset = "0x384220", VA = "0x180385220")]
	public EnumFlagAttribute(string name)
	{
	}
}
