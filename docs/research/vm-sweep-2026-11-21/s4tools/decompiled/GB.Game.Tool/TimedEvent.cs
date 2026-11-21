using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Events;

namespace GB.Game.Tool;

[Cpp2IlInjected.Token(Token = "0x200064C")]
public class TimedEvent : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200064D")]
	[CompilerGenerated]
	private sealed class _003CTimerLogic_003Ed__11 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40020EC")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40020ED")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40020EE")]
		public TimedEvent _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170003CA")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002660")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003CB")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002662")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600265D")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CTimerLogic_003Ed__11(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600265E")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600265F")]
		[Cpp2IlInjected.Address(RVA = "0x5FE350", Offset = "0x5FD350", VA = "0x1805FE350", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002661")]
		[Cpp2IlInjected.Address(RVA = "0x5FE450", Offset = "0x5FD450", VA = "0x1805FE450", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40020E6")]
	[SerializeField]
	private float _waitTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40020E7")]
	[SerializeField]
	private UnityEvent _onStart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40020E8")]
	[SerializeField]
	private UnityEvent _onComplete;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40020E9")]
	[SerializeField]
	private bool _completeIfStopped;

	[Cpp2IlInjected.FieldOffset(Offset = "0x31")]
	[Cpp2IlInjected.Token(Token = "0x40020EA")]
	[SerializeField]
	private bool _gameTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40020EB")]
	private Coroutine _logic;

	[Cpp2IlInjected.Token(Token = "0x170003C9")]
	public bool Running
	{
		[Cpp2IlInjected.Token(Token = "0x6002657")]
		[Cpp2IlInjected.Address(RVA = "0x5FE1A0", Offset = "0x5FD1A0", VA = "0x1805FE1A0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002658")]
	[Cpp2IlInjected.Address(RVA = "0x5FE1B0", Offset = "0x5FD1B0", VA = "0x1805FE1B0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002659")]
	[Cpp2IlInjected.Address(RVA = "0x5FE200", Offset = "0x5FD200", VA = "0x1805FE200")]
	public void StartTimer(bool restart)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600265A")]
	[Cpp2IlInjected.Address(RVA = "0x5FE1B0", Offset = "0x5FD1B0", VA = "0x1805FE1B0")]
	public void StopTimer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600265B")]
	[Cpp2IlInjected.Address(RVA = "0x5FE2B0", Offset = "0x5FD2B0", VA = "0x1805FE2B0")]
	[IteratorStateMachine(typeof(_003CTimerLogic_003Ed__11))]
	private IEnumerator TimerLogic()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600265C")]
	[Cpp2IlInjected.Address(RVA = "0x5FE300", Offset = "0x5FD300", VA = "0x1805FE300")]
	public TimedEvent()
	{
	}
}
