using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.View.UI;

[Cpp2IlInjected.Token(Token = "0x2000768")]
public class UISafeZoneSizer : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000769")]
	[CompilerGenerated]
	private sealed class _003CUpdateTargetOffsets_003Ed__8 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002601")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002602")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4002603")]
		public UISafeZoneSizer _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x1700048D")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002D47")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700048E")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002D49")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002D44")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CUpdateTargetOffsets_003Ed__8(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002D45")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002D46")]
		[Cpp2IlInjected.Address(RVA = "0x67B1F0", Offset = "0x67A1F0", VA = "0x18067B1F0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002D48")]
		[Cpp2IlInjected.Address(RVA = "0x67B340", Offset = "0x67A340", VA = "0x18067B340", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40025FE")]
	[SerializeField]
	private RectTransform _target;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40025FF")]
	[SerializeField]
	private RectTransform _parent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002600")]
	[SerializeField]
	private Vector2 _insetAmount;

	[Cpp2IlInjected.Token(Token = "0x6002D3D")]
	[Cpp2IlInjected.Address(RVA = "0x67ABA0", Offset = "0x679BA0", VA = "0x18067ABA0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D3E")]
	[Cpp2IlInjected.Address(RVA = "0x67AE70", Offset = "0x679E70", VA = "0x18067AE70")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D3F")]
	[Cpp2IlInjected.Address(RVA = "0x67AEF0", Offset = "0x679EF0", VA = "0x18067AEF0")]
	private void PlatformEvents_OnPlatformGamePauseEvent(bool effect)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D40")]
	[Cpp2IlInjected.Address(RVA = "0x67AF00", Offset = "0x679F00", VA = "0x18067AF00")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D41")]
	[Cpp2IlInjected.Address(RVA = "0x67AF10", Offset = "0x679F10", VA = "0x18067AF10")]
	private void OnRectTransformDimensionsChange()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D42")]
	[Cpp2IlInjected.Address(RVA = "0x67B150", Offset = "0x67A150", VA = "0x18067B150")]
	[IteratorStateMachine(typeof(_003CUpdateTargetOffsets_003Ed__8))]
	private IEnumerator UpdateTargetOffsets()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002D43")]
	[Cpp2IlInjected.Address(RVA = "0x67B1A0", Offset = "0x67A1A0", VA = "0x18067B1A0")]
	public UISafeZoneSizer()
	{
	}
}
