using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Bootstrap;
using Cpp2IlInjected;
using GB.Networking;
using UnityEngine;

namespace CoreNet.Bootstrap;

[Cpp2IlInjected.Token(Token = "0x2000407")]
public class CoreNetBootstrapper : Bootstrapper
{
	[Cpp2IlInjected.Token(Token = "0x2000408")]
	[CompilerGenerated]
	private sealed class _003COnSessionDataInternal_003Ed__8 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40015F2")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40015F3")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.Token(Token = "0x170001AE")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60015E1")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170001AF")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60015E3")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60015DE")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003COnSessionDataInternal_003Ed__8(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60015DF")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60015E0")]
		[Cpp2IlInjected.Address(RVA = "0x4A2890", Offset = "0x4A1890", VA = "0x1804A2890", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60015E2")]
		[Cpp2IlInjected.Address(RVA = "0x4A2DA0", Offset = "0x4A1DA0", VA = "0x1804A2DA0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000409")]
	[CompilerGenerated]
	private sealed class _003COnReset_003Ed__18 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40015F4")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40015F5")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40015F6")]
		public CoreNetBootstrapper _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170001B0")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60015E7")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170001B1")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60015E9")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60015E4")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003COnReset_003Ed__18(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60015E5")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60015E6")]
		[Cpp2IlInjected.Address(RVA = "0x4A2DF0", Offset = "0x4A1DF0", VA = "0x1804A2DF0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60015E8")]
		[Cpp2IlInjected.Address(RVA = "0x4A3120", Offset = "0x4A2120", VA = "0x1804A3120", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x40015EE")]
	public static Action OnNetModelResetBegan;

	[Cpp2IlInjected.Token(Token = "0x40015EF")]
	public static Action OnNetModelResetComplete;

	[Cpp2IlInjected.Token(Token = "0x40015F0")]
	private const float sessionStartTimeout = 15f;

	[Cpp2IlInjected.Token(Token = "0x40015F1")]
	private static float sessionStartTimer;

	[Cpp2IlInjected.Token(Token = "0x60015C9")]
	[Cpp2IlInjected.Address(RVA = "0x4A1A90", Offset = "0x4A0A90", VA = "0x1804A1A90")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015CA")]
	[Cpp2IlInjected.Address(RVA = "0x4A1AF0", Offset = "0x4A0AF0", VA = "0x1804A1AF0")]
	public static void FlushEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015CB")]
	[Cpp2IlInjected.Address(RVA = "0x4A1B40", Offset = "0x4A0B40", VA = "0x1804A1B40", Slot = "4")]
	protected override void Bootstrap()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015CC")]
	[Cpp2IlInjected.Address(RVA = "0x4A2170", Offset = "0x4A1170", VA = "0x1804A2170")]
	private void OnGBSessionDataReceived(GBSessionData sessionData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015CD")]
	[Cpp2IlInjected.Address(RVA = "0x4A2230", Offset = "0x4A1230", VA = "0x1804A2230")]
	[IteratorStateMachine(typeof(_003COnSessionDataInternal_003Ed__8))]
	private IEnumerator OnSessionDataInternal(GBSessionData sessionData)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60015CE")]
	[Cpp2IlInjected.Address(RVA = "0x4A2280", Offset = "0x4A1280", VA = "0x1804A2280")]
	private void OnLocalPlayerStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015CF")]
	[Cpp2IlInjected.Address(RVA = "0x4A2290", Offset = "0x4A1290", VA = "0x1804A2290")]
	private void OnLocalPlayerStopped()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015D0")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnClientPreLoad()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015D1")]
	[Cpp2IlInjected.Address(RVA = "0x4A22A0", Offset = "0x4A12A0", VA = "0x1804A22A0")]
	private void OnClientStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015D2")]
	[Cpp2IlInjected.Address(RVA = "0x4A22B0", Offset = "0x4A12B0", VA = "0x1804A22B0")]
	private void OnClientStopped()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015D3")]
	[Cpp2IlInjected.Address(RVA = "0x4A22C0", Offset = "0x4A12C0", VA = "0x1804A22C0")]
	private void OnServerPreLoad()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015D4")]
	[Cpp2IlInjected.Address(RVA = "0x4A2300", Offset = "0x4A1300", VA = "0x1804A2300")]
	private void OnServerStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015D5")]
	[Cpp2IlInjected.Address(RVA = "0x4A2310", Offset = "0x4A1310", VA = "0x1804A2310")]
	private void OnServerStopped()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015D6")]
	[Cpp2IlInjected.Address(RVA = "0x4A2320", Offset = "0x4A1320", VA = "0x1804A2320")]
	private void OnNetCleanup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015D7")]
	[Cpp2IlInjected.Address(RVA = "0x4A23C0", Offset = "0x4A13C0", VA = "0x1804A23C0")]
	[IteratorStateMachine(typeof(_003COnReset_003Ed__18))]
	private IEnumerator OnReset()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60015D8")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void BootstrapClientPreLoad(bool reverse = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015D9")]
	[Cpp2IlInjected.Address(RVA = "0x4A2410", Offset = "0x4A1410", VA = "0x1804A2410")]
	private void BootstrapClient(bool reverse = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015DA")]
	[Cpp2IlInjected.Address(RVA = "0x4A2570", Offset = "0x4A1570", VA = "0x1804A2570")]
	private void BootstrapLocalClient(bool reverse = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015DB")]
	[Cpp2IlInjected.Address(RVA = "0x4A2660", Offset = "0x4A1660", VA = "0x1804A2660")]
	private void BootstrapServerPreLoad(bool reverse = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015DC")]
	[Cpp2IlInjected.Address(RVA = "0x4A26D0", Offset = "0x4A16D0", VA = "0x1804A26D0")]
	private void BootstrapServer(bool reverse = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015DD")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public CoreNetBootstrapper()
	{
	}
}
