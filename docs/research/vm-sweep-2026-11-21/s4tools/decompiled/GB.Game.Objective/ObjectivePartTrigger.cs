using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Game.Objective;

[Cpp2IlInjected.Token(Token = "0x2000677")]
public class ObjectivePartTrigger : ObjectivePart
{
	[Cpp2IlInjected.Token(Token = "0x2000678")]
	[CompilerGenerated]
	private sealed class _003CStartCooldown_003Ed__4 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400216B")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400216C")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400216D")]
		public ObjectivePartTrigger _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400216E")]
		public Actor actor;

		[Cpp2IlInjected.Token(Token = "0x170003DE")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600270B")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003DF")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600270D")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002708")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CStartCooldown_003Ed__4(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002709")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600270A")]
		[Cpp2IlInjected.Address(RVA = "0x606290", Offset = "0x605290", VA = "0x180606290", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600270C")]
		[Cpp2IlInjected.Address(RVA = "0x606380", Offset = "0x605380", VA = "0x180606380", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002168")]
	[SerializeField]
	private bool _careForAlive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4002169")]
	[SerializeField]
	private float _retriggerCooldown;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400216A")]
	protected List<Actor> _cooldowns;

	[Cpp2IlInjected.Token(Token = "0x6002704")]
	[Cpp2IlInjected.Address(RVA = "0x605CA0", Offset = "0x604CA0", VA = "0x180605CA0")]
	public void OnTriggerEnter(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002705")]
	[Cpp2IlInjected.Address(RVA = "0x606180", Offset = "0x605180", VA = "0x180606180")]
	[IteratorStateMachine(typeof(_003CStartCooldown_003Ed__4))]
	private IEnumerator StartCooldown(Actor actor)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002706")]
	[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "7")]
	protected virtual bool OnActorEntered(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002707")]
	[Cpp2IlInjected.Address(RVA = "0x6061E0", Offset = "0x6051E0", VA = "0x1806061E0")]
	public ObjectivePartTrigger()
	{
	}
}
