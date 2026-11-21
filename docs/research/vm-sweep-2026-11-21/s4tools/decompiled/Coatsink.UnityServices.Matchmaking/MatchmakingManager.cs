using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using Unity.Services.Matchmaker;
using Unity.Services.Matchmaker.Models;

namespace Coatsink.UnityServices.Matchmaking;

[Cpp2IlInjected.Token(Token = "0x2000448")]
public class MatchmakingManager
{
	[StructLayout(3)]
	[Cpp2IlInjected.Token(Token = "0x2000449")]
	[CompilerGenerated]
	private struct _003CSendMatchRequest_003Ed__9 : IAsyncStateMachine
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001714")]
		public int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4001715")]
		public AsyncVoidMethodBuilder _003C_003Et__builder;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001716")]
		public MatchmakingManager _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4001717")]
		public List<Player> players;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4001718")]
		public CreateTicketOptions ticketOptions;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x4001719")]
		private TaskAwaiter<MatchmakingResult> _003C_003Eu__1;

		[Cpp2IlInjected.Token(Token = "0x60017E6")]
		[Cpp2IlInjected.Address(RVA = "0x4C04F0", Offset = "0x4BF4F0", VA = "0x1804C04F0", Slot = "4")]
		private void MoveNext()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60017E7")]
		[Cpp2IlInjected.Address(RVA = "0x4B97D0", Offset = "0x4B87D0", VA = "0x1804B97D0", Slot = "5")]
		[DebuggerHidden]
		private void SetStateMachine(IAsyncStateMachine stateMachine)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001712")]
	private UnityMatchmakerWrapper matchmakingWrapper;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001713")]
	private Action<MatchmakingResult> onMatchmakingComplete;

	[Cpp2IlInjected.Token(Token = "0x60017DE")]
	[Cpp2IlInjected.Address(RVA = "0x4BF900", Offset = "0x4BE900", VA = "0x1804BF900")]
	public MatchmakingManager()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017DF")]
	[Cpp2IlInjected.Address(RVA = "0x4BF950", Offset = "0x4BE950", VA = "0x1804BF950")]
	public void Dispose()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017E0")]
	[Cpp2IlInjected.Address(RVA = "0x4BF980", Offset = "0x4BE980", VA = "0x1804BF980")]
	private void TriggerMatchmakingComplete(MatchmakingResult result, Action<MatchmakingResult> onComplete)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017E1")]
	[Cpp2IlInjected.Address(RVA = "0x4BF9C0", Offset = "0x4BE9C0", VA = "0x1804BF9C0")]
	public void StartMatchmaking(List<MMPlayer> players, CreateTicketOptions ticketOptions, Action<MatchmakingResult> OnComplete)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017E2")]
	[Cpp2IlInjected.Address(RVA = "0x4BFCE0", Offset = "0x4BECE0", VA = "0x1804BFCE0")]
	public void StartMatchmakingQos(List<MMPlayer> players, CreateTicketOptions ticketOptions, Action<MatchmakingResult> onComplete)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017E3")]
	[Cpp2IlInjected.Address(RVA = "0x4C0150", Offset = "0x4BF150", VA = "0x1804C0150")]
	private void StartMatchmakingInternal(List<Player> players, CreateTicketOptions ticketOptions, Action<MatchmakingResult> onComplete)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017E4")]
	[Cpp2IlInjected.Address(RVA = "0x4BF950", Offset = "0x4BE950", VA = "0x1804BF950")]
	public void CancelMatchmaking()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017E5")]
	[Cpp2IlInjected.Address(RVA = "0x4C0400", Offset = "0x4BF400", VA = "0x1804C0400")]
	[AsyncStateMachine(typeof(_003CSendMatchRequest_003Ed__9))]
	private void SendMatchRequest(List<Player> players, CreateTicketOptions ticketOptions)
	{
	}
}
