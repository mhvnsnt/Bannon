using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using CoreNet.Messaging;
using CoreNet.Messaging.Messages;
using CoreNet.Objects;
using Cpp2IlInjected;
using GB.Networking.Components.Server;
using UnityEngine;
using UnityEngine.Networking;

namespace CoreNet.Components.Server;

[Cpp2IlInjected.Token(Token = "0x20003F6")]
[RequireComponent(typeof(NetServerExit))]
public abstract class NetServerMemberManager : NetComponent
{
	[Cpp2IlInjected.Token(Token = "0x20003F7")]
	public struct AuthenticationResult
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40015C0")]
		public bool Success;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40015C1")]
		public string Error;
	}

	[Cpp2IlInjected.Token(Token = "0x20003F8")]
	[CompilerGenerated]
	private sealed class _003CPasswordTimeout_003Ed__24 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40015C2")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40015C3")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40015C4")]
		public NetConnection connection;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40015C5")]
		public NetServerMemberManager _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40015C6")]
		private float _003Ctimer_003E5__2;

		[Cpp2IlInjected.Token(Token = "0x170001AA")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001556")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170001AB")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001558")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001553")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CPasswordTimeout_003Ed__24(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001554")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001555")]
		[Cpp2IlInjected.Address(RVA = "0x49AA80", Offset = "0x499A80", VA = "0x18049AA80", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001557")]
		[Cpp2IlInjected.Address(RVA = "0x49AC40", Offset = "0x499C40", VA = "0x18049AC40", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40015BC")]
	private int _maxAllowedPlayers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40015BD")]
	protected NetServerExit ServerExit;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40015BE")]
	protected GBMultiplayServerCommunicator ServerCommunicator;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40015BF")]
	private Dictionary<int, int> reservePlayerSlots;

	[Cpp2IlInjected.Token(Token = "0x170001A9")]
	public int MaxAllowedPlayers
	{
		[Cpp2IlInjected.Token(Token = "0x6001538")]
		[Cpp2IlInjected.Address(RVA = "0x3CBD50", Offset = "0x3CAD50", VA = "0x1803CBD50")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6001539")]
		[Cpp2IlInjected.Address(RVA = "0x498270", Offset = "0x497270", VA = "0x180498270")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600153A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	protected virtual void OnMaxPlayersUpdated(int newMaxPlayers)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600153B")]
	[Cpp2IlInjected.Address(RVA = "0x498400", Offset = "0x497400", VA = "0x180498400")]
	protected new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600153C")]
	[Cpp2IlInjected.Address(RVA = "0x4987D0", Offset = "0x4977D0", VA = "0x1804987D0")]
	private void OnMemberSetupHandler(NetBoolMessage message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600153D")]
	[Cpp2IlInjected.Address(RVA = "0x498AB0", Offset = "0x497AB0", VA = "0x180498AB0", Slot = "5")]
	protected virtual void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600153E")]
	[Cpp2IlInjected.Address(RVA = "0x498D00", Offset = "0x497D00", VA = "0x180498D00")]
	private void OnClientConnectionAdded(NetConnection connection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600153F")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnClientConnectionUpdated(NetConnection connection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001540")]
	[Cpp2IlInjected.Address(RVA = "0x498D10", Offset = "0x497D10", VA = "0x180498D10")]
	private void OnClientConnectionRemoved(NetConnection connection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001541")]
	[Cpp2IlInjected.Address(RVA = "0x498E90", Offset = "0x497E90", VA = "0x180498E90")]
	private void OnMemberAdded(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001542")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnMemberUpdated(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001543")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnMemberRemoved(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001544")]
	[Cpp2IlInjected.Address(RVA = "0xB975C0", Offset = "0xB965C0", VA = "0x180B975C0")]
	protected void RegisterPlayersHandler<T>() where T : NetPlayer, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001545")]
	[Cpp2IlInjected.Address(RVA = "0xB97640", Offset = "0xB96640", VA = "0x180B97640")]
	protected void RemovePlayersFromMember<T>(NetMember member) where T : NetPlayer, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001546")]
	[Cpp2IlInjected.Address(Slot = "6")]
	protected abstract void RegisterCustomPlayersHandler();

	[Cpp2IlInjected.Token(Token = "0x6001547")]
	[Cpp2IlInjected.Address(Slot = "7")]
	protected abstract void RemoveCustomPlayersFromMember(NetMember member);

	[Cpp2IlInjected.Token(Token = "0x6001548")]
	[Cpp2IlInjected.Address(RVA = "0x498F30", Offset = "0x497F30", VA = "0x180498F30")]
	private void AdmitConnection(NetworkConnection conn, NetAuthMessage message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001549")]
	[Cpp2IlInjected.Address(RVA = "0x499150", Offset = "0x498150", VA = "0x180499150")]
	private void AuthenticateConnection(NetConnection connection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600154A")]
	[Cpp2IlInjected.Address(RVA = "0x4997A0", Offset = "0x4987A0", VA = "0x1804997A0")]
	[IteratorStateMachine(typeof(_003CPasswordTimeout_003Ed__24))]
	private IEnumerator PasswordTimeout(NetConnection connection)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600154B")]
	[Cpp2IlInjected.Address(RVA = "0xB80940", Offset = "0xB7F940", VA = "0x180B80940")]
	private NetMessenger.MessageCallback<NetPlayersMessage<T>> GetReceivePlayersHandler<T>() where T : NetPlayer, new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600154C")]
	[Cpp2IlInjected.Address(RVA = "0x498D10", Offset = "0x497D10", VA = "0x180498D10")]
	private void RemoveMemberForConnection(NetConnection connection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600154D")]
	[Cpp2IlInjected.Address(RVA = "0x499800", Offset = "0x498800", VA = "0x180499800")]
	private NetMessenger.MessageCallback<NetAuthMessage> GenerateCredentialHandler()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600154E")]
	[Cpp2IlInjected.Address(RVA = "0x499880", Offset = "0x498880", VA = "0x180499880", Slot = "8")]
	protected virtual AuthenticationResult Authenticate(NetworkConnection conn, NetAuthMessage message)
	{
		return default(AuthenticationResult);
	}

	[Cpp2IlInjected.Token(Token = "0x600154F")]
	[Cpp2IlInjected.Address(RVA = "0x49A670", Offset = "0x499670", VA = "0x18049A670", Slot = "9")]
	protected virtual void FinaliseConnection(NetworkConnection conn, NetAuthMessage message, AuthenticationResult result)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001550")]
	[Cpp2IlInjected.Address(RVA = "0x49A910", Offset = "0x499910", VA = "0x18049A910")]
	protected NetServerMemberManager()
	{
	}
}
