using System;
using System.Runtime.CompilerServices;
using CS.CorePlatform;
using Coatsink.UnityServices.Matchmaking;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.UnityServices.Matchmaking;

[Cpp2IlInjected.Token(Token = "0x20005B6")]
public class MatchmakingClientMonobehaviour : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x4001DB0")]
	private const string logPrefix = "[MatchmakingClientMonobehaviour]";

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001DB1")]
	public string FleetId;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001DB2")]
	private Action<MatchmakingResult> matchmakingCompleteCallback;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001DB3")]
	private MatchmakingTicketModel currentTicket;

	[Cpp2IlInjected.Token(Token = "0x4001DB5")]
	private const int MAX_PROFILE_LENTH = 30;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001DB6")]
	private string _activeProfile;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001DB7")]
	private bool _initialised;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001DB8")]
	private Action _waitingAction;

	[Cpp2IlInjected.Token(Token = "0x17000325")]
	public bool Initialised
	{
		[Cpp2IlInjected.Token(Token = "0x600221A")]
		[Cpp2IlInjected.Address(RVA = "0x59BA00", Offset = "0x59AA00", VA = "0x18059BA00")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6002219")]
		[Cpp2IlInjected.Address(RVA = "0x5ABFE0", Offset = "0x5AAFE0", VA = "0x1805ABFE0")]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400006A")]
	public event Action<MatchmakingState> OnMatchmakingStateChanged
	{
		[Cpp2IlInjected.Token(Token = "0x6002217")]
		[Cpp2IlInjected.Address(RVA = "0x5ABDC0", Offset = "0x5AADC0", VA = "0x1805ABDC0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002218")]
		[Cpp2IlInjected.Address(RVA = "0x5ABED0", Offset = "0x5AAED0", VA = "0x1805ABED0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600221B")]
	[Cpp2IlInjected.Address(RVA = "0x5AC010", Offset = "0x5AB010", VA = "0x1805AC010")]
	public void Initialise()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600221C")]
	[Cpp2IlInjected.Address(RVA = "0x5AC2B0", Offset = "0x5AB2B0", VA = "0x1805AC2B0")]
	public void Initialise(BaseUserInfo user)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600221D")]
	[Cpp2IlInjected.Address(RVA = "0x5AC470", Offset = "0x5AB470", VA = "0x1805AC470")]
	public void Terminate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600221E")]
	[Cpp2IlInjected.Address(RVA = "0x5AC530", Offset = "0x5AB530", VA = "0x1805AC530")]
	public void Initialise(string profileName)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600221F")]
	[Cpp2IlInjected.Address(RVA = "0x5AC920", Offset = "0x5AB920", VA = "0x1805AC920")]
	private void OnInitialised()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002220")]
	[Cpp2IlInjected.Address(RVA = "0x5ACCA0", Offset = "0x5ABCA0", VA = "0x1805ACCA0")]
	public void StartMatchmaking(MatchmakingTicketModel request, string matchmakingQueue, Action<MatchmakingResult> OnComplete)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002221")]
	[Cpp2IlInjected.Address(RVA = "0x5ACE90", Offset = "0x5ABE90", VA = "0x1805ACE90")]
	private void RunStartMatchmakingLogic(MatchmakingTicketModel request, string matchmakingQueue, Action<MatchmakingResult> OnComplete, bool allowPingUpdate)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002222")]
	[Cpp2IlInjected.Address(RVA = "0x5AD7C0", Offset = "0x5AC7C0", VA = "0x1805AD7C0")]
	public void CancelMatchmaking()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002223")]
	[Cpp2IlInjected.Address(RVA = "0x5AD830", Offset = "0x5AC830", VA = "0x1805AD830")]
	private void OnMatchmakingComplete(MatchmakingResult clientResult)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002224")]
	[Cpp2IlInjected.Address(RVA = "0x5AD8B0", Offset = "0x5AC8B0", VA = "0x1805AD8B0")]
	public MatchmakingClientMonobehaviour()
	{
	}
}
