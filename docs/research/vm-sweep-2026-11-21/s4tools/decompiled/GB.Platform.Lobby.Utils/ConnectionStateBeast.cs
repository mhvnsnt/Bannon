using CS.CorePlatform.Utils.Data;
using Costumes;
using Cpp2IlInjected;
using Femur;
using GB.UI.Beasts;

namespace GB.Platform.Lobby.Utils;

[Cpp2IlInjected.Token(Token = "0x2000585")]
public class ConnectionStateBeast : ConnectionState
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001CC8")]
	private BeastInfo[] _beastInfo;

	[Cpp2IlInjected.Token(Token = "0x170002F0")]
	public BeastInfo[] BeastInfo
	{
		[Cpp2IlInjected.Token(Token = "0x60020C0")]
		[Cpp2IlInjected.Address(RVA = "0x4EF3D0", Offset = "0x4EE3D0", VA = "0x1804EF3D0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60020C1")]
	[Cpp2IlInjected.Address(RVA = "0x59B340", Offset = "0x59A340", VA = "0x18059B340")]
	public bool SetBeastInfo(int slot, int controllerID, BeastUtils.PlayerState state, int team, int colour, Actor.Voice voice, CostumeSaveEntry costume)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60020C2")]
	[Cpp2IlInjected.Address(RVA = "0x59B400", Offset = "0x59A400", VA = "0x18059B400", Slot = "4")]
	public override bool SetSize(int size)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60020C3")]
	[Cpp2IlInjected.Address(RVA = "0x59B680", Offset = "0x59A680", VA = "0x18059B680", Slot = "5")]
	public override void Serialize(DataWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020C4")]
	[Cpp2IlInjected.Address(RVA = "0x59B780", Offset = "0x59A780", VA = "0x18059B780", Slot = "6")]
	public override bool Deserialize(DataReader reader)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60020C5")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public ConnectionStateBeast()
	{
	}
}
