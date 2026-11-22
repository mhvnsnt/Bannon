using System;
using Cpp2IlInjected;
using GB.Gamemodes;
using UnityEngine.Localization;

namespace GB.UI;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20006E2")]
public struct GameModeData
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40022DD")]
	public GameModeEnum Mode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
	[Cpp2IlInjected.Token(Token = "0x40022DE")]
	public LocalizedString ModeName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40022DF")]
	public LocalizedString ModeCondition;
}
