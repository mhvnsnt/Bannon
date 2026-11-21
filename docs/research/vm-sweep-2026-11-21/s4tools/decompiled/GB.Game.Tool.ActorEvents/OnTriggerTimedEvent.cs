using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Game.Tool.ActorEvents;

[Cpp2IlInjected.Token(Token = "0x2000653")]
public class OnTriggerTimedEvent : OnActorEventBase, IActorOnTriggerEvent
{
	[Cpp2IlInjected.Token(Token = "0x2000654")]
	[CompilerGenerated]
	private sealed class _003CTimerUpdate_003Ed__4 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002101")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002102")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4002103")]
		public OnTriggerTimedEvent _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4002104")]
		public Actor actor;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4002105")]
		private float _003Ctimer_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
		[Cpp2IlInjected.Token(Token = "0x4002106")]
		private int _003CnextlastShow_003E5__3;

		[Cpp2IlInjected.Token(Token = "0x170003CD")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600267A")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003CE")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600267C")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002677")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CTimerUpdate_003Ed__4(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002678")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002679")]
		[Cpp2IlInjected.Address(RVA = "0x600170", Offset = "0x5FF170", VA = "0x180600170", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600267B")]
		[Cpp2IlInjected.Address(RVA = "0x6004A0", Offset = "0x5FF4A0", VA = "0x1806004A0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40020FE")]
	[SerializeField]
	private float _timer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x40020FF")]
	[SerializeField]
	private float _showIfUnder;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002100")]
	private Dictionary<Actor, Coroutine> _activeBeasts;

	[Cpp2IlInjected.Token(Token = "0x6002672")]
	[Cpp2IlInjected.Address(RVA = "0x5FFD50", Offset = "0x5FED50", VA = "0x1805FFD50")]
	public void StartTimer(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002673")]
	[Cpp2IlInjected.Address(RVA = "0x5FFF20", Offset = "0x5FEF20", VA = "0x1805FFF20")]
	[IteratorStateMachine(typeof(_003CTimerUpdate_003Ed__4))]
	private IEnumerator TimerUpdate(Actor actor)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002674")]
	[Cpp2IlInjected.Address(RVA = "0x5FFF80", Offset = "0x5FEF80", VA = "0x1805FFF80")]
	public void EndTimer(Actor actor, bool trigger)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002675")]
	[Cpp2IlInjected.Address(RVA = "0x600090", Offset = "0x5FF090", VA = "0x180600090", Slot = "6")]
	public void Event(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002676")]
	[Cpp2IlInjected.Address(RVA = "0x6000A0", Offset = "0x5FF0A0", VA = "0x1806000A0")]
	public OnTriggerTimedEvent()
	{
	}
}
