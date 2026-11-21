using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB;

[Cpp2IlInjected.Token(Token = "0x2000505")]
[RequireComponent(typeof(HingeJoint))]
public class ChangeLayerOnHingeJointBreak : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000506")]
	[CompilerGenerated]
	private sealed class _003COnJointBreak_003Ed__4 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40019DF")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40019E0")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40019E1")]
		public ChangeLayerOnHingeJointBreak _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40019E2")]
		private float _003Ctimer_003E5__2;

		[Cpp2IlInjected.Token(Token = "0x1700026B")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001C9D")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700026C")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001C9F")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001C9A")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003COnJointBreak_003Ed__4(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001C9B")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001C9C")]
		[Cpp2IlInjected.Address(RVA = "0x51F340", Offset = "0x51E340", VA = "0x18051F340", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001C9E")]
		[Cpp2IlInjected.Address(RVA = "0x51F810", Offset = "0x51E810", VA = "0x18051F810", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40019DC")]
	private HingeJoint _cachedJointRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40019DD")]
	private Rigidbody _rb;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40019DE")]
	[SerializeField]
	private float delay;

	[Cpp2IlInjected.Token(Token = "0x6001C97")]
	[Cpp2IlInjected.Address(RVA = "0x51F240", Offset = "0x51E240", VA = "0x18051F240")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C98")]
	[Cpp2IlInjected.Address(RVA = "0x51F2A0", Offset = "0x51E2A0", VA = "0x18051F2A0")]
	[IteratorStateMachine(typeof(_003COnJointBreak_003Ed__4))]
	private IEnumerator OnJointBreak()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001C99")]
	[Cpp2IlInjected.Address(RVA = "0x51F2F0", Offset = "0x51E2F0", VA = "0x18051F2F0")]
	public ChangeLayerOnHingeJointBreak()
	{
	}
}
