using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Networking.Messages;

[Cpp2IlInjected.Token(Token = "0x200085A")]
public class NetSpawnObjectMessage : MessageBase
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40029CF")]
	public int objectID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
	[Cpp2IlInjected.Token(Token = "0x40029D0")]
	public Vector3 worldPos;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40029D1")]
	public bool randomiseRotation;

	[Cpp2IlInjected.Token(Token = "0x60032F9")]
	[Cpp2IlInjected.Address(RVA = "0x6FF880", Offset = "0x6FE880", VA = "0x1806FF880")]
	public NetSpawnObjectMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032FA")]
	[Cpp2IlInjected.Address(RVA = "0x6FF890", Offset = "0x6FE890", VA = "0x1806FF890")]
	public NetSpawnObjectMessage(int objectId, Vector3 pos, bool randomRot)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032FB")]
	[Cpp2IlInjected.Address(RVA = "0x6FF8B0", Offset = "0x6FE8B0", VA = "0x1806FF8B0", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032FC")]
	[Cpp2IlInjected.Address(RVA = "0x6FF940", Offset = "0x6FE940", VA = "0x1806FF940", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
