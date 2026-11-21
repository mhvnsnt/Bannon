using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI.Utils;

[Cpp2IlInjected.Token(Token = "0x2000748")]
public class UIForceMainOnlyInput : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x4002533")]
	private static int _activeForcers;

	[Cpp2IlInjected.Token(Token = "0x4002534")]
	private static int[] _beforeChange;

	[Cpp2IlInjected.Token(Token = "0x6002C5F")]
	[Cpp2IlInjected.Address(RVA = "0x667160", Offset = "0x666160", VA = "0x180667160")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C60")]
	[Cpp2IlInjected.Address(RVA = "0x6673B0", Offset = "0x6663B0", VA = "0x1806673B0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C61")]
	[Cpp2IlInjected.Address(RVA = "0x667750", Offset = "0x666750", VA = "0x180667750")]
	private static void PlatformEvents_OnLocalUserChanged(int slot, int localuserID, bool joined)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C62")]
	[Cpp2IlInjected.Address(RVA = "0x667800", Offset = "0x666800", VA = "0x180667800")]
	private static void ForceMainInput()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C63")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public UIForceMainOnlyInput()
	{
	}
}
