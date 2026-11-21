using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000094")]
[ExecuteInEditMode]
[RequireComponent(typeof(JK3DReference))]
public class JK3DUV2Scalar : JK3DMeshMod
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40001E5")]
	public Vector2 tiling;

	[Cpp2IlInjected.Token(Token = "0x6000292")]
	[Cpp2IlInjected.Address(RVA = "0x3E0C20", Offset = "0x3DFC20", VA = "0x1803E0C20")]
	public JK3DUV2Scalar()
	{
	}
}
