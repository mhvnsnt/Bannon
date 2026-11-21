using Cpp2IlInjected;

namespace CoreNet.StateSync.Triggers;

[Cpp2IlInjected.Token(Token = "0x200040E")]
public class BreakableJointSyncTrigger : BaseSyncTrigger
{
	[Cpp2IlInjected.Token(Token = "0x60015FF")]
	[Cpp2IlInjected.Address(RVA = "0x4A3A90", Offset = "0x4A2A90", VA = "0x1804A3A90")]
	private void OnJointBreak(float breakForce)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001600")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public BreakableJointSyncTrigger()
	{
	}
}
