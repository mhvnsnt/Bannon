using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using Femur;
using GB.Game.Data;
using GB.Networking.Objects;
using GB.Networking.Utils.Spawn;
using UnityEngine;

namespace GB.Game;

[Cpp2IlInjected.Token(Token = "0x2000617")]
public class GameMode_Rumble : GameMode
{
	[Cpp2IlInjected.Token(Token = "0x2000618")]
	private struct PlayerSpawnQueue
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001F93")]
		public int connectionID;

		[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
		[Cpp2IlInjected.Token(Token = "0x4001F94")]
		public int controllerID;

		[Cpp2IlInjected.Token(Token = "0x6002523")]
		[Cpp2IlInjected.Address(RVA = "0x3E16D0", Offset = "0x3E06D0", VA = "0x1803E16D0")]
		public PlayerSpawnQueue(int con, int cont)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000619")]
	private struct BeastSpawnList
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001F95")]
		public int playerID;

		[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
		[Cpp2IlInjected.Token(Token = "0x4001F96")]
		public int type;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4001F97")]
		public int colour;

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001F98")]
		public ushort[] costume;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001F99")]
		public string name;
	}

	[Cpp2IlInjected.Token(Token = "0x200061A")]
	[CompilerGenerated]
	private sealed class _003CSpawnLoop_003Ed__22 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001F9A")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001F9B")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001F9C")]
		public GameMode_Rumble _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001F9D")]
		private int _003CspawnFlipper_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4001F9E")]
		private GBSpawnPoint[] _003CspawnPoints_003E5__3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4001F9F")]
		private int _003CspawnTimeInt_003E5__4;

		[Cpp2IlInjected.Token(Token = "0x170003A9")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002527")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003AA")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002529")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002524")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CSpawnLoop_003Ed__22(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002525")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002526")]
		[Cpp2IlInjected.Address(RVA = "0x5E2BB0", Offset = "0x5E1BB0", VA = "0x1805E2BB0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002528")]
		[Cpp2IlInjected.Address(RVA = "0x5E3010", Offset = "0x5E2010", VA = "0x1805E3010", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200061B")]
	[CompilerGenerated]
	private sealed class _003CSpawnNextBeast_003Ed__23 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001FA0")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001FA1")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001FA2")]
		public GameMode_Rumble _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001FA3")]
		public GBSpawnPoint spawnPoint;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4001FA4")]
		private string _003CnameOverride_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4001FA5")]
		private GameObject _003CspawnedActor_003E5__3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x4001FA6")]
		private Actor _003CnewActor_003E5__4;

		[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
		[Cpp2IlInjected.Token(Token = "0x4001FA7")]
		private NetBeast _003CnetBeastRef_003E5__5;

		[Cpp2IlInjected.Token(Token = "0x170003AB")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600252D")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003AC")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600252F")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600252A")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CSpawnNextBeast_003Ed__23(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600252B")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600252C")]
		[Cpp2IlInjected.Address(RVA = "0x5E3060", Offset = "0x5E2060", VA = "0x1805E3060", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600252E")]
		[Cpp2IlInjected.Address(RVA = "0x5E4560", Offset = "0x5E3560", VA = "0x1805E4560", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200061C")]
	[CompilerGenerated]
	private sealed class _003CPreGameCountdown_003Ed__33 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001FA8")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001FA9")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.Token(Token = "0x170003AD")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002533")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003AE")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002535")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002530")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CPreGameCountdown_003Ed__33(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002531")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002532")]
		[Cpp2IlInjected.Address(RVA = "0x5E45B0", Offset = "0x5E35B0", VA = "0x1805E45B0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002534")]
		[Cpp2IlInjected.Address(RVA = "0x5E4680", Offset = "0x5E3680", VA = "0x1805E4680", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x4001F84")]
	public const int NETMESSAGE_NEXTSPAWN_TIME = 1501;

	[Cpp2IlInjected.Token(Token = "0x4001F85")]
	public const int NETMESSAGE_BEAST_SPAWNED = 1502;

	[Cpp2IlInjected.Token(Token = "0x4001F86")]
	public const int NETMESSAGE_BEAST_TOTALCHANGE = 1503;

	[Cpp2IlInjected.Token(Token = "0x4001F87")]
	public const int NETMESSAGE_BEAST_LOST = 1504;

	[Cpp2IlInjected.Token(Token = "0x4001F88")]
	public const string OVERRIDE_INFO_FILE = "Rumble_Override.txt";

	[Cpp2IlInjected.Token(Token = "0x4001F89")]
	public const string ID = "rumble";

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001F8A")]
	private Coroutine _spawnCoroutine;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001F8B")]
	private List<Actor> _activeActors;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001F8C")]
	private int _nextPlayer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x4001F8D")]
	private float _spawnTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001F8E")]
	private float _spawnTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4001F8F")]
	private int _totalPlayers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001F90")]
	private Queue<PlayerSpawnQueue> _spawnList;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001F91")]
	private List<BeastSpawnList> _spawnOverrideList;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001F92")]
	private RumbleData _rumbleInfomation;

	[Cpp2IlInjected.Token(Token = "0x600250F")]
	[Cpp2IlInjected.Address(RVA = "0x5E15E0", Offset = "0x5E05E0", VA = "0x1805E15E0", Slot = "5")]
	public override string GetID()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002510")]
	[Cpp2IlInjected.Address(RVA = "0x5E1610", Offset = "0x5E0610", VA = "0x1805E1610")]
	public GameMode_Rumble()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002511")]
	[Cpp2IlInjected.Address(RVA = "0x5E17F0", Offset = "0x5E07F0", VA = "0x1805E17F0", Slot = "13")]
	public override void Init()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002512")]
	[Cpp2IlInjected.Address(RVA = "0x5E1B10", Offset = "0x5E0B10", VA = "0x1805E1B10")]
	private void DataOverride()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002513")]
	[Cpp2IlInjected.Address(RVA = "0x5E22F0", Offset = "0x5E12F0", VA = "0x1805E22F0", Slot = "20")]
	public override void Cleanup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002514")]
	[Cpp2IlInjected.Address(RVA = "0x5E2360", Offset = "0x5E1360", VA = "0x1805E2360")]
	[IteratorStateMachine(typeof(_003CSpawnLoop_003Ed__22))]
	private IEnumerator SpawnLoop()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002515")]
	[Cpp2IlInjected.Address(RVA = "0x5E23B0", Offset = "0x5E13B0", VA = "0x1805E23B0")]
	[IteratorStateMachine(typeof(_003CSpawnNextBeast_003Ed__23))]
	private IEnumerator SpawnNextBeast(GBSpawnPoint spawnPoint)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002516")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "10")]
	public override bool UseGameTimer()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002517")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "24")]
	public override void EndRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002518")]
	[Cpp2IlInjected.Address(RVA = "0x5E2410", Offset = "0x5E1410", VA = "0x1805E2410", Slot = "25")]
	public override bool IsRoundOver()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002519")]
	[Cpp2IlInjected.Address(RVA = "0x5E24A0", Offset = "0x5E14A0", VA = "0x1805E24A0", Slot = "26")]
	public override bool IsGameValid()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600251A")]
	[Cpp2IlInjected.Address(RVA = "0x5E24F0", Offset = "0x5E14F0", VA = "0x1805E24F0", Slot = "21")]
	public override void InitRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600251B")]
	[Cpp2IlInjected.Address(RVA = "0x5E2500", Offset = "0x5E1500", VA = "0x1805E2500", Slot = "17")]
	protected override void InitBeast(NetBeast pBeast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600251C")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "19")]
	protected override void InitGang(int gangId)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600251D")]
	[Cpp2IlInjected.Address(RVA = "0x5E2570", Offset = "0x5E1570", VA = "0x1805E2570", Slot = "31")]
	public override void OnBeastDeath(NetBeast beast, Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600251E")]
	[Cpp2IlInjected.Address(RVA = "0x5E2740", Offset = "0x5E1740", VA = "0x1805E2740", Slot = "23")]
	public override void StartRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600251F")]
	[Cpp2IlInjected.Address(RVA = "0x5E28A0", Offset = "0x5E18A0", VA = "0x1805E28A0", Slot = "22")]
	[IteratorStateMachine(typeof(_003CPreGameCountdown_003Ed__33))]
	public override IEnumerator PreGameCountdown()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002520")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "35")]
	protected override bool GameWinnerFilter(NetGang beast)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002521")]
	[Cpp2IlInjected.Address(RVA = "0x5E28F0", Offset = "0x5E18F0", VA = "0x1805E28F0", Slot = "33")]
	public override List<NetGang> GetRoundWinners()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002522")]
	[Cpp2IlInjected.Address(RVA = "0x5E2950", Offset = "0x5E1950", VA = "0x1805E2950", Slot = "12")]
	public override void SendRoundOverMessage(bool mapComplete)
	{
	}
}
