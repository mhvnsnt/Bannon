using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200029F")]
public class LightBehavior : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20002A0")]
	[CompilerGenerated]
	private sealed class _003CLightBlink_003Ed__4 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000DD4")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4000DD5")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4000DD6")]
		public LightBehavior _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x1700012E")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000DC4")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700012F")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000DC6")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000DC1")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CLightBlink_003Ed__4(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000DC2")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000DC3")]
		[Cpp2IlInjected.Address(RVA = "0x7B9660", Offset = "0x7B8660", VA = "0x1807B9660", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6000DC5")]
		[Cpp2IlInjected.Address(RVA = "0x7B97A0", Offset = "0x7B87A0", VA = "0x1807B97A0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000DD2")]
	[Range(0f, 500f)]
	public float blinkDuration;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000DD3")]
	private BeatObserver beatObserver;

	[Cpp2IlInjected.Token(Token = "0x6000DBD")]
	[Cpp2IlInjected.Address(RVA = "0x7B94A0", Offset = "0x7B84A0", VA = "0x1807B94A0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DBE")]
	[Cpp2IlInjected.Address(RVA = "0x7B9550", Offset = "0x7B8550", VA = "0x1807B9550")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DBF")]
	[Cpp2IlInjected.Address(RVA = "0x7B95C0", Offset = "0x7B85C0", VA = "0x1807B95C0")]
	[IteratorStateMachine(typeof(_003CLightBlink_003Ed__4))]
	private IEnumerator LightBlink()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000DC0")]
	[Cpp2IlInjected.Address(RVA = "0x7B9610", Offset = "0x7B8610", VA = "0x1807B9610")]
	public LightBehavior()
	{
	}
}
