using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

namespace GB.UI.Utils.Settings;

[Cpp2IlInjected.Token(Token = "0x200074B")]
public class InputOptions : OptionsMenu
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002540")]
	[SerializeField]
	private BoolOptionHandler vibrationOpt;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002541")]
	[SerializeField]
	private IntOptionHandler mapOpt;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002542")]
	public Button vibrationButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002543")]
	[SerializeField]
	private RebindScreen _rebindScreen;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002544")]
	private bool isStartComplete;

	[Cpp2IlInjected.FieldOffset(Offset = "0x51")]
	[Cpp2IlInjected.Token(Token = "0x4002545")]
	private bool vibrationVal;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4002546")]
	private int controllerMapVal;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002547")]
	private bool tempVibration;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x4002548")]
	private int tempControllerMap;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4002549")]
	[SerializeField]
	private InputMapHandler _mapImage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x400254A")]
	[SerializeField]
	private LocalizedInputMapHandeler _LocalizedMapImage;

	[Cpp2IlInjected.Token(Token = "0x6002C6D")]
	[Cpp2IlInjected.Address(RVA = "0x6688C0", Offset = "0x6678C0", VA = "0x1806688C0")]
	public void ControllerVibrationChanged(bool value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C6E")]
	[Cpp2IlInjected.Address(RVA = "0x6689A0", Offset = "0x6679A0", VA = "0x1806689A0")]
	public void ControllerMapChanged()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C6F")]
	[Cpp2IlInjected.Address(RVA = "0x668B60", Offset = "0x667B60", VA = "0x180668B60")]
	public void ResetAllInputs(bool save)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C70")]
	[Cpp2IlInjected.Address(RVA = "0x668BF0", Offset = "0x667BF0", VA = "0x180668BF0")]
	public void ResetPlayerInput()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C71")]
	[Cpp2IlInjected.Address(RVA = "0x668D10", Offset = "0x667D10", VA = "0x180668D10")]
	public void ResetPlayerInputs(int playerNumber, bool save = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C72")]
	[Cpp2IlInjected.Address(RVA = "0x668E40", Offset = "0x667E40", VA = "0x180668E40", Slot = "7")]
	public override bool HaveSettingsChanged()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002C73")]
	[Cpp2IlInjected.Address(RVA = "0x668E60", Offset = "0x667E60", VA = "0x180668E60", Slot = "5")]
	public override void ApplySettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C74")]
	[Cpp2IlInjected.Address(RVA = "0x668ED0", Offset = "0x667ED0", VA = "0x180668ED0", Slot = "6")]
	public override void RejectSettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C75")]
	[Cpp2IlInjected.Address(RVA = "0x6692E0", Offset = "0x6682E0", VA = "0x1806692E0", Slot = "4")]
	public override void SetupSettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C76")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public InputOptions()
	{
	}
}
