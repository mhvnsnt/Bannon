using CS.CorePlatform.Utils.Data;
using Cpp2IlInjected;

namespace GB.Platform.Lobby.Messages;

[Cpp2IlInjected.Token(Token = "0x2000587")]
public class BoolMessage : LobbyMessage
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001CCA")]
	private bool _active;

	[Cpp2IlInjected.Token(Token = "0x170002F2")]
	public bool Active
	{
		[Cpp2IlInjected.Token(Token = "0x60020CD")]
		[Cpp2IlInjected.Address(RVA = "0x59BA00", Offset = "0x59AA00", VA = "0x18059BA00")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x60020CC")]
		[Cpp2IlInjected.Address(RVA = "0x59B9F0", Offset = "0x59A9F0", VA = "0x18059B9F0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60020CE")]
	[Cpp2IlInjected.Address(RVA = "0x59BA10", Offset = "0x59AA10", VA = "0x18059BA10", Slot = "4")]
	protected override void Serialize(DataWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020CF")]
	[Cpp2IlInjected.Address(RVA = "0x59BA60", Offset = "0x59AA60", VA = "0x18059BA60", Slot = "6")]
	public override void DeserializeFromLobbyMessage(DataReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020D0")]
	[Cpp2IlInjected.Address(RVA = "0x59B9E0", Offset = "0x59A9E0", VA = "0x18059B9E0")]
	public BoolMessage()
	{
	}
}
