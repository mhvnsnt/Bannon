using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

namespace Costumes;

[Cpp2IlInjected.Token(Token = "0x20004B7")]
public class MultiButtonColors : MonoBehaviour, ISelectHandler, IEventSystemHandler, IDeselectHandler, IMoveHandler, ISubmitHandler
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20004B8")]
	public class ButtonControls
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40018B8")]
		public Button button;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40018B9")]
		public MoveDirection SelectedDirection;

		[Cpp2IlInjected.Token(Token = "0x6001A84")]
		[Cpp2IlInjected.Address(RVA = "0x4E9E50", Offset = "0x4E8E50", VA = "0x1804E9E50")]
		public ButtonControls()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20004B9")]
	[CompilerGenerated]
	private sealed class _003CButtonColorOnPressed_003Ed__16 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40018BA")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40018BB")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40018BC")]
		public MultiButtonColors _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40018BD")]
		public Button button;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40018BE")]
		public float time;

		[Cpp2IlInjected.Token(Token = "0x1700022D")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001A88")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700022E")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001A8A")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001A85")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CButtonColorOnPressed_003Ed__16(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001A86")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001A87")]
		[Cpp2IlInjected.Address(RVA = "0x4E9E60", Offset = "0x4E8E60", VA = "0x1804E9E60", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001A89")]
		[Cpp2IlInjected.Address(RVA = "0x4EA070", Offset = "0x4E9070", VA = "0x1804EA070", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40018B2")]
	public ButtonControls[] buttons;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40018B3")]
	public ColorBlock Cb;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x40018B4")]
	public float SelectedColorTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C")]
	[Cpp2IlInjected.Token(Token = "0x40018B5")]
	private ColorBlock _cb;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD4")]
	[Cpp2IlInjected.Token(Token = "0x40018B6")]
	private Color _pressedColorTimeoutColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE4")]
	[Cpp2IlInjected.Token(Token = "0x40018B7")]
	private bool _enabledButtonsColors;

	[Cpp2IlInjected.Token(Token = "0x1700022C")]
	public bool enabledButtonsColors
	{
		[Cpp2IlInjected.Token(Token = "0x6001A79")]
		[Cpp2IlInjected.Address(RVA = "0x4E9830", Offset = "0x4E8830", VA = "0x1804E9830")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6001A7A")]
		[Cpp2IlInjected.Address(RVA = "0x4E9840", Offset = "0x4E8840", VA = "0x1804E9840")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001A7B")]
	[Cpp2IlInjected.Address(RVA = "0x4E98D0", Offset = "0x4E88D0", VA = "0x1804E98D0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A7C")]
	[Cpp2IlInjected.Address(RVA = "0x4E9A10", Offset = "0x4E8A10", VA = "0x1804E9A10", Slot = "6")]
	public void OnMove(AxisEventData axisEventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A7D")]
	[Cpp2IlInjected.Address(RVA = "0x4E9AB0", Offset = "0x4E8AB0", VA = "0x1804E9AB0", Slot = "4")]
	public void OnSelect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A7E")]
	[Cpp2IlInjected.Address(RVA = "0x4E9B10", Offset = "0x4E8B10", VA = "0x1804E9B10", Slot = "5")]
	public void OnDeselect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A7F")]
	[Cpp2IlInjected.Address(RVA = "0x4E9B70", Offset = "0x4E8B70", VA = "0x1804E9B70", Slot = "7")]
	public void OnSubmit(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A80")]
	[Cpp2IlInjected.Address(RVA = "0x4E9BD0", Offset = "0x4E8BD0", VA = "0x1804E9BD0")]
	private void SetButtonsColor(Color color)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A81")]
	[Cpp2IlInjected.Address(RVA = "0x4E9CD0", Offset = "0x4E8CD0", VA = "0x1804E9CD0")]
	private void SetButtonColor(Button button, Color color)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A82")]
	[Cpp2IlInjected.Address(RVA = "0x4E9D90", Offset = "0x4E8D90", VA = "0x1804E9D90")]
	[IteratorStateMachine(typeof(_003CButtonColorOnPressed_003Ed__16))]
	private IEnumerator ButtonColorOnPressed(float time, Button button)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001A83")]
	[Cpp2IlInjected.Address(RVA = "0x4E9E00", Offset = "0x4E8E00", VA = "0x1804E9E00")]
	public MultiButtonColors()
	{
	}
}
