using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Bootstrap;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Core.Bootstrappers;

[Cpp2IlInjected.Token(Token = "0x20007CD")]
public class NetworkBootstrapper : Bootstrapper
{
	[Cpp2IlInjected.Token(Token = "0x20007CE")]
	[CompilerGenerated]
	private sealed class _003CDelayClientBoot_003Ed__25 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40027CA")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40027CB")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40027CC")]
		public float seconds;

		[Cpp2IlInjected.Token(Token = "0x170004DB")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6003007")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170004DC")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6003009")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6003004")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDelayClientBoot_003Ed__25(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6003005")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6003006")]
		[Cpp2IlInjected.Address(RVA = "0x6D0980", Offset = "0x6CF980", VA = "0x1806D0980", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6003008")]
		[Cpp2IlInjected.Address(RVA = "0x6D0BB0", Offset = "0x6CFBB0", VA = "0x1806D0BB0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x40027C4")]
	public static string MATCHMAKER_PROXY_ADDRESS;

	[Cpp2IlInjected.Token(Token = "0x40027C5")]
	public static bool IsDedicatedServer;

	[Cpp2IlInjected.Token(Token = "0x40027C6")]
	public static bool IsOfficialServer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40027C7")]
	public bool AutoRunServer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x21")]
	[Cpp2IlInjected.Token(Token = "0x40027C8")]
	public bool IsDevServer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x22")]
	[Cpp2IlInjected.Token(Token = "0x40027C9")]
	private bool _autoLaunched;

	[Cpp2IlInjected.Token(Token = "0x6002FEE")]
	[Cpp2IlInjected.Address(RVA = "0x6CEF70", Offset = "0x6CDF70", VA = "0x1806CEF70")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FEF")]
	[Cpp2IlInjected.Address(RVA = "0x6CEFE0", Offset = "0x6CDFE0", VA = "0x1806CEFE0")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FF0")]
	[Cpp2IlInjected.Address(RVA = "0x6CF170", Offset = "0x6CE170", VA = "0x1806CF170", Slot = "4")]
	protected override void Bootstrap()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FF1")]
	[Cpp2IlInjected.Address(RVA = "0x6CF870", Offset = "0x6CE870", VA = "0x1806CF870")]
	private void OnClientStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FF2")]
	[Cpp2IlInjected.Address(RVA = "0x6CF880", Offset = "0x6CE880", VA = "0x1806CF880")]
	private void OnClientStopped()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FF3")]
	[Cpp2IlInjected.Address(RVA = "0x6CF890", Offset = "0x6CE890", VA = "0x1806CF890")]
	private void OnServerStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FF4")]
	[Cpp2IlInjected.Address(RVA = "0x6CF8A0", Offset = "0x6CE8A0", VA = "0x1806CF8A0")]
	private void OnServerStopped()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FF5")]
	[Cpp2IlInjected.Address(RVA = "0x6CF8B0", Offset = "0x6CE8B0", VA = "0x1806CF8B0")]
	private void OnHostStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FF6")]
	[Cpp2IlInjected.Address(RVA = "0x4907F0", Offset = "0x48F7F0", VA = "0x1804907F0")]
	private void OnHostStopped()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FF7")]
	[Cpp2IlInjected.Address(RVA = "0x6CF910", Offset = "0x6CE910", VA = "0x1806CF910")]
	private void OnLocalClientStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FF8")]
	[Cpp2IlInjected.Address(RVA = "0x6CF920", Offset = "0x6CE920", VA = "0x1806CF920")]
	private void OnLocalClientStopped()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FF9")]
	[Cpp2IlInjected.Address(RVA = "0x6CF930", Offset = "0x6CE930", VA = "0x1806CF930")]
	private void OnNetModelResetBegan()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FFA")]
	[Cpp2IlInjected.Address(RVA = "0x6CFA80", Offset = "0x6CEA80", VA = "0x1806CFA80")]
	private void OnNetModelResetComplete()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FFB")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnServerPreLoad()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FFC")]
	[Cpp2IlInjected.Address(RVA = "0x6CFB60", Offset = "0x6CEB60", VA = "0x1806CFB60")]
	private void BootstrapClient(bool reverse = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FFD")]
	[Cpp2IlInjected.Address(RVA = "0x6D00C0", Offset = "0x6CF0C0", VA = "0x1806D00C0")]
	private void BootstrapLocalClient(bool reverse = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FFE")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void BootstrapServerPreLoad(bool reverse = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FFF")]
	[Cpp2IlInjected.Address(RVA = "0x6D0550", Offset = "0x6CF550", VA = "0x1806D0550")]
	private void BootstrapServer(bool reverse = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003000")]
	[Cpp2IlInjected.Address(RVA = "0x6D0850", Offset = "0x6CF850", VA = "0x1806D0850")]
	private void BootstrapHost(bool reverse = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003001")]
	[Cpp2IlInjected.Address(RVA = "0x6D08B0", Offset = "0x6CF8B0", VA = "0x1806D08B0")]
	[IteratorStateMachine(typeof(_003CDelayClientBoot_003Ed__25))]
	private IEnumerator DelayClientBoot(float seconds)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003002")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public NetworkBootstrapper()
	{
	}
}
