using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using CoreNet.Utils;
using Cpp2IlInjected;
using Femur;
using GB.Game.Data;
using GB.Networking.Objects;
using UnityEngine;

namespace GB.Game;

[Cpp2IlInjected.Token(Token = "0x200061E")]
public class GameMode_Waves : GameMode
{
	[Cpp2IlInjected.Token(Token = "0x200061F")]
	private struct AIBeastData
	{
		[Cpp2IlInjected.Token(Token = "0x170003B0")]
		public GameObject Object
		{
			[Cpp2IlInjected.Token(Token = "0x600255F")]
			[Cpp2IlInjected.Address(RVA = "0x5E86F0", Offset = "0x5E76F0", VA = "0x1805E86F0")]
			[CompilerGenerated]
			readonly get
			{
				return null;
			}
			[Cpp2IlInjected.Token(Token = "0x6002560")]
			[Cpp2IlInjected.Address(RVA = "0x5B55D0", Offset = "0x5B45D0", VA = "0x1805B55D0")]
			[CompilerGenerated]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003B1")]
		public NetBeast netBeastRef
		{
			[Cpp2IlInjected.Token(Token = "0x6002561")]
			[Cpp2IlInjected.Address(RVA = "0x5E8700", Offset = "0x5E7700", VA = "0x1805E8700")]
			[CompilerGenerated]
			readonly get
			{
				return null;
			}
			[Cpp2IlInjected.Token(Token = "0x6002562")]
			[Cpp2IlInjected.Address(RVA = "0x5E8710", Offset = "0x5E7710", VA = "0x1805E8710")]
			[CompilerGenerated]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003B2")]
		public Actor AIBeast
		{
			[Cpp2IlInjected.Token(Token = "0x6002563")]
			[Cpp2IlInjected.Address(RVA = "0x3B51D0", Offset = "0x3B41D0", VA = "0x1803B51D0")]
			[CompilerGenerated]
			readonly get
			{
				return null;
			}
			[Cpp2IlInjected.Token(Token = "0x6002564")]
			[Cpp2IlInjected.Address(RVA = "0x385220", Offset = "0x384220", VA = "0x180385220")]
			[CompilerGenerated]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003B3")]
		public int Gang
		{
			[Cpp2IlInjected.Token(Token = "0x6002565")]
			[Cpp2IlInjected.Address(RVA = "0x3C0460", Offset = "0x3BF460", VA = "0x1803C0460")]
			[CompilerGenerated]
			readonly get
			{
				return default(int);
			}
			[Cpp2IlInjected.Token(Token = "0x6002566")]
			[Cpp2IlInjected.Address(RVA = "0x492180", Offset = "0x491180", VA = "0x180492180")]
			[CompilerGenerated]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600255E")]
		[Cpp2IlInjected.Address(RVA = "0x5E86D0", Offset = "0x5E76D0", VA = "0x1805E86D0")]
		public AIBeastData(GameObject ob, NetBeast beastRef, Actor act, int Ga)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000620")]
	[CompilerGenerated]
	private sealed class _003CPreGameCountdown_003Ed__19 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001FBA")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001FBB")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001FBC")]
		public GameMode_Waves _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170003B4")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600256A")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003B5")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600256C")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002567")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CPreGameCountdown_003Ed__19(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002568")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002569")]
		[Cpp2IlInjected.Address(RVA = "0x5E8720", Offset = "0x5E7720", VA = "0x1805E8720", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600256B")]
		[Cpp2IlInjected.Address(RVA = "0x5E8800", Offset = "0x5E7800", VA = "0x1805E8800", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000622")]
	[CompilerGenerated]
	private sealed class _003CRunWaveLogic_003Ed__28 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001FC3")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001FC4")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001FC5")]
		public GameMode_Waves _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001FC6")]
		private Wave _003CspawnList_003E5__2;

		[Cpp2IlInjected.Token(Token = "0x170003B6")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002577")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003B7")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002579")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002574")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CRunWaveLogic_003Ed__28(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002575")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002576")]
		[Cpp2IlInjected.Address(RVA = "0x5E88C0", Offset = "0x5E78C0", VA = "0x1805E88C0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002578")]
		[Cpp2IlInjected.Address(RVA = "0x5E8E00", Offset = "0x5E7E00", VA = "0x1805E8E00", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000623")]
	[CompilerGenerated]
	private sealed class _003CRespawnPlayers_003Ed__29 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001FC7")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001FC8")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001FC9")]
		public GameMode_Waves _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001FCA")]
		private SpawnParams _003Cparameters_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4001FCB")]
		private List<NetBeast> _003ChumanPlayers_003E5__3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4001FCC")]
		private bool _003Crespawned_003E5__4;

		[Cpp2IlInjected.FieldOffset(Offset = "0x39")]
		[Cpp2IlInjected.Token(Token = "0x4001FCD")]
		private bool _003CallAlive_003E5__5;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x4001FCE")]
		private CoreNetSpawnPosition[] _003Cpoints_003E5__6;

		[Cpp2IlInjected.Token(Token = "0x170003B8")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600257D")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003B9")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600257F")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600257A")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CRespawnPlayers_003Ed__29(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600257B")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600257C")]
		[Cpp2IlInjected.Address(RVA = "0x5E8E50", Offset = "0x5E7E50", VA = "0x1805E8E50", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600257E")]
		[Cpp2IlInjected.Address(RVA = "0x5E9600", Offset = "0x5E8600", VA = "0x1805E9600", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000624")]
	[CompilerGenerated]
	private sealed class _003CSpawnWaveAI_003Ed__30 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001FCF")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001FD0")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001FD1")]
		public Wave spawnList;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001FD2")]
		public GameMode_Waves _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4001FD3")]
		private SpawnParams _003Cparameters_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4001FD4")]
		private bool _003Cspawned_003E5__3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x4001FD5")]
		private List<CoreNetSpawnPosition> _003CusedSpawns_003E5__4;

		[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
		[Cpp2IlInjected.Token(Token = "0x4001FD6")]
		private int _003Ci_003E5__5;

		[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
		[Cpp2IlInjected.Token(Token = "0x4001FD7")]
		private int _003Cgang_003E5__6;

		[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
		[Cpp2IlInjected.Token(Token = "0x4001FD8")]
		private int _003Ctype_003E5__7;

		[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
		[Cpp2IlInjected.Token(Token = "0x4001FD9")]
		private bool _003CnewNet_003E5__8;

		[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
		[Cpp2IlInjected.Token(Token = "0x4001FDA")]
		private NetBeast _003CnetBeastRef_003E5__9;

		[Cpp2IlInjected.Token(Token = "0x170003BA")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002583")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003BB")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002585")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002580")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CSpawnWaveAI_003Ed__30(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002581")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002582")]
		[Cpp2IlInjected.Address(RVA = "0x5E9650", Offset = "0x5E8650", VA = "0x1805E9650", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002584")]
		[Cpp2IlInjected.Address(RVA = "0x5EAB20", Offset = "0x5E9B20", VA = "0x1805EAB20", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x4001FAB")]
	public const string ID = "waves";

	[Cpp2IlInjected.Token(Token = "0x4001FAC")]
	public const int PLAYER_GANGID = 0;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001FAD")]
	private float roundTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x4001FAE")]
	private float totalTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001FAF")]
	private WavesData _waveInfomation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001FB0")]
	private int _roundCounter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001FB1")]
	private List<Actor> _aiActors;

	[Cpp2IlInjected.Token(Token = "0x4001FB2")]
	private static int AI_CONTROLLER_STARTIDEX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001FB3")]
	private List<NetBeast> _aiNetPlayers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001FB4")]
	private Coroutine aiSpawnCoroutine;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001FB5")]
	private WaitForSeconds _spawnPointFullDelay;

	[Cpp2IlInjected.Token(Token = "0x170003AF")]
	public override bool ReloadBetweenRounds
	{
		[Cpp2IlInjected.Token(Token = "0x6002542")]
		[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "4")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002541")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "10")]
	public override bool UseGameTimer()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002543")]
	[Cpp2IlInjected.Address(RVA = "0x5E52F0", Offset = "0x5E42F0", VA = "0x1805E52F0", Slot = "13")]
	public override void Init()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002544")]
	[Cpp2IlInjected.Address(RVA = "0x5E5550", Offset = "0x5E4550", VA = "0x1805E5550", Slot = "28")]
	public override void GameModeUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002545")]
	[Cpp2IlInjected.Address(RVA = "0x5E5720", Offset = "0x5E4720", VA = "0x1805E5720", Slot = "15")]
	public override void SetupGangIDsForOnlineSession(int totalPlayers, bool privateGame)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002546")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "11")]
	public override void SendRoundBeginMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002547")]
	[Cpp2IlInjected.Address(RVA = "0x5E5AB0", Offset = "0x5E4AB0", VA = "0x1805E5AB0", Slot = "22")]
	[IteratorStateMachine(typeof(_003CPreGameCountdown_003Ed__19))]
	public override IEnumerator PreGameCountdown()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002548")]
	[Cpp2IlInjected.Address(RVA = "0x5E5B00", Offset = "0x5E4B00", VA = "0x1805E5B00", Slot = "12")]
	public override void SendRoundOverMessage(bool mapComplete)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002549")]
	[Cpp2IlInjected.Address(RVA = "0x5E6290", Offset = "0x5E5290", VA = "0x1805E6290")]
	private void SendMessage(string message, Vector2 offset, Color color)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600254A")]
	[Cpp2IlInjected.Address(RVA = "0x5E6380", Offset = "0x5E5380", VA = "0x1805E6380", Slot = "5")]
	public override string GetID()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600254B")]
	[Cpp2IlInjected.Address(RVA = "0x5E63B0", Offset = "0x5E53B0", VA = "0x1805E63B0")]
	public GameMode_Waves()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600254C")]
	[Cpp2IlInjected.Address(RVA = "0x5E64C0", Offset = "0x5E54C0", VA = "0x1805E64C0", Slot = "17")]
	protected override void InitBeast(NetBeast pBeast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600254D")]
	[Cpp2IlInjected.Address(RVA = "0x5E6500", Offset = "0x5E5500", VA = "0x1805E6500", Slot = "20")]
	public override void Cleanup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600254E")]
	[Cpp2IlInjected.Address(RVA = "0x5E6680", Offset = "0x5E5680", VA = "0x1805E6680", Slot = "23")]
	public override void StartRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600254F")]
	[Cpp2IlInjected.Address(RVA = "0x5E6760", Offset = "0x5E5760", VA = "0x1805E6760", Slot = "26")]
	public override bool IsGameValid()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002550")]
	[Cpp2IlInjected.Address(RVA = "0x5E6800", Offset = "0x5E5800", VA = "0x1805E6800")]
	[IteratorStateMachine(typeof(_003CRunWaveLogic_003Ed__28))]
	private IEnumerator RunWaveLogic()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002551")]
	[Cpp2IlInjected.Address(RVA = "0x5E6850", Offset = "0x5E5850", VA = "0x1805E6850")]
	[IteratorStateMachine(typeof(_003CRespawnPlayers_003Ed__29))]
	private IEnumerator RespawnPlayers()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002552")]
	[Cpp2IlInjected.Address(RVA = "0x5E68A0", Offset = "0x5E58A0", VA = "0x1805E68A0")]
	[IteratorStateMachine(typeof(_003CSpawnWaveAI_003Ed__30))]
	private IEnumerator SpawnWaveAI(Wave spawnList)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002553")]
	[Cpp2IlInjected.Address(RVA = "0x5E6900", Offset = "0x5E5900", VA = "0x1805E6900")]
	public void SpawnAdditionalDebugAI(int beastType = 0)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002554")]
	[Cpp2IlInjected.Address(RVA = "0x5E79E0", Offset = "0x5E69E0", VA = "0x1805E79E0", Slot = "24")]
	public override void EndRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002555")]
	[Cpp2IlInjected.Address(RVA = "0x5E7B20", Offset = "0x5E6B20", VA = "0x1805E7B20", Slot = "25")]
	public override bool IsRoundOver()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002556")]
	[Cpp2IlInjected.Address(RVA = "0x5E7D20", Offset = "0x5E6D20", VA = "0x1805E7D20", Slot = "32")]
	public override bool IsGameOver()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002557")]
	[Cpp2IlInjected.Address(RVA = "0x5E7F50", Offset = "0x5E6F50", VA = "0x1805E7F50", Slot = "33")]
	public override List<NetGang> GetRoundWinners()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002558")]
	[Cpp2IlInjected.Address(RVA = "0x5E8180", Offset = "0x5E7180", VA = "0x1805E8180", Slot = "34")]
	public override List<NetGang> GetGameWinners()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002559")]
	[Cpp2IlInjected.Address(RVA = "0x5E83E0", Offset = "0x5E73E0", VA = "0x1805E83E0", Slot = "31")]
	public override void OnBeastDeath(NetBeast beast, Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600255A")]
	[Cpp2IlInjected.Address(RVA = "0x5E83F0", Offset = "0x5E73F0", VA = "0x1805E83F0", Slot = "35")]
	protected override bool GameWinnerFilter(NetGang gang)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600255B")]
	[Cpp2IlInjected.Address(RVA = "0x5E8460", Offset = "0x5E7460", VA = "0x1805E8460", Slot = "30")]
	public override void HandleScore()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600255C")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "21")]
	public override void InitRound()
	{
	}
}
