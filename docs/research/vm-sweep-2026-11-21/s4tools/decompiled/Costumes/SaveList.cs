using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

namespace Costumes;

[Cpp2IlInjected.Token(Token = "0x20004BE")]
public class SaveList : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40018CC")]
	public CostumeCustomization CostumeCustomization;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40018CD")]
	public CostumeUISaveLoad CostumeUiSaveLoad;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40018CE")]
	public CostumeSaveUI CostumeSaveUi;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40018CF")]
	public MoveSelectedButtonTo MoveSelectedButtonTo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40018D0")]
	public Text SavesNumberText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40018D1")]
	public SaveButton SaveButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40018D2")]
	public Button BackButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40018D3")]
	private List<SaveButton> _saveButtons;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40018D4")]
	private int? _saveSelectedIndex;

	[Cpp2IlInjected.Token(Token = "0x6001A9B")]
	[Cpp2IlInjected.Address(RVA = "0x4EA8F0", Offset = "0x4E98F0", VA = "0x1804EA8F0")]
	public void Activate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A9C")]
	[Cpp2IlInjected.Address(RVA = "0x4EAAA0", Offset = "0x4E9AA0", VA = "0x1804EAAA0")]
	public void SetSelectedIndex(int? index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A9D")]
	[Cpp2IlInjected.Address(RVA = "0x4EAAB0", Offset = "0x4E9AB0", VA = "0x1804EAAB0")]
	public void SelectLastButton()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A9E")]
	[Cpp2IlInjected.Address(RVA = "0x4EAB80", Offset = "0x4E9B80", VA = "0x1804EAB80")]
	public bool CreateSaveItems()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001A9F")]
	[Cpp2IlInjected.Address(RVA = "0x4EAF20", Offset = "0x4E9F20", VA = "0x1804EAF20")]
	public void CleanSaveItems()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001AA0")]
	[Cpp2IlInjected.Address(RVA = "0x4EB1D0", Offset = "0x4EA1D0", VA = "0x1804EB1D0")]
	public SaveButton CreateSaveSlotButton(string text, int? index)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001AA1")]
	[Cpp2IlInjected.Address(RVA = "0x4EBAB0", Offset = "0x4EAAB0", VA = "0x1804EBAB0")]
	public void SaveSlotClickAction(int? index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001AA2")]
	[Cpp2IlInjected.Address(RVA = "0x4EBBA0", Offset = "0x4EABA0", VA = "0x1804EBBA0")]
	public void SaveSlotCancelPressed()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001AA3")]
	[Cpp2IlInjected.Address(RVA = "0x4EBBD0", Offset = "0x4EABD0", VA = "0x1804EBBD0")]
	public void SaveSlotSelected(int? index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001AA4")]
	[Cpp2IlInjected.Address(RVA = "0x4EBBF0", Offset = "0x4EABF0", VA = "0x1804EBBF0")]
	private void PointerSelect(SaveButton saveButton)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001AA5")]
	[Cpp2IlInjected.Address(RVA = "0x4EBC20", Offset = "0x4EAC20", VA = "0x1804EBC20", Slot = "4")]
	public virtual void LoadAction()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001AA6")]
	[Cpp2IlInjected.Address(RVA = "0x4EBCB0", Offset = "0x4EACB0", VA = "0x1804EBCB0")]
	private List<Button> SaveButtonToButton()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001AA7")]
	[Cpp2IlInjected.Address(RVA = "0x4EBEF0", Offset = "0x4EAEF0", VA = "0x1804EBEF0")]
	public SaveList()
	{
	}
}
