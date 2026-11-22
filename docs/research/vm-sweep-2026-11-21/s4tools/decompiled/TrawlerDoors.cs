using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using GB.Gamemodes;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200024D")]
public class TrawlerDoors : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200024E")]
	[CompilerGenerated]
	private sealed class _003CCloseDoor_003Ed__14 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000B82")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4000B83")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4000B84")]
		public TrawlerDoors _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000108")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000C04")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000109")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000C06")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000C01")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CCloseDoor_003Ed__14(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000C02")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000C03")]
		[Cpp2IlInjected.Address(RVA = "0x793D80", Offset = "0x792D80", VA = "0x180793D80", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6000C05")]
		[Cpp2IlInjected.Address(RVA = "0x793DF0", Offset = "0x792DF0", VA = "0x180793DF0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000B79")]
	public GameModeEnum validGameMode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000B7A")]
	public Rigidbody target;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000B7B")]
	public ConfigurableJoint joint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000B7C")]
	private bool doorOpen;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000B7D")]
	private int hasTriggered;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000B7E")]
	private bool isActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4000B7F")]
	[SerializeField]
	private float _waitOpenTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000B80")]
	private WaitForSeconds _waitTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000B81")]
	private Coroutine _closeCheck;

	[Cpp2IlInjected.Token(Token = "0x6000BFA")]
	[Cpp2IlInjected.Address(RVA = "0x7938D0", Offset = "0x7928D0", VA = "0x1807938D0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BFB")]
	[Cpp2IlInjected.Address(RVA = "0x793A00", Offset = "0x792A00", VA = "0x180793A00")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BFC")]
	[Cpp2IlInjected.Address(RVA = "0x793C30", Offset = "0x792C30", VA = "0x180793C30")]
	private void OnTriggerEnter(Collider collider)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BFD")]
	[Cpp2IlInjected.Address(RVA = "0x793C50", Offset = "0x792C50", VA = "0x180793C50")]
	private void OnTriggerExit(Collider collider)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BFE")]
	[Cpp2IlInjected.Address(RVA = "0x793C70", Offset = "0x792C70", VA = "0x180793C70")]
	private void StartCloseCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BFF")]
	[Cpp2IlInjected.Address(RVA = "0x793CE0", Offset = "0x792CE0", VA = "0x180793CE0")]
	[IteratorStateMachine(typeof(_003CCloseDoor_003Ed__14))]
	private IEnumerator CloseDoor()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000C00")]
	[Cpp2IlInjected.Address(RVA = "0x793D30", Offset = "0x792D30", VA = "0x180793D30")]
	public TrawlerDoors()
	{
	}
}
