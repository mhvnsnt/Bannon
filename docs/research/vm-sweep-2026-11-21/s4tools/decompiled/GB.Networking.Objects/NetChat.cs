using System.Collections.Generic;
using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace GB.Networking.Objects;

[Cpp2IlInjected.Token(Token = "0x2000850")]
public class NetChat : NetConnectionAssociation
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40029B3")]
	private List<bool> _communication;

	[Cpp2IlInjected.Token(Token = "0x60032C1")]
	[Cpp2IlInjected.Address(RVA = "0x6FC0F0", Offset = "0x6FB0F0", VA = "0x1806FC0F0", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032C2")]
	[Cpp2IlInjected.Address(RVA = "0x6FC2B0", Offset = "0x6FB2B0", VA = "0x1806FC2B0", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032C3")]
	[Cpp2IlInjected.Address(RVA = "0x6FC420", Offset = "0x6FB420", VA = "0x1806FC420")]
	public void SetVoice(int controller, bool active)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032C4")]
	[Cpp2IlInjected.Address(RVA = "0x6FC580", Offset = "0x6FB580", VA = "0x1806FC580")]
	public bool GetVoice(int controller)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60032C5")]
	[Cpp2IlInjected.Address(RVA = "0x6FC610", Offset = "0x6FB610", VA = "0x1806FC610", Slot = "6")]
	public override string ToString()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60032C6")]
	[Cpp2IlInjected.Address(RVA = "0x6FC890", Offset = "0x6FB890", VA = "0x1806FC890")]
	public NetChat()
	{
	}
}
