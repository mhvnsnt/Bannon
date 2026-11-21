using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.StateSync.BDSM;

[Cpp2IlInjected.Token(Token = "0x2000422")]
[RequireComponent(typeof(Rigidbody))]
public class SubmissiveRigidbody : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000423")]
	[CompilerGenerated]
	private sealed class _003CLoadDominantsNextFrame_003Ed__9 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001649")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400164A")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400164B")]
		public SubmissiveRigidbody _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170001C0")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001689")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170001C1")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600168B")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001686")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CLoadDominantsNextFrame_003Ed__9(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001687")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001688")]
		[Cpp2IlInjected.Address(RVA = "0x4AD450", Offset = "0x4AC450", VA = "0x1804AD450", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600168A")]
		[Cpp2IlInjected.Address(RVA = "0x4AD5E0", Offset = "0x4AC5E0", VA = "0x1804AD5E0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001646")]
	private List<Demand> _Demands;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001647")]
	private List<IDominant> _Dominants;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001648")]
	public bool _SyncingAsClient;

	[Cpp2IlInjected.Token(Token = "0x600167D")]
	[Cpp2IlInjected.Address(RVA = "0x4AC480", Offset = "0x4AB480", VA = "0x1804AC480")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600167E")]
	[Cpp2IlInjected.Address(RVA = "0x4AC4E0", Offset = "0x4AB4E0", VA = "0x1804AC4E0")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600167F")]
	[Cpp2IlInjected.Address(RVA = "0x4AC4F0", Offset = "0x4AB4F0", VA = "0x1804AC4F0")]
	public void SetSyncing(bool syncing, bool isServer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001680")]
	[Cpp2IlInjected.Address(RVA = "0x4AC590", Offset = "0x4AB590", VA = "0x1804AC590")]
	private void Acquiesce()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001681")]
	[Cpp2IlInjected.Address(RVA = "0x4ACA90", Offset = "0x4ABA90", VA = "0x1804ACA90")]
	public void OnDrawGizmosSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001682")]
	[Cpp2IlInjected.Address(RVA = "0x4AD060", Offset = "0x4AC060", VA = "0x1804AD060")]
	private void ConfigureRigidbody(bool isKinematic)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001683")]
	[Cpp2IlInjected.Address(RVA = "0x4AD100", Offset = "0x4AC100", VA = "0x1804AD100")]
	[IteratorStateMachine(typeof(_003CLoadDominantsNextFrame_003Ed__9))]
	private IEnumerator LoadDominantsNextFrame()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001684")]
	[Cpp2IlInjected.Address(RVA = "0x4AD150", Offset = "0x4AC150", VA = "0x1804AD150")]
	private void SupplicateDemands()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001685")]
	[Cpp2IlInjected.Address(RVA = "0x4AD370", Offset = "0x4AC370", VA = "0x1804AD370")]
	public SubmissiveRigidbody()
	{
	}
}
