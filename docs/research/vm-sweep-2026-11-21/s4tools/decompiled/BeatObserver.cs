using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using SynchronizerData;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000297")]
public class BeatObserver : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000298")]
	[CompilerGenerated]
	private sealed class _003CWaitOnBeat_003Ed__5 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000DB6")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4000DB7")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4000DB8")]
		public BeatObserver _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4000DB9")]
		public BeatType beatType;

		[Cpp2IlInjected.Token(Token = "0x1700012A")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000D9E")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700012B")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000DA0")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000D9B")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CWaitOnBeat_003Ed__5(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000D9C")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000D9D")]
		[Cpp2IlInjected.Address(RVA = "0x7B7D00", Offset = "0x7B6D00", VA = "0x1807B7D00", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6000D9F")]
		[Cpp2IlInjected.Address(RVA = "0x7B7DB0", Offset = "0x7B6DB0", VA = "0x1807B7DB0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000DB4")]
	[Range(0f, 500f)]
	public float beatWindow;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000DB5")]
	[HideInInspector]
	public BeatType beatMask;

	[Cpp2IlInjected.Token(Token = "0x6000D96")]
	[Cpp2IlInjected.Address(RVA = "0x7B7AD0", Offset = "0x7B6AD0", VA = "0x1807B7AD0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D97")]
	[Cpp2IlInjected.Address(RVA = "0x7B7AE0", Offset = "0x7B6AE0", VA = "0x1807B7AE0")]
	public void BeatNotify(BeatType beatType)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D98")]
	[Cpp2IlInjected.Address(RVA = "0x7B7BE0", Offset = "0x7B6BE0", VA = "0x1807B7BE0")]
	public void BeatNotify()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D99")]
	[Cpp2IlInjected.Address(RVA = "0x7B7C50", Offset = "0x7B6C50", VA = "0x1807B7C50")]
	[IteratorStateMachine(typeof(_003CWaitOnBeat_003Ed__5))]
	private IEnumerator WaitOnBeat(BeatType beatType)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000D9A")]
	[Cpp2IlInjected.Address(RVA = "0x7B7CB0", Offset = "0x7B6CB0", VA = "0x1807B7CB0")]
	public BeatObserver()
	{
	}
}
