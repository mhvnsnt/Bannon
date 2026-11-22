using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Events;
using UnityEngine.UI;

namespace GB.UI.Utils;

[Cpp2IlInjected.Token(Token = "0x2000737")]
public class LoadingBar : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000738")]
	[CompilerGenerated]
	private sealed class _003C_003Ec__DisplayClass27_0
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40024F4")]
		public bool isPendingRetry;

		[Cpp2IlInjected.Token(Token = "0x6002C2A")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public _003C_003Ec__DisplayClass27_0()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002C2B")]
		[Cpp2IlInjected.Address(RVA = "0x617640", Offset = "0x616640", VA = "0x180617640")]
		internal void _003CActivateRetryUIAndWait_003Eb__0()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000739")]
	[CompilerGenerated]
	private sealed class _003CActivateRetryUIAndWait_003Ed__27 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40024F5")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40024F6")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40024F7")]
		public LoadingBar _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40024F8")]
		private _003C_003Ec__DisplayClass27_0 _003C_003E8__1;

		[Cpp2IlInjected.Token(Token = "0x17000480")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002C2F")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000481")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002C31")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002C2C")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CActivateRetryUIAndWait_003Ed__27(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002C2D")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002C2E")]
		[Cpp2IlInjected.Address(RVA = "0x662FA0", Offset = "0x661FA0", VA = "0x180662FA0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002C30")]
		[Cpp2IlInjected.Address(RVA = "0x6630B0", Offset = "0x6620B0", VA = "0x1806630B0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40024E6")]
	[SerializeField]
	private Image _imageBackground;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40024E7")]
	[SerializeField]
	private Image _imageFiller;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40024E8")]
	[SerializeField]
	private Transform _targetScaler;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40024E9")]
	[SerializeField]
	private GameObject _retryMessage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40024EA")]
	[SerializeField]
	private bool _fillX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x39")]
	[Cpp2IlInjected.Token(Token = "0x40024EB")]
	[SerializeField]
	private bool _fillY;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3A")]
	[Cpp2IlInjected.Token(Token = "0x40024EC")]
	[SerializeField]
	private bool _filleZ;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40024ED")]
	[SerializeField]
	private UnityEvent _onFinish;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40024EE")]
	private Vector3 _startScale;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x40024EF")]
	private int _loadSteps;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40024F0")]
	private Action _retryAction;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40024F1")]
	private int _lastStep;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x40024F2")]
	private int _subStep;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40024F3")]
	private int _totalSubSteps;

	[Cpp2IlInjected.Token(Token = "0x1700047E")]
	public int LoadSteps
	{
		[Cpp2IlInjected.Token(Token = "0x6002C1C")]
		[Cpp2IlInjected.Address(RVA = "0x662410", Offset = "0x661410", VA = "0x180662410")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6002C1B")]
		[Cpp2IlInjected.Address(RVA = "0x6623D0", Offset = "0x6613D0", VA = "0x1806623D0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700047F")]
	public int TotalSubSteps
	{
		[Cpp2IlInjected.Token(Token = "0x6002C1E")]
		[Cpp2IlInjected.Address(RVA = "0x582F50", Offset = "0x581F50", VA = "0x180582F50")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6002C1D")]
		[Cpp2IlInjected.Address(RVA = "0x662420", Offset = "0x661420", VA = "0x180662420")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002C1F")]
	[Cpp2IlInjected.Address(RVA = "0x662480", Offset = "0x661480", VA = "0x180662480")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C20")]
	[Cpp2IlInjected.Address(RVA = "0x662740", Offset = "0x661740", VA = "0x180662740")]
	public void UpdateLoad(float amount)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C21")]
	[Cpp2IlInjected.Address(RVA = "0x662960", Offset = "0x661960", VA = "0x180662960")]
	public void IncreaseStep()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C22")]
	[Cpp2IlInjected.Address(RVA = "0x6629A0", Offset = "0x6619A0", VA = "0x1806629A0")]
	public void UpdateLoad(int step)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C23")]
	[Cpp2IlInjected.Address(RVA = "0x6629E0", Offset = "0x6619E0", VA = "0x1806629E0")]
	public void IncreaseSubStep()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C24")]
	[Cpp2IlInjected.Address(RVA = "0x662A40", Offset = "0x661A40", VA = "0x180662A40")]
	public void UpdateSubLoad(int step)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C25")]
	[Cpp2IlInjected.Address(RVA = "0x662AA0", Offset = "0x661AA0", VA = "0x180662AA0")]
	public void ActivateRetryUI(Action onRetry)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C26")]
	[Cpp2IlInjected.Address(RVA = "0x662D10", Offset = "0x661D10", VA = "0x180662D10")]
	[IteratorStateMachine(typeof(_003CActivateRetryUIAndWait_003Ed__27))]
	public IEnumerator ActivateRetryUIAndWait()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002C27")]
	[Cpp2IlInjected.Address(RVA = "0x662D60", Offset = "0x661D60", VA = "0x180662D60")]
	private void OnRetry()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C28")]
	[Cpp2IlInjected.Address(RVA = "0x662F40", Offset = "0x661F40", VA = "0x180662F40")]
	public LoadingBar()
	{
	}
}
