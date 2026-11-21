using Cpp2IlInjected;

namespace CoreNet.StateSync.BDSM;

[Cpp2IlInjected.Token(Token = "0x2000420")]
public interface IDominant
{
	[Cpp2IlInjected.Token(Token = "0x6001679")]
	[Cpp2IlInjected.Address(Slot = "0")]
	Demand Supplicate(SubmissiveRigidbody sub);
}
