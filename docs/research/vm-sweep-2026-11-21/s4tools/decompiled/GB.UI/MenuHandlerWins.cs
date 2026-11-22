using System.Collections.Generic;
using Cpp2IlInjected;
using GB.Gamemodes;
using TMPro;
using UnityEngine.EventSystems;
using UnityEngine.Localization;
using UnityEngine.Localization.Components;
using UnityEngine.UI;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006F5")]
public class MenuHandlerWins : Selectable, ISubmitHandler, IEventSystemHandler, IPointerClickHandler
{
	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x4002356")]
	private int[] allowedValues;

	[Cpp2IlInjected.FieldOffset(Offset = "0x100")]
	[Cpp2IlInjected.Token(Token = "0x4002357")]
	public TextMeshProUGUI titleText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x4002358")]
	public TextMeshProUGUI valueText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x110")]
	[Cpp2IlInjected.Token(Token = "0x4002359")]
	public LocalizeStringEvent titleString;

	[Cpp2IlInjected.FieldOffset(Offset = "0x118")]
	[Cpp2IlInjected.Token(Token = "0x400235A")]
	public LocalizeStringEvent valueString;

	[Cpp2IlInjected.FieldOffset(Offset = "0x120")]
	[Cpp2IlInjected.Token(Token = "0x400235B")]
	public bool AllowChange;

	[Cpp2IlInjected.FieldOffset(Offset = "0x128")]
	[Cpp2IlInjected.Token(Token = "0x400235C")]
	private Dictionary<GameModeEnum, int> perModeIndices;

	[Cpp2IlInjected.FieldOffset(Offset = "0x130")]
	[Cpp2IlInjected.Token(Token = "0x400235D")]
	private GameModeEnum currentMode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x134")]
	[Cpp2IlInjected.Token(Token = "0x400235E")]
	private int backupIndex;

	[Cpp2IlInjected.Token(Token = "0x1700044E")]
	public int CurrentValue
	{
		[Cpp2IlInjected.Token(Token = "0x6002A0F")]
		[Cpp2IlInjected.Address(RVA = "0x638100", Offset = "0x637100", VA = "0x180638100")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700044F")]
	public int CurrentIndex
	{
		[Cpp2IlInjected.Token(Token = "0x6002A10")]
		[Cpp2IlInjected.Address(RVA = "0x6381C0", Offset = "0x6371C0", VA = "0x1806381C0")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6002A11")]
		[Cpp2IlInjected.Address(RVA = "0x638210", Offset = "0x637210", VA = "0x180638210")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000450")]
	private bool ValuesExist
	{
		[Cpp2IlInjected.Token(Token = "0x6002A12")]
		[Cpp2IlInjected.Address(RVA = "0x638310", Offset = "0x637310", VA = "0x180638310")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002A13")]
	[Cpp2IlInjected.Address(RVA = "0x3BEAB0", Offset = "0x3BDAB0", VA = "0x1803BEAB0", Slot = "6")]
	protected override void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A14")]
	[Cpp2IlInjected.Address(RVA = "0x638380", Offset = "0x637380", VA = "0x180638380")]
	public void SetGameMode(GameModeEnum newMode)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A15")]
	[Cpp2IlInjected.Address(RVA = "0x638450", Offset = "0x637450", VA = "0x180638450")]
	public void UpdateAllowedValues(int min, int max)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A16")]
	[Cpp2IlInjected.Address(RVA = "0x6385F0", Offset = "0x6375F0", VA = "0x1806385F0")]
	public void UpdateAllowedValues(int[] allowedVals)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A17")]
	[Cpp2IlInjected.Address(RVA = "0x638730", Offset = "0x637730", VA = "0x180638730", Slot = "31")]
	public override void OnMove(AxisEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A18")]
	[Cpp2IlInjected.Address(RVA = "0x638980", Offset = "0x637980", VA = "0x180638980")]
	public void ChangeValue(int value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A19")]
	[Cpp2IlInjected.Address(RVA = "0x638D00", Offset = "0x637D00", VA = "0x180638D00", Slot = "39")]
	public void OnSubmit(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A1A")]
	[Cpp2IlInjected.Address(RVA = "0x638D20", Offset = "0x637D20", VA = "0x180638D20", Slot = "40")]
	public void OnPointerClick(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A1B")]
	[Cpp2IlInjected.Address(RVA = "0x638D70", Offset = "0x637D70", VA = "0x180638D70")]
	public void UpdateTitle_Loadstring(string text)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A1C")]
	[Cpp2IlInjected.Address(RVA = "0x638DF0", Offset = "0x637DF0", VA = "0x180638DF0")]
	public void UpdateTitle(LocalizedString title)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A1D")]
	[Cpp2IlInjected.Address(RVA = "0x638E20", Offset = "0x637E20", VA = "0x180638E20")]
	private void UpdateText()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A1E")]
	[Cpp2IlInjected.Address(RVA = "0x636A40", Offset = "0x635A40", VA = "0x180636A40", Slot = "34")]
	public override void OnPointerEnter(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A1F")]
	[Cpp2IlInjected.Address(RVA = "0x638F50", Offset = "0x637F50", VA = "0x180638F50")]
	public MenuHandlerWins()
	{
	}
}
