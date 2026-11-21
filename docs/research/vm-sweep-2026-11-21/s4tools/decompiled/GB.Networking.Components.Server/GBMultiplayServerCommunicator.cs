using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using CoreNet.Components;
using Cpp2IlInjected;
using GB.Config;
using GB.Gamemodes;
using GB.Networking.Objects;
using Unity.Services.Matchmaker.Models;
using UnityEngine.SceneManagement;

namespace GB.Networking.Components.Server;

[Cpp2IlInjected.Token(Token = "0x200087F")]
public class GBMultiplayServerCommunicator : NetComponent
{
	[Cpp2IlInjected.Token(Token = "0x2000880")]
	[CompilerGenerated]
	private sealed class _003CCloseGame_003Ed__23 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002A42")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002A43")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.Token(Token = "0x17000536")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60033E4")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000537")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60033E6")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60033E1")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CCloseGame_003Ed__23(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60033E2")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60033E3")]
		[Cpp2IlInjected.Address(RVA = "0x70ECF0", Offset = "0x70DCF0", VA = "0x18070ECF0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60033E5")]
		[Cpp2IlInjected.Address(RVA = "0x70EE80", Offset = "0x70DE80", VA = "0x18070EE80", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x4002A3E")]
	private const string logPrefix = "[GBMultiplayServerCommunicator]";

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002A3F")]
	private ushort maxPlayersDefault;

	[Cpp2IlInjected.Token(Token = "0x17000535")]
	public GBSessionData ActiveSessionData
	{
		[Cpp2IlInjected.Token(Token = "0x60033C9")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DE0", Offset = "0x3D4DE0", VA = "0x1803D5DE0")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60033CA")]
		[Cpp2IlInjected.Address(RVA = "0x385230", Offset = "0x384230", VA = "0x180385230")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x140000A9")]
	public event Action<GBSessionData> OnGBSessionDataReceived
	{
		[Cpp2IlInjected.Token(Token = "0x60033CB")]
		[Cpp2IlInjected.Address(RVA = "0x70C8E0", Offset = "0x70B8E0", VA = "0x18070C8E0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60033CC")]
		[Cpp2IlInjected.Address(RVA = "0x70C9F0", Offset = "0x70B9F0", VA = "0x18070C9F0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60033CD")]
	[Cpp2IlInjected.Address(RVA = "0x70CB00", Offset = "0x70BB00", VA = "0x18070CB00")]
	private new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033CE")]
	[Cpp2IlInjected.Address(RVA = "0x70CCD0", Offset = "0x70BCD0", VA = "0x18070CCD0")]
	private void OnServicesInitialised()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033CF")]
	[Cpp2IlInjected.Address(RVA = "0x70D340", Offset = "0x70C340", VA = "0x18070D340")]
	private void OnServerStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033D0")]
	[Cpp2IlInjected.Address(RVA = "0x70D490", Offset = "0x70C490", VA = "0x18070D490")]
	private void OnServerStopped()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033D1")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033D2")]
	[Cpp2IlInjected.Address(RVA = "0x70D5E0", Offset = "0x70C5E0", VA = "0x18070D5E0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033D3")]
	[Cpp2IlInjected.Address(RVA = "0x70DB00", Offset = "0x70CB00", VA = "0x18070DB00")]
	public void SetGameMode(string gameMode)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033D4")]
	[Cpp2IlInjected.Address(RVA = "0x70DB80", Offset = "0x70CB80", VA = "0x18070DB80")]
	public void SetMaxPlayers(ushort maxPlayers)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033D5")]
	[Cpp2IlInjected.Address(RVA = "0x70DC00", Offset = "0x70CC00", VA = "0x18070DC00")]
	private void OnRotationConfigUpdated(RotationConfig newConfig)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033D6")]
	[Cpp2IlInjected.Address(RVA = "0x70DC80", Offset = "0x70CC80", VA = "0x18070DC80")]
	private void OnGameModeChanged(GameModeEnum gameMode)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033D7")]
	[Cpp2IlInjected.Address(RVA = "0x70DD40", Offset = "0x70CD40", VA = "0x18070DD40")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033D8")]
	[Cpp2IlInjected.Address(RVA = "0x70DE10", Offset = "0x70CE10", VA = "0x18070DE10")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033D9")]
	[Cpp2IlInjected.Address(RVA = "0x70DEB0", Offset = "0x70CEB0", VA = "0x18070DEB0")]
	private void OnMatchmakingResultsReceived(MatchmakingResults matchmakingResults)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033DA")]
	[Cpp2IlInjected.Address(RVA = "0x70E260", Offset = "0x70D260", VA = "0x18070E260")]
	private void OnMatchmakingResultsError()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033DB")]
	[Cpp2IlInjected.Address(RVA = "0x70E390", Offset = "0x70D390", VA = "0x18070E390")]
	[IteratorStateMachine(typeof(_003CCloseGame_003Ed__23))]
	private IEnumerator CloseGame()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60033DC")]
	[Cpp2IlInjected.Address(RVA = "0x70E3E0", Offset = "0x70D3E0", VA = "0x18070E3E0")]
	private void SceneManager_sceneLoaded(Scene newScene, LoadSceneMode loadMode)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033DD")]
	[Cpp2IlInjected.Address(RVA = "0x70E540", Offset = "0x70D540", VA = "0x18070E540")]
	private void PlayerAdded(NetBeast player)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033DE")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void PlayerNothing(NetBeast userInfo)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033DF")]
	[Cpp2IlInjected.Address(RVA = "0x70E930", Offset = "0x70D930", VA = "0x18070E930")]
	private void PlayerLost(NetBeast player)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033E0")]
	[Cpp2IlInjected.Address(RVA = "0x70EC60", Offset = "0x70DC60", VA = "0x18070EC60")]
	public GBMultiplayServerCommunicator()
	{
	}
}
