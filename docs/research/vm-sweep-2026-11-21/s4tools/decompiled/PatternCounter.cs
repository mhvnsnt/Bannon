using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using SynchronizerData;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200029B")]
public class PatternCounter : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200029C")]
	[CompilerGenerated]
	private sealed class _003CPatternCheck_003Ed__13 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000DC9")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4000DCA")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4000DCB")]
		public PatternCounter _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x1700012C")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000DB4")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700012D")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000DB6")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000DB1")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CPatternCheck_003Ed__13(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000DB2")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000DB3")]
		[Cpp2IlInjected.Address(RVA = "0x7B8CB0", Offset = "0x7B7CB0", VA = "0x1807B8CB0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6000DB5")]
		[Cpp2IlInjected.Address(RVA = "0x7B8F80", Offset = "0x7B7F80", VA = "0x1807B8F80", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000DC0")]
	public BeatValue[] beatValues;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000DC1")]
	public int beatScalar;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000DC2")]
	public float loopTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000DC3")]
	public AudioSource audioSource;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000DC4")]
	public GameObject[] observers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000DC5")]
	private float nextBeatSample;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000DC6")]
	private float[] samplePeriods;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000DC7")]
	private int sequenceIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4000DC8")]
	private float currentSample;

	[Cpp2IlInjected.Token(Token = "0x6000DAB")]
	[Cpp2IlInjected.Address(RVA = "0x7B8760", Offset = "0x7B7760", VA = "0x1807B8760")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DAC")]
	[Cpp2IlInjected.Address(RVA = "0x7B89E0", Offset = "0x7B79E0", VA = "0x1807B89E0")]
	private void StartPatternCheck(double syncTime)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DAD")]
	[Cpp2IlInjected.Address(RVA = "0x7B8B10", Offset = "0x7B7B10", VA = "0x1807B8B10")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DAE")]
	[Cpp2IlInjected.Address(RVA = "0x7B8B90", Offset = "0x7B7B90", VA = "0x1807B8B90")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DAF")]
	[Cpp2IlInjected.Address(RVA = "0x7B8C10", Offset = "0x7B7C10", VA = "0x1807B8C10")]
	[IteratorStateMachine(typeof(_003CPatternCheck_003Ed__13))]
	private IEnumerator PatternCheck()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000DB0")]
	[Cpp2IlInjected.Address(RVA = "0x7B8C60", Offset = "0x7B7C60", VA = "0x1807B8C60")]
	public PatternCounter()
	{
	}
}
