using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace GB.Networking.Objects;

[Cpp2IlInjected.Token(Token = "0x2000851")]
public class NetData : NetConnectionAssociation
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40029B4")]
	private byte[] _data;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40029B5")]
	private int size;

	[Cpp2IlInjected.Token(Token = "0x17000530")]
	public byte[] Data
	{
		[Cpp2IlInjected.Token(Token = "0x60032C7")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60032C8")]
	[Cpp2IlInjected.Address(RVA = "0x6FC900", Offset = "0x6FB900", VA = "0x1806FC900")]
	public NetData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032C9")]
	[Cpp2IlInjected.Address(RVA = "0x6FC910", Offset = "0x6FB910", VA = "0x1806FC910")]
	public NetData(byte[] data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032CA")]
	[Cpp2IlInjected.Address(RVA = "0x6FC930", Offset = "0x6FB930", VA = "0x1806FC930")]
	public NetData(byte[] data, int size)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032CB")]
	[Cpp2IlInjected.Address(RVA = "0x6FC930", Offset = "0x6FB930", VA = "0x1806FC930")]
	public void Set(byte[] data, int size)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032CC")]
	[Cpp2IlInjected.Address(RVA = "0x6FC940", Offset = "0x6FB940", VA = "0x1806FC940", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032CD")]
	[Cpp2IlInjected.Address(RVA = "0x6FC9C0", Offset = "0x6FB9C0", VA = "0x1806FC9C0", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032CE")]
	[Cpp2IlInjected.Address(RVA = "0x6FCA20", Offset = "0x6FBA20", VA = "0x1806FCA20", Slot = "6")]
	public override string ToString()
	{
		return null;
	}
}
