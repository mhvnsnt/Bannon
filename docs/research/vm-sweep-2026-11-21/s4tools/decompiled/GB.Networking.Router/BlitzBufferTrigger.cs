using Cpp2IlInjected;
using UnityEngine.Networking;

namespace GB.Networking.Router;

[Cpp2IlInjected.Token(Token = "0x2000893")]
public class BlitzBufferTrigger : NetworkBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002A67")]
	public PooledObjectSyncTrigger[] _syncTriggers;

	[Cpp2IlInjected.Token(Token = "0x6003454")]
	[Cpp2IlInjected.Address(RVA = "0x718C70", Offset = "0x717C70", VA = "0x180718C70")]
	public void PauseSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003455")]
	[Cpp2IlInjected.Address(RVA = "0x718D70", Offset = "0x717D70", VA = "0x180718D70")]
	public void ResumeSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003456")]
	[Cpp2IlInjected.Address(RVA = "0x718E70", Offset = "0x717E70", VA = "0x180718E70")]
	public BlitzBufferTrigger()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003457")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003458")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6003459")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600345A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
