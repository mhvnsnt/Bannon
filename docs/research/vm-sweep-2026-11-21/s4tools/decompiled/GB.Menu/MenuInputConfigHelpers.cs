using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Menu;

[Cpp2IlInjected.Token(Token = "0x20005AC")]
public static class MenuInputConfigHelpers
{
	[Cpp2IlInjected.Token(Token = "0x60021D5")]
	[Cpp2IlInjected.Address(RVA = "0x5A7FA0", Offset = "0x5A6FA0", VA = "0x1805A7FA0")]
	private static Sprite GetSpriteForAction(InputMapActions action, MenuInputConfig config, [In] List<InputActionMap> actionMap)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60021D6")]
	[Cpp2IlInjected.Address(RVA = "0x5A8130", Offset = "0x5A7130", VA = "0x1805A8130")]
	public static Sprite GetXboxSpriteForAction(InputMapActions action, MenuInputConfig config)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60021D7")]
	[Cpp2IlInjected.Address(RVA = "0x5A8150", Offset = "0x5A7150", VA = "0x1805A8150")]
	public static Sprite GetSwitchSpriteForAction(InputMapActions action, MenuInputConfig config)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60021D8")]
	[Cpp2IlInjected.Address(RVA = "0x5A8170", Offset = "0x5A7170", VA = "0x1805A8170")]
	public static Sprite GetSwitchHorizontalSpriteForAction(InputMapActions action, MenuInputConfig config)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60021D9")]
	[Cpp2IlInjected.Address(RVA = "0x5A8190", Offset = "0x5A7190", VA = "0x1805A8190")]
	public static Sprite GetPS4SpriteForAction(InputMapActions action, MenuInputConfig config)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60021DA")]
	[Cpp2IlInjected.Address(RVA = "0x5A81B0", Offset = "0x5A71B0", VA = "0x1805A81B0")]
	public static Sprite GetKBMSpriteForAction(InputMapActions action, MenuInputConfig config)
	{
		return null;
	}
}
