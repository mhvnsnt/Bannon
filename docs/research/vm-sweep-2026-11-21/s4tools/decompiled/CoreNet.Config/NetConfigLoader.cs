using Cpp2IlInjected;
using Unity.Services.Multiplay;

namespace CoreNet.Config;

[Cpp2IlInjected.Token(Token = "0x200039F")]
public class NetConfigLoader
{
	[Cpp2IlInjected.Token(Token = "0x6001362")]
	[Cpp2IlInjected.Address(RVA = "0x488F00", Offset = "0x487F00", VA = "0x180488F00")]
	public static ServerConfig LoadServerConfig()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001363")]
	[Cpp2IlInjected.Address(RVA = "0x489690", Offset = "0x488690", VA = "0x180489690")]
	public static ServerConfig LoadServerConfig(Unity.Services.Multiplay.ServerConfig config)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001364")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetConfigLoader()
	{
	}
}
