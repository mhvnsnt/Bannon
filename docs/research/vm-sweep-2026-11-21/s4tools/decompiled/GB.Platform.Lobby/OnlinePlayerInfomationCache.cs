using System;
using System.Runtime.CompilerServices;
using Costumes;
using Cpp2IlInjected;
using Femur;
using GB.Platform.Lobby.Utils;
using GB.UI.Beasts;

namespace GB.Platform.Lobby;

[Cpp2IlInjected.Token(Token = "0x2000579")]
public class OnlinePlayerInfomationCache
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001C79")]
	private BeastUtils.PlayerState _state;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4001C7A")]
	private int _playerID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001C7B")]
	private int _controllerID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4001C7C")]
	private int _teamIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001C7D")]
	private int _colour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4001C7E")]
	private Actor.Voice _voice;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001C7F")]
	private CostumeSaveEntry _costumArray;

	[Cpp2IlInjected.Token(Token = "0x170002D9")]
	public BeastUtils.PlayerState State
	{
		[Cpp2IlInjected.Token(Token = "0x600204C")]
		[Cpp2IlInjected.Address(RVA = "0x3CF580", Offset = "0x3CE580", VA = "0x1803CF580")]
		get
		{
			return default(BeastUtils.PlayerState);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002DA")]
	public int PlayerID
	{
		[Cpp2IlInjected.Token(Token = "0x600204D")]
		[Cpp2IlInjected.Address(RVA = "0x58C7A0", Offset = "0x58B7A0", VA = "0x18058C7A0")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002DB")]
	public int ControllerID
	{
		[Cpp2IlInjected.Token(Token = "0x600204E")]
		[Cpp2IlInjected.Address(RVA = "0x4BC950", Offset = "0x4BB950", VA = "0x1804BC950")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002DC")]
	public int TeamIndex
	{
		[Cpp2IlInjected.Token(Token = "0x600204F")]
		[Cpp2IlInjected.Address(RVA = "0x4E3850", Offset = "0x4E2850", VA = "0x1804E3850")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002DD")]
	public int Colour
	{
		[Cpp2IlInjected.Token(Token = "0x6002050")]
		[Cpp2IlInjected.Address(RVA = "0x574F70", Offset = "0x573F70", VA = "0x180574F70")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002DE")]
	public Actor.Voice Voice
	{
		[Cpp2IlInjected.Token(Token = "0x6002051")]
		[Cpp2IlInjected.Address(RVA = "0x590A20", Offset = "0x58FA20", VA = "0x180590A20")]
		get
		{
			return default(Actor.Voice);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002DF")]
	public CostumeSaveEntry CostumArray
	{
		[Cpp2IlInjected.Token(Token = "0x6002052")]
		[Cpp2IlInjected.Address(RVA = "0x4EF3C0", Offset = "0x4EE3C0", VA = "0x1804EF3C0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400005E")]
	public event Action<OnlinePlayerInfomationCache, BeastUtils.PlayerState> OnStateChange
	{
		[Cpp2IlInjected.Token(Token = "0x6002042")]
		[Cpp2IlInjected.Address(RVA = "0x58FF80", Offset = "0x58EF80", VA = "0x18058FF80")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002043")]
		[Cpp2IlInjected.Address(RVA = "0x590090", Offset = "0x58F090", VA = "0x180590090")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400005F")]
	public event Action<OnlinePlayerInfomationCache, int> OnTeamChange
	{
		[Cpp2IlInjected.Token(Token = "0x6002044")]
		[Cpp2IlInjected.Address(RVA = "0x5901A0", Offset = "0x58F1A0", VA = "0x1805901A0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002045")]
		[Cpp2IlInjected.Address(RVA = "0x5902B0", Offset = "0x58F2B0", VA = "0x1805902B0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000060")]
	public event Action<OnlinePlayerInfomationCache> OnCostumeChange
	{
		[Cpp2IlInjected.Token(Token = "0x6002046")]
		[Cpp2IlInjected.Address(RVA = "0x5903C0", Offset = "0x58F3C0", VA = "0x1805903C0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002047")]
		[Cpp2IlInjected.Address(RVA = "0x5904D0", Offset = "0x58F4D0", VA = "0x1805904D0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000061")]
	public event Action<OnlinePlayerInfomationCache> OnColourChange
	{
		[Cpp2IlInjected.Token(Token = "0x6002048")]
		[Cpp2IlInjected.Address(RVA = "0x5905E0", Offset = "0x58F5E0", VA = "0x1805905E0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002049")]
		[Cpp2IlInjected.Address(RVA = "0x5906F0", Offset = "0x58F6F0", VA = "0x1805906F0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000062")]
	public event Action<OnlinePlayerInfomationCache, Actor.Voice> OnVoiceChange
	{
		[Cpp2IlInjected.Token(Token = "0x600204A")]
		[Cpp2IlInjected.Address(RVA = "0x590800", Offset = "0x58F800", VA = "0x180590800")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600204B")]
		[Cpp2IlInjected.Address(RVA = "0x590910", Offset = "0x58F910", VA = "0x180590910")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002053")]
	[Cpp2IlInjected.Address(RVA = "0x590A30", Offset = "0x58FA30", VA = "0x180590A30")]
	public void Update(BeastInfo information)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002054")]
	[Cpp2IlInjected.Address(RVA = "0x590B40", Offset = "0x58FB40", VA = "0x180590B40")]
	public void Destroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002055")]
	[Cpp2IlInjected.Address(RVA = "0x590B70", Offset = "0x58FB70", VA = "0x180590B70")]
	public OnlinePlayerInfomationCache(int playerMaster, int controller)
	{
	}
}
