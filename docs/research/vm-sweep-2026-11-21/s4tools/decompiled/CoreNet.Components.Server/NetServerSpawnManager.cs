using CoreNet.Objects;
using CoreNet.Utils;
using Cpp2IlInjected;

namespace CoreNet.Components.Server;

[Cpp2IlInjected.Token(Token = "0x20003FF")]
public abstract class NetServerSpawnManager : NetComponent
{
	[Cpp2IlInjected.Token(Token = "0x6001583")]
	[Cpp2IlInjected.Address(Slot = "4")]
	public abstract CoreNetSpawnPosition RetrieveSpawnPointForPlayer<T>(T player, SpawnParams parameters) where T : NetPlayer;

	[Cpp2IlInjected.Token(Token = "0x6001584")]
	[Cpp2IlInjected.Address(Slot = "5")]
	public abstract CoreNetSpawnPosition[] RetrieveAllSpawnPoints(SpawnParams parameters);

	[Cpp2IlInjected.Token(Token = "0x6001585")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	protected NetServerSpawnManager()
	{
	}
}
