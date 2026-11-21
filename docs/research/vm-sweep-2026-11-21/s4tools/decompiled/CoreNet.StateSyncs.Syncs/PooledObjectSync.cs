using CoreNet.StateSync.Syncs;
using Cpp2IlInjected;

namespace CoreNet.StateSyncs.Syncs;

[Cpp2IlInjected.Token(Token = "0x200042E")]
public class PooledObjectSync : RigidbodySync
{
	[Cpp2IlInjected.Token(Token = "0x6001758")]
	[Cpp2IlInjected.Address(RVA = "0x4B5390", Offset = "0x4B4390", VA = "0x1804B5390", Slot = "4")]
	public override void SetSyncing(bool syncing, bool isServer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001759")]
	[Cpp2IlInjected.Address(RVA = "0x3E98E0", Offset = "0x3E88E0", VA = "0x1803E98E0")]
	public PooledObjectSync()
	{
	}
}
