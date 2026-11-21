using Cpp2IlInjected;

[Cpp2IlInjected.Token(Token = "0x200007B")]
public class AnimFloat : AnimValue<float>
{
	[Cpp2IlInjected.Token(Token = "0x600025F")]
	[Cpp2IlInjected.Address(RVA = "0x3DED00", Offset = "0x3DDD00", VA = "0x1803DED00", Slot = "4")]
	public override float Update(float step)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000260")]
	[Cpp2IlInjected.Address(RVA = "0x3DED80", Offset = "0x3DDD80", VA = "0x1803DED80")]
	public AnimFloat()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000261")]
	[Cpp2IlInjected.Address(RVA = "0x3DEDE0", Offset = "0x3DDDE0", VA = "0x1803DEDE0")]
	public AnimFloat(float value)
	{
	}
}
