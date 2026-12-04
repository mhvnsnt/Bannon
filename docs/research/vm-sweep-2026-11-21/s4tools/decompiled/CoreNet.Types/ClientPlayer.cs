using System;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace CoreNet.Types;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x200038F")]
public class ClientPlayer
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400148A")]
	public Actor ActorTemplate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400148B")]
	public int PlayerID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x400148C")]
	public int GangID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400148D")]
	public short ControllerID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400148E")]
	public Actor LivingBeastRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400148F")]
	public Color PrimaryColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001490")]
	public Color CostumeColor;

	[Cpp2IlInjected.Token(Token = "0x60012FC")]
	[Cpp2IlInjected.Address(RVA = "0x483F90", Offset = "0x482F90", VA = "0x180483F90")]
	public ClientPlayer(int playerID, short controlID)
	{
	}
}
