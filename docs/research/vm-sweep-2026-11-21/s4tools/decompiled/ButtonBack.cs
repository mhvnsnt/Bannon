using System;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.Events;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x200017D")]
public class ButtonBack : MonoBehaviour, ICancelHandler, IEventSystemHandler
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x200017E")]
	public class ButtonClickedEvent : UnityEvent
	{
		[Cpp2IlInjected.Token(Token = "0x6000805")]
		[Cpp2IlInjected.Address(RVA = "0x600F10", Offset = "0x5FFF10", VA = "0x180600F10")]
		public ButtonClickedEvent()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000620")]
	public Button button;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000621")]
	[SerializeField]
	private ButtonClickedEvent m_OnClick;

	[Cpp2IlInjected.Token(Token = "0x170000CA")]
	public ButtonClickedEvent onAlternateClick
	{
		[Cpp2IlInjected.Token(Token = "0x60007FE")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DC0", Offset = "0x3D4DC0", VA = "0x1803D5DC0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60007FF")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DD0", Offset = "0x3D4DD0", VA = "0x1803D5DD0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000800")]
	[Cpp2IlInjected.Address(RVA = "0x72C150", Offset = "0x72B150", VA = "0x18072C150")]
	private void Reset()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000801")]
	[Cpp2IlInjected.Address(RVA = "0x72C190", Offset = "0x72B190", VA = "0x18072C190")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000802")]
	[Cpp2IlInjected.Address(RVA = "0x72C2A0", Offset = "0x72B2A0", VA = "0x18072C2A0")]
	private void AlternatePress()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000803")]
	[Cpp2IlInjected.Address(RVA = "0x72C310", Offset = "0x72B310", VA = "0x18072C310", Slot = "4")]
	public void OnCancel(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000804")]
	[Cpp2IlInjected.Address(RVA = "0x72C3C0", Offset = "0x72B3C0", VA = "0x18072C3C0")]
	public ButtonBack()
	{
	}
}
