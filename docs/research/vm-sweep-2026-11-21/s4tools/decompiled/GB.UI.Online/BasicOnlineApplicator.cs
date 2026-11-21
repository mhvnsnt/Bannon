using System;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using GB.Gamemodes;
using GB.UI.Lobby;
using UnityEngine;
using UnityEngine.Events;

namespace GB.UI.Online;

[Cpp2IlInjected.Token(Token = "0x2000717")]
public class BasicOnlineApplicator : MonoBehaviour
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x2000718")]
	public class StringEvent : UnityEvent
	{
		[Cpp2IlInjected.Token(Token = "0x6002B39")]
		[Cpp2IlInjected.Address(RVA = "0x600F10", Offset = "0x5FFF10", VA = "0x180600F10")]
		public StringEvent()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000719")]
	public enum Setting
	{
		[Cpp2IlInjected.Token(Token = "0x4002422")]
		None,
		[Cpp2IlInjected.Token(Token = "0x4002423")]
		GameMode,
		[Cpp2IlInjected.Token(Token = "0x4002424")]
		MaxPlayers
	}

	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x200071A")]
	private struct GamemodeInfo
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4002425")]
		[SerializeField]
		private GameModeEnum _gameMode;

		[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
		[Cpp2IlInjected.Token(Token = "0x4002426")]
		[SerializeField]
		private int _maxPlayers;

		[Cpp2IlInjected.Token(Token = "0x17000469")]
		public GameModeEnum GameMode
		{
			[Cpp2IlInjected.Token(Token = "0x6002B3B")]
			[Cpp2IlInjected.Address(RVA = "0x640D90", Offset = "0x63FD90", VA = "0x180640D90")]
			get
			{
				return default(GameModeEnum);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700046A")]
		public int MaxPlayers
		{
			[Cpp2IlInjected.Token(Token = "0x6002B3C")]
			[Cpp2IlInjected.Address(RVA = "0x640EF0", Offset = "0x63FEF0", VA = "0x180640EF0")]
			get
			{
				return default(int);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002B3A")]
		[Cpp2IlInjected.Address(RVA = "0x3E16D0", Offset = "0x3E06D0", VA = "0x1803E16D0")]
		public GamemodeInfo(GameModeEnum mode, int players)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400241A")]
	public StringEvent StartQuickMatch;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400241D")]
	[SerializeField]
	private LobbyCountdown _countdownHandler;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400241E")]
	[SerializeField]
	private float _countdownTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400241F")]
	[SerializeField]
	private GamemodeInfo[] _gameModes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002420")]
	private int _settingMode;

	[Cpp2IlInjected.Token(Token = "0x17000465")]
	public GameModeEnum EnumMode
	{
		[Cpp2IlInjected.Token(Token = "0x6002B2E")]
		[Cpp2IlInjected.Address(RVA = "0x64EC60", Offset = "0x64DC60", VA = "0x18064EC60")]
		get
		{
			return default(GameModeEnum);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000466")]
	public int GameMode
	{
		[Cpp2IlInjected.Token(Token = "0x6002B2F")]
		[Cpp2IlInjected.Address(RVA = "0x574F70", Offset = "0x573F70", VA = "0x180574F70")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6002B30")]
		[Cpp2IlInjected.Address(RVA = "0x64EC90", Offset = "0x64DC90", VA = "0x18064EC90")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000467")]
	public string ModeName
	{
		[Cpp2IlInjected.Token(Token = "0x6002B31")]
		[Cpp2IlInjected.Address(RVA = "0x64ECF0", Offset = "0x64DCF0", VA = "0x18064ECF0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000468")]
	public int MaxPlayers
	{
		[Cpp2IlInjected.Token(Token = "0x6002B32")]
		[Cpp2IlInjected.Address(RVA = "0x64ED70", Offset = "0x64DD70", VA = "0x18064ED70")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000084")]
	public event Action<Setting> OnSettingChanged
	{
		[Cpp2IlInjected.Token(Token = "0x6002B2A")]
		[Cpp2IlInjected.Address(RVA = "0x64E920", Offset = "0x64D920", VA = "0x18064E920")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002B2B")]
		[Cpp2IlInjected.Address(RVA = "0x64EA30", Offset = "0x64DA30", VA = "0x18064EA30")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000085")]
	public event Action OnPreGameStart
	{
		[Cpp2IlInjected.Token(Token = "0x6002B2C")]
		[Cpp2IlInjected.Address(RVA = "0x64EB40", Offset = "0x64DB40", VA = "0x18064EB40")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002B2D")]
		[Cpp2IlInjected.Address(RVA = "0x64EBD0", Offset = "0x64DBD0", VA = "0x18064EBD0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002B33")]
	[Cpp2IlInjected.Address(RVA = "0x64EDA0", Offset = "0x64DDA0", VA = "0x18064EDA0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B34")]
	[Cpp2IlInjected.Address(RVA = "0x64EE50", Offset = "0x64DE50", VA = "0x18064EE50")]
	public void ChangeValue(Setting setting, int amount)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B35")]
	[Cpp2IlInjected.Address(RVA = "0x64EE70", Offset = "0x64DE70", VA = "0x18064EE70")]
	public string GetValueString(Setting setting)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002B36")]
	[Cpp2IlInjected.Address(RVA = "0x64EFE0", Offset = "0x64DFE0", VA = "0x18064EFE0")]
	public void BeginCountdown()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B37")]
	[Cpp2IlInjected.Address(RVA = "0x64F090", Offset = "0x64E090", VA = "0x18064F090")]
	private void BeginSearching()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B38")]
	[Cpp2IlInjected.Address(RVA = "0x64F150", Offset = "0x64E150", VA = "0x18064F150")]
	public BasicOnlineApplicator()
	{
	}
}
