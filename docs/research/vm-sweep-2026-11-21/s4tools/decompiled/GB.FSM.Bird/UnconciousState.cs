using Cpp2IlInjected;
using GB.Game.Critters;

namespace GB.FSM.Bird;

[Cpp2IlInjected.Token(Token = "0x2000523")]
public class UnconciousState : BirdFSMState
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001A68")]
	private BirdActor actorRef;

	[Cpp2IlInjected.Token(Token = "0x6001D50")]
	[Cpp2IlInjected.Address(RVA = "0x52E320", Offset = "0x52D320", VA = "0x18052E320")]
	public UnconciousState(BirdFSM stateMachine)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D51")]
	[Cpp2IlInjected.Address(RVA = "0x52E390", Offset = "0x52D390", VA = "0x18052E390", Slot = "4")]
	public override void EnterServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D52")]
	[Cpp2IlInjected.Address(RVA = "0x52E470", Offset = "0x52D470", VA = "0x18052E470", Slot = "6")]
	public override void FixedUpdateLogicServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D53")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "8")]
	public override void ExitServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D54")]
	[Cpp2IlInjected.Address(RVA = "0x52E300", Offset = "0x52D300", VA = "0x18052E300", Slot = "11")]
	public override void FixedUpdateLogicClient()
	{
	}
}
