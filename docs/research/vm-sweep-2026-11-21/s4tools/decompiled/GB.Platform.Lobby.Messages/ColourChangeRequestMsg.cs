using CS.CorePlatform;
using CS.CorePlatform.Utils.Data;
using Cpp2IlInjected;

namespace GB.Platform.Lobby.Messages;

[Cpp2IlInjected.Token(Token = "0x2000590")]
public class ColourChangeRequestMsg : LobbyMessage
{
	[Cpp2IlInjected.Token(Token = "0x2000591")]
	public enum ColourChange
	{
		[Cpp2IlInjected.Token(Token = "0x4001CF8")]
		Clear,
		[Cpp2IlInjected.Token(Token = "0x4001CF9")]
		Request,
		[Cpp2IlInjected.Token(Token = "0x4001CFA")]
		Move
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001CF3")]
	private BaseUserInfo _userInfo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001CF4")]
	private int controllerID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4001CF5")]
	private int colourChangeDir;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001CF6")]
	private ColourChange _effect;

	[Cpp2IlInjected.Token(Token = "0x1700030A")]
	public BaseUserInfo UserInfo
	{
		[Cpp2IlInjected.Token(Token = "0x6002123")]
		[Cpp2IlInjected.Address(RVA = "0x59C450", Offset = "0x59B450", VA = "0x18059C450")]
		get
		{
			return default(BaseUserInfo);
		}
		[Cpp2IlInjected.Token(Token = "0x6002122")]
		[Cpp2IlInjected.Address(RVA = "0x59E980", Offset = "0x59D980", VA = "0x18059E980")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700030B")]
	public int ControllerID
	{
		[Cpp2IlInjected.Token(Token = "0x6002125")]
		[Cpp2IlInjected.Address(RVA = "0x59C480", Offset = "0x59B480", VA = "0x18059C480")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6002124")]
		[Cpp2IlInjected.Address(RVA = "0x59C470", Offset = "0x59B470", VA = "0x18059C470")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700030C")]
	public int ColourID
	{
		[Cpp2IlInjected.Token(Token = "0x6002127")]
		[Cpp2IlInjected.Address(RVA = "0x59EA60", Offset = "0x59DA60", VA = "0x18059EA60")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6002126")]
		[Cpp2IlInjected.Address(RVA = "0x59EA50", Offset = "0x59DA50", VA = "0x18059EA50")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700030D")]
	public ColourChange ColourEffect
	{
		[Cpp2IlInjected.Token(Token = "0x6002129")]
		[Cpp2IlInjected.Address(RVA = "0x59EA80", Offset = "0x59DA80", VA = "0x18059EA80")]
		get
		{
			return default(ColourChange);
		}
		[Cpp2IlInjected.Token(Token = "0x6002128")]
		[Cpp2IlInjected.Address(RVA = "0x59EA70", Offset = "0x59DA70", VA = "0x18059EA70")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600211F")]
	[Cpp2IlInjected.Address(RVA = "0x59E880", Offset = "0x59D880", VA = "0x18059E880")]
	public ColourChangeRequestMsg()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002120")]
	[Cpp2IlInjected.Address(RVA = "0x59E8C0", Offset = "0x59D8C0", VA = "0x18059E8C0")]
	public ColourChangeRequestMsg(ColourChangeRequestMsg copy)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002121")]
	[Cpp2IlInjected.Address(RVA = "0x59E940", Offset = "0x59D940", VA = "0x18059E940")]
	public void Copy(ColourChangeRequestMsg copy)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600212A")]
	[Cpp2IlInjected.Address(RVA = "0x59EA90", Offset = "0x59DA90", VA = "0x18059EA90", Slot = "4")]
	protected override void Serialize(DataWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600212B")]
	[Cpp2IlInjected.Address(RVA = "0x59EC40", Offset = "0x59DC40", VA = "0x18059EC40", Slot = "6")]
	public override void DeserializeFromLobbyMessage(DataReader reader)
	{
	}
}
