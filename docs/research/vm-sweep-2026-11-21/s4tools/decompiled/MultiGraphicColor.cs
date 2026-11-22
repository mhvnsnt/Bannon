using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x200018F")]
public class MultiGraphicColor : MonoBehaviour, ISelectHandler, IEventSystemHandler, IDeselectHandler
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000662")]
	public Selectable selectable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000663")]
	public List<Graphic> GraphicList;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000664")]
	private bool _interactable;

	[Cpp2IlInjected.Token(Token = "0x600085B")]
	[Cpp2IlInjected.Address(RVA = "0x7314C0", Offset = "0x7304C0", VA = "0x1807314C0")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600085C")]
	[Cpp2IlInjected.Address(RVA = "0x7314F0", Offset = "0x7304F0", VA = "0x1807314F0")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600085D")]
	[Cpp2IlInjected.Address(RVA = "0x7319B0", Offset = "0x7309B0", VA = "0x1807319B0", Slot = "4")]
	public void OnSelect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600085E")]
	[Cpp2IlInjected.Address(RVA = "0x731C00", Offset = "0x730C00", VA = "0x180731C00", Slot = "5")]
	public void OnDeselect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600085F")]
	[Cpp2IlInjected.Address(RVA = "0x731E50", Offset = "0x730E50", VA = "0x180731E50")]
	public MultiGraphicColor()
	{
	}
}
