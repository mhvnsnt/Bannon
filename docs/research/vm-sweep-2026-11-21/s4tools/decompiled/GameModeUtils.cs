using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using CoreNet.Utils;
using Cpp2IlInjected;
using Femur;
using GB.Networking.Objects;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200013F")]
public static class GameModeUtils
{
	[Cpp2IlInjected.Token(Token = "0x2000140")]
	public class RespawnManager
	{
		[Cpp2IlInjected.Token(Token = "0x2000141")]
		private struct RespawnElement
		{
			[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
			[Cpp2IlInjected.Token(Token = "0x40004FC")]
			public NetBeast beast;

			[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
			[Cpp2IlInjected.Token(Token = "0x40004FD")]
			public Coroutine coroutine;

			[Cpp2IlInjected.Token(Token = "0x6000698")]
			[Cpp2IlInjected.Address(RVA = "0x61B260", Offset = "0x61A260", VA = "0x18061B260")]
			public RespawnElement(NetBeast beast, Coroutine coroutine)
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x2000142")]
		[CompilerGenerated]
		private sealed class _003CRespawnTimer_003Ed__10 : IEnumerator<object>, IEnumerator, IDisposable
		{
			[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
			[Cpp2IlInjected.Token(Token = "0x40004FE")]
			private int _003C_003E1__state;

			[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
			[Cpp2IlInjected.Token(Token = "0x40004FF")]
			private object _003C_003E2__current;

			[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
			[Cpp2IlInjected.Token(Token = "0x4000500")]
			public float respawnTimer;

			[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
			[Cpp2IlInjected.Token(Token = "0x4000501")]
			public RespawnManager _003C_003E4__this;

			[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
			[Cpp2IlInjected.Token(Token = "0x4000502")]
			public NetBeast beast;

			[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
			[Cpp2IlInjected.Token(Token = "0x4000503")]
			public Func<NetBeast, SpawnParams> spawnTypeNeeds;

			[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
			[Cpp2IlInjected.Token(Token = "0x4000504")]
			public Action<NetBeast, Actor> OnBeastSpawned;

			[Cpp2IlInjected.Token(Token = "0x1700009D")]
			object IEnumerator<object>.Current
			{
				[Cpp2IlInjected.Token(Token = "0x600069C")]
				[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
				[DebuggerHidden]
				get
				{
					return null;
				}
			}

			[Cpp2IlInjected.Token(Token = "0x1700009E")]
			object IEnumerator.Current
			{
				[Cpp2IlInjected.Token(Token = "0x600069E")]
				[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
				[DebuggerHidden]
				get
				{
					return null;
				}
			}

			[Cpp2IlInjected.Token(Token = "0x6000699")]
			[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
			[DebuggerHidden]
			public _003CRespawnTimer_003Ed__10(int _003C_003E1__state)
			{
			}

			[Cpp2IlInjected.Token(Token = "0x600069A")]
			[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
			[DebuggerHidden]
			void IDisposable.Dispose()
			{
			}

			[Cpp2IlInjected.Token(Token = "0x600069B")]
			[Cpp2IlInjected.Address(RVA = "0x6AEC40", Offset = "0x6ADC40", VA = "0x1806AEC40", Slot = "6")]
			private bool MoveNext()
			{
				return default(bool);
			}

			[Cpp2IlInjected.Token(Token = "0x600069D")]
			[Cpp2IlInjected.Address(RVA = "0x6AEEB0", Offset = "0x6ADEB0", VA = "0x1806AEEB0", Slot = "8")]
			[DebuggerHidden]
			void IEnumerator.Reset()
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x2000143")]
		[CompilerGenerated]
		private sealed class _003CRespawnPlayer_003Ed__11 : IEnumerator<object>, IEnumerator, IDisposable
		{
			[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
			[Cpp2IlInjected.Token(Token = "0x4000505")]
			private int _003C_003E1__state;

			[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
			[Cpp2IlInjected.Token(Token = "0x4000506")]
			private object _003C_003E2__current;

			[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
			[Cpp2IlInjected.Token(Token = "0x4000507")]
			public NetBeast beast;

			[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
			[Cpp2IlInjected.Token(Token = "0x4000508")]
			public Func<NetBeast, SpawnParams> spawnTypeNeeds;

			[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
			[Cpp2IlInjected.Token(Token = "0x4000509")]
			public Action<NetBeast, Actor> OnBeastSpawned;

			[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
			[Cpp2IlInjected.Token(Token = "0x400050A")]
			public RespawnManager _003C_003E4__this;

			[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
			[Cpp2IlInjected.Token(Token = "0x400050B")]
			private SpawnParams _003Cparameters_003E5__2;

			[Cpp2IlInjected.Token(Token = "0x1700009F")]
			object IEnumerator<object>.Current
			{
				[Cpp2IlInjected.Token(Token = "0x60006A2")]
				[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
				[DebuggerHidden]
				get
				{
					return null;
				}
			}

			[Cpp2IlInjected.Token(Token = "0x170000A0")]
			object IEnumerator.Current
			{
				[Cpp2IlInjected.Token(Token = "0x60006A4")]
				[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
				[DebuggerHidden]
				get
				{
					return null;
				}
			}

			[Cpp2IlInjected.Token(Token = "0x600069F")]
			[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
			[DebuggerHidden]
			public _003CRespawnPlayer_003Ed__11(int _003C_003E1__state)
			{
			}

			[Cpp2IlInjected.Token(Token = "0x60006A0")]
			[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
			[DebuggerHidden]
			void IDisposable.Dispose()
			{
			}

			[Cpp2IlInjected.Token(Token = "0x60006A1")]
			[Cpp2IlInjected.Address(RVA = "0x6AEF00", Offset = "0x6ADF00", VA = "0x1806AEF00", Slot = "6")]
			private bool MoveNext()
			{
				return default(bool);
			}

			[Cpp2IlInjected.Token(Token = "0x60006A3")]
			[Cpp2IlInjected.Address(RVA = "0x6AF3B0", Offset = "0x6AE3B0", VA = "0x1806AF3B0", Slot = "8")]
			[DebuggerHidden]
			void IEnumerator.Reset()
			{
			}
		}

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40004FA")]
		private List<RespawnElement> _respawnList;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40004FB")]
		private List<CoreNetSpawnPosition> _usedSpawns;

		[Cpp2IlInjected.Token(Token = "0x1700009C")]
		public List<CoreNetSpawnPosition> UsedSpawns
		{
			[Cpp2IlInjected.Token(Token = "0x600068F")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000690")]
		[Cpp2IlInjected.Address(RVA = "0x6AE4B0", Offset = "0x6AD4B0", VA = "0x1806AE4B0")]
		public void ClearSpawnQueue()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000691")]
		[Cpp2IlInjected.Address(RVA = "0x6AE640", Offset = "0x6AD640", VA = "0x1806AE640")]
		public void FreeSpawnPoints()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000692")]
		[Cpp2IlInjected.Address(RVA = "0x6AE730", Offset = "0x6AD730", VA = "0x1806AE730")]
		public bool HasQueued(int gangID)
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6000693")]
		[Cpp2IlInjected.Address(RVA = "0x6AE7E0", Offset = "0x6AD7E0", VA = "0x1806AE7E0")]
		public int HasTotalQueued(int gangID)
		{
			return default(int);
		}

		[Cpp2IlInjected.Token(Token = "0x6000694")]
		[Cpp2IlInjected.Address(RVA = "0x6AE8A0", Offset = "0x6AD8A0", VA = "0x1806AE8A0")]
		public void QueueRespawn(float respawnTimer, NetBeast beast, Func<NetBeast, SpawnParams> spawnTypeNeeds, Action<NetBeast, Actor> OnBeastSpawned)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000695")]
		[Cpp2IlInjected.Address(RVA = "0x6AEA20", Offset = "0x6ADA20", VA = "0x1806AEA20")]
		[IteratorStateMachine(typeof(_003CRespawnTimer_003Ed__10))]
		private IEnumerator RespawnTimer(float respawnTimer, NetBeast beast, Func<NetBeast, SpawnParams> spawnTypeNeeds, Action<NetBeast, Actor> OnBeastSpawned)
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x6000696")]
		[Cpp2IlInjected.Address(RVA = "0x6AEAB0", Offset = "0x6ADAB0", VA = "0x1806AEAB0")]
		[IteratorStateMachine(typeof(_003CRespawnPlayer_003Ed__11))]
		private IEnumerator RespawnPlayer(NetBeast beast, Func<NetBeast, SpawnParams> spawnTypeNeeds, Action<NetBeast, Actor> OnBeastSpawned)
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x6000697")]
		[Cpp2IlInjected.Address(RVA = "0x6AEB30", Offset = "0x6ADB30", VA = "0x1806AEB30")]
		public RespawnManager()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600068D")]
	[Cpp2IlInjected.Address(RVA = "0x6AE1A0", Offset = "0x6AD1A0", VA = "0x1806AE1A0")]
	public static List<NetGang> HighestMapScore()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600068E")]
	[Cpp2IlInjected.Address(RVA = "0x6AE3C0", Offset = "0x6AD3C0", VA = "0x1806AE3C0")]
	public static void SendMessage(string message, Vector2 offset, Color color)
	{
	}
}
