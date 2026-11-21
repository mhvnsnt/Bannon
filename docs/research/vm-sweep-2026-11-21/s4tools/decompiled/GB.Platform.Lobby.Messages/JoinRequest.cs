using CS.CorePlatform;
using CS.CorePlatform.Utils.Data;
using Coatsink.Platform.Systems.User;
using Costumes;
using Cpp2IlInjected;
using Femur;
using GB.Platform.Lobby.Utils;
using GB.UI.Beasts;

namespace GB.Platform.Lobby.Messages;

[Cpp2IlInjected.Token(Token = "0x200058C")]
public class JoinRequest : LobbyMessage
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001CE2")]
	private BaseUserInfo _userInfo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001CE3")]
	private int _controllerID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4001CE4")]
	private bool _allowed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001CE5")]
	private string _name;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001CE6")]
	private string _info;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001CE7")]
	private OnlineID _id;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4001CE8")]
	private double _networkVersion;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4001CE9")]
	private BeastInfo _beastInfo;

	[Cpp2IlInjected.Token(Token = "0x170002F6")]
	public BaseUserInfo UserInfo
	{
		[Cpp2IlInjected.Token(Token = "0x60020E3")]
		[Cpp2IlInjected.Address(RVA = "0x59C450", Offset = "0x59B450", VA = "0x18059C450")]
		get
		{
			return default(BaseUserInfo);
		}
		[Cpp2IlInjected.Token(Token = "0x60020E2")]
		[Cpp2IlInjected.Address(RVA = "0x59C2C0", Offset = "0x59B2C0", VA = "0x18059C2C0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002F7")]
	public int ControllerID
	{
		[Cpp2IlInjected.Token(Token = "0x60020E5")]
		[Cpp2IlInjected.Address(RVA = "0x59C480", Offset = "0x59B480", VA = "0x18059C480")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x60020E4")]
		[Cpp2IlInjected.Address(RVA = "0x59C470", Offset = "0x59B470", VA = "0x18059C470")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002F8")]
	public bool Allowed
	{
		[Cpp2IlInjected.Token(Token = "0x60020E7")]
		[Cpp2IlInjected.Address(RVA = "0x59C4A0", Offset = "0x59B4A0", VA = "0x18059C4A0")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x60020E6")]
		[Cpp2IlInjected.Address(RVA = "0x59C490", Offset = "0x59B490", VA = "0x18059C490")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002F9")]
	public string Name
	{
		[Cpp2IlInjected.Token(Token = "0x60020E9")]
		[Cpp2IlInjected.Address(RVA = "0x517F20", Offset = "0x516F20", VA = "0x180517F20")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60020E8")]
		[Cpp2IlInjected.Address(RVA = "0x59C4B0", Offset = "0x59B4B0", VA = "0x18059C4B0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002FA")]
	public string Info
	{
		[Cpp2IlInjected.Token(Token = "0x60020EB")]
		[Cpp2IlInjected.Address(RVA = "0x517F30", Offset = "0x516F30", VA = "0x180517F30")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60020EA")]
		[Cpp2IlInjected.Address(RVA = "0x59C510", Offset = "0x59B510", VA = "0x18059C510")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002FB")]
	public OnlineID ID
	{
		[Cpp2IlInjected.Token(Token = "0x60020ED")]
		[Cpp2IlInjected.Address(RVA = "0x59C650", Offset = "0x59B650", VA = "0x18059C650")]
		get
		{
			return default(OnlineID);
		}
		[Cpp2IlInjected.Token(Token = "0x60020EC")]
		[Cpp2IlInjected.Address(RVA = "0x59C570", Offset = "0x59B570", VA = "0x18059C570")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002FC")]
	public double NetVersion
	{
		[Cpp2IlInjected.Token(Token = "0x60020EF")]
		[Cpp2IlInjected.Address(RVA = "0x59C690", Offset = "0x59B690", VA = "0x18059C690")]
		get
		{
			return default(double);
		}
		[Cpp2IlInjected.Token(Token = "0x60020EE")]
		[Cpp2IlInjected.Address(RVA = "0x59C670", Offset = "0x59B670", VA = "0x18059C670")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002FD")]
	public BeastInfo BeastInfo
	{
		[Cpp2IlInjected.Token(Token = "0x60020F0")]
		[Cpp2IlInjected.Address(RVA = "0x59C6A0", Offset = "0x59B6A0", VA = "0x18059C6A0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60020E1")]
	[Cpp2IlInjected.Address(RVA = "0x59C290", Offset = "0x59B290", VA = "0x18059C290")]
	public JoinRequest()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020F1")]
	[Cpp2IlInjected.Address(RVA = "0x59C6B0", Offset = "0x59B6B0", VA = "0x18059C6B0")]
	public void SetBeastInfo(BeastUtils.PlayerState state, int team, int colour, Actor.Voice voice, CostumeSaveEntry costume)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020F2")]
	[Cpp2IlInjected.Address(RVA = "0x59C7E0", Offset = "0x59B7E0", VA = "0x18059C7E0")]
	public void SetBeastColour(int colour)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020F3")]
	[Cpp2IlInjected.Address(RVA = "0x59C810", Offset = "0x59B810", VA = "0x18059C810")]
	public void ClearBeastInfo()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020F4")]
	[Cpp2IlInjected.Address(RVA = "0x59C830", Offset = "0x59B830", VA = "0x18059C830", Slot = "4")]
	protected override void Serialize(DataWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020F5")]
	[Cpp2IlInjected.Address(RVA = "0x59CED0", Offset = "0x59BED0", VA = "0x18059CED0", Slot = "6")]
	public override void DeserializeFromLobbyMessage(DataReader reader)
	{
	}
}
