using CoreNet.Messaging.Messages;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Components.Server;

[Cpp2IlInjected.Token(Token = "0x20003F2")]
public class NetServerCatchUp : NetComponent
{
	[Cpp2IlInjected.Token(Token = "0x6001528")]
	[Cpp2IlInjected.Address(RVA = "0x497910", Offset = "0x496910", VA = "0x180497910")]
	private new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001529")]
	[Cpp2IlInjected.Address(RVA = "0x497A00", Offset = "0x496A00", VA = "0x180497A00")]
	private void OnCatchUpRequest(NetNullMessage message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600152A")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public NetServerCatchUp()
	{
	}
}
