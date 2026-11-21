using System.Collections.Generic;
using CS.CorePlatform.Utils.Data;
using Cpp2IlInjected;

namespace GB.Platform.Lobby.Messages;

[Cpp2IlInjected.Token(Token = "0x2000588")]
public class BoolListMessage : LobbyMessage
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001CCB")]
	private List<bool> _list;

	[Cpp2IlInjected.Token(Token = "0x170002F3")]
	public int Total
	{
		[Cpp2IlInjected.Token(Token = "0x60020D1")]
		[Cpp2IlInjected.Address(RVA = "0x59BAB0", Offset = "0x59AAB0", VA = "0x18059BAB0")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60020D2")]
	[Cpp2IlInjected.Address(RVA = "0x59BAF0", Offset = "0x59AAF0", VA = "0x18059BAF0")]
	public void SetPoint(int index, bool value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020D3")]
	[Cpp2IlInjected.Address(RVA = "0x59BC40", Offset = "0x59AC40", VA = "0x18059BC40")]
	public bool GetPoint(int index)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60020D4")]
	[Cpp2IlInjected.Address(RVA = "0x59BCD0", Offset = "0x59ACD0", VA = "0x18059BCD0", Slot = "4")]
	protected override void Serialize(DataWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020D5")]
	[Cpp2IlInjected.Address(RVA = "0x59BDD0", Offset = "0x59ADD0", VA = "0x18059BDD0", Slot = "6")]
	public override void DeserializeFromLobbyMessage(DataReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020D6")]
	[Cpp2IlInjected.Address(RVA = "0x59BFD0", Offset = "0x59AFD0", VA = "0x18059BFD0")]
	public BoolListMessage()
	{
	}
}
