using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using CoreNet.Components.Server;
using CoreNet.Objects;
using Cpp2IlInjected;
using Femur;
using GB.Config;
using GB.Gamemodes;
using GB.Networking;
using GB.Networking.Components.Server;
using GB.Networking.Delegates;
using GB.Networking.Objects;
using UnityEngine;
using UnityEngine.Networking;
using UnityEngine.SceneManagement;

namespace GB.Game;

[Cpp2IlInjected.Token(Token = "0x20005FA")]
public class GameManagerNew : NetServerGameManager
{
	[Cpp2IlInjected.Token(Token = "0x20005FB")]
	public enum GameType
	{
		[Cpp2IlInjected.Token(Token = "0x4001F16")]
		Local,
		[Cpp2IlInjected.Token(Token = "0x4001F17")]
		LocalServer,
		[Cpp2IlInjected.Token(Token = "0x4001F18")]
		PHosted,
		[Cpp2IlInjected.Token(Token = "0x4001F19")]
		Matchmaker
	}

	[Cpp2IlInjected.Token(Token = "0x20005FC")]
	[Flags]
	public enum GameState
	{
		[Cpp2IlInjected.Token(Token = "0x4001F1B")]
		Inactive = 0,
		[Cpp2IlInjected.Token(Token = "0x4001F1C")]
		ServerChangingScene = 1,
		[Cpp2IlInjected.Token(Token = "0x4001F1D")]
		WaitingForClientsToLoad = 2,
		[Cpp2IlInjected.Token(Token = "0x4001F1E")]
		GameSetup = 4,
		[Cpp2IlInjected.Token(Token = "0x4001F1F")]
		PreStartCountdown = 8,
		[Cpp2IlInjected.Token(Token = "0x4001F20")]
		Active = 0x10,
		[Cpp2IlInjected.Token(Token = "0x4001F21")]
		PostGame = 0x20,
		[Cpp2IlInjected.Token(Token = "0x4001F22")]
		DisplayingScores = 0x40,
		[Cpp2IlInjected.Token(Token = "0x4001F23")]
		GameEnded = 0x80
	}

	[Cpp2IlInjected.Token(Token = "0x20005FD")]
	public class VolatileSPData
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001F24")]
		public bool initialised;

		[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
		[Cpp2IlInjected.Token(Token = "0x4001F25")]
		public int numSpawnedInSet1;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001F26")]
		public int numSpawnedInSet2;

		[Cpp2IlInjected.Token(Token = "0x600242E")]
		[Cpp2IlInjected.Address(RVA = "0x5D4CF0", Offset = "0x5D3CF0", VA = "0x1805D4CF0")]
		public void Reset()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600242F")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public VolatileSPData()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20005FE")]
	public delegate void RotationConfigChanged(RotationConfig rotationConfig);

	[Cpp2IlInjected.Token(Token = "0x20005FF")]
	private class Timer
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001F27")]
		public bool Active;

		[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
		[Cpp2IlInjected.Token(Token = "0x4001F28")]
		private float _timer;

		[Cpp2IlInjected.Token(Token = "0x1700038B")]
		public bool Done
		{
			[Cpp2IlInjected.Token(Token = "0x6002434")]
			[Cpp2IlInjected.Address(RVA = "0x5D4D00", Offset = "0x5D3D00", VA = "0x1805D4D00")]
			get
			{
				return default(bool);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002435")]
		[Cpp2IlInjected.Address(RVA = "0x5D4D10", Offset = "0x5D3D10", VA = "0x1805D4D10")]
		public void Start(float value)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002436")]
		[Cpp2IlInjected.Address(RVA = "0x5D4D20", Offset = "0x5D3D20", VA = "0x1805D4D20")]
		public bool Update()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002437")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public Timer()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000600")]
	public class LocalWirelessConfig
	{
		[Cpp2IlInjected.Token(Token = "0x1700038C")]
		public int TotalPlayers
		{
			[Cpp2IlInjected.Token(Token = "0x6002438")]
			[Cpp2IlInjected.Address(RVA = "0x3DE4C0", Offset = "0x3DD4C0", VA = "0x1803DE4C0")]
			[CompilerGenerated]
			get
			{
				return default(int);
			}
			[Cpp2IlInjected.Token(Token = "0x6002439")]
			[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
			[CompilerGenerated]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700038D")]
		public bool PrivateGame
		{
			[Cpp2IlInjected.Token(Token = "0x600243A")]
			[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0")]
			get
			{
				return default(bool);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600243B")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public LocalWirelessConfig()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000601")]
	[CompilerGenerated]
	private sealed class _003CEndRoundOrGame_003Ed__88 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001F2A")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001F2B")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001F2C")]
		public GameManagerNew _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x1700038E")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600243F")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700038F")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002441")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600243C")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CEndRoundOrGame_003Ed__88(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600243D")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600243E")]
		[Cpp2IlInjected.Address(RVA = "0x5D4DC0", Offset = "0x5D3DC0", VA = "0x1805D4DC0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002440")]
		[Cpp2IlInjected.Address(RVA = "0x5D5200", Offset = "0x5D4200", VA = "0x1805D5200", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000602")]
	[CompilerGenerated]
	private sealed class _003CCloseLocalServer_003Ed__91 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001F2D")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001F2E")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001F2F")]
		public GameManagerNew _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000390")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002445")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000391")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002447")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002442")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CCloseLocalServer_003Ed__91(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002443")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002444")]
		[Cpp2IlInjected.Address(RVA = "0x5D5250", Offset = "0x5D4250", VA = "0x1805D5250", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002446")]
		[Cpp2IlInjected.Address(RVA = "0x5D5470", Offset = "0x5D4470", VA = "0x1805D5470", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000603")]
	[CompilerGenerated]
	private sealed class _003CCloseGame_003Ed__92 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001F30")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001F31")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.Token(Token = "0x17000392")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600244B")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000393")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600244D")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002448")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CCloseGame_003Ed__92(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002449")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600244A")]
		[Cpp2IlInjected.Address(RVA = "0x5D54C0", Offset = "0x5D44C0", VA = "0x1805D54C0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600244C")]
		[Cpp2IlInjected.Address(RVA = "0x5D5650", Offset = "0x5D4650", VA = "0x1805D5650", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000605")]
	[CompilerGenerated]
	private sealed class _003CSpawnRoutine_003Ed__98 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001F34")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001F35")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001F36")]
		public GameManagerNew _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000394")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002454")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000395")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002456")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002451")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CSpawnRoutine_003Ed__98(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002452")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002453")]
		[Cpp2IlInjected.Address(RVA = "0x5D5730", Offset = "0x5D4730", VA = "0x1805D5730", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002455")]
		[Cpp2IlInjected.Address(RVA = "0x5D5980", Offset = "0x5D4980", VA = "0x1805D5980", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000606")]
	[CompilerGenerated]
	private sealed class _003CPreStartCountdown_003Ed__100 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001F37")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001F38")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001F39")]
		public GameManagerNew _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000396")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600245A")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000397")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600245C")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002457")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CPreStartCountdown_003Ed__100(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002458")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002459")]
		[Cpp2IlInjected.Address(RVA = "0x5D59D0", Offset = "0x5D49D0", VA = "0x1805D59D0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600245B")]
		[Cpp2IlInjected.Address(RVA = "0x5D5AA0", Offset = "0x5D4AA0", VA = "0x1805D5AA0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x4001EF3")]
	private static GameManagerNew instance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001EF4")]
	private GameState internalCurrentState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001EF5")]
	private VolatileSPData volSPData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001EFA")]
	private GameConfig activeConfigIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001EFB")]
	private int _nextConfigIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4001EFC")]
	private int tempMinRequiredPlayers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001EFD")]
	private bool authPassed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x49")]
	[Cpp2IlInjected.Token(Token = "0x4001EFE")]
	private bool gameManagerSetup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4A")]
	[Cpp2IlInjected.Token(Token = "0x4001EFF")]
	private bool allPlayersLoaded;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001F00")]
	private Timer joinTimer;

	[Cpp2IlInjected.Token(Token = "0x4001F01")]
	private const float kJoinTimeout = 60f;

	[Cpp2IlInjected.Token(Token = "0x4001F02")]
	private const float kWirelessJoinTimeout = 120f;

	[Cpp2IlInjected.Token(Token = "0x4001F03")]
	private const float kJoinAfterKickTimeout = 10f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001F04")]
	private GameType internalGameType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001F05")]
	private GameModeSetupConfiguration tracker;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001F06")]
	private LocalWirelessConfig localWirelessData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001F07")]
	private WaitForSeconds halfSecondWFS;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001F08")]
	private WaitForSeconds singleSecondWFS;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001F09")]
	private WaitForSeconds winnerZoomWFS;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001F0A")]
	private WaitForSeconds endOfRoundWFS;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4001F0B")]
	private WaitForSeconds winnerCelebrationWFS;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4001F0C")]
	private WaitForSeconds loadscreenWFS;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4001F0D")]
	private Coroutine _spawnCoroutine;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4001F0E")]
	private Coroutine _endGameCoroutine;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x4001F0F")]
	private GBMultiplayServerCommunicator serverCommunicator;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4001F10")]
	private RotationConfig internalRotationConfig;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4001F12")]
	private GameMode internalActiveGameMode;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4001F13")]
	private bool hasTriggeredFirstKick;

	[Cpp2IlInjected.FieldOffset(Offset = "0xCC")]
	[Cpp2IlInjected.Token(Token = "0x4001F14")]
	private Vector3 confettiOffset;

	[Cpp2IlInjected.Token(Token = "0x17000384")]
	public static GameManagerNew Instance
	{
		[Cpp2IlInjected.Token(Token = "0x60023EF")]
		[Cpp2IlInjected.Address(RVA = "0x5CD940", Offset = "0x5CC940", VA = "0x1805CD940")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000385")]
	public GameState CurrentState
	{
		[Cpp2IlInjected.Token(Token = "0x60023F0")]
		[Cpp2IlInjected.Address(RVA = "0x529950", Offset = "0x528950", VA = "0x180529950")]
		get
		{
			return default(GameState);
		}
		[Cpp2IlInjected.Token(Token = "0x60023F1")]
		[Cpp2IlInjected.Address(RVA = "0x5CD980", Offset = "0x5CC980", VA = "0x1805CD980")]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000386")]
	protected int NextConfigIndex
	{
		[Cpp2IlInjected.Token(Token = "0x60023FB")]
		[Cpp2IlInjected.Address(RVA = "0x4BC950", Offset = "0x4BB950", VA = "0x1804BC950")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x60023FC")]
		[Cpp2IlInjected.Address(RVA = "0x5CE0D0", Offset = "0x5CD0D0", VA = "0x1805CE0D0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000387")]
	public GameType CurrentGameType
	{
		[Cpp2IlInjected.Token(Token = "0x60023FD")]
		[Cpp2IlInjected.Address(RVA = "0x56D870", Offset = "0x56C870", VA = "0x18056D870")]
		get
		{
			return default(GameType);
		}
		[Cpp2IlInjected.Token(Token = "0x60023FE")]
		[Cpp2IlInjected.Address(RVA = "0x5CE160", Offset = "0x5CD160", VA = "0x1805CE160")]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000388")]
	public RotationConfig RotationConfig
	{
		[Cpp2IlInjected.Token(Token = "0x60023FF")]
		[Cpp2IlInjected.Address(RVA = "0x5CE220", Offset = "0x5CD220", VA = "0x1805CE220")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6002400")]
		[Cpp2IlInjected.Address(RVA = "0x5CE230", Offset = "0x5CD230", VA = "0x1805CE230")]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000389")]
	public GameConfig CurrentGameConfig
	{
		[Cpp2IlInjected.Token(Token = "0x6002401")]
		[Cpp2IlInjected.Address(RVA = "0x5CE3E0", Offset = "0x5CD3E0", VA = "0x1805CE3E0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700038A")]
	public GameMode ActiveGameMode
	{
		[Cpp2IlInjected.Token(Token = "0x6002405")]
		[Cpp2IlInjected.Address(RVA = "0x50AF70", Offset = "0x509F70", VA = "0x18050AF70")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6002406")]
		[Cpp2IlInjected.Address(RVA = "0x5CE6E0", Offset = "0x5CD6E0", VA = "0x1805CE6E0")]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400006C")]
	public static event Handler OnGameManagerCreated
	{
		[Cpp2IlInjected.Token(Token = "0x60023F2")]
		[Cpp2IlInjected.Address(RVA = "0x5CDAB0", Offset = "0x5CCAB0", VA = "0x1805CDAB0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60023F3")]
		[Cpp2IlInjected.Address(RVA = "0x5CDB60", Offset = "0x5CCB60", VA = "0x1805CDB60")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400006D")]
	public static event Handler OnRoundStart
	{
		[Cpp2IlInjected.Token(Token = "0x60023F4")]
		[Cpp2IlInjected.Address(RVA = "0x5CDC10", Offset = "0x5CCC10", VA = "0x1805CDC10")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60023F5")]
		[Cpp2IlInjected.Address(RVA = "0x5CDCC0", Offset = "0x5CCCC0", VA = "0x1805CDCC0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400006E")]
	public static event Handler OnRoundEnd
	{
		[Cpp2IlInjected.Token(Token = "0x60023F6")]
		[Cpp2IlInjected.Address(RVA = "0x5CDD70", Offset = "0x5CCD70", VA = "0x1805CDD70")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60023F7")]
		[Cpp2IlInjected.Address(RVA = "0x5CDE20", Offset = "0x5CCE20", VA = "0x1805CDE20")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400006F")]
	public static event RotationConfigChanged OnRotationConfigChanged
	{
		[Cpp2IlInjected.Token(Token = "0x60023F9")]
		[Cpp2IlInjected.Address(RVA = "0x5CDF70", Offset = "0x5CCF70", VA = "0x1805CDF70")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60023FA")]
		[Cpp2IlInjected.Address(RVA = "0x5CE020", Offset = "0x5CD020", VA = "0x1805CE020")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000070")]
	public static event Action<GameModeEnum> OnGameModeChanged
	{
		[Cpp2IlInjected.Token(Token = "0x6002403")]
		[Cpp2IlInjected.Address(RVA = "0x5CE460", Offset = "0x5CD460", VA = "0x1805CE460")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002404")]
		[Cpp2IlInjected.Address(RVA = "0x5CE5A0", Offset = "0x5CD5A0", VA = "0x1805CE5A0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60023F8")]
	[Cpp2IlInjected.Address(RVA = "0x5CDED0", Offset = "0x5CCED0", VA = "0x1805CDED0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002402")]
	[Cpp2IlInjected.Address(RVA = "0x5CE400", Offset = "0x5CD400", VA = "0x1805CE400")]
	public static void FlushEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002407")]
	[Cpp2IlInjected.Address(RVA = "0x5CE6F0", Offset = "0x5CD6F0", VA = "0x1805CE6F0")]
	private new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002408")]
	[Cpp2IlInjected.Address(RVA = "0x5CF040", Offset = "0x5CE040", VA = "0x1805CF040")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002409")]
	[Cpp2IlInjected.Address(RVA = "0x5CF0A0", Offset = "0x5CE0A0", VA = "0x1805CF0A0")]
	private new void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600240A")]
	[Cpp2IlInjected.Address(RVA = "0x5CF860", Offset = "0x5CE860", VA = "0x1805CF860")]
	private void OnGbSessionDataReceived(GBSessionData sessionData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600240B")]
	[Cpp2IlInjected.Address(RVA = "0x5CFF40", Offset = "0x5CEF40", VA = "0x1805CFF40")]
	public void SetGameType(GameType gameType)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600240C")]
	[Cpp2IlInjected.Address(RVA = "0x5CFF50", Offset = "0x5CEF50", VA = "0x1805CFF50")]
	public void SetWirelessData(LocalWirelessConfig data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600240D")]
	[Cpp2IlInjected.Address(RVA = "0x5D0070", Offset = "0x5CF070", VA = "0x1805D0070")]
	public void ChangeRotationConfig(RotationConfig config, int startLevelIndex = 0)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600240E")]
	[Cpp2IlInjected.Address(RVA = "0x5D01F0", Offset = "0x5CF1F0", VA = "0x1805D01F0")]
	public void ChangeRotationConfig(RotationConfig config, string startingLevel)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600240F")]
	[Cpp2IlInjected.Address(RVA = "0x5D0470", Offset = "0x5CF470", VA = "0x1805D0470")]
	public void PrepLoadingForNextLevel(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002410")]
	[Cpp2IlInjected.Address(RVA = "0x5D0650", Offset = "0x5CF650", VA = "0x1805D0650")]
	public void StartGame()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002411")]
	[Cpp2IlInjected.Address(RVA = "0x5D0A50", Offset = "0x5CFA50", VA = "0x1805D0A50")]
	private void SetupGameMode(GameModeEnum gameModeType)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002412")]
	[Cpp2IlInjected.Address(RVA = "0x5D12A0", Offset = "0x5D02A0", VA = "0x1805D12A0")]
	private IEnumerator InitGameModeAndPreStart()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002413")]
	[Cpp2IlInjected.Address(RVA = "0x5D1320", Offset = "0x5D0320", VA = "0x1805D1320")]
	private void StartRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002414")]
	[Cpp2IlInjected.Address(RVA = "0x5D13C0", Offset = "0x5D03C0", VA = "0x1805D13C0")]
	public void OnRestart()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002415")]
	[Cpp2IlInjected.Address(RVA = "0x5D14E0", Offset = "0x5D04E0", VA = "0x1805D14E0")]
	private void OnActorStateChanged(Actor actor, int connectionId, Actor.ActorState state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002416")]
	[Cpp2IlInjected.Address(RVA = "0x5D1830", Offset = "0x5D0830", VA = "0x1805D1830")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002417")]
	[Cpp2IlInjected.Address(RVA = "0x5D1CC0", Offset = "0x5D0CC0", VA = "0x1805D1CC0")]
	private void ForceStartCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002418")]
	[Cpp2IlInjected.Address(RVA = "0x5D1EB0", Offset = "0x5D0EB0", VA = "0x1805D1EB0")]
	private void StartPostGame()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002419")]
	[Cpp2IlInjected.Address(RVA = "0x5D1F20", Offset = "0x5D0F20", VA = "0x1805D1F20")]
	[IteratorStateMachine(typeof(_003CEndRoundOrGame_003Ed__88))]
	private IEnumerator EndRoundOrGame()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600241A")]
	[Cpp2IlInjected.Address(RVA = "0x5D1F70", Offset = "0x5D0F70", VA = "0x1805D1F70")]
	private void EndGameSession(string disconnectMessage)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600241B")]
	[Cpp2IlInjected.Address(RVA = "0x5D1FB0", Offset = "0x5D0FB0", VA = "0x1805D1FB0")]
	private void Shutdown(string disconnectMessage)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600241C")]
	[Cpp2IlInjected.Address(RVA = "0x5D2220", Offset = "0x5D1220", VA = "0x1805D2220")]
	[IteratorStateMachine(typeof(_003CCloseLocalServer_003Ed__91))]
	private IEnumerator CloseLocalServer()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600241D")]
	[Cpp2IlInjected.Address(RVA = "0x5D2270", Offset = "0x5D1270", VA = "0x1805D2270")]
	[IteratorStateMachine(typeof(_003CCloseGame_003Ed__92))]
	private IEnumerator CloseGame()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600241E")]
	[Cpp2IlInjected.Address(RVA = "0x5D22C0", Offset = "0x5D12C0", VA = "0x1805D22C0")]
	private bool GetRotationComplete()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600241F")]
	[Cpp2IlInjected.Address(RVA = "0x5D2480", Offset = "0x5D1480", VA = "0x1805D2480")]
	public bool CheckComplete()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002420")]
	[Cpp2IlInjected.Address(RVA = "0x5D2520", Offset = "0x5D1520", VA = "0x1805D2520", Slot = "7")]
	public override void Cycle()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002421")]
	[Cpp2IlInjected.Address(RVA = "0x5D25B0", Offset = "0x5D15B0", VA = "0x1805D25B0", Slot = "8")]
	protected override void OnAllClientsLoaded()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002422")]
	[Cpp2IlInjected.Address(RVA = "0x5D26B0", Offset = "0x5D16B0", VA = "0x1805D26B0")]
	protected void OnClientSceneLoaded(NetworkConnection conn, NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002423")]
	[Cpp2IlInjected.Address(RVA = "0x5D2740", Offset = "0x5D1740", VA = "0x1805D2740")]
	[IteratorStateMachine(typeof(_003CSpawnRoutine_003Ed__98))]
	private IEnumerator SpawnRoutine()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002424")]
	[Cpp2IlInjected.Address(RVA = "0x5D2790", Offset = "0x5D1790", VA = "0x1805D2790")]
	private bool CheckAndStartGame(bool bypassMMPlayerCheck, bool kickSlowLoaders)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002425")]
	[Cpp2IlInjected.Address(RVA = "0x5D31C0", Offset = "0x5D21C0", VA = "0x1805D31C0")]
	[IteratorStateMachine(typeof(_003CPreStartCountdown_003Ed__100))]
	private IEnumerator PreStartCountdown()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002426")]
	[Cpp2IlInjected.Address(RVA = "0x5D3210", Offset = "0x5D2210", VA = "0x1805D3210")]
	private void ChangeSceneInternal(string sceneName)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002427")]
	[Cpp2IlInjected.Address(RVA = "0x5D33E0", Offset = "0x5D23E0", VA = "0x1805D33E0")]
	private void OnActiveSceneChanged(Scene prevScene, Scene newScene)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002428")]
	[Cpp2IlInjected.Address(RVA = "0x5D33F0", Offset = "0x5D23F0", VA = "0x1805D33F0")]
	private bool MatchmakingPlayersConnected()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002429")]
	[Cpp2IlInjected.Address(RVA = "0x5D3AC0", Offset = "0x5D2AC0", VA = "0x1805D3AC0")]
	private void SpawnWinnerConfetti()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600242A")]
	[Cpp2IlInjected.Address(RVA = "0x5D49E0", Offset = "0x5D39E0", VA = "0x1805D49E0")]
	private void OnNetDataStartCheck(NetConnectionAssociation item)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600242B")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnNetDataBlank(NetConnectionAssociation item)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600242C")]
	[Cpp2IlInjected.Address(RVA = "0x5D4A00", Offset = "0x5D3A00", VA = "0x1805D4A00")]
	private void OnNetBeastRemoved(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600242D")]
	[Cpp2IlInjected.Address(RVA = "0x5D4B40", Offset = "0x5D3B40", VA = "0x1805D4B40")]
	public GameManagerNew()
	{
	}
}
