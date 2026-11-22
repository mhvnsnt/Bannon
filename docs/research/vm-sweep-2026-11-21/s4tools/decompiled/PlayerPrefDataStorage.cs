using Cpp2IlInjected;

[Cpp2IlInjected.Token(Token = "0x2000063")]
public class PlayerPrefDataStorage : IDataStorage
{
	[Cpp2IlInjected.Token(Token = "0x4000161")]
	private const string PLAYER_PREF_KEY = "Costumes\\SaveData";

	[Cpp2IlInjected.Token(Token = "0x60001F6")]
	[Cpp2IlInjected.Address(RVA = "0x3D7E30", Offset = "0x3D6E30", VA = "0x1803D7E30", Slot = "4")]
	public void Save(string data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60001F7")]
	[Cpp2IlInjected.Address(RVA = "0x3D7EA0", Offset = "0x3D6EA0", VA = "0x1803D7EA0", Slot = "5")]
	public string Load()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60001F8")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "6")]
	public void Shutdown()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60001F9")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public PlayerPrefDataStorage()
	{
	}
}
