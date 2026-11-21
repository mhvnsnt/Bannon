using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Example;

[Cpp2IlInjected.Token(Token = "0x20005C3")]
public class ExampleGoalBehaviour : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20005C4")]
	[CompilerGenerated]
	private sealed class _003CDelayLightDisable_003Ed__3 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001DF8")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001DF9")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001DFA")]
		public float delay;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001DFB")]
		public ExampleGoalBehaviour _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000330")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002250")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000331")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002252")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600224D")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDelayLightDisable_003Ed__3(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600224E")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600224F")]
		[Cpp2IlInjected.Address(RVA = "0x5AF2A0", Offset = "0x5AE2A0", VA = "0x1805AF2A0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002251")]
		[Cpp2IlInjected.Address(RVA = "0x5AF3C0", Offset = "0x5AE3C0", VA = "0x1805AF3C0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001DF7")]
	[SerializeField]
	private Light[] targetLights;

	[Cpp2IlInjected.Token(Token = "0x6002249")]
	[Cpp2IlInjected.Address(RVA = "0x5AF110", Offset = "0x5AE110", VA = "0x1805AF110")]
	public void EnableLights()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600224A")]
	[Cpp2IlInjected.Address(RVA = "0x5AF1D0", Offset = "0x5AE1D0", VA = "0x1805AF1D0")]
	public void DisableLights(float delay)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600224B")]
	[Cpp2IlInjected.Address(RVA = "0x5AF240", Offset = "0x5AE240", VA = "0x1805AF240")]
	[IteratorStateMachine(typeof(_003CDelayLightDisable_003Ed__3))]
	private IEnumerator DelayLightDisable(float delay)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600224C")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ExampleGoalBehaviour()
	{
	}
}
