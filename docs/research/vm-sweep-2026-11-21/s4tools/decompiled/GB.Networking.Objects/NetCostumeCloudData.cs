using Cpp2IlInjected;
using UnityEngine.Networking;

namespace GB.Networking.Objects;

[Cpp2IlInjected.Token(Token = "0x200084C")]
public class NetCostumeCloudData : MessageBase
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40029A7")]
	public string id;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40029A8")]
	public string code;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40029A9")]
	public string data;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40029AA")]
	public string timestamp;

	[Cpp2IlInjected.Token(Token = "0x60032AE")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetCostumeCloudData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032AF")]
	[Cpp2IlInjected.Address(RVA = "0x6FAF50", Offset = "0x6F9F50", VA = "0x1806FAF50")]
	public NetCostumeCloudData(CostumeCloudSaveLoad.CostumeCloudData cloudData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032B0")]
	[Cpp2IlInjected.Address(RVA = "0x6FAF80", Offset = "0x6F9F80", VA = "0x1806FAF80", Slot = "3")]
	public override string ToString()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60032B1")]
	[Cpp2IlInjected.Address(RVA = "0x6FB100", Offset = "0x6FA100", VA = "0x1806FB100", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032B2")]
	[Cpp2IlInjected.Address(RVA = "0x6FB170", Offset = "0x6FA170", VA = "0x1806FB170", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
