using CS.CorePlatform.Utils.Data;
using Cpp2IlInjected;

namespace GB.Platform.Lobby.Messages;

[Cpp2IlInjected.Token(Token = "0x2000595")]
public class AudioMessage : LobbyMessage
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001D02")]
	private string _clipName;

	[Cpp2IlInjected.Token(Token = "0x17000315")]
	public string ClipName
	{
		[Cpp2IlInjected.Token(Token = "0x6002147")]
		[Cpp2IlInjected.Address(RVA = "0x3BED90", Offset = "0x3BDD90", VA = "0x1803BED90")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6002148")]
		[Cpp2IlInjected.Address(RVA = "0x59C0F0", Offset = "0x59B0F0", VA = "0x18059C0F0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002146")]
	[Cpp2IlInjected.Address(RVA = "0x59FA70", Offset = "0x59EA70", VA = "0x18059FA70")]
	public AudioMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002149")]
	[Cpp2IlInjected.Address(RVA = "0x59FAB0", Offset = "0x59EAB0", VA = "0x18059FAB0", Slot = "6")]
	public override void DeserializeFromLobbyMessage(DataReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600214A")]
	[Cpp2IlInjected.Address(RVA = "0x59C150", Offset = "0x59B150", VA = "0x18059C150", Slot = "4")]
	protected override void Serialize(DataWriter writer)
	{
	}
}
