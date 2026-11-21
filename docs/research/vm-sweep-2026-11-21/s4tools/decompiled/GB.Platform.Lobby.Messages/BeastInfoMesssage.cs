using CS.CorePlatform.Utils.Data;
using Costumes;
using Cpp2IlInjected;
using Femur;
using GB.Platform.Lobby.Utils;
using GB.UI.Beasts;

namespace GB.Platform.Lobby.Messages;

[Cpp2IlInjected.Token(Token = "0x200058F")]
public class BeastInfoMesssage : LobbyMessage
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001CEC")]
	private BeastInfo _beastInfo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001CED")]
	private int _controller;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4001CEE")]
	private BeastUtils.PlayerState _state;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001CEF")]
	private int _team;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4001CF0")]
	private int _colour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001CF1")]
	private Actor.Voice _voice;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001CF2")]
	private CostumeSaveEntry _costume;

	[Cpp2IlInjected.Token(Token = "0x17000303")]
	public BeastInfo Info
	{
		[Cpp2IlInjected.Token(Token = "0x600210D")]
		[Cpp2IlInjected.Address(RVA = "0x3BED90", Offset = "0x3BDD90", VA = "0x1803BED90")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000304")]
	public int ControllerID
	{
		[Cpp2IlInjected.Token(Token = "0x6002112")]
		[Cpp2IlInjected.Address(RVA = "0x59E5D0", Offset = "0x59D5D0", VA = "0x18059E5D0")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6002111")]
		[Cpp2IlInjected.Address(RVA = "0x59E590", Offset = "0x59D590", VA = "0x18059E590")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000305")]
	public BeastUtils.PlayerState State
	{
		[Cpp2IlInjected.Token(Token = "0x6002114")]
		[Cpp2IlInjected.Address(RVA = "0x59E630", Offset = "0x59D630", VA = "0x18059E630")]
		get
		{
			return default(BeastUtils.PlayerState);
		}
		[Cpp2IlInjected.Token(Token = "0x6002113")]
		[Cpp2IlInjected.Address(RVA = "0x59E5F0", Offset = "0x59D5F0", VA = "0x18059E5F0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000306")]
	public int Team
	{
		[Cpp2IlInjected.Token(Token = "0x6002116")]
		[Cpp2IlInjected.Address(RVA = "0x59E690", Offset = "0x59D690", VA = "0x18059E690")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6002115")]
		[Cpp2IlInjected.Address(RVA = "0x59E650", Offset = "0x59D650", VA = "0x18059E650")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000307")]
	public int Colour
	{
		[Cpp2IlInjected.Token(Token = "0x6002118")]
		[Cpp2IlInjected.Address(RVA = "0x59E6F0", Offset = "0x59D6F0", VA = "0x18059E6F0")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6002117")]
		[Cpp2IlInjected.Address(RVA = "0x59E6B0", Offset = "0x59D6B0", VA = "0x18059E6B0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000308")]
	public Actor.Voice Voice
	{
		[Cpp2IlInjected.Token(Token = "0x600211A")]
		[Cpp2IlInjected.Address(RVA = "0x59E750", Offset = "0x59D750", VA = "0x18059E750")]
		get
		{
			return default(Actor.Voice);
		}
		[Cpp2IlInjected.Token(Token = "0x6002119")]
		[Cpp2IlInjected.Address(RVA = "0x59E710", Offset = "0x59D710", VA = "0x18059E710")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000309")]
	public CostumeSaveEntry Costume
	{
		[Cpp2IlInjected.Token(Token = "0x600211C")]
		[Cpp2IlInjected.Address(RVA = "0x59E7B0", Offset = "0x59D7B0", VA = "0x18059E7B0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x600211B")]
		[Cpp2IlInjected.Address(RVA = "0x59E770", Offset = "0x59D770", VA = "0x18059E770")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600210E")]
	[Cpp2IlInjected.Address(RVA = "0x59E350", Offset = "0x59D350", VA = "0x18059E350")]
	public BeastInfoMesssage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600210F")]
	[Cpp2IlInjected.Address(RVA = "0x59E3F0", Offset = "0x59D3F0", VA = "0x18059E3F0")]
	public BeastInfoMesssage(BeastInfoMesssage copy)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002110")]
	[Cpp2IlInjected.Address(RVA = "0x59E510", Offset = "0x59D510", VA = "0x18059E510")]
	public void Copy(BeastInfoMesssage copy)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600211D")]
	[Cpp2IlInjected.Address(RVA = "0x59E7D0", Offset = "0x59D7D0", VA = "0x18059E7D0", Slot = "4")]
	protected override void Serialize(DataWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600211E")]
	[Cpp2IlInjected.Address(RVA = "0x59E820", Offset = "0x59D820", VA = "0x18059E820", Slot = "6")]
	public override void DeserializeFromLobbyMessage(DataReader reader)
	{
	}
}
