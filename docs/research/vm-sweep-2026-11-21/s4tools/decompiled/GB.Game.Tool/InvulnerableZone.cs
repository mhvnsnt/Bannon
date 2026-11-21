using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using Femur;
using GB.Game.Tool.ActorEvents;
using UnityEngine;

namespace GB.Game.Tool;

[Cpp2IlInjected.Token(Token = "0x2000643")]
public class InvulnerableZone : MonoBehaviour, IActorOnTriggerEvent
{
	[Cpp2IlInjected.Token(Token = "0x2000644")]
	[CompilerGenerated]
	private sealed class _003CInvulnerableUpdate_003Ed__17 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40020BB")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40020BC")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40020BD")]
		public InvulnerableZone _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40020BE")]
		public Actor actor;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40020BF")]
		private float _003Ctimer_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
		[Cpp2IlInjected.Token(Token = "0x40020C0")]
		private int _003CnextlastShow_003E5__3;

		[Cpp2IlInjected.Token(Token = "0x170003C3")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600263B")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003C4")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600263D")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002638")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CInvulnerableUpdate_003Ed__17(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002639")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600263A")]
		[Cpp2IlInjected.Address(RVA = "0x5FC3E0", Offset = "0x5FB3E0", VA = "0x1805FC3E0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600263C")]
		[Cpp2IlInjected.Address(RVA = "0x5FC6F0", Offset = "0x5FB6F0", VA = "0x1805FC6F0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000645")]
	[CompilerGenerated]
	private sealed class _003CReapplyCooldown_003Ed__19 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40020C1")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40020C2")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40020C3")]
		public InvulnerableZone _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40020C4")]
		public Actor actor;

		[Cpp2IlInjected.Token(Token = "0x170003C5")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002641")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003C6")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002643")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600263E")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CReapplyCooldown_003Ed__19(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600263F")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002640")]
		[Cpp2IlInjected.Address(RVA = "0x5FC740", Offset = "0x5FB740", VA = "0x1805FC740", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002642")]
		[Cpp2IlInjected.Address(RVA = "0x5FC800", Offset = "0x5FB800", VA = "0x1805FC800", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40020B1")]
	[SerializeField]
	private bool _reapply;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x40020B2")]
	[SerializeField]
	private float _timer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40020B3")]
	[SerializeField]
	private Collider _bounds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40020B4")]
	[SerializeField]
	private bool _gainOnEnter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x29")]
	[Cpp2IlInjected.Token(Token = "0x40020B5")]
	[SerializeField]
	private bool _lossOnLeft;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2A")]
	[Cpp2IlInjected.Token(Token = "0x40020B6")]
	[SerializeField]
	private bool _invulnerable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2B")]
	[Cpp2IlInjected.Token(Token = "0x40020B7")]
	[SerializeField]
	private bool _immortal;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x40020B8")]
	[SerializeField]
	private bool _inverse;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40020B9")]
	[SerializeField]
	private float _coolDown;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40020BA")]
	private Dictionary<Actor, Coroutine> _activeBeasts;

	[Cpp2IlInjected.Token(Token = "0x600262C")]
	[Cpp2IlInjected.Address(RVA = "0x5FB390", Offset = "0x5FA390", VA = "0x1805FB390")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600262D")]
	[Cpp2IlInjected.Address(RVA = "0x5FB530", Offset = "0x5FA530", VA = "0x1805FB530")]
	private void OnActorStateChangedServer(Actor actor, int connectionID, Actor.ActorState state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600262E")]
	[Cpp2IlInjected.Address(RVA = "0x5FB690", Offset = "0x5FA690", VA = "0x1805FB690")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600262F")]
	[Cpp2IlInjected.Address(RVA = "0x5FB810", Offset = "0x5FA810", VA = "0x1805FB810")]
	private void OnActorDestroyed(Actor obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002630")]
	[Cpp2IlInjected.Address(RVA = "0x5FB900", Offset = "0x5FA900", VA = "0x1805FB900")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002631")]
	[Cpp2IlInjected.Address(RVA = "0x5FBBF0", Offset = "0x5FABF0", VA = "0x1805FBBF0")]
	private bool InArea(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002632")]
	[Cpp2IlInjected.Address(RVA = "0x5FBE40", Offset = "0x5FAE40", VA = "0x1805FBE40")]
	public void StartInvulnerablility(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002633")]
	[Cpp2IlInjected.Address(RVA = "0x5FC020", Offset = "0x5FB020", VA = "0x1805FC020")]
	[IteratorStateMachine(typeof(_003CInvulnerableUpdate_003Ed__17))]
	private IEnumerator InvulnerableUpdate(Actor actor)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002634")]
	[Cpp2IlInjected.Address(RVA = "0x5FC080", Offset = "0x5FB080", VA = "0x1805FC080")]
	private void EndInvulnerablility(Actor actor, bool cooldown)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002635")]
	[Cpp2IlInjected.Address(RVA = "0x5FC2A0", Offset = "0x5FB2A0", VA = "0x1805FC2A0")]
	[IteratorStateMachine(typeof(_003CReapplyCooldown_003Ed__19))]
	private IEnumerator ReapplyCooldown(Actor actor)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002636")]
	[Cpp2IlInjected.Address(RVA = "0x5FC300", Offset = "0x5FB300", VA = "0x1805FC300", Slot = "4")]
	public void Event(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002637")]
	[Cpp2IlInjected.Address(RVA = "0x5FC310", Offset = "0x5FB310", VA = "0x1805FC310")]
	public InvulnerableZone()
	{
	}
}
