using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using SynchronizerData;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000295")]
public class BeatCounter : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000296")]
	[CompilerGenerated]
	private sealed class _003CBeatCheck_003Ed__20 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000DB1")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4000DB2")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4000DB3")]
		public BeatCounter _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000128")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000D93")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000129")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000D95")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000D90")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CBeatCheck_003Ed__20(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000D91")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000D92")]
		[Cpp2IlInjected.Address(RVA = "0x7B77D0", Offset = "0x7B67D0", VA = "0x1807B77D0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6000D94")]
		[Cpp2IlInjected.Address(RVA = "0x7B7A80", Offset = "0x7B6A80", VA = "0x1807B7A80", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000DA2")]
	public BeatValue beatValue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000DA3")]
	public float beatScalar;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000DA4")]
	public BeatValue beatOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000DA5")]
	public bool negativeBeatOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000DA6")]
	public BeatType beatType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4000DA7")]
	public float loopTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000DA8")]
	public AudioSource audioSource;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000DA9")]
	public GameObject[] observers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000DAA")]
	private float nextBeatSample;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4000DAB")]
	private float samplePeriod;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000DAC")]
	private float sampleOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4000DAD")]
	private float currentSample;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000DAE")]
	private float unscaledSamplePeriod;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4000DAF")]
	private float unscaledSampleOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000DB0")]
	private float beatTime;

	[Cpp2IlInjected.Token(Token = "0x6000D89")]
	[Cpp2IlInjected.Address(RVA = "0x7B71A0", Offset = "0x7B61A0", VA = "0x1807B71A0")]
	public double GetNextBeatTime()
	{
		return default(double);
	}

	[Cpp2IlInjected.Token(Token = "0x6000D8A")]
	[Cpp2IlInjected.Address(RVA = "0x7B7200", Offset = "0x7B6200", VA = "0x1807B7200")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D8B")]
	[Cpp2IlInjected.Address(RVA = "0x7B74F0", Offset = "0x7B64F0", VA = "0x1807B74F0")]
	private void StartBeatCheck(double syncTime)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D8C")]
	[Cpp2IlInjected.Address(RVA = "0x7B7620", Offset = "0x7B6620", VA = "0x1807B7620")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D8D")]
	[Cpp2IlInjected.Address(RVA = "0x7B76A0", Offset = "0x7B66A0", VA = "0x1807B76A0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D8E")]
	[Cpp2IlInjected.Address(RVA = "0x7B7720", Offset = "0x7B6720", VA = "0x1807B7720")]
	[IteratorStateMachine(typeof(_003CBeatCheck_003Ed__20))]
	private IEnumerator BeatCheck()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000D8F")]
	[Cpp2IlInjected.Address(RVA = "0x7B7770", Offset = "0x7B6770", VA = "0x1807B7770")]
	public BeatCounter()
	{
	}
}
