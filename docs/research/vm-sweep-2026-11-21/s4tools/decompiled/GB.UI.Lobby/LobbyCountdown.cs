using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI.Lobby;

[Cpp2IlInjected.Token(Token = "0x20006FC")]
public class LobbyCountdown : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20006FD")]
	[CompilerGenerated]
	private sealed class _003CCountdown_003Ed__5 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002380")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002381")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4002382")]
		public float time;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4002383")]
		public LobbyCountdown _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4002384")]
		public Action onComplete;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4002385")]
		private int _003ClastTime_003E5__2;

		[Cpp2IlInjected.Token(Token = "0x17000452")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002A64")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000453")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002A66")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002A61")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CCountdown_003Ed__5(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002A62")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002A63")]
		[Cpp2IlInjected.Address(RVA = "0x63E8C0", Offset = "0x63D8C0", VA = "0x18063E8C0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002A65")]
		[Cpp2IlInjected.Address(RVA = "0x63EBC0", Offset = "0x63DBC0", VA = "0x18063EBC0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400237E")]
	public bool playCountdownAudio;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400237F")]
	private Coroutine _countdown;

	[Cpp2IlInjected.Token(Token = "0x17000451")]
	public bool CountdownActive
	{
		[Cpp2IlInjected.Token(Token = "0x6002A5A")]
		[Cpp2IlInjected.Address(RVA = "0x60FB00", Offset = "0x60EB00", VA = "0x18060FB00")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002A5B")]
	[Cpp2IlInjected.Address(RVA = "0x63E390", Offset = "0x63D390", VA = "0x18063E390")]
	public void StartCountdown(float countdown, Action onComplete)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A5C")]
	[Cpp2IlInjected.Address(RVA = "0x63E5D0", Offset = "0x63D5D0", VA = "0x18063E5D0")]
	[IteratorStateMachine(typeof(_003CCountdown_003Ed__5))]
	private IEnumerator Countdown(float time, Action onComplete)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002A5D")]
	[Cpp2IlInjected.Address(RVA = "0x63E640", Offset = "0x63D640", VA = "0x18063E640")]
	public void StopCountdown()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A5E")]
	[Cpp2IlInjected.Address(RVA = "0x63E6F0", Offset = "0x63D6F0", VA = "0x18063E6F0")]
	private void SendTimer(int value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A5F")]
	[Cpp2IlInjected.Address(RVA = "0x63E830", Offset = "0x63D830", VA = "0x18063E830")]
	private void HideTimer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A60")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public LobbyCountdown()
	{
	}
}
