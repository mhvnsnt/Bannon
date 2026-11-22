using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Game.Objective;

[Cpp2IlInjected.Token(Token = "0x2000675")]
public class ObjectivePartInAreaStay : ObjectivePartInArea
{
	[Cpp2IlInjected.Token(Token = "0x2000676")]
	[CompilerGenerated]
	private sealed class _003CTimerRoutine_003Ed__7 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002165")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002166")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4002167")]
		public ObjectivePartInAreaStay _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170003DC")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002701")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003DD")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002703")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60026FE")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CTimerRoutine_003Ed__7(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60026FF")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002700")]
		[Cpp2IlInjected.Address(RVA = "0x605A60", Offset = "0x604A60", VA = "0x180605A60", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002702")]
		[Cpp2IlInjected.Address(RVA = "0x605C50", Offset = "0x604C50", VA = "0x180605C50", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4002162")]
	private Coroutine timerRoutine;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4002163")]
	private float _curTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x4002164")]
	public float stayTime;

	[Cpp2IlInjected.Token(Token = "0x170003DB")]
	public int GetNumBeastsInArea
	{
		[Cpp2IlInjected.Token(Token = "0x60026F9")]
		[Cpp2IlInjected.Address(RVA = "0x605870", Offset = "0x604870", VA = "0x180605870")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60026FA")]
	[Cpp2IlInjected.Address(RVA = "0x6058B0", Offset = "0x6048B0", VA = "0x1806058B0", Slot = "7")]
	protected override bool OnActorEntered(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60026FB")]
	[Cpp2IlInjected.Address(RVA = "0x605960", Offset = "0x604960", VA = "0x180605960", Slot = "8")]
	protected override bool OnActorExited(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60026FC")]
	[Cpp2IlInjected.Address(RVA = "0x605A00", Offset = "0x604A00", VA = "0x180605A00")]
	[IteratorStateMachine(typeof(_003CTimerRoutine_003Ed__7))]
	private IEnumerator TimerRoutine()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60026FD")]
	[Cpp2IlInjected.Address(RVA = "0x605A50", Offset = "0x604A50", VA = "0x180605A50")]
	public ObjectivePartInAreaStay()
	{
	}
}
