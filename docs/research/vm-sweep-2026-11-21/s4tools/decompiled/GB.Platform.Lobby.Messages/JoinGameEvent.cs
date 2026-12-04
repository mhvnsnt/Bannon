using CS.CorePlatform.Utils.Data;
using Cpp2IlInjected;

namespace GB.Platform.Lobby.Messages;

[Cpp2IlInjected.Token(Token = "0x2000594")]
public class JoinGameEvent : LobbyMessage
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001D00")]
	private string _ip;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001D01")]
	private int _port;

	[Cpp2IlInjected.Token(Token = "0x17000313")]
	public string IP
	{
		[Cpp2IlInjected.Token(Token = "0x6002141")]
		[Cpp2IlInjected.Address(RVA = "0x3BED90", Offset = "0x3BDD90", VA = "0x1803BED90")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6002140")]
		[Cpp2IlInjected.Address(RVA = "0x59C0F0", Offset = "0x59B0F0", VA = "0x18059C0F0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000314")]
	public int Port
	{
		[Cpp2IlInjected.Token(Token = "0x6002143")]
		[Cpp2IlInjected.Address(RVA = "0x574F70", Offset = "0x573F70", VA = "0x180574F70")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6002142")]
		[Cpp2IlInjected.Address(RVA = "0x59F6F0", Offset = "0x59E6F0", VA = "0x18059F6F0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600213F")]
	[Cpp2IlInjected.Address(RVA = "0x59F8B0", Offset = "0x59E8B0", VA = "0x18059F8B0")]
	public JoinGameEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002144")]
	[Cpp2IlInjected.Address(RVA = "0x59F8F0", Offset = "0x59E8F0", VA = "0x18059F8F0", Slot = "4")]
	protected override void Serialize(DataWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002145")]
	[Cpp2IlInjected.Address(RVA = "0x59F9C0", Offset = "0x59E9C0", VA = "0x18059F9C0", Slot = "6")]
	public override void DeserializeFromLobbyMessage(DataReader reader)
	{
	}
}
