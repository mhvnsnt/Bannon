using System;
using Cpp2IlInjected;

namespace CoreNet.Utils;

[Cpp2IlInjected.Token(Token = "0x20003AE")]
public class SpawnParam<T> : ISpawnParam
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40014FA")]
	private string _paramName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40014FB")]
	private T _paramValue;

	[Cpp2IlInjected.Token(Token = "0x60013D6")]
	[Cpp2IlInjected.Address(RVA = "0x3B51D0", Offset = "0x3B41D0", VA = "0x1803B51D0", Slot = "4")]
	public string GetParamName()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60013D7")]
	[Cpp2IlInjected.Address(RVA = "0xD30F60", Offset = "0xD2FF60", VA = "0x180D30F60", Slot = "5")]
	public object GetParamValue()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60013D8")]
	[Cpp2IlInjected.Address(RVA = "0xD30FA0", Offset = "0xD2FFA0", VA = "0x180D30FA0")]
	public Type GetParamType()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60013D9")]
	[Cpp2IlInjected.Address(RVA = "0x64A090", Offset = "0x649090", VA = "0x18064A090")]
	public SpawnParam(string name, T value)
	{
	}
}
