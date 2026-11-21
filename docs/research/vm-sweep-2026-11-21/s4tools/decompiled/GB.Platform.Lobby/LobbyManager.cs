using System;
using System.Runtime.CompilerServices;
using CS.CorePlatform;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Platform.Lobby;

[Cpp2IlInjected.Token(Token = "0x2000566")]
public class LobbyManager : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001C07")]
	private BaseUserInfo _userCache;

	[Cpp2IlInjected.Token(Token = "0x4001C08")]
	private static LobbyManager _instance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001C09")]
	private GameObject _objectCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001C0A")]
	private bool _completedSetup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001C0C")]
	private LobbyJoinEvents _joinEvents;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001C0D")]
	private LobbyPlayerManager _players;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001C0E")]
	private OnlineBeastSetupTracker _onlineBeasts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001C0F")]
	private LocalBeastSetupTracker _localBeasts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001C10")]
	private LocalBeastMessageSender _beastMessageSender;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001C11")]
	private LobbyVoiceStates _voiceStates;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001C12")]
	private LobbyState _lobbyStates;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4001C13")]
	private LobbyConnections _connections;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4001C14")]
	private LocalAccountManager _localAccounts;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4001C15")]
	private LobbyColourLocker _colourLocker;

	[Cpp2IlInjected.Token(Token = "0x170002B8")]
	public BaseUserInfo MeCache
	{
		[Cpp2IlInjected.Token(Token = "0x6001F54")]
		[Cpp2IlInjected.Address(RVA = "0x5764E0", Offset = "0x5754E0", VA = "0x1805764E0")]
		get
		{
			return default(BaseUserInfo);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002B9")]
	public static LobbyManager Instance
	{
		[Cpp2IlInjected.Token(Token = "0x6001F56")]
		[Cpp2IlInjected.Address(RVA = "0x576540", Offset = "0x575540", VA = "0x180576540")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002BA")]
	public GameObject LobbyObject
	{
		[Cpp2IlInjected.Token(Token = "0x6001F57")]
		[Cpp2IlInjected.Address(RVA = "0x576580", Offset = "0x575580", VA = "0x180576580")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002BB")]
	public LobbyPlayerManager Players
	{
		[Cpp2IlInjected.Token(Token = "0x6001F60")]
		[Cpp2IlInjected.Address(RVA = "0x5772C0", Offset = "0x5762C0", VA = "0x1805772C0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002BC")]
	public OnlineBeastSetupTracker OnlineBeasts
	{
		[Cpp2IlInjected.Token(Token = "0x6001F61")]
		[Cpp2IlInjected.Address(RVA = "0x517F00", Offset = "0x516F00", VA = "0x180517F00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002BD")]
	public LocalBeastSetupTracker LocalBeasts
	{
		[Cpp2IlInjected.Token(Token = "0x6001F62")]
		[Cpp2IlInjected.Address(RVA = "0x517F10", Offset = "0x516F10", VA = "0x180517F10")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002BE")]
	public LocalBeastMessageSender BeastMessageSender
	{
		[Cpp2IlInjected.Token(Token = "0x6001F63")]
		[Cpp2IlInjected.Address(RVA = "0x517F20", Offset = "0x516F20", VA = "0x180517F20")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002BF")]
	public LobbyVoiceStates VoiceStates
	{
		[Cpp2IlInjected.Token(Token = "0x6001F64")]
		[Cpp2IlInjected.Address(RVA = "0x517F30", Offset = "0x516F30", VA = "0x180517F30")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002C0")]
	public LobbyState LobbyStates
	{
		[Cpp2IlInjected.Token(Token = "0x6001F65")]
		[Cpp2IlInjected.Address(RVA = "0x46B3A0", Offset = "0x46A3A0", VA = "0x18046B3A0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002C1")]
	public LobbyConnections Connections
	{
		[Cpp2IlInjected.Token(Token = "0x6001F66")]
		[Cpp2IlInjected.Address(RVA = "0x5772D0", Offset = "0x5762D0", VA = "0x1805772D0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002C2")]
	public LocalAccountManager LocalAccounts
	{
		[Cpp2IlInjected.Token(Token = "0x6001F67")]
		[Cpp2IlInjected.Address(RVA = "0x5772E0", Offset = "0x5762E0", VA = "0x1805772E0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002C3")]
	public LobbyColourLocker ColourLocker
	{
		[Cpp2IlInjected.Token(Token = "0x6001F68")]
		[Cpp2IlInjected.Address(RVA = "0x4DF1F0", Offset = "0x4DE1F0", VA = "0x1804DF1F0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400004A")]
	private static event Action onSetupComplete
	{
		[Cpp2IlInjected.Token(Token = "0x6001F58")]
		[Cpp2IlInjected.Address(RVA = "0x5766B0", Offset = "0x5756B0", VA = "0x1805766B0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001F59")]
		[Cpp2IlInjected.Address(RVA = "0x576760", Offset = "0x575760", VA = "0x180576760")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001F55")]
	[Cpp2IlInjected.Address(RVA = "0x576500", Offset = "0x575500", VA = "0x180576500")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F5A")]
	[Cpp2IlInjected.Address(RVA = "0x576810", Offset = "0x575810", VA = "0x180576810")]
	public static void SetupAdd(Action add)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F5B")]
	[Cpp2IlInjected.Address(RVA = "0x576960", Offset = "0x575960", VA = "0x180576960")]
	public static void SetupRemove(Action remove)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F5C")]
	[Cpp2IlInjected.Address(RVA = "0x576AA0", Offset = "0x575AA0", VA = "0x180576AA0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F5D")]
	[Cpp2IlInjected.Address(RVA = "0x576E40", Offset = "0x575E40", VA = "0x180576E40")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F5E")]
	[Cpp2IlInjected.Address(RVA = "0x577000", Offset = "0x576000", VA = "0x180577000")]
	private void UpdateUser(bool change)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F5F")]
	[Cpp2IlInjected.Address(RVA = "0x577010", Offset = "0x576010", VA = "0x180577010")]
	private void UpdateUser()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F69")]
	[Cpp2IlInjected.Address(RVA = "0x5772F0", Offset = "0x5762F0", VA = "0x1805772F0")]
	private void OnPlatformInitializedEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F6A")]
	[Cpp2IlInjected.Address(RVA = "0x5775A0", Offset = "0x5765A0", VA = "0x1805775A0")]
	private void PlatformEvents_OnLobbyLeftEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F6B")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public LobbyManager()
	{
	}
}
