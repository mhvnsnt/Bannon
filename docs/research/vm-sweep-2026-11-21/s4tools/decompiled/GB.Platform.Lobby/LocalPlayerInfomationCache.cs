using System;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using GB.UI.Beasts;

namespace GB.Platform.Lobby;

[Cpp2IlInjected.Token(Token = "0x2000577")]
public class LocalPlayerInfomationCache
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001C64")]
	private BeastUtils.PlayerState _state;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4001C65")]
	private int _playerID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001C66")]
	private int _teamIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4001C67")]
	private int _costumeIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001C68")]
	private int _colourIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001C69")]
	private string _playerPrefCode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001C6A")]
	private int _localPlayerID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4001C6B")]
	public bool dummy;

	[Cpp2IlInjected.Token(Token = "0x170002D1")]
	public BeastUtils.PlayerState CurrentState
	{
		[Cpp2IlInjected.Token(Token = "0x6002016")]
		[Cpp2IlInjected.Address(RVA = "0x482C30", Offset = "0x481C30", VA = "0x180482C30")]
		get
		{
			return default(BeastUtils.PlayerState);
		}
		[Cpp2IlInjected.Token(Token = "0x6002017")]
		[Cpp2IlInjected.Address(RVA = "0x58C6C0", Offset = "0x58B6C0", VA = "0x18058C6C0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002D2")]
	public int PlayerID
	{
		[Cpp2IlInjected.Token(Token = "0x6002018")]
		[Cpp2IlInjected.Address(RVA = "0x41EC50", Offset = "0x41DC50", VA = "0x18041EC50")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6002019")]
		[Cpp2IlInjected.Address(RVA = "0x58C700", Offset = "0x58B700", VA = "0x18058C700")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002D3")]
	public int CostumeIndex
	{
		[Cpp2IlInjected.Token(Token = "0x600201A")]
		[Cpp2IlInjected.Address(RVA = "0x58C7A0", Offset = "0x58B7A0", VA = "0x18058C7A0")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x600201B")]
		[Cpp2IlInjected.Address(RVA = "0x58C7B0", Offset = "0x58B7B0", VA = "0x18058C7B0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002D4")]
	public int ColourIndex
	{
		[Cpp2IlInjected.Token(Token = "0x600201C")]
		[Cpp2IlInjected.Address(RVA = "0x4BC950", Offset = "0x4BB950", VA = "0x1804BC950")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x600201D")]
		[Cpp2IlInjected.Address(RVA = "0x58C870", Offset = "0x58B870", VA = "0x18058C870")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002D5")]
	public int TeamIndex
	{
		[Cpp2IlInjected.Token(Token = "0x600201E")]
		[Cpp2IlInjected.Address(RVA = "0x3CF580", Offset = "0x3CE580", VA = "0x1803CF580")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x600201F")]
		[Cpp2IlInjected.Address(RVA = "0x58C930", Offset = "0x58B930", VA = "0x18058C930")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000055")]
	public event Action<LocalPlayerInfomationCache, int, int> OnCostumeChange
	{
		[Cpp2IlInjected.Token(Token = "0x600200E")]
		[Cpp2IlInjected.Address(RVA = "0x58BE40", Offset = "0x58AE40", VA = "0x18058BE40")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600200F")]
		[Cpp2IlInjected.Address(RVA = "0x58BF50", Offset = "0x58AF50", VA = "0x18058BF50")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000056")]
	public event Action<LocalPlayerInfomationCache, int, int> OnColourChange
	{
		[Cpp2IlInjected.Token(Token = "0x6002010")]
		[Cpp2IlInjected.Address(RVA = "0x58C060", Offset = "0x58B060", VA = "0x18058C060")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002011")]
		[Cpp2IlInjected.Address(RVA = "0x58C170", Offset = "0x58B170", VA = "0x18058C170")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000057")]
	public event Action<LocalPlayerInfomationCache, int, int> OnTeamChange
	{
		[Cpp2IlInjected.Token(Token = "0x6002012")]
		[Cpp2IlInjected.Address(RVA = "0x58C280", Offset = "0x58B280", VA = "0x18058C280")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002013")]
		[Cpp2IlInjected.Address(RVA = "0x58C390", Offset = "0x58B390", VA = "0x18058C390")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000058")]
	public event Action<LocalPlayerInfomationCache, BeastUtils.PlayerState, BeastUtils.PlayerState> OnStateChange
	{
		[Cpp2IlInjected.Token(Token = "0x6002014")]
		[Cpp2IlInjected.Address(RVA = "0x58C4A0", Offset = "0x58B4A0", VA = "0x18058C4A0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002015")]
		[Cpp2IlInjected.Address(RVA = "0x58C5B0", Offset = "0x58B5B0", VA = "0x18058C5B0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002020")]
	[Cpp2IlInjected.Address(RVA = "0x58CA20", Offset = "0x58BA20", VA = "0x18058CA20")]
	public LocalPlayerInfomationCache(int controller)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002021")]
	[Cpp2IlInjected.Address(RVA = "0x58CC40", Offset = "0x58BC40", VA = "0x18058CC40")]
	public void LoadLastSettings()
	{
	}
}
