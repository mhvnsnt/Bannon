using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x2000477")]
public static class VectorX
{
	[Cpp2IlInjected.Token(Token = "0x60018FB")]
	[Cpp2IlInjected.Address(RVA = "0x4CC2D0", Offset = "0x4CB2D0", VA = "0x1804CC2D0")]
	public static float Min(Vector3 v)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x60018FC")]
	[Cpp2IlInjected.Address(RVA = "0x4CC2F0", Offset = "0x4CB2F0", VA = "0x1804CC2F0")]
	public static float Max(Vector3 v)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x60018FD")]
	[Cpp2IlInjected.Address(RVA = "0x4CC310", Offset = "0x4CB310", VA = "0x1804CC310")]
	public static float Min(Vector2 v)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x60018FE")]
	[Cpp2IlInjected.Address(RVA = "0x4CC330", Offset = "0x4CB330", VA = "0x1804CC330")]
	public static float Max(Vector2 v)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x60018FF")]
	[Cpp2IlInjected.Address(RVA = "0x4CC350", Offset = "0x4CB350", VA = "0x1804CC350")]
	public static Vector2 Min(Vector2 a, Vector2 b)
	{
		return default(Vector2);
	}

	[Cpp2IlInjected.Token(Token = "0x6001900")]
	[Cpp2IlInjected.Address(RVA = "0x4CC390", Offset = "0x4CB390", VA = "0x1804CC390")]
	public static Vector2 Max(Vector2 a, Vector2 b)
	{
		return default(Vector2);
	}

	[Cpp2IlInjected.Token(Token = "0x6001901")]
	[Cpp2IlInjected.Address(RVA = "0x4CC3D0", Offset = "0x4CB3D0", VA = "0x1804CC3D0")]
	public static void OrthoNormal(Vector3 foward, [Out] Vector3 up, [Out] Vector3 right)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001902")]
	[Cpp2IlInjected.Address(RVA = "0x4CC590", Offset = "0x4CB590", VA = "0x1804CC590")]
	public static Vector2? IntersectionWith(this Ray2D ray1, Ray2D ray2)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001903")]
	[Cpp2IlInjected.Address(RVA = "0x4CC6F0", Offset = "0x4CB6F0", VA = "0x1804CC6F0")]
	public static Vector3 V2ToV3(this Vector2 v2, float z)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6001904")]
	[Cpp2IlInjected.Address(RVA = "0x3E0ED0", Offset = "0x3DFED0", VA = "0x1803E0ED0")]
	public static Vector2 xz(this Vector3 v)
	{
		return default(Vector2);
	}

	[Cpp2IlInjected.Token(Token = "0x6001905")]
	[Cpp2IlInjected.Address(RVA = "0x4CC720", Offset = "0x4CB720", VA = "0x1804CC720")]
	public static Vector3 xNy(this Vector2 v, float n = 0f)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6001906")]
	[Cpp2IlInjected.Address(RVA = "0x4CC750", Offset = "0x4CB750", VA = "0x1804CC750")]
	public static Vector4 V2ToV4(this Vector2 v2, float z, float w)
	{
		return default(Vector4);
	}

	[Cpp2IlInjected.Token(Token = "0x6001907")]
	[Cpp2IlInjected.Address(RVA = "0x4CC780", Offset = "0x4CB780", VA = "0x1804CC780")]
	public static Vector4 V3ToV4(this Vector3 v3, float w)
	{
		return default(Vector4);
	}

	[Cpp2IlInjected.Token(Token = "0x6001908")]
	[Cpp2IlInjected.Address(RVA = "0x4CC7A0", Offset = "0x4CB7A0", VA = "0x1804CC7A0")]
	public static Vector3 RepX(this Vector3 vect, float newVal)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6001909")]
	[Cpp2IlInjected.Address(RVA = "0x4CC7C0", Offset = "0x4CB7C0", VA = "0x1804CC7C0")]
	public static Vector3 RepY(this Vector3 vect, float newVal)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x600190A")]
	[Cpp2IlInjected.Address(RVA = "0x4CC7F0", Offset = "0x4CB7F0", VA = "0x1804CC7F0")]
	public static Vector3 RepZ(this Vector3 vect, float newVal)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x600190B")]
	[Cpp2IlInjected.Address(RVA = "0x4CC810", Offset = "0x4CB810", VA = "0x1804CC810")]
	public static Vector3 RepXY(this Vector3 vect, float newX, float newY)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x600190C")]
	[Cpp2IlInjected.Address(RVA = "0x4CC840", Offset = "0x4CB840", VA = "0x1804CC840")]
	public static Vector3 RepXZ(this Vector3 vect, float newX, float newZ)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x600190D")]
	[Cpp2IlInjected.Address(RVA = "0x4CC860", Offset = "0x4CB860", VA = "0x1804CC860")]
	public static Vector3 RepYZ(this Vector3 vect, float newY, float newZ)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x600190E")]
	[Cpp2IlInjected.Address(RVA = "0x4CC890", Offset = "0x4CB890", VA = "0x1804CC890")]
	public static Vector3 ScaleX(this Vector3 vect, float scale)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x600190F")]
	[Cpp2IlInjected.Address(RVA = "0x4CC8B0", Offset = "0x4CB8B0", VA = "0x1804CC8B0")]
	public static Vector3 ScaleY(this Vector3 vect, float scale)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6001910")]
	[Cpp2IlInjected.Address(RVA = "0x4CC8E0", Offset = "0x4CB8E0", VA = "0x1804CC8E0")]
	public static Vector3 ScaleZ(this Vector3 vect, float scale)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6001911")]
	[Cpp2IlInjected.Address(RVA = "0x4CC900", Offset = "0x4CB900", VA = "0x1804CC900")]
	public static Vector3 ScaleXY(this Vector3 vect, float scaleX, float scaleY)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6001912")]
	[Cpp2IlInjected.Address(RVA = "0x4CC930", Offset = "0x4CB930", VA = "0x1804CC930")]
	public static Vector3 ScaleXZ(this Vector3 vect, float scaleX, float scaleZ)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6001913")]
	[Cpp2IlInjected.Address(RVA = "0x4CC960", Offset = "0x4CB960", VA = "0x1804CC960")]
	public static Vector3 ScaleYZ(this Vector3 vect, float scaleY, float scaleZ)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6001914")]
	[Cpp2IlInjected.Address(RVA = "0x4CC9A0", Offset = "0x4CB9A0", VA = "0x1804CC9A0")]
	public static Vector3 ClampedToMagnitude(this Vector3 vect, float magClamp)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6001915")]
	[Cpp2IlInjected.Address(RVA = "0x4CCA60", Offset = "0x4CBA60", VA = "0x1804CCA60")]
	public static Vector2 ClampedToMagnitude(this Vector2 vect, float magClamp)
	{
		return default(Vector2);
	}

	[Cpp2IlInjected.Token(Token = "0x6001916")]
	[Cpp2IlInjected.Address(RVA = "0x4CCAE0", Offset = "0x4CBAE0", VA = "0x1804CCAE0")]
	public static Vector2 Rounded(this Vector2 vect)
	{
		return default(Vector2);
	}

	[Cpp2IlInjected.Token(Token = "0x6001917")]
	[Cpp2IlInjected.Address(RVA = "0x4CCB20", Offset = "0x4CBB20", VA = "0x1804CCB20")]
	public static Vector2 ClosestTo(this IList<Vector2> vects, Vector2 target)
	{
		return default(Vector2);
	}

	[Cpp2IlInjected.Token(Token = "0x6001918")]
	[Cpp2IlInjected.Address(RVA = "0x4CCD70", Offset = "0x4CBD70", VA = "0x1804CCD70")]
	public static bool IsCloseTo(this Vector2 vect, Vector2 other, float maxDist)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001919")]
	[Cpp2IlInjected.Address(RVA = "0x4CCDB0", Offset = "0x4CBDB0", VA = "0x1804CCDB0")]
	public static Vector3 V3LerpNoClamp(Vector3 from, Vector3 to, float t)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x600191A")]
	[Cpp2IlInjected.Address(RVA = "0x4CCE00", Offset = "0x4CBE00", VA = "0x1804CCE00")]
	public static Vector3 Reciprocal(this Vector3 vect)
	{
		return default(Vector3);
	}
}
