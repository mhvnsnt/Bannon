using Cpp2IlInjected;
using GB.Networking.StateSync.Syncs;

namespace CoreNet.StateSync.Triggers;

[Cpp2IlInjected.Token(Token = "0x2000413")]
internal struct JointCache
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001606")]
	public float cachedBreakForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
	[Cpp2IlInjected.Token(Token = "0x4001607")]
	public float cachedBreakTorque;

	[Cpp2IlInjected.Token(Token = "0x6001610")]
	[Cpp2IlInjected.Address(RVA = "0x4A44B0", Offset = "0x4A34B0", VA = "0x1804A44B0")]
	public JointCache(BreakableJointSync.JointInvulnerables joint)
	{
	}
}
