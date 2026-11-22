using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x20002D3")]
public class StressTest : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20002D4")]
	[CompilerGenerated]
	private sealed class _003CFPS_003Ed__13 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000FA7")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4000FA8")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4000FA9")]
		public StressTest _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000135")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000EB5")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000136")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000EB7")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000EB2")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CFPS_003Ed__13(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000EB3")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000EB4")]
		[Cpp2IlInjected.Address(RVA = "0x7DEF90", Offset = "0x7DDF90", VA = "0x1807DEF90", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6000EB6")]
		[Cpp2IlInjected.Address(RVA = "0x7DF0D0", Offset = "0x7DE0D0", VA = "0x1807DF0D0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000F9C")]
	public GameObject[] prefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000F9D")]
	public Vector3 spawnPoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4000F9E")]
	public int rbCount;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000F9F")]
	public int increaseAmount;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000FA0")]
	public Text fpsCounter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000FA1")]
	public Text rbCounter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000FA2")]
	public Text timeStep;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000FA3")]
	public float frequency;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4000FA4")]
	public int nbDecimal;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000FA5")]
	private float accum;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x4000FA6")]
	private int frames;

	[Cpp2IlInjected.Token(Token = "0x6000EAE")]
	[Cpp2IlInjected.Address(RVA = "0x7DEA90", Offset = "0x7DDA90", VA = "0x1807DEA90")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EAF")]
	[Cpp2IlInjected.Address(RVA = "0x7DEAF0", Offset = "0x7DDAF0", VA = "0x1807DEAF0")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EB0")]
	[Cpp2IlInjected.Address(RVA = "0x7DEEF0", Offset = "0x7DDEF0", VA = "0x1807DEEF0")]
	[IteratorStateMachine(typeof(_003CFPS_003Ed__13))]
	private IEnumerator FPS()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000EB1")]
	[Cpp2IlInjected.Address(RVA = "0x7DEF40", Offset = "0x7DDF40", VA = "0x1807DEF40")]
	public StressTest()
	{
	}
}
