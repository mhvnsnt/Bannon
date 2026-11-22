using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Data;

[Cpp2IlInjected.Token(Token = "0x20006A6")]
public static class ColorCacheHandler
{
	[Cpp2IlInjected.Token(Token = "0x4002206")]
	public static readonly Color _primaryGray;

	[Cpp2IlInjected.Token(Token = "0x4002207")]
	public static readonly Color _costumeGray;

	[Cpp2IlInjected.Token(Token = "0x4002208")]
	public static List<ColorCache> AllColours;

	[Cpp2IlInjected.Token(Token = "0x4002209")]
	public static List<ColorCache> AvailableColours;

	[Cpp2IlInjected.Token(Token = "0x400220A")]
	public static List<string> AvailableColourLocCodes;

	[Cpp2IlInjected.Token(Token = "0x400220B")]
	public static bool[] AvailableColoursStates;

	[Cpp2IlInjected.Token(Token = "0x170003F7")]
	public static int TotalColoursAvailable
	{
		[Cpp2IlInjected.Token(Token = "0x60027E0")]
		[Cpp2IlInjected.Address(RVA = "0x6106C0", Offset = "0x60F6C0", VA = "0x1806106C0")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60027DF")]
	[Cpp2IlInjected.Address(RVA = "0x6105A0", Offset = "0x60F5A0", VA = "0x1806105A0")]
	private static bool InitCheck()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60027E1")]
	[Cpp2IlInjected.Address(RVA = "0x610760", Offset = "0x60F760", VA = "0x180610760")]
	public static ColorCache TakeColour(Color primary, Color costume)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60027E2")]
	[Cpp2IlInjected.Address(RVA = "0x610B10", Offset = "0x60FB10", VA = "0x180610B10")]
	public static ColorCache TakeRandomColour()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60027E3")]
	[Cpp2IlInjected.Address(RVA = "0x610CD0", Offset = "0x60FCD0", VA = "0x180610CD0")]
	public static void ReturnColour(Color primary, Color costume)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027E4")]
	[Cpp2IlInjected.Address(RVA = "0x610FC0", Offset = "0x60FFC0", VA = "0x180610FC0")]
	public static void ResetColours()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027E5")]
	[Cpp2IlInjected.Address(RVA = "0x611AA0", Offset = "0x610AA0", VA = "0x180611AA0")]
	public static string GetColourLocCode(int index)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60027E6")]
	[Cpp2IlInjected.Address(RVA = "0x611BA0", Offset = "0x610BA0", VA = "0x180611BA0")]
	public static int GetNextFreeIndex(int index)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x60027E7")]
	[Cpp2IlInjected.Address(RVA = "0x611D80", Offset = "0x610D80", VA = "0x180611D80")]
	public static int GetIndexForColors(Color primaryColor, Color costumeColor)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x60027E8")]
	[Cpp2IlInjected.Address(RVA = "0x611FB0", Offset = "0x610FB0", VA = "0x180611FB0")]
	public static int GetIndexForGangColor(Color gangColor)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x60027E9")]
	[Cpp2IlInjected.Address(RVA = "0x6121D0", Offset = "0x6111D0", VA = "0x1806121D0")]
	public static int GetPrevFreeIndex(int index)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x60027EA")]
	[Cpp2IlInjected.Address(RVA = "0x612380", Offset = "0x611380", VA = "0x180612380")]
	public static bool IsIndexFree(int index)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60027EB")]
	[Cpp2IlInjected.Address(RVA = "0x612450", Offset = "0x611450", VA = "0x180612450")]
	public static int GetRandomFreeIndex()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x60027EC")]
	[Cpp2IlInjected.Address(RVA = "0x612960", Offset = "0x611960", VA = "0x180612960")]
	public static ColorCache GetColourAtIndex(int index)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60027ED")]
	[Cpp2IlInjected.Address(RVA = "0x612B30", Offset = "0x611B30", VA = "0x180612B30")]
	public static void LockColourAtIndex(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027EE")]
	[Cpp2IlInjected.Address(RVA = "0x612BF0", Offset = "0x611BF0", VA = "0x180612BF0")]
	public static void UnlockColourAtIndex(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027EF")]
	[Cpp2IlInjected.Address(RVA = "0x612CB0", Offset = "0x611CB0", VA = "0x180612CB0")]
	public static void UnlockAllColours()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027F0")]
	[Cpp2IlInjected.Address(RVA = "0x612D80", Offset = "0x611D80", VA = "0x180612D80")]
	public static ColorCache GetAllColourAtIndex(int index)
	{
		return null;
	}
}
