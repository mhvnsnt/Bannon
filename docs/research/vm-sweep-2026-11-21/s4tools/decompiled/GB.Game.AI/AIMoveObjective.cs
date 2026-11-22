using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Game.AI;

[Cpp2IlInjected.Token(Token = "0x200069A")]
public class AIMoveObjective : AIBehaviourBase
{
	[Cpp2IlInjected.Token(Token = "0x200069B")]
	[CompilerGenerated]
	private sealed class _003CWaitForAIToReachNode_003Ed__9 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40021DE")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40021DF")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40021E0")]
		public Actor actor;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40021E1")]
		public AIMoveObjective _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170003EC")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60027A2")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003ED")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60027A4")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600279F")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CWaitForAIToReachNode_003Ed__9(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60027A0")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60027A1")]
		[Cpp2IlInjected.Address(RVA = "0x60E8E0", Offset = "0x60D8E0", VA = "0x18060E8E0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60027A3")]
		[Cpp2IlInjected.Address(RVA = "0x60EA90", Offset = "0x60DA90", VA = "0x18060EA90", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40021D9")]
	[SerializeField]
	private List<Transform> _aiMoveNodes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40021DA")]
	[SerializeField]
	private float distanceToNodeThreshold;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x40021DB")]
	[SerializeField]
	private bool _refreshCamera;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40021DC")]
	private Transform _targetNode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40021DD")]
	private Coroutine _aiMoveCoroutine;

	[Cpp2IlInjected.Token(Token = "0x6002798")]
	[Cpp2IlInjected.Address(RVA = "0x60E150", Offset = "0x60D150", VA = "0x18060E150", Slot = "5")]
	public override void ExecuteBehaviour(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002799")]
	[Cpp2IlInjected.Address(RVA = "0x60E160", Offset = "0x60D160", VA = "0x18060E160")]
	private void StartAIMoveToPosition(Actor newActor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600279A")]
	[Cpp2IlInjected.Address(RVA = "0x60E510", Offset = "0x60D510", VA = "0x18060E510")]
	private void StartMoveCoroutine(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600279B")]
	[Cpp2IlInjected.Address(RVA = "0x60E580", Offset = "0x60D580", VA = "0x18060E580")]
	public Transform GetRandomAIMoveNodeTransform()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600279C")]
	[Cpp2IlInjected.Address(RVA = "0x60E650", Offset = "0x60D650", VA = "0x18060E650")]
	[IteratorStateMachine(typeof(_003CWaitForAIToReachNode_003Ed__9))]
	private IEnumerator WaitForAIToReachNode(Actor actor)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600279D")]
	[Cpp2IlInjected.Address(RVA = "0x60E6B0", Offset = "0x60D6B0", VA = "0x18060E6B0")]
	public void ReturnControl(Actor actor, TargetObjective objective)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600279E")]
	[Cpp2IlInjected.Address(RVA = "0x60E860", Offset = "0x60D860", VA = "0x18060E860")]
	public AIMoveObjective()
	{
	}
}
