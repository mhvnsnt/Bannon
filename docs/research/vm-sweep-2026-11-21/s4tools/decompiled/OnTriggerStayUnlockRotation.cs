using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using GB.Gamemodes;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20001D8")]
public class OnTriggerStayUnlockRotation : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20001D9")]
	[CompilerGenerated]
	private sealed class _003CCloseDoor_003Ed__22 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400080B")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400080C")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400080D")]
		public OnTriggerStayUnlockRotation _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400080E")]
		private bool _003Ctest_003E5__2;

		[Cpp2IlInjected.Token(Token = "0x170000E8")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60009A9")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170000E9")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60009AB")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60009A6")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CCloseDoor_003Ed__22(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60009A7")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60009A8")]
		[Cpp2IlInjected.Address(RVA = "0x74EBA0", Offset = "0x74DBA0", VA = "0x18074EBA0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60009AA")]
		[Cpp2IlInjected.Address(RVA = "0x74EE30", Offset = "0x74DE30", VA = "0x18074EE30", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40007FE")]
	public float MinRotation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x40007FF")]
	public float MaxRotation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000800")]
	public float targetStartRotation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000801")]
	public bool StartLocked;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000802")]
	public HingeJoint TargetJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000803")]
	private int hasTriggered;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000804")]
	private JointLimits targetLimits;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000805")]
	public GameModeEnum validGameMode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4000806")]
	private bool isActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x55")]
	[Cpp2IlInjected.Token(Token = "0x4000807")]
	private bool doorUnlocked;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000808")]
	[SerializeField]
	private float _waitOpenTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000809")]
	private WaitForSeconds _waitTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x400080A")]
	private Coroutine _closeCheck;

	[Cpp2IlInjected.Token(Token = "0x170000E7")]
	private int HasTriggered
	{
		[Cpp2IlInjected.Token(Token = "0x600099C")]
		[Cpp2IlInjected.Address(RVA = "0x482C30", Offset = "0x481C30", VA = "0x180482C30")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x600099D")]
		[Cpp2IlInjected.Address(RVA = "0x74E6C0", Offset = "0x74D6C0", VA = "0x18074E6C0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600099E")]
	[Cpp2IlInjected.Address(RVA = "0x74E720", Offset = "0x74D720", VA = "0x18074E720")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600099F")]
	[Cpp2IlInjected.Address(RVA = "0x74E8C0", Offset = "0x74D8C0", VA = "0x18074E8C0")]
	private void CalculateJointLimits(int shouldUnlock)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009A0")]
	[Cpp2IlInjected.Address(RVA = "0x74E910", Offset = "0x74D910", VA = "0x18074E910")]
	private void SetJoinLimits()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009A1")]
	[Cpp2IlInjected.Address(RVA = "0x74E990", Offset = "0x74D990", VA = "0x18074E990")]
	private void OnTriggerEnter(Collider collider)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009A2")]
	[Cpp2IlInjected.Address(RVA = "0x74EA20", Offset = "0x74DA20", VA = "0x18074EA20")]
	private void OnTriggerExit(Collider collider)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009A3")]
	[Cpp2IlInjected.Address(RVA = "0x74EA90", Offset = "0x74DA90", VA = "0x18074EA90")]
	private void StartCloseCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009A4")]
	[Cpp2IlInjected.Address(RVA = "0x74EB00", Offset = "0x74DB00", VA = "0x18074EB00")]
	[IteratorStateMachine(typeof(_003CCloseDoor_003Ed__22))]
	private IEnumerator CloseDoor()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60009A5")]
	[Cpp2IlInjected.Address(RVA = "0x74EB50", Offset = "0x74DB50", VA = "0x18074EB50")]
	public OnTriggerStayUnlockRotation()
	{
	}
}
