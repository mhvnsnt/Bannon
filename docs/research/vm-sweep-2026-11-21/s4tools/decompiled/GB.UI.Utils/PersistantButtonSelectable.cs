using System;
using Cpp2IlInjected;
using GB.Menu;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.Events;

namespace GB.UI.Utils;

[Cpp2IlInjected.Token(Token = "0x2000744")]
public class PersistantButtonSelectable : MonoBehaviour, ISelectHandler, IEventSystemHandler, IDeselectHandler
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x2000745")]
	protected struct InputMap
	{
		[Cpp2IlInjected.Token(Token = "0x2000746")]
		public enum ButtonStyle
		{
			[Cpp2IlInjected.Token(Token = "0x4002528")]
			button,
			[Cpp2IlInjected.Token(Token = "0x4002529")]
			axis_pos,
			[Cpp2IlInjected.Token(Token = "0x400252A")]
			axis_neg,
			[Cpp2IlInjected.Token(Token = "0x400252B")]
			none
		}

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4002525")]
		public string code;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4002526")]
		public ButtonStyle style;

		[Cpp2IlInjected.Token(Token = "0x6002C5E")]
		[Cpp2IlInjected.Address(RVA = "0x647B50", Offset = "0x646B50", VA = "0x180647B50")]
		public InputMap(string ncode, ButtonStyle nstyle)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000747")]
	private enum ListenType
	{
		[Cpp2IlInjected.Token(Token = "0x400252D")]
		All,
		[Cpp2IlInjected.Token(Token = "0x400252E")]
		UIActive,
		[Cpp2IlInjected.Token(Token = "0x400252F")]
		Main,
		[Cpp2IlInjected.Token(Token = "0x4002530")]
		BeastInactive,
		[Cpp2IlInjected.Token(Token = "0x4002531")]
		BeastDesign,
		[Cpp2IlInjected.Token(Token = "0x4002532")]
		BeastReady
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400251D")]
	[SerializeField]
	private InputMapActions _buttonCode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400251E")]
	[SerializeField]
	private UnityEvent _onPress;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400251F")]
	[SerializeField]
	private string _displayName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002520")]
	[SerializeField]
	private ListenType _listenType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002521")]
	[SerializeField]
	protected InputMap _buttonInfo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002522")]
	[SerializeField]
	private float _cooldownTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4002523")]
	private float _currentTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002524")]
	private bool _selected;

	[Cpp2IlInjected.Token(Token = "0x6002C58")]
	[Cpp2IlInjected.Address(RVA = "0x6667F0", Offset = "0x6657F0", VA = "0x1806667F0")]
	public void OnPress()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C59")]
	[Cpp2IlInjected.Address(RVA = "0x666810", Offset = "0x665810", VA = "0x180666810")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C5A")]
	[Cpp2IlInjected.Address(RVA = "0x666C60", Offset = "0x665C60", VA = "0x180666C60")]
	protected bool ButtonPressCheck(int player)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002C5B")]
	[Cpp2IlInjected.Address(RVA = "0x666E90", Offset = "0x665E90", VA = "0x180666E90", Slot = "4")]
	public void OnSelect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C5C")]
	[Cpp2IlInjected.Address(RVA = "0x666FD0", Offset = "0x665FD0", VA = "0x180666FD0", Slot = "5")]
	public void OnDeselect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C5D")]
	[Cpp2IlInjected.Address(RVA = "0x6670C0", Offset = "0x6660C0", VA = "0x1806670C0")]
	public PersistantButtonSelectable()
	{
	}
}
