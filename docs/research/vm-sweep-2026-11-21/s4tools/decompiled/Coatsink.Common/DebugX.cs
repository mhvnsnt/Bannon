using System.Diagnostics;
using Cpp2IlInjected;
using UnityEngine;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x200046B")]
public static class DebugX
{
	[Cpp2IlInjected.Token(Token = "0x200046C")]
	public delegate void DrawLine(Vector3 posA, Vector3 posB, Color color);

	[Cpp2IlInjected.Token(Token = "0x60018AC")]
	[Cpp2IlInjected.Address(RVA = "0x4C85A0", Offset = "0x4C75A0", VA = "0x1804C85A0")]
	public static void ClearConsole()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60018AD")]
	[Cpp2IlInjected.Address(RVA = "0x4C8620", Offset = "0x4C7620", VA = "0x1804C8620")]
	[Conditional("UNITY_EDITOR")]
	public static void DrawX(Vector3 centre, float size, Color color, float duration = 0f, bool depthTest = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60018AE")]
	[Cpp2IlInjected.Address(RVA = "0x4C8B00", Offset = "0x4C7B00", VA = "0x1804C8B00")]
	[Conditional("UNITY_EDITOR")]
	public static void DrawBounds(Bounds bounds, Color color, float duration = 0f, bool depthTest = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60018AF")]
	[Cpp2IlInjected.Address(RVA = "0x4C9830", Offset = "0x4C8830", VA = "0x1804C9830")]
	[Conditional("UNITY_EDITOR")]
	public static void DrawCircle(Vector3 pos, Vector3 rotationUp, Vector3 rotationRight, float radius, Color color, DrawLine drawLineDelegate)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60018B0")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	[Conditional("UNITY_EDITOR")]
	public static void DrawCircle(Vector3 pos, Vector3 rotationUp, Vector3 rotationRight, float radius, Color color)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60018B1")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	[Conditional("UNITY_EDITOR")]
	public static void DrawCircle(Vector3 pos, Vector3 normal, float radius, Color color)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60018B2")]
	[Cpp2IlInjected.Address(RVA = "0x4C9B20", Offset = "0x4C8B20", VA = "0x1804C9B20")]
	[Conditional("UNITY_EDITOR")]
	public static void DrawCircle(Vector3 pos, Vector3 normal, float radius, Color color, DrawLine drawLineDelegate)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60018B3")]
	[Cpp2IlInjected.Address(RVA = "0x4C9B70", Offset = "0x4C8B70", VA = "0x1804C9B70")]
	[Conditional("UNITY_EDITOR")]
	public static void DrawRectangle(Vector3 pos, Vector3 up, Vector3 right, Color color, DrawLine drawLineDelegate)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60018B4")]
	[Cpp2IlInjected.Address(RVA = "0x4C9ED0", Offset = "0x4C8ED0", VA = "0x1804C9ED0")]
	[Conditional("UNITY_EDITOR")]
	public static void DrawOrthoNormal(Vector3 pos, Vector3 right, Vector3 up, Vector3 forward)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60018B5")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	[Conditional("UNITY_EDITOR")]
	public static void DrawRectangle(Vector3 pos, Vector3 up, Vector3 right, Color color)
	{
	}
}
