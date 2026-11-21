using System.Collections.Generic;
using CS.CorePlatform.Utils.Data;
using Cpp2IlInjected;

namespace GB.Platform.Lobby.Messages;

[Cpp2IlInjected.Token(Token = "0x2000592")]
public class ColourUpdateMessage : LobbyMessage
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001CFB")]
	private LobbyColourLocker.ColourLock[] _locks;

	[Cpp2IlInjected.Token(Token = "0x1700030E")]
	public int Total
	{
		[Cpp2IlInjected.Token(Token = "0x6002130")]
		[Cpp2IlInjected.Address(RVA = "0x59F130", Offset = "0x59E130", VA = "0x18059F130")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600212C")]
	[Cpp2IlInjected.Address(RVA = "0x59EEB0", Offset = "0x59DEB0", VA = "0x18059EEB0")]
	public ColourUpdateMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600212D")]
	[Cpp2IlInjected.Address(RVA = "0x59EEF0", Offset = "0x59DEF0", VA = "0x18059EEF0")]
	public ColourUpdateMessage(ColourUpdateMessage copy)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600212E")]
	[Cpp2IlInjected.Address(RVA = "0x59EF60", Offset = "0x59DF60", VA = "0x18059EF60")]
	public void Copy(ColourUpdateMessage copy)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600212F")]
	[Cpp2IlInjected.Address(RVA = "0x59EF90", Offset = "0x59DF90", VA = "0x18059EF90")]
	public void UpdateColourLocks(List<LobbyColourLocker.ColourLock> data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002131")]
	[Cpp2IlInjected.Address(RVA = "0x59F140", Offset = "0x59E140", VA = "0x18059F140")]
	public LobbyColourLocker.ColourLock GetData(int i)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002132")]
	[Cpp2IlInjected.Address(RVA = "0x59F1D0", Offset = "0x59E1D0", VA = "0x18059F1D0", Slot = "4")]
	protected override void Serialize(DataWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002133")]
	[Cpp2IlInjected.Address(RVA = "0x59F390", Offset = "0x59E390", VA = "0x18059F390", Slot = "6")]
	public override void DeserializeFromLobbyMessage(DataReader reader)
	{
	}
}
