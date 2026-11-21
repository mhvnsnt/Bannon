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

[Cpp2IlInjected.Token(Token = "0x2000647")]
public class NotifyBeastInfo : MonoBehaviour, IActorOnTriggerEvent
{
	[Cpp2IlInjected.Token(Token = "0x2000648")]
	[CompilerGenerated]
	private sealed class _003CShowLogic_003Ed__7 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40020D4")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40020D5")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40020D6")]
		public NotifyBeastInfo _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40020D7")]
		public Actor actor;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40020D8")]
		private float _003Ctimer_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
		[Cpp2IlInjected.Token(Token = "0x40020D9")]
		private int _003ClastTime_003E5__3;

		[Cpp2IlInjected.Token(Token = "0x170003C7")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600264E")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003C8")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002650")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600264B")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CShowLogic_003Ed__7(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600264C")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600264D")]
		[Cpp2IlInjected.Address(RVA = "0x5FD1C0", Offset = "0x5FC1C0", VA = "0x1805FD1C0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600264F")]
		[Cpp2IlInjected.Address(RVA = "0x5FD590", Offset = "0x5FC590", VA = "0x1805FD590", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40020CF")]
	[SerializeField]
	private bool _notifyAI;

	[Cpp2IlInjected.FieldOffset(Offset = "0x19")]
	[Cpp2IlInjected.Token(Token = "0x40020D0")]
	[SerializeField]
	private bool _showNamebars;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1A")]
	[Cpp2IlInjected.Token(Token = "0x40020D1")]
	[SerializeField]
	private bool _vibController;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x40020D2")]
	[SerializeField]
	private float _forTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40020D3")]
	private Dictionary<Actor, Coroutine> _activeInformers;

	[Cpp2IlInjected.Token(Token = "0x6002647")]
	[Cpp2IlInjected.Address(RVA = "0x5FCCD0", Offset = "0x5FBCD0", VA = "0x1805FCCD0")]
	private void OnDisabled()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002648")]
	[Cpp2IlInjected.Address(RVA = "0x5FCF00", Offset = "0x5FBF00", VA = "0x1805FCF00", Slot = "4")]
	public void Event(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002649")]
	[Cpp2IlInjected.Address(RVA = "0x5FD090", Offset = "0x5FC090", VA = "0x1805FD090")]
	[IteratorStateMachine(typeof(_003CShowLogic_003Ed__7))]
	private IEnumerator ShowLogic(Actor actor)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600264A")]
	[Cpp2IlInjected.Address(RVA = "0x5FD0F0", Offset = "0x5FC0F0", VA = "0x1805FD0F0")]
	public NotifyBeastInfo()
	{
	}
}
