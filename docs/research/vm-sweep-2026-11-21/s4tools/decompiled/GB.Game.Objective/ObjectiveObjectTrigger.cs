using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Objective;

[Cpp2IlInjected.Token(Token = "0x2000670")]
public class ObjectiveObjectTrigger : ObjectivePart
{
	[Cpp2IlInjected.Token(Token = "0x2000671")]
	[CompilerGenerated]
	private sealed class _003CStartCooldown_003Ed__4 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002153")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002154")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4002155")]
		public ObjectiveObjectTrigger _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4002156")]
		public ObjectiveObject objectiveObj;

		[Cpp2IlInjected.Token(Token = "0x170003D8")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60026E8")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003D9")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60026EA")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60026E5")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CStartCooldown_003Ed__4(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60026E6")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60026E7")]
		[Cpp2IlInjected.Address(RVA = "0x604B20", Offset = "0x603B20", VA = "0x180604B20", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60026E9")]
		[Cpp2IlInjected.Address(RVA = "0x604C60", Offset = "0x603C60", VA = "0x180604C60", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002150")]
	[SerializeField]
	private float _retriggerCooldown;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002151")]
	[SerializeField]
	private List<int> _objectIDs;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002152")]
	private List<ObjectiveObject> _cooldowns;

	[Cpp2IlInjected.Token(Token = "0x60026E1")]
	[Cpp2IlInjected.Address(RVA = "0x604700", Offset = "0x603700", VA = "0x180604700")]
	public void OnTriggerEnter(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026E2")]
	[Cpp2IlInjected.Address(RVA = "0x6049D0", Offset = "0x6039D0", VA = "0x1806049D0")]
	[IteratorStateMachine(typeof(_003CStartCooldown_003Ed__4))]
	private IEnumerator StartCooldown(ObjectiveObject objectiveObj)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60026E3")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "7")]
	protected virtual void OnObjectEntered(ObjectiveObject objectiveObj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026E4")]
	[Cpp2IlInjected.Address(RVA = "0x604A30", Offset = "0x603A30", VA = "0x180604A30")]
	public ObjectiveObjectTrigger()
	{
	}
}
