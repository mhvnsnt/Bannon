using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace Costumes;

[Cpp2IlInjected.Token(Token = "0x20004D0")]
public class MatchHeadBendshapes : MonoBehaviour
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20004D1")]
	public class BlendPartialName
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001927")]
		public string ThisBlendName;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001928")]
		public string HeadName;

		[Cpp2IlInjected.Token(Token = "0x6001B26")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public BlendPartialName()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20004D2")]
	[CompilerGenerated]
	private sealed class _003CFindHeadSkinnedMeshRenderer_003Ed__10 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001929")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400192A")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400192B")]
		public MatchHeadBendshapes _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400192C")]
		private int _003Ci_003E5__2;

		[Cpp2IlInjected.Token(Token = "0x1700023F")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001B2A")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000240")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001B2C")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001B27")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CFindHeadSkinnedMeshRenderer_003Ed__10(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001B28")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001B29")]
		[Cpp2IlInjected.Address(RVA = "0x4F2280", Offset = "0x4F1280", VA = "0x1804F2280", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001B2B")]
		[Cpp2IlInjected.Address(RVA = "0x4F27B0", Offset = "0x4F17B0", VA = "0x1804F27B0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001920")]
	public string HeadSkrGoName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001921")]
	public int RetryFindTimes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4001922")]
	public float TimeInbetweenRetrys;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001923")]
	public SkinnedMeshRenderer HeadSkm;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001924")]
	public SkinnedMeshRenderer ThisSkm;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001925")]
	public BlendPartialName[] BlendPartialNames;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001926")]
	public int[] _blendshaps;

	[Cpp2IlInjected.Token(Token = "0x6001B20")]
	[Cpp2IlInjected.Address(RVA = "0x4F1900", Offset = "0x4F0900", VA = "0x1804F1900")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B21")]
	[Cpp2IlInjected.Address(RVA = "0x4F1B10", Offset = "0x4F0B10", VA = "0x1804F1B10")]
	public void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B22")]
	[Cpp2IlInjected.Address(RVA = "0x4F1DD0", Offset = "0x4F0DD0", VA = "0x1804F1DD0")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B23")]
	[Cpp2IlInjected.Address(RVA = "0x4F1F40", Offset = "0x4F0F40", VA = "0x1804F1F40")]
	[IteratorStateMachine(typeof(_003CFindHeadSkinnedMeshRenderer_003Ed__10))]
	private IEnumerator FindHeadSkinnedMeshRenderer()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B24")]
	[Cpp2IlInjected.Address(RVA = "0x4F1F90", Offset = "0x4F0F90", VA = "0x1804F1F90")]
	private Transform FindTransformByPartialName(string name, Transform trans)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B25")]
	[Cpp2IlInjected.Address(RVA = "0x4F2200", Offset = "0x4F1200", VA = "0x1804F2200")]
	public MatchHeadBendshapes()
	{
	}
}
