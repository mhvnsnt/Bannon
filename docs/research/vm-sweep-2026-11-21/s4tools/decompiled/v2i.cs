using System;
using System.Collections.Generic;
using System.IO;
using Coatsink.Common;
using Cpp2IlInjected;
using UnityEngine;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x2000098")]
[Serializer.ExcludeAllFields]
public struct v2i : Serializer.ISelfConstructor
{
	[Cpp2IlInjected.Token(Token = "0x2000099")]
	private class EQComparer : EqualityComparer<v2i>
	{
		[Cpp2IlInjected.Token(Token = "0x60002D0")]
		[Cpp2IlInjected.Address(RVA = "0x3E25F0", Offset = "0x3E15F0", VA = "0x1803E25F0", Slot = "8")]
		public override bool Equals(v2i v1, v2i v2)
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60002D1")]
		[Cpp2IlInjected.Address(RVA = "0x3E2670", Offset = "0x3E1670", VA = "0x1803E2670", Slot = "9")]
		public override int GetHashCode(v2i v)
		{
			return default(int);
		}

		[Cpp2IlInjected.Token(Token = "0x60002D2")]
		[Cpp2IlInjected.Address(RVA = "0x3E26C0", Offset = "0x3E16C0", VA = "0x1803E26C0")]
		public EQComparer()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40001F9")]
	public int x;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
	[Cpp2IlInjected.Token(Token = "0x40001FA")]
	public int y;

	[Cpp2IlInjected.Token(Token = "0x40001FB")]
	public static readonly v2i zero;

	[Cpp2IlInjected.Token(Token = "0x40001FC")]
	public static readonly v2i one;

	[Cpp2IlInjected.Token(Token = "0x40001FD")]
	public static readonly v2i left;

	[Cpp2IlInjected.Token(Token = "0x40001FE")]
	public static readonly v2i right;

	[Cpp2IlInjected.Token(Token = "0x40001FF")]
	public static readonly v2i up;

	[Cpp2IlInjected.Token(Token = "0x4000200")]
	public static readonly v2i down;

	[Cpp2IlInjected.Token(Token = "0x4000201")]
	public static readonly EqualityComparer<v2i> eqComparer;

	[Cpp2IlInjected.Token(Token = "0x17000037")]
	public float Magnitude
	{
		[Cpp2IlInjected.Token(Token = "0x60002C1")]
		[Cpp2IlInjected.Address(RVA = "0x3E1C50", Offset = "0x3E0C50", VA = "0x1803E1C50")]
		get
		{
			return default(float);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000038")]
	public int this[uint index]
	{
		[Cpp2IlInjected.Token(Token = "0x60002C8")]
		[Cpp2IlInjected.Address(RVA = "0x3E2020", Offset = "0x3E1020", VA = "0x1803E2020")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x60002C9")]
		[Cpp2IlInjected.Address(RVA = "0x3E2040", Offset = "0x3E1040", VA = "0x1803E2040")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60002AE")]
	[Cpp2IlInjected.Address(RVA = "0x3E16D0", Offset = "0x3E06D0", VA = "0x1803E16D0")]
	public v2i(int x, int y)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60002AF")]
	[Cpp2IlInjected.Address(RVA = "0x3E16E0", Offset = "0x3E06E0", VA = "0x1803E16E0")]
	public v2i(Vector2 v)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60002B0")]
	[Cpp2IlInjected.Address(RVA = "0x3E1700", Offset = "0x3E0700", VA = "0x1803E1700")]
	private v2i(BinaryReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60002B1")]
	[Cpp2IlInjected.Address(RVA = "0x3E1760", Offset = "0x3E0760", VA = "0x1803E1760", Slot = "4")]
	public void Deconstruct(BinaryWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60002B2")]
	[Cpp2IlInjected.Address(RVA = "0x3E17C0", Offset = "0x3E07C0", VA = "0x1803E17C0")]
	public static v2i operator +(v2i lhs, v2i rhs)
	{
		return default(v2i);
	}

	[Cpp2IlInjected.Token(Token = "0x60002B3")]
	[Cpp2IlInjected.Address(RVA = "0x3E17E0", Offset = "0x3E07E0", VA = "0x1803E17E0")]
	public static v2i operator -(v2i lhs, v2i rhs)
	{
		return default(v2i);
	}

	[Cpp2IlInjected.Token(Token = "0x60002B4")]
	[Cpp2IlInjected.Address(RVA = "0x3E1800", Offset = "0x3E0800", VA = "0x1803E1800")]
	public static v2i operator *(v2i lhs, int scalar)
	{
		return default(v2i);
	}

	[Cpp2IlInjected.Token(Token = "0x60002B5")]
	[Cpp2IlInjected.Address(RVA = "0x3E1820", Offset = "0x3E0820", VA = "0x1803E1820")]
	public static v2i operator /(v2i lhs, int scalar)
	{
		return default(v2i);
	}

	[Cpp2IlInjected.Token(Token = "0x60002B6")]
	[Cpp2IlInjected.Address(RVA = "0x3E1850", Offset = "0x3E0850", VA = "0x1803E1850")]
	public static v2i operator -(v2i v0)
	{
		return default(v2i);
	}

	[Cpp2IlInjected.Token(Token = "0x60002B7")]
	[Cpp2IlInjected.Address(RVA = "0x3E1870", Offset = "0x3E0870", VA = "0x1803E1870")]
	public static v2i operator +(v2i v0, OctDir dir)
	{
		return default(v2i);
	}

	[Cpp2IlInjected.Token(Token = "0x60002B8")]
	[Cpp2IlInjected.Address(RVA = "0x3E18C0", Offset = "0x3E08C0", VA = "0x1803E18C0")]
	public static v2i operator -(v2i v0, OctDir dir)
	{
		return default(v2i);
	}

	[Cpp2IlInjected.Token(Token = "0x60002B9")]
	[Cpp2IlInjected.Address(RVA = "0x3E1920", Offset = "0x3E0920", VA = "0x1803E1920")]
	public static v2i Scale(v2i v0, v2i v1)
	{
		return default(v2i);
	}

	[Cpp2IlInjected.Token(Token = "0x60002BA")]
	[Cpp2IlInjected.Address(RVA = "0x3E1940", Offset = "0x3E0940", VA = "0x1803E1940")]
	public static v2i InvScale(v2i v0, v2i v1)
	{
		return default(v2i);
	}

	[Cpp2IlInjected.Token(Token = "0x60002BB")]
	[Cpp2IlInjected.Address(RVA = "0x3E1970", Offset = "0x3E0970", VA = "0x1803E1970")]
	public static Vector2 InvScaleFloat(v2i v0, v2i v1)
	{
		return default(Vector2);
	}

	[Cpp2IlInjected.Token(Token = "0x60002BC")]
	[Cpp2IlInjected.Address(RVA = "0x3E19B0", Offset = "0x3E09B0", VA = "0x1803E19B0")]
	public static v2i Min(v2i v0, v2i v1)
	{
		return default(v2i);
	}

	[Cpp2IlInjected.Token(Token = "0x60002BD")]
	[Cpp2IlInjected.Address(RVA = "0x3E1A30", Offset = "0x3E0A30", VA = "0x1803E1A30")]
	public static v2i Max(v2i v0, v2i v1)
	{
		return default(v2i);
	}

	[Cpp2IlInjected.Token(Token = "0x60002BE")]
	[Cpp2IlInjected.Address(RVA = "0x3E1AB0", Offset = "0x3E0AB0", VA = "0x1803E1AB0")]
	public static int Dot(v2i v0, v2i v1)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x60002BF")]
	[Cpp2IlInjected.Address(RVA = "0x3E1AD0", Offset = "0x3E0AD0", VA = "0x1803E1AD0")]
	public static int DistanceSqr(v2i v0, v2i v1)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x60002C0")]
	[Cpp2IlInjected.Address(RVA = "0x3E1B60", Offset = "0x3E0B60", VA = "0x1803E1B60")]
	public static float Distance(v2i v0, v2i v1)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x60002C2")]
	[Cpp2IlInjected.Address(RVA = "0x3E1C80", Offset = "0x3E0C80", VA = "0x1803E1C80")]
	public static int ManhattanDistance(v2i v0, v2i v1)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x60002C3")]
	[Cpp2IlInjected.Address(RVA = "0x3E1D30", Offset = "0x3E0D30", VA = "0x1803E1D30")]
	public static bool IsNeighbour(v2i v0, v2i v1)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60002C4")]
	[Cpp2IlInjected.Address(RVA = "0x3E1DD0", Offset = "0x3E0DD0", VA = "0x1803E1DD0")]
	public static v2i Normalize(v2i dir)
	{
		return default(v2i);
	}

	[Cpp2IlInjected.Token(Token = "0x60002C5")]
	[Cpp2IlInjected.Address(RVA = "0x3E1EC0", Offset = "0x3E0EC0", VA = "0x1803E1EC0")]
	public static v2i DirectionXZ(Vector3 direction)
	{
		return default(v2i);
	}

	[Cpp2IlInjected.Token(Token = "0x60002C6")]
	[Cpp2IlInjected.Address(RVA = "0x3E1F30", Offset = "0x3E0F30", VA = "0x1803E1F30")]
	public static Vector3 DirectionXZ(v2i direction)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x60002C7")]
	[Cpp2IlInjected.Address(RVA = "0x3E2000", Offset = "0x3E1000", VA = "0x1803E2000")]
	public static bool operator ==(v2i lhs, v2i rhs)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60002CA")]
	[Cpp2IlInjected.Address(RVA = "0x3E2060", Offset = "0x3E1060", VA = "0x1803E2060")]
	public static bool operator !=(v2i lhs, v2i rhs)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60002CB")]
	[Cpp2IlInjected.Address(RVA = "0x3E20E0", Offset = "0x3E10E0", VA = "0x1803E20E0")]
	public v2i SimpleClamped(float newMaxMag)
	{
		return default(v2i);
	}

	[Cpp2IlInjected.Token(Token = "0x60002CC")]
	[Cpp2IlInjected.Address(RVA = "0x3E2190", Offset = "0x3E1190", VA = "0x1803E2190", Slot = "3")]
	public override string ToString()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60002CD")]
	[Cpp2IlInjected.Address(RVA = "0x3E2390", Offset = "0x3E1390", VA = "0x1803E2390", Slot = "0")]
	public override bool Equals(object obj)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60002CE")]
	[Cpp2IlInjected.Address(RVA = "0x3E2490", Offset = "0x3E1490", VA = "0x1803E2490", Slot = "2")]
	public override int GetHashCode()
	{
		return default(int);
	}
}
