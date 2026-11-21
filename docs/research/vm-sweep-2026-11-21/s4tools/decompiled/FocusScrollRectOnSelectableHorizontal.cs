using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x20001E9")]
public class FocusScrollRectOnSelectableHorizontal : UIBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400084F")]
	public ScrollRect ScrollRect;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000850")]
	public RectTransform ScrollRectTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000851")]
	public Scrollbar ScrollbarComp;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000852")]
	private List<Selectable> _Selectables;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000853")]
	private float ScrollLerpMultiplier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4000854")]
	private float _TargetScollPos;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000855")]
	private bool _IgnoreTargetPos;

	[Cpp2IlInjected.Token(Token = "0x60009E9")]
	[Cpp2IlInjected.Address(RVA = "0x756A20", Offset = "0x755A20", VA = "0x180756A20", Slot = "6")]
	protected override void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009EA")]
	[Cpp2IlInjected.Address(RVA = "0x756B20", Offset = "0x755B20", VA = "0x180756B20", Slot = "8")]
	protected override void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009EB")]
	[Cpp2IlInjected.Address(RVA = "0x756C20", Offset = "0x755C20", VA = "0x180756C20")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009EC")]
	[Cpp2IlInjected.Address(RVA = "0x756D80", Offset = "0x755D80", VA = "0x180756D80", Slot = "10")]
	protected override void OnRectTransformDimensionsChange()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009ED")]
	[Cpp2IlInjected.Address(RVA = "0x756DA0", Offset = "0x755DA0", VA = "0x180756DA0")]
	private void SetupSelectables()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009EE")]
	[Cpp2IlInjected.Address(RVA = "0x7572E0", Offset = "0x7562E0", VA = "0x1807572E0")]
	public void SelectableSelected(Selectable sel)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009EF")]
	[Cpp2IlInjected.Address(RVA = "0x757340", Offset = "0x756340", VA = "0x180757340")]
	public void MoveToShowItem(RectTransform obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009F0")]
	[Cpp2IlInjected.Address(RVA = "0x757570", Offset = "0x756570", VA = "0x180757570")]
	private void SetupScrollbarEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009F1")]
	[Cpp2IlInjected.Address(RVA = "0x757940", Offset = "0x756940", VA = "0x180757940")]
	public void ScrollbarSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009F2")]
	[Cpp2IlInjected.Address(RVA = "0x757950", Offset = "0x756950", VA = "0x180757950")]
	public void ScrollbarDeselected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009F3")]
	[Cpp2IlInjected.Address(RVA = "0x7579E0", Offset = "0x7569E0", VA = "0x1807579E0")]
	public FocusScrollRectOnSelectableHorizontal()
	{
	}
}
