using System.Collections.Generic;
using Costumes;
using Cpp2IlInjected;
using TMPro;
using UnityEngine;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x2000039")]
[RequireComponent(typeof(Button))]
public class SaveButton : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40000D4")]
	public Button ThisButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40000D5")]
	public TextMeshProUGUI SaveButtonName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40000D6")]
	public MultiGraphicColor MultiGraphicColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40000D7")]
	public RectTransform NumersList;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40000D8")]
	public List<CostumeSaveNumber> SaveNumbers;

	[Cpp2IlInjected.Token(Token = "0x6000126")]
	[Cpp2IlInjected.Address(RVA = "0x3CEF70", Offset = "0x3CDF70", VA = "0x1803CEF70")]
	public void BuildSaveEntryCode(string code)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000127")]
	[Cpp2IlInjected.Address(RVA = "0x3CF3F0", Offset = "0x3CE3F0", VA = "0x1803CF3F0")]
	public SaveButton()
	{
	}
}
