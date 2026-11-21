using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace CoreNet.Objects;

[Cpp2IlInjected.Token(Token = "0x20003C3")]
public abstract class NetPlayer : NetConnectionAssociation
{
	[Cpp2IlInjected.Token(Token = "0x20003C4")]
	public enum PlayerType
	{
		[Cpp2IlInjected.Token(Token = "0x400153C")]
		Player,
		[Cpp2IlInjected.Token(Token = "0x400153D")]
		AI
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001535")]
	public int ControllerId;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001536")]
	public NetworkInstanceId IdentityId;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001537")]
	public bool Alive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x21")]
	[Cpp2IlInjected.Token(Token = "0x4001538")]
	public bool GameOver;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4001539")]
	public PlayerType playerType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400153A")]
	public GameObject Instance;

	[Cpp2IlInjected.Token(Token = "0x6001439")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetPlayer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600143A")]
	[Cpp2IlInjected.Address(RVA = "0x492180", Offset = "0x491180", VA = "0x180492180")]
	public NetPlayer(int controllerId)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600143B")]
	[Cpp2IlInjected.Address(RVA = "0x492190", Offset = "0x491190", VA = "0x180492190", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600143C")]
	[Cpp2IlInjected.Address(RVA = "0x4922A0", Offset = "0x4912A0", VA = "0x1804922A0", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
