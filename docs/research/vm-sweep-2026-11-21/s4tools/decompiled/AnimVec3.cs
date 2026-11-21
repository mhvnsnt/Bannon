using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200007D")]
public class AnimVec3 : AnimValue<Vector3>
{
	[Cpp2IlInjected.Token(Token = "0x6000265")]
	[Cpp2IlInjected.Address(RVA = "0x3DF0C0", Offset = "0x3DE0C0", VA = "0x1803DF0C0", Slot = "4")]
	public override Vector3 Update(float step)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6000266")]
	[Cpp2IlInjected.Address(RVA = "0x3DF1D0", Offset = "0x3DE1D0", VA = "0x1803DF1D0")]
	public AnimVec3()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000267")]
	[Cpp2IlInjected.Address(RVA = "0x3DF230", Offset = "0x3DE230", VA = "0x1803DF230")]
	public AnimVec3(Vector3 value)
	{
	}
}
