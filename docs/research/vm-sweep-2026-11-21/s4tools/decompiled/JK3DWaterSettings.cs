using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000096")]
public class JK3DWaterSettings : JK3DMeshMod
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40001E9")]
	public float speedX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x40001EA")]
	public float speedY;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40001EB")]
	[Range(0f, 1f)]
	public float fresnelIntensity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x40001EC")]
	[Range(0f, 1f)]
	public float rippleIntensity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40001ED")]
	[Range(0f, 1f)]
	public float alpha;

	[Cpp2IlInjected.Token(Token = "0x6000294")]
	[Cpp2IlInjected.Address(RVA = "0x3E0CB0", Offset = "0x3DFCB0", VA = "0x1803E0CB0")]
	public JK3DWaterSettings()
	{
	}
}
