using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x2000476")]
public static class RectX
{
	[Cpp2IlInjected.Token(Token = "0x60018E8")]
	[Cpp2IlInjected.Address(RVA = "0x4CB7D0", Offset = "0x4CA7D0", VA = "0x1804CB7D0")]
	public static bool Overlaps(this Rect rect, IList<Rect> others)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60018E9")]
	[Cpp2IlInjected.Address(RVA = "0x4CB950", Offset = "0x4CA950", VA = "0x1804CB950")]
	public static Rect TranslatedBy(this Rect rect, Vector2 centerDelta)
	{
		return default(Rect);
	}

	[Cpp2IlInjected.Token(Token = "0x60018EA")]
	[Cpp2IlInjected.Address(RVA = "0x4CB9C0", Offset = "0x4CA9C0", VA = "0x1804CB9C0")]
	public static Rect RecenteredTo(this Rect rect, Vector2 newCenter)
	{
		return default(Rect);
	}

	[Cpp2IlInjected.Token(Token = "0x60018EB")]
	[Cpp2IlInjected.Address(RVA = "0x4CB950", Offset = "0x4CA950", VA = "0x1804CB950")]
	public static Rect RecenteredBy(this Rect rect, Vector2 offset)
	{
		return default(Rect);
	}

	[Cpp2IlInjected.Token(Token = "0x60018EC")]
	[Cpp2IlInjected.Address(RVA = "0x4CBA10", Offset = "0x4CAA10", VA = "0x1804CBA10")]
	public static Rect LerpPosition(Rect start, Rect end, float t)
	{
		return default(Rect);
	}

	[Cpp2IlInjected.Token(Token = "0x60018ED")]
	[Cpp2IlInjected.Address(RVA = "0x4CBB20", Offset = "0x4CAB20", VA = "0x1804CBB20")]
	public static Rect LerpPosition(Rect start, Vector2 endCenter, float t)
	{
		return default(Rect);
	}

	[Cpp2IlInjected.Token(Token = "0x60018EE")]
	[Cpp2IlInjected.Address(RVA = "0x4CBBC0", Offset = "0x4CABC0", VA = "0x1804CBBC0")]
	public static Rect RectOfCenterAndSize(Vector2 position, Vector2 size)
	{
		return default(Rect);
	}

	[Cpp2IlInjected.Token(Token = "0x60018EF")]
	[Cpp2IlInjected.Address(RVA = "0x4CBC20", Offset = "0x4CAC20", VA = "0x1804CBC20")]
	public static Rect RectOfSize(Vector2 size)
	{
		return default(Rect);
	}

	[Cpp2IlInjected.Token(Token = "0x60018F0")]
	[Cpp2IlInjected.Address(RVA = "0x4CBC50", Offset = "0x4CAC50", VA = "0x1804CBC50")]
	public static Vector2 XMinYMax(this Rect rect)
	{
		return default(Vector2);
	}

	[Cpp2IlInjected.Token(Token = "0x60018F1")]
	[Cpp2IlInjected.Address(RVA = "0x4CBC70", Offset = "0x4CAC70", VA = "0x1804CBC70")]
	public static Vector2 XMaxYMin(this Rect rect)
	{
		return default(Vector2);
	}

	[Cpp2IlInjected.Token(Token = "0x60018F2")]
	[Cpp2IlInjected.Address(RVA = "0x4CBC90", Offset = "0x4CAC90", VA = "0x1804CBC90")]
	public static Vector2 XMinYCtr(this Rect rect)
	{
		return default(Vector2);
	}

	[Cpp2IlInjected.Token(Token = "0x60018F3")]
	[Cpp2IlInjected.Address(RVA = "0x4CBCC0", Offset = "0x4CACC0", VA = "0x1804CBCC0")]
	public static Vector2 XMaxYCtr(this Rect rect)
	{
		return default(Vector2);
	}

	[Cpp2IlInjected.Token(Token = "0x60018F4")]
	[Cpp2IlInjected.Address(RVA = "0x4CBCF0", Offset = "0x4CACF0", VA = "0x1804CBCF0")]
	public static Vector2 XCtrYMin(this Rect rect)
	{
		return default(Vector2);
	}

	[Cpp2IlInjected.Token(Token = "0x60018F5")]
	[Cpp2IlInjected.Address(RVA = "0x4CBD20", Offset = "0x4CAD20", VA = "0x1804CBD20")]
	public static Vector2 XCtrYMax(this Rect rect)
	{
		return default(Vector2);
	}

	[Cpp2IlInjected.Token(Token = "0x60018F6")]
	[Cpp2IlInjected.Address(RVA = "0x4CBD50", Offset = "0x4CAD50", VA = "0x1804CBD50")]
	public static Vector2[] BorderPoints(this Rect rect)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60018F7")]
	[Cpp2IlInjected.Address(RVA = "0x4CBF10", Offset = "0x4CAF10", VA = "0x1804CBF10")]
	public static Vector2[] CornerPoints(this Rect rect)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60018F8")]
	[Cpp2IlInjected.Address(RVA = "0x4CBFF0", Offset = "0x4CAFF0", VA = "0x1804CBFF0")]
	public static Vector2[] CornerPoints(this Rect rect, Vector2[] outArr)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60018F9")]
	[Cpp2IlInjected.Address(RVA = "0x4CC0A0", Offset = "0x4CB0A0", VA = "0x1804CC0A0")]
	public static Rect ExpandedFromCenterBy(this Rect rect, Vector2 expansion)
	{
		return default(Rect);
	}

	[Cpp2IlInjected.Token(Token = "0x60018FA")]
	[Cpp2IlInjected.Address(RVA = "0x4CC140", Offset = "0x4CB140", VA = "0x1804CC140")]
	public static bool Contain(this IList<Rect> rects, Vector2 vect)
	{
		return default(bool);
	}
}
