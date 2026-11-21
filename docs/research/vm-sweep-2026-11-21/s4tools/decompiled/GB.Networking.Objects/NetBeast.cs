using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Networking.Objects;

[Cpp2IlInjected.Token(Token = "0x200084D")]
public class NetBeast : NetPlayer
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40029AB")]
	public NetCostume Costume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40029AC")]
	public Color PrimaryColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40029AD")]
	public Color CostumeColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40029AE")]
	public int GangId;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x40029AF")]
	public bool Dummy;

	[Cpp2IlInjected.Token(Token = "0x60032B3")]
	[Cpp2IlInjected.Address(RVA = "0x6FB1D0", Offset = "0x6FA1D0", VA = "0x1806FB1D0")]
	public NetBeast()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032B4")]
	[Cpp2IlInjected.Address(RVA = "0x6FB1F0", Offset = "0x6FA1F0", VA = "0x1806FB1F0")]
	public NetBeast(int controllerId, NetCostume costume, Color primaryColor, Color costumeColor, int gangId = -1, PlayerType pType = PlayerType.Player, bool dummy = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032B5")]
	[Cpp2IlInjected.Address(RVA = "0x6FB230", Offset = "0x6FA230", VA = "0x1806FB230", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032B6")]
	[Cpp2IlInjected.Address(RVA = "0x6FB480", Offset = "0x6FA480", VA = "0x1806FB480", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032B7")]
	[Cpp2IlInjected.Address(RVA = "0x6FB6A0", Offset = "0x6FA6A0", VA = "0x1806FB6A0", Slot = "6")]
	public override string ToString()
	{
		return null;
	}
}
