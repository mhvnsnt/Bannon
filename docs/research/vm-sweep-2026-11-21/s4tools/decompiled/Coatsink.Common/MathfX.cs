using System;
using Cpp2IlInjected;
using UnityEngine;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x2000470")]
public static class MathfX
{
	[Cpp2IlInjected.Token(Token = "0x2000471")]
	public enum SineRemapEaseType
	{
		[Cpp2IlInjected.Token(Token = "0x40017B8")]
		In,
		[Cpp2IlInjected.Token(Token = "0x40017B9")]
		Out,
		[Cpp2IlInjected.Token(Token = "0x40017BA")]
		InOut
	}

	[Cpp2IlInjected.Token(Token = "0x40017B5")]
	public const float tau = (float)Math.PI * 2f;

	[Cpp2IlInjected.Token(Token = "0x40017B6")]
	public const float radsPerDeg = (float)Math.PI / 180f;

	[Cpp2IlInjected.Token(Token = "0x60018CA")]
	[Cpp2IlInjected.Address(RVA = "0x4CA540", Offset = "0x4C9540", VA = "0x1804CA540")]
	public static float Percent(float min, float max, float value)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x60018CB")]
	[Cpp2IlInjected.Address(RVA = "0x4CA550", Offset = "0x4C9550", VA = "0x1804CA550")]
	public static bool CloseTo(this float source, float other, float maxDist)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60018CC")]
	[Cpp2IlInjected.Address(RVA = "0x4CA570", Offset = "0x4C9570", VA = "0x1804CA570")]
	public static Vector3 ClosestPointLineSegment(Vector3 point, Vector3 start, Vector3 end)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x60018CD")]
	[Cpp2IlInjected.Address(RVA = "0x4CA6D0", Offset = "0x4C96D0", VA = "0x1804CA6D0")]
	public static bool IntersectSegmentRectangle(Vector2 seg0, Vector2 seg1, Vector2 rectMin, Vector2 rectMax)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60018CE")]
	[Cpp2IlInjected.Address(RVA = "0x4CA840", Offset = "0x4C9840", VA = "0x1804CA840")]
	public static float LinearRemapLerp(float value, float valueStart = 0f, float valueEnd = 1f, float resultStart = 0f, float resultEnd = 1f)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x60018CF")]
	[Cpp2IlInjected.Address(RVA = "0x4CA860", Offset = "0x4C9860", VA = "0x1804CA860")]
	public static float SineRemapLerp(float value, SineRemapEaseType easeType = SineRemapEaseType.InOut, float valueStart = 0f, float valueEnd = 1f, float resultStart = 0f, float resultEnd = 1f)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x60018D0")]
	[Cpp2IlInjected.Address(RVA = "0x4CA900", Offset = "0x4C9900", VA = "0x1804CA900")]
	public static int Wrap(this int left, int right)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x60018D1")]
	[Cpp2IlInjected.Address(RVA = "0x4CA920", Offset = "0x4C9920", VA = "0x1804CA920")]
	public static float Wrap(this float left, float right)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x60018D2")]
	[Cpp2IlInjected.Address(RVA = "0x4CA950", Offset = "0x4C9950", VA = "0x1804CA950")]
	public static Quaternion LockedAxisBillboard(Vector3 position, Vector3 forward, Vector3 eye)
	{
		return default(Quaternion);
	}

	[Cpp2IlInjected.Token(Token = "0x60018D3")]
	[Cpp2IlInjected.Address(RVA = "0x4CAAE0", Offset = "0x4C9AE0", VA = "0x1804CAAE0")]
	public static float ForceAtEndsOfSpring(float springConst, float currentSpringDisplacement, float dampingCoefficient, float velocity)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x60018D4")]
	[Cpp2IlInjected.Address(RVA = "0x4CAB10", Offset = "0x4C9B10", VA = "0x1804CAB10")]
	public static Bounds GetWorldBounds(this GameObject go)
	{
		return default(Bounds);
	}

	[Cpp2IlInjected.Token(Token = "0x60018D5")]
	[Cpp2IlInjected.Address(RVA = "0x4CB0F0", Offset = "0x4CA0F0", VA = "0x1804CB0F0")]
	public static float Step(float edge, float x)
	{
		return default(float);
	}
}
