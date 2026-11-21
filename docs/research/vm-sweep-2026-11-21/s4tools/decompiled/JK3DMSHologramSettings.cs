using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200008F")]
public class JK3DMSHologramSettings : JK3DMeshMod
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40001DF")]
	public Color color;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40001E0")]
	[Range(0f, 1f)]
	public float Alpha;

	[Cpp2IlInjected.Token(Token = "0x600028B")]
	[Cpp2IlInjected.Address(RVA = "0x3E0BD0", Offset = "0x3DFBD0", VA = "0x1803E0BD0")]
	public JK3DMSHologramSettings()
	{
	}
}
