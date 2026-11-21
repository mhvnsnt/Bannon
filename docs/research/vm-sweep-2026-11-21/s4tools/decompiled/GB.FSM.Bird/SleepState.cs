using Cpp2IlInjected;
using GB.Game.Critters;

namespace GB.FSM.Bird;

[Cpp2IlInjected.Token(Token = "0x2000522")]
public class SleepState : BirdFSMState
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001A67")]
	private BirdActor actorRef;

	[Cpp2IlInjected.Token(Token = "0x6001D4B")]
	[Cpp2IlInjected.Address(RVA = "0x52E130", Offset = "0x52D130", VA = "0x18052E130")]
	public SleepState(BirdFSM stateMachine)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D4C")]
	[Cpp2IlInjected.Address(RVA = "0x52E1A0", Offset = "0x52D1A0", VA = "0x18052E1A0", Slot = "4")]
	public override void EnterServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D4D")]
	[Cpp2IlInjected.Address(RVA = "0x52E1D0", Offset = "0x52D1D0", VA = "0x18052E1D0", Slot = "6")]
	public override void FixedUpdateLogicServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D4E")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "8")]
	public override void ExitServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D4F")]
	[Cpp2IlInjected.Address(RVA = "0x52E300", Offset = "0x52D300", VA = "0x18052E300", Slot = "11")]
	public override void FixedUpdateLogicClient()
	{
	}
}
