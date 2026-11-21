using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace GB.Networking.Objects;

[Cpp2IlInjected.Token(Token = "0x200084F")]
public class NetByteArray : NetObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40029B2")]
	public byte[] Data;

	[Cpp2IlInjected.Token(Token = "0x60032BC")]
	[Cpp2IlInjected.Address(RVA = "0x6FBE10", Offset = "0x6FAE10", VA = "0x1806FBE10")]
	public NetByteArray()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032BD")]
	[Cpp2IlInjected.Address(RVA = "0x385220", Offset = "0x384220", VA = "0x180385220")]
	public NetByteArray(byte[] data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032BE")]
	[Cpp2IlInjected.Address(RVA = "0x6FBE20", Offset = "0x6FAE20", VA = "0x1806FBE20", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032BF")]
	[Cpp2IlInjected.Address(RVA = "0x6FBFD0", Offset = "0x6FAFD0", VA = "0x1806FBFD0", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032C0")]
	[Cpp2IlInjected.Address(RVA = "0x6FC070", Offset = "0x6FB070", VA = "0x1806FC070", Slot = "6")]
	public override string ToString()
	{
		return null;
	}
}
