using CS.CorePlatform;
using CS.CorePlatform.Utils.Data;
using Coatsink.Platform.Systems.User;
using Costumes;
using Cpp2IlInjected;
using Femur;
using GB.Platform.Lobby.Utils;
using GB.UI.Beasts;

namespace GB.Platform.Lobby.Messages;

[Cpp2IlInjected.Token(Token = "0x200058D")]
public class LobbySnapshot : LobbyMessage
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001CEA")]
	private ConnectionStateBeast[] _states;

	[Cpp2IlInjected.Token(Token = "0x170002FE")]
	public ConnectionStateBeast[] States
	{
		[Cpp2IlInjected.Token(Token = "0x60020F6")]
		[Cpp2IlInjected.Address(RVA = "0x3BED90", Offset = "0x3BDD90", VA = "0x1803BED90")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60020F7")]
	[Cpp2IlInjected.Address(RVA = "0x59D700", Offset = "0x59C700", VA = "0x18059D700")]
	public LobbySnapshot()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020F8")]
	[Cpp2IlInjected.Address(RVA = "0x59D730", Offset = "0x59C730", VA = "0x18059D730")]
	public void SetSize(int size)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020F9")]
	[Cpp2IlInjected.Address(RVA = "0x59D910", Offset = "0x59C910", VA = "0x18059D910")]
	public void SetSize(int slot, int size)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020FA")]
	[Cpp2IlInjected.Address(RVA = "0x59D980", Offset = "0x59C980", VA = "0x18059D980")]
	public void SetMainID(int slot, BaseUserInfo value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020FB")]
	[Cpp2IlInjected.Address(RVA = "0x59DAE0", Offset = "0x59CAE0", VA = "0x18059DAE0")]
	public void SetAllowed(int slot, int index, bool value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020FC")]
	[Cpp2IlInjected.Address(RVA = "0x59DB60", Offset = "0x59CB60", VA = "0x18059DB60")]
	public void SetName(int slot, int index, string value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020FD")]
	[Cpp2IlInjected.Address(RVA = "0x59DBC0", Offset = "0x59CBC0", VA = "0x18059DBC0")]
	public void SetID(int slot, int index, OnlineID value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020FE")]
	[Cpp2IlInjected.Address(RVA = "0x59DC40", Offset = "0x59CC40", VA = "0x18059DC40")]
	public void SetBeastInfo(int slot, int index, int controllerID, BeastUtils.PlayerState state, int team, int colour, Actor.Voice voice, CostumeSaveEntry costume)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020FF")]
	[Cpp2IlInjected.Address(RVA = "0x59DD50", Offset = "0x59CD50", VA = "0x18059DD50", Slot = "4")]
	protected override void Serialize(DataWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002100")]
	[Cpp2IlInjected.Address(RVA = "0x59DE10", Offset = "0x59CE10", VA = "0x18059DE10", Slot = "6")]
	public override void DeserializeFromLobbyMessage(DataReader reader)
	{
	}
}
