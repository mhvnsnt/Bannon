using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x200046D")]
public static class Bitwise
{
	[StructLayout(2)]
	[Cpp2IlInjected.Token(Token = "0x200046E")]
	public struct TypeUnion
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40017B3")]
		public int Int32Bits;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40017B4")]
		public float FloatBits;
	}

	[Cpp2IlInjected.Token(Token = "0x60018BA")]
	[Cpp2IlInjected.Address(RVA = "0x4CA2B0", Offset = "0x4C92B0", VA = "0x1804CA2B0")]
	public static long IntsToLong(int msbs, int lsbs)
	{
		return default(long);
	}

	[Cpp2IlInjected.Token(Token = "0x60018BB")]
	[Cpp2IlInjected.Address(RVA = "0x4CA2C0", Offset = "0x4C92C0", VA = "0x1804CA2C0")]
	public static void LongToInts(long theLong, [Out] int msbs, [Out] int lsbs)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60018BC")]
	[Cpp2IlInjected.Address(RVA = "0x4CA2E0", Offset = "0x4C92E0", VA = "0x1804CA2E0")]
	public static int BitRotate_u32(int value, int shift)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x60018BD")]
	[Cpp2IlInjected.Address(RVA = "0x4CA300", Offset = "0x4C9300", VA = "0x1804CA300")]
	public static int BitRotate_u16(int value, int shift)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x60018BE")]
	[Cpp2IlInjected.Address(RVA = "0x4CA330", Offset = "0x4C9330", VA = "0x1804CA330")]
	public static int BitRotate_u8(int value, int shift)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x60018BF")]
	[Cpp2IlInjected.Address(RVA = "0x4CA360", Offset = "0x4C9360", VA = "0x1804CA360")]
	public static float PackVector2ToFloat(Vector2 input, float scale = 10000f)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x60018C0")]
	[Cpp2IlInjected.Address(RVA = "0x4CA3A0", Offset = "0x4C93A0", VA = "0x1804CA3A0")]
	public static Vector2 UnPackFloatToVector2(float input, float scale = 10000f)
	{
		return default(Vector2);
	}

	[Cpp2IlInjected.Token(Token = "0x60018C1")]
	[Cpp2IlInjected.Address(RVA = "0x4CA3E0", Offset = "0x4C93E0", VA = "0x1804CA3E0")]
	public static int PackVector2ToInt32(Vector2 v)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x60018C2")]
	[Cpp2IlInjected.Address(RVA = "0x4CA410", Offset = "0x4C9410", VA = "0x1804CA410")]
	public static Vector2 UnpackInt32ToVector2(int v)
	{
		return default(Vector2);
	}
}
