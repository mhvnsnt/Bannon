using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine.InputSystem;
using UnityEngine.InputSystem.Users;
using UnityEngine.InputSystem.Utilities;

namespace GB.Input;

[Cpp2IlInjected.Token(Token = "0x20005E1")]
public class SwitchControllerAssigner : IControllerAssigner
{
	[Cpp2IlInjected.Token(Token = "0x20005E2")]
	[CompilerGenerated]
	private sealed class _003CStartupAssignment_003Ed__7 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001E82")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001E83")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001E84")]
		public SwitchControllerAssigner _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001E85")]
		public UnityInputSystemManager manager;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4001E86")]
		private ReadOnlyArray<InputDevice> _003Cdevices_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x4001E87")]
		private int _003Ci_003E5__3;

		[Cpp2IlInjected.Token(Token = "0x17000379")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002358")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700037A")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600235A")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002355")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CStartupAssignment_003Ed__7(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002356")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002357")]
		[Cpp2IlInjected.Address(RVA = "0x5C21D0", Offset = "0x5C11D0", VA = "0x1805C21D0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002359")]
		[Cpp2IlInjected.Address(RVA = "0x5C22B0", Offset = "0x5C12B0", VA = "0x1805C22B0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001E80")]
	private int _currentHandHeld;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001E81")]
	private InputDevice _handheldCache;

	[Cpp2IlInjected.Token(Token = "0x600234C")]
	[Cpp2IlInjected.Address(RVA = "0x5C1C10", Offset = "0x5C0C10", VA = "0x1805C1C10")]
	public SwitchControllerAssigner()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600234D")]
	[Cpp2IlInjected.Address(RVA = "0x5C1DE0", Offset = "0x5C0DE0", VA = "0x1805C1DE0")]
	private void OnControllerChanged([In] InputDevice disconnectedDevice, int userIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600234E")]
	[Cpp2IlInjected.Address(RVA = "0x5C1F80", Offset = "0x5C0F80", VA = "0x1805C1F80")]
	private void ReassignHandHeld()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600234F")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "5")]
	public bool AssignController(UnityInputSystemManager manager, InputDevice device)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002350")]
	[Cpp2IlInjected.Address(RVA = "0x5278B0", Offset = "0x5268B0", VA = "0x1805278B0")]
	private int FindHandheld()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002351")]
	[Cpp2IlInjected.Address(RVA = "0x5C1FF0", Offset = "0x5C0FF0", VA = "0x1805C1FF0", Slot = "4")]
	[IteratorStateMachine(typeof(_003CStartupAssignment_003Ed__7))]
	public IEnumerator StartupAssignment(UnityInputSystemManager manager)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002352")]
	[Cpp2IlInjected.Address(RVA = "0x5C2050", Offset = "0x5C1050", VA = "0x1805C2050", Slot = "6")]
	public bool SwitchDevices(UnityInputSystemManager manager, int oldIndex, int newIndex)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002353")]
	[Cpp2IlInjected.Address(RVA = "0x5C20C0", Offset = "0x5C10C0", VA = "0x1805C20C0")]
	private void MultiPadOverrideCorrection()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002354")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0")]
	private bool CheckControllerOverrides(InputUser inputUser)
	{
		return default(bool);
	}
}
