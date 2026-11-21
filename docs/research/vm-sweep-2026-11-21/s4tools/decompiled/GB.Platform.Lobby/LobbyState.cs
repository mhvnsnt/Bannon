using System;
using System.Runtime.CompilerServices;
using CS.CorePlatform;
using Coatsink.UnityServices.Matchmaking;
using Cpp2IlInjected;
using GB.Gamemodes;
using GB.Platform.Lobby.Messages;
using UnityEngine;

namespace GB.Platform.Lobby;

[Cpp2IlInjected.Token(Token = "0x200056E")]
public class LobbyState : LobbyPart
{
	[Cpp2IlInjected.Token(Token = "0x200056F")]
	[Flags]
	public enum State
	{
		[Cpp2IlInjected.Token(Token = "0x4001C46")]
		Unknown = 0,
		[Cpp2IlInjected.Token(Token = "0x4001C47")]
		Ready = 1,
		[Cpp2IlInjected.Token(Token = "0x4001C48")]
		InGame = 2,
		[Cpp2IlInjected.Token(Token = "0x4001C49")]
		Joinable = 4,
		[Cpp2IlInjected.Token(Token = "0x4001C4A")]
		Editable = 8,
		[Cpp2IlInjected.Token(Token = "0x4001C4B")]
		Matching = 0x10
	}

	[Cpp2IlInjected.Token(Token = "0x2000570")]
	public static class SetStates
	{
		[Cpp2IlInjected.Token(Token = "0x4001C4C")]
		public const State Searching = State.Ready | State.Matching;

		[Cpp2IlInjected.Token(Token = "0x4001C4D")]
		public const State Playing = State.Ready | State.InGame;

		[Cpp2IlInjected.Token(Token = "0x4001C4E")]
		public const State LobbyIdle = State.Ready | State.Joinable | State.Editable;

		[Cpp2IlInjected.Token(Token = "0x4001C4F")]
		public const State LobbyCountdown = State.Ready | State.Joinable | State.Editable | State.Matching;
	}

	[Cpp2IlInjected.Token(Token = "0x2000571")]
	public enum Game
	{
		[Cpp2IlInjected.Token(Token = "0x4001C51")]
		Unknown,
		[Cpp2IlInjected.Token(Token = "0x4001C52")]
		Menu,
		[Cpp2IlInjected.Token(Token = "0x4001C53")]
		Local,
		[Cpp2IlInjected.Token(Token = "0x4001C54")]
		Online,
		[Cpp2IlInjected.Token(Token = "0x4001C55")]
		Wireless
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001C39")]
	private LobbyMessage _pergeMessage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001C3A")]
	private ClientReadyToJoinMessage _clientReadyToJoinMessage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001C3B")]
	private BaseUserInfo _hostCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001C3C")]
	private State _lobbyState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001C3D")]
	private string _IP;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001C3E")]
	private int _port;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001C3F")]
	private LobbyInfo _message;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001C40")]
	private JoinGameEvent joinMessage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001C41")]
	private Game _selfState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x4001C42")]
	private GameModeEnum _mode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001C43")]
	private bool _private;

	[Cpp2IlInjected.FieldOffset(Offset = "0x89")]
	[Cpp2IlInjected.Token(Token = "0x4001C44")]
	private bool _drawInspector;

	[Cpp2IlInjected.Token(Token = "0x170002CA")]
	public BaseUserInfo Host
	{
		[Cpp2IlInjected.Token(Token = "0x6001FC5")]
		[Cpp2IlInjected.Address(RVA = "0x582E30", Offset = "0x581E30", VA = "0x180582E30")]
		get
		{
			return default(BaseUserInfo);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002CB")]
	public State CurrentState
	{
		[Cpp2IlInjected.Token(Token = "0x6001FC6")]
		[Cpp2IlInjected.Address(RVA = "0x56D870", Offset = "0x56C870", VA = "0x18056D870")]
		get
		{
			return default(State);
		}
		[Cpp2IlInjected.Token(Token = "0x6001FC7")]
		[Cpp2IlInjected.Address(RVA = "0x582E50", Offset = "0x581E50", VA = "0x180582E50")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002CC")]
	public string IP
	{
		[Cpp2IlInjected.Token(Token = "0x6001FC8")]
		[Cpp2IlInjected.Address(RVA = "0x5772C0", Offset = "0x5762C0", VA = "0x1805772C0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6001FC9")]
		[Cpp2IlInjected.Address(RVA = "0x582F40", Offset = "0x581F40", VA = "0x180582F40")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002CD")]
	public int Port
	{
		[Cpp2IlInjected.Token(Token = "0x6001FCA")]
		[Cpp2IlInjected.Address(RVA = "0x582F50", Offset = "0x581F50", VA = "0x180582F50")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6001FCB")]
		[Cpp2IlInjected.Address(RVA = "0x582F60", Offset = "0x581F60", VA = "0x180582F60")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002CE")]
	public Game SelfState
	{
		[Cpp2IlInjected.Token(Token = "0x6001FCC")]
		[Cpp2IlInjected.Address(RVA = "0x582F70", Offset = "0x581F70", VA = "0x180582F70")]
		get
		{
			return default(Game);
		}
		[Cpp2IlInjected.Token(Token = "0x6001FCD")]
		[Cpp2IlInjected.Address(RVA = "0x582F80", Offset = "0x581F80", VA = "0x180582F80")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002CF")]
	public GameModeEnum Mode
	{
		[Cpp2IlInjected.Token(Token = "0x6001FCE")]
		[Cpp2IlInjected.Address(RVA = "0x41ED60", Offset = "0x41DD60", VA = "0x18041ED60")]
		get
		{
			return default(GameModeEnum);
		}
		[Cpp2IlInjected.Token(Token = "0x6001FCF")]
		[Cpp2IlInjected.Address(RVA = "0x583070", Offset = "0x582070", VA = "0x180583070")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002D0")]
	public bool Private
	{
		[Cpp2IlInjected.Token(Token = "0x6001FD0")]
		[Cpp2IlInjected.Address(RVA = "0x583080", Offset = "0x582080", VA = "0x180583080")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6001FD1")]
		[Cpp2IlInjected.Address(RVA = "0x583090", Offset = "0x582090", VA = "0x180583090")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000051")]
	public static event Action OnStateChange
	{
		[Cpp2IlInjected.Token(Token = "0x6001FBF")]
		[Cpp2IlInjected.Address(RVA = "0x582A10", Offset = "0x581A10", VA = "0x180582A10")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001FC0")]
		[Cpp2IlInjected.Address(RVA = "0x582AC0", Offset = "0x581AC0", VA = "0x180582AC0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000052")]
	public static event Action OnGameModeChange
	{
		[Cpp2IlInjected.Token(Token = "0x6001FC1")]
		[Cpp2IlInjected.Address(RVA = "0x582B70", Offset = "0x581B70", VA = "0x180582B70")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001FC2")]
		[Cpp2IlInjected.Address(RVA = "0x582C20", Offset = "0x581C20", VA = "0x180582C20")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000053")]
	public static event Action OnGameSelfStateChange
	{
		[Cpp2IlInjected.Token(Token = "0x6001FC3")]
		[Cpp2IlInjected.Address(RVA = "0x582CD0", Offset = "0x581CD0", VA = "0x180582CD0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001FC4")]
		[Cpp2IlInjected.Address(RVA = "0x582D80", Offset = "0x581D80", VA = "0x180582D80")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001FBE")]
	[Cpp2IlInjected.Address(RVA = "0x5829B0", Offset = "0x5819B0", VA = "0x1805829B0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FD2")]
	[Cpp2IlInjected.Address(RVA = "0x5830A0", Offset = "0x5820A0", VA = "0x1805830A0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FD3")]
	[Cpp2IlInjected.Address(RVA = "0x5833B0", Offset = "0x5823B0", VA = "0x1805833B0")]
	private void CheckLeaveReason()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FD4")]
	[Cpp2IlInjected.Address(RVA = "0x5836B0", Offset = "0x5826B0", VA = "0x1805836B0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FD5")]
	[Cpp2IlInjected.Address(RVA = "0x5839C0", Offset = "0x5829C0", VA = "0x1805839C0", Slot = "4")]
	public override void ClearData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FD6")]
	[Cpp2IlInjected.Address(RVA = "0x583A10", Offset = "0x582A10", VA = "0x180583A10")]
	private void HostChanged(BaseUserInfo info)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FD7")]
	[Cpp2IlInjected.Address(RVA = "0x583A30", Offset = "0x582A30", VA = "0x180583A30")]
	private void OnCreatingLobby()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FD8")]
	[Cpp2IlInjected.Address(RVA = "0x583A40", Offset = "0x582A40", VA = "0x180583A40")]
	private void OnLobbyInfoReceived(BaseUserInfo arg1, LobbyInfo arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FD9")]
	[Cpp2IlInjected.Address(RVA = "0x583C40", Offset = "0x582C40", VA = "0x180583C40")]
	private void OnLobbyRequested(BaseUserInfo arg1, LobbyMessage arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FDA")]
	[Cpp2IlInjected.Address(RVA = "0x583E30", Offset = "0x582E30", VA = "0x180583E30")]
	public void UpdateLobbyState()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FDB")]
	[Cpp2IlInjected.Address(RVA = "0x583FF0", Offset = "0x582FF0", VA = "0x180583FF0")]
	public void MatchmakingComplete(MatchmakingResult clientResult)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FDC")]
	[Cpp2IlInjected.Address(RVA = "0x584660", Offset = "0x583660", VA = "0x180584660")]
	public void SendLobbyGameEvent(BaseUserInfo user, string targetIP, int targetPort)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FDD")]
	[Cpp2IlInjected.Address(RVA = "0x5849B0", Offset = "0x5839B0", VA = "0x1805849B0")]
	public void OnLobbyGameEvent(BaseUserInfo arg1, JoinGameEvent arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FDE")]
	[Cpp2IlInjected.Address(RVA = "0x584E50", Offset = "0x583E50", VA = "0x180584E50")]
	public void TriggerReadyPerge()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FDF")]
	[Cpp2IlInjected.Address(RVA = "0x584F30", Offset = "0x583F30", VA = "0x180584F30")]
	private void OnPergeTriggered(BaseUserInfo arg1, LobbyMessage arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FE0")]
	[Cpp2IlInjected.Address(RVA = "0x5851C0", Offset = "0x5841C0", VA = "0x1805851C0")]
	private bool ShouldPurge()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001FE1")]
	[Cpp2IlInjected.Address(RVA = "0x5853E0", Offset = "0x5843E0", VA = "0x1805853E0")]
	public void IsClientReadyToJoin()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FE2")]
	[Cpp2IlInjected.Address(RVA = "0x5854C0", Offset = "0x5844C0", VA = "0x1805854C0")]
	private void OnClientReadyRequested(BaseUserInfo arg1, ClientReadyToJoinMessage arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FE3")]
	[Cpp2IlInjected.Address(RVA = "0x5855A0", Offset = "0x5845A0", VA = "0x1805855A0", Slot = "5")]
	public override void DrawInspector()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FE4")]
	[Cpp2IlInjected.Address(RVA = "0x586230", Offset = "0x585230", VA = "0x180586230")]
	public LobbyState()
	{
	}
}
