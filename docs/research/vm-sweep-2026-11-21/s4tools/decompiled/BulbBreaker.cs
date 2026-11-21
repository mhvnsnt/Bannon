using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200027D")]
[SingularComponent]
public class BulbBreaker : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200027E")]
	[CompilerGenerated]
	private sealed class _003CBreakBulbRoutine_003Ed__6 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000D0A")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4000D0B")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4000D0C")]
		public float waitSeconds;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4000D0D")]
		public BulbBreaker _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000116")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000CF9")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000117")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000CFB")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000CF6")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CBreakBulbRoutine_003Ed__6(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000CF7")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000CF8")]
		[Cpp2IlInjected.Address(RVA = "0x7AEA50", Offset = "0x7ADA50", VA = "0x1807AEA50", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6000CFA")]
		[Cpp2IlInjected.Address(RVA = "0x7AEAF0", Offset = "0x7ADAF0", VA = "0x1807AEAF0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000D05")]
	public Material brokenMaterial;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000D06")]
	public GeneralAudioData bulbBreakAudioData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000D07")]
	private bool broken;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000D08")]
	private Renderer thisRenderer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000D09")]
	private ParticleSystem thisParticleSystem;

	[Cpp2IlInjected.Token(Token = "0x6000CF2")]
	[Cpp2IlInjected.Address(RVA = "0x7AE610", Offset = "0x7AD610", VA = "0x1807AE610")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CF3")]
	[Cpp2IlInjected.Address(RVA = "0x7AE770", Offset = "0x7AD770", VA = "0x1807AE770")]
	[IteratorStateMachine(typeof(_003CBreakBulbRoutine_003Ed__6))]
	private IEnumerator BreakBulbRoutine(float waitSeconds)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000CF4")]
	[Cpp2IlInjected.Address(RVA = "0x7AE7D0", Offset = "0x7AD7D0", VA = "0x1807AE7D0")]
	public void BreakBulb()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CF5")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public BulbBreaker()
	{
	}
}
