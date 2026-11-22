using CS.CorePlatform.Utils.Data;
using Cpp2IlInjected;

namespace GB.Platform.Lobby.Messages;

[Cpp2IlInjected.Token(Token = "0x2000586")]
public class LobbyMessage : PlatformMessageBase
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001CC9")]
	private byte _type;

	[Cpp2IlInjected.Token(Token = "0x170002F1")]
	public byte Type
	{
		[Cpp2IlInjected.Token(Token = "0x60020C7")]
		[Cpp2IlInjected.Address(RVA = "0x551330", Offset = "0x550330", VA = "0x180551330")]
		get
		{
			return default(byte);
		}
		[Cpp2IlInjected.Token(Token = "0x60020C6")]
		[Cpp2IlInjected.Address(RVA = "0x59B880", Offset = "0x59A880", VA = "0x18059B880")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60020C8")]
	[Cpp2IlInjected.Address(RVA = "0x59B890", Offset = "0x59A890", VA = "0x18059B890", Slot = "4")]
	protected override void Serialize(DataWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020C9")]
	[Cpp2IlInjected.Address(RVA = "0x59B8D0", Offset = "0x59A8D0", VA = "0x18059B8D0", Slot = "5")]
	protected override void Deserialize(DataReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020CA")]
	[Cpp2IlInjected.Address(RVA = "0x59B960", Offset = "0x59A960", VA = "0x18059B960", Slot = "6")]
	public virtual void DeserializeFromLobbyMessage(DataReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020CB")]
	[Cpp2IlInjected.Address(RVA = "0x59B9E0", Offset = "0x59A9E0", VA = "0x18059B9E0")]
	public LobbyMessage()
	{
	}
}
