using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cpp2IlInjected;

namespace CoreNet.Utils;

[Cpp2IlInjected.Token(Token = "0x20003AF")]
public class SpawnParams
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40014FC")]
	private List<ISpawnParam> heldParams;

	[Cpp2IlInjected.Token(Token = "0x60013DA")]
	[Cpp2IlInjected.Address(RVA = "0x48E580", Offset = "0x48D580", VA = "0x18048E580")]
	public bool AddParam(ISpawnParam param)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60013DB")]
	[Cpp2IlInjected.Address(RVA = "0x48E720", Offset = "0x48D720", VA = "0x18048E720")]
	public bool CheckParamExists(string paramName)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60013DC")]
	[Cpp2IlInjected.Address(RVA = "0x48E7F0", Offset = "0x48D7F0", VA = "0x18048E7F0")]
	public ISpawnParam GetParam(string paramName)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60013DD")]
	[Cpp2IlInjected.Address(RVA = "0xBC88C0", Offset = "0xBC78C0", VA = "0x180BC88C0")]
	public bool GetParam<T>(string paramName, [Out] T result, T defaultvalue)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60013DE")]
	[Cpp2IlInjected.Address(RVA = "0x48E8E0", Offset = "0x48D8E0", VA = "0x18048E8E0")]
	public bool RemoveParam(string paramName)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60013DF")]
	[Cpp2IlInjected.Address(RVA = "0xBC8780", Offset = "0xBC7780", VA = "0x180BC8780")]
	public void ChangeParam<T>(string paramName, T value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013E0")]
	[Cpp2IlInjected.Address(RVA = "0x48E9F0", Offset = "0x48D9F0", VA = "0x18048E9F0")]
	public SpawnParams Copy()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60013E1")]
	[Cpp2IlInjected.Address(RVA = "0x48EAD0", Offset = "0x48DAD0", VA = "0x18048EAD0")]
	public SpawnParams()
	{
	}
}
