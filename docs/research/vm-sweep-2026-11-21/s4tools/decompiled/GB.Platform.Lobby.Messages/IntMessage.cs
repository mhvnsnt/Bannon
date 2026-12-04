using CS.CorePlatform.Utils.Data;
using Cpp2IlInjected;

namespace GB.Platform.Lobby.Messages;

[Cpp2IlInjected.Token(Token = "0x2000589")]
public class IntMessage : LobbyMessage
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001CCC")]
	private int _value;

	[Cpp2IlInjected.Token(Token = "0x170002F4")]
	public int Value
	{
		[Cpp2IlInjected.Token(Token = "0x60020D8")]
		[Cpp2IlInjected.Address(RVA = "0x4BC950", Offset = "0x4BB950", VA = "0x1804BC950")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x60020D7")]
		[Cpp2IlInjected.Address(RVA = "0x59C040", Offset = "0x59B040", VA = "0x18059C040")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60020D9")]
	[Cpp2IlInjected.Address(RVA = "0x59C050", Offset = "0x59B050", VA = "0x18059C050", Slot = "4")]
	protected override void Serialize(DataWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020DA")]
	[Cpp2IlInjected.Address(RVA = "0x59C0A0", Offset = "0x59B0A0", VA = "0x18059C0A0", Slot = "6")]
	public override void DeserializeFromLobbyMessage(DataReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020DB")]
	[Cpp2IlInjected.Address(RVA = "0x59B9E0", Offset = "0x59A9E0", VA = "0x18059B9E0")]
	public IntMessage()
	{
	}
}
