using Cpp2IlInjected;
using UnityEngine;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x2000474")]
public static class OctDirX
{
	[Cpp2IlInjected.Token(Token = "0x60018DD")]
	[Cpp2IlInjected.Address(RVA = "0x4CB2C0", Offset = "0x4CA2C0", VA = "0x1804CB2C0")]
	public static float AngleCW(this OctDir to, OctDir from = OctDir.Up, float circumference = 360f)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x60018DE")]
	[Cpp2IlInjected.Address(RVA = "0x4CB2E0", Offset = "0x4CA2E0", VA = "0x1804CB2E0")]
	public static OctDir ToSimpleDir(this float angle, float up = 0f, float circumference = 360f)
	{
		return default(OctDir);
	}

	[Cpp2IlInjected.Token(Token = "0x60018DF")]
	[Cpp2IlInjected.Address(RVA = "0x4CB320", Offset = "0x4CA320", VA = "0x1804CB320")]
	public static Vector3 ToV3XZ(this OctDir dir)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x60018E0")]
	[Cpp2IlInjected.Address(RVA = "0x4CB3F0", Offset = "0x4CA3F0", VA = "0x1804CB3F0")]
	public static v2i ToV2i(this OctDir dir)
	{
		return default(v2i);
	}

	[Cpp2IlInjected.Token(Token = "0x60018E1")]
	[Cpp2IlInjected.Address(RVA = "0x4CB4D0", Offset = "0x4CA4D0", VA = "0x1804CB4D0")]
	public static OctDir ToSimpleDirXZ(this Vector3 vect)
	{
		return default(OctDir);
	}

	[Cpp2IlInjected.Token(Token = "0x60018E2")]
	[Cpp2IlInjected.Address(RVA = "0x4CB5E0", Offset = "0x4CA5E0", VA = "0x1804CB5E0")]
	public static OctDir Negative(this OctDir dir)
	{
		return default(OctDir);
	}
}
