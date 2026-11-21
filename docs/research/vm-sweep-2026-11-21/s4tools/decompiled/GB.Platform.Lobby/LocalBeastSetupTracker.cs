using System;
using System.Collections.Generic;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using GB.UI.Beasts;
using UnityEngine;

namespace GB.Platform.Lobby;

[Cpp2IlInjected.Token(Token = "0x2000578")]
public class LocalBeastSetupTracker : LobbyPart
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001C71")]
	private int _maxTeam;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001C72")]
	private LocalPlayerInfomationCache[] PlayerInfo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001C73")]
	private bool _drawInspector;

	[Cpp2IlInjected.Token(Token = "0x170002D6")]
	public int MaxTeam
	{
		[Cpp2IlInjected.Token(Token = "0x600202D")]
		[Cpp2IlInjected.Address(RVA = "0x3C0460", Offset = "0x3BF460", VA = "0x1803C0460")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x600202E")]
		[Cpp2IlInjected.Address(RVA = "0x58D990", Offset = "0x58C990", VA = "0x18058D990")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002D7")]
	public LocalPlayerInfomationCache this[int i]
	{
		[Cpp2IlInjected.Token(Token = "0x600202F")]
		[Cpp2IlInjected.Address(RVA = "0x58D9F0", Offset = "0x58C9F0", VA = "0x18058D9F0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002D8")]
	public int TotalPlayers
	{
		[Cpp2IlInjected.Token(Token = "0x6002031")]
		[Cpp2IlInjected.Address(RVA = "0x58DA30", Offset = "0x58CA30", VA = "0x18058DA30")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000059")]
	public static event Action OnMaxTeamChange
	{
		[Cpp2IlInjected.Token(Token = "0x6002023")]
		[Cpp2IlInjected.Address(RVA = "0x58CE30", Offset = "0x58BE30", VA = "0x18058CE30")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002024")]
		[Cpp2IlInjected.Address(RVA = "0x58CEE0", Offset = "0x58BEE0", VA = "0x18058CEE0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400005A")]
	public static event Action<LocalPlayerInfomationCache, int> OnCostumeChange
	{
		[Cpp2IlInjected.Token(Token = "0x6002025")]
		[Cpp2IlInjected.Address(RVA = "0x58CF90", Offset = "0x58BF90", VA = "0x18058CF90")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002026")]
		[Cpp2IlInjected.Address(RVA = "0x58D0D0", Offset = "0x58C0D0", VA = "0x18058D0D0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400005B")]
	public static event Action<LocalPlayerInfomationCache, int> OnColourChange
	{
		[Cpp2IlInjected.Token(Token = "0x6002027")]
		[Cpp2IlInjected.Address(RVA = "0x58D210", Offset = "0x58C210", VA = "0x18058D210")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002028")]
		[Cpp2IlInjected.Address(RVA = "0x58D350", Offset = "0x58C350", VA = "0x18058D350")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400005C")]
	public static event Action<LocalPlayerInfomationCache, int> OnTeamChange
	{
		[Cpp2IlInjected.Token(Token = "0x6002029")]
		[Cpp2IlInjected.Address(RVA = "0x58D490", Offset = "0x58C490", VA = "0x18058D490")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600202A")]
		[Cpp2IlInjected.Address(RVA = "0x58D5D0", Offset = "0x58C5D0", VA = "0x18058D5D0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400005D")]
	public static event Action<LocalPlayerInfomationCache, BeastUtils.PlayerState> OnStateChange
	{
		[Cpp2IlInjected.Token(Token = "0x600202B")]
		[Cpp2IlInjected.Address(RVA = "0x58D710", Offset = "0x58C710", VA = "0x18058D710")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600202C")]
		[Cpp2IlInjected.Address(RVA = "0x58D850", Offset = "0x58C850", VA = "0x18058D850")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002022")]
	[Cpp2IlInjected.Address(RVA = "0x58CDB0", Offset = "0x58BDB0", VA = "0x18058CDB0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002030")]
	[Cpp2IlInjected.Address(RVA = "0x58D9F0", Offset = "0x58C9F0", VA = "0x18058D9F0")]
	public LocalPlayerInfomationCache GetPlayerInfo(int playerID)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002032")]
	[Cpp2IlInjected.Address(RVA = "0x58DA40", Offset = "0x58CA40", VA = "0x18058DA40")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002033")]
	[Cpp2IlInjected.Address(RVA = "0x58DF40", Offset = "0x58CF40", VA = "0x18058DF40")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002034")]
	[Cpp2IlInjected.Address(RVA = "0x58E270", Offset = "0x58D270", VA = "0x18058E270")]
	private void LoadLastSettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002035")]
	[Cpp2IlInjected.Address(RVA = "0x58E580", Offset = "0x58D580", VA = "0x18058E580")]
	private void StateChange(LocalPlayerInfomationCache player, BeastUtils.PlayerState old, BeastUtils.PlayerState newValue)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002036")]
	[Cpp2IlInjected.Address(RVA = "0x58E5E0", Offset = "0x58D5E0", VA = "0x18058E5E0")]
	private void CostumeChange(LocalPlayerInfomationCache player, int old, int newValue)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002037")]
	[Cpp2IlInjected.Address(RVA = "0x58E640", Offset = "0x58D640", VA = "0x18058E640")]
	private void ColourChange(LocalPlayerInfomationCache player, int old, int newValue)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002038")]
	[Cpp2IlInjected.Address(RVA = "0x58E6A0", Offset = "0x58D6A0", VA = "0x18058E6A0")]
	private void TeamChange(LocalPlayerInfomationCache player, int old, int newValue)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002039")]
	[Cpp2IlInjected.Address(RVA = "0x58E700", Offset = "0x58D700", VA = "0x18058E700")]
	public void ForceAllTo(BeastUtils.PlayerState value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600203A")]
	[Cpp2IlInjected.Address(RVA = "0x58E790", Offset = "0x58D790", VA = "0x18058E790")]
	public void ForceAllAToB(BeastUtils.PlayerState stateA, BeastUtils.PlayerState stateB)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600203B")]
	[Cpp2IlInjected.Address(RVA = "0x58E840", Offset = "0x58D840", VA = "0x18058E840")]
	public int TotalInState(BeastUtils.PlayerState after)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600203C")]
	[Cpp2IlInjected.Address(RVA = "0x58E8B0", Offset = "0x58D8B0", VA = "0x18058E8B0")]
	public List<int> PlayersInState(BeastUtils.PlayerState after, [Optional] List<int> cache)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600203D")]
	[Cpp2IlInjected.Address(RVA = "0x58E9B0", Offset = "0x58D9B0", VA = "0x18058E9B0")]
	public List<int> PlayersNotInState(BeastUtils.PlayerState notThis, [Optional] List<int> cache)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600203E")]
	[Cpp2IlInjected.Address(RVA = "0x58EAB0", Offset = "0x58DAB0", VA = "0x18058EAB0")]
	public bool AllActiveBeastsReady(bool requireAtleastOneBeast = true)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600203F")]
	[Cpp2IlInjected.Address(RVA = "0x58EB40", Offset = "0x58DB40", VA = "0x18058EB40")]
	public int SetupNetMemberContext(bool lobby)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002040")]
	[Cpp2IlInjected.Address(RVA = "0x58EDF0", Offset = "0x58DDF0", VA = "0x18058EDF0", Slot = "5")]
	public override void DrawInspector()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002041")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public LocalBeastSetupTracker()
	{
	}
}
