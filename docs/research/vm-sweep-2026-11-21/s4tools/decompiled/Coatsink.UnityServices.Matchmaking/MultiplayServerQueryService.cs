using System;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using System.Threading;
using System.Threading.Tasks;
using Cpp2IlInjected;
using Unity.Services.Multiplay;

namespace Coatsink.UnityServices.Matchmaking;

[Cpp2IlInjected.Token(Token = "0x2000444")]
public class MultiplayServerQueryService : IDisposable
{
	[StructLayout(3)]
	[Cpp2IlInjected.Token(Token = "0x2000445")]
	[CompilerGenerated]
	private struct _003CBeginServerQueryHandler_003Ed__4 : IAsyncStateMachine
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001706")]
		public int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4001707")]
		public AsyncTaskMethodBuilder _003C_003Et__builder;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001708")]
		public MultiplayServerQueryService _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001709")]
		private TaskAwaiter<IServerQueryHandler> _003C_003Eu__1;

		[Cpp2IlInjected.Token(Token = "0x60017D9")]
		[Cpp2IlInjected.Address(RVA = "0x4BF0D0", Offset = "0x4BE0D0", VA = "0x1804BF0D0", Slot = "4")]
		private void MoveNext()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60017DA")]
		[Cpp2IlInjected.Address(RVA = "0x4BF550", Offset = "0x4BE550", VA = "0x1804BF550", Slot = "5")]
		[DebuggerHidden]
		private void SetStateMachine(IAsyncStateMachine stateMachine)
		{
		}
	}

	[StructLayout(3)]
	[Cpp2IlInjected.Token(Token = "0x2000446")]
	[CompilerGenerated]
	private struct _003CServerQueryLoop_003Ed__15 : IAsyncStateMachine
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400170A")]
		public int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x400170B")]
		public AsyncTaskMethodBuilder _003C_003Et__builder;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400170C")]
		public MultiplayServerQueryService _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400170D")]
		public CancellationToken cancellationToken;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x400170E")]
		private TaskAwaiter _003C_003Eu__1;

		[Cpp2IlInjected.Token(Token = "0x60017DB")]
		[Cpp2IlInjected.Address(RVA = "0x4BF5B0", Offset = "0x4BE5B0", VA = "0x1804BF5B0", Slot = "4")]
		private void MoveNext()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60017DC")]
		[Cpp2IlInjected.Address(RVA = "0x4BF890", Offset = "0x4BE890", VA = "0x1804BF890", Slot = "5")]
		[DebuggerHidden]
		private void SetStateMachine(IAsyncStateMachine stateMachine)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001703")]
	private IMultiplayService multiplayService;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001704")]
	private IServerQueryHandler serverQueryHandler;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001705")]
	private CancellationTokenSource serverCheckCancel;

	[Cpp2IlInjected.Token(Token = "0x60017CB")]
	[Cpp2IlInjected.Address(RVA = "0x4BE9F0", Offset = "0x4BD9F0", VA = "0x1804BE9F0")]
	public MultiplayServerQueryService()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017CC")]
	[Cpp2IlInjected.Address(RVA = "0x4BEAB0", Offset = "0x4BDAB0", VA = "0x1804BEAB0")]
	[AsyncStateMachine(typeof(_003CBeginServerQueryHandler_003Ed__4))]
	public Task BeginServerQueryHandler()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60017CD")]
	[Cpp2IlInjected.Address(RVA = "0x4BEBA0", Offset = "0x4BDBA0", VA = "0x1804BEBA0")]
	public void SetServerName(string name)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017CE")]
	[Cpp2IlInjected.Address(RVA = "0x4BEC00", Offset = "0x4BDC00", VA = "0x1804BEC00")]
	public void SetBuildId(string id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017CF")]
	[Cpp2IlInjected.Address(RVA = "0x4BEC60", Offset = "0x4BDC60", VA = "0x1804BEC60")]
	public void SetPort(ushort port)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017D0")]
	[Cpp2IlInjected.Address(RVA = "0x4BECC0", Offset = "0x4BDCC0", VA = "0x1804BECC0")]
	public void SetMaxPlayers(ushort players)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017D1")]
	[Cpp2IlInjected.Address(RVA = "0x4BED20", Offset = "0x4BDD20", VA = "0x1804BED20")]
	public ushort GetMaxPlayers()
	{
		return default(ushort);
	}

	[Cpp2IlInjected.Token(Token = "0x60017D2")]
	[Cpp2IlInjected.Address(RVA = "0x4BED70", Offset = "0x4BDD70", VA = "0x1804BED70")]
	public void SetPlayerCount(ushort count)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017D3")]
	[Cpp2IlInjected.Address(RVA = "0x4BEDD0", Offset = "0x4BDDD0", VA = "0x1804BEDD0")]
	public void AddPlayer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017D4")]
	[Cpp2IlInjected.Address(RVA = "0x4BEE40", Offset = "0x4BDE40", VA = "0x1804BEE40")]
	public void RemovePlayer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017D5")]
	[Cpp2IlInjected.Address(RVA = "0x4BEEB0", Offset = "0x4BDEB0", VA = "0x1804BEEB0")]
	public void SetMap(string newMap)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017D6")]
	[Cpp2IlInjected.Address(RVA = "0x4BEF10", Offset = "0x4BDF10", VA = "0x1804BEF10")]
	public void SetMode(string mode)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017D7")]
	[Cpp2IlInjected.Address(RVA = "0x4BEF70", Offset = "0x4BDF70", VA = "0x1804BEF70")]
	[AsyncStateMachine(typeof(_003CServerQueryLoop_003Ed__15))]
	private Task ServerQueryLoop(CancellationToken cancellationToken)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60017D8")]
	[Cpp2IlInjected.Address(RVA = "0x4BF070", Offset = "0x4BE070", VA = "0x1804BF070", Slot = "4")]
	public void Dispose()
	{
	}
}
