using Cpp2IlInjected;

namespace CoreNet.StateSync.Triggers;

[Cpp2IlInjected.Token(Token = "0x200040D")]
public class BendableJointSyncTrigger : BreakableJointSyncTrigger
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40015FD")]
	private BendableBreakJoint _bendBreak;

	[Cpp2IlInjected.Token(Token = "0x60015FC")]
	[Cpp2IlInjected.Address(RVA = "0x4A3AD0", Offset = "0x4A2AD0", VA = "0x1804A3AD0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015FD")]
	[Cpp2IlInjected.Address(RVA = "0x4A3AB0", Offset = "0x4A2AB0", VA = "0x1804A3AB0")]
	public void AlertJointRecreated()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015FE")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public BendableJointSyncTrigger()
	{
	}
}
