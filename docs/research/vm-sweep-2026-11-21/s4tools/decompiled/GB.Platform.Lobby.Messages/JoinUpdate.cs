using CS.CorePlatform;
using CS.CorePlatform.Utils.Data;
using Coatsink.Platform.Systems.User;
using Cpp2IlInjected;
using GB.Platform.Lobby.Utils;

namespace GB.Platform.Lobby.Messages;

[Cpp2IlInjected.Token(Token = "0x200058E")]
public class JoinUpdate : LobbyMessage
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001CEB")]
	private ConnectionState _state;

	[Cpp2IlInjected.Token(Token = "0x170002FF")]
	public BaseUserInfo UserInfo
	{
		[Cpp2IlInjected.Token(Token = "0x6002103")]
		[Cpp2IlInjected.Address(RVA = "0x59E090", Offset = "0x59D090", VA = "0x18059E090")]
		get
		{
			return default(BaseUserInfo);
		}
		[Cpp2IlInjected.Token(Token = "0x6002102")]
		[Cpp2IlInjected.Address(RVA = "0x59DF70", Offset = "0x59CF70", VA = "0x18059DF70")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000300")]
	public bool[] Allowed
	{
		[Cpp2IlInjected.Token(Token = "0x6002104")]
		[Cpp2IlInjected.Address(RVA = "0x59E0D0", Offset = "0x59D0D0", VA = "0x18059E0D0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000301")]
	public string[] Name
	{
		[Cpp2IlInjected.Token(Token = "0x6002105")]
		[Cpp2IlInjected.Address(RVA = "0x59E0F0", Offset = "0x59D0F0", VA = "0x18059E0F0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000302")]
	public OnlineID[] ID
	{
		[Cpp2IlInjected.Token(Token = "0x6002106")]
		[Cpp2IlInjected.Address(RVA = "0x59E110", Offset = "0x59D110", VA = "0x18059E110")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002101")]
	[Cpp2IlInjected.Address(RVA = "0x59DF10", Offset = "0x59CF10", VA = "0x18059DF10")]
	public JoinUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002107")]
	[Cpp2IlInjected.Address(RVA = "0x59E130", Offset = "0x59D130", VA = "0x18059E130")]
	public void SetSize(int size)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002108")]
	[Cpp2IlInjected.Address(RVA = "0x59E180", Offset = "0x59D180", VA = "0x18059E180")]
	public void SetAllowed(int index, bool value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002109")]
	[Cpp2IlInjected.Address(RVA = "0x59E1F0", Offset = "0x59D1F0", VA = "0x18059E1F0")]
	public void SetName(int index, string value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600210A")]
	[Cpp2IlInjected.Address(RVA = "0x59E230", Offset = "0x59D230", VA = "0x18059E230")]
	public void SetID(int index, OnlineID value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600210B")]
	[Cpp2IlInjected.Address(RVA = "0x59E290", Offset = "0x59D290", VA = "0x18059E290", Slot = "4")]
	protected override void Serialize(DataWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600210C")]
	[Cpp2IlInjected.Address(RVA = "0x59E2F0", Offset = "0x59D2F0", VA = "0x18059E2F0", Slot = "6")]
	public override void DeserializeFromLobbyMessage(DataReader reader)
	{
	}
}
