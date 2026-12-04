using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Game.AI;

[Cpp2IlInjected.Token(Token = "0x200069C")]
public class AITimedWaitObjective : AIBehaviourBase
{
	[Cpp2IlInjected.Token(Token = "0x200069D")]
	[CompilerGenerated]
	private sealed class _003CWaitObjective_003Ed__7 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40021E5")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40021E6")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40021E7")]
		public AITimedWaitObjective _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170003EE")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60027AF")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003EF")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60027B1")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60027AC")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CWaitObjective_003Ed__7(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60027AD")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60027AE")]
		[Cpp2IlInjected.Address(RVA = "0x60F130", Offset = "0x60E130", VA = "0x18060F130", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60027B0")]
		[Cpp2IlInjected.Address(RVA = "0x60F190", Offset = "0x60E190", VA = "0x18060F190", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40021E2")]
	[SerializeField]
	private float _waitDuration;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40021E3")]
	private Coroutine _waitCoroutine;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40021E4")]
	private WaitForSeconds _waitSeconds;

	[Cpp2IlInjected.Token(Token = "0x60027A5")]
	[Cpp2IlInjected.Address(RVA = "0x60EAE0", Offset = "0x60DAE0", VA = "0x18060EAE0", Slot = "4")]
	protected override void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027A6")]
	[Cpp2IlInjected.Address(RVA = "0x60EC50", Offset = "0x60DC50", VA = "0x18060EC50", Slot = "5")]
	public override void ExecuteBehaviour(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027A7")]
	[Cpp2IlInjected.Address(RVA = "0x60EC60", Offset = "0x60DC60", VA = "0x18060EC60")]
	private void StartWaitObjective(Actor newActor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027A8")]
	[Cpp2IlInjected.Address(RVA = "0x60EF20", Offset = "0x60DF20", VA = "0x18060EF20")]
	private void StartWaitCoroutine()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027A9")]
	[Cpp2IlInjected.Address(RVA = "0x60EF80", Offset = "0x60DF80", VA = "0x18060EF80")]
	[IteratorStateMachine(typeof(_003CWaitObjective_003Ed__7))]
	private IEnumerator WaitObjective()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60027AA")]
	[Cpp2IlInjected.Address(RVA = "0x60EFD0", Offset = "0x60DFD0", VA = "0x18060EFD0")]
	private void OnObjectiveComplete(Actor actor, TargetObjective objective)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027AB")]
	[Cpp2IlInjected.Address(RVA = "0x60F120", Offset = "0x60E120", VA = "0x18060F120")]
	public AITimedWaitObjective()
	{
	}
}
