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

[Cpp2IlInjected.Token(Token = "0x2000564")]
public class LobbyJoinEvents : LobbyPart
{
	[Cpp2IlInjected.Token(Token = "0x2000565")]
	[CompilerGenerated]
	private sealed class _003CStartRequestingSlot_003Ed__8 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001C01")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001C02")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001C03")]
		public LobbyJoinEvents _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001C04")]
		private int _003Cmain_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4001C05")]
		private BasePlatformManager _003Cplatform_003E5__3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4001C06")]
		private int _003Cretries_003E5__4;

		[Cpp2IlInjected.Token(Token = "0x170002B6")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001F51")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170002B7")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001F53")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001F4E")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CStartRequestingSlot_003Ed__8(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001F4F")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001F50")]
		[Cpp2IlInjected.Address(RVA = "0x576010", Offset = "0x575010", VA = "0x180576010", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001F52")]
		[Cpp2IlInjected.Address(RVA = "0x576490", Offset = "0x575490", VA = "0x180576490", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001BFC")]
	private int _joinWaitAmount;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001BFD")]
	private int _joinRetryAmount;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001BFE")]
	private Coroutine _retryer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001BFF")]
	private BasePlatformManager _platformCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001C00")]
	private LobbyMessage _requestMessage;

	[Cpp2IlInjected.Token(Token = "0x6001F47")]
	[Cpp2IlInjected.Address(RVA = "0x5753E0", Offset = "0x5743E0", VA = "0x1805753E0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F48")]
	[Cpp2IlInjected.Address(RVA = "0x575550", Offset = "0x574550", VA = "0x180575550")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F49")]
	[Cpp2IlInjected.Address(RVA = "0x575610", Offset = "0x574610", VA = "0x180575610")]
	private void PlatformEvents_OnLobbyJoinedEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F4A")]
	[Cpp2IlInjected.Address(RVA = "0x5758A0", Offset = "0x5748A0", VA = "0x1805758A0")]
	[IteratorStateMachine(typeof(_003CStartRequestingSlot_003Ed__8))]
	private IEnumerator StartRequestingSlot()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001F4B")]
	[Cpp2IlInjected.Address(RVA = "0x5758F0", Offset = "0x5748F0", VA = "0x1805758F0")]
	private void LobbyPlayerManager_OnPlayerJoined(BaseUserInfo arg1, int arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F4C")]
	[Cpp2IlInjected.Address(RVA = "0x575F30", Offset = "0x574F30", VA = "0x180575F30", Slot = "4")]
	public override void ClearData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F4D")]
	[Cpp2IlInjected.Address(RVA = "0x575F70", Offset = "0x574F70", VA = "0x180575F70")]
	public LobbyJoinEvents()
	{
	}
}
