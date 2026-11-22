using Cpp2IlInjected;
using UnityEngine;

namespace Utils;

[Cpp2IlInjected.Token(Token = "0x2000319")]
public static class MathUtils
{
	[Cpp2IlInjected.Token(Token = "0x200031A")]
	public static class BezierCurveUtils
	{
		[Cpp2IlInjected.Token(Token = "0x200031B")]
		public enum CurveType
		{
			[Cpp2IlInjected.Token(Token = "0x4001128")]
			Linear,
			[Cpp2IlInjected.Token(Token = "0x4001129")]
			Quadratic,
			[Cpp2IlInjected.Token(Token = "0x400112A")]
			Cubic
		}

		[Cpp2IlInjected.Token(Token = "0x6000FD3")]
		[Cpp2IlInjected.Address(RVA = "0x4198E0", Offset = "0x4188E0", VA = "0x1804198E0")]
		public static float Linear(float a, float b, float t)
		{
			return default(float);
		}

		[Cpp2IlInjected.Token(Token = "0x6000FD4")]
		[Cpp2IlInjected.Address(RVA = "0x4198F0", Offset = "0x4188F0", VA = "0x1804198F0")]
		public static float LinearDerivative(float a, float b, float t)
		{
			return default(float);
		}

		[Cpp2IlInjected.Token(Token = "0x6000FD5")]
		[Cpp2IlInjected.Address(RVA = "0x419900", Offset = "0x418900", VA = "0x180419900")]
		public static float Quadratic(float a, float b, float c, float t)
		{
			return default(float);
		}

		[Cpp2IlInjected.Token(Token = "0x6000FD6")]
		[Cpp2IlInjected.Address(RVA = "0x419940", Offset = "0x418940", VA = "0x180419940")]
		public static float QuadraticDerivative(float a, float b, float c, float t)
		{
			return default(float);
		}

		[Cpp2IlInjected.Token(Token = "0x6000FD7")]
		[Cpp2IlInjected.Address(RVA = "0x419970", Offset = "0x418970", VA = "0x180419970")]
		public static float Cubic(float a, float b, float c, float d, float t)
		{
			return default(float);
		}

		[Cpp2IlInjected.Token(Token = "0x6000FD8")]
		[Cpp2IlInjected.Address(RVA = "0x4199F0", Offset = "0x4189F0", VA = "0x1804199F0")]
		public static float CubicDerivative(float a, float b, float c, float d, float t)
		{
			return default(float);
		}

		[Cpp2IlInjected.Token(Token = "0x6000FD9")]
		[Cpp2IlInjected.Address(RVA = "0x419A80", Offset = "0x418A80", VA = "0x180419A80")]
		public static Vector2 Linear(Vector2 a, Vector2 b, float t)
		{
			return default(Vector2);
		}

		[Cpp2IlInjected.Token(Token = "0x6000FDA")]
		[Cpp2IlInjected.Address(RVA = "0x419AD0", Offset = "0x418AD0", VA = "0x180419AD0")]
		public static Vector2 Quadratic(Vector2 a, Vector2 b, Vector2 c, float t)
		{
			return default(Vector2);
		}

		[Cpp2IlInjected.Token(Token = "0x6000FDB")]
		[Cpp2IlInjected.Address(RVA = "0x419B50", Offset = "0x418B50", VA = "0x180419B50")]
		public static Vector2 Cubic(Vector2 a, Vector2 b, Vector2 c, Vector2 d, float t)
		{
			return default(Vector2);
		}

		[Cpp2IlInjected.Token(Token = "0x6000FDC")]
		[Cpp2IlInjected.Address(RVA = "0x419C20", Offset = "0x418C20", VA = "0x180419C20")]
		public static Vector2 LinearDerivative(Vector2 a, Vector2 b, float t)
		{
			return default(Vector2);
		}

		[Cpp2IlInjected.Token(Token = "0x6000FDD")]
		[Cpp2IlInjected.Address(RVA = "0x419C60", Offset = "0x418C60", VA = "0x180419C60")]
		public static Vector2 QuadraticDerivative(Vector2 a, Vector2 b, Vector2 c, float t)
		{
			return default(Vector2);
		}

		[Cpp2IlInjected.Token(Token = "0x6000FDE")]
		[Cpp2IlInjected.Address(RVA = "0x419CE0", Offset = "0x418CE0", VA = "0x180419CE0")]
		public static Vector2 CubicDerivative(Vector2 a, Vector2 b, Vector2 c, Vector2 d, float t)
		{
			return default(Vector2);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000FCF")]
	[Cpp2IlInjected.Address(RVA = "0x419610", Offset = "0x418610", VA = "0x180419610")]
	public static Quaternion AverageQuaternion(Vector4 cumulative, Quaternion newRotation, float weight, Quaternion firstRotation, int addAmount)
	{
		return default(Quaternion);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FD0")]
	[Cpp2IlInjected.Address(RVA = "0x4197E0", Offset = "0x4187E0", VA = "0x1804197E0")]
	public static Quaternion NormalizeQuaternion(float x, float y, float z, float w)
	{
		return default(Quaternion);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FD1")]
	[Cpp2IlInjected.Address(RVA = "0x419860", Offset = "0x418860", VA = "0x180419860")]
	public static Quaternion InverseSignQuaternion(Quaternion q)
	{
		return default(Quaternion);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FD2")]
	[Cpp2IlInjected.Address(RVA = "0x419880", Offset = "0x418880", VA = "0x180419880")]
	public static bool AreQuaternionsClose(Quaternion q1, Quaternion q2)
	{
		return default(bool);
	}
}
