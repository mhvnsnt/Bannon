using System;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.Events;

[Cpp2IlInjected.Token(Token = "0x2000155")]
public class OnPointClicked : MonoBehaviour, IPointerClickHandler, IEventSystemHandler
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x2000156")]
	public class StringEvent : UnityEvent<bool>
	{
		[Cpp2IlInjected.Token(Token = "0x6000726")]
		[Cpp2IlInjected.Address(RVA = "0x6BA180", Offset = "0x6B9180", VA = "0x1806BA180")]
		public StringEvent()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400056B")]
	[SerializeField]
	public StringEvent OnLeft;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400056C")]
	[SerializeField]
	public StringEvent OnMiddle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400056D")]
	[SerializeField]
	public StringEvent OnRight;

	[Cpp2IlInjected.Token(Token = "0x6000724")]
	[Cpp2IlInjected.Address(RVA = "0x6BA100", Offset = "0x6B9100", VA = "0x1806BA100", Slot = "4")]
	public void OnPointerClick(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000725")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public OnPointClicked()
	{
	}
}
