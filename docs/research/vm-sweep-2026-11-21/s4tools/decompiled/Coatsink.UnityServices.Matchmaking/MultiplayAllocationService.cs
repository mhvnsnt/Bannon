using System;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using System.Threading.Tasks;
using Cpp2IlInjected;
using Unity.Services.Matchmaker.Models;
using Unity.Services.Multiplay;

namespace Coatsink.UnityServices.Matchmaking;

[Cpp2IlInjected.Token(Token = "0x200043E")]
public class MultiplayAllocationService : IDisposable
{
	[Cpp2IlInjected.Token(Token = "0x200043F")]
	public enum AllocationState
	{
		[Cpp2IlInjected.Token(Token = "0x40016F2")]
		None,
		[Cpp2IlInjected.Token(Token = "0x40016F3")]
		Starting,
		[Cpp2IlInjected.Token(Token = "0x40016F4")]
		Started
	}

	[StructLayout(3)]
	[Cpp2IlInjected.Token(Token = "0x2000440")]
	[CompilerGenerated]
	private struct _003CSubscribeAndAwaitMatchmakerAllocation_003Ed__18 : IAsyncStateMachine
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40016F5")]
		public int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40016F6")]
		public AsyncVoidMethodBuilder _003C_003Et__builder;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40016F7")]
		public MultiplayAllocationService _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40016F8")]
		private TaskAwaiter<IServerEvents> _003C_003Eu__1;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x40016F9")]
		private TaskAwaiter<string> _003C_003Eu__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x40016FA")]
		private TaskAwaiter<MatchmakingResults> _003C_003Eu__3;

		[Cpp2IlInjected.Token(Token = "0x60017C4")]
		[Cpp2IlInjected.Address(RVA = "0x4BD380", Offset = "0x4BC380", VA = "0x1804BD380", Slot = "4")]
		private void MoveNext()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60017C5")]
		[Cpp2IlInjected.Address(RVA = "0x4B97D0", Offset = "0x4B87D0", VA = "0x1804B97D0", Slot = "5")]
		[DebuggerHidden]
		private void SetStateMachine(IAsyncStateMachine stateMachine)
		{
		}
	}

	[StructLayout(3)]
	[Cpp2IlInjected.Token(Token = "0x2000441")]
	[CompilerGenerated]
	private struct _003CAwaitAllocationID_003Ed__19 : IAsyncStateMachine
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40016FB")]
		public int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40016FC")]
		public AsyncTaskMethodBuilder<string> _003C_003Et__builder;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40016FD")]
		public MultiplayAllocationService _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40016FE")]
		private ServerConfig _003Cconfig_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40016FF")]
		private TaskAwaiter _003C_003Eu__1;

		[Cpp2IlInjected.Token(Token = "0x60017C6")]
		[Cpp2IlInjected.Address(RVA = "0x4BDB40", Offset = "0x4BCB40", VA = "0x1804BDB40", Slot = "4")]
		private void MoveNext()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60017C7")]
		[Cpp2IlInjected.Address(RVA = "0x4BE260", Offset = "0x4BD260", VA = "0x1804BE260", Slot = "5")]
		[DebuggerHidden]
		private void SetStateMachine(IAsyncStateMachine stateMachine)
		{
		}
	}

	[StructLayout(3)]
	[Cpp2IlInjected.Token(Token = "0x2000442")]
	[CompilerGenerated]
	private struct _003CGetMatchmakerAllocationPayloadAsync_003Ed__20 : IAsyncStateMachine
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001700")]
		public int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4001701")]
		public AsyncTaskMethodBuilder<MatchmakingResults> _003C_003Et__builder;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001702")]
		private TaskAwaiter<MatchmakingResults> _003C_003Eu__1;

		[Cpp2IlInjected.Token(Token = "0x60017C8")]
		[Cpp2IlInjected.Address(RVA = "0x4BE380", Offset = "0x4BD380", VA = "0x1804BE380", Slot = "4")]
		private void MoveNext()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60017C9")]
		[Cpp2IlInjected.Address(RVA = "0x4BE690", Offset = "0x4BD690", VA = "0x1804BE690", Slot = "5")]
		[DebuggerHidden]
		private void SetStateMachine(IAsyncStateMachine stateMachine)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40016EA")]
	private string allocationId;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40016EB")]
	private readonly IMultiplayService multiplayService;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40016EC")]
	private MultiplayEventCallbacks servercallbacks;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40016ED")]
	private IServerEvents serverEvents;

	[Cpp2IlInjected.Token(Token = "0x170001FD")]
	public AllocationState State
	{
		[Cpp2IlInjected.Token(Token = "0x60017B9")]
		[Cpp2IlInjected.Address(RVA = "0x4BC950", Offset = "0x4BB950", VA = "0x1804BC950")]
		[CompilerGenerated]
		get
		{
			return default(AllocationState);
		}
		[Cpp2IlInjected.Token(Token = "0x60017BA")]
		[Cpp2IlInjected.Address(RVA = "0x4BC960", Offset = "0x4BB960", VA = "0x1804BC960")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400003F")]
	public event Action<MatchmakingResults> OnMatchmakingResultsReceived
	{
		[Cpp2IlInjected.Token(Token = "0x60017B5")]
		[Cpp2IlInjected.Address(RVA = "0x4BC610", Offset = "0x4BB610", VA = "0x1804BC610")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60017B6")]
		[Cpp2IlInjected.Address(RVA = "0x4BC720", Offset = "0x4BB720", VA = "0x1804BC720")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000040")]
	public event Action OnMatchmakingResultsError
	{
		[Cpp2IlInjected.Token(Token = "0x60017B7")]
		[Cpp2IlInjected.Address(RVA = "0x4BC830", Offset = "0x4BB830", VA = "0x1804BC830")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60017B8")]
		[Cpp2IlInjected.Address(RVA = "0x4BC8C0", Offset = "0x4BB8C0", VA = "0x1804BC8C0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60017BB")]
	[Cpp2IlInjected.Address(RVA = "0x4BC970", Offset = "0x4BB970", VA = "0x1804BC970")]
	public MultiplayAllocationService()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017BC")]
	[Cpp2IlInjected.Address(RVA = "0x4BC9E0", Offset = "0x4BB9E0", VA = "0x1804BC9E0", Slot = "4")]
	public void Dispose()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017BD")]
	[Cpp2IlInjected.Address(RVA = "0x4BCDD0", Offset = "0x4BBDD0", VA = "0x1804BCDD0")]
	public void StartMatchmakerPayloadQuery()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017BE")]
	[Cpp2IlInjected.Address(RVA = "0x4BCF10", Offset = "0x4BBF10", VA = "0x1804BCF10")]
	[AsyncStateMachine(typeof(_003CSubscribeAndAwaitMatchmakerAllocation_003Ed__18))]
	private void SubscribeAndAwaitMatchmakerAllocation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017BF")]
	[Cpp2IlInjected.Address(RVA = "0x4BCFE0", Offset = "0x4BBFE0", VA = "0x1804BCFE0")]
	[AsyncStateMachine(typeof(_003CAwaitAllocationID_003Ed__19))]
	private Task<string> AwaitAllocationID()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60017C0")]
	[Cpp2IlInjected.Address(RVA = "0x4BD0B0", Offset = "0x4BC0B0", VA = "0x1804BD0B0")]
	[AsyncStateMachine(typeof(_003CGetMatchmakerAllocationPayloadAsync_003Ed__20))]
	private Task<MatchmakingResults> GetMatchmakerAllocationPayloadAsync()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60017C1")]
	[Cpp2IlInjected.Address(RVA = "0x4BD170", Offset = "0x4BC170", VA = "0x1804BD170")]
	private void OnMultiplayAllocation(MultiplayAllocation allocation)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017C2")]
	[Cpp2IlInjected.Address(RVA = "0x4BD210", Offset = "0x4BC210", VA = "0x1804BD210")]
	private void OnMultiplayDeAllocation(MultiplayDeallocation deallocation)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017C3")]
	[Cpp2IlInjected.Address(RVA = "0x4BD2E0", Offset = "0x4BC2E0", VA = "0x1804BD2E0")]
	private void OnMultiplayError(MultiplayError error)
	{
	}
}
