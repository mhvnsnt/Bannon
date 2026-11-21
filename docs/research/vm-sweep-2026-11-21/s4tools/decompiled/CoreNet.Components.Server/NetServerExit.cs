using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Components.Server;

[Cpp2IlInjected.Token(Token = "0x20003F3")]
public class NetServerExit : NetComponent
{
	[Cpp2IlInjected.Token(Token = "0x600152B")]
	[Cpp2IlInjected.Address(RVA = "0x497B40", Offset = "0x496B40", VA = "0x180497B40")]
	public void RequestExit(NetworkConnection conn, string reason)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600152C")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public NetServerExit()
	{
	}
}
