using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using GB.Platform.Lobby;
using GB.UI.Beasts;
using UnityEngine;
using UnityEngine.Events;
using UnityEngine.InputSystem;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006E9")]
public class StartGameCountdown : MonoBehaviour
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20006EA")]
	public class StringEvent : UnityEvent
	{
		[Cpp2IlInjected.Token(Token = "0x60029A4")]
		[Cpp2IlInjected.Address(RVA = "0x600F10", Offset = "0x5FFF10", VA = "0x180600F10")]
		public StringEvent()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20006EB")]
	[CompilerGenerated]
	private sealed class _003CCountdown_003Ed__26 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400231E")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400231F")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4002320")]
		public StartGameCountdown _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000447")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60029A8")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000448")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60029AA")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60029A5")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CCountdown_003Ed__26(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60029A6")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60029A7")]
		[Cpp2IlInjected.Address(RVA = "0x62B820", Offset = "0x62A820", VA = "0x18062B820", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60029A9")]
		[Cpp2IlInjected.Address(RVA = "0x62B950", Offset = "0x62A950", VA = "0x18062B950", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002313")]
	public StringEvent Complete;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002314")]
	public StringEvent Start;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002315")]
	public StringEvent Terminated;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002316")]
	[SerializeField]
	private UnityEvent OnTimerStart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002317")]
	[SerializeField]
	private UnityEvent OnTimerEnded;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002318")]
	[SerializeField]
	private bool _resetOnStart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4002319")]
	private float _countdownTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400231A")]
	private float _currentCountdown;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400231B")]
	private Coroutine _countdownCoroutine;

	[Cpp2IlInjected.Token(Token = "0x17000446")]
	public bool CountdownActive
	{
		[Cpp2IlInjected.Token(Token = "0x6002993")]
		[Cpp2IlInjected.Address(RVA = "0x62A950", Offset = "0x629950", VA = "0x18062A950")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400007D")]
	public event Action<float> OnTimerChanged
	{
		[Cpp2IlInjected.Token(Token = "0x6002994")]
		[Cpp2IlInjected.Address(RVA = "0x62A960", Offset = "0x629960", VA = "0x18062A960")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002995")]
		[Cpp2IlInjected.Address(RVA = "0x62AA70", Offset = "0x629A70", VA = "0x18062AA70")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400007E")]
	public event Action<bool> OnTimerActive
	{
		[Cpp2IlInjected.Token(Token = "0x6002996")]
		[Cpp2IlInjected.Address(RVA = "0x62AB80", Offset = "0x629B80", VA = "0x18062AB80")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002997")]
		[Cpp2IlInjected.Address(RVA = "0x62AC90", Offset = "0x629C90", VA = "0x18062AC90")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002998")]
	[Cpp2IlInjected.Address(RVA = "0x62ADA0", Offset = "0x629DA0", VA = "0x18062ADA0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002999")]
	[Cpp2IlInjected.Address(RVA = "0x62AFA0", Offset = "0x629FA0", VA = "0x18062AFA0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600299A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void TeamChanged(LocalPlayerInfomationCache player, int old)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600299B")]
	[Cpp2IlInjected.Address(RVA = "0x62B1C0", Offset = "0x62A1C0", VA = "0x18062B1C0")]
	private void PlatformEvents_OnMainUserStateEvent(bool effect)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600299C")]
	[Cpp2IlInjected.Address(RVA = "0x62B1C0", Offset = "0x62A1C0", VA = "0x18062B1C0")]
	private void OnControllerDisconnected([In] InputDevice device, int userIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600299D")]
	[Cpp2IlInjected.Address(RVA = "0x62B220", Offset = "0x62A220", VA = "0x18062B220")]
	private void StateChanged(LocalPlayerInfomationCache player, BeastUtils.PlayerState old)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600299E")]
	[Cpp2IlInjected.Address(RVA = "0x62B400", Offset = "0x62A400", VA = "0x18062B400")]
	private void SettingChanged()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600299F")]
	[Cpp2IlInjected.Address(RVA = "0x62B410", Offset = "0x62A410", VA = "0x18062B410")]
	public void StartTimer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029A0")]
	[Cpp2IlInjected.Address(RVA = "0x62B590", Offset = "0x62A590", VA = "0x18062B590")]
	[IteratorStateMachine(typeof(_003CCountdown_003Ed__26))]
	private IEnumerator Countdown()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60029A1")]
	[Cpp2IlInjected.Address(RVA = "0x62B5E0", Offset = "0x62A5E0", VA = "0x18062B5E0")]
	public void TerminateTimer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029A2")]
	[Cpp2IlInjected.Address(RVA = "0x62B720", Offset = "0x62A720", VA = "0x18062B720")]
	public void StopTimer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029A3")]
	[Cpp2IlInjected.Address(RVA = "0x62B7D0", Offset = "0x62A7D0", VA = "0x18062B7D0")]
	public StartGameCountdown()
	{
	}
}
