using Costumes;
using Cpp2IlInjected;
using Femur;
using UnityEngine.Networking;

namespace GB.Networking.Objects;

[Cpp2IlInjected.Token(Token = "0x200084A")]
public class NetCostume : MessageBase
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40029A0")]
	public int Version;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40029A1")]
	public string Name;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40029A2")]
	public Actor.Voice Voice;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40029A3")]
	public NetCostumeCloudData CloudData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40029A4")]
	public NetCostumeArticle[] NetCostumeArticles;

	[Cpp2IlInjected.Token(Token = "0x60032A5")]
	[Cpp2IlInjected.Address(RVA = "0x6FA680", Offset = "0x6F9680", VA = "0x1806FA680")]
	public NetCostume()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032A6")]
	[Cpp2IlInjected.Address(RVA = "0x6FA6D0", Offset = "0x6F96D0", VA = "0x1806FA6D0")]
	public NetCostume(CostumeSaveEntry entry)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032A7")]
	[Cpp2IlInjected.Address(RVA = "0x6FA950", Offset = "0x6F9950", VA = "0x1806FA950")]
	public CostumeSaveEntry ExtractCostumeEntry()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60032A8")]
	[Cpp2IlInjected.Address(RVA = "0x6FAB40", Offset = "0x6F9B40", VA = "0x1806FAB40", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032A9")]
	[Cpp2IlInjected.Address(RVA = "0x6FACC0", Offset = "0x6F9CC0", VA = "0x1806FACC0", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
