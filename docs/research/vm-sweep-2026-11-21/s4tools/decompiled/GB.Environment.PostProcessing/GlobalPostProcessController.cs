using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEditor.PostProcessing;
using UnityEngine;
using UnityEngine.Rendering;
using UnityEngine.Rendering.Universal;

namespace GB.Environment.PostProcessing;

[Cpp2IlInjected.Token(Token = "0x2000819")]
public class GlobalPostProcessController : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200081A")]
	[CompilerGenerated]
	private sealed class _003CChangeDOF_003Ed__15 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400291E")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400291F")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4002920")]
		public GlobalPostProcessController _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000512")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60031B1")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000513")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60031B3")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60031AE")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CChangeDOF_003Ed__15(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60031AF")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60031B0")]
		[Cpp2IlInjected.Address(RVA = "0x6EC780", Offset = "0x6EB780", VA = "0x1806EC780", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60031B2")]
		[Cpp2IlInjected.Address(RVA = "0x6EC890", Offset = "0x6EB890", VA = "0x1806EC890", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002915")]
	[SerializeField]
	private Volume connectedVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002916")]
	private UnityEngine.Rendering.Universal.DepthOfField storedDepthOfField;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002917")]
	private float defaultDOFStart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4002918")]
	private float defaultDOFEnd;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002919")]
	private float onPauseDOF;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x400291A")]
	private float dofTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400291B")]
	private float dofCurrent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400291C")]
	private Coroutine changeDOFRoutine;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400291D")]
	private WaitForSeconds dofChangeDelay;

	[Cpp2IlInjected.Token(Token = "0x60031A6")]
	[Cpp2IlInjected.Address(RVA = "0x6EBA40", Offset = "0x6EAA40", VA = "0x1806EBA40")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031A7")]
	[Cpp2IlInjected.Address(RVA = "0x6EBB50", Offset = "0x6EAB50", VA = "0x1806EBB50")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031A8")]
	[Cpp2IlInjected.Address(RVA = "0x6EBE30", Offset = "0x6EAE30", VA = "0x1806EBE30")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031A9")]
	[Cpp2IlInjected.Address(RVA = "0x6EBF50", Offset = "0x6EAF50", VA = "0x1806EBF50")]
	private void SettingsUpdate(UnityEditor.PostProcessing.GraphicsSettings newSettings)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031AA")]
	[Cpp2IlInjected.Address(RVA = "0x6EC370", Offset = "0x6EB370", VA = "0x1806EC370")]
	private void setDoFOverride(float amount)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031AB")]
	[Cpp2IlInjected.Address(RVA = "0x6EC600", Offset = "0x6EB600", VA = "0x1806EC600")]
	private void FadeDOF(bool shouldFade)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031AC")]
	[Cpp2IlInjected.Address(RVA = "0x6EC690", Offset = "0x6EB690", VA = "0x1806EC690")]
	[IteratorStateMachine(typeof(_003CChangeDOF_003Ed__15))]
	private IEnumerator ChangeDOF()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60031AD")]
	[Cpp2IlInjected.Address(RVA = "0x6EC6E0", Offset = "0x6EB6E0", VA = "0x1806EC6E0")]
	public GlobalPostProcessController()
	{
	}
}
