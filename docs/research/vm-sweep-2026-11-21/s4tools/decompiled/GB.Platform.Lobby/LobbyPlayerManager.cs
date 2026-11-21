using System;
using System.Collections.Generic;
using System.Runtime.CompilerServices;
using CS.CorePlatform;
using Coatsink.Platform.Systems.User;
using Cpp2IlInjected;
using GB.Platform.Lobby.Messages;
using UnityEngine;

namespace GB.Platform.Lobby;

[Cpp2IlInjected.Token(Token = "0x2000568")]
public class LobbyPlayerManager : LobbyPart
{
	[Cpp2IlInjected.Token(Token = "0x2000569")]
	public enum Permission
	{
		[Cpp2IlInjected.Token(Token = "0x4001C27")]
		Out,
		[Cpp2IlInjected.Token(Token = "0x4001C28")]
		Requesting,
		[Cpp2IlInjected.Token(Token = "0x4001C29")]
		In,
		[Cpp2IlInjected.Token(Token = "0x4001C2A")]
		Leaving
	}

	[Cpp2IlInjected.Token(Token = "0x200056A")]
	public class AllowanceCarrier
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001C2B")]
		private int _playerID;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001C2C")]
		private Permission[] _totalAllowedPlayers;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001C2D")]
		private string[] _names;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001C2E")]
		private OnlineID[] _ids;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4001C2F")]
		private int _joinedCached;

		[Cpp2IlInjected.Token(Token = "0x170002C7")]
		public int PlayerID
		{
			[Cpp2IlInjected.Token(Token = "0x6001FA3")]
			[Cpp2IlInjected.Address(RVA = "0x3DE4C0", Offset = "0x3DD4C0", VA = "0x1803DE4C0")]
			get
			{
				return default(int);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170002C8")]
		public int TotalAllowed
		{
			[Cpp2IlInjected.Token(Token = "0x6001FA4")]
			[Cpp2IlInjected.Address(RVA = "0x3E6970", Offset = "0x3E5970", VA = "0x1803E6970")]
			get
			{
				return default(int);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170002C9")]
		public int TotalJoined
		{
			[Cpp2IlInjected.Token(Token = "0x6001FA6")]
			[Cpp2IlInjected.Address(RVA = "0x482C30", Offset = "0x481C30", VA = "0x180482C30")]
			get
			{
				return default(int);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001FA5")]
		[Cpp2IlInjected.Address(RVA = "0x581720", Offset = "0x580720", VA = "0x180581720")]
		public AllowanceCarrier(int PlayerID, int Max)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001FA7")]
		[Cpp2IlInjected.Address(RVA = "0x581930", Offset = "0x580930", VA = "0x180581930")]
		public int IDController(OnlineID id)
		{
			return default(int);
		}

		[Cpp2IlInjected.Token(Token = "0x6001FA8")]
		[Cpp2IlInjected.Address(RVA = "0x581A40", Offset = "0x580A40", VA = "0x180581A40")]
		public bool HasPlayerID(int playerID)
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001FA9")]
		[Cpp2IlInjected.Address(RVA = "0x581A80", Offset = "0x580A80", VA = "0x180581A80")]
		public Permission GetAllowedPlayerID(int playerID)
		{
			return default(Permission);
		}

		[Cpp2IlInjected.Token(Token = "0x6001FAA")]
		[Cpp2IlInjected.Address(RVA = "0x581AC0", Offset = "0x580AC0", VA = "0x180581AC0")]
		public Permission GetAllowed(int controller)
		{
			return default(Permission);
		}

		[Cpp2IlInjected.Token(Token = "0x6001FAB")]
		[Cpp2IlInjected.Address(RVA = "0x581B00", Offset = "0x580B00", VA = "0x180581B00")]
		public bool SetAllowed(int controller, Permission value, string name, OnlineID id)
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001FAC")]
		[Cpp2IlInjected.Address(RVA = "0x581C10", Offset = "0x580C10", VA = "0x180581C10")]
		public int GetNumber(int controller)
		{
			return default(int);
		}

		[Cpp2IlInjected.Token(Token = "0x6001FAD")]
		[Cpp2IlInjected.Address(RVA = "0x581C80", Offset = "0x580C80", VA = "0x180581C80")]
		public string GetName(int controller)
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x6001FAE")]
		[Cpp2IlInjected.Address(RVA = "0x581CB0", Offset = "0x580CB0", VA = "0x180581CB0")]
		public OnlineID GetOnlineID(int controller)
		{
			return default(OnlineID);
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001C16")]
	private BasePlatformManager _managerCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001C17")]
	private Dictionary<BaseUserInfo, AllowanceCarrier> _playerAllowance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001C18")]
	private int _totalCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001C19")]
	private string _leaveReason;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001C1A")]
	private int _maxAllawed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001C1B")]
	private JoinRequest _joinMessage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001C1C")]
	private JoinUpdate _joinUpdate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001C1D")]
	private JoinRequest _kickMessage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001C1E")]
	private LobbySnapshot _lobbyPlayerStates;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001C25")]
	private bool _drawInspector;

	[Cpp2IlInjected.Token(Token = "0x170002C4")]
	public int TotalCache
	{
		[Cpp2IlInjected.Token(Token = "0x6001F70")]
		[Cpp2IlInjected.Address(RVA = "0x529950", Offset = "0x528950", VA = "0x180529950")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002C5")]
	public string LeaveReason
	{
		[Cpp2IlInjected.Token(Token = "0x6001F71")]
		[Cpp2IlInjected.Address(RVA = "0x5777F0", Offset = "0x5767F0", VA = "0x1805777F0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6001F72")]
		[Cpp2IlInjected.Address(RVA = "0x577800", Offset = "0x576800", VA = "0x180577800")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002C6")]
	public int MaxAllawed
	{
		[Cpp2IlInjected.Token(Token = "0x6001F73")]
		[Cpp2IlInjected.Address(RVA = "0x3CF580", Offset = "0x3CE580", VA = "0x1803CF580")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6001F74")]
		[Cpp2IlInjected.Address(RVA = "0x577810", Offset = "0x576810", VA = "0x180577810")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400004B")]
	public static event Action<int> OnMeJoined
	{
		[Cpp2IlInjected.Token(Token = "0x6001F75")]
		[Cpp2IlInjected.Address(RVA = "0x577960", Offset = "0x576960", VA = "0x180577960")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001F76")]
		[Cpp2IlInjected.Address(RVA = "0x577AA0", Offset = "0x576AA0", VA = "0x180577AA0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400004C")]
	public static event Action<BaseUserInfo, int, bool, OnlineID> OnAllawanceChange
	{
		[Cpp2IlInjected.Token(Token = "0x6001F77")]
		[Cpp2IlInjected.Address(RVA = "0x577BE0", Offset = "0x576BE0", VA = "0x180577BE0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001F78")]
		[Cpp2IlInjected.Address(RVA = "0x577D20", Offset = "0x576D20", VA = "0x180577D20")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400004D")]
	public static event Action<BaseUserInfo, int> OnPlayerJoined
	{
		[Cpp2IlInjected.Token(Token = "0x6001F79")]
		[Cpp2IlInjected.Address(RVA = "0x577E60", Offset = "0x576E60", VA = "0x180577E60")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001F7A")]
		[Cpp2IlInjected.Address(RVA = "0x577FA0", Offset = "0x576FA0", VA = "0x180577FA0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400004E")]
	public static event Action<BaseUserInfo, int> OnPlayerAllowed
	{
		[Cpp2IlInjected.Token(Token = "0x6001F7B")]
		[Cpp2IlInjected.Address(RVA = "0x5780E0", Offset = "0x5770E0", VA = "0x1805780E0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001F7C")]
		[Cpp2IlInjected.Address(RVA = "0x578220", Offset = "0x577220", VA = "0x180578220")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400004F")]
	public static event Action<BaseUserInfo> OnPlayerLeft
	{
		[Cpp2IlInjected.Token(Token = "0x6001F7D")]
		[Cpp2IlInjected.Address(RVA = "0x578360", Offset = "0x577360", VA = "0x180578360")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001F7E")]
		[Cpp2IlInjected.Address(RVA = "0x5784A0", Offset = "0x5774A0", VA = "0x1805784A0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000050")]
	public static event Action OnNoRoomForMe
	{
		[Cpp2IlInjected.Token(Token = "0x6001F7F")]
		[Cpp2IlInjected.Address(RVA = "0x5785E0", Offset = "0x5775E0", VA = "0x1805785E0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001F80")]
		[Cpp2IlInjected.Address(RVA = "0x578690", Offset = "0x577690", VA = "0x180578690")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001F6F")]
	[Cpp2IlInjected.Address(RVA = "0x577750", Offset = "0x576750", VA = "0x180577750")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F81")]
	[Cpp2IlInjected.Address(RVA = "0x578740", Offset = "0x577740", VA = "0x180578740")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F82")]
	[Cpp2IlInjected.Address(RVA = "0x578D90", Offset = "0x577D90", VA = "0x180578D90")]
	private void RecievedCompleteLobbyStateRequest(BaseUserInfo arg1, JoinRequest arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F83")]
	[Cpp2IlInjected.Address(RVA = "0x578DC0", Offset = "0x577DC0", VA = "0x180578DC0")]
	public void UpdateMessageUserInfo()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F84")]
	[Cpp2IlInjected.Address(RVA = "0x579060", Offset = "0x578060", VA = "0x180579060", Slot = "4")]
	public override void ClearData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F85")]
	[Cpp2IlInjected.Address(RVA = "0x5790B0", Offset = "0x5780B0", VA = "0x1805790B0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F86")]
	[Cpp2IlInjected.Address(RVA = "0x579520", Offset = "0x578520", VA = "0x180579520")]
	private void PlatformEvents_OnLobbyNewHostEvent(BaseUserInfo info)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F87")]
	[Cpp2IlInjected.Address(RVA = "0x579CC0", Offset = "0x578CC0", VA = "0x180579CC0")]
	private void PlatformEvents_OnLobbyUserJoinedEvent(BaseUserInfo info)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F88")]
	[Cpp2IlInjected.Address(RVA = "0x579D20", Offset = "0x578D20", VA = "0x180579D20")]
	private void PlatformEvents_OnLobbyUserLeftEvent(BaseUserInfo info)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F89")]
	[Cpp2IlInjected.Address(RVA = "0x57A010", Offset = "0x579010", VA = "0x18057A010")]
	private void RecievedJoinRequest(BaseUserInfo user, JoinRequest message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F8A")]
	[Cpp2IlInjected.Address(RVA = "0x57AA90", Offset = "0x579A90", VA = "0x18057AA90")]
	private bool TryJoin(JoinRequest message)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001F8B")]
	[Cpp2IlInjected.Address(RVA = "0x57ADC0", Offset = "0x579DC0", VA = "0x18057ADC0")]
	private void ResendAllPermits(BaseUserInfo user, LobbyMessage message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F8C")]
	[Cpp2IlInjected.Address(RVA = "0x57B400", Offset = "0x57A400", VA = "0x18057B400")]
	private void OnUpdateRecieved(BaseUserInfo user, JoinUpdate message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F8D")]
	[Cpp2IlInjected.Address(RVA = "0x57B5E0", Offset = "0x57A5E0", VA = "0x18057B5E0")]
	private void SendLobbySnapshot(BaseUserInfo wantsUpdate)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F8E")]
	[Cpp2IlInjected.Address(RVA = "0x57C050", Offset = "0x57B050", VA = "0x18057C050")]
	private void RecievedCompleteState(BaseUserInfo user, LobbySnapshot message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F8F")]
	[Cpp2IlInjected.Address(RVA = "0x57C560", Offset = "0x57B560", VA = "0x18057C560")]
	private void RecievedJoinPermited(BaseUserInfo user, JoinRequest message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F90")]
	[Cpp2IlInjected.Address(RVA = "0x57CB10", Offset = "0x57BB10", VA = "0x18057CB10")]
	private void PermissionChanged(BaseUserInfo user, int controller, bool allowed, string name, string reason, OnlineID id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F91")]
	[Cpp2IlInjected.Address(RVA = "0x57DB60", Offset = "0x57CB60", VA = "0x18057DB60")]
	private int FindUnusedPlayerID()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001F92")]
	[Cpp2IlInjected.Address(RVA = "0x57DCC0", Offset = "0x57CCC0", VA = "0x18057DCC0")]
	public void RequestSlot(int playerID, bool join, bool forceSend = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F93")]
	[Cpp2IlInjected.Address(RVA = "0x57EB00", Offset = "0x57DB00", VA = "0x18057EB00")]
	public Permission GetPermission(BaseUserInfo user, int controller)
	{
		return default(Permission);
	}

	[Cpp2IlInjected.Token(Token = "0x6001F94")]
	[Cpp2IlInjected.Address(RVA = "0x57EC10", Offset = "0x57DC10", VA = "0x18057EC10")]
	public Permission GetPermission(int playerID)
	{
		return default(Permission);
	}

	[Cpp2IlInjected.Token(Token = "0x6001F95")]
	[Cpp2IlInjected.Address(RVA = "0x57EEB0", Offset = "0x57DEB0", VA = "0x18057EEB0")]
	public bool GetPermission(BaseUserInfo user)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001F96")]
	[Cpp2IlInjected.Address(RVA = "0x57EFA0", Offset = "0x57DFA0", VA = "0x18057EFA0")]
	public bool IAmIn()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001F97")]
	[Cpp2IlInjected.Address(RVA = "0x57F0E0", Offset = "0x57E0E0", VA = "0x18057F0E0")]
	public Dictionary<BaseUserInfo, AllowanceCarrier>.Enumerator GetPlayerEnumer()
	{
		return default(Dictionary<BaseUserInfo, AllowanceCarrier>.Enumerator);
	}

	[Cpp2IlInjected.Token(Token = "0x6001F98")]
	[Cpp2IlInjected.Address(RVA = "0x57F170", Offset = "0x57E170", VA = "0x18057F170")]
	public int GetPlayerCount()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001F99")]
	[Cpp2IlInjected.Address(RVA = "0x57F1B0", Offset = "0x57E1B0", VA = "0x18057F1B0")]
	public int GetBeastCount()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001F9A")]
	[Cpp2IlInjected.Address(RVA = "0x57F2C0", Offset = "0x57E2C0", VA = "0x18057F2C0")]
	public int GetPlayerNumber(BaseUserInfo user, int controller)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001F9B")]
	[Cpp2IlInjected.Address(RVA = "0x57F410", Offset = "0x57E410", VA = "0x18057F410")]
	public int GetPlayerMain(BaseUserInfo user)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001F9C")]
	[Cpp2IlInjected.Address(RVA = "0x57F620", Offset = "0x57E620", VA = "0x18057F620")]
	public string GetPlayerName(BaseUserInfo user, int controller)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001F9D")]
	[Cpp2IlInjected.Address(RVA = "0x57F840", Offset = "0x57E840", VA = "0x18057F840")]
	public OnlineID GetPlayerOnlineID(BaseUserInfo user, int controller)
	{
		return default(OnlineID);
	}

	[Cpp2IlInjected.Token(Token = "0x6001F9E")]
	[Cpp2IlInjected.Address(RVA = "0x57F9F0", Offset = "0x57E9F0", VA = "0x18057F9F0")]
	public int GetPlayerID(BaseUserInfo user)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001F9F")]
	[Cpp2IlInjected.Address(RVA = "0x57FAE0", Offset = "0x57EAE0", VA = "0x18057FAE0")]
	public List<int> GetPlayerControllers(BaseUserInfo user)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001FA0")]
	[Cpp2IlInjected.Address(RVA = "0x57FD00", Offset = "0x57ED00", VA = "0x18057FD00")]
	public void KickUser(BaseUserInfo user, int controllerID)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FA1")]
	[Cpp2IlInjected.Address(RVA = "0x5800D0", Offset = "0x57F0D0", VA = "0x1805800D0", Slot = "5")]
	public override void DrawInspector()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FA2")]
	[Cpp2IlInjected.Address(RVA = "0x581630", Offset = "0x580630", VA = "0x180581630")]
	public LobbyPlayerManager()
	{
	}
}
