using Cpp2IlInjected;
using UnityEngine;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x2000472")]
public struct Matrix2x2
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40017BB")]
	public float m00;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
	[Cpp2IlInjected.Token(Token = "0x40017BC")]
	public float m01;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
	[Cpp2IlInjected.Token(Token = "0x40017BD")]
	public float m10;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC")]
	[Cpp2IlInjected.Token(Token = "0x40017BE")]
	public float m11;

	[Cpp2IlInjected.Token(Token = "0x40017BF")]
	public static readonly Matrix2x2 Identity;

	[Cpp2IlInjected.Token(Token = "0x60018D6")]
	[Cpp2IlInjected.Address(RVA = "0x4CB100", Offset = "0x4CA100", VA = "0x1804CB100")]
	public Matrix2x2(float m00, float m01, float m10, float m11)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60018D7")]
	[Cpp2IlInjected.Address(RVA = "0x4CB120", Offset = "0x4CA120", VA = "0x1804CB120")]
	public static Matrix2x2 Rotation(float angle)
	{
		return default(Matrix2x2);
	}

	[Cpp2IlInjected.Token(Token = "0x60018D8")]
	[Cpp2IlInjected.Address(RVA = "0x4CB180", Offset = "0x4CA180", VA = "0x1804CB180")]
	public static Matrix2x2 RotationFromVec2(Vector2 vec)
	{
		return default(Matrix2x2);
	}

	[Cpp2IlInjected.Token(Token = "0x60018D9")]
	[Cpp2IlInjected.Address(RVA = "0x3E0EF0", Offset = "0x3DFEF0", VA = "0x1803E0EF0")]
	public static float Mat22GetAngle(Matrix2x2 mat)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x60018DA")]
	[Cpp2IlInjected.Address(RVA = "0x4CB1C0", Offset = "0x4CA1C0", VA = "0x1804CB1C0")]
	public static Matrix2x2 Mat22Inverse(Matrix2x2 mat)
	{
		return default(Matrix2x2);
	}

	[Cpp2IlInjected.Token(Token = "0x60018DB")]
	[Cpp2IlInjected.Address(RVA = "0x4CB240", Offset = "0x4CA240", VA = "0x1804CB240")]
	public static Vector2 operator *(Matrix2x2 mat, Vector2 vec)
	{
		return default(Vector2);
	}
}
