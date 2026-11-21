using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.StateSync.BDSM;

[Cpp2IlInjected.Token(Token = "0x200041E")]
public static class IDominantExtensions
{
	[Cpp2IlInjected.Token(Token = "0x200041F")]
	[CompilerGenerated]
	private sealed class _003CLoadSubmissiveOffsetsNextFrame_003Ed__0 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400163E")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400163F")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001640")]
		public IDominant dominant;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001641")]
		public Dictionary<SubmissiveRigidbody, Vector3> submissiveOffsets;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4001642")]
		public Transform transform;

		[Cpp2IlInjected.Token(Token = "0x170001BD")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001676")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170001BE")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001678")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001673")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CLoadSubmissiveOffsetsNextFrame_003Ed__0(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001674")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001675")]
		[Cpp2IlInjected.Address(RVA = "0x4AC250", Offset = "0x4AB250", VA = "0x1804AC250", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001677")]
		[Cpp2IlInjected.Address(RVA = "0x4AC2A0", Offset = "0x4AB2A0", VA = "0x1804AC2A0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001670")]
	[Cpp2IlInjected.Address(RVA = "0x4ABAC0", Offset = "0x4AAAC0", VA = "0x1804ABAC0")]
	[IteratorStateMachine(typeof(_003CLoadSubmissiveOffsetsNextFrame_003Ed__0))]
	public static IEnumerator LoadSubmissiveOffsetsNextFrame(this IDominant dominant, Dictionary<SubmissiveRigidbody, Vector3> submissiveOffsets, Transform transform)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001671")]
	[Cpp2IlInjected.Address(RVA = "0x4ABB30", Offset = "0x4AAB30", VA = "0x1804ABB30")]
	public static void LoadSubmissiveOffsets(this IDominant dominant, Dictionary<SubmissiveRigidbody, Vector3> submissiveOffsets, Transform transform)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001672")]
	[Cpp2IlInjected.Address(RVA = "0x4ABF60", Offset = "0x4AAF60", VA = "0x1804ABF60")]
	public static Demand CreateDemand(this IDominant dominant, SubmissiveRigidbody sub, Dictionary<SubmissiveRigidbody, Vector3> submissiveOffsets, Transform transform)
	{
		return null;
	}
}
