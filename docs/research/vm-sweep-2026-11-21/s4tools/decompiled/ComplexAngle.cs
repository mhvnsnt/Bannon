using System;
using Cpp2IlInjected;
using UnityEngine;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x2000097")]
public struct ComplexAngle
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40001EE")]
	public float r;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
	[Cpp2IlInjected.Token(Token = "0x40001EF")]
	public float i;

	[Cpp2IlInjected.Token(Token = "0x40001F0")]
	public const float cwRevRadians = (float)Math.PI * -2f;

	[Cpp2IlInjected.Token(Token = "0x40001F1")]
	public const float cwRevDegrees = 360f;

	[Cpp2IlInjected.Token(Token = "0x40001F2")]
	public static readonly ComplexAngle radian;

	[Cpp2IlInjected.Token(Token = "0x40001F3")]
	public static readonly ComplexAngle cwDegree;

	[Cpp2IlInjected.Token(Token = "0x40001F4")]
	public static readonly ComplexAngle cwRev;

	[Cpp2IlInjected.Token(Token = "0x40001F5")]
	public static readonly ComplexAngle zero;

	[Cpp2IlInjected.Token(Token = "0x40001F6")]
	public static readonly ComplexAngle cwQuarter;

	[Cpp2IlInjected.Token(Token = "0x40001F7")]
	public static readonly ComplexAngle cwHalf;

	[Cpp2IlInjected.Token(Token = "0x40001F8")]
	public static readonly ComplexAngle cwThreeQuarters;

	[Cpp2IlInjected.Token(Token = "0x17000030")]
	public float euler
	{
		[Cpp2IlInjected.Token(Token = "0x600029E")]
		[Cpp2IlInjected.Address(RVA = "0x3E0EF0", Offset = "0x3DFEF0", VA = "0x1803E0EF0")]
		get
		{
			return default(float);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000031")]
	public Vector2 direction
	{
		[Cpp2IlInjected.Token(Token = "0x600029F")]
		[Cpp2IlInjected.Address(RVA = "0x3E0E90", Offset = "0x3DFE90", VA = "0x1803E0E90")]
		get
		{
			return default(Vector2);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000032")]
	public Vector3 directionXZ
	{
		[Cpp2IlInjected.Token(Token = "0x60002A0")]
		[Cpp2IlInjected.Address(RVA = "0x3E0F00", Offset = "0x3DFF00", VA = "0x1803E0F00")]
		get
		{
			return default(Vector3);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000033")]
	public Vector3 directionXY
	{
		[Cpp2IlInjected.Token(Token = "0x60002A1")]
		[Cpp2IlInjected.Address(RVA = "0x3E0F20", Offset = "0x3DFF20", VA = "0x1803E0F20")]
		get
		{
			return default(Vector3);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000034")]
	public Vector3 directionYZ
	{
		[Cpp2IlInjected.Token(Token = "0x60002A2")]
		[Cpp2IlInjected.Address(RVA = "0x3E0F40", Offset = "0x3DFF40", VA = "0x1803E0F40")]
		get
		{
			return default(Vector3);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000035")]
	public ComplexAngle normalize
	{
		[Cpp2IlInjected.Token(Token = "0x60002A3")]
		[Cpp2IlInjected.Address(RVA = "0x3E0F60", Offset = "0x3DFF60", VA = "0x1803E0F60")]
		get
		{
			return default(ComplexAngle);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000036")]
	public ComplexAngle conjugate
	{
		[Cpp2IlInjected.Token(Token = "0x60002A4")]
		[Cpp2IlInjected.Address(RVA = "0x3E0FD0", Offset = "0x3DFFD0", VA = "0x1803E0FD0")]
		get
		{
			return default(ComplexAngle);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000295")]
	[Cpp2IlInjected.Address(RVA = "0x373AA0", Offset = "0x372AA0", VA = "0x180373AA0")]
	public ComplexAngle(float r, float c)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000296")]
	[Cpp2IlInjected.Address(RVA = "0x3E0D20", Offset = "0x3DFD20", VA = "0x1803E0D20", Slot = "3")]
	public override string ToString()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000297")]
	[Cpp2IlInjected.Address(RVA = "0x3E0DB0", Offset = "0x3DFDB0", VA = "0x1803E0DB0")]
	public static ComplexAngle FromEuler(float angle)
	{
		return default(ComplexAngle);
	}

	[Cpp2IlInjected.Token(Token = "0x6000298")]
	[Cpp2IlInjected.Address(RVA = "0x3E0DF0", Offset = "0x3DFDF0", VA = "0x1803E0DF0")]
	public static ComplexAngle FromVec(Vector2 dir)
	{
		return default(ComplexAngle);
	}

	[Cpp2IlInjected.Token(Token = "0x6000299")]
	[Cpp2IlInjected.Address(RVA = "0x3E0E30", Offset = "0x3DFE30", VA = "0x1803E0E30")]
	public static ComplexAngle FromVecXZ(Vector3 dir)
	{
		return default(ComplexAngle);
	}

	[Cpp2IlInjected.Token(Token = "0x600029A")]
	[Cpp2IlInjected.Address(RVA = "0x3E0E70", Offset = "0x3DFE70", VA = "0x1803E0E70")]
	public static ComplexAngle FromVecPrenormalized(Vector2 direction)
	{
		return default(ComplexAngle);
	}

	[Cpp2IlInjected.Token(Token = "0x600029B")]
	[Cpp2IlInjected.Address(RVA = "0x3E0E90", Offset = "0x3DFE90", VA = "0x1803E0E90")]
	public static ComplexAngle FromVecXYPrenormalized(Vector3 direction)
	{
		return default(ComplexAngle);
	}

	[Cpp2IlInjected.Token(Token = "0x600029C")]
	[Cpp2IlInjected.Address(RVA = "0x3E0EB0", Offset = "0x3DFEB0", VA = "0x1803E0EB0")]
	public static ComplexAngle FromVecYZPrenormalized(Vector3 direction)
	{
		return default(ComplexAngle);
	}

	[Cpp2IlInjected.Token(Token = "0x600029D")]
	[Cpp2IlInjected.Address(RVA = "0x3E0ED0", Offset = "0x3DFED0", VA = "0x1803E0ED0")]
	public static ComplexAngle FromVecXZPrenormalized(Vector3 direction)
	{
		return default(ComplexAngle);
	}

	[Cpp2IlInjected.Token(Token = "0x60002A5")]
	[Cpp2IlInjected.Address(RVA = "0x3E0FF0", Offset = "0x3DFFF0", VA = "0x1803E0FF0")]
	public static Vector2 operator *(ComplexAngle a, Vector2 b)
	{
		return default(Vector2);
	}

	[Cpp2IlInjected.Token(Token = "0x60002A6")]
	[Cpp2IlInjected.Address(RVA = "0x3E1040", Offset = "0x3E0040", VA = "0x1803E1040")]
	public static ComplexAngle operator *(ComplexAngle a, float s)
	{
		return default(ComplexAngle);
	}

	[Cpp2IlInjected.Token(Token = "0x60002A7")]
	[Cpp2IlInjected.Address(RVA = "0x3E1070", Offset = "0x3E0070", VA = "0x1803E1070")]
	public static ComplexAngle operator -(ComplexAngle a, ComplexAngle b)
	{
		return default(ComplexAngle);
	}

	[Cpp2IlInjected.Token(Token = "0x60002A8")]
	[Cpp2IlInjected.Address(RVA = "0x3E10B0", Offset = "0x3E00B0", VA = "0x1803E10B0")]
	public static ComplexAngle operator +(ComplexAngle a, ComplexAngle b)
	{
		return default(ComplexAngle);
	}

	[Cpp2IlInjected.Token(Token = "0x60002A9")]
	[Cpp2IlInjected.Address(RVA = "0x3E0FF0", Offset = "0x3DFFF0", VA = "0x1803E0FF0")]
	public static ComplexAngle operator *(ComplexAngle a, ComplexAngle b)
	{
		return default(ComplexAngle);
	}

	[Cpp2IlInjected.Token(Token = "0x60002AA")]
	[Cpp2IlInjected.Address(RVA = "0x3E10F0", Offset = "0x3E00F0", VA = "0x1803E10F0")]
	public static float GetEulerBetween(ComplexAngle a, ComplexAngle b)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x60002AB")]
	[Cpp2IlInjected.Address(RVA = "0x3E1180", Offset = "0x3E0180", VA = "0x1803E1180")]
	public static ComplexAngle Nlerp(ComplexAngle a, ComplexAngle b, float t)
	{
		return default(ComplexAngle);
	}

	[Cpp2IlInjected.Token(Token = "0x60002AC")]
	[Cpp2IlInjected.Address(RVA = "0x3E1260", Offset = "0x3E0260", VA = "0x1803E1260")]
	public static ComplexAngle Slerp(ComplexAngle a, ComplexAngle b, float t)
	{
		return default(ComplexAngle);
	}
}
