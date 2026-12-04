using System.Collections.Generic;
using System.Runtime.CompilerServices;
using CoreNet.Messaging.Messages;
using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace CoreNet.Components.Server;

[Cpp2IlInjected.Token(Token = "0x20003FC")]
public class NetServerSceneManager : NetComponent
{
	[Cpp2IlInjected.Token(Token = "0x20003FD")]
	public enum ServerLoadState
	{
		[Cpp2IlInjected.Token(Token = "0x40015E0")]
		LoadingScene,
		[Cpp2IlInjected.Token(Token = "0x40015E1")]
		WaitingReservedConnection,
		[Cpp2IlInjected.Token(Token = "0x40015E2")]
		WaitingClientsLoad,
		[Cpp2IlInjected.Token(Token = "0x40015E3")]
		WaitingClietsReady,
		[Cpp2IlInjected.Token(Token = "0x40015E4")]
		Complete
	}

	[Cpp2IlInjected.Token(Token = "0x20003FE")]
	public delegate void OnClientLoadedScene(NetworkConnection conn, NetMember member);

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40015D7")]
	public int expectedNumPlayers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40015D8")]
	private NetworkManager _UNetManager;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40015D9")]
	private ServerLoadState _loadState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40015DA")]
	private List<NetMember> _waitingCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40015DB")]
	private float LOAD_TIME_MAX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x40015DC")]
	private float READY_TIME_MAX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40015DD")]
	private float KICK_TIME_BOOST;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x40015DE")]
	private float timer;

	[Cpp2IlInjected.Token(Token = "0x170001AC")]
	public ServerLoadState LoadState
	{
		[Cpp2IlInjected.Token(Token = "0x6001569")]
		[Cpp2IlInjected.Address(RVA = "0x482C30", Offset = "0x481C30", VA = "0x180482C30")]
		get
		{
			return default(ServerLoadState);
		}
		[Cpp2IlInjected.Token(Token = "0x600156A")]
		[Cpp2IlInjected.Address(RVA = "0x49B820", Offset = "0x49A820", VA = "0x18049B820")]
		protected set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000039")]
	public static event OnClientLoadedScene OnClientLoaded
	{
		[Cpp2IlInjected.Token(Token = "0x6001566")]
		[Cpp2IlInjected.Address(RVA = "0x49B680", Offset = "0x49A680", VA = "0x18049B680")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001567")]
		[Cpp2IlInjected.Address(RVA = "0x49B730", Offset = "0x49A730", VA = "0x18049B730")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001568")]
	[Cpp2IlInjected.Address(RVA = "0x49B7E0", Offset = "0x49A7E0", VA = "0x18049B7E0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600156B")]
	[Cpp2IlInjected.Address(RVA = "0x49B8E0", Offset = "0x49A8E0", VA = "0x18049B8E0")]
	private new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600156C")]
	[Cpp2IlInjected.Address(RVA = "0x49BBF0", Offset = "0x49ABF0", VA = "0x18049BBF0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600156D")]
	[Cpp2IlInjected.Address(RVA = "0x49BC70", Offset = "0x49AC70", VA = "0x18049BC70")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600156E")]
	[Cpp2IlInjected.Address(RVA = "0x49BEC0", Offset = "0x49AEC0", VA = "0x18049BEC0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600156F")]
	[Cpp2IlInjected.Address(RVA = "0x49BF60", Offset = "0x49AF60", VA = "0x18049BF60")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001570")]
	[Cpp2IlInjected.Address(RVA = "0x49C000", Offset = "0x49B000", VA = "0x18049C000")]
	private void OnNetMemberAdded(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001571")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnNetMemberUpdated(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001572")]
	[Cpp2IlInjected.Address(RVA = "0x49C4B0", Offset = "0x49B4B0", VA = "0x18049C4B0")]
	private void OnNetMemberRemoved(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001573")]
	[Cpp2IlInjected.Address(RVA = "0x49C4C0", Offset = "0x49B4C0", VA = "0x18049C4C0")]
	private void OnClientSceneLoaded(NetSceneMessage message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001574")]
	[Cpp2IlInjected.Address(RVA = "0x49C4F0", Offset = "0x49B4F0", VA = "0x18049C4F0")]
	private void TrySetMemberLoaded(NetworkConnection conn, string scene)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001575")]
	[Cpp2IlInjected.Address(RVA = "0x49C4B0", Offset = "0x49B4B0", VA = "0x18049C4B0")]
	private void OnReadyUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001576")]
	[Cpp2IlInjected.Address(RVA = "0x49C9D0", Offset = "0x49B9D0", VA = "0x18049C9D0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001577")]
	[Cpp2IlInjected.Address(RVA = "0x49CA60", Offset = "0x49BA60", VA = "0x18049CA60")]
	public void DisconnectWaitingPlayers()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001578")]
	[Cpp2IlInjected.Address(RVA = "0x49D1B0", Offset = "0x49C1B0", VA = "0x18049D1B0")]
	private void OnSceneLoaded()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001579")]
	[Cpp2IlInjected.Address(RVA = "0x49D240", Offset = "0x49C240", VA = "0x18049D240")]
	public void ChangeScene(string sceneName)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600157A")]
	[Cpp2IlInjected.Address(RVA = "0x49D450", Offset = "0x49C450", VA = "0x18049D450")]
	public void CheckState()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600157B")]
	[Cpp2IlInjected.Address(RVA = "0x49D930", Offset = "0x49C930", VA = "0x18049D930")]
	private bool IsWaitingPlayerConnection()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600157C")]
	[Cpp2IlInjected.Address(RVA = "0x49DB30", Offset = "0x49CB30", VA = "0x18049DB30")]
	private bool IsWaitingPlayersReady(List<NetMember> waitingList)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600157D")]
	[Cpp2IlInjected.Address(RVA = "0x49E350", Offset = "0x49D350", VA = "0x18049E350")]
	private bool IsWaitingClientLoads(List<NetMember> waitingList)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600157E")]
	[Cpp2IlInjected.Address(RVA = "0x49EB10", Offset = "0x49DB10", VA = "0x18049EB10")]
	public NetServerSceneManager()
	{
	}
}
