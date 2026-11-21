using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Networking.Messaging.Messages;

[Cpp2IlInjected.Token(Token = "0x200085C")]
public class NetServerMessage : MessageBase
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40029EF")]
	public float lifeTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
	[Cpp2IlInjected.Token(Token = "0x40029F0")]
	public float fadeTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40029F1")]
	public string message;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40029F2")]
	public Color colour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40029F3")]
	public Vector3 offSet;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x40029F4")]
	public bool world;

	[Cpp2IlInjected.Token(Token = "0x60032FD")]
	[Cpp2IlInjected.Address(RVA = "0x6FF9E0", Offset = "0x6FE9E0", VA = "0x1806FF9E0")]
	public NetServerMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032FE")]
	[Cpp2IlInjected.Address(RVA = "0x6FFA70", Offset = "0x6FEA70", VA = "0x1806FFA70")]
	public NetServerMessage(string text, float messageLifeTime = 1f)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032FF")]
	[Cpp2IlInjected.Address(RVA = "0x6FFB20", Offset = "0x6FEB20", VA = "0x1806FFB20")]
	public NetServerMessage(string text, Vector3 worldSpace, float messageLifeTime = 1f)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003300")]
	[Cpp2IlInjected.Address(RVA = "0x6FFBD0", Offset = "0x6FEBD0", VA = "0x1806FFBD0", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003301")]
	[Cpp2IlInjected.Address(RVA = "0x6FFCD0", Offset = "0x6FECD0", VA = "0x1806FFCD0", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
