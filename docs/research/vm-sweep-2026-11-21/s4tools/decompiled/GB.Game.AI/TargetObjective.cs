using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Game.AI;

[Cpp2IlInjected.Token(Token = "0x20006A1")]
public class TargetObjective : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20006A2")]
	[CompilerGenerated]
	private sealed class _003CObjectiveUpdateRoutine_003Ed__9 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40021F6")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40021F7")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40021F8")]
		public TargetObjective _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40021F9")]
		public Action<Actor, TargetObjective> OnComplete;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40021FA")]
		private bool _003ChasCompletedGoal_003E5__2;

		[Cpp2IlInjected.Token(Token = "0x170003F3")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60027CE")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003F4")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60027D0")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60027CB")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CObjectiveUpdateRoutine_003Ed__9(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60027CC")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60027CD")]
		[Cpp2IlInjected.Address(RVA = "0x60FE10", Offset = "0x60EE10", VA = "0x18060FE10", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60027CF")]
		[Cpp2IlInjected.Address(RVA = "0x60FFB0", Offset = "0x60EFB0", VA = "0x18060FFB0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40021F3")]
	private Actor _actorRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40021F4")]
	private Coroutine objectiveUpdate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40021F5")]
	private AIBehaviourBase _objective;

	[Cpp2IlInjected.Token(Token = "0x170003F2")]
	public bool ActiveRunning
	{
		[Cpp2IlInjected.Token(Token = "0x60027C2")]
		[Cpp2IlInjected.Address(RVA = "0x60FB00", Offset = "0x60EB00", VA = "0x18060FB00")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60027C3")]
	[Cpp2IlInjected.Address(RVA = "0x60FB10", Offset = "0x60EB10", VA = "0x18060FB10")]
	public bool Targeted(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60027C4")]
	[Cpp2IlInjected.Address(RVA = "0x60FCA0", Offset = "0x60ECA0", VA = "0x18060FCA0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027C5")]
	[Cpp2IlInjected.Address(RVA = "0x60FCD0", Offset = "0x60ECD0", VA = "0x18060FCD0")]
	public void Initialize(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027C6")]
	[Cpp2IlInjected.Address(RVA = "0x60FD20", Offset = "0x60ED20", VA = "0x18060FD20")]
	public void SetObjective(AIBehaviourBase objective, Action<Actor, TargetObjective> OnComplete)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027C7")]
	[Cpp2IlInjected.Address(RVA = "0x60FDB0", Offset = "0x60EDB0", VA = "0x18060FDB0")]
	[IteratorStateMachine(typeof(_003CObjectiveUpdateRoutine_003Ed__9))]
	private IEnumerator ObjectiveUpdateRoutine(Action<Actor, TargetObjective> OnComplete)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60027C8")]
	[Cpp2IlInjected.Address(RVA = "0x60FCA0", Offset = "0x60ECA0", VA = "0x18060FCA0")]
	private void StopCurrentObjective()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027C9")]
	[Cpp2IlInjected.Address(RVA = "0x60FCA0", Offset = "0x60ECA0", VA = "0x18060FCA0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027CA")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public TargetObjective()
	{
	}
}
