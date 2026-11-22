using System;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;

namespace Costumes;

[Cpp2IlInjected.Token(Token = "0x20004BA")]
public class SelectedMenuInputEvent : MonoBehaviour, ISelectHandler, IEventSystemHandler, IDeselectHandler, IPointerClickHandler
{
	[Cpp2IlInjected.Token(Token = "0x20004BB")]
	private enum inputType
	{
		[Cpp2IlInjected.Token(Token = "0x40018C4")]
		buttonOnly,
		[Cpp2IlInjected.Token(Token = "0x40018C5")]
		mouseOnly,
		[Cpp2IlInjected.Token(Token = "0x40018C6")]
		buttonAndMouse
	}

	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20004BC")]
	private struct InputListener
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40018C7")]
		public string Input;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40018C8")]
		public string InputSwitchOverride;

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40018C9")]
		public inputType eventType;

		[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
		[Cpp2IlInjected.Token(Token = "0x40018CA")]
		public PointerEventData.InputButton MouseButton;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40018CB")]
		public CostumeCustomization.CostumeActions Action;

		[Cpp2IlInjected.Token(Token = "0x6001A96")]
		[Cpp2IlInjected.Address(RVA = "0x4EA850", Offset = "0x4E9850", VA = "0x1804EA850")]
		public InputListener(string _input, string _inputSwitchOverride, inputType _eventType, PointerEventData.InputButton _button, CostumeCustomization.CostumeActions _action)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20004BD")]
	public delegate void InputAction(CostumeCustomization.CostumeActions index);

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40018BF")]
	[SerializeField]
	private InputListener[] _inputs;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40018C0")]
	public SelectedMenuInputEvent[] PassEvents;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40018C2")]
	private bool _selected;

	[Cpp2IlInjected.Token(Token = "0x14000046")]
	public event InputAction OnInputDown
	{
		[Cpp2IlInjected.Token(Token = "0x6001A8B")]
		[Cpp2IlInjected.Address(RVA = "0x4EA0C0", Offset = "0x4E90C0", VA = "0x1804EA0C0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001A8C")]
		[Cpp2IlInjected.Address(RVA = "0x4EA150", Offset = "0x4E9150", VA = "0x1804EA150")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001A8D")]
	[Cpp2IlInjected.Address(RVA = "0x4EA1E0", Offset = "0x4E91E0", VA = "0x1804EA1E0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A8E")]
	[Cpp2IlInjected.Address(RVA = "0x4EA350", Offset = "0x4E9350", VA = "0x1804EA350")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A8F")]
	[Cpp2IlInjected.Address(RVA = "0x4EA360", Offset = "0x4E9360", VA = "0x1804EA360")]
	public bool CheckInput()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001A90")]
	[Cpp2IlInjected.Address(RVA = "0x485750", Offset = "0x484750", VA = "0x180485750", Slot = "4")]
	public void OnSelect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A91")]
	[Cpp2IlInjected.Address(RVA = "0x4EA5E0", Offset = "0x4E95E0", VA = "0x1804EA5E0", Slot = "5")]
	public void OnDeselect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A92")]
	[Cpp2IlInjected.Address(RVA = "0x4EA5F0", Offset = "0x4E95F0", VA = "0x1804EA5F0")]
	private void SendOnInputDown(CostumeCustomization.CostumeActions index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A93")]
	[Cpp2IlInjected.Address(RVA = "0x4EA610", Offset = "0x4E9610", VA = "0x1804EA610")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A94")]
	[Cpp2IlInjected.Address(RVA = "0x4EA7C0", Offset = "0x4E97C0", VA = "0x1804EA7C0", Slot = "6")]
	public void OnPointerClick(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A95")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public SelectedMenuInputEvent()
	{
	}
}
