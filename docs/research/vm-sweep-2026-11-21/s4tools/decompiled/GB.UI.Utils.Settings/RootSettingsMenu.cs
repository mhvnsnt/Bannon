using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI.Utils.Settings;

[Cpp2IlInjected.Token(Token = "0x2000756")]
public class RootSettingsMenu : OptionsMenu
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400259E")]
	[SerializeField]
	private IntOptionHandler _pingOptRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400259F")]
	[SerializeField]
	private MenuHandlerLanguage _langOptRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40025A0")]
	private int _tempLang;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x40025A1")]
	private int _tempPing;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40025A2")]
	private bool _tempCrossPlay;

	[Cpp2IlInjected.Token(Token = "0x6002CBC")]
	[Cpp2IlInjected.Address(RVA = "0x66E7A0", Offset = "0x66D7A0", VA = "0x18066E7A0", Slot = "5")]
	public override void ApplySettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CBD")]
	[Cpp2IlInjected.Address(RVA = "0x66E940", Offset = "0x66D940", VA = "0x18066E940", Slot = "7")]
	public override bool HaveSettingsChanged()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002CBE")]
	[Cpp2IlInjected.Address(RVA = "0x66E9C0", Offset = "0x66D9C0", VA = "0x18066E9C0", Slot = "6")]
	public override void RejectSettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CBF")]
	[Cpp2IlInjected.Address(RVA = "0x66EAE0", Offset = "0x66DAE0", VA = "0x18066EAE0", Slot = "4")]
	public override void SetupSettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CC0")]
	[Cpp2IlInjected.Address(RVA = "0x66ED30", Offset = "0x66DD30", VA = "0x18066ED30")]
	public void ResetSettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CC1")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public RootSettingsMenu()
	{
	}
}
