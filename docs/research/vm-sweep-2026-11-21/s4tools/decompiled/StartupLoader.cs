using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Events;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x200019F")]
public class StartupLoader : MonoBehaviour
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20001A0")]
	public class StringEvent : UnityEvent
	{
		[Cpp2IlInjected.Token(Token = "0x6000897")]
		[Cpp2IlInjected.Address(RVA = "0x600F10", Offset = "0x5FFF10", VA = "0x180600F10")]
		public StringEvent()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20001A1")]
	private enum LoadType
	{
		[Cpp2IlInjected.Token(Token = "0x40006A4")]
		Platform,
		[Cpp2IlInjected.Token(Token = "0x40006A5")]
		Load
	}

	[Cpp2IlInjected.Token(Token = "0x20001A2")]
	[CompilerGenerated]
	private sealed class _003CReadyChecker_003Ed__13 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40006A6")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40006A7")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40006A8")]
		public StartupLoader _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170000D0")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600089B")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170000D1")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600089D")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000898")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CReadyChecker_003Ed__13(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000899")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600089A")]
		[Cpp2IlInjected.Address(RVA = "0x7376D0", Offset = "0x7366D0", VA = "0x1807376D0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600089C")]
		[Cpp2IlInjected.Address(RVA = "0x737770", Offset = "0x736770", VA = "0x180737770", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400069B")]
	[SerializeField]
	public StringEvent PassedEvent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400069C")]
	[SerializeField]
	public StringEvent DemoEvent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400069D")]
	[SerializeField]
	private Slider _loadBar;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400069E")]
	private Coroutine _checkerLooper;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400069F")]
	[SerializeField]
	private LoadType _loadType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x40006A0")]
	[SerializeField]
	private bool _loadDataOnEnable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3D")]
	[Cpp2IlInjected.Token(Token = "0x40006A1")]
	private bool _loadedSaveData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3E")]
	[Cpp2IlInjected.Token(Token = "0x40006A2")]
	[SerializeField]
	private bool _runOnLobbySetup;

	[Cpp2IlInjected.Token(Token = "0x600088D")]
	[Cpp2IlInjected.Address(RVA = "0x736060", Offset = "0x735060", VA = "0x180736060")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600088E")]
	[Cpp2IlInjected.Address(RVA = "0x736320", Offset = "0x735320", VA = "0x180736320")]
	private void GotEntitlement(bool effect)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600088F")]
	[Cpp2IlInjected.Address(RVA = "0x736330", Offset = "0x735330", VA = "0x180736330")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000890")]
	[Cpp2IlInjected.Address(RVA = "0x7365A0", Offset = "0x7355A0", VA = "0x1807365A0")]
	[IteratorStateMachine(typeof(_003CReadyChecker_003Ed__13))]
	private IEnumerator ReadyChecker()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000891")]
	[Cpp2IlInjected.Address(RVA = "0x7365F0", Offset = "0x7355F0", VA = "0x1807365F0")]
	private bool Ready()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000892")]
	[Cpp2IlInjected.Address(RVA = "0x736BF0", Offset = "0x735BF0", VA = "0x180736BF0")]
	public void CheckReady()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000893")]
	[Cpp2IlInjected.Address(RVA = "0x736DE0", Offset = "0x735DE0", VA = "0x180736DE0")]
	private void StartGame()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000894")]
	[Cpp2IlInjected.Address(RVA = "0x736E90", Offset = "0x735E90", VA = "0x180736E90")]
	private void StartupEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000895")]
	[Cpp2IlInjected.Address(RVA = "0x736EB0", Offset = "0x735EB0", VA = "0x180736EB0")]
	private void PS4OldSaveLayoutChange(string[] obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000896")]
	[Cpp2IlInjected.Address(RVA = "0x737680", Offset = "0x736680", VA = "0x180737680")]
	public StartupLoader()
	{
	}
}
