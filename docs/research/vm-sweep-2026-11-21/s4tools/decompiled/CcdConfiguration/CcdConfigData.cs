using System;
using Cpp2IlInjected;

namespace CcdConfiguration;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x2000381")]
public class CcdConfigData
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400144B")]
	[ReadOnly]
	public string Environment;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400144C")]
	[ReadOnly]
	public string Bucket;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400144D")]
	[ReadOnly]
	public string Badge;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400144E")]
	[ReadOnly]
	public string AccessToken;

	[Cpp2IlInjected.Token(Token = "0x6001299")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public CcdConfigData()
	{
	}
}
