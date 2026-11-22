using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using System.Threading;
using System.Threading.Tasks;
using Cpp2IlInjected;
using Unity.Services.Matchmaker;
using Unity.Services.Matchmaker.Models;

namespace Coatsink.UnityServices.Matchmaking;

[Cpp2IlInjected.Token(Token = "0x200044C")]
public class UnityMatchmakerWrapper : IDisposable
{
	[StructLayout(3)]
	[Cpp2IlInjected.Token(Token = "0x200044D")]
	[CompilerGenerated]
	private struct _003CStartMatchmaking_003Ed__6 : IAsyncStateMachine
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400172F")]
		public int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4001730")]
		public AsyncTaskMethodBuilder<MatchmakingResult> _003C_003Et__builder;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001731")]
		public UnityMatchmakerWrapper _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001732")]
		public List<Player> players;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4001733")]
		public CreateTicketOptions options;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4001734")]
		private TaskAwaiter<CreateTicketResponse> _003C_003Eu__1;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x4001735")]
		private TaskAwaiter<TicketStatusResponse> _003C_003Eu__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
		[Cpp2IlInjected.Token(Token = "0x4001736")]
		private TaskAwaiter _003C_003Eu__3;

		[Cpp2IlInjected.Token(Token = "0x60017F0")]
		[Cpp2IlInjected.Address(RVA = "0x4C0C70", Offset = "0x4BFC70", VA = "0x1804C0C70", Slot = "4")]
		private void MoveNext()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60017F1")]
		[Cpp2IlInjected.Address(RVA = "0x4C18A0", Offset = "0x4C08A0", VA = "0x1804C18A0", Slot = "5")]
		[DebuggerHidden]
		private void SetStateMachine(IAsyncStateMachine stateMachine)
		{
		}
	}

	[StructLayout(3)]
	[Cpp2IlInjected.Token(Token = "0x200044E")]
	[CompilerGenerated]
	private struct _003CCancelMatchmaking_003Ed__7 : IAsyncStateMachine
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001737")]
		public int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4001738")]
		public AsyncTaskMethodBuilder _003C_003Et__builder;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001739")]
		public UnityMatchmakerWrapper _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400173A")]
		private TaskAwaiter _003C_003Eu__1;

		[Cpp2IlInjected.Token(Token = "0x60017F2")]
		[Cpp2IlInjected.Address(RVA = "0x4C19C0", Offset = "0x4C09C0", VA = "0x1804C19C0", Slot = "4")]
		private void MoveNext()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60017F3")]
		[Cpp2IlInjected.Address(RVA = "0x4C1D10", Offset = "0x4C0D10", VA = "0x1804C1D10", Slot = "5")]
		[DebuggerHidden]
		private void SetStateMachine(IAsyncStateMachine stateMachine)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400172B")]
	private string lastUsedTicket;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400172C")]
	private bool isMatchmaking;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400172D")]
	private CancellationTokenSource cancelToken;

	[Cpp2IlInjected.Token(Token = "0x400172E")]
	private const int getTicketCooldown = 1000;

	[Cpp2IlInjected.Token(Token = "0x170001FE")]
	public bool IsMatchmaking
	{
		[Cpp2IlInjected.Token(Token = "0x60017EA")]
		[Cpp2IlInjected.Address(RVA = "0x3B5280", Offset = "0x3B4280", VA = "0x1803B5280")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60017EB")]
	[Cpp2IlInjected.Address(RVA = "0x4C0940", Offset = "0x4BF940", VA = "0x1804C0940")]
	[AsyncStateMachine(typeof(_003CStartMatchmaking_003Ed__6))]
	public Task<MatchmakingResult> StartMatchmaking(List<Player> players, CreateTicketOptions options)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60017EC")]
	[Cpp2IlInjected.Address(RVA = "0x4C0A40", Offset = "0x4BFA40", VA = "0x1804C0A40")]
	[AsyncStateMachine(typeof(_003CCancelMatchmaking_003Ed__7))]
	public Task CancelMatchmaking()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60017ED")]
	[Cpp2IlInjected.Address(RVA = "0x4C0B30", Offset = "0x4BFB30", VA = "0x1804C0B30")]
	private MatchmakingResult ReturnMatchResult(MatchmakingState resultErrorType, string message = "", [Optional] MultiplayAssignment assignment)
	{
		return default(MatchmakingResult);
	}

	[Cpp2IlInjected.Token(Token = "0x60017EE")]
	[Cpp2IlInjected.Address(RVA = "0x4C0C40", Offset = "0x4BFC40", VA = "0x1804C0C40", Slot = "4")]
	public void Dispose()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017EF")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public UnityMatchmakerWrapper()
	{
	}
}
