using CS.CorePlatform.Utils.Data;
using Cpp2IlInjected;

namespace GB.Platform.Lobby.Messages;

[Cpp2IlInjected.Token(Token = "0x2000597")]
public class ClientReadyToJoinMessage : LobbyMessage
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001D06")]
	private bool _clientReady;

	[Cpp2IlInjected.Token(Token = "0x17000319")]
	public bool ClientReady
	{
		[Cpp2IlInjected.Token(Token = "0x6002155")]
		[Cpp2IlInjected.Address(RVA = "0x59BA00", Offset = "0x59AA00", VA = "0x18059BA00")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6002156")]
		[Cpp2IlInjected.Address(RVA = "0x59B9F0", Offset = "0x59A9F0", VA = "0x18059B9F0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002154")]
	[Cpp2IlInjected.Address(RVA = "0x59FCC0", Offset = "0x59ECC0", VA = "0x18059FCC0")]
	public ClientReadyToJoinMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002157")]
	[Cpp2IlInjected.Address(RVA = "0x59FD00", Offset = "0x59ED00", VA = "0x18059FD00", Slot = "6")]
	public override void DeserializeFromLobbyMessage(DataReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002158")]
	[Cpp2IlInjected.Address(RVA = "0x59BA10", Offset = "0x59AA10", VA = "0x18059BA10", Slot = "4")]
	protected override void Serialize(DataWriter writer)
	{
	}
}
