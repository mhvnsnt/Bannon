using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;

namespace CoreNet.StateSync.Triggers;

[Cpp2IlInjected.Token(Token = "0x2000410")]
public class FrameDelaySyncTrigger : BaseSyncTrigger
{
	[Cpp2IlInjected.Token(Token = "0x2000411")]
	[CompilerGenerated]
	private sealed class _003CWaitThenRaise_003Ed__2 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001603")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001604")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001605")]
		public FrameDelaySyncTrigger _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170001B3")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600160B")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170001B4")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600160D")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001608")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CWaitThenRaise_003Ed__2(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001609")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600160A")]
		[Cpp2IlInjected.Address(RVA = "0x4A43F0", Offset = "0x4A33F0", VA = "0x1804A43F0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600160C")]
		[Cpp2IlInjected.Address(RVA = "0x4A4460", Offset = "0x4A3460", VA = "0x1804A4460", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001602")]
	public int FramesToDelay;

	[Cpp2IlInjected.Token(Token = "0x6001605")]
	[Cpp2IlInjected.Address(RVA = "0x4A42F0", Offset = "0x4A32F0", VA = "0x1804A42F0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001606")]
	[Cpp2IlInjected.Address(RVA = "0x4A4350", Offset = "0x4A3350", VA = "0x1804A4350")]
	[IteratorStateMachine(typeof(_003CWaitThenRaise_003Ed__2))]
	private IEnumerator WaitThenRaise()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001607")]
	[Cpp2IlInjected.Address(RVA = "0x4A43A0", Offset = "0x4A33A0", VA = "0x1804A43A0")]
	public FrameDelaySyncTrigger()
	{
	}
}
