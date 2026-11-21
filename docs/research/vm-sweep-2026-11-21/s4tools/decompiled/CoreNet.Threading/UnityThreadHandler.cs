using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.Threading;

[Cpp2IlInjected.Token(Token = "0x2000389")]
public class UnityThreadHandler : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200038A")]
	[CompilerGenerated]
	private sealed class _003CDelayAction_003Ed__11 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001468")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001469")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400146A")]
		public float delay;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400146B")]
		public Action action;

		[Cpp2IlInjected.Token(Token = "0x17000189")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60012F1")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700018A")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60012F3")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60012EE")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDelayAction_003Ed__11(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60012EF")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60012F0")]
		[Cpp2IlInjected.Address(RVA = "0x483350", Offset = "0x482350", VA = "0x180483350", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60012F2")]
		[Cpp2IlInjected.Address(RVA = "0x4833F0", Offset = "0x4823F0", VA = "0x1804833F0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001466")]
	private ConcurrentQueue<Action> QueuedActions;

	[Cpp2IlInjected.Token(Token = "0x4001467")]
	private static UnityThreadHandler _instance;

	[Cpp2IlInjected.Token(Token = "0x17000188")]
	public static UnityThreadHandler Instance
	{
		[Cpp2IlInjected.Token(Token = "0x60012E4")]
		[Cpp2IlInjected.Address(RVA = "0x482DC0", Offset = "0x481DC0", VA = "0x180482DC0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60012E5")]
		[Cpp2IlInjected.Address(RVA = "0x482F10", Offset = "0x481F10", VA = "0x180482F10")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60012E3")]
	[Cpp2IlInjected.Address(RVA = "0x482D80", Offset = "0x481D80", VA = "0x180482D80")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012E6")]
	[Cpp2IlInjected.Address(RVA = "0x482F50", Offset = "0x481F50", VA = "0x180482F50")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012E7")]
	[Cpp2IlInjected.Address(RVA = "0x483050", Offset = "0x482050", VA = "0x180483050")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012E8")]
	[Cpp2IlInjected.Address(RVA = "0x4830E0", Offset = "0x4820E0", VA = "0x1804830E0")]
	public void QueueEvent(Action function)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012E9")]
	[Cpp2IlInjected.Address(RVA = "0x483140", Offset = "0x482140", VA = "0x180483140")]
	public void FlushEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012EA")]
	[Cpp2IlInjected.Address(RVA = "0x483190", Offset = "0x482190", VA = "0x180483190")]
	public static void ExternalDelay(float delay, Action action)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012EB")]
	[Cpp2IlInjected.Address(RVA = "0x483220", Offset = "0x482220", VA = "0x180483220")]
	[IteratorStateMachine(typeof(_003CDelayAction_003Ed__11))]
	public static IEnumerator DelayAction(float delay, Action action)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60012EC")]
	[Cpp2IlInjected.Address(RVA = "0x483280", Offset = "0x482280", VA = "0x180483280")]
	public static void ExternalCoroutine(IEnumerator coroutine)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012ED")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public UnityThreadHandler()
	{
	}
}
