using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace GB.Networking.Objects;

[Cpp2IlInjected.Token(Token = "0x200084E")]
public class NetBeastRef : NetConnectionAssociation
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40029B0")]
	private NetPlayer.PlayerType Type;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x40029B1")]
	private int ControllerID;

	[Cpp2IlInjected.Token(Token = "0x60032B8")]
	[Cpp2IlInjected.Address(RVA = "0x6FBBB0", Offset = "0x6FABB0", VA = "0x1806FBBB0")]
	public NetBeastRef(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032B9")]
	[Cpp2IlInjected.Address(RVA = "0x6FBBE0", Offset = "0x6FABE0", VA = "0x1806FBBE0", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032BA")]
	[Cpp2IlInjected.Address(RVA = "0x6FBCE0", Offset = "0x6FACE0", VA = "0x1806FBCE0", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032BB")]
	[Cpp2IlInjected.Address(RVA = "0x6FBD40", Offset = "0x6FAD40", VA = "0x1806FBD40", Slot = "6")]
	public override string ToString()
	{
		return null;
	}
}
