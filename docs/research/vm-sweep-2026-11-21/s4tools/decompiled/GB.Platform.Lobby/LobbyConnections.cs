using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using CS.CorePlatform;
using Cpp2IlInjected;
using GB.Platform.Lobby.Messages;
using UnityEngine;

namespace GB.Platform.Lobby;

[Cpp2IlInjected.Token(Token = "0x2000561")]
public class LobbyConnections : LobbyPart
{
	[Cpp2IlInjected.Token(Token = "0x2000562")]
	private class PingCarrier
	{
		[Cpp2IlInjected.Token(Token = "0x2000563")]
		[CompilerGenerated]
		private sealed class _003CPingLoop_003Ed__13 : IEnumerator<object>, IEnumerator, IDisposable
		{
			[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
			[Cpp2IlInjected.Token(Token = "0x4001BF9")]
			private int _003C_003E1__state;

			[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
			[Cpp2IlInjected.Token(Token = "0x4001BFA")]
			private object _003C_003E2__current;

			[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
			[Cpp2IlInjected.Token(Token = "0x4001BFB")]
			public PingCarrier _003C_003E4__this;

			[Cpp2IlInjected.Token(Token = "0x170002B4")]
			object IEnumerator<object>.Current
			{
				[Cpp2IlInjected.Token(Token = "0x6001F44")]
				[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
				[DebuggerHidden]
				get
				{
					return null;
				}
			}

			[Cpp2IlInjected.Token(Token = "0x170002B5")]
			object IEnumerator.Current
			{
				[Cpp2IlInjected.Token(Token = "0x6001F46")]
				[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
				[DebuggerHidden]
				get
				{
					return null;
				}
			}

			[Cpp2IlInjected.Token(Token = "0x6001F41")]
			[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
			[DebuggerHidden]
			public _003CPingLoop_003Ed__13(int _003C_003E1__state)
			{
			}

			[Cpp2IlInjected.Token(Token = "0x6001F42")]
			[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
			[DebuggerHidden]
			void IDisposable.Dispose()
			{
			}

			[Cpp2IlInjected.Token(Token = "0x6001F43")]
			[Cpp2IlInjected.Address(RVA = "0x5750D0", Offset = "0x5740D0", VA = "0x1805750D0", Slot = "6")]
			private bool MoveNext()
			{
				return default(bool);
			}

			[Cpp2IlInjected.Token(Token = "0x6001F45")]
			[Cpp2IlInjected.Address(RVA = "0x575390", Offset = "0x574390", VA = "0x180575390", Slot = "8")]
			[DebuggerHidden]
			void IEnumerator.Reset()
			{
			}
		}

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001BF4")]
		public BaseUserInfo user;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x4001BF5")]
		private Ping pinger;

		[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
		[Cpp2IlInjected.Token(Token = "0x4001BF6")]
		private int _lastTime;

		[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
		[Cpp2IlInjected.Token(Token = "0x4001BF7")]
		private string _ip;

		[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
		[Cpp2IlInjected.Token(Token = "0x4001BF8")]
		public Coroutine looper;

		[Cpp2IlInjected.Token(Token = "0x170002B1")]
		public int Time
		{
			[Cpp2IlInjected.Token(Token = "0x6001F3A")]
			[Cpp2IlInjected.Address(RVA = "0x574F70", Offset = "0x573F70", VA = "0x180574F70")]
			get
			{
				return default(int);
			}
			[Cpp2IlInjected.Token(Token = "0x6001F3B")]
			[Cpp2IlInjected.Address(RVA = "0x574F80", Offset = "0x573F80", VA = "0x180574F80")]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170002B2")]
		public string IP
		{
			[Cpp2IlInjected.Token(Token = "0x6001F3C")]
			[Cpp2IlInjected.Address(RVA = "0x4EF3C0", Offset = "0x4EE3C0", VA = "0x1804EF3C0")]
			get
			{
				return null;
			}
			[Cpp2IlInjected.Token(Token = "0x6001F3D")]
			[Cpp2IlInjected.Address(RVA = "0x575010", Offset = "0x574010", VA = "0x180575010")]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170002B3")]
		public bool PingActive
		{
			[Cpp2IlInjected.Token(Token = "0x6001F3E")]
			[Cpp2IlInjected.Address(RVA = "0x4EF4C0", Offset = "0x4EE4C0", VA = "0x1804EF4C0")]
			get
			{
				return default(bool);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001F3F")]
		[Cpp2IlInjected.Address(RVA = "0x575070", Offset = "0x574070", VA = "0x180575070")]
		[IteratorStateMachine(typeof(_003CPingLoop_003Ed__13))]
		public IEnumerator PingLoop()
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x6001F40")]
		[Cpp2IlInjected.Address(RVA = "0x5750C0", Offset = "0x5740C0", VA = "0x1805750C0")]
		public PingCarrier()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x4001BF0")]
	public static Action<BaseUserInfo, int> OnPingUpdate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001BF1")]
	private Dictionary<BaseUserInfo, PingCarrier> _pings;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001BF2")]
	private StringMessage _ipMessage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001BF3")]
	private bool _drawInspector;

	[Cpp2IlInjected.Token(Token = "0x6001F2E")]
	[Cpp2IlInjected.Address(RVA = "0x573500", Offset = "0x572500", VA = "0x180573500")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F2F")]
	[Cpp2IlInjected.Address(RVA = "0x573540", Offset = "0x572540", VA = "0x180573540")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F30")]
	[Cpp2IlInjected.Address(RVA = "0x573730", Offset = "0x572730", VA = "0x180573730")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F31")]
	[Cpp2IlInjected.Address(RVA = "0x5738C0", Offset = "0x5728C0", VA = "0x1805738C0", Slot = "4")]
	public override void ClearData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F32")]
	[Cpp2IlInjected.Address(RVA = "0x573910", Offset = "0x572910", VA = "0x180573910")]
	public void SendIp()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F33")]
	[Cpp2IlInjected.Address(RVA = "0x5739C0", Offset = "0x5729C0", VA = "0x1805739C0")]
	private void SendIp(BaseUserInfo arg1, StringMessage arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F34")]
	[Cpp2IlInjected.Address(RVA = "0x573A90", Offset = "0x572A90", VA = "0x180573A90")]
	private void GotIp(BaseUserInfo arg1, StringMessage arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F35")]
	[Cpp2IlInjected.Address(RVA = "0x573D20", Offset = "0x572D20", VA = "0x180573D20")]
	private void FindMyIP()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F36")]
	[Cpp2IlInjected.Address(RVA = "0x573D90", Offset = "0x572D90", VA = "0x180573D90")]
	private void OnPlayerLeft(BaseUserInfo user)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F37")]
	[Cpp2IlInjected.Address(RVA = "0x573ED0", Offset = "0x572ED0", VA = "0x180573ED0")]
	public int GetPing(BaseUserInfo user)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001F38")]
	[Cpp2IlInjected.Address(RVA = "0x574090", Offset = "0x573090", VA = "0x180574090", Slot = "5")]
	public override void DrawInspector()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F39")]
	[Cpp2IlInjected.Address(RVA = "0x574EB0", Offset = "0x573EB0", VA = "0x180574EB0")]
	public LobbyConnections()
	{
	}
}
