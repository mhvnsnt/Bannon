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

[Cpp2IlInjected.Token(Token = "0x200049D")]
public class ControllerButtons : MonoBehaviour, ISelectHandler, IEventSystemHandler, IDeselectHandler, IMoveHandler, ISubmitHandler
{
	[Cpp2IlInjected.Token(Token = "0x200049E")]
	public delegate void ChangeItem(MoveDirection Dir);

	[Cpp2IlInjected.Token(Token = "0x200049F")]
	public delegate void SelectEvent();

	[Cpp2IlInjected.Token(Token = "0x20004A0")]
	[CompilerGenerated]
	private sealed class _003CButtonColorOnPressed_003Ed__50 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400182A")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400182B")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400182C")]
		public ControllerButtons _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400182D")]
		public Button button;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x400182E")]
		public Color color;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x400182F")]
		public float time;

		[Cpp2IlInjected.Token(Token = "0x1700021B")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60019DA")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700021C")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60019DC")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60019D7")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CButtonColorOnPressed_003Ed__50(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60019D8")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60019D9")]
		[Cpp2IlInjected.Address(RVA = "0x4DEF90", Offset = "0x4DDF90", VA = "0x1804DEF90", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60019DB")]
		[Cpp2IlInjected.Address(RVA = "0x4DF070", Offset = "0x4DE070", VA = "0x1804DF070", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20004A1")]
	[CompilerGenerated]
	private sealed class _003CButtonColorDissabled_003Ed__51 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001830")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001831")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001832")]
		public ControllerButtons _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001833")]
		public Color color;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4001834")]
		public float time;

		[Cpp2IlInjected.Token(Token = "0x1700021D")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60019E0")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700021E")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60019E2")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60019DD")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CButtonColorDissabled_003Ed__51(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60019DE")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60019DF")]
		[Cpp2IlInjected.Address(RVA = "0x4DF0C0", Offset = "0x4DE0C0", VA = "0x1804DF0C0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60019E1")]
		[Cpp2IlInjected.Address(RVA = "0x4DF1A0", Offset = "0x4DE1A0", VA = "0x1804DF1A0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001817")]
	public Button ThisButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001818")]
	public Button LeftButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001819")]
	public Button RightButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400181A")]
	public Color NormalColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400181B")]
	public Color HighlightedColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400181C")]
	public Color PressedColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x400181D")]
	public Color DisabledColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x400181E")]
	public Color DeactivatedByColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x400181F")]
	public Color DeactivatingColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4001820")]
	public float SelectedColorTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4001821")]
	public SelectedMenuInputEvent SelectedMenuInputEvent;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4001825")]
	private Color PressedColorTimeoutColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4001826")]
	private bool _enabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC9")]
	[Cpp2IlInjected.Token(Token = "0x4001827")]
	public bool showTintMessage;

	[Cpp2IlInjected.FieldOffset(Offset = "0xCA")]
	[Cpp2IlInjected.Token(Token = "0x4001828")]
	public bool showResetMessage;

	[Cpp2IlInjected.FieldOffset(Offset = "0xCB")]
	[Cpp2IlInjected.Token(Token = "0x4001829")]
	public bool showSubmitButton;

	[Cpp2IlInjected.Token(Token = "0x1700021A")]
	public bool Enabled
	{
		[Cpp2IlInjected.Token(Token = "0x60019B2")]
		[Cpp2IlInjected.Address(RVA = "0x4DD6C0", Offset = "0x4DC6C0", VA = "0x1804DD6C0")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x60019B3")]
		[Cpp2IlInjected.Address(RVA = "0x4DD6D0", Offset = "0x4DC6D0", VA = "0x1804DD6D0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000041")]
	public event ChangeItem Change
	{
		[Cpp2IlInjected.Token(Token = "0x60019AC")]
		[Cpp2IlInjected.Address(RVA = "0x4DD300", Offset = "0x4DC300", VA = "0x1804DD300")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60019AD")]
		[Cpp2IlInjected.Address(RVA = "0x4DD3A0", Offset = "0x4DC3A0", VA = "0x1804DD3A0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000042")]
	public event SelectEvent Selected
	{
		[Cpp2IlInjected.Token(Token = "0x60019AE")]
		[Cpp2IlInjected.Address(RVA = "0x4DD440", Offset = "0x4DC440", VA = "0x1804DD440")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60019AF")]
		[Cpp2IlInjected.Address(RVA = "0x4DD4E0", Offset = "0x4DC4E0", VA = "0x1804DD4E0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000043")]
	public event SelectEvent Deselected
	{
		[Cpp2IlInjected.Token(Token = "0x60019B0")]
		[Cpp2IlInjected.Address(RVA = "0x4DD580", Offset = "0x4DC580", VA = "0x1804DD580")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60019B1")]
		[Cpp2IlInjected.Address(RVA = "0x4DD620", Offset = "0x4DC620", VA = "0x1804DD620")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60019B4")]
	[Cpp2IlInjected.Address(RVA = "0x4DD710", Offset = "0x4DC710", VA = "0x1804DD710")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019B5")]
	[Cpp2IlInjected.Address(RVA = "0x4DD890", Offset = "0x4DC890", VA = "0x1804DD890")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019B6")]
	[Cpp2IlInjected.Address(RVA = "0x4DDEF0", Offset = "0x4DCEF0", VA = "0x1804DDEF0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019B7")]
	[Cpp2IlInjected.Address(RVA = "0x4DDF90", Offset = "0x4DCF90", VA = "0x1804DDF90")]
	public void SendEvent(string direction)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019B8")]
	[Cpp2IlInjected.Address(RVA = "0x4DE170", Offset = "0x4DD170", VA = "0x1804DE170", Slot = "6")]
	public void OnMove(AxisEventData axisEventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019B9")]
	[Cpp2IlInjected.Address(RVA = "0x4DE2C0", Offset = "0x4DD2C0", VA = "0x1804DE2C0", Slot = "4")]
	public void OnSelect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019BA")]
	[Cpp2IlInjected.Address(RVA = "0x4DE460", Offset = "0x4DD460", VA = "0x1804DE460")]
	public void Select()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019BB")]
	[Cpp2IlInjected.Address(RVA = "0x4DE4F0", Offset = "0x4DD4F0", VA = "0x1804DE4F0")]
	public void UpdateMessages()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019BC")]
	[Cpp2IlInjected.Address(RVA = "0x4DE690", Offset = "0x4DD690", VA = "0x1804DE690")]
	public void SelectedEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019BD")]
	[Cpp2IlInjected.Address(RVA = "0x4DE740", Offset = "0x4DD740", VA = "0x1804DE740", Slot = "5")]
	public void OnDeselect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019BE")]
	[Cpp2IlInjected.Address(RVA = "0x4DE740", Offset = "0x4DD740", VA = "0x1804DE740")]
	public void Deselect()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019BF")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "7")]
	public void OnSubmit(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019C0")]
	[Cpp2IlInjected.Address(RVA = "0x4DE850", Offset = "0x4DD850", VA = "0x1804DE850")]
	private void SendEvent(MoveDirection direction)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019C1")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public void SetColorButtonColor(Color color)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019C2")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public void SetColorButtonColor()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019C3")]
	[Cpp2IlInjected.Address(RVA = "0x4DE870", Offset = "0x4DD870", VA = "0x1804DE870")]
	public void DisableSelectedSLot()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019C4")]
	[Cpp2IlInjected.Address(RVA = "0x4DE900", Offset = "0x4DD900", VA = "0x1804DE900")]
	public void DisableSlot()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019C5")]
	[Cpp2IlInjected.Address(RVA = "0x4DE950", Offset = "0x4DD950", VA = "0x1804DE950")]
	public void EnableSlot()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019C6")]
	[Cpp2IlInjected.Address(RVA = "0x4DE9C0", Offset = "0x4DD9C0", VA = "0x1804DE9C0")]
	private void SetButtonsColor(Color color, bool updatedTimeoutColor = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019C7")]
	[Cpp2IlInjected.Address(RVA = "0x4DEB50", Offset = "0x4DDB50", VA = "0x1804DEB50")]
	private void SetButtonColor(Button button, Color color)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019C8")]
	[Cpp2IlInjected.Address(RVA = "0x4DEC70", Offset = "0x4DDC70", VA = "0x1804DEC70")]
	[IteratorStateMachine(typeof(_003CButtonColorOnPressed_003Ed__50))]
	private IEnumerator ButtonColorOnPressed(float time, Button button, Color color)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60019C9")]
	[Cpp2IlInjected.Address(RVA = "0x4DED00", Offset = "0x4DDD00", VA = "0x1804DED00")]
	[IteratorStateMachine(typeof(_003CButtonColorDissabled_003Ed__51))]
	private IEnumerator ButtonColorDissabled(float time, Color color)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60019CA")]
	[Cpp2IlInjected.Address(RVA = "0x4DED80", Offset = "0x4DDD80", VA = "0x1804DED80")]
	private void SetInteractable(bool state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019CB")]
	[Cpp2IlInjected.Address(RVA = "0x4DEDE0", Offset = "0x4DDDE0", VA = "0x1804DEDE0")]
	public ControllerButtons()
	{
	}
}
