using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.Sync;

[Cpp2IlInjected.Token(Token = "0x2000848")]
public class ReconnectableJointSyncTrigger : JointBreakSyncTrigger
{
	[Cpp2IlInjected.Token(Token = "0x2000849")]
	[CompilerGenerated]
	private sealed class _003CDelayedReconnect_003Ed__7 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400299D")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400299E")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400299F")]
		public ReconnectableJointSyncTrigger _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x1700052E")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60032A2")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700052F")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60032A4")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600329F")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDelayedReconnect_003Ed__7(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60032A0")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60032A1")]
		[Cpp2IlInjected.Address(RVA = "0x6FA5A0", Offset = "0x6F95A0", VA = "0x1806FA5A0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60032A3")]
		[Cpp2IlInjected.Address(RVA = "0x6FA630", Offset = "0x6F9630", VA = "0x1806FA630", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4002999")]
	private GameObject _object;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x400299A")]
	private Rigidbody _reconnectTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x400299B")]
	private WaitForSeconds _reconnectWait;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x400299C")]
	[SerializeField]
	private float _reconnectTime;

	[Cpp2IlInjected.Token(Token = "0x6003299")]
	[Cpp2IlInjected.Address(RVA = "0x6F9F00", Offset = "0x6F8F00", VA = "0x1806F9F00", Slot = "6")]
	protected override void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600329A")]
	[Cpp2IlInjected.Address(RVA = "0x6FA190", Offset = "0x6F9190", VA = "0x1806FA190", Slot = "4")]
	public override void OverrideSync(bool state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600329B")]
	[Cpp2IlInjected.Address(RVA = "0x6FA350", Offset = "0x6F9350", VA = "0x1806FA350", Slot = "8")]
	protected override void OnBreak()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600329C")]
	[Cpp2IlInjected.Address(RVA = "0x6FA3D0", Offset = "0x6F93D0", VA = "0x1806FA3D0")]
	[IteratorStateMachine(typeof(_003CDelayedReconnect_003Ed__7))]
	protected IEnumerator DelayedReconnect()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600329D")]
	[Cpp2IlInjected.Address(RVA = "0x6FA420", Offset = "0x6F9420", VA = "0x1806FA420", Slot = "9")]
	public virtual void RecreateJoint()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600329E")]
	[Cpp2IlInjected.Address(RVA = "0x6F81F0", Offset = "0x6F71F0", VA = "0x1806F81F0")]
	public ReconnectableJointSyncTrigger()
	{
	}
}
