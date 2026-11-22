using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using CoreNet.StateSync.Syncs;
using CoreNet.StateSync.Triggers;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.Sync;

[Cpp2IlInjected.Token(Token = "0x2000845")]
public class JointBreakSyncTrigger : BaseSyncTrigger, IAutoJointV2PrecopyEvent
{
	[Cpp2IlInjected.Token(Token = "0x2000846")]
	[CompilerGenerated]
	private sealed class _003CIEnumeratorCheckBreak_003Ed__31 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002994")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002995")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4002996")]
		public JointBreakSyncTrigger _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x1700052C")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6003292")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700052D")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6003294")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600328F")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CIEnumeratorCheckBreak_003Ed__31(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6003290")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6003291")]
		[Cpp2IlInjected.Address(RVA = "0x6F9C60", Offset = "0x6F8C60", VA = "0x1806F9C60", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6003293")]
		[Cpp2IlInjected.Address(RVA = "0x6F9CB0", Offset = "0x6F8CB0", VA = "0x1806F9CB0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002989")]
	[SerializeField]
	private Joint _joint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400298A")]
	[SerializeField]
	private TransformSync _syncTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400298B")]
	private bool _cachedValues;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x400298C")]
	private float _jointBreakValue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400298D")]
	private float _jointTorqueBreakValue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x400298E")]
	[SerializeField]
	private float _randomBreakMin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400298F")]
	[SerializeField]
	private float _randomBreakMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4002990")]
	[SerializeField]
	private float _randomTorqueMin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002991")]
	[SerializeField]
	private float _randomTorqueMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4002992")]
	private JoinedRigidbodysStabilizer _stabilizer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4002993")]
	private Coroutine _breakCheck;

	[Cpp2IlInjected.Token(Token = "0x17000529")]
	public TransformSync SyncTarget
	{
		[Cpp2IlInjected.Token(Token = "0x600327A")]
		[Cpp2IlInjected.Address(RVA = "0x4B6AD0", Offset = "0x4B5AD0", VA = "0x1804B6AD0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x600327B")]
		[Cpp2IlInjected.Address(RVA = "0x4B6AE0", Offset = "0x4B5AE0", VA = "0x1804B6AE0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700052A")]
	private static bool JointsActive
	{
		[Cpp2IlInjected.Token(Token = "0x600327C")]
		[Cpp2IlInjected.Address(RVA = "0x6F8250", Offset = "0x6F7250", VA = "0x1806F8250")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700052B")]
	public Joint Joint
	{
		[Cpp2IlInjected.Token(Token = "0x600327D")]
		[Cpp2IlInjected.Address(RVA = "0x5777F0", Offset = "0x5767F0", VA = "0x1805777F0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x600327E")]
		[Cpp2IlInjected.Address(RVA = "0x6F82F0", Offset = "0x6F72F0", VA = "0x1806F82F0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600327F")]
	[Cpp2IlInjected.Address(RVA = "0x6F8580", Offset = "0x6F7580", VA = "0x1806F8580", Slot = "5")]
	public void OnAutoJointV2Precopy(Joint newJoint)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003280")]
	[Cpp2IlInjected.Address(RVA = "0x6F8590", Offset = "0x6F7590", VA = "0x1806F8590", Slot = "4")]
	public override void OverrideSync(bool state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003281")]
	[Cpp2IlInjected.Address(RVA = "0x6F87E0", Offset = "0x6F77E0", VA = "0x1806F87E0")]
	private void CacheJointValues()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003282")]
	[Cpp2IlInjected.Address(RVA = "0x6F8980", Offset = "0x6F7980", VA = "0x1806F8980")]
	protected void DestroyJoint()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003283")]
	[Cpp2IlInjected.Address(RVA = "0x6F8C10", Offset = "0x6F7C10", VA = "0x1806F8C10", Slot = "6")]
	protected virtual void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003284")]
	[Cpp2IlInjected.Address(RVA = "0x6F8DA0", Offset = "0x6F7DA0", VA = "0x1806F8DA0")]
	protected void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003285")]
	[Cpp2IlInjected.Address(RVA = "0x6F8FD0", Offset = "0x6F7FD0", VA = "0x1806F8FD0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003286")]
	[Cpp2IlInjected.Address(RVA = "0x6F9190", Offset = "0x6F8190", VA = "0x1806F9190")]
	protected void SetupJoint()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003287")]
	[Cpp2IlInjected.Address(RVA = "0x6F92E0", Offset = "0x6F82E0", VA = "0x1806F92E0", Slot = "7")]
	protected virtual void SetJointBreakValues()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003288")]
	[Cpp2IlInjected.Address(RVA = "0x6F9530", Offset = "0x6F8530", VA = "0x1806F9530")]
	protected void InvulnJoint()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003289")]
	[Cpp2IlInjected.Address(RVA = "0x6F9660", Offset = "0x6F8660", VA = "0x1806F9660")]
	private void FindJointStabilizer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600328A")]
	[Cpp2IlInjected.Address(RVA = "0x6F97E0", Offset = "0x6F87E0", VA = "0x1806F97E0")]
	private void OnJointBreak(float breakForce)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600328B")]
	[Cpp2IlInjected.Address(RVA = "0x6F9AB0", Offset = "0x6F8AB0", VA = "0x1806F9AB0")]
	[IteratorStateMachine(typeof(_003CIEnumeratorCheckBreak_003Ed__31))]
	private IEnumerator IEnumeratorCheckBreak()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600328C")]
	[Cpp2IlInjected.Address(RVA = "0x6F9B00", Offset = "0x6F8B00", VA = "0x1806F9B00")]
	private void CheckBreak()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600328D")]
	[Cpp2IlInjected.Address(RVA = "0x6F9C00", Offset = "0x6F8C00", VA = "0x1806F9C00", Slot = "8")]
	protected virtual void OnBreak()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600328E")]
	[Cpp2IlInjected.Address(RVA = "0x6F9C10", Offset = "0x6F8C10", VA = "0x1806F9C10")]
	public JointBreakSyncTrigger()
	{
	}
}
