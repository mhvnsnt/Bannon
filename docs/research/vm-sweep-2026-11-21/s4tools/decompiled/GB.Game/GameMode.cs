using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using CoreNet.Model;
using CoreNet.Utils;
using Costumes;
using Cpp2IlInjected;
using Femur;
using GB.Config;
using GB.Gamemodes;
using GB.Networking.Components.Server;
using GB.Networking.Objects;
using UnityEngine;

namespace GB.Game;

[Cpp2IlInjected.Token(Token = "0x2000607")]
public abstract class GameMode
{
	[Cpp2IlInjected.Token(Token = "0x2000608")]
	public enum SpawnMode
	{
		[Cpp2IlInjected.Token(Token = "0x4001F4A")]
		Random,
		[Cpp2IlInjected.Token(Token = "0x4001F4B")]
		ByGang
	}

	[Cpp2IlInjected.Token(Token = "0x2000609")]
	public enum SpawnPriority
	{
		[Cpp2IlInjected.Token(Token = "0x4001F4D")]
		SpawnSet,
		[Cpp2IlInjected.Token(Token = "0x4001F4E")]
		GangID
	}

	[Cpp2IlInjected.Token(Token = "0x200060A")]
	[CompilerGenerated]
	private sealed class _003CStartupSpawnPlayers_003Ed__33 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001F4F")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001F50")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001F51")]
		public GameMode _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001F52")]
		public List<NetBeast> players;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4001F53")]
		private List<CoreNetSpawnPosition> _003CusedSpawns_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4001F54")]
		private int _003Ci_003E5__3;

		[Cpp2IlInjected.Token(Token = "0x1700039E")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600248E")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700039F")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002490")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600248B")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CStartupSpawnPlayers_003Ed__33(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600248C")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600248D")]
		[Cpp2IlInjected.Address(RVA = "0x5DA370", Offset = "0x5D9370", VA = "0x1805DA370", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600248F")]
		[Cpp2IlInjected.Address(RVA = "0x5DAA60", Offset = "0x5D9A60", VA = "0x1805DAA60", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200060B")]
	[CompilerGenerated]
	private sealed class _003CPreGameCountdown_003Ed__48 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001F55")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001F56")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001F57")]
		public GameMode _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170003A0")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002494")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003A1")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002496")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002491")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CPreGameCountdown_003Ed__48(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002492")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002493")]
		[Cpp2IlInjected.Address(RVA = "0x5DAAB0", Offset = "0x5D9AB0", VA = "0x1805DAAB0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002495")]
		[Cpp2IlInjected.Address(RVA = "0x5DAFB0", Offset = "0x5D9FB0", VA = "0x1805DAFB0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x4001F3B")]
	protected static List<int> activeGangIds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001F3C")]
	protected GameConfig _Config;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001F3D")]
	protected NetModel _Model;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001F3E")]
	protected int _NextGangId;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4001F3F")]
	protected float timer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001F40")]
	protected int timerTrigger;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4001F41")]
	protected int lastSentTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001F42")]
	protected bool alwaysShowTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x31")]
	[Cpp2IlInjected.Token(Token = "0x4001F43")]
	protected bool isInitialised;

	[Cpp2IlInjected.FieldOffset(Offset = "0x32")]
	[Cpp2IlInjected.Token(Token = "0x4001F44")]
	public bool localSingleGang;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001F45")]
	protected ColorDatabase colorDatabase;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001F46")]
	protected WaitForSeconds singleSecondWFS;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001F47")]
	private GBServerSpawnManager _spawnManager;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001F48")]
	protected GameModeEnum _modeType;

	[Cpp2IlInjected.Token(Token = "0x17000398")]
	public GBServerSpawnManager SpawnManager
	{
		[Cpp2IlInjected.Token(Token = "0x6002460")]
		[Cpp2IlInjected.Address(RVA = "0x5D5E30", Offset = "0x5D4E30", VA = "0x1805D5E30")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000399")]
	public bool IsInitialised
	{
		[Cpp2IlInjected.Token(Token = "0x6002461")]
		[Cpp2IlInjected.Address(RVA = "0x5D5F50", Offset = "0x5D4F50", VA = "0x1805D5F50")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700039A")]
	public virtual bool ReloadBetweenRounds
	{
		[Cpp2IlInjected.Token(Token = "0x6002462")]
		[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "4")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700039B")]
	public GameModeEnum ModeType
	{
		[Cpp2IlInjected.Token(Token = "0x6002463")]
		[Cpp2IlInjected.Address(RVA = "0x566F50", Offset = "0x565F50", VA = "0x180566F50")]
		get
		{
			return default(GameModeEnum);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700039C")]
	public virtual SpawnMode SpawnMethod
	{
		[Cpp2IlInjected.Token(Token = "0x6002465")]
		[Cpp2IlInjected.Address(RVA = "0x5278B0", Offset = "0x5268B0", VA = "0x1805278B0", Slot = "6")]
		get
		{
			return default(SpawnMode);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700039D")]
	public virtual SpawnPriority SpawnPointPriority
	{
		[Cpp2IlInjected.Token(Token = "0x6002466")]
		[Cpp2IlInjected.Address(RVA = "0x5278B0", Offset = "0x5268B0", VA = "0x1805278B0", Slot = "7")]
		get
		{
			return default(SpawnPriority);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000071")]
	public static event Action<NetBeast, Actor> OnBeastSpawned
	{
		[Cpp2IlInjected.Token(Token = "0x600245E")]
		[Cpp2IlInjected.Address(RVA = "0x5D5B70", Offset = "0x5D4B70", VA = "0x1805D5B70")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600245F")]
		[Cpp2IlInjected.Address(RVA = "0x5D5CD0", Offset = "0x5D4CD0", VA = "0x1805D5CD0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600245D")]
	[Cpp2IlInjected.Address(RVA = "0x5D5AF0", Offset = "0x5D4AF0", VA = "0x1805D5AF0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002464")]
	[Cpp2IlInjected.Address(Slot = "5")]
	public abstract string GetID();

	[Cpp2IlInjected.Token(Token = "0x6002467")]
	[Cpp2IlInjected.Address(RVA = "0x5D5F60", Offset = "0x5D4F60", VA = "0x1805D5F60", Slot = "8")]
	[IteratorStateMachine(typeof(_003CStartupSpawnPlayers_003Ed__33))]
	public virtual IEnumerator StartupSpawnPlayers(List<NetBeast> players)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002468")]
	[Cpp2IlInjected.Address(RVA = "0x5D5FC0", Offset = "0x5D4FC0", VA = "0x1805D5FC0", Slot = "9")]
	public virtual SpawnParams SetupGameModeSpawnParams(NetBeast netBeast)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002469")]
	[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "10")]
	public virtual bool UseGameTimer()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600246A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "11")]
	public virtual void SendRoundBeginMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600246B")]
	[Cpp2IlInjected.Address(RVA = "0x5D6100", Offset = "0x5D5100", VA = "0x1805D6100", Slot = "12")]
	public virtual void SendRoundOverMessage(bool mapComplete)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600246C")]
	[Cpp2IlInjected.Address(RVA = "0x5D6770", Offset = "0x5D5770", VA = "0x1805D6770")]
	public void Setup(NetModel model, GameConfig config)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600246D")]
	[Cpp2IlInjected.Address(RVA = "0x5D6780", Offset = "0x5D5780", VA = "0x1805D6780", Slot = "13")]
	public virtual void Init()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600246E")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "14")]
	public virtual void ApplyPublicRotationModifiers(RotationConfig config)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600246F")]
	[Cpp2IlInjected.Address(RVA = "0x5D74E0", Offset = "0x5D64E0", VA = "0x1805D74E0", Slot = "15")]
	public virtual void SetupGangIDsForOnlineSession(int totalPlayers, bool privateGame)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002470")]
	[Cpp2IlInjected.Address(RVA = "0x5D78A0", Offset = "0x5D68A0", VA = "0x1805D78A0", Slot = "16")]
	public virtual void SetupNewBeast(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002471")]
	[Cpp2IlInjected.Address(RVA = "0x5D7920", Offset = "0x5D6920", VA = "0x1805D7920", Slot = "17")]
	protected virtual void InitBeast(NetBeast pBeast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002472")]
	[Cpp2IlInjected.Address(RVA = "0x5D7920", Offset = "0x5D6920", VA = "0x1805D7920", Slot = "18")]
	public virtual void JIPInitBeast(NetBeast pBeast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002473")]
	[Cpp2IlInjected.Address(RVA = "0x5D7950", Offset = "0x5D6950", VA = "0x1805D7950", Slot = "19")]
	protected virtual void InitGang(int gangId)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002474")]
	[Cpp2IlInjected.Address(RVA = "0x5D7960", Offset = "0x5D6960", VA = "0x1805D7960", Slot = "20")]
	public virtual void Cleanup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002475")]
	[Cpp2IlInjected.Address(RVA = "0x5D7970", Offset = "0x5D6970", VA = "0x1805D7970", Slot = "21")]
	public virtual void InitRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002476")]
	[Cpp2IlInjected.Address(RVA = "0x5D7A20", Offset = "0x5D6A20", VA = "0x1805D7A20", Slot = "22")]
	[IteratorStateMachine(typeof(_003CPreGameCountdown_003Ed__48))]
	public virtual IEnumerator PreGameCountdown()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002477")]
	[Cpp2IlInjected.Address(RVA = "0x5D7A70", Offset = "0x5D6A70", VA = "0x1805D7A70", Slot = "23")]
	public virtual void StartRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002478")]
	[Cpp2IlInjected.Address(Slot = "24")]
	public abstract void EndRound();

	[Cpp2IlInjected.Token(Token = "0x6002479")]
	[Cpp2IlInjected.Address(Slot = "25")]
	public abstract bool IsRoundOver();

	[Cpp2IlInjected.Token(Token = "0x600247A")]
	[Cpp2IlInjected.Address(Slot = "26")]
	public abstract bool IsGameValid();

	[Cpp2IlInjected.Token(Token = "0x600247B")]
	[Cpp2IlInjected.Address(RVA = "0x5D7A80", Offset = "0x5D6A80", VA = "0x1805D7A80", Slot = "27")]
	public virtual void SetupTimer(float gameTimeAllowed, int lowTimerTrigger = 30)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600247C")]
	[Cpp2IlInjected.Address(RVA = "0x5D7A90", Offset = "0x5D6A90", VA = "0x1805D7A90", Slot = "28")]
	public virtual void GameModeUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600247D")]
	[Cpp2IlInjected.Address(RVA = "0x5D7BC0", Offset = "0x5D6BC0", VA = "0x1805D7BC0", Slot = "29")]
	public virtual bool IsTimerExpired()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600247E")]
	[Cpp2IlInjected.Address(RVA = "0x5D7C00", Offset = "0x5D6C00", VA = "0x1805D7C00", Slot = "30")]
	public virtual void HandleScore()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600247F")]
	[Cpp2IlInjected.Address(RVA = "0x5D7E00", Offset = "0x5D6E00", VA = "0x1805D7E00", Slot = "31")]
	public virtual void OnBeastDeath(NetBeast beast, Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002480")]
	[Cpp2IlInjected.Address(RVA = "0x5D7ED0", Offset = "0x5D6ED0", VA = "0x1805D7ED0", Slot = "32")]
	public virtual bool IsGameOver()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002481")]
	[Cpp2IlInjected.Address(Slot = "33")]
	public abstract List<NetGang> GetRoundWinners();

	[Cpp2IlInjected.Token(Token = "0x6002482")]
	[Cpp2IlInjected.Address(RVA = "0x5D7F30", Offset = "0x5D6F30", VA = "0x1805D7F30", Slot = "34")]
	public virtual List<NetGang> GetGameWinners()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002483")]
	[Cpp2IlInjected.Address(Slot = "35")]
	protected abstract bool GameWinnerFilter(NetGang beast);

	[Cpp2IlInjected.Token(Token = "0x6002484")]
	[Cpp2IlInjected.Address(RVA = "0x5D8000", Offset = "0x5D7000", VA = "0x1805D8000")]
	protected static int[] RemainingGangsAlive()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002485")]
	[Cpp2IlInjected.Address(RVA = "0x5D8190", Offset = "0x5D7190", VA = "0x1805D8190")]
	protected static int GetNumRemainingGangsAlive()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002486")]
	[Cpp2IlInjected.Address(RVA = "0x5D8380", Offset = "0x5D7380", VA = "0x1805D8380")]
	protected void OneTeamPrevention(int teams)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002487")]
	[Cpp2IlInjected.Address(RVA = "0x5D8560", Offset = "0x5D7560", VA = "0x1805D8560")]
	protected void SetBalancedTeams(int totalTeams)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002488")]
	[Cpp2IlInjected.Address(RVA = "0x5DA1B0", Offset = "0x5D91B0", VA = "0x1805DA1B0", Slot = "36")]
	public virtual void BeastSpawned(NetBeast beast, Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002489")]
	[Cpp2IlInjected.Address(RVA = "0x5DA250", Offset = "0x5D9250", VA = "0x1805DA250")]
	protected GameMode()
	{
	}
}
