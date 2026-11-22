using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using Femur;
using GB.Game.Tool.ActorEvents;
using UnityEngine;

namespace GB.Game.AI;

[Cpp2IlInjected.Token(Token = "0x200069E")]
public class BeastDirector : MonoBehaviour, IActorOnTriggerEvent
{
	[Cpp2IlInjected.Token(Token = "0x200069F")]
	[CompilerGenerated]
	private sealed class _003CStartAIObjectives_003Ed__8 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40021ED")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40021EE")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40021EF")]
		public BeastDirector _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40021F0")]
		public Actor actor;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40021F1")]
		private int _003Ci_003E5__2;

		[Cpp2IlInjected.Token(Token = "0x170003F0")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60027BC")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003F1")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60027BE")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60027B9")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CStartAIObjectives_003Ed__8(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60027BA")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60027BB")]
		[Cpp2IlInjected.Address(RVA = "0x60F780", Offset = "0x60E780", VA = "0x18060F780", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60027BD")]
		[Cpp2IlInjected.Address(RVA = "0x60F9A0", Offset = "0x60E9A0", VA = "0x18060F9A0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40021E8")]
	[SerializeField]
	private bool _doOnSpawn;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40021E9")]
	[SerializeField]
	private OnActorEventBase _onCompleteEventTrigger;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40021EA")]
	[Tooltip("AI behaviours added will be executed in the order provided")]
	[SerializeField]
	private List<AIBehaviourBase> _aiObjectivesQueue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40021EB")]
	private Coroutine _aiObjectivesCoroutine;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40021EC")]
	private bool currentobjectiveComplete;

	[Cpp2IlInjected.Token(Token = "0x60027B2")]
	[Cpp2IlInjected.Address(RVA = "0x60F1E0", Offset = "0x60E1E0", VA = "0x18060F1E0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027B3")]
	[Cpp2IlInjected.Address(RVA = "0x60F290", Offset = "0x60E290", VA = "0x18060F290")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027B4")]
	[Cpp2IlInjected.Address(RVA = "0x60F570", Offset = "0x60E570", VA = "0x18060F570")]
	private void StartBeastDirecting(Actor newActor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027B5")]
	[Cpp2IlInjected.Address(RVA = "0x60F5E0", Offset = "0x60E5E0", VA = "0x18060F5E0")]
	[IteratorStateMachine(typeof(_003CStartAIObjectives_003Ed__8))]
	private IEnumerator StartAIObjectives(Actor actor)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60027B6")]
	[Cpp2IlInjected.Address(RVA = "0x60F640", Offset = "0x60E640", VA = "0x18060F640")]
	private void CheckObjectiveComplete(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027B7")]
	[Cpp2IlInjected.Address(RVA = "0x60F650", Offset = "0x60E650", VA = "0x18060F650", Slot = "4")]
	public void Event(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027B8")]
	[Cpp2IlInjected.Address(RVA = "0x3D2F10", Offset = "0x3D1F10", VA = "0x1803D2F10")]
	public BeastDirector()
	{
	}
}
