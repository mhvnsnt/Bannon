using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using GB.Networking.Objects;
using GB.Networking.Utils.Spawn;
using UnityEngine;

namespace GB.Game;

[Cpp2IlInjected.Token(Token = "0x200060F")]
public class GameMode_Football : GameMode
{
	[Cpp2IlInjected.Token(Token = "0x2000611")]
	[CompilerGenerated]
	private sealed class _003CRestartPlay_003Ed__28 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001F72")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001F73")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001F74")]
		public bool playdelay;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001F75")]
		public GameMode_Football _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170003A3")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60024DF")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003A4")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60024E1")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60024DC")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CRestartPlay_003Ed__28(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60024DD")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60024DE")]
		[Cpp2IlInjected.Address(RVA = "0x5DEE40", Offset = "0x5DDE40", VA = "0x1805DEE40", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60024E0")]
		[Cpp2IlInjected.Address(RVA = "0x5DEEC0", Offset = "0x5DDEC0", VA = "0x1805DEEC0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000612")]
	[CompilerGenerated]
	private sealed class _003CKickOffCountdown_003Ed__29 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001F76")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001F77")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001F78")]
		public GameMode_Football _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170003A5")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60024E5")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003A6")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60024E7")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60024E2")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CKickOffCountdown_003Ed__29(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60024E3")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60024E4")]
		[Cpp2IlInjected.Address(RVA = "0x5DEF10", Offset = "0x5DDF10", VA = "0x1805DEF10", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60024E6")]
		[Cpp2IlInjected.Address(RVA = "0x5DF3B0", Offset = "0x5DE3B0", VA = "0x1805DF3B0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000613")]
	[CompilerGenerated]
	private sealed class _003COverTimeCountdown_003Ed__30 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001F79")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001F7A")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001F7B")]
		public GameMode_Football _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170003A7")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60024EB")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003A8")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60024ED")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60024E8")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003COverTimeCountdown_003Ed__30(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60024E9")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60024EA")]
		[Cpp2IlInjected.Address(RVA = "0x5DF400", Offset = "0x5DE400", VA = "0x1805DF400", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60024EC")]
		[Cpp2IlInjected.Address(RVA = "0x5DF680", Offset = "0x5DE680", VA = "0x1805DF680", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x4001F64")]
	public const string ID = "football";

	[Cpp2IlInjected.Token(Token = "0x4001F65")]
	private const float RESPAWN_TIMER_BALL = 3f;

	[Cpp2IlInjected.Token(Token = "0x4001F66")]
	private const float RESPAWN_TIMER_DEAD_PLAYER = 2f;

	[Cpp2IlInjected.Token(Token = "0x4001F67")]
	private const float RESTART_OF_PLAY_DELAY = 3f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001F68")]
	private WaitForSeconds playdelayWFS;

	[Cpp2IlInjected.Token(Token = "0x4001F69")]
	private const string footballPrefabPath = "Football/Football";

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001F6A")]
	private Football football;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001F6B")]
	private FootballGoal[] goals;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001F6C")]
	private FootballPopper[] poppers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001F6D")]
	private GBSpawnPoint footballSpawnPoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001F6E")]
	private bool _canScoreGoals;

	[Cpp2IlInjected.FieldOffset(Offset = "0x81")]
	[Cpp2IlInjected.Token(Token = "0x4001F6F")]
	private bool _ballInPlay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x82")]
	[Cpp2IlInjected.Token(Token = "0x4001F70")]
	private bool isOvertime;

	[Cpp2IlInjected.Token(Token = "0x170003A2")]
	public bool BallInPlay
	{
		[Cpp2IlInjected.Token(Token = "0x60024BF")]
		[Cpp2IlInjected.Address(RVA = "0x5DD160", Offset = "0x5DC160", VA = "0x1805DD160")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x60024C0")]
		[Cpp2IlInjected.Address(RVA = "0x5DD170", Offset = "0x5DC170", VA = "0x1805DD170")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60024C1")]
	[Cpp2IlInjected.Address(RVA = "0x5DD180", Offset = "0x5DC180", VA = "0x1805DD180")]
	public GameMode_Football()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024C2")]
	[Cpp2IlInjected.Address(RVA = "0x5DD240", Offset = "0x5DC240", VA = "0x1805DD240", Slot = "5")]
	public override string GetID()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60024C3")]
	[Cpp2IlInjected.Address(RVA = "0x5DD160", Offset = "0x5DC160", VA = "0x1805DD160", Slot = "10")]
	public override bool UseGameTimer()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60024C4")]
	[Cpp2IlInjected.Address(RVA = "0x5D7920", Offset = "0x5D6920", VA = "0x1805D7920", Slot = "17")]
	protected override void InitBeast(NetBeast pBeast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024C5")]
	[Cpp2IlInjected.Address(RVA = "0x5DD270", Offset = "0x5DC270", VA = "0x1805DD270", Slot = "15")]
	public override void SetupGangIDsForOnlineSession(int totalPlayers, bool privateGame)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024C6")]
	[Cpp2IlInjected.Address(RVA = "0x5D7960", Offset = "0x5D6960", VA = "0x1805D7960", Slot = "20")]
	public override void Cleanup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024C7")]
	[Cpp2IlInjected.Address(RVA = "0x5DD310", Offset = "0x5DC310", VA = "0x1805DD310", Slot = "21")]
	public override void InitRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024C8")]
	[Cpp2IlInjected.Address(RVA = "0x5DDE00", Offset = "0x5DCE00", VA = "0x1805DDE00", Slot = "22")]
	public override IEnumerator PreGameCountdown()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60024C9")]
	[Cpp2IlInjected.Address(RVA = "0x5DDE60", Offset = "0x5DCE60", VA = "0x1805DDE60", Slot = "23")]
	public override void StartRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024CA")]
	[Cpp2IlInjected.Address(RVA = "0x5DDE80", Offset = "0x5DCE80", VA = "0x1805DDE80", Slot = "26")]
	public override bool IsGameValid()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60024CB")]
	[Cpp2IlInjected.Address(RVA = "0x5DDEE0", Offset = "0x5DCEE0", VA = "0x1805DDEE0", Slot = "24")]
	public override void EndRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024CC")]
	[Cpp2IlInjected.Address(RVA = "0x5DDEF0", Offset = "0x5DCEF0", VA = "0x1805DDEF0")]
	public void OnGoalScored(int concedingGangID, Football ball)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024CD")]
	[Cpp2IlInjected.Address(RVA = "0x5DE120", Offset = "0x5DD120", VA = "0x1805DE120")]
	[IteratorStateMachine(typeof(_003CRestartPlay_003Ed__28))]
	private IEnumerator RestartPlay(Football ball, bool playdelay)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60024CE")]
	[Cpp2IlInjected.Address(RVA = "0x5DE180", Offset = "0x5DD180", VA = "0x1805DE180")]
	[IteratorStateMachine(typeof(_003CKickOffCountdown_003Ed__29))]
	public IEnumerator KickOffCountdown()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60024CF")]
	[Cpp2IlInjected.Address(RVA = "0x5DE1D0", Offset = "0x5DD1D0", VA = "0x1805DE1D0")]
	[IteratorStateMachine(typeof(_003COverTimeCountdown_003Ed__30))]
	public IEnumerator OverTimeCountdown()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60024D0")]
	[Cpp2IlInjected.Address(RVA = "0x5DE220", Offset = "0x5DD220", VA = "0x1805DE220", Slot = "28")]
	public override void GameModeUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024D1")]
	[Cpp2IlInjected.Address(RVA = "0x5DE400", Offset = "0x5DD400", VA = "0x1805DE400", Slot = "25")]
	public override bool IsRoundOver()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60024D2")]
	[Cpp2IlInjected.Address(RVA = "0x5DE420", Offset = "0x5DD420", VA = "0x1805DE420", Slot = "29")]
	public override bool IsTimerExpired()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60024D3")]
	[Cpp2IlInjected.Address(RVA = "0x5DE4A0", Offset = "0x5DD4A0", VA = "0x1805DE4A0", Slot = "33")]
	public override List<NetGang> GetRoundWinners()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60024D4")]
	[Cpp2IlInjected.Address(RVA = "0x5DE780", Offset = "0x5DD780", VA = "0x1805DE780", Slot = "34")]
	public override List<NetGang> GetGameWinners()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60024D5")]
	[Cpp2IlInjected.Address(RVA = "0x5DE9A0", Offset = "0x5DD9A0", VA = "0x1805DE9A0", Slot = "12")]
	public override void SendRoundOverMessage(bool mapComplete)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024D6")]
	[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "32")]
	public override bool IsGameOver()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60024D7")]
	[Cpp2IlInjected.Address(RVA = "0x5DEBC0", Offset = "0x5DDBC0", VA = "0x1805DEBC0", Slot = "30")]
	public override void HandleScore()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024D8")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "35")]
	protected override bool GameWinnerFilter(NetGang beast)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60024D9")]
	[Cpp2IlInjected.Address(RVA = "0x5DED90", Offset = "0x5DDD90", VA = "0x1805DED90")]
	public void OnPopperTriggered(Football ball)
	{
	}
}
