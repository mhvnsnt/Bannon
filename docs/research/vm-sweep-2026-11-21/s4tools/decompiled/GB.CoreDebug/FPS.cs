using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

namespace GB.CoreDebug;

[Cpp2IlInjected.Token(Token = "0x20006A3")]
[RequireComponent(typeof(Text))]
public class FPS : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20006A4")]
	[CompilerGenerated]
	private sealed class _003CResetAveragedFPS_003Ed__7 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40021FF")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002200")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4002201")]
		public FPS _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4002202")]
		public float interval;

		[Cpp2IlInjected.Token(Token = "0x170003F5")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60027D9")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003F6")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60027DB")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60027D6")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CResetAveragedFPS_003Ed__7(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60027D7")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60027D8")]
		[Cpp2IlInjected.Address(RVA = "0x610250", Offset = "0x60F250", VA = "0x180610250", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60027DA")]
		[Cpp2IlInjected.Address(RVA = "0x6104A0", Offset = "0x60F4A0", VA = "0x1806104A0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40021FB")]
	private Text selfTextRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40021FC")]
	private Coroutine resetRoutine;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40021FD")]
	private List<float> CachedDeltas;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40021FE")]
	private float weightedFPS;

	[Cpp2IlInjected.Token(Token = "0x60027D1")]
	[Cpp2IlInjected.Address(RVA = "0x610000", Offset = "0x60F000", VA = "0x180610000")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027D2")]
	[Cpp2IlInjected.Address(RVA = "0x6100A0", Offset = "0x60F0A0", VA = "0x1806100A0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027D3")]
	[Cpp2IlInjected.Address(RVA = "0x6100C0", Offset = "0x60F0C0", VA = "0x1806100C0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027D4")]
	[Cpp2IlInjected.Address(RVA = "0x610150", Offset = "0x60F150", VA = "0x180610150")]
	[IteratorStateMachine(typeof(_003CResetAveragedFPS_003Ed__7))]
	private IEnumerator ResetAveragedFPS(float interval)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60027D5")]
	[Cpp2IlInjected.Address(RVA = "0x6101B0", Offset = "0x60F1B0", VA = "0x1806101B0")]
	public FPS()
	{
	}
}
