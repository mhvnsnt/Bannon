using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using Newtonsoft.Json;

namespace GB.Config;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20007D3")]
public class RotationConfig
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40027E4")]
	[JsonProperty("random")]
	public bool Random;

	[Cpp2IlInjected.FieldOffset(Offset = "0x11")]
	[Cpp2IlInjected.Token(Token = "0x40027E5")]
	[JsonProperty("restart_on_completion")]
	public bool RestartOnCompletion;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
	[Cpp2IlInjected.Token(Token = "0x40027E6")]
	[JsonProperty("max_players")]
	public int MaxPlayers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40027E7")]
	[JsonProperty("wins")]
	public int Wins;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x40027E8")]
	[JsonProperty("stage_time_limit")]
	public int StageTimeLimit;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40027E9")]
	[JsonProperty("games")]
	public List<GameConfig> GameConfigs;

	[Cpp2IlInjected.Token(Token = "0x600302D")]
	[Cpp2IlInjected.Address(RVA = "0x6D4D00", Offset = "0x6D3D00", VA = "0x1806D4D00")]
	public RotationConfig()
	{
	}
}
