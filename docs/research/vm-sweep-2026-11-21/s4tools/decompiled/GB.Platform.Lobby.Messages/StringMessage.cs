using CS.CorePlatform.Utils.Data;
using Cpp2IlInjected;

namespace GB.Platform.Lobby.Messages;

[Cpp2IlInjected.Token(Token = "0x200058A")]
public class StringMessage : LobbyMessage
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001CCD")]
	private string _value;

	[Cpp2IlInjected.Token(Token = "0x170002F5")]
	public string Value
	{
		[Cpp2IlInjected.Token(Token = "0x60020DD")]
		[Cpp2IlInjected.Address(RVA = "0x3BED90", Offset = "0x3BDD90", VA = "0x1803BED90")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60020DC")]
		[Cpp2IlInjected.Address(RVA = "0x59C0F0", Offset = "0x59B0F0", VA = "0x18059C0F0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60020DE")]
	[Cpp2IlInjected.Address(RVA = "0x59C150", Offset = "0x59B150", VA = "0x18059C150", Slot = "4")]
	protected override void Serialize(DataWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020DF")]
	[Cpp2IlInjected.Address(RVA = "0x59C210", Offset = "0x59B210", VA = "0x18059C210", Slot = "6")]
	public override void DeserializeFromLobbyMessage(DataReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020E0")]
	[Cpp2IlInjected.Address(RVA = "0x59B9E0", Offset = "0x59A9E0", VA = "0x18059B9E0")]
	public StringMessage()
	{
	}
}
