using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.SceneManagement;

namespace GB.View;

[Cpp2IlInjected.Token(Token = "0x200075A")]
public class GBCamera : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200075B")]
	[CompilerGenerated]
	private sealed class _003CBlockInput_003Ed__11 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40025B5")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40025B6")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.Token(Token = "0x17000489")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002CF3")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700048A")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002CF5")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002CF0")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CBlockInput_003Ed__11(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002CF1")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002CF2")]
		[Cpp2IlInjected.Address(RVA = "0x673F50", Offset = "0x672F50", VA = "0x180673F50", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002CF4")]
		[Cpp2IlInjected.Address(RVA = "0x673FD0", Offset = "0x672FD0", VA = "0x180673FD0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200075C")]
	[CompilerGenerated]
	private sealed class _003CDelaySceneTransition_003Ed__12 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40025B7")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40025B8")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.Token(Token = "0x1700048B")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002CF9")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700048C")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002CFB")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002CF6")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDelaySceneTransition_003Ed__12(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002CF7")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002CF8")]
		[Cpp2IlInjected.Address(RVA = "0x674020", Offset = "0x673020", VA = "0x180674020", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002CFA")]
		[Cpp2IlInjected.Address(RVA = "0x6740A0", Offset = "0x6730A0", VA = "0x1806740A0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40025B2")]
	private GameObject _FadePrefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40025B3")]
	private GameObject _VRGUIPrefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40025B4")]
	private GameObject _VRGUIRef;

	[Cpp2IlInjected.Token(Token = "0x6002CE4")]
	[Cpp2IlInjected.Address(RVA = "0x673630", Offset = "0x672630", VA = "0x180673630")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CE5")]
	[Cpp2IlInjected.Address(RVA = "0x673920", Offset = "0x672920", VA = "0x180673920")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CE6")]
	[Cpp2IlInjected.Address(RVA = "0x673930", Offset = "0x672930", VA = "0x180673930")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CE7")]
	[Cpp2IlInjected.Address(RVA = "0x673A40", Offset = "0x672A40", VA = "0x180673A40")]
	private void OnChangeScene(string name)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CE8")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnResetScene()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CE9")]
	[Cpp2IlInjected.Address(RVA = "0x673AA0", Offset = "0x672AA0", VA = "0x180673AA0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CEA")]
	[Cpp2IlInjected.Address(RVA = "0x673B70", Offset = "0x672B70", VA = "0x180673B70")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CEB")]
	[Cpp2IlInjected.Address(RVA = "0x673920", Offset = "0x672920", VA = "0x180673920")]
	private void SceneManager_sceneLoaded(Scene arg0, LoadSceneMode arg1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CEC")]
	[Cpp2IlInjected.Address(RVA = "0x673C10", Offset = "0x672C10", VA = "0x180673C10")]
	[IteratorStateMachine(typeof(_003CBlockInput_003Ed__11))]
	private IEnumerator BlockInput()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002CED")]
	[Cpp2IlInjected.Address(RVA = "0x673C60", Offset = "0x672C60", VA = "0x180673C60")]
	[IteratorStateMachine(typeof(_003CDelaySceneTransition_003Ed__12))]
	private IEnumerator DelaySceneTransition(string newScene)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002CEE")]
	[Cpp2IlInjected.Address(RVA = "0x673CB0", Offset = "0x672CB0", VA = "0x180673CB0")]
	private void CheckCameraPrepared()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CEF")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GBCamera()
	{
	}
}
