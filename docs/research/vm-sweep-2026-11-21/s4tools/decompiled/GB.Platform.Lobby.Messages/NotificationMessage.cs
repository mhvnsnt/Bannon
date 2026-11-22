using CS.CorePlatform.Utils.Data;
using Cpp2IlInjected;

namespace GB.Platform.Lobby.Messages;

[Cpp2IlInjected.Token(Token = "0x2000596")]
public class NotificationMessage : LobbyMessage
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001D03")]
	private string _info;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001D04")]
	private bool _error;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4001D05")]
	private float _timer;

	[Cpp2IlInjected.Token(Token = "0x17000316")]
	public string Info
	{
		[Cpp2IlInjected.Token(Token = "0x600214C")]
		[Cpp2IlInjected.Address(RVA = "0x3BED90", Offset = "0x3BDD90", VA = "0x1803BED90")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x600214D")]
		[Cpp2IlInjected.Address(RVA = "0x59C0F0", Offset = "0x59B0F0", VA = "0x18059C0F0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000317")]
	public bool Error
	{
		[Cpp2IlInjected.Token(Token = "0x600214E")]
		[Cpp2IlInjected.Address(RVA = "0x508C30", Offset = "0x507C30", VA = "0x180508C30")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x600214F")]
		[Cpp2IlInjected.Address(RVA = "0x59FB30", Offset = "0x59EB30", VA = "0x18059FB30")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000318")]
	public float Time
	{
		[Cpp2IlInjected.Token(Token = "0x6002150")]
		[Cpp2IlInjected.Address(RVA = "0x59FB40", Offset = "0x59EB40", VA = "0x18059FB40")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x6002151")]
		[Cpp2IlInjected.Address(RVA = "0x59FB50", Offset = "0x59EB50", VA = "0x18059FB50")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600214B")]
	[Cpp2IlInjected.Address(RVA = "0x59FAF0", Offset = "0x59EAF0", VA = "0x18059FAF0")]
	public NotificationMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002152")]
	[Cpp2IlInjected.Address(RVA = "0x59FB70", Offset = "0x59EB70", VA = "0x18059FB70", Slot = "6")]
	public override void DeserializeFromLobbyMessage(DataReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002153")]
	[Cpp2IlInjected.Address(RVA = "0x59FBE0", Offset = "0x59EBE0", VA = "0x18059FBE0", Slot = "4")]
	protected override void Serialize(DataWriter writer)
	{
	}
}
