using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using System.Threading.Tasks;
using Cpp2IlInjected;

namespace Coatsink.UnityServices.Authentication;

[Cpp2IlInjected.Token(Token = "0x2000450")]
public static class UnityAuthWrapper
{
	[StructLayout(3)]
	[Cpp2IlInjected.Token(Token = "0x2000451")]
	[CompilerGenerated]
	private struct _003CDoAuth_003Ed__4 : IAsyncStateMachine
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001742")]
		public int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4001743")]
		public AsyncTaskMethodBuilder<AuthState> _003C_003Et__builder;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001744")]
		public int tries;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001745")]
		private TaskAwaiter<AuthState> _003C_003Eu__1;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4001746")]
		private TaskAwaiter _003C_003Eu__2;

		[Cpp2IlInjected.Token(Token = "0x60017FB")]
		[Cpp2IlInjected.Address(RVA = "0x4C2170", Offset = "0x4C1170", VA = "0x1804C2170", Slot = "4")]
		private void MoveNext()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60017FC")]
		[Cpp2IlInjected.Address(RVA = "0x4C27C0", Offset = "0x4C17C0", VA = "0x1804C27C0", Slot = "5")]
		[DebuggerHidden]
		private void SetStateMachine(IAsyncStateMachine stateMachine)
		{
		}
	}

	[StructLayout(3)]
	[Cpp2IlInjected.Token(Token = "0x2000452")]
	[CompilerGenerated]
	private struct _003CAuthenticating_003Ed__6 : IAsyncStateMachine
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001747")]
		public int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4001748")]
		public AsyncTaskMethodBuilder<AuthState> _003C_003Et__builder;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001749")]
		private TaskAwaiter _003C_003Eu__1;

		[Cpp2IlInjected.Token(Token = "0x60017FD")]
		[Cpp2IlInjected.Address(RVA = "0x4C28E0", Offset = "0x4C18E0", VA = "0x1804C28E0", Slot = "4")]
		private void MoveNext()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60017FE")]
		[Cpp2IlInjected.Address(RVA = "0x4C2BB0", Offset = "0x4C1BB0", VA = "0x1804C2BB0", Slot = "5")]
		[DebuggerHidden]
		private void SetStateMachine(IAsyncStateMachine stateMachine)
		{
		}
	}

	[StructLayout(3)]
	[Cpp2IlInjected.Token(Token = "0x2000453")]
	[CompilerGenerated]
	private struct _003CSignInAnonymouslyAsync_003Ed__7 : IAsyncStateMachine
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400174A")]
		public int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x400174B")]
		public AsyncTaskMethodBuilder _003C_003Et__builder;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400174C")]
		public int maxRetries;

		[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
		[Cpp2IlInjected.Token(Token = "0x400174D")]
		private int _003Ctries_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400174E")]
		private TaskAwaiter _003C_003Eu__1;

		[Cpp2IlInjected.Token(Token = "0x60017FF")]
		[Cpp2IlInjected.Address(RVA = "0x4C2CD0", Offset = "0x4C1CD0", VA = "0x1804C2CD0", Slot = "4")]
		private void MoveNext()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001800")]
		[Cpp2IlInjected.Address(RVA = "0x4C3590", Offset = "0x4C2590", VA = "0x1804C3590", Slot = "5")]
		[DebuggerHidden]
		private void SetStateMachine(IAsyncStateMachine stateMachine)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001FF")]
	public static AuthState AuthorizationState
	{
		[Cpp2IlInjected.Token(Token = "0x60017F4")]
		[Cpp2IlInjected.Address(RVA = "0x4C1D70", Offset = "0x4C0D70", VA = "0x1804C1D70")]
		[CompilerGenerated]
		get
		{
			return default(AuthState);
		}
		[Cpp2IlInjected.Token(Token = "0x60017F5")]
		[Cpp2IlInjected.Address(RVA = "0x4C1DB0", Offset = "0x4C0DB0", VA = "0x1804C1DB0")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60017F6")]
	[Cpp2IlInjected.Address(RVA = "0x4C1DF0", Offset = "0x4C0DF0", VA = "0x1804C1DF0")]
	[AsyncStateMachine(typeof(_003CDoAuth_003Ed__4))]
	public static Task<AuthState> DoAuth(int tries = 5)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60017F7")]
	[Cpp2IlInjected.Address(RVA = "0x4C1EC0", Offset = "0x4C0EC0", VA = "0x1804C1EC0")]
	public static string PlayerID()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60017F8")]
	[Cpp2IlInjected.Address(RVA = "0x4C1F10", Offset = "0x4C0F10", VA = "0x1804C1F10")]
	[AsyncStateMachine(typeof(_003CAuthenticating_003Ed__6))]
	public static Task<AuthState> Authenticating()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60017F9")]
	[Cpp2IlInjected.Address(RVA = "0x4C1FD0", Offset = "0x4C0FD0", VA = "0x1804C1FD0")]
	[AsyncStateMachine(typeof(_003CSignInAnonymouslyAsync_003Ed__7))]
	private static Task SignInAnonymouslyAsync(int maxRetries)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60017FA")]
	[Cpp2IlInjected.Address(RVA = "0x4C20C0", Offset = "0x4C10C0", VA = "0x1804C20C0")]
	public static void SignOut()
	{
	}
}
