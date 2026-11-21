using CS.CorePlatform.Utils.Data;
using Cpp2IlInjected;
using GB.Gamemodes;

namespace GB.Platform.Lobby.Messages;

[Cpp2IlInjected.Token(Token = "0x2000593")]
public class LobbyInfo : LobbyMessage
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001CFC")]
	private LobbyState.State _state;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4001CFD")]
	private int _maxTeam;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001CFE")]
	private GameModeEnum _mode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4001CFF")]
	private bool _private;

	[Cpp2IlInjected.Token(Token = "0x1700030F")]
	public LobbyState.State State
	{
		[Cpp2IlInjected.Token(Token = "0x6002136")]
		[Cpp2IlInjected.Address(RVA = "0x4BC950", Offset = "0x4BB950", VA = "0x1804BC950")]
		get
		{
			return default(LobbyState.State);
		}
		[Cpp2IlInjected.Token(Token = "0x6002135")]
		[Cpp2IlInjected.Address(RVA = "0x59C040", Offset = "0x59B040", VA = "0x18059C040")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000310")]
	public int MaxTeam
	{
		[Cpp2IlInjected.Token(Token = "0x6002138")]
		[Cpp2IlInjected.Address(RVA = "0x4E3850", Offset = "0x4E2850", VA = "0x1804E3850")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6002137")]
		[Cpp2IlInjected.Address(RVA = "0x59F6E0", Offset = "0x59E6E0", VA = "0x18059F6E0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000311")]
	public GameModeEnum Mode
	{
		[Cpp2IlInjected.Token(Token = "0x600213A")]
		[Cpp2IlInjected.Address(RVA = "0x574F70", Offset = "0x573F70", VA = "0x180574F70")]
		get
		{
			return default(GameModeEnum);
		}
		[Cpp2IlInjected.Token(Token = "0x6002139")]
		[Cpp2IlInjected.Address(RVA = "0x59F6F0", Offset = "0x59E6F0", VA = "0x18059F6F0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000312")]
	public bool Private
	{
		[Cpp2IlInjected.Token(Token = "0x600213C")]
		[Cpp2IlInjected.Address(RVA = "0x59F710", Offset = "0x59E710", VA = "0x18059F710")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x600213B")]
		[Cpp2IlInjected.Address(RVA = "0x59F700", Offset = "0x59E700", VA = "0x18059F700")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002134")]
	[Cpp2IlInjected.Address(RVA = "0x59F6A0", Offset = "0x59E6A0", VA = "0x18059F6A0")]
	public LobbyInfo()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600213D")]
	[Cpp2IlInjected.Address(RVA = "0x59F720", Offset = "0x59E720", VA = "0x18059F720", Slot = "4")]
	protected override void Serialize(DataWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600213E")]
	[Cpp2IlInjected.Address(RVA = "0x59F7A0", Offset = "0x59E7A0", VA = "0x18059F7A0", Slot = "6")]
	public override void DeserializeFromLobbyMessage(DataReader reader)
	{
	}
}
