using System;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using System.Threading.Tasks;
using Coatsink.Platform.Systems.User;
using Coatsink.UnityServices.Authentication;
using Coatsink.UnityServices.Matchmaking;
using Coatsink.UnityServices.QoS;
using Cpp2IlInjected;
using Unity.Services.Core;
using UnityEngine;

namespace Coatsink.UnityServices;

[Cpp2IlInjected.Token(Token = "0x2000434")]
public class UnityServicesManager : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000435")]
	[Flags]
	public enum InitialiseFlags
	{
		[Cpp2IlInjected.Token(Token = "0x40016B5")]
		None = 1,
		[Cpp2IlInjected.Token(Token = "0x40016B6")]
		GameClient = 2,
		[Cpp2IlInjected.Token(Token = "0x40016B7")]
		DedicatedServer = 4
	}

	[StructLayout(3)]
	[Cpp2IlInjected.Token(Token = "0x2000436")]
	[CompilerGenerated]
	private struct _003CInitialiseUnityServicesAsync_003Ed__46 : IAsyncStateMachine
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40016B8")]
		public int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40016B9")]
		public AsyncTaskMethodBuilder<bool> _003C_003Et__builder;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40016BA")]
		public UnityServicesManager _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40016BB")]
		public string profileName;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40016BC")]
		private InitializationOptions _003CserviceOptions_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x40016BD")]
		private int _003CloopsRemaining_003E5__3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x40016BE")]
		private TaskAwaiter _003C_003Eu__1;

		[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
		[Cpp2IlInjected.Token(Token = "0x40016BF")]
		private TaskAwaiter<AuthState> _003C_003Eu__2;

		[Cpp2IlInjected.Token(Token = "0x6001794")]
		[Cpp2IlInjected.Address(RVA = "0x4B8880", Offset = "0x4B7880", VA = "0x1804B8880", Slot = "4")]
		private void MoveNext()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001795")]
		[Cpp2IlInjected.Address(RVA = "0x4B9320", Offset = "0x4B8320", VA = "0x1804B9320", Slot = "5")]
		[DebuggerHidden]
		private void SetStateMachine(IAsyncStateMachine stateMachine)
		{
		}
	}

	[StructLayout(3)]
	[Cpp2IlInjected.Token(Token = "0x2000437")]
	[CompilerGenerated]
	private struct _003CInitialiseMatchmakerClientAsync_003Ed__47 : IAsyncStateMachine
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40016C0")]
		public int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40016C1")]
		public AsyncVoidMethodBuilder _003C_003Et__builder;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40016C2")]
		public UnityServicesManager _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40016C3")]
		public string profileName;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x40016C4")]
		public InitialiseFlags initialiseFlags;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x40016C5")]
		public string multiplayFleetId;

		[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
		[Cpp2IlInjected.Token(Token = "0x40016C6")]
		public Action InitialisedCallback;

		[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
		[Cpp2IlInjected.Token(Token = "0x40016C7")]
		private TaskAwaiter<bool> _003C_003Eu__1;

		[Cpp2IlInjected.Token(Token = "0x6001796")]
		[Cpp2IlInjected.Address(RVA = "0x4B9440", Offset = "0x4B8440", VA = "0x1804B9440", Slot = "4")]
		private void MoveNext()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001797")]
		[Cpp2IlInjected.Address(RVA = "0x4B97D0", Offset = "0x4B87D0", VA = "0x1804B97D0", Slot = "5")]
		[DebuggerHidden]
		private void SetStateMachine(IAsyncStateMachine stateMachine)
		{
		}
	}

	[StructLayout(3)]
	[Cpp2IlInjected.Token(Token = "0x2000438")]
	[CompilerGenerated]
	private struct _003CInitialiseMultiplayServerAsync_003Ed__48 : IAsyncStateMachine
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40016C8")]
		public int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40016C9")]
		public AsyncVoidMethodBuilder _003C_003Et__builder;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40016CA")]
		public UnityServicesManager _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40016CB")]
		public string profileName;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x40016CC")]
		public InitialiseFlags initialiseFlags;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x40016CD")]
		public Action InitialisedCallback;

		[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
		[Cpp2IlInjected.Token(Token = "0x40016CE")]
		private TaskAwaiter<bool> _003C_003Eu__1;

		[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
		[Cpp2IlInjected.Token(Token = "0x40016CF")]
		private TaskAwaiter _003C_003Eu__2;

		[Cpp2IlInjected.Token(Token = "0x6001798")]
		[Cpp2IlInjected.Address(RVA = "0x4B98B0", Offset = "0x4B88B0", VA = "0x1804B98B0", Slot = "4")]
		private void MoveNext()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001799")]
		[Cpp2IlInjected.Address(RVA = "0x4B97D0", Offset = "0x4B87D0", VA = "0x1804B97D0", Slot = "5")]
		[DebuggerHidden]
		private void SetStateMachine(IAsyncStateMachine stateMachine)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x40016A2")]
	public const string SERVICE_ENVIRONMENT = "production";

	[Cpp2IlInjected.Token(Token = "0x40016A3")]
	public const string ENVIRONMENT_KEY = "com.unity.services.core.environment-name";

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40016A4")]
	[SerializeField]
	private GameObject LobbyDebugMenuPrefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40016A5")]
	[SerializeField]
	private bool CrossplayEnabledByDefault;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40016A6")]
	[SerializeField]
	private string CrossplayEnabledKey;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40016A7")]
	private bool crossplayPlayerEnabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x31")]
	[Cpp2IlInjected.Token(Token = "0x40016A8")]
	private bool crossplayRemoteEnabled;

	[Cpp2IlInjected.Token(Token = "0x40016AD")]
	private static UnityServicesManager instance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40016AE")]
	private MultiplayQoSWrapper qosWrapper;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40016AF")]
	private MatchmakingManager matchmakingManager;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40016B0")]
	private MultiplayAllocationService allocationService;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40016B1")]
	private MultiplayServerQueryService serverQueryService;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40016B2")]
	[SerializeField]
	private UnityServicesEnvironmentSettings environmentSettings;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40016B3")]
	private bool initialConfigFetch;

	[Cpp2IlInjected.Token(Token = "0x170001EE")]
	public bool IsCrossplayEnabled
	{
		[Cpp2IlInjected.Token(Token = "0x6001776")]
		[Cpp2IlInjected.Address(RVA = "0x4B6A70", Offset = "0x4B5A70", VA = "0x1804B6A70")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6001777")]
		[Cpp2IlInjected.Address(RVA = "0x4B6A80", Offset = "0x4B5A80", VA = "0x1804B6A80")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001EF")]
	public bool ServicesInitialised
	{
		[Cpp2IlInjected.Token(Token = "0x6001778")]
		[Cpp2IlInjected.Address(RVA = "0x4B6A90", Offset = "0x4B5A90", VA = "0x1804B6A90")]
		[CompilerGenerated]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6001779")]
		[Cpp2IlInjected.Address(RVA = "0x4B6AA0", Offset = "0x4B5AA0", VA = "0x1804B6AA0")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001F0")]
	public bool MatchmakingInitialised
	{
		[Cpp2IlInjected.Token(Token = "0x600177A")]
		[Cpp2IlInjected.Address(RVA = "0x4B6AB0", Offset = "0x4B5AB0", VA = "0x1804B6AB0")]
		[CompilerGenerated]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x600177B")]
		[Cpp2IlInjected.Address(RVA = "0x4B6AC0", Offset = "0x4B5AC0", VA = "0x1804B6AC0")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001F1")]
	public string ProfileName
	{
		[Cpp2IlInjected.Token(Token = "0x600177C")]
		[Cpp2IlInjected.Address(RVA = "0x4B6AD0", Offset = "0x4B5AD0", VA = "0x1804B6AD0")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x600177D")]
		[Cpp2IlInjected.Address(RVA = "0x4B6AE0", Offset = "0x4B5AE0", VA = "0x1804B6AE0")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001F2")]
	public string PlayerId
	{
		[Cpp2IlInjected.Token(Token = "0x600177E")]
		[Cpp2IlInjected.Address(RVA = "0x3BED90", Offset = "0x3BDD90", VA = "0x1803BED90")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x600177F")]
		[Cpp2IlInjected.Address(RVA = "0x3CB880", Offset = "0x3CA880", VA = "0x1803CB880")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001F3")]
	public static UnityServicesManager Instance
	{
		[Cpp2IlInjected.Token(Token = "0x6001780")]
		[Cpp2IlInjected.Address(RVA = "0x4B6AF0", Offset = "0x4B5AF0", VA = "0x1804B6AF0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001F4")]
	public MatchmakingManager MatchmakingManager
	{
		[Cpp2IlInjected.Token(Token = "0x6001781")]
		[Cpp2IlInjected.Address(RVA = "0x4B6D30", Offset = "0x4B5D30", VA = "0x1804B6D30")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001F5")]
	public MultiplayQoSWrapper QosWrapper
	{
		[Cpp2IlInjected.Token(Token = "0x6001782")]
		[Cpp2IlInjected.Address(RVA = "0x4B6DE0", Offset = "0x4B5DE0", VA = "0x1804B6DE0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001F6")]
	public MultiplayServerQueryService ServerQueryService
	{
		[Cpp2IlInjected.Token(Token = "0x6001783")]
		[Cpp2IlInjected.Address(RVA = "0x4B6E90", Offset = "0x4B5E90", VA = "0x1804B6E90")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001F7")]
	public MultiplayAllocationService AllocationManager
	{
		[Cpp2IlInjected.Token(Token = "0x6001784")]
		[Cpp2IlInjected.Address(RVA = "0x4B6F40", Offset = "0x4B5F40", VA = "0x1804B6F40")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001785")]
	[Cpp2IlInjected.Address(RVA = "0x4B6FF0", Offset = "0x4B5FF0", VA = "0x1804B6FF0")]
	public void InitialiseMatchmakerClient(InitialiseFlags initialiseFlags, Action InitialisedCallback, string multiplayFleetId, string profileName)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001786")]
	[Cpp2IlInjected.Address(RVA = "0x4B7160", Offset = "0x4B6160", VA = "0x1804B7160")]
	public void InitialiseMultiplayServer(InitialiseFlags initialiseFlags, Action InitialisedCallback, string profileName)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001787")]
	[Cpp2IlInjected.Address(RVA = "0x4B72C0", Offset = "0x4B62C0", VA = "0x1804B72C0")]
	[AsyncStateMachine(typeof(_003CInitialiseUnityServicesAsync_003Ed__46))]
	private Task<bool> InitialiseUnityServicesAsync(string profileName)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001788")]
	[Cpp2IlInjected.Address(RVA = "0x4B73B0", Offset = "0x4B63B0", VA = "0x1804B73B0")]
	[AsyncStateMachine(typeof(_003CInitialiseMatchmakerClientAsync_003Ed__47))]
	private void InitialiseMatchmakerClientAsync(InitialiseFlags initialiseFlags, Action InitialisedCallback, string multiplayFleetId, string profileName)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001789")]
	[Cpp2IlInjected.Address(RVA = "0x4B74C0", Offset = "0x4B64C0", VA = "0x1804B74C0")]
	[AsyncStateMachine(typeof(_003CInitialiseMultiplayServerAsync_003Ed__48))]
	private void InitialiseMultiplayServerAsync(InitialiseFlags initialiseFlags, Action InitialisedCallback, string profileName)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600178A")]
	[Cpp2IlInjected.Address(RVA = "0x4B75C0", Offset = "0x4B65C0", VA = "0x1804B75C0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600178B")]
	[Cpp2IlInjected.Address(RVA = "0x4B7DD0", Offset = "0x4B6DD0", VA = "0x1804B7DD0")]
	private void OnPrimaryUserSignedIn(LocalID mainLocalId)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600178C")]
	[Cpp2IlInjected.Address(RVA = "0x4B8330", Offset = "0x4B7330", VA = "0x1804B8330")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600178D")]
	[Cpp2IlInjected.Address(RVA = "0x4B8420", Offset = "0x4B7420", VA = "0x1804B8420")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600178E")]
	[Cpp2IlInjected.Address(RVA = "0x4B6A70", Offset = "0x4B5A70", VA = "0x1804B6A70")]
	public bool GetPlayerCrossplaySetting()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600178F")]
	[Cpp2IlInjected.Address(RVA = "0x4B8600", Offset = "0x4B7600", VA = "0x1804B8600")]
	public void SetPlayerCrossplaySetting(bool value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001790")]
	[Cpp2IlInjected.Address(RVA = "0x4B86C0", Offset = "0x4B76C0", VA = "0x1804B86C0")]
	public void SavePlayerCrossplaySetting()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001791")]
	[Cpp2IlInjected.Address(RVA = "0x4B8740", Offset = "0x4B7740", VA = "0x1804B8740")]
	public void LoadPlayerCrossplaySetting()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001792")]
	[Cpp2IlInjected.Address(RVA = "0x4B87A0", Offset = "0x4B77A0", VA = "0x1804B87A0")]
	public void ResetCrossplaySetting()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001793")]
	[Cpp2IlInjected.Address(RVA = "0x4B8830", Offset = "0x4B7830", VA = "0x1804B8830")]
	public UnityServicesManager()
	{
	}
}
