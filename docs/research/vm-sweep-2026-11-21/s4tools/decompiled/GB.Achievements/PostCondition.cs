using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using Femur;
using GB.Utils;
using UnityEngine;

namespace GB.Achievements;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20007EE")]
public class PostCondition
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20007EF")]
	public delegate bool Condition(Actor beastRef);

	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20007F0")]
	public delegate void Response(bool status, Actor beastRef);

	[Cpp2IlInjected.Token(Token = "0x20007F3")]
	[CompilerGenerated]
	private sealed class _003CCheckContinualCondition_003Ed__22 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002871")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002872")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4002873")]
		public PostCondition _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4002874")]
		public Actor beastRef;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4002875")]
		private float _003CstartTimer_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
		[Cpp2IlInjected.Token(Token = "0x4002876")]
		private bool _003CshouldLoop_003E5__3;

		[Cpp2IlInjected.Token(Token = "0x170004FB")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60030DC")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170004FC")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60030DE")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60030D9")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CCheckContinualCondition_003Ed__22(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60030DA")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60030DB")]
		[Cpp2IlInjected.Address(RVA = "0x6E0BE0", Offset = "0x6DFBE0", VA = "0x1806E0BE0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60030DD")]
		[Cpp2IlInjected.Address(RVA = "0x6E0D80", Offset = "0x6DFD80", VA = "0x1806E0D80", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20007F4")]
	[CompilerGenerated]
	private sealed class _003C_003Ec__DisplayClass23_0
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002877")]
		public PostCondition _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002878")]
		public Actor beastRef;

		[Cpp2IlInjected.Token(Token = "0x60030DF")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public _003C_003Ec__DisplayClass23_0()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60030E0")]
		[Cpp2IlInjected.Address(RVA = "0x6E0DD0", Offset = "0x6DFDD0", VA = "0x1806E0DD0")]
		internal bool _003CWaitUntilCondition_003Eb__0()
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20007F5")]
	[CompilerGenerated]
	private sealed class _003CWaitUntilCondition_003Ed__23 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002879")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400287A")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400287B")]
		public PostCondition _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400287C")]
		public Actor beastRef;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x400287D")]
		private _003C_003Ec__DisplayClass23_0 _003C_003E8__1;

		[Cpp2IlInjected.Token(Token = "0x170004FD")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60030E4")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170004FE")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60030E6")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60030E1")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CWaitUntilCondition_003Ed__23(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60030E2")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60030E3")]
		[Cpp2IlInjected.Address(RVA = "0x6E0E10", Offset = "0x6DFE10", VA = "0x1806E0E10", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60030E5")]
		[Cpp2IlInjected.Address(RVA = "0x6E0F70", Offset = "0x6DFF70", VA = "0x1806E0F70", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400285E")]
	public Condition ConditionPredicate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400285F")]
	public string ConditionHumanName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002860")]
	[SerializeField]
	public ConditionArchtypes ConditionType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4002861")]
	public Actor.ActorState targetState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002862")]
	public bool targetStateValue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002863")]
	public GameObject targetObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002864")]
	public Collider targetArea;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002865")]
	public bool targetShouldBeIn;

	[Cpp2IlInjected.FieldOffset(Offset = "0x41")]
	[Cpp2IlInjected.Token(Token = "0x4002866")]
	public bool targetStartsIn;

	[Cpp2IlInjected.FieldOffset(Offset = "0x42")]
	[Cpp2IlInjected.Token(Token = "0x4002867")]
	private bool objectCurrentlyPresent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002868")]
	private TriggerDetection heldTrigRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002869")]
	[SerializeField]
	[Tooltip("How long this condition should check for")]
	public float Timer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x400286A")]
	[Tooltip("A Permanence condition must always be met to pass - \r\n a non-Permanence condition must only be met at the end of the timeout.")]
	[SerializeField]
	public bool Permanence;

	[Cpp2IlInjected.FieldOffset(Offset = "0x55")]
	[Cpp2IlInjected.Token(Token = "0x400286B")]
	[SerializeField]
	[Tooltip("Check for target beast state continuously until it has been met or until beast is dead.")]
	public bool ContinuouslyCheckTargetState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x400286C")]
	private Response onComplete;

	[Cpp2IlInjected.Token(Token = "0x60030C0")]
	[Cpp2IlInjected.Address(RVA = "0x6E0020", Offset = "0x6DF020", VA = "0x1806E0020")]
	public PostCondition(string friendlyName, ConditionArchtypes type, float timer, bool permanence = false, bool checkContinuously = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030C1")]
	[Cpp2IlInjected.Address(RVA = "0x6E0090", Offset = "0x6DF090", VA = "0x1806E0090")]
	public void Initialise()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030C2")]
	[Cpp2IlInjected.Address(RVA = "0x6E0270", Offset = "0x6DF270", VA = "0x1806E0270")]
	public void StartCondition(Response response, Actor beastRef)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030C3")]
	[Cpp2IlInjected.Address(RVA = "0x6E03E0", Offset = "0x6DF3E0", VA = "0x1806E03E0")]
	private void RecreateDelegate(Actor beastRef)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030C4")]
	[Cpp2IlInjected.Address(RVA = "0x6E0640", Offset = "0x6DF640", VA = "0x1806E0640")]
	private void CheckCondition(Actor beastRef)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030C5")]
	[Cpp2IlInjected.Address(RVA = "0x6E06A0", Offset = "0x6DF6A0", VA = "0x1806E06A0")]
	[IteratorStateMachine(typeof(_003CCheckContinualCondition_003Ed__22))]
	private IEnumerator CheckContinualCondition(Actor beastRef)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60030C6")]
	[Cpp2IlInjected.Address(RVA = "0x6E0700", Offset = "0x6DF700", VA = "0x1806E0700")]
	[IteratorStateMachine(typeof(_003CWaitUntilCondition_003Ed__23))]
	private IEnumerator WaitUntilCondition(Actor beastRef)
	{
		return null;
	}
}
