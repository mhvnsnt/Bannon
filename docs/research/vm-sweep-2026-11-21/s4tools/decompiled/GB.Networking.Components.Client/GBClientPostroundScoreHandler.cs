using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using CoreNet.Components;
using Cpp2IlInjected;
using GB.Networking.Objects;
using UnityEngine;
using UnityEngine.SceneManagement;

namespace GB.Networking.Components.Client;

[Cpp2IlInjected.Token(Token = "0x2000875")]
public class GBClientPostroundScoreHandler : NetComponent
{
	[Cpp2IlInjected.Token(Token = "0x2000876")]
	[CompilerGenerated]
	private sealed class _003CDisplayScreen_003Ed__28 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002A33")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002A34")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4002A35")]
		public GBClientPostroundScoreHandler _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000533")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600339C")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000534")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600339E")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6003399")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDisplayScreen_003Ed__28(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600339A")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600339B")]
		[Cpp2IlInjected.Address(RVA = "0x70A8F0", Offset = "0x7098F0", VA = "0x18070A8F0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600339D")]
		[Cpp2IlInjected.Address(RVA = "0x70AF30", Offset = "0x709F30", VA = "0x18070AF30", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x4002A28")]
	private static GBClientPostroundScoreHandler instance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002A29")]
	private bool hasInitialSetup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4002A2A")]
	private LayerMask UIMask;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002A2B")]
	private Color CoinScreenBackgroundColour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002A2C")]
	private CameraClearFlags CoinScreenClearFlags;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4002A2D")]
	private LayerMask previousMask;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002A2E")]
	private Color previousBGColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002A2F")]
	private string uiCameraResource;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002A30")]
	private GameObject uiCamera;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4002A31")]
	private bool _ShowScreen;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4002A32")]
	private Coroutine _displayRunning;

	[Cpp2IlInjected.Token(Token = "0x17000532")]
	public static GBClientPostroundScoreHandler Instance
	{
		[Cpp2IlInjected.Token(Token = "0x6003385")]
		[Cpp2IlInjected.Address(RVA = "0x708E10", Offset = "0x707E10", VA = "0x180708E10")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6003386")]
	[Cpp2IlInjected.Address(RVA = "0x708F80", Offset = "0x707F80", VA = "0x180708F80")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003387")]
	[Cpp2IlInjected.Address(RVA = "0x708FC0", Offset = "0x707FC0", VA = "0x180708FC0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003388")]
	[Cpp2IlInjected.Address(RVA = "0x7095F0", Offset = "0x7085F0", VA = "0x1807095F0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003389")]
	[Cpp2IlInjected.Address(RVA = "0x709BF0", Offset = "0x708BF0", VA = "0x180709BF0")]
	private bool ScoreScreenBlocked()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600338A")]
	[Cpp2IlInjected.Address(RVA = "0x709CD0", Offset = "0x708CD0", VA = "0x180709CD0")]
	private void OnGangAdded(NetGang item)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600338B")]
	[Cpp2IlInjected.Address(RVA = "0x709CD0", Offset = "0x708CD0", VA = "0x180709CD0")]
	private void OnGangUpdated(NetGang item)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600338C")]
	[Cpp2IlInjected.Address(RVA = "0x709CD0", Offset = "0x708CD0", VA = "0x180709CD0")]
	private void OnGangRemoved(NetGang item)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600338D")]
	[Cpp2IlInjected.Address(RVA = "0x709CE0", Offset = "0x708CE0", VA = "0x180709CE0")]
	private void LateUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600338E")]
	[Cpp2IlInjected.Address(RVA = "0x709E30", Offset = "0x708E30", VA = "0x180709E30")]
	private void OnLevelChanged(Scene previous, Scene next)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600338F")]
	[Cpp2IlInjected.Address(RVA = "0x709E40", Offset = "0x708E40", VA = "0x180709E40")]
	private void OnLevelBegin()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003390")]
	[Cpp2IlInjected.Address(RVA = "0x709E70", Offset = "0x708E70", VA = "0x180709E70")]
	private void OnNewLevelBegin()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003391")]
	[Cpp2IlInjected.Address(RVA = "0x709F70", Offset = "0x708F70", VA = "0x180709F70")]
	private void OnPostRoundBegin()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003392")]
	[Cpp2IlInjected.Address(RVA = "0x70A150", Offset = "0x709150", VA = "0x18070A150")]
	private void StartDisplay()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003393")]
	[Cpp2IlInjected.Address(RVA = "0x70A1C0", Offset = "0x7091C0", VA = "0x18070A1C0")]
	private void UpdateScoreboard(NetGang[] gangs)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003394")]
	[Cpp2IlInjected.Address(RVA = "0x70A420", Offset = "0x709420", VA = "0x18070A420")]
	public void SetupCoinScreen()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003395")]
	[Cpp2IlInjected.Address(RVA = "0x70A660", Offset = "0x709660", VA = "0x18070A660")]
	[IteratorStateMachine(typeof(_003CDisplayScreen_003Ed__28))]
	private IEnumerator DisplayScreen()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003396")]
	[Cpp2IlInjected.Address(RVA = "0x70A6B0", Offset = "0x7096B0", VA = "0x18070A6B0")]
	private void HideScreen()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003397")]
	[Cpp2IlInjected.Address(RVA = "0x70A860", Offset = "0x709860", VA = "0x18070A860")]
	public GBClientPostroundScoreHandler()
	{
	}
}
