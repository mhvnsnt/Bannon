using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using GB.Networking.Messaging.Messages;
using GB.View.UI;
using TMPro;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20001E5")]
public class DegradingTextMessage : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20001E6")]
	[CompilerGenerated]
	private sealed class _003CRunLife_003Ed__12 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400084A")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400084B")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400084C")]
		public DegradingTextMessage _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170000EA")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60009E3")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170000EB")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60009E5")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60009E0")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CRunLife_003Ed__12(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60009E1")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60009E2")]
		[Cpp2IlInjected.Address(RVA = "0x7567C0", Offset = "0x7557C0", VA = "0x1807567C0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60009E4")]
		[Cpp2IlInjected.Address(RVA = "0x756930", Offset = "0x755930", VA = "0x180756930", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000841")]
	private float _lifeTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000842")]
	private float _fadeTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000843")]
	[SerializeField]
	private TextMeshProUGUI _textComp;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000844")]
	[SerializeField]
	private Canvas _canvas;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000845")]
	[SerializeField]
	private UIControllerFallback _vrFallback;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000846")]
	[SerializeField]
	private float _uiDeapth;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4000847")]
	private Vector3 _cachedOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000848")]
	private Coroutine activeMoveRoutine;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000849")]
	private bool _worldSpace;

	[Cpp2IlInjected.Token(Token = "0x60009D5")]
	[Cpp2IlInjected.Address(RVA = "0x754E40", Offset = "0x753E40", VA = "0x180754E40")]
	public void StartLife(NetServerMessage message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009D6")]
	[Cpp2IlInjected.Address(RVA = "0x7553E0", Offset = "0x7543E0", VA = "0x1807553E0")]
	public void StartLife(string customMessage, Color colour)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009D7")]
	[Cpp2IlInjected.Address(RVA = "0x755610", Offset = "0x754610", VA = "0x180755610")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009D8")]
	[Cpp2IlInjected.Address(RVA = "0x755620", Offset = "0x754620", VA = "0x180755620")]
	[IteratorStateMachine(typeof(_003CRunLife_003Ed__12))]
	private IEnumerator RunLife()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60009D9")]
	[Cpp2IlInjected.Address(RVA = "0x755670", Offset = "0x754670", VA = "0x180755670")]
	private void Cleanup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009DA")]
	[Cpp2IlInjected.Address(RVA = "0x755820", Offset = "0x754820", VA = "0x180755820")]
	private void OnAnchorChanged()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009DB")]
	[Cpp2IlInjected.Address(RVA = "0x755900", Offset = "0x754900", VA = "0x180755900")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009DC")]
	[Cpp2IlInjected.Address(RVA = "0x755930", Offset = "0x754930", VA = "0x180755930")]
	private void UpdateRotation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009DD")]
	[Cpp2IlInjected.Address(RVA = "0x755CB0", Offset = "0x754CB0", VA = "0x180755CB0")]
	private void UpdatePosition()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009DE")]
	[Cpp2IlInjected.Address(RVA = "0x756550", Offset = "0x755550", VA = "0x180756550")]
	public DegradingTextMessage()
	{
	}
}
