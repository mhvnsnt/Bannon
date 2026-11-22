using System;
using System.Collections.Generic;
using System.Runtime.CompilerServices;
using CS.CorePlatform;
using Cpp2IlInjected;
using Femur;
using GB.Platform.Lobby.Messages;
using GB.Platform.Lobby.Utils;
using GB.UI.Beasts;
using UnityEngine;

namespace GB.Platform.Lobby;

[Cpp2IlInjected.Token(Token = "0x200057A")]
public class OnlineBeastSetupTracker : LobbyPart
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001C85")]
	private List<OnlinePlayerInfomationCache> _activeBeasts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001C86")]
	private LobbyMessage _costumeRequest;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001C87")]
	private Dictionary<BaseUserInfo, OnlinePlayerInfomationCache[]> _lobbyBeasts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001C88")]
	private bool _drawInspector;

	[Cpp2IlInjected.Token(Token = "0x170002E0")]
	public int TotalActiveBeasts
	{
		[Cpp2IlInjected.Token(Token = "0x6002061")]
		[Cpp2IlInjected.Address(RVA = "0x591890", Offset = "0x590890", VA = "0x180591890")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000063")]
	public static event Action<OnlinePlayerInfomationCache, BeastUtils.PlayerState> OnStateChange
	{
		[Cpp2IlInjected.Token(Token = "0x6002057")]
		[Cpp2IlInjected.Address(RVA = "0x590C10", Offset = "0x58FC10", VA = "0x180590C10")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002058")]
		[Cpp2IlInjected.Address(RVA = "0x590D50", Offset = "0x58FD50", VA = "0x180590D50")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000064")]
	public static event Action<OnlinePlayerInfomationCache, int> OnTeamChange
	{
		[Cpp2IlInjected.Token(Token = "0x6002059")]
		[Cpp2IlInjected.Address(RVA = "0x590E90", Offset = "0x58FE90", VA = "0x180590E90")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600205A")]
		[Cpp2IlInjected.Address(RVA = "0x590FD0", Offset = "0x58FFD0", VA = "0x180590FD0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000065")]
	public static event Action<OnlinePlayerInfomationCache> OnCostumeChange
	{
		[Cpp2IlInjected.Token(Token = "0x600205B")]
		[Cpp2IlInjected.Address(RVA = "0x591110", Offset = "0x590110", VA = "0x180591110")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600205C")]
		[Cpp2IlInjected.Address(RVA = "0x591250", Offset = "0x590250", VA = "0x180591250")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000066")]
	public static event Action<OnlinePlayerInfomationCache> OnColourChange
	{
		[Cpp2IlInjected.Token(Token = "0x600205D")]
		[Cpp2IlInjected.Address(RVA = "0x591390", Offset = "0x590390", VA = "0x180591390")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600205E")]
		[Cpp2IlInjected.Address(RVA = "0x5914D0", Offset = "0x5904D0", VA = "0x1805914D0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000067")]
	public static event Action<OnlinePlayerInfomationCache, Actor.Voice> OnVoiceChange
	{
		[Cpp2IlInjected.Token(Token = "0x600205F")]
		[Cpp2IlInjected.Address(RVA = "0x591610", Offset = "0x590610", VA = "0x180591610")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002060")]
		[Cpp2IlInjected.Address(RVA = "0x591750", Offset = "0x590750", VA = "0x180591750")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002056")]
	[Cpp2IlInjected.Address(RVA = "0x590B90", Offset = "0x58FB90", VA = "0x180590B90")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002062")]
	[Cpp2IlInjected.Address(RVA = "0x5918D0", Offset = "0x5908D0", VA = "0x1805918D0")]
	public OnlinePlayerInfomationCache GetActiveBeast(int index)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002063")]
	[Cpp2IlInjected.Address(RVA = "0x591960", Offset = "0x590960", VA = "0x180591960")]
	public OnlinePlayerInfomationCache GetPlayerInfo(int playerID)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002064")]
	[Cpp2IlInjected.Address(RVA = "0x591A90", Offset = "0x590A90", VA = "0x180591A90")]
	public OnlinePlayerInfomationCache GetPlayerInfo(BaseUserInfo userInfo, int controllerID)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002065")]
	[Cpp2IlInjected.Address(RVA = "0x591B90", Offset = "0x590B90", VA = "0x180591B90")]
	public BaseUserInfo GetPlatformUserInfo(int playerID)
	{
		return default(BaseUserInfo);
	}

	[Cpp2IlInjected.Token(Token = "0x6002066")]
	[Cpp2IlInjected.Address(RVA = "0x591D00", Offset = "0x590D00", VA = "0x180591D00")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002067")]
	[Cpp2IlInjected.Address(RVA = "0x591E80", Offset = "0x590E80", VA = "0x180591E80")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002068")]
	[Cpp2IlInjected.Address(RVA = "0x591FE0", Offset = "0x590FE0", VA = "0x180591FE0", Slot = "4")]
	public override void ClearData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002069")]
	[Cpp2IlInjected.Address(RVA = "0x592160", Offset = "0x591160", VA = "0x180592160")]
	private void OnPlayerJoined(BaseUserInfo user, int playerID)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600206A")]
	[Cpp2IlInjected.Address(RVA = "0x592670", Offset = "0x591670", VA = "0x180592670")]
	private void OnPlayerLeft(BaseUserInfo user)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600206B")]
	[Cpp2IlInjected.Address(RVA = "0x592AE0", Offset = "0x591AE0", VA = "0x180592AE0")]
	private void OnBeastCostumeRecieved(BaseUserInfo user, BeastInfoMesssage message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600206C")]
	[Cpp2IlInjected.Address(RVA = "0x592DA0", Offset = "0x591DA0", VA = "0x180592DA0")]
	public void ForceUpdateBeast(BaseUserInfo user, BeastInfo info)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600206D")]
	[Cpp2IlInjected.Address(RVA = "0x593030", Offset = "0x592030", VA = "0x180593030")]
	private void OnlineBeastSetupTracker_OnVoiceChange(OnlinePlayerInfomationCache arg1, Actor.Voice arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600206E")]
	[Cpp2IlInjected.Address(RVA = "0x593090", Offset = "0x592090", VA = "0x180593090")]
	private void OnlineBeastSetupTracker_OnTeamChange(OnlinePlayerInfomationCache arg1, int arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600206F")]
	[Cpp2IlInjected.Address(RVA = "0x5930F0", Offset = "0x5920F0", VA = "0x1805930F0")]
	private void OnlineBeastSetupTracker_OnStateChange(OnlinePlayerInfomationCache arg1, BeastUtils.PlayerState arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002070")]
	[Cpp2IlInjected.Address(RVA = "0x593380", Offset = "0x592380", VA = "0x180593380")]
	private void OnlineBeastSetupTracker_OnCostumeChange(OnlinePlayerInfomationCache obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002071")]
	[Cpp2IlInjected.Address(RVA = "0x5933E0", Offset = "0x5923E0", VA = "0x1805933E0")]
	private void OnlineBeastSetupTracker_OnColourChange(OnlinePlayerInfomationCache obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002072")]
	[Cpp2IlInjected.Address(RVA = "0x593440", Offset = "0x592440", VA = "0x180593440", Slot = "5")]
	public override void DrawInspector()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002073")]
	[Cpp2IlInjected.Address(RVA = "0x5943A0", Offset = "0x5933A0", VA = "0x1805943A0")]
	public OnlineBeastSetupTracker()
	{
	}
}
