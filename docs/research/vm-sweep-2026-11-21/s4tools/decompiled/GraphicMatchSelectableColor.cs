using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x2000150")]
public class GraphicMatchSelectableColor : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000151")]
	[CompilerGenerated]
	private sealed class _003CSetColor_003Ed__18 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000560")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4000561")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4000562")]
		public Color color;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4000563")]
		public GraphicMatchSelectableColor _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4000564")]
		public bool revert;

		[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
		[Cpp2IlInjected.Token(Token = "0x4000565")]
		public float revertTime;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x4000566")]
		private float _003CtotalTime_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
		[Cpp2IlInjected.Token(Token = "0x4000567")]
		private Color _003CtargetColor_003E5__3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
		[Cpp2IlInjected.Token(Token = "0x4000568")]
		private Color _003CstartingColor_003E5__4;

		[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
		[Cpp2IlInjected.Token(Token = "0x4000569")]
		private Color _003CcurrentColor_003E5__5;

		[Cpp2IlInjected.Token(Token = "0x170000A7")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600071C")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170000A8")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600071E")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000719")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CSetColor_003Ed__18(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600071A")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600071B")]
		[Cpp2IlInjected.Address(RVA = "0x6B9930", Offset = "0x6B8930", VA = "0x1806B9930", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600071D")]
		[Cpp2IlInjected.Address(RVA = "0x6B9FD0", Offset = "0x6B8FD0", VA = "0x1806B9FD0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400055A")]
	public Selectable TargetSelectable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400055B")]
	[Tooltip("Will use graphic on this GameObject if not set.!")]
	public Graphic Graphic;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400055C")]
	private bool _interactable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x400055D")]
	private Color _graphicOrigColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x400055E")]
	private Color _larpedColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x400055F")]
	private bool _selected;

	[Cpp2IlInjected.Token(Token = "0x600070B")]
	[Cpp2IlInjected.Address(RVA = "0x6B87D0", Offset = "0x6B77D0", VA = "0x1806B87D0")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600070C")]
	[Cpp2IlInjected.Address(RVA = "0x6B89C0", Offset = "0x6B79C0", VA = "0x1806B89C0")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600070D")]
	[Cpp2IlInjected.Address(RVA = "0x6B9160", Offset = "0x6B8160", VA = "0x1806B9160")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600070E")]
	[Cpp2IlInjected.Address(RVA = "0x6B91A0", Offset = "0x6B81A0", VA = "0x1806B91A0")]
	public void OnSelect(BaseEventData arg0)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600070F")]
	[Cpp2IlInjected.Address(RVA = "0x6B9280", Offset = "0x6B8280", VA = "0x1806B9280")]
	public void OnDeselect(BaseEventData arg0)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000710")]
	[Cpp2IlInjected.Address(RVA = "0x6B9360", Offset = "0x6B8360", VA = "0x1806B9360")]
	public void OnPinterEnter(BaseEventData arg0)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000711")]
	[Cpp2IlInjected.Address(RVA = "0x6B9440", Offset = "0x6B8440", VA = "0x1806B9440")]
	public void OnPointerExit(BaseEventData arg0)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000712")]
	[Cpp2IlInjected.Address(RVA = "0x6B9520", Offset = "0x6B8520", VA = "0x1806B9520")]
	public void OnSubmit(BaseEventData arg0)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000713")]
	[Cpp2IlInjected.Address(RVA = "0x6B9600", Offset = "0x6B8600", VA = "0x1806B9600")]
	public void OnInteractableChange()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000714")]
	[Cpp2IlInjected.Address(RVA = "0x6B96E0", Offset = "0x6B86E0", VA = "0x1806B96E0")]
	public void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000715")]
	[Cpp2IlInjected.Address(RVA = "0x6B9760", Offset = "0x6B8760", VA = "0x1806B9760")]
	private bool CheckTransitionType()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000716")]
	[Cpp2IlInjected.Address(RVA = "0x6B97C0", Offset = "0x6B87C0", VA = "0x1806B97C0")]
	private void StartSetColor(Color color, bool revert = false, float revertTime = 0.05f)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000717")]
	[Cpp2IlInjected.Address(RVA = "0x6B98A0", Offset = "0x6B88A0", VA = "0x1806B98A0")]
	[IteratorStateMachine(typeof(_003CSetColor_003Ed__18))]
	private IEnumerator SetColor(Color color, bool revert = false, float revertTime = 0.05f)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000718")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GraphicMatchSelectableColor()
	{
	}
}
