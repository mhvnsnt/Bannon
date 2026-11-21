using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200007E")]
public class AnimVec4 : AnimValue<Vector4>
{
	[Cpp2IlInjected.Token(Token = "0x6000268")]
	[Cpp2IlInjected.Address(RVA = "0x3DF340", Offset = "0x3DE340", VA = "0x1803DF340", Slot = "4")]
	public override Vector4 Update(float step)
	{
		return default(Vector4);
	}

	[Cpp2IlInjected.Token(Token = "0x6000269")]
	[Cpp2IlInjected.Address(RVA = "0x3DF450", Offset = "0x3DE450", VA = "0x1803DF450")]
	public AnimVec4()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600026A")]
	[Cpp2IlInjected.Address(RVA = "0x3DF4B0", Offset = "0x3DE4B0", VA = "0x1803DF4B0")]
	public AnimVec4(Vector4 value)
	{
	}
}
