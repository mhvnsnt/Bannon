using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.PlayArea;

[Cpp2IlInjected.Token(Token = "0x2000636")]
public static class PlayAreaCache
{
	[Cpp2IlInjected.Token(Token = "0x2000637")]
	private class FallbackArea : IPlayArea
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002083")]
		private Vector3 _range;

		[Cpp2IlInjected.Token(Token = "0x6002600")]
		[Cpp2IlInjected.Address(RVA = "0x5F8340", Offset = "0x5F7340", VA = "0x1805F8340", Slot = "4")]
		public bool InArea(Vector3 point)
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002601")]
		[Cpp2IlInjected.Address(RVA = "0x5F8390", Offset = "0x5F7390", VA = "0x1805F8390")]
		public FallbackArea()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x4002081")]
	private static FallbackArea _fallback;

	[Cpp2IlInjected.Token(Token = "0x4002082")]
	private static List<IPlayArea> _areaCache;

	[Cpp2IlInjected.Token(Token = "0x170003C2")]
	public static List<IPlayArea> Areas
	{
		[Cpp2IlInjected.Token(Token = "0x60025FB")]
		[Cpp2IlInjected.Address(RVA = "0x5F7E50", Offset = "0x5F6E50", VA = "0x1805F7E50")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60025FA")]
	[Cpp2IlInjected.Address(RVA = "0x5F7DB0", Offset = "0x5F6DB0", VA = "0x1805F7DB0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025FC")]
	[Cpp2IlInjected.Address(RVA = "0x5F7EA0", Offset = "0x5F6EA0", VA = "0x1805F7EA0")]
	public static void RegisterArea(IPlayArea area)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025FD")]
	[Cpp2IlInjected.Address(RVA = "0x5F7F60", Offset = "0x5F6F60", VA = "0x1805F7F60")]
	public static void DeregisterArea(IPlayArea area)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025FE")]
	[Cpp2IlInjected.Address(RVA = "0x5F7FE0", Offset = "0x5F6FE0", VA = "0x1805F7FE0")]
	public static IPlayArea InPlayArea(Vector3 point)
	{
		return null;
	}
}
