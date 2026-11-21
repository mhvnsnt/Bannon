using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

namespace Costumes;

[Cpp2IlInjected.Token(Token = "0x2000498")]
public class CloudCodeButton : MonoBehaviour, IMoveHandler, IEventSystemHandler
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400180A")]
	public Button ThisButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400180B")]
	public RectTransform Arrows;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400180C")]
	public List<CostumeSaveNumber> SaveNumbers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400180D")]
	private int _currentSaveNumberIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400180E")]
	private CostumeSaveNumber currentCostumeSaveNumber;

	[Cpp2IlInjected.Token(Token = "0x600199A")]
	[Cpp2IlInjected.Address(RVA = "0x4DC3E0", Offset = "0x4DB3E0", VA = "0x1804DC3E0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600199B")]
	[Cpp2IlInjected.Address(RVA = "0x4DC560", Offset = "0x4DB560", VA = "0x1804DC560", Slot = "4")]
	public void OnMove(AxisEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600199C")]
	[Cpp2IlInjected.Address(RVA = "0x4DC630", Offset = "0x4DB630", VA = "0x1804DC630")]
	public string GetCurrentCostumeSaveNumber()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600199D")]
	[Cpp2IlInjected.Address(RVA = "0x4DC640", Offset = "0x4DB640", VA = "0x1804DC640")]
	public void NextNumber()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600199E")]
	[Cpp2IlInjected.Address(RVA = "0x4DC6A0", Offset = "0x4DB6A0", VA = "0x1804DC6A0")]
	public void PreviousNumber()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600199F")]
	[Cpp2IlInjected.Address(RVA = "0x4DC710", Offset = "0x4DB710", VA = "0x1804DC710")]
	private void SetActiveNumber()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019A0")]
	[Cpp2IlInjected.Address(RVA = "0x4DCA90", Offset = "0x4DBA90", VA = "0x1804DCA90")]
	public CloudCodeButton()
	{
	}
}
