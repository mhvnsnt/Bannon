using Cpp2IlInjected;
using Newtonsoft.Json;

namespace CoreNet.Config;

[Cpp2IlInjected.Token(Token = "0x200039E")]
public class ServerConfig
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40014D6")]
	[JsonProperty("ip")]
	public string Ip;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40014D7")]
	[JsonProperty("port")]
	public int ServerPort;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40014D8")]
	[JsonProperty("password")]
	public string Password;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40014D9")]
	[JsonProperty("server_name")]
	public string ServerName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40014DA")]
	[JsonProperty("public")]
	public bool Public;

	[Cpp2IlInjected.Token(Token = "0x6001361")]
	[Cpp2IlInjected.Address(RVA = "0x488E90", Offset = "0x487E90", VA = "0x180488E90")]
	public ServerConfig()
	{
	}
}
