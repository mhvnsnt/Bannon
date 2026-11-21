using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.InputSystem;

namespace GB.UI.Utils;

[Cpp2IlInjected.Token(Token = "0x2000734")]
public class ControllerDisconnectUI : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000735")]
	[CompilerGenerated]
	private sealed class _003COnDismissDisconnectWarningCoroutine_003Ed__14 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40024DF")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40024E0")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40024E1")]
		public ControllerDisconnectUI _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x1700047B")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002C14")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700047C")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002C16")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002C11")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003COnDismissDisconnectWarningCoroutine_003Ed__14(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002C12")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002C13")]
		[Cpp2IlInjected.Address(RVA = "0x661E90", Offset = "0x660E90", VA = "0x180661E90", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002C15")]
		[Cpp2IlInjected.Address(RVA = "0x661F10", Offset = "0x660F10", VA = "0x180661F10", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40024DA")]
	private string CONTROLLER_DISCONNECT_KEY;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40024DB")]
	private int _lostController;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x40024DC")]
	private bool _isShowingDisconnect;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40024DD")]
	private List<int> _userCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40024DE")]
	private List<int> _freeInputs;

	[Cpp2IlInjected.Token(Token = "0x1700047A")]
	public bool IsShowing
	{
		[Cpp2IlInjected.Token(Token = "0x6002C04")]
		[Cpp2IlInjected.Address(RVA = "0x3B54B0", Offset = "0x3B44B0", VA = "0x1803B54B0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002C05")]
	[Cpp2IlInjected.Address(RVA = "0x660870", Offset = "0x65F870", VA = "0x180660870")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C06")]
	[Cpp2IlInjected.Address(RVA = "0x660900", Offset = "0x65F900", VA = "0x180660900")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C07")]
	[Cpp2IlInjected.Address(RVA = "0x660B20", Offset = "0x65FB20", VA = "0x180660B20")]
	private void OnControllerDisconnected([In] InputDevice device, int userIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C08")]
	[Cpp2IlInjected.Address(RVA = "0x660F40", Offset = "0x65FF40", VA = "0x180660F40")]
	private bool ShowDisconnectMessage()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002C09")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void ControllerSetupSwitcher()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C0A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnControllerConnected([In] InputDevice device, int userIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C0B")]
	[Cpp2IlInjected.Address(RVA = "0x661090", Offset = "0x660090", VA = "0x180661090")]
	private void OnDismissDisconnectWarning()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C0C")]
	[Cpp2IlInjected.Address(RVA = "0x6610F0", Offset = "0x6600F0", VA = "0x1806610F0")]
	[IteratorStateMachine(typeof(_003COnDismissDisconnectWarningCoroutine_003Ed__14))]
	private IEnumerator OnDismissDisconnectWarningCoroutine()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002C0D")]
	[Cpp2IlInjected.Address(RVA = "0x661140", Offset = "0x660140", VA = "0x180661140")]
	private void CleanLostPlayers()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C0E")]
	[Cpp2IlInjected.Address(RVA = "0x661560", Offset = "0x660560", VA = "0x180661560")]
	private void ReassignControllerLost()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C0F")]
	[Cpp2IlInjected.Address(RVA = "0x661A70", Offset = "0x660A70", VA = "0x180661A70")]
	private void RegisterInputEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C10")]
	[Cpp2IlInjected.Address(RVA = "0x661DA0", Offset = "0x660DA0", VA = "0x180661DA0")]
	public ControllerDisconnectUI()
	{
	}
}
