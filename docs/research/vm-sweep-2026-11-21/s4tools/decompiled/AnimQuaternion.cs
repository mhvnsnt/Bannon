using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200007F")]
public class AnimQuaternion : AnimValue<Quaternion>
{
	[Cpp2IlInjected.Token(Token = "0x600026B")]
	[Cpp2IlInjected.Address(RVA = "0x3DF5A0", Offset = "0x3DE5A0", VA = "0x1803DF5A0", Slot = "4")]
	public override Quaternion Update(float step)
	{
		return default(Quaternion);
	}

	[Cpp2IlInjected.Token(Token = "0x600026C")]
	[Cpp2IlInjected.Address(RVA = "0x3DF680", Offset = "0x3DE680", VA = "0x1803DF680")]
	public AnimQuaternion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600026D")]
	[Cpp2IlInjected.Address(RVA = "0x3DF6E0", Offset = "0x3DE6E0", VA = "0x1803DF6E0")]
	public AnimQuaternion(Quaternion value)
	{
	}
}
