using System;
using Cpp2IlInjected;

namespace GB.Gamemodes;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20005C8")]
public class ModeMapStatus
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001E07")]
	public string MapName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001E08")]
	public bool Enabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001E09")]
	public GameModeEnum AllowedModesLocal;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001E0A")]
	public GameModeEnum AllowedModesOnline;

	[Cpp2IlInjected.Token(Token = "0x6002260")]
	[Cpp2IlInjected.Address(RVA = "0x5B0370", Offset = "0x5AF370", VA = "0x1805B0370")]
	public ModeMapStatus()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002261")]
	[Cpp2IlInjected.Address(RVA = "0x5B03C0", Offset = "0x5AF3C0", VA = "0x1805B03C0")]
	public ModeMapStatus(string mapName, bool enabled)
	{
	}
}
