using System;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.Events;

namespace GB.Core.UI.Misc;

[Cpp2IlInjected.Token(Token = "0x20007B3")]
public class ButtonMoveHoldEventEffect : MonoBehaviour, IDeselectHandler, IEventSystemHandler, ISelectHandler
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20007B4")]
	public class StringEvent : UnityEvent<bool>
	{
		[Cpp2IlInjected.Token(Token = "0x6002F28")]
		[Cpp2IlInjected.Address(RVA = "0x6BD9C0", Offset = "0x6BC9C0", VA = "0x1806BD9C0")]
		public StringEvent()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002723")]
	[SerializeField]
	public bool postiveInput;

	[Cpp2IlInjected.FieldOffset(Offset = "0x19")]
	[Cpp2IlInjected.Token(Token = "0x4002724")]
	public bool negativeInput;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4002725")]
	public float callStartSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002726")]
	public float callSpeedEffect;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002727")]
	public StringEvent MoveEventsCalled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002728")]
	private float _holdTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4002729")]
	private float _callTrigger;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400272A")]
	private int _playerHolding;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x400272B")]
	private bool _selected;

	[Cpp2IlInjected.Token(Token = "0x6002F24")]
	[Cpp2IlInjected.Address(RVA = "0x6BD5B0", Offset = "0x6BC5B0", VA = "0x1806BD5B0", Slot = "5")]
	public void OnSelect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F25")]
	[Cpp2IlInjected.Address(RVA = "0x6BD5C0", Offset = "0x6BC5C0", VA = "0x1806BD5C0", Slot = "4")]
	public void OnDeselect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F26")]
	[Cpp2IlInjected.Address(RVA = "0x6BD5D0", Offset = "0x6BC5D0", VA = "0x1806BD5D0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F27")]
	[Cpp2IlInjected.Address(RVA = "0x6BD960", Offset = "0x6BC960", VA = "0x1806BD960")]
	public ButtonMoveHoldEventEffect()
	{
	}
}
