using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Platform.UI.Lobby;

[Cpp2IlInjected.Token(Token = "0x200054E")]
public class LobbyJumper : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200054F")]
	[CompilerGenerated]
	private sealed class _003CRunCheckingLook_003Ed__9 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001B95")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001B96")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001B97")]
		public LobbyJumper _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x1700029F")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001EA7")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170002A0")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001EA9")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001EA4")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CRunCheckingLook_003Ed__9(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001EA5")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001EA6")]
		[Cpp2IlInjected.Address(RVA = "0x5694F0", Offset = "0x5684F0", VA = "0x1805694F0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001EA8")]
		[Cpp2IlInjected.Address(RVA = "0x5695D0", Offset = "0x5685D0", VA = "0x1805695D0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001B92")]
	public GameObject LobbyMenu;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001B93")]
	public GameObject QuickfindMenu;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001B94")]
	public GameObject[] Menus;

	[Cpp2IlInjected.Token(Token = "0x6001E9B")]
	[Cpp2IlInjected.Address(RVA = "0x568990", Offset = "0x567990", VA = "0x180568990")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E9C")]
	[Cpp2IlInjected.Address(RVA = "0x568A90", Offset = "0x567A90", VA = "0x180568A90")]
	private void PlatformEvents_OnEntitlementChangedEvent(bool effect)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E9D")]
	[Cpp2IlInjected.Address(RVA = "0x568AA0", Offset = "0x567AA0", VA = "0x180568AA0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E9E")]
	[Cpp2IlInjected.Address(RVA = "0x568BA0", Offset = "0x567BA0", VA = "0x180568BA0")]
	private void OnLobbyJoinedEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E9F")]
	[Cpp2IlInjected.Address(RVA = "0x568EB0", Offset = "0x567EB0", VA = "0x180568EB0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EA0")]
	[Cpp2IlInjected.Address(RVA = "0x568F90", Offset = "0x567F90", VA = "0x180568F90")]
	public void CheckLobby()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EA1")]
	[Cpp2IlInjected.Address(RVA = "0x569190", Offset = "0x568190", VA = "0x180569190")]
	[IteratorStateMachine(typeof(_003CRunCheckingLook_003Ed__9))]
	private IEnumerator RunCheckingLook()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001EA2")]
	[Cpp2IlInjected.Address(RVA = "0x5691E0", Offset = "0x5681E0", VA = "0x1805691E0")]
	public void ManualQuickfindReconnJump()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EA3")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public LobbyJumper()
	{
	}
}
