using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006E0")]
public class UtilityCalls : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40022DA")]
	[SerializeField]
	private string _logoutWarning;

	[Cpp2IlInjected.Token(Token = "0x600293C")]
	[Cpp2IlInjected.Address(RVA = "0x566CF0", Offset = "0x565CF0", VA = "0x180566CF0")]
	public void Quit()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600293D")]
	[Cpp2IlInjected.Address(RVA = "0x6233E0", Offset = "0x6223E0", VA = "0x1806233E0")]
	public void PlatformInputOverlay()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600293E")]
	[Cpp2IlInjected.Address(RVA = "0x623480", Offset = "0x622480", VA = "0x180623480")]
	public void LogMainOut(bool warn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600293F")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public void SwitchChangeControllers()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002940")]
	[Cpp2IlInjected.Address(RVA = "0x623740", Offset = "0x622740", VA = "0x180623740")]
	public UtilityCalls()
	{
	}
}
