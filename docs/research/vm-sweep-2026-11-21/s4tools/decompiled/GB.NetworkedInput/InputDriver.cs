using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using Femur;
using UnityEngine;
using UnityEngine.InputSystem;

namespace GB.NetworkedInput;

[Cpp2IlInjected.Token(Token = "0x200059D")]
public class InputDriver : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200059E")]
	[CompilerGenerated]
	private sealed class _003CDelayPauseRescan_003Ed__11 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001D26")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001D27")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001D28")]
		public InputDriver _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x1700031B")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600217B")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700031C")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600217D")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002178")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDelayPauseRescan_003Ed__11(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002179")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600217A")]
		[Cpp2IlInjected.Address(RVA = "0x5A2F80", Offset = "0x5A1F80", VA = "0x1805A2F80", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600217C")]
		[Cpp2IlInjected.Address(RVA = "0x5A3030", Offset = "0x5A2030", VA = "0x1805A3030", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001D1F")]
	public bool OverrideControl;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001D20")]
	public InputState DrivenState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001D21")]
	private Actor _Actor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001D22")]
	private int m_Frame;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4001D23")]
	private int m_ControllerId;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001D24")]
	private bool _lastSetDoubleJump;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4001D25")]
	private float unPauseTime;

	[Cpp2IlInjected.Token(Token = "0x6002168")]
	[Cpp2IlInjected.Address(RVA = "0x5A1240", Offset = "0x5A0240", VA = "0x1805A1240")]
	public void Initialise(Actor controllingActor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002169")]
	[Cpp2IlInjected.Address(RVA = "0x5A1460", Offset = "0x5A0460", VA = "0x1805A1460")]
	public void DisconnectController()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600216A")]
	[Cpp2IlInjected.Address(RVA = "0x5A1590", Offset = "0x5A0590", VA = "0x1805A1590")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600216B")]
	[Cpp2IlInjected.Address(RVA = "0x5A1730", Offset = "0x5A0730", VA = "0x1805A1730")]
	private void OnPauseAltered()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600216C")]
	[Cpp2IlInjected.Address(RVA = "0x5A19A0", Offset = "0x5A09A0", VA = "0x1805A19A0")]
	[IteratorStateMachine(typeof(_003CDelayPauseRescan_003Ed__11))]
	private IEnumerator DelayPauseRescan()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600216D")]
	[Cpp2IlInjected.Address(RVA = "0x5A19F0", Offset = "0x5A09F0", VA = "0x1805A19F0")]
	private void InputActionTriggered(InputAction.CallbackContext context)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600216E")]
	[Cpp2IlInjected.Address(RVA = "0x5A1F90", Offset = "0x5A0F90", VA = "0x1805A1F90")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600216F")]
	[Cpp2IlInjected.Address(RVA = "0x5A2490", Offset = "0x5A1490", VA = "0x1805A2490")]
	public void ResetInput()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002170")]
	[Cpp2IlInjected.Address(RVA = "0x5A2510", Offset = "0x5A1510", VA = "0x1805A2510")]
	public void RescanInput()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002171")]
	[Cpp2IlInjected.Address(RVA = "0x5A2840", Offset = "0x5A1840", VA = "0x1805A2840")]
	private void PauseScanInput()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002172")]
	[Cpp2IlInjected.Address(RVA = "0x5A2CD0", Offset = "0x5A1CD0", VA = "0x1805A2CD0")]
	private void OnApplicationFocus(bool focusState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002173")]
	[Cpp2IlInjected.Address(RVA = "0x5A2D30", Offset = "0x5A1D30", VA = "0x1805A2D30")]
	private Vector3 GetForward()
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6002174")]
	[Cpp2IlInjected.Address(RVA = "0x5A2DB0", Offset = "0x5A1DB0", VA = "0x1805A2DB0")]
	public void SetVibration(float lowFrequency, float highFrequency, float duration)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002175")]
	[Cpp2IlInjected.Address(RVA = "0x5A2E70", Offset = "0x5A1E70", VA = "0x1805A2E70")]
	public void StopVibration()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002176")]
	[Cpp2IlInjected.Address(RVA = "0x5A2EF0", Offset = "0x5A1EF0", VA = "0x1805A2EF0")]
	private bool IsVibrationAllowed()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002177")]
	[Cpp2IlInjected.Address(RVA = "0x5A2F30", Offset = "0x5A1F30", VA = "0x1805A2F30")]
	public InputDriver()
	{
	}
}
