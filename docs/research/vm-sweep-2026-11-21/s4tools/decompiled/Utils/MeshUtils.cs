using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace Utils;

[Cpp2IlInjected.Token(Token = "0x200031C")]
public static class MeshUtils
{
	[Cpp2IlInjected.Token(Token = "0x400112B")]
	private static readonly float WIDTH_HEIGHT_RATIO;

	[Cpp2IlInjected.Token(Token = "0x400112C")]
	private static Dictionary<int, Mesh> _Cylinders;

	[Cpp2IlInjected.Token(Token = "0x6000FDF")]
	[Cpp2IlInjected.Address(RVA = "0x419DB0", Offset = "0x418DB0", VA = "0x180419DB0")]
	public static Mesh GetCylinderMesh(int sides)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000FE0")]
	[Cpp2IlInjected.Address(RVA = "0x41A0F0", Offset = "0x4190F0", VA = "0x18041A0F0")]
	private static bool HaveCylinder(int sides)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FE1")]
	[Cpp2IlInjected.Address(RVA = "0x41A300", Offset = "0x419300", VA = "0x18041A300")]
	private static void WipeAllCachedMeshes()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000FE2")]
	[Cpp2IlInjected.Address(RVA = "0x41A380", Offset = "0x419380", VA = "0x18041A380")]
	private static Mesh CreateCylinderMesh(int sides, float widthHeightRatio = 0.5f)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000FE3")]
	[Cpp2IlInjected.Address(RVA = "0x41A4E0", Offset = "0x4194E0", VA = "0x18041A4E0")]
	private static Mesh GetUnityCylinderMesh()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000FE4")]
	[Cpp2IlInjected.Address(RVA = "0x41A600", Offset = "0x419600", VA = "0x18041A600")]
	private static Mesh GetPrebuiltCylinderMesh()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000FE5")]
	[Cpp2IlInjected.Address(RVA = "0x41A720", Offset = "0x419720", VA = "0x18041A720")]
	private static Mesh CreateCylinderMeshProgrammatically(int sides, float widthHeightRatio = 0.5f)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000FE6")]
	[Cpp2IlInjected.Address(RVA = "0x41AE00", Offset = "0x419E00", VA = "0x18041AE00")]
	public static void CalculateMeshTangents(Mesh mesh)
	{
	}
}
