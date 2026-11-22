using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Stages.Train;

[Cpp2IlInjected.Token(Token = "0x200052F")]
public class DelayedDisable : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000530")]
	[CompilerGenerated]
	private sealed class _003CDelayedDisableLogic_003Ed__3 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001ACD")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001ACE")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001ACF")]
		public DelayedDisable _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000283")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001DA1")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000284")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001DA3")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001D9E")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDelayedDisableLogic_003Ed__3(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001D9F")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001DA0")]
		[Cpp2IlInjected.Address(RVA = "0x553DA0", Offset = "0x552DA0", VA = "0x180553DA0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001DA2")]
		[Cpp2IlInjected.Address(RVA = "0x553ED0", Offset = "0x552ED0", VA = "0x180553ED0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001ACB")]
	[SerializeField]
	private float _delayTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001ACC")]
	[SerializeField]
	private GameObject[] _disable;

	[Cpp2IlInjected.Token(Token = "0x6001D9B")]
	[Cpp2IlInjected.Address(RVA = "0x553CA0", Offset = "0x552CA0", VA = "0x180553CA0")]
	public void Disable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D9C")]
	[Cpp2IlInjected.Address(RVA = "0x553D00", Offset = "0x552D00", VA = "0x180553D00")]
	[IteratorStateMachine(typeof(_003CDelayedDisableLogic_003Ed__3))]
	private IEnumerator DelayedDisableLogic()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001D9D")]
	[Cpp2IlInjected.Address(RVA = "0x553D50", Offset = "0x552D50", VA = "0x180553D50")]
	public DelayedDisable()
	{
	}
}
