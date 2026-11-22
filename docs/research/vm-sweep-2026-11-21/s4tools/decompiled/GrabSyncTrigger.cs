using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using CoreNet.StateSync.Triggers;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000164")]
[RequireComponent(typeof(GrabEvent))]
public class GrabSyncTrigger : BaseSyncTrigger
{
	[Cpp2IlInjected.Token(Token = "0x2000165")]
	[CompilerGenerated]
	private sealed class _003CDelayStopSync_003Ed__5 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000592")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4000593")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4000594")]
		public GrabSyncTrigger _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4000595")]
		private int _003Cframes_003E5__2;

		[Cpp2IlInjected.Token(Token = "0x170000AC")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000765")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170000AD")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000767")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000762")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDelayStopSync_003Ed__5(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000763")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000764")]
		[Cpp2IlInjected.Address(RVA = "0x71F320", Offset = "0x71E320", VA = "0x18071F320", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6000766")]
		[Cpp2IlInjected.Address(RVA = "0x71F3A0", Offset = "0x71E3A0", VA = "0x18071F3A0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000590")]
	public int SyncFramesOnRelease;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000591")]
	private bool _grabed;

	[Cpp2IlInjected.Token(Token = "0x600075C")]
	[Cpp2IlInjected.Address(RVA = "0x71EF50", Offset = "0x71DF50", VA = "0x18071EF50")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600075D")]
	[Cpp2IlInjected.Address(RVA = "0x71F040", Offset = "0x71E040", VA = "0x18071F040")]
	public void OnGrab()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600075E")]
	[Cpp2IlInjected.Address(RVA = "0x71F070", Offset = "0x71E070", VA = "0x18071F070")]
	public void OnRelease()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600075F")]
	[Cpp2IlInjected.Address(RVA = "0x71F0D0", Offset = "0x71E0D0", VA = "0x18071F0D0")]
	[IteratorStateMachine(typeof(_003CDelayStopSync_003Ed__5))]
	private IEnumerator DelayStopSync()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000760")]
	[Cpp2IlInjected.Address(RVA = "0x71F120", Offset = "0x71E120", VA = "0x18071F120")]
	public void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000761")]
	[Cpp2IlInjected.Address(RVA = "0x71F2D0", Offset = "0x71E2D0", VA = "0x18071F2D0")]
	public GrabSyncTrigger()
	{
	}
}
