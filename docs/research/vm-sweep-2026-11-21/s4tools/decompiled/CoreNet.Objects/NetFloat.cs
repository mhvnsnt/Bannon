using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Objects;

[Cpp2IlInjected.Token(Token = "0x20003BF")]
public class NetFloat : NetObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400152E")]
	public float Value;

	[Cpp2IlInjected.Token(Token = "0x6001423")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetFloat()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001424")]
	[Cpp2IlInjected.Address(RVA = "0x491A80", Offset = "0x490A80", VA = "0x180491A80")]
	public NetFloat(float value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001425")]
	[Cpp2IlInjected.Address(RVA = "0x491A90", Offset = "0x490A90", VA = "0x180491A90", Slot = "6")]
	public override string ToString()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001426")]
	[Cpp2IlInjected.Address(RVA = "0x491B00", Offset = "0x490B00", VA = "0x180491B00", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001427")]
	[Cpp2IlInjected.Address(RVA = "0x491B30", Offset = "0x490B30", VA = "0x180491B30", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}
