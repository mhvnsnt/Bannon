using System;
using Cpp2IlInjected;
using Newtonsoft.Json;

namespace GB.Config;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20007D4")]
public class GameConfig
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40027EA")]
	[JsonProperty("map")]
	public string Map;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40027EB")]
	[JsonProperty("mode")]
	public string Mode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40027EC")]
	[JsonProperty("max_score")]
	public int Score;

	[Cpp2IlInjected.Token(Token = "0x600302E")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public GameConfig()
	{
	}
}
